package com.mangoloads.player.ui.player

import org.junit.Assert.*
import org.junit.Test

class PlaybackControllerTest {
    private val identity = PlaybackIdentity(7L, "fixture", "Fixture")
    private val caps = PlaybackCapabilities(playPause = true, seek = true, speed = true, retry = true)
    private inner class Fake : PlaybackBackend {
        override val identity = this@PlaybackControllerTest.identity
        var current = PlaybackSnapshot(identity, positionMs = 15L, durationMs = 100L, capabilities = caps)
        val commands = mutableListOf<PlaybackCommand>()
        var releases = 0
        override fun snapshot() = current
        override fun execute(command: PlaybackCommand): Boolean { commands.add(command); return true }
        override fun release() { releases++ }
    }

    @Test fun commonTransportUsesFreshStateAndClampsSeeks() {
        val fake = Fake()
        val controller = PlaybackController(fake)
        assertTrue(controller.toggle())
        fake.current = fake.current.copy(playRequested = true)
        assertTrue(controller.toggle())
        assertTrue(controller.seekRelative(-50L))
        assertTrue(controller.seekTo(1_000L))
        assertTrue(controller.setSpeed(1.5f))
        assertEquals(listOf(PlaybackCommand.Play, PlaybackCommand.Pause, PlaybackCommand.Seek(0),
            PlaybackCommand.Seek(100), PlaybackCommand.Speed(1.5f)), fake.commands)
    }

    @Test fun unsupportedCommandsDoNotReachBackend() {
        val fake = Fake()
        val controller = PlaybackController(fake)
        fake.current = fake.current.copy(capabilities = PlaybackCapabilities(customControls = false))
        assertFalse(controller.toggle())
        assertFalse(controller.seekTo(40L))
        assertFalse(controller.setSpeed(2f))
        assertFalse(controller.retry())
        assertTrue(fake.commands.isEmpty())
        fake.current = fake.current.copy(capabilities = caps)
        assertFalse(controller.setSpeed(Float.NaN))
        assertTrue(fake.commands.isEmpty())
    }

    @Test fun endedReplayAndStaleSessionAndRelease() {
        val fake = Fake()
        val controller = PlaybackController(fake)
        fake.current = fake.current.copy(readiness = PlaybackReadiness.ENDED)
        assertTrue(controller.toggle())
        assertEquals(listOf(PlaybackCommand.Seek(0), PlaybackCommand.Play), fake.commands)
        fake.current = fake.current.copy(identity = identity.copy(sessionId = 8L))
        assertNull(controller.snapshot())
        assertFalse(controller.pause())
        controller.release()
        controller.release()
        assertEquals(1, fake.releases)
        assertFalse(controller.play())
        assertNull(controller.snapshot())
    }

    @Test fun unknownDurationRelativeSeekIsSafe() {
        val fake = Fake()
        val controller = PlaybackController(fake)
        fake.current = fake.current.copy(durationMs = null, positionMs = Long.MAX_VALUE - 2L)
        assertTrue(controller.seekRelative(10L))
        assertEquals(PlaybackCommand.Seek(Long.MAX_VALUE), fake.commands.single())
    }
}
