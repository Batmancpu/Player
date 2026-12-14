package com.mangoloads.player.ui.player

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaybackChaptersTest {
    @Test fun honorsSourceBoundsAndWindowOffset() {
        val rows = listOf(
            EmbeddedChapterMark(2_000L, null, "Old period", false),
            EmbeddedChapterMark(7_000L, null, " Hidden ", true),
            EmbeddedChapterMark(8_000L, 7_500L, "Reversed", false),
            EmbeddedChapterMark(12_300L, 15_000L, "Actual", false),
            EmbeddedChapterMark(17_500L, null, "At end", false))
        assertEquals(listOf(PlaybackChapter(4_800L, "Actual")),
            playbackChapters(listOf(rows), 7_500L, 10_000L))
    }

    @Test fun agreesAcrossTracksAndDoesNotInventPositions() {
        val a = EmbeddedChapterMark(1_000L, null, "A\u202eB\n", false)
        val b = a.copy(periodStartMs = 9_000L, title = null)
        assertEquals(listOf(PlaybackChapter(1_000L, "AB"), PlaybackChapter(9_000L, null)),
            playbackChapters(listOf(listOf(a, a, b), listOf(b, a)), 0L, 10_000L))
        assertTrue(playbackChapters(listOf(listOf(a, b), listOf(a)), 0L, 10_000L).isEmpty())
        assertTrue(playbackChapters(listOf(List(257) { a }), 0L, 10_000L).isEmpty())
        assertTrue(playbackChapters(emptyList(), 0L, 10_000L).isEmpty())
    }
}
