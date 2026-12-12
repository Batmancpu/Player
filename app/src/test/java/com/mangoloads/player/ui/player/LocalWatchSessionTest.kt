package com.mangoloads.player.ui.player

import org.junit.Assert.assertEquals
import org.junit.Test

class LocalWatchSessionTest {
    @Test fun rotationDoesNotIncludeTimeWithNoRenderer() {
        val session = LocalWatchSession(21)
        val original = Any()
        val replacement = Any()
        session.observe(WatchRendererSignal.Attached(original, true), 100)
        session.observe(WatchRendererSignal.Detached(original), 500)
        session.observe(WatchRendererSignal.Attached(replacement, false), 5_000)
        session.observe(WatchRendererSignal.Playing(replacement, true), 5_200)
        assertEquals(600L, session.finish(5_400))
    }

    @Test fun oldCallbacksAndDisposalDoNotPauseOrRestartReplacement() {
        val session = LocalWatchSession(21)
        val original = Any()
        val replacement = Any()
        session.observe(WatchRendererSignal.Attached(original, true), 100)
        session.observe(WatchRendererSignal.Attached(replacement, true), 500)
        session.observe(WatchRendererSignal.Detached(original), 600)
        session.observe(WatchRendererSignal.Playing(original, false), 700)
        assertEquals(900L, session.finish(1_000))
        session.observe(WatchRendererSignal.Playing(replacement, true), 2_000)
        assertEquals(900L, session.playedAt(3_000))
    }

    @Test fun pauseAndSuppressionStopAccumulatingUntilActualPlaybackReturns() {
        val session = LocalWatchSession(12)
        val renderer = Any()
        session.observe(WatchRendererSignal.Attached(renderer, false), 0)
        session.observe(WatchRendererSignal.Playing(renderer, true), 10)
        session.observe(WatchRendererSignal.Playing(renderer, false), 30)
        assertEquals(20L, session.playedAt(800))
        session.observe(WatchRendererSignal.Playing(renderer, true), 1_200)
        assertEquals(40L, session.finish(1_220))
    }

    @Test fun onlyTheCurrentRendererCanContributeObservedCompletion() {
        val session = LocalWatchSession(21)
        val original = Any()
        val current = Any()
        session.observe(WatchRendererSignal.Attached(original, true), 0)
        session.observe(WatchRendererSignal.Position(original, 0, 10_000, true, 1f, 0, false), 0)
        session.observe(WatchRendererSignal.Position(original, 5_000, 10_000, true, 1f, 0, false), 5_000)
        session.observe(WatchRendererSignal.Attached(current, true), 6_000)
        session.observe(WatchRendererSignal.Position(original, 10_000, 10_000, false, 1f, 0, true), 10_000)
        assertEquals(false, session.completionObserved)
        session.observe(WatchRendererSignal.Position(current, 5_000, 10_000, true, 1f, 0, false), 11_000)
        session.observe(WatchRendererSignal.Position(current, 10_000, 10_000, false, 1f, 0, true), 16_000)
        assertEquals(true, session.completionObserved)
    }

}
