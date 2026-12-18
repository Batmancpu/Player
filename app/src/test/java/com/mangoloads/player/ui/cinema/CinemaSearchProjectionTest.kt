package com.mangoloads.player.ui.cinema

import com.mangoloads.player.ui.library.LocalTitle
import org.junit.Assert.*
import org.junit.Test

class CinemaSearchProjectionTest {
    private fun title(key: String) = LocalTitle(key, key, null, false, emptyList())

    @Test fun equalRebuiltCatalogueRemainsCurrent() {
        val source = listOf(title("a"), title("b"))
        val rebuilt = source.map { it.copy() }
        assertNotSame(source, rebuilt)
        assertEquals(source, rebuilt)
        val accepted = CinemaSearchProjection("a", source, listOf(source.first()))
        assertTrue(accepted.isCurrent("a", rebuilt))
        assertEquals(accepted.rows, retainedSearchRows(accepted, rebuilt))
        assertFalse(accepted.isCurrent("a", rebuilt.drop(1)))
    }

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
