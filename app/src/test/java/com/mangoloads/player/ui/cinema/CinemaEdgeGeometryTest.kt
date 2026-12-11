package com.mangoloads.player.ui.cinema

import org.junit.Assert.assertEquals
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
}
