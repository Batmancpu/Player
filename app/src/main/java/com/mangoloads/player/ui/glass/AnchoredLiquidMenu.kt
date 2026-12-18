/*
 * Anchored menu motion adapted from brrMusic IosMenu.kt and IosMenuTouch.kt
 * at 20be225bed5f188312915fe7a1449d3312e8b338 (GPL-3.0).
 */
package com.mangoloads.player.ui.glass

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.math.tanh

/** The anchor owns its layout slot while a single window overlay owns its pixels. */
@Composable
internal fun AnchoredLiquidMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    source: com.mangoloads.player.ui.glass.backdrop.Backdrop? = null,
    panelModifier: (@Composable () -> Modifier)? = null,
    menuWidth: Dp = 264.dp,
    anchor: @Composable () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val reduced = LocalReduceMotion.current
    var mounted by remember { mutableStateOf(false) }
    val progress = remember { Animatable(0f) }
    LaunchedEffect(expanded, reduced) {
        if (expanded) mounted = true
        val end = if (expanded) 1f else 0f
        if (reduced) progress.snapTo(end)
        else progress.animateTo(end, spring(dampingRatio = if (expanded) .8f else .95f,
            stiffness = if (expanded) 420f else 650f))
        if (!expanded) mounted = false
    }
    Box {
        Box(Modifier.graphicsLayer { alpha = if (expanded || mounted) 0f else 1f }
            .then(if (expanded || mounted) Modifier.clearAndSetSemantics {} else Modifier)) { anchor() }
        if (expanded || mounted) {
            var bounds by remember { mutableStateOf(IntRect.Zero) }
            val position = remember {
                object : PopupPositionProvider {
                    override fun calculatePosition(anchorBounds: IntRect, windowSize: IntSize,
                        layoutDirection: LayoutDirection, popupContentSize: IntSize): IntOffset {
                        bounds = anchorBounds
                        return IntOffset.Zero
                    }
                }
            }
            Popup(position, onDismissRequest = onDismissRequest, properties = PopupProperties(focusable = true)) {
                BoxWithConstraints(Modifier.fillMaxSize()) {
                    Box(Modifier.matchParentSize().clickable(
                        interactionSource = remember { MutableInteractionSource() }, indication = null,
                        onClickLabel = "Dismiss menu", onClick = onDismissRequest))
                    if (bounds.width > 0 && bounds.height > 0) {
                        val density = LocalDensity.current
                        val rtl = androidx.compose.ui.platform.LocalLayoutDirection.current == LayoutDirection.Rtl
                        val margin = with(density) { 11.dp.toPx() }
                        val windowWidth = constraints.maxWidth.toFloat()
                        val windowHeight = constraints.maxHeight.toFloat()
                        val width = (windowWidth - 2 * margin).coerceAtMost(with(density) { menuWidth.toPx() }).coerceAtLeast(1f)
                        var measured by remember { mutableIntStateOf(with(density) { 180.dp.roundToPx() }) }
                        val maxHeight = (windowHeight - 2 * margin).coerceAtLeast(1f)
                        val height = measured.toFloat().coerceAtMost(maxHeight)
                        val targetX = (if (rtl) bounds.left.toFloat() else bounds.right - width)
                            .coerceIn(margin, (windowWidth - margin - width).coerceAtLeast(margin))
                        val targetY = (if (bounds.top + height <= windowHeight - margin) bounds.top.toFloat()
                            else bounds.bottom - height)
                            .coerceIn(margin, (windowHeight - margin - height).coerceAtLeast(margin))
                        val p = progress.value.coerceIn(0f, 1.015f)
                        fun mix(a: Float, b: Float) = a + (b - a) * p
                        val left = mix(bounds.left.toFloat(), targetX)
                        val top = mix(bounds.top.toFloat(), targetY)
                        val w = mix(bounds.width.toFloat(), width).coerceAtLeast(1f)
                        val h = mix(bounds.height.toFloat(), height).coerceAtLeast(1f)
                        val radius = with(density) { minOf(mix(minOf(bounds.width, bounds.height) / 2f, 24.dp.toPx()), w / 2, h / 2).toDp() }
                        val shape = RoundedCornerShape(radius)
                        val glass = LocalLiquidGlassEnabled.current && isGlassSupported() && !LocalReduceDynamicBlur.current
                        val scope = rememberCoroutineScope()
                        val pull = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
                        var layout by remember { mutableStateOf<androidx.compose.ui.layout.LayoutCoordinates?>(null) }
                        val scroll = rememberScrollState()
                        Box(Modifier.absoluteOffset { IntOffset(left.roundToInt(), top.roundToInt()) }
                            .requiredSize(with(density) { w.toDp() }, with(density) { h.toDp() })
                            .then(panelModifier?.invoke() ?: if (glass) {
                                Modifier.liquidSurface(shape, source ?: LocalAppBackdrop.current,
                                    Color.White.copy(alpha = .12f), foregroundContrast = .45f)
                            } else Modifier.background(Color(0xFF252529), shape))
                            .clip(shape)
                            .onSizeChanged { }
                            .pointerInput(reduced) {
                                if (reduced) return@pointerInput
                                val limit = 12.dp.toPx()
                                val distance = 36.dp.toPx()
                                var correction: Job? = null
                                fun windowPoint(point: Offset) = layout?.takeIf { it.isAttached }?.localToWindow(point) ?: point
                                awaitEachGesture {
                                    val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                                    val start = windowPoint(down.position)
                                    val initialScroll = scroll.value
                                    var dragged = false
                                    while (true) {
                                        val event = awaitPointerEvent(PointerEventPass.Initial)
                                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                        if (change.changedToUpIgnoreConsumed()) {
                                            if (dragged && scroll.value == initialScroll) change.consume()
                                            break
                                        }
                                        if (!change.pressed) break
                                        val delta = windowPoint(change.position) - start
                                        dragged = dragged || delta.getDistance() > viewConfiguration.touchSlop
                                        if (!dragged) continue
                                        fun resist(v: Float) = limit * tanh(v / distance)
                                        val gain = if (scroll.value == initialScroll) 1f else .5f
                                        correction?.cancel()
                                        correction = scope.launch {
                                            pull.animateTo(Offset(resist(delta.x) * gain, resist(delta.y) * gain),
                                                spring(dampingRatio = .7f, stiffness = 600f))
                                        }
                                    }
                                    correction?.cancel()
                                    scope.launch { pull.animateTo(Offset.Zero, spring(dampingRatio = .65f, stiffness = 360f)) }
                                }
                            }
                            .graphicsLayer {
                                translationX = pull.value.x
                                translationY = pull.value.y
                                scaleX = 1f + kotlin.math.abs(pull.value.x) / 300f
                                scaleY = 1f + kotlin.math.abs(pull.value.y) / 300f
                            }
                            .then(Modifier.clickable(interactionSource = remember { MutableInteractionSource() },
                                indication = null) {})
                            .onGloballyPositioned { layout = it }) {
                            Column(Modifier.wrapContentSize(Alignment.TopStart, unbounded = true)
                                .width(with(density) { width.toDp() })
                                .heightIn(max = with(density) { maxHeight.toDp() })
                                .onSizeChanged { measured = it.height }
                                .verticalScroll(scroll)
                                // Reveal rows only once their full width and height fit.
                                .graphicsLayer {
                                    alpha = minOf((w / width - .90f) / .10f,
                                        (h / height - .90f) / .10f).coerceIn(0f, 1f)
                                }
                                .then(if (p < .97f) Modifier.clearAndSetSemantics {} else Modifier)
                                .padding(vertical = 8.dp), content = content)
                            if (p < .4f) {
                                Box(Modifier.absoluteOffset {
                                    IntOffset((bounds.left - left).roundToInt(), (bounds.top - top).roundToInt())
                                }.requiredSize(with(density) { bounds.width.toDp() }, with(density) { bounds.height.toDp() })
                                    .graphicsLayer { alpha = (1f - p / .4f).coerceIn(0f, 1f) }
                                    .clearAndSetSemantics {}
                                    .pointerInput(Unit) {
                                        awaitEachGesture {
                                            awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial).consume()
                                            do {
                                                val event = awaitPointerEvent(PointerEventPass.Initial)
                                                event.changes.forEach { it.consume() }
                                            } while (event.changes.any { it.pressed })
                                        }
                                    }, contentAlignment = Alignment.Center) { anchor() }
                            }
                        }
                    }
                }
            }
        }
    }
}
