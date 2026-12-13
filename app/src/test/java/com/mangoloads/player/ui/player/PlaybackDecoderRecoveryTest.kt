package com.mangoloads.player.ui.player

import org.junit.Assert.*
import org.junit.Test

class PlaybackDecoderRecoveryTest {
    @Test fun fileCanExplicitlyKeepRecoveryManualEvenIfSeriesOptsIn() {
        val manual = PlaybackDecoderRecovery.MANUAL
        val automatic = PlaybackDecoderRecovery.SOFTWARE_ONCE
        assertEquals(manual, resolveDecoderRecovery(null, null, null))
        assertEquals(automatic, resolveDecoderRecovery(null, automatic, null))
        assertEquals(manual, resolveDecoderRecovery(automatic, automatic, manual))
        assertEquals(manual, PlaybackDecoderRecovery.read("manual"))
        assertNull(PlaybackDecoderRecovery.read("ffmpeg-only"))
    }

    @Test fun onlyOneForegroundAttemptForKnownCompatibleSdrVideoFailure() {
        fun eligible(
            attempted: Boolean = false, usingFfmpeg: Boolean = false, foreground: Boolean = true,
            codecFailure: Boolean = true, compatible: Boolean = true, width: Int = 1920,
            height: Int = 1080, rate: Float = 60f,
        ) = canTrySoftwareDecoderRecovery(PlaybackDecoderRecovery.SOFTWARE_ONCE, attempted, usingFfmpeg,
            foreground, codecFailure, compatible, width, height, rate)
        assertTrue(eligible())
        assertTrue(eligible(width = 1080, height = 1920))
        assertFalse(eligible(attempted = true))
        assertFalse(eligible(usingFfmpeg = true))
        assertFalse(eligible(foreground = false))
        assertFalse(eligible(codecFailure = false))
        assertFalse(eligible(compatible = false))
        assertFalse(eligible(width = 3840))
        assertFalse(eligible(height = -1))
        assertFalse(eligible(rate = -1f))
        assertFalse(eligible(rate = 120f))
        assertFalse(eligible(rate = Float.NaN))
    }
}
