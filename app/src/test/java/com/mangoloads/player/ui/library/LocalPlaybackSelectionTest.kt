package com.mangoloads.player.ui.library

import kotlinx.coroutines.CancellationException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.concurrent.atomic.AtomicInteger

class LocalPlaybackSelectionTest {
    @Test
    fun resolvesOnlyTheRequestedVideoWithSameParentCaptionsAndEpisodeNeighbours() {
        val previous = video("episode-1", "Sample.Show.S01E01.mkv")
        val selected = video("episode-2", "Sample.Show.S01E02.mkv")
        val next = video("episode-3", "Sample.Show.S01E03.mkv")
        val caption = DiscoveredLocalMedia("caption", "Sample.Show.S01E02.en.srt", LocalMediaKind.SUBTITLE, "parent")
        val outsideCaption = DiscoveredLocalMedia("outside", "Sample.Show.S01E02.srt", LocalMediaKind.SUBTITLE, "other-parent")
        val library = listOf(previous, selected, caption, outsideCaption, next)

        val result = resolveLocalPlaybackSelection("episode-2", library, checkActive = {})

        assertNotNull(result)
        assertEquals("episode-2", result?.media?.documentId)
        assertEquals(listOf("caption"), result?.subtitles?.map { it.documentId })
        assertEquals(EpisodeNeighbours("episode-1", "episode-3"), result?.neighbours)
    }

    @Test
    fun rejectsSubtitleAndStaleDocumentRequests() {
        val movie = video("movie", "Sample.Movie.2024.mp4")
        val subtitle = DiscoveredLocalMedia("caption", "Sample.Movie.srt", LocalMediaKind.SUBTITLE, "parent")

        assertNull(resolveLocalPlaybackSelection("caption", listOf(movie, subtitle), checkActive = {}))
        assertNull(resolveLocalPlaybackSelection("missing", listOf(movie, subtitle), checkActive = {}))
    }

    @Test
    fun largeSelectionWorkChecksCancellationWhileWalkingTheIndex() {
        val library = buildList {
            add(video("target", "Sample.Show.S01E01.mkv"))
            repeat(1_024) { index ->
                add(DiscoveredLocalMedia("other-$index", "unrelated-$index.txt", LocalMediaKind.SUBTITLE, "parent"))
            }
        }
        val checkpoints = AtomicInteger()

        try {
            resolveLocalPlaybackSelection("not-present", library) {
                if (checkpoints.incrementAndGet() == 2) throw CancellationException("selection cancelled")
            }
            throw AssertionError("Expected cancellation during the bounded index walk")
        } catch (_: CancellationException) {
            assertEquals(2, checkpoints.get())
        }
    }

    private fun video(id: String, name: String) = DiscoveredLocalMedia(id, name, LocalMediaKind.VIDEO, "parent")
}
