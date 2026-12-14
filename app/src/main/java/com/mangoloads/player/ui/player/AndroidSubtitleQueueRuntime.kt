package com.mangoloads.player.ui.player

import android.content.Context

/** Runtime seam for the existing app-private disk queue, no service or permission. */
internal class AndroidSubtitleQueueRuntime(
    context: Context,
    private val disk: SubtitleQueueStateAccess = deviceSubtitleQueue(context),
    private val now: () -> Long = { System.currentTimeMillis().coerceAtLeast(0L) },
) {
    private val application = context.applicationContext
    private val worker = SubtitleQueueWorker(disk, now)

    suspend fun enqueueVerified(
        key: SubtitleQueueKey,
        allowQueueing: suspend () -> Boolean,
        currentScope: suspend () -> SubtitleQueueKey?,
        explicitRetry: Boolean = false,
    ): Boolean {
        if (!allowQueueing() || currentScope() != key) return false
        val stamp = now().coerceAtLeast(0L)
        val token = SubtitleLedgerToken.derive(key)
        return disk.transact(stamp) { state ->
            val next = state.enqueue(key, stamp, explicitRetry)
            next to next.rows.any { it.token == token && !it.cancelled }
        }
    }

    /**
     * The owner/foreground state, network and actual provider consent are supplied by the app.
     * Saving is local only and revalidates the lease and scope just before the ready marker.
     */
    suspend fun processVerified(
        key: SubtitleQueueKey,
        currentScope: suspend () -> SubtitleQueueKey?,
        authorizedAndOnline: suspend () -> Boolean,
        retainExisting: Boolean = false,
        collect: suspend (EnglishSubtitleSearch) -> SubtitleAcquisitionResult,
    ): SubtitleQueueRunResult {
        val search = EnglishSubtitleSearch.forExactMatch(key.identity) ?: return SubtitleQueueRunResult.NOT_READY
        return worker.run(key, {
            authorizedAndOnline() && currentScope() == key
        }, {
            collect(search)
        }) { captions, stillEligible ->
            GeneratedCaptionMediaStore.save(application, key, captions, retainReady = retainExisting, mayPublish = stillEligible).isNotEmpty()
        }
    }

    /** Call only after explicit consent and with a current vault/key generation and approved network. */
    suspend fun processSubDl(
        key: SubtitleQueueKey,
        currentScope: suspend () -> SubtitleQueueKey?,
        authorizedAndOnline: suspend () -> Boolean,
        credential: SubDlKey,
        provider: SubDlProvider,
        runtimeMs: Long?,
        frameRate: Double?,
        hasUsableLocalEnglish: Boolean,
        knownLocalDigests: List<String>,
        markCredentialsRejected: suspend () -> Unit,
    ): SubtitleQueueRunResult {
        val search = EnglishSubtitleSearch.forExactMatch(key.identity) ?: return SubtitleQueueRunResult.NOT_READY
        return worker.run(key, { authorizedAndOnline() && currentScope() == key }, { access ->
            val existing = GeneratedCaptionMediaStore.tracks(application, key)
            val demand = EnglishCaptionDemand.forEdition(hasUsableLocalEnglish, existing.map { it.contentDigest }, knownLocalDigests)
            acquireSubDlCaptions(
                search, runtimeMs, demand, access,
                lookup = { provider.search(search, credential, frameRate) },
                download = { provider.download(it, credential) },
                markCredentialsRejected = markCredentialsRejected,
            )
        }) { captions, stillEligible ->
            GeneratedCaptionMediaStore.save(application, key, captions, retainReady = true, mayPublish = stillEligible).isNotEmpty()
        }
    }

    suspend fun cancel(key: SubtitleQueueKey) = worker.cancel(key)
}

private fun deviceSubtitleQueue(context: Context): SubtitleQueueStateAccess {
    val app = context.applicationContext
    return object : SubtitleQueueStateAccess {
        override suspend fun <T> transact(
            nowMs: Long,
            change: (SubtitleDurableLedger) -> Pair<SubtitleDurableLedger, T>,
        ): T = AndroidSubtitleQueueStore.transact(app, nowMs, change)
    }
}
