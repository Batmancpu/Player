package com.mangoloads.player.ui.cinema

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource

/** Collapse state owner driving Water's GlasmioNavigationBarWithTrailingItem compactProgress. */
@Stable
internal class CinemaDockScrollState(initialIsInline: Boolean = false) {
    var isInline by mutableStateOf(initialIsInline)
        private set

    fun inline() { isInline = true }
    fun expand() { isInline = false }
}

@Composable
internal fun rememberCinemaDockScrollState(initialIsInline: Boolean = false): CinemaDockScrollState =
    remember { CinemaDockScrollState(initialIsInline) }

/** The true leading boundary, not proximity, visible-item identity or gesture direction. */
internal fun LazyListState.isAtDockTop(): Boolean =
    firstVisibleItemIndex == 0 && firstVisibleItemScrollOffset == 0 && !canScrollBackward

/**
 * A passive observer outside the real vertical LazyColumn. Both user input and
 * consumed fling steps count. Neither unconsumed overscroll nor a horizontal
 * shelf's X consumption counts. Observe only the current route, not an outgoing
 * AnimatedContent subtree. Never consume any part of a content gesture.
 */
@Composable
internal fun rememberCatalogueDockObserver(
    state: LazyListState,
    direction: CinemaDockDirection,
    dock: CinemaDockScrollState,
    active: Boolean,
    holdExpanded: () -> Boolean = { false },
    onUserVertical: () -> Unit = {},
): NestedScrollConnection {
    val current by rememberUpdatedState(active)
    val expandedOverride by rememberUpdatedState(holdExpanded)
    val userVertical by rememberUpdatedState(onUserVertical)
    LaunchedEffect(state, direction, dock, active) {
        if (!active) return@LaunchedEffect
        var entering = true
        snapshotFlow { state.isAtDockTop() }.collect { atTop ->
            if (!current) return@collect
            if (atTop) {
                direction.reset()
                if (dock.isInline) dock.expand()
            } else if (entering && !dock.isInline && !expandedOverride()) {
                // Route restoration may be at a saved nonzero position.
                dock.inline()
            }
            entering = false
        }
    }
    return remember(state, direction, dock) {
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                if (current && consumed.y != 0f) {
                    if (source == NestedScrollSource.UserInput) userVertical()
                    if (expandedOverride()) return Offset.Zero
                    when (direction.consume(consumed.y, dock.isInline, state.isAtDockTop())) {
                        true -> dock.inline()
                        false -> dock.expand()
                        null -> Unit
                    }
                }
                return Offset.Zero
            }
        }
    }
}

