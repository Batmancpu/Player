/*
 * Scroll-edge proportions adapted from brrMusic TopFadeBlur.kt (GPL-3.0).
 */
package com.mangoloads.player.ui.cinema

import android.os.Build
import androidx.compose.animation.core.EaseInOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import io.github.batmancpu.mangoglass.EdgePose
import io.github.batmancpu.mangoglass.compose.glassEdge
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.statusBars
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.annotation.RequiresApi
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.mangoloads.player.ui.glass.backdrop.Backdrop
import com.mangoloads.player.ui.glass.GlassAdjustment
import com.mangoloads.player.ui.glass.LocalPlayerAppearance

private val edgeFalloff = Brush.verticalGradient(
    colorStops = Array(9) { step ->
        val t = step / 8f
        t to Color.Black.copy(alpha = 1f - EaseInOut.transform(t))
    },
)

@Composable
internal fun CinemaScrollEdge(source: Backdrop, enabled: Boolean, opacity: () -> Float, base: Color, modifier: Modifier = Modifier, extentFraction: Float = .5f, fixedExtentDp: Float? = null, residual: EdgePose? = null) {
    val density = LocalDensity.current
    val statusHeight = with(density) { WindowInsets.statusBars.getTop(this).toDp() }
    val strength = LocalPlayerAppearance.current[GlassAdjustment.BLUR]
    val band = modifier.fillMaxWidth().height((fixedExtentDp ?: progressiveEdgeExtentDp(statusHeight.value, extentFraction)).dp)
    if (enabled && strength > 0f) {
        // Record only the top strip. Blend it into the sharp page over the runout.
        Canvas(
            band.graphicsLayer {
                alpha = opacity().coerceIn(0f, 1f)
                compositingStrategy = CompositingStrategy.Offscreen
            }.drawWithContent {
                drawContent()
                drawRect(edgeFalloff, blendMode = BlendMode.DstIn)
            }.drawBackdrop(
                backdrop = source,
                shape = { RectangleShape },
                effects = { blur(11.dp.toPx() * strength) },
                highlight = null,
                shadow = null,
            ),
        ) {}
    }
    if (residual != null && residual.strength != 0f) {
        val bandPx=with(density) { (fixedExtentDp ?: progressiveEdgeExtentDp(statusHeight.value, extentFraction)).dp.toPx() }
        Box(band.glassEdge(residual,bandPx,residual.strength < 0f,base))
    }
    // Text contrast remains available when optical blur is disabled or unsupported.
    Canvas(band) {
        val alpha = opacity().coerceIn(0f, 1f)
        drawRect(Brush.verticalGradient(
            0f to base.copy(alpha = alpha * .075f),
            .55f to base.copy(alpha = alpha * .025f),
            1f to Color.Transparent,
        ))
    }
}

/** Contrast is confined to the actual system status inset, not part of either lens. */
@Composable
internal fun CinemaStatusGlyphContrast(opacity: () -> Float, modifier: Modifier = Modifier, maxAlpha: Float = .52f) {
    val statusHeight = with(LocalDensity.current) { WindowInsets.statusBars.getTop(this).toDp() }
    Canvas(modifier.fillMaxWidth().height(statusHeight)) {
        val alpha = opacity().coerceIn(0f, 1f) * maxAlpha.coerceIn(0f, 1f)
        drawRect(Brush.verticalGradient(0f to Color.Black.copy(alpha = alpha),
            .35f to Color.Black.copy(alpha = alpha * .5f), 1f to Color.Transparent))
    }
}

/** Blur only the artwork layer. Cached graphics layers share one recorded source. */
@Composable
internal fun Modifier.cinemaArtworkRunout(enabled: Boolean): Modifier {
    if (!enabled || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return this
    val density = LocalDensity.current
    val source = androidx.compose.ui.graphics.rememberGraphicsLayer()
    val soft = androidx.compose.ui.graphics.rememberGraphicsLayer()
    val softer = androidx.compose.ui.graphics.rememberGraphicsLayer()
    val effects = androidx.compose.runtime.remember(density) {
        with(density) {
            listOf(8.dp.toPx(), 16.dp.toPx()).map { radius ->
                android.graphics.RenderEffect.createBlurEffect(radius, radius, android.graphics.Shader.TileMode.CLAMP)
                    .asComposeRenderEffect()
            }
        }
    }
    return drawWithContent {
        source.record { this@drawWithContent.drawContent() }
        soft.renderEffect = effects[0]
        softer.renderEffect = effects[1]
        soft.record { drawLayer(source) }
        softer.record { drawLayer(source) }
        drawLayer(source)
        if (size.height > 0f) {
            fun overlay(layer: androidx.compose.ui.graphics.layer.GraphicsLayer, start: Float, end: Float) {
                val canvas = drawContext.canvas
                canvas.saveLayer(androidx.compose.ui.geometry.Rect(0f, 0f, size.width, size.height), androidx.compose.ui.graphics.Paint())
                drawLayer(layer)
                drawRect(Brush.verticalGradient(
                    0f to Color.Transparent, start to Color.Transparent,
                    (start + (end - start) * .25f) to Color.White.copy(alpha = .15625f),
                    (start + (end - start) * .5f) to Color.White.copy(alpha = .5f),
                    (start + (end - start) * .75f) to Color.White.copy(alpha = .84375f),
                    end to Color.White, 1f to Color.White,
                ), blendMode = BlendMode.DstIn)
                canvas.restore()
            }
            overlay(soft, .35f, .68f)
            overlay(softer, .68f, .98f)
        }
    }
}
