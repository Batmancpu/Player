package com.mangoloads.player.ui.player

import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/** A reservation belongs to the current worker claim, not just a movie or an app-process object. */
internal class SubtitleProviderLease(
    private val disk: SubtitleQueueStateAccess,
    private val claim: SubtitleLedgerLease,
    private val now: () -> Long,
    val current: suspend () -> Boolean,
) {
    suspend fun permit(operation: SubtitleOperation): Boolean {
        if (!current()) return false
        var stamp = now()
        var outcome = disk.transact(stamp) { it.reserveSubDl(claim, operation, stamp) }
        if (outcome is SubDlReservation.Wait) {
            val limit = outcome.delay
            val remaining = if (stamp < limit.recordedAtMs) Long.MAX_VALUE
                else limit.durationMs - (stamp - limit.recordedAtMs)
            // A second download in the same job may wait only for normal short pacing.
            // Long server waits and exhausted daily quota remain durable for a later job.
            if (remaining !in 1..SubDlRequestQuota.MIN_INTERVAL_MS) return false
            delay(remaining)
            if (!current()) return false
            stamp = now()
            outcome = disk.transact(stamp) { it.reserveSubDl(claim, operation, stamp) }
        }
        // Cancellation or edition/consent change after the reservation never reclaims quota.
        return outcome is SubDlReservation.Reserved && current()
    }

    suspend fun retainServerDelay(header: String?) = withContext(NonCancellable) {
        val stamp = now().coerceAtLeast(0L)
        val retry = SubtitleQueuePolicy.limited(stamp, header)
        // The API's allowance and temporary outages may span both routes.
        disk.transact(stamp) { ledger ->
            val next = ledger.recordSubDlCooldown(SubtitleOperation.SEARCH, retry)
                .recordSubDlCooldown(SubtitleOperation.DOWNLOAD, retry)
            next to Unit
        }
    }
}

/** Joins the opt-in wire adapter to one claimed, revalidated exact-edition queue operation. */
internal suspend fun acquireSubDlCaptions(
    search: EnglishSubtitleSearch,
    runtimeMs: Long?,
    demand: EnglishCaptionDemand,
    access: SubtitleProviderLease,
    lookup: suspend () -> SubDlSearchResult,
    download: suspend (SubtitleCandidate) -> SubtitleTransfer,
    markCredentialsRejected: suspend () -> Unit,
): SubtitleAcquisitionResult {
    if (!access.current()) return SubtitleAcquisitionResult.StaleScope
    if (demand.newSlots == 0) return SubtitleAcquisitionResult.AlreadySatisfied
    if (!access.permit(SubtitleOperation.SEARCH)) return SubtitleAcquisitionResult.Deferred
    val candidates = when (val response = lookup()) {
        is SubDlSearchResult.Complete -> response.candidates
        SubDlSearchResult.Deferred -> return SubtitleAcquisitionResult.Deferred
        is SubDlSearchResult.Limited -> {
            access.retainServerDelay(response.retryAfter)
            return SubtitleAcquisitionResult.Deferred
        }
        SubDlSearchResult.CredentialsRejected -> {
            markCredentialsRejected()
            return SubtitleAcquisitionResult.AuthorizationNeeded
        }
    }
    return SubtitleAcquisition.collect(
        search, runtimeMs, candidates, completeSearch = true, stillCurrent = access.current,
        gate = { source -> if (source == SubtitleSource.SUB_DL) SubtitleTransferGate.READY else SubtitleTransferGate.SUSPENDED },
        fetch = { candidate ->
            if (access.permit(SubtitleOperation.DOWNLOAD)) download(candidate) else SubtitleTransfer.TransientFailure
        },
        demand = demand,
    ) { _, outcome ->
        when (outcome) {
            is SubtitleTransfer.Limited -> access.retainServerDelay(outcome.retryAfter)
            SubtitleTransfer.CredentialsRejected -> markCredentialsRejected()
            else -> Unit
        }
    }
}
