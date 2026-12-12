package com.mangoloads.player.data.backup

import java.io.IOException
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class PortableRestoreRecoveryTest {
    private val captions = PortableCaptions(.0533f, .08f, 0, PortableCaptionStyle.SYSTEM)
    private val old = PortableHistoryRecord(UUID(1, 1), 1_000, null, true, false, null)
    private val incoming = PortableHistoryRecord(UUID(2, 2), 2_000, null, true, false, null)

    private class Journal : PortableRestoreDurability {
        var pending: PendingPortableRestore? = null
        var failStage = false
        var stages = 0
        override suspend fun read() = pending
        override suspend fun stage(plan: PendingPortableRestore) {
            if (failStage) throw IOException("Synthetic full storage")
            check(pending == null)
            pending = plan
            stages++
        }
        override suspend fun acknowledgeApplied(readback: PendingPortableRestore) {
            check(readback == pending)
            pending = null
        }
    }

    private class Destination(var live: PortableBackupBundle) : PortableRestoreDestination {
        var failHistory = false
        var failCaptionCommit = false
        var diskCaptions = live.captions
        var writes = 0
        override suspend fun snapshot() = live
        override suspend fun writeCaptions(captions: PortableCaptions) {
            live = live.copy(captions = captions)
            writes++
            if (failCaptionCommit) throw IOException("Synthetic failed caption disk write")
            diskCaptions = captions
        }
        override suspend fun mergeHistory(records: List<PortableHistoryRecord>) {
            if (failHistory) throw IOException("Synthetic interrupted merge")
            check(records.map { it.transferKey }.containsAll(live.history.map { it.transferKey }))
            live = live.copy(history = records.reversed()) // Order is not an identity change.
            writes++
        }
    }

    @Test fun interruptedApplyIsNotVisibleThroughRecoveryGateUntilBothStoresMatch() = runBlocking {
        val original = PortableBackupBundle(captions, listOf(old))
        val imported = PortableBackupBundle(captions.copy(delayMs = 400), listOf(incoming))
        val destination = Destination(original)
        val journal = Journal()
        destination.failHistory = true
        val first = PortableRestoreRecovery(journal, destination)
        assertTrue(runCatching { first.confirmMerge(original, imported, true) }.exceptionOrNull() is IOException)
        assertNotNull(journal.pending)
        assertEquals(listOf(old), destination.live.history)
        assertEquals(imported.captions, destination.live.captions)

        val afterRestart = PortableRestoreRecovery(journal, destination)
        assertTrue(runCatching { afterRestart.readVisible() }.exceptionOrNull() is IOException)
        destination.failHistory = false
        val restored = afterRestart.readVisible()
        assertEquals(imported.captions, restored.captions)
        assertEquals(setOf(old, incoming), restored.history.toSet())
        assertNull(journal.pending)
        assertEquals(4, destination.writes)
        assertEquals(1, journal.stages)
        val duplicate = afterRestart.confirmMerge(restored, imported, true)
        assertEquals(restored.captions, duplicate.captions)
        assertEquals(restored.history.toSet(), duplicate.history.toSet())
        assertEquals(4, destination.writes)
    }

    @Test fun stalePreviewOrIncompleteJournalWriteDoNotMutateDestinations() = runBlocking {
        val original = PortableBackupBundle(captions, listOf(old))
        val imported = PortableBackupBundle(captions.copy(delayMs = 400), listOf(incoming))
        val destination = Destination(original)
        val journal = Journal()
        val recovery = PortableRestoreRecovery(journal, destination)
        val stale = original.copy(captions = captions.copy(delayMs = 100))
        assertTrue(runCatching { recovery.confirmMerge(stale, imported, true) }.exceptionOrNull() is IOException)
        journal.failStage = true
        assertTrue(runCatching { recovery.confirmMerge(original, imported, true) }.exceptionOrNull() is IOException)
        assertEquals(original, destination.live)
        assertEquals(0, destination.writes)
        assertNull(journal.pending)
    }

    @Test fun retryCommitsCaptionsEvenWhenMemoryAlreadyMatchesPendingRestore() = runBlocking {
        val original = PortableBackupBundle(captions, listOf(old))
        val replacement = captions.copy(delayMs = 400)
        val destination = Destination(original)
        val journal = Journal()
        val recovery = PortableRestoreRecovery(journal, destination)
        val incoming = PortableBackupBundle(replacement, emptyList())
        destination.failCaptionCommit = true
        assertTrue(runCatching { recovery.confirmMerge(original, incoming, true) }.exceptionOrNull() is IOException)
        assertEquals(replacement, destination.live.captions)
        assertEquals(captions, destination.diskCaptions)
        assertNotNull(journal.pending)

        destination.failCaptionCommit = false
        recovery.recoverBeforeVisible()
        assertEquals(replacement, destination.diskCaptions)
        assertNull(journal.pending)
        assertEquals(listOf(old), recovery.readVisible().history)
    }

    @Test fun archiveAndCaptionOperationsWaitForPendingRecovery() = runBlocking {
        val original = PortableBackupBundle(captions, listOf(old))
        val replacement = captions.copy(delayMs = 400)
        val restored = PortableBackupBundle(replacement, listOf(old, incoming))
        val destination = Destination(original)
        val journal = Journal()
        val recovery = PortableRestoreRecovery(journal, destination)
        journal.pending = PendingPortableRestore(UUID(3, 3), restored)
        destination.failHistory = true
        var ordinarySaveCalled = false
        val blocked = runCatching { recovery.withSettledStores { ordinarySaveCalled = true } }.exceptionOrNull()
        assertTrue(blocked is IOException)
        assertFalse(ordinarySaveCalled)
        assertNotNull(journal.pending)

        destination.failHistory = false
        val firstVisible = recovery.withSettledStores {
            ordinarySaveCalled = true
            destination.snapshot().let { it.copy(history = it.history.sortedBy { row -> row.transferKey }) }
        }
        assertTrue(ordinarySaveCalled)
        assertEquals(restored, firstVisible)
        assertNull(journal.pending)
    }

    @Test fun readOnlyBackupDoesNotApplyPendingRestoreAndConfirmationRejectsStalePreview() = runBlocking {
        val original = PortableBackupBundle(captions, listOf(old))
        val input = PortableBackupBundle(captions.copy(delayMs = 400), listOf(incoming))
        val destination = Destination(original)
        val journal = Journal()
        val recovery = PortableRestoreRecovery(journal, destination)
        val preview = previewPortableRestore(recovery.readForBackup(), input)
        journal.pending = PendingPortableRestore(UUID(6, 6), preview.mergeCandidate(true))
        assertTrue(runCatching { recovery.readForBackup() }.exceptionOrNull() is IOException)
        assertTrue(runCatching { recovery.confirmPreview(preview, true) }.exceptionOrNull() is IOException)
        assertEquals(0, destination.writes)
        assertEquals(original, destination.live)
        assertNotNull(journal.pending)

        recovery.recoverBeforeVisible()
        assertEquals(2, destination.writes)
        val after = recovery.readForBackup()
        assertTrue(runCatching { recovery.confirmPreview(preview, true) }.exceptionOrNull() is IOException)
        assertEquals(after, recovery.readForBackup())
        assertEquals(2, destination.writes)
        assertNull(journal.pending)
    }

}
