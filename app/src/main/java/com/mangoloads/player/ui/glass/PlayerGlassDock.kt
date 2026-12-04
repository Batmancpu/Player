package com.mangoloads.player.ui.glass

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mangoloads.player.R
import com.mangoloads.player.ui.cinema.cinemaGlass
import com.mangoloads.player.ui.glass.floatingtabbar.LocalRaisedDockLens
import com.mangoloads.player.ui.glass.floatingtabbar.FloatingTabBar
import com.mangoloads.player.ui.glass.floatingtabbar.FloatingTabBarScrollConnection
import com.mangoloads.player.ui.glass.floatingtabbar.FloatingTabBarInlineBehavior
import com.mangoloads.player.ui.glass.floatingtabbar.rememberFloatingTabBarScrollConnection
import com.mangoloads.player.ui.glass.floatingtabbar.FloatingTabBarDefaults
import com.mangoloads.player.ui.icons.PlayerGlyph
import com.mangoloads.player.ui.icons.PlayerGlyphIcon

/** Movie-library adaptation of brrMusic's reusable collapsing Liquid Glass dock. */
@Composable
internal fun PlayerGlassDock(
    selected: Int,
    onSelected: (Int) -> Unit,
    scrollConnection: FloatingTabBarScrollConnection? = null,
    endpointsVisible: Boolean = true,
    onAnchor: (Int, Offset) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier,
) {
    val staticRail = rememberFloatingTabBarScrollConnection(inlineBehavior = FloatingTabBarInlineBehavior.Never)
    val currentSelect = rememberUpdatedState(onSelected)
    val showEndpoints = rememberUpdatedState(endpointsVisible)
    val reportAnchor = rememberUpdatedState(onAnchor)
    val labelTexts = listOf(
        stringResource(R.string.nav_home),
        stringResource(R.string.nav_movies),
        stringResource(R.string.nav_shows),
        stringResource(R.string.nav_search),
    )
    val icons = listOf(PlayerGlyph.HOME, PlayerGlyph.MOVIES, PlayerGlyph.SHOWS, PlayerGlyph.SEARCH)
    val appearance = LocalPlayerAppearance.current
    val separateSearch = scrollConnection == null && appearance.separateSearch
    val accent = Color(appearance.accent.argb)
    val selectedState = rememberUpdatedState(selected)
    val accentState = rememberUpdatedState(accent)
    val shape = RoundedCornerShape(30.dp)
    CompositionLocalProvider(LocalRaisedDockLens provides false) {
        FloatingTabBar(
            selectedTabKey = selected,
            scrollConnection = scrollConnection ?: staticRail,
            modifier = modifier,
            contentKey = separateSearch,
            tabBarContentModifier = {
                // Keep enough of the source artwork visible to read as glass while retaining a
                // darkened surface behind white navigation labels.
                if (LocalLiquidGlassEnabled.current && isGlassSupported()) {
                    Modifier.cinemaGlass(LocalAppBackdrop.current, enabled = true, shape = shape)
                } else Modifier
            },
            colors = FloatingTabBarDefaults.colors(
                backgroundColor = Color(0xFF101012),
                // Keep the resting selection legible through the layered backdrop,
                // where the same fill appears softer than in the opaque fallback.
                indicatorColor = Color.White.copy(alpha = .28f),
                selectedContentColor = Color.White,
            ),
            shapes = FloatingTabBarDefaults.shapes(tabBarShape = shape, tabShape = shape),
            sizes = FloatingTabBarDefaults.sizes(
                tabBarContentPadding = androidx.compose.foundation.layout.PaddingValues(3.dp),
                tabInlineContentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                tabExpandedContentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 13.dp, vertical = 6.dp),
                tabSpacing = 4.dp,
            ),
        ) {
            labelTexts.forEachIndexed { index, label ->
                val endpoint = index == 0 || index == labelTexts.lastIndex
                val standalone = index == labelTexts.lastIndex && separateSearch
                val icon: @Composable () -> Unit = {
                    val tint = when {
                        endpoint && !showEndpoints.value -> Color.Transparent
                        standalone && selectedState.value == index -> accentState.value
                        else -> Color.White
                    }
                    Box(Modifier.onGloballyPositioned {
                        if (endpoint && showEndpoints.value) reportAnchor.value(index, it.positionInRoot() + Offset(it.size.width / 2f, it.size.height / 2f))
                    }) { PlayerGlyphIcon(icons[index], label, size = 19.dp, tint = tint) }
                }
                val select = { if (showEndpoints.value) currentSelect.value(index) }
                if (standalone) {
                    standaloneTab(key = index, icon = icon, onClick = select)
                } else {
                    tab(
                        key = index,
                        title = {
                            Text(label,
                                color = if (endpoint && !showEndpoints.value) Color.Transparent else Color.White,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1)
                        },
                        icon = icon,
                        onClick = select,
                    )
                }
            }
        }
    }
}
