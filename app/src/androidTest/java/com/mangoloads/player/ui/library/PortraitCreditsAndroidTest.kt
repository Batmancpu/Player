package com.mangoloads.player.ui.library

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PortraitCreditsAndroidTest {
    @Test
    fun seriesKeepsCharacterRoleWithoutSubstitutingCharacterImage() {
        val cast = JSONArray("""[
            {"person":{"id":1,"name":"Alex Lane","image":null},
             "character":{"name":"Morgan","image":{"medium":"https://static.tvmaze.com/character.jpg"}}},
            {"person":{"id":2,"name":"Alex Lane","image":{"medium":"https://static.tvmaze.com/person.jpg"}},
             "character":{"name":"Morgan"}},
            {"person":{"id":3,"name":"Sam Smith"},"character":{"name":"Drew"}}
        ]""")
        val credits = parseSeriesCredits(cast, JSONArray())
        assertEquals(3, credits.length())
        assertEquals("Morgan", credits.getJSONObject(0).getString("role"))
        assertEquals("", credits.getJSONObject(0).getString("portrait"))
        assertTrue(credits.getJSONObject(0).getBoolean("portraitResolved"))
        assertEquals("https://static.tvmaze.com/person.jpg", credits.getJSONObject(1).getString("portrait"))
        assertFalse(credits.getJSONObject(2).getBoolean("portraitResolved"))
    }

    @Test
    fun partialRefreshRetainsVerifiedPortraitAndOtherCredits() {
        val attributed = JSONObject().put("personId", "Q1").put("name", "Alex Lane").put("role", "Cast")
            .put("portraitResolved", true).put("portraitCredit", "Example Artist · CC BY 4.0")
        val another = JSONObject().put("personId", "Q2").put("name", "Alex Lane").put("role", "Cast")
        val partial = JSONObject().put("personId", "Q1").put("name", "Alex Lane").put("role", "Cast")
        val merged = mergeCredits(JSONArray(listOf(attributed, another)), JSONArray(listOf(partial)))
        assertEquals(2, merged.length())
        assertEquals("Example Artist · CC BY 4.0", merged.getJSONObject(0).getString("portraitCredit"))
        assertEquals("Q2", merged.getJSONObject(1).getString("personId"))
    }
}
