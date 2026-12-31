package app.tela.player

import java.net.HttpURLConnection
import java.net.URL

/**
 * "Verificar listas": classifies a user-added M3U or Xtream list without changing it.
 * Built-in lists are never checked or deleted (callers must skip them).
 */
object ListCheck {
    enum class Kind { OK, EMPTY, ERROR, PARTIAL }

    data class Status(val kind: Kind, val label: String) {
        /** Eligible for “Excluir listas com erro”. PARTIAL is a warning, not an error. */
        val failed get() = kind == Kind.ERROR || kind == Kind.EMPTY
    }

    /** Pure: turn a fetched M3U body (or a fetch failure) plus an optional 3-URL sample into a status. */
    fun classifyM3u(fetchError: String?, body: String?, reachable: Int? = null, sampled: Int = 0): Status {
        if (fetchError != null) return Status(Kind.ERROR, "Erro: $fetchError")
        if (body.isNullOrBlank()) return Status(Kind.EMPTY, "Sem canais")
        if (!M3uParser.looksLikeM3u(body)) return Status(Kind.ERROR, "Erro: o endereço não devolveu uma lista M3U.")
        val n = M3uParser.parse(body).channels.size
        if (n == 0) return Status(Kind.EMPTY, "Sem canais")
        if (sampled <= 0 || reachable == null) return Status(Kind.OK, "OK · $n canais")
        return when {
            reachable <= 0 -> Status(Kind.ERROR, "0 de $sampled canais respondendo")
            reachable < sampled -> Status(Kind.PARTIAL, "$reachable de $sampled canais respondendo")
            else -> Status(Kind.OK, "OK · $n canais")
        }
    }

    /** Pure: Xtream player_api.php auth result (no password in the label — callers pass Auth.message). */
    fun classifyXtream(authOk: Boolean, message: String): Status =
        if (authOk) Status(Kind.OK, "OK · $message")
        else Status(Kind.ERROR, "Erro: ${message.ifBlank { "Usuário ou senha incorretos." }}")

    /** Built-in lists must never appear in a deletion set. */
    fun deletable(playlists: List<Playlist>, ids: Collection<String>): List<Playlist> =
        playlists.filter { !it.builtIn && it.id in ids }

    fun failedIds(results: Map<String, Status>) = results.filter { it.value.failed }.keys

    // ---------------- network (used by the Lists screen) ----------------
    fun check(p: Playlist, localText: String? = null): Status {
        if (p.builtIn) return Status(Kind.OK, "Lista oficial do Tela")
        return if (p.isXtream) checkXtream(p) else checkM3u(p, localText)
    }

    private fun checkXtream(p: Playlist): Status = try {
        val json = Net.fetchText(Xtream.apiUrl(p.url, p.xtUser, p.xtPass), p.userAgent, p.referrer)
        val auth = Xtream.parseAuth(json)
        classifyXtream(auth.ok, auth.message)
    } catch (e: Exception) {
        classifyXtream(false, Net.friendly(e))
    }

    private fun checkM3u(p: Playlist, localText: String?): Status {
        val body: String
        if (p.isLocal) {
            body = localText.orEmpty()
            if (body.isBlank()) return Status(Kind.EMPTY, "Sem canais")
        } else {
            try {
                body = Net.fetchText(p.url, p.userAgent, p.referrer)
            } catch (e: Exception) {
                return classifyM3u(Net.friendly(e), null)
            }
        }
        val parsed = if (M3uParser.looksLikeM3u(body)) M3uParser.parse(body, p.id, p.userAgent, p.referrer).channels else emptyList()
        val sample = parsed.map { it.url }.filter { it.startsWith("http") }.distinct().take(3)
        val reached = if (sample.isEmpty()) null else sample.count { probe(it, p.userAgent, p.referrer) }
        return classifyM3u(null, body, reached, sample.size)
    }

    /** Short GET: 2xx/3xx counts as reachable. Never throws. */
    fun probe(url: String, ua: String = "", referrer: String = ""): Boolean = try {
        val c = URL(url).openConnection() as HttpURLConnection
        c.connectTimeout = 8000; c.readTimeout = 8000
        c.instanceFollowRedirects = true
        c.setRequestProperty("User-Agent", ua.ifBlank { Net.DEFAULT_UA })
        if (referrer.isNotBlank()) c.setRequestProperty("Referer", referrer)
        c.connect()
        val code = c.responseCode
        runCatching { c.inputStream.close() }
        c.disconnect()
        code in 200..399
    } catch (_: Exception) { false }
}
