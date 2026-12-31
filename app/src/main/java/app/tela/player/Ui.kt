package app.tela.player

import android.app.Activity
import android.app.Dialog
import android.app.UiModeManager
import android.content.Context
import android.content.res.Configuration
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.StateListDrawable
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

/**
 * Colors. Default = cinema/TV dark palette (1.3.0); [hc] = high contrast (black, white, yellow focus), unchanged in spirit.
 */
object Pal {
    val hc get() = Prefs.highContrast
    val bg get() = if (hc) Color.BLACK else 0xFF0A0E15.toInt()
    val bg2 get() = if (hc) Color.BLACK else 0xFF0C111B.toInt()
    val surface get() = if (hc) Color.BLACK else 0xFF151C29.toInt()
    val surface2 get() = if (hc) 0xFF1A1A1A.toInt() else 0xFF1A2333.toInt()
    val focusFill get() = if (hc) 0xFF333300.toInt() else 0xFF222D42.toInt()
    val text get() = if (hc) Color.WHITE else 0xFFF4F7FB.toInt()
    val textDim get() = if (hc) Color.WHITE else 0xFF9AA8BD.toInt()
    val accent get() = if (hc) 0xFFFFD600.toInt() else 0xFFF58220.toInt()
    val accent2 get() = if (hc) 0xFFFFD600.toInt() else 0xFFFF9436.toInt()
    /** Text drawn on top of [accent] (selected category pill). */
    val onAccent get() = if (hc) Color.BLACK else 0xFF1A0D00.toInt()
    val teal get() = if (hc) Color.WHITE else 0xFF38A3A5.toInt()
    val live get() = if (hc) 0xFFE00000.toInt() else 0xFFE5252F.toInt()
    val warn get() = if (hc) 0xFFFFD600.toInt() else 0xFFFF8080.toInt()
    val focus get() = if (hc) 0xFFFFD600.toInt() else 0xFFFF9436.toInt()
    val border get() = if (hc) Color.WHITE else 0xFF243045.toInt()
    val strokeDp get() = if (hc) 2 else 1
    val focusStrokeDp get() = if (hc) 6 else 3
}

fun Context.dp(v: Int): Int = (v * resources.displayMetrics.density + 0.5f).toInt()
fun Context.dpf(v: Float): Float = v * resources.displayMetrics.density

object Ui {
    fun isTv(c: Context): Boolean {
        val um = c.getSystemService(Context.UI_MODE_SERVICE) as UiModeManager
        return um.currentModeType == Configuration.UI_MODE_TYPE_TELEVISION ||
            c.packageManager.hasSystemFeature("android.software.leanback") &&
            !c.packageManager.hasSystemFeature("android.hardware.touchscreen")
    }

    fun rounded(c: Context, fill: Int, radiusDp: Int, strokeDp: Int = 0, stroke: Int = 0) = GradientDrawable().apply {
        setColor(fill); cornerRadius = c.dpf(radiusDp.toFloat())
        if (strokeDp > 0) setStroke(c.dp(strokeDp), stroke)
    }

    /** Background with an unmistakable focus ring (thicker + yellow in high contrast) and a thin border at rest. */
    fun focusBg(c: Context, fill: Int = Pal.surface2, radiusDp: Int = 14, selected: Boolean = false): Drawable {
        val sl = StateListDrawable()
        val ring = rounded(c, if (selected) Pal.accent else Pal.focusFill, radiusDp, Pal.focusStrokeDp, if (selected) (if (Pal.hc) Color.WHITE else Pal.text) else Pal.focus)
        sl.addState(intArrayOf(android.R.attr.state_focused), ring)
        sl.addState(intArrayOf(android.R.attr.state_pressed), rounded(c, if (selected) Pal.accent2 else Pal.focusFill, radiusDp, Pal.strokeDp, Pal.focus))
        sl.addState(intArrayOf(), if (selected) rounded(c, Pal.accent, radiusDp)
            else rounded(c, fill, radiusDp, Pal.strokeDp, Pal.border))
        return sl
    }

    /** Pill-shaped chip text colors: dark text on the filled accent pill, light text otherwise. */
    fun chipColors(selected: Boolean) = android.content.res.ColorStateList(
        arrayOf(intArrayOf()), intArrayOf(if (selected) Pal.onAccent else Pal.text))

    /** Applies the system-bar insets as padding (Android 15+ draws apps edge-to-edge). */
    fun fitSystemBars(v: View) {
        if (android.os.Build.VERSION.SDK_INT < 35) return
        val l = v.paddingLeft; val t = v.paddingTop; val r = v.paddingRight; val b = v.paddingBottom
        v.setOnApplyWindowInsetsListener { view, ins ->
            val i = ins.getInsets(android.view.WindowInsets.Type.systemBars() or android.view.WindowInsets.Type.displayCutout())
            val ime = ins.getInsets(android.view.WindowInsets.Type.ime())
            view.setPadding(l + i.left, t + i.top, r + i.right, b + maxOf(i.bottom, ime.bottom))
            ins
        }
        v.requestApplyInsets()
    }

    fun focusScale(v: View, scale: Float = 1.05f) {
        val prev = v.onFocusChangeListener
        val rest = v.elevation
        v.setOnFocusChangeListener { view, has ->
            prev?.onFocusChange(view, has)
            view.animate().scaleX(if (has) scale else 1f).scaleY(if (has) scale else 1f).setDuration(120).start()
            if (has) view.elevation = view.context.dpf(8f) else view.elevation = rest
        }
    }

    fun text(c: Context, s: CharSequence, sp: Float = 18f, bold: Boolean = false, color: Int = Pal.text) = TextView(c).apply {
        text = s; setTextSize(TypedValue.COMPLEX_UNIT_SP, sp); setTextColor(color)
        if (bold) typeface = Typeface.DEFAULT_BOLD
    }

    /** Medium-weight sans (cleaner than plain bold for card titles). */
    val medium: Typeface by lazy { Typeface.create("sans-serif-medium", Typeface.NORMAL) }

    fun button(c: Context, s: CharSequence, sp: Float = 18f, selected: Boolean = false, onClick: (View) -> Unit) = TextView(c).apply {
        text = s; setTextSize(TypedValue.COMPLEX_UNIT_SP, sp); setTextColor(if (selected) Pal.onAccent else Pal.text)
        typeface = Typeface.DEFAULT_BOLD
        gravity = Gravity.CENTER_VERTICAL
        minHeight = c.dp(56); minimumHeight = c.dp(56)
        setPadding(c.dp(20), c.dp(10), c.dp(20), c.dp(10))
        background = focusBg(c, selected = selected)
        isFocusable = true; isClickable = true
        setOnClickListener(onClick)
        focusScale(this, 1.03f)
    }

    fun lp(w: Int = ViewGroup.LayoutParams.MATCH_PARENT, h: Int = ViewGroup.LayoutParams.WRAP_CONTENT, weight: Float = 0f) =
        LinearLayout.LayoutParams(w, h, weight)

    /** Big, focus-friendly choice dialog. */
    fun menu(a: Activity, title: String, options: List<String>, selected: Int = -1, focus: Int = -1, onPick: (Int) -> Unit): Dialog {
        val d = Dialog(a)
        d.requestWindowFeature(Window.FEATURE_NO_TITLE)
        val box = LinearLayout(a).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(a.dp(20), a.dp(20), a.dp(20), a.dp(20))
            background = rounded(a, Pal.surface, 22, if (Pal.hc) 3 else 1, Pal.border)
        }
        box.addView(text(a, title, 22f, true).apply { setPadding(a.dp(6), 0, 0, a.dp(14)) })
        val listBox = LinearLayout(a).apply { orientation = LinearLayout.VERTICAL }
        var focusTarget: View? = null
        options.forEachIndexed { i, o ->
            val label = if (i == selected) "✓  $o" else o
            val b = button(a, label, 20f, selected = i == selected) { d.dismiss(); onPick(i) }
            if (i == selected) b.setTextColor(Pal.onAccent)
            listBox.addView(b, lp().apply { bottomMargin = a.dp(8) })
            if (i == focus || (focus < 0 && i == selected) || (focusTarget == null && i == 0)) focusTarget = b
        }
        box.addView(ScrollView(a).apply { addView(listBox); isFillViewport = true }, lp())
        d.setContentView(box)
        d.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        d.window?.setLayout((a.resources.displayMetrics.widthPixels * if (a.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) 0.5f else 0.9f).toInt(), ViewGroup.LayoutParams.WRAP_CONTENT)
        d.show()
        focusTarget?.requestFocus()
        return d
    }

    /** Non-blocking "please wait" box; BACK cancels it. */
    fun waitDialog(a: Activity, msg: String): Dialog {
        val d = Dialog(a)
        d.requestWindowFeature(Window.FEATURE_NO_TITLE)
        val box = LinearLayout(a).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = android.view.Gravity.CENTER_VERTICAL
            setPadding(a.dp(24), a.dp(22), a.dp(24), a.dp(22))
            background = rounded(a, Pal.surface, 22, if (Pal.hc) 3 else 1, Pal.border)
        }
        box.addView(android.widget.ProgressBar(a), lp(a.dp(48), a.dp(48)))
        box.addView(text(a, msg, 20f, true).apply { setPadding(a.dp(16), 0, 0, 0) }, lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        d.setContentView(box)
        d.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        d.window?.setLayout((a.resources.displayMetrics.widthPixels * if (a.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) 0.55f else 0.9f).toInt(), ViewGroup.LayoutParams.WRAP_CONTENT)
        d.show()
        return d
    }

    fun confirm(a: Activity, title: String, yes: String, onYes: () -> Unit) =
        menu(a, title, listOf(yes, "Cancelar")) { if (it == 0) onYes() }

    fun toast(c: Context, s: String) = android.widget.Toast.makeText(c, s, android.widget.Toast.LENGTH_LONG).show()
}

/**
 * Monogram avatar used when a channel has no logo (or while it loads): soft diagonal gradient,
 * thin translucent ring and clean medium-weight initials. High contrast: black disc, white ring, white letters.
 */
class LetterDrawable(private val label: String, private val top: Int, private val bottom: Int) : Drawable() {
    private val bgP = Paint(Paint.ANTI_ALIAS_FLAG)
    private val ringP = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE; textAlign = Paint.Align.CENTER
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        letterSpacing = 0.04f
    }
    private val hc = Prefs.highContrast
    override fun draw(canvas: Canvas) {
        val b = bounds
        val r = minOf(b.width(), b.height()) / 2f
        val cx = b.exactCenterX(); val cy = b.exactCenterY()
        if (hc) {
            bgP.shader = null; bgP.color = Color.BLACK
        } else {
            bgP.shader = android.graphics.LinearGradient(cx - r, cy - r, cx + r, cy + r, top, bottom, android.graphics.Shader.TileMode.CLAMP)
        }
        canvas.drawCircle(cx, cy, r, bgP)
        val sw = maxOf(1f, r * if (hc) 0.07f else 0.035f)
        ringP.strokeWidth = sw
        ringP.color = if (hc) Color.WHITE else 0x40FFFFFF
        canvas.drawCircle(cx, cy, r - sw / 2f, ringP)
        tp.textSize = r * (if (label.length > 1) 0.68f else 0.8f)
        tp.setShadowLayer(if (hc) 0f else r * 0.04f, 0f, r * 0.02f, 0x55000000)
        canvas.drawText(label, cx, cy - (tp.descent() + tp.ascent()) / 2, tp)
    }
    override fun setAlpha(alpha: Int) {}
    override fun setColorFilter(colorFilter: ColorFilter?) {}
    @Deprecated("Deprecated in Java") override fun getOpacity() = PixelFormat.TRANSLUCENT

    companion object {
        /** Muted cinema-style pairs (lighter top-left → deeper bottom-right). */
        private val pairs = arrayOf(
            intArrayOf(0xFF3E7CB1.toInt(), 0xFF1F3F66.toInt()),   // steel blue
            intArrayOf(0xFF38A3A5.toInt(), 0xFF1B5A5C.toInt()),   // steel teal
            intArrayOf(0xFFF58220.toInt(), 0xFF9A3F0A.toInt()),   // Tela orange
            intArrayOf(0xFFB0476B.toInt(), 0xFF5E2038.toInt()),   // wine
            intArrayOf(0xFF7A5CC2.toInt(), 0xFF3B2A6E.toInt()),   // violet
            intArrayOf(0xFF4F9A5E.toInt(), 0xFF24502D.toInt()),   // green
            intArrayOf(0xFFC9A227.toInt(), 0xFF6B520C.toInt()),   // gold
            intArrayOf(0xFF5D6B85.toInt(), 0xFF2A3346.toInt()),   // slate
        )
        fun initials(name: String): String {
            val words = name.replace(Regex("[^\\p{L}\\p{N} ]"), " ").trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
            return when {
                words.isEmpty() -> "?"
                words.size == 1 -> words[0].take(2)
                else -> words[0].take(1) + words[1].take(1)
            }.uppercase()
        }
        fun forName(name: String): LetterDrawable {
            val p = pairs[Math.floorMod(name.hashCode(), pairs.size)]
            return LetterDrawable(initials(name), p[0], p[1])
        }
    }
}

/** Thin ring drawn around a round logo (translucent white; solid white in high contrast). */
class RingDrawable(private val strokePx: Float, private val color: Int, private val fill: Int = 0) : Drawable() {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val f = Paint(Paint.ANTI_ALIAS_FLAG)
    override fun draw(canvas: Canvas) {
        val b = bounds; val r = minOf(b.width(), b.height()) / 2f
        if (fill != 0) { f.color = fill; canvas.drawCircle(b.exactCenterX(), b.exactCenterY(), r, f) }
        p.strokeWidth = strokePx; p.color = color
        canvas.drawCircle(b.exactCenterX(), b.exactCenterY(), r - strokePx / 2f, p)
    }
    override fun setAlpha(alpha: Int) {}
    override fun setColorFilter(colorFilter: ColorFilter?) {}
    @Deprecated("Deprecated in Java") override fun getOpacity() = PixelFormat.TRANSLUCENT
}

/** Magnifying-glass icon for the search bar (drawn, so it follows the theme colors). */
class SearchIconDrawable(private val sizePx: Int, private val color: Int) : Drawable() {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND }
    override fun getIntrinsicWidth() = sizePx
    override fun getIntrinsicHeight() = sizePx
    override fun draw(canvas: Canvas) {
        val b = bounds; val s = minOf(b.width(), b.height()).toFloat()
        p.color = color; p.strokeWidth = s * 0.11f
        val r = s * 0.3f; val cx = b.left + s * 0.42f; val cy = b.top + s * 0.42f
        canvas.drawCircle(cx, cy, r, p)
        val d = r * 0.7071f
        canvas.drawLine(cx + d, cy + d, b.left + s * 0.88f, b.top + s * 0.88f, p)
    }
    override fun setAlpha(alpha: Int) {}
    override fun setColorFilter(colorFilter: ColorFilter?) {}
    @Deprecated("Deprecated in Java") override fun getOpacity() = PixelFormat.TRANSLUCENT
}

/** Applies the text-size preference to the whole UI and the theme colors. */
open class BaseActivity : Activity() {
    private var appliedScale = 0f
    private var appliedHc = false

    override fun attachBaseContext(newBase: Context) {
        val cfg = Configuration(newBase.resources.configuration)
        val sys = runCatching {
            android.provider.Settings.System.getFloat(newBase.contentResolver, android.provider.Settings.System.FONT_SCALE)
        }.getOrDefault(1f)
        appliedScale = Prefs.fontScale
        cfg.fontScale = sys * appliedScale
        super.attachBaseContext(newBase.createConfigurationContext(cfg))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        appliedHc = Prefs.highContrast
        window.setBackgroundDrawable(ColorDrawable(Pal.bg))
        window.statusBarColor = Pal.bg
        window.navigationBarColor = Pal.bg
    }

    /** Screens drawn full-bleed (player, YouTube) opt out of the system-bar padding. */
    protected open val fitBars = true

    override fun setContentView(view: View) {
        super.setContentView(view)
        if (fitBars) Ui.fitSystemBars(view)
    }

    override fun onResume() {
        super.onResume()
        if (appliedScale != Prefs.fontScale || appliedHc != Prefs.highContrast) recreate()
    }
}
