/*
 * Glass rendering: Kyant AndroidLiquidGlass 2.0.2, Apache-2.0.
 * The integration and dock motion are adapted from Batmancpu/brrMusic
 * (GPL-3.0); see THIRD_PARTY_NOTICES.md and the repository LICENSE.
 */
package com.mangoloads.player.ui.glass

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.onGloballyPositioned
import com.kyant.backdrop.backdrops.rememberLayerBackdrop as rememberEngineExport
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.colorControls
import com.kyant.backdrop.shadow.Shadow
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.highlight.Highlight as EngineHighlight
import com.kyant.backdrop.highlight.HighlightStyle as EngineHighlightStyle
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.mangoloads.player.ui.glass.backdrop.Backdrop
import com.mangoloads.player.ui.glass.backdrop.backdrops.LayerBackdrop
import com.mangoloads.player.ui.glass.backdrop.backdrops.emptyBackdrop

/** App-level Glass settings are intentionally owned by brrPlayer. */
val LocalLiquidGlassEnabled = staticCompositionLocalOf { false }
val LocalReduceDynamicBlur = staticCompositionLocalOf { false }
val LocalReduceMotion = staticCompositionLocalOf { false }
val LocalGlassIndicator = staticCompositionLocalOf { GlassIndicatorConfig() }

data class GlassIndicatorConfig(
    val blur: Float = .7f, val brightness: Float = 1f, val saturation: Float = 1f,
    val restLens: Boolean = true, val restRefractionWidth: Float = .55f,
    val restRefraction: Float = .35f, val depth: Float = .35f, val rim: Float = .8f,
    val iconLift: Float = .7f, val fill: Float = .9f, val squash: Float = 1f,
    val lift: Float = .75f,
    val innerRadius: Float = .45f, val innerShadow: Float = .25f,
    val liftRefraction: Float = .7f, val liftRefractionWidth: Float = .7f,
    val shadow: Float = .35f,
)

val LocalAppBackdrop = staticCompositionLocalOf<Backdrop> { error("No app backdrop provided") }
internal val LocalGlassExport = compositionLocalOf<LayerBackdrop?> { null }

fun isGlassSupported(sdkInt: Int = Build.VERSION.SDK_INT): Boolean = sdkInt >= Build.VERSION_CODES.S

internal val GLASS_EDGE_WIDTH = .5.dp
internal val GLASS_EDGE_COLOR = Color.White.copy(alpha = .10f)

@Composable
fun glassContentColor(): Color = if (MaterialTheme.colorScheme.surface.luminance() > .5f) Color.Black else Color.White

@Composable
fun glassIndicatorColor(): Color = if (MaterialTheme.colorScheme.surface.luminance() > .5f) {
    Color.White.copy(alpha = .65f)
} else Color.White.copy(alpha = .30f)

/** Inset controls sit inside the recorded content and use a rim without sampling their own layer. */
@Composable
fun Modifier.lightweightLiquidGlass(shape: CornerBasedShape, fallbackColor: Color): Modifier {
    if (!LocalLiquidGlassEnabled.current || !isGlassSupported() || LocalReduceDynamicBlur.current) {
        return background(fallbackColor, shape)
    }
    return liquidSurface(shape, emptyBackdrop(), Color(0x262E2E34), refract = false)
}

/** Applies a translucent source-backed surface with a readable solid fallback. */
@Composable
fun Modifier.liquidGlassOrFallback(
    shape: CornerBasedShape,
    surfaceTint: Color,
    fallbackColor: Color,
): Modifier = if (LocalLiquidGlassEnabled.current && isGlassSupported()) {
    liquidGlass(shape, surfaceTint)
} else {
    background(fallbackColor, shape)
}

/** Shared material recipe for small, interactive library/player chrome. */
@Composable
fun Modifier.glassControl(
    shape: CornerBasedShape,
    fallbackColor: Color,
): Modifier = liquidGlassOrFallback(
    shape = shape,
    surfaceTint = Color.White.copy(alpha = .12f),
    fallbackColor = fallbackColor,
)

/** Public Backdrop 2.0.2 renderer with an optically clear center and a refractive edge. */
@Composable
fun Modifier.liquidGlass(
    shape: CornerBasedShape,
    surfaceTint: Color? = null,
    refract: Boolean = true,
    source: Backdrop? = null,
): Modifier {
    if (!LocalLiquidGlassEnabled.current || !isGlassSupported()) return this
    if (LocalReduceDynamicBlur.current) {
        return background(MaterialTheme.colorScheme.surface, shape).border(GLASS_EDGE_WIDTH, GLASS_EDGE_COLOR, shape)
    }
    val backdrop = source ?: LocalAppBackdrop.current
    return liquidSurface(
        shape, backdrop, surfaceTint, refract,
        exported = if (source == null) LocalGlassExport.current else null,
    )
}

/** Only pass a source recorded outside the control or popup consuming it. */
@Composable
internal fun Modifier.liquidSurface(
    shape: CornerBasedShape,
    source: Backdrop,
    tint: Color?,
    refract: Boolean = true,
    exported: LayerBackdrop? = null,
    dockMaterial: Boolean = false,
    foregroundContrast: Float = 1f,
    role: GlassRole = GlassRole.MENU,
): Modifier {
    val engineExport = if (exported != null) rememberEngineExport(exported.graphicsLayer) else null
    val coordinates = if (exported != null) Modifier.onGloballyPositioned { exported.layerCoordinates = it } else Modifier
    val appearance = LocalPlayerAppearance.current
    val material = appearance.material(if (dockMaterial) GlassRole.DOCK else role)
    val width = appearance[GlassAdjustment.WIDTH] * appearance.lensScale
    val strength = appearance[GlassAdjustment.REFRACTION] * appearance.lensScale
    val saturation = appearance.saturation * appearance[GlassAdjustment.SATURATION]
    val rim = (.38f * appearance[GlassAdjustment.RIM]).coerceIn(0f, 1f)
    val surfaceColor = MaterialTheme.colorScheme.surface
    val tintMultiplier = appearance.tintScale * appearance[GlassAdjustment.TINT]
    val fill = if (tint != null) {
        tint.copy(alpha = (tint.alpha * tintMultiplier).coerceIn(0f, 1f))
    } else if (surfaceColor.luminance() > .5f) {
        Color(0xFFF2F2F7).copy(alpha = (.24f * tintMultiplier).coerceIn(.60f, 1f))
    } else {
        lerp(surfaceColor, Color.White, .16f).copy(alpha = (.10f + .24f * tintMultiplier).coerceIn(0f, 1f))
    }
    val resolvedFill = if (dockMaterial) fill else Color(0xFF222226).copy(
        alpha = (material.veil * appearance[GlassAdjustment.TINT]).coerceIn(material.veil, 1f)
    )
    val shadowAlpha = .16f * appearance[GlassAdjustment.SHADOW]
    return this.then(coordinates).drawBackdrop(
        backdrop = source,
        shape = { shape },
        effects = {
            if (source !== emptyBackdrop()) {
                // Keep the white/cyan dock foreground readable on bright artwork.
                // A single spatial color transform preserves local hue/detail without
                // an opaque global overlay or any CPU sampling of the scene.
                val contrast = if (dockMaterial) .46f else foregroundContrast.coerceIn(0f, 1f)
                colorControls(
                    brightness = -(1f - contrast) * .5f,
                    contrast = contrast,
                    saturation = saturation,
                )
                if (material.blurDp > 0f) blur(material.blurDp.dp.toPx())
            }
            if (refract && width > 0f && strength > 0f) lens(
                refractionHeight = (19.dp.toPx() * width).coerceAtMost(size.minDimension * .36f),
                refractionAmount = 30.dp.toPx() * strength,
                depthEffect = appearance.depth && appearance.qualityBudget.depth,
            )
        },
        highlight = { EngineHighlight.Default.copy(
            width = .65.dp, alpha = rim,
            style = EngineHighlightStyle.Default(angle = 90f, falloff = 3f),
        ) },
        shadow = { if (shadowAlpha > 0f) Shadow.Default.copy(alpha = shadowAlpha) else null },
        exportedBackdrop = engineExport,
        onDrawSurface = { drawRect(resolvedFill) },
    )
}

/**
 * Search's pinned field transitions from an opaque resting capsule to a live,
 * spatially sampled surface. Its source must be recorded behind the field.
 */
@Composable
internal fun Modifier.searchFieldMaterial(
    shape: CornerBasedShape,
    source: Backdrop,
    floating: () -> Float,
    fallbackColor: Color,
): Modifier {
    if (!LocalLiquidGlassEnabled.current || !isGlassSupported() || LocalReduceDynamicBlur.current) {
        return background(fallbackColor, shape)
    }
    if (source === emptyBackdrop()) {
        return liquidSurface(shape, source, Color(0x262E2E34), refract = false)
    }
    val appearance = LocalPlayerAppearance.current
    val blurScale = appearance.blurScale * appearance[GlassAdjustment.BLUR] * appearance.qualityBudget.blurRadiusScale
    val refraction = appearance[GlassAdjustment.REFRACTION] * appearance.lensScale
    val width = appearance[GlassAdjustment.WIDTH] * appearance.lensScale
    return drawBackdrop(
        backdrop = source,
        shape = { shape },
        effects = {
            val progress = floating().coerceIn(0f, 1f)
            if (progress > 0f) {
                val contrast = 1f - .28f * progress
                colorControls(
                    brightness = -(1f - contrast) * .5f,
                    contrast = contrast,
                    saturation = 1f + (appearance.saturation * appearance[GlassAdjustment.SATURATION] - 1f) * progress,
                )
                if (blurScale > 0f) blur(9.dp.toPx() * blurScale * progress)
                if (width > 0f && refraction > 0f) lens(
                    refractionHeight = (14.dp.toPx() * width * progress).coerceAtMost(size.minDimension * .3f),
                    refractionAmount = 14.dp.toPx() * refraction * progress,
                    depthEffect = appearance.depth && appearance.qualityBudget.depth,
                )
            }
        },
        highlight = {
            val progress = floating().coerceIn(0f, 1f)
            EngineHighlight.Default.copy(
                width = .6.dp,
                alpha = ((.18f + .34f * progress) * appearance[GlassAdjustment.RIM]).coerceIn(0f, 1f),
                style = EngineHighlightStyle.Default(angle = 90f, falloff = 3f),
            )
        },
        shadow = { Shadow.Default.copy(alpha = .12f * floating().coerceIn(0f, 1f)) },
        onDrawSurface = {
            drawRect(androidx.compose.ui.graphics.lerp(
                fallbackColor,
                Color.White.copy(alpha = .10f),
                floating().coerceIn(0f, 1f),
            ))
        },
    )
}
