package com.mangoloads.player.ui.privacy

import com.mangoloads.player.ui.player.VideoGlassFormat
import com.mangoloads.player.ui.player.VideoGlassMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaybackRouteDiagnosticTest {
    @Test fun retainsBoundedRealTransitionsAndFreezesCopy() {
        val routes = PlaybackRouteDiagnostic()
        routes.record(VideoGlassMode.UNKNOWN_FORMAT, VideoGlassFormat.UNKNOWN)
        repeat(20) {
            routes.record(VideoGlassMode.LIVE, VideoGlassFormat.SDR)
            repeat(4) { routes.record(VideoGlassMode.HDR_DIRECT, VideoGlassFormat.HDR) }
        }
        val frozen = routes.snapshot()
        routes.record(VideoGlassMode.GLASS_DISABLED, VideoGlassFormat.SDR)
        val copied = buildString { frozen.appendTo(this) }
        assertEquals(4, "LIVE/SDR".toRegex().findAll(copied).count())
        assertEquals(4, "HDR_DIRECT/HDR".toRegex().findAll(copied).count())
        assertEquals(7, "→".toRegex().findAll(copied).count())
        assertTrue(copied.endsWith("HDR_DIRECT/HDR\n"))
        assertTrue("UNKNOWN_FORMAT" !in copied && "GLASS_DISABLED" !in copied)
        assertTrue(buildString { routes.snapshot().appendTo(this) }.endsWith("GLASS_DISABLED/SDR\n"))
    }

    @Test fun missingObservationDoesNotInventAPath() {
        val empty = PlaybackRouteDiagnostic().snapshot()
        assertTrue(buildString { empty.appendTo(this) }.endsWith("none observed\n"))
    }
}
