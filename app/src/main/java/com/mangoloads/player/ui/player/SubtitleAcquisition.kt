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
    data object AlreadySatisfied : SubtitleAcquisitionResult
    data object NoCompatibleResults : SubtitleAcquisitionResult
    data object Deferred : SubtitleAcquisitionResult
    data object AuthorizationNeeded : SubtitleAcquisitionResult
    data object StaleScope : SubtitleAcquisitionResult
}

/** Runtime callers supply only revalidated English choices belonging to this exact edition. */
internal class EnglishCaptionDemand private constructor(
    val newSlots: Int,
    val knownDigests: Set<String>,
) {
    companion object {
        private val validDigest = Regex("[0-9a-f]{64}")
        val Empty = forEdition(hasUsableLocalEnglish = false, compatibleCached = emptyList())

        fun forEdition(
            hasUsableLocalEnglish: Boolean,
            compatibleCached: List<String>,
            knownLocalDigests: List<String> = emptyList(),
        ): EnglishCaptionDemand {
            require(compatibleCached.size <= 2 && knownLocalDigests.size <= 8)
            require((compatibleCached + knownLocalDigests).all(validDigest::matches))
            val local = knownLocalDigests.toSet()
            val cached = compatibleCached.toSet()
            val target = if (hasUsableLocalEnglish) 1 else 2
            val existingAlternatives = if (hasUsableLocalEnglish) cached - local else cached
            return EnglishCaptionDemand((target - existingAlternatives.size).coerceAtLeast(0), cached + local)
        }
    }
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
        demand: EnglishCaptionDemand = EnglishCaptionDemand.Empty,
        recordRateOrAccess: suspend (SubtitleSource, SubtitleTransfer) -> Unit,
    ): SubtitleAcquisitionResult = withContext(Dispatchers.IO) {
        if (demand.newSlots == 0) return@withContext if (stillCurrent()) SubtitleAcquisitionResult.AlreadySatisfied
            else SubtitleAcquisitionResult.StaleScope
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
                        if (caption.digest in demand.knownDigests) continue
                        accepted.putIfAbsent(caption.digest, caption)
                        if (accepted.size == demand.newSlots) break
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
            if (accepted.size == demand.newSlots) break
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
