package com.mangoloads.player.ui.player

import org.junit.Assert.*
import org.junit.Test

class SeekIntentCoordinatorTest {
    private val identity = PlaybackIdentity(1, "synthetic", "Synthetic")
    private val stale = PlaybackSnapshot(identity, positionMs = 60_000, durationMs = 150_000,
        readiness = PlaybackReadiness.BUFFERING, capabilities = PlaybackCapabilities(seek = true))

    @Test fun burstUsesAcceptedIntentEvenWithStaleDecoder() {
        val coordinator = SeekIntentCoordinator()
        val results = mutableListOf<Long>()
        listOf(0L, 85L, 170L, 255L).forEach { time ->
            val target = requireNotNull(coordinator.propose(stale, 10_000, time))
            results += target
            coordinator.accepted(target, time)
        }
        assertEquals(listOf(70_000L, 80_000L, 90_000L, 100_000L), results)
        val reverse = requireNotNull(coordinator.propose(stale, -10_000, 340))
        assertEquals(90_000L, reverse)
        assertEquals(110_000L, coordinator.propose(stale, 10_000, 2_000))
        assertEquals(70_000L, coordinator.propose(stale.copy(readiness = PlaybackReadiness.READY), 10_000, 2_000))
    }

    @Test fun cancellationBoundsAndAvailability() {
        val c = SeekIntentCoordinator()
        c.accepted(149_000, 0)
        assertEquals(150_000L, c.propose(stale, Long.MAX_VALUE, 10))
        c.accepted(150_000, 10)
        assertNull(c.propose(stale, 10_000, 20))
        c.clear()
        assertEquals(50_000L, c.propose(stale, -10_000, 30))
        assertNull(c.propose(stale.copy(capabilities = PlaybackCapabilities()), 1, 40))
        assertNull(c.propose(stale.copy(readiness = PlaybackReadiness.ERROR), 1, 40))
        assertNull(c.propose(stale.copy(durationMs = null), 10_000, 40))
    }

    @Test fun mixedBurstUsesLatestIntentAndPauseClearsIt() {
        val commands = mutableListOf<PlaybackCommand>()
        val backend = object : PlaybackBackend {
            override val identity = this@SeekIntentCoordinatorTest.identity
            override fun snapshot() = stale.copy(capabilities = PlaybackCapabilities(seek = true, playPause = true))
            override fun execute(command: PlaybackCommand): Boolean { commands += command; return true }
            override fun release() {}
        }
        var time = 0L
        val controller = PlaybackController(backend) { time }
        repeat(200) { step ->
            val delta = if (step % 2 == 0) 10_000L else -10_000L
            assertTrue(controller.seekRelative(delta))
            time += 50
        }
        controller.markSeekSettled()
        assertEquals(60_000L, (commands.last() as PlaybackCommand.Seek).positionMs)
        assertTrue(controller.pause())
        assertNull(controller.lastRelativeTarget)
        assertTrue(controller.seekRelative(10_000))
        assertEquals(70_000L, (commands.last() as PlaybackCommand.Seek).positionMs)
        controller.release()
        assertFalse(controller.seekRelative(10_000))
    }

    @Test fun controllerCoalescesBurstAndAbsoluteSeekResetsIntent() {
        val commands = mutableListOf<PlaybackCommand>()
        val backend = object : PlaybackBackend {
            override val identity = this@SeekIntentCoordinatorTest.identity
            override fun snapshot() = stale
            override fun execute(command: PlaybackCommand): Boolean { commands += command; return true }
            override fun release() {}
        }
        var time = 0L
        val controller = PlaybackController(backend) { time }
        repeat(4) { assertTrue(controller.seekRelative(10_000)); time += 85 }
        assertTrue(controller.hasPendingSeek)
        assertTrue(controller.markSeekSettled())
        assertFalse(controller.hasPendingSeek)
        assertEquals(listOf(70_000L, 100_000L), commands.map { (it as PlaybackCommand.Seek).positionMs })
        assertTrue(controller.seekTo(20_000))
        assertTrue(controller.seekRelative(-10_000))
        assertEquals(listOf(70_000L, 100_000L, 20_000L, 50_000L),
            commands.map { (it as PlaybackCommand.Seek).positionMs })
    }
}
