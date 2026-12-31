package app.tela.player

import android.app.Activity
import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.text.Editable
import android.text.InputFilter
import android.text.InputType
import android.text.TextWatcher
import android.util.TypedValue
import android.view.Gravity
import android.view.Window
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.LinearLayout
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom

/** Parental lock: 4-digit PIN, locked channels and locked groups. */
object Lock {
    /** Unlocked for this app session after the PIN was typed to watch a locked channel. */
    var session = false

    private val sp get() = Prefs.raw
    val hasPin get() = sp.getString("pinHash", "").orEmpty().isNotEmpty()

    private fun hash(pin: String, salt: String): String =
        MessageDigest.getInstance("SHA-256").digest((salt + ":" + pin).toByteArray()).joinToString("") { "%02x".format(it) }

    fun setPin(pin: String) {
        val salt = ByteArray(12).also { SecureRandom().nextBytes(it) }.joinToString("") { "%02x".format(it) }
        sp.edit().putString("pinSalt", salt).putString("pinHash", hash(pin, salt)).apply()
    }
    fun check(pin: String) = hasPin && hash(pin, sp.getString("pinSalt", "").orEmpty()) == sp.getString("pinHash", "")
    fun clearAll() { sp.edit().remove("pinHash").remove("pinSalt").remove("lockedCh").remove("lockedGr").apply(); session = false }

    private fun set(key: String): MutableSet<String> = runCatching {
        val a = JSONArray(sp.getString(key, "[]")); (0 until a.length()).mapTo(LinkedHashSet()) { a.getString(it) }
    }.getOrDefault(LinkedHashSet())
    private fun save(key: String, v: Set<String>) = sp.edit().putString(key, JSONArray(v.toList()).toString()).apply()

    val lockedChannels get() = set("lockedCh")
    val lockedGroups get() = set("lockedGr")

    fun isGroupLocked(g: String) = hasPin && g in lockedGroups
    fun isLocked(c: Channel) = hasPin && (c.key in lockedChannels || c.url in lockedChannels || c.group.ifBlank { "Sem categoria" } in lockedGroups)
    /** Locked and not unlocked for this session. */
    fun blocks(c: Channel) = !session && isLocked(c)

    fun toggleChannel(c: Channel): Boolean { val s = lockedChannels; val had = s.remove(c.key) || s.remove(c.url); if (!had) s.add(c.key); save("lockedCh", s); return !had }
    fun toggleGroup(g: String): Boolean { val s = lockedGroups; val now = if (!s.remove(g)) { s.add(g); true } else false; save("lockedGr", s); return now }

    fun exportTo(o: JSONObject) {
        if (!hasPin) return
        o.put("pinHash", sp.getString("pinHash", "")); o.put("pinSalt", sp.getString("pinSalt", ""))
        o.put("lockedCh", JSONArray(lockedChannels.toList())); o.put("lockedGr", JSONArray(lockedGroups.toList()))
    }
    fun importFrom(o: JSONObject) {
        if (!o.has("pinHash")) return
        sp.edit().putString("pinHash", o.getString("pinHash")).putString("pinSalt", o.optString("pinSalt"))
            .putString("lockedCh", o.optJSONArray("lockedCh")?.toString() ?: "[]")
            .putString("lockedGr", o.optJSONArray("lockedGr")?.toString() ?: "[]").apply()
    }

    // ---------------- dialogs ----------------
    /** Runs [ok] if the channel is free, or after the right PIN (which unlocks the session). */
    fun guard(a: Activity, c: Channel, ok: () -> Unit) {
        if (!blocks(c)) { ok(); return }
        askPin(a, "Canal bloqueado. Digite o PIN:") { session = true; ok() }
    }

    /** Asks the PIN for changing lock settings (always asked). If no PIN exists, offers to create one. */
    fun requireAdmin(a: Activity, ok: () -> Unit) {
        if (!hasPin) createPin(a, ok) else askPin(a, "Digite o PIN do bloqueio:", ok)
    }

    fun createPin(a: Activity, done: () -> Unit) {
        pinDialog(a, "Crie um PIN de 4 números para o bloqueio infantil") { first ->
            pinDialog(a, "Digite o mesmo PIN de novo para confirmar") { second ->
                if (first == second) { setPin(first); Ui.toast(a, "PIN criado. Guarde esse número!"); done() }
                else Ui.toast(a, "Os dois PINs não são iguais. Tente de novo.")
            }
        }
    }

    fun askPin(a: Activity, title: String, ok: () -> Unit) {
        pinDialog(a, title) { pin -> if (check(pin)) ok() else Ui.toast(a, "PIN incorreto.") }
    }

    private fun pinDialog(a: Activity, title: String, onPin: (String) -> Unit) {
        val d = Dialog(a); d.requestWindowFeature(Window.FEATURE_NO_TITLE)
        val box = LinearLayout(a).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_HORIZONTAL
            setPadding(a.dp(24), a.dp(22), a.dp(24), a.dp(22))
            background = Ui.rounded(a, Pal.surface, 20, if (Pal.hc) 3 else 1, Pal.border)
        }
        box.addView(Ui.text(a, "🔒  $title", 21f, true).apply { gravity = Gravity.CENTER })
        val et = EditText(a).apply {
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
            filters = arrayOf(InputFilter.LengthFilter(4))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 34f); setTextColor(Pal.text); gravity = Gravity.CENTER
            letterSpacing = 0.5f; hint = "••••"; setHintTextColor(Pal.textDim)
            background = Ui.focusBg(a, Pal.surface2, 14); imeOptions = EditorInfo.IME_ACTION_DONE
            setPadding(a.dp(16), a.dp(10), a.dp(16), a.dp(10))
        }
        var sent = false
        fun submit() { val p = et.text.toString(); if (p.length == 4 && !sent) { sent = true; d.dismiss(); onPin(p) } }
        et.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a1: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a1: Int, b: Int, c: Int) {}
            override fun afterTextChanged(s: Editable?) { if ((s?.length ?: 0) == 4) submit() }
        })
        et.setOnEditorActionListener { _, _, _ -> submit(); true }
        box.addView(et, LinearLayout.LayoutParams(a.dp(220), -2).apply { topMargin = a.dp(16) })
        box.addView(Ui.text(a, "Use os números do controle remoto ou do teclado.", 15f, false, Pal.textDim).apply { gravity = Gravity.CENTER; setPadding(0, a.dp(10), 0, 0) })
        box.addView(Ui.button(a, "Cancelar") { d.dismiss() }, LinearLayout.LayoutParams(-2, -2).apply { topMargin = a.dp(14) })
        d.setContentView(box)
        d.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        d.show(); et.requestFocus()
    }
}
