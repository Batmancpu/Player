package com.mangoloads.player.ui.glass

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GlassQualityBudgetTest {
    @Test fun defaultAndOldMissingPreferencePreserveReferenceOptics() {
        assertEquals(GlassQualityBudget.FULL, GlassQualityBudget.from(1f))
        assertEquals(GlassQualityBudget.FULL, GlassQualityBudget.from(Float.NaN))
        assertEquals(1f, GlassQualityBudget.FULL.blurRadiusScale, 0f)
        assertTrue(GlassQualityBudget.FULL.depth)
    }

    @Test fun lowerTiersReduceDecorativeWorkWithoutReplacingTheSurface() {
        assertEquals(GlassQualityBudget.FULL, GlassQualityBudget.from(.75f))
        assertEquals(GlassQualityBudget.BALANCED, GlassQualityBudget.from(.74f))
        assertEquals(GlassQualityBudget.BALANCED, GlassQualityBudget.from(.5f))
        assertEquals(GlassQualityBudget.LIGHT, GlassQualityBudget.from(.49f))
        assertEquals(GlassQualityBudget.LIGHT, GlassQualityBudget.from(.25f))
        assertFalse(GlassQualityBudget.LIGHT.depth)
        assertEquals(0f, GlassQualityBudget.LIGHT.blurRadiusScale, 0f)
    }
}
