package com.mangoloads.player.ui.player

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PlaybackFramingTest {
    @Test fun onlyKnownStableValuesAreAccepted() {
        assertEquals(PlaybackFraming.FIT, PlaybackFraming.read("fit"))
        assertEquals(PlaybackFraming.CROP, PlaybackFraming.read("crop"))
        assertEquals(PlaybackFraming.STRETCH, PlaybackFraming.read("stretch"))
        assertNull(PlaybackFraming.read("2"))
        assertNull(PlaybackFraming.read("unknown"))
        assertNull(PlaybackFraming.read(null))
    }

    @Test fun anExplicitFitIsDistinctFromInheriting() {
        val fallback = PlaybackFraming.CROP
        assertEquals(PlaybackFraming.FIT, PlaybackFraming.read("fit") ?: fallback)
        assertEquals(PlaybackFraming.CROP, PlaybackFraming.read(null) ?: fallback)
    }
}
