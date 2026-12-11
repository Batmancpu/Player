/*
 * Anchored menu motion adapted from brrMusic's IosMenu.kt and IosMenuTouch.kt
 * at 20be225bed5f188312915fe7a1449d3312e8b338 (GPL-3.0).
 */
package com.mangoloads.player.ui.glass

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.mangoloads.player.ui.glass.backdrop.Backdrop
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.sign

/** The backdrop is recorded by the underlying route before this popup is drawn. */
@Composable
internal fun LiquidMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    source: Backdrop? = null,
    panelModifier: (@Composable () -> Modifier)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val reduceMotion = LocalReduceMotion.current
    var mounted by remember { mutableStateOf(expanded) }
    val reveal = remember { Animatable(if (expanded) 1f else 0f) }
    LaunchedEffect(expanded, reduceMotion) {
        if (expanded) mounted = true
        val target = if (expanded) 1f else 0f
        if (reduceMotion) reveal.snapTo(target) else reveal.animateTo(
            target,
            spring(dampingRatio = if (expanded) .74f else .92f, stiffness = if (expanded) 400f else 630f),
        )
        if (!expanded) mounted = false
    }
    if (!mounted && !expanded) return

    val shape = remember { RoundedCornerShape(24.dp) }
    val glass = LocalLiquidGlassEnabled.current && isGlassSupported() && !LocalReduceDynamicBlur.current
    val margin = with(LocalDensity.current) { 8.dp.roundToPx() }
    var origin by remember { mutableStateOf(TransformOrigin(1f, 0f)) }
    val position = remember(margin) {
        object : PopupPositionProvider {
            override fun calculatePosition(anchorBounds: IntRect, windowSize: IntSize,
                layoutDirection: LayoutDirection, popupContentSize: IntSize): IntOffset {
                val maxX = (windowSize.width - popupContentSize.width - margin).coerceAtLeast(margin)
                val maxY = (windowSize.height - popupContentSize.height - margin).coerceAtLeast(margin)
                val below = anchorBounds.bottom + popupContentSize.height <= windowSize.height - margin
                val preferredX = if (layoutDirection == LayoutDirection.Ltr) {
                    anchorBounds.right - popupContentSize.width
                } else anchorBounds.left
                val x = preferredX.coerceIn(margin, maxX)
                val y = (if (below) anchorBounds.bottom else anchorBounds.top - popupContentSize.height)
                    .coerceIn(margin, maxY)
                val pivotX = ((anchorBounds.left + anchorBounds.width / 2f - x) / popupContentSize.width.coerceAtLeast(1))
                    .coerceIn(0f, 1f)
                origin = TransformOrigin(pivotX, if (below) 0f else 1f)
                return IntOffset(x, y)
            }
        }
    }
    val scope = rememberCoroutineScope()
    val offset = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
    val stretch = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
    var layout by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val scroll = rememberScrollState()
    Popup(position, onDismissRequest = onDismissRequest, properties = PopupProperties(focusable = true)) {
        Column(
            Modifier.sizeIn(minWidth = 184.dp, maxWidth = 280.dp)
                .onGloballyPositioned { layout = it }
                .graphicsLayer {
                    val progress = reveal.value.coerceIn(0f, 1.04f)
                    val grow = .36f + .64f * progress
                    transformOrigin = origin
                    compositingStrategy = CompositingStrategy.ModulateAlpha
                    alpha = (progress * 1.45f).coerceIn(0f, 1f)
                    scaleX = grow * (1f + stretch.value.x)
                    scaleY = grow * (1f + stretch.value.y)
                    translationX = offset.value.x + (origin.pivotFractionX - .5f) * size.width * grow * stretch.value.x
                    translationY = offset.value.y + (origin.pivotFractionY - .5f) * size.height * grow * stretch.value.y
                }
                .pointerInput(reduceMotion) {
                    if (reduceMotion) return@pointerInput
                    val follow = spring<Offset>(dampingRatio = .6f, stiffness = 500f)
                    val settle = spring<Offset>(dampingRatio = .34f, stiffness = 260f)
                    val dead = 6.dp.toPx()
                    val limit = 12.dp.toPx()
                    var correction: Job? = null
                    fun inWindow(p: Offset) = layout?.takeIf { it.isAttached }?.localToWindow(p) ?: p
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                        val start = inWindow(down.position)
                        val startingScroll = scroll.value
                        var dragged = false
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (change.changedToUpIgnoreConsumed()) {
                                if (dragged && scroll.value == startingScroll) change.consume()
                                break
                            }
                            if (!change.pressed) break
                            val delta = inWindow(change.position) - start
                            dragged = dragged || delta.getDistance() > viewConfiguration.touchSlop
                            if (!dragged) continue
                            val gain = if (scroll.value == startingScroll) 1f else .6f
                            fun soft(value: Float) = (abs(value) - dead).coerceAtLeast(0f) * sign(value)
                            val dx = soft(delta.x) * gain
                            val dy = soft(delta.y) * gain
                            val tx = (dx * .07f).coerceIn(-limit, limit)
                            val ty = (dy * .07f).coerceIn(-limit, limit)
                            val sx = (abs(dx) / size.width.coerceAtLeast(1) * .22f).coerceAtMost(.06f)
                            val sy = (abs(dy) / size.height.coerceAtLeast(1) * .22f).coerceAtMost(.06f)
                            correction?.cancel()
                            correction = scope.launch {
                                launch { offset.animateTo(Offset(tx, ty), follow) }
                                stretch.animateTo(Offset(sx - .5f * sy, sy - .5f * sx), follow)
                            }
                        }
                        correction?.cancel()
                        correction = scope.launch {
                            launch { offset.animateTo(Offset.Zero, settle) }
                            stretch.animateTo(Offset.Zero, settle)
                        }
                    }
                }
                .then(panelModifier?.invoke() ?: if (glass) {
                    Modifier.liquidSurface(shape, source ?: LocalAppBackdrop.current, Color.White.copy(alpha = .12f), foregroundContrast = .45f)
                } else Modifier.background(Color(0xFF252529), shape))
                .verticalScroll(scroll)
                .padding(vertical = 8.dp),
            content = content,
        )
    }
}
