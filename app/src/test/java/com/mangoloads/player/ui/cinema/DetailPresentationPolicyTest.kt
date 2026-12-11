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
    @Test fun externalActionAndResumeLabelsAreTruthful() {
        assertEquals("Open trailer on YouTube", externalTrailerLabel(true))
        assertEquals("Find trailer on YouTube", externalTrailerLabel(false))
        assertFalse(localResumeAvailable(null))
        assertFalse(localResumeAvailable(0))
        assertTrue(localResumeAvailable(1))
    }
}
