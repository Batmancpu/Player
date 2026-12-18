package com.mangoloads.player.ui.glass.floatingtabbar

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import androidx.annotation.RequiresApi
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.asComposeRenderEffect

/** Reuses the shader while the rail's recorded foreground is sampled through the lens. */
@RequiresApi(33)
internal class DockForegroundLens {
    private val shader = RuntimeShader(FOREGROUND_LENS)
    private var previousBounds: Rect? = null
    private var previousLift = -1f
    private var effect: androidx.compose.ui.graphics.RenderEffect? = null

    fun effect(bounds: Rect, lift: Float): androidx.compose.ui.graphics.RenderEffect {
        val strength = lift.coerceIn(0f, 1f)
        if (bounds != previousBounds || strength != previousLift) {
            shader.setFloatUniform("center", bounds.center.x, bounds.center.y)
            shader.setFloatUniform("halfSize", bounds.width / 2f, bounds.height / 2f)
            shader.setFloatUniform("lift", strength)
            effect = RenderEffect.createRuntimeShaderEffect(shader, "foreground").asComposeRenderEffect()
            previousBounds = bounds
            previousLift = strength
        }
        return checkNotNull(effect)
    }
}

// Bounded inverse sampling keeps the capsule's boundary registered with the
// unmodified foreground. The normal pass remains outside the same mask.
private const val FOREGROUND_LENS = """
uniform shader foreground;
uniform float2 center;
uniform float2 halfSize;
uniform float lift;
half4 main(float2 coord) {
    float2 p = coord - center;
    float radius = min(halfSize.x, halfSize.y);
    float2 axis = max(halfSize - float2(radius), float2(0.0));
    float2 nearest = clamp(p, -axis, axis);
    float2 v = p - nearest;
    float radial = length(v);
    float depth = max(radius - radial, 0.0);
    float interior = smoothstep(0.0, max(radius * 0.65, 1.0), depth);
    float2 direction = p / max(length(p), 0.001);
    float magnitude = min(length(p) * 0.1072, radius * 0.085);
    float2 samplePoint = coord - direction * magnitude * interior * lift;
    return foreground.eval(samplePoint);
}
"""
