package com.mangoloads.player.ui.water.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mangoloads.player.ui.water.core.LocalWaterColors
import com.mangoloads.player.ui.water.core.LocalWaterTextStyles
import com.mangoloads.player.ui.water.core.WaterDimensions
import com.mangoloads.player.ui.water.core.WaterShapes
import com.mangoloads.player.ui.water.icons.WaterIcon
import com.mangoloads.player.ui.water.icons.WaterSymbol
import com.mangoloads.player.ui.water.surface.LocalWaterSurfaceRenderer
import com.mangoloads.player.ui.water.surface.WaterSurfaceSpec
import com.mangoloads.player.ui.water.surface.WaterSurfaceStyle

@Composable
fun WaterSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Search",
    active: Boolean = false,
    onClear: (() -> Unit)? = null,
    leadingToken: (@Composable () -> Unit)? = null,
) {
    val colors = LocalWaterColors.current
    val styles = LocalWaterTextStyles.current
    val renderer = LocalWaterSurfaceRenderer.current

    val inactiveBg by animateColorAsState(
        targetValue = if (active) colors.elevatedBackground else colors.segmentedControlBackground,
        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
        label = "waterSearchBarBg",
    )

    renderer.Render(
        spec = WaterSurfaceSpec(
            shape = WaterShapes.capsule,
            style = if (active) WaterSurfaceStyle.Navigation else WaterSurfaceStyle.Clear,
            overrideContainerColor = inactiveBg,
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(WaterDimensions.controlHeight),
        onClick = null,
        onLongClick = null,
    ) {
        Row(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            WaterIcon(
                symbol = WaterSymbol.Search,
                contentDescription = null,
                size = 16.dp,
                tint = colors.secondaryContent,
            )
            if (leadingToken != null) {
                leadingToken()
            }
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = styles.body,
                        color = colors.secondaryContent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = styles.body.copy(color = colors.content),
                    cursorBrush = SolidColor(colors.accent),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (query.isNotEmpty() && onClear != null) {
                WaterIcon(
                    symbol = WaterSymbol.Close,
                    contentDescription = "Clear search",
                    size = 16.dp,
                    tint = colors.secondaryContent,
                    modifier = Modifier.clickable(onClick = onClear),
                )
            }
        }
    }
}

@Composable
fun WaterSearchToken(
    label: String,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalWaterColors.current
    val styles = LocalWaterTextStyles.current
    Row(
        modifier = modifier
            .clip(WaterShapes.capsule)
            .background(colors.accent.copy(alpha = 0.14f))
            .clickable(onClick = onRemove)
            .padding(horizontal = 9.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = styles.footnote,
            color = colors.accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.widthIn(max = 120.dp),
        )
        Spacer(Modifier.width(5.dp))
        WaterIcon(
            symbol = WaterSymbol.Close,
            contentDescription = "Remove filter $label",
            size = 10.dp,
            tint = colors.accent,
        )
    }
}
