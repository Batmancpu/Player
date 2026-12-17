package com.mangoloads.player.ui.cinema

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.unit.Velocity
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class SettingsSheetMotionTest {
    private fun sheet() = SettingsSheetMotion(true).apply { height = 1000f }

    @Test fun shortPullCannotDismissEvenWithHighVelocity() {
        val motion = sheet()
        motion.move(12f)
        assertFalse(motion.release(2000f, 24f, 900f))
        assertFalse(motion.release(2000f, 24f, 900f))
        assertEquals(1, motion.releaseCount)
    }

    @Test fun distanceOrDeliberateFlickDismisses() {
        val slow = sheet()
        slow.move(310f)
        assertTrue(slow.release(0f, 24f, 900f))
        val fast = sheet()
        fast.move(40f)
        assertTrue(fast.release(1000f, 24f, 900f))
    }

    @Test fun onlyUnconsumedPullMovesSheetAndReversalReturnsExcessToList() = runBlocking {
        val motion = sheet()
        val scroll = SettingsSheetScroll(motion, { true }) { motion.release(it, 24f, 900f) }
        val user = NestedScrollSource.UserInput
        assertEquals(Offset.Zero, scroll.onPostScroll(Offset(0f, 80f), Offset.Zero, user))
        assertEquals(Offset.Zero, scroll.onPostScroll(Offset.Zero, Offset(0f, 80f), NestedScrollSource.SideEffect))
        assertEquals(80f, scroll.onPostScroll(Offset.Zero, Offset(4f, 80f), user).y, .001f)
        assertEquals(-80f, scroll.onPreScroll(Offset(0f, -120f), user).y, .001f)
        assertEquals(Velocity.Zero, scroll.onPreFling(Velocity(0f, -500f)))
        assertFalse(motion.dragging)
        assertEquals(0f, motion.offset, 0f)
    }

    @Test fun reducedMotionSettlesWithoutAFrameClock() = runBlocking {
        val motion = sheet()
        motion.move(175f)
        motion.release(0f, 24f, 900f)
        motion.settle(open = true, reduced = true)
        assertEquals(0f, motion.offset, 0f)
        motion.settle(open = false, reduced = true)
        assertEquals(1f, motion.offset, 0f)
    }
}
