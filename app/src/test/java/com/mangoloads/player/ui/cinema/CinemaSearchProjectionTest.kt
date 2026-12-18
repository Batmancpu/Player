package com.mangoloads.player.ui.cinema

import com.mangoloads.player.ui.library.LocalTitle
import org.junit.Assert.*
import org.junit.Test

class CinemaSearchProjectionTest {
    private fun title(key: String) = LocalTitle(key, key, null, false, emptyList())

    @Test fun retainsAcceptedRowsAndDropsRemovedItemsWhileNewQueryRuns() {
        val a = title("a")
        val b = title("b")
        val source = listOf(a, b)
        val accepted = CinemaSearchProjection("h", source, source)
        assertTrue(accepted.isCurrent(" h ", source))
        assertFalse(accepted.isCurrent("horror", source))
        assertEquals(source, retainedSearchRows(accepted, source))
        val updated = listOf(b)
        assertFalse(accepted.isCurrent("h", updated))
        assertEquals(listOf(b), retainedSearchRows(accepted, updated))
        assertNull(retainedSearchRows(null, updated))
    }
}
