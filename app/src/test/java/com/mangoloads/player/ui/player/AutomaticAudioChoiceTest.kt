package com.mangoloads.player.ui.player

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AutomaticAudioChoiceTest {
    private fun track(index: Int, language: String?, label: String? = null, supported: Boolean = true,
        selected: Boolean = false, main: Boolean = false, default: Boolean = false, dubbed: Boolean = false,
        secondary: Boolean = false,
    ) = AutomaticAudioCandidate(index, language, label, supported, selected, main, default, dubbed, secondary)

    @Test fun preservesAnEligibleNativeChoiceButRejectsEnglishCommentaryAndDescription() {
        val commentary = track(0, "en", "Director's Commentary", selected = true, default = true)
        val unsupported = track(1, "en", supported = false, main = true)
        val french = track(2, "fr", main = true)
        val description = track(3, "en", secondary = true, main = true)
        val complete = track(4, "eng", main = true)
        assertEquals(4, bestAutomaticAudio(listOf(commentary, unsupported, french, description, complete)))
        assertEquals(2, bestAutomaticAudio(listOf(commentary, unsupported, french, description)))
        assertEquals(4, bestAutomaticAudio(listOf(track(1, "en"), complete.copy(nativeSelected = true), track(6, "en"))))
    }

    @Test fun prefersAnOriginalMainWhenBothEnglishAndDubExistAndHonorsExplicitLanguage() {
        val dub = track(0, "en-US", selected = true, main = true, dubbed = true)
        val original = track(1, "en-GB", main = true)
        val french = track(2, "fr", main = true)
        assertEquals(1, bestAutomaticAudio(listOf(dub, original, french)))
        assertEquals(0, bestAutomaticAudio(listOf(dub, french)))
        assertEquals(2, bestAutomaticAudio(listOf(dub, original, french), savedLanguage = "fr-CA"))
        assertEquals(1, bestAutomaticAudio(listOf(dub, original, french), savedLanguage = "de"))
    }

    @Test fun doesNotTryToForceAnUnsupportedOrOnlyIsolatedSoundtrack() {
        assertNull(bestAutomaticAudio(listOf(track(0, "en", "Isolated-score"), track(1, "en", supported = false))))
        assertEquals(2, bestAutomaticAudio(listOf(track(0, "en", "Audio-description"), track(2, null, main = true))))
    }
}
