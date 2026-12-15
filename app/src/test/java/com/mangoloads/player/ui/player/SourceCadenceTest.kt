package com.mangoloads.player.ui.player

import org.junit.Assert.assertEquals
import org.junit.Test

class SourceCadenceTest {
    @Test fun usesSourceCadenceWhenARealIntegerMultipleExists() {
        val modes = floatArrayOf(60f, 120f, 100f)
        for (fps in floatArrayOf(24f, 25f, 30f, 50f, 60f, 24_000f / 1_001f, 30_000f / 1_001f)) {
            assertEquals(fps, SourceCadence.compatibleVote(fps, modes), 0f)
        }
    }

    @Test fun neverForcesUnsupportedModesAndClearsInvalidEvidence() {
        val sixty = floatArrayOf(60f)
        for (fps in floatArrayOf(24f, 25f, Float.NaN, Float.POSITIVE_INFINITY, -1f, 0f, 160f)) {
            assertEquals(0f, SourceCadence.compatibleVote(fps, sixty), 0f)
        }
        assertEquals(0f, SourceCadence.compatibleVote(30f, floatArrayOf()), 0f)
    }

    @Test fun displayModesMustMatchMeasuredCadenceRatherThanJustBeFaster() {
        assertEquals(0f, SourceCadence.compatibleVote(24f, floatArrayOf(90f, 100f, 144.8f)), 0f)
        assertEquals(24f, SourceCadence.compatibleVote(24f, floatArrayOf(144f)), 0f)
    }
}
