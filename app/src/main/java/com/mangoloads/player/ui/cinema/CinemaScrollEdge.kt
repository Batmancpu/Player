/*
 * Scroll-edge proportions adapted from brrMusic TopFadeBlur.kt (GPL-3.0).
 */
package com.mangoloads.player.ui.cinema

import android.os.Build
import androidx.compose.animation.core.EaseInOut
import androidx.compose.foundation.Canvas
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
internal fun CinemaScrollEdge(source: Backdrop, enabled: Boolean, opacity: () -> Float, base: Color, modifier: Modifier = Modifier, extentFraction: Float = .5f, fixedExtentDp: Float? = null) {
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
    // Text contrast remains available when optical blur is disabled or unsupported.
    Canvas(band) {
        val alpha = opacity().coerceIn(0f, 1f)
        drawRect(Brush.verticalGradient(
            0f to base.copy(alpha = alpha * .82f),
            .55f to base.copy(alpha = alpha * .42f),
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

/** The hero's existing artwork layer is the shader input. No second image or page capture. */
@Composable
internal fun Modifier.cinemaArtworkRunout(enabled: Boolean): Modifier {
    if (!enabled || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return this
    val radius = with(LocalDensity.current) { 46.dp.toPx() }
    val effect = androidx.compose.runtime.remember(radius) { ArtworkRunoutEffect(radius) }
    return graphicsLayer {
        renderEffect = if (size.width > 0f && size.height > 0f) effect.at(size) else null
    }
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private class ArtworkRunoutEffect(private val radius: Float) {
    private var size = androidx.compose.ui.geometry.Size.Zero
    private var effect: androidx.compose.ui.graphics.RenderEffect? = null

    fun at(dimensions: androidx.compose.ui.geometry.Size): androidx.compose.ui.graphics.RenderEffect? {
        if (size != dimensions) {
            size = dimensions
            effect = runCatching {
                val shader = android.graphics.RuntimeShader(spatialBlur)
                shader.setFloatUniform("dimensions", size.width, size.height)
                shader.setFloatUniform("radius", radius)
                shader.setFloatUniform("bottom", 1f)
                android.graphics.RenderEffect.createRuntimeShaderEffect(shader, "page").asComposeRenderEffect()
            }.getOrNull()
        }
        return effect
    }
}

private val spatialBlur = """
    uniform shader page;
    uniform float2 dimensions;
    uniform float radius;
    uniform float bottom;

    half4 edgeSample(float2 point) {
        return page.eval(clamp(point, float2(0.5), max(float2(0.5), dimensions - 0.5)));
    }

    half4 main(float2 p) {
        float edge = p.y / max(1.0, dimensions.y);
        float strength = bottom > 0.5 ? smoothstep(0.35, 0.94, edge) : 1.0 - smoothstep(0.0, 1.0, edge);
        float r = radius * strength;
        if (r < 0.5) return edgeSample(p);
        float2 d = float2(r * 0.11, 0.0);
        float2 f = float2(r * 0.49, 0.0);
        float2 q = float2(r * 0.23, r * 0.23);
        float2 k = float2(r * 0.35, r * 0.35);
        // Seventeen positive taps, staggered radii avoid the original repeated-stripe resonance.
        // The total weight is one, preserving constant source color.
        return edgeSample(p) * 0.12
            + (edgeSample(p + d.xy) + edgeSample(p - d.xy)
            + edgeSample(p + d.yx) + edgeSample(p - d.yx)) * 0.08
            + (edgeSample(p + f.xy) + edgeSample(p - f.xy)
            + edgeSample(p + f.yx) + edgeSample(p - f.yx)) * 0.04
            + (edgeSample(p + q) + edgeSample(p - q)
            + edgeSample(p + float2(-q.x, q.y)) + edgeSample(p + float2(q.x, -q.y))) * 0.07
            + (edgeSample(p + k) + edgeSample(p - k)
            + edgeSample(p + float2(-k.x, k.y)) + edgeSample(p + float2(k.x, -k.y))) * 0.03;
    }
""".trimIndent()
