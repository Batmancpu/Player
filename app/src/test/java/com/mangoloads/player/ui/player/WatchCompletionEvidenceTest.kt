package com.mangoloads.player.ui.player

import org.junit.Assert.*
import org.junit.Test

class WatchCompletionEvidenceTest {
    private fun WatchCompletionEvidence.sample(
        time: Long, position: Long, playing: Boolean = true,
        speed: Float = 1f, continuity: Long = 1L, ended: Boolean = false,
    ) = observe(WatchCompletionEvidence.Sample(time, position, playing, speed, continuity, ended))

    @Test fun onlyNaturalEndWithNinetyPercentUniqueCoverageCompletes() {
        val watch = WatchCompletionEvidence(100_000)
        for (t in 0L..90_000L step 5_000) watch.sample(t, 5_000 + t)
        assertEquals(90_000L, watch.coveredMs)
        assertFalse(watch.completed)
        watch.sample(95_000, 100_000, playing = false, ended = true)
        assertEquals(95_000L, watch.coveredMs)
        assertTrue(watch.completed)
        watch.sample(95_001, 100_000, playing = false, ended = true)
        assertTrue(watch.completed)
    }

    @Test fun aSeekToTheEndCannotCompleteEvenAfterNinetyPercentPlayback() {
        val watch = WatchCompletionEvidence(100_000)
        for (t in 0L..90_000L step 5_000) watch.sample(t, t)
        watch.sample(90_200, 100_000, playing = false, continuity = 2, ended = true)
        assertEquals(90_000L, watch.coveredMs)
        assertFalse(watch.completed)
    }

    @Test fun replaysDoNotDoubleCountAndEndAloneIsInsufficient() {
        val watch = WatchCompletionEvidence(20_000)
        watch.sample(0, 0)
        watch.sample(5_000, 5_000)
        watch.sample(5_001, 0, continuity = 2)
        watch.sample(10_001, 5_000, continuity = 2)
        assertEquals(5_000L, watch.coveredMs)
        watch.sample(10_002, 17_000, continuity = 3)
        watch.sample(13_002, 20_000, playing = false, continuity = 3, ended = true)
        assertEquals(8_000L, watch.coveredMs)
        assertFalse(watch.completed)
    }

    @Test fun twoTimesSpeedCountsCoveredMediaButNeverPausedOrUnexplainedJumps() {
        val watch = WatchCompletionEvidence(20_000)
        watch.sample(0, 0, speed = 2f)
        watch.sample(5_000, 10_000, playing = false, speed = 2f)
        watch.sample(9_000, 10_000, speed = 2f)
        assertEquals(10_000L, watch.coveredMs)
        watch.sample(9_050, 19_000, speed = 2f)
        assertEquals(10_000L, watch.coveredMs)
        watch.sample(9_550, 20_000, playing = false, speed = 2f, ended = true)
        assertEquals(11_000L, watch.coveredMs)
        assertFalse(watch.completed)
    }

    @Test fun sparseOrStaleSamplesNeverFabricateCoverage() {
        val watch = WatchCompletionEvidence(30_000)
        watch.sample(100, 0)
        watch.sample(15_100, 15_000)
        watch.sample(200, 100)
        watch.sample(16_100, 16_000)
        assertEquals(1_000L, watch.coveredMs)
    }

    @Test fun boundedFragmentationNeverFillsTheUnwatchedGaps() {
        val watch = WatchCompletionEvidence(50_000)
        for (i in 0L..127L) {
            watch.sample(i * 150, i * 300, continuity = i)
            watch.sample(i * 150 + 50, i * 300 + 50, continuity = i)
        }
        assertEquals(6_400L, watch.coveredMs)
        watch.sample(20_000, 49_900, continuity = 130)
        watch.sample(20_100, 50_000, playing = false, continuity = 130, ended = true)
        assertEquals(6_400L, watch.coveredMs)
        assertFalse(watch.completed)
    }


    @Test fun tinyObservedTerminalOverrunIsClampedWithoutForgivingOtherJumps() {
        fun ending(end: Long, natural: Boolean, epoch: Long): WatchCompletionEvidence {
            val watch = WatchCompletionEvidence(4_000)
            watch.sample(0, 0)
            watch.sample(3_932, 3_932)
            watch.sample(4_000, end, playing = false, continuity = epoch, ended = natural)
            return watch
        }
        val real = ending(4_001, natural = true, epoch = 1)
        assertTrue(real.completed)
        assertEquals(4_000L, real.coveredMs)
        assertFalse(ending(4_001, natural = false, epoch = 1).completed)
        assertFalse(ending(4_001, natural = true, epoch = 2).completed)
        assertFalse(ending(4_500, natural = true, epoch = 1).completed)
    }

}
