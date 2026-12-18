package com.mangoloads.player.ui.library

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import com.mangoloads.player.ui.player.canTryDifferentOfficialUpload
import org.junit.Test

class KinoCheckTrailerCatalogueAndroidTest {
    private val movie = OnlineTrailerTitle("tt4154796", false)

    private fun entity() = JSONObject().put("imdb_id", movie.imdbId).put("language", "en").put("trailer",
        JSONObject().put("language", "en").put("categories", JSONArray().put("Trailer"))
            .put("youtube_channel_id", "UCabcdefghijklmnopqrstuv")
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
        val noChannel = entity().apply { getJSONObject("trailer").remove("youtube_channel_id") }
        assertNull(KinoCheckTrailerCatalogue.parse(noChannel, movie))
        val wrongLanguage = entity().apply { getJSONObject("trailer").put("language", "de") }
        assertNull(KinoCheckTrailerCatalogue.parse(wrongLanguage, movie))
        val preview = entity().apply { getJSONObject("trailer").put("categories", JSONArray().put("Teaser")) }
        assertNull(KinoCheckTrailerCatalogue.parse(preview, movie))
        val badId = entity().apply { getJSONObject("trailer").put("youtube_channel_id", "UCabcdefghijklmnopqrstuv")
            .put("youtube_video_id", "https://a.co") }
        assertNull(KinoCheckTrailerCatalogue.parse(badId, movie))
        val mismatchedResource = entity().apply {
            getJSONObject("trailer").getJSONObject("resource").put("imdb_id", "tt1234567")
        }
        assertNull(KinoCheckTrailerCatalogue.parse(mismatchedResource, movie))
    }
    @Test fun differentOfficialUploadsRemainExactDedupeAndBounded() {
        fun video(id: String, different: String? = null) = JSONObject()
            .put("language", "en").put("categories", JSONArray().put("Trailer")).put("youtube_channel_id", "UCabcdefghijklmnopqrstuv")
            .put("youtube_video_id", id)
            .put("resource", JSONObject().put("imdb_id", different ?: movie.imdbId).put("type", "movie"))
        val entity = entity().put("videos", JSONArray()
            .put(video("EJJedP2_7_k"))
            .put(video("BadOther_01", "tt1234567"))
            .put(video("Alternate_1"))
            .put(video("OutofPage_1")))
        assertEquals(listOf("EJJedP2_7_k", "Alternate_1"),
            KinoCheckTrailerCatalogue.parse(entity, movie)?.orderedIds)
        val noPreferred = entity.apply { remove("trailer") }
        // Removing the top-level preference does not remove the independently
        // listed same-title upload from the official first page.
        assertEquals(listOf("EJJedP2_7_k", "Alternate_1"),
            KinoCheckTrailerCatalogue.parse(noPreferred, movie)?.orderedIds)
        noPreferred.getJSONArray("videos").put(0, video("EJJedP2_7_k", "tt1234567"))
        assertEquals(listOf("Alternate_1"),
            KinoCheckTrailerCatalogue.parse(noPreferred, movie)?.orderedIds)
        assertTrue(listOf(100, 101, 150).all(::canTryDifferentOfficialUpload))
        assertTrue(listOf(null, -1, 0, 2, 5, 153).none(::canTryDifferentOfficialUpload))
        val unsafe = video("Alternate_1").put("resource", JSONArray())
        assertNull(KinoCheckTrailerCatalogue.parse(JSONObject().put("imdb_id", movie.imdbId)
            .put("language", "en").put("videos", JSONArray().put(unsafe)), movie))
    }
}
