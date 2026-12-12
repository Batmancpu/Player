package com.mangoloads.player.ui.library

import org.junit.Assert.*
import org.junit.Test

class VerifiedEpisodeIdentityTest {
    private val selected = ParsedMediaName.Episode("Synthetic Series", 2, 3, 2020)
    private val provider = CachedEpisodeEvidence("tt1234567:2:3", 2, 3)

    private fun associate(
        local: ParsedMediaName.Episode = selected,
        group: List<ParsedMediaName.Episode> = listOf(local),
        rows: List<CachedEpisodeEvidence> = listOf(provider),
        manual: Boolean? = false,
        year: Int? = 2020,
    ) = corroboratedEpisodeMatch(local, group, "tt1234567", manual, year, rows)

    @Test fun confirmedEpisodeRetainsPublicSeriesGroupAndExactTuple() {
        val match = checkNotNull(associate(group = listOf(selected, selected.copy(episode = 4))))
        assertEquals("imdb:series:tt1234567", match.identity.groupKey)
        assertEquals("imdb:series:tt1234567:2:3", match.identity.key)
        assertEquals(WatchMatchEvidence.CACHED_CATALOGUE_MATCH, match.provenance)
        val undated = selected.copy(year = null)
        assertNull(associate(local = undated))
        assertEquals(WatchMatchEvidence.USER_CONFIRMED, associate(local = undated, manual = true)?.provenance)
    }

    @Test fun refusesDuplicatesAndContradictionsRatherThanGuessing() {
        assertNull(associate(rows = listOf(provider, provider)))
        assertNull(associate(rows = listOf(provider, provider.copy(episode = 9))))
        assertNull(associate(rows = listOf(provider.copy(id = "tt1234568:2:3"))))
        assertNull(associate(rows = listOf(provider.copy(episode = 9))))
        assertNull(associate(group = listOf(selected, selected)))
        assertNull(associate(group = listOf(selected, selected.copy(year = 2024, episode = 4))))
        assertNull(associate(manual = null))
        assertNull(associate(year = 2021, manual = true))
        assertNull(associate(rows = List(5_001) { provider }))
    }
}
