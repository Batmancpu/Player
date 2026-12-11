package com.mangoloads.player.ui.player

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OpeningArtworkPolicyTest {
    @Test fun artworkRemainsDuringBufferingUntilActualFrame() {
        assertTrue(keepOpeningArtwork(firstFrame = false, error = false, ended = false))
        assertFalse(keepOpeningArtwork(firstFrame = true, error = false, ended = false))
    }

    @Test fun terminalStatesRemoveOpeningOverlay() {
        assertFalse(keepOpeningArtwork(firstFrame = false, error = true, ended = false))
        assertFalse(keepOpeningArtwork(firstFrame = false, error = false, ended = true))
    }
}
