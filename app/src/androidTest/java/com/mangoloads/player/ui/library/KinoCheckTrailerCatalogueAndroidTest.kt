package com.mangoloads.player.ui.library

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class KinoCheckTrailerCatalogueAndroidTest {
    private val movie = OnlineTrailerTitle("tt4154796", false)

    private fun entity() = JSONObject().put("imdb_id", movie.imdbId).put("language", "en").put("trailer",
        JSONObject().put("language", "en").put("categories", JSONArray().put("Trailer"))
            .put("youtube_video_id", "EJJedP2_7_k")
            .put("resource", JSONObject().put("imdb_id", movie.imdbId).put("type", "movie"))
            .put("url", "https://untested.invalid/no-video"))

    @Test fun onlyAnExactEnglishOfficialCatalogueTrailerCanReachTheEmbeddedPlayer() {
        assertEquals("https://api.kinocheck.com/movies?imdb_id=tt4154796&language=en&categories=Trailer&limit=3",
            KinoCheckTrailerCatalogue.requestUrl(movie))
        assertEquals(KinoCheckTrailer("EJJedP2_7_k"), KinoCheckTrailerCatalogue.parse(entity(), movie))
        assertNull(KinoCheckTrailerCatalogue.parse(entity(), movie.copy(series = true)))
        assertNull(KinoCheckTrailerCatalogue.parse(entity().put("imdb_id", "tt1234567"), movie))
        assertNull(KinoCheckTrailerCatalogue.requestUrl(OnlineTrailerTitle("tt4154796&path=/library", false)))
        val wrongLanguage = entity().apply { getJSONObject("trailer").put("language", "de") }
        assertNull(KinoCheckTrailerCatalogue.parse(wrongLanguage, movie))
        val preview = entity().apply { getJSONObject("trailer").put("categories", JSONArray().put("Teaser")) }
        assertNull(KinoCheckTrailerCatalogue.parse(preview, movie))
        val badId = entity().apply { getJSONObject("trailer").put("youtube_video_id", "https://a.co") }
        assertNull(KinoCheckTrailerCatalogue.parse(badId, movie))
        val mismatchedResource = entity().apply {
            getJSONObject("trailer").getJSONObject("resource").put("imdb_id", "tt1234567")
        }
        assertNull(KinoCheckTrailerCatalogue.parse(mismatchedResource, movie))
    }
}
