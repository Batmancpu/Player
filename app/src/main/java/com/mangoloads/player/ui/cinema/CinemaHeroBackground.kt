package com.mangoloads.player.ui.cinema

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.mangoloads.player.ui.glass.LocalPlayerAppearance

private val CinemaDarkCanvas = Color(0xFF19181B)

internal fun cinemaCanvasColor(amoled: Boolean): Color = if (amoled) Color.Black else CinemaDarkCanvas

/** Replaceable background slot; title/logo, input and controls remain outside the source effect. */
@Composable
internal fun CinemaHeroBackground(
    modifier: Modifier = Modifier,
    cleanFooter: Boolean = false,
    artwork: @Composable BoxScope.() -> Unit,
) {
    val appearance = LocalPlayerAppearance.current
    val canvas = cinemaCanvasColor(appearance.amoledBackgrounds)
    val softening = !appearance.reduceBlur && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
    val runoutFade = remember(softening, canvas, cleanFooter) {
        // Preserve the upper source; system chrome and titles have their own local
        // contrast. Match the actual page color, including optional true black.
        if (cleanFooter) Brush.verticalGradient(
            0f to Color.Transparent,
            .55f to Color.Transparent,
            .78f to canvas.copy(alpha = .25f),
            .94f to canvas.copy(alpha = .72f),
            1f to canvas,
        ) else Brush.verticalGradient(
            0f to canvas.copy(alpha = 0f),
            .52f to canvas.copy(alpha = 0f),
            .76f to canvas.copy(alpha = if (softening) .14f else .32f),
            .89f to canvas.copy(alpha = if (softening) .44f else .60f),
            .985f to canvas,
            1f to canvas,
        )
    }
    Box(modifier) {
        artwork()
        // Optical source runout is a separate layer; this is just its join to the page.
        Box(Modifier.matchParentSize().background(runoutFade))
    }
}

@Composable
internal fun cinemaHeroForegroundStyle(style: TextStyle): TextStyle {
    val density = LocalDensity.current
    return with(density) {
        style.copy(shadow = Shadow(Color.Black.copy(alpha = .90f), Offset(0f, 1.dp.toPx()), 4.dp.toPx()))
    }
}
