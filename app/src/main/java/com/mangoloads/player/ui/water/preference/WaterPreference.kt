package com.mangoloads.player.ui.water.preference

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mangoloads.player.ui.water.core.LocalWaterColors
import com.mangoloads.player.ui.water.icons.WaterIcon
import com.mangoloads.player.ui.water.icons.WaterSymbol
import com.mangoloads.player.ui.water.ui.WaterGroupedCard
import com.mangoloads.player.ui.water.ui.WaterOptionRow

@Immutable
data class WaterPreferenceEntry<T>(
    val value: T,
    val title: String,
    val description: String? = null,
)

@Composable
fun <T> WaterListPreference(
    entries: List<WaterPreferenceEntry<T>>,
    selectedValue: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalWaterColors.current
    WaterGroupedCard(modifier = modifier) {
        Column(modifier = Modifier.fillMaxWidth()) {
            entries.forEachIndexed { index, entry ->
                val isSelected = entry.value == selectedValue
                WaterOptionRow(
                    title = entry.title,
                    description = entry.description,
                    showTopSeparator = index > 0,
                    trailing = if (isSelected) {
                        {
                            WaterIcon(
                                symbol = WaterSymbol.Checkmark,
                                contentDescription = "Selected",
                                size = 17.dp,
                                tint = colors.accent,
                            )
                        }
                    } else {
                        null
                    },
                    onClick = { onSelect(entry.value) },
                )
            }
        }
    }
}
