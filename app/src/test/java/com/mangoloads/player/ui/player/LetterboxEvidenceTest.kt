package com.mangoloads.player.ui.player

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LetterboxEvidenceTest {
    private val w = 96
    private val h = 54
    private val run = 80_000L
    private val time = listOf(5_000L, 18_000L, 35_000L, 58_000L, 73_000L)

    @Test fun stableHorizontalAndVerticalBarsLeaveAnExtraCellIntact() {
        assertEquals(LetterboxInsets(w, h, 0, 7, 0, 7),
            detect(time.mapIndexed { i, t -> LetterboxSample(t, frame(top = if (i == 3) 9 else 8, bottom = 8, brightness = 64 + i * 15)) }))
        assertEquals(LetterboxInsets(w, h, 12, 0, 12, 0),
            detect(time.mapIndexed { i, t -> LetterboxSample(t, frame(left = 13, right = 13, brightness = 70 + i * 14)) }))
    }

    @Test fun rejectsFadesDarkFramingAndOneSidedOrVaryingBorders() {
        val samples = time.map { LetterboxSample(it, frame(top = 8, bottom = 8)) }
        assertNull(detect(samples.dropLast(1) + LetterboxSample(time.last(), frame(top = 8, bottom = 8, brightness = 30))))
        assertNull(detect(samples.dropLast(1) + LetterboxSample(time.last(), frame(top = 8, bottom = 4))))
        assertNull(detect(samples.dropLast(1) + LetterboxSample(time.last(), frame(top = 6, bottom = 6))))
        assertNull(detect(samples.dropLast(1) + LetterboxSample(time.last(), frame())))
        assertNull(detect(samples.dropLast(1) + LetterboxSample(time.last(), frame(left = 8, right = 8))))
    }

    @Test fun rejectsAnyBrightInkInTheProposedBakedBar() {
        val samples = time.map { LetterboxSample(it, frame(top = 8, bottom = 8)) }
        val burnedCaption = frame(top = 8, bottom = 8).apply {
            for (x in 36..60) this[(h - 3) * w + x] = 90.toByte()
        }
        assertNull(detect(samples.dropLast(1) + LetterboxSample(time.last(), burnedCaption)))
    }

    @Test fun rejectsDuplicateReturnedFrameTimesAndEvidenceOnlyNearTheOpening() {
        assertNull(detect(time.map { LetterboxSample(5_000L, frame(top = 8, bottom = 8)) }))
        assertNull(detect(List(5) { i -> LetterboxSample((i + 1) * 900L, frame(top = 8, bottom = 8)) }))
        assertNull(detect(time.map { LetterboxSample(it, frame(top = 8, bottom = 8)) }.take(4)))
    }

    private fun detect(evidence: List<LetterboxSample>) = LetterboxEvidence.detect(w, h, run, evidence)

    private fun frame(top: Int = 0, bottom: Int = 0, left: Int = 0, right: Int = 0, brightness: Int = 96) =
        ByteArray(w * h) { i ->
            val x = i % w
            val y = i / w
            if (x < left || x >= w - right || y < top || y >= h - bottom) 2 else brightness.toByte()
        }
}
