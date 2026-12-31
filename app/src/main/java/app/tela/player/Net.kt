package app.tela.player

import java.io.BufferedInputStream
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.zip.GZIPInputStream

object Net {
    const val DEFAULT_UA = "Tela/1.0 (Android; Media3)"

    class HttpError(val code: Int) : IOException("HTTP $code")

    /** Opens a URL following redirects (also http<->https), transparently gunzipping. */
    fun open(url: String, ua: String = "", referrer: String = ""): InputStream {
        var current = url
        repeat(6) {
            val c = URL(current).openConnection() as HttpURLConnection
            c.connectTimeout = 15000
            c.readTimeout = 30000
            c.instanceFollowRedirects = false
            c.setRequestProperty("User-Agent", ua.ifBlank { DEFAULT_UA })
            if (referrer.isNotBlank()) c.setRequestProperty("Referer", referrer)
            c.setRequestProperty("Accept-Encoding", "gzip")
            val code = c.responseCode
            if (code in 300..399) {
                val loc = c.getHeaderField("Location") ?: throw HttpError(code)
                current = URL(URL(current), loc).toString(); c.disconnect(); return@repeat
            }
            if (code !in 200..299) { c.disconnect(); throw HttpError(code) }
            val bis = BufferedInputStream(c.inputStream, 64 * 1024)
            return maybeGunzip(bis)
        }
        throw IOException("Muitos redirecionamentos")
    }

    fun maybeGunzip(input: InputStream): InputStream {
        val bis = if (input is BufferedInputStream) input else BufferedInputStream(input)
        bis.mark(4)
        val b1 = bis.read(); val b2 = bis.read()
        bis.reset()
        return if (b1 == 0x1f && b2 == 0x8b) BufferedInputStream(GZIPInputStream(bis, 64 * 1024)) else bis
    }

    fun fetchText(url: String, ua: String = "", referrer: String = ""): String =
        open(url, ua, referrer).use { it.readBytes().toString(Charsets.UTF_8) }

    fun friendly(e: Throwable): String = when (e) {
        is HttpError -> when (e.code) {
            401, 403 -> "O servidor recusou o acesso (erro ${e.code}). Confira o endereço, usuário e senha da lista."
            404 -> "Endereço não encontrado (erro 404). Confira se o link da lista está certo."
            in 500..599 -> "O servidor da lista está com problema (erro ${e.code}). Tente mais tarde."
            else -> "O servidor respondeu com erro ${e.code}."
        }
        is java.net.UnknownHostException -> "Sem internet ou endereço inexistente."
        is java.net.SocketTimeoutException -> "O servidor demorou demais para responder."
        is javax.net.ssl.SSLException -> "Falha de conexão segura (certificado) com o servidor."
        else -> (e.message ?: "Erro desconhecido").replace(Regex("https?://\\S+"), "(endereço)")
    }
}
