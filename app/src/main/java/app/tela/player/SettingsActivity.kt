package app.tela.player

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.ContentValues
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.widget.LinearLayout
import android.widget.ScrollView
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SettingsActivity : BaseActivity() {
    private lateinit var box: LinearLayout
    private var lastFocusTag: Any? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pad = if (Ui.isTv(this)) dp(40) else dp(14)
        box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(pad, dp(18), pad, dp(30)) }
        setContentView(ScrollView(this).apply { addView(box); isFillViewport = true })
        render()
    }

    private fun render() {
        val ft = currentFocus?.tag ?: lastFocusTag
        box.removeAllViews()
        box.addView(Ui.text(this, "Ajustes", 28f, true, Pal.accent), Ui.lp().apply { bottomMargin = dp(12) })

        section("Leitura e visão")
        val sizes = listOf("Normal", "Grande", "Enorme")
        row("Tamanho do texto: ${sizes[Prefs.textSize]}", "text") {
            Ui.menu(this, "Tamanho do texto", sizes, Prefs.textSize) { Prefs.textSize = it; lastFocusTag = "text"; recreate() }
        }
        box.addView(Ui.text(this, "Exemplo: assim ficam as letras no aplicativo.", 18f, false, Pal.textDim).apply { setPadding(dp(8), 0, 0, dp(10)) })
        row("Alto contraste: ${if (Prefs.highContrast) "Ligado" else "Desligado"}", "hc") {
            Prefs.highContrast = !Prefs.highContrast; lastFocusTag = "hc"; recreate()
        }
        val subs = listOf("Pequena", "Normal", "Grande", "Enorme")
        row("Tamanho da legenda: ${subs[Prefs.subtitleSize]}", "sub") {
            Ui.menu(this, "Tamanho da legenda", subs, Prefs.subtitleSize) { Prefs.subtitleSize = it; lastFocusTag = "sub"; render() }
        }

        section("Canais")
        row("Abrir o último canal ao iniciar: ${if (Prefs.openLastOnStart) "Sim" else "Não"}", "last") {
            Prefs.openLastOnStart = !Prefs.openLastOnStart; lastFocusTag = "last"; render()
        }
        row("Canais públicos gratuitos: ${if (Prefs.showStarter) "Mostrando" else "Ocultos"}", "starter") {
            Prefs.showStarter = !Prefs.showStarter; Repo.refreshVisibility(); Repo.refreshEpg(false); lastFocusTag = "starter"; render()
        }
        section("YouTube")
        row("Canais oficiais no YouTube: ${if (Prefs.showYouTube) "Mostrando" else "Ocultos"}", "ytshow") {
            Prefs.showYouTube = !Prefs.showYouTube; Repo.refreshVisibility(); lastFocusTag = "ytshow"; render()
        }
        val ytModes = listOf("Abrir no app do YouTube (recomendado)", "Tocar no Tela (player oficial do YouTube)")
        row("Como abrir os canais do YouTube: ${if (Prefs.ytMode == 1) "Tocar no Tela" else "App do YouTube"}", "ytmode") {
            Ui.menu(this, "Como abrir os canais do YouTube", ytModes, Prefs.ytMode) { Prefs.ytMode = it; lastFocusTag = "ytmode"; render() }
        }
        box.addView(Ui.text(this, "O Tela não baixa nem extrai vídeos do YouTube: abre o app do YouTube (ou o navegador) ou usa o player oficial do YouTube, com os anúncios e regras do próprio YouTube. Alguns canais não permitem tocar fora do YouTube; nesse caso o Tela oferece abrir no app.", 16f, false, Pal.textDim).apply { setPadding(dp(8), 0, 0, dp(10)) })

        section("Guia")
        row("Atualizar o guia de programação (EPG)", "epg") {
            if (Repo.epgUrls().isEmpty()) Ui.toast(this, "Nenhuma lista tem guia (EPG). Adicione o endereço do guia em Listas › Editar.")
            else { Repo.refreshEpg(true); Ui.toast(this, "Atualizando o guia… pode levar um minuto.") }
        }

        section("Bloqueio infantil")
        if (!Lock.hasPin) {
            row("Criar PIN do bloqueio infantil", "pin") { Lock.createPin(this) { lastFocusTag = "pin"; render() } }
        } else {
            val g = Lock.lockedGroups.size; val c = Lock.lockedChannels.size
            row("Bloquear categorias…  ($g bloqueadas)", "pingroups") { Lock.requireAdmin(this) { groupsMenu() } }
            box.addView(Ui.text(this, "Para bloquear um canal só: segure OK (ou o dedo) sobre ele na lista de canais. Canais bloqueados agora: $c.", 16f, false, Pal.textDim).apply { setPadding(dp(8), 0, 0, dp(10)) })
            row("Trocar o PIN", "pinchange") { Lock.requireAdmin(this) { Lock.createPin(this) { render() } } }
            row("Desligar o bloqueio e apagar o PIN", "pinoff") {
                Lock.requireAdmin(this) { Ui.confirm(this, "Desligar o bloqueio infantil?", "Sim, desligar") { Lock.clearAll(); Repo.refreshVisibility(); lastFocusTag = "pin"; render() } }
            }
        }

        section("Backup (no próprio aparelho, sem nuvem)")
        row("Salvar backup das listas e favoritos", "bk") { backup() }
        row("Restaurar um backup", "rs") { restore() }

        section("Sobre")
        row("Sobre o Tela  ›", "about") { lastFocusTag = "about"; showAbout() }
        box.addView(Ui.text(this, "Tela ${BuildConfig.VERSION_NAME} — reprodutor de listas M3U.\nSem anúncios, sem rastreamento, sem atualizações automáticas.\nO Tela não vende nem fornece canais: ele toca as listas que você adicionar. Use apenas conteúdos que você tem direito de assistir.", 16f, false, Pal.textDim).apply { setPadding(dp(8), 0, 0, 0) })

        (ft?.let { box.findViewWithTag<android.view.View>(it) } ?: box.findViewWithTag("text"))?.requestFocus()
    }

    private fun groupsMenu(selectIdx: Int = 0) {
        val groups = Repo.groups()
        if (groups.isEmpty()) { Ui.toast(this, "Ainda não há categorias."); return }
        val labels = groups.map { (if (Lock.isGroupLocked(it)) "🔒 " else "○ ") + it } + listOf("Pronto")
        Ui.menu(this, "Toque para bloquear/desbloquear", labels, focus = selectIdx) { i ->
            if (i < groups.size) { Lock.toggleGroup(groups[i]); groupsMenu(i) }
            else { Repo.refreshVisibility(); render() }
        }
    }

    private fun section(s: String) = box.addView(Ui.text(this, s, 19f, true, Pal.teal).apply { setPadding(dp(6), dp(20), 0, dp(8)); letterSpacing = 0.02f })

    private fun row(label: String, tag: String, f: () -> Unit) =
        box.addView(Ui.button(this, label, 19f) { f() }.apply { this.tag = tag }, Ui.lp().apply { bottomMargin = dp(10) })

    // ---------- backup ----------
    private fun fileName() = "tela-backup-" + SimpleDateFormat("yyyy-MM-dd-HHmm", Locale.US).format(Date()) + ".json"

    private fun backup() {
        val i = Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("application/json").putExtra(Intent.EXTRA_TITLE, fileName())
        try { startActivityForResult(i, 51) } catch (_: ActivityNotFoundException) { backupToDownloads() }
    }

    private fun restore() {
        val i = Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*")
        try { startActivityForResult(i, 52) } catch (_: ActivityNotFoundException) { restoreFromDownloads() }
    }

    /** For TV boxes without a file picker: save into Download/Tela. */
    private fun backupToDownloads() {
        try {
            val json = Repo.backupJson()
            if (Build.VERSION.SDK_INT >= 29) {
                val cv = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName()); put(MediaStore.Downloads.MIME_TYPE, "application/json")
                    put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/Tela")
                }
                val uri = contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv)!!
                contentResolver.openOutputStream(uri)!!.use { it.write(json.toByteArray()) }
            } else {
                if (checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                    requestPermissions(arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.READ_EXTERNAL_STORAGE), 61); return
                }
                val dir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "Tela").apply { mkdirs() }
                File(dir, fileName()).writeText(json)
            }
            Ui.toast(this, "Backup salvo na pasta Download/Tela do aparelho.")
        } catch (e: Exception) { Ui.toast(this, "Não consegui salvar o backup: ${e.message}") }
    }

    private fun restoreFromDownloads() {
        try {
            val text: String? = if (Build.VERSION.SDK_INT >= 29) {
                var t: String? = null
                contentResolver.query(MediaStore.Downloads.EXTERNAL_CONTENT_URI, arrayOf(MediaStore.Downloads._ID, MediaStore.Downloads.DISPLAY_NAME),
                    "${MediaStore.Downloads.DISPLAY_NAME} LIKE 'tela-backup-%'", null, "${MediaStore.Downloads.DATE_ADDED} DESC")?.use { c ->
                    if (c.moveToFirst()) {
                        val uri = android.content.ContentUris.withAppendedId(MediaStore.Downloads.EXTERNAL_CONTENT_URI, c.getLong(0))
                        t = contentResolver.openInputStream(uri)!!.use { it.readBytes().toString(Charsets.UTF_8) }
                    }
                }
                t
            } else {
                if (checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                    requestPermissions(arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.READ_EXTERNAL_STORAGE), 62); return
                }
                File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "Tela")
                    .listFiles { f -> f.name.startsWith("tela-backup-") }?.maxByOrNull { it.lastModified() }?.readText()
            }
            if (text == null) { Ui.toast(this, "Nenhum backup encontrado na pasta Download/Tela."); return }
            doRestore(text)
        } catch (e: Exception) { Ui.toast(this, "Não consegui ler o backup: ${e.message}") }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (grantResults.firstOrNull() != PackageManager.PERMISSION_GRANTED) { Ui.toast(this, "Sem permissão para a pasta Download."); return }
        if (requestCode == 61) backupToDownloads() else if (requestCode == 62) restoreFromDownloads()
    }

    private fun doRestore(text: String) {
        Ui.confirm(this, "Restaurar este backup? As listas atuais serão substituídas.", "Sim, restaurar") {
            Ui.toast(this, "Restaurando…")
            Repo.restoreJson(text) { n, err ->
                if (err != null) Ui.toast(this, err) else { Ui.toast(this, "Backup restaurado: $n listas."); recreate() }
            }
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        val uri = data?.data
        if (resultCode != RESULT_OK || uri == null) return
        try {
            if (requestCode == 51) {
                contentResolver.openOutputStream(uri, "wt")!!.use { it.write(Repo.backupJson().toByteArray()) }
                Ui.toast(this, "Backup salvo.")
            } else if (requestCode == 52) {
                doRestore(contentResolver.openInputStream(uri)!!.use { it.readBytes().toString(Charsets.UTF_8) })
            }
        } catch (e: Exception) { Ui.toast(this, "Erro: ${e.message}") }
    }
}
