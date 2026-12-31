package app.tela.player

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger

/** What a channel's public `/live` page says right now. */
data class LiveInfo(val live: Boolean, val videoId: String = "", val title: String = "", val checkedAt: Long = 0L)

/**
 * Official YouTube channels.
 *  - Never extracts or downloads video streams: playback is either a hand-off to the YouTube app
 *    (or browser) or the official YouTube IFrame embed player.
 *  - "Ao vivo agora" reads only the public HTML of https://www.youtube.com/@handle/live, the
 *    same page a browser opens, and looks for the live marker / video id / title. No API key.
 */
object Yt {
    const val CACHE_MS = 5 * 60 * 1000L
    private const val UA = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0 Safari/537.36"
    private const val MAX_BYTES = 2_200_000
    private val main by lazy { Handler(Looper.getMainLooper()) }

    // ---------------- URL helpers (pure, unit-tested) ----------------
    fun isYouTubeUrl(u: String): Boolean {
        val l = u.lowercase()
        return l.startsWith("https://www.youtube.com/") || l.startsWith("https://youtube.com/") ||
            l.startsWith("https://m.youtube.com/") || l.startsWith("https://www.youtube-nocookie.com/") ||
            l.startsWith("https://youtube-nocookie.com/") || l.startsWith("https://youtu.be/")
    }
    private val reDirectVid = Regex("(?:youtube(?:-nocookie)?\\.com/(?:embed/|watch\\?(?:.*&)?v=)|youtu\\.be/)([A-Za-z0-9_-]{11})")
    /** Direct 11-char video ID from /embed/{id}, /watch?v={id}, or youtu.be/{id}, or null for channel URLs. */
    fun directVideoId(url: String): String? = reDirectVid.find(url)?.groupValues?.get(1)
    /** "@CazeTV" from https://www.youtube.com/@CazeTV/live (or channel/UC… ). */
    fun handleOf(url: String): String {
        val path = url.substringAfter("youtube.com/").substringBefore('?')
        val parts = path.split('/').filter { it.isNotBlank() }
        return when {
            parts.isEmpty() -> ""
            parts[0].startsWith("@") -> parts[0]
            parts[0] in listOf("channel", "c", "user") && parts.size > 1 -> parts[0] + "/" + parts[1]
            else -> parts[0]
        }
    }
    /** Channels that run several lives at once: open their /streams list instead of /live. */
    fun usesStreamsList(url: String) = url.substringBefore('?').trimEnd('/').endsWith("/streams")
    /** On-demand channels (movie catalogues): no live to look for, open the channel's /videos tab directly. */
    fun usesVideosList(url: String) = url.substringBefore('?').trimEnd('/').endsWith("/videos")
    fun isOnDemand(c: Channel) = c.isYouTube && usesVideosList(c.url)
    fun videosUrl(url: String) = "https://www.youtube.com/${handleOf(url)}/videos"
    fun liveUrl(url: String) = "https://www.youtube.com/${handleOf(url)}/live"
    fun streamsUrl(url: String) = "https://www.youtube.com/${handleOf(url)}/streams"
    fun watchUrl(id: String) = "https://www.youtube.com/watch?v=$id"

    // ---------------- page parser (pure, unit-tested) ----------------
    private val reCanon = Regex("<link rel=\"canonical\" href=\"([^\"]*)\"")
    private val reMetaTitle = Regex("<meta name=\"title\" content=\"([^\"]*)\"")
    private val reVid = Regex("watch\\?v=([A-Za-z0-9_-]{11})")
    private val reLbd = Regex("\"liveBroadcastDetails\":\\{\"isLiveNow\":(true|false)")
    private val reVidJson = Regex("\"videoId\":\"([A-Za-z0-9_-]{11})\"")
    private val reRunsTitle = Regex("\"title\":\\{\"runs\":\\[\\{\"text\":\"((?:[^\"\\\\]|\\\\.)*)\"")

    fun parse(html: String): LiveInfo {
        val canon = reCanon.find(html)?.groupValues?.get(1) ?: ""
        if (canon.contains("/channel/") || canon.contains("/@") || canon.contains("/c/") || canon.contains("/user/")) return LiveInfo(false)
        var vid = reVid.find(canon)?.groupValues?.get(1) ?: ""
        var title = reMetaTitle.find(html)?.groupValues?.get(1)?.let { htmlUnescape(it) } ?: ""
        val lbd = reLbd.find(html)?.groupValues?.get(1)
        val live: Boolean
        if (lbd != null) {
            live = lbd == "true"
        } else {
            // Some /live pages omit canonical/player data; fall back to the watch-page header.
            val i = html.indexOf("\"videoPrimaryInfoRenderer\"")
            if (i < 0) return LiveInfo(false)
            val win = html.substring(i, minOf(html.length, i + 8000))
            live = win.contains("\"isLive\":true") && !html.contains("\"isUpcoming\":true")
            if (title.isBlank()) title = reRunsTitle.find(win)?.groupValues?.get(1)?.let { jsonUnescape(it) } ?: ""
            if (vid.isBlank()) {
                val c = html.indexOf("\"currentVideoEndpoint\"")
                if (c >= 0) vid = reVidJson.find(html.substring(c, minOf(html.length, c + 1500)))?.groupValues?.get(1) ?: ""
            }
        }
        if (!live || vid.isBlank()) return LiveInfo(false)
        return LiveInfo(true, vid, title.trim())
    }

    /** Enough of the page has been read to decide (lets us stop downloading early). */
    fun canStop(html: CharSequence): Boolean {
        val s = html.toString()
        val canon = reCanon.find(s)?.groupValues?.get(1)
        if (canon != null && !canon.contains("watch?v=") && canon != "undefined") return true
        if (reLbd.containsMatchIn(s)) return true
        val c = s.indexOf("\"currentVideoEndpoint\"")
        return c >= 0 && s.length > c + 1500
    }

    fun htmlUnescape(s: String) = s.replace("&amp;", "&").replace("&quot;", "\"").replace("&#39;", "'").replace("&lt;", "<").replace("&gt;", ">")
    fun jsonUnescape(s: String): String {
        val sb = StringBuilder(); var i = 0
        while (i < s.length) {
            val ch = s[i]
            if (ch == '\\' && i + 1 < s.length) {
                when (val n = s[i + 1]) {
                    'u' -> if (i + 5 < s.length) { sb.append(s.substring(i + 2, i + 6).toInt(16).toChar()); i += 6; continue }
                    'n' -> sb.append(' '); '/' -> sb.append('/'); '"' -> sb.append('"'); '\\' -> sb.append('\\')
                    else -> sb.append(n)
                }
                i += 2; continue
            }
            sb.append(ch); i++
        }
        return sb.toString()
    }

    // ---------------- live check with cache ----------------
    private val cache = HashMap<String, LiveInfo>()   // key: handle
    @Volatile var lastRun = 0L; private set
    @Volatile var running = false; private set
    @Volatile var lastError = ""; private set
    val progress = AtomicInteger(0)
    @Volatile var total = 0; private set
    private val listeners = ArrayList<() -> Unit>()
    private val pool by lazy { Executors.newFixedThreadPool(6) }
    private var cacheFile: File? = null

    fun addListener(l: () -> Unit) { listeners.add(l) }
    fun removeListener(l: () -> Unit) { listeners.remove(l) }
    private fun notifyUi() = main.post { listeners.toList().forEach { it() } }

    // /videos entries never carry live info (they share the handle of a /live entry, e.g. NetMovies).
    fun info(c: Channel): LiveInfo? = if (usesVideosList(c.url)) null else synchronized(cache) { cache[handleOf(c.url)] }
    fun isLive(c: Channel) = info(c)?.live == true
    fun isFresh() = System.currentTimeMillis() - lastRun < CACHE_MS
    fun liveChannels() = Repo.youTubeChannels().filter { isLive(it) }

    fun init(ctx: Context) {
        val f = File(ctx.filesDir, "yt_live.json"); cacheFile = f
        runCatching {
            val o = JSONObject(f.readText())
            val at = o.getLong("at")
            if (System.currentTimeMillis() - at < CACHE_MS) {
                val m = o.getJSONObject("ch")
                synchronized(cache) { m.keys().forEach { k -> val v = m.getJSONObject(k); cache[k] = LiveInfo(true, v.getString("v"), v.optString("t"), at) } }
                lastRun = at
            }
        }
    }

    private fun save() {
        val f = cacheFile ?: return
        runCatching {
            val m = JSONObject()
            synchronized(cache) { cache.forEach { (k, v) -> if (v.live) m.put(k, JSONObject().put("v", v.videoId).put("t", v.title)) } }
            f.writeText(JSONObject().put("at", lastRun).put("ch", m).toString())
        }
    }

    /** Re-check every visible YouTube channel (6 at a time). Cheap no-op if fresh or already running. */
    fun refresh(force: Boolean = false) {
        if (running || (!force && isFresh())) return
        val chans = Repo.youTubeChannels().filter { !usesVideosList(it.url) }.map { handleOf(it.url) }.distinct()
        if (chans.isEmpty()) return
        running = true; total = chans.size; progress.set(0); lastError = ""
        notifyUi()
        val failures = AtomicInteger(0)
        val left = AtomicInteger(chans.size)
        for (h in chans) pool.execute {
            val r = runCatching { fetch(h) }
            r.onSuccess { li -> synchronized(cache) { cache[h] = li } }
            r.onFailure { failures.incrementAndGet() }
            progress.incrementAndGet()
            if (progress.get() % 6 == 0) notifyUi()
            if (left.decrementAndGet() == 0) {
                running = false
                lastRun = System.currentTimeMillis()
                lastError = if (failures.get() == chans.size) "Sem conexão com o YouTube. Verifique a internet e tente de novo."
                    else if (failures.get() > 0) "${failures.get()} canais não responderam." else ""
                if (failures.get() == chans.size) lastRun = 0L
                save(); notifyUi()
            }
        }
    }

    /** Check one channel now (used right before opening it). Runs [done] on the main thread. */
    fun checkOne(c: Channel, done: (LiveInfo?) -> Unit) {
        if (usesVideosList(c.url)) { done(null); return }
        val h = handleOf(c.url)
        info(c)?.let { if (System.currentTimeMillis() - it.checkedAt < CACHE_MS) { done(it); return } }
        pool.execute {
            val r = runCatching { fetch(h) }.getOrNull()
            if (r != null) synchronized(cache) { cache[h] = r }
            main.post { done(r) }
        }
    }

    internal fun fetch(handle: String): LiveInfo {
        val conn = URL("https://www.youtube.com/$handle/live").openConnection() as HttpURLConnection
        conn.connectTimeout = 12000; conn.readTimeout = 15000
        conn.instanceFollowRedirects = true
        conn.setRequestProperty("User-Agent", UA)
        conn.setRequestProperty("Accept-Language", "pt-BR,pt;q=0.9")
        // Answers YouTube's cookie-consent screen with "reject all" so the page itself is returned.
        conn.setRequestProperty("Cookie", "SOCS=CAI")
        try {
            if (conn.responseCode != 200) throw IllegalStateException("HTTP ${conn.responseCode}")
            val sb = StringBuilder(256 * 1024)
            conn.inputStream.bufferedReader(Charsets.UTF_8).use { rd ->
                val buf = CharArray(64 * 1024)
                var lastCheck = 0
                while (sb.length < MAX_BYTES) {
                    val n = rd.read(buf); if (n < 0) break
                    sb.append(buf, 0, n)
                    if (sb.length - lastCheck > 128 * 1024 && sb.length > 700_000) { lastCheck = sb.length; if (canStop(sb)) break }
                }
            }
            return parse(sb.toString()).copy(checkedAt = System.currentTimeMillis())
        } finally { conn.disconnect() }
    }

    // ---------------- opening ----------------
    /** Entry point for any YouTube channel tap/OK (after the parental-lock check). */
    fun open(a: Activity, c: Channel) {
        Repo.addRecent(c)
        val directId = directVideoId(c.url)
        if (directId != null) {
            if (Prefs.ytMode == 1) a.startActivity(Intent(a, YouTubeActivity::class.java)
                .putExtra("vid", directId).putExtra("name", c.name).putExtra("title", c.group).putExtra("url", watchUrl(directId)))
            else openInApp(a, c, LiveInfo(true, directId, c.name))
            return
        }
        if (usesVideosList(c.url)) { openInApp(a, c, null); return }   // on demand: straight to the channel's /videos tab
        val wait = Ui.waitDialog(a, "Procurando a transmissão de “${c.name}”…")
        checkOne(c) { li ->
            runCatching { wait.dismiss() }
            if (a.isFinishing) return@checkOne
            when {
                li == null -> {   // could not check (offline?) — hand off anyway
                    if (Prefs.ytMode == 1) Ui.menu(a, "Não consegui verificar “${c.name}”. Sem internet?", listOf("Abrir no app do YouTube", "Voltar")) { if (it == 0) openInApp(a, c, null) }
                    else openInApp(a, c, null)
                }
                !li.live -> Ui.menu(a, "“${c.name}” não está ao vivo agora.", listOf("Abrir o canal no YouTube", "Voltar")) { if (it == 0) openInApp(a, c, null) }
                Prefs.ytMode == 1 -> a.startActivity(Intent(a, YouTubeActivity::class.java)
                    .putExtra("vid", li.videoId).putExtra("name", c.name).putExtra("title", li.title).putExtra("url", c.url))
                else -> openInApp(a, c, li)
            }
        }
    }

    /** Hand-off to the YouTube app (TV or phone), falling back to the browser. */
    fun openInApp(a: Activity, c: Channel, li: LiveInfo?) {
        val directId = directVideoId(c.url)
        val url = when {
            directId != null -> watchUrl(directId)
            usesVideosList(c.url) -> videosUrl(c.url)
            usesStreamsList(c.url) -> streamsUrl(c.url)
            li != null && li.live -> watchUrl(li.videoId)
            else -> liveUrl(c.url)
        }
        val pkgs = if (Ui.isTv(a)) listOf("com.google.android.youtube.tv", "com.google.android.youtube", "com.amazon.firetv.youtube")
                   else listOf("com.google.android.youtube")
        for (p in pkgs) {
            try { a.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).setPackage(p)); return } catch (_: ActivityNotFoundException) {} catch (_: SecurityException) {}
        }
        try { a.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addCategory(Intent.CATEGORY_BROWSABLE)) }
        catch (_: ActivityNotFoundException) { Ui.toast(a, "Não encontrei o app do YouTube nem um navegador neste aparelho.") }
    }
}

