package com.mangoloads.player.ui.glass

import org.junit.Assert.*
import org.junit.Test

class GlassMaterialsTest {
    @Test fun clearDockDoesNotRemoveMenuContrast() {
        val appearance = PlayerAppearance()
        assertEquals(3f, appearance.material(GlassRole.DOCK).blurDp, .001f)
        assertTrue(appearance.material(GlassRole.MENU).veil >= .5f)
        assertEquals(17f, appearance.material(GlassRole.MENU).blurDp, .001f)
    }

    @Test fun accessibilityDoesNotRewritePreferences() {
        val appearance = PlayerAppearance(dockFinish = GlassFinish.TINTED, reduceBlur = true)
        assertEquals(0f, appearance.material(GlassRole.DOCK).blurDp, 0f)
        assertEquals(GlassFinish.TINTED, appearance.dockFinish)
    }
}
