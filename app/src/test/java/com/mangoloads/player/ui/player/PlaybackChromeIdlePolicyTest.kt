package com.mangoloads.player.ui.player

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PlaybackChromeIdlePolicyTest {
    @Test fun onlyActivePlaybackOrARealPauseStartsTheTimer() {
        assertEquals(3_000L, playbackChromeIdleDelayMillis(true, true, false, false))
        assertEquals(5_000L, playbackChromeIdleDelayMillis(true, false, true, false))
        assertNull(playbackChromeIdleDelayMillis(true, false, false, false))
    }

    @Test fun HiddenAndInteractionStatesNeverStartAnotherTimer() {
        for (playing in listOf(true, false)) {
            assertNull(playbackChromeIdleDelayMillis(false, playing, !playing, false))
            assertNull(playbackChromeIdleDelayMillis(true, playing, !playing, true))
        }
    }
}
