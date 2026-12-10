package com.mangoloads.player.ui.cinema

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import com.mangoloads.player.ui.glass.floatingtabbar.FloatingTabBarScrollConnection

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
    dock: FloatingTabBarScrollConnection,
    active: Boolean,
): NestedScrollConnection {
    val current by rememberUpdatedState(active)
    return remember(state, direction, dock) {
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                if (current && consumed.y != 0f) {
                    when (direction.consume(consumed.y, dock.isInline, !state.canScrollBackward)) {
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
