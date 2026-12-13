package com.mangoloads.player.ui.player

import java.io.IOException
import java.io.InputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

internal enum class SubtitleTransferGate { READY, DEFERRED, AUTHORIZATION_REQUIRED, SUSPENDED }

internal sealed interface SubtitleTransfer {
    /** An adapter supplies a complete bounded response after closing the approved connection. Caller closes it. */
    class Document(val name: String, val stream: InputStream) : SubtitleTransfer
    data object Missing : SubtitleTransfer
    data object TransientFailure : SubtitleTransfer
    data class Limited(val retryAfter: String?) : SubtitleTransfer
    data object CredentialsRejected : SubtitleTransfer
}

internal sealed interface SubtitleAcquisitionResult {
    data class Ready(val tracks: List<ValidatedSubtitleDownload>) : SubtitleAcquisitionResult
    data object NoCompatibleResults : SubtitleAcquisitionResult
    data object Deferred : SubtitleAcquisitionResult
    data object AuthorizationNeeded : SubtitleAcquisitionResult
    data object StaleScope : SubtitleAcquisitionResult
}

/** Collection only. One owning process-wide executor must reserve claims and persist provider backoff. */
internal object SubtitleAcquisition {
    private const val MAX_ATTEMPTS = 6

    suspend fun collect(
        search: EnglishSubtitleSearch,
        runtimeMs: Long?,
        candidates: List<SubtitleCandidate>,
        completeSearch: Boolean,
        stillCurrent: suspend () -> Boolean,
        gate: suspend (SubtitleSource) -> SubtitleTransferGate,
        fetch: suspend (SubtitleCandidate) -> SubtitleTransfer,
        recordRateOrAccess: suspend (SubtitleSource, SubtitleTransfer) -> Unit,
    ): SubtitleAcquisitionResult = withContext(Dispatchers.IO) {
        val ranked = SubtitleCandidateRanking.rank(search, runtimeMs, candidates)
        val accepted = LinkedHashMap<String, ValidatedSubtitleDownload>()
        val blocked = HashSet<SubtitleSource>()
        var attempts = 0
        var deferred = !completeSearch
        var needsAuthorization = false

        for (candidate in ranked) {
            currentCoroutineContext().ensureActive()
            if (!stillCurrent()) return@withContext SubtitleAcquisitionResult.StaleScope
            if (candidate.source in blocked) continue
            if (attempts == MAX_ATTEMPTS) {
                deferred = true
                break
            }
            when (gate(candidate.source)) {
                SubtitleTransferGate.AUTHORIZATION_REQUIRED -> {
                    needsAuthorization = true
                    blocked += candidate.source
                    continue
                }
                SubtitleTransferGate.DEFERRED, SubtitleTransferGate.SUSPENDED -> {
                    deferred = true
                    blocked += candidate.source
                    continue
                }
                SubtitleTransferGate.READY -> Unit
            }
            if (!stillCurrent()) return@withContext SubtitleAcquisitionResult.StaleScope
            attempts++
            val outcome = try { fetch(candidate) } catch (_: IOException) { SubtitleTransfer.TransientFailure }
            when (outcome) {
                is SubtitleTransfer.Document -> {
                    val validated = try {
                        outcome.stream.use { SubtitleDownloadValidation.readTransfer(outcome.name, it) }.orEmpty()
                    } catch (_: IOException) {
                        deferred = true
                        blocked += candidate.source
                        continue
                    }
                    for (caption in validated) {
                        accepted.putIfAbsent(caption.digest, caption)
                        if (accepted.size == 2) break
                    }
                }
                SubtitleTransfer.Missing -> Unit
                SubtitleTransfer.TransientFailure -> {
                    deferred = true
                    blocked += candidate.source
                }
                is SubtitleTransfer.Limited -> {
                    recordRateOrAccess(candidate.source, outcome)
                    deferred = true
                    blocked += candidate.source
                }
                SubtitleTransfer.CredentialsRejected -> {
                    recordRateOrAccess(candidate.source, outcome)
                    needsAuthorization = true
                    blocked += candidate.source
                }
            }
            if (accepted.size == 2) break
        }
        if (!stillCurrent()) return@withContext SubtitleAcquisitionResult.StaleScope
        // Bad results that exceeded the bounded response envelope are not a successful negative search.
        if (candidates.size > 250) deferred = true
        when {
            accepted.isNotEmpty() -> SubtitleAcquisitionResult.Ready(accepted.values.toList())
            needsAuthorization -> SubtitleAcquisitionResult.AuthorizationNeeded
            deferred -> SubtitleAcquisitionResult.Deferred
            else -> SubtitleAcquisitionResult.NoCompatibleResults
        }
    }
}
