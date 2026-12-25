package com.mangoloads.player.ui.cinema

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Test

class RatingColorRuleTest {
    @Test
    fun seriesRatingStrictlyAbove8_5IsGreen() {
        assertEquals(Color(0xFF34C759), seriesRatingScoreColor(8.6, isSeries = true))
        assertEquals(Color(0xFF34C759), seriesRatingScoreColor(9.2, isSeries = true))
    }

    @Test
    fun seriesRatingAt8_5StaysDefault() {
        val default = Color(0xFFE0E0E0)
        assertEquals(default, seriesRatingScoreColor(8.5, isSeries = true, defaultColor = default))
    }

    @Test
    fun seriesRatingAt7_5StaysDefault() {
        val default = Color(0xFFE0E0E0)
        assertEquals(default, seriesRatingScoreColor(7.5, isSeries = true, defaultColor = default))
    }

    @Test
    fun seriesRatingStrictlyBelow7_5IsWhite() {
        val default = Color(0xFFE0E0E0)
        assertEquals(Color.White, seriesRatingScoreColor(7.4, isSeries = true, defaultColor = default))
        assertEquals(Color.White, seriesRatingScoreColor(6.0, isSeries = true, defaultColor = default))
    }

    @Test
    fun movieRatingAlwaysStaysDefault() {
        val default = Color(0xFFE0E0E0)
        assertEquals(default, seriesRatingScoreColor(9.1, isSeries = false, defaultColor = default))
        assertEquals(default, seriesRatingScoreColor(6.5, isSeries = false, defaultColor = default))
    }
}
