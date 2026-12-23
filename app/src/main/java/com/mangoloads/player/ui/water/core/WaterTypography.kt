package com.mangoloads.player.ui.water.core

import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class IosDynamicTypeSize(val scaleFactor: Float) {
    XSmall(0.82f),
    Small(0.88f),
    Medium(0.94f),
    Large(1.00f),
    XLarge(1.12f),
    XXLarge(1.24f),
    XXXLarge(1.35f),
    AX1(1.53f),
    AX2(1.76f),
    AX3(2.00f),
    AX4(2.24f),
    AX5(2.50f),
}

val WaterLineHeightStyle = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Proportional,
    trim = LineHeightStyle.Trim.None,
    mode = LineHeightStyle.Mode.Fixed,
)

object WaterFontWeights {
    val Regular = FontWeight(400)
    val Button = FontWeight(510)
    val Emphasized = FontWeight(590)
    val EmphasizedItalic = FontWeight(591)
    val Bold = FontWeight(700)
}

@Immutable
data class WaterTextStyles(
    val largeTitle: TextStyle,
    val title1: TextStyle,
    val title2: TextStyle,
    val title3: TextStyle,
    val headline: TextStyle,
    val body: TextStyle,
    val callout: TextStyle,
    val subheadline: TextStyle,
    val footnote: TextStyle,
    val caption1: TextStyle,
    val caption2: TextStyle,
) {
    fun toMaterialTypography(): Typography = Typography(
        displayLarge = largeTitle,
        headlineLarge = largeTitle,
        displayMedium = title1,
        headlineMedium = title1,
        displaySmall = title2,
        headlineSmall = title2,
        titleLarge = title3,
        titleMedium = headline,
        bodyLarge = body,
        labelLarge = body,
        titleSmall = subheadline,
        bodyMedium = subheadline,
        bodySmall = footnote,
        labelMedium = caption1,
        labelSmall = caption2,
    )
}

private fun scaledTextUnit(
    baseSp: Float,
    dynamicTypeSize: IosDynamicTypeSize?,
    density: Density?,
): TextUnit {
    if (dynamicTypeSize == null || density == null) {
        return baseSp.sp
    }
    return with(density) { (baseSp * dynamicTypeSize.scaleFactor).dp.toSp() }
}

private fun waterTextStyle(
    size: Float,
    lineHeight: Float,
    letterSpacing: Float,
    weight: FontWeight,
    dynamicTypeSize: IosDynamicTypeSize? = null,
    density: Density? = null,
    fontStyle: FontStyle = FontStyle.Normal,
): TextStyle = TextStyle(
    fontFamily = FontFamily.SansSerif,
    fontWeight = weight,
    fontStyle = fontStyle,
    fontSize = scaledTextUnit(size, dynamicTypeSize, density),
    lineHeight = scaledTextUnit(lineHeight, dynamicTypeSize, density),
    letterSpacing = letterSpacing.sp,
    lineHeightStyle = WaterLineHeightStyle,
)

fun waterTextStyles(
    dynamicTypeSize: IosDynamicTypeSize? = null,
    density: Density? = null,
): WaterTextStyles = WaterTextStyles(
    largeTitle = waterTextStyle(34f, 41f, 0.40f, WaterFontWeights.Bold, dynamicTypeSize, density),
    title1 = waterTextStyle(28f, 34f, 0.38f, WaterFontWeights.Bold, dynamicTypeSize, density),
    title2 = waterTextStyle(22f, 28f, -0.26f, WaterFontWeights.Bold, dynamicTypeSize, density),
    title3 = waterTextStyle(20f, 25f, -0.45f, WaterFontWeights.Emphasized, dynamicTypeSize, density),
    headline = waterTextStyle(17f, 22f, -0.43f, WaterFontWeights.Emphasized, dynamicTypeSize, density),
    body = waterTextStyle(17f, 22f, -0.43f, WaterFontWeights.Regular, dynamicTypeSize, density),
    callout = waterTextStyle(16f, 21f, -0.31f, WaterFontWeights.Regular, dynamicTypeSize, density),
    subheadline = waterTextStyle(15f, 20f, -0.23f, WaterFontWeights.Regular, dynamicTypeSize, density),
    footnote = waterTextStyle(13f, 18f, -0.08f, WaterFontWeights.Regular, dynamicTypeSize, density),
    caption1 = waterTextStyle(12f, 16f, 0f, WaterFontWeights.Regular, dynamicTypeSize, density),
    caption2 = waterTextStyle(11f, 13f, 0.06f, WaterFontWeights.Regular, dynamicTypeSize, density),
)

val LocalWaterTextStyles = staticCompositionLocalOf<WaterTextStyles> {
    waterTextStyles()
}
