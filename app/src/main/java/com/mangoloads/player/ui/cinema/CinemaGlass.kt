package com.mangoloads.player.ui.cinema

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.mangoloads.player.ui.glass.LocalReduceDynamicBlur
import com.mangoloads.player.ui.glass.backdrop.Backdrop
import com.mangoloads.player.ui.glass.LocalGlassExport
import com.mangoloads.player.ui.glass.backdrop.drawBackdrop
import com.mangoloads.player.ui.glass.backdrop.effects.blur
import com.mangoloads.player.ui.glass.backdrop.effects.lens
import com.mangoloads.player.ui.glass.backdrop.highlight.Highlight
import com.mangoloads.player.ui.glass.backdrop.highlight.HighlightStyle
import com.mangoloads.player.ui.glass.isGlassSupported

private val Rim = Brush.verticalGradient(listOf(Color(0x46FFFFFF), Color(0x24FFFFFF), Color(0x30FFFFFF)))

@Composable
internal fun Modifier.cinemaGlass(
    source: Backdrop,
    enabled: Boolean,
    shape: CornerBasedShape = RoundedCornerShape(50),
): Modifier {
    val solid = Color(0xFF29292C)
    if (!enabled || !isGlassSupported() || LocalReduceDynamicBlur.current) {
        return background(solid, shape).border(1.dp, Color(0x33FFFFFF), shape)
    }
    val scale = .5f
    val density = LocalDensity.current
    val blurRadius = with(density) { 7.dp.toPx() } * scale
    val lensSize = with(density) { 12.dp.toPx() } * scale
    val tint: DrawScope.() -> Unit = { drawRect(Color(0x42202022)) }
    return drawBackdrop(
        backdrop = source,
        backdropScale = scale,
        exportedBackdrop = LocalGlassExport.current,
        shape = { shape },
        effects = {
            blur(blurRadius)
            lens(refractionHeight = lensSize, refractionAmount = lensSize * .63f, depthEffect = true)
        },
        highlight = { Highlight.Default.copy(
            alpha = .65f, style = HighlightStyle.Default(angle = 90f, falloff = 3f),
        ) },
        shadow = null,
        onDrawSurface = tint,
    ).border(1.dp, Rim, shape)
}
