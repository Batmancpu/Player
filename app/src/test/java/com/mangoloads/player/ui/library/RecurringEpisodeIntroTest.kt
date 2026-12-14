package com.mangoloads.player.ui.library

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RecurringEpisodeIntroTest {
    private val scene = List(32) { Random(2001 + it).nextLong() }

    private fun fixture(episode: Int, introAt: Int, repeatAt: Int? = null): EpisodeOpeningPrint {
        val key = LocalEpisodeFingerprintKey("a".repeat(64), 2, episode, "b".repeat(64), 2_400_000)
        val noise = Random(17 + episode)
        val values = MutableList<Long?>(180) { noise.nextLong() }
        fun put(at: Int) {
            for ((i, value) in scene.withIndex()) values[at + i] = value xor (1L shl (episode % 63))
        }
        put(introAt)
        if (repeatAt != null) put(repeatAt)
        return EpisodeOpeningPrint(key, values)
    }

    @Test fun findsStableOpeningAcrossDifferentOffsetsAndBindsTheTimeline() {
        val episode = fixture(4, 40)
        val segment = checkNotNull(detectRecurringEpisodeIntro(episode, listOf(fixture(1, 18), fixture(2, 62))))
        assertEquals(20_000L, segment.startMs)
        assertEquals(36_000L, segment.endMs)
        assertEquals(36_000L, segment.targetFor(episode.key, 22_000L))
        assertNull(segment.targetFor(episode.key.copy(editionRevision = "c".repeat(64)), 22_000L))
        assertNull(segment.targetFor(episode.key, 36_000L))
    }

    @Test fun doesNotTreatDuplicateEpisodesUnrelatedSeasonOrSilenceAsEvidence() {
        val episode = fixture(4, 40)
        val first = fixture(1, 18)
        val second = fixture(2, 62)
        assertNull(detectRecurringEpisodeIntro(episode, listOf(first, first)))
        assertNull(detectRecurringEpisodeIntro(episode, listOf(first, second.copy(key = second.key.copy(season = 3)))))
        assertNull(detectRecurringEpisodeIntro(episode, listOf(first, second.copy(audioMarks = List(180) { null }))))
        assertNull(detectRecurringEpisodeIntro(episode, listOf(first, second.copy(audioMarks = List(180) { 0L }))))
    }

    @Test fun aMeasuredCodecTransitionNeedsImmediateContrastAndIsNeverSkipped() {
        val target = fixture(4, 40)
        fun peer(episode: Int, at: Int, nextMask: Long?): EpisodeOpeningPrint {
            val original = fixture(episode, at)
            val marks = original.audioMarks.toMutableList()
            val end = at + scene.size
            marks[end] = checkNotNull(target.audioMarks[72]) xor 0xfffL // Measured 12-bit transition.
            marks[end + 1] = nextMask?.let { checkNotNull(target.audioMarks[73]) xor it }
            return original.copy(audioMarks = marks)
        }

        val first = peer(1, 18, 0xffffL)
        val second = peer(2, 62, 0xffffL)
        val segment = checkNotNull(detectRecurringEpisodeIntro(target, listOf(first, second)))
        assertEquals(36_000L, segment.endMs)
        assertNull(segment.targetFor(target.key, 36_000L)) // Never seek from the transition itself.
        assertNull(detectRecurringEpisodeIntro(target, listOf(first, peer(2, 62, 0xfffL))))
        assertNull(detectRecurringEpisodeIntro(target, listOf(first, peer(2, 62, null))))
        assertNull(detectRecurringEpisodeIntro(target, listOf(first, peer(2, 62, 0L))))
    }

    @Test fun commonAudioWithoutTwoObservedBoundariesOrWithARepeatedAlternativeIsRejected() {
        assertNull(detectRecurringEpisodeIntro(fixture(4, 0), listOf(fixture(1, 18), fixture(2, 62))))
        assertNull(detectRecurringEpisodeIntro(fixture(4, 40, 102), listOf(fixture(1, 18), fixture(2, 62))))
        val first = fixture(1, 18)
        val second = fixture(2, 62)
        val adjacentSilence = fixture(4, 40).let { it.copy(audioMarks = it.audioMarks.toMutableList().apply { this[72] = null }) }
        assertNull(detectRecurringEpisodeIntro(adjacentSilence, listOf(first, second)))
    }
}
