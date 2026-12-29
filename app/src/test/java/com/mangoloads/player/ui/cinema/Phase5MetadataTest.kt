package com.mangoloads.player.ui.cinema

import com.mangoloads.player.ui.library.episodeRuntimeMinutes
import com.mangoloads.player.ui.library.optNonNullString
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class Phase5MetadataTest {
    @Test
    fun episodeRuntimeMinutesParsesFlexibleFormats() {
        assertEquals(59, episodeRuntimeMinutes("59"))
        assertEquals(59, episodeRuntimeMinutes("59m"))
        assertEquals(59, episodeRuntimeMinutes("59 min."))
        assertEquals(59, episodeRuntimeMinutes("59 min"))
        assertEquals(62, episodeRuntimeMinutes("1h 02m"))
        assertEquals(120, episodeRuntimeMinutes("2h"))
        assertNull(episodeRuntimeMinutes("null"))
        assertNull(episodeRuntimeMinutes(""))
    }

    @Test
    fun optNonNullStringFiltersLiteralNull() {
        val obj = JSONObject("""{"a":"null","b":"NULL","c":"","d":"Hello"}""")
        assertNull(obj.optNonNullString("a"))
        assertNull(obj.optNonNullString("b"))
        assertNull(obj.optNonNullString("c"))
        assertNull(obj.optNonNullString("missing"))
        assertEquals("Hello", obj.optNonNullString("d"))
    }

    @Test
    fun addonRatingSourceNormalizesRottenTomatoes() {
        assertEquals("Rotten Tomatoes", AddonTitleEnricher.normalizeRatingSource("RT"))
        assertEquals("Rotten Tomatoes", AddonTitleEnricher.normalizeRatingSource("tomatoes"))
        assertEquals("Metacritic", AddonTitleEnricher.normalizeRatingSource("Metacritic"))
    }

    @Test
    fun addonMetadataKeepsThumbSeparateFromPoster() {
        val meta = AddonTitleMetadata(
            imdbId = "tt0133093",
            posterUrl = "https://images.metahub.space/poster/large/tt0133093/img",
            thumbUrl = "https://assets.fanart.tv/fanart/movies/603/moviethumb/thumb.jpg",
        )
        assertEquals("https://images.metahub.space/poster/large/tt0133093/img", meta.posterUrl)
        assertEquals("https://assets.fanart.tv/fanart/movies/603/moviethumb/thumb.jpg", meta.thumbUrl)
    }
}
