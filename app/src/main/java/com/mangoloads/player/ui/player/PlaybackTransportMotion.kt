package com.mangoloads.player.ui.player

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collect
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.roundToInt

/** A bounded scan advances from the last accepted target while the decoder catches up. */
internal class RelativeSeekSequence(private val direction: Int) {
    init { require(direction == -1 || direction == 1) }
    private var target: Long? = null

    fun next(snapshot: PlaybackSnapshot, heldMs: Long): Long? {
        val duration = snapshot.durationMs?.takeIf { it > 0 } ?: return null
        if (!snapshot.capabilities.seek) return null
        val current = (target ?: snapshot.positionMs).coerceIn(0, duration)
        val step = if (heldMs >= 1_500) 5_000L else 2_000L
        val next = if (direction < 0) current - minOf(step, current)
            else current + minOf(step, duration - current)
        return next.takeIf { it != current }
    }

    fun accepted(position: Long) { target = position }
    fun positionOr(observed: Long): Long = target ?: observed
}

internal fun fixedSkipTarget(snapshot: PlaybackSnapshot, direction: Int): Long? {
    val duration = snapshot.durationMs?.takeIf { it > 0 } ?: return null
    if (!snapshot.capabilities.seek || direction !in -1..1 || direction == 0) return null
    val position = snapshot.positionMs.coerceIn(0, duration)
    val target = if (direction < 0) position - minOf(position, 10_000L)
        else position + minOf(duration - position, 10_000L)
    return target.takeIf { it != position }
}

/** One pointer owns a cell until release. Dragging outside disarms activation. */
@Composable
private fun TransportCell(
    label: String,
    enabled: Boolean,
    reduceMotion: Boolean,
    onActivate: () -> Unit,
    onRepeat: ((Long) -> Boolean)? = null,
    content: @Composable (Offset?) -> Unit,
) {
    var displacement by remember { mutableStateOf<Offset?>(null) }
    val activate by rememberUpdatedState(onActivate)
    val repeat by rememberUpdatedState(onRepeat)
    Box(
        Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
            .semantics {
                contentDescription = label
                role = Role.Button
                if (enabled) onClick { activate(); true }
            }
            .onKeyEvent {
                if (enabled && it.type == KeyEventType.KeyUp &&
                    (it.key == Key.Enter || it.key == Key.Spacebar || it.key == Key.DirectionCenter)) {
                    activate(); true
                } else false
            }
            .focusable(enabled)
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                coroutineScope {
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        down.consume()
                        displacement = Offset.Zero
                        val capture = PlaybackPointerCapture(down.id.value, size.width.toFloat(), size.height.toFloat(),
                            viewConfiguration.touchSlop)
                        val start = down.uptimeMillis
                        val job: Job? = if (repeat != null) launch {
                            delay(viewConfiguration.longPressTimeoutMillis)
                            if (capture.startRepeat()) {
                                while (capture.armed) {
                                    val elapsed = android.os.SystemClock.uptimeMillis() - start
                                    if (repeat?.invoke(elapsed) != true) break
                                    delay(250)
                                }
                            }
                        } else null
                        try {
                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                val p = change.position
                                capture.update(change.id.value, p.x, p.y, change.isConsumed)
                                if (!capture.armed) {
                                    displacement = null
                                    job?.cancel()
                                } else displacement = change.position - down.position
                                if (change.isConsumed) break
                                change.consume()
                                if (!change.pressed) {
                                    if (capture.shouldActivate()) activate()
                                    break
                                }
                            }
                        } finally {
                            capture.cancel()
                            job?.cancel()
                            displacement = null
                        }
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) { content(displacement.takeIf { enabled }) }
}

@Composable
internal fun PlaybackTransportCluster(
    transport: PlaybackController,
    state: PlaybackSnapshot,
    patches: VideoGlassPatches?,
    reduceMotion: Boolean,
    onInteraction: () -> Unit,
) {
    val active = state.playRequested && state.readiness != PlaybackReadiness.ENDED
    val ended = state.readiness == PlaybackReadiness.ENDED
    val label = androidx.compose.ui.res.stringResource(when {
        ended -> com.mangoloads.player.R.string.player_replay
        active -> com.mangoloads.player.R.string.player_pause
        else -> com.mangoloads.player.R.string.player_play
    })
    val morph = remember { Animatable(if (active) 1f else 0f) }
    LaunchedEffect(active, reduceMotion) {
        if (reduceMotion) morph.snapTo(if (active) 1f else 0f)
        else morph.animateTo(if (active) 1f else 0f, tween(180, easing = FastOutSlowInEasing))
    }
    BoxWithConstraints {
        val spacing = minOf(102.dp, ((maxWidth - 72.dp) / 2).coerceAtLeast(48.dp))

        Box(Modifier.size(width = spacing * 2 + 72.dp, height = 72.dp), contentAlignment = Alignment.Center) {
            for (direction in listOf(-1, 1)) key(direction) {
                var pulse by remember { mutableIntStateOf(0) }
                var feedback by remember { mutableLongStateOf(0L) }
                var lastAccepted by remember { mutableLongStateOf(0L) }
                var scanning by remember { mutableStateOf(false) }
                fun reportSeek(delta: Long, repeat: Boolean) {
                    val now = android.os.SystemClock.uptimeMillis()
                    feedback = if (repeat && scanning && now - lastAccepted < 650L) feedback + delta else delta
                    scanning = repeat
                    lastAccepted = now
                    pulse++
                    onInteraction()
                }
                LaunchedEffect(pulse) {
                    if (pulse > 0) {
                        delay(650)
                        feedback = 0L
                        scanning = false
                    }
                }
                val angle = remember { Animatable(0f) }
                LaunchedEffect(pulse, reduceMotion) {
                    if (pulse == 0) return@LaunchedEffect
                    if (reduceMotion) angle.snapTo(0f)
                    else {
                        // Continue in the same direction when another seek arrives mid-rotation.
                        val sign = if (direction < 0) -1 else 1
                        val end = if (sign < 0) (kotlin.math.floor(angle.value / 360f) - 1f) * 360f
                            else (kotlin.math.ceil(angle.value / 360f) + 1f) * 360f
                        angle.animateTo(end, tween(290, easing = FastOutSlowInEasing))
                        angle.snapTo(0f)
                    }
                }
                val skipLabel = androidx.compose.ui.res.stringResource(
                    if (direction < 0) com.mangoloads.player.R.string.player_skip_back_ten
                    else com.mangoloads.player.R.string.player_skip_forward_ten,
                )
                val enabled = state.capabilities.seek && transport.canSeekRelative(direction * 10_000L)
                Box(Modifier.offset(x = spacing * direction)) {
                    TransportCell(
                        label = skipLabel, enabled = enabled, reduceMotion = reduceMotion,
                        onActivate = {
                            if (transport.seekRelative(direction * 10_000L)) {
                                reportSeek(direction * 10_000L, false)
                            }
                        },
                        onRepeat = { held ->
                            val step = direction * if (held >= 1_500L) 5_000L else 2_000L
                            if (transport.seekRelative(step)) {
                                reportSeek(step, true)
                                true
                            } else false
                        },
                    ) { pressed ->
                        LensFace(46, patches, reduceMotion, pressed, enabled) {
                            Box(contentAlignment = Alignment.Center) {
                                SkipSymbol(direction, angle.value)
                                val seconds = if (feedback == 0L) 10 else ((kotlin.math.abs(feedback) + 500) / 1000).coerceAtLeast(1)
                                androidx.compose.material3.Text(seconds.toString(), color = Color.White,
                                    style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                            }
                        }
                    }
                    if (scanning && feedback != 0L) androidx.compose.material3.Text(
                        (if (feedback < 0) "−" else "+") + ((kotlin.math.abs(feedback) + 500) / 1000).coerceAtLeast(1) + " s",
                        Modifier.align(Alignment.BottomCenter).offset(y = 14.dp),
                        color = Color.White, style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                    )
                }
            }
            TransportCell(
                label = label,
                enabled = state.capabilities.playPause && (!ended || state.capabilities.seek),
                reduceMotion = reduceMotion,
                onActivate = { if (transport.toggle()) onInteraction() },
            ) { pressed ->
                LensFace(64, patches, reduceMotion, pressed, state.capabilities.playPause) {
                    if (ended) androidx.compose.material3.Text("↻", color = Color.White)
                    else PlayPauseSymbol(morph.value)
                }
            }
        }
    }
}

/** The same pose drives the shader patch, fallback surface and rigid glyph. */
internal data class TransportLensPose(
    val travel: Offset, val parallel: Float, val perpendicular: Float, val angle: Float,
)

internal fun transportLensPose(radius: Float, displacement: Offset?): TransportLensPose {
    if (displacement == null || radius <= 0f) return TransportLensPose(Offset.Zero, 1f, 1f, 0f)
    val distance = displacement.getDistance()
    val unit = if (distance > .001f) displacement / distance else Offset.Zero
    val stretch = kotlin.math.tanh(distance / (1.2f * radius))
    val travel = unit * (.32f * radius * kotlin.math.tanh(distance / (.85f * radius)))
    val angle = if (distance > .001f) kotlin.math.atan2(unit.y, unit.x) * 180f / PI.toFloat() else 0f
    return TransportLensPose(travel, 1.14f * (1f + .14f * stretch), 1.14f / (1f + .10f * stretch), angle)
}

@Composable
private fun LensFace(
    diameter: Int,
    patches: VideoGlassPatches?,
    reduceMotion: Boolean,
    pressed: Offset?,
    enabled: Boolean,
    content: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    val radius = with(density) { diameter.dp.toPx() / 2f }
    val target = transportLensPose(radius, pressed.takeIf { enabled })
    val spec = if (reduceMotion) tween<Float>(0) else spring(dampingRatio = .52f, stiffness = 520f)
    val x = animateFloatAsState(target.travel.x, spec, label = "lens x")
    val y = animateFloatAsState(target.travel.y, spec, label = "lens y")
    val parallel = animateFloatAsState(target.parallel, spec, label = "lens width")
    val perpendicular = animateFloatAsState(target.perpendicular, spec, label = "lens height")
    // Rotate the stretch axis only during displacement. A circle has no orientation.
    val angle = target.angle
    val key = remember { Any() }
    var bounds by remember { mutableStateOf<Rect?>(null) }
    DisposableEffect(patches, key) { onDispose { patches?.put(key, null) } }
    val currentAngle by rememberUpdatedState(angle)
    LaunchedEffect(patches, key, radius, diameter) {
        if (patches != null) {
            // Read animation values outside composition. The layer and optical
            // geometry still follow every animation frame.
            snapshotFlow {
                bounds?.let { rect ->
                    val centre = rect.center + Offset(x.value, y.value)
                    val half = Offset(radius * parallel.value, radius * perpendicular.value)
                    VideoGlassRegion(Rect(centre - half, centre + half),
                        minOf(half.x, half.y), diameter > 50, currentAngle)
                }
            }.collect { region -> patches.put(key, region) }
        }
    }
    Box(Modifier.size(diameter.dp).onGloballyPositioned {
        val tl = it.localToScreen(Offset.Zero)
        val br = it.localToScreen(Offset(it.size.width.toFloat(), it.size.height.toFloat()))
        bounds = Rect(tl, br)
    }, contentAlignment = Alignment.Center) {
        Box(Modifier.matchParentSize().graphicsLayer {
            translationX = x.value; translationY = y.value
            rotationZ = angle
            scaleX = parallel.value; scaleY = perpendicular.value
        }.then(
            if (patches == null) Modifier.videoControlGlass(null, androidx.compose.foundation.shape.CircleShape)
            else Modifier.border(0.75.dp, Color.White.copy(alpha = if (pressed != null) 0.42f else 0.24f), androidx.compose.foundation.shape.CircleShape),
        ), contentAlignment = Alignment.Center) {}
        Box(Modifier.graphicsLayer { translationX = x.value * .7f; translationY = y.value * .7f },
            contentAlignment = Alignment.Center) { content() }
    }
}

@Composable
private fun SkipSymbol(direction: Int, angle: Float) {
    Canvas(Modifier.size(27.dp)) {
        val r = size.minDimension * .39f
        val c = center
        rotate(angle, c) {
            val start = if (direction < 0) -75f else -105f
            drawArc(Color.White, startAngle = start, sweepAngle = if (direction < 0) 292f else -292f,
                useCenter = false, topLeft = Offset(c.x-r, c.y-r), size = androidx.compose.ui.geometry.Size(r*2, r*2),
                style = Stroke(width = size.minDimension * .065f, cap = StrokeCap.Round))
            val a = (start * PI / 180).toFloat()
            val tip = c + Offset(cos(a)*r, sin(a)*r)
            val tangent = Offset(-sin(a), cos(a)) * (if (direction < 0) 1f else -1f)
            val normal = Offset(-tangent.y, tangent.x)
            val path = Path().apply {
                moveTo(tip.x + tangent.x*r*.18f, tip.y + tangent.y*r*.18f)
                lineTo(tip.x - tangent.x*r*.35f + normal.x*r*.30f, tip.y - tangent.y*r*.35f + normal.y*r*.30f)
                lineTo(tip.x - tangent.x*r*.35f - normal.x*r*.30f, tip.y - tangent.y*r*.35f - normal.y*r*.30f)
                close()
            }
            drawPath(path, Color.White)
        }
    }
    // The numeral is drawn separately by the parent.
}

/** Two equally wound four-point shapes interpolate between pause bars and a split play triangle. */
@Composable
private fun PlayPauseSymbol(progress: Float) {
    Canvas(Modifier.size(30.dp)) {
        val t = progress.coerceIn(0f, 1f)
        val play = listOf(
            listOf(Offset(.22f,.12f), Offset(.77f,.42f), Offset(.77f,.50f), Offset(.22f,.50f)),
            listOf(Offset(.22f,.50f), Offset(.77f,.50f), Offset(.77f,.58f), Offset(.22f,.88f)),
        )
        val pause = listOf(
            listOf(Offset(.22f,.13f), Offset(.42f,.13f), Offset(.42f,.87f), Offset(.22f,.87f)),
            listOf(Offset(.58f,.13f), Offset(.78f,.13f), Offset(.78f,.87f), Offset(.58f,.87f)),
        )
        for (part in 0..1) {
            val points = play[part].zip(pause[part]) { a, b ->
                val p = a + (b-a)*t
                Offset(p.x*size.width, p.y*size.height)
            }
            drawPath(roundedPolygon(points, size.minDimension * .055f), Color.White)
        }
    }
}

private fun roundedPolygon(points: List<Offset>, radius: Float): Path {
    fun toward(a: Offset, b: Offset): Offset {
        val d = b-a
        val length = d.getDistance()
        return if (length <= .001f) a else a + d * minOf(.3f, radius / length)
    }
    return Path().apply {
        val first = toward(points[0], points.last())
        moveTo(first.x, first.y)
        for (i in points.indices) {
            val p = points[i]
            val next = toward(p, points[(i+1)%points.size])
            quadraticTo(p.x, p.y, next.x, next.y)
            val entry = toward(points[(i+1)%points.size], p)
            lineTo(entry.x, entry.y)
        }
        close()
    }
}

/** Tactile jelly spring press scale for player glass controls without consuming click events. */
@Composable
internal fun Modifier.liquidPressBounce(enabled: Boolean = true, reduceMotion: Boolean = false): Modifier {
    if (!enabled || reduceMotion) return this
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 460f),
        label = "player control bounce",
    )
    return this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .pointerInput(enabled) {
            awaitEachGesture {
                awaitFirstDown(requireUnconsumed = false)
                pressed = true
                try {
                    do {
                        val event = awaitPointerEvent()
                    } while (event.changes.any { it.pressed })
                } finally {
                    pressed = false
                }
            }
        }
}

/** Sleek Apple TV-style single-icon volume pill with smooth full-bar tap/drag and jelly press bounce. */
@Composable
internal fun PlaybackVolumeControl(
    volume: SystemMediaVolume,
    patches: VideoGlassPatches?,
    reduceMotion: Boolean,
    onInteraction: () -> Unit,
) {
    var level by remember(volume) { mutableStateOf(volume.snapshot()) }
    var lastNonzero by remember(volume) { mutableIntStateOf(0) }
    var dragging by remember(volume) { mutableStateOf(false) }
    var dragFraction by remember(volume) { mutableFloatStateOf(0f) }
    LaunchedEffect(volume, dragging) {
        while (!dragging) {
            level = volume.snapshot()
            if ((level?.index ?: 0) > 0) lastNonzero = level!!.index
            delay(500)
        }
    }
    val current = level ?: return
    val range = current.max - current.min
    val liveFraction = if (range > 0) ((current.index - current.min).toFloat() / range).coerceIn(0f, 1f) else 0f
    val targetFraction = if (dragging) dragFraction else liveFraction
    val shownFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = if (reduceMotion || dragging) tween(0) else spring(dampingRatio = 0.72f, stiffness = 480f),
        label = "volume fill",
    )
    val trackHeight by animateFloatAsState(
        targetValue = if (dragging) 9f else 5.5f,
        animationSpec = if (reduceMotion) tween(0) else spring(dampingRatio = 0.55f, stiffness = 460f),
        label = "volume track height",
    )
    val pillScale by animateFloatAsState(
        targetValue = if (dragging) 1.05f else 1f,
        animationSpec = if (reduceMotion) tween(0) else spring(dampingRatio = 0.52f, stiffness = 420f),
        label = "volume pill scale",
    )
    val enabled = !current.fixed && range > 0
    val shape = androidx.compose.foundation.shape.RoundedCornerShape(50)
    Row(
        Modifier
            .height(40.dp)
            .width(142.dp)
            .graphicsLayer {
                scaleX = pillScale
                scaleY = pillScale
            }
            .videoControlGlass(patches, shape)
            .padding(end = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        androidx.compose.material3.IconButton(
            onClick = {
                val target = if (current.index > current.min) current.min
                    else lastNonzero.takeIf { it > current.min } ?: (current.min + 1).coerceAtMost(current.max)
                level = volume.request(target)
                onInteraction()
            },
            enabled = enabled,
            modifier = Modifier.size(38.dp).liquidPressBounce(enabled, reduceMotion),
        ) {
            com.mangoloads.player.ui.icons.PlayerGlyphIcon(
                if (current.index <= current.min) com.mangoloads.player.ui.icons.PlayerGlyph.TRAILER_MUTED
                else com.mangoloads.player.ui.icons.PlayerGlyph.TRAILER_SOUND,
                if (current.index <= current.min) "Unmute" else "Mute",
                size = 17.dp,
                tint = Color.White,
            )
        }
        Box(
            Modifier
                .weight(1f)
                .fillMaxHeight()
                .semantics { contentDescription = "Media volume" }
                .pointerInput(volume, enabled, range, current.min) {
                    if (!enabled) return@pointerInput
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val w = size.width.toFloat().coerceAtLeast(1f)
                        dragging = true
                        fun applyAt(x: Float) {
                            val f = (x / w).coerceIn(0f, 1f)
                            dragFraction = f
                            level = volume.request(current.min + (f * range).roundToInt())
                            onInteraction()
                        }
                        applyAt(down.position.x)
                        down.consume()
                        try {
                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                if (!change.pressed) {
                                    change.consume()
                                    break
                                }
                                applyAt(change.position.x)
                                change.consume()
                            }
                        } finally {
                            dragging = false
                        }
                    }
                },
            contentAlignment = Alignment.CenterStart,
        ) {
            val hDp = trackHeight.dp
            val trackShape = androidx.compose.foundation.shape.RoundedCornerShape(50)
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(hDp)
                    .background(Color.White.copy(alpha = 0.24f), trackShape),
            ) {
                Box(
                    Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(shownFraction.coerceIn(0.001f, 1f))
                        .background(Color.White.copy(alpha = 0.94f), trackShape),
                )
            }
        }
    }
}
