package com.mangoloads.player.ui.library

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import com.mangoloads.player.ui.glass.GlassAdjustment
import com.mangoloads.player.ui.glass.AppearanceAccent
import com.mangoloads.player.ui.glass.PlayerAppearance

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
        val logo = "https://images.metahub.space/logo/medium/tt1234567/img"
        val listing = readListing(JSONObject("""{"version":2,"id":"tt1234567","cast":["Alex Test"]}""").put("logo", logo))
        assertEquals(listOf(TitleCredit("Alex Test", "", "")), listing.credits)
        assertEquals(logo, listing.logo)
        assertEquals("", readListing(JSONObject("""{"version":2,"logo":"logo"}""")).logo)
        assertEquals("English (3 more)", summarizeSubtitles(listOf("Hindi", "English", "English", "Spanish", "French")))
    }
    @Test fun appearancePresetAcceptsOnlyTypedDisplayFields() {
        val initial = PlayerAppearance()
        assertEquals(0f, initial.clarity, .001f)
        assertEquals(.1f, initial.blurScale, .001f)
        assertEquals(.7986395f, initial[GlassAdjustment.WIDTH], .0000001f)
        assertFalse(initial.depth)
        assertFalse(initial.indicator.restLens)
        assertTrue("The content-reactive top edge is enabled by default", initial.progressiveBlur)
        assertEquals(AppearanceAccent.BLUE, initial.accent)
        val document = JSONObject(initial.with(GlassAdjustment.CLARITY, 1f).encode())
            .put("unrelatedField", "synthetic marker")
            .put("reduceBlur", "true")
            .put("RIM", 30)
        val imported = requireNotNull(PlayerAppearance.decode(document.toString()))
        assertEquals(1f, imported.clarity, .001f)
        assertFalse(imported.reduceBlur)
        assertTrue(imported.progressiveBlur)
        assertEquals(AppearanceAccent.BLUE, imported.accent)
        assertEquals(initial[GlassAdjustment.RIM], imported[GlassAdjustment.RIM], .001f)
        assertFalse(imported.encode().contains("synthetic marker"))
        val legacy = JSONObject(initial.encode()).apply {
            remove("progressiveBlur")
            remove("accent")
        }
        assertTrue("Pre-setting documents adopt the progressive top edge", requireNotNull(
            PlayerAppearance.decode(legacy.toString()),
        ).progressiveBlur)
        assertEquals("Legacy settings without a custom accent adopt reference cyan", AppearanceAccent.CYAN,
            requireNotNull(PlayerAppearance.decode(legacy.toString())).accent)
        val savedChoices = JSONObject(legacy.toString()).put("progressiveBlur", false).put("accent", "RED")
        assertFalse("An explicit user opt-out is preserved", requireNotNull(
            PlayerAppearance.decode(savedChoices.toString()),
        ).progressiveBlur)
        assertEquals("An explicit saved accent is preserved", AppearanceAccent.RED,
            requireNotNull(PlayerAppearance.decode(savedChoices.toString())).accent)
        assertNull(PlayerAppearance.decode("{}"))
        assertNull(PlayerAppearance.decode(" ".repeat(PlayerAppearance.MAX_DOCUMENT_BYTES) + document))
    }

    @Test fun readsTypedLocalNfoAndRejectsDoctypeConflictingIdsAndWrongRoot() {
        val source = """
            <movie><uniqueid type="imdb">tt0113277</uniqueid><title>Heat</title>
            <genre>Drama</genre><plot>Crime &amp; drama.</plot>
            <actor><name>Alex Test</name><role>Detective</role><thumb>https://invalid.example/a.jpg</thumb></actor>
            </movie>
        """.trimIndent()
        val local = requireNotNull(readLocalTitleSidecar(source.byteInputStream(), "movie"))
        assertEquals("tt0113277", local.getString("id"))
        assertEquals("Crime & drama.", local.getString("summary"))
        assertEquals("Alex Test", local.getJSONArray("credits").getJSONObject(0).getString("name"))
        assertFalse(local.toString().contains("invalid.example"))
        assertNull(readLocalTitleSidecar(source.byteInputStream(), "tvshow"))
        assertNull(readLocalTitleSidecar(("<!DOCTYPE movie [<!ENTITY x SYSTEM 'file:///example'>]>" + source)
            .byteInputStream(), "movie"))
        val conflict = readLocalTitleSidecar(source.replace("<title>", "<imdbid>tt1111111</imdbid><title>")
            .byteInputStream(), "movie")
        assertFalse(requireNotNull(conflict).has("id"))
    }

    @Test fun automaticTitleMatchNeedsUniqueIdentityWhenYearIsMissing() {
        val title = LocalTitle("movie", "Heat", null, false, emptyList())
        val matches = listOf(ListingMatch("tt0113277", "Heat", "1995", ""), ListingMatch("tt0093174", "Heat", "1986", ""))
        assertNull(automaticMatch(title, matches))
        assertEquals(matches.first(), automaticMatch(title.copy(year = 1995), matches))
        assertTrue(automaticMatch(title, matches.take(1)) != null)
    }
}
