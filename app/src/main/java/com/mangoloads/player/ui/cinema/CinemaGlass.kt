package com.mangoloads.player.ui.cinema

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.mangoloads.player.ui.glass.LocalLiquidGlassEnabled
import com.mangoloads.player.ui.glass.LocalReduceDynamicBlur
import com.mangoloads.player.ui.glass.isGlassSupported
import io.github.neoruaa.glasmio.core.LocalGlassAppearance
import io.github.neoruaa.glasmio.glass.NavigationGlassMaterial
import io.github.neoruaa.glasmio.glass.navigationGlassBackground
import io.github.neoruaa.glasmio.glass.rememberNavigationInnerShadows
import io.github.neoruaa.glasmio.glass.render.Backdrop
import io.github.neoruaa.glasmio.glass.render.backdrops.emptyBackdrop

@Composable
internal fun Modifier.cinemaGlass(
    source: Backdrop,
    enabled: Boolean,
    shape: CornerBasedShape = RoundedCornerShape(50),
    tint: Color = Color(0xFF1C1C1E).copy(alpha = 0.56f),
): Modifier {
    val appearance = LocalGlassAppearance.current
    val optical = enabled &&
        LocalLiquidGlassEnabled.current &&
        isGlassSupported() &&
        !LocalReduceDynamicBlur.current &&
        !appearance.reduceTransparency
    if (!optical) {
        return background(Color(0xCC14161B), shape)
            .border(0.5.dp, Color.White.copy(alpha = 0.18f), shape)
    }
    val innerShadows = rememberNavigationInnerShadows(enabled = true)
    return navigationGlassBackground(
        backdrop = source,
        shape = { shape },
        containerColor = tint,
        navigationMaterial = true,
        innerShadows = innerShadows,
        isDark = true,
        appearance = appearance,
        material = NavigationGlassMaterial.RegularSmall,
        sampleBackdrop = source != emptyBackdrop(),
    )
}

@Composable
internal fun Modifier.playerSheetMaterial(
    shape: CornerBasedShape = RoundedCornerShape(topStart = 38.dp, topEnd = 38.dp),
    fallbackColor: Color = Color(0xE014161B),
): Modifier {
    val optical = LocalLiquidGlassEnabled.current && isGlassSupported() && !LocalReduceDynamicBlur.current
    val border = border(0.5.dp, Color.White.copy(alpha = if (optical) 0.16f else 0.10f), shape)
    return background(if (optical) Color(0xC814161B) else fallbackColor, shape).then(border)
}

