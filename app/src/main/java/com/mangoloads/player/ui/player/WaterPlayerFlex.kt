package com.mangoloads.player.ui.player

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback

/**
 * Replicates Water's nativeNavigationFlex spring squash/overshoot feel over LiveVideoGlass
 * without capturing the video surface into a Compose layerBackdrop.
 */
internal fun Modifier.waterPlayerFlex(
    reduceMotion: Boolean = false,
    hapticOnPress: Boolean = true,
): Modifier = composed {
    if (reduceMotion) return@composed this
    val haptics = LocalHapticFeedback.current
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = if (pressed) {
            spring(dampingRatio = 0.625f, stiffness = 560f)
        } else {
            spring(dampingRatio = 0.42f, stiffness = 340f)
        },
        label = "waterPlayerFlexScale",
    )
    this
        .pointerInput(hapticOnPress) {
            awaitEachGesture {
                awaitFirstDown(requireUnconsumed = false)
                pressed = true
                if (hapticOnPress) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
                waitForUpOrCancellation()
                pressed = false
            }
        }
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
}
