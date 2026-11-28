/*
 * Slider interaction treatment inspired by brrMusic's authored Glass controls.
 * The renderer is vendored from Kyant0/backdrop (Apache-2.0); see THIRD_PARTY_NOTICES.md.
 */
package com.mangoloads.player.ui.glass

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.snap
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SliderColors
import androidx.compose.material3.SliderDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.mangoloads.player.ui.theme.PlayerPalette

/** A clean round idle thumb; restrained source-backed Glass appears only during interaction. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PlayerGlassSliderThumb(
    interactionSource: MutableInteractionSource,
    enabled: Boolean,
) {
    val pressed by interactionSource.collectIsPressedAsState()
    val dragged by interactionSource.collectIsDraggedAsState()
    val focused by interactionSource.collectIsFocusedAsState()
    val active = enabled && (pressed || dragged || focused)
    val reduceMotion = LocalReduceMotion.current
    val thumbSize by animateDpAsState(
        targetValue = if (active) 26.dp else 18.dp,
        animationSpec = if (reduceMotion) snap() else spring(dampingRatio = .68f, stiffness = 700f),
        label = "player_slider_thumb_size",
    )

    if (active) {
        Box(
            Modifier.size(thumbSize).liquidGlassOrFallback(
                shape = CircleShape,
                surfaceTint = Color.White.copy(alpha = .22f),
                fallbackColor = PlayerPalette.textPrimary,
            ),
        )
    } else {
        SliderDefaults.Thumb(
            interactionSource = interactionSource,
            colors = playerSliderColors(),
            enabled = enabled,
            thumbSize = androidx.compose.ui.unit.DpSize(thumbSize, thumbSize),
        )
    }
}

/** Restrained monochrome slider colors keep controls consistent with the dark cinema palette. */
@Composable
internal fun playerSliderColors(): SliderColors = remember {
    SliderColors(
        thumbColor = PlayerPalette.textPrimary,
        activeTrackColor = PlayerPalette.textPrimary,
        activeTickColor = PlayerPalette.background,
        inactiveTrackColor = PlayerPalette.textTertiary,
        inactiveTickColor = PlayerPalette.textPrimary,
        disabledThumbColor = PlayerPalette.textTertiary,
        disabledActiveTrackColor = PlayerPalette.textTertiary,
        disabledActiveTickColor = PlayerPalette.background,
        disabledInactiveTrackColor = PlayerPalette.backgroundRaised,
        disabledInactiveTickColor = PlayerPalette.textTertiary,
    )
}
