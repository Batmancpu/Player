package com.mangoloads.player.ui.library

import org.junit.Assert.*
import org.junit.Test

class EpisodeEditionConfirmationTest {
    private val tree = "synthetic-folder-grant"
    private val title = "series:north star"
    private fun copy(id: String, label: String, time: Long? = 300L) =
        DiscoveredLocalMedia(id, label, LocalMediaKind.VIDEO, sizeBytes = 900L, modifiedAtEpochMs = time)

    @Test fun onlyAnExplicitExactSubsetIsGroupedAndRemembered() {
        val a = copy("one", "North Star 2020 S01E02 720p.mp4")
        val b = copy("two", "North Star 2020 S01E02 1080p.mp4")
        val c = copy("unknown", "North Star S01E02 4K.mp4")
        val candidates = checkNotNull(EpisodeEditionCandidates.forSlot(tree, title, 1, 2, listOf(a, b, c)))
        val aRevision = checkNotNull(indexedWatchEdition(tree, a))
        val bRevision = checkNotNull(indexedWatchEdition(tree, b))
        val record = checkNotNull(candidates.explicitlyConfirm(setOf(aRevision.cacheBindingToken(), bRevision.cacheBindingToken())))
        assertEquals(listOf(a, b), record.activeCopies(candidates))
        assertEquals(a, record.chosenFile(candidates))
        assertEquals(b, record.withPreferred(bRevision)?.chosenFile(candidates))
        assertNull(record.withPreferred(checkNotNull(indexedWatchEdition(tree, c))))
        assertTrue(LOCAL_EDITION_KEY.matches(candidates.slotKey))
        assertFalse(candidates.slotKey.contains("North", ignoreCase = true))
    }

    @Test fun revisionOrGrantChangesInvalidateTheWholeConfirmedSubset() {
        val a = copy("one", "North Star S01E02 720p.mp4")
        val b = copy("two", "North Star S01E02 1080p.mp4")
        val files = listOf(a, b)
        val candidates = checkNotNull(EpisodeEditionCandidates.forSlot(tree, title, 1, 2, files))
        val proof = checkNotNull(candidates.explicitlyConfirm(candidates.filesByRevision.keys))
        val revised = checkNotNull(EpisodeEditionCandidates.forSlot(tree, title, 1, 2, listOf(a, b.copy(modifiedAtEpochMs = 301))))
        val changedGrant = checkNotNull(EpisodeEditionCandidates.forSlot("other-grant", title, 1, 2, files))
        assertEquals(candidates.slotKey, revised.slotKey)
        assertNotEquals(candidates.slotKey, changedGrant.slotKey)
        assertEquals(emptyList<DiscoveredLocalMedia>(), proof.activeCopies(revised))
        assertEquals(emptyList<DiscoveredLocalMedia>(), proof.activeCopies(changedGrant))
    }

    @Test fun cannotConfirmKnownRemakesWrongSlotsMissingRevisionsOrInventedTokens() {
        val a = copy("one", "North Star 1989 S01E02 720p.mp4")
        val b = copy("two", "North Star 2024 S01E02 1080p.mp4")
        val candidates = checkNotNull(EpisodeEditionCandidates.forSlot(tree, title, 1, 2, listOf(a, b)))
        assertNull(candidates.explicitlyConfirm(candidates.filesByRevision.keys))
        assertNull(candidates.explicitlyConfirm(setOf(candidates.filesByRevision.keys.first(), "a".repeat(64))))
        assertNull(EpisodeEditionCandidates.forSlot(tree, title, 1, 3, listOf(a, b)))
        assertNull(EpisodeEditionCandidates.forSlot(tree, title, 1, 2, listOf(a, b.copy(modifiedAtEpochMs = null))))
        assertNull(EpisodeEditionCandidates.forSlot(tree, title, 1, 2, listOf(a, a.copy())))
    }
}
