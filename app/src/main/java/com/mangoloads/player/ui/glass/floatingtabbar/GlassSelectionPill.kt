/*
 * The selection pill's motion — the travel spring, the held lift, the
 * acceleration squash and the glass-to-flat hand-off, with their constants —
 * is ported from liquid_glass_easy's LiquidGlassAnimatedNavBar and
 * LiquidGlassLensMotion (pub.dev/packages/liquid_glass_easy, 4.3.4).
 * Copyright (c) 2025 Ahmed Gamil, MIT License.
 *
 * The rendering uses the upstream Backdrop library: the lens
 * refracts the recorded lower glass and page. Foreground glyphs are rendered
 * separately with a spatial mask, never sampled by the optical shader.
 */
package com.mangoloads.player.ui.glass.floatingtabbar

import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalDensity
import com.mangoloads.player.ui.glass.LocalAppBackdrop
import com.mangoloads.player.ui.glass.LocalGlassIndicator
import com.mangoloads.player.ui.glass.LocalLiquidGlassEnabled
import com.mangoloads.player.ui.glass.LocalReduceDynamicBlur
import com.mangoloads.player.ui.glass.isGlassSupported
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.colorControls
import com.mangoloads.player.ui.glass.backdrop.Backdrop
import com.mangoloads.player.ui.glass.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.highlight.HighlightStyle
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.backdrop.shadow.Shadow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sign

/** How much taller than the bar the pill stands while it is lifted. */
internal val PILL_GROW_HEIGHT = 22.dp

/**

 * (DampedDragAnimation).
 *
 * One pill, a handful of [Animatable]s and nothing else: the position is a stiff,
 * critically damped spring; the press is a second one of the same kind and drives the
 * glass; the two size axes are under-damped (0.6 across, 0.7 down) so the pill overshoots
 * its raised size and settles instead of stopping dead. No per-frame integrator and no
 * hand-off timers that can drift out of step with the springs.
 *
 * A tap or a finger lifts the pill and a landing sets it down. The lift is released as
 * soon as the pill is [LAND_STEPS] from its tab, so the shrink overlaps the end of the
 * travel instead of waiting for it. The glass stays up for as long as the pill is bigger
 * than its resting size ([material] never falls faster than the lift does), so the shrink
 * is one object getting smaller and the flat pill takes over only once both are the same
 * size. Stretch comes from the speed of the move (the spring's or the finger's), never
 * from its acceleration, which is too noisy to animate.
 *
 * Positions are in tab steps: `0` is the first tab, `1` the second.
 */
@Stable
internal class GlassPillMotion(
    private val scope: CoroutineScope,
    initialIndex: Int,
    /** Time stretch for the lift: 1 is the tab pill's pace, above 1 slower and softer. */
    private val slow: Double = 1.0,
) {
    private val slowSq = (slow * slow).toFloat()
    private val valueSpec = spring<Float>(dampingRatio = 1f, stiffness = 1000f, visibilityThreshold = 0.001f)
    private val pressSpec = spring<Float>(dampingRatio = 1f, stiffness = 1000f / slowSq, visibilityThreshold = 0.001f)
    private val liftXSpec = spring<Float>(dampingRatio = 0.6f, stiffness = 250f / slowSq, visibilityThreshold = 0.001f)
    private val liftYSpec = spring<Float>(dampingRatio = 0.7f, stiffness = 250f / slowSq, visibilityThreshold = 0.001f)

    private val valueAnim = Animatable(initialIndex.toFloat(), 0.001f)
    private val pressAnim = Animatable(0f, 0.001f)
    private val liftXAnim = Animatable(0f, 0.001f)
    private val liftYAnim = Animatable(0f, 0.001f)
    private val verticalPullAnim = Animatable(0f, 0.5f)
    private val contactLightAnim = Animatable(0f, 0.01f)
    private val overSpec = spring<Float>(dampingRatio = 0.45f, stiffness = 320f, visibilityThreshold = 0.001f)
    private val overAnim = Animatable(0f, 0.001f)

    // Pointer-owned values are written synchronously; springs update the same
    // values only during recovery. No coroutine launch or snapTo per pointer event.
    private var positionValue by mutableFloatStateOf(initialIndex.toFloat())
    private var verticalValue by mutableFloatStateOf(0f)
    private var overValue by mutableFloatStateOf(0f)
    private var travelVelocity by mutableFloatStateOf(0f)
    private var held = false
    private var contactActive = false
    private var liftTargetRaised = false
    private var liftJob: Job? = null
    private var dropJob: Job? = null
    private var settleJob: Job? = null
    private var resetJob: Job? = null
    private var speedDecayJob: Job? = null
    private var overJob: Job? = null
    private var lastDragPos = 0f
    private var lastDragNs = 0L
    private var verticalStart = 0f
    private var contactJob: Job? = null

    /** Where the pill is drawn, in tab steps. */
    val position: Float get() = positionValue

    /** The width lift, `0` at rest and `1` at the raised size; overshoots both. */
    val liftX: Float get() = liftXAnim.value

    /** The height lift; see [liftX]. */
    val liftY: Float get() = liftYAnim.value

    /**
     * Tarikan karet melewati ujung pill, dalam langkah tab: positif melewati tab terakhir,
     * negatif melewati tab pertama. Nol di tengah; kembali ke nol dengan spring saat dilepas.
     */
    val over: Float get() = overValue

    /** Latest pointer in the tab row's local coordinates; mapped at draw time. */
    var contactPosition by mutableStateOf(Offset.Zero)
        private set

    /** Soft contact illumination, independent of the rim and selected accent. */
    val contactLight: Float get() = contactLightAnim.value

    /** Vertical elastic displacement in pixels, independent of tab selection. */
    val verticalOffsetPx: Float get() = verticalValue

    fun beginContact(pointer: Offset) {
        contactPosition = pointer
        contactActive = true
        verticalStart = verticalValue
        val initialLightVelocity = contactLightAnim.velocity
        contactJob?.cancel()
        if (reduceMotion) return
        contactJob = scope.launch {
            contactLightAnim.animateTo(1f, spring(dampingRatio = .9f, stiffness = 480f),
                initialVelocity = initialLightVelocity)
        }
    }

    fun trackContact(pointer: Offset, verticalDelta: Float, maxPull: Float) {
        contactPosition = pointer
        pullVertically(verticalDelta, maxPull)
    }

    fun pullVertically(verticalDelta: Float, maxPull: Float) {
        if (reduceMotion) return
        val limit = maxPull.coerceAtLeast(1f)
        val resisted = limit * (1f - exp(-abs(verticalDelta) / limit))
        // A new touch during recovery starts at the current deformation.
        verticalValue = (verticalStart + sign(verticalDelta) * resisted).coerceIn(-limit, limit)
    }

    fun endContact() {
        if (!contactActive) return
        contactActive = false
        contactJob?.cancel()
        val start = verticalValue
        if (reduceMotion) {
            verticalValue = 0f
            contactPosition = Offset.Zero
            contactJob = scope.launch { contactLightAnim.snapTo(0f) }
            return
        }
        contactJob = scope.launch {
            val light = launch { contactLightAnim.animateTo(0f, tween(durationMillis = CONTACT_LIGHT_FADE_MS)) }
            launch {
                verticalPullAnim.snapTo(start)
                verticalPullAnim.animateTo(0f, spring(dampingRatio = .72f, stiffness = 360f)) {
                    verticalValue = value
                }
                verticalValue = 0f
            }
            light.join()
            contactPosition = Offset.Zero
        }
    }

    /** Bounded elastic pull past either endpoint, with immediate pointer ownership. */
    fun pullOver(value: Float) {
        if (!reduceMotion) overValue = value
    }

    private fun releaseOver() {
        overJob?.cancel()
        val start = overValue
        overJob = scope.launch {
            overAnim.snapTo(start)
            overAnim.animateTo(0f, overSpec) { overValue = value }
            overValue = 0f
        }
    }

    /** How much of the glass is on, `0`..`1`: quick with the press, gone only as the pill shrinks back. */
    val material: Float
        get() = maxOf(pressAnim.value, (liftXAnim.value + liftYAnim.value) / 2f).coerceIn(0f, 1f)

    /** How much of the pill still reads as glass. */
    val glassPresence: Float get() = material

    /** How much of the frosted flat pill shows through, `1` at rest. */
    val blurMix: Float get() = 1f - material

    /** Current speed stretch: width scales by `1 + this`, height by `1 - this / 3`. */
    val deviation: Float get() = stretch()

    /** True when nothing is left but the flat pill at rest size. */
    var isFlat by mutableStateOf(true)
        private set

    /** Discrete: false only while the lens is fully up and the flat pill underneath is not needed. */
    var flatVisible by mutableStateOf(true)
        private set

    /** The tab the pill is headed for. */
    var index: Int = initialIndex
        private set

    /** A finger is holding the pill up: a press or a drag that has not been released yet. */
    val isHeld: Boolean get() = held

    /** One tab step in dp. */
    var stepDp: Float = 0f

    /** "Reduce animation": every move lands at once, with no lift. */
    var reduceMotion: Boolean = false

    /** Stretch multiplier from the indicator settings; 1 = default. */
    var squashScale: Float = 1f

    /** A tab was chosen: travel there, lifted. Re-choosing the current tab is a no-op. */
    fun animateTo(next: Int) {
        if (next == index) return
        if (reduceMotion) {
            snapTo(next)
            return
        }
        index = next
        held = false
        endContact()
        releaseOver()
        settleTo(next.toFloat(), null)
    }

    /** Place the pill on [target] at rest, with no travel and no lift. */
    fun snapTo(target: Int) {
        index = target
        held = false
        contactActive = false
        liftTargetRaised = false
        settleJob?.cancel()
        liftJob?.cancel()
        dropJob?.cancel()
        contactJob?.cancel()
        overJob?.cancel()
        speedDecayJob?.cancel()
        resetJob?.cancel()
        positionValue = target.toFloat()
        travelVelocity = 0f
        verticalValue = 0f
        overValue = 0f
        contactPosition = Offset.Zero
        flatVisible = true
        isFlat = true
        resetJob = scope.launch {
            pressAnim.snapTo(0f)
            liftXAnim.snapTo(0f)
            liftYAnim.snapTo(0f)
            contactLightAnim.snapTo(0f)
        }
    }

    /**
     * Back from a tab that has no place in this row (Search): the pill starts at [from],
     * a step past the row, and travels in lifted like any other move.
     */
    fun enterFrom(from: Double, next: Int) {
        if (reduceMotion) {
            snapTo(next)
            return
        }
        index = next
        held = false
        settleTo(next.toFloat(), from.toFloat())
    }

    /** Pick up the pill at its actual current position, including an interrupted spring. */
    fun startDrag() {
        if (held) return
        held = true
        settleJob?.cancel()
        overJob?.cancel()
        speedDecayJob?.cancel()
        resetJob?.cancel()
        lastDragPos = positionValue
        lastDragNs = System.nanoTime()
        if (!reduceMotion) {
            raise()
            decayStoppedVelocity()
        }
    }

    /** Preview an uncommitted target on down using the existing single moving body.
     * Actual drag takeover cancels this spring; only release commits navigation. */
    fun previewHeldDestination(next: Int) {
        if (!held || reduceMotion) return
        val start = positionValue
        val initialVelocity = travelVelocity.coerceIn(-6f, 6f)
        settleJob?.cancel()
        settleJob = scope.launch {
            valueAnim.snapTo(start)
            valueAnim.animateTo(next.toFloat(), spring(dampingRatio = .92f, stiffness = 520f),
                initialVelocity = initialVelocity) {
                if (held) {
                    positionValue = value
                    travelVelocity = velocity
                }
            }
            if (held) travelVelocity = 0f
        }
    }

    /** Pointer movement owns position immediately; velocity changes only deformation. */
    fun dragTo(position: Float) {
        if (!held) return
        settleJob?.cancel()
        val now = System.nanoTime()
        val dt = (now - lastDragNs) / 1e9f
        if (dt > 0f) {
            val raw = ((position - lastDragPos) / dt).coerceIn(-32f, 32f)
            travelVelocity += (raw - travelVelocity) * .45f
        }
        lastDragPos = position
        lastDragNs = now
        positionValue = position
        if (!reduceMotion) decayStoppedVelocity()
    }

    /** A stationary finger must not freeze a previous high-speed deformation. */
    private fun decayStoppedVelocity() {
        if (speedDecayJob?.isActive == true || abs(travelVelocity) <= .01f) return
        speedDecayJob = scope.launch {
            var previous = System.nanoTime()
            while (held && abs(travelVelocity) > .01f) {
                withFrameNanos {
                    val now = System.nanoTime()
                    val dt = ((now - previous) / 1e9f).coerceIn(0f, .1f)
                    previous = now
                    if (now - lastDragNs > 40_000_000L) {
                        travelVelocity *= exp(-dt / .065f)
                        if (abs(travelVelocity) <= .01f) travelVelocity = 0f
                    }
                }
            }
        }
    }

    /** Release or cancellation settles exactly once, from the current geometry. */
    fun release(next: Int) {
        if (!held) return
        endContact()
        held = false
        speedDecayJob?.cancel()
        index = next
        releaseOver()
        if (reduceMotion) {
            snapTo(next)
            return
        }
        settleTo(next.toFloat(), null)
    }

    private fun settleTo(target: Float, from: Float?) {
        val initialVelocity = if (from != null) 0f else travelVelocity.coerceIn(-6f, 6f)
        val start = from ?: positionValue
        settleJob?.cancel()
        resetJob?.cancel()
        if (from != null) positionValue = from
        var landed = abs(start - target) < LAND_STEPS
        if (landed) lower() else raise()
        settleJob = scope.launch {
            valueAnim.snapTo(start)
            valueAnim.animateTo(target, valueSpec, initialVelocity = initialVelocity) {
                positionValue = value
                travelVelocity = velocity
                if (!landed && abs(value - target) < LAND_STEPS) {
                    landed = true
                    lower()
                }
            }
            positionValue = target
            travelVelocity = 0f
            if (!landed) lower()
        }
    }

    /** Reverse from the current spring position and velocity, never restart a completed lift. */
    private fun raise() {
        if (liftTargetRaised) return
        liftTargetRaised = true
        val pressVelocity = pressAnim.velocity
        val xVelocity = liftXAnim.velocity
        val yVelocity = liftYAnim.velocity
        dropJob?.cancel()
        liftJob?.cancel()
        isFlat = false
        liftJob = scope.launch {
            launch {
                pressAnim.animateTo(1f, pressSpec, initialVelocity = pressVelocity)
                flatVisible = false
            }
            launch { liftXAnim.animateTo(1f, liftXSpec, initialVelocity = xVelocity) }
            launch { liftYAnim.animateTo(1f, liftYSpec, initialVelocity = yVelocity) }
        }
    }

    /** The release overlaps travel and retains spring velocity on interruption. */
    private fun lower() {
        if (!liftTargetRaised) return
        liftTargetRaised = false
        val pressVelocity = pressAnim.velocity
        val xVelocity = liftXAnim.velocity
        val yVelocity = liftYAnim.velocity
        liftJob?.cancel()
        dropJob?.cancel()
        flatVisible = true
        dropJob = scope.launch {
            val a = launch { pressAnim.animateTo(0f, pressSpec, initialVelocity = pressVelocity) }
            val b = launch { liftXAnim.animateTo(0f, liftXSpec, initialVelocity = xVelocity) }
            val c = launch { liftYAnim.animateTo(0f, liftYSpec, initialVelocity = yVelocity) }
            a.join()
            b.join()
            c.join()
            if (!held && !liftTargetRaised) isFlat = true
        }
    }

    /** Speed-dependent elasticity, with bounded deformation and decay on pauses. */
    private fun stretch(): Float = if (reduceMotion) 0f else
        (abs(travelVelocity) * STRETCH_PER_STEP_PER_S).coerceAtMost(MAX_STRETCH) * squashScale

    /**
     * [liveSize] for the flat pill, which is drawn inside the bar's clip: it
     * never exceeds the resting width or height, so a lifted pill cannot be
     * cut off at the top, bottom, or at the first and last tab.
     */
    fun flatSize(rest: Size, lifted: Size): Size {
        val s = liveSize(rest, lifted)
        return Size(
            s.width.coerceAtMost(rest.width),
            s.height.coerceAtMost(rest.height),
        )
    }

    /** The size the pill is drawn at this frame, between [rest] and [lifted]. */
    fun liveSize(rest: Size, lifted: Size): Size {
        val w = rest.width + (lifted.width - rest.width) * liftX
        val h = rest.height + (lifted.height - rest.height) * liftY
        val s = stretch()
        val vertical = (verticalValue / rest.height.coerceAtLeast(1f)).coerceIn(-0.5f, 0.5f)
        val o = abs(overValue)
        // Ditarik melewati ujung: lensa memanjang ke arah tarikan dan sedikit memipih.
        return Size(
            w * (1f + s) * (1f - abs(vertical) * VERTICAL_WIDTH_SQUEEZE) + rest.width * OVER_WIDEN * o,
            h * (1f - s / 3f) * (1f + abs(vertical) * VERTICAL_HEIGHT_STRETCH) * (1f - OVER_SQUASH * o),
        )
    }

    private companion object {
        /** Stretch per tab step a second: 12 % wider at 10 steps a second. */
        const val STRETCH_PER_STEP_PER_S = 0.012f
        const val MAX_STRETCH = 0.12f

        /** The lift is released this close (in tab steps) to the target tab. */
        const val LAND_STEPS = 0.05f

        /** Tambahan lebar lensa per langkah tab tarikan melewati ujung, sebagai bagian lebar tab. */
        const val OVER_WIDEN = 0.6f

        /** Berkurangnya tinggi lensa per langkah tab tarikan melewati ujung. */
        const val OVER_SQUASH = 0.12f
        const val VERTICAL_WIDTH_SQUEEZE = 0.12f
        const val VERTICAL_HEIGHT_STRETCH = 0.32f
        const val CONTACT_LIGHT_FADE_MS = 190
    }
}

/** The exact rounded pixel bounds used by both layout and the foreground mask. */
internal fun dockPillBounds(center: Offset, size: Size): Rect {
    val w = size.width.roundToInt().coerceAtLeast(1)
    val h = size.height.roundToInt().coerceAtLeast(1)
    val left = (center.x - w / 2f).roundToInt().toFloat()
    val top = (center.y - h / 2f).roundToInt().toFloat()
    return Rect(left, top, left + w, top + h)
}

/**
 * Places the lens without changing its parent's measured dimensions.
 * Geometry is read during measurement/placement rather than composition.
 */
internal fun Modifier.pillPlacement(center: () -> Offset, size: () -> Size): Modifier =
    layout { measurable, constraints ->
        val s = size()
        val w = s.width.roundToInt().coerceAtLeast(1)
        val h = s.height.roundToInt().coerceAtLeast(1)
        val placeable = measurable.measure(Constraints.fixed(w, h))
        layout(constraints.minWidth, constraints.minHeight) {
            val bounds = dockPillBounds(center(), Size(w.toFloat(), h.toFloat()))
            placeable.place(bounds.left.toInt(), bounds.top.toInt())
        }
    }

/**
 * One recorded foreground, split by the exact moving capsule into disjoint
 * neutral and accent regions. The inside pass samples the same recording
 * through a bounded lens, with a vector transform on older devices.
 */
@Composable
internal fun Modifier.dockForegroundMask(
    accent: Color,
    active: () -> Boolean,
    bounds: () -> Rect,
    lift: () -> Float = { 0f },
): Modifier {
    val rowLayer = rememberGraphicsLayer()
    val lensLayer = rememberGraphicsLayer()
    val lens = remember {
        if (android.os.Build.VERSION.SDK_INT >= 33) runCatching { DockForegroundLens() }.getOrNull() else null
    }
    return drawWithCache {
        val mask = Path()
        val paint = Paint().apply { colorFilter = ColorFilter.tint(accent, BlendMode.SrcIn) }
        val rowBounds = Rect(Offset.Zero, size)
        onDrawWithContent {
            if (!active() || size.width < 1f || size.height < 1f) {
                drawContent()
            } else {
                val capsule = bounds()
                val radius = minOf(capsule.width, capsule.height) / 2f
                mask.reset()
                mask.addRoundRect(RoundRect(capsule, CornerRadius(radius)))
                rowLayer.record { this@onDrawWithContent.drawContent() }
                clipPath(mask, ClipOp.Difference) { drawLayer(rowLayer) }
                clipPath(mask) {
                    val canvas = drawContext.canvas
                    canvas.saveLayer(rowBounds, paint)
                    if (android.os.Build.VERSION.SDK_INT >= 33 && lens != null) {
                        lensLayer.record { drawLayer(rowLayer) }
                        lensLayer.renderEffect = lens.effect(capsule, lift())
                        drawLayer(lensLayer)
                    } else {
                        val magnification = 1f + .12f * lift().coerceIn(0f, 1f)
                        scale(magnification, pivot = capsule.center) { drawLayer(rowLayer) }
                    }
                    canvas.restore()
                }
            }
        }
    }
}

/** The flat pill: a fill and nothing else. */
@Composable
internal fun FlatSelectionPill(
    color: Color,
    modifier: Modifier,
    barGlass: LayerBackdrop? = null,
) {
    val shape = remember { RoundedCornerShape(percent = 50) }
    val reduceDynamicBlur = LocalReduceDynamicBlur.current
    val ind = LocalGlassIndicator.current
    if (reduceDynamicBlur || !isGlassSupported() || !LocalLiquidGlassEnabled.current) {
        Box(modifier.background(color, shape))
        return
    }
    val page = LocalAppBackdrop.current
    val blurPx = with(LocalDensity.current) { INDICATOR_BLUR.toPx() * ind.blur }
    val backdrop = remember(page, barGlass) { PageAndBarBackdrop(page, barGlass) }
    // Frosted: halaman dan kaca bar di bawah indikator di-blur, lalu diberi
    // warna fill indikator di atasnya. Tab digambar di atas pill ini, jadi
    // ikon dan labelnya tetap tajam.
    Box(
        modifier.drawBackdrop(
            backdrop = backdrop,
            shape = { shape },
            effects = {
                colorControls(
                    brightness = INDICATOR_BRIGHTNESS * ind.brightness,
                    saturation = INDICATOR_SATURATION * ind.saturation,
                )
                blur(blurPx)
                // Lengkung lensa tetap ada saat indikator diam, tidak hanya saat digeser.
                if (ind.restLens && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    dockCapsuleLens(
                        refractionHeight = PILL_LENS_HEIGHT.toPx() * ind.restRefractionWidth,
                        refractionAmount = PILL_LENS_AMOUNT.toPx() * ind.restRefraction,
                        depthEffect = ind.depth > 0f,
                    )
                }
            },
            highlight = {
                Highlight.Ambient.copy(
                    width = 1.dp,
                    alpha = (REST_RIM_ALPHA * ind.rim).coerceIn(0f, 1f),
                )
            },
            shadow = null,
            innerShadow = {
                InnerShadow(
                    radius = REST_INNER_RADIUS * ind.innerRadius,
                    offset = DpOffset(0.dp, 0.dp),
                    alpha = (REST_INNER_ALPHA * ind.innerShadow).coerceIn(0f, 1f),
                )
            },
            onDrawSurface = {
                drawRect(
                    color = color.copy(alpha = (color.alpha * ind.fill).coerceIn(0f, 1f)),
                    size = size,
                )
            },
        ),
    )
}

/** Blur radius of the resting selection indicator. */
private val INDICATOR_BLUR = 3.dp

/** Saturation of the page and bar glass seen through the resting indicator. */
private const val INDICATOR_SATURATION = 2.4f

/** A small lift so the blurred backdrop under the indicator reads brighter than the bar. */
private const val INDICATOR_BRIGHTNESS = 0.05f

/**
 * The resting indicator's edge: an even rim and a soft inner shadow, so its top
 * and bottom read as curving inward even when no lens is running. The lifted
 * pill fades down to exactly these values, so the hand-off has no jump.
 */
private const val REST_RIM_ALPHA = 0.45f
private val REST_INNER_RADIUS = 5.dp
private const val REST_INNER_ALPHA = 0.55f

/** Inner shadow radius of the lifted pill at full material. */
private val LIFT_INNER_RADIUS = 10.dp

/** What the resting indicator blurs: the page, then the bar's own glass over it. */
private class PageAndBarBackdrop(
    private val page: Backdrop,
    private val bar: Backdrop?,
) : Backdrop {

    override val isCoordinatesDependent: Boolean = true

    override fun DrawScope.drawBackdrop(
        density: Density,
        coordinates: LayoutCoordinates?,
        layerBlock: (GraphicsLayerScope.() -> Unit)?,
    ) {
        with(page) { drawBackdrop(density, coordinates, layerBlock) }
        bar?.let { with(it) { drawBackdrop(density, coordinates, layerBlock) } }
    }
}

/**
 * The raised optical surface samples only the live page and lower material.
 * Tint and diffuse contact light are applied after refraction. The independent
 * foreground row is drawn later using the same capsule geometry.
 */
@Composable
internal fun GlassSelectionPill(
    motion: GlassPillMotion,
    fillColor: Color,
    barGlass: LayerBackdrop,
    pointerInLens: () -> Offset,
    lowerMaterialBounds: () -> Rect,
    modifier: Modifier,
    raisedAtRest: Boolean = false,
) {
    val page = LocalAppBackdrop.current
    val ind = LocalGlassIndicator.current
    val shape = remember { RoundedCornerShape(percent = 50) }
    val fillMul = if (raisedAtRest) ind.fill * .38f else ind.fill
    val backdrop = remember(page, barGlass) { PageAndBarBackdrop(page, barGlass) }
    Box(
        // Cross-fades into the blurred flat pill underneath as the blur returns.
        modifier.graphicsLayer { alpha = if (raisedAtRest) 1f else 1f - motion.blurMix }.drawBackdrop(
            backdrop = backdrop,
            shape = { shape },
            effects = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    // Dari lengkung saat diam ke lengkung saat terangkat, tanpa lompatan
                    // ke pil datar yang mengambil alih sesudah mendarat.
                    val restAmount = if (raisedAtRest) 10.dp.toPx() else if (ind.restLens) PILL_LENS_AMOUNT.toPx() * ind.restRefraction else 0f
                    val restHeight = if (raisedAtRest) 8.dp.toPx() else if (ind.restLens) PILL_LENS_HEIGHT.toPx() * ind.restRefractionWidth else 0f
                    val liftAmount = PILL_LENS_AMOUNT.toPx() * ind.liftRefraction
                    val liftHeight = PILL_LENS_HEIGHT.toPx() * ind.liftRefractionWidth
                    dockCapsuleLens(
                        refractionHeight = restHeight + (liftHeight - restHeight) * motion.glassPresence,
                        refractionAmount = restAmount + (liftAmount - restAmount) * motion.material,
                        depthEffect = ind.depth > 0f,
                        dispersion = motion.material,
                        lowerMaterialBounds = lowerMaterialBounds(),
                        boundaryPresence = motion.material,
                    )
                }
            },
            highlight = {
                val live = motion.material * rimOf(motion.glassPresence)
                if (raisedAtRest) Highlight.Default.copy(
                    width = 2.dp,
                    alpha = .95f,
                    style = HighlightStyle.Default(angle = 90f, falloff = 3f),
                ) else Highlight.Ambient.copy(
                    width = 1.dp,
                    alpha = restBlend((REST_RIM_ALPHA * ind.rim).coerceIn(0f, 1f), live * .65f),
                )
            },
            shadow = {
                val alpha = motion.material * rimOf(motion.glassPresence)
                if (alpha > 0f) PILL_SHADOW.copy(alpha = (alpha * ind.shadow).coerceIn(0f, 1f)) else null
            },
            innerShadow = {
                val live = motion.material * rimOf(motion.glassPresence)
                InnerShadow(
                    radius = (REST_INNER_RADIUS + (LIFT_INNER_RADIUS - REST_INNER_RADIUS) * live) * ind.innerRadius,
                    offset = DpOffset(0.dp, 0.dp),
                    alpha = restBlend((REST_INNER_ALPHA * ind.innerShadow).coerceIn(0f, 1f), live),
                )
            },
            onDrawSurface = {
                val fill = fillColor.copy(alpha = (fillColor.alpha * fillMul * (1f - motion.material)).coerceIn(0f, 1f))
                if (fill.alpha > 0f) drawRect(fill)
                // Light is applied to the deformed surface, not warped by its shader.
                // Map the last row-local pointer against the actual current lens bounds.
                val light = (motion.contactLight * motion.material).coerceIn(0f, 1f)
                if (light > .001f) {
                    drawRect(brush = Brush.radialGradient(
                        0f to Color.White.copy(alpha = .18f * light),
                        .42f to Color.White.copy(alpha = .075f * light),
                        1f to Color.Transparent,
                        center = pointerInLens(),
                        radius = maxOf(size.width, size.height) * .92f,
                    ))
                }
            },
        ),
    )
}

/**
 * The pill's lens, with the numbers of Kyant's Glass Bottom Bar tutorial:
 * `lens(16dp, 32dp)`. The amount is twice the height, so the band along the
 * edge is narrow but bends hard, which is what makes the bar's top and bottom
 * edges visibly warp where the pill stands past them.
 */
private val PILL_LENS_HEIGHT = 16.dp
private val PILL_LENS_AMOUNT = 32.dp

/** The rim and its shadow are gone by the time the hand-off is 55% through. */
private fun rimOf(presence: Float): Float = ((presence - 0.45f) / 0.55f).coerceIn(0f, 1f)

/** [rest] at `live` 0, up to 1 at `live` 1. */
private fun restBlend(rest: Float, live: Float): Float = (rest + (1f - rest) * live).coerceIn(0f, 1f)

private val PILL_SHADOW = Shadow(
    radius = 12.dp,
    offset = DpOffset(0.dp, 2.dp),
    color = Color.Black.copy(alpha = 0.3f),
)
