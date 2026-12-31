package app.tela.player

import android.app.Dialog
import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.text.InputType
import android.util.TypedValue
import android.view.Gravity
import android.view.ViewGroup
import android.view.Window
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ListsActivity : BaseActivity() {
    private lateinit var box: LinearLayout
    private val listener: () -> Unit = { render() }
    private var formUrl: EditText? = null
    private var pendingLocalFile: java.io.File? = null
    private var readingFile = false
    private var readGeneration = 0
    private var saveButton: TextView? = null
    private var pendingLocalName: String? = null
    private val fmt = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("pt", "BR"))
    private val checkResults = LinkedHashMap<String, ListCheck.Status>()
    private val checked = LinkedHashSet<String>()
    private var checking = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pad = if (Ui.isTv(this)) dp(40) else dp(14)
        box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(pad, dp(18), pad, dp(30)) }
        setContentView(ScrollView(this).apply { addView(box); isFillViewport = true })
        Repo.addListener(listener)
        render()
    }

    override fun onDestroy() { Repo.removeListener(listener); super.onDestroy() }

    private fun render() {
        val focusedTag = currentFocus?.tag
        box.removeAllViews()
        box.addView(Ui.text(this, "Minhas listas", 28f, true, Pal.accent), Ui.lp().apply { bottomMargin = dp(6) })
        box.addView(Ui.text(this, "Cole o endereço (link) de uma lista M3U ou escolha um arquivo .m3u / .m3u8 do aparelho. Use apenas listas que você tem direito de assistir.", 17f, false, Pal.textDim), Ui.lp().apply { bottomMargin = dp(14) })
        val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        actions.addView(Ui.button(this, "+  Adicionar lista") {
            Ui.menu(this, "Que tipo de lista?", listOf("Endereço (link) ou arquivo M3U", "Login Xtream Codes (servidor, usuário e senha)")) { openForm(null, it == 1) }
        }.apply { tag = "add" }, Ui.lp(-2).apply { marginEnd = dp(10) })
        actions.addView(Ui.button(this, "↻  Atualizar todas") {
            Ui.toast(this, "Atualizando listas…"); Repo.refreshAll { Ui.toast(this, "Listas atualizadas") }
        }.apply { tag = "refreshAll" }, Ui.lp(-2))
        box.addView(actions, Ui.lp().apply { bottomMargin = dp(10) })
        val tools = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        tools.addView(Ui.button(this, if (checking) "Verificando…" else "🔍  Verificar listas") {
            if (!checking) verifyLists()
        }.apply { tag = "verify"; isEnabled = !checking }, Ui.lp(-2).apply { marginEnd = dp(10) })
        val failed = ListCheck.deletable(Repo.playlists, ListCheck.failedIds(checkResults))
        if (failed.isNotEmpty()) {
            tools.addView(Ui.button(this, "✕  Excluir listas com erro") {
                confirmDelete(failed, "Estas listas falharam na verificação e serão removidas:")
            }.apply { tag = "delFailed" }, Ui.lp(-2).apply { marginEnd = dp(10) })
        }
        val picked = ListCheck.deletable(Repo.playlists, checked)
        if (picked.isNotEmpty()) {
            tools.addView(Ui.button(this, "✕  Excluir selecionadas (${picked.size})") {
                confirmDelete(picked, "Estas listas serão removidas:")
            }.apply { tag = "delChecked" }, Ui.lp(-2))
        }
        box.addView(tools, Ui.lp().apply { bottomMargin = dp(16) })
        if (checking) box.addView(Ui.text(this, "Verificando as listas adicionadas (as oficiais do Tela não entram)…", 16f, true, Pal.accent), Ui.lp().apply { bottomMargin = dp(10) })

        for (p in Repo.playlists) {
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(18), dp(14), dp(18), dp(14))
                background = Ui.rounded(this@ListsActivity, Pal.surface, 18, Pal.strokeDp, Pal.border)
            }
            val hidden = p.builtIn && !Repo.isVisible(p)
            val titleRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
            if (!p.builtIn) {
                val mark = if (p.id in checked) "☑" else "☐"
                titleRow.addView(Ui.button(this, mark, 22f) {
                    if (p.id in checked) checked.remove(p.id) else checked.add(p.id)
                    render()
                }.apply { tag = "${p.id}:chk"; contentDescription = if (p.id in checked) "Selecionada: ${p.name}" else "Selecionar ${p.name}" }, Ui.lp(-2).apply { marginEnd = dp(10) })
            }
            titleRow.addView(Ui.text(this, p.name + if (hidden) "  (oculta)" else "", 21f, true), Ui.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            card.addView(titleRow)
            val src = when { p.id == Repo.YT_ID -> "Canais oficiais no YouTube (TVs, Senado, STF, esportes). Abrem no app do YouTube ou no player oficial do YouTube, sem extrair vídeo"
                p.builtIn -> "Canais oficiais e gratuitos: públicas, legislativas, educativas, religiosas, notícias, internacionais e rádios"
                p.isXtream -> "Xtream · ${Xtream.normalizeServer(p.url)} · usuário ${p.xtUser}"
                p.isLocal -> "Arquivo do aparelho"; else -> p.url }
            card.addView(Ui.text(this, src, 15f, false, Pal.textDim).apply { maxLines = 2 })
            val info = StringBuilder("${p.channelCount} canais")
            if (p.updatedAt > 0) info.append(" · atualizada em ${fmt.format(Date(p.updatedAt))}")
            if (p.epgUrl.isNotBlank() || p.isXtream) info.append(" · com guia (EPG)")
            if (p.isXtream && p.note.isNotBlank()) info.append("\n${p.note}")
            card.addView(Ui.text(this, info, 15f, false, Pal.textDim))
            if (p.lastError.isNotBlank()) card.addView(Ui.text(this, "⚠ ${p.lastError}", 16f, true, Pal.warn))
            checkResults[p.id]?.let { st ->
                val warn = st.failed || st.kind == ListCheck.Kind.PARTIAL
                val color = if (warn) (Pal.warn) else Pal.accent
                card.addView(Ui.text(this, "Verificação: ${st.label}", 16f, true, color))
            }
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            fun b(label: String, tag: String, f: () -> Unit) = row.addView(Ui.button(this, label, 17f) { f() }.apply { this.tag = "${p.id}:$tag" }, Ui.lp(-2).apply { marginEnd = dp(10); topMargin = dp(10) })
            if (p.builtIn) {
                b(if (hidden) "Mostrar" else "Ocultar", "hide") {
                    if (p.id == Repo.YT_ID) Prefs.showYouTube = hidden else Prefs.showStarter = hidden
                    Repo.refreshVisibility(); Repo.refreshEpg(false)
                }
            } else {
                if (!p.isLocal) b("↻ Atualizar", "ref") { Ui.toast(this, "Atualizando…"); Repo.refresh(p) { e -> Ui.toast(this, e ?: "Lista atualizada: ${p.channelCount} canais") } }
                b("✎ Editar", "edit") { openForm(p, p.isXtream) }
                b("✕ Remover", "del") { Ui.confirm(this, "Remover a lista “${p.name}”?", "Sim, remover") { Repo.remove(p) } }
            }
            card.addView(row)
            box.addView(card, Ui.lp().apply { bottomMargin = dp(14) })
        }
        val again = focusedTag?.let { box.findViewWithTag<android.view.View>(it) }
        (again ?: box.findViewWithTag("add"))?.requestFocus()
    }

    private fun field(hint: String, value: String, type: Int = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI) = EditText(this).apply {
        this.hint = hint; setText(value); setTextColor(Pal.text); setHintTextColor(Pal.textDim)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f); isSingleLine = true; inputType = type
        background = Ui.focusBg(this@ListsActivity, Pal.surface2, 12)
        setPadding(dp(14), dp(12), dp(14), dp(12))
    }

    private fun label(s: String) = Ui.text(this, s, 16f, true, Pal.textDim).apply { setPadding(dp(4), dp(10), 0, dp(4)) }

    private fun openForm(existing: Playlist?, xtream: Boolean = false) {
        if (xtream) { openXtreamForm(existing); return }
        pendingLocalFile?.delete(); pendingLocalFile = null; pendingLocalName = null
        readingFile = false; readGeneration++
        val d = Dialog(this); d.requestWindowFeature(Window.FEATURE_NO_TITLE)
        val form = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(20), dp(20), dp(20))
            background = Ui.rounded(this@ListsActivity, Pal.surface, 20, if (Pal.hc) 3 else 1, Pal.border)
        }
        form.addView(Ui.text(this, if (existing == null) "Adicionar lista" else "Editar lista", 24f, true, Pal.accent))
        form.addView(label("Nome"))
        val name = field("Ex.: Minha lista", existing?.name ?: "", InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES)
        form.addView(name)
        form.addView(label("Endereço da lista (M3U / M3U8)"))
        val url = field("https://…", if (existing?.isLocal == true) "" else existing?.url ?: "")
        formUrl = url
        form.addView(url)
        val fileInfo = Ui.text(this, if (existing?.isLocal == true) "Usando arquivo do aparelho" else "", 15f, false, Pal.textDim)
        form.addView(fileInfo)
        form.addView(Ui.button(this, "📁  Escolher arquivo .m3u / .m3u8 do aparelho", 17f) { pickFile() }, Ui.lp().apply { topMargin = dp(8) })
        form.addView(label("Guia de programação XMLTV (opcional)"))
        val epg = field("https://…/guia.xml ou .xml.gz", existing?.epgUrl ?: "")
        form.addView(epg)
        form.addView(Ui.text(this, "Se ficar vazio, o Tela usa o guia indicado dentro da lista (url-tvg), quando houver.", 14f, false, Pal.textDim))
        form.addView(label("User-Agent (opcional, avançado)"))
        val ua = field("Deixe vazio se não souber", existing?.userAgent ?: "", InputType.TYPE_CLASS_TEXT)
        form.addView(ua)
        form.addView(label("Referer (opcional, avançado)"))
        val ref = field("Deixe vazio se não souber", existing?.referrer ?: "")
        form.addView(ref)
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.END }
        row.addView(Ui.button(this, "Cancelar") { d.dismiss() }, Ui.lp(-2).apply { marginEnd = dp(10); topMargin = dp(16) })
        val save = Ui.button(this, "✓  Salvar", selected = true) {
            if (readingFile) { Ui.toast(this, "Aguarde: ainda estou lendo o arquivo…"); return@button }
            val u = url.text.toString().trim()
            val local = pendingLocalFile
            if (u.isEmpty() && local == null && existing?.isLocal != true) { Ui.toast(this, "Cole o endereço da lista ou escolha um arquivo."); return@button }
            if (u.isNotEmpty() && !(u.startsWith("http://") || u.startsWith("https://"))) { Ui.toast(this, "O endereço precisa começar com http:// ou https://"); return@button }
            val p = existing ?: Playlist(Repo.newId(), "", "")
            p.name = name.text.toString().trim().ifEmpty { pendingLocalName ?: Uri.parse(u).host ?: "Minha lista" }
            if (u.isNotEmpty()) { p.url = u; p.isLocal = false } else if (local != null) p.url = ""
            p.epgUrl = epg.text.toString().trim(); p.userAgent = ua.text.toString().trim(); p.referrer = ref.text.toString().trim()
            val useFile = u.isEmpty() && local != null
            if (useFile) pendingLocalFile = null   // keep the temp file: onDismiss deletes only unsaved picks
            d.dismiss()
            Ui.toast(this, "Carregando a lista…")
            if (useFile && local != null) {
                Repo.addOrUpdateFile(p, local) { err ->
                    Ui.toast(this, err ?: "Pronto! ${p.channelCount} canais carregados.")
                }
            } else {
                Repo.addOrUpdate(p, null) { err ->
                    Ui.toast(this, err ?: "Pronto! ${p.channelCount} canais carregados.")
                }
            }
        }
        saveButton = save
        row.addView(save, Ui.lp(-2).apply { topMargin = dp(16) })
        form.addView(row)
        d.setContentView(ScrollView(this).apply { addView(form) })
        d.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        val w = (resources.displayMetrics.widthPixels * if (resources.displayMetrics.widthPixels > resources.displayMetrics.heightPixels) 0.62f else 0.94f).toInt()
        d.window?.setLayout(w, ViewGroup.LayoutParams.WRAP_CONTENT)
        d.setOnDismissListener {
            formUrl = null; filePickedLabel = null; saveButton = null
            readGeneration++
            readingFile = false
            pendingLocalFile?.delete(); pendingLocalFile = null
        }
        d.show()
        filePickedLabel = fileInfo
        name.requestFocus()
    }

    private var filePickedLabel: TextView? = null

    private fun openXtreamForm(existing: Playlist?) {
        val d = Dialog(this); d.requestWindowFeature(Window.FEATURE_NO_TITLE)
        val form = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(20), dp(20), dp(20))
            background = Ui.rounded(this@ListsActivity, Pal.surface, 20, if (Pal.hc) 3 else 1, Pal.border)
        }
        form.addView(Ui.text(this, if (existing == null) "Login Xtream Codes" else "Editar login Xtream", 24f, true, Pal.accent))
        form.addView(Ui.text(this, "Use os dados que o seu provedor de IPTV (assinatura legal) enviou. A senha fica guardada só neste aparelho, criptografada.", 15f, false, Pal.textDim))
        form.addView(label("Nome"))
        val name = field("Ex.: Minha assinatura", existing?.name ?: "", InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES); form.addView(name)
        form.addView(label("Servidor (com a porta, se tiver)"))
        val server = field("http://servidor.com:8080", existing?.url ?: ""); form.addView(server)
        form.addView(label("Usuário"))
        val user = field("usuário", existing?.xtUser ?: "", InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS); form.addView(user)
        form.addView(label("Senha"))
        val pass = field("senha", existing?.xtPass ?: "", InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD); form.addView(pass)
        form.addView(label("Guia XMLTV (opcional)"))
        val epg = field("Vazio = guia do próprio servidor", existing?.epgUrl ?: ""); form.addView(epg)
        form.addView(label("User-Agent (opcional, avançado)"))
        val ua = field("Deixe vazio se não souber", existing?.userAgent ?: "", InputType.TYPE_CLASS_TEXT); form.addView(ua)
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.END }
        row.addView(Ui.button(this, "Cancelar") { d.dismiss() }, Ui.lp(-2).apply { marginEnd = dp(10); topMargin = dp(16) })
        row.addView(Ui.button(this, "✓  Entrar", selected = true) {
            val srv = Xtream.normalizeServer(server.text.toString())
            if (srv.isEmpty() || user.text.isBlank() || pass.text.isEmpty()) { Ui.toast(this, "Preencha servidor, usuário e senha."); return@button }
            val p = existing ?: Playlist(Repo.newId(), "", "")
            p.type = "xtream"; p.isLocal = false
            p.url = srv; p.xtUser = user.text.toString().trim(); p.xtPass = pass.text.toString()
            p.name = name.text.toString().trim().ifEmpty { Uri.parse(srv).host ?: "Xtream" }
            p.epgUrl = epg.text.toString().trim(); p.userAgent = ua.text.toString().trim()
            d.dismiss(); Ui.toast(this, "Entrando no servidor…")
            Repo.addOrUpdate(p, null) { err -> Ui.toast(this, err ?: "Pronto! ${p.channelCount} canais ao vivo. ${p.note}") }
        }, Ui.lp(-2).apply { topMargin = dp(16) })
        form.addView(row)
        d.setContentView(ScrollView(this).apply { addView(form) })
        d.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        val w = (resources.displayMetrics.widthPixels * if (resources.displayMetrics.widthPixels > resources.displayMetrics.heightPixels) 0.62f else 0.94f).toInt()
        d.window?.setLayout(w, ViewGroup.LayoutParams.WRAP_CONTENT)
        d.show(); name.requestFocus()
    }

    private fun verifyLists() {
        val targets = Repo.playlists.filter { !it.builtIn }
        if (targets.isEmpty()) { Ui.toast(this, "Você ainda não adicionou nenhuma lista para verificar."); return }
        checking = true; render()
        Thread {
            val out = LinkedHashMap<String, ListCheck.Status>()
            for (p in targets) out[p.id] = ListCheck.check(p, if (p.isLocal) Repo.cachedListText(p) else null)
            runOnUiThread {
                checkResults.clear(); checkResults.putAll(out)
                checked.clear(); checked.addAll(ListCheck.failedIds(out))
                checking = false
                val failedNames = targets.filter { out[it.id]?.failed == true }.map { it.name }
                Ui.toast(this, when {
                    failedNames.isEmpty() -> "Verificação concluída: nenhuma lista com erro."
                    failedNames.size == 1 -> "Com erro: ${failedNames[0]}. Confira e exclua se quiser."
                    else -> "Com erro: ${failedNames.joinToString(", ")}. Confira e exclua se quiser."
                })
                render()
            }
        }.start()
    }

    private fun confirmDelete(lists: List<Playlist>, intro: String) {
        val doomed = ListCheck.deletable(lists, lists.map { it.id })
        if (doomed.isEmpty()) { Ui.toast(this, "Nenhuma lista do usuário para excluir."); return }
        val names = doomed.joinToString("\n") { "• ${it.name}" }
        Ui.menu(this, "$intro\n\n$names\n\nAs listas oficiais do Tela não são alteradas.", listOf("Sim, excluir ${doomed.size} ${if (doomed.size == 1) "lista" else "listas"}", "Cancelar")) {
            if (it != 0) return@menu
            Repo.removeAll(doomed.map { p -> p.id })
            doomed.forEach { p -> checkResults.remove(p.id); checked.remove(p.id) }
            Ui.toast(this, if (doomed.size == 1) "Lista removida." else "${doomed.size} listas removidas.")
            render()
        }
    }

    private fun pickFile() {
        val i = Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*")
        try { startActivityForResult(i, 41) } catch (_: ActivityNotFoundException) {
            try { startActivityForResult(Intent(Intent.ACTION_GET_CONTENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*"), 41) }
            catch (_: ActivityNotFoundException) { Ui.toast(this, "Este aparelho não tem seletor de arquivos. Use o endereço (link) da lista.") }
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        val uri = data?.data ?: return
        if (requestCode != 41 || resultCode != RESULT_OK) return
        // 1.4.1: read, copy and check the file in the background, streaming, so big .m3u8 lists don't freeze the screen.
        val gen = ++readGeneration
        readingFile = true
        filePickedLabel?.text = "Lendo arquivo…"
        saveButton?.alpha = 0.5f
        val appCtx = applicationContext
        Thread {
            val res = try { PlaylistFiles.readToTemp(appCtx, uri) } catch (e: Throwable) {
                PlaylistFiles.Result(null, "lista", null, "Não consegui ler o arquivo.")
            }
            runOnUiThread {
                if (gen != readGeneration || isFinishing || isDestroyed) { res.file?.delete(); return@runOnUiThread }
                readingFile = false
                saveButton?.alpha = 1f
                if (!res.ok || res.file == null) {
                    filePickedLabel?.text = res.error ?: M3uParser.MSG_NOT_PLAYLIST
                    Ui.toast(this, res.error ?: M3uParser.MSG_NOT_PLAYLIST)
                    return@runOnUiThread
                }
                pendingLocalFile?.delete()
                pendingLocalFile = res.file
                pendingLocalName = res.listName
                formUrl?.setText("")
                filePickedLabel?.text = "Arquivo escolhido: ${res.displayName} (${res.channels} canais)"
            }
        }.start()
    }
}
