package com.mangoloads.player.ui.player

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalContainerMimeTypeTest {
    @Test
    fun routesLegacySelfContainedContainersThroughTheLocalFfmpegExtractor() {
        for (name in listOf("Old Movie.AVI", "film.divx")) {
            assertEquals("video/x-msvideo", legacyContainerMimeType(name))
        }
        assertEquals("video/x-ms-asf", legacyContainerMimeType("recording.asf"))
        assertEquals("video/x-ms-wmv", legacyContainerMimeType("movie.wmv"))
        assertEquals("video/x-flv", legacyContainerMimeType("clip.flv"))
        for (mimeType in listOf("video/x-msvideo", "video/x-ms-asf", "video/x-ms-wmv", "video/x-flv")) {
            assertTrue(usesFfmpegContainerExtractor(mimeType))
        }
    }

    @Test
    fun ordinaryContainersRemainOnMedia3AndUnknownNamesStayUnclassified() {
        for (name in listOf("film.mp4", "show.mkv", "concert.webm", "feature.mov")) {
            assertNull(legacyContainerMimeType(name))
        }
        assertNull(legacyContainerMimeType("no-extension"))
        assertNull(legacyContainerMimeType("hidden."))
        assertFalse(usesFfmpegContainerExtractor("video/mp4"))
        assertFalse(usesFfmpegContainerExtractor(null))
    }
}
