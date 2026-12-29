package com.mangoloads.player.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import io.github.neoruaa.glasmio.core.GlassAppearance
import io.github.neoruaa.glasmio.core.GlassDimensions
import io.github.neoruaa.glasmio.core.GlasmioRadii
import io.github.neoruaa.glasmio.core.GlasmioShapes
import io.github.neoruaa.glasmio.core.GlasmioSpacing
import io.github.neoruaa.glasmio.core.GlasmioTheme
import io.github.neoruaa.glasmio.core.defaultGlassColors
import io.github.neoruaa.glasmio.core.glasmioColorScheme
import io.github.neoruaa.glasmio.core.glasmioTypography
import io.github.neoruaa.glasmio.core.rememberGlasmioFontConfig
import io.github.neoruaa.glasmio.glass.GlasmioBackdropProvider
import io.github.neoruaa.glasmio.glass.render.backdrops.emptyBackdrop
import io.github.neoruaa.glasmio.icons.GlasmioIconProvider

/**
 * Shared cinematic dark palette backed by Water's dark GlassColors tokens.
 * Keep media artwork as the brightest visual layer; controls and metadata use
 * these tokens for predictable contrast.
 */
internal object PlayerPalette {
    private val defaultAccent = Color(0xFF0A84FF)
    private val glassColors = defaultGlassColors(isDark = true, accent = defaultAccent)

    val background = glassColors.groupedBackground
    val backgroundRaised = Color(0xFF0D0F13)
    val surface = glassColors.elevatedBackground
    val surfaceElevated = Color(0xFF252830)
    val surfacePressed = Color(0xFF323640)

    val textPrimary = glassColors.content
    val textSecondary = Color(0xFFB6BBC5)
    val textTertiary = Color(0xFF8E94A0)

    val accent = glassColors.accent
    val accentMuted = Color(0xFFB8C0CE)
    val outline = glassColors.separator
    val outlineStrong = Color(0x42FFFFFF)
    val scrim = Color(0x99000000)
}

/** Consistent layout rhythm derived from Water's GlasmioSpacing tokens. */
internal object PlayerSpacing {
    private val tokens = GlasmioSpacing()
    val screenHorizontal = tokens.regular
    val sectionVertical = tokens.section
    val sectionContent = 14.dp
    val row = 12.dp
    val grid = 10.dp
    val compact = tokens.compact
    val touchTarget = 48.dp
}

/** Geometry tokens derived from Water's GlasmioRadii tokens. */
internal object PlayerCorners {
    val artwork = RoundedCornerShape(GlasmioRadii.small)
    val card = RoundedCornerShape(20.dp)
    val panel = RoundedCornerShape(GlasmioRadii.medium)
    val sheet = RoundedCornerShape(topStart = GlasmioRadii.large, topEnd = GlasmioRadii.large)
    val pill = RoundedCornerShape(percent = 50)
}

internal val PlayerTypography: Typography = glasmioTypography(fontFamily = FontFamily.Default)

/** Activates Water's translucent frosted sheet backplate when Liquid Glass is enabled. */
@Composable
internal fun PlayerSheetGlassColors(content: @Composable () -> Unit) {
    val base = io.github.neoruaa.glasmio.core.LocalGlassColors.current
    val sheetColors = remember(base) {
        base.copy(
            groupedBackground = Color(0xFF1C1C1E).copy(alpha = 0.78f),
            elevatedBackground = Color(0xFF262629).copy(alpha = 0.84f),
        )
    }
    androidx.compose.runtime.CompositionLocalProvider(
        io.github.neoruaa.glasmio.core.LocalGlassColors provides sheetColors,
        content = content,
    )
}

@Composable
fun PlayerTheme(
    appearance: GlassAppearance = GlassAppearance(),
    accentColor: Color = PlayerPalette.accent,
    content: @Composable () -> Unit,
) {
    val fontConfig = rememberGlasmioFontConfig(bodyFamily = FontFamily.Default)
    val colorScheme = remember(accentColor) { glasmioColorScheme(isDark = true, accent = accentColor) }
    val glassColors = remember(accentColor) { defaultGlassColors(isDark = true, accent = accentColor) }
    val typography = remember(fontConfig.bodyFamily) { glasmioTypography(fontFamily = fontConfig.bodyFamily) }
    val dimensions = remember { GlassDimensions() }
    val shapes = remember { GlasmioShapes() }
    val spacing = remember { GlasmioSpacing() }
    val fallbackBackdrop = remember { emptyBackdrop() }

    GlasmioIconProvider(symbolTypeface = fontConfig.symbolTypeface) {
        GlasmioTheme(
            isDark = true,
            colorScheme = colorScheme,
            typography = typography,
            colors = glassColors,
            appearance = appearance,
            dimensions = dimensions,
            shapes = shapes,
            spacing = spacing,
        ) {
            GlasmioBackdropProvider(backdrop = fallbackBackdrop, content = content)
        }
    }
}

