package app.tela.player

import android.app.PictureInPictureParams
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.TextUtils
import android.util.Rational
import android.view.GestureDetector
import android.view.Gravity
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.VideoSize
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.HttpDataSource
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.CaptionStyleCompat
import androidx.media3.ui.PlayerView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.util.Locale
import kotlin.math.abs

@OptIn(UnstableApi::class)
class PlayerActivity : BaseActivity() {
    override val fitBars = false
    private lateinit var playerView: PlayerView
    private var player: ExoPlayer? = null
    private lateinit var spinner: ProgressBar
    private lateinit var info: LinearLayout
    private lateinit var infoTitle: TextView
    private lateinit var infoNow: TextView
    private lateinit var infoNext: TextView
    private lateinit var infoExtra: TextView
    private lateinit var infoProgress: ProgressBar
    private lateinit var infoLogo: ImageView
    private lateinit var buttonsRow: View
    private lateinit var castBtn: ImageView
    private lateinit var errorBox: LinearLayout
    private lateinit var errorText: TextView
    private lateinit var numberBox: TextView
    private lateinit var toastBox: TextView
    private lateinit var panel: RecyclerView
    private lateinit var audioArt: LinearLayout
    private lateinit var audioArtImg: ImageView
    private lateinit var audioArtName: TextView

    private val handler = Handler(Looper.getMainLooper())
    private var list: List<Channel> = emptyList()
    private var cat = MainActivity.CAT_ALL
    private var current: Channel? = null
    private var retries = 0
    private var urlIdx = 0
    private var forceHls = false
    private var digits = ""
    private var sleepAt = 0L
    private var isTv = false
    private var wasInPip = false
    private var zapDir = 0          // +1/-1 when the current channel was reached with CH+/CH-
    private var autoSkips = 0

    private val hideInfo = Runnable { info.visibility = View.GONE; dimCast() }
    private val hideToast = Runnable { toastBox.visibility = View.GONE }
    private val sleepRunnable = Runnable {
        player?.pause(); sleepAt = 0
        Ui.toast(this, "Timer: a reprodução foi desligada."); finish()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        isTv = Ui.isTv(this)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        hideSystemUi()
        buildUi()
        initPlayer()
        handleIntent(intent)
    }

    override fun onNewIntent(intent: Intent) { super.onNewIntent(intent); setIntent(intent); handleIntent(intent) }

    private fun handleIntent(i: Intent) {
        cat = i.getStringExtra("cat") ?: MainActivity.CAT_ALL
        list = if (cat.startsWith(World.LIST_PREFIX)) {
            playable(World.cachedChannels(World.codeFromListId(cat))).ifEmpty { Repo.playableChannels() }
        } else if (cat == MainActivity.CAT_ALL || cat.isEmpty()) {
            Repo.playableChannels()   // 1.4.4: precomputed, no 300k scan/copy on the UI thread
        } else {
            playable(MainActivity.channelsFor(cat)).ifEmpty { Repo.playableChannels() }
        }
        val key = i.getStringExtra("key") ?: return finish()
        val ch = Repo.byNumberAndKey(i.getIntExtra("num", 0), key)?.takeIf { !it.isYouTube } ?: list.firstOrNull() ?: return finish()
        tune(ch)
    }

    // ---------------- UI ----------------
    private fun buildUi() {
        val root = FrameLayout(this).apply { setBackgroundColor(Color.BLACK) }
        playerView = PlayerView(this).apply {
            useController = false
            keepScreenOn = true
            setShutterBackgroundColor(Color.BLACK)
            resizeMode = resizeFor(Prefs.aspectMode)
            subtitleView?.setFractionalTextSize(Prefs.subtitleFraction)
            subtitleView?.setStyle(CaptionStyleCompat(Color.WHITE, 0xCC000000.toInt(), Color.TRANSPARENT,
                CaptionStyleCompat.EDGE_TYPE_OUTLINE, Color.BLACK, null))
        }
        root.addView(playerView, FrameLayout.LayoutParams(-1, -1))

        // Artwork for radios / audio-only channels
        audioArt = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER; visibility = View.GONE }
        audioArtImg = ImageView(this).apply { scaleType = ImageView.ScaleType.FIT_CENTER }
        val artSize = (minOf(resources.displayMetrics.widthPixels, resources.displayMetrics.heightPixels) * 0.38f).toInt()
        audioArt.addView(audioArtImg, LinearLayout.LayoutParams(artSize, artSize))
        audioArtName = Ui.text(this, "", 26f, true).apply { gravity = Gravity.CENTER; setPadding(0, dp(16), 0, 0) }
        audioArt.addView(audioArtName, LinearLayout.LayoutParams(-2, -2))
        audioArt.addView(Ui.text(this, "♪ Rádio / somente áudio", 18f, false, Pal.textDim).apply { gravity = Gravity.CENTER })
        root.addView(audioArt, FrameLayout.LayoutParams(-2, -2, Gravity.CENTER))

        spinner = ProgressBar(this).apply { isIndeterminate = true; indeterminateTintList = android.content.res.ColorStateList.valueOf(Pal.accent) }
        root.addView(spinner, FrameLayout.LayoutParams(dp(72), dp(72), Gravity.CENTER))

        // Info overlay (bottom)
        info = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val pad = if (isTv) dp(40) else dp(16)
            setPadding(pad, dp(18), pad, if (isTv) dp(28) else dp(16))
            background = GradientDrawable(GradientDrawable.Orientation.BOTTOM_TOP,
                intArrayOf(if (Pal.hc) Color.BLACK else 0xF0000000.toInt(), if (Pal.hc) Color.BLACK else 0x00000000))
        }
        val head = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        infoLogo = ImageView(this).apply { scaleType = ImageView.ScaleType.FIT_CENTER }
        head.addView(infoLogo, LinearLayout.LayoutParams(dp(72), dp(56)).apply { marginEnd = dp(14) })
        val texts = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        infoTitle = Ui.text(this, "", 26f, true).apply { maxLines = 1; ellipsize = TextUtils.TruncateAt.END }
        infoNow = Ui.text(this, "", 19f, false).apply { maxLines = 2; ellipsize = TextUtils.TruncateAt.END }
        infoProgress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 1000; progressTintList = android.content.res.ColorStateList.valueOf(Pal.accent)
        }
        infoNext = Ui.text(this, "", 16f, false, Pal.textDim).apply { maxLines = 1; ellipsize = TextUtils.TruncateAt.END }
        infoExtra = Ui.text(this, "", 14f, false, Pal.textDim)
        texts.addView(infoTitle); texts.addView(infoNow)
        texts.addView(infoProgress, LinearLayout.LayoutParams(-1, dp(8)).apply { topMargin = dp(6); bottomMargin = dp(6) })
        texts.addView(infoNext); texts.addView(infoExtra)
        head.addView(texts, LinearLayout.LayoutParams(0, -2, 1f))
        info.addView(head)
        buttonsRow = buildButtons()
        info.addView(buttonsRow, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(12) })
        if (isTv) buttonsRow.visibility = View.GONE
        root.addView(info, FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM))

        // Error box
        errorBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(24), dp(24), dp(24), dp(24))
            background = Ui.rounded(this@PlayerActivity, if (Pal.hc) Color.BLACK else 0xE0101828.toInt(), 20, if (Pal.hc) 3 else 1, Pal.border)
            visibility = View.GONE
        }
        errorText = Ui.text(this, "", 20f).apply { gravity = Gravity.CENTER }
        errorBox.addView(errorText, LinearLayout.LayoutParams(-1, -2))
        errorBox.clipChildren = false; errorBox.clipToPadding = false
        val eb = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER; clipChildren = false; setPadding(0, 0, 0, dp(6)) }
        val retryBtn = Ui.button(this, "↻  Tentar de novo") { retries = 0; current?.let { tune(it, true) } }
        eb.addView(retryBtn, LinearLayout.LayoutParams(-2, -2).apply { setMargins(dp(8), dp(16), dp(8), 0) })
        eb.addView(Ui.button(this, "Próximo canal") { zap(1) }, LinearLayout.LayoutParams(-2, -2).apply { setMargins(dp(8), dp(16), dp(8), 0) })
        errorBox.addView(eb)
        root.addView(errorBox, FrameLayout.LayoutParams((resources.displayMetrics.widthPixels * 0.85f).toInt().coerceAtMost(dp(720)), -2, Gravity.CENTER))

        numberBox = Ui.text(this, "", 48f, true, Pal.accent).apply {
            setPadding(dp(20), dp(10), dp(20), dp(10)); visibility = View.GONE
            background = Ui.rounded(this@PlayerActivity, 0xCC000000.toInt(), 16, if (Pal.hc) 3 else 1, Pal.border)
        }
        root.addView(numberBox, FrameLayout.LayoutParams(-2, -2, Gravity.TOP or Gravity.END).apply { setMargins(dp(32), dp(32), dp(32), dp(32)) })

        toastBox = Ui.text(this, "", 20f, true).apply {
            setPadding(dp(18), dp(10), dp(18), dp(10)); visibility = View.GONE
            background = Ui.rounded(this@PlayerActivity, 0xCC000000.toInt(), 16, if (Pal.hc) 3 else 1, Pal.border)
        }
        root.addView(toastBox, FrameLayout.LayoutParams(-2, -2, Gravity.TOP or Gravity.START).apply { setMargins(dp(32), dp(32), dp(32), dp(32)) })

        // Phone-only cast/mirror watermark on the video (not a row button).
        castBtn = ImageView(this).apply {
            setImageResource(R.drawable.ic_cast)
            imageTintList = android.content.res.ColorStateList.valueOf(Color.WHITE)
            scaleType = ImageView.ScaleType.CENTER_INSIDE
            val pad = dp(12)
            setPadding(pad, pad, pad, pad)
            background = Ui.rounded(this@PlayerActivity, 0x66000000.toInt(), 24)
            alpha = 0.45f
            contentDescription = "Transmitir"
            isClickable = true
            isFocusable = false
            setOnClickListener { showTransmit() }
        }
        if (isTv) castBtn.visibility = View.GONE
        // 48dp tap target, top-right; stays clear of the bottom info logo.
        root.addView(castBtn, FrameLayout.LayoutParams(dp(48), dp(48), Gravity.TOP or Gravity.END).apply {
            setMargins(0, dp(20), dp(16), 0)
        })

        // Channel side panel
        panel = RecyclerView(this).apply {
            layoutManager = LinearLayoutManager(this@PlayerActivity)
            adapter = PanelAdapter()
            setBackgroundColor(if (Pal.hc) Color.BLACK else 0xF00E1726.toInt())
            setPadding(dp(10), dp(16), dp(10), dp(16)); clipToPadding = false
            visibility = View.GONE
        }
        val pw = (dp(340) * Prefs.fontScale).toInt().coerceAtMost((resources.displayMetrics.widthPixels * 0.8f).toInt())
        root.addView(panel, FrameLayout.LayoutParams(pw, -1, Gravity.START))

        // Phone gestures: tap = info/buttons, swipe up/down = change channel
        val gd = GestureDetector(this, object : GestureDetector.SimpleOnGestureListener() {
            override fun onDown(e: MotionEvent) = true
            override fun onSingleTapConfirmed(e: MotionEvent): Boolean {
                if (panel.visibility == View.VISIBLE) { hidePanel(); return true }
                if (info.visibility == View.VISIBLE) { info.visibility = View.GONE; dimCast() } else showInfo(8000)
                return true
            }
            override fun onFling(e1: MotionEvent?, e2: MotionEvent, vx: Float, vy: Float): Boolean {
                val dy = e2.y - (e1?.y ?: e2.y); val dx = e2.x - (e1?.x ?: e2.x)
                if (abs(dy) > dp(80) && abs(dy) > abs(dx) * 1.5f) { zap(if (dy < 0) 1 else -1); return true }
                if (dx > dp(100) && abs(dx) > abs(dy) * 1.5f) { showPanel(); return true }
                return false
            }
        })
        playerView.setOnTouchListener { _, ev -> gd.onTouchEvent(ev) }
        setContentView(root)
    }

    private fun buildButtons(): View {
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        fun add(label: String, desc: String, f: () -> Unit) {
            val b = Ui.button(this, label, 17f) { f() }
            b.contentDescription = desc
            row.addView(b, LinearLayout.LayoutParams(-2, -2).apply { marginEnd = dp(10) })
        }
        add("☰ Canais", "Lista de canais") { showPanel() }
        add("★ Favorito", "Favoritar") { toggleFav() }
        add("🔊 Áudio", "Faixa de áudio") { chooseAudio() }
        add("CC Legenda", "Legendas") { chooseSubtitles() }
        add("⛶ Imagem", "Tamanho da imagem") { chooseAspect() }
        add("⏾ Timer", "Desligar em") { chooseSleep() }
        if (supportsPip()) add("⧉ Janela", "Janela flutuante") { enterPip() }
        return HorizontalScrollView(this).apply { addView(row); isHorizontalScrollBarEnabled = false }
    }

    private fun hideSystemUi() {
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
            or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) { super.onWindowFocusChanged(hasFocus); if (hasFocus) hideSystemUi() }

    private fun resizeFor(m: Int) = when (m) {
        1 -> AspectRatioFrameLayout.RESIZE_MODE_FILL
        2 -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
        else -> AspectRatioFrameLayout.RESIZE_MODE_FIT
    }

    // ---------------- player ----------------
    private fun initPlayer() {
        val rf = DefaultRenderersFactory(this).setEnableDecoderFallback(true)
        val lc = DefaultLoadControl.Builder()
            .setBufferDurationsMs(10_000, 25_000, 1_000, 2_000)
            .setPrioritizeTimeOverSizeThresholds(true)
            .build()
        val p = ExoPlayer.Builder(this, rf).setLoadControl(lc).build()
        p.setAudioAttributes(androidx.media3.common.AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA).setContentType(C.AUDIO_CONTENT_TYPE_MOVIE).build(), true)
        p.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(state: Int) {
                spinner.visibility = if (state == Player.STATE_BUFFERING || state == Player.STATE_IDLE && errorBox.visibility != View.VISIBLE) View.VISIBLE else View.GONE
                if (state == Player.STATE_READY) {
                    retries = 0; autoSkips = 0; errorBox.visibility = View.GONE
                    current?.let { Repo.dead.remove(it.key) }; updateInfo()
                }
                if (state == Player.STATE_ENDED) { // live stream ended unexpectedly: reconnect
                    scheduleRetry("A transmissão parou.")
                }
            }
            override fun onPlayerError(error: PlaybackException) = handleError(error)
            override fun onVideoSizeChanged(videoSize: VideoSize) { updateInfo(); updatePipParams() }
            override fun onTracksChanged(tracks: Tracks) { updateInfo(); updateAudioArt(tracks) }
        })
        playerView.player = p
        player = p
    }

    private fun activeUrl(ch: Channel): String =
        if (urlIdx <= 0 || urlIdx - 1 >= ch.fallbackUrls.size) ch.url else ch.fallbackUrls[urlIdx - 1]

    private fun tryNextFallback(cur: Channel): Boolean {
        if (urlIdx < cur.fallbackUrls.size) {
            urlIdx++; retries = 0; forceHls = false
            flash("Tentando sinal alternativo…")
            tune(cur, isRetry = true)
            return true
        }
        return false
    }

    private fun tune(ch: Channel, isRetry: Boolean = false) {
        val p = player ?: return
        if (!isRetry) { retries = 0; urlIdx = 0; forceHls = false; zapDir = 0 }
        current = ch
        audioArt.visibility = View.GONE
        // 1.4.4: in "Todos os canais" every playable catalog channel is already in [list]; skip the 300k scan.
        val inAll = (cat == MainActivity.CAT_ALL || cat.isEmpty()) && !ch.isWorld && !ch.isYouTube
        if (!inAll && list.none { it.key == ch.key }) {
            list = if (ch.isWorld) playable(World.cachedChannels(World.codeFromListId(ch.listId))).ifEmpty { listOf(ch) }
            else Repo.playableChannels()
            if (!ch.isWorld) cat = MainActivity.CAT_ALL
        }
        Repo.addRecent(ch)
        errorBox.visibility = View.GONE
        spinner.visibility = View.VISIBLE

        val playUrl = activeUrl(ch)
        val ua = ch.userAgent.ifBlank { Net.DEFAULT_UA }
        val headers = HashMap<String, String>()
        if (ch.referrer.isNotBlank()) { headers["Referer"] = ch.referrer; runCatching { val u = Uri.parse(ch.referrer); headers["Origin"] = "${u.scheme}://${u.host}" } }
        val http = DefaultHttpDataSource.Factory()
            .setUserAgent(ua)
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(10000).setReadTimeoutMs(15000)
            .setDefaultRequestProperties(headers)
        val msf = DefaultMediaSourceFactory(this).setDataSourceFactory(http)
        val path = Uri.parse(playUrl).path?.lowercase(Locale.ROOT) ?: ""
        val mime = when {
            forceHls || path.endsWith(".m3u8") || path.endsWith(".m3u") || playUrl.contains(".m3u8", true) -> MimeTypes.APPLICATION_M3U8
            path.endsWith(".mpd") -> MimeTypes.APPLICATION_MPD
            else -> null
        }
        val item = MediaItem.Builder().setUri(playUrl).apply { if (mime != null) setMimeType(mime) }
            .setLiveConfiguration(MediaItem.LiveConfiguration.Builder().setMaxPlaybackSpeed(1.02f).build())
            .build()
        p.setMediaSource(msf.createMediaSource(item))
        p.prepare()
        p.playWhenReady = true
        playerView.resizeMode = resizeFor(Prefs.aspectMode)
        showInfo(5000)
    }

    private fun handleError(e: PlaybackException) {
        val p = player ?: return
        if (e.errorCode == PlaybackException.ERROR_CODE_BEHIND_LIVE_WINDOW) {
            p.seekToDefaultPosition(); p.prepare(); return
        }
        val unsupported = e.errorCode == PlaybackException.ERROR_CODE_PARSING_CONTAINER_UNSUPPORTED ||
            e.errorCode == PlaybackException.ERROR_CODE_PARSING_CONTAINER_MALFORMED
        val cur = current ?: return
        if (unsupported && !forceHls && !activeUrl(cur).contains(".m3u8", true)) {
            forceHls = true; tune(cur, true); return // many IPTV links are HLS without the .m3u8 extension
        }
        // Decoder-init failures are often transient on TV boxes (codec busy while zapping) -> retried like network errors.
        val permanent = e.errorCode == PlaybackException.ERROR_CODE_DECODING_FORMAT_UNSUPPORTED ||
            e.errorCode == PlaybackException.ERROR_CODE_DECODING_FORMAT_EXCEEDS_CAPABILITIES ||
            e.errorCode == PlaybackException.ERROR_CODE_IO_FILE_NOT_FOUND ||
            (e.cause as? HttpDataSource.InvalidResponseCodeException)?.responseCode in setOf(401, 403, 404, 410)
        val msg = friendlyError(e)
        if (permanent) {
            if (tryNextFallback(cur)) return
            showError(msg)
        } else {
            scheduleRetry(msg)
        }
    }

    private fun scheduleRetry(msg: String) {
        val cur = current ?: return
        val maxRetries = when {
            zapDir != 0 -> 1
            urlIdx < cur.fallbackUrls.size -> 1
            else -> 5
        }
        if (retries >= maxRetries) {
            if (tryNextFallback(cur)) return
            showError(msg)
            return
        }
        retries++
        spinner.visibility = View.VISIBLE
        flash("Reconectando… ($retries de 5)")
        handler.removeCallbacksAndMessages(RETRY_TOKEN)
        handler.postAtTime({ if (current?.key == cur.key) tune(cur, true) }, RETRY_TOKEN, android.os.SystemClock.uptimeMillis() + 1500L * retries)
    }

    private fun showError(msg: String) {
        val cur = current
        if (zapDir != 0 && cur != null && autoSkips < list.size) {
            Repo.dead.add(cur.key); autoSkips++
            flash("“${cur.name}” está fora do ar — pulando…")
            val dir = zapDir
            handler.postDelayed({ if (current?.key == cur.key) zap(dir) }, 1200)
            return
        }
        spinner.visibility = View.GONE
        errorText.text = "Não foi possível tocar “${current?.name ?: ""}”.\n\n$msg"
        errorBox.visibility = View.VISIBLE
        ((errorBox.getChildAt(1) as? ViewGroup)?.getChildAt(0))?.requestFocus()
    }

    private fun friendlyError(e: PlaybackException): String {
        val http = generateSequence(e.cause) { it.cause }.filterIsInstance<HttpDataSource.InvalidResponseCodeException>().firstOrNull()
        if (http != null) return when (http.responseCode) {
            401, 403 -> "O servidor recusou o acesso (erro ${http.responseCode}). O link pode ter expirado ou exigir assinatura."
            404, 410 -> "O canal não foi encontrado no servidor (erro ${http.responseCode}). Ele pode ter saído do ar."
            else -> "O servidor do canal respondeu com erro ${http.responseCode}."
        }
        return when (e.errorCode) {
            PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED -> "Sem conexão com o canal. Verifique sua internet."
            PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT -> "O canal demorou demais para responder."
            PlaybackException.ERROR_CODE_PARSING_CONTAINER_UNSUPPORTED, PlaybackException.ERROR_CODE_PARSING_MANIFEST_UNSUPPORTED,
            PlaybackException.ERROR_CODE_PARSING_CONTAINER_MALFORMED, PlaybackException.ERROR_CODE_PARSING_MANIFEST_MALFORMED ->
                "Este link não parece ser um vídeo ao vivo válido."
            PlaybackException.ERROR_CODE_DECODER_INIT_FAILED, PlaybackException.ERROR_CODE_DECODING_FORMAT_UNSUPPORTED,
            PlaybackException.ERROR_CODE_DECODING_FORMAT_EXCEEDS_CAPABILITIES -> "Este aparelho não consegue tocar o formato deste canal."
            PlaybackException.ERROR_CODE_IO_CLEARTEXT_NOT_PERMITTED -> "Conexão não permitida pelo aparelho."
            else -> "A transmissão falhou (${e.errorCodeName.removePrefix("ERROR_CODE_").lowercase()})."
        }
    }

    private fun updateAudioArt(tracks: Tracks) {
        val ch = current ?: return
        val audioOnly = !tracks.isEmpty && !tracks.containsType(C.TRACK_TYPE_VIDEO) && tracks.containsType(C.TRACK_TYPE_AUDIO)
        audioArt.visibility = if (audioOnly) View.VISIBLE else View.GONE
        if (audioOnly) {
            audioArtName.text = ch.name
            audioArtImg.setImageDrawable(LetterDrawable.forName(ch.name))
            ImageLoader.load(ch.logo, audioArtImg) {}
        }
    }

    // ---------------- overlay / info ----------------
    private fun showInfo(ms: Long) {
        updateInfo()
        info.visibility = View.VISIBLE
        brightenCast()
        handler.removeCallbacks(hideInfo)
        if (ms > 0) handler.postDelayed(hideInfo, ms)
    }

    private fun brightenCast() {
        if (isTv || !::castBtn.isInitialized || castBtn.visibility != View.VISIBLE) return
        castBtn.animate().alpha(1f).setDuration(180).start()
    }

    private fun dimCast() {
        if (isTv || !::castBtn.isInitialized || castBtn.visibility != View.VISIBLE) return
        castBtn.animate().alpha(0.45f).setDuration(280).start()
    }

    private fun updateInfo() {
        val ch = current ?: return
        val fav = if (Repo.isFav(ch)) "  ★" else ""
        infoTitle.text = "${ch.number}  ${ch.name}$fav"
        infoLogo.setImageDrawable(LetterDrawable.forName(ch.name))
        ImageLoader.load(ch.logo, infoLogo) {}
        val (now, next) = Repo.epg?.nowNext(ch) ?: (null to null)
        val f = MainActivity.hhmm
        if (now != null) {
            infoNow.text = "Agora: ${f.format(now.start)}–${f.format(now.stop)}  ${now.title}"
            infoProgress.visibility = View.VISIBLE
            infoProgress.progress = (((System.currentTimeMillis() - now.start) * 1000) / (now.stop - now.start).coerceAtLeast(1)).toInt()
        } else {
            infoNow.text = if (ch.group.isNotBlank()) ch.group else "Ao vivo"
            infoProgress.visibility = View.GONE
        }
        infoNext.text = next?.let { "Depois: ${f.format(it.start)}  ${it.title}" } ?: ""
        infoNext.visibility = if (next == null) View.GONE else View.VISIBLE
        val parts = ArrayList<String>()
        player?.videoSize?.let { if (it.height > 0) parts.add("${it.height}p") }
        if (sleepAt > 0) parts.add("Desliga em ${((sleepAt - System.currentTimeMillis()) / 60000 + 1)} min")
        parts.add(if (isTv) "▲▼ trocar canal · OK opções · ◀ lista de canais" else "Deslize ▲▼ para trocar de canal")
        infoExtra.text = parts.joinToString("   ·   ")
    }

    private fun flash(s: String) {
        toastBox.text = s; toastBox.visibility = View.VISIBLE
        handler.removeCallbacks(hideToast); handler.postDelayed(hideToast, 2500)
    }

    // ---------------- actions ----------------
    /** Next channel in [delta] direction, skipping locked channels and channels found dead this session. */
    private fun zap(delta: Int) {
        if (list.isEmpty()) return
        val idx = list.indexOfFirst { it.key == current?.key }.coerceAtLeast(0)
        for (step in 1..list.size) {
            val c = list[((idx + delta * step) % list.size + list.size) % list.size]
            if (c.key == current?.key) break
            if (Lock.blocks(c) || c.key in Repo.dead) continue
            tune(c); zapDir = delta; return
        }
        flash("Nenhum outro canal disponível")
    }

    private fun tuneGuarded(c: Channel) = Lock.guard(this, c) { if (c.isYouTube) Yt.open(this, c) else tune(c) }

    /** YouTube entries are not played by ExoPlayer (they open in the YouTube app / official embed). */
    /** 1.4.2: keeps the same list object when nothing is a YouTube entry, so a 300k catalog is not copied on the UI thread. */
    private fun playable(l: List<Channel>) = if (l.none { it.isYouTube }) l else l.filter { !it.isYouTube }

    private fun toggleFav() {
        val c = current ?: return
        val now = Repo.toggleFav(c)
        flash(if (now) "★ Adicionado aos favoritos" else "Removido dos favoritos"); updateInfo()
    }

    private fun showOptions() {
        val opts = listOf("Lista de canais", if (current?.let { Repo.isFav(it) } == true) "Tirar dos favoritos" else "Adicionar aos favoritos",
            "Faixa de áudio", "Legendas", "Tamanho da imagem", "Desligar em… (timer)", "Informações do programa", "Guia de programação") +
            (if (Ui.isTv(this)) emptyList() else listOf("📡 Transmitir"))
        Ui.menu(this, current?.name ?: "Opções", opts) {
            when (it) { 0 -> showPanel(); 1 -> toggleFav(); 2 -> chooseAudio(); 3 -> chooseSubtitles(); 4 -> chooseAspect(); 5 -> chooseSleep(); 6 -> showInfo(10000)
                7 -> startActivity(Intent(this, GuideActivity::class.java).putExtra("cat", cat))
                8 -> showTransmit() }
        }
    }

    private fun showTransmit() {
        val c = current ?: return
        Cast.showMenu(this, c) { player?.pause() }
    }

    private data class TrackOpt(val label: String, val group: Tracks.Group?, val index: Int)

    private fun tracksOf(type: Int): List<TrackOpt> {
        val p = player ?: return emptyList()
        val out = ArrayList<TrackOpt>()
        var n = 1
        for (g in p.currentTracks.groups) {
            if (g.type != type) continue
            for (i in 0 until g.length) {
                if (!g.isTrackSupported(i)) continue
                val f = g.getTrackFormat(i)
                val lang = f.language?.let { Locale.forLanguageTag(it).getDisplayLanguage(Locale("pt", "BR")).replaceFirstChar { c -> c.uppercase() } }
                val extra = if (type == C.TRACK_TYPE_AUDIO && f.channelCount > 0) when (f.channelCount) { 1 -> " (mono)"; 2 -> " (estéreo)"; 6 -> " (5.1)"; else -> " (${f.channelCount} canais)" } else ""
                val sel = if (g.isTrackSelected(i)) "  ✓" else ""
                out.add(TrackOpt((f.label ?: lang ?: "Faixa $n") + extra + sel, g, i)); n++
            }
        }
        return out
    }

    private fun chooseAudio() {
        val t = tracksOf(C.TRACK_TYPE_AUDIO)
        if (t.isEmpty()) { flash("Este canal tem só uma faixa de áudio"); return }
        Ui.menu(this, "Faixa de áudio", t.map { it.label }) { i ->
            val o = t[i]; val p = player ?: return@menu
            p.trackSelectionParameters = p.trackSelectionParameters.buildUpon()
                .setOverrideForType(TrackSelectionOverride(o.group!!.mediaTrackGroup, o.index)).build()
        }
    }

    private fun chooseSubtitles() {
        val t = tracksOf(C.TRACK_TYPE_TEXT)
        val p = player ?: return
        val disabled = p.trackSelectionParameters.disabledTrackTypes.contains(C.TRACK_TYPE_TEXT)
        val labels = listOf("Desligadas" + if (disabled) "  ✓" else "") + t.map { it.label } + listOf("Tamanho da legenda…")
        Ui.menu(this, if (t.isEmpty()) "Legendas (nenhuma neste canal agora)" else "Legendas", labels) { i ->
            when {
                i == 0 -> p.trackSelectionParameters = p.trackSelectionParameters.buildUpon().setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true).build()
                i == labels.size - 1 -> chooseSubtitleSize()
                else -> { val o = t[i - 1]
                    p.trackSelectionParameters = p.trackSelectionParameters.buildUpon().setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                        .setOverrideForType(TrackSelectionOverride(o.group!!.mediaTrackGroup, o.index)).build() }
            }
        }
    }

    private fun chooseSubtitleSize() {
        Ui.menu(this, "Tamanho da legenda", listOf("Pequena", "Normal", "Grande", "Enorme"), Prefs.subtitleSize) {
            Prefs.subtitleSize = it; playerView.subtitleView?.setFractionalTextSize(Prefs.subtitleFraction)
        }
    }

    private fun chooseAspect() {
        Ui.menu(this, "Tamanho da imagem", listOf("Ajustar à tela (sem cortar)", "Esticar (preencher tudo)", "Zoom (cortar bordas)"), Prefs.aspectMode) {
            Prefs.aspectMode = it; playerView.resizeMode = resizeFor(it)
        }
    }

    private fun chooseSleep() {
        val mins = listOf(0, 15, 30, 45, 60, 90, 120)
        val labels = listOf("Desligado", "15 minutos", "30 minutos", "45 minutos", "1 hora", "1 hora e meia", "2 horas")
        Ui.menu(this, "Desligar em…", labels) { i ->
            handler.removeCallbacks(sleepRunnable)
            if (mins[i] == 0) { sleepAt = 0; flash("Timer desligado") }
            else { sleepAt = System.currentTimeMillis() + mins[i] * 60_000L; handler.postDelayed(sleepRunnable, mins[i] * 60_000L); flash("O Tela vai desligar em ${labels[i]}") }
        }
    }

    // ---------------- channel panel ----------------
    private fun showPanel() {
        info.visibility = View.GONE
        panel.adapter?.notifyDataSetChanged()
        panel.visibility = View.VISIBLE
        val idx = list.indexOfFirst { it.key == current?.key }.coerceAtLeast(0)
        (panel.layoutManager as LinearLayoutManager).scrollToPositionWithOffset(idx, dp(120))
        panel.post { panel.findViewHolderForAdapterPosition(idx)?.itemView?.requestFocus() ?: panel.getChildAt(0)?.requestFocus() }
    }
    private fun hidePanel() { panel.visibility = View.GONE; playerView.requestFocus() }

    inner class PanelAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
        override fun getItemCount() = list.size
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
            val t = Ui.button(this@PlayerActivity, "", 18f) {}
            t.maxLines = 2; t.ellipsize = TextUtils.TruncateAt.END
            t.layoutParams = RecyclerView.LayoutParams(-1, -2).apply { setMargins(0, dp(4), 0, dp(4)) }
            return object : RecyclerView.ViewHolder(t) {}
        }
        override fun onBindViewHolder(h: RecyclerView.ViewHolder, pos: Int) {
            val c = list[pos]; val t = h.itemView as TextView
            val playing = c.key == current?.key
            t.text = "${c.number}   ${c.name}" + if (Repo.isFav(c)) "  ★" else ""
            t.background = Ui.focusBg(this@PlayerActivity, Pal.surface2, 14, selected = playing)
            t.text = (if (Lock.isLocked(c)) "🔒 " else "") + t.text
            t.setOnClickListener { hidePanel(); if (!playing) tuneGuarded(c) }
        }
    }

    // ---------------- keys ----------------
    private val digitTimeout = Runnable {
        val n = digits.toIntOrNull(); digits = ""; numberBox.visibility = View.GONE
        val ch = n?.let { Repo.byNumber(it) }
        if (ch != null) tuneGuarded(ch) else if (n != null) flash("Canal $n não existe")
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN && panel.visibility != View.VISIBLE && errorBox.visibility != View.VISIBLE) {
            if (handleKey(event.keyCode, event)) return true
        }
        if (event.action == KeyEvent.ACTION_DOWN && event.keyCode == KeyEvent.KEYCODE_BACK && panel.visibility == View.VISIBLE) {
            hidePanel(); return true
        }
        if (event.action == KeyEvent.ACTION_DOWN && errorBox.visibility == View.VISIBLE) {
            when (event.keyCode) {
                KeyEvent.KEYCODE_CHANNEL_UP, KeyEvent.KEYCODE_PAGE_UP -> { zap(1); return true }
                KeyEvent.KEYCODE_CHANNEL_DOWN, KeyEvent.KEYCODE_PAGE_DOWN -> { zap(-1); return true }
            }
        }
        return super.dispatchKeyEvent(event)
    }

    private fun handleKey(code: Int, ev: KeyEvent): Boolean {
        // When the phone button row has focus, let focus navigation work.
        if (info.visibility == View.VISIBLE && buttonsRow.visibility == View.VISIBLE && buttonsRow.hasFocus() &&
            code in listOf(KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_DPAD_RIGHT, KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER)) return false
        when (code) {
            KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_CHANNEL_UP, KeyEvent.KEYCODE_PAGE_UP -> { zap(1); return true }
            KeyEvent.KEYCODE_DPAD_DOWN, KeyEvent.KEYCODE_CHANNEL_DOWN, KeyEvent.KEYCODE_PAGE_DOWN -> { zap(-1); return true }
            KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_NUMPAD_ENTER -> {
                if (digits.isNotEmpty()) { handler.removeCallbacks(digitTimeout); digitTimeout.run(); return true }
                if (ev.repeatCount == 0) showOptions(); return true
            }
            KeyEvent.KEYCODE_MENU, KeyEvent.KEYCODE_SETTINGS -> { showOptions(); return true }
            KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_TV_INPUT -> { showPanel(); return true }
            KeyEvent.KEYCODE_GUIDE -> { startActivity(Intent(this, GuideActivity::class.java).putExtra("cat", cat)); return true }
            KeyEvent.KEYCODE_DPAD_RIGHT, KeyEvent.KEYCODE_INFO -> { showInfo(8000); return true }
            KeyEvent.KEYCODE_CAPTIONS -> { chooseSubtitles(); return true }
            KeyEvent.KEYCODE_MEDIA_AUDIO_TRACK -> { chooseAudio(); return true }
            KeyEvent.KEYCODE_PROG_RED -> { toggleFav(); return true }
            KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE, KeyEvent.KEYCODE_MEDIA_PAUSE, KeyEvent.KEYCODE_MEDIA_PLAY -> {
                player?.let { if (it.isPlaying) it.pause() else { it.seekToDefaultPosition(); it.play() } }; return true
            }
            KeyEvent.KEYCODE_LAST_CHANNEL -> { Repo.recents.getOrNull(1)?.let { Repo.byKey(it) }?.let { tuneGuarded(it) }; return true }
        }
        val d = when (code) { in KeyEvent.KEYCODE_0..KeyEvent.KEYCODE_9 -> code - KeyEvent.KEYCODE_0
            in KeyEvent.KEYCODE_NUMPAD_0..KeyEvent.KEYCODE_NUMPAD_9 -> code - KeyEvent.KEYCODE_NUMPAD_0; else -> -1 }
        if (d >= 0) {
            if (digits.length < 4) digits += d
            numberBox.text = digits; numberBox.visibility = View.VISIBLE
            handler.removeCallbacks(digitTimeout); handler.postDelayed(digitTimeout, 2000)
            return true
        }
        return false
    }

    // ---------------- picture in picture ----------------
    private fun supportsPip() = !isTv && Build.VERSION.SDK_INT >= 26 &&
        packageManager.hasSystemFeature(android.content.pm.PackageManager.FEATURE_PICTURE_IN_PICTURE)

    private fun pipParams(): PictureInPictureParams? {
        if (Build.VERSION.SDK_INT < 26) return null
        val vs = player?.videoSize
        val r = if (vs != null && vs.width > 0 && vs.height > 0) Rational(vs.width, vs.height) else Rational(16, 9)
        val clamped = when { r.toFloat() > 2.39f -> Rational(239, 100); r.toFloat() < 0.42f -> Rational(42, 100); else -> r }
        val b = PictureInPictureParams.Builder().setAspectRatio(clamped)
        if (Build.VERSION.SDK_INT >= 31) b.setAutoEnterEnabled(true).setSeamlessResizeEnabled(true)
        return b.build()
    }

    private fun updatePipParams() { if (supportsPip()) pipParams()?.let { runCatching { setPictureInPictureParams(it) } } }

    private fun enterPip() {
        if (!supportsPip()) return
        info.visibility = View.GONE; panel.visibility = View.GONE
        if (::castBtn.isInitialized) castBtn.visibility = View.GONE
        pipParams()?.let { runCatching { enterPictureInPictureMode(it) } }
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        if (supportsPip() && Build.VERSION.SDK_INT < 31 && player?.isPlaying == true) enterPip()
    }

    override fun onPictureInPictureModeChanged(isInPictureInPictureMode: Boolean, newConfig: Configuration) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        wasInPip = isInPictureInPictureMode
        if (isInPictureInPictureMode) {
            info.visibility = View.GONE; panel.visibility = View.GONE; errorBox.visibility = View.GONE; toastBox.visibility = View.GONE
            if (::castBtn.isInitialized) castBtn.visibility = View.GONE
        } else if (::castBtn.isInitialized && !isTv) {
            castBtn.visibility = View.VISIBLE
            dimCast()
        }
    }

    override fun onStop() {
        super.onStop()
        val inPip = Build.VERSION.SDK_INT >= 24 && isInPictureInPictureMode
        if (!inPip) {
            player?.pause()
            if (wasInPip) finish() // PiP window was closed
        }
    }

    override fun onStart() {
        super.onStart()
        player?.let { if (!it.isPlaying && current != null && errorBox.visibility != View.VISIBLE) { it.seekToDefaultPosition(); it.play() } }
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        player?.release(); player = null
        super.onDestroy()
    }

    companion object { private val RETRY_TOKEN = Any() }
}
