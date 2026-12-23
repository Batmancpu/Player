package com.mangoloads.player.ui.water.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mangoloads.player.ui.water.core.LocalWaterColors
import com.mangoloads.player.ui.water.core.LocalWaterTextStyles
import com.mangoloads.player.ui.water.icons.WaterIcon
import com.mangoloads.player.ui.water.icons.WaterSymbol

@Composable
fun WaterContentUnavailableView(
    title: String,
    modifier: Modifier = Modifier,
    symbol: WaterSymbol? = null,
    description: String? = null,
    action: (@Composable () -> Unit)? = null,
) {
    val colors = LocalWaterColors.current
    val styles = LocalWaterTextStyles.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 440.dp)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (symbol != null) {
            WaterIcon(
                symbol = symbol,
                contentDescription = null,
                size = 42.dp,
                tint = colors.secondaryContent,
            )
        }
        Text(
            text = title,
            style = styles.title2,
            color = colors.content,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading() },
        )
        if (!description.isNullOrBlank()) {
            Text(
                text = description,
                style = styles.subheadline,
                color = colors.secondaryContent,
                textAlign = TextAlign.Center,
            )
        }
        if (action != null) {
            action()
        }
    }
}
