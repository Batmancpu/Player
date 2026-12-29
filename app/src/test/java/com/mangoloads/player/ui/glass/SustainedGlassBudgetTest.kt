package com.mangoloads.player.ui.glass

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SustainedGlassBudgetTest {
    private val deadline = 16_666_667L

    @Test
    fun briefStartStallsAndModerate25msFramesDoNotKillGlass() {
        val policy = SustainedGlassBudget()
        // 12 warmup frames ignored.
        repeat(12) { assertNull(policy.record(40_000_000L, deadline, 100L + it)) }
        // Single bad window does not step down.
        repeat(24) { assertNull(policy.record(25_000_000L, deadline, 2_000L + it)) }
        // Even sustained 25 ms frames may step FULL -> BALANCED, never killing glass via LIGHT.
        var last: GlassQualityBudget? = null
        repeat(24 * 8) {
            policy.record(25_000_000L, deadline, 3_000L + it * 25L)?.let { last = it }
        }
        assertEquals(GlassQualityBudget.BALANCED, policy.budget)
        assertEquals(GlassQualityBudget.BALANCED, last)
    }

    @Test
    fun sustainedSevereStallsStepDownToLightAndFastFramesRecover() {
        val policy = SustainedGlassBudget()
        repeat(12) { policy.record(8_000_000L, deadline, 100L + it) }
        var time = 2_000L
        var sawBalanced = false
        var sawLight = false
        repeat(24 * 12) {
            time += 50L
            when (policy.record(50_000_000L, deadline, time, dropped = 1)) {
                GlassQualityBudget.BALANCED -> sawBalanced = true
                GlassQualityBudget.LIGHT -> sawLight = true
                else -> Unit
            }
        }
        assertEquals(true, sawBalanced)
        assertEquals(true, sawLight)
        assertEquals(GlassQualityBudget.LIGHT, policy.budget)
        var recoveredBalanced = false
        var recoveredFull = false
        repeat(24 * 6) {
            time += 50L
            when (policy.record(8_000_000L, deadline, time)) {
                GlassQualityBudget.BALANCED -> recoveredBalanced = true
                GlassQualityBudget.FULL -> recoveredFull = true
                else -> Unit
            }
        }
        assertEquals(true, recoveredBalanced)
        assertEquals(true, recoveredFull)
        assertEquals(GlassQualityBudget.FULL, policy.budget)
    }

    @Test
    fun severeMultiSecondStallsDropQuicklyToLight() {
        val policy = SustainedGlassBudget()
        repeat(12) { policy.record(8_000_000L, deadline, 100L + it) }
        assertNull(policy.record(1_500_000_000L, deadline, 1_000L))
        assertNull(policy.record(1_500_000_000L, deadline, 2_500L))
        assertNull(policy.record(1_500_000_000L, deadline, 4_000L))
        assertEquals(GlassQualityBudget.LIGHT, policy.record(1_500_000_000L, deadline, 5_500L))
    }
}
