package com.mangoloads.player.ui.library

import com.mangoloads.player.ui.cinema.browseGenreCovers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BrowseGenreCoversTest {
    @Test fun returnsEveryGenreWithoutRepeatingTheSameMovieCover() {
        val film = LocalTitle("one", "Synthetic Film", 2025, false, emptyList())
        val alternate = film.copy(key = "two", title = "Synthetic.Film")
        val other = LocalTitle("other", "Other", 2024, false, emptyList())
        val covers = browseGenreCovers(listOf(film, alternate, other), mapOf(
            film.key to listOf("Comedy", "Crime", "Science Fiction"),
            alternate.key to listOf("Comedy", "Crime"),
            other.key to listOf("Crime"),
        ))
        assertEquals(setOf("Comedy", "Crime", "Science Fiction"), covers.keys)
        assertEquals(film, covers["Comedy"])
        assertEquals(other, covers["Crime"])
        assertNull(covers["Science Fiction"])
    }
}
