package com.mangoloads.player.ui.player

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp

/** Sample only the actual video view inside this layer; no poster, text, or window pixels. */
@Composable
internal fun Modifier.ownedTrailerRunout(enabled: Boolean, aspect: Float): Modifier {
    if (!enabled || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || !aspect.isFinite() || aspect <= 0f) return this
    val blurRadiusPx = with(LocalDensity.current) { 34.dp.toPx() }
    val runtime = remember(aspect, blurRadiusPx) { OwnedTrailerRunoutEffect(aspect, blurRadiusPx) }
    return graphicsLayer {
        renderEffect = runtime.effect(width = size.width, height = size.height)
    }
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private class OwnedTrailerRunoutEffect(private val aspect: Float, private val maxBlur: Float) {
    private var width = -1f
    private var height = -1f
    private var previous: RenderEffect? = null

    fun effect(width: Float, height: Float): RenderEffect? {
        if (!width.isFinite() || !height.isFinite() || width < 4f || height < 4f) return null
        // Use the same fit as the AndroidView. Do not sample outside that child.
        val videoWidth = minOf(width, height * aspect)
        val videoHeight = videoWidth / aspect
        if (videoWidth < 4f || videoHeight < 4f || height - videoHeight < 8f) return null
        if (this.width == width && this.height == height) return previous
        this.width = width
        this.height = height
        previous = runCatching {
            val shader = android.graphics.RuntimeShader(ownedRunoutSource)
            shader.setFloatUniform("bounds", width, height, videoWidth, videoHeight)
            shader.setFloatUniform("maxBlur", minOf(maxBlur, videoHeight * .19f, videoWidth * .18f))
            android.graphics.RenderEffect.createRuntimeShaderEffect(shader, "videoLayer").asComposeRenderEffect()
        }.getOrNull()
        return previous
    }
}

private val ownedRunoutSource = """
    uniform shader videoLayer;
    uniform float4 bounds;
    uniform float maxBlur;

    half4 video(float2 xy) {
        float left = (bounds.x - bounds.z) * 0.5;
        float2 lo = float2(left + 1.0, 1.0);
        float2 hi = float2(left + bounds.z - 1.0, bounds.w - 1.0);
        return videoLayer.eval(clamp(xy, lo, hi));
    }

    half4 main(float2 p) {
        // Keep the sharp, aspect-fit source untouched in the upper region.
        if (p.y < bounds.w) return videoLayer.eval(p);
        float span = max(1.0, bounds.y - bounds.w);
        float extension = clamp((p.y - bounds.w) / span, 0.0, 1.0);
        float right = (bounds.x + bounds.z) * 0.5;
        float left = (bounds.x - bounds.z) * 0.5;
        if (p.x < left || p.x > right) return half4(0.0);

        // Reflect a progressively smaller lower band of the same frame; start where
        // the sharp image ended so even saturated material has no unrelated seam.
        float2 source = float2(p.x, bounds.w - extension * bounds.w * 0.31);
        float r = maxBlur * smoothstep(0.0, 0.53, extension);
        if (r < 0.5) return video(source);
        float2 h = float2(r, 0.0);
        float2 v = float2(0.0, r);
        float2 a = float2(r * 0.66, r * 0.72);
        float2 b = float2(r * 0.66, -r * 0.72);
        return video(source) * 0.20
             + (video(source + h) + video(source - h) + video(source + v) + video(source - v)) * 0.10
             + (video(source + a) + video(source - a) + video(source + b) + video(source - b)) * 0.10;
    }
""".trimIndent()
