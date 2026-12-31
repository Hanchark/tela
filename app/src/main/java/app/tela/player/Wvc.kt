package app.tela.player

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle

/**
 * "Enviar para Web Video Caster" (phone only). Uses WVC's documented Android intent API
 * (webvideocaster.com/integrations): ACTION_VIEW + setPackage, extras "title" and
 * "android.media.intent.extra.HTTP_HEADERS" (Bundle), "secure_uri".
 */
object Wvc {
    const val PKG = "com.instantbits.cast.webvideo"

    fun mimeFor(c: Channel): String {
        val u = c.url.lowercase().substringBefore('?')
        return when {
            u.endsWith(".m3u8") || u.contains(".m3u8") || u.endsWith("/manifest") || u.contains("/hls/") -> "application/x-mpegURL"
            u.endsWith(".mpd") -> "application/dash+xml"
            u.endsWith(".mp3") || u.endsWith(".aac") || u.endsWith(".ogg") || u.endsWith(".opus") || u.contains("icecast") || u.endsWith(".pls") -> "audio/*"
            c.group.contains("Rádio", true) || c.group.contains("Radio", true) -> "audio/*"
            else -> "video/*"
        }
    }

    /** Builds the intent (pure apart from Android types; exercised on device). */
    fun intent(c: Channel, isXtream: Boolean): Intent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(Uri.parse(c.url), mimeFor(c))
        setPackage(PKG)
        putExtra("title", c.name)
        val h = Bundle()
        if (c.userAgent.isNotBlank()) h.putString("User-Agent", c.userAgent)
        if (c.referrer.isNotBlank()) h.putString("Referer", c.referrer)
        if (!h.isEmpty) putExtra("android.media.intent.extra.HTTP_HEADERS", h)
        // Xtream stream URLs contain the login: ask WVC not to show/open the address.
        if (isXtream) putExtra("secure_uri", true)
    }

    fun send(a: Activity, c: Channel) {
        if (c.isYouTube) {
            Ui.menu(a, "Canais do YouTube não vão para o Web Video Caster. Abra no app do YouTube e use o botão de transmitir de lá.", listOf("Abrir no app do YouTube", "Voltar")) { if (it == 0) Yt.openInApp(a, c, null) }
            return
        }
        val xt = Repo.playlists.firstOrNull { it.id == c.listId }?.isXtream == true
        try { a.startActivity(intent(c, xt)); return } catch (_: ActivityNotFoundException) {}
        Ui.menu(a, "O Web Video Caster não está instalado.", listOf("Instalar pela Play Store", "Abrir com outro app…", "Voltar")) {
            when (it) {
                0 -> try { a.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$PKG"))) }
                     catch (_: ActivityNotFoundException) { runCatching { a.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=$PKG"))) } }
                1 -> try {
                    val i = intent(c, xt).setPackage(null)
                    a.startActivity(Intent.createChooser(i, "Abrir “${c.name}” com…"))
                } catch (_: ActivityNotFoundException) { Ui.toast(a, "Nenhum app compatível encontrado.") }
            }
        }
    }
}
