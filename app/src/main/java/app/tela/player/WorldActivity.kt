package app.tela.player

import android.content.Intent
import android.content.res.Configuration
import android.graphics.Color
import android.os.Bundle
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
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.NumberFormat
import java.util.Locale

/**
 * Modo Mundo (estilo Famelack / TV Garden): canais abertos públicos do mundo inteiro organizados por país,
 * com busca, destaques, canal aleatório e favoritos — sem precisar configurar listas IPTV.
 */
class WorldActivity : BaseActivity() {
    private lateinit var titleTv: TextView
    private lateinit var subtitleTv: TextView
    private lateinit var btnRandom: TextView
    private lateinit var btnRefresh: TextView
    private lateinit var search: EditText
    private lateinit var clearBtn: TextView
    private lateinit var popularBox: LinearLayout
    private lateinit var popularRv: RecyclerView
    private lateinit var grid: RecyclerView
    private lateinit var loadingBox: LinearLayout
    private lateinit var loadingText: TextView
    private lateinit var emptyBox: LinearLayout
    private lateinit var emptyText: TextView
    private lateinit var retryBtn: TextView

    private val popularAdapter = PopularAdapter()
    private val countryAdapter = CountryAdapter()
    private val channelAdapter = WorldChannelAdapter()

    private var allCountries: List<WorldCountry> = emptyList()
    private var selectedCountry: WorldCountry? = null
    private var countryChannels: List<Channel> = emptyList()
    private var savedCountryQuery = ""
    private var wide = false
    private var compact = false
    private val nf = NumberFormat.getIntegerInstance(Locale("pt", "BR"))
    private val repoListener: () -> Unit = {
        if (selectedCountry != null) channelAdapter.notifyDataSetChanged()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildUi()
        Repo.addListener(repoListener)
        loadCountries(force = false)
    }

    override fun onDestroy() {
        Repo.removeListener(repoListener)
        super.onDestroy()
    }

    private fun actionBtn(label: String, icon: String, desc: String, onClick: (View) -> Unit): TextView =
        Ui.button(this, if (compact) icon else "$icon $label", if (compact) 20f else 15f) { onClick(it) }.apply {
            contentDescription = desc
            minHeight = dp(48); minimumHeight = dp(48); minWidth = dp(48)
            gravity = Gravity.CENTER
            isSingleLine = true
            setPadding(dp(12), dp(6), dp(13), dp(6))
            background = Ui.focusBg(this@WorldActivity, Pal.surface2, 14)
        }

    private fun buildUi() {
        val tv = Ui.isTv(this)
        val land = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        wide = land || tv
        val cfg = resources.configuration
        compact = !wide && (cfg.fontScale > 1.15f || cfg.screenWidthDp < 380)
        val pad = if (tv) dp(28) else dp(12)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, if (tv) dp(18) else dp(8), pad, if (tv) dp(14) else dp(4))
            setBackgroundColor(Pal.bg)
        }

        // --- header ---
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val bBack = Ui.button(this, "←", 20f) { navigateBack() }.apply {
            contentDescription = "Voltar"
            minHeight = dp(48); minimumHeight = dp(48); minWidth = dp(48)
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(4), dp(12), dp(4))
            background = Ui.focusBg(this@WorldActivity, Pal.surface2, 14)
        }
        val titleCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), 0, dp(8), 0)
        }
        titleTv = Ui.text(this, "🌍 Mundo", if (tv) 26f else 22f, true, Pal.text).apply {
            maxLines = 1; ellipsize = TextUtils.TruncateAt.END
        }
        subtitleTv = Ui.text(this, "TV aberta por país", 13f, false, Pal.textDim).apply {
            maxLines = 1; ellipsize = TextUtils.TruncateAt.END
        }
        titleCol.addView(titleTv, Ui.lp())
        titleCol.addView(subtitleTv, Ui.lp())

        btnRandom = actionBtn("Aleatório", "🎲", "Abrir um canal aleatório") { openRandom() }
        btnRefresh = actionBtn("Atualizar", "⟳", "Atualizar canais deste país") {
            selectedCountry?.let { loadCountry(it, force = true) } ?: loadCountries(force = true)
        }.apply { visibility = View.GONE }

        header.addView(bBack, Ui.lp(ViewGroup.LayoutParams.WRAP_CONTENT))
        header.addView(titleCol, Ui.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        header.addView(btnRefresh, Ui.lp(ViewGroup.LayoutParams.WRAP_CONTENT).apply { marginEnd = dp(8) })
        header.addView(btnRandom, Ui.lp(ViewGroup.LayoutParams.WRAP_CONTENT))
        root.addView(header, Ui.lp().apply { bottomMargin = dp(10) })

        // --- search ---
        search = EditText(this).apply {
            hint = "Buscar país"
            setHintTextColor(Pal.textDim); setTextColor(Pal.text)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f)
            isSingleLine = true
            imeOptions = EditorInfo.IME_ACTION_SEARCH
            background = Ui.focusBg(this@WorldActivity, Pal.surface, 28)
            val ic = SearchIconDrawable(dp(22), Pal.textDim)
            setCompoundDrawablesRelativeWithIntrinsicBounds(ic, null, null, null)
            compoundDrawablePadding = dp(12)
            setPadding(dp(18), dp(10), dp(56), dp(10))
            minHeight = dp(50)
            contentDescription = "Buscar país ou canal"
            setOnKeyListener { _, code, ev ->
                if (ev.action == KeyEvent.ACTION_DOWN && code == KeyEvent.KEYCODE_DPAD_DOWN) {
                    val target = if (popularBox.visibility == View.VISIBLE) popularRv.getChildAt(0) ?: grid.getChildAt(0)
                    else grid.getChildAt(0)
                    target?.requestFocus(); true
                } else false
            }
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
                override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
                override fun afterTextChanged(s: Editable?) {
                    clearBtn.visibility = if (s.isNullOrEmpty()) View.GONE else View.VISIBLE
                    applyFilter()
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
                addState(intArrayOf(android.R.attr.state_focused), Ui.rounded(this@WorldActivity, Pal.focusFill, 22, Pal.focusStrokeDp, Pal.focus))
                addState(intArrayOf(android.R.attr.state_pressed), Ui.rounded(this@WorldActivity, Pal.focusFill, 22))
                addState(intArrayOf(), idle)
            }
        }
        root.addView(searchBox, Ui.lp().apply { bottomMargin = dp(8) })

        // --- Destaques (popular countries strip) ---
        popularBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            visibility = View.GONE
        }
        popularBox.addView(
            Ui.text(this, "Destaques", 13f, true, Pal.textDim).apply {
                setPadding(dp(4), dp(2), dp(4), dp(4))
                letterSpacing = 0.04f
            },
            Ui.lp()
        )
        popularRv = RecyclerView(this).apply {
            adapter = popularAdapter
            layoutManager = LinearLayoutManager(this@WorldActivity, RecyclerView.HORIZONTAL, false)
            clipToPadding = false
            setPadding(dp(2), dp(2), dp(2), dp(6))
            itemAnimator = null
            isFocusable = false
        }
        popularBox.addView(popularRv, Ui.lp())
        root.addView(popularBox, Ui.lp())

        // --- main content container (loading / empty / grid) ---
        val body = FrameLayout(this)

        grid = RecyclerView(this).apply {
            adapter = countryAdapter
            clipToPadding = false
            setPadding(dp(2), dp(4), dp(2), dp(24))
            itemAnimator = null
            isFocusable = false
        }
        body.addView(grid, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))

        loadingBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            visibility = View.GONE
            setPadding(dp(24), dp(24), dp(24), dp(24))
        }
        loadingBox.addView(ProgressBar(this).apply {
            isIndeterminate = true
            indeterminateTintList = android.content.res.ColorStateList.valueOf(Pal.accent)
        }, Ui.lp(dp(56), dp(56)))
        loadingText = Ui.text(this, "Carregando países…", 17f, false, Pal.textDim).apply {
            gravity = Gravity.CENTER; setPadding(0, dp(14), 0, 0)
        }
        loadingBox.addView(loadingText, Ui.lp())
        body.addView(loadingBox, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))

        emptyBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            visibility = View.GONE
            setPadding(dp(28), dp(24), dp(28), dp(24))
        }
        emptyText = Ui.text(this, "", 17f, false, Pal.textDim).apply {
            gravity = Gravity.CENTER; setPadding(0, 0, 0, dp(16))
        }
        retryBtn = Ui.button(this, "↻  Tentar de novo", 16f) {
            selectedCountry?.let { loadCountry(it, force = true) } ?: loadCountries(force = true)
        }.apply {
            minHeight = dp(48); minimumHeight = dp(48)
        }
        emptyBox.addView(emptyText, Ui.lp())
        emptyBox.addView(retryBtn, Ui.lp(ViewGroup.LayoutParams.WRAP_CONTENT))
        body.addView(emptyBox, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))

        root.addView(body, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        setContentView(root)

        grid.post { updateGridSpan() }
        grid.layoutManager = GridLayoutManager(this, 2)
    }

    private fun updateGridSpan() {
        val w = grid.width.takeIf { it > 0 } ?: resources.displayMetrics.widthPixels
        val cardW = if (selectedCountry == null) {
            dp(if (wide) 190 else 165) * Prefs.fontScale.coerceAtMost(1.35f)
        } else {
            dp(if (wide) 160 else 150) * Prefs.fontScale.coerceAtMost(1.4f)
        }
        val span = (w / cardW).toInt().coerceIn(2, 6)
        grid.layoutManager = GridLayoutManager(this, span)
    }

    // ---------------- data loading ----------------

    private fun loadCountries(force: Boolean) {
        selectedCountry = null
        btnRefresh.visibility = View.GONE
        titleTv.text = "🌍 Mundo"
        subtitleTv.text = "Carregando países…"
        search.hint = "Buscar país"
        grid.adapter = countryAdapter
        updateGridSpan()
        showLoading("Carregando países do mundo…")

        World.loadCountries(force) { list, err ->
            if (isFinishing) return@loadCountries
            allCountries = list
            if (list.isEmpty()) {
                subtitleTv.text = "Sem conexão"
                showEmpty(err ?: "Não foi possível carregar os países.", showRetry = true)
                return@loadCountries
            }
            val totalCh = list.sumOf { it.channelCount.coerceAtLeast(0) }
            subtitleTv.text = if (totalCh > 0) "${list.size} países · ${nf.format(totalCh)} canais" else "${list.size} países"
            val byCode = list.associateBy { it.code }
            popularAdapter.items = World.POPULAR_CODES.mapNotNull { byCode[it] }
            popularAdapter.notifyDataSetChanged()
            applyFilter()
            grid.post { (popularRv.getChildAt(0) ?: grid.getChildAt(0))?.requestFocus() }
        }
    }

    private fun openCountry(country: WorldCountry) {
        savedCountryQuery = search.text.toString()
        selectedCountry = country
        countryChannels = emptyList()
        search.setText("")
        search.hint = "Buscar canal em ${country.namePt}"
        titleTv.text = "${country.flag} ${country.namePt}"
        subtitleTv.text = "Carregando canais…"
        btnRefresh.visibility = View.VISIBLE
        popularBox.visibility = View.GONE
        grid.adapter = channelAdapter
        updateGridSpan()
        loadCountry(country, force = false)
    }

    private fun loadCountry(country: WorldCountry, force: Boolean) {
        showLoading("Carregando canais de ${country.namePt}…")
        World.loadCountryChannels(country, force) { list, err ->
            if (isFinishing || selectedCountry?.code != country.code) return@loadCountryChannels
            countryChannels = list
            if (list.isEmpty()) {
                subtitleTv.text = "0 canais"
                showEmpty(err ?: "Nenhum canal aberto encontrado para ${country.namePt}.", showRetry = true)
                return@loadCountryChannels
            }
            val directN = list.count { !it.isYouTube }
            val ytN = list.size - directN
            subtitleTv.text = buildString {
                append("${list.size} ${if (list.size == 1) "canal" else "canais"}")
                if (ytN > 0 && directN > 0) append(" · $directN TV, $ytN YouTube")
                else if (ytN > 0) append(" · YouTube")
            }
            applyFilter()
            grid.post { grid.getChildAt(0)?.requestFocus() }
        }
    }

    private fun applyFilter() {
        val q = World.fold(search.text.toString().trim())
        val country = selectedCountry
        if (country == null) {
            popularBox.visibility = if (q.isEmpty() && popularAdapter.items.isNotEmpty()) View.VISIBLE else View.GONE
            val filtered = if (q.isEmpty()) allCountries else allCountries.filter { c ->
                World.fold(c.namePt).contains(q) || World.fold(c.nameEn).contains(q) || c.code.lowercase(Locale.ROOT) == q
            }
            countryAdapter.items = filtered
            countryAdapter.notifyDataSetChanged()
            if (filtered.isEmpty() && allCountries.isNotEmpty()) {
                showEmpty("Nenhum país encontrado para “${search.text}”.", showRetry = false)
            } else if (filtered.isNotEmpty()) {
                showGrid()
            }
        } else {
            popularBox.visibility = View.GONE
            val filtered = if (q.isEmpty()) countryChannels else countryChannels.filter { ch ->
                World.fold(ch.name).contains(q) || World.fold(ch.lang).contains(q)
            }
            channelAdapter.items = filtered
            channelAdapter.notifyDataSetChanged()
            if (filtered.isEmpty() && countryChannels.isNotEmpty()) {
                showEmpty("Nenhum canal encontrado para “${search.text}”.", showRetry = false)
            } else if (filtered.isNotEmpty()) {
                showGrid()
            }
        }
    }

    private fun showLoading(msg: String) {
        loadingText.text = msg
        loadingBox.visibility = View.VISIBLE
        emptyBox.visibility = View.GONE
        grid.visibility = View.GONE
    }

    private fun showEmpty(msg: String, showRetry: Boolean) {
        emptyText.text = msg
        retryBtn.visibility = if (showRetry) View.VISIBLE else View.GONE
        loadingBox.visibility = View.GONE
        emptyBox.visibility = View.VISIBLE
        grid.visibility = View.GONE
    }

    private fun showGrid() {
        loadingBox.visibility = View.GONE
        emptyBox.visibility = View.GONE
        grid.visibility = View.VISIBLE
    }

    // ---------------- actions ----------------

    private fun navigateBack() {
        if (selectedCountry != null) {
            selectedCountry = null
            countryChannels = emptyList()
            btnRefresh.visibility = View.GONE
            titleTv.text = "🌍 Mundo"
            val totalCh = allCountries.sumOf { it.channelCount.coerceAtLeast(0) }
            subtitleTv.text = if (totalCh > 0) "${allCountries.size} países · ${nf.format(totalCh)} canais" else "${allCountries.size} países"
            search.hint = "Buscar país"
            search.setText(savedCountryQuery)
            grid.adapter = countryAdapter
            updateGridSpan()
            applyFilter()
            grid.post { (grid.getChildAt(0) ?: popularRv.getChildAt(0))?.requestFocus() }
        } else {
            finish()
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() = navigateBack()

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            navigateBack()
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    private fun openRandom() {
        val scope = selectedCountry
        val wait = Ui.waitDialog(this, if (scope != null) "Escolhendo canal em ${scope.namePt}…" else "Escolhendo um canal aleatório do mundo…")
        World.pickRandomChannel(scope) { ch, country, err ->
            runCatching { wait.dismiss() }
            if (isFinishing) return@pickRandomChannel
            if (ch == null) {
                Ui.toast(this, err ?: "Não foi possível escolher um canal aleatório.")
                return@pickRandomChannel
            }
            val label = country?.let { "${it.flag} ${ch.name} (${it.namePt})" } ?: ch.name
            Ui.toast(this, "🎲 $label")
            playChannel(ch)
        }
    }

    private fun playChannel(ch: Channel) = Lock.guard(this, ch) {
        if (ch.isYouTube) {
            Yt.open(this, ch)
            return@guard
        }
        startActivity(
            Intent(this, PlayerActivity::class.java)
                .putExtra("key", ch.key)
                .putExtra("cat", ch.listId)
        )
    }

    private fun channelMenu(ch: Channel) {
        val fav = Repo.isFav(ch)
        val opts = mutableListOf(
            "Assistir",
            if (fav) "Tirar dos favoritos" else "Adicionar aos favoritos",
        )
        val extra = when {
            ch.isYouTube -> "▶ Abrir no app do YouTube"
            !Ui.isTv(this) -> "📡 Enviar para Web Video Caster"
            else -> null
        }
        extra?.let { opts.add(it) }
        Ui.menu(this, "${ch.group}  ·  ${ch.name}", opts) {
            when (it) {
                0 -> playChannel(ch)
                1 -> {
                    val now = Repo.toggleFav(ch)
                    Ui.toast(this, if (now) "Adicionado aos favoritos" else "Removido dos favoritos")
                    channelAdapter.notifyDataSetChanged()
                }
                2 -> Lock.guard(this, ch) {
                    if (ch.isYouTube) { Repo.addRecent(ch); Yt.openInApp(this, ch, null) }
                    else Wvc.send(this, ch)
                }
            }
        }
    }

    // ---------------- adapters ----------------

    inner class PopularAdapter : RecyclerView.Adapter<PopularAdapter.VH>() {
        var items: List<WorldCountry> = emptyList()
        inner class VH(val tv: TextView) : RecyclerView.ViewHolder(tv)
        override fun getItemCount() = items.size
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val t = Ui.button(this@WorldActivity, "", 14f) {}.apply {
                maxLines = 1
                gravity = Gravity.CENTER
                minHeight = dp(42); minimumHeight = dp(42)
                setPadding(dp(14), dp(6), dp(14), dp(6))
                layoutParams = RecyclerView.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(dp(3), dp(2), dp(3), dp(2)) }
            }
            return VH(t)
        }
        override fun onBindViewHolder(h: VH, pos: Int) {
            val c = items[pos]
            h.tv.text = "${c.flag}  ${c.namePt}"
            h.tv.background = Ui.focusBg(this@WorldActivity, Pal.surface, 22)
            h.tv.setTextColor(Pal.text)
            h.tv.contentDescription = "${c.namePt}, ${c.channelCount} canais"
            h.tv.setOnClickListener { openCountry(c) }
        }
    }

    inner class CountryAdapter : RecyclerView.Adapter<CountryAdapter.VH>() {
        var items: List<WorldCountry> = emptyList()
        init { setHasStableIds(true) }
        override fun getItemId(position: Int) = items[position].code.hashCode().toLong()
        inner class VH(v: View, val flag: TextView, val name: TextView, val count: TextView) : RecyclerView.ViewHolder(v)
        override fun getItemCount() = items.size
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val c = this@WorldActivity
            val card = LinearLayout(c).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(12), dp(12), dp(12), dp(12))
                background = Ui.focusBg(c, Pal.surface, 16)
                isFocusable = true; isClickable = true
                layoutParams = RecyclerView.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(dp(5), dp(5), dp(5), dp(5)) }
                if (!Pal.hc) elevation = dpf(2f)
            }
            Ui.focusScale(card, 1.04f)
            val flag = Ui.text(c, "", 28f, false).apply {
                setPadding(0, 0, dp(10), 0)
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }
            val col = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
            val name = Ui.text(c, "", 16f, false, Pal.text).apply {
                typeface = Ui.medium
                maxLines = 2; ellipsize = TextUtils.TruncateAt.END
                setLineSpacing(0f, 1.05f)
            }
            val count = Ui.text(c, "", 12f, false, Pal.textDim).apply {
                maxLines = 1; setPadding(0, dp(2), 0, 0)
            }
            col.addView(name, Ui.lp())
            col.addView(count, Ui.lp())
            card.addView(flag, Ui.lp(ViewGroup.LayoutParams.WRAP_CONTENT))
            card.addView(col, Ui.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            return VH(card, flag, name, count)
        }
        override fun onBindViewHolder(h: VH, pos: Int) {
            val item = items[pos]
            h.flag.text = item.flag
            h.name.text = item.namePt
            h.count.text = if (item.channelCount > 0) "${item.channelCount} ${if (item.channelCount == 1) "canal" else "canais"}" else "TV aberta"
            h.itemView.contentDescription = "${item.namePt}, ${h.count.text}"
            h.itemView.setOnClickListener { openCountry(item) }
        }
    }

    inner class WorldChannelAdapter : RecyclerView.Adapter<WorldChannelAdapter.VH>() {
        var items: List<Channel> = emptyList()
        init { setHasStableIds(true) }
        override fun getItemId(position: Int) = items[position].key.hashCode().toLong() * 31 + position
        inner class VH(
            v: View,
            val logo: ImageView,
            val star: TextView,
            val badge: TextView,
            val name: TextView,
            val meta: TextView,
        ) : RecyclerView.ViewHolder(v)

        override fun getItemCount() = items.size
        private val logoDp get() = if (Ui.isTv(this@WorldActivity)) 74 else 68

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val c = this@WorldActivity
            val card = LinearLayout(c).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_HORIZONTAL
                setPadding(dp(10), dp(8), dp(10), dp(12))
                background = Ui.focusBg(c, Pal.surface, 16)
                isFocusable = true; isClickable = true; isLongClickable = true
                layoutParams = RecyclerView.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(dp(6), dp(6), dp(6), dp(6)) }
                if (!Pal.hc) elevation = dpf(2f)
            }
            Ui.focusScale(card, 1.06f)

            val topRow = LinearLayout(c).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            val star = Ui.text(c, "☆", 18f, true, Pal.textDim).apply {
                setPadding(dp(2), 0, dp(6), 0)
                gravity = Gravity.CENTER
            }
            val badge = Ui.text(c, "", 10f, true, Color.WHITE).apply {
                maxLines = 1; letterSpacing = 0.04f
                setPadding(dp(7), dp(2), dp(7), dp(2))
            }
            topRow.addView(star, Ui.lp(ViewGroup.LayoutParams.WRAP_CONTENT))
            topRow.addView(View(c), Ui.lp(0, 1, 1f))
            topRow.addView(badge, Ui.lp(ViewGroup.LayoutParams.WRAP_CONTENT))
            card.addView(topRow, Ui.lp().apply {
                height = (dp(24) * Prefs.fontScale.coerceAtMost(1.4f)).toInt().coerceAtLeast(dp(24))
            })

            val logo = ImageView(c).apply {
                scaleType = ImageView.ScaleType.CENTER_CROP
                val ring = dpf(if (Pal.hc) 2f else 1.5f)
                background = RingDrawable(ring, if (Pal.hc) Color.WHITE else 0x33FFFFFF, if (Pal.hc) Color.BLACK else 0xFF0F1520.toInt())
                val pd = dp(if (Pal.hc) 3 else 2); setPadding(pd, pd, pd, pd)
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }
            card.addView(logo, LinearLayout.LayoutParams(dp(logoDp), dp(logoDp)).apply { topMargin = dp(2) })

            val name = Ui.text(c, "", 16f, false, Pal.text).apply {
                typeface = Ui.medium
                gravity = Gravity.CENTER; maxLines = 2; ellipsize = TextUtils.TruncateAt.END
                setPadding(0, dp(10), 0, 0)
                setLineSpacing(0f, 1.05f)
            }
            card.addView(name, Ui.lp())

            val meta = Ui.text(c, "", 12f, false, Pal.textDim).apply {
                gravity = Gravity.CENTER; maxLines = 1; ellipsize = TextUtils.TruncateAt.END
                setPadding(0, dp(3), 0, 0)
            }
            card.addView(meta, Ui.lp())
            return VH(card, logo, star, badge, name, meta)
        }

        override fun onBindViewHolder(h: VH, pos: Int) {
            val ch = items[pos]
            val fav = Repo.isFav(ch)
            h.name.text = ch.name
            h.star.text = if (fav) "★" else "☆"
            h.star.setTextColor(if (fav) Pal.accent else Pal.textDim)
            h.star.contentDescription = if (fav) "Remover dos favoritos" else "Adicionar aos favoritos"
            h.star.setOnClickListener {
                val now = Repo.toggleFav(ch)
                Ui.toast(this@WorldActivity, if (now) "Adicionado aos favoritos" else "Removido dos favoritos")
                notifyItemChanged(h.bindingAdapterPosition)
            }

            if (ch.isYouTube) {
                h.badge.text = "YOUTUBE"
                h.badge.setTextColor(Color.WHITE)
                h.badge.background = Ui.rounded(this@WorldActivity, Pal.live, 999, if (Pal.hc) 1 else 0, Color.WHITE)
            } else {
                h.badge.text = if (ch.lang.isNotBlank()) ch.lang else "TV"
                h.badge.setTextColor(if (Pal.hc) Color.WHITE else 0xFFBFEDEE.toInt())
                h.badge.background = Ui.rounded(
                    this@WorldActivity,
                    if (Pal.hc) Color.BLACK else 0x3338A3A5,
                    999,
                    1,
                    if (Pal.hc) Color.WHITE else 0x9938A3A5.toInt(),
                )
            }

            h.meta.text = when {
                ch.isYouTube && ch.lang.isNotBlank() -> "${ch.lang} · YouTube"
                ch.isYouTube -> "YouTube ao vivo"
                ch.fallbackUrls.isNotEmpty() -> "TV aberta · ${ch.fallbackUrls.size + 1} sinais"
                else -> "TV aberta"
            }

            val px = dp(logoDp)
            h.logo.setImageDrawable(LetterDrawable.forName(ch.name))
            if (ch.logo.isNotBlank()) {
                ImageLoader.load(ch.logo, h.logo, px, circle = true) { ok ->
                    if (!ok && h.logo.tag == ImageLoader.key(ch.logo, px, true)) h.logo.setImageDrawable(LetterDrawable.forName(ch.name))
                }
            } else {
                h.logo.tag = null
            }

            h.itemView.contentDescription = "${ch.name}, ${h.meta.text}" + if (fav) ", favorito" else ""
            h.itemView.setOnClickListener { playChannel(ch) }
            h.itemView.setOnLongClickListener { channelMenu(ch); true }
        }
    }
}
