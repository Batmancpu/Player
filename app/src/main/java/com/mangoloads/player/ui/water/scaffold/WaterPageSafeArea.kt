package com.mangoloads.player.ui.water.scaffold

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.mangoloads.player.ui.water.core.IosPageHorizontalPadding
import com.mangoloads.player.ui.water.core.WaterSafeArea

@Composable
fun rememberWaterPageContentPadding(): PaddingValues {
    val headerTop = WaterSafeArea.pageHeaderInsets().asPaddingValues().calculateTopPadding()
    val bottomPadding = WaterSafeArea.bottomControlInsets().asPaddingValues().calculateBottomPadding()
    return PaddingValues(
        start = IosPageHorizontalPadding,
        end = IosPageHorizontalPadding,
        top = headerTop + WaterSafeArea.topHeaderHeight,
        bottom = bottomPadding + 72.dp,
    )
}
