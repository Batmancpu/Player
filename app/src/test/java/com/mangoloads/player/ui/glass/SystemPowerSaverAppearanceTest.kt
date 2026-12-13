package com.mangoloads.player.ui.glass

import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class SystemPowerSaverAppearanceTest {
    @Test fun temporaryMatteMaterialPreservesSavedOpticsAndMotion() {
        val saved = PlayerAppearance(amoledBackgrounds = true, glassMotion = true, reduceMotion = false)
            .with(GlassAdjustment.REFRACTION, .87f)
        assertEquals(saved.copy(reduceBlur = true), saved.forSystemPowerSaver(true))
        assertSame(saved, saved.forSystemPowerSaver(false))
        assertEquals(false, saved.reduceBlur)
        val explicitlySolid = saved.copy(reduceBlur = true)
        assertSame(explicitlySolid, explicitlySolid.forSystemPowerSaver(true))
        assertSame(explicitlySolid, explicitlySolid.forSystemPowerSaver(false))
    }
}
