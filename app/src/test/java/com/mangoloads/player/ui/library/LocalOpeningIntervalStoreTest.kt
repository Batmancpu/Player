package com.mangoloads.player.ui.library

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LocalOpeningIntervalStoreTest {
    private val key = LocalEpisodeFingerprintKey("a".repeat(64), 2, 5, "b".repeat(64), 3_600_000L)

    @Test fun privateCacheKeyChangesWithExactEpisodeRevisionAndRuntime() {
        val base = openingIntervalStorageKey(key)
        assertEquals(64, base.length)
        assertNotEquals(base, openingIntervalStorageKey(key.copy(editionRevision = "c".repeat(64))))
        assertNotEquals(base, openingIntervalStorageKey(key.copy(durationMs = key.durationMs + 1)))
        assertNotEquals(base, openingIntervalStorageKey(key.copy(episode = 6)))
        assertNotEquals(base, openingIntervalStorageKey(key.copy(seriesBinding = "c".repeat(64))))
    }

    @Test fun cacheNeverReusesInvalidOrExpiredIntervals() {
        val value = "1:12500:35000:100000"
        assertEquals(RecurringEpisodeIntro(key, 12_500L, 35_000L), readLocalOpeningInterval(key, value, 101_000L))
        assertNull(readLocalOpeningInterval(key, value, 99_999L))
        assertNull(readLocalOpeningInterval(key, value, 100_000L + 31L * 24 * 60 * 60 * 1000))
        assertNull(readLocalOpeningInterval(key, "1:12500:35001:100000", 101_000L))
        assertNull(readLocalOpeningInterval(key, "1:12500:35000:100000:extra", 101_000L))
        assertNull(readLocalOpeningInterval(key, "1:12500:12500:100000", 101_000L))
        assertNull(readLocalOpeningInterval(key.copy(durationMs = 60_000L), value, 101_000L))
    }
}
