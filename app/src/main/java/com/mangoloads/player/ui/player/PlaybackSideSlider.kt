package com.mangoloads.player.ui.player

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mangoloads.player.ui.glass.LocalPlayerAppearance
import com.mangoloads.player.ui.glass.LocalReduceMotion

/** The material can stretch; the input bounds, label and track never move with the material. */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun PlaybackSideSlider(
    modifier: Modifier,
    kind: PlaybackAdjustmentKind,
    label: String,
    readbackLabel: String,
    valueLabel: String,
    fraction: Float,
    enabled: Boolean,
    steps: Int,
    height: Dp,
    surfaceStretch: Float,
    onRequest: (Float) -> Boolean,
    onTouch: (Boolean) -> Unit,
    material: @Composable Modifier.() -> Modifier,
) {
    val reduceMotion = LocalReduceMotion.current || !LocalPlayerAppearance.current.glassMotion
    var pulling by remember(kind) { mutableStateOf<PlaybackSidePosition?>(null) }
    val requested by rememberUpdatedState(onRequest)
    val activity by rememberUpdatedState(onTouch)
    val elasticity by animateFloatAsState(
        targetValue = if (reduceMotion) 0f else pulling?.stretch ?: surfaceStretch,
        animationSpec = if (reduceMotion || pulling != null || surfaceStretch != 0f) snap() else spring(dampingRatio = .67f, stiffness = 390f),
        label = "Playback side material return",
    )
    val topInset = 29.dp
    val bottomInset = 28.dp
    Box(
        modifier.width(76.dp).height(height)
            // The drawn percent is decorative. Keep the label, value and range on this
            // single adjustable Android node rather than a generated merged-label child.
            .semantics {
                testTagsAsResourceId = true
                testTag = if (kind == PlaybackAdjustmentKind.MEDIA_VOLUME) "player-side-slider-volume"
                    else "player-side-slider-brightness"
                contentDescription = label
                stateDescription = readbackLabel
                progressBarRangeInfo = ProgressBarRangeInfo(fraction, 0f..1f, steps)
                if (enabled) setProgress { next ->
                    val accepted = requested(next)
                    if (accepted) activity(false)
                    accepted
                } else disabled()
            }
            .onGloballyPositioned { android.util.Log.i("PlaybackSideProbe", "layout kind=$kind pos=${it.localToWindow(androidx.compose.ui.geometry.Offset.Zero)} size=${it.size}") }
            .pointerInput(kind, enabled, height) {
                awaitEachGesture {
                    val first = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    android.util.Log.i("PlaybackSideProbe", "down kind=$kind enabled=$enabled y=${first.position.y} height=${size.height}")
                    first.consume()
                    // Even a fixed system route must not pass a left-slider touch
                    // through to the underlying brightness gesture.
                    if (!enabled) return@awaitEachGesture
                    val top = topInset.toPx()
                    val bottom = size.height - bottomInset.toPx()
                    val initial = PlaybackSidePosition.fromY(first.position.y, top, bottom) ?: return@awaitEachGesture
                    activity(true)
                    try {
                        pulling = initial
                        val accepted = requested(initial.fraction)
                        android.util.Log.i("PlaybackSideProbe", "request kind=$kind fraction=${initial.fraction} accepted=$accepted")
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            val change = event.changes.firstOrNull { it.id == first.id } ?: break
                            if (!change.pressed) { change.consume(); break }
                            val position = PlaybackSidePosition.fromY(change.position.y, top, bottom) ?: break
                            change.consume()
                            pulling = position
                            requested(position.fraction)
                        }
                    } finally {
                        pulling = null
                        activity(false)
                    }
                }
            },
    ) {
        Box(
            Modifier.align(Alignment.TopCenter).width(38.dp).height(height - 16.dp)
                .graphicsLayer {
                    val stretch = elasticity.coerceIn(-1f, 1f)
                    transformOrigin = TransformOrigin(.5f, if (stretch > 0f) 1f else 0f)
                    scaleY = 1f + kotlin.math.abs(stretch) * .075f
                }.material(),
        )
        Canvas(Modifier.fillMaxSize()) {
            val top = topInset.toPx()
            val bottom = size.height - bottomInset.toPx()
            if (bottom > top) {
                val x = center.x
                val iconY = 15.dp.toPx()
                val dpPx = 1.dp.toPx()
                if (kind == PlaybackAdjustmentKind.MEDIA_VOLUME) {
                    drawPath(Path().apply {
                        moveTo(x - 7f * dpPx, iconY - 2f * dpPx)
                        lineTo(x - 4f * dpPx, iconY - 2f * dpPx)
                        lineTo(x, iconY - 5f * dpPx)
                        lineTo(x, iconY + 5f * dpPx)
                        lineTo(x - 4f * dpPx, iconY + 2f * dpPx)
                        lineTo(x - 7f * dpPx, iconY + 2f * dpPx)
                        close()
                    }, Color.White)
                    drawArc(Color.White, -47f, 94f, false, Offset(x - dpPx, iconY - 4f * dpPx),
                        Size(10f * dpPx, 8f * dpPx), style = Stroke(1.2f * dpPx, cap = StrokeCap.Round))
                } else {
                    drawCircle(Color.White, 3f * dpPx, Offset(x, iconY), style = Stroke(1.2f * dpPx))
                    repeat(8) { ray ->
                        val angle = ray * Math.PI / 4
                        val direction = Offset(kotlin.math.cos(angle).toFloat(), kotlin.math.sin(angle).toFloat())
                        val origin = Offset(x, iconY)
                        drawLine(Color.White, origin + direction * (5f * dpPx), origin + direction * (7f * dpPx),
                            1.1f * dpPx, StrokeCap.Round)
                    }
                }
                val level = bottom - (bottom - top) * fraction
                drawLine(Color.Black.copy(alpha = .45f), Offset(x, top), Offset(x, bottom), 5.dp.toPx(), StrokeCap.Round)
                drawLine(Color.White.copy(alpha = .32f), Offset(x, top), Offset(x, bottom), 3.dp.toPx(), StrokeCap.Round)
                drawLine(Color.White, Offset(x, bottom), Offset(x, level), 3.dp.toPx(), StrokeCap.Round)
                drawCircle(Color.Black.copy(alpha = .5f), 5.dp.toPx(), Offset(x, level))
                drawCircle(Color.White, 4.dp.toPx(), Offset(x, level))
            }
        }
        Text(valueLabel, Modifier.align(Alignment.BottomCenter).widthIn(max = 76.dp).clearAndSetSemantics {},
            color = Color.White, style = MaterialTheme.typography.labelSmall.copy(
                shadow = Shadow(Color.Black, blurRadius = 5f),
            ), textAlign = TextAlign.Center, maxLines = 1)
    }
}
