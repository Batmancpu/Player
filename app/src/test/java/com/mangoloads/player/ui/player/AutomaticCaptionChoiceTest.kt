package com.mangoloads.player.ui.player

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AutomaticCaptionChoiceTest {
    private fun caption(i: Int, lang: String? = "en", label: String? = null, supported: Boolean = true,
        selected: Boolean = false, forced: Boolean = false, accessible: Boolean = false, generated: Boolean = false,
    ) = AutomaticCaptionCandidate(i, lang, label, supported, selected, forced, accessible, generated)

    @Test fun completeEnglishBeatsForcedSignsAndUnverifiedLabels() {
        assertEquals(4, bestAutomaticCaption(listOf(caption(1, selected = true, forced = true),
            caption(2, label = "Signs & Songs"), caption(3, lang = null, label = "Full English"),
            caption(4, lang = "eng-GB"), caption(5, supported = false))))
    }

    @Test fun alreadySelectedCompleteAndAccessibilityAreNotDiscarded() {
        val tracks = listOf(caption(1), caption(2, selected = true, generated = true), caption(3, accessible = true))
        assertEquals(2, bestAutomaticCaption(tracks))
        assertEquals(3, bestAutomaticCaption(tracks, preferAccessibility = true))
    }

    @Test fun preservesExplicitBroadLanguageAndNeverPromotesIncompleteFallback() {
        assertEquals(2, bestAutomaticCaption(listOf(caption(1), caption(2, lang = "fr")), preferredLanguage = "fr-CA"))
        assertEquals(1, bestAutomaticCaption(listOf(caption(1), caption(2, lang = "fr", forced = true)), "fr"))
        assertNull(bestAutomaticCaption(listOf(caption(1, forced = true), caption(2, lang = "fr"))))
    }

    @Test fun onlyExactGeneratedContentIdsAreRecognizedDespiteMergePrefixes() {
        val digest = "ab".repeat(32)
        assertEquals(digest, generatedCaptionContentDigest("brr-caption-$digest"))
        assertEquals(digest, generatedCaptionContentDigest("2:1:brr-caption-$digest"))
        assertNull(generatedCaptionContentDigest("2:prefix-brr-caption-$digest"))
        assertNull(generatedCaptionContentDigest("2:brr-caption-${digest}0"))
        assertNull(generatedCaptionContentDigest("brr-caption-${digest.uppercase()}"))
    }
}
