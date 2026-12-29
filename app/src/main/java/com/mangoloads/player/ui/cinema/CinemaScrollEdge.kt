package com.mangoloads.player.ui.cinema

import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.statusBars
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.mangoloads.player.ui.glass.GlassAdjustment
import com.mangoloads.player.ui.glass.LocalPlayerAppearance
import io.github.neoruaa.glasmio.glass.progressiveBlurBackdrop
import io.github.neoruaa.glasmio.glass.render.Backdrop

@Composable
internal fun CinemaScrollEdge(
    source: Backdrop,
    enabled: Boolean,
    opacity: () -> Float,
    base: Color,
    modifier: Modifier = Modifier,
    extentFraction: Float = 0.5f,
    fixedExtentDp: Float? = null,
) {
    val density = LocalDensity.current
    val statusHeight = with(density) { WindowInsets.statusBars.getTop(this).toDp() }
    val strength = LocalPlayerAppearance.current[GlassAdjustment.BLUR]
    val band = modifier
        .fillMaxWidth()
        .height((fixedExtentDp ?: progressiveEdgeExtentDp(statusHeight.value, extentFraction)).dp)
    if (enabled && strength > 0f) {
        Box(
            band.progressiveBlurBackdrop(
                backdrop = source,
                active = true,
                alpha = { opacity().coerceIn(0f, 1f) },
                maxRadius = (10f * strength).dp,
            ),
        )
    }
    // Text contrast remains available when optical blur is disabled or unsupported.
    Canvas(band) {
        val alpha = opacity().coerceIn(0f, 1f)
        if (alpha <= 0.001f) return@Canvas
        drawRect(
            Brush.verticalGradient(
                0f to base.copy(alpha = alpha * 0.075f),
                0.55f to base.copy(alpha = alpha * 0.025f),
                1f to Color.Transparent,
            ),
        )
    }
}

/** Contrast is confined to the actual system status inset, not part of either lens. */
@Composable
internal fun CinemaStatusGlyphContrast(opacity: () -> Float, modifier: Modifier = Modifier, maxAlpha: Float = .52f) {
    val statusHeight = with(LocalDensity.current) { WindowInsets.statusBars.getTop(this).toDp() }
    Canvas(modifier.fillMaxWidth().height(statusHeight)) {
        val alpha = opacity().coerceIn(0f, 1f) * maxAlpha.coerceIn(0f, 1f)
        if (alpha <= 0.001f) return@Canvas
        drawRect(Brush.verticalGradient(0f to Color.Black.copy(alpha = alpha),
            .35f to Color.Black.copy(alpha = alpha * .5f), 1f to Color.Transparent))
    }
}

/** Blur only the artwork layer. Cached graphics layers and masks avoid per-frame allocations. */
@Composable
internal fun Modifier.cinemaArtworkRunout(enabled: Boolean): Modifier {
    if (!enabled || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return this
    val density = LocalDensity.current
    val source = androidx.compose.ui.graphics.rememberGraphicsLayer()
    val soft = androidx.compose.ui.graphics.rememberGraphicsLayer()
    val softer = androidx.compose.ui.graphics.rememberGraphicsLayer()
    val layerPaint = androidx.compose.runtime.remember { androidx.compose.ui.graphics.Paint() }
    val effects = androidx.compose.runtime.remember(density) {
        with(density) {
            listOf(8.dp.toPx(), 16.dp.toPx()).map { radius ->
                android.graphics.RenderEffect.createBlurEffect(radius, radius, android.graphics.Shader.TileMode.CLAMP)
                    .asComposeRenderEffect()
            }
        }
    }
    val maskCache = androidx.compose.runtime.remember {
        object {
            var width = -1f
            var height = -1f
            var bounds = androidx.compose.ui.geometry.Rect.Zero
            var softBrush: Brush? = null
            var softerBrush: Brush? = null
            fun feather(start: Float, end: Float): Brush = Brush.verticalGradient(
                0f to Color.Transparent, start to Color.Transparent,
                (start + (end - start) * .25f) to Color.White.copy(alpha = .15625f),
                (start + (end - start) * .5f) to Color.White.copy(alpha = .5f),
                (start + (end - start) * .75f) to Color.White.copy(alpha = .84375f),
                end to Color.White, 1f to Color.White,
            )
            fun ensure(w: Float, h: Float) {
                if (w == width && h == height && softBrush != null && softerBrush != null) return
                width = w
                height = h
                bounds = androidx.compose.ui.geometry.Rect(0f, 0f, w, h)
                softBrush = feather(.35f, .68f)
                softerBrush = feather(.68f, .98f)
            }
            fun brushFor(start: Float, end: Float): Brush =
                if (start == .35f && end == .68f) softBrush!! else softerBrush!!
        }
    }
    return drawWithContent {
        if (size.width <= 0f || size.height <= 0f) {
            this@drawWithContent.drawContent()
            return@drawWithContent
        }
        source.record { this@drawWithContent.drawContent() }
        if (soft.renderEffect != effects[0]) soft.renderEffect = effects[0]
        if (softer.renderEffect != effects[1]) softer.renderEffect = effects[1]
        soft.record { drawLayer(source) }
        softer.record { drawLayer(source) }
        drawLayer(source)
        maskCache.ensure(size.width, size.height)
        val canvas = drawContext.canvas
        fun overlay(layer: androidx.compose.ui.graphics.layer.GraphicsLayer, start: Float, end: Float) {
            canvas.saveLayer(maskCache.bounds, layerPaint)
            drawLayer(layer)
            drawRect(maskCache.brushFor(start, end), blendMode = BlendMode.DstIn)
            canvas.restore()
        }
        overlay(soft, .35f, .68f)
        overlay(softer, .68f, .98f)
    }
}
