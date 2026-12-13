package com.mangoloads.player.ui.library

import com.mangoloads.player.ui.player.PlaybackResumePoint
import org.junit.Assert.*
import org.junit.Test

class LocalCatalogueTest {
    private fun video(id: String, name: String) = DiscoveredLocalMedia(id, name, LocalMediaKind.VIDEO)
    @Test fun groupsSeriesOnceAndOrdersEpisodesWithoutLosingMovieIdentity() {
        val result = LocalCatalogue.build(listOf(
            video("e2", "Example.Show.S02E01.mkv"), video("e1", "Example.Show.S01E02.mp4"),
            video("m1", "Example.Movie.2020.mkv"),
            DiscoveredLocalMedia("sub", "Example.Movie.srt", LocalMediaKind.SUBTITLE),
        ))
        assertEquals(2, result.size)
        val show = result.single { it.isSeries }
        assertEquals(listOf("e1", "e2"), show.files.map { it.documentId })
        assertEquals(2020, result.single { !it.isSeries }.year)
    }
    @Test fun searchesTitleYearAndEpisodeTokensWithTypeFilter() {
        val titles = LocalCatalogue.build(listOf(video("m", "Example.Movie.2020.mp4"), video("e", "Example.Show.S01E02.mkv")))
        assertEquals("m", LocalCatalogue.search(titles, "example 2020", CatalogueFilter.ALL).single().files.single().documentId)
        assertEquals("e", LocalCatalogue.search(titles, "S01E02", CatalogueFilter.SERIES).single().files.single().documentId)
        assertTrue(LocalCatalogue.search(titles, "movie", CatalogueFilter.SERIES).isEmpty())
        assertTrue(LocalCatalogue.search(titles, "missing", CatalogueFilter.ALL).isEmpty())
    }
    @Test fun retainsUnicodeAndMultiEpisodeAmbiguity() {
        val titles = LocalCatalogue.build(listOf(video("u", "千と千尋の神隠し.2001.mp4"), video("x", "Example.S01E01E02.mkv")))
        assertEquals("u", LocalCatalogue.search(titles, "千と千尋", CatalogueFilter.MOVIES).single().files.single().documentId)
        assertEquals("Example.S01E01E02.mkv", titles.single { it.files.single().documentId == "x" }.title)
    }
    @Test fun thousandFilesKeepAllDocumentIdentities() {
        val input = (1..1000).map { video("id-$it", "Movie.$it.2020.mp4") }
        val titles = LocalCatalogue.build(input)
        assertEquals(input.map { it.documentId }.toSet(), titles.flatMap { it.files }.map { it.documentId }.toSet())
    }

    @Test fun episodeNeighboursFollowSeasonOrderAndStopAtSeriesEdges() {
        val first = video("e1", "The.Show.S01E01.mkv")
        val second = video("e2", "The.Show.S01E02.mkv")
        val third = video("e3", "The.Show.S02E01.mkv")
        val unrelated = video("other", "Another.Show.S01E01.mkv")
        val library = listOf(third, unrelated, second, first)

        assertEquals(EpisodeNeighbours(null, "e2"), LocalCatalogue.episodeNeighbours(first, library))
        assertEquals(EpisodeNeighbours("e1", "e3"), LocalCatalogue.episodeNeighbours(second, library))
        assertEquals(EpisodeNeighbours("e2", null), LocalCatalogue.episodeNeighbours(third, library))
    }

    @Test fun episodesSkipNoSlotAndNeverNavigateToAnUnconfirmedCopy() {
        val first = video("one", "The Show S01E01.mp4")
        val twoA = video("two-cut-a", "The Show S01E02 720p.mkv")
        val twoB = video("two-cut-b", "The Show S01E02 Extended 4K.mp4")
        val third = video("three", "The Show S01E03.mp4")
        val copies = listOf(third, twoA, twoB, first)

        assertEquals(EpisodeNeighbours(null, null), LocalCatalogue.episodeNeighbours(first, copies))
        assertEquals(EpisodeNeighbours("one", "three"), LocalCatalogue.episodeNeighbours(twoA, copies))
        assertEquals(EpisodeNeighbours("one", "three"), LocalCatalogue.episodeNeighbours(twoB, copies))
        assertEquals(EpisodeNeighbours(null, null), LocalCatalogue.episodeNeighbours(third, copies))
    }

    @Test fun episodeNeighboursNeverCrossKnownRemakesOrAssignAnUndatedEditionToEither() {
        val first = video("old-one", "The Show 1989 S01E01.mp4")
        val remake = video("new-two", "The Show 2024 S01E02.mp4")
        val undated = video("unknown-three", "The Show S01E03.mp4")
        val next = video("old-four", "The Show 1989 S01E04.mp4")
        val shows = listOf(first, remake, next, undated)

        assertEquals(EpisodeNeighbours(null, "old-four"), LocalCatalogue.episodeNeighbours(first, shows))
        assertEquals(EpisodeNeighbours("old-one", null), LocalCatalogue.episodeNeighbours(next, shows))
        assertEquals(EpisodeNeighbours(null, null), LocalCatalogue.episodeNeighbours(remake, shows))
        assertEquals(EpisodeNeighbours(null, null), LocalCatalogue.episodeNeighbours(undated, shows))
    }

    @Test fun episodeNeighboursRequireCurrentVideoInSelectedSeries() {
        val episode = video("e1", "The.Show.S01E01.mkv")
        val duplicate = episode.copy(displayName = "the.show.s01e01.mp4")
        val movie = video("movie", "The.Show.2024.mp4")
        val subtitle = DiscoveredLocalMedia("sub", "The.Show.S01E02.srt", LocalMediaKind.SUBTITLE)

        assertEquals(EpisodeNeighbours(null, null), LocalCatalogue.episodeNeighbours(movie, listOf(episode)))
        assertEquals(EpisodeNeighbours(null, null), LocalCatalogue.episodeNeighbours(episode.copy(documentId = "missing"), listOf(episode)))
        assertEquals(EpisodeNeighbours(null, null), LocalCatalogue.episodeNeighbours(episode, listOf(duplicate, subtitle)))
    }

    @Test fun continueWatchingKeepsTheMostRecentEpisodePerSeriesAndOmitsClearedPoints() {
        val first = video("e1", "The.Show.S01E01.mkv")
        val second = video("e2", "The.Show.S01E02.mkv")
        val movie = video("m1", "Other.Movie.2022.mp4")
        val completed = video("done", "Completed.Movie.2020.mp4")
        val titles = LocalCatalogue.build(listOf(first, second, movie, completed))
        val entries = LocalCatalogue.continueWatching(
            titles,
            mapOf(
                "e1" to PlaybackResumePoint(4_000, 30_000, 100),
                "e2" to PlaybackResumePoint(2_000, 30_000, 200),
                "m1" to PlaybackResumePoint(1_000, 120_000, 150),
                "done" to PlaybackResumePoint(0, 120_000, 300),
                "missing" to PlaybackResumePoint(1_000, 20_000, 400),
            ),
        )

        assertEquals(listOf("e2"), entries.filter { it.title.isSeries }.map { it.media.documentId })
        assertEquals(listOf("e2", "m1"), entries.map { it.media.documentId })
        assertFalse("Zero/completed resume positions are not shown", entries.any { it.media.documentId == "done" })
        assertEquals(setOf("e2", "m1"), entries.map { it.media.documentId }.toSet())
    }

    @Test fun continueWatchingUsesSeasonOrderWhenLegacyPositionsHaveNoTimestamp() {
        val first = video("e1", "The.Show.S01E01.mkv")
        val second = video("e2", "The.Show.S02E01.mkv")
        val title = LocalCatalogue.build(listOf(first, second)).single()
        val entry = LocalCatalogue.continueWatching(
            listOf(title),
            mapOf(
                "e1" to PlaybackResumePoint(4_000),
                "e2" to PlaybackResumePoint(2_000),
            ),
        ).single()
        assertEquals("e2", entry.media.documentId)
    }
}
