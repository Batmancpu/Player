package com.mangoloads.player.ui.glass

import org.junit.Assert.*
import org.junit.Test

class GlassMaterialsTest {
    @Test fun glasmioAppearanceMapsClarityAndGlassPreference() {
        val appearance = PlayerAppearance()
        val mapped = appearance.toGlasmioAppearance(glassEnabled = true)
        assertFalse(mapped.reduceTransparency)
        assertEquals(0.5f, mapped.glassDiffusion, 0.001f)
        assertEquals(GlassFinish.CLEAR, appearance.dockFinish)
        assertEquals(GlassFinish.REGULAR, appearance.panelFinish)
    }

    @Test fun accessibilityDoesNotRewritePreferences() {
        val appearance = PlayerAppearance(dockFinish = GlassFinish.TINTED, reduceBlur = true)
        val mapped = appearance.toGlasmioAppearance(glassEnabled = true)
        assertTrue(mapped.reduceTransparency)
        assertEquals(GlassFinish.TINTED, appearance.dockFinish)
        assertTrue(appearance.toGlasmioAppearance(glassEnabled = false).reduceTransparency)
    }
}
