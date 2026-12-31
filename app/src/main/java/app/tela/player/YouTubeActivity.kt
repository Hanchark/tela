package app.tela.player

import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.LinearLayout

/**
 * "Tocar no Tela" mode for YouTube channels: the official YouTube IFrame embed player in a WebView.
 * No stream extraction and no ad blocking — YouTube's own player decides what plays.
 * If the embed fails (owner disabled embedding, region block, error) we offer the YouTube app.
 */
class YouTubeActivity : BaseActivity() {
    override val fitBars = false
    private lateinit var web: WebView
    private lateinit var overlay: LinearLayout
    private lateinit var msg: android.widget.TextView
    private val handler = Handler(Looper.getMainLooper())
    private var ready = false
    private var playing = false
    private var vid = ""; private var name = ""; private var url = ""

    private val timeout = Runnable { if (!playing) fail(if (ready) "A transmissão não começou a tocar aqui (o player do YouTube deste aparelho pode estar desatualizado)." else "O player do YouTube não respondeu.") }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        vid = intent.getStringExtra("vid").orEmpty().filter { it.isLetterOrDigit() || it == '-' || it == '_' }.take(11)
        name = intent.getStringExtra("name").orEmpty()
        url = intent.getStringExtra("url").orEmpty()
        val root = FrameLayout(this).apply { setBackgroundColor(Color.BLACK) }
        web = WebView(this).apply {
            setBackgroundColor(Color.BLACK)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = false
            webChromeClient = WebChromeClient()
            webViewClient = object : WebViewClient() {}
            addJavascriptInterface(Bridge(), "Tela")
            isFocusable = true; isFocusableInTouchMode = true
        }
        root.addView(web, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))

        overlay = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
            setBackgroundColor(0xEE000000.toInt()); visibility = View.GONE
            setPadding(dp(40), dp(30), dp(40), dp(30))
        }
        msg = Ui.text(this, "", 22f, true).apply { gravity = Gravity.CENTER }
        overlay.addView(msg, Ui.lp().apply { bottomMargin = dp(20) })
        val bApp = Ui.button(this, "▶  Abrir no app do YouTube", 20f) { openApp() }
        val bBack = Ui.button(this, "Voltar", 20f) { finish() }
        overlay.addView(bApp, Ui.lp(ViewGroup.LayoutParams.WRAP_CONTENT).apply { bottomMargin = dp(12) })
        overlay.addView(bBack, Ui.lp(ViewGroup.LayoutParams.WRAP_CONTENT))
        root.addView(overlay, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
        setContentView(root)

        if (vid.length != 11) { fail("Não encontrei a transmissão ao vivo."); return }
        // Official IFrame Player API. A real https origin is given so YouTube receives a referrer.
        val html = """<!doctype html><html><head><meta name="viewport" content="width=device-width,initial-scale=1">
<style>html,body{margin:0;height:100%;background:#000;overflow:hidden}#p{width:100%;height:100%}</style></head>
<body><div id="p"></div><script src="https://www.youtube.com/iframe_api"></script><script>
var player;
function onYouTubeIframeAPIReady(){player=new YT.Player('p',{width:'100%',height:'100%',videoId:'$vid',
 playerVars:{autoplay:1,playsinline:1,rel:0,origin:'https://app.tela.player'},
 events:{onReady:function(e){Tela.ready();e.target.playVideo();},onStateChange:function(e){Tela.state(e.data);},onError:function(e){Tela.error(e.data);}}});}
function toggle(){if(!player)return;var s=player.getPlayerState();if(s==1)player.pauseVideo();else player.playVideo();}
</script></body></html>"""
        web.loadDataWithBaseURL("https://app.tela.player/", html, "text/html", "utf-8", null)
        handler.postDelayed(timeout, 35000)
        Ui.toast(this, "$name — player oficial do YouTube")
    }

    inner class Bridge {
        @JavascriptInterface fun ready() { handler.post { ready = true } }
        /** YT states: 1 playing, 3 buffering. */
        @JavascriptInterface fun state(s: Int) { handler.post { if (s == 1) { playing = true; handler.removeCallbacks(timeout) } } }
        @JavascriptInterface fun error(code: Int) {
            handler.post {
                fail(when (code) {
                    101, 150, 152, 153 -> "Este vídeo não pode ser tocado fora do YouTube (o dono não permite)."
                    100 -> "A transmissão terminou ou foi removida."
                    2 -> "Endereço de vídeo inválido."
                    else -> "O YouTube não conseguiu tocar aqui (erro $code)."
                })
            }
        }
    }

    private fun fail(text: String) {
        handler.removeCallbacks(timeout)
        msg.text = "$text\n\nVocê pode assistir “$name” no app do YouTube."
        overlay.visibility = View.VISIBLE
        overlay.getChildAt(1)?.requestFocus()
    }

    private fun openApp() {
        val ch = Channel(name, url.ifBlank { Yt.watchUrl(vid) })
        Yt.openInApp(this, ch, LiveInfo(true, vid))
        finish()
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        if (overlay.visibility != View.VISIBLE) when (keyCode) {
            KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE, KeyEvent.KEYCODE_MEDIA_PLAY, KeyEvent.KEYCODE_MEDIA_PAUSE -> {
                web.evaluateJavascript("toggle()", null); return true
            }
            KeyEvent.KEYCODE_MENU -> { fail("Opções"); return true }
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onPause() { super.onPause(); web.onPause() }
    override fun onResume() { super.onResume(); web.onResume() }
    override fun onDestroy() { handler.removeCallbacksAndMessages(null); web.destroy(); super.onDestroy() }
}
