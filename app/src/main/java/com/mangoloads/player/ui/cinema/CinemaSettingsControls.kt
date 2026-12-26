package com.mangoloads.player.ui.cinema

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import io.github.neoruaa.glasmio.preference.GlasmioSwitchPreference
import io.github.neoruaa.glasmio.ui.GlasmioCardTitle
import io.github.neoruaa.glasmio.ui.GlasmioGroupedList
import io.github.neoruaa.glasmio.ui.GlasmioListRow

@Composable
internal fun CinemaSettingsGroup(label: String? = null, content: @Composable ColumnScope.() -> Unit) {
    if (label != null) {
        GlasmioCardTitle(title = label)
    }
    GlasmioGroupedList(content = content)
}

@Composable
internal fun CinemaSettingsAction(title: String, onClick: () -> Unit) {
    GlasmioListRow(
        title = title,
        onClick = onClick,
        showDisclosure = true,
    )
}

@Composable
internal fun CinemaSettingsSwitch(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    GlasmioSwitchPreference(
        title = { Text(label) },
        checked = checked,
        onCheckedChange = onChange,
        rowClickable = true,
        switchContentDescription = label,
        switchOnTintColor = Color(0xFF34C759),
    )
}

