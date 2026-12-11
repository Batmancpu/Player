package com.mangoloads.player.ui.player

import org.junit.Assert.assertEquals
import org.junit.Test

class VideoGlassModeTest {
    @Test fun renderingDisposition() {
        fun mode(format: VideoGlassFormat = VideoGlassFormat.SDR, enabled: Boolean = true,
                 reduced: Boolean = false, gpu: Boolean = true, failed: Boolean = false,
                 software: Boolean = false) =
            videoGlassMode(enabled, reduced, gpu, format, failed, software)
        assertEquals(VideoGlassMode.LIVE, mode())
        assertEquals(VideoGlassMode.UNKNOWN_FORMAT, mode(VideoGlassFormat.UNKNOWN))
        assertEquals(VideoGlassMode.HDR_DIRECT, mode(VideoGlassFormat.HDR))
        assertEquals(VideoGlassMode.DOLBY_VISION_DIRECT, mode(VideoGlassFormat.DOLBY_VISION))
        assertEquals(VideoGlassMode.GPU_UNAVAILABLE, mode(gpu = false))
        assertEquals(VideoGlassMode.SOFTWARE_DECODER, mode(software = true))
        assertEquals(VideoGlassMode.RENDERER_FAILED, mode(failed = true))
        assertEquals(VideoGlassMode.REDUCED_BLUR, mode(reduced = true))
        assertEquals(VideoGlassMode.GLASS_DISABLED, mode(enabled = false))
    }
}
