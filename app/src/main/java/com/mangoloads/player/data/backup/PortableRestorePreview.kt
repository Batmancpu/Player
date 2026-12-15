package com.mangoloads.player.data.backup

import java.io.IOException
import java.util.UUID

internal enum class PortableHistoryChange { NEW, UNCHANGED, ADVANCES, LOCAL_NEWER, CONFLICT }

internal data class PortableHistoryDifference(
    val change: PortableHistoryChange,
    val current: PortableHistoryRecord?,
    val incoming: PortableHistoryRecord,
)

/** Diff before any write. No destructive replace or implicit conflict resolution. */
internal class PortableRestorePreview internal constructor(
    val captions: CaptionBackupPreview,
    val records: List<PortableHistoryDifference>,
    private val currentHistory: List<PortableHistoryRecord>,
    val currentGeneral: PortableGeneralSettings?,
    val incomingGeneral: PortableGeneralSettings?,
    private val currentManualMatches: List<PortableManualMatch>,
    val incomingManualMatches: List<PortableManualMatch>,
) {
    val mergedCount: Int get() = currentHistory.size + records.count { it.change == PortableHistoryChange.NEW }
    val hasConflicts: Boolean get() = records.any { it.change == PortableHistoryChange.CONFLICT }

    /** Keep the validated snapshots used to display the preview, not a later live baseline. */
    internal fun capturedCurrent() = PortableBackupBundle(
        captions.current, currentHistory.toList(), currentGeneral, currentManualMatches.toList(),
    )
    internal fun capturedIncoming() = PortableBackupBundle(
        captions.incoming, records.map { it.incoming }, incomingGeneral, incomingManualMatches.toList(),
    )

    val hasGeneralChanges: Boolean get() = incomingGeneral != null && incomingGeneral != currentGeneral
    val manualMatchAdditions: Int = run {
        val known = currentManualMatches.mapTo(HashSet()) { it.identity.imdbId }
        incomingManualMatches.count { it.identity.imdbId !in known }
    }
    val manualMatchMergeFits: Boolean =
        currentManualMatches.size + manualMatchAdditions <= PortableManualMatches.MAX_RECORDS

    val hasManualMatchConflicts: Boolean get() {
        val existing = currentManualMatches.associateBy { it.identity.imdbId }
        return incomingManualMatches.any { next ->
            existing[next.identity.imdbId]?.let { it != next } == true
        }
    }

    /**
     * Produces a candidate only; not an apply operation. A caller must recheck its live snapshot
     * before a future write, and present any unresolved conflicts rather than data loss.
     */
    fun mergeCandidate(
        includeIncomingCaptions: Boolean,
        includeIncomingGeneral: Boolean = false,
        includeIncomingManualMatches: Boolean = false,
    ): PortableBackupBundle {
        if (hasConflicts) throw IOException("Viewing history has unresolved conflicts")
        if (mergedCount > PortableHistoryRecords.MAX_RECORDS) throw IOException("Merged history exceeds the portable limit")
        val combined = currentHistory.associateByTo(LinkedHashMap()) { it.transferKey }
        records.forEach {
            if (it.change == PortableHistoryChange.NEW || it.change == PortableHistoryChange.ADVANCES) {
                combined[it.incoming.transferKey] = it.incoming
            }
        }
        val manualMatches = if (includeIncomingManualMatches) {
            if (hasManualMatchConflicts) throw IOException("Manual public matches have unresolved conflicts")
            val unique = (currentManualMatches + incomingManualMatches).distinctBy { it.identity.imdbId }
            if (unique.size > PortableManualMatches.MAX_RECORDS) throw IOException("Merged manual matches exceed the portable limit")
            unique.sortedBy { it.identity.groupKey }
        } else currentManualMatches.toList()
        return PortableBackupBundle(
            if (includeIncomingCaptions) captions.incoming else captions.current,
            combined.values.toList(),
            if (includeIncomingGeneral) incomingGeneral ?: currentGeneral else currentGeneral,
            manualMatches,
        )
    }
}

internal fun previewPortableRestore(
    current: PortableBackupBundle,
    incoming: PortableBackupBundle,
): PortableRestorePreview {
    fun unique(records: List<PortableHistoryRecord>): Map<UUID, PortableHistoryRecord> {
        if (records.size > PortableHistoryRecords.MAX_RECORDS) throw IOException("History exceeds the portable limit")
        val indexed = records.associateBy { it.transferKey }
        if (indexed.size != records.size) throw IOException("Duplicate history transfer identity")
        return indexed
    }

    val local = unique(current.history)
    val imported = unique(incoming.history)
    val diffs = imported.values.map { next ->
        val previous = local[next.transferKey]
        PortableHistoryDifference(comparePortableHistory(previous, next), previous, next)
    }
    fun validated(rows: List<PortableManualMatch>): List<PortableManualMatch> {
        if (rows.size > PortableManualMatches.MAX_RECORDS || rows.map { it.identity.imdbId }.toSet().size != rows.size) {
            throw IOException("Invalid or duplicate manual public matches")
        }
        return rows.toList()
    }

    return PortableRestorePreview(
        CaptionBackupPreview(current.captions, incoming.captions), diffs, local.values.toList(),
        current.general, incoming.general, validated(current.manualMatches), validated(incoming.manualMatches),
    )
}

/** The merge and authenticated imported overlay must agree on conflicts and monotonic progress. */
internal fun comparePortableHistory(previous: PortableHistoryRecord?, next: PortableHistoryRecord): PortableHistoryChange =
    when {
        previous == null -> PortableHistoryChange.NEW
        previous == next -> PortableHistoryChange.UNCHANGED
        advances(next, previous) -> PortableHistoryChange.ADVANCES
        advances(previous, next) -> PortableHistoryChange.LOCAL_NEWER
        else -> PortableHistoryChange.CONFLICT
    }

/** Only missing typed facts may be added to an otherwise immutable finalized observation. */
private fun advances(next: PortableHistoryRecord, previous: PortableHistoryRecord): Boolean {
    if (next.title != previous.title || next.recordedAtEpochMs != previous.recordedAtEpochMs ||
        (previous.catalogue != null && previous.catalogue != next.catalogue)) return false
    if (previous.finalized) return next.finalized && next.playedMs == previous.playedMs &&
        next.naturallyCompleted == previous.naturallyCompleted && previous.catalogue == null && next.catalogue != null
    return next.playedMs >= previous.playedMs && (!previous.naturallyCompleted || next.naturallyCompleted)
}
