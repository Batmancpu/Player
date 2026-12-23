package com.mangoloads.player.ui.water.core

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import com.mangoloads.player.ui.water.surface.LocalWaterSurfaceRenderer
import com.mangoloads.player.ui.water.surface.SolidSkeletonSurfaceRenderer
import com.mangoloads.player.ui.water.surface.WaterSurfaceRenderer

/**
 * Root theme provider for Water non-glass UI skeleton.
 * Provides semantic colors, typography, appearance flags, and the pluggable
 * [LocalWaterSurfaceRenderer] seam defaulting to [SolidSkeletonSurfaceRenderer].
 */
@Composable
fun WaterTheme(
    colors: WaterColors = waterCinemaDarkColors(),
    dynamicTypeSize: IosDynamicTypeSize? = null,
    appearance: WaterAppearance = WaterAppearance(),
    reduceMotion: Boolean = false,
    surfaceRenderer: WaterSurfaceRenderer = SolidSkeletonSurfaceRenderer,
    content: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    val textStyles = remember(dynamicTypeSize, density) {
        waterTextStyles(dynamicTypeSize = dynamicTypeSize, density = density)
    }

    CompositionLocalProvider(
        LocalWaterColors provides colors,
        LocalWaterTextStyles provides textStyles,
        LocalWaterAppearance provides appearance,
        LocalReduceMotion provides reduceMotion,
        LocalWaterSurfaceRenderer provides surfaceRenderer,
        content = content,
    )
}
