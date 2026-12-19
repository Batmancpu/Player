package com.mangoloads.player.ui.player

import org.junit.Assert.*
import org.junit.Test

class PlaybackPointerCaptureTest {
    @Test fun secondPointerCannotTakeOverAndLeavingDisarms() {
        val capture = PlaybackPointerCapture(1, 48f, 48f, 8f)
        assertFalse(capture.update(2, 200f, 0f, false))
        assertTrue(capture.shouldActivate())
        capture.update(1, 60f, 20f, false)
        capture.update(1, 20f, 20f, false)
        assertFalse(capture.shouldActivate())
    }
    @Test fun holdAndCancellationNeverProduceAnExtraTap() {
        val capture = PlaybackPointerCapture(3, 48f, 48f, 8f)
        assertTrue(capture.startRepeat())
        assertFalse(capture.shouldActivate())
        capture.cancel()
        assertFalse(capture.startRepeat())
    }
}
