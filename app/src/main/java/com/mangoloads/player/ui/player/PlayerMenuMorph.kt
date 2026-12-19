package com.mangoloads.player.ui.player

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.flow.first

/** Window coordinates keep the source aligned when the player has nonzero safe insets. */
internal class PlayerMenuAnchor {
    var bounds by mutableStateOf<Rect?>(null)
    var captionExclusion by mutableStateOf<Rect?>(null)
}

@Composable
internal fun Modifier.capturePlayerMenuAnchor(anchor: PlayerMenuAnchor): Modifier =
    onGloballyPositioned { if (it.isAttached) anchor.bounds = it.boundsInWindow() }

internal fun playerMenuShell(source: Rect, target: Rect, progress: Float): Rect {
    val t = progress.coerceIn(0f, 1f)
    fun mix(a: Float, b: Float, f: Float) = a + (b - a) * f
    val diameter = minOf(source.height, target.width)
    val midCenter = Offset(mix(source.center.x, target.center.x, .35f), mix(source.center.y, target.center.y, .45f))
    val lens = Rect(midCenter - Offset(diameter / 2, diameter / 2), midCenter + Offset(diameter / 2, diameter / 2))
    val a = if (t < .36f) source else lens
    val b = if (t < .36f) lens else target
    val f = if (t < .36f) t / .36f else (t - .36f) / .64f
    return Rect(mix(a.left,b.left,f), mix(a.top,b.top,f), mix(a.right,b.right,f), mix(a.bottom,b.bottom,f))
}

/** A single shell owns the optical patch. Text keeps its measured size throughout. */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun PlayerMenuMorphSurface(
    anchor: PlayerMenuAnchor,
    progress: Float,
    patches: VideoGlassPatches?,
    pageKey: Any,
    bottomClearancePx: Int,
    selectedIndex: Int?,
    content: @Composable ColumnScope.() -> Unit,
) {
    val density = LocalDensity.current
    DisposableEffect(anchor) { onDispose { anchor.captionExclusion = null } }
    var origin by remember { mutableStateOf(Offset.Zero) }
    var contentSize by remember { mutableStateOf(IntSize.Zero) }
    val pageScrolls = remember(anchor) { mutableMapOf<Any, ScrollState>() }
    val scroll = remember(pageKey, anchor) { pageScrolls.getOrPut(pageKey) { ScrollState(0) } }
    LaunchedEffect(pageKey, scroll, selectedIndex) {
        if (selectedIndex != null) {
            val maxScroll = snapshotFlow { scroll.maxValue }.first { it != Int.MAX_VALUE }
            val row = with(density) { 48.dp.roundToPx() }
            scroll.scrollTo((selectedIndex * row - row).coerceIn(0, maxScroll))
        }
    }
    val shellHeight by animateFloatAsState(
        contentSize.height.toFloat(), tween(if (progress >= 1f) 180 else 0), label = "menu height",
    )
    BoxWithConstraints(Modifier.fillMaxSize().onGloballyPositioned {
        origin = it.boundsInWindow().topLeft
    }) {
        val margin = 8.dp
        val width = minOf(260.dp, (maxWidth - margin * 2).coerceAtLeast(48.dp))
        val bottomClearance = with(density) { bottomClearancePx.coerceAtLeast(0).toDp() }
        val heightLimit = (maxHeight - margin * 2 - bottomClearance).coerceAtLeast(48.dp)
        val w = with(density) { width.roundToPx() }
        val m = with(density) { margin.roundToPx() }
        val h = shellHeight.roundToInt()
        if (h > 0) {
            val right = constraints.maxWidth - m.toFloat()
            val bottom = constraints.maxHeight - m.toFloat() - bottomClearancePx
            val target = Rect(right - w, bottom - h, right, bottom)
            SideEffect { anchor.captionExclusion = target.translate(origin) }
            val source = anchor.bounds?.translate(-origin) ?: Rect(right - w, bottom - 48f * density.density, right, bottom)
            val shell = playerMenuShell(source, target, progress)
            val radius = with(density) {
                val lens = sin(PI * progress.coerceIn(0f, 1f)).toFloat()
                val base = 24.dp.toPx() * progress + source.height * .5f * (1f - progress)
                (base + lens * 8.dp.toPx()).coerceIn(0f, minOf(shell.width, shell.height) / 2).toDp()
            }
            Box(Modifier.absoluteOffset { IntOffset(shell.left.roundToInt(), shell.top.roundToInt()) }
                .size(with(density) { shell.width.coerceAtLeast(1f).toDp() },
                    with(density) { shell.height.coerceAtLeast(1f).toDp() })
                .videoControlGlass(patches, RoundedCornerShape(radius), frosted = true))
        }
        Column(
            Modifier.align(Alignment.BottomEnd)
                .semantics { testTagsAsResourceId = true }
                .testTag("player-playback-menu")
                .padding(start = margin, top = margin, end = margin, bottom = margin + bottomClearance)
                .width(width).heightIn(max = heightLimit)
                .onSizeChanged { contentSize = it }
                .graphicsLayer { alpha = ((progress - .52f) / .40f).coerceIn(0f, 1f) }
                .verticalScroll(scroll)
                .padding(vertical = 4.dp),
            content = content,
        )
    }
}
