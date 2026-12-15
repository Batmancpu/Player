package com.mangoloads.player.ui.library

import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class ReplayCatalogueFactsTest {
    @Test fun normalizesOnlyVerifiedPublicFieldsAndBoundsLists() {
        val expected = checkNotNull(ReplayCatalogueFacts.fromVerifiedCatalogue(
            title = "  A  Film  ", releaseYear = 2024, runtimeMs = 90 * 60 * 1_000L, originalLanguage = " FR ",
            genres = listOf("Drama", "drama", "Mystery"), actors = (1..15).map { "Actor $it" },
            directors = listOf("Director One", "content://private.tree/a", "some-user@example.com"),
        ))
        assertEquals("A Film", expected.title)
        assertEquals(Integer.valueOf(2024), expected.releaseYear)
        assertEquals(java.lang.Long.valueOf(5_400_000L), expected.runtimeMs)
        assertEquals("fr", expected.originalLanguage)
        assertEquals(listOf("Drama", "Mystery"), expected.genres)
        assertEquals(6, expected.actors.size)
        assertEquals(listOf("Director One"), expected.directors)
        assertEquals(expected, ReplayCatalogueFactsCodec.decode(ReplayCatalogueFactsCodec.encode(expected)))
    }

    @Test fun rejectsPathsFilenameControlsAndUnsupportedFacts() {
        assertNull(ReplayCatalogueFacts.fromVerifiedCatalogue(
            title = "/storage/emulated/0/Movies/Private.mkv",
            releaseYear = 600, runtimeMs = 500, originalLanguage = "unverified",
            genres = listOf("bad\u202Ename"), actors = listOf("private@example.com"),
            directors = listOf("C:\\\\Owned\\\\Private")),
        )
        assertNull(ReplayCatalogueFacts.fromVerifiedCatalogue(title = "Personal vault.mp4"))
        assertEquals("Face/Off", ReplayCatalogueFacts.fromVerifiedCatalogue(title = "Face/Off")?.title)
    }

    @Test fun malformedLengthsTruncationAndTrailingBytesAreNeverSilentlyAccepted() {
        val canonical = ReplayCatalogueFactsCodec.encode(checkNotNull(ReplayCatalogueFacts.fromVerifiedCatalogue(title = "Owned")))
        assertThrows(IOException::class.java) { ReplayCatalogueFactsCodec.decode(canonical + 0.toByte()) }
        assertThrows(IOException::class.java) { ReplayCatalogueFactsCodec.decode(canonical.copyOf(canonical.size - 1)) }
        assertThrows(IOException::class.java) {
            ReplayCatalogueFactsCodec.decode(canonical.copyOf().apply { this[0] = 0 })
        }
        val controlInTitle = canonical.copyOf().apply { this[6] = 0 }
        assertThrows(IOException::class.java) { ReplayCatalogueFactsCodec.decode(controlInTitle) }
    }
}
