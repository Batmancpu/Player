package com.mangoloads.player.ui.player

import android.app.Application
import com.mangoloads.player.ui.library.WatchMatchEvidence
import com.mangoloads.player.ui.library.WatchPublicIdentity
import com.mangoloads.player.ui.library.WatchPublicMatch
import com.mangoloads.player.ui.library.revisionBoundMovieWatchMetadata
import android.net.Uri
import android.os.SystemClock
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import java.security.GeneralSecurityException
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class WatchSessionArchiveAndroidTest {
    private val app get() = InstrumentationRegistry.getInstrumentation().targetContext
    private fun file(id: UUID) = File(app.noBackupFilesDir, "watch-history-v1/$id.checkpoint")

    @Test(timeout = 15_000)
    fun reopensAbsoluteCheckpointAndDoesNotReopenFinishedSession() = runBlocking {
        val id = UUID.randomUUID()
        try {
            assertNull(WatchSessionArchive.load(app, id))
            val first = WatchArchiveCheckpoint(18_700L, closed = false)
            assertEquals(first, WatchSessionArchive.checkpoint(app, id, first))
            val ciphertext = file(id).readBytes()
            assertEquals(first, WatchSessionArchive.load(app, id))
            assertEquals(first, WatchSessionArchive.checkpoint(app, id, first.copy(playedMs = 1L)))
            assertArrayEquals(ciphertext, file(id).readBytes())
            val closed = first.copy(closed = true)
            assertEquals(closed, WatchSessionArchive.checkpoint(app, id, closed))
            assertFalse(ciphertext.copyOfRange(4, 16).contentEquals(file(id).readBytes().copyOfRange(4, 16)))
            assertEquals(closed, WatchSessionArchive.checkpoint(app, id, first.copy(playedMs = 80_000L)))
            assertEquals(closed, WatchSessionArchive.load(app, id))
        } finally {
            file(id).delete()
        }
        Unit
    }

    @Test(timeout = 15_000)
    fun editionCheckpointReopensButCannotRelabelLegacyOrDifferentEdition() = runBlocking {
        val first = UUID.randomUUID()
        val legacy = UUID.randomUUID()
        val edition = checkNotNull(WatchEditionIdentity.fromVerifiedDocument("tree", "doc", 10, 20))
        val other = checkNotNull(WatchEditionIdentity.fromVerifiedDocument("tree", "doc", 10, 21))
        val value = WatchArchiveCheckpoint(3_200L, closed = false, edition = edition)
        try {
            WatchSessionArchive.checkpoint(app, first, value)
            assertEquals(value, WatchSessionArchive.load(app, first))
            val bytes = file(first).readBytes()
            assertEquals(73, bytes.size)
            assertTrue(runCatching {
                WatchSessionArchive.checkpoint(app, first, value.copy(edition = other))
            }.exceptionOrNull() is java.io.IOException)
            assertArrayEquals(bytes, file(first).readBytes())
            val original = WatchArchiveCheckpoint(500L, closed = false)
            WatchSessionArchive.checkpoint(app, legacy, original)
            assertEquals(original, WatchSessionArchive.load(app, legacy))
            assertTrue(runCatching {
                WatchSessionArchive.checkpoint(app, legacy, value)
            }.exceptionOrNull() is java.io.IOException)
            assertEquals(original, WatchSessionArchive.load(app, legacy))
        } finally {
            file(first).delete()
            file(legacy).delete()
        }
        Unit
    }

    @Test(timeout = 15_000)
    fun rejectsCopiedOrCorruptCiphertextWithoutOverwritingIt() = runBlocking {
        val id = UUID.randomUUID()
        val other = UUID.randomUUID()
        val checkpoint = WatchArchiveCheckpoint(450L, closed = false)
        try {
            WatchSessionArchive.checkpoint(app, id, checkpoint)
            val original = file(id).readBytes()
            file(other).writeBytes(original)
            assertTrue(runCatching { WatchSessionArchive.load(app, other) }.exceptionOrNull() is GeneralSecurityException)
            val corrupted = original.copyOf().apply { this[lastIndex] = (this[lastIndex].toInt() xor 1).toByte() }
            file(id).writeBytes(corrupted)
            assertTrue(runCatching {
                WatchSessionArchive.checkpoint(app, id, checkpoint.copy(playedMs = 900L))
            }.exceptionOrNull() is GeneralSecurityException)
            assertArrayEquals(corrupted, file(id).readBytes())
        } finally {
            file(id).delete()
            file(other).delete()
        }
        Unit
    }

    @androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
    @Test(timeout = 30_000)
    fun realMedia3PauseAndCloseCommitsOneAbsoluteEncryptedRecord() = runBlocking {
        val instrument = InstrumentationRegistry.getInstrumentation()
        val application = app.applicationContext as Application
        val fixture = File.createTempFile("watch-proof", ".mp4", app.cacheDir)
        val id = UUID.randomUUID()
        val edition = checkNotNull(WatchEditionIdentity.fromVerifiedDocument("synthetic-test-tree", "owned-video", 3_711, 100))
        val writeTarget = WatchCheckpointTarget(id, edition)
        val cadence = WatchArchiveCadence(0)
        val renderer = Any()
        val watch = LocalWatchSession(1)
        val playing = CountDownLatch(1)
        var player: ExoPlayer? = null
        try {
            instrument.context.assets.open("resume-sdr-proof.mp4").use { input ->
                fixture.outputStream().use { input.copyTo(it) }
            }
            withContext(Dispatchers.Main) {
                watch.observe(WatchRendererSignal.Attached(renderer, false), SystemClock.elapsedRealtime())
                player = ExoPlayer.Builder(app).build().apply {
                    addListener(object : Player.Listener {
                        override fun onIsPlayingChanged(isPlaying: Boolean) {
                            watch.observe(WatchRendererSignal.Playing(renderer, isPlaying), SystemClock.elapsedRealtime())
                            if (isPlaying) playing.countDown()
                        }
                    })
                    setMediaItem(MediaItem.fromUri(Uri.fromFile(fixture)))
                    prepare()
                    play()
                }
            }
            assertTrue("Media3 never reported real playback", playing.await(8, TimeUnit.SECONDS))
            delay(500)
            val paused = withContext(Dispatchers.Main) {
                checkNotNull(player).pause()
                assertFalse(watch.isPlaying)
                watch.playedAt(SystemClock.elapsedRealtime())
            }
            assertTrue("Only observed runtime should contribute: $paused ms", paused in 200L..3_500L)
            val recordedAt = 1_788_000_000_000L // Deterministic wall time; played duration still comes from live Media3.
            assertTrue(cadence.consider(paused, force = true, final = false) { total, closed ->
                WatchCheckpointWriter.offer(application, writeTarget, total, closed, observedAtEpochMs = recordedAt)
            })
            delay(400)
            val closed = withContext(Dispatchers.Main) {
                watch.observe(WatchRendererSignal.Detached(renderer), SystemClock.elapsedRealtime())
                watch.finish(SystemClock.elapsedRealtime())
            }
            assertEquals("Paused wall time must not accumulate", paused, closed)
            assertTrue(cadence.consider(closed, force = true, final = true) { total, final ->
                WatchCheckpointWriter.offer(application, writeTarget, total, final, observedAtEpochMs = recordedAt - 5_000L)
            })
            withTimeout(8_000L) {
                while (WatchSessionArchive.load(app, id)?.closed != true) delay(50)
            }
            assertEquals(
                WatchArchiveCheckpoint(paused, closed = true, edition = edition, recordedAtEpochMs = recordedAt),
                WatchSessionArchive.load(app, id),
            )
        } finally {
            withContext(Dispatchers.Main + kotlinx.coroutines.NonCancellable) { player?.release() }
            fixture.delete()
            file(id).delete()
        }
        Unit
    }


    @Test(timeout = 15_000)
    fun naturalCompletionIsAnAuthenticatedStickyFactOnlyForThatEditionSession() = runBlocking {
        val id = UUID.randomUUID()
        val edition = checkNotNull(WatchEditionIdentity.fromVerifiedDocument("tree", "doc", 10, 20))
        val ordinary = WatchArchiveCheckpoint(3_200L, closed = false, edition = edition)
        try {
            WatchSessionArchive.checkpoint(app, id, ordinary)
            assertEquals(ordinary, WatchSessionArchive.load(app, id))
            val completed = ordinary.copy(naturallyCompleted = true)
            assertEquals(completed, WatchSessionArchive.checkpoint(app, id, completed))
            assertEquals(completed, WatchSessionArchive.load(app, id))
            val closed = ordinary.copy(playedMs = 3_300L, closed = true)
            assertEquals(closed.copy(naturallyCompleted = true), WatchSessionArchive.checkpoint(app, id, closed))
            assertEquals(closed.copy(naturallyCompleted = true), WatchSessionArchive.load(app, id))
            assertEquals(closed.copy(naturallyCompleted = true), WatchSessionArchive.checkpoint(app, id, ordinary))
        } finally {
            file(id).delete()
        }
        Unit
    }


    @androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
    @Test(timeout = 40_000)
    fun sameMedia3SamplerQualifiesARealEndingButNotAForwardSeek() = runBlocking {
        val instrument = InstrumentationRegistry.getInstrumentation()
        val fixture = File.createTempFile("natural-end-proof", ".mp4", app.cacheDir)
        data class Attempt(val qualified: Boolean, val trace: List<String>)
        suspend fun runAttempt(skip: Boolean): Attempt {
            val watch = LocalWatchSession(1L)
            val sampler = WatchMedia3Sampler()
            val started = CountDownLatch(1)
            var player: ExoPlayer? = null
            val trace = ArrayDeque<String>()
            fun log(line: String) {
                if (trace.size == 64) trace.removeFirst()
                trace.addLast(line)
            }
            fun accept(sample: WatchRendererSignal.Position) {
                val now = SystemClock.elapsedRealtime()
                watch.observe(sample, now)
                log("ms=$now pos=${sample.positionMs}/${sample.durationMs} active=${sample.playing}" +
                    " epoch=${sample.continuity} natural=${sample.naturallyEnded} covered=${watch.observedCoverageMs}")
            }
            try {
                withContext(Dispatchers.Main) {
                    watch.observe(WatchRendererSignal.Attached(sampler.renderer, false), SystemClock.elapsedRealtime())
                    player = ExoPlayer.Builder(app).build().apply {
                        addListener(object : Player.Listener {
                            override fun onPositionDiscontinuity(
                                oldPosition: Player.PositionInfo, newPosition: Player.PositionInfo, reason: Int,
                            ) {
                                sampler.onPositionDiscontinuity()
                                log("jump reason=$reason from=${oldPosition.positionMs} to=${newPosition.positionMs}")
                            }

                            override fun onEvents(player: Player, events: Player.Events) {
                                if (player.playbackState == Player.STATE_ENDED) {
                                    log("end position=${player.currentPosition} duration=${player.duration}" +
                                        " jump=${events.contains(Player.EVENT_POSITION_DISCONTINUITY)}" +
                                        " transition=${events.contains(Player.EVENT_MEDIA_ITEM_TRANSITION)}")
                                }
                                sampler.onEvents(player, events, foreground = true)?.let(::accept)
                                if (player.isPlaying) started.countDown()
                            }
                        })
                        setMediaItem(MediaItem.fromUri(Uri.fromFile(fixture)))
                        prepare()
                        play()
                    }
                }
                assertTrue("Media3 never played the test fixture", started.await(8, TimeUnit.SECONDS))
                if (skip) {
                    delay(350L)
                    withContext(Dispatchers.Main) {
                        val actual = checkNotNull(player)
                        assertTrue(actual.duration >= 3_500L)
                        actual.seekTo(actual.duration - 250L)
                    }
                }
                withTimeout(9_000L) {
                    var ended = false
                    while (!ended) {
                        ended = withContext(Dispatchers.Main) {
                            val actual = checkNotNull(player)
                            if (actual.isPlaying) {
                                accept(sampler.sample(actual, foreground = true))
                            }
                            actual.playbackState == Player.STATE_ENDED
                        }
                        if (!ended) delay(120L)
                    }
                }
                return withContext(Dispatchers.Main) { Attempt(watch.completionObserved, trace.toList()) }
            } finally {
                withContext(Dispatchers.Main + kotlinx.coroutines.NonCancellable) { player?.release() }
            }
        }
        try {
            instrument.context.assets.open("resume-sdr-proof.mp4").use { input ->
                fixture.outputStream().use { input.copyTo(it) }
            }
            val full = runAttempt(skip = false)
            val sought = runAttempt(skip = true)
            assertTrue("Uninterrupted video must qualify; full=${full.trace}; seek=${sought.trace}", full.qualified)
            assertFalse("Seeking to the tail must not qualify; seek=${sought.trace}", sought.qualified)
        } finally {
            fixture.delete()
        }
        Unit
    }


    @Test(timeout = 15_000)
    fun authenticatedMovieSnapshotSurvivesReopenWithoutReplacingOriginalEvidence() = runBlocking {
        val id = UUID.randomUUID()
        val edition = checkNotNull(WatchEditionIdentity.fromVerifiedDocument("tree", "doc", 10, 20))
        val reference = "https://images.metahub.space/poster/tt1234567/img"
        val movie = checkNotNull(revisionBoundMovieWatchMetadata(
            edition, edition.cacheBindingToken(), "tt1234567", true, reference, "", "",
        ))
        val other = checkNotNull(revisionBoundMovieWatchMetadata(
            edition, edition.cacheBindingToken(), "tt9999999", false, "", "", "",
        ))
        val opened = WatchArchiveCheckpoint(3_200L, closed = false, edition = edition, movie = movie)
        try {
            assertEquals(opened, WatchSessionArchive.checkpoint(app, id, opened))
            val saved = checkNotNull(WatchSessionArchive.load(app, id))
            assertEquals(WatchMatchEvidence.USER_CONFIRMED, saved.movie?.match?.provenance)
            assertEquals(reference, saved.movie?.poster?.url)
            assertFalse(file(id).readBytes().toString(Charsets.ISO_8859_1).contains(reference))
            val attempted = opened.copy(playedMs = 4_000L, closed = true, naturallyCompleted = true, movie = other)
            assertEquals(attempted.copy(movie = movie), WatchSessionArchive.checkpoint(app, id, attempted))
            assertEquals(attempted.copy(movie = movie), WatchSessionArchive.load(app, id))
        } finally {
            file(id).delete()
        }
        Unit
    }

    @Test(timeout = 15_000)
    fun datedArchiveRetainsFirstRealObservationAndTheVerifiedMovie() = runBlocking {
        val id = UUID.randomUUID()
        val edition = checkNotNull(WatchEditionIdentity.fromVerifiedDocument("tree", "doc", 10, 20))
        val poster = "https://images.metahub.space/poster/tt1234567/img"
        val movie = checkNotNull(revisionBoundMovieWatchMetadata(
            edition, edition.cacheBindingToken(), "tt1234567", true, poster, "", "",
        ))
        val date = 1_788_000_000_000L
        val target = WatchCheckpointTarget(id, edition, movie)
        val opened = WatchArchiveCheckpoint(1_200L, false, edition, movie = movie,
            recordedAtEpochMs = target.firstObservation(date))
        try {
            assertEquals(date, target.firstObservation(date - 20_000L))
            assertEquals(opened, WatchSessionArchive.checkpoint(app, id, opened))
            assertEquals("BRW5", file(id).readBytes().copyOfRange(0, 4).toString(Charsets.US_ASCII))
            val closed = opened.copy(playedMs = 2_000L, closed = true, naturallyCompleted = true)
            assertEquals(closed, WatchSessionArchive.checkpoint(app, id, closed.copy(recordedAtEpochMs = date + 6_000L)))
            assertEquals(closed, WatchSessionArchive.load(app, id))
            val altered = file(id).readBytes().apply { this[lastIndex] = (this[lastIndex].toInt() xor 1).toByte() }
            file(id).writeBytes(altered)
            assertTrue(runCatching { WatchSessionArchive.load(app, id) }.exceptionOrNull() is GeneralSecurityException)
        } finally {
            file(id).delete()
        }
        Unit
    }

    @Test(timeout = 15_000)
    fun undatedLegacyHistoryNeverReceivesAnInventedDate() = runBlocking {
        val id = UUID.randomUUID()
        val edition = checkNotNull(WatchEditionIdentity.fromVerifiedDocument("tree", "doc", 10, 20))
        val target = WatchCheckpointTarget(id, edition)
        val date = 1_788_000_000_000L
        assertNull(target.firstObservation(0))
        assertNull(target.firstObservation(date))
        try {
            val opened = WatchArchiveCheckpoint(600L, false, edition)
            WatchSessionArchive.checkpoint(app, id, opened)
            val closed = opened.copy(playedMs = 1_000L, closed = true)
            assertEquals(closed, WatchSessionArchive.checkpoint(app, id, closed.copy(recordedAtEpochMs = date)))
            assertEquals(closed, WatchSessionArchive.load(app, id))
            assertEquals("BRW2", file(id).readBytes().copyOfRange(0, 4).toString(Charsets.US_ASCII))
        } finally {
            file(id).delete()
        }
        Unit
    }

    @Test(timeout = 20_000)
    fun archiveSnapshotAuthenticatesEveryRecordAndFailsInsteadOfTruncating() = runBlocking {
        val first = UUID.randomUUID()
        val second = UUID.randomUUID()
        val edition = checkNotNull(WatchEditionIdentity.fromVerifiedDocument("tree", "doc", 10, 20))
        val old = WatchArchiveCheckpoint(500L, closed = true)
        val dated = WatchArchiveCheckpoint(2_000L, closed = true, edition = edition,
            recordedAtEpochMs = 1_788_000_000_000L)
        try {
            WatchSessionArchive.checkpoint(app, first, old)
            WatchSessionArchive.checkpoint(app, second, dated)
            val entries = WatchSessionArchive.loadSnapshot(app).associateBy { it.sessionId }
            assertEquals(old, entries[first]?.checkpoint)
            assertEquals(dated, entries[second]?.checkpoint)
            assertTrue(runCatching {
                WatchSessionArchive.loadSnapshot(app, limit = 1)
            }.exceptionOrNull() is java.io.IOException)
            val valid = file(second).readBytes()
            val altered = valid.copyOf().apply { this[lastIndex] = (this[lastIndex].toInt() xor 1).toByte() }
            file(second).writeBytes(altered)
            assertTrue(runCatching { WatchSessionArchive.loadSnapshot(app) }.exceptionOrNull() is GeneralSecurityException)
            assertArrayEquals(altered, file(second).readBytes())
            assertEquals(old, WatchSessionArchive.load(app, first))
        } finally {
            file(first).delete()
            file(second).delete()
        }
        Unit
    }

    @Test(timeout = 15_000)
    fun encryptedEpisodeRetainsFirstIdentityAndDoesNotInventAnObservationDate() = runBlocking {
        val fixture = UUID.randomUUID()
        val edition = checkNotNull(WatchEditionIdentity.fromVerifiedDocument("synthetic-tree", "synthetic-ep", 51, 27))
        val title = checkNotNull(WatchPublicIdentity.fromMatch("tt1234567", true, 1, 4))
        val correct = WatchPublicMatch(title, WatchMatchEvidence.USER_CONFIRMED)
        val alternate = WatchPublicMatch(
            checkNotNull(WatchPublicIdentity.fromMatch("tt1234567", true, 1, 5)),
            WatchMatchEvidence.CACHED_CATALOGUE_MATCH,
        )
        val initial = WatchArchiveCheckpoint(3_500L, false, edition, episode = correct)
        try {
            assertEquals(initial, WatchSessionArchive.checkpoint(app, fixture, initial))
            val first = file(fixture).readBytes()
            assertEquals(0x42525736, java.nio.ByteBuffer.wrap(first).int)
            assertFalse(first.decodeToString().contains("tt1234567"))
            assertEquals(initial, WatchSessionArchive.load(app, fixture))
            val update = initial.copy(playedMs = 4_100L, episode = alternate, recordedAtEpochMs = 1_800_000_000_000L)
            val expected = initial.copy(playedMs = 4_100L)
            assertEquals(expected, WatchSessionArchive.checkpoint(app, fixture, update))
            assertEquals(expected, WatchSessionArchive.load(app, fixture))
            val projected = com.mangoloads.player.data.backup.projectPortableHistory(
                listOf(WatchArchiveEntry(fixture, expected)),
            ).single()
            assertEquals(title, projected.title)
            assertNull(projected.recordedAtEpochMs)
        } finally {
            file(fixture).delete()
        }
        Unit
    }

}
