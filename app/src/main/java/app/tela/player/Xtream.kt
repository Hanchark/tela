package app.tela.player

import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Xtream Codes "player_api.php" support (live TV). Pure JSON parsing -> unit-testable. */
object Xtream {
    data class Auth(val ok: Boolean, val message: String, val expires: Long?, val formats: List<String>)

    fun normalizeServer(raw: String): String {
        var s = raw.trim()
        if (s.isEmpty()) return s
        if (!s.startsWith("http://", true) && !s.startsWith("https://", true)) s = "http://$s"
        // people often paste the full player_api / get.php link
        for (cut in listOf("/player_api.php", "/get.php", "/xmltv.php", "/panel_api.php")) {
            val i = s.indexOf(cut, ignoreCase = true); if (i > 0) s = s.substring(0, i)
        }
        return s.trimEnd('/')
    }

    private fun enc(s: String) = URLEncoder.encode(s, "UTF-8")
    fun apiUrl(server: String, user: String, pass: String, action: String? = null) =
        "${normalizeServer(server)}/player_api.php?username=${enc(user)}&password=${enc(pass)}" + (action?.let { "&action=$it" } ?: "")
    fun epgUrl(server: String, user: String, pass: String) =
        "${normalizeServer(server)}/xmltv.php?username=${enc(user)}&password=${enc(pass)}"

    fun parseAuth(json: String): Auth {
        val t = json.trim()
        if (!t.startsWith("{")) return Auth(false, "O servidor não respondeu como um servidor Xtream. Confira o endereço e a porta.", null, emptyList())
        val o = JSONObject(t)
        val ui = o.optJSONObject("user_info") ?: return Auth(false, "Usuário ou senha incorretos.", null, emptyList())
        val authOk = ui.opt("auth")?.toString() == "1"
        if (!authOk) return Auth(false, "Usuário ou senha incorretos.", null, emptyList())
        val exp = ui.opt("exp_date")?.toString()?.toLongOrNull()?.let { it * 1000 }
        val formats = ui.optJSONArray("allowed_output_formats")?.let { a -> (0 until a.length()).map { a.getString(it) } } ?: emptyList()
        val status = ui.optString("status", "Active")
        val dateTxt = exp?.let { SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR")).format(Date(it)) }
        return when {
            status.equals("Expired", true) -> Auth(false, "Assinatura vencida" + (dateTxt?.let { " em $it" } ?: "") + ".", exp, formats)
            status.equals("Banned", true) || status.equals("Disabled", true) -> Auth(false, "Conta bloqueada pelo provedor.", exp, formats)
            else -> Auth(true, if (dateTxt != null) "Assinatura ativa até $dateTxt" else "Assinatura ativa", exp, formats)
        }
    }

    fun parseCategories(json: String): Map<String, String> {
        val t = json.trim(); if (!t.startsWith("[")) return emptyMap()
        val a = JSONArray(t); val m = LinkedHashMap<String, String>()
        for (i in 0 until a.length()) {
            val o = a.optJSONObject(i) ?: continue
            val id = o.opt("category_id")?.toString() ?: continue
            m[id] = o.optString("category_name").trim()
        }
        return m
    }

    /** Converts get_live_streams into channels. [format] = "m3u8" or "ts". */
    fun parseLive(json: String, server: String, user: String, pass: String, cats: Map<String, String>, format: String, listId: String = ""): List<Channel> {
        val t = json.trim(); if (!t.startsWith("[")) return emptyList()
        val a = JSONArray(t); val out = ArrayList<Channel>()
        val base = normalizeServer(server)
        for (i in 0 until a.length()) {
            val o = a.optJSONObject(i) ?: continue
            val sid = o.opt("stream_id")?.toString()?.takeIf { it.isNotBlank() && it != "null" } ?: continue
            val type = o.optString("stream_type", "live")
            if (type.isNotEmpty() && type != "live" && type != "created_live" && type != "radio_streams") continue
            val name = o.optString("name").trim().ifEmpty { "Canal $sid" }
            val cat = o.opt("category_id")?.toString()?.let { cats[it] } ?: ""
            out.add(Channel(
                name = name,
                url = "$base/live/${enc(user)}/${enc(pass)}/$sid.$format",
                group = cat,
                logo = o.optString("stream_icon").takeIf { it != "null" } ?: "",
                tvgId = o.optString("epg_channel_id").takeIf { it != "null" } ?: "",
                tvgName = name,
                listId = listId,
                number = o.opt("num")?.toString()?.toIntOrNull() ?: 0,
            ))
        }
        return out
    }

    fun chooseFormat(formats: List<String>) = if (formats.isEmpty() || formats.any { it.equals("m3u8", true) }) "m3u8" else "ts"

    /** Serialises channels to M3U so the normal list cache/parser can be reused. */
    fun toM3u(channels: List<Channel>): String {
        val sb = StringBuilder("#EXTM3U\n")
        fun q(s: String) = s.replace("\"", "'")
        for (c in channels) {
            sb.append("#EXTINF:-1 tvg-id=\"${q(c.tvgId)}\" tvg-name=\"${q(c.tvgName)}\" tvg-logo=\"${q(c.logo)}\" group-title=\"${q(c.group)}\",${c.name.replace("\n", " ")}\n")
            sb.append(c.url).append('\n')
        }
        return sb.toString()
    }
}
