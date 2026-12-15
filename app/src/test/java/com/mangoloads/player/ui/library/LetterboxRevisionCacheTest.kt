package com.mangoloads.player.ui.library

import com.mangoloads.player.ui.player.LetterboxInsets
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

class LetterboxRevisionCacheTest {
    private val first = ResumeFrameEdition("owned-tree", "owned-edition", 500L, 1_000L)
    private val evidence = LetterboxInsets(96, 54, 0, 7, 0, 7)

    @Test fun positiveEvidenceMatchesOnlyTheReadRevisionAndRuntime() {
        val cache = LetterboxRevisionCache()
        cache.put(first, 14_000L, evidence)
        assertSame(evidence, cache.get(first, 14_000L))
        assertNull(cache.get(first, 13_999L))
        assertNull(cache.get(first.copy(tree = "other-tree"), 14_000L))
        assertNull(cache.get(first.copy(documentId = "other-edition"), 14_000L))
        val replaced = first.copy(sizeBytes = 503L, modifiedAtMs = 1_001L)
        assertNull(cache.get(replaced, 14_000L))
        cache.put(replaced, 14_000L, evidence)
        assertNull(cache.get(first, 14_000L))
        assertSame(evidence, cache.get(replaced, 14_000L))
    }

    @Test fun boundedEvidenceEvictsLeastRecentlyUsedWithoutTouchingMedia() {
        val cache = LetterboxRevisionCache(2)
        val second = first.copy(documentId = "owned-edition-2")
        val third = first.copy(documentId = "owned-edition-3")
        cache.put(first, 14_000L, evidence)
        cache.put(second, 14_000L, evidence)
        assertSame(evidence, cache.get(first, 14_000L))
        cache.put(third, 14_000L, evidence)
        assertNull(cache.get(second, 14_000L))
        assertSame(evidence, cache.get(first, 14_000L))
        assertSame(evidence, cache.get(third, 14_000L))
    }
}
