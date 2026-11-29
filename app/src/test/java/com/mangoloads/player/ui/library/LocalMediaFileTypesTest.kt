package com.mangoloads.player.ui.library

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalMediaFileTypesTest {
    @Test
    fun subtitleIndexAndPlaybackShareOnlyVerifiedMimeMappings() {
        assertEquals(
            mapOf(
                "srt" to "application/x-subrip",
                "vtt" to "text/vtt",
                "ass" to "text/x-ssa",
                "ssa" to "text/x-ssa",
                "ttml" to "application/ttml+xml",
            ),
            LocalMediaFileTypes.subtitleMimeTypes,
        )
        for (extension in LocalMediaFileTypes.subtitleExtensions) {
            assertEquals(
                LocalMediaFileTypes.subtitleMimeTypes[extension],
                LocalMediaFileTypes.subtitleMimeType("Example.$extension"),
            )
        }
        assertNull(LocalMediaFileTypes.subtitleMimeType("Example.sub"))
        assertNull(LocalMediaFileTypes.subtitleMimeType("Example.idx"))
    }

    @Test
    fun extensionNormalizationIsLocaleIndependentAndCaseInsensitive() {
        assertEquals("asf", LocalMediaFileTypes.extensionOf("Recording.ASF"))
        assertEquals("divx", LocalMediaFileTypes.extensionOf("Movie.DiVx"))
    }

    @Test
    fun legacyPlaybackMimeMappingCoversOnlyIndexedContainers() {
        assertEquals(
            mapOf(
                "avi" to "video/x-msvideo",
                "divx" to "video/x-msvideo",
                "asf" to "video/x-ms-asf",
                "wmv" to "video/x-ms-wmv",
                "flv" to "video/x-flv",
            ),
            LocalMediaFileTypes.legacyContainerMimeTypes,
        )
        assertEquals(
            LocalMediaFileTypes.legacyContainerMimeTypes.values.toSet(),
            LocalMediaFileTypes.legacyContainerMimeTypes.keys.mapNotNull { extension ->
                LocalMediaFileTypes.legacyContainerMimeType("sample.$extension")
            }.toSet(),
        )
        assertTrue(LocalMediaFileTypes.legacyContainerMimeTypes.keys.all { it in LocalMediaFileTypes.videoExtensions })
    }
}
