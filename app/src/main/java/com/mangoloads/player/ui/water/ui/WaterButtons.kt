package com.mangoloads.player.ui.water.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mangoloads.player.ui.water.core.LocalWaterColors
import com.mangoloads.player.ui.water.core.WaterDimensions
import com.mangoloads.player.ui.water.core.WaterFontWeights
import com.mangoloads.player.ui.water.core.WaterShapes
import com.mangoloads.player.ui.water.surface.LocalWaterSurfaceRenderer
import com.mangoloads.player.ui.water.surface.WaterEmphasis
import com.mangoloads.player.ui.water.surface.WaterSurfaceSpec
import com.mangoloads.player.ui.water.surface.WaterSurfaceStyle

enum class WaterButtonSize(
    val height: Dp,
    val horizontalPadding: Dp,
    val fontSizeSp: Float,
    val lineHeightSp: Float,
) {
    Small(28.dp, 10.dp, 15f, 18f),
    Medium(34.dp, 12.dp, 17f, 18f),
    Large(50.dp, 20.dp, 17f, 18f),
}

object WaterButtonDefaults {
    val DefaultHeight: Dp = 48.dp
    val DefaultHorizontalPadding: Dp = 16.dp
    val IconGap: Dp = 4.dp
    val VisualIconButtonSize: Dp = WaterDimensions.iconButtonSize // 44.dp
}

@Composable
fun WaterButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: WaterButtonSize? = null,
    style: WaterSurfaceStyle = WaterSurfaceStyle.Regular,
    emphasis: WaterEmphasis = WaterEmphasis.Regular,
    enabled: Boolean = true,
    overrideContainerColor: Color? = null,
    contentColor: Color = LocalWaterColors.current.content,
    content: @Composable RowScope.() -> Unit,
) {
    val renderer = LocalWaterSurfaceRenderer.current
    val height = size?.height ?: WaterButtonDefaults.DefaultHeight
    val hPad = size?.horizontalPadding ?: WaterButtonDefaults.DefaultHorizontalPadding
    val textStyle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = WaterFontWeights.Button,
        fontSize = (size?.fontSizeSp ?: 17f).sp,
        lineHeight = (size?.lineHeightSp ?: 18f).sp,
    )

    renderer.Render(
        spec = WaterSurfaceSpec(
            shape = WaterShapes.capsule,
            style = style,
            emphasis = emphasis,
            enabled = enabled,
            overrideContainerColor = overrideContainerColor,
        ),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(height),
        onClick = onClick,
        onLongClick = null,
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            ProvideTextStyle(textStyle) {
                Row(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = hPad),
                    horizontalArrangement = Arrangement.spacedBy(WaterButtonDefaults.IconGap),
                    verticalAlignment = Alignment.CenterVertically,
                    content = content,
                )
            }
        }
    }
}

/**
 * Circular 44.dp visual icon button wrapped with >=48.dp minimum interactive
 * touch target for Android accessibility compliance.
 */
@Composable
fun WaterIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: WaterSurfaceStyle = WaterSurfaceStyle.Navigation,
    emphasis: WaterEmphasis = WaterEmphasis.Regular,
    enabled: Boolean = true,
    size: Dp = WaterButtonDefaults.VisualIconButtonSize,
    overrideContainerColor: Color? = null,
    onLongClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val renderer = LocalWaterSurfaceRenderer.current
    Box(
        modifier = modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
        contentAlignment = Alignment.Center,
    ) {
        renderer.Render(
            spec = WaterSurfaceSpec(
                shape = CircleShape,
                style = style,
                emphasis = emphasis,
                enabled = enabled,
                overrideContainerColor = overrideContainerColor,
            ),
            modifier = Modifier.size(size),
            onClick = onClick,
            onLongClick = onLongClick,
        ) {
            Box(
                modifier = Modifier.align(Alignment.Center),
                contentAlignment = Alignment.Center,
            ) {
                content()
            }
        }
    }
}
