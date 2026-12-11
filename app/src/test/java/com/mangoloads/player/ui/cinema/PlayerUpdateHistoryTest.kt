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
        val latestPublished = publishedPlayerUpdates.first().versionCode
        val nextUnpublished = latestPublished + 1
        val entries = playerUpdates(nextUnpublished)
        assertEquals(nextUnpublished, entries.first().versionCode)
        assertNull(entries.first().date)
        assertEquals(latestPublished, entries[1].versionCode)
        val batchA = playerUpdates(528)
        assertEquals(528, batchA.first().versionCode)
        assertEquals("2026-12-11", batchA.first().date)
        assertEquals(526, batchA[1].versionCode)
        assertTrue(batchA.first().changes.any { it.contains("portrait artwork") })
        assertTrue(batchA.size >= 6)
        assertEquals("2026-12-11", playerUpdates(526).first().date)
        assertEquals("2026-12-11", playerUpdates(523).first().date)
        assertEquals("2026-12-11", playerUpdates(522).first().date)
        assertEquals(entries.size, entries.map { it.versionCode }.distinct().size)
    }
}
