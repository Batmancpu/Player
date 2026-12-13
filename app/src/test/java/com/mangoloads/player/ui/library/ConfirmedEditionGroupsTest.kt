package com.mangoloads.player.ui.library

import org.junit.Assert.assertEquals
import org.junit.Test

class ConfirmedEditionGroupsTest {
    private val tree = "test-library"
    private val imdb = "tt0000101"

    private fun video(id: String, name: String, modified: Long = 120) =
        DiscoveredLocalMedia(id, name, LocalMediaKind.VIDEO, sizeBytes = 420, modifiedAtEpochMs = modified)

    private fun proof(
        file: DiscoveredLocalMedia,
        id: String = imdb,
        season: Int? = null,
        episode: Int? = null,
        evidence: WatchMatchEvidence = WatchMatchEvidence.USER_CONFIRMED,
        selection: String = tree,
    ): ConfirmedEditionEvidence = ConfirmedEditionEvidence(
        checkNotNull(indexedWatchEdition(selection, file)),
        WatchPublicMatch(checkNotNull(WatchPublicIdentity.fromMatch(id, season != null, season, episode)), evidence),
    )

    @Test fun groupsOnlyConfirmedCopiesWithCurrentRevisions() {
        val theatrical = video("theatrical", "The Road (1997) 720p.mp4")
        val extended = video("extended", "The Road (1997) Extended 4K.mkv")
        val guessed = video("guessed", "The Road (1997) 1080p.mkv")
        val other = video("other", "The Road (1997) Remaster.mkv")
        val revised = video("revised", "The Road (1997) BluRay.mkv")
        val swapped = video("swapped", "The Road (1997) WEB.mkv")
        val titles = LocalCatalogue.build(listOf(theatrical, extended, guessed, other, revised, swapped))
        val proofs = mapOf(
            theatrical.documentId to proof(theatrical),
            extended.documentId to proof(extended, evidence = WatchMatchEvidence.CACHED_LOCAL_SIDECAR),
            guessed.documentId to proof(guessed, evidence = WatchMatchEvidence.CACHED_CATALOGUE_MATCH),
            other.documentId to proof(other, id = "tt0000102"),
            revised.documentId to proof(revised.copy(modifiedAtEpochMs = 119)),
            swapped.documentId to proof(swapped, selection = "another-grant"),
        )
        val group = confirmedEditionGroups(tree, titles, proofs).single()
        assertEquals(imdb, group.identity.imdbId)
        assertEquals(listOf(extended, theatrical), group.copies)
        assertEquals("file:extended", group.representativeTitle.key)
    }

    @Test fun episodesNeverGroupAcrossCoordinatesAndRejectASeriesGuess() {
        val oneA = video("one-a", "Show S02E01 720p.mp4")
        val oneB = video("one-b", "Show S02E01 1080p.mp4")
        val two = video("two", "Show S02E02 1080p.mp4")
        val wrong = video("wrong", "Show S02E03 720p.mp4")
        val guessed = video("guessed", "Show S02E01 4K.mp4")
        val titles = LocalCatalogue.build(listOf(oneA, oneB, two, wrong, guessed))
        val proofs = mapOf(
            oneA.documentId to proof(oneA, season = 2, episode = 1),
            oneB.documentId to proof(oneB, season = 2, episode = 1),
            two.documentId to proof(two, season = 2, episode = 2),
            wrong.documentId to proof(wrong, season = 2, episode = 1),
            guessed.documentId to proof(guessed, season = 2, episode = 1, evidence = WatchMatchEvidence.CACHED_CATALOGUE_MATCH),
        )
        val group = confirmedEditionGroups(tree, titles, proofs).single()
        assertEquals(1, group.identity.episode)
        assertEquals(setOf(oneA, oneB), group.copies.toSet())
    }
    @Test fun aliasesKeepTheirSearchPositionAndRememberOnlyAnExactCopy() {
        val a = video("a", "First Copy (1997) 720p.mp4")
        val b = video("b", "Different Alias (1997) 1080p.mp4")
        val unproven = video("u", "First Copy (1997) 4K.mp4")
        val titles = LocalCatalogue.build(listOf(a, b, unproven))
        val group = confirmedEditionGroups(tree, titles, mapOf("a" to proof(a), "b" to proof(b))).single()
        val byDocument = titles.associateBy { it.files.single().documentId }
        val candidates = listOf(byDocument.getValue("a"), byDocument.getValue("u"), byDocument.getValue("b"))
        assertEquals(listOf(group.representativeTitle, byDocument.getValue("u")),
            collapseConfirmedMovieCopies(candidates, listOf(group)))
        val selected = proof(a).revision.cacheBindingToken()
        assertEquals(a, selectedEdition(tree, group, selected))
        val changed = group.copy(copies = listOf(b, a.copy(modifiedAtEpochMs = 121)))
        assertEquals(b, selectedEdition(tree, changed, selected))
        assertEquals(b, selectedEdition("another-tree", changed, selected))
    }
}
