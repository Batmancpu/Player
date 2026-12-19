/*
 * Dock surface adapted from brrMusic LiquidGlass.kt at 869add8.
 * GPL-3.0. The vendored Backdrop renderer retains its Apache-2.0 notices.
 */
package com.mangoloads.player.ui.glass

import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.material3.MaterialTheme
import com.mangoloads.player.ui.glass.donor.backdrop.drawBackdrop
import com.mangoloads.player.ui.glass.donor.backdrop.effects.blur
import com.mangoloads.player.ui.glass.donor.backdrop.effects.colorControls
import com.mangoloads.player.ui.glass.donor.backdrop.effects.lens
import com.mangoloads.player.ui.glass.donor.backdrop.highlight.Highlight
import com.mangoloads.player.ui.glass.donor.backdrop.shadow.InnerShadow
import com.mangoloads.player.ui.glass.donor.backdrop.shadow.Shadow
import com.mangoloads.player.ui.glass.floatingtabbar.rememberPlayerPage

@Composable
internal fun Modifier.donorDockSurface(shape: CornerBasedShape): Modifier {
    // The donor blur hides this reduced sampling resolution on the dock surface.
    val sampleScale = .7f
    val appearance = LocalPlayerAppearance.current
    val page = rememberPlayerPage()
    val light = MaterialTheme.colorScheme.surface.luminance() > .5f
    val surface = MaterialTheme.colorScheme.surface
    val width = appearance[GlassAdjustment.WIDTH] * appearance.lensScale
    val strength = appearance[GlassAdjustment.REFRACTION] * appearance.lensScale
    val blurScale = appearance.blurScale * appearance[GlassAdjustment.BLUR] * appearance.qualityBudget.blurRadiusScale
    val tint = if (light) Color(0xFFF2F2F7).copy(alpha = .60f)
        else lerp(surface, Color.White, .16f).copy(alpha = (.10f + .24f * appearance.tintScale).coerceIn(0f, 1f))
    val rim = remember(light) {
        val peak = if (light) .9f else .55f
        Brush.linearGradient(0f to Color.White.copy(alpha = peak), .20f to Color.Transparent,
            .80f to Color.Transparent, 1f to Color.White.copy(alpha = peak * .7f))
    }
    return drawBackdrop(
        backdrop = page, shape = { shape },
        effects = {
            colorControls(saturation = appearance.saturation * appearance[GlassAdjustment.SATURATION])
            if (blurScale > 0f) blur(10.dp.toPx() * blurScale * sampleScale)
            if (width > 0f && strength > 0f) lens(
                refractionHeight = 19.dp.toPx() * width * sampleScale,
                refractionAmount = 30.dp.toPx() * strength * sampleScale,
                depthEffect = appearance.depth && appearance.qualityBudget.depth,
            )
        },
        highlight = { Highlight.Default.copy(width = .6.dp, blurRadius = .3.dp,
            alpha = appearance[GlassAdjustment.RIM].coerceIn(0f, 1f)) },
        shadow = { Shadow.Default.copy(color = Color.Black.copy(alpha =
            ((if (light) .18f else .10f) * appearance[GlassAdjustment.SHADOW]).coerceIn(0f, 1f))) },
        innerShadow = { InnerShadow(radius = 5.dp, offset = DpOffset(2.dp, 2.dp),
            color = Color.White.copy(alpha = if (light) .30f else .16f)) },
        backdropScale = sampleScale,
        onDrawSurface = {
            drawRect(tint)
            drawRect(Brush.verticalGradient(listOf(Color.White.copy(alpha = if (light) .16f else .07f), Color.Transparent)))
        },
    ).border(.6.dp, rim, shape)
}
