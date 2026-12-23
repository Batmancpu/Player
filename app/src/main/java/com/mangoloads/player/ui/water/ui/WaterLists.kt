package com.mangoloads.player.ui.water.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mangoloads.player.ui.water.core.LocalWaterColors
import com.mangoloads.player.ui.water.core.LocalWaterTextStyles
import com.mangoloads.player.ui.water.core.WaterShapes

val LocalOptionTrailingIconInset: Dp = 2.dp

@Composable
fun WaterGroupedCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = LocalWaterColors.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(WaterShapes.medium)
            .background(colors.elevatedBackground),
        content = content,
    )
}

@Composable
fun WaterOptionRow(
    title: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    showTopSeparator: Boolean = false,
    leading: (@Composable () -> Unit)? = null,
    icon: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    val colors = LocalWaterColors.current
    val styles = LocalWaterTextStyles.current
    val minHeight = if (description != null) 68.dp else 52.dp
    val separatorIndent = 20.dp +
        (if (leading != null) 32.dp else 0.dp) +
        (if (icon != null) 40.dp else 0.dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
    ) {
        if (showTopSeparator) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = separatorIndent)
                    .height(0.5.dp)
                    .background(colors.separator),
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = minHeight)
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leading != null) {
                leading()
                Spacer(Modifier.width(8.dp))
            }
            if (icon != null) {
                Box(
                    modifier = Modifier.width(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    icon()
                }
                Spacer(Modifier.width(16.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = styles.body,
                    color = colors.content,
                )
                if (!description.isNullOrBlank()) {
                    Text(
                        text = description,
                        style = styles.subheadline,
                        color = colors.secondaryContent,
                    )
                }
            }
            if (trailing != null) {
                Spacer(Modifier.width(12.dp))
                Box(modifier = Modifier.padding(end = LocalOptionTrailingIconInset)) {
                    trailing()
                }
            }
        }
    }
}
