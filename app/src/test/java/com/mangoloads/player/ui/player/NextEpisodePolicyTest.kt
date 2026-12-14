package com.mangoloads.player.ui.player

import org.junit.Assert.*
import org.junit.Test

class NextEpisodePolicyTest {
    private val current = VerifiedEpisodeSlot("verified", 2, 3, "current", "cut-a")
    @Test fun onlyTheExactContiguousUnambiguousEpisodeCanFollow() {
        val next = current.copy(documentId = "next", number = 4, revision = "cut-b")
        assertEquals(next, nextVerifiedEpisode(current, listOf(next, next.copy(series = "remake"))))
        assertNull(nextVerifiedEpisode(current, listOf(next.copy(number = 5))))
        assertNull(nextVerifiedEpisode(current, listOf(next.copy(season = 3, number = 1))))
        assertNull(nextVerifiedEpisode(current, listOf(next, next.copy(documentId = "other", revision = "cut-c"))))
        assertNull(nextVerifiedEpisode(current, listOf(next.copy(revision = current.revision))))
    }
    @Test fun realTailIsRequiredAndSeekOrLostForegroundDisarmsTheEnd() {
        val policy = NaturalEpisodeEndGate()
        fun sample(p: Long, clock: Long, end: Boolean, playing: Boolean = !end, foreground: Boolean = true, jumped: Boolean = false) =
            policy.observe(p, 72_000L, clock, 1f, playing, end, foreground, jumped)
        assertFalse(sample(66_000L, 100L, false))
        assertTrue(sample(72_000L, 6_200L, true))
        assertFalse(sample(66_000L, 100L, false))
        assertTrue(sample(72_020L, 6_200L, true))
        assertFalse(sample(66_000L, 100L, false))
        assertFalse(sample(72_101L, 6_200L, true))
        assertFalse(sample(66_000L, 100L, false))
        assertFalse(sample(72_020L, 6_200L, true, jumped = true))
        assertFalse(sample(69_000L, 100L, false))
        assertFalse(sample(72_000L, 300L, true, jumped = true))
        assertFalse(sample(72_000L, 3_900L, true))
        assertFalse(sample(69_000L, 50L, false))
        assertFalse(sample(70_000L, 1_050L, false, foreground = false))
        assertFalse(sample(72_000L, 3_150L, true))
    }
}
