package com.mangoloads.player.ui.cinema

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.IconButton
import androidx.compose.runtime.*
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.res.stringResource
import com.mangoloads.player.R
import androidx.compose.ui.unit.dp
import com.mangoloads.player.ui.glass.LocalReduceMotion
import com.mangoloads.player.ui.glass.PlayerGlassDock
import com.mangoloads.player.ui.glass.backdrop.Backdrop
import com.mangoloads.player.ui.glass.glassJelly
import com.mangoloads.player.ui.glass.liquidGlass
import com.mangoloads.player.ui.icons.PlayerGlyph
import com.mangoloads.player.ui.icons.PlayerGlyphIcon

@Composable
internal fun CinemaDock(
    selected: Int,
    collapsed: Boolean,
    source: Backdrop,
    glass: Boolean,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = LocalReduceMotion.current
    val progress = animateFloatAsState(
        if (collapsed) 1f else 0f,
        if (reduceMotion) snap() else spring(dampingRatio = .83f, stiffness = 195f, visibilityThreshold = .002f),
        label = "Library dock",
    )
    var origin by remember { mutableStateOf(Offset.Zero) }
    val anchors = remember { mutableStateMapOf<Int, Offset>() }
    val railInteractive by remember { derivedStateOf { progress.value < .55f } }
    val expanded by remember { derivedStateOf { progress.value < .002f } }
    val railVisible by remember { derivedStateOf { progress.value < .94f } }
    val cornersVisible by remember { derivedStateOf { progress.value > .005f } }
    BoxWithConstraints(
        modifier.fillMaxWidth().height(80.dp).onGloballyPositioned { if (it.isAttached) origin = it.positionInRoot() },
    ) {
        val width = maxWidth
        if (railVisible) {
            PlayerGlassDock(
                selected = selected,
                onSelected = onSelected,
                interactive = railInteractive,
                endpointAlpha = { 1f - smoothDockPhase(progress.value, .015f, .16f) },
                reportAnchors = expanded,
                onAnchor = { index, center -> anchors[index] = center },
                modifier = Modifier.align(Alignment.BottomCenter)
                    .padding(horizontal = 18.dp, vertical = 12.dp).widthIn(max = 520.dp).fillMaxWidth()
                    .then(if (!railInteractive) Modifier.semantics { hideFromAccessibility() } else Modifier)
                    .glassJelly(trackChildDrag = true)
                    .graphicsLayer {
                        val p = progress.value.coerceIn(0f, 1f)
                        compositingStrategy = CompositingStrategy.ModulateAlpha
                        transformOrigin = TransformOrigin(.5f, .5f)
                        alpha = 1f - smoothDockPhase(p, .21f, .93f)
                        scaleX = 1f + .035f * p
                        scaleY = 1f - .32f * p
                    },
            )
        }
        if (cornersVisible) {
            for (home in listOf(true, false)) {
                val index = if (home) 0 else 3
                val fallback = if (home) width * .16f else width * .84f
                val endpoint = if (home) 40.dp else width - 40.dp
                val label = if (home) "Home" else "Search"
                val isSelected = index == selected
                val selectionState = stringResource(if (isSelected) R.string.nav_item_selected else R.string.nav_item_not_selected)
                IconButton(
                    onClick = { onSelected(index) },
                    enabled = !railInteractive,
                    modifier = Modifier.align(AbsoluteAlignment.TopLeft)
                        .graphicsLayer {
                            val p = progress.value.coerceIn(0f, 1f)
                            val start = anchors[index]?.minus(origin) ?: Offset(fallback.toPx(), 34.dp.toPx())
                            val x = start.x + (endpoint.toPx() - start.x) * p
                            val arc = if (reduceMotion) 0f else 4.dp.toPx() * 4f * p * (1f - p)
                            val y = start.y + (43.dp.toPx() - start.y) * p - arc
                            translationX = x - size.width / 2f
                            translationY = y - size.height / 2f
                            compositingStrategy = CompositingStrategy.ModulateAlpha
                            alpha = smoothDockPhase(p, .015f, .16f)
                        }.glassJelly().size(48.dp).semantics {
                            if (railInteractive) hideFromAccessibility() else {
                                contentDescription = label
                                this.selected = isSelected
                                stateDescription = selectionState
                                testTagsAsResourceId = true
                                testTag = "player-dock-tab-$index"
                            }
                        },
                ) {
                    Box(Modifier.matchParentSize().graphicsLayer {
                        val bridgeRelease = smoothDockPhase(progress.value, .12f, .76f)
                        alpha = bridgeRelease
                        scaleX = .72f + .28f * bridgeRelease
                        scaleY = .78f + .22f * bridgeRelease
                    }.then(
                        if (glass) Modifier.liquidGlass(CircleShape, source = source)
                        else Modifier.cinemaGlass(source, enabled = false),
                    ))
                    PlayerGlyphIcon(if (home) PlayerGlyph.HOME else PlayerGlyph.SEARCH,
                        null, size = 19.dp, tint = Color.White)
                }
            }
        }
    }
}

private fun smoothDockPhase(progress: Float, start: Float, end: Float): Float {
    val t = ((progress - start) / (end - start)).coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}
