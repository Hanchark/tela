package app.tela.player

import android.content.Intent
import android.graphics.Color
import android.content.res.Configuration
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextUtils
import android.text.TextWatcher
import android.util.TypedValue
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.Normalizer
import java.text.SimpleDateFormat
import java.util.Locale

class MainActivity : BaseActivity() {
    companion object {
        const val CAT_ALL = "Todos os canais"
        const val CAT_WORLD = "🌍 Mundo"
        const val CAT_FAV = "★ Favoritos"
        const val CAT_RECENT = "Recentes"
        const val CAT_LIVE = "● Ao vivo agora"

        fun fold(s: String) = ChannelSearch.fold(s)

        fun channelsFor(cat: String, query: String = ""): List<Channel> {
            val base = when (cat) {
                CAT_FAV -> Repo.favoriteChannels()
                CAT_RECENT -> Repo.recentChannels()
                CAT_LIVE -> Yt.liveChannels()
                CAT_ALL, "" -> Repo.allChannels()
                else -> Repo.channelsInCategory(cat)   // 1.4.3: from the prebuilt snapshot, no 300k scan
            }
            if (query.isBlank()) return base
            return Repo.allChannels().filter { Cats.matchesQuery(it.name, it.group, Repo.listName(it.listId), it.number, query) }
        }
        val hhmm = SimpleDateFormat("HH:mm", Locale("pt", "BR"))
    }

    private lateinit var search: EditText
    private lateinit var status: TextView
    private lateinit var catRv: RecyclerView
    private lateinit var grid: RecyclerView
    private val catAdapter = CatAdapter()
    private val chAdapter = ChannelAdapter()
    private var category = CAT_ALL
    private var cats = listOf<NavItem>()
    private val handler = Handler(Looper.getMainLooper())
    private val repoListener: () -> Unit = { reload() }
    private val ytListener: () -> Unit = { onLiveUpdate() }
    private lateinit var liveBar: LinearLayout
    private lateinit var liveText: TextView
    private lateinit var liveDot: TextView
    private lateinit var liveProgress: android.widget.ProgressBar
    private lateinit var clearBtn: TextView
    private lateinit var retryBar: LinearLayout
    private var openedLast = false
    private var digits = ""
    private var initialFocusDone = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        category = Prefs.lastGroup.ifBlank { CAT_ALL }
        openedLast = savedInstanceState != null
        buildUi()
        Repo.addListener(repoListener)
        Yt.addListener(ytListener)
        reload()
        if (savedInstanceState == null) handleOpenFile(intent)
    }


    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleOpenFile(intent)
    }

    // ---------------- 1.4.1: "Abrir com" for .m3u / .m3u8 files ----------------
    private var importDialog: android.app.Dialog? = null

    private fun handleOpenFile(intent: Intent?) {
        if (intent == null || intent.action != Intent.ACTION_VIEW) return
        val uri = intent.data ?: intent.clipData?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.uri
        // Consume it, so rotating the screen or coming back does not import the same file again.
        intent.action = Intent.ACTION_MAIN
        intent.data = null
        intent.clipData = null
        setIntent(intent)
        if (uri == null) return
        val wait = Ui.waitDialog(this, "Lendo arquivo…")
        val appCtx = applicationContext
        Thread {
            PlaylistFiles.cleanOld(appCtx)
            val res = try { PlaylistFiles.readToTemp(appCtx, uri) } catch (e: Throwable) {
                PlaylistFiles.Result(null, "lista", null, "Não consegui ler o arquivo.")
            }
            runOnUiThread {
                runCatching { wait.dismiss() }
                if (isFinishing || isDestroyed) { res.file?.delete(); return@runOnUiThread }
                if (!res.ok || res.file == null) {
                    showImportError(res.displayName, res.error ?: M3uParser.MSG_NOT_PLAYLIST)
                    return@runOnUiThread
                }
                askImport(res)
            }
        }.start()
    }

    private fun showImportError(display: String, msg: String) {
        Ui.menu(this, "Não consegui abrir “$display”\n\n$msg", listOf("Entendi")) { }
    }

    private fun askImport(res: PlaylistFiles.Result) {
        val file = res.file ?: return
        importDialog?.dismiss()
        val d = android.app.Dialog(this)
        d.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE)
        val form = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(20), dp(20), dp(20))
            background = Ui.rounded(this@MainActivity, Pal.surface, 20, if (Pal.hc) 3 else 1, Pal.border)
        }
        form.addView(Ui.text(this, "Importar lista", 24f, true, Pal.accent))
        val n = res.channels
        form.addView(Ui.text(this, "Arquivo: ${res.displayName}\n$n ${if (n == 1) "canal encontrado" else "canais encontrados"}", 18f).apply { setPadding(0, dp(8), 0, dp(8)) })
        form.addView(Ui.text(this, "Nome da lista", 16f, true, Pal.textDim).apply { setPadding(dp(4), dp(6), 0, dp(4)) })
        val name = EditText(this).apply {
            setText(res.listName); setTextColor(Pal.text); setHintTextColor(Pal.textDim)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f); isSingleLine = true
            inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
            background = Ui.focusBg(this@MainActivity, Pal.surface2, 12)
            setPadding(dp(14), dp(12), dp(14), dp(12))
        }
        form.addView(name)
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.END }
        var decided = false
        row.addView(Ui.button(this, "Cancelar") { decided = true; file.delete(); d.dismiss() }, Ui.lp(-2).apply { marginEnd = dp(10); topMargin = dp(16) })
        val importBtn = Ui.button(this, "✓  Importar lista", selected = true) {
            decided = true
            val p = Playlist(Repo.newId(), name.text.toString().trim().ifEmpty { res.listName }, "", isLocal = true)
            d.dismiss()
            Ui.toast(this, "Importando “${p.name}”…")
            Repo.addOrUpdateFile(p, file) { err ->
                if (err != null) Ui.toast(this, err)
                else {
                    Ui.toast(this, "Lista “${p.name}” importada: ${p.channelCount} canais.")
                    category = Cats.listKey(p.id); Prefs.lastGroup = category
                    reload()
                }
            }
        }
        row.addView(importBtn, Ui.lp(-2).apply { topMargin = dp(16) })
        form.addView(row)
        d.setContentView(android.widget.ScrollView(this).apply { addView(form) })
        d.window?.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(Color.TRANSPARENT))
        val w = (resources.displayMetrics.widthPixels * if (resources.displayMetrics.widthPixels > resources.displayMetrics.heightPixels) 0.62f else 0.94f).toInt()
        d.window?.setLayout(w, ViewGroup.LayoutParams.WRAP_CONTENT)
        d.setOnDismissListener { if (!decided) file.delete(); importDialog = null }
        importDialog = d
        d.show()
        importBtn.requestFocus()
    }

    override fun onDestroy() {
        handler.removeCallbacks(searchDebounce)
        searchGen.incrementAndGet()
        searchExec.shutdownNow()
        Repo.removeListener(repoListener); Yt.removeListener(ytListener); super.onDestroy() }

    private fun onLiveUpdate() {
        catAdapter.notifyDataSetChanged()
        updateLiveBar()
        if (category == CAT_LIVE) showChannels() else chAdapter.notifyDataSetChanged()
    }

    private fun updateLiveBar() {
        if (!::liveBar.isInitialized) return
        liveBar.visibility = if (category == CAT_LIVE && search.text.isEmpty()) View.VISIBLE else View.GONE
        val n = Yt.liveChannels().size
        val at = if (Yt.lastRun > 0) hhmm.format(java.util.Date(Yt.lastRun)) else ""
        liveText.text = when {
            Yt.running -> "Verificando YouTube · ${Yt.progress.get()}/${Yt.total}" + if (n > 0) " · $n ao vivo" else ""
            Yt.lastError.isNotBlank() && Yt.lastRun == 0L -> "⚠ ${Yt.lastError}"
            n == 0 -> "Nenhum ao vivo agora · às $at"
            else -> "$n ao vivo · verificado às $at" + if (Yt.lastError.isNotBlank()) " · ${Yt.lastError}" else ""
        }
        liveText.contentDescription = when {
            Yt.running -> "Verificando os canais do YouTube: ${Yt.progress.get()} de ${Yt.total}, $n ao vivo até agora"
            else -> liveText.text
        }
        liveDot.setTextColor(if (n > 0) Pal.live else Pal.textDim)
        liveProgress.visibility = if (Yt.running) View.VISIBLE else View.INVISIBLE
        liveProgress.max = Yt.total.coerceAtLeast(1)
        liveProgress.progress = Yt.progress.get()
    }

    private fun topButton(label: String, icon: String, compact: Boolean, desc: String, onClick: (View) -> Unit): TextView =
        Ui.button(this, "", 15f) { onClick(it) }.apply {
            contentDescription = desc
            minHeight = dp(48); minimumHeight = dp(48); minWidth = dp(48)
            gravity = Gravity.CENTER
            isSingleLine = true
            background = Ui.focusBg(this@MainActivity, Pal.surface2, 14)
            setTopLabel(this, label, icon, compact)
        }

    private fun setTopLabel(b: TextView, label: String, icon: String, compact: Boolean) {
        b.text = if (compact) icon else "$icon $label"
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, if (compact) 20f else 15f)
        b.setPadding(dp(if (compact) 12 else 12), dp(6), dp(if (compact) 12 else 13), dp(6))
    }

    private var bell: BellButton? = null

    /** Sininho de novidades no topo da tela principal. */
    private fun newsBell(): BellButton = NewsBell.createButton(
        this, "tela", "Tela", BuildConfig.VERSION_NAME,
        {
            NewsBell.Style(
                surface = Pal.surface, text = Pal.text, textDim = Pal.textDim, accent = Pal.accent,
                onAccent = Pal.onAccent, button = Pal.surface2, border = Pal.border,
                badge = if (Pal.hc) 0xFFFFD600.toInt() else 0xFFE53935.toInt(),
            )
        },
    ) { }.also { bell = it }

    override fun onResume() {
        super.onResume()
        if (Repo.loaded && Prefs.showYouTube) Yt.refresh()
        bell?.let { b ->
            NewsBell.refreshBadge(b, this, BuildConfig.VERSION_NAME)
            NewsBell.refreshIfDue(this, "tela") { NewsBell.refreshBadge(b, this, BuildConfig.VERSION_NAME) }
        }
    }

    private fun buildUi() {
        val tv = Ui.isTv(this)
        val land = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        val wide = land || tv
        val pad = if (tv) dp(28) else dp(12)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, if (tv) dp(18) else dp(8), pad, if (tv) dp(14) else dp(4))
            setBackgroundColor(Pal.bg)
        }
        // --- header: brand + actions (phone portrait: own row; search below, full width) ---
        val brand = Ui.text(this, "Tela", if (tv) 30f else 28f, true, Pal.accent).apply {
            setPadding(dp(4), 0, dp(16), 0); letterSpacing = 0.01f
            contentDescription = "Tela"
        }
        // Portrait phone: labeled buttons when they fit, icons only with big text (Aa) or narrow screens.
        val cfg = resources.configuration
        val compact = !wide && (cfg.fontScale > 1.15f || cfg.screenWidthDp < 380)
        val bGuide = topButton("Guia", "▦", compact, "Guia de programação") { openGuide() }
        val bLists = topButton("Listas", "☰", compact, "Listas") { startActivity(Intent(this, ListsActivity::class.java)) }
        val bSet = topButton("Ajustes", "⚙", compact, "Ajustes") { startActivity(Intent(this, SettingsActivity::class.java)) }

        search = EditText(this).apply {
            hint = "Buscar canal"
            setHintTextColor(Pal.textDim); setTextColor(Pal.text)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f)
            isSingleLine = true
            imeOptions = EditorInfo.IME_ACTION_SEARCH
            background = Ui.focusBg(this@MainActivity, Pal.surface, 28)
            val ic = SearchIconDrawable(dp(22), Pal.textDim)
            setCompoundDrawablesRelativeWithIntrinsicBounds(ic, null, null, null)
            compoundDrawablePadding = dp(12)
            setPadding(dp(18), dp(10), dp(56), dp(10))
            minHeight = dp(52)
            contentDescription = "Buscar canal"
            setOnKeyListener { _, code, ev ->
                if (ev.action == KeyEvent.ACTION_DOWN && code == KeyEvent.KEYCODE_DPAD_DOWN) {
                    (grid.getChildAt(0) ?: catRv.getChildAt(0))?.requestFocus(); true
                } else false
            }
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
                override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
                override fun afterTextChanged(s: Editable?) {
                    clearBtn.visibility = if (s.isNullOrEmpty()) View.GONE else View.VISIBLE
                    scheduleSearch(s)
                }
            })
        }
        clearBtn = Ui.text(this, "✕", 18f, true, Pal.textDim).apply {
            gravity = Gravity.CENTER
            contentDescription = "Limpar busca"
            isFocusable = true; isClickable = true
            visibility = View.GONE
            setOnClickListener { search.setText(""); search.requestFocus() }
        }
        val searchBox = FrameLayout(this).apply {
            addView(search, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER_VERTICAL))
            addView(clearBtn, FrameLayout.LayoutParams(dp(44), dp(44), Gravity.END or Gravity.CENTER_VERTICAL).apply { marginEnd = dp(6) })
        }
        clearBtn.background = Ui.rounded(this, 0x00000000, 22).let { idle ->
            android.graphics.drawable.StateListDrawable().apply {
                addState(intArrayOf(android.R.attr.state_focused), Ui.rounded(this@MainActivity, Pal.focusFill, 22, Pal.focusStrokeDp, Pal.focus))
                addState(intArrayOf(android.R.attr.state_pressed), Ui.rounded(this@MainActivity, Pal.focusFill, 22))
                addState(intArrayOf(), idle)
            }
        }

        if (wide) {
            val top = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
            top.addView(brand)
            top.addView(searchBox, Ui.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            top.addView(newsBell(), Ui.lp(dp(46), dp(48)).apply { marginStart = dp(12) })
            top.addView(bGuide, Ui.lp(ViewGroup.LayoutParams.WRAP_CONTENT).apply { marginStart = dp(8) })
            top.addView(bLists, Ui.lp(ViewGroup.LayoutParams.WRAP_CONTENT).apply { marginStart = dp(10) })
            top.addView(bSet, Ui.lp(ViewGroup.LayoutParams.WRAP_CONTENT).apply { marginStart = dp(10) })
            root.addView(top, Ui.lp())
        } else {
            val top = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
            brand.isSingleLine = true
            top.addView(brand, Ui.lp(ViewGroup.LayoutParams.WRAP_CONTENT))
            top.addView(View(this), Ui.lp(0, 1, 1f))
            top.addView(newsBell(), Ui.lp(dp(44), dp(48)).apply { marginEnd = dp(4) })
            top.addView(bGuide, Ui.lp(ViewGroup.LayoutParams.WRAP_CONTENT))
            top.addView(bLists, Ui.lp(ViewGroup.LayoutParams.WRAP_CONTENT).apply { marginStart = dp(8) })
            top.addView(bSet, Ui.lp(ViewGroup.LayoutParams.WRAP_CONTENT).apply { marginStart = dp(8) })
            root.addView(top, Ui.lp().apply { bottomMargin = dp(10) })
            // If the labeled buttons don't fit next to the brand (big Aa text, narrow phone), fall back to icons only.
            if (!compact) top.post {
                val u = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
                val need = listOf(brand, bGuide, bLists, bSet).sumOf { it.measure(u, u); it.measuredWidth } + dp(16) + dp(48)
                if (need > top.width) {
                    setTopLabel(bGuide, "Guia", "▦", true); setTopLabel(bLists, "Listas", "☰", true); setTopLabel(bSet, "Ajustes", "⚙", true)
                }
            }
            root.addView(searchBox, Ui.lp())
        }

        status = Ui.text(this, "", 17f, false, Pal.textDim).apply { setPadding(dp(6), dp(8), dp(6), dp(4)); visibility = View.GONE }
        root.addView(status, Ui.lp())
        retryBar = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; visibility = View.GONE; setPadding(dp(6), 0, dp(6), dp(8)) }
        retryBar.addView(Ui.button(this, "↻  Tentar de novo", 16f) { retryCurrentList() }.apply { tag = "retryList"; contentDescription = "Atualizar esta lista"; minHeight = dp(48); minimumHeight = dp(48) }, Ui.lp(ViewGroup.LayoutParams.WRAP_CONTENT))
        root.addView(retryBar, Ui.lp())

        // --- compact one-line YouTube status strip with a thin progress line ---
        liveBar = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; visibility = View.GONE
            background = Ui.rounded(this@MainActivity, Pal.surface, 14, Pal.strokeDp, Pal.border)
            setPadding(dp(12), dp(2), dp(4), dp(2))
        }
        val liveRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        liveDot = Ui.text(this, "●", 14f, true, Pal.live).apply { setPadding(0, 0, dp(8), 0); importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO }
        liveRow.addView(liveDot)
        liveText = Ui.text(this, "", 15f, true, Pal.text).apply { maxLines = 1; ellipsize = TextUtils.TruncateAt.END }
        liveRow.addView(liveText, Ui.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        val bRefresh = Ui.button(this, if (wide) "⟳  Atualizar" else "⟳", if (wide) 15f else 19f) { Yt.refresh(force = true); updateLiveBar() }.apply {
            minHeight = dp(44); minimumHeight = dp(44); minWidth = dp(44)
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(4), dp(12), dp(4))
            background = Ui.focusBg(this@MainActivity, Pal.surface2, 12)
        }
        bRefresh.contentDescription = "Atualizar a lista de canais ao vivo"
        liveRow.addView(bRefresh, Ui.lp(ViewGroup.LayoutParams.WRAP_CONTENT).apply { marginStart = dp(8) })
        liveBar.addView(liveRow, Ui.lp())
        liveProgress = android.widget.ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            isIndeterminate = false
            progressTintList = android.content.res.ColorStateList.valueOf(Pal.accent)
            progressBackgroundTintList = android.content.res.ColorStateList.valueOf(Pal.border)
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        }
        liveBar.addView(liveProgress, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(3)).apply { marginEnd = dp(8); bottomMargin = dp(4) })

        catRv = RecyclerView(this).apply {
            adapter = catAdapter; clipToPadding = false
            layoutManager = LinearLayoutManager(this@MainActivity, if (land) RecyclerView.VERTICAL else RecyclerView.HORIZONTAL, false)
            if (land) setPadding(dp(2), dp(10), dp(10), dp(10)) else setPadding(dp(2), dp(10), dp(2), dp(4))
            isFocusable = false
            itemAnimator = null
        }
        grid = RecyclerView(this).apply {
            adapter = chAdapter; clipToPadding = false
            setPadding(dp(6), dp(10), dp(6), dp(24))
            itemAnimator = null
            isFocusable = false
        }
        val body = LinearLayout(this).apply { orientation = if (land) LinearLayout.HORIZONTAL else LinearLayout.VERTICAL }
        if (land) {
            val catW = (dp(240) * Prefs.fontScale).toInt().coerceAtMost(resources.displayMetrics.widthPixels / 3)
            body.addView(catRv, LinearLayout.LayoutParams(catW, ViewGroup.LayoutParams.MATCH_PARENT))
            body.addView(grid, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f))
        } else {
            body.addView(catRv, Ui.lp())
            body.addView(grid, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        }
        root.addView(liveBar, Ui.lp().apply { topMargin = dp(10) })
        root.addView(body, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        setContentView(root)

        grid.post {
            val cardW = dp(if (land) 160 else 150) * Prefs.fontScale.coerceAtMost(1.4f)
            val span = (grid.width / cardW).toInt().coerceIn(2, 8)
            grid.layoutManager = GridLayoutManager(this, span)
        }
        grid.layoutManager = GridLayoutManager(this, 3)
    }

    private fun reload() {
        if (!Repo.loaded) { status.text = "Carregando listas…"; status.visibility = View.VISIBLE; return }
        val list = mutableListOf(
            NavItem(CAT_ALL, CAT_ALL, count = Repo.allChannels().size),
            NavItem(CAT_WORLD, CAT_WORLD, count = -1),
            NavItem(CAT_FAV, CAT_FAV, count = Repo.favorites.size),
            NavItem(CAT_RECENT, CAT_RECENT, count = -1),
        )
        if (Repo.hasYouTubeChannels()) {
            val liveN = Yt.liveChannels().size
            list.add(NavItem(CAT_LIVE, CAT_LIVE, count = if (Yt.running && liveN == 0) -1 else liveN))
            Yt.refresh()
        }
        list.addAll(Cats.nav(Repo.builtinGroupCounts(), Repo.userSections()))
        cats = list
        if (cats.none { it.key == category }) category = CAT_ALL
        catAdapter.notifyDataSetChanged()
        showChannels()
        maybeOpenLast()
    }

    private fun maybeOpenLast() {
        if (openedLast) return
        openedLast = true
        if (!Prefs.openLastOnStart) return
        val c = Repo.byKey(Prefs.lastChannel)?.takeIf { !it.isYouTube } ?: return
        play(c)
    }

    // ---------------- 1.4.2: background, debounced, cancellable search ----------------
    private val searchExec = java.util.concurrent.Executors.newSingleThreadExecutor()
    private val searchGen = java.util.concurrent.atomic.AtomicInteger()
    private val searchDebounce = Runnable { if (!isFinishing && !isDestroyed) showChannels() }

    private fun scheduleSearch(s: Editable?) {
        handler.removeCallbacks(searchDebounce)
        searchGen.incrementAndGet()   // cancel any search still running for older text
        if (s.isNullOrBlank()) { showChannels(); return }
        if (Repo.loaded) { status.text = "Buscando…"; status.visibility = View.VISIBLE }
        handler.postDelayed(searchDebounce, 220)
    }

    private fun startSearch(q: String) {
        val gen = searchGen.incrementAndGet()
        status.text = "Buscando…"; status.visibility = View.VISIBLE
        retryBar.visibility = View.GONE
        searchExec.execute {
            val res = try {
                ChannelSearch.search(Repo.allChannels(), q, Repo.listNames(), ChannelSearch.LIMIT) { searchGen.get() != gen }
            } catch (e: Throwable) {
                ChannelSearch.Result(emptyList(), 0, false)
            }
            if (res.cancelled) return@execute
            runOnUiThread {
                if (gen != searchGen.get() || isFinishing || isDestroyed) return@runOnUiThread
                if (search.text.toString() != q) return@runOnUiThread
                showSearchResults(q, res)
            }
        }
    }

    private fun showSearchResults(q: String, res: ChannelSearch.Result) {
        val items = res.items
        chAdapter.items = items
        chAdapter.notifyDataSetChanged()
        grid.scrollToPosition(0)
        val msg = when {
            items.isEmpty() -> "Nenhum canal encontrado para \"$q\"."
            res.hasMore -> "Mostrando os primeiros ${items.size} resultados de ${res.total} — digite mais letras para refinar."
            else -> null
        }
        status.text = msg ?: ""
        status.visibility = if (msg == null) View.GONE else View.VISIBLE
        updateLiveBar()
    }

    /** Large subgroup of a user list: filter it on the search thread so switching category never blocks the screen. */
    private fun startGroupFilter(cat: String) {
        val gen = searchGen.incrementAndGet()
        searchExec.execute {
            val items = try { Repo.channelsInCategory(cat) } catch (e: Throwable) { emptyList<Channel>() }
            runOnUiThread {
                if (gen != searchGen.get() || isFinishing || isDestroyed) return@runOnUiThread
                if (category != cat || search.text.isNotBlank()) return@runOnUiThread
                renderChannels(items)
            }
        }
    }

    private fun showChannels() {
        val q = search.text.toString()
        if (q.isNotBlank() && Repo.loaded) { startSearch(q); return }
        searchGen.incrementAndGet()
        handler.removeCallbacks(searchDebounce)
        val group = Cats.groupOf(category)
        val listId = Cats.listIdOf(category)
        if (group != null && listId != null && Repo.catalogChannelsOf(listId).size > 2000) {
            startGroupFilter(category)
            return
        }
        val items = channelsFor(category, q)
        renderChannels(items)
    }

    private fun renderChannels(items: List<Channel>) {
        val q = search.text.toString()
        chAdapter.items = items
        chAdapter.notifyDataSetChanged()
        val userList = Cats.listIdOf(category)?.let { Repo.playlist(it)?.takeIf { p -> !p.builtIn } }
        val msg = when {
            q.isNotBlank() && items.isEmpty() -> "Nenhum canal encontrado para \"$q\"."
            userList != null && q.isBlank() -> Cats.listLoadMessage(userList.name, userList.lastError, items.size)
            items.isNotEmpty() -> null
            category == CAT_FAV -> "Você ainda não tem favoritos. Segure OK (ou o dedo) sobre um canal para favoritar."
            category == CAT_RECENT -> "Os canais que você assistir aparecem aqui."
            category == CAT_LIVE -> if (Yt.running) "Procurando transmissões ao vivo…" else null
            Repo.allChannels().isEmpty() -> "Nenhum canal ainda. Abra “Listas” e adicione o endereço da sua lista M3U."
            else -> "Nenhum canal nesta categoria."
        }
        status.text = msg ?: ""
        status.visibility = if (msg == null) View.GONE else View.VISIBLE
        val canReload = userList != null && q.isBlank() && (!userList.isLocal || userList.isXtream || userList.url.isNotBlank())
        retryBar.visibility = if (canReload) View.VISIBLE else View.GONE
        if (canReload) {
            val b = retryBar.getChildAt(0) as TextView
            b.text = if (items.isEmpty()) "↻  Tentar de novo" else "↻  Atualizar “${userList!!.name}”"
        }
        updateLiveBar()
        if (!initialFocusDone && Repo.loaded) {
            initialFocusDone = true
            // Remote users should land on the first channel, not on the search box (which would open the keyboard).
            grid.post { (grid.getChildAt(0) ?: catRv.getChildAt(0))?.requestFocus() }
        }
    }

    private fun selectCategory(c: String) {
        if (c == CAT_WORLD) { startActivity(Intent(this, WorldActivity::class.java)); return }
        if (c == category) return
        category = c; Prefs.lastGroup = c
        if (search.text.isNotEmpty()) search.setText("")
        catAdapter.notifyDataSetChanged()
        showChannels()
        grid.scrollToPosition(0)
        cats.indexOfFirst { it.key == c }.takeIf { it >= 0 }?.let { catRv.smoothScrollToPosition(it) }
    }

    fun play(c: Channel) = Lock.guard(this, c) {
        if (c.isYouTube) { Yt.open(this, c); return@guard }
        startActivity(Intent(this, PlayerActivity::class.java)
            .putExtra("key", c.key)
            .putExtra("num", c.number)
            .putExtra("cat", if (search.text.isNotBlank()) CAT_ALL else category))
    }

    private fun retryCurrentList() {
        val p = Cats.listIdOf(category)?.let { Repo.playlist(it) } ?: return
        if (p.builtIn) return
        Ui.toast(this, "Atualizando “${p.name}”…")
        Repo.refresh(p) { e ->
            Ui.toast(this, e ?: "Lista atualizada: ${p.channelCount} canais")
            reload()
        }
    }

    private fun openGuide() = startActivity(Intent(this, GuideActivity::class.java).putExtra("cat", category))

    private fun channelMenu(c: Channel) {
        val fav = Repo.isFav(c)
        val locked = Lock.hasPin && (c.key in Lock.lockedChannels || c.url in Lock.lockedChannels)
        val opts = mutableListOf("Assistir", if (fav) "Tirar dos favoritos" else "Adicionar aos favoritos",
            if (locked) "🔓 Desbloquear canal" else "🔒 Bloquear canal (controle dos pais)")
        val extra = when {
            c.isYouTube -> "▶ Abrir no app do YouTube"
            !Ui.isTv(this) -> "📡 Enviar para Web Video Caster"
            else -> null
        }
        extra?.let { opts.add(it) }
        Ui.menu(this, "${c.number}  ${c.name}", opts) {
            when (it) {
                3 -> Lock.guard(this, c) { if (c.isYouTube) { Repo.addRecent(c); Yt.openInApp(this, c, Yt.info(c)) } else Wvc.send(this, c) }
                0 -> play(c)
                1 -> { val now = Repo.toggleFav(c); Ui.toast(this, if (now) "Adicionado aos favoritos" else "Removido dos favoritos") }
                2 -> Lock.requireAdmin(this) {
                    val now = Lock.toggleChannel(c)
                    Ui.toast(this, if (now) "Canal bloqueado: pede o PIN para assistir" else "Canal desbloqueado")
                    chAdapter.notifyDataSetChanged()
                }
            }
        }
    }

    // Remote number keys on the home screen: type a channel number to tune directly.
    private val digitTimeout = Runnable {
        val n = digits.toIntOrNull(); digits = ""; status.visibility = View.GONE
        n?.let { Repo.byNumber(it) }?.let { play(it) } ?: run { if (n != null) Ui.toast(this, "Canal $n não existe") }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        if (keyCode == KeyEvent.KEYCODE_GUIDE) { openGuide(); return true }
        if (!search.hasFocus() && keyCode in KeyEvent.KEYCODE_0..KeyEvent.KEYCODE_9) {
            digits += (keyCode - KeyEvent.KEYCODE_0).toString()
            status.text = "Canal: $digits"; status.visibility = View.VISIBLE
            handler.removeCallbacks(digitTimeout); handler.postDelayed(digitTimeout, 1800)
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    // ---------------- adapters ----------------
    /** Display label for a category key (keys never change; only the label is shortened). */
    private fun catLabel(item: NavItem): String = when {
        item.key == CAT_WORLD -> "🌍 Mundo"
        item.key == CAT_FAV -> "★ Favoritos"
        item.key == CAT_LIVE -> "● Ao vivo agora"
        Cats.isUserKey(item.key) -> item.title
        else -> Cats.shortLabel(item.title)
    }

    inner class CatAdapter : RecyclerView.Adapter<CatAdapter.VH>() {
        init { setHasStableIds(true) }
        override fun getItemId(position: Int) = cats[position].key.hashCode().toLong()
        inner class VH(val tv: TextView) : RecyclerView.ViewHolder(tv)
        private val focusSelect = HashMap<View, Runnable>()
        override fun getItemCount() = cats.size
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val land = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
            val t = Ui.button(this@MainActivity, "", if (land) 17f else 15f) {}
            t.maxLines = if (land) 2 else 1; t.ellipsize = TextUtils.TruncateAt.END
            t.gravity = if (land) Gravity.CENTER_VERTICAL or Gravity.START else Gravity.CENTER
            t.minHeight = dp(if (land) 52 else 44); t.minimumHeight = t.minHeight
            t.layoutParams = RecyclerView.LayoutParams(
                if (land) ViewGroup.LayoutParams.MATCH_PARENT else ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT).apply { if (land) setMargins(dp(2), dp(3), dp(2), dp(3)) else setMargins(dp(3), dp(2), dp(3), dp(2)) }
            return VH(t)
        }
        override fun onBindViewHolder(h: VH, pos: Int) {
            val land = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
            val item = cats[pos]
            val c = item.key
            val sel = c == category
            val count = when (c) {
                CAT_ALL -> Repo.allChannels().size
                CAT_FAV -> Repo.favorites.size
                CAT_RECENT -> -1
                CAT_LIVE -> if (Yt.running && Yt.liveChannels().isEmpty()) -1 else Yt.liveChannels().size
                else -> item.count
            }
            val lockMark = if (item.lockGroup.isNotEmpty() && Lock.isGroupLocked(item.lockGroup)) "🔒 " else ""
            val label = lockMark + catLabel(item)
            val sb = android.text.SpannableStringBuilder(label)
            if (c == CAT_LIVE && !sel && !Pal.hc) sb.setSpan(android.text.style.ForegroundColorSpan(Pal.live), lockMark.length, lockMark.length + 1, 0)
            if (count >= 0) {
                val st = sb.length
                sb.append("  ").append(count.toString())
                if (!Pal.hc) sb.setSpan(android.text.style.ForegroundColorSpan(if (sel) (Pal.onAccent and 0x00FFFFFF) or 0xB0000000.toInt() else Pal.textDim), st, sb.length, 0)
                sb.setSpan(android.text.style.RelativeSizeSpan(0.88f), st, sb.length, 0)
            }
            h.tv.text = sb
            val padH = if (land) 16 else 16
            h.tv.setPadding(dp(if (item.indent) padH + 16 else padH), dp(if (land) 10 else 6), dp(padH), dp(if (land) 10 else 6))
            h.tv.background = Ui.focusBg(this@MainActivity, if (land) Pal.surface else Pal.surface, if (land) 14 else 22, selected = sel)
            h.tv.setTextColor(if (sel) Pal.onAccent else if (item.indent) Pal.textDim else Pal.text)
            h.tv.contentDescription = catLabel(item) + (if (count >= 0) ", $count canais" else "") + if (sel) ", selecionada" else ""
            h.tv.setOnClickListener { selectCategory(c) }
            h.tv.setOnFocusChangeListener { v, has ->
                v.animate().scaleX(if (has) 1.03f else 1f).scaleY(if (has) 1.03f else 1f).setDuration(120).start()
                if (!sel) (v as TextView).setTextColor(if (has) Pal.text else if (item.indent) Pal.textDim else Pal.text)
                focusSelect[v]?.let { handler.removeCallbacks(it) }
                if (has && Ui.isTv(this@MainActivity) && c != CAT_WORLD) {
                    val r = Runnable { selectCategory(c) }; focusSelect[v] = r; handler.postDelayed(r, 350)
                }
            }
        }
    }

    inner class ChannelAdapter : RecyclerView.Adapter<ChannelAdapter.VH>() {
        var items: List<Channel> = emptyList()
        init { setHasStableIds(true) }
        override fun getItemId(position: Int) = items[position].key.hashCode().toLong() * 31 + position
        inner class VH(v: View, val logo: ImageView, val num: TextView, val badge: TextView, val name: TextView, val now: TextView, val star: TextView) : RecyclerView.ViewHolder(v)
        override fun getItemCount() = items.size
        private val logoDp get() = if (Ui.isTv(this@MainActivity)) 76 else 72
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val c = this@MainActivity
            val card = LinearLayout(c).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_HORIZONTAL
                setPadding(dp(10), dp(10), dp(10), dp(12))
                background = Ui.focusBg(c, Pal.surface, 16)
                isFocusable = true; isClickable = true; isLongClickable = true
                layoutParams = RecyclerView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { setMargins(dp(6), dp(6), dp(6), dp(6)) }
                if (!Pal.hc) elevation = dpf(2f)
            }
            Ui.focusScale(card, 1.06f)
            // top row: number (+ favorite star) at the start, status pill at the end
            val topRow = LinearLayout(c).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
            val num = Ui.text(c, "", 13f, true, Pal.textDim).apply { maxLines = 1; ellipsize = TextUtils.TruncateAt.END }
            val star = Ui.text(c, "★", 14f, true, Pal.accent).apply { setPadding(dp(4), 0, 0, 0); contentDescription = null }
            val badge = Ui.text(c, "", 11f, true, Color.WHITE).apply {
                maxLines = 1; letterSpacing = 0.04f
                setPadding(dp(8), dp(2), dp(8), dp(2))
            }
            topRow.addView(num, Ui.lp(ViewGroup.LayoutParams.WRAP_CONTENT))
            topRow.addView(star, Ui.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            topRow.addView(badge, Ui.lp(ViewGroup.LayoutParams.WRAP_CONTENT))
            card.addView(topRow, Ui.lp().apply { height = (dp(20) * Prefs.fontScale.coerceAtMost(1.5f)).toInt().coerceAtLeast(dp(20)) })
            val logo = ImageView(c).apply {
                scaleType = ImageView.ScaleType.CENTER_CROP
                val ring = dpf(if (Pal.hc) 2f else 1.5f)
                background = RingDrawable(ring, if (Pal.hc) Color.WHITE else 0x33FFFFFF, if (Pal.hc) Color.BLACK else 0xFF0F1520.toInt())
                val pd = dp(if (Pal.hc) 3 else 2); setPadding(pd, pd, pd, pd)
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }
            card.addView(logo, LinearLayout.LayoutParams(dp(logoDp), dp(logoDp)).apply { topMargin = dp(2) })
            val name = Ui.text(c, "", 16f, false).apply {
                typeface = Ui.medium
                gravity = Gravity.CENTER; maxLines = 2; ellipsize = TextUtils.TruncateAt.END
                setPadding(0, dp(10), 0, 0)
                setLineSpacing(0f, 1.05f)
            }
            card.addView(name, Ui.lp())
            val now = Ui.text(c, "", 13f, false, Pal.textDim).apply { gravity = Gravity.CENTER; maxLines = 1; ellipsize = TextUtils.TruncateAt.END; setPadding(0, dp(3), 0, 0) }
            card.addView(now, Ui.lp())
            return VH(card, logo, num, badge, name, now, star)
        }
        override fun onBindViewHolder(h: VH, pos: Int) {
            val ch = items[pos]
            val locked = Lock.isLocked(ch)
            h.name.text = if (locked) "🔒 ${ch.name}" else ch.name
            h.num.text = if (ch.isWorld && ch.number <= 0) "🌍" else ch.number.toString()
            h.star.visibility = if (Repo.isFav(ch)) View.VISIBLE else View.INVISIBLE
            val (now, _) = Repo.epg?.nowNext(ch) ?: (null to null)
            val li = if (ch.isYouTube) Yt.info(ch) else null
            val live = li?.live == true
            val onDemand = Yt.isOnDemand(ch)
            val searching = search.text.isNotBlank()
            val showList = searching || category == CAT_ALL || category == CAT_FAV || category == CAT_RECENT
            val group = Cats.shortLabel(ch.group)
            val source = if (ch.isWorld) ch.group else if (ch.isYouTube) group else Cats.sourceLabel(Repo.listName(ch.listId), group)
            // status pill
            when {
                live -> {
                    h.badge.text = "● AO VIVO"; h.badge.setTextColor(Color.WHITE)
                    h.badge.background = Ui.rounded(this@MainActivity, Pal.live, 999, if (Pal.hc) 1 else 0, Color.WHITE)
                    h.badge.visibility = View.VISIBLE
                }
                onDemand -> {
                    h.badge.text = "CATÁLOGO"
                    h.badge.setTextColor(if (Pal.hc) Color.WHITE else 0xFFBFEDEE.toInt())
                    h.badge.background = Ui.rounded(this@MainActivity, if (Pal.hc) Color.BLACK else 0x3338A3A5, 999, 1, if (Pal.hc) Color.WHITE else 0x9938A3A5.toInt())
                    h.badge.visibility = View.VISIBLE
                }
                else -> h.badge.visibility = View.GONE
            }
            h.now.text = when {
                locked && !Lock.session -> "Bloqueado"
                live -> li!!.title.ifBlank { group }.let { if (searching) "$it · ${Repo.listName(ch.listId)}" else it }
                ch.isYouTube -> group
                showList -> if (now != null && !searching) "${hhmm.format(now.start)} ${now.title}" else source
                else -> now?.let { "${hhmm.format(it.start)} ${it.title}" } ?: group
            }
            h.now.setTextColor(if (live && !Pal.hc) Pal.text else Pal.textDim)
            h.now.maxLines = if (live) 2 else 1
            val px = dp(logoDp)
            h.logo.setImageDrawable(LetterDrawable.forName(ch.name))
            ImageLoader.load(ch.logo, h.logo, px, circle = true) { ok ->
                if (!ok && h.logo.tag == ImageLoader.key(ch.logo, px, true)) h.logo.setImageDrawable(LetterDrawable.forName(ch.name))
            }
            h.itemView.contentDescription = "Canal ${ch.number}, ${ch.name}" + (if (Repo.isFav(ch)) ", favorito" else "") + when {
                live -> ", ao vivo no YouTube: ${li!!.title}"
                onDemand -> ", catálogo de vídeos do YouTube"
                ch.isYouTube -> ", canal do YouTube"
                else -> "" }
            h.itemView.setOnClickListener { play(ch) }
            h.itemView.setOnLongClickListener { channelMenu(ch); true }
        }
    }
}
