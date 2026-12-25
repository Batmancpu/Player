package com.mangoloads.player.ui.cinema

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Test

class RatingColorRuleTest {
    @Test
    fun allRatingsStayWhiteAllAlong() {
        assertEquals(Color.White, seriesRatingScoreColor(9.2, isSeries = true))
        assertEquals(Color.White, seriesRatingScoreColor(8.6, isSeries = true))
        assertEquals(Color.White, seriesRatingScoreColor(8.5, isSeries = true))
        assertEquals(Color.White, seriesRatingScoreColor(7.4, isSeries = true))
        assertEquals(Color.White, seriesRatingScoreColor(9.1, isSeries = false))
    }
}
