package com.mangoloads.player.ui.library

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogueRetryPolicyTest {
    @Test fun avoidsRepeatedProviderTrafficButRecoversAtTheBoundary() {
        val stamp = 1_000_000L
        val ttl = CatalogueRetryPolicy.PROVIDER_BACKOFF_MS
        assertTrue(CatalogueRetryPolicy.isRecent(stamp + ttl - 1, stamp, ttl))
        assertFalse(CatalogueRetryPolicy.isRecent(stamp + ttl, stamp, ttl))
    }

    @Test fun futureAndMissingStampsNeverSuppressWork() {
        val ttl = CatalogueRetryPolicy.LOOKUP_TTL_MS
        assertFalse(CatalogueRetryPolicy.isRecent(50, 0, ttl))
        assertFalse(CatalogueRetryPolicy.isRecent(50, 100, ttl))
        assertTrue(CatalogueRetryPolicy.isRecent(100, 100, ttl))
    }
}
