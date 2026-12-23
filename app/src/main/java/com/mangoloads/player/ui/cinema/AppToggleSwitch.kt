package com.mangoloads.player.ui.cinema

import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

/**
 * Reusable Apple-style toggle switch for dark settings surfaces.
 * ON: white thumb on the right, vibrant Apple green track (#34C759).
 * OFF: light silver thumb (#D1D1D6) on the left, dark charcoal track (#3A3A3C) with subtle border (#48484A).
 */
@Composable
internal fun AppToggleSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier,
        enabled = enabled,
        colors = SwitchDefaults.colors(
            checkedThumbColor = Color(0xFFFFFFFF),
            checkedTrackColor = Color(0xFF34C759),
            checkedBorderColor = Color.Transparent,
            uncheckedThumbColor = Color(0xFFD1D1D6),
            uncheckedTrackColor = Color(0xFF3A3A3C),
            uncheckedBorderColor = Color(0xFF48484A),
            disabledCheckedThumbColor = Color.White.copy(alpha = 0.6f),
            disabledCheckedTrackColor = Color(0xFF34C759).copy(alpha = 0.4f),
            disabledUncheckedThumbColor = Color(0xFFD1D1D6).copy(alpha = 0.4f),
            disabledUncheckedTrackColor = Color(0xFF3A3A3C).copy(alpha = 0.4f),
        ),
    )
}
