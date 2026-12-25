package com.mangoloads.player.ui.cinema

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.mangoloads.player.ui.glass.LocalGlassExport
import com.mangoloads.player.ui.glass.LocalReduceDynamicBlur
import com.mangoloads.player.ui.glass.backdrop.Backdrop
import com.mangoloads.player.ui.glass.isGlassSupported
import com.mangoloads.player.ui.glass.liquidSurface

@Composable
internal fun Modifier.cinemaGlass(
    source: Backdrop,
    enabled: Boolean,
    shape: CornerBasedShape = RoundedCornerShape(50),
    tint: Color = Color.White.copy(alpha = .12f),
): Modifier {
    if (!enabled || !isGlassSupported() || LocalReduceDynamicBlur.current) {
        return background(Color(0xB314161B), shape).border(.5.dp, Color.White.copy(alpha = 0.18f), shape)
    }
    return liquidSurface(shape, source, Color.White.copy(alpha = 0.08f), exported = LocalGlassExport.current, foregroundContrast = .20f, role = com.mangoloads.player.ui.glass.GlassRole.ROUND_CONTROL)
}
