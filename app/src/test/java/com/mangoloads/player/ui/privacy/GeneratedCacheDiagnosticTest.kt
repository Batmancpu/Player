package com.mangoloads.player.ui.privacy

import com.mangoloads.player.ui.library.GeneratedCacheUsage
import org.junit.Assert.*
import org.junit.Test

class GeneratedCacheDiagnosticTest {
    @Test fun reportsOnlyNumericObservedPayloadsAndDistinguishesUnknownFromEmpty() {
        val cache = GeneratedCacheDiagnostic(GeneratedCacheUsage(0, 0), null, GeneratedCacheUsage(4, 1_923))
        val text = buildString { cache.appendTo(this) }
        assertTrue(text.contains("Local artwork: 0 files; 0 bytes"))
        assertTrue(text.contains("Resume frames: unknown"))
        assertTrue(text.contains("Title metadata: 4 records; 1923 bytes"))
        assertFalse(text.contains("content://"))
    }

    @Test fun anInvalidCounterDoesNotPretendThatTheCacheIsEmpty() {
        val cache = GeneratedCacheDiagnostic(GeneratedCacheUsage(-1, 50), GeneratedCacheUsage(1, -50), null)
        val text = buildString { cache.appendTo(this) }
        assertTrue(text.contains("Local artwork: unknown"))
        assertTrue(text.contains("Resume frames: unknown"))
    }
}
