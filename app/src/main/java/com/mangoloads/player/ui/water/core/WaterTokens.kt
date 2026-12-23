package com.mangoloads.player.ui.water.core

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

val IosPageHorizontalPadding: Dp = 16.dp
val IosCardGroupSpacing: Dp = 20.dp
val IosTopToolbarActionGap: Dp = 8.dp
val HorizontalLayoutSideMargin: Dp = 36.dp
val PortraitLayoutSideMargin: Dp = 20.dp
val HiddenStatusBarToolbarTopMargin: Dp = 12.dp
val NavigationBarSurfaceHeight: Dp = 58.dp
val NavigationBarContentInset: Dp = 4.dp
val CompactBottomControlSize: Dp = 44.dp
val CompactBottomControlIconSize: Dp = 28.dp
val MenuItemIconSize: Dp = 24.dp

@Immutable
data class WaterColors(
    val accent: Color,
    val content: Color,
    val secondaryContent: Color,
    val tertiaryContent: Color,
    val container: Color,
    val prominentContainer: Color,
    val subtleStroke: Color,
    val groupedBackground: Color,
    val elevatedBackground: Color,
    val separator: Color,
    val destructive: Color,
    val segmentedControlBackground: Color,
    val systemGray4: Color,
    val systemGray5: Color,
    val switchOn: Color,
    val switchTrackOff: Color,
    val disabledContent: Color,
    val isDark: Boolean,
)

fun waterDarkColors(accent: Color = Color(0xFF0091FF)): WaterColors = WaterColors(
    accent = accent,
    content = Color(0xFFFFFFFF),
    secondaryContent = Color(0xB2EBEBF5),
    tertiaryContent = Color(0x4DEBEBF5),
    container = Color(0xEB1C1C1E),
    prominentContainer = accent,
    subtleStroke = Color(0x2BFFFFFF),
    groupedBackground = Color(0xFF000000),
    elevatedBackground = Color(0xFF1C1C1E),
    separator = Color(0x2BFFFFFF),
    destructive = Color(0xFFFF4245),
    segmentedControlBackground = Color(0x1FFFFFFF),
    systemGray4 = Color(0xFF3A3A3C),
    systemGray5 = Color(0xFF2C2C2E),
    switchOn = Color(0xFF30D158),
    switchTrackOff = Color(0xFF59595E),
    disabledContent = Color(0xFF404040),
    isDark = true,
)

fun waterCinemaDarkColors(accent: Color = Color(0xFFE8EBF1)): WaterColors = WaterColors(
    accent = accent,
    content = Color(0xFFF5F6F8),
    secondaryContent = Color(0xFFB6BBC5),
    tertiaryContent = Color(0xFF7F8794),
    container = Color(0xEB1C1C1E),
    prominentContainer = accent,
    subtleStroke = Color(0x24FFFFFF),
    groupedBackground = Color(0xFF08090B),
    elevatedBackground = Color(0xFF1B1F27),
    separator = Color(0x24FFFFFF),
    destructive = Color(0xFFFF4245),
    segmentedControlBackground = Color(0x1FFFFFFF),
    systemGray4 = Color(0xFF3A3A3C),
    systemGray5 = Color(0xFF2C2C2E),
    switchOn = Color(0xFF30D158),
    switchTrackOff = Color(0xFF59595E),
    disabledContent = Color(0xFF404040),
    isDark = true,
)

fun waterLightColors(accent: Color = Color(0xFF0088FF)): WaterColors = WaterColors(
    accent = accent,
    content = Color(0xFF000000),
    secondaryContent = Color(0x94000000),
    tertiaryContent = Color(0x4D3C3C43),
    container = Color(0xA3F8F8FA),
    prominentContainer = accent.copy(alpha = 0.84f),
    subtleStroke = Color(0xA3FFFFFF),
    groupedBackground = Color(0xFFF2F2F6),
    elevatedBackground = Color(0xFFFFFFFF),
    separator = Color(0xFFE6E6E6),
    destructive = Color(0xFFFF383C),
    segmentedControlBackground = Color(0x1F767680),
    systemGray4 = Color(0xFFD1D1D6),
    systemGray5 = Color(0xFFE5E5EA),
    switchOn = Color(0xFF34C759),
    switchTrackOff = Color(0xFFC5C5C7),
    disabledContent = Color(0xFFBFBFBF),
    isDark = false,
)

object WaterDimensions {
    val compactCornerRadius: Dp = 16.dp
    val regularCornerRadius: Dp = 26.dp
    val sheetCornerRadius: Dp = 38.dp
    val controlHeight: Dp = 48.dp
    val iconButtonSize: Dp = 44.dp
    val bottomBarHeight: Dp = 64.dp
}

object WaterSpacing {
    val compact: Dp = 8.dp
    val regular: Dp = 16.dp
    val section: Dp = 32.dp
    val pageHorizontal: Dp = IosPageHorizontalPadding
    val cardGroup: Dp = IosCardGroupSpacing
}

object WaterShapes {
    val extraSmall: Shape = RoundedCornerShape(8.dp)
    val small: Shape = RoundedCornerShape(16.dp)
    val medium: Shape = RoundedCornerShape(26.dp)
    val large: Shape = RoundedCornerShape(38.dp)
    val extraLarge: Shape = RoundedCornerShape(44.dp)
    val capsule: Shape = RoundedCornerShape(percent = 50)
}

@Immutable
data class WaterAppearance(
    val reduceTransparency: Boolean = false,
    val liquidGlassEnabled: Boolean = false,
)

/** Compatibility flags in non-glass skeleton mode. Always false. */
fun supportsLiquidGlassShaders(): Boolean = false

val LocalWaterColors = staticCompositionLocalOf<WaterColors> { waterCinemaDarkColors() }
val LocalWaterAppearance = staticCompositionLocalOf<WaterAppearance> { WaterAppearance() }
val LocalReduceMotion = compositionLocalOf<Boolean> { false }
