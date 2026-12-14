package com.mangoloads.player.ui.library

/** Local evidence only. Never serialize this record into a provider request. */
internal data class EpisodeSegmentScope(
    val verifiedSeriesImdbId: String,
    val season: Int,
    val episode: Int,
    val editionRevision: String,
    val durationMs: Long,
) {
    val isValid: Boolean get() = SegmentSeriesId.matches(verifiedSeriesImdbId) &&
        season in 1..999 && episode in 1..9999 && SegmentEditionRevision.matches(editionRevision) &&
        durationMs in 60_000L..(8L * 60 * 60 * 1000)
}

internal enum class SegmentKind { INTRO, CREDITS }
internal enum class SegmentProvider { SKIP_DB, INTRO_DB }
internal enum class ProviderSegmentMatch { EXACT, SHIFTED, AGNOSTIC, OUT_OF_RANGE }

// Provider data is deliberately unable to carry a local edition token.
internal data class ProviderSegment(
    val provider: SegmentProvider,
    val seriesImdbId: String,
    val season: Int,
    val episode: Int,
    val durationMs: Long,
    val match: ProviderSegmentMatch,
    val adjusted: Boolean,
    val offsetMs: Long,
    val confidence: Double,
    val kind: SegmentKind,
    val startMs: Long,
    val endMs: Long,
)

/**
 * A provider's same-duration claim is not proof of the local cut. This evidence
 * must be produced separately by a trusted edition verifier, never by parsing
 * a response or by copying a current local token onto it.
 */
internal data class ConfirmedSegmentInterval(
    val scope: EpisodeSegmentScope,
    val provider: SegmentProvider,
    val kind: SegmentKind,
    val startMs: Long,
    val endMs: Long,
    val postCreditsBoundaryMs: Long? = null,
)

internal data class QualifiedEpisodeSegment(
    val scope: EpisodeSegmentScope,
    val kind: SegmentKind,
    val startMs: Long,
    val endMs: Long,
    val provider: SegmentProvider,
) {
    // Old sessions, revised local documents and changed runtime cannot reuse this action.
    fun targetFor(current: EpisodeSegmentScope, positionMs: Long): Long? =
        endMs.takeIf { current == scope && positionMs >= startMs && positionMs < endMs }
}

private val SegmentSeriesId = Regex("tt[0-9]{7,12}")
private val SegmentEditionRevision = Regex("[a-f0-9]{64}")

/** Qualify a user-tapped action, never a scheduled seek or autoplay trigger. */
internal fun qualifyEpisodeSegment(
    local: EpisodeSegmentScope,
    remote: ProviderSegment,
    verifiedInterval: ConfirmedSegmentInterval?,
): QualifiedEpisodeSegment? {
    if (!local.isValid || remote.provider != SegmentProvider.SKIP_DB ||
        remote.seriesImdbId != local.verifiedSeriesImdbId || remote.season != local.season ||
        remote.episode != local.episode || remote.durationMs != local.durationMs ||
        remote.match != ProviderSegmentMatch.EXACT || remote.adjusted || remote.offsetMs != 0L ||
        !remote.confidence.isFinite() || remote.confidence !in 0.85..1.0
    ) return null

    // No clamp or shifting to salvage data for another duration, release or segment.
    if (remote.startMs < 0 || remote.endMs > local.durationMs ||
        remote.endMs <= remote.startMs || remote.endMs - remote.startMs < 2_000L
    ) return null

    val proof = verifiedInterval?.takeIf {
        it.scope == local && it.provider == remote.provider && it.kind == remote.kind &&
            it.startMs == remote.startMs && it.endMs == remote.endMs
    } ?: return null

    when (remote.kind) {
        SegmentKind.INTRO -> if (remote.endMs > minOf(local.durationMs / 3, 20L * 60_000) ||
            remote.endMs - remote.startMs > 5L * 60_000
        ) return null
        SegmentKind.CREDITS -> {
            if (remote.startMs < local.durationMs * 7 / 10 ||
                remote.endMs - remote.startMs > 15L * 60_000
            ) return null
            // Null means no protection evidence, not “no post-credits”.
            val boundary = proof.postCreditsBoundaryMs ?: return null
            if (boundary > local.durationMs || boundary < remote.endMs ||
                remote.endMs == local.durationMs
            ) return null
        }
    }
    return QualifiedEpisodeSegment(local, remote.kind, remote.startMs, remote.endMs, remote.provider)
}
