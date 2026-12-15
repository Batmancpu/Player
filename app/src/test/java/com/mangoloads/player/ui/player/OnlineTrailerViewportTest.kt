package com.mangoloads.player.ui.player

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OnlineTrailerViewportTest {
    @Test fun officialEmbedNeedsMinimumViewportAndStrictMajorityVisible() {
        assertFalse(youtubePreviewCanAutoplay(199, 400, 199, 400))
        assertFalse(youtubePreviewCanAutoplay(400, 199, 400, 199))
        assertFalse(youtubePreviewCanAutoplay(320, 200, 160, 200))
        assertFalse(youtubePreviewCanAutoplay(320, 200, 320, 100))
        assertFalse(youtubePreviewCanAutoplay(320, 200, 321, 200))
        assertTrue(youtubePreviewCanAutoplay(320, 200, 320, 101))
        assertTrue(youtubePreviewCanAutoplay(200, 200, 200, 200))
    }
    @Test fun briefBufferingAndExplicitPauseDoNotReplaceTheArtworkSlot() {
        assertFalse(onlineTrailerBufferExpired(true, 3, 8_999L))
        assertTrue(onlineTrailerBufferExpired(true, 3, 9_000L))
        assertFalse(onlineTrailerBufferExpired(false, 3, 10_000L))
        assertFalse(onlineTrailerBufferExpired(true, 2, 60_000L))
        assertFalse(onlineTrailerBufferExpired(true, -5, 10_000L))
        assertTrue(onlineTrailerShouldRetryBuffer(false, true, true))
        assertFalse(onlineTrailerShouldRetryBuffer(true, true, true))
        assertFalse(onlineTrailerShouldRetryBuffer(false, false, true))
        assertFalse(onlineTrailerShouldRetryBuffer(false, true, false))
    }
}
