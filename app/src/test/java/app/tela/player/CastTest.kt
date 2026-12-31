package app.tela.player

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CastTest {
    @Test fun menuCopy() {
        assertEquals("Transmitir", Cast.MENU_TITLE)
        assertEquals("Enviar para Web Video Caster", Cast.OPTION_WVC)
        assertEquals("Espelhar a tela do celular", Cast.OPTION_MIRROR)
        assertEquals("Puxe a barra de notificações e toque em Transmitir tela / Smart View", Cast.TIP)
    }

    @Test fun mirrorOrder() {
        val actions = Cast.mirrorTargets.map { it.action }
        assertEquals("android.settings.CAST_SETTINGS", actions.first())
        assertEquals("android.settings.WIFI_DISPLAY_SETTINGS", actions[1])
        assertEquals("android.settings.WIRELESS_SETTINGS", actions[actions.size - 2])
        assertEquals("android.settings.DISPLAY_SETTINGS", actions.last())
        assertTrue(actions.indexOf("android.settings.CAST_SETTINGS") < actions.indexOf("com.samsung.wfd.LAUNCH_WFD_PICKER_DIALOG"))
        assertTrue(actions.indexOf("miui.intent.action.WIFI_DISPLAY") < actions.indexOf("android.settings.WIRELESS_SETTINGS"))
    }

    @Test fun vendorFallbacks() {
        val pkgs = Cast.mirrorTargets.mapNotNull { it.packageName }.toSet()
        assertTrue(pkgs.contains("com.samsung.android.smartmirroring"))
        assertTrue(pkgs.contains("com.xiaomi.miplay"))
        assertTrue(pkgs.contains("com.xiaomi.mitv.smartshare"))
        assertTrue(pkgs.contains("com.huawei.android.wfdft"))
        val samsungClass = Cast.mirrorTargets.any {
            it.packageName == "com.samsung.android.smartmirroring" &&
                it.className == "com.samsung.android.smartmirroring.CastingActivity"
        }
        assertTrue(samsungClass)
    }
}
