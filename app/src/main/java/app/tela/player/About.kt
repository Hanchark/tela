package app.tela.player

import android.app.Activity
import android.app.Dialog
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

/** 1.4.5: tela "Sobre o Tela" — ícone, nome, versão, descrição e créditos, no visual do próprio Tela. */
object AboutCredits {
    val rows = listOf("Ideias" to "Hanchark", "Desenvolvimento" to "Grok Bot")
    const val NAME = "Tela"
    const val DESCRIPTION = "Reprodutor de listas M3U para TV e celular, com guia de programação, filmes e canais ao vivo do YouTube, " +
        "modo Mundo por país e bloqueio infantil."
    const val NOTE = "Sem anúncios, sem rastreamento, sem atualizações automáticas. O Tela não vende nem fornece canais: " +
        "ele toca as listas que você adicionar. Use apenas conteúdos que você tem direito de assistir."
}

private fun alpha(color: Int, a: Int) = (color and 0x00FFFFFF) or (a shl 24)

fun Activity.showAbout(): Dialog {
    val a = this
    val d = Dialog(a)
    d.requestWindowFeature(Window.FEATURE_NO_TITLE)
    val stroke = if (Pal.hc) 3 else 1
    val panel = LinearLayout(a).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(a.dp(20), a.dp(18), a.dp(20), a.dp(18))
        background = Ui.rounded(a, Pal.surface, 22, stroke, Pal.border)
    }
    // letra grande: o conteudo rola e o OK fica sempre visivel
    val maxScroll = a.resources.displayMetrics.heightPixels - a.dp(230)
    val scroll = object : ScrollView(a) {
        override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
            super.onMeasure(widthMeasureSpec, heightMeasureSpec)
            if (measuredHeight > maxScroll) setMeasuredDimension(measuredWidth, maxScroll)
        }
    }
    val about = LinearLayout(a).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_HORIZONTAL }
    scroll.addView(about)

    // ícone
    about.addView(ImageView(a).apply {
        setImageDrawable(a.packageManager.getApplicationIcon(a.packageName))
        scaleType = ImageView.ScaleType.FIT_CENTER
        contentDescription = "Ícone do Tela"
    }, Ui.lp(a.dp(92), a.dp(92)).apply { topMargin = a.dp(2) })

    // nome logo abaixo do ícone
    about.addView(Ui.text(a, AboutCredits.NAME, 32f, true, Pal.text).apply {
        gravity = Gravity.CENTER; typeface = Ui.medium
    }, Ui.lp().apply { topMargin = a.dp(10) })

    // selo da versão
    about.addView(Ui.text(a, "v${BuildConfig.VERSION_NAME}", 15f, true, Pal.accent).apply {
        gravity = Gravity.CENTER
        background = GradientDrawable().apply {
            setColor(alpha(Pal.accent, 30)); cornerRadius = a.dpf(16f)
            setStroke(a.dp(1).coerceAtLeast(1), alpha(Pal.accent, 120))
        }
        setPadding(a.dp(14), a.dp(4), a.dp(14), a.dp(4))
        contentDescription = "Versão ${BuildConfig.VERSION_NAME}"
    }, Ui.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = a.dp(8) })

    about.addView(Ui.text(a, AboutCredits.DESCRIPTION, 18f, false, Pal.text).apply {
        gravity = Gravity.CENTER; setPadding(a.dp(4), 0, a.dp(4), 0)
    }, Ui.lp().apply { topMargin = a.dp(14) })
    about.addView(Ui.text(a, AboutCredits.NOTE, 15f, false, Pal.textDim).apply {
        gravity = Gravity.CENTER; setPadding(a.dp(4), 0, a.dp(4), 0)
    }, Ui.lp().apply { topMargin = a.dp(8) })

    // créditos
    val credits = LinearLayout(a).apply {
        orientation = LinearLayout.VERTICAL
        background = Ui.rounded(a, Pal.surface2, 16, stroke, Pal.border)
        setPadding(a.dp(16), a.dp(10), a.dp(16), a.dp(10))
    }
    credits.addView(Ui.text(a, "CRÉDITOS", 13f, true, Pal.teal).apply { letterSpacing = 0.16f; setPadding(0, 0, 0, a.dp(4)) })
    AboutCredits.rows.forEachIndexed { i, (k, v) ->
        if (i > 0) credits.addView(View(a).apply { setBackgroundColor(Pal.border) }, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, a.dp(1).coerceAtLeast(1)))
        val r = LinearLayout(a).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
            setPadding(0, a.dp(8), 0, a.dp(8)); minimumHeight = a.dp(40)
            contentDescription = "$k: $v"
        }
        r.addView(Ui.text(a, "$k:", 17f, false, Pal.textDim), Ui.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        r.addView(Ui.text(a, v, 17f, true, Pal.text).apply { gravity = Gravity.END })
        credits.addView(r, Ui.lp())
    }
    about.addView(credits, Ui.lp().apply { topMargin = a.dp(12) })

    val upd = Ui.button(a, "Verificar atualização", 17f, selected = false) {
        AppUpdater.checkAndPrompt(a, "tela", "Tela", BuildConfig.VERSION_NAME)
    }.apply { gravity = Gravity.CENTER; tag = "aboutUpdate" }
    about.addView(upd, Ui.lp().apply { topMargin = a.dp(12) })

    panel.addView(scroll, Ui.lp())
    val ok = Ui.button(a, "OK", 19f, selected = true) { d.dismiss() }.apply { gravity = Gravity.CENTER; tag = "aboutOk" }
    panel.addView(ok, Ui.lp().apply { topMargin = a.dp(14) })

    d.setContentView(panel)
    d.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
    val dm = a.resources.displayMetrics
    val land = a.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val w = if (land) minOf((dm.widthPixels * 0.56f).toInt(), a.dp(560)) else (dm.widthPixels * 0.92f).toInt()
    d.window?.setLayout(w, ViewGroup.LayoutParams.WRAP_CONTENT)
    d.setOnShowListener { ok.requestFocus() }
    d.show()
    return d
}
