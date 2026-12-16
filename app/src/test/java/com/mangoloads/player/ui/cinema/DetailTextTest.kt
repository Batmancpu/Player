package com.mangoloads.player.ui.cinema

import org.junit.Assert.assertEquals
import org.junit.Test

class DetailTextTest {
    @Test fun countsDistinctLanguagesAndPreservesTrackVariants() {
        assertEquals(LanguageSummary("English · 3 tracks"), languageSummary(
            listOf("English", "English · SDH", "English · Forced")) { true })
        assertEquals(LanguageSummary("English, Hindi and 3 more", 3), languageSummary(
            listOf("English", "Hindi", "Japanese", "Korean", "Spanish")) { it.length < 30 })
        assertEquals(LanguageSummary("5 languages", 5), languageSummary(
            listOf("English", "Hindi", "Japanese", "Korean", "Spanish")) { false })
        assertEquals(LanguageSummary("Unknown language"), languageSummary(listOf("Unknown language")) { true })
    }
}
