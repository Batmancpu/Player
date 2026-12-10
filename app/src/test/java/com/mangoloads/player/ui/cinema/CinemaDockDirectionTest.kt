package com.mangoloads.player.ui.cinema

import org.junit.Assert.*
import org.junit.Test

class CinemaDockDirectionTest {
    @Test fun collapseUsesActualConsumedDistanceAndResetsOnReversal() {
        val motion = CinemaDockDirection(28f)
        assertNull(motion.consume(-13f, false, false))
        assertNull(motion.consume(1f, false, false))
        assertNull(motion.consume(-27f, false, false))
        assertEquals(true, motion.consume(-1f, false, false))
        assertNull(motion.consume(-300f, true, false))
        assertNull(motion.consume(35f, true, false))
        assertNull(motion.consume(1f, true, false))
        assertNull(motion.consume(900f, true, false))
        assertEquals(false, motion.consume(3f, true, true))
        assertEquals(true, motion.consume(-28f, false, false))
    }

    @Test fun noConsumedMovementDoesNotCollapseButActualTopRestores() {
        val motion = CinemaDockDirection(28f)
        repeat(100) {
            assertNull(motion.consume(0f, false, true))
            assertNull(motion.consume(0f, true, false))
            assertNull(motion.consume(Float.NaN, true, true))
        }
        assertNull(motion.consume(-8f, false, false))
        assertNull(motion.consume(0f, false, false))
        assertNull(motion.consume(-19f, false, false))
        assertEquals(true, motion.consume(-1f, false, false))
        assertEquals(false, motion.consume(0f, true, true))
    }

    @Test fun repeatedReversalsAndRouteResetCannotExpandAwayFromTop() {
        val motion = CinemaDockDirection(28f)
        assertNull(motion.consume(-27f, false, false))
        motion.reset()
        assertNull(motion.consume(-1f, false, false))
        repeat(100) {
            assertNull(motion.consume(35f, true, false))
            assertNull(motion.consume(-1f, true, false))
            assertNull(motion.consume(1000f, true, false))
        }
        assertEquals(false, motion.consume(1f, true, true))
        assertNull(motion.consume(-27f, false, false))
        assertEquals(true, motion.consume(-1f, false, false))
    }

    @Test fun exactTopDiscardsSubthresholdDistance() {
        val motion = CinemaDockDirection(28f)
        assertNull(motion.consume(-27f, false, false))
        assertNull(motion.consume(27f, false, true))
        assertNull(motion.consume(-1f, false, false))
        assertEquals(true, motion.consume(-27f, false, false))
    }
}
