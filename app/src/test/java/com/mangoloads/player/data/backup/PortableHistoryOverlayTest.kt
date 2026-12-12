package com.mangoloads.player.data.backup

import java.io.IOException
import java.util.UUID
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class PortableHistoryOverlayTest {
    private fun history(id: Long, played: Long = 150L, finalized: Boolean = false) =
        PortableHistoryRecord(UUID(0L, id), played, null, finalized, false, null)

    @Test fun combinedSnapshotKeepsExactTransferKeysAndDoesNotDuplicateNativeRows() {
        val local = history(1)
        val imported = history(2)
        val advanced = local.copy(playedMs = 300L)
        assertEquals(listOf(advanced, imported), combinePortableHistory(listOf(local), listOf(imported, advanced)))
        assertEquals(listOf(imported), calculateImportedHistory(listOf(advanced), listOf(advanced, imported), listOf(imported, advanced)))
        assertEquals(listOf(imported), calculateImportedHistory(listOf(advanced), listOf(local), listOf(advanced, imported)))
    }

    @Test fun proposedPersistenceDoesNotLoseLocalOrImportedHistoryAndRejectsConflicts() {
        val local = history(1, finalized = true)
        val imported = history(2)
        assertThrows(IOException::class.java) { calculateImportedHistory(listOf(local), listOf(imported), listOf(local)) }
        assertThrows(IOException::class.java) { combinePortableHistory(listOf(local), listOf(local.copy(playedMs = 300L))) }
        assertThrows(IOException::class.java) { combinePortableHistory(listOf(local, local), emptyList()) }
        assertThrows(IOException::class.java) { calculateImportedHistory(listOf(local), listOf(imported), listOf(local, imported, imported)) }
        val full = List(PortableHistoryRecords.MAX_RECORDS) { history(it.toLong()) }
        assertThrows(IOException::class.java) { combinePortableHistory(full, listOf(history(8_000L))) }
    }
}
