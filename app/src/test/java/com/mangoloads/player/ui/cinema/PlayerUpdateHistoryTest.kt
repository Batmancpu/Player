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
        val entries = playerUpdates(520)
        assertEquals(520, entries.first().versionCode)
        assertNull(entries.first().date)
        assertEquals(517, entries[1].versionCode)
        assertEquals(entries.size, entries.map { it.versionCode }.distinct().size)
    }
}
