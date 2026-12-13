package com.mangoloads.player.ui.library

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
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
    fun commonsHonorsExplicitCreditInsteadOfCombiningItWithLowerPriorityFields() {
        val metadata = commonsMeta("LicenseShortName" to "CC BY-SA 4.0",
            "Attribution" to "<b>Photo by Alex &amp; Sam</b>",
            "Artist" to "Not the designated credit", "Credit" to "Not the designated source")
        assertEquals("Photo by Alex & Sam · CC BY-SA 4.0", commonsPortraitCredit(metadata))
        val conventional = commonsMeta("LicenseShortName" to "CC BY 4.0",
            "Artist" to "<span>Alex Lane</span>", "Credit" to "Example Collection")
        assertEquals("Alex Lane · Example Collection · CC BY 4.0", commonsPortraitCredit(conventional))
    }

    @Test
    fun commonsCannotUseAnUnlicensedOrIncompleteRequiredCredit() {
        assertNull(commonsPortraitCredit(commonsMeta("LicenseShortName" to "CC BY 4.0", "Credit" to "Source only")))
        assertNull(commonsPortraitCredit(commonsMeta("LicenseShortName" to "CC BY-NC 4.0", "Artist" to "Alex Lane")))
        assertNull(commonsPortraitCredit(commonsMeta("LicenseShortName" to "CC BY-SA 4.0",
            "Attribution" to "a".repeat(600), "Artist" to "Do not substitute the required custom credit")))
        assertNull(commonsPortraitCredit(commonsMeta("LicenseShortName" to "CC BY-SA 4.0", "Attribution" to "<b></b>")))
        assertNull(commonsPortraitCredit(commonsMeta("LicenseShortName" to "CC0", "AttributionRequired" to "true")))
        val flagged = commonsMeta("LicenseShortName" to "CC BY 4.0", "Artist" to "Alex Lane")
        flagged.put("Restrictions", JSONObject().put("value", JSONArray().put("personality")))
        assertNull(commonsPortraitCredit(flagged))
        flagged.put("Restrictions", JSONObject().put("value", JSONArray()))
        assertEquals("Alex Lane · CC BY 4.0", commonsPortraitCredit(flagged))
        flagged.put("Attribution", JSONObject().put("value", 1))
        assertNull(commonsPortraitCredit(flagged))
        assertEquals("CC0", commonsPortraitCredit(commonsMeta("LicenseShortName" to "CC0")))
        assertEquals("Public domain", commonsPortraitCredit(commonsMeta("LicenseShortName" to "Public domain")))
    }

    private fun commonsMeta(vararg entries: Pair<String, String>) = JSONObject().apply {
        entries.forEach { (key, value) -> put(key, JSONObject().put("value", value)) }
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
