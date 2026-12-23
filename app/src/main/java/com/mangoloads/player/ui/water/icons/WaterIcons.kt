package com.mangoloads.player.ui.water.icons

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.mangoloads.player.ui.water.core.LocalWaterColors

fun interface WaterIconResolver {
    @Composable
    fun ResolveDrawable(symbol: WaterSymbol): Int
}

object PlayerVectorIconResolver : WaterIconResolver {
    @Composable
    override fun ResolveDrawable(symbol: WaterSymbol): Int = symbol.drawableRes
}

val LocalWaterIconResolver = staticCompositionLocalOf<WaterIconResolver> {
    PlayerVectorIconResolver
}

val LocalWaterIconTint = compositionLocalOf<Color> { Color.Unspecified }
val LocalSfToolbarSymbols = compositionLocalOf<Boolean> { false }

@Composable
fun WaterIconProvider(
    resolver: WaterIconResolver = PlayerVectorIconResolver,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalWaterIconResolver provides resolver,
        content = content,
    )
}

/**
 * Renders a semantic [WaterSymbol] with optical toolbar sizing (17/24 scale
 * when [LocalSfToolbarSymbols] is true) and automatic RTL mirroring for directional glyphs.
 */
@Composable
fun WaterIcon(
    symbol: WaterSymbol,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    tint: Color = LocalWaterIconTint.current.takeIf { it != Color.Unspecified }
        ?: LocalWaterColors.current.content,
) {
    val resolver = LocalWaterIconResolver.current
    val inToolbar = LocalSfToolbarSymbols.current
    val effectiveSize = if (inToolbar) size * (17f / 24f) else size
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val resId = resolver.ResolveDrawable(symbol)

    Icon(
        painter = painterResource(id = resId),
        contentDescription = contentDescription,
        tint = tint,
        modifier = modifier
            .size(effectiveSize)
            .then(
                if (symbol.autoMirrored && isRtl) {
                    Modifier.graphicsLayer { scaleX = -1f }
                } else {
                    Modifier
                }
            ),
    )
}

@Composable
fun WaterIcon(
    systemName: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    tint: Color = LocalWaterIconTint.current.takeIf { it != Color.Unspecified }
        ?: LocalWaterColors.current.content,
) {
    val symbol = WaterSymbol.fromSystemName(systemName) ?: WaterSymbol.InfoCircle
    WaterIcon(
        symbol = symbol,
        contentDescription = contentDescription,
        modifier = modifier,
        size = size,
        tint = tint,
    )
}
