package com.mangoloads.player.ui.player

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class PreferredTrackLanguageTest {
    @Test fun keepsKnownLanguageScriptAndRegionWithoutPersistingMediaLabels() {
        assertEquals("fr", PreferredTrackLanguage.read("FR")?.tag)
        assertEquals("en-US", PreferredTrackLanguage.read("en_US")?.tag)
        assertEquals("zh-Hant-TW", PreferredTrackLanguage.read("zh-hant-tw")?.tag)
        assertEquals("es-419", PreferredTrackLanguage.read("es-419")?.tag)
        assertEquals(PreferredTrackLanguage.read("EN-us"), PreferredTrackLanguage.read("en-US"))
    }

    @Test fun rejectsSpecialPrivateUnknownAndMalformedLanguages() {
        for (tag in listOf(null, "und", "mul", "mis", "zxx", "zzz", "my-movie-dub", "en-x-local", "../../en", "en-u-ca-en")) {
            assertNull(tag, PreferredTrackLanguage.read(tag))
        }
    }
    @Test fun explicitLanguageFallsBackToOriginalEnglishPreference() {
        assertEquals(listOf("fr", "en"), preferredAudioLanguageOrder(PreferredTrackLanguage.read("fr")))
        assertEquals(listOf("en"), preferredAudioLanguageOrder(PreferredTrackLanguage.read("en")))
        assertEquals(listOf("en"), preferredAudioLanguageOrder(null))
    }

    @Test fun regionalCaptionPreferenceDoesNotTurnOffSystemFallbackForUnrelatedTracks() {
        assertTrue(matchesCaptionLanguage("fr-CA", "fr"))
        assertTrue(matchesCaptionLanguage("fr-CA", "fr-FR"))
        assertFalse(matchesCaptionLanguage("fr-CA", "en"))
        assertFalse(matchesCaptionLanguage("fr-CA", null))
    }
}
