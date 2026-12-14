package com.mangoloads.player.ui.player

import java.io.IOException
import java.util.UUID
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

internal interface SubtitleQueueStateAccess {
    suspend fun <T> transact(nowMs: Long, change: (SubtitleDurableLedger) -> Pair<SubtitleDurableLedger, T>): T
}

internal enum class SubtitleQueueRunResult { BUSY, NOT_READY, READY, DEFERRED, NO_MATCH, NEEDS_AUTHORIZATION, STALE_SCOPE }

/** Runs at most one already selected job; never schedules, grants access, or owns provider keys. */
internal class SubtitleQueueWorker(
    private val disk: SubtitleQueueStateAccess,
    private val now: () -> Long,
) {
    /**
     * The caller supplies verified selected scope, provider rights, quota and current offline/saver
     * state. [publish] checks the supplied guard immediately before its app-private ready marker.
     */
    suspend fun run(
        key: SubtitleQueueKey,
        canRun: suspend () -> Boolean,
        acquire: suspend (SubtitleProviderLease) -> SubtitleAcquisitionResult,
        publish: suspend (List<ValidatedSubtitleDownload>, suspend () -> Boolean) -> Boolean,
    ): SubtitleQueueRunResult {
        if (!lane.tryLock()) return SubtitleQueueRunResult.BUSY
        val claim = SubtitleLedgerLease(SubtitleLedgerToken.derive(key), UUID.randomUUID())
        var settled = false
        var mayHaveClaim = false
        try {
            if (!canRun()) return SubtitleQueueRunResult.NOT_READY
            mayHaveClaim = true
            val work = disk.transact(now()) { value ->
                val stamp = now().coerceAtLeast(0L)
                val row = value.rows.singleOrNull { it.token == claim.token }?.restoreFor(key)
                val claimed = row?.let { value.claim(it, stamp, claim.id) }
                (claimed ?: value) to row?.takeIf { claimed != null }
            } ?: return SubtitleQueueRunResult.NOT_READY

            suspend fun isEligible(): Boolean {
                currentCoroutineContext().ensureActive()
                return disk.transact(now()) { state -> state to (state.lease == claim) } && canRun()
            }

            if (!isEligible()) return SubtitleQueueRunResult.STALE_SCOPE
            val outcome = try {
                acquire(SubtitleProviderLease(disk, claim, now, ::isEligible))
            } catch (_: IOException) {
                SubtitleAcquisitionResult.Deferred
            }
            if (!isEligible()) return SubtitleQueueRunResult.STALE_SCOPE
            val result = when (outcome) {
                is SubtitleAcquisitionResult.Ready -> {
                    publication.withLock {
                        if (!isEligible()) return SubtitleQueueRunResult.STALE_SCOPE
                        val committed = try { publish(outcome.tracks, ::isEligible) } catch (_: IOException) { false }
                        if (committed) {
                            settled = disk.transact(now().coerceAtLeast(0L)) { state ->
                                val commit = state.settle(claim, null)
                                (commit ?: state) to (commit != null)
                            }
                            return if (settled) SubtitleQueueRunResult.READY else SubtitleQueueRunResult.STALE_SCOPE
                        }
                    }
                    SubtitleQueueRunResult.DEFERRED
                }
                SubtitleAcquisitionResult.AlreadySatisfied -> {
                    settled = disk.transact(now().coerceAtLeast(0L)) { state ->
                        val commit = state.settle(claim, null)
                        (commit ?: state) to (commit != null)
                    }
                    return if (settled) SubtitleQueueRunResult.READY else SubtitleQueueRunResult.STALE_SCOPE
                }
                SubtitleAcquisitionResult.NoCompatibleResults -> SubtitleQueueRunResult.NO_MATCH
                SubtitleAcquisitionResult.Deferred -> SubtitleQueueRunResult.DEFERRED
                SubtitleAcquisitionResult.AuthorizationNeeded -> SubtitleQueueRunResult.NEEDS_AUTHORIZATION
                SubtitleAcquisitionResult.StaleScope -> return SubtitleQueueRunResult.STALE_SCOPE
            }
            val stamp = now().coerceAtLeast(0L)
            val failures = (work.failures + 1).coerceAtMost(255)
            val retry = when (result) {
                SubtitleQueueRunResult.NO_MATCH -> SubtitleQueuePolicy.negative(stamp)
                else -> SubtitleQueuePolicy.transient(stamp, work.failures, (claim.id.leastSignificantBits and 127L).toInt())
            }
            settled = disk.transact(stamp) { state ->
                val commit = state.settle(claim, retry, failures)
                (commit ?: state) to (commit != null)
            }
            return if (settled) result else SubtitleQueueRunResult.STALE_SCOPE
        } finally {
            try {
                if (mayHaveClaim && !settled) {
                    // The operation may have been cancelled just after a durable claim committed.
                    // Scope revoked by an explicit cancel/correction wins over this cleanup.
                    withContext(NonCancellable) {
                        val stamp = now().coerceAtLeast(0L)
                        try {
                            disk.transact(stamp) { state ->
                                val prior = state.rows.singleOrNull { it.token == claim.token }
                                val backoff = SubtitleQueueDelay(stamp, 30_000L)
                                (state.settle(claim, backoff, prior?.failures ?: 0) ?: state) to Unit
                            }
                        } catch (_: IOException) {
                            // The old durable claim remains fail-closed until process recovery.
                        }
                    }
                }
            } finally {
                lane.unlock()
            }
        }
    }

    suspend fun cancel(key: SubtitleQueueKey) = publication.withLock {
        disk.transact(now().coerceAtLeast(0L)) { state -> state.cancel(key) to Unit }
    }

    private companion object {
        /** Cancellation invalidates the claim but cannot admit a second running transport. */
        val lane = Mutex()
        val publication = Mutex()
    }
}
