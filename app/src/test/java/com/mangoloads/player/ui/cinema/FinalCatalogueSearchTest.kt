package com.mangoloads.player.ui.cinema

import com.mangoloads.player.ui.library.LocalTitle
import org.junit.Assert.*
import org.junit.Test
import java.util.concurrent.CancellationException

class FinalCatalogueSearchTest {
    @Test fun searchChecksCancellationAndKeepsAccentInsensitiveIdentity() {
        val titles = listOf(LocalTitle("one", "Amélie", 2001, false, emptyList()),
            LocalTitle("two", "Other Film", 2020, false, emptyList()))
        var checks = 0
        assertEquals(listOf("one"), findCinemaTitles(titles, "amelie 2001") { checks++ }.map { it.key })
        assertTrue(checks >= 2)
        try {
            findCinemaTitles(titles, "film") { throw CancellationException("superseded") }
            fail("Cancellation must propagate")
        } catch (_: CancellationException) { }
    }
}
