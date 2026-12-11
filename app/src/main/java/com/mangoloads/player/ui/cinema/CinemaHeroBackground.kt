package com.mangoloads.player.ui.cinema

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.mangoloads.player.ui.glass.LocalPlayerAppearance

/** Replaceable background slot; title/logo, input and controls remain outside the source effect. */
@Composable
internal fun CinemaHeroBackground(
    modifier: Modifier = Modifier,
    artwork: @Composable BoxScope.() -> Unit,
) {
    val softening = !LocalPlayerAppearance.current.reduceBlur && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
    Box(modifier) {
        artwork()
        // Optical runout is separate from the limited final-surface fade.
        Box(Modifier.matchParentSize().background(Brush.verticalGradient(
            0f to Color.Black.copy(alpha = .12f),
            .22f to Color.Transparent,
            .54f to Color.Transparent,
            .74f to Color.Black.copy(alpha = if (softening) .16f else .40f),
            .89f to Color.Black.copy(alpha = if (softening) .36f else .62f),
            1f to Color(0xFF1D1D1F),
        )))
    }
}

@Composable
internal fun cinemaHeroForegroundStyle(style: TextStyle): TextStyle {
    val density = LocalDensity.current
    return with(density) {
        style.copy(shadow = Shadow(Color.Black.copy(alpha = .90f), Offset(0f, 1.dp.toPx()), 4.dp.toPx()))
    }
}
