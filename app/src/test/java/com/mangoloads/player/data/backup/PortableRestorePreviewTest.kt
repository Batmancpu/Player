package com.mangoloads.player.data.backup

import com.mangoloads.player.ui.library.WatchPublicIdentity
import java.io.IOException
import java.util.UUID
import org.junit.Assert.*
import org.junit.Test

class PortableRestorePreviewTest {
    private val base = PortableCaptions(.0533f, .08f, 0, PortableCaptionStyle.SYSTEM)
    private val title = checkNotNull(WatchPublicIdentity.fromMatch("tt1234567", false))
    private val old = PortableHistoryRecord(UUID(3, 7), 1_000, null, false, false, title)

    @Test fun mergesOnlyNewAndAdvancingRecordsAndKeepsLocalHistory() {
        val duplicate = old.copy(transferKey = UUID(5, 7), playedMs = 400)
        val ahead = old.copy(transferKey = UUID(6, 7), playedMs = 4_000, finalized = true)
        val localOnly = old.copy(transferKey = UUID(9, 7))
        val added = old.copy(transferKey = UUID(11, 7))
        val updated = old.copy(playedMs = 2_000, naturallyCompleted = true)
        val current = PortableBackupBundle(base, listOf(old, duplicate, ahead, localOnly))
        val incoming = PortableBackupBundle(base.copy(delayMs = 400), listOf(updated, duplicate, ahead.copy(playedMs = 2_000, finalized = false), added))
        val preview = previewPortableRestore(current, incoming)
        assertEquals(listOf(PortableHistoryChange.ADVANCES, PortableHistoryChange.UNCHANGED,
            PortableHistoryChange.LOCAL_NEWER, PortableHistoryChange.NEW), preview.records.map { it.change })
        assertEquals(setOf(CaptionBackupField.DELAY), preview.captions.changedFields)
        assertEquals(5, preview.mergedCount)
        assertEquals(PortableBackupBundle(base, listOf(updated, duplicate, ahead, localOnly, added)),
            preview.mergeCandidate(includeIncomingCaptions = false))
        assertEquals(incoming.captions, preview.mergeCandidate(includeIncomingCaptions = true).captions)
        assertEquals(listOf(old, duplicate, ahead, localOnly), current.history)
    }

    @Test fun differingIdentityDateOrFinalizedTotalsRequireExplicitResolution() {
        val fixed = old.copy(finalized = true, naturallyCompleted = true)
        val current = PortableBackupBundle(base, listOf(fixed))
        for (untrusted in listOf(
            fixed.copy(title = WatchPublicIdentity.fromMatch("tt1111111", false)),
            fixed.copy(recordedAtEpochMs = 1_788_000_000_000L),
            fixed.copy(playedMs = 2_000),
            fixed.copy(playedMs = 2_000, finalized = false, naturallyCompleted = false),
        )) {
            val preview = previewPortableRestore(current, PortableBackupBundle(base, listOf(untrusted)))
            assertTrue(preview.hasConflicts)
            assertEquals(PortableHistoryChange.CONFLICT, preview.records.single().change)
            assertThrows(IOException::class.java) { preview.mergeCandidate(true) }
        }
    }

    @Test fun noSilentHistoryTruncationOrDuplicateAcceptance() {
        val records = List(PortableHistoryRecords.MAX_RECORDS) { old.copy(transferKey = UUID(21, it.toLong())) }
        val current = PortableBackupBundle(base, records)
        val preview = previewPortableRestore(current, PortableBackupBundle(base, listOf(old)))
        assertEquals(PortableHistoryRecords.MAX_RECORDS + 1, preview.mergedCount)
        assertFalse(preview.hasConflicts)
        assertThrows(IOException::class.java) { preview.mergeCandidate(true) }
        assertThrows(IOException::class.java) {
            previewPortableRestore(current, PortableBackupBundle(base, listOf(old, old)))
        }
    }
}
