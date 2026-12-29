package com.mangoloads.player.ui.glass

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SustainedGlassBudgetTest {
    private val target = 16_666_667L

    @Test fun briefJankWarmupAndInvalidSamplesDoNotChangeQuality() {
        val p = SustainedGlassBudget()
        repeat(200) { assertNull(p.record(24_000_000, -1, it * 16L)) }
        // First 12 frames are post-resume warmup (shader compile / initial decode).
        repeat(12) { assertNull(p.record(40_000_000, target, 1_000L + it * 40L)) }
        assertNull(p.record(40_000_000, target, 4_000))
        repeat(80) { assertNull(p.record(9_000_000, target, 4_020L + it * 16L)) }
        assertEquals(GlassQualityBudget.FULL, p.budget)
    }

    @Test fun severeFramesAndDroppedReportsStillLowerTheBudget() {
        val p = SustainedGlassBudget()
        repeat(12) { assertNull(p.record(8_000_000, target, 100L + it * 16L)) }
        val lowered = (0 until 4).mapNotNull {
            p.record(2_000_000_000L, target, 1_000L + it * 2_000L, dropped = 2)
        }
        assertEquals(listOf(GlassQualityBudget.LIGHT), lowered)
        assertEquals(GlassQualityBudget.LIGHT, p.budget)
    }

    @Test fun sustainedMissesDropOneTierAtATimeAndCoolingRecoversWithHysteresis() {
        val p = SustainedGlassBudget()
        repeat(12) { assertNull(p.record(8_000_000, target, 100L + it * 16L)) }
        val lowered = (0 until 200).mapNotNull { p.record(25_000_000, target, 1_000L + it * 30L) }
        assertEquals(listOf(GlassQualityBudget.BALANCED, GlassQualityBudget.LIGHT), lowered)
        repeat(48) { assertNull(p.record(8_000_000, target, 7_500L + it * 16L)) }
        assertEquals(GlassQualityBudget.LIGHT, p.budget)
        val restored = (0 until 400).mapNotNull { p.record(8_000_000, target, 9_500L + it * 16L) }
        assertEquals(listOf(GlassQualityBudget.BALANCED, GlassQualityBudget.FULL), restored)
    }
}
