package com.mangoloads.player.ui.cinema

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.neoruaa.glasmio.icons.SfIcon
import io.github.neoruaa.glasmio.icons.SfSymbol
import io.github.neoruaa.glasmio.ui.GlasmioBottomSheet
import io.github.neoruaa.glasmio.ui.GlasmioSheetToolbarButton
import io.github.neoruaa.glasmio.ui.GlasmioSheetTopToolbar
import io.github.neoruaa.glasmio.ui.GlasmioSheetValue
import io.github.neoruaa.glasmio.ui.rememberGlasmioSheetState

/** Opens as a translucent glass half-sheet that drags up cleanly to full height for longer synopses. */
@Composable
internal fun CinemaSynopsisSheet(title: String, synopsis: String, onDismiss: () -> Unit) {
    val scroll = rememberScrollState()
    val blurRangePx = with(LocalDensity.current) { 56.dp.toPx() }.coerceAtLeast(1f)
    val blurProgress = (scroll.value / blurRangePx).coerceIn(0f, 1f)
    val sheetState = rememberGlasmioSheetState(
        skipPartiallyExpanded = false,
        initialValue = GlasmioSheetValue.Medium,
    )
    com.mangoloads.player.ui.theme.PlayerSheetGlassColors {
        GlasmioBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = sheetState,
            skipPartiallyExpanded = false,
            title = title,
            topBarBlurProgress = blurProgress,
            topBar = {
                GlasmioSheetTopToolbar(
                    title = title,
                    actions = {
                        GlasmioSheetToolbarButton(onClick = onDismiss) {
                            SfIcon(SfSymbol.Close, contentDescription = "Close synopsis", size = 18.dp, tint = Color.White)
                        }
                    },
                )
            },
        ) {
            val topInset = io.github.neoruaa.glasmio.ui.LocalGlasmioSheetContentPadding.current.calculateTopPadding()
            Column(
                Modifier.fillMaxWidth().weight(1f, fill = false).verticalScroll(scroll)
                    .padding(top = topInset + 8.dp, start = 24.dp, end = 24.dp, bottom = 20.dp),
            ) {
                Text(
                    synopsis.ifBlank { "Synopsis unavailable." },
                    color = Color(0xFFE8E8EE),
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 17.sp, lineHeight = 24.sp),
                )
            }
        }
    }
}
