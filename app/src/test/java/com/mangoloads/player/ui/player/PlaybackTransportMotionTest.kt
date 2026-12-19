package com.mangoloads.player.ui.player

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import org.junit.Assert.*
import org.junit.Test

class PlaybackTransportMotionTest {
    private val snapshot = PlaybackSnapshot(
        PlaybackIdentity(1, "fixture", "Fixture"), positionMs = 67_000, durationMs = 100_000,
        capabilities = PlaybackCapabilities(seek = true),
    )

    @Test fun fixedSkipsClampWithoutChangingPlaybackIntent() {
        assertEquals(77_000L, fixedSkipTarget(snapshot, 1))
        assertEquals(57_000L, fixedSkipTarget(snapshot, -1))
        assertEquals(0L, fixedSkipTarget(snapshot.copy(positionMs = 3_000), -1))
        assertEquals(100_000L, fixedSkipTarget(snapshot.copy(positionMs = 97_000), 1))
        assertNull(fixedSkipTarget(snapshot.copy(positionMs = 0), -1))
        assertNull(fixedSkipTarget(snapshot.copy(durationMs = null), 1))
        assertNull(fixedSkipTarget(snapshot.copy(capabilities = PlaybackCapabilities()), 1))
    }

    @Test fun scanAdvancesFromAcceptedTargetAndStopsAtBoundary() {
        val scan = RelativeSeekSequence(1)
        assertEquals(69_000L, scan.next(snapshot, 500))
        scan.accepted(69_000)
        assertEquals(74_000L, scan.next(snapshot, 1_500))
        scan.accepted(99_000)
        assertEquals(100_000L, scan.next(snapshot, 2_000))
        scan.accepted(100_000)
        assertNull(scan.next(snapshot, 2_250))
    }

    @Test fun lensTravelIsBoundedAndRestIsExact() {
        val rest = transportLensPose(32f, null)
        assertEquals(Offset.Zero, rest.travel)
        assertEquals(1f, rest.parallel)
        val hold = transportLensPose(32f, Offset.Zero)
        assertEquals(1.14f, hold.parallel)
        val drag = transportLensPose(32f, Offset(300f, 400f))
        assertTrue(drag.travel.getDistance() <= 10.25f)
        assertTrue(drag.parallel > drag.perpendicular)
    }

    @Test fun menuShellReturnsToItsAnchors() {
        val source = Rect(600f, 400f, 720f, 448f)
        val target = Rect(460f, 180f, 720f, 390f)
        assertEquals(source, playerMenuShell(source, target, 0f))
        assertEquals(target, playerMenuShell(source, target, 1f))
        val lens = playerMenuShell(source, target, .36f)
        assertEquals(lens.width, lens.height, .01f)
    }
}
