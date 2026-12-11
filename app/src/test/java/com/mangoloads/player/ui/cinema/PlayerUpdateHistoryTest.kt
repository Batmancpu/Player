package com.mangoloads.player.ui.cinema

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PlayerUpdateHistoryTest {
    @Test fun installedProductionBaselineHasFivePrecedingPublishedVersions() {
        val entries = playerUpdates(517)
        assertEquals(listOf(517, 512, 500, 492, 478, 432), entries.map { it.versionCode })
        assertTrue(entries.all { it.date != null && it.changes.isNotEmpty() })
    }

    @Test fun newerBuildUsesActualInstalledVersionWithoutInventingReleaseDate() {
        val published = playerUpdates(520)
        assertEquals(520, published.first().versionCode)
        assertEquals("2026-12-11", published.first().date)
        val entries = playerUpdates(527)
        assertEquals(527, entries.first().versionCode)
        assertNull(entries.first().date)
        assertEquals(526, entries[1].versionCode)
        assertEquals("2026-12-11", playerUpdates(526).first().date)
        assertEquals("2026-12-11", playerUpdates(523).first().date)
        assertEquals("2026-12-11", playerUpdates(522).first().date)
        assertEquals(entries.size, entries.map { it.versionCode }.distinct().size)
    }
}
