package com.mangoloads.player.ui.cinema

import org.junit.Assert.*
import org.junit.Test

class CinemaDockDirectionTest {
    @Test fun shortMovesAndReversalsUseActualConsumedDistance() {
        val motion = CinemaDockDirection(28f, 36f)
        assertNull(motion.consume(-13f, false, false))
        assertNull(motion.consume(1f, false, false))
        assertNull(motion.consume(-27f, false, false))
        assertEquals(true, motion.consume(-1f, false, false))
        assertNull(motion.consume(-300f, true, false))
        assertNull(motion.consume(35f, true, false))
        assertEquals(false, motion.consume(1f, true, false))
        assertNull(motion.consume(200f, false, false))
        assertEquals(true, motion.consume(-28f, false, false))
    }

    @Test fun noConsumedMovementDoesNotCollapseOrRestore() {
        val motion = CinemaDockDirection(28f, 36f)
        repeat(100) {
            assertNull(motion.consume(0f, false, true))
            assertNull(motion.consume(0f, true, false))
            assertNull(motion.consume(Float.NaN, true, true))
        }
        assertNull(motion.consume(-8f, false, false))
        assertNull(motion.consume(0f, false, false))
        assertNull(motion.consume(-19f, false, false))
        assertEquals(true, motion.consume(-1f, false, false))
        assertEquals(false, motion.consume(3f, true, true))
    }

    @Test fun routeResetAndTargetChangesDiscardOldAccumulation() {
        val motion = CinemaDockDirection(28f, 36f)
        assertNull(motion.consume(-27f, false, false))
        motion.reset()
        assertNull(motion.consume(-1f, false, false))
        assertNull(motion.consume(35f, true, false))
        assertNull(motion.consume(-1f, true, false))
        assertNull(motion.consume(35f, true, false))
        assertEquals(false, motion.consume(1f, true, false))
        assertNull(motion.consume(-27f, false, false))
        assertEquals(true, motion.consume(-1f, false, false))
    }
}
