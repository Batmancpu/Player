package com.mangoloads.player.ui.cinema

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class ArtworkPullResistanceTest {
    private val resistance = ArtworkPullResistance(140f)

    @Test fun reverseRepaysVisiblePullAndLeavesRemainingMovementForContent() {
        assertEquals(70f, resistance.visible(140f), 0.001f)
        val repayment = resistance.repay(140f, 100f)
        assertEquals(0f, repayment.raw, 0f)
        assertEquals(70f, repayment.consumed, 0f)
        assertEquals(30f, 100f - repayment.consumed, 0f)
    }

    @Test fun partialReversalIsFingerFollowingAndForwardDragDoesNotRepay() {
        val repayment = resistance.repay(140f, 30f)
        assertEquals(40f, resistance.visible(repayment.raw), 0.001f)
        assertEquals(ArtworkPullResistance.Repayment(repayment.raw, 0f), resistance.repay(repayment.raw, -20f))
        assertEquals(ArtworkPullResistance.Repayment(0f, 0f), resistance.repay(0f, 100f))
    }

    @Test fun reversalNeverConsumesMoreThanMovementOrVisibleDisplacement() {
        val random = Random(42)
        repeat(10_000) {
            val raw = random.nextFloat() * 10_000f
            val reverse = random.nextFloat() * 160f
            val repayment = resistance.repay(raw, reverse)
            assertTrue(repayment.raw in 0f..raw)
            assertTrue(repayment.consumed in 0f..reverse)
            assertEquals(resistance.visible(raw) - resistance.visible(repayment.raw), repayment.consumed, 0.001f)
        }
    }
}
