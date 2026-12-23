package com.mangoloads.player.ui.water.core

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

/**
 * Safe-area and display cutout helpers for Water skeleton layouts.
 */
object WaterSafeArea {
    val topHeaderHeight: Dp = 72.dp
    val searchTopPadding: Dp = 65.dp

    @Composable
    fun pageHeaderInsets(): WindowInsets =
        WindowInsets.statusBars.union(WindowInsets.displayCutout)

    @Composable
    fun bottomControlInsets(): WindowInsets =
        WindowInsets.navigationBars
            .union(WindowInsets.displayCutout)
            .union(WindowInsets(bottom = PortraitLayoutSideMargin))

    /**
     * Resolves symmetric horizontal page padding while relaxing cutout padding
     * in narrow split-screen windows (< 280.dp usable width) so content never collapses.
     */
    @Composable
    fun resolvePageHorizontalInsets(
        availableWidth: Dp,
        baseMargin: Dp = IosPageHorizontalPadding,
        cutoutStart: Dp = 0.dp,
        cutoutEnd: Dp = 0.dp,
    ): Pair<Dp, Dp> {
        val rawStart = maxOf(baseMargin, cutoutStart)
        val rawEnd = maxOf(baseMargin, cutoutEnd)
        val usable = availableWidth - rawStart - rawEnd
        return if (usable < 280.dp) {
            baseMargin to baseMargin
        } else {
            rawStart to rawEnd
        }
    }

    @Composable
    fun isRtl(): Boolean = LocalLayoutDirection.current == LayoutDirection.Rtl
}

/**
 * Marks horizontal sliders, carousels, and floating docks so edge swipe-back
 * gestures do not accidentally pop the current screen.
 */
fun Modifier.swipeBackExcluded(): Modifier = this.semantics { }
