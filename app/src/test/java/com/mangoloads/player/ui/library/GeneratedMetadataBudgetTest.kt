package com.mangoloads.player.ui.library

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GeneratedMetadataBudgetTest {
    @Test fun oldestGeneratedRowsAreEvictedByByteAndRecordLimits() {
        val budget = GeneratedMetadataBudget(maxBytes = 10L, maxRecords = 2, maxRecordBytes = 8L)
        assertEquals(emptyList<String>(), budget.admit("first", 4L, 1L))
        assertEquals(emptyList<String>(), budget.admit("second", 4L, 2L))
        assertEquals(listOf("first"), budget.admit("new", 5L, 3L))
        assertEquals(GeneratedCacheUsage(2, 9L), budget.usage())
        assertEquals(listOf("second"), budget.admit("tiny", 1L, 4L))
        assertEquals(GeneratedCacheUsage(2, 6L), budget.usage())
    }

    @Test fun oversizedReplacementKeepsOldEntryAndLegacyRowsTrimDeterministically() {
        val budget = GeneratedMetadataBudget(maxBytes = 10L, maxRecords = 2, maxRecordBytes = 7L)
        budget.restore("b", 5L, 0L)
        budget.restore("a", 5L, 0L)
        budget.restore("new", 3L, 1L)
        budget.restore("oversized", 9L, 2L)
        assertEquals(listOf("oversized", "a"), budget.trim())
        assertNull(budget.admit("b", 8L, 3L))
        assertEquals(GeneratedCacheUsage(2, 8L), budget.usage())
        assertEquals(emptyList<String>(), budget.admit("b", 6L, 3L))
        budget.remove("new")
        assertEquals(GeneratedCacheUsage(1, 6L), budget.usage())
    }
}
