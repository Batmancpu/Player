package com.mangoloads.player.ui.privacy

import org.junit.Assert.*
import org.junit.Test

class LiveOpticalDiagnosticTest {
    @Test fun summarizesSubmittedClampedUniformsFromMultipleRealPatches() {
        val sample = LiveOpticalDrawSample(DiagnosticPixels(318, 642))
        sample.record(4f, 6f, 10f, 1.2f, .2f, 12f, 70, 48, true)
        sample.record(5f, 8.1f, 18f, 1.2f, .2f, 12f, 72, 49)
        val observed = sample.finish("ANGLE Synthetic")
        val text = buildString { observed.appendTo(this) }
        assertEquals(2, observed.submittedPatches)
        assertEquals(1, observed.clippedPatches)
        assertEquals(SubmittedOpticalRange(70f, 72f), observed.scissorWidthPx)
        assertEquals(SubmittedOpticalRange(4f, 5f), observed.blurPx)
        assertEquals(SubmittedOpticalRange(6f, 8.1f), observed.requestedLensPx)
        assertTrue(text.contains("318x642 px; patches: 2"))
        assertTrue(text.contains("Submitted blur / lens / radius"))
    }

    @Test fun zeroOrInvalidSamplesDoNotInventOpticalValuesOrLeakPaths() {
        val noPatches = LiveOpticalDrawSample(DiagnosticPixels(400, 700))
        val empty = buildString { noPatches.finish("/private/render").appendTo(this) }
        assertTrue(empty.contains("patches: 0"))
        assertTrue(empty.contains("graphics class: unknown"))
        assertFalse(empty.contains("/private"))
        assertFalse(empty.contains("Submitted blur"))
        noPatches.record(Float.NaN, -1f, 100_000f, 9f, -1f, 120f)
        val bad = noPatches.finish(null)
        assertEquals(1, bad.submittedPatches)
        assertNull(bad.blurPx)
        assertNull(bad.requestedLensPx)
        assertNull(bad.cornerRadiusPx)
        assertNull(bad.saturation)
    }
}
