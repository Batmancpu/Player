package com.mangoloads.player.ui.library

import com.mangoloads.player.ui.player.WatchEditionIdentity
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class RecentlyIndexedTitlesTest {
    private val tree = "owned-library"
    private val today = LocalDate.of(2026, 12, 13)
    private fun video(id: String, name: String, revision: Long = 100L) =
        DiscoveredLocalMedia(id, name, LocalMediaKind.VIDEO, "owned-parent", 200L, revision)
    private fun key(media: DiscoveredLocalMedia, scope: String = tree): WatchEditionIdentity =
        checkNotNull(WatchEditionIdentity.fromVerifiedDocument(scope, media.documentId, media.sizeBytes!!, media.modifiedAtEpochMs!!))

    @Test fun ordersNewMediaByFirstTrustedScanNotProviderTimeOrRecentRescan() {
        val old = video("a", "Old Movie.mp4", 300L)
        val first = video("b", "New Film.mp4", 99L)
        val episode = video("c", "Moon Show S01E01.mp4")
        val laterEpisode = video("d", "Moon Show S01E02.mp4")
        val history = IndexObservationHistory()
            .afterCommittedScan(listOf(key(old), key(episode)), today.minusDays(40))
            .afterCommittedScan(listOf(key(old), key(episode), key(first)), today.minusDays(1))
            .afterCommittedScan(listOf(key(old), key(episode), key(first), key(laterEpisode)), today)
        val titles = LocalCatalogue.build(listOf(old, first, episode, laterEpisode))
        assertEquals(listOf("Moon Show", "New Film"), recentlyIndexedTitles(tree, titles, history).map { it.title })
    }

    @Test fun refusesToGuessDatesForMissingUnknownOrRevisedRows() {
        val missing = video("gone", "Missing Movie.mp4")
        val changed = video("replace", "Replaced Movie.mp4")
        val unknown = video("unverified", "Unknown Movie.mp4").copy(modifiedAtEpochMs = null)
        val observed = video("valid", "Visible Movie.mp4")
        val history = IndexObservationHistory().afterCommittedScan(listOf(key(missing), key(changed)), today.minusDays(1))
            .afterCommittedScan(listOf(key(changed), key(observed)), today)
        val titles = LocalCatalogue.build(listOf(missing, changed.copy(modifiedAtEpochMs = 101L), unknown, observed))
        assertEquals(listOf("Visible Movie"), recentlyIndexedTitles(tree, titles, history).map { it.title })
        assertEquals(emptyList<LocalTitle>(), recentlyIndexedTitles("other-library", titles, history))
        assertEquals(emptyList<LocalTitle>(), recentlyIndexedTitles(tree, titles, IndexObservationHistory()))
    }
}
