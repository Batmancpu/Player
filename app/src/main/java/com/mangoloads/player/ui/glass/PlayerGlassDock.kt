package com.mangoloads.player.ui.glass

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.remember
import com.mangoloads.player.ui.glass.floatingtabbar.DockMorphState
import com.mangoloads.player.ui.glass.floatingtabbar.LocalDockMorph
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.semantics.CustomAccessibilityAction
import com.mangoloads.player.R
import com.mangoloads.player.ui.glass.floatingtabbar.LocalTabPillMask
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.layout.LayoutCoordinates
import com.mangoloads.player.ui.glass.floatingtabbar.FloatingTabBar
import com.mangoloads.player.ui.glass.floatingtabbar.FloatingTabBarScrollConnection
import com.mangoloads.player.ui.glass.floatingtabbar.FloatingTabBarInlineBehavior
import com.mangoloads.player.ui.glass.floatingtabbar.rememberFloatingTabBarScrollConnection
import com.mangoloads.player.ui.glass.floatingtabbar.FloatingTabBarDefaults
import com.mangoloads.player.ui.glass.floatingtabbar.LocalTabPillCoverage
import com.mangoloads.player.ui.icons.PlayerGlyph
import com.mangoloads.player.ui.icons.PlayerGlyphIcon

/** Movie-library adaptation of brrMusic's reusable collapsing Liquid Glass dock. */
@Composable
internal fun PlayerGlassDock(
    selected: Int,
    onSelected: (Int) -> Unit,
    scrollConnection: FloatingTabBarScrollConnection? = null,
    interactive: Boolean = true,
    endpointAlpha: () -> Float = { 1f },
    reportAnchors: Boolean = true,
    onAnchor: (Int, Offset) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier,
    collapseProgress: (() -> Float)? = null,
    homeActions: () -> List<CustomAccessibilityAction> = { emptyList() },
) {
    val staticRail = rememberFloatingTabBarScrollConnection(inlineBehavior = FloatingTabBarInlineBehavior.Never)
    val currentSelect = rememberUpdatedState(onSelected)
    val canSelect = rememberUpdatedState(interactive)
    val currentEndpointAlpha = rememberUpdatedState(endpointAlpha)
    val measureAnchors = rememberUpdatedState(reportAnchors)
    val reportAnchor = rememberUpdatedState(onAnchor)
    val labelTexts = listOf(
        stringResource(R.string.nav_home),
        stringResource(R.string.nav_movies),
        stringResource(R.string.nav_shows),
        stringResource(R.string.nav_search),
    )
    val icons = listOf(PlayerGlyph.DOCK_HOME, PlayerGlyph.DOCK_MOVIES, PlayerGlyph.DOCK_SHOWS, PlayerGlyph.DOCK_SEARCH)
    val appearance = LocalPlayerAppearance.current
    val glass = LocalLiquidGlassEnabled.current && isGlassSupported() && !LocalReduceDynamicBlur.current
    val accent = Color(appearance.accent.argb)
    val selectedColor = if (glass) lerp(accent, Color.White, .06f) else accent
    val selectedState = rememberUpdatedState(selected)
    val selectedColorState = rememberUpdatedState(selectedColor)
    val shape = RoundedCornerShape(DockMetrics.corner)
    val currentHomeActions = rememberUpdatedState(homeActions)
    val morph = remember(collapseProgress, labelTexts) {
        collapseProgress?.let { DockMorphState(it, labelTexts, DockMetrics.glyph) { currentHomeActions.value() } }
    }
    CompositionLocalProvider(LocalDockMorph provides morph) {
        FloatingTabBar(
            selectedTabKey = selected,
            scrollConnection = scrollConnection ?: staticRail,
            inlineSplitLast = scrollConnection != null && collapseProgress == null,
            contentKey = labelTexts,
            modifier = modifier,
            tabBarContentModifier = {
                if (glass) Modifier.donorDockSurface(shape) else Modifier
            },
            colors = FloatingTabBarDefaults.colors(
                // The recorded page and the lens provide the background, as in brrMusic.
                backgroundColor = if (glass) Color.Transparent else Color(0xFF29292C),
                accessoryBackgroundColor = Color.Transparent,
                indicatorColor = if (glass) Color.White.copy(alpha = .12f) else accent.copy(alpha = .14f),
                selectedContentColor = selectedColor,
            ),
            elevations = FloatingTabBarDefaults.elevations(
                inlineElevation = 0.dp,
                expandedElevation = 0.dp,
            ),
            shapes = FloatingTabBarDefaults.shapes(tabBarShape = shape, tabShape = shape),
            sizes = FloatingTabBarDefaults.sizes(
                tabBarContentPadding = androidx.compose.foundation.layout.PaddingValues(DockMetrics.innerPadding),
                tabInlineContentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                tabExpandedContentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 9.dp, vertical = DockMetrics.contentVertical),
                tabSpacing = 4.dp,
            ),
        ) {
            labelTexts.forEachIndexed { index, label ->
                val endpoint = index == 0 || index == labelTexts.lastIndex
                tab(
                    key = index,
                    inlineLabel = label,
                    title = {
                        DockTinted(selectedState.value == index, glass, selectedColorState.value) { tint ->
                            Text(label, color = tint, style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = DockMetrics.labelSize, lineHeight = DockMetrics.labelLine), maxLines = 1)
                        }
                    },
                    icon = {
                        DockTinted(selectedState.value == index, glass, selectedColorState.value) { tint ->
                            Box(Modifier.onGloballyPositioned {
                                if (endpoint && measureAnchors.value && it.isAttached) {
                                    reportAnchor.value(index, it.positionInRoot() + Offset(it.size.width / 2f, it.size.height / 2f))
                                }
                            }.graphicsLayer { if (endpoint) alpha = currentEndpointAlpha.value() }) {
                                PlayerGlyphIcon(icons[index], null, size = DockMetrics.glyph, tint = tint)
                            }
                        }
                    },
                    onClick = { if (canSelect.value) currentSelect.value(index) },
                )
            }
        }
    }
}

/** Recolour only the part of each glyph covered by the moving capsule. */
@Composable
private fun DockTinted(selected: Boolean, glass: Boolean, accent: Color, content: @Composable (Color) -> Unit) {
    val mask = LocalTabPillMask.current
    val normal = Color.White.copy(alpha = .88f)
    if (!glass || mask == null || !mask.active()) {
        content(if (selected) accent else normal)
        return
    }
    var coordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
    Box(Modifier.onGloballyPositioned { coordinates = it }) {
        content(normal)
        Box(Modifier.matchParentSize().clearAndSetSemantics {}
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .drawWithContent {
                val row = mask.rowCoordinates
                val me = coordinates
                if (row == null || me == null || !row.isAttached || !me.isAttached) return@drawWithContent
                val r = mask.rect()
                if (r.width <= 0f || r.height <= 0f) return@drawWithContent
                val tl = me.localPositionOf(row, r.topLeft)
                val br = me.localPositionOf(row, r.bottomRight)
                if (br.x <= 0f || tl.x >= size.width || br.y <= 0f || tl.y >= size.height) return@drawWithContent
                drawContent()
                val outside = Path().apply {
                    fillType = PathFillType.EvenOdd
                    addRect(Rect(0f, 0f, size.width, size.height))
                    addRoundRect(RoundRect(tl.x, tl.y, br.x, br.y, CornerRadius(minOf(br.x - tl.x, br.y - tl.y) / 2f)))
                }
                drawPath(outside, Color.Black, blendMode = BlendMode.DstOut)
            }) { content(accent) }
    }
}
