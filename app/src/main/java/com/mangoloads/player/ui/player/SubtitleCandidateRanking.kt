package com.mangoloads.player.ui.player

import com.mangoloads.player.ui.library.WatchPublicIdentity
import java.util.Locale
import kotlin.math.abs

internal enum class SubtitleSource { OPEN_SUBTITLES, SUB_DL }

/** Minimal search data. The bound local edition and its release hints never go to the provider. */
internal class EnglishSubtitleSearch private constructor(val identity: WatchPublicIdentity) {
    val language: String get() = "en"

    companion object {
        fun forExactMatch(identity: WatchPublicIdentity): EnglishSubtitleSearch? =
            if (identity.isSeries && (identity.season == null || identity.episode == null)) null
            else EnglishSubtitleSearch(identity)
    }
}

/** Compared locally from recognized release metadata; unknown evidence cannot claim exactness. */
internal enum class SubtitleReleaseAgreement { CONFLICT, UNKNOWN, EXACT }

internal data class SubtitleCandidate(
    val source: SubtitleSource,
    val assetId: String,
    val identity: WatchPublicIdentity,
    val language: String,
    val release: SubtitleReleaseAgreement,
    val reportedMediaRuntimeMs: Long?,
    val trustedRatingPercent: Int?,
    val downloads: Int?,
)

internal object SubtitleCandidateRanking {
    private val opaqueId = Regex("[A-Za-z0-9_-]{1,120}")
    private val english = Regex("(?:en|eng)(?:[-_][a-z]{2})?")
    private const val RESPONSE_LIMIT = 250
    private const val CANDIDATE_LIMIT = 12
    private const val MAX_RUNTIME_MS = 86_400_000L

    /** Sorting a small, typed response is local-only. Final content de-duplication happens later. */
    fun rank(
        search: EnglishSubtitleSearch,
        localRuntimeMs: Long?,
        candidates: List<SubtitleCandidate>,
    ): List<SubtitleCandidate> {
        if (candidates.size > RESPONSE_LIMIT) return emptyList()
        val runtime = localRuntimeMs?.takeIf { it in 1..MAX_RUNTIME_MS }
        data class Ranked(val item: SubtitleCandidate, val nearRuntime: Boolean, val deltaMs: Long)
        return candidates.mapNotNull { candidate ->
            if (candidate.identity != search.identity ||
                candidate.language.length !in 2..6 || !english.matches(candidate.language.lowercase(Locale.ROOT)) ||
                !opaqueId.matches(candidate.assetId) ||
                candidate.release == SubtitleReleaseAgreement.CONFLICT ||
                (candidate.reportedMediaRuntimeMs != null && candidate.reportedMediaRuntimeMs !in 1..MAX_RUNTIME_MS)
            ) return@mapNotNull null
            val delta = if (runtime != null && candidate.reportedMediaRuntimeMs != null) {
                abs(runtime - candidate.reportedMediaRuntimeMs)
            } else Long.MAX_VALUE
            if (runtime != null && delta != Long.MAX_VALUE && delta > maxOf(15_000L, runtime * 3 / 100)) {
                return@mapNotNull null
            }
            val near = runtime != null && delta <= maxOf(3_000L, runtime / 200)
            Ranked(candidate, near, delta)
        }.sortedWith(compareByDescending<Ranked> { it.item.release == SubtitleReleaseAgreement.EXACT }
            .thenByDescending { it.nearRuntime }
            // Small or unknown differences are not more informative than trusted quality when not near.
            .thenBy { if (it.nearRuntime) it.deltaMs else Long.MAX_VALUE }
            .thenByDescending { it.item.trustedRatingPercent?.takeIf { score -> score in 0..100 } ?: -1 }
            .thenByDescending { it.item.downloads?.coerceIn(0, 10_000_000) ?: 0 }
            .thenBy { it.item.source.ordinal }
            .thenBy { it.item.assetId })
            .distinctBy { it.item.source to it.item.assetId }
            .take(CANDIDATE_LIMIT)
            .map { it.item }
    }
}
