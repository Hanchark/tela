package app.tela.player

import android.content.Context
import android.content.SharedPreferences

object Prefs {
    private lateinit var sp: SharedPreferences
    fun init(c: Context) { sp = c.getSharedPreferences("tela", Context.MODE_PRIVATE) }
    val raw: SharedPreferences get() = sp

    /** 0 Normal, 1 Grande, 2 Enorme */
    var textSize: Int
        get() = sp.getInt("textSize", 0); set(v) = sp.edit().putInt("textSize", v).apply()
    var highContrast: Boolean
        get() = sp.getBoolean("highContrast", false); set(v) = sp.edit().putBoolean("highContrast", v).apply()
    /** 0 Pequena, 1 Normal, 2 Grande, 3 Enorme */
    var subtitleSize: Int
        get() = sp.getInt("subtitleSize", 2); set(v) = sp.edit().putInt("subtitleSize", v).apply()
    var openLastOnStart: Boolean
        get() = sp.getBoolean("openLast", false); set(v) = sp.edit().putBoolean("openLast", v).apply()
    var showStarter: Boolean
        get() = sp.getBoolean("showStarter", true); set(v) = sp.edit().putBoolean("showStarter", v).apply()
    var showYouTube: Boolean
        get() = sp.getBoolean("showYouTube", true); set(v) = sp.edit().putBoolean("showYouTube", v).apply()
    /** YouTube channels: 0 = open in the YouTube app (default), 1 = play inside Tela via the official embed. */
    var ytMode: Int
        get() = sp.getInt("ytMode", 0); set(v) = sp.edit().putInt("ytMode", v).apply()
    /** 0 Ajustar, 1 Esticar, 2 Zoom */
    var aspectMode: Int
        get() = sp.getInt("aspect", 0); set(v) = sp.edit().putInt("aspect", v).apply()
    var lastChannel: String
        get() = sp.getString("lastChannel", "") ?: ""; set(v) = sp.edit().putString("lastChannel", v).apply()
    var lastGroup: String
        get() = sp.getString("lastGroup", "") ?: ""; set(v) = sp.edit().putString("lastGroup", v).apply()

    val fontScale: Float get() = when (textSize) { 1 -> 1.3f; 2 -> 1.65f; else -> 1.0f }
    val subtitleFraction: Float get() = when (subtitleSize) { 0 -> 0.045f; 1 -> 0.0533f; 3 -> 0.095f; else -> 0.07f }

    fun exportMap(): Map<String, Any?> = mapOf(
        "textSize" to textSize, "highContrast" to highContrast, "subtitleSize" to subtitleSize,
        "openLast" to openLastOnStart, "showStarter" to showStarter, "aspect" to aspectMode,
        "showYouTube" to showYouTube, "ytMode" to ytMode,
    )
}
