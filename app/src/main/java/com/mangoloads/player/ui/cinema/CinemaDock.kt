package com.mangoloads.player.ui.cinema

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.mangoloads.player.R
import com.mangoloads.player.ui.glass.LocalPlayerAppearance
import com.mangoloads.player.ui.glass.LocalReduceMotion
import io.github.neoruaa.glasmio.glass.GlasmioBackdropProvider
import io.github.neoruaa.glasmio.glass.render.Backdrop
import io.github.neoruaa.glasmio.icons.SfSymbol
import io.github.neoruaa.glasmio.scaffold.GlasmioAdaptiveNavigationDefaults
import io.github.neoruaa.glasmio.scaffold.GlasmioNavigationBarWithTrailingItem
import io.github.neoruaa.glasmio.scaffold.glasmioNavigationBarBottomMargin
import io.github.neoruaa.glasmio.scaffold.glasmioNavigationBarStyle
import io.github.neoruaa.glasmio.ui.GlasmioTabItem

@Composable
internal fun CinemaDock(
    selected: Int,
    collapsed: Boolean,
    source: Backdrop,
    glass: Boolean,
    onSelected: (Int, Boolean) -> Unit,
    modifier: Modifier = Modifier,
    mergeSearchIntoDock: Boolean = LocalPlayerAppearance.current.mergeSearchIntoDock,
    homeActions: () -> List<CustomAccessibilityAction> = { emptyList() },
) {
    val reduceMotion = LocalReduceMotion.current || !LocalPlayerAppearance.current.glassMotion
    val progress = animateFloatAsState(
        targetValue = if (collapsed) 1f else 0f,
        animationSpec = if (reduceMotion) snap() else spring(dampingRatio = 0.72f, stiffness = 320f),
        label = "Library dock",
    )
    val reduced by rememberUpdatedState(reduceMotion)
    val target by rememberUpdatedState(if (collapsed) 1f else 0f)
    val compactProgress = remember(progress) {
        androidx.compose.runtime.derivedStateOf {
            if (reduced) target else progress.value.coerceIn(0f, 1f)
        }
    }
    val homeLabel = stringResource(R.string.nav_home)
    val moviesLabel = stringResource(R.string.nav_movies)
    val showsLabel = stringResource(R.string.nav_shows)
    val searchLabel = stringResource(R.string.nav_search)
    val items = remember(selected, homeLabel, moviesLabel, showsLabel) {
        listOf(
            GlasmioTabItem(0, homeLabel, if (selected == 0) SfSymbol.HouseFilled else SfSymbol.House),
            GlasmioTabItem(1, moviesLabel, if (selected == 1) SfSymbol.SquareStackFilled else SfSymbol.SquareStack),
            GlasmioTabItem(2, showsLabel, SfSymbol.Layers),
        )
    }
    val trailingSearch = remember(searchLabel) {
        GlasmioTabItem(3, searchLabel, SfSymbol.Search)
    }
    val bottomMargin = glasmioNavigationBarBottomMargin(WindowInsets.navigationBars)
    val sideMargin = GlasmioAdaptiveNavigationDefaults.HorizontalLayoutSideMargin
    val actions = homeActions()

    GlasmioBackdropProvider(backdrop = source) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .then(
                    if (actions.isNotEmpty()) Modifier.semantics { customActions = actions } else Modifier,
                ),
            contentAlignment = Alignment.BottomCenter,
        ) {
            GlasmioNavigationBarWithTrailingItem(
                items = items,
                trailingItem = trailingSearch,
                selectedKey = selected,
                onSelected = { index -> onSelected(index, compactProgress.value >= 0.74f) },
                onReselect = { index -> onSelected(index, compactProgress.value >= 0.74f) },
                onExpand = { onSelected(selected, true) },
                compactProgress = compactProgress,
                style = glasmioNavigationBarStyle(),
                detachTrailingItem = !mergeSearchIntoDock,
                backdrop = source,
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .padding(horizontal = sideMargin.coerceAtMost(20.dp))
                    .padding(bottom = bottomMargin),
            )
        }
    }
}

