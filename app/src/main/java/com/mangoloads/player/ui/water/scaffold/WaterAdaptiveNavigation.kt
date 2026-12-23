package com.mangoloads.player.ui.water.scaffold

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import com.mangoloads.player.ui.water.ui.WaterTabBarStyle

enum class WaterAdaptiveNavigationMode {
    BottomBarPortrait,
    BottomBarHorizontal,
    TopTabs,
}

fun resolveAdaptiveNavigationMode(
    widthDp: Int,
    heightDp: Int,
): WaterAdaptiveNavigationMode = when {
    widthDp > heightDp && heightDp in 1 until 600 -> WaterAdaptiveNavigationMode.BottomBarHorizontal
    widthDp > heightDp && heightDp >= 600 -> WaterAdaptiveNavigationMode.TopTabs
    else -> WaterAdaptiveNavigationMode.BottomBarPortrait
}

fun WaterAdaptiveNavigationMode.toTabBarStyle(): WaterTabBarStyle = when (this) {
    WaterAdaptiveNavigationMode.BottomBarPortrait -> WaterTabBarStyle.Portrait
    WaterAdaptiveNavigationMode.BottomBarHorizontal -> WaterTabBarStyle.Horizontal
    WaterAdaptiveNavigationMode.TopTabs -> WaterTabBarStyle.TopTabs
}

@Composable
fun rememberAdaptiveNavigationMode(): WaterAdaptiveNavigationMode {
    val config = LocalConfiguration.current
    return resolveAdaptiveNavigationMode(config.screenWidthDp, config.screenHeightDp)
}
