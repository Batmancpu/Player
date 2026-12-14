package com.mangoloads.player.ui.cinema

import org.junit.Assert.*
import org.junit.Test

class DetailPresentationPolicyTest {
    @Test fun runtimeNeverSubstitutesListingMetadata() {
        assertEquals("Checking…", localRuntimeLabel(null, true))
        assertEquals("Unavailable", localRuntimeLabel(null, false))
        assertEquals("1h 31m", localRuntimeLabel(91, false))
        assertEquals("1m", localRuntimeLabel(1, false))
    }
    @Test fun factsDistinguishUnknownFromDetectedAbsence() {
        assertEquals("Unavailable", localTrackLabel(emptyList(), false, false))
        assertEquals("None detected", localTrackLabel(emptyList(), true, false))
        assertEquals("English, Hindi", localTrackLabel(listOf("English", "Hindi"), false, false))
        assertEquals("Checking…", localTrackLabel(null, false, true))
    }
    @Test fun trailerNeedsPublicTitleIdentityEvenWithACatalogueVideoHint() {
        assertNull(externalCatalogueTrailer(null, "dQw4w9WgXcQ"))
        assertNull(externalCatalogueTrailer("Private.Screening.2030", "dQw4w9WgXcQ"))
        assertNull(externalCatalogueTrailer("tt1234567:2:3", null))
        assertNull(externalCatalogueTrailer("tt1234567?private=path", null))
    }
    @Test fun catalogueHintIsLinkedNotClaimedOfficial() {
        val link = checkNotNull(externalCatalogueTrailer("tt1234567", "abc_12-34DE"))
        assertEquals("https://www.youtube.com/watch?v=abc_12-34DE", link.url)
        assertEquals("Open linked trailer on YouTube", link.title)
        assertTrue(link.explanation.contains("not been verified"))
    }
    @Test fun invalidOrAbsentVideoHintsCanOnlySearchThePublicId() {
        val fallback = checkNotNull(externalCatalogueTrailer("tt1234567", "file:///private/film.mp4"))
        assertEquals("https://www.youtube.com/results?search_query=tt1234567%20trailer", fallback.url)
        assertEquals(fallback, externalCatalogueTrailer("tt1234567", null))
        assertEquals(fallback, externalCatalogueTrailer("tt1234567", "xxxxxxxxxxx&x"))
        assertEquals("Find trailer on YouTube", fallback.title)
    }
    @Test fun resumeRequiresAnActualCheckpoint() {
        assertFalse(localResumeAvailable(null))
        assertFalse(localResumeAvailable(0))
        assertTrue(localResumeAvailable(1))
    }
}
