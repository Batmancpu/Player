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
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.mangoloads.player.ui.glass.LocalReduceMotion
import com.mangoloads.player.ui.glass.PlayerGlassDock
import com.mangoloads.player.ui.glass.backdrop.Backdrop
import com.mangoloads.player.ui.glass.glassJelly
import com.mangoloads.player.ui.glass.liquidGlass
import com.mangoloads.player.ui.icons.PlayerGlyph
import com.mangoloads.player.ui.icons.PlayerGlyphIcon
import kotlin.math.roundToInt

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
    val progress by animateFloatAsState(
        if (collapsed) 1f else 0f,
        if (reduceMotion) snap() else spring(dampingRatio = .69f, stiffness = 320f, visibilityThreshold = .005f),
        label = "Library dock",
    )
    var origin by remember { mutableStateOf(Offset.Zero) }
    val anchors = remember { mutableStateMapOf<Int, Offset>() }
    val railInteractive = !collapsed && progress <= .015f
    BoxWithConstraints(
        modifier.fillMaxWidth().height(80.dp).onGloballyPositioned { origin = it.positionInRoot() },
    ) {
        val width = maxWidth
        if (progress < .98f || !collapsed) {
            PlayerGlassDock(
                selected = selected,
                onSelected = onSelected,
                endpointsVisible = railInteractive,
                onAnchor = { index, center -> anchors[index] = center },
                modifier = Modifier.align(Alignment.BottomCenter)
                    .padding(horizontal = 18.dp, vertical = 12.dp).widthIn(max = 520.dp).fillMaxWidth()
                    .then(if (!railInteractive) Modifier.semantics { hideFromAccessibility() } else Modifier)
                    .graphicsLayer {
                        val p = progress.coerceIn(0f, 1f)
                        compositingStrategy = CompositingStrategy.ModulateAlpha
                        transformOrigin = TransformOrigin(.5f, .7f)
                        alpha = (1f - p * 1.42f).coerceAtLeast(0f)
                        scaleX = 1f - .095f * p
                        scaleY = 1f - .12f * p
                    },
            )
        }
        if (!railInteractive) {
            for (home in listOf(true, false)) {
                val index = if (home) 0 else 3
                val fallback = if (home) width * .16f else width * .84f
                val endpoint = if (home) 40.dp else width - 40.dp
                val label = if (home) "Home" else "Search"
                IconButton(
                    onClick = { onSelected(index) },
                    modifier = Modifier.align(AbsoluteAlignment.TopLeft)
                        .absoluteOffset {
                            val p = progress.coerceIn(0f, 1f)
                            val start = anchors[index]?.minus(origin) ?: Offset(fallback.toPx(), 34.dp.toPx())
                            val x = start.x + (endpoint.toPx() - start.x) * p
                            val arc = if (reduceMotion) 0f else 6.dp.toPx() * 4f * p * (1f - p)
                            val y = start.y + (43.dp.toPx() - start.y) * p - arc
                            IntOffset((x - 24.dp.toPx()).roundToInt(), (y - 24.dp.toPx()).roundToInt())
                        }.glassJelly().size(48.dp).semantics { contentDescription = label }.then(
                            if (glass) Modifier.liquidGlass(CircleShape, source = source)
                            else Modifier.cinemaGlass(source, enabled = false),
                        ),
                ) {
                    PlayerGlyphIcon(if (home) PlayerGlyph.HOME else PlayerGlyph.SEARCH,
                        null, size = 19.dp, tint = Color.White)
                }
            }
        }
    }
}
