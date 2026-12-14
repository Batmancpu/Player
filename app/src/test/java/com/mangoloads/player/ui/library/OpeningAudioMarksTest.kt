package com.mangoloads.player.ui.library

import kotlin.math.PI
import kotlin.math.sin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class OpeningAudioMarksTest {
    @Test fun actualTimeGridPreservesSilenceAndMissingBins() {
        val marks = OpeningAudioMarks(16_000)
        repeat(8_000) { index ->
            if (index % marks.stride == 0) marks.add(0.0, index * 1_000_000L / 16_000)
        }
        feedTone(marks, atUs = 1_000_000L, hz = 305.0, amplitude = 0.34)
        assertEquals(3, marks.finish().let {
            assertNull(it[0])
            assertNull(it[1])
            assertNotNull(it[2])
            it.size
        })
    }

    @Test fun normalizedBandMarksSurviveGainButSeparateDifferentSources() {
        fun mark(hz: Double, amplitude: Double) = OpeningAudioMarks(16_000).let {
            feedTone(it, 0, hz, amplitude)
            it.finish().single()
        }
        val common = mark(305.0, 0.34)
        assertNotNull(common)
        assertEquals(common, mark(305.0, 0.60))
        assertNotEquals(common, mark(1_225.0, 0.34))
    }

    @Test fun incompleteBinAndOutOfRangeDataCannotInventUsableMarks() {
        val marks = OpeningAudioMarks(16_000)
        repeat(160) { index -> marks.add(0.9, index * 250L) }
        marks.add(0.8, -100L)
        marks.add(0.8, OpeningAudioLimitUs)
        assertEquals(listOf(null), marks.finish())
    }

    private fun feedTone(marks: OpeningAudioMarks, atUs: Long, hz: Double, amplitude: Double) {
        repeat(8_000) { index ->
            if (index % marks.stride == 0) marks.add(
                amplitude * sin(2 * PI * hz * index / 16_000.0),
                atUs + index * 1_000_000L / 16_000,
            )
        }
    }
}
