package com.mangoloads.player.ui.library

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ArtworkDirectoryCacheTest {
    @Test fun snapshotExpiresEvenWhenReadFrequently() {
        var now = 10L
        val cache = ArtworkDirectoryCache<List<String>>(2, 100L) { now }
        cache.storeComplete("episode-folder", listOf("poster"))
        now = 109L
        assertEquals(listOf("poster"), cache["episode-folder"])
        now = 110L
        assertNull(cache["episode-folder"])
        cache.storeComplete("episode-folder", emptyList())
        assertEquals(emptyList<String>(), cache["episode-folder"])
    }

    @Test fun evictsLeastRecentlyUsedDirectoryAndHandlesUnusualClockReset() {
        var now = 9L
        val cache = ArtworkDirectoryCache<Int>(2, 100L) { now }
        cache.storeComplete("a", 1)
        cache.storeComplete("b", 2)
        assertEquals(1, cache["a"])
        cache.storeComplete("c", 3)
        assertNull(cache["b"])
        assertEquals(3, cache["c"])
        now = 8L
        assertNull(cache["a"])
    }
}
