package app.tela.player

import java.io.BufferedReader
import java.io.Reader

/**
 * Tolerant M3U / M3U8 (extended) playlist parser.
 * Supports #EXTINF attributes (tvg-id, tvg-name, tvg-logo, group-title, tvg-chno),
 * #EXTGRP, #EXTVLCOPT http-user-agent / http-referrer, header url-tvg / x-tvg-url,
 * and Kodi-style "url|User-Agent=..&Referer=.." suffixes.
 *
 * 1.4.1: [parse] also reads line by line from a [BufferedReader], so a big playlist never has to
 * exist as one giant String in memory. [inspect] walks a file once, counting channels without
 * building Channel objects, and tells apart channel lists, plain-URL lists, HLS segment
 * manifests (one video split into .ts pieces) and files that are not playlists.
 */
object M3uParser {
    private val attrRegex = Regex("""([A-Za-z0-9_-]+)\s*=\s*"([^"]*)"""")

    fun parse(text: String, listId: String = "", defaultUa: String = "", defaultRef: String = ""): ParsedM3u =
        parseLines(text.removePrefix("\uFEFF").lineSequence().iterator(), listId, defaultUa, defaultRef)

    /** Streaming parse: same result as [parse] on the same text, reading one line at a time. */
    fun parse(reader: BufferedReader, listId: String = "", defaultUa: String = "", defaultRef: String = ""): ParsedM3u =
        parseLines(LineIterator(reader), listId, defaultUa, defaultRef)

    private class LineIterator(private val r: BufferedReader) : Iterator<String> {
        private var next: String? = null
        private var done = false
        private var first = true
        private fun fill() {
            if (next != null || done) return
            var l = r.readLine()
            if (l == null) { done = true; return }
            if (first) { first = false; l = l.removePrefix("\uFEFF") }
            next = l
        }
        override fun hasNext(): Boolean { fill(); return next != null }
        override fun next(): String { fill(); val n = next ?: throw NoSuchElementException(); next = null; return n }
    }

    private fun parseLines(lines: Iterator<String>, listId: String, defaultUa: String, defaultRef: String): ParsedM3u {
        val channels = ArrayList<Channel>()
        val epg = LinkedHashSet<String>()
        var pendingInfo: String? = null
        var pendingGroup = ""
        var pendingUa = ""
        var pendingRef = ""
        while (lines.hasNext()) {
            val line = lines.next().trim()
            if (line.isEmpty()) continue
            when {
                line.startsWith("#EXTM3U", ignoreCase = true) -> {
                    val attrs = attrs(line)
                    listOf("url-tvg", "x-tvg-url", "tvg-url").forEach { k ->
                        attrs[k]?.split(',')?.map { it.trim() }?.filter { it.isNotEmpty() }?.forEach { epg.add(it) }
                    }
                }
                line.startsWith("#EXTINF", ignoreCase = true) -> {
                    pendingInfo = line; pendingGroup = ""; pendingUa = ""; pendingRef = ""
                }
                line.startsWith("#EXTGRP:", ignoreCase = true) -> pendingGroup = line.substringAfter(':').trim()
                line.startsWith("#EXTVLCOPT:", ignoreCase = true) -> {
                    val opt = line.substringAfter(':')
                    val k = opt.substringBefore('=').trim().lowercase()
                    val v = opt.substringAfter('=', "").trim()
                    if (k == "http-user-agent") pendingUa = v
                    if (k == "http-referrer" || k == "http-referer") pendingRef = v
                }
                line.startsWith("#") -> Unit
                else -> {
                    var url = line
                    var ua = pendingUa
                    var ref = pendingRef
                    // Kodi style headers after a pipe
                    val pipe = url.indexOf('|')
                    if (pipe > 0) {
                        val opts = url.substring(pipe + 1)
                        url = url.substring(0, pipe)
                        opts.split('&').forEach { kv ->
                            val k = kv.substringBefore('=').trim().lowercase()
                            val v = java.net.URLDecoder.decode(kv.substringAfter('=', ""), "UTF-8")
                            if (k == "user-agent") ua = v
                            if (k == "referer" || k == "referrer") ref = v
                        }
                    }
                    val info = pendingInfo
                    val ch = if (info != null) {
                        val a = attrs(info)
                        val title = displayName(info).ifEmpty { a["tvg-name"] ?: url }
                        Channel(
                            name = title,
                            url = url,
                            group = (a["group-title"] ?: pendingGroup).trim(),
                            logo = (a["tvg-logo"] ?: a["logo"] ?: "").trim(),
                            tvgId = (a["tvg-id"] ?: "").trim(),
                            tvgName = (a["tvg-name"] ?: "").trim(),
                            userAgent = ua.ifEmpty { a["user-agent"] ?: defaultUa },
                            referrer = ref.ifEmpty { a["referrer"] ?: a["referer"] ?: defaultRef },
                            listId = listId,
                            number = a["tvg-chno"]?.trim()?.toIntOrNull() ?: 0,
                        )
                    } else {
                        Channel(name = url.substringAfterLast('/').ifEmpty { url }, url = url, group = pendingGroup,
                            userAgent = ua.ifEmpty { defaultUa }, referrer = ref.ifEmpty { defaultRef }, listId = listId)
                    }
                    if (url.contains("://")) channels.add(ch)
                    pendingInfo = null; pendingGroup = ""; pendingUa = ""; pendingRef = ""
                }
            }
        }
        return ParsedM3u(channels, epg.toList())
    }

    fun attrs(line: String): Map<String, String> {
        val head = headerPart(line)
        val m = HashMap<String, String>()
        attrRegex.findAll(head).forEach { m[it.groupValues[1].lowercase()] = it.groupValues[2] }
        return m
    }

    /** The part of #EXTINF before the title comma (commas inside quotes are ignored). */
    private fun headerPart(line: String): String {
        val i = titleComma(line)
        return if (i >= 0) line.substring(0, i) else line
    }

    private fun titleComma(line: String): Int {
        var inQ = false
        for (i in line.indices) {
            val c = line[i]
            if (c == '"') inQ = !inQ
            else if (c == ',' && !inQ) return i
        }
        return -1
    }

    fun displayName(line: String): String {
        val i = titleComma(line)
        return if (i >= 0) line.substring(i + 1).trim() else ""
    }

    fun looksLikeM3u(text: String): Boolean {
        val t = text.trimStart('\uFEFF', ' ', '\n', '\r', '\t')
        if (t.startsWith("#EXTM3U", true) || t.contains("#EXTINF", true)) return true
        // 1.4.1: plain lists of links (no header), as long as the file is not a web page or binary.
        if (t.startsWith("<") || t.contains("<html", true) || t.contains("<!doctype", true) || t.contains('\u0000')) return false
        return inspect(t).plainUrls
    }

    // ---------------- inspection (1.4.1) ----------------

    enum class Kind {
        /** A channel list with at least one http(s) channel. */
        CHANNELS,
        /** HLS manifest of one stream: relative .ts / .m4s pieces (or variant playlists), no channel links. */
        HLS_SEGMENTS,
        /** Looks like a playlist, but no channel link was found. */
        NO_CHANNELS,
        /** Not a playlist (web page, binary, other text). */
        NOT_PLAYLIST,
    }

    data class Inspection(val kind: Kind, val channels: Int, val relativeMedia: Int, val hlsTags: Boolean, val plainUrls: Boolean = false)

    fun inspect(text: String): Inspection = inspectLines(text.removePrefix("\uFEFF").lineSequence().iterator())

    /** Streaming inspection: reads one line at a time and never keeps the file in memory. */
    fun inspect(reader: BufferedReader): Inspection = inspectLines(LineIterator(reader))

    fun inspect(reader: Reader): Inspection = inspect(if (reader is BufferedReader) reader else BufferedReader(reader))

    private class Scan {
        var channels = 0
        var relativeMedia = 0
        var relativeOther = 0
        var urlLines = 0
        var otherLines = 0
        var extinf = false
        var header = false
        var hls = false
        var html = false
        var binary = false
        var first = true
        val plainUrls: Boolean get() = urlLines > 0 && otherLines == 0
    }

    private fun inspectLines(lines: Iterator<String>): Inspection {
        val s = Scan()
        while (lines.hasNext()) {
            val raw = lines.next()
            if (raw.indexOf('\u0000') >= 0 || raw.any { it.code in 1..8 || it.code in 14..31 }) { s.binary = true; break }
            val line = raw.trim()
            if (line.isEmpty()) continue
            if (s.first) {
                s.first = false
                if (line.startsWith("<")) s.html = true
            }
            if (line.startsWith("<html", true) || line.startsWith("<!doctype", true)) s.html = true
            when {
                line.startsWith("#EXTM3U", true) -> s.header = true
                line.startsWith("#EXTINF", true) -> s.extinf = true
                line.startsWith("#EXT-X-", true) -> s.hls = true
                line.startsWith("#") -> Unit
                else -> {
                    val url = line.substringBefore('|').trim()
                    if (url.contains("://")) {
                        s.channels++
                        if (url.startsWith("http://", true) || url.startsWith("https://", true) ||
                            url.startsWith("rtmp://", true) || url.startsWith("rtsp://", true)) s.urlLines++ else s.otherLines++
                    } else {
                        s.relativeOther++
                        val path = url.substringBefore('?').substringBefore('#').lowercase()
                        if (SEGMENT_EXT.any { path.endsWith(it) }) s.relativeMedia++
                        s.otherLines++
                    }
                }
            }
        }
        val playlist = !s.binary && !s.html && (s.header || s.extinf || s.plainUrls)
        val kind = when {
            !playlist -> Kind.NOT_PLAYLIST
            s.channels > 0 -> Kind.CHANNELS
            s.relativeMedia > 0 || (s.hls && s.relativeOther > 0) -> Kind.HLS_SEGMENTS
            s.hls && s.relativeOther == 0 && !s.extinf -> Kind.HLS_SEGMENTS
            else -> Kind.NO_CHANNELS
        }
        return Inspection(kind, s.channels, s.relativeMedia, s.hls, !s.binary && !s.html && s.plainUrls)
    }

    private val SEGMENT_EXT = listOf(".ts", ".m4s", ".aac", ".mp4", ".m4a", ".m4v", ".vtt", ".cmfv", ".cmfa", ".m3u8", ".m3u")

    // ---------------- file names ----------------

    /** True when [name] ends with .m3u or .m3u8 (any case), ignoring a query string. */
    fun isPlaylistFileName(name: String?): Boolean {
        val n = name?.substringBefore('?')?.substringBefore('#')?.trim()?.lowercase() ?: return false
        return n.endsWith(".m3u") || n.endsWith(".m3u8")
    }

    /** Suggested list name from a file name: drops folders and the .m3u / .m3u8 extension. */
    fun listNameFromFile(name: String?): String {
        var n = name?.trim().orEmpty().substringAfterLast('/').substringAfterLast('\\')
        n = n.substringBefore('?')
        val lower = n.lowercase()
        n = when {
            lower.endsWith(".m3u8") -> n.dropLast(5)
            lower.endsWith(".m3u") -> n.dropLast(4)
            lower.endsWith(".gz") -> n.dropLast(3).let { if (it.lowercase().endsWith(".m3u8")) it.dropLast(5) else if (it.lowercase().endsWith(".m3u")) it.dropLast(4) else it }
            else -> n
        }
        return n.trim().ifEmpty { "Lista do arquivo" }
    }

    const val MSG_SEGMENTS = "Este arquivo .m3u8 é a lista de pedaços de um único vídeo ou canal (segmentos .ts), e não uma lista de canais. Abra o endereço (link) desse canal no Tela, ou escolha um arquivo .m3u / .m3u8 que tenha vários canais."
    const val MSG_NOT_PLAYLIST = "Esse arquivo não parece uma lista M3U / M3U8."
    const val MSG_NO_CHANNELS = "Esse arquivo parece uma lista M3U, mas nenhum canal com endereço http:// ou https:// foi encontrado."
}
