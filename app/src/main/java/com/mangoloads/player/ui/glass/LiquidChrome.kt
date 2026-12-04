package com.mangoloads.player.ui.glass

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.mangoloads.player.ui.glass.backdrop.Backdrop

/** A popup samples its parent screen, which is recorded without the popup. */
@Composable
internal fun LiquidMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    source: Backdrop? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(24.dp)
    val glass = LocalLiquidGlassEnabled.current && isGlassSupported() && !LocalReduceDynamicBlur.current
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        shape = shape,
        containerColor = if (glass) Color.Transparent else Color(0xFF252529),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        modifier = if (glass) {
            Modifier.liquidSurface(shape, source ?: LocalAppBackdrop.current, Color(0xA01A1A20))
        } else Modifier,
        content = content,
    )
}
