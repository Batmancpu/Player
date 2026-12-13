package com.mangoloads.player.ui.library

import java.io.IOException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class TvMazeRequestGateTest {
    @Test fun physicalRequestsStayBelowTheDocumentedSharedLimit() = runBlocking {
        var elapsed = 0L
        val gate = TvMazeRequestGate({ elapsed }) { elapsed += it }
        val starts = List(20) { gate.request { elapsed } }
        assertEquals(List(20) { it * 650L }, starts)
        assertEquals(16, starts.count { it < 10_000L })
    }

    @Test fun aSlowResponseDoesNotAddAnUnnecessaryWait() = runBlocking {
        var elapsed = 0L
        val gate = TvMazeRequestGate({ elapsed }) { error("The previous request already met the spacing") }
        gate.request { elapsed += 7_000 }
        assertEquals(7_000L, gate.request { elapsed })
    }

    @Test fun serverCooldownBlocksOtherTitlesWithoutSleepingOrRetrying() = runBlocking {
        var elapsed = 0L
        val gate = TvMazeRequestGate({ elapsed }) { error("Do not wait out server cooldown or retry") }
        val limited = TvMazeRateLimited("90", 0L)
        assertSame(limited, runCatching { gate.request<Unit> { throw limited } }.exceptionOrNull())
        elapsed = 89_999L
        assertTrue(runCatching { gate.request { error("No transport during cooldown") } }
            .exceptionOrNull() is IOException)
        elapsed = 90_000L
        assertEquals("resumed", gate.request { "resumed" })
    }

    @Test fun cancellingDuringSpacingDoesNotSendOrBlockTheNextRequest() = runBlocking {
        var elapsed = 0L
        var sends = 0
        val gate = TvMazeRequestGate({ elapsed }) { awaitCancellation() }
        gate.request { sends++ }
        val next = launch(start = CoroutineStart.UNDISPATCHED) { gate.request { sends++ } }
        next.cancelAndJoin()
        assertEquals(1, sends)
        elapsed = 650L
        gate.request { sends++ }
        assertEquals(2, sends)
    }

    @Test fun retryAfterSupportsSecondsAndHttpDateWithoutOverflow() {
        assertEquals(5_000L, tvMazeRetryAfterMillis("0", 0L))
        assertEquals(120_000L, tvMazeRetryAfterMillis(" 120 ", 0L))
        assertEquals(120_000L, tvMazeRetryAfterMillis("Thu, 01 Jan 1970 00:02:00 GMT", 0L))
        assertEquals(5_000L, tvMazeRetryAfterMillis("Thu, 01 Jan 1970 00:02:00 GMT", 240_000L))
        assertEquals(60_000L, tvMazeRetryAfterMillis("invalid", 0L))
        assertEquals(Long.MAX_VALUE, tvMazeRetryAfterMillis("99999999999999999999999", 0L))
    }
}
