package com.mangoloads.player.ui.library

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test

class CinemaMetadataAndroidTest {
    @Test fun confirmedCastKeepsPersonAndCharacterFromTheSameCredit() {
        val cast = JSONArray("""
            [
              {"person":{"id":1,"name":"Alex Test","image":{"medium":"https://static.tvmaze.com/a.jpg"}},
               "character":{"name":"Detective","image":{"medium":"https://static.tvmaze.com/character.jpg"}}},
              {"person":{"id":2,"name":"Alex Test","image":{"medium":"https://example.com/incorrect.jpg"}},
               "character":{"name":"Witness"}}
            ]
        """)
        val crew = JSONArray("""[{"type":"Director","person":{"id":3,"name":"Sam Test"}}]""")
        val listing = readListing(JSONObject().put("credits", parseSeriesCredits(cast, crew)))
        assertEquals(
            listOf(
                TitleCredit("Alex Test", "Detective", "https://static.tvmaze.com/a.jpg"),
                TitleCredit("Alex Test", "Witness", ""),
                TitleCredit("Sam Test", "Director", ""),
            ),
            listing.credits,
        )
    }

    @Test fun version390CacheKeepsCastAndSubtitleSummaryCountsLanguages() {
        val listing = readListing(JSONObject("""{"version":2,"cast":["Alex Test"],"logo":"logo"}"""))
        assertEquals(listOf(TitleCredit("Alex Test", "", "")), listing.credits)
        assertEquals("logo", listing.logo)
        assertEquals("English (3 more)", summarizeSubtitles(listOf("Hindi", "English", "English", "Spanish", "French")))
    }
}
