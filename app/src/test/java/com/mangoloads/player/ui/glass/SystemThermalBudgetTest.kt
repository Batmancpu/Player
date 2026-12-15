package com.mangoloads.player.ui.glass

import android.os.PowerManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class SystemThermalBudgetTest {
    @Test fun reportedSeverityOnlyControlsOptionalWork() {
        assertEquals(SystemThermalBudget.NORMAL, SystemThermalBudget.fromStatus(PowerManager.THERMAL_STATUS_LIGHT))
        assertEquals(SystemThermalBudget.WARM, SystemThermalBudget.fromStatus(PowerManager.THERMAL_STATUS_MODERATE))
        assertEquals(SystemThermalBudget.HOT, SystemThermalBudget.fromStatus(PowerManager.THERMAL_STATUS_SEVERE))
        assertEquals(SystemThermalBudget.HOT, SystemThermalBudget.fromStatus(PowerManager.THERMAL_STATUS_SHUTDOWN))
        assertEquals(SystemThermalBudget.NORMAL, SystemThermalBudget.fromStatus(Int.MIN_VALUE))
        assertTrue(SystemThermalBudget.WARM.deferOptionalWork)
        assertTrue(SystemThermalBudget.HOT.deferOptionalWork)
        assertFalse(SystemThermalBudget.NORMAL.deferOptionalWork)
    }

    @Test fun warmthRespectsLowerSavedCapAndCoolingReturnsSavedAppearance() {
        val high = PlayerAppearance(amoledBackgrounds = true, glassMotion = true)
        val warm = high.forSystemThermalBudget(SystemThermalBudget.WARM)
        assertEquals(GlassQualityBudget.BALANCED, warm.qualityBudget)
        assertFalse(warm.reduceBlur)
        assertTrue(warm.amoledBackgrounds)
        val low = high.with(GlassAdjustment.GRAPHICS_QUALITY, .25f)
        assertSame(low, low.forSystemThermalBudget(SystemThermalBudget.WARM))
        val hot = high.forSystemThermalBudget(SystemThermalBudget.HOT)
        assertTrue(hot.reduceBlur)
        assertTrue(hot.glassMotion)
        assertSame(high, high.forSystemThermalBudget(SystemThermalBudget.NORMAL))
        assertEquals(GlassQualityBudget.FULL, high.qualityBudget)
        assertFalse(high.reduceBlur)
    }
}
