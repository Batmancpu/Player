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
    suspend fun writeGeneral(general: PortableGeneralSettings): Unit =
        throw IOException("General restore destination unavailable")
    suspend fun mergeManualMatches(matches: List<PortableManualMatch>): Unit =
        throw IOException("Manual match restore destination unavailable")

    /** Android can atomically commit both allowlisted sections in one preferences editor. */
    suspend fun writeSettings(captions: PortableCaptions, general: PortableGeneralSettings?) {
        writeCaptions(captions)
        if (general != null) writeGeneral(general)
    }
}

/**
 * One app-owned instance must gate every relevant read/write before this can expose restore in UI.
 * Successful staging defines a roll-forward transaction; an interruption keeps the pending record.
 */
internal class PortableRestoreRecovery(
    private val durability: PortableRestoreDurability,
    private val destination: PortableRestoreDestination,
    private val finishHistoryReset: suspend () -> Unit = {},
    private val requireNoHistoryReset: suspend () -> Unit = {},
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

    /** Compose the explicit selected-scope export while excluding writes or pending restore. */
    suspend fun readForExport(
        scopedManualChoices: suspend () -> List<PortableManualMatch>,
    ): PortableBackupBundle = mutex.withLock {
        requireNoPending()
        val live = destination.snapshot()
        live.copy(manualMatches = mergePortableManualSuggestions(live.manualMatches, scopedManualChoices()))
    }

    /** Accept the exact baseline and input originally shown to the user. */
    suspend fun confirmPreview(
        preview: PortableRestorePreview,
        includeIncomingCaptions: Boolean,
        includeIncomingGeneral: Boolean = false,
        includeIncomingManualMatches: Boolean = false,
    ): PortableBackupBundle = confirmMerge(
        preview.capturedCurrent(), preview.capturedIncoming(), includeIncomingCaptions,
        includeIncomingGeneral, includeIncomingManualMatches,
    )

    /** Call only after explicit user confirmation of this exact validated preview. */
    suspend fun confirmMerge(
        expectedCurrent: PortableBackupBundle,
        incoming: PortableBackupBundle,
        includeIncomingCaptions: Boolean,
        includeIncomingGeneral: Boolean = false,
        includeIncomingManualMatches: Boolean = false,
    ): PortableBackupBundle = mutex.withLock {
        requireNoPending()
        val current = destination.snapshot().canonical()
        if (current != expectedCurrent.canonical()) throw StalePortableRestorePreviewException()
        val merged = previewPortableRestore(current, incoming).mergeCandidate(
            includeIncomingCaptions, includeIncomingGeneral, includeIncomingManualMatches,
        ).canonical()
        if (merged == current) return@withLock current
        // Keep journal ownership limited to changed, explicitly accepted optional sections.
        val target = merged.copy(
            general = merged.general.takeIf { it != current.general },
            manualMatches = merged.manualMatches.takeIf { it != current.manualMatches }.orEmpty(),
        )
        durability.stage(PendingPortableRestore(UUID.randomUUID(), target))
        restorePending()
        destination.snapshot()
    }

    private suspend fun requireNoPending() {
        requireNoHistoryReset()
        if (durability.read() != null) throw PortableRestorePendingException()
    }

    private suspend fun restorePending() {
        finishHistoryReset()
        val pending = durability.read() ?: return
        val target = pending.target.canonical()
        val current = destination.snapshot().canonical().projectToPending(target)
        // Recover after interruption between these commits without replacing an unrelated row.
        // A BRB1 journal does not own any setting or manual suggestions introduced by BRB2.
        val rechecked = previewPortableRestore(current, target).mergeCandidate(
            includeIncomingCaptions = true,
            includeIncomingGeneral = target.general != null,
            includeIncomingManualMatches = target.manualMatches.isNotEmpty(),
        ).canonical()
        if (rechecked != target) throw IOException("Saved history changed during restore")
        // A failed SharedPreferences.commit can still change the in-memory snapshot.
        // Always retry a durable idempotent write before acknowledging the pending plan.
        destination.writeSettings(target.captions, target.general)
        if (current.history != target.history) destination.mergeHistory(target.history)
        // Always retry an opted-in suggestions write, even if only memory matches.
        if (target.manualMatches.isNotEmpty()) destination.mergeManualMatches(target.manualMatches)
        val actual = destination.snapshot().canonical().projectToPending(target)
        if (actual != target) throw IOException("Restore destinations did not match their committed target")
        durability.acknowledgeApplied(PendingPortableRestore(pending.id, actual))
    }

    private fun PortableBackupBundle.projectToPending(target: PortableBackupBundle): PortableBackupBundle =
        copy(
            general = general.takeIf { target.general != null },
            manualMatches = manualMatches.takeIf { target.manualMatches.isNotEmpty() }.orEmpty(),
        )

    private fun PortableBackupBundle.canonical(): PortableBackupBundle = copy(
        history = history.sortedBy { it.transferKey },
        manualMatches = manualMatches.sortedBy { it.identity.groupKey },
    )
}
