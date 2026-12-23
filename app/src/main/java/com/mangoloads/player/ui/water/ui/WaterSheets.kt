package com.mangoloads.player.ui.water.ui

import android.os.Build
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mangoloads.player.ui.water.core.LocalWaterColors
import com.mangoloads.player.ui.water.core.WaterDimensions

@Composable
fun rememberDialogHorizontalCutoutFallback(): Pair<Dp, Dp> {
    val view = LocalView.current
    val density = LocalDensity.current
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return 0.dp to 0.dp
    val cutout = view.rootWindowInsets?.displayCutout ?: return 0.dp to 0.dp
    return with(density) {
        cutout.safeInsetLeft.toDp() to cutout.safeInsetRight.toDp()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WaterBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    title: String? = null,
    trailingActions: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = LocalWaterColors.current
    val (cutoutStart, cutoutEnd) = rememberDialogHorizontalCutoutFallback()

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        shape = RoundedCornerShape(
            topStart = WaterDimensions.sheetCornerRadius,
            topEnd = WaterDimensions.sheetCornerRadius,
        ),
        containerColor = colors.elevatedBackground,
        contentColor = colors.content,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = cutoutStart, end = cutoutEnd),
        ) {
            if (!title.isNullOrBlank()) {
                Box(modifier = Modifier.offset(y = (-5).dp)) {
                    WaterTopBar(
                        title = title,
                        style = WaterTopBarStyle.Default,
                        trailingActions = trailingActions,
                    )
                }
            }
            content()
        }
    }
}
