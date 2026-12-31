package app.tela.player

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent

/**
 * Phone-only "📡 Transmitir" menu: send the stream to Web Video Caster, or open
 * the system / vendor screen-mirroring settings (Smart View, MIUI wireless
 * display, etc.). Hidden on TV. YouTube channels keep Wvc's existing hand-off
 * (open in the YouTube app to cast from there).
 */
object Cast {
    const val MENU_TITLE = "Transmitir"
    const val OPTION_WVC = "Enviar para Web Video Caster"
    const val OPTION_MIRROR = "Espelhar a tela do celular"
    const val TIP = "Puxe a barra de notificações e toque em Transmitir tela / Smart View"

    data class Target(
        val action: String? = null,
        val packageName: String? = null,
        val className: String? = null,
    )

    /**
     * Ordered screens to try for wireless display / screen mirroring.
     * Official Cast settings first, then vendor Smart View / wireless display
     * activities, then generic wireless and display settings. Pure data so
     * unit tests can check the order without a device.
     */
    val mirrorTargets: List<Target> = listOf(
        Target(action = "android.settings.CAST_SETTINGS"),
        Target(action = "android.settings.WIFI_DISPLAY_SETTINGS"),
        // Samsung Smart View
        Target(
            packageName = "com.samsung.android.smartmirroring",
            className = "com.samsung.android.smartmirroring.CastingActivity",
        ),
        Target(action = "com.samsung.wfd.LAUNCH_WFD_PICKER_DIALOG"),
        Target(
            packageName = "com.samsung.android.smartmirroring",
            className = "com.samsung.android.smartmirroring.SmartMirroring",
        ),
        // Xiaomi / MIUI wireless display
        Target(action = "miui.intent.action.WIFI_DISPLAY"),
        Target(
            packageName = "com.xiaomi.miplay",
            className = "com.xiaomi.miplay.ui.share.ShareActivity",
        ),
        Target(
            packageName = "com.xiaomi.mitv.smartshare",
            className = "com.xiaomi.mitv.smartshare.MainActivity",
        ),
        // Huawei / Honor wireless projection
        Target(
            packageName = "com.huawei.android.wfdft",
            className = "com.huawei.android.wfdft.ui.WfdFtActivity",
        ),
        Target(action = "android.settings.WIRELESS_SETTINGS"),
        Target(action = "android.settings.DISPLAY_SETTINGS"),
    )

    fun showMenu(a: Activity, c: Channel, pause: () -> Unit) {
        Ui.menu(a, MENU_TITLE, listOf(OPTION_WVC, OPTION_MIRROR)) { i ->
            when (i) {
                0 -> { pause(); Wvc.send(a, c) }
                1 -> openMirrorSettings(a)
            }
        }
    }

    fun openMirrorSettings(a: Activity) {
        for (t in mirrorTargets) {
            val intent = Intent().apply {
                t.action?.let { action = it }
                if (t.packageName != null && t.className != null) {
                    setClassName(t.packageName, t.className)
                }
            }
            try {
                a.startActivity(intent)
                return
            } catch (_: ActivityNotFoundException) {
            } catch (_: SecurityException) {
            } catch (_: Exception) {
            }
        }
        Ui.toast(a, TIP)
    }
}
