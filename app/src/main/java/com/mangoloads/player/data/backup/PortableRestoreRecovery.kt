package com.mangoloads.player.data.backup

import java.io.IOException
import java.util.UUID
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

internal class PortableRestorePendingException : IOException("A saved restore must finish first")
internal class StalePortableRestorePreviewException : IOException("Saved data changed; preview the restore again")

internal data class PendingPortableRestore(val id: UUID, val target: PortableBackupBundle) {
    override fun toString(): String = "PendingPortableRestore(redacted)"
}

internal interface PortableRestoreDurability {
    suspend fun read(): PendingPortableRestore?
    suspend fun stage(plan: PendingPortableRestore)
    suspend fun acknowledgeApplied(readback: PendingPortableRestore)
}

internal interface PortableRestoreDestination {
    suspend fun snapshot(): PortableBackupBundle

    /** Both methods must be idempotent. History must never delete rows not named by the merge. */
    suspend fun writeCaptions(captions: PortableCaptions)
    suspend fun mergeHistory(records: List<PortableHistoryRecord>)
}

/**
 * One app-owned instance must gate every relevant read/write before this can expose restore in UI.
 * Successful staging defines a roll-forward transaction; an interruption keeps the pending record.
 */
internal class PortableRestoreRecovery(
    private val durability: PortableRestoreDurability,
    private val destination: PortableRestoreDestination,
) {
    private val mutex = Mutex()

    /** Startup may do this before the first read without projecting the archive if no plan is pending. */
    suspend fun recoverBeforeVisible() = mutex.withLock { restorePending() }

    suspend fun readVisible(): PortableBackupBundle = mutex.withLock {
        restorePending()
        destination.snapshot()
    }

    /** Archive checkpoints and caption saves cannot observe an interrupted merge. */
    suspend fun <T> withSettledStores(operation: suspend () -> T): T = mutex.withLock {
        restorePending()
        operation()
    }

    suspend fun hasPendingRestore(): Boolean = mutex.withLock { durability.read() != null }

    /** Preview and export can only read. A previously interrupted restore is a separate action. */
    suspend fun readForBackup(): PortableBackupBundle = mutex.withLock {
        requireNoPending()
        destination.snapshot()
    }

    /** Accept the exact baseline and input originally shown to the user. */
    suspend fun confirmPreview(preview: PortableRestorePreview, includeIncomingCaptions: Boolean): PortableBackupBundle =
        confirmMerge(preview.capturedCurrent(), preview.capturedIncoming(), includeIncomingCaptions)

    /** Call only after explicit user confirmation of this exact validated preview. */
    suspend fun confirmMerge(
        expectedCurrent: PortableBackupBundle,
        incoming: PortableBackupBundle,
        includeIncomingCaptions: Boolean,
    ): PortableBackupBundle = mutex.withLock {
        requireNoPending()
        val current = destination.snapshot().canonical()
        if (current != expectedCurrent.canonical()) throw StalePortableRestorePreviewException()
        val target = previewPortableRestore(current, incoming).mergeCandidate(includeIncomingCaptions).canonical()
        if (target == current) return@withLock current
        durability.stage(PendingPortableRestore(UUID.randomUUID(), target))
        restorePending()
        destination.snapshot()
    }

    private suspend fun requireNoPending() {
        if (durability.read() != null) throw PortableRestorePendingException()
    }

    private suspend fun restorePending() {
        val pending = durability.read() ?: return
        val target = pending.target.canonical()
        val current = destination.snapshot().canonical()
        // Recover after interruption between these commits without replacing an unrelated row.
        val rechecked = previewPortableRestore(current, target).mergeCandidate(true).canonical()
        if (rechecked != target) throw IOException("Saved history changed during restore")
        // A failed SharedPreferences.commit can still change the in-memory snapshot.
        // Always retry a durable idempotent write before acknowledging the pending plan.
        destination.writeCaptions(target.captions)
        if (current.history != target.history) destination.mergeHistory(target.history)
        val actual = destination.snapshot().canonical()
        if (actual != target) throw IOException("Restore destinations did not match their committed target")
        durability.acknowledgeApplied(PendingPortableRestore(pending.id, actual))
    }

    private fun PortableBackupBundle.canonical(): PortableBackupBundle =
        copy(history = history.sortedBy { it.transferKey })
}
