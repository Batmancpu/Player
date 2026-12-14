package com.mangoloads.player.ui.player

import org.junit.Assert.assertEquals
import org.junit.Test

class WatchTimelinePositionTest {
    @Test fun boundedDecoderTailDoesNotCreateExtraCoverageOrInvalidateNaturalEnd() {
        assertEquals(4_000L, archivePositionInTimeline(4_005L, 4_000L))
        assertEquals(4_000L, archivePositionInTimeline(4_009L, 4_000L))
        assertEquals(3_999L, archivePositionInTimeline(3_999L, 4_000L))
        assertEquals(4_101L, archivePositionInTimeline(4_101L, 4_000L))
        assertEquals(4_005L, archivePositionInTimeline(4_005L, -9223372036854775807L))
    }
}
