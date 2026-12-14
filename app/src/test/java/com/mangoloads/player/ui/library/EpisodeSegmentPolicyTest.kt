package com.mangoloads.player.ui.library

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class EpisodeSegmentPolicyTest {
    private val scope = EpisodeSegmentScope("tt1234567", 2, 5, "a".repeat(64), 2_400_000L)
    private val intro = ProviderSegment(SegmentProvider.SKIP_DB, "tt1234567", 2, 5, 2_400_000L,
        ProviderSegmentMatch.EXACT, false, 0, 0.93, SegmentKind.INTRO, 43_000, 79_000)
    private val confirmed = ConfirmedSegmentInterval(scope, SegmentProvider.SKIP_DB, SegmentKind.INTRO, 43_000, 79_000)

    @Test fun onlyVerifiedExactEditionIntervalsExposeAnAction() {
        val accepted = checkNotNull(qualifyEpisodeSegment(scope, intro, confirmed))
        assertEquals(79_000L, accepted.targetFor(scope, 43_000L))
        assertNull(accepted.targetFor(scope, 42_999L))
        assertNull(accepted.targetFor(scope, 79_000L))
        assertNull(accepted.targetFor(scope.copy(editionRevision = "b".repeat(64)), 48_000L))
        assertNull(accepted.targetFor(scope.copy(durationMs = 2_400_001), 48_000L))
        assertNull(qualifyEpisodeSegment(scope, intro, null))
        assertNull(qualifyEpisodeSegment(scope, intro, confirmed.copy(endMs = 79_001)))
        assertNull(qualifyEpisodeSegment(scope, intro, confirmed.copy(scope = scope.copy(editionRevision = "b".repeat(64)))))
    }

    @Test fun exactRuntimeDoesNotRescueWrongTitleEpisodeOffsetOrWeakConfidence() {
        listOf(
            intro.copy(seriesImdbId = "tt7654321"),
            intro.copy(season = 1),
            intro.copy(episode = 4),
            intro.copy(durationMs = intro.durationMs + 1),
            intro.copy(match = ProviderSegmentMatch.SHIFTED),
            intro.copy(match = ProviderSegmentMatch.AGNOSTIC),
            intro.copy(match = ProviderSegmentMatch.OUT_OF_RANGE),
            intro.copy(adjusted = true),
            intro.copy(offsetMs = 1),
            intro.copy(confidence = Double.NaN),
            intro.copy(confidence = Double.POSITIVE_INFINITY),
            intro.copy(confidence = 1.01),
            intro.copy(confidence = .84),
            intro.copy(provider = SegmentProvider.INTRO_DB),
            intro.copy(startMs = Long.MIN_VALUE),
            intro.copy(endMs = Long.MAX_VALUE),
        ).forEach { assertNull(qualifyEpisodeSegment(scope, it, confirmed)) }
        assertNull(qualifyEpisodeSegment(scope.copy(editionRevision = "input/path"), intro, confirmed))
    }

    @Test fun creditsCannotPassAnUnknownOrKnownPostCreditsBoundaryOrSeekToEnd() {
        val end = intro.copy(kind = SegmentKind.CREDITS, startMs = 2_240_000, endMs = 2_320_000)
        val proof = confirmed.copy(kind = SegmentKind.CREDITS, startMs = end.startMs, endMs = end.endMs)
        assertNull(qualifyEpisodeSegment(scope, end, proof))
        assertNull(qualifyEpisodeSegment(scope, end, proof.copy(postCreditsBoundaryMs = 2_300_000)))
        assertNotNull(qualifyEpisodeSegment(scope, end, proof.copy(postCreditsBoundaryMs = 2_320_000)))
        assertNull(qualifyEpisodeSegment(scope, end.copy(endMs = scope.durationMs),
            proof.copy(endMs = scope.durationMs, postCreditsBoundaryMs = scope.durationMs)))
    }
}
