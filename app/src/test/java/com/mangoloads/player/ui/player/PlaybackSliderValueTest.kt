package com.mangoloads.player.ui.player

import org.junit.Assert.assertEquals
import org.junit.Test

class PlaybackSliderValueTest {
    @Test
    fun activeScrubDrivesDisplayedSliderAndTimestamp() {
        assertEquals(12_500L, playbackSliderPositionMs(2_000L, 12_500L, true, 30_000L))
    }

    @Test
    fun playbackPositionIsShownAfterScrubbingEnds() {
        assertEquals(2_000L, playbackSliderPositionMs(2_000L, 12_500L, false, 30_000L))
    }

    @Test
    fun renderedPositionClampsToDurationAndZero() {
        assertEquals(30_000L, playbackSliderPositionMs(2_000L, 35_000L, true, 30_000L))
        assertEquals(0L, playbackSliderPositionMs(2_000L, 35_000L, true, -1L))
    }
}
