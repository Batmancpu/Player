package com.mangoloads.player.ui.cinema

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CinemaEdgeGeometryTest {
    @Test fun halvesLegacyExtentWithoutShrinkingSystemInset() {
        assertEquals(58f, progressiveEdgeExtentDp(24f, 1f), .001f)
        assertEquals(29f, progressiveEdgeExtentDp(24f), .001f)
        for (inset in 0..100) {
            val result = progressiveEdgeExtentDp(inset.toFloat())
            assertTrue(result >= inset)
            assertEquals(maxOf(inset.toFloat(), (inset + 34f) * .5f), result, .001f)
        }
    }
    @Test fun homeHeaderRetreatsWithDisplacementAndReturnsAtZero() {
        val samples = listOf(0f, 12f, 28f, 44f, 64f, 80f, 140f).map(::homeHeaderPose)
        assertEquals(1f, samples.first().alpha, .001f)
        assertEquals(0f, samples.last().alpha, .001f)
        assertTrue(samples.zipWithNext().all { (a, b) -> a.alpha >= b.alpha && a.translationDp >= b.translationDp })
        assertTrue(samples.first().interactive)
        assertFalse(samples[2].interactive)
        assertEquals(-29.48f, samples[3].translationDp, .1f)
        assertEquals(samples.first(), homeHeaderPose(-30f))
    }
}
