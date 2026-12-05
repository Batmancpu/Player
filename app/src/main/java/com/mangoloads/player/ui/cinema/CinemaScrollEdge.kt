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
import com.kyant.backdrop.asAndroidRuntimeShader
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.mangoloads.player.ui.glass.backdrop.Backdrop

private val edgeFalloff = Brush.verticalGradient(
    colorStops = Array(9) { step ->
        val t = step / 8f
        (.6f + .4f * t) to Color.Black.copy(alpha = 1f - EaseInOut.transform(t))
    },
)

@Composable
internal fun CinemaScrollEdge(source: Backdrop, enabled: Boolean, opacity: () -> Float, base: Color, modifier: Modifier = Modifier) {
    val density = LocalDensity.current
    val statusHeight = with(density) { WindowInsets.statusBars.getTop(this).toDp() }
    val band = modifier.fillMaxWidth().height(statusHeight + 68.dp)
    if (enabled) {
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
                effects = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        val effect = runCatching {
                            val shader = obtainRuntimeShader("PlayerScrollEdge", spatialBlur)
                            shader.setFloatUniform("dimensions", size.width, size.height)
                            shader.setFloatUniform("radius", 24.dp.toPx())
                            android.graphics.RenderEffect.createRuntimeShaderEffect(
                                shader.asAndroidRuntimeShader(), "page",
                            ).asComposeRenderEffect()
                        }.getOrNull()
                        if (effect != null) renderEffect = effect else blur(24.dp.toPx())
                    } else blur(24.dp.toPx())
                },
                highlight = null,
                shadow = null,
            ),
        ) {}
    } else {
        Canvas(band) {
            val alpha = opacity().coerceIn(0f, 1f)
            drawRect(Brush.verticalGradient(
                0f to base.copy(alpha = alpha * .95f),
                .52f to base.copy(alpha = alpha * .76f),
                1f to Color.Transparent,
            ))
        }
    }
}

private val spatialBlur = """
    uniform shader page;
    uniform float2 dimensions;
    uniform float radius;

    half4 edgeSample(float2 point) {
        return page.eval(clamp(point, float2(0.5), max(float2(0.5), dimensions - 0.5)));
    }

    half4 main(float2 p) {
        float r = radius * (1.0 - smoothstep(0.0, dimensions.y, p.y));
        float2 d = float2(r * 0.42, 0.0);
        float2 q = float2(r * 0.28, r * 0.28);
        return edgeSample(p) * 0.24
            + (edgeSample(p + d.xy) + edgeSample(p - d.xy)
            + edgeSample(p + d.yx) + edgeSample(p - d.yx)) * 0.12
            + (edgeSample(p + q) + edgeSample(p - q)
            + edgeSample(p + float2(-q.x, q.y)) + edgeSample(p + float2(q.x, -q.y))) * 0.07;
    }
""".trimIndent()
