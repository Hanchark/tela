package app.tela.player

import org.xmlpull.v1.XmlPullParser
import java.text.Normalizer
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

/** Minimal streaming XMLTV parser. Keeps only programmes inside [windowStart, windowEnd]. */
object XmltvParser {
    class Result(
        val programmes: HashMap<String, MutableList<Programme>>, // key = normalized channel id
        val names: HashMap<String, String>,                     // normalized display-name -> normalized id
    )

    fun parse(parser: XmlPullParser, windowStart: Long, windowEnd: Long, wanted: MutableSet<String>? = null): Result {
        val progs = HashMap<String, MutableList<Programme>>()
        val names = HashMap<String, String>()
        var event = parser.eventType
        var curChannelId: String? = null
        var pStart = 0L; var pStop = 0L; var pChan: String? = null
        var title = ""; var desc = ""
        var inProg = false
        while (event != XmlPullParser.END_DOCUMENT) {
            if (event == XmlPullParser.START_TAG) {
                when (parser.name) {
                    "channel" -> curChannelId = norm(parser.getAttributeValue(null, "id") ?: "")
                    "display-name" -> if (curChannelId != null && !inProg) {
                        val n = norm(safeText(parser))
                        if (n.isNotEmpty()) {
                            names.putIfAbsent(n, curChannelId!!)
                            if (wanted != null && n in wanted) wanted.add(curChannelId!!)
                        }
                    }
                    "programme" -> {
                        inProg = true
                        pChan = norm(parser.getAttributeValue(null, "channel") ?: "")
                        pStart = parseTime(parser.getAttributeValue(null, "start"))
                        pStop = parseTime(parser.getAttributeValue(null, "stop"))
                        title = ""; desc = ""
                    }
                    "title" -> if (inProg && title.isEmpty()) title = safeText(parser)
                    "desc" -> if (inProg && desc.isEmpty()) desc = safeText(parser)
                }
            } else if (event == XmlPullParser.END_TAG) {
                when (parser.name) {
                    "channel" -> curChannelId = null
                    "programme" -> {
                        inProg = false
                        val c = pChan
                        if (c != null && pStart > 0 && (wanted == null || c in wanted)) {
                            val stop = if (pStop > pStart) pStop else pStart + 30 * 60_000L
                            if (stop >= windowStart && pStart <= windowEnd) {
                                progs.getOrPut(c) { ArrayList() }.add(Programme(pStart, stop, title.trim(), desc.trim()))
                            }
                        }
                    }
                }
            }
            event = parser.next()
        }
        progs.values.forEach { it.sortBy { p -> p.start } }
        return Result(progs, names)
    }

    private fun safeText(p: XmlPullParser): String = try { p.nextText() ?: "" } catch (_: Exception) { "" }

    /** XMLTV time: "20261115143000 -0300" (offset optional, defaults UTC). */
    fun parseTime(s: String?): Long {
        if (s.isNullOrBlank()) return 0
        val t = s.trim()
        val digits = t.takeWhile { it.isDigit() }.padEnd(14, '0').take(14)
        val rest = t.drop(t.takeWhile { it.isDigit() }.length).trim()
        return try {
            val f = SimpleDateFormat("yyyyMMddHHmmss", Locale.US)
            f.timeZone = TimeZone.getTimeZone("UTC")
            var ms = f.parse(digits)!!.time
            if (rest.length >= 5 && (rest[0] == '+' || rest[0] == '-')) {
                val sign = if (rest[0] == '-') -1 else 1
                val hh = rest.substring(1, 3).toInt(); val mm = rest.substring(3, 5).toInt()
                ms -= sign * (hh * 3_600_000L + mm * 60_000L)
            }
            ms
        } catch (_: Exception) { 0 }
    }

    fun norm(s: String): String {
        val n = Normalizer.normalize(s.trim().lowercase(Locale.ROOT), Normalizer.Form.NFD)
        return n.replace(Regex("\\p{M}+"), "").replace(Regex("[^a-z0-9.]+"), "")
    }
}

/** Looks up now/next for a channel. */
class EpgIndex(val result: XmltvParser.Result) {
    fun programmesFor(ch: Channel): List<Programme>? {
        val ids = listOf(ch.tvgId, ch.tvgName, ch.name).map { XmltvParser.norm(it) }.filter { it.isNotEmpty() }
        for (id in ids) result.programmes[id]?.let { return it }
        for (id in ids) result.names[id]?.let { mapped -> result.programmes[mapped]?.let { return it } }
        return null
    }

    fun nowNext(ch: Channel, now: Long = System.currentTimeMillis()): Pair<Programme?, Programme?> {
        val list = programmesFor(ch) ?: return null to null
        val idx = list.indexOfFirst { now >= it.start && now < it.stop }
        if (idx >= 0) return list[idx] to list.getOrNull(idx + 1)
        return null to list.firstOrNull { it.start > now }
    }
}
