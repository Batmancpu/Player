package com.mangoloads.player.ui.library

import org.junit.Assert.*
import org.junit.Test

class LibraryWatchStateTest {
    private val tree = "owned-watch-scope"
    private fun video(id: String, name: String, revision: Long = 100L) =
        DiscoveredLocalMedia(id, "$name.mp4", LocalMediaKind.VIDEO, "owned-parent", 200L, revision)

    @Test fun newEpisodeAndReplacementReturnSeriesToTheUnwatchedSide() {
        val first = video("one", "Moon S01E01")
        val second = video("two", "Moon S01E02")
        val completed = setOf(checkNotNull(indexedWatchEdition(tree, first)))
        val marks = LocalWatchMarks()
        fun result(vararg files: DiscoveredLocalMedia) =
            titleWatchProgress(tree, LocalCatalogue.build(files.asList()).single(), completed, marks)
        assertTrue(result(first).allWatched)
        assertFalse(result(first, second).allWatched)
        assertEquals(1, result(first, second).watchedFiles)
        assertFalse(result(first.copy(modifiedAtEpochMs = 101L)).allWatched)
        assertFalse(result(first, second.copy(modifiedAtEpochMs = null)).canMarkWholeTitle)
    }

    @Test fun anExplicitUnwatchedMarkOverridesObservedCompletionWithoutTouchingIt() {
        val item = video("first", "Owned Movie")
        val title = LocalCatalogue.build(listOf(item)).single()
        val observed = setOf(checkNotNull(indexedWatchEdition(tree, item)))
        val explicit = LocalWatchMarks().withExplicitMark(observed, LocalWatchMark.UNWATCHED)
        assertFalse(titleWatchProgress(tree, title, observed, explicit).allWatched)
        assertEquals(1, observed.size)
        assertTrue(titleWatchProgress(tree, title, emptySet(), explicit.withExplicitMark(observed, LocalWatchMark.WATCHED)).allWatched)
    }

    @Test fun watchedPartitionKeepsOriginalOrderOnBothSides() {
        val titles = LocalCatalogue.build(listOf(video("a", "Alpha"), video("b", "Bravo"), video("c", "Cedar"), video("d", "Delta")))
        val watched = setOf(titles[0].key, titles[2].key)
        assertEquals(listOf("Bravo", "Delta", "Alpha", "Cedar"), watchedTitlesLast(titles, watched).map { it.title })
    }
}
