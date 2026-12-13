package com.mangoloads.player.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class PlaybackSpeedDefaultsTest {
    @Test fun thePlayerOnlyRestoresItsSupportedRates() {
        for (rate in PlaybackSpeedDefaults.options) assertEquals(rate, PlaybackSpeedDefaults.read(rate), 0f)
        for (invalid in listOf(0f, .5f, 1.17f, 3f, Float.NaN, Float.NEGATIVE_INFINITY)) {
            assertFalse(PlaybackSpeedDefaults.isSupported(invalid))
            assertEquals(1f, PlaybackSpeedDefaults.read(invalid), 0f)
        }
    }
}
