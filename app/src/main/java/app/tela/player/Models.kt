package app.tela.player

import org.json.JSONObject

/** One playable entry from an M3U list or the Mundo world-TV catalog. */
data class Channel(
    val name: String,
    val url: String,
    val group: String = "",
    val logo: String = "",
    val tvgId: String = "",
    val tvgName: String = "",
    val userAgent: String = "",
    val referrer: String = "",
    val listId: String = "",
    var number: Int = 0,
    val fallbackUrls: List<String> = emptyList(),
    val lang: String = "",
) {
    /** Stable key used by favorites/recents: unique per list, so the same URL in two lists stays independent. */
    val key: String get() = if (listId.isBlank()) url else "$listId\t$url"
    /** Official YouTube channel entry (opened in the YouTube app or the official embed; never extracted). */
    val isYouTube: Boolean get() = Yt.isYouTubeUrl(url)
    /** Channel coming from the Mundo (world open TV) catalog. */
    val isWorld: Boolean get() = listId.startsWith(World.LIST_PREFIX)
}

/** A user playlist (URL or local file) or the built-in starter list. */
data class Playlist(
    val id: String,
    var name: String,
    var url: String,            // http(s) URL, or "" for local/builtin
    var isLocal: Boolean = false,
    var epgUrl: String = "",
    var userAgent: String = "",
    var referrer: String = "",
    var builtIn: Boolean = false,
    var updatedAt: Long = 0L,
    var channelCount: Int = 0,
    var lastError: String = "",
    var type: String = "m3u",   // "m3u" or "xtream"
    var xtUser: String = "",
    var xtPass: String = "",    // kept decrypted in memory only; encrypted on disk
    var note: String = "",      // e.g. subscription expiry for Xtream
) {
    val isXtream get() = type == "xtream"
}

data class Programme(val start: Long, val stop: Long, val title: String, val desc: String = "")

data class ParsedM3u(val channels: List<Channel>, val epgUrls: List<String>)

/** Parse a lists.json (or backup) playlist object. Missing `type` (Tela 1.1) defaults to M3U. */
fun playlistFromJson(o: JSONObject) = Playlist(
    id = o.getString("id"), name = o.optString("name"), url = o.optString("url"),
    isLocal = o.optBoolean("isLocal"), epgUrl = o.optString("epgUrl"), userAgent = o.optString("userAgent"),
    referrer = o.optString("referrer"), updatedAt = o.optLong("updatedAt"), lastError = o.optString("lastError"),
    type = o.optString("type", "m3u").ifEmpty { "m3u" }, xtUser = o.optString("xtUser"), note = o.optString("note"),
    xtPass = when {
        o.has("xtPassEnc") -> Secret.decrypt(o.getString("xtPassEnc"))
        else -> o.optString("xtPassPlain")   // only present inside a user-made backup file
    },
)
