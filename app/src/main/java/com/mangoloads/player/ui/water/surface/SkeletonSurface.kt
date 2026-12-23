package com.mangoloads.player.ui.water.surface

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.mangoloads.player.ui.water.core.LocalReduceMotion
import com.mangoloads.player.ui.water.core.LocalWaterColors

enum class WaterSurfaceStyle { Regular, Navigation, Clear }
enum class WaterEmphasis { Regular, Prominent }
enum class WaterToolbarActionStyle { Merged, Separated }

@Immutable
data class WaterSurfaceSpec(
    val shape: Shape,
    val style: WaterSurfaceStyle = WaterSurfaceStyle.Regular,
    val emphasis: WaterEmphasis = WaterEmphasis.Regular,
    val enabled: Boolean = true,
    val overrideContainerColor: Color? = null,
    val alphaMultiplier: Float = 1f,
)

fun interface WaterSurfaceRenderer {
    @Composable
    fun Render(
        spec: WaterSurfaceSpec,
        modifier: Modifier,
        onClick: (() -> Unit)?,
        onLongClick: (() -> Unit)?,
        content: @Composable BoxScope.() -> Unit,
    )
}

val LocalWaterSurfaceRenderer = staticCompositionLocalOf<WaterSurfaceRenderer> {
    SolidSkeletonSurfaceRenderer
}

/**
 * Default non-glass skeleton surface renderer.
 * Draws flat/translucent solid surfaces with hairline borders and subtle press feedback.
 * Zero blur, shaders, RenderEffect, backdrop capture, refraction, or liquid blob morphs.
 */
object SolidSkeletonSurfaceRenderer : WaterSurfaceRenderer {
    @OptIn(ExperimentalFoundationApi::class)
    @Composable
    override fun Render(
        spec: WaterSurfaceSpec,
        modifier: Modifier,
        onClick: (() -> Unit)?,
        onLongClick: (() -> Unit)?,
        content: @Composable BoxScope.() -> Unit,
    ) {
        val colors = LocalWaterColors.current
        val reduceMotion = LocalReduceMotion.current
        val isInteractive = spec.enabled && (onClick != null || onLongClick != null)
        val interactionSource = remember { MutableInteractionSource() }
        val isPressed by interactionSource.collectIsPressedAsState()

        val pressScale by animateFloatAsState(
            targetValue = if (isPressed && isInteractive && !reduceMotion) 0.97f else 1f,
            animationSpec = if (reduceMotion) snap() else spring(dampingRatio = 0.85f, stiffness = 420f),
            label = "waterSurfacePressScale",
        )
        val pressAlpha = if (isPressed && isInteractive) 0.88f else 1f
        val effectiveAlpha = (if (spec.enabled) 1f else 0.45f) * spec.alphaMultiplier * pressAlpha

        val containerColor = spec.overrideContainerColor ?: when {
            spec.emphasis == WaterEmphasis.Prominent -> colors.prominentContainer.copy(alpha = 1f)
            spec.style == WaterSurfaceStyle.Navigation -> colors.elevatedBackground.copy(alpha = 0.92f)
            spec.style == WaterSurfaceStyle.Regular -> colors.elevatedBackground.copy(alpha = 0.96f)
            spec.style == WaterSurfaceStyle.Clear -> Color.Transparent
            else -> colors.elevatedBackground.copy(alpha = 0.96f)
        }

        val borderStroke: BorderStroke? = when {
            spec.emphasis == WaterEmphasis.Prominent -> null
            spec.style == WaterSurfaceStyle.Navigation -> BorderStroke(0.5.dp, colors.subtleStroke)
            spec.style == WaterSurfaceStyle.Regular -> BorderStroke(0.5.dp, colors.separator)
            spec.style == WaterSurfaceStyle.Clear && isInteractive -> BorderStroke(0.5.dp, colors.subtleStroke)
            else -> null
        }

        val clickModifier = if (onClick != null || onLongClick != null) {
            Modifier.combinedClickable(
                enabled = spec.enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = { onClick?.invoke() },
                onLongClick = onLongClick,
            )
        } else {
            Modifier
        }

        Box(
            modifier = modifier
                .graphicsLayer {
                    scaleX = pressScale
                    scaleY = pressScale
                }
                .alpha(effectiveAlpha)
                .clip(spec.shape)
                .background(containerColor, spec.shape)
                .then(
                    if (borderStroke != null) {
                        Modifier.border(borderStroke, spec.shape)
                    } else {
                        Modifier
                    }
                )
                .then(clickModifier),
            content = content,
        )
    }
}
