package com.mangoloads.player.ui.replay

import com.mangoloads.player.data.backup.PortableHistoryRecord
import com.mangoloads.player.data.backup.portableHistorySessionKey
import com.mangoloads.player.ui.library.RevisionBoundMovieWatchMetadata
import com.mangoloads.player.ui.library.WatchMatchEvidence
import com.mangoloads.player.ui.library.WatchPublicIdentity
import com.mangoloads.player.ui.library.WatchPublicMatch
import com.mangoloads.player.ui.player.WatchArchiveCheckpoint
import com.mangoloads.player.ui.player.WatchArchiveEntry
import com.mangoloads.player.ui.player.WatchEditionIdentity
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReplayViewingSummaryTest {
    private val asOf = Instant.parse("2026-12-15T17:00:00Z")
    private val india = ZoneId.of("Asia/Kolkata")
    private val firstFilm = checkNotNull(WatchPublicIdentity.fromMatch("tt1234567", false))
    private val firstEpisode = checkNotNull(WatchPublicIdentity.fromMatch("tt1234568", true, 1, 1))
    private val secondEpisode = checkNotNull(WatchPublicIdentity.fromMatch("tt1234568", true, 1, 2))

    @Test fun weekUsesTheObservedLocalStartDateAndFindsVerifiedOlderCompletions() {
        val history = listOf(
            row(1, 1, "2026-12-13T18:29:59Z", firstFilm, 1_000L, true),
            row(2, 2, "2026-12-13T18:30:00Z", firstFilm, 2_000L, true),
            row(3, 3, "2026-12-15T13:00:00Z", firstEpisode, 3_000L, false),
            row(4, 4, "2026-12-15T14:00:00Z", secondEpisode, 4_000L, true),
            row(5, 5, null, null, 5_000L, false),
            row(6, 6, "2026-12-31T00:00:00Z", null, 6_000L, false),
        )
        val weekly = summary(history, ReplayPeriod.WEEK)
        assertEquals(9_000L, weekly.playedMs)
        assertEquals(3, weekly.playedSessions)
        assertEquals(2, weekly.completedSessions)
        assertEquals(1, weekly.filmsPlayed)
        assertEquals(1, weekly.seriesPlayed)
        assertEquals(2, weekly.episodesPlayed)
        assertEquals(1, weekly.repeatCompletions)
        assertEquals(2, weekly.longestDatedStreak)
        assertEquals(listOf(LocalDate.parse("2026-12-14"), LocalDate.parse("2026-12-15")), weekly.days.map { it.date })
        assertEquals(listOf(secondEpisode, firstEpisode, firstFilm), weekly.history.map { it.title })

        val all = summary(history, ReplayPeriod.ALL_TIME)
        assertEquals(21_000L, all.playedMs)
        assertEquals(6, all.playedSessions)
        assertEquals(2, all.withoutVerifiedDate)
        assertEquals(2, all.unclassifiedEditions)
        assertNull(all.history.last().date)
    }

    @Test fun associationsStayLocalToAnExactRevisionAndConflictingEvidenceDoesNotGuess() {
        val otherFilm = checkNotNull(WatchPublicIdentity.fromMatch("tt1234569", false))
        val dated = "2026-12-15T13:00:00Z"
        val first = row(1, 1, dated, null, 4L, false)
        val exactMatch = row(2, 1, dated, firstFilm, 8L, false)
        val unmatched = row(3, 2, dated, null, 10L, false)
        val joined = summary(listOf(first, exactMatch, unmatched, first), ReplayPeriod.ALL_TIME)
        assertEquals(22L, joined.playedMs)
        assertEquals(1, joined.filmsPlayed)
        assertEquals(1, joined.unclassifiedEditions)
        assertEquals(2, joined.history.count { it.title == firstFilm })

        val conflicted = summary(listOf(first, exactMatch, row(4, 1, dated, otherFilm, 9L, false)), ReplayPeriod.ALL_TIME)
        assertEquals(2, conflicted.filmsPlayed)
        assertEquals(1, conflicted.unclassifiedEditions)
        assertEquals(1, conflicted.history.count { it.title == null })
    }

    @Test fun januaryPeriodDoesNotInventDatedTimeOrOverflowWhenSummingTrustedRecords() {
        val clock = Instant.parse("2027-01-05T12:00:00Z")
        val earlier = row(1, 1, "2026-12-31T18:29:59Z", firstFilm, Long.MAX_VALUE, true)
        val current = row(2, 2, "2026-12-31T18:30:00Z", firstFilm, 15L, false)
        val undated = row(3, 3, null, null, 7L, false)
        for (period in listOf(ReplayPeriod.MONTH, ReplayPeriod.YEAR)) {
            val measured = replayViewingSummary(listOf(earlier, current, undated), period, clock, india, DayOfWeek.MONDAY)
            assertEquals(15L, measured.playedMs)
            assertEquals(1, measured.playedSessions)
            assertEquals(0, measured.completedSessions)
            assertEquals(0, measured.withoutVerifiedDate)
        }
        assertEquals(Long.MAX_VALUE, summary(listOf(earlier, current, undated), ReplayPeriod.ALL_TIME, clock).playedMs)
    }

    @Test fun authorizedRestoredHistoryIsCountedOnceAndNeverInventsALocalEdition() {
        val stamp = "2026-12-15T13:00:00Z"
        val observed = row(1, 1, stamp, firstFilm, 10L, false)
        val stillOpen = observed.copy(checkpoint = observed.checkpoint.copy(closed = false))
        val restored = PortableHistoryRecord(portableHistorySessionKey(observed.sessionId), 30L,
            Instant.parse(stamp).toEpochMilli(), true, true, firstFilm)
        val importedOnly = PortableHistoryRecord(UUID(4L, 5L), 20L, null, true, false, null)
        val replay = replayViewingSummary(listOf(stillOpen), ReplayPeriod.ALL_TIME, asOf, india, DayOfWeek.MONDAY,
            listOf(restored, importedOnly))
        assertEquals(50L, replay.playedMs)
        assertEquals(2, replay.playedSessions)
        assertEquals(1, replay.completedSessions)
        assertEquals(1, replay.filmsPlayed)
        assertEquals(0, replay.unclassifiedEditions)
        assertEquals(1, replay.withoutVerifiedDate)
    }

    private fun summary(rows: List<WatchArchiveEntry>, period: ReplayPeriod, time: Instant = asOf) =
        replayViewingSummary(rows, period, time, india, DayOfWeek.MONDAY)

    private fun row(id: Long, revision: Int, stamp: String?, knownTitle: WatchPublicIdentity?, ms: Long, completed: Boolean): WatchArchiveEntry {
        val edition = WatchEditionIdentity.fromDigest(ByteArray(WatchEditionIdentity.BYTE_COUNT) { revision.toByte() })
        val match = knownTitle?.let { WatchPublicMatch(it, WatchMatchEvidence.USER_CONFIRMED) }
        val movie = match?.takeUnless { it.identity.isSeries }?.let { RevisionBoundMovieWatchMetadata(it, null, null, null) }
        return WatchArchiveEntry(UUID(0L, id), WatchArchiveCheckpoint(
            playedMs = ms, closed = true, edition = edition, naturallyCompleted = completed, movie = movie,
            recordedAtEpochMs = stamp?.let(Instant::parse)?.toEpochMilli(), episode = match?.takeIf { it.identity.isSeries },
        ))
    }
}
