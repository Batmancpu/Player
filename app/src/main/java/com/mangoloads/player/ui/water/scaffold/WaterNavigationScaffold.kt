package com.mangoloads.player.ui.water.scaffold

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mangoloads.player.ui.water.core.HorizontalLayoutSideMargin
import com.mangoloads.player.ui.water.core.PortraitLayoutSideMargin
import com.mangoloads.player.ui.water.core.WaterSafeArea

@Composable
fun WaterNavigationScaffold(
    modifier: Modifier = Modifier,
    topBar: (@Composable () -> Unit)? = null,
    bottomBar: (@Composable () -> Unit)? = null,
    content: @Composable BoxScope.(PaddingValues) -> Unit,
) {
    val mode = rememberAdaptiveNavigationMode()
    val sideMargin = if (mode == WaterAdaptiveNavigationMode.BottomBarHorizontal) {
        HorizontalLayoutSideMargin
    } else {
        PortraitLayoutSideMargin
    }
    val contentPadding = rememberWaterPageContentPadding()
    val bottomInsets: WindowInsets = WaterSafeArea.bottomControlInsets()
    val headerInsets: WindowInsets = WaterSafeArea.pageHeaderInsets()

    Box(modifier = modifier.fillMaxSize()) {
        content(contentPadding)

        if (topBar != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .windowInsetsPadding(headerInsets),
            ) {
                topBar()
            }
        }

        if (bottomBar != null) {
            val bottomPad = bottomInsets.asPaddingValues().calculateBottomPadding()
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(start = sideMargin, end = sideMargin, bottom = bottomPad.coerceAtLeast(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                bottomBar()
            }
        }
    }
}
