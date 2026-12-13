package com.mangoloads.player.ui.player

import com.mangoloads.player.ui.library.WatchPublicIdentity
import org.junit.Assert.*
import org.junit.Test

class SubtitleQueuePolicyTest {
    private val movie = WatchPublicIdentity.fromMatch("tt1234567", false)!!
    private val newMatch = WatchPublicIdentity.fromMatch("tt1234568", false)!!
    private val source = SubtitleSource.OPEN_SUBTITLES
    private val alt = SubtitleSource.SUB_DL

    private fun job(id: Int, identity: WatchPublicIdentity = movie) = SubtitleQueueWork(
        SubtitleQueueKey(WatchEditionIdentity.fromDigest(ByteArray(32) { id.toByte() }), identity),
        noticedAtMs = id * 1_000L,
    )

    @Test fun exactRevisionDedupAndCorrectionDoNotRecreateBackoff() {
        val base = job(1).copy(retry = SubtitleQueuePolicy.transient(1_000, 2, 100), failures = 2)
        assertEquals(listOf(base), SubtitleQueuePolicy.enqueue(listOf(base), job(1)))
        val corrected = job(1, newMatch)
        assertEquals(listOf(corrected), SubtitleQueuePolicy.enqueue(listOf(base), corrected))
        val full = (1..128).map { job(it) }
        assertEquals(full, SubtitleQueuePolicy.enqueue(full, job(129)))
    }

    @Test fun prioritizesCurrentEditionButNeverStartsAnIneligibleOrSecondJob() {
        val older = job(1)
        val current = job(2)
        val queue = listOf(older, current)
        fun next(online: Boolean = true, saver: Boolean = false, active: SubtitleQueueKey? = null,
            playing: SubtitleQueueKey? = current.key, eligible: (SubtitleQueueKey) -> Boolean = { true },
        ) = SubtitleQueuePolicy.next(queue, 30_000L, online, saver, active, playing, eligible)
        assertEquals(current, next())
        assertEquals(older, next(eligible = { it == older.key }))
        assertNull(next(online = false))
        assertNull(next(saver = true))
        assertNull(next(active = older.key))
        val deferred = current.copy(retry = SubtitleQueuePolicy.negative(2_000))
        assertEquals(older, SubtitleQueuePolicy.next(listOf(older, deferred), 30_000, true, false, null, current.key) { true })
    }

    @Test fun keepsProviderAndOperationCooldownSeparateAndNeverRetriesRevokedAccess() {
        val rates = listOf(SubtitleProviderRate(source, SubtitleOperation.DOWNLOAD, SubtitleQueuePolicy.limited(100, "120")))
        val authorized = setOf(source, alt)
        fun allowed(provider: SubtitleSource, operation: SubtitleOperation, time: Long, revoked: Set<SubtitleSource> = emptySet()) =
            SubtitleQueuePolicy.canRequest(provider, operation, time, authorized, revoked, rates)
        assertFalse(allowed(source, SubtitleOperation.DOWNLOAD, 120_099))
        assertTrue(allowed(source, SubtitleOperation.DOWNLOAD, 120_100))
        assertTrue(allowed(source, SubtitleOperation.SEARCH, 120_099))
        assertTrue(allowed(alt, SubtitleOperation.DOWNLOAD, 120_099))
        assertFalse(allowed(source, SubtitleOperation.SEARCH, 120_100, setOf(source)))
        assertFalse(SubtitleQueuePolicy.canRequest(source, SubtitleOperation.SEARCH, 120_100, emptySet(), emptySet(), rates))
    }

    @Test fun honorsServerRetryDatesAndBoundsClientJitterWithoutRetryingOnClockRollback() {
        assertEquals(120_000L, SubtitleQueuePolicy.limited(1_000, "120").durationMs)
        assertEquals(20_000L, SubtitleQueuePolicy.limited(0, "Thu, 1 Jan 1970 00:00:20 GMT").durationMs)
        assertEquals(259_200_000L, SubtitleQueuePolicy.limited(1_000, "259200").durationMs)
        assertEquals(Long.MAX_VALUE, SubtitleQueuePolicy.limited(1_000, "99999999999999999999999").durationMs)
        assertEquals(60_000L, SubtitleQueuePolicy.limited(1_000, "invalid").durationMs)
        assertFalse(SubtitleQueuePolicy.limited(1_000, "0").isDue(500))
        assertEquals(30_000L, SubtitleQueuePolicy.transient(0, 0, -1).durationMs)
        assertEquals(300_000L, SubtitleQueuePolicy.transient(0, 3, 900).durationMs)
        assertEquals(21_600_000L, SubtitleQueuePolicy.transient(0, Int.MAX_VALUE, 200).durationMs)
    }
}
