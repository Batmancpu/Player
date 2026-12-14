package com.mangoloads.player.ui.player

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SubDlRequestQuotaTest {
    @Test fun downloadBudgetDoesNotResetAtMidnightOrClockRollback() {
        val base = 86_400_000L - 30_000L
        var quota = SubDlRequestQuota()
        repeat(SubDlRequestQuota.DOWNLOAD_CAP) { i ->
            quota = (quota.reserve(SubtitleOperation.DOWNLOAD, base + 2_000L * i) as SubDlReservation.Reserved).quota
        }
        assertEquals(SubDlReservation.ClockUntrusted, quota.reserve(SubtitleOperation.SEARCH, base))
        val retry = quota.reserve(SubtitleOperation.DOWNLOAD, base + 75_000_000L) as SubDlReservation.Wait
        assertEquals(11_400_000L, retry.delay.durationMs)
        assertTrue(quota.reserve(SubtitleOperation.DOWNLOAD, base + SubDlRequestQuota.WINDOW_MS) is SubDlReservation.Reserved)
    }

    @Test fun independentReservationsStillPaceAdjacentRequests() {
        val quota = (SubDlRequestQuota().reserve(SubtitleOperation.SEARCH, 100L) as SubDlReservation.Reserved).quota
        assertEquals(SubDlReservation.Wait(SubtitleQueueDelay(500, 1_600)), quota.reserve(SubtitleOperation.SEARCH, 500))
        assertTrue(quota.reserve(SubtitleOperation.DOWNLOAD, 500) is SubDlReservation.Reserved)
    }

    @Test fun providerRetryIsNeverShortenedByOrdinarySpacingOrAClockRollback() {
        val server = SubtitleQueueDelay(1_000L, 120_000L)
        assertEquals(server, effectiveSubtitleProviderDelay(server, SubtitleQueueDelay(3_000L, 2_000L)))
        assertEquals(server, effectiveSubtitleProviderDelay(server, SubtitleQueueDelay(501L, 5_000L)))
        val extension = SubtitleQueueDelay(3_000L, 150_000L)
        assertEquals(extension, effectiveSubtitleProviderDelay(server, extension))
        assertEquals(extension, effectiveSubtitleProviderDelay(SubtitleQueueDelay(500, 2_000L), extension))
    }
}
