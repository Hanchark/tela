package app.tela.player

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.TextUtils
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Grid EPG: channels vertically, time horizontally (paged windows so the remote never has to scroll sideways). */
class GuideActivity : BaseActivity() {
    private val stepMin = 30
    private var windowMin = 180
    private var start = 0L
    private var channels: List<Channel> = emptyList()
    private lateinit var rv: RecyclerView
    private lateinit var header: FrameLayout
    private lateinit var dTitle: TextView
    private lateinit var dTime: TextView
    private lateinit var dDesc: TextView
    private lateinit var empty: TextView
    private var nameW = 0
    private var lineW = 0
    private var rowH = 0
    private var pendingFocus: Pair<Int, Long>? = null   // row, time to focus after a window change
    private val handler = Handler(Looper.getMainLooper())
    private val listener: () -> Unit = { rv.adapter?.notifyDataSetChanged(); updateEmpty() }
    private val dayFmt = SimpleDateFormat("EEEE, dd/MM", Locale("pt", "BR"))
    private val hhmm = SimpleDateFormat("HH:mm", Locale("pt", "BR"))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val cat = intent.getStringExtra("cat") ?: MainActivity.CAT_ALL
        channels = if (cat == MainActivity.CAT_ALL || cat.isEmpty()) Repo.playableChannels()
        else MainActivity.channelsFor(cat).filter { !it.isYouTube }.ifEmpty { Repo.playableChannels() }
        val tv = Ui.isTv(this)
        val land = resources.displayMetrics.widthPixels > resources.displayMetrics.heightPixels
        windowMin = if (land) 180 else 90
        start = floorToStep(System.currentTimeMillis())
        val pad = if (tv) dp(28) else dp(10)
        val sw = resources.displayMetrics.widthPixels - 2 * pad
        nameW = ((if (land) dp(200) else dp(110)) * Prefs.fontScale.coerceAtMost(1.4f)).toInt().coerceAtMost(sw / 3)
        lineW = sw - nameW
        rowH = (dp(66) * Prefs.fontScale).toInt()

        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(pad, if (tv) dp(18) else dp(8), pad, dp(8)) }
        val top = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        top.addView(Ui.text(this, "Guia", 26f, true, Pal.accent), Ui.lp(0, -2, 1f))
        top.addView(Ui.button(this, "◀", 18f) { shift(-1, null) }.apply { contentDescription = "Horário anterior" }, Ui.lp(-2).apply { marginStart = dp(8) })
        top.addView(Ui.button(this, "Agora", 18f) { start = floorToStep(System.currentTimeMillis()); refresh() }, Ui.lp(-2).apply { marginStart = dp(8) })
        top.addView(Ui.button(this, "▶", 18f) { shift(1, null) }.apply { contentDescription = "Próximo horário" }, Ui.lp(-2).apply { marginStart = dp(8) })
        root.addView(top, Ui.lp())

        // details of the focused programme
        val det = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(dp(14), dp(10), dp(14), dp(10))
            background = Ui.rounded(this@GuideActivity, Pal.surface, 14, Pal.strokeDp, Pal.border)
        }
        dTitle = Ui.text(this, "", 20f, true).apply { maxLines = 1; ellipsize = TextUtils.TruncateAt.END }
        dTime = Ui.text(this, "", 16f, false, Pal.accent)
        dDesc = Ui.text(this, "", 15f, false, Pal.textDim).apply { maxLines = 2; ellipsize = TextUtils.TruncateAt.END }
        det.addView(dTitle); det.addView(dTime); det.addView(dDesc)
        root.addView(det, Ui.lp().apply { topMargin = dp(8); bottomMargin = dp(8) })

        header = FrameLayout(this)
        root.addView(header, LinearLayout.LayoutParams(-1, (dp(30) * Prefs.fontScale).toInt()))
        empty = Ui.text(this, "", 17f, false, Pal.textDim).apply { visibility = View.GONE; setPadding(dp(6), dp(4), dp(6), dp(4)) }
        root.addView(empty, Ui.lp())

        rv = RecyclerView(this).apply {
            layoutManager = LinearLayoutManager(this@GuideActivity); adapter = RowAdapter(); itemAnimator = null; clipToPadding = false
            setPadding(0, 0, 0, dp(20))
        }
        root.addView(rv, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
        Repo.addListener(listener)
        refresh()
        handler.postDelayed(tick, 60_000)
    }

    private val tick = object : Runnable { override fun run() { refresh(keepFocus = true); handler.postDelayed(this, 60_000) } }

    override fun onDestroy() { Repo.removeListener(listener); handler.removeCallbacksAndMessages(null); super.onDestroy() }

    private fun floorToStep(t: Long) = t - t % (stepMin * 60_000L)
    private val end get() = start + windowMin * 60_000L
    private fun x(t: Long) = ((t - start).toDouble() / (windowMin * 60_000.0) * lineW).toInt().coerceIn(0, lineW)

    private fun updateEmpty() {
        val anyEpg = Repo.epg != null && channels.any { Repo.epg?.programmesFor(it) != null }
        empty.text = if (anyEpg) "" else "Nenhum guia de programação carregado para estes canais. Adicione o endereço do guia (XMLTV) em Listas › Editar, ou use um login Xtream."
        empty.visibility = if (anyEpg) View.GONE else View.VISIBLE
    }

    private fun refresh(keepFocus: Boolean = false) {
        header.removeAllViews()
        var t = start
        while (t < end) {
            header.addView(Ui.text(this, hhmm.format(Date(t)), 15f, true, Pal.textDim),
                FrameLayout.LayoutParams(-2, -2).apply { leftMargin = nameW + x(t) + dp(4) })
            t += stepMin * 60_000L
        }
        header.addView(Ui.text(this, dayFmt.format(Date(start)).replaceFirstChar { it.uppercase() }, 15f, true, Pal.text), FrameLayout.LayoutParams(nameW, -2))
        val now = System.currentTimeMillis()
        if (now in start until end) header.addView(View(this).apply { setBackgroundColor(Pal.accent) },
            FrameLayout.LayoutParams(dp(3), -1).apply { leftMargin = nameW + x(now) })
        updateEmpty()
        if (!keepFocus && pendingFocus == null) pendingFocus = 0 to System.currentTimeMillis()
        rv.adapter?.notifyDataSetChanged()
    }

    private fun shift(dir: Int, row: Int?) {
        val step = (windowMin / 2) * 60_000L
        val nowF = floorToStep(System.currentTimeMillis())
        start = (start + dir * step).coerceIn(nowF - 6 * 3600_000L, nowF + 30 * 3600_000L)
        pendingFocus = (row ?: 0) to (if (dir > 0) start + 1 else end - 1)
        refresh(keepFocus = true)
    }

    private fun showDetails(c: Channel, p: Programme?) {
        dTitle.text = "${c.number}  ${c.name}" + (p?.let { " — ${it.title}" } ?: "")
        dTime.text = p?.let { "${hhmm.format(Date(it.start))} – ${hhmm.format(Date(it.stop))}" + if (System.currentTimeMillis() in it.start until it.stop) "  ·  AGORA" else "" } ?: "Sem informação de programação"
        dDesc.text = p?.desc ?: "Aperte OK para assistir ao vivo."
    }

    private fun open(c: Channel) = Lock.guard(this, c) {
        startActivity(Intent(this, PlayerActivity::class.java).putExtra("key", c.key).putExtra("num", c.number).putExtra("cat", intent.getStringExtra("cat") ?: MainActivity.CAT_ALL))
    }

    inner class RowAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
        override fun getItemCount() = channels.size
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
            val row = LinearLayout(this@GuideActivity).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = RecyclerView.LayoutParams(-1, rowH + dp(6)); setPadding(0, dp(3), 0, dp(3))
                clipChildren = false
            }
            return object : RecyclerView.ViewHolder(row) {}
        }

        override fun onBindViewHolder(h: RecyclerView.ViewHolder, pos: Int) {
            val row = h.itemView as LinearLayout
            row.removeAllViews()
            val c = channels[pos]
            val locked = Lock.blocks(c)
            row.addView(Ui.text(this@GuideActivity, (if (Lock.isLocked(c)) "🔒 " else "") + "${c.number}  ${c.name}", 16f, true).apply {
                maxLines = 2; ellipsize = TextUtils.TruncateAt.END; gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(8), 0, dp(8), 0)
                background = Ui.rounded(this@GuideActivity, Pal.surface, 10, Pal.strokeDp, Pal.border)
            }, LinearLayout.LayoutParams(nameW - dp(6), -1).apply { marginEnd = dp(6) })
            val line = FrameLayout(this@GuideActivity).apply { clipChildren = false }
            row.addView(line, LinearLayout.LayoutParams(lineW, -1))

            val progs = if (locked) null else Repo.epg?.programmesFor(c)?.filter { it.stop > start && it.start < end }
            val cells = ArrayList<Pair<View, Programme?>>()
            if (progs.isNullOrEmpty()) {
                cells.add(cell(line, c, null, 0, lineW, if (locked) "Canal bloqueado" else "Sem guia · assistir ao vivo") to null)
            } else {
                for (p in progs) {
                    val x0 = x(maxOf(p.start, start)); val x1 = x(minOf(p.stop, end))
                    cells.add(cell(line, c, p, x0, maxOf(x1 - x0, dp(10)), p.title) to p)
                }
            }
            val now = System.currentTimeMillis()
            if (now in start until end) line.addView(View(this@GuideActivity).apply { setBackgroundColor(Pal.accent); isFocusable = false },
                FrameLayout.LayoutParams(dp(3), -1).apply { leftMargin = x(now) })
            // paging with the remote at the row edges
            cells.forEachIndexed { i, (v, _) ->
                v.setOnKeyListener { _, code, ev ->
                    if (ev.action != KeyEvent.ACTION_DOWN) return@setOnKeyListener false
                    when {
                        code == KeyEvent.KEYCODE_DPAD_LEFT && i == 0 -> { shift(-1, pos); true }
                        code == KeyEvent.KEYCODE_DPAD_RIGHT && i == cells.size - 1 -> { shift(1, pos); true }
                        else -> false
                    }
                }
            }
            pendingFocus?.let { (r, t) ->
                if (r == pos) {
                    pendingFocus = null
                    val target = cells.firstOrNull { (_, p) -> p != null && t >= p.start && t < p.stop }?.first ?: cells.first().first
                    target.post { target.requestFocus() }
                }
            }
        }

        private fun cell(line: FrameLayout, c: Channel, p: Programme?, x0: Int, w: Int, label: String): View {
            val t = TextView(this@GuideActivity).apply {
                text = if (w > dp(40)) label else ""
                setTextColor(Pal.text); textSize = 15f; maxLines = 2; ellipsize = TextUtils.TruncateAt.END
                gravity = Gravity.CENTER_VERTICAL; setPadding(dp(8), 0, dp(6), 0)
                val isNow = p != null && System.currentTimeMillis() in p.start until p.stop
                background = Ui.focusBg(this@GuideActivity, if (isNow) Pal.surface2 else Pal.surface, 10)
                isFocusable = true; isClickable = true
                contentDescription = "${c.name}: ${p?.let { hhmm.format(Date(it.start)) + " " + it.title } ?: label}"
                setOnClickListener { open(c) }
                setOnFocusChangeListener { _, has -> if (has) showDetails(c, p) }
            }
            line.addView(t, FrameLayout.LayoutParams(w - dp(3), -1).apply { leftMargin = x0 })
            return t
        }
    }
}
