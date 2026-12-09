package com.mangoloads.player.ui.glass.floatingtabbar

import androidx.compose.ui.unit.dp
import com.kyant.backdrop.BackdropEffectScope
import com.kyant.backdrop.effects.runtimeShaderEffect

/**
 * Original bounded capsule optics for the compound dock. The upstream circular
 * edge map can fold when displacement exceeds its narrow transition band,
 * making the same lower-material boundary appear more than once.
 *
 * For inward depth d, sampleDepth = d + A * (1 - smoothstep(d / B)).
 * Its derivative is at least 1 - 1.5 * A/B. Bound A/B to .55 and leave
 * headroom for restrained center magnification. This compresses the real
 * recorded material without reversing the order of samples.
 */
internal data class DockLensParameters(
    val band: Float,
    val displacement: Float,
    val magnification: Float,
)

internal fun dockLensParameters(
    minDimension: Float,
    requestedHeight: Float,
    requestedAmount: Float,
    depthEffect: Boolean,
): DockLensParameters? {
    if (!minDimension.isFinite() || !requestedHeight.isFinite() || !requestedAmount.isFinite() ||
        minDimension <= 0f || requestedHeight <= 0f || requestedAmount <= 0f
    ) return null
    val radius = minDimension * .5f
    val band = maxOf(requestedHeight, requestedAmount * 1.65f).coerceAtMost(radius * .92f)
    val displacement = requestedAmount.coerceAtMost(band * .55f)
    return DockLensParameters(band, displacement, if (depthEffect) .035f else 0f)
}

/** One cached, bounded shader pass on the already-composited page and lower material. */
internal fun BackdropEffectScope.dockCapsuleLens(
    refractionHeight: Float,
    refractionAmount: Float,
    depthEffect: Boolean,
    dispersion: Float = 0f,
) {
    val optics = dockLensParameters(size.minDimension, refractionHeight, refractionAmount, depthEffect)
        ?: return
    runtimeShaderEffect(
        key = "PlayerDockCapsuleCompression",
        shaderString = DOCK_CAPSULE_COMPRESSION,
        uniformShaderName = "content",
    ) {
        setFloatUniform("size", size.width, size.height)
        setFloatUniform("offset", -padding, -padding)
        setFloatUniform("band", optics.band)
        setFloatUniform("amount", optics.displacement)
        setFloatUniform("magnification", optics.magnification)
        setFloatUniform("fringe", (.35.dp.toPx() * dispersion.coerceIn(0f, 1f))
            .coerceAtMost(optics.displacement * .06f))
    }
}

// Distance and normal to the capsule's central line segment are analytic.
// Smooth inward sampling stays monotonic; outside/inside source continuity
// comes from the composed live page and captured lower material, not paint.
private const val DOCK_CAPSULE_COMPRESSION = """
uniform shader content;
uniform float2 size;
uniform float2 offset;
uniform float band;
uniform float amount;
uniform float magnification;
uniform float fringe;

half4 main(float2 coord) {
    float2 halfSize = size * 0.5;
    float radius = min(halfSize.x, halfSize.y);
    float2 p = coord + offset - halfSize;
    float2 axisHalf = halfSize - float2(radius);
    float2 nearest = clamp(p, -axisHalf, axisHalf);
    float2 v = p - nearest;
    float r = length(v);
    float2 normal = v / max(r, 0.0001);
    float d = max(radius - r, 0.0);
    float t = clamp(d / band, 0.0, 1.0);
    float edge = 1.0 - t * t * (3.0 - 2.0 * t);
    float2 sampled = coord - normal * amount * edge - p * magnification;
    half4 c = content.eval(sampled);
    // Subpixel chromatic separation is limited to the outer band and opaque
    // source pixels. No persistent colored rim or dispersion in the center.
    if (fringe > 0.0 && edge > 0.35 && c.a > 0.99) {
        float2 delta = normal * fringe * edge;
        half4 red = content.eval(sampled + delta);
        half4 blue = content.eval(sampled - delta);
        c.r = min(red.r, c.a);
        c.b = min(blue.b, c.a);
    }
    return c;
}
"""
