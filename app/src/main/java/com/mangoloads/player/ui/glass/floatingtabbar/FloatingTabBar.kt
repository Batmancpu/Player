@file:OptIn(ExperimentalSharedTransitionApi::class)

/*
 * FloatingTabBar v1.0.1 by Elyes Mansour
 * https://github.com/elyesmansour/compose-floating-tab-bar
 * Licensed under the Apache License, Version 2.0
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Vendored from the v1.0.1 tag: the published AAR is compiled against
 * Compose 1.8 and crashes with NoSuchMethodError on
 * SharedTransitionScope.sharedElement under the Compose version this app uses.
 * Compiling the source here keeps it binary-compatible.
 *
 * Local modifications on top of v1.0.1:
 * - Package renamed.
 * - InlineBar/ExpandedBar use Row/Column instead of ConstraintLayout, and the
 *   tab pill + standalone tab cluster is centered (iOS 26 style) instead of
 *   being pinned to opposite screen edges.
 * - The inline/expanded AnimatedContent is center-aligned so the collapse
 *   animation morphs around the center instead of the start edge.
 *
 * Taken from EchoMusicApp/Echo-Music, which carries the three modifications
 * listed above; Zenith's own use of it is in
 * [com.mangoloads.player.ui.glass.GlassNavBar]. One further change here:
 *
 * - `tabBarContentModifier` is a `@Composable () -> Modifier` factory rather
 *   than a single Modifier value. It is applied to three surfaces of three
 *   different sizes (the tab pill, the circular standalone tab, the accessory),
 *   and a liquid glass Modifier carries a shape-outline cache keyed on the size
 *   it last saw — so one shared instance is invalidated by whichever surface
 *   drew last and re-creates all three outlines every frame. A factory gives
 *   each surface its own.
 * - The expanded tab group's selection pill is a lifted glass lens in motion
 *   (see [GlassSelectionPill]): a tap inflates it past the bar, carries it to
 *   the tab on a spring, squashes it with its acceleration, and sheds the glass
 *   back into a flat fill on landing. Two-axis drags pick it up the same way,
 *   resist at the horizontal ends, stretch vertically, and settle on release.
 */

package com.mangoloads.player.ui.glass.floatingtabbar

import android.os.SystemClock
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.snap
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Indication
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import com.mangoloads.player.ui.glass.DockMetrics
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.res.stringResource
import com.mangoloads.player.R
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.mangoloads.player.ui.glass.GlassSpring
import com.mangoloads.player.ui.glass.LocalReduceMotion
import com.mangoloads.player.ui.glass.LocalPlayerAppearance

import com.mangoloads.player.ui.glass.LocalReduceDynamicBlur
import com.mangoloads.player.ui.glass.LocalGlassIndicator
import com.mangoloads.player.ui.glass.donor.backdrop.backdrops.LayerBackdrop
import com.mangoloads.player.ui.glass.PILL_INSET
import com.mangoloads.player.ui.glass.donor.backdrop.backdrops.layerBackdrop
import com.mangoloads.player.ui.glass.donor.backdrop.backdrops.rememberLayerBackdrop
import com.mangoloads.player.ui.glass.isGlassSupported
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Record the actual visible lower material once, including its shape, tint and rim.
 * Keep a small transparent gutter for its shadow, rather than exporting an
 * unclipped effect rectangle or painting a second rim in the upper lens.
 * The selection and tab row are siblings, never part of this source.
 */
private fun Modifier.recordDockMaterial(backdrop: LayerBackdrop): Modifier =
    layout { measurable, constraints ->
        // Intrinsic queries (including shared-transition lookahead) may supply
        // Infinity even for a matchParentSize child. Do not add to that sentinel.
        if (!constraints.hasBoundedWidth || !constraints.hasBoundedHeight) {
            val natural = measurable.measure(constraints)
            return@layout layout(natural.width, natural.height) { natural.place(0, 0) }
        }
        // Actual match-parent measurement has a finite capture rectangle.
        val gutter = 12.dp.roundToPx()
        val w = constraints.maxWidth
        val h = constraints.maxHeight
        val layer = measurable.measure(Constraints.fixed(w + 2 * gutter, h + 2 * gutter))
        layout(w, h) { layer.place(-gutter, -gutter) }
    }.layerBackdrop(backdrop).padding(12.dp)

/** Small vertical overshoot used by the brrMusic dock's spring morph. */
private fun Modifier.rubberStretch(distancePx: Float, fraction: () -> Float): Modifier =
    graphicsLayer {
        val amount = fraction().coerceIn(-1f, 1f)
        translationY = distancePx * amount
        scaleY = 1f + 0.035f * kotlin.math.abs(amount)
        transformOrigin = TransformOrigin.Center
    }

/** Pull neighboring controls subtly toward the tab group while it morphs. */
private fun Modifier.neighbourPull(fraction: () -> Float, direction: Float): Modifier =
    graphicsLayer {
        translationX = 8.dp.toPx() * fraction().coerceIn(-1f, 1f) * direction
    }

/** Hoisted so the default is one stable lambda rather than a new one per call. */
/**
 * How much the glass pill covers the tab being drawn right now: `1` with the pill
 * centred on it, `0` once it is a full step away. Read inside a tab's icon/title
 * content to colour it by where the pill is, not by which tab is selected.
 * `NaN` where no pill is involved (the inline bar), so callers fall back to the
 * selected/unselected colour.
 */
val LocalTabPillCoverage = compositionLocalOf<() -> Float> { { Float.NaN } }

/**
 * Where the glass pill is relative to the tab being drawn, in pixels: `x` is the
 * pill centre's signed distance from the tab's centre (already flipped for RTL),
 * `y` is the pill's width. Lets a tab's icon/title be masked by the pill's real
 * horizontal extent, so the part under the pill changes colour at once.
 * [Offset.Unspecified] where no pill is involved (the inline bar).
 */
val LocalTabPillGeometry = compositionLocalOf<() -> Offset> { { Offset.Unspecified } }

/** Live capsule bounds shared by the lens and foreground glyphs. */
internal class TabPillMask {
    var rowCoordinates by mutableStateOf<androidx.compose.ui.layout.LayoutCoordinates?>(null)
    var rect: () -> Rect = { Rect.Zero }
    var active: () -> Boolean = { false }
}
internal val LocalTabPillMask = compositionLocalOf<TabPillMask?> { null }

private val DefaultTabBarContentModifier: @Composable () -> Modifier = { Modifier }


/**
 * A floating tab bar that can transition between inline and expanded states.
 *
 * @param isInline controls the FloatingTabBar's inline state
 * @param selectedTabKey the key of the currently selected tab
 * @param modifier the modifier to be applied to the tab bar
 * @param colors the colors used by the tab bar components
 * @param shapes the shapes used by the tab bar components
 * @param sizes the sizes and spacing used by the tab bar components
 * @param elevations the elevation values used by the tab bar components
 * @param tabBarContentModifier modifier applied to the tab bar sections containing the grouped tabs and standalone tab.
 * It is applied after the default styling (background, shadow, clip) but before any content padding.
 * @param inlineAccessory the accessory composable that appears in inline state (e.g., compact media player)
 * @param expandedAccessory the accessory composable that appears in expanded state (e.g., full media player)
 * @param contentKey optional key that when changed retriggers the content lambda
 * @param content the content defining the tabs
 */
@Composable
fun FloatingTabBar(
    isInline: Boolean,
    selectedTabKey: Any?,
    modifier: Modifier = Modifier,
    tabBarContentModifier: @Composable () -> Modifier = DefaultTabBarContentModifier,
    inlineAccessory: (@Composable SharedTransitionScope.(Modifier, AnimatedVisibilityScope) -> Unit)? = null,
    expandedAccessory: (@Composable SharedTransitionScope.(Modifier, AnimatedVisibilityScope) -> Unit)? = null,
    colors: FloatingTabBarColors = FloatingTabBarDefaults.colors(),
    shapes: FloatingTabBarShapes = FloatingTabBarDefaults.shapes(),
    sizes: FloatingTabBarSizes = FloatingTabBarDefaults.sizes(),
    elevations: FloatingTabBarElevations = FloatingTabBarDefaults.elevations(),
    contentKey: Any? = null,
    content: FloatingTabBarScope.() -> Unit
) {
    val scrollConnection = rememberFloatingTabBarScrollConnection(
        initialIsInline = isInline,
        inlineBehavior = FloatingTabBarInlineBehavior.Never
    )

    LaunchedEffect(isInline) {
        if (isInline) scrollConnection.inline() else scrollConnection.expand()
    }

    FloatingTabBar(
        selectedTabKey = selectedTabKey,
        scrollConnection = scrollConnection,
        modifier = modifier,
        tabBarContentModifier = tabBarContentModifier,
        inlineAccessory = inlineAccessory,
        expandedAccessory = expandedAccessory,
        colors = colors,
        shapes = shapes,
        sizes = sizes,
        elevations = elevations,
        contentKey = contentKey,
        content = content
    )
}

/**
 * A floating tab bar that transitions between inline and expanded states based on scroll behavior.
 *
 * @param selectedTabKey the key of the currently selected tab
 * @param scrollConnection the scroll connection that handles state transitions
 * @param modifier the modifier to be applied to the tab bar
 * @param colors the colors used by the tab bar components
 * @param shapes the shapes used by the tab bar components
 * @param sizes the sizes and spacing used by the tab bar components
 * @param elevations the elevation values used by the tab bar components
 * @param tabBarContentModifier modifier applied to the tab bar sections containing the grouped tabs and standalone tab.
 * It is applied after the default styling (background, shadow, clip) but before any content padding.
 * @param inlineAccessory the accessory composable that appears in inline state (e.g., compact media player)
 * @param expandedAccessory the accessory composable that appears in expanded state (e.g., full media player)
 * @param contentKey optional key that when changed retriggers the content lambda
 * @param content the content defining the tabs
 */
@Composable
fun FloatingTabBar(
    selectedTabKey: Any?,
    scrollConnection: FloatingTabBarScrollConnection,
    modifier: Modifier = Modifier,
    /** true = tab terakhir (Search) dipisah jadi lingkaran sendiri hanya saat bar inline. */
    inlineSplitLast: Boolean = false,
    tabBarContentModifier: @Composable () -> Modifier = DefaultTabBarContentModifier,
    inlineAccessory: (@Composable SharedTransitionScope.(Modifier, AnimatedVisibilityScope) -> Unit)? = null,
    expandedAccessory: (@Composable SharedTransitionScope.(Modifier, AnimatedVisibilityScope) -> Unit)? = null,
    colors: FloatingTabBarColors = FloatingTabBarDefaults.colors(),
    shapes: FloatingTabBarShapes = FloatingTabBarDefaults.shapes(),
    sizes: FloatingTabBarSizes = FloatingTabBarDefaults.sizes(),
    elevations: FloatingTabBarElevations = FloatingTabBarDefaults.elevations(),
    contentKey: Any? = null,
    content: FloatingTabBarScope.() -> Unit
) {
    val currentSelectedTabKey = rememberUpdatedState(selectedTabKey)
    val scope = remember(contentKey, inlineSplitLast) {
        FloatingTabBarScopeImpl(inlineSplitLast).apply { content() }
    }

    val isAccessoryShared = inlineAccessory != null && expandedAccessory != null

    // Saat mengecil, bar ditarik sedikit ke atas seolah terseret halaman, lalu
    // mengendap ke bentuk inline dengan pegas. Dibaca di graphicsLayer saja.
    val pull = remember { androidx.compose.animation.core.Animatable(0f) }
    val reduceMotion = LocalReduceMotion.current
    val pullPx = with(LocalDensity.current) { 28.dp.toPx() }
    // Bentuk yang ditampilkan menyusul scrollConnection: mini player ditarik dulu,
    // baru saat dilepas bentuknya berganti dan memantul masuk ke pil tengah.
    var shownInline by remember { mutableStateOf(scrollConnection.isInline) }
    LaunchedEffect(scrollConnection.isInline, reduceMotion) {
        val target = scrollConnection.isInline
        if (reduceMotion) {
            pull.snapTo(0f)
            shownInline = target
            return@LaunchedEffect
        }
        if (target == shownInline) {
            // Berbalik sebelum sempat dilepas: karet kembali diam, tidak tertahan tegang.
            pull.animateTo(
                0f,
                androidx.compose.animation.core.spring(dampingRatio = 0.6f, stiffness = 300f),
            )
            return@LaunchedEffect
        }
        // Mengecil: player penuh ditarik ke atas. Membesar: pil ditarik ke bawah.
        val amplitude = if (target) 1f else -0.7f
        pull.animateTo(
            amplitude,
            androidx.compose.animation.core.tween(190, easing = FastOutSlowInEasing),
        )
        // Dilepas: berganti bentuk, lalu memantul lewat titik awal dan mengendap.
        shownInline = target
        pull.animateTo(
            0f,
            androidx.compose.animation.core.spring(dampingRatio = 0.42f, stiffness = 210f),
        )
    }

    // Hanya accessory (mini player) yang tertarik; tab dan Search tetap diam.
    val inlineWithPull: (@Composable SharedTransitionScope.(Modifier, AnimatedVisibilityScope) -> Unit)? =
        remember(inlineAccessory, pullPx) {
            inlineAccessory?.let { acc ->
                val wrapped: @Composable SharedTransitionScope.(Modifier, AnimatedVisibilityScope) -> Unit =
                    { m, s -> acc(Modifier.rubberStretch(pullPx) { pull.value }.then(m), s) }
                wrapped
            }
        }
    val expandedWithPull: (@Composable SharedTransitionScope.(Modifier, AnimatedVisibilityScope) -> Unit)? =
        remember(expandedAccessory, pullPx) {
            expandedAccessory?.let { acc ->
                val wrapped: @Composable SharedTransitionScope.(Modifier, AnimatedVisibilityScope) -> Unit =
                    { m, s -> acc(Modifier.rubberStretch(pullPx) { pull.value }.then(m), s) }
                wrapped
            }
        }

    SharedTransitionLayout(modifier = modifier) {
        AnimatedContent(
            targetState = shownInline,
            transitionSpec = {
                if (reduceMotion) {
                    (fadeIn(animationSpec = snap()) togetherWith fadeOut(animationSpec = snap()))
                        .using(androidx.compose.animation.SizeTransform(clip = false) { _, _ -> snap() })
                } else {
                    // The container's own size follows the same spring, so the bar
                    // grows and shrinks with the pieces inside it.
                    (fadeIn() togetherWith fadeOut()).using(
                        androidx.compose.animation.SizeTransform(clip = false) { _, _ ->
                            androidx.compose.animation.core.spring(
                                dampingRatio = 0.62f,
                                stiffness = 320f,
                                visibilityThreshold = IntSize(1, 1),
                            )
                        },
                    )
                }
            },
            contentAlignment = Alignment.BottomCenter
        ) { isInline ->
            if (isInline) {
                InlineBar(
                    scope = scope,
                    selectedTabKey = currentSelectedTabKey.value,
                    accessory = inlineWithPull,
                    isAccessoryShared = isAccessoryShared,
                    onInlineTabClick = { scrollConnection.expand() },
                    neighbourPull = { pull.value },
                    colors = colors,
                    shapes = shapes,
                    sizes = sizes,
                    elevations = elevations,
                    tabBarContentModifier = tabBarContentModifier,
                    animatedVisibilityScope = this@AnimatedContent
                )
            } else {
                ExpandedBar(
                    scope = scope,
                    selectedTabKey = currentSelectedTabKey.value,
                    accessory = expandedWithPull,
                    isAccessoryShared = isAccessoryShared,
                    colors = colors,
                    shapes = shapes,
                    sizes = sizes,
                    elevations = elevations,
                    tabBarContentModifier = tabBarContentModifier,
                    animatedVisibilityScope = this@AnimatedContent
                )
            }
        }
    }
}

/**
 * The move every piece of the bar (tab pill, tab icon, standalone tab, mini
 * player) makes when it flips between inline and expanded: a soft spring that
 * overshoots a little and settles, so the glass reads as liquid.
 */
private val LiquidBounds = androidx.compose.animation.BoundsTransform { _, _ ->
    androidx.compose.animation.core.spring(
        dampingRatio = 0.62f,
        stiffness = 320f,
        visibilityThreshold = androidx.compose.ui.geometry.Rect(0.5f, 0.5f, 0.5f, 0.5f),
    )
}

/**
 * A [NestedScrollConnection] that handles scroll events to transition between inline and expanded states.
 *
 * @param initialIsInline Initial state of the tab bar (inline or expanded).
 * @param scrollThresholdPx The minimum scroll distance in pixels required to trigger a state change.
 * @param inlineBehavior Defines when the tab bar should transition to inline state.
 */
class FloatingTabBarScrollConnection(
    initialIsInline: Boolean = false,
    private val scrollThresholdPx: Float,
    private val inlineBehavior: FloatingTabBarInlineBehavior = FloatingTabBarInlineBehavior.OnScrollDown,
    private val expandOnlyAtTop: Boolean = false,
    private val expandThresholdPx: Float = scrollThresholdPx,
    private val observeConsumedScroll: Boolean = false,
) : NestedScrollConnection {
    var isInline by mutableStateOf(initialIsInline)
        private set

    /** Naik setiap kali halaman menyentuh batas atas saat bar masih inline; dibaca untuk menunda expand. */
    var topSignal by mutableIntStateOf(0)
        private set

    private var accumulatedScroll = 0f

    fun expand() {
        isInline = false
        accumulatedScroll = 0f
    }

    fun inline() {
        isInline = true
        accumulatedScroll = 0f
    }

    override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
        if (!observeConsumedScroll) observeScroll(available.y)
        return Offset.Zero
    }

    private fun observeScroll(scrollDelta: Float) {
        // If behavior is Never, don't change state
        if (inlineBehavior == FloatingTabBarInlineBehavior.Never) {
            return
        }

        // Reset accumulated scroll if changing direction
        if ((accumulatedScroll > 0 && scrollDelta < 0) || (accumulatedScroll < 0 && scrollDelta > 0)) {
            accumulatedScroll = 0f
        }

        // Accumulate scroll
        accumulatedScroll += scrollDelta

        when (inlineBehavior) {
            FloatingTabBarInlineBehavior.OnScrollDown -> {
                // Check if we've scrolled enough to trigger state change
                if (accumulatedScroll <= -scrollThresholdPx && !isInline) {
                    // Scrolling down enough - transition to inline mode
                    isInline = true
                    accumulatedScroll = 0f // Reset after state change
                } else if (accumulatedScroll >= expandThresholdPx && isInline && !expandOnlyAtTop) {
                    // Scrolling up enough - transition to expanded mode
                    isInline = false
                    accumulatedScroll = 0f // Reset after state change
                }
            }

            FloatingTabBarInlineBehavior.OnScrollUp -> {
                // Check if we've scrolled enough to trigger state change
                if (accumulatedScroll >= scrollThresholdPx && !isInline) {
                    // Scrolling up enough - transition to inline mode
                    isInline = true
                    accumulatedScroll = 0f // Reset after state change
                } else if (accumulatedScroll <= -scrollThresholdPx && isInline) {
                    // Scrolling down enough - transition to expanded mode
                    isInline = false
                    accumulatedScroll = 0f // Reset after state change
                }
            }

            FloatingTabBarInlineBehavior.Never -> {
                // Already handled above, but included for completeness
            }
        }

    }

    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
        if (observeConsumedScroll && source == NestedScrollSource.UserInput) observeScroll(consumed.y)
        // Scrolling up with nothing left to scroll: the page has reached its top.
        if (expandOnlyAtTop &&
            inlineBehavior == FloatingTabBarInlineBehavior.OnScrollDown &&
            isInline &&
            available.y > 0f
        ) {
            topSignal++
        }
        return Offset.Zero
    }
}

/**
 * Creates and remembers a [FloatingTabBarScrollConnection] instance.
 *
 * @param initialIsInline Initial state of the tab bar (inline or expanded). Default is false.
 * @param scrollThreshold The minimum scroll distance required to trigger a state change. Default is 50.dp.
 * @param inlineBehavior Defines when the tab bar should transition to inline state. Default is [FloatingTabBarInlineBehavior.OnScrollDown].
 * @return A remembered [FloatingTabBarScrollConnection] instance.
 */
@Composable
fun rememberFloatingTabBarScrollConnection(
    initialIsInline: Boolean = false,
    scrollThreshold: Dp = 50.dp,
    inlineBehavior: FloatingTabBarInlineBehavior = FloatingTabBarInlineBehavior.OnScrollDown,
    expandOnlyAtTop: Boolean = false,
    expandThreshold: Dp = scrollThreshold,
    observeConsumedScroll: Boolean = false,
): FloatingTabBarScrollConnection = with(LocalDensity.current) {
    val scrollThresholdPx = scrollThreshold.toPx()
    val expandThresholdPx = expandThreshold.toPx()
    remember(scrollThresholdPx, expandThresholdPx, inlineBehavior, initialIsInline, expandOnlyAtTop, observeConsumedScroll) {
        FloatingTabBarScrollConnection(
            initialIsInline,
            scrollThresholdPx,
            inlineBehavior,
            expandOnlyAtTop,
            expandThresholdPx,
            observeConsumedScroll,
        )
    }
}

/**
 * Defines when the floating tab bar should transition to inline state.
 */
enum class FloatingTabBarInlineBehavior {
    /** Never transition to inline - it stays in expanded state */
    Never,

    /** Transition to inline when scrolling down */
    OnScrollDown,

    /** Transition to inline when scrolling up */
    OnScrollUp
}

interface FloatingTabBarScope {
    /**
     * Adds a regular tab to the floating tab bar.
     *
     * @param key Unique identifier for the tab
     * @param title Composable content for the tab title
     * @param icon Composable content for the tab icon
     * @param onClick Callback invoked when the tab is clicked
     * @param indication Optional indication provider for touch feedback, defaults to LocalIndication.current
     */
    fun tab(
        key: Any,
        title: @Composable () -> Unit,
        icon: @Composable () -> Unit,
        onClick: () -> Unit,
        inlineLabel: String? = null,
        indication: (@Composable () -> Indication)? = { LocalIndication.current }
    )

    /**
     * Adds a standalone tab to the floating tab bar.
     *
     * Note: Calling this method more than once will override the previous standalone tab value.
     *
     * @param key Unique identifier for the standalone tab
     * @param icon Composable content for the tab icon
     * @param onClick Callback invoked when the tab is clicked
     * @param indication Optional indication provider for touch feedback, defaults to LocalIndication.current
     */
    fun standaloneTab(
        key: Any,
        icon: @Composable () -> Unit,
        onClick: () -> Unit,
        indication: (@Composable () -> Indication)? = { LocalIndication.current }
    )
}

@Composable
private fun SharedTransitionScope.InlineBar(
    scope: FloatingTabBarScopeImpl,
    selectedTabKey: Any?,
    accessory: (@Composable SharedTransitionScope.(Modifier, AnimatedVisibilityScope) -> Unit)?,
    isAccessoryShared: Boolean,
    onInlineTabClick: () -> Unit,
    colors: FloatingTabBarColors,
    shapes: FloatingTabBarShapes,
    sizes: FloatingTabBarSizes,
    elevations: FloatingTabBarElevations,
    tabBarContentModifier: @Composable () -> Modifier,
    animatedVisibilityScope: AnimatedVisibilityScope,
    neighbourPull: () -> Float = { 0f }
) {
    val inlineTab = scope.getInlineTab(selectedTabKey)
    val standaloneTab = scope.inlineStandaloneTab
    val hasInlineTab = inlineTab != null
    // Tab menyingkir ke sisi awalnya, Search ke sisi akhirnya.
    val startSign = if (LocalLayoutDirection.current == LayoutDirection.Rtl) 1f else -1f

    // With an accessory the row spans the full width ([tab][accessory][standalone],
    // iOS 26 Apple Music style); without one, the cluster is packed and centered.
    Row(
        horizontalArrangement = Arrangement.spacedBy(sizes.inlineComponentSpacing),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(sizes.inlineBarPadding)
            .then(if (accessory == null) Modifier.wrapContentWidth() else Modifier)
            .height(IntrinsicSize.Max)
    ) {
        if (hasInlineTab) {
            InlineTab(
                inlineTab = inlineTab,
                onInlineTabClick = onInlineTabClick,
                shapes = shapes,
                sizes = sizes,
                colors = colors,
                elevations = elevations,
                animatedVisibilityScope = animatedVisibilityScope,
                tabBarContentModifier = tabBarContentModifier,
                modifier = Modifier
                    .neighbourPull(neighbourPull, startSign)
            )
        }

        if (accessory != null) {
            InlineAccessory(
                accessory = accessory,
                isAccessoryShared = isAccessoryShared,
                shapes = shapes,
                colors = colors,
                elevations = elevations,
                animatedVisibilityScope = animatedVisibilityScope,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }

        if (standaloneTab != null) {
            InlineStandaloneTab(
                standaloneTab = standaloneTab,
                shapes = shapes,
                colors = colors,
                elevations = elevations,
                animatedVisibilityScope = animatedVisibilityScope,
                tabBarContentModifier = tabBarContentModifier,
                modifier = Modifier
                    .fillMaxHeight()
                    .aspectRatio(1f)
                    .neighbourPull(neighbourPull, -startSign)
            )
        }
    }
}

@Composable
private fun SharedTransitionScope.InlineTab(
    inlineTab: FloatingTabBarTab,
    onInlineTabClick: () -> Unit,
    shapes: FloatingTabBarShapes,
    sizes: FloatingTabBarSizes,
    colors: FloatingTabBarColors,
    elevations: FloatingTabBarElevations,
    animatedVisibilityScope: AnimatedVisibilityScope,
    modifier: Modifier,
    tabBarContentModifier: @Composable () -> Modifier
) {
    Box(
        modifier = modifier
            .sharedElement(
                sharedContentState = rememberSharedContentState("tabGroup"),
                boundsTransform = LiquidBounds,
                animatedVisibilityScope = animatedVisibilityScope,
                zIndexInOverlay = 1f
            )
            .shadow(
                shape = shapes.tabBarShape,
                elevation = elevations.inlineElevation
            )
            .background(
                color = colors.backgroundColor,
                shape = shapes.tabBarShape
            )
            .clip(shapes.tabBarShape)
            .then(tabBarContentModifier())
            .clickable(
                // Sentuhan pertama hanya membuka bar ke bentuk expanded (mini
                // player kembali di atas). Pindah tab baru terjadi di sentuhan
                // berikutnya, lewat pil tab yang sudah terbuka.
                onClick = { onInlineTabClick() },
                indication = inlineTab.indication?.invoke(),
                interactionSource = remember { MutableInteractionSource() }
            )
            .semantics(mergeDescendants = true) {
                role = Role.Tab
                selected = true
                // The compact control has no text child. Retain its spoken
                // destination and identity when the full row leaves composition.
                inlineTab.inlineLabel?.let { contentDescription = it }
                testTagsAsResourceId = true
                testTag = "player-dock-tab-${inlineTab.key}"
            }
            .padding(sizes.tabInlineContentPadding)
    ) {
        Tab(
            icon = {
                Box(
                    Modifier.sharedElement(
                        sharedContentState = rememberSharedContentState("tab#${inlineTab.key}-icon"),
                        boundsTransform = LiquidBounds,
                        animatedVisibilityScope = animatedVisibilityScope,
                        zIndexInOverlay = 1f
                    )
                ) {
                    inlineTab.icon()
                }
            },
            title = { inlineTab.title() },
            isInline = true
        )
    }
}

@Composable
private fun SharedTransitionScope.InlineStandaloneTab(
    standaloneTab: FloatingTabBarTab,
    shapes: FloatingTabBarShapes,
    colors: FloatingTabBarColors,
    elevations: FloatingTabBarElevations,
    animatedVisibilityScope: AnimatedVisibilityScope,
    modifier: Modifier,
    tabBarContentModifier: @Composable () -> Modifier
) {
    StandaloneTabBody(
        standaloneTab = standaloneTab,
        isInline = true,
        shapes = shapes,
        colors = colors,
        elevation = elevations.inlineElevation,
        animatedVisibilityScope = animatedVisibilityScope,
        tabBarContentModifier = tabBarContentModifier,
        modifier = modifier,
    )
}

/** Minimum time a tap keeps the lens lifted, so a quick tap still shows it rising. */
private const val MIN_LIFT_HOLD_MS = 260L

/** How much the whole circle swells while the lens is lifted. */
private const val STANDALONE_SWELL = 0.05f

/**
 * The standalone tab (Search) in both bar states. A press lifts the same glass
 * lens the tab pill uses: it inflates past the circle on springs, refracts the
 * circle's own glass and glyph, and sheds back to nothing on release. The
 * circle swells with it, riding the lens's own lift spring.
 */
@Composable
private fun SharedTransitionScope.StandaloneTabBody(
    standaloneTab: FloatingTabBarTab,
    isInline: Boolean,
    shapes: FloatingTabBarShapes,
    colors: FloatingTabBarColors,
    elevation: Dp,
    animatedVisibilityScope: AnimatedVisibilityScope,
    tabBarContentModifier: @Composable () -> Modifier,
    modifier: Modifier,
) {
    val reduceAnimation = LocalReduceMotion.current
    val coroutineScope = rememberCoroutineScope()
    // Slower and softer than the tab pill: a Search tap lifts, holds and settles
    // over a longer, rounder spring rather than a quick pop.
    val pill = remember { GlassPillMotion(coroutineScope, 0, slow = 1.6) }
    val glassIndicator = LocalGlassIndicator.current
    pill.reduceMotion = reduceAnimation
    pill.squashScale = glassIndicator.squash
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressedAt = remember { LongArray(1) }

    LaunchedEffect(pressed, reduceAnimation) {
        if (reduceAnimation) return@LaunchedEffect
        if (pressed) {
            pressedAt[0] = SystemClock.uptimeMillis()
            pill.startDrag()
        } else {
            val held = SystemClock.uptimeMillis() - pressedAt[0]
            if (held < MIN_LIFT_HOLD_MS) delay(MIN_LIFT_HOLD_MS - held)
            pill.release(0)
        }
    }

    Box(
        modifier = modifier
            .sharedElement(
                sharedContentState = rememberSharedContentState("standaloneTab"),
                boundsTransform = LiquidBounds,
                animatedVisibilityScope = animatedVisibilityScope,
                zIndexInOverlay = 1f
            )
            .graphicsLayer {
                val swell = if (reduceAnimation) 0f else pill.liftY.coerceAtLeast(0f)
                scaleX = 1f + STANDALONE_SWELL * swell
                scaleY = 1f + STANDALONE_SWELL * swell
            }
    ) {
        Tab(
            icon = standaloneTab.icon,
            title = standaloneTab.title,
            isInline = isInline,
            isStandalone = true,
            modifier = Modifier
                .fillMaxSize()
                .shadow(shape = shapes.standaloneTabShape, elevation = elevation)
                .background(color = colors.backgroundColor, shape = shapes.standaloneTabShape)
                .clip(shapes.standaloneTabShape)
                .then(tabBarContentModifier())
                .semantics {
                    standaloneTab.inlineLabel?.let { contentDescription = it }
                    testTagsAsResourceId = true
                    testTag = "player-dock-tab-${standaloneTab.key}"
                }
                .clickable(
                    onClick = standaloneTab.onClick,
                    indication = standaloneTab.indication?.invoke(),
                    interactionSource = interactionSource,
                ),
        )

        // No selection pill / lens on the standalone Search tab: pressing it only
        // gives the light swell above, never the indicator drawn over the circle.
    }
}

@Composable
private fun SharedTransitionScope.InlineAccessory(
    accessory: (@Composable SharedTransitionScope.(Modifier, AnimatedVisibilityScope) -> Unit)?,
    isAccessoryShared: Boolean,
    colors: FloatingTabBarColors,
    shapes: FloatingTabBarShapes,
    elevations: FloatingTabBarElevations,
    animatedVisibilityScope: AnimatedVisibilityScope,
    modifier: Modifier
) {
    accessory?.let { accessory ->
        Box(
            modifier = modifier
                .then(
                    if (isAccessoryShared) {
                        Modifier.sharedElement(
                            sharedContentState = rememberSharedContentState("accessory"),
                            boundsTransform = LiquidBounds,
                            animatedVisibilityScope = animatedVisibilityScope
                        )
                    } else {
                        Modifier.animateEnterExitAccessory(
                            sharedTransitionScope = this,
                            animatedVisibilityScope = animatedVisibilityScope
                        )
                    }
                )
        ) {
            accessory(
                Modifier
                    .fillMaxSize()
                    .shadow(
                        shape = shapes.accessoryShape,
                        elevation = elevations.inlineElevation
                    )
                    .background(color = colors.accessoryBackgroundColor, shapes.accessoryShape)
                    .clip(shapes.accessoryShape),
                animatedVisibilityScope
            )
        }
    }
}

@Composable
private fun SharedTransitionScope.ExpandedBar(
    scope: FloatingTabBarScopeImpl,
    selectedTabKey: Any?,
    accessory: (@Composable SharedTransitionScope.(Modifier, AnimatedVisibilityScope) -> Unit)?,
    isAccessoryShared: Boolean,
    colors: FloatingTabBarColors,
    shapes: FloatingTabBarShapes,
    sizes: FloatingTabBarSizes,
    elevations: FloatingTabBarElevations,
    tabBarContentModifier: @Composable () -> Modifier,
    animatedVisibilityScope: AnimatedVisibilityScope
) {
    val standaloneTab = scope.standaloneTab
    val hasTabGroup = scope.tabs.isNotEmpty()

    // The accessory spans the full width above the tab row; the tab pill and the
    // standalone tab are packed together and centered (iOS 26 style).
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(sizes.componentSpacing),
        modifier = Modifier.fillMaxWidth()
    ) {
        if (accessory != null) {
            ExpandedAccessory(
                accessory = accessory,
                isAccessoryShared = isAccessoryShared,
                shapes = shapes,
                colors = colors,
                elevations = elevations,
                animatedVisibilityScope = animatedVisibilityScope,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Full width, and the tab pill takes whatever the standalone tab leaves,
        // so the expanded bar measures the same as the app's plain nav bar
        // instead of shrinking to a narrow centred cluster. It also removes the
        // overflow this row used to be able to hit: the pill is now given a
        // width to divide rather than growing past the screen to fit its labels.
        Row(
            horizontalArrangement = Arrangement.spacedBy(sizes.componentSpacing),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max)
        ) {
            if (hasTabGroup) {
                ExpandedTabs(
                    scope = scope,
                    selectedTabKey = selectedTabKey,
                    shapes = shapes,
                    sizes = sizes,
                    colors = colors,
                    elevations = elevations,
                    animatedVisibilityScope = animatedVisibilityScope,
                    tabBarContentModifier = tabBarContentModifier,
                    // Di atas lingkaran Search: indikator yang terangkat melewati tepi pill
                    // tetap tergambar utuh, tidak tertimpa atau terpotong lingkaran.
                    modifier = Modifier.weight(1f).zIndex(1f)
                )
            }

            if (standaloneTab != null) {
                ExpandedStandaloneTab(
                    standaloneTab = standaloneTab,
                    shapes = shapes,
                    colors = colors,
                    elevations = elevations,
                    animatedVisibilityScope = animatedVisibilityScope,
                    tabBarContentModifier = tabBarContentModifier,
                    modifier = Modifier
                        .fillMaxHeight()
                        .aspectRatio(1f)
                )
            }
        }
    }
}

@Composable
private fun SharedTransitionScope.ExpandedAccessory(
    accessory: @Composable SharedTransitionScope.(Modifier, AnimatedVisibilityScope) -> Unit,
    isAccessoryShared: Boolean,
    colors: FloatingTabBarColors,
    shapes: FloatingTabBarShapes,
    elevations: FloatingTabBarElevations,
    animatedVisibilityScope: AnimatedVisibilityScope,
    modifier: Modifier
) {
    Box(
        modifier = modifier
            .then(
                if (isAccessoryShared) {
                    Modifier.sharedElement(
                        sharedContentState = rememberSharedContentState("accessory"),
                        boundsTransform = LiquidBounds,
                        animatedVisibilityScope = animatedVisibilityScope
                    )
                } else {
                    Modifier.animateEnterExitAccessory(
                        sharedTransitionScope = this,
                        animatedVisibilityScope = animatedVisibilityScope
                    )
                }
            )
    ) {
        accessory(
            Modifier
                .shadow(
                    shape = shapes.accessoryShape,
                    elevation = elevations.expandedElevation
                )
                .background(color = colors.accessoryBackgroundColor, shapes.accessoryShape)
                .clip(shapes.accessoryShape),
            animatedVisibilityScope
        )
    }
}
@Composable
private fun SharedTransitionScope.ExpandedTabs(
    scope: FloatingTabBarScopeImpl,
    selectedTabKey: Any?,
    shapes: FloatingTabBarShapes,
    sizes: FloatingTabBarSizes,
    colors: FloatingTabBarColors,
    elevations: FloatingTabBarElevations,
    animatedVisibilityScope: AnimatedVisibilityScope,
    modifier: Modifier,
    tabBarContentModifier: @Composable () -> Modifier
) {
    val inlineTab = scope.getInlineTab(selectedTabKey)
    val selectedTabIndex = scope.tabs.indexOfFirst { it.key == selectedTabKey }
    val currentSelectedTabIndex by rememberUpdatedState(selectedTabIndex)
    val reduceAnimation = LocalReduceMotion.current || !LocalPlayerAppearance.current.glassMotion
    val reduceDynamicBlur = LocalReduceDynamicBlur.current
    val selectionSpec: AnimationSpec<Float> = if (reduceAnimation) {
        snap()
    } else {
        GlassSpring
    }


    val coroutineScope = rememberCoroutineScope()
    val pill = remember { GlassPillMotion(coroutineScope, selectedTabIndex.coerceAtLeast(0)) }
    val glassIndicator = LocalGlassIndicator.current
    pill.reduceMotion = reduceAnimation
    pill.squashScale = glassIndicator.squash
    // The lens samples the recorded page, and "reduce dynamic blur" stops that
    // recording. There the flat pill carries the whole motion on its own.
    val glassPill = isGlassSupported() && !reduceDynamicBlur &&
        com.mangoloads.player.ui.glass.LocalLiquidGlassEnabled.current
    // The solid/reduced-blur fallback has no optical capture or foreground layer.
    val barGlass = if (glassPill) rememberLayerBackdrop() else null
    val tabRow = rememberLayerBackdrop()
    val currentGlassPill by rememberUpdatedState(glassPill)

    var rowSize by remember { mutableStateOf(IntSize.Zero) }
        var lastSelectedTabIndex by remember { mutableIntStateOf(selectedTabIndex) }
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val isRtl = layoutDirection == LayoutDirection.Rtl
    val tabCount = scope.tabs.size
    val tabSpacingPx = with(density) { sizes.tabSpacing.toPx() }
    val tabWidthPx = if (rowSize.width > 0 && tabCount > 0) {
        (rowSize.width - tabSpacingPx * (tabCount - 1)) / tabCount
    } else {
        0f
    }
    val tabStepPx = if (rowSize.width > 0 && tabCount > 0) {
        (rowSize.width + tabSpacingPx) / tabCount
    } else {
        0f
    }
    pill.stepDp = tabStepPx / density.density
    // For the row's drag, which runs in one coroutine for the life of the row
    // and would otherwise keep the step from its first touch.
    val currentTabStepPx by rememberUpdatedState(tabStepPx)
    val currentIsRtl by rememberUpdatedState(isRtl)
    val currentTabWidthPx by rememberUpdatedState(tabWidthPx)

    // The pill rests in its tab's cell and lifts to stand [PILL_GROW_HEIGHT]
    // taller than the whole bar, keeping the cell's proportions as it grows.
    val contentPadding = sizes.tabBarContentPadding
    val padLeftPx = with(density) { contentPadding.calculateLeftPadding(layoutDirection).toPx() }
    val padRightPx = with(density) { contentPadding.calculateRightPadding(layoutDirection).toPx() }
    val padTopPx = with(density) { contentPadding.calculateTopPadding().toPx() }
    val padBottomPx = with(density) { contentPadding.calculateBottomPadding().toPx() }
    val morph = LocalDockMorph.current
    val compactDiameterPx = with(density) { (if (morph != null) DockMetrics.compact else 48.dp).toPx() }
    val iconTopPx = padTopPx + with(density) { sizes.tabExpandedContentPadding.calculateTopPadding().toPx() }
    val expandedIconY = iconTopPx + with(density) { (morph?.iconSize ?: 19.dp).toPx() / 2f }
    val frameForSize: (Float, Float) -> DockMorphFrame = { w, h ->
        DockMorphFrame(w, h, compactDiameterPx, morph?.progress?.invoke() ?: 0f,
            padLeftPx, padRightPx, tabSpacingPx, tabCount, isRtl)
    }
    val morphFrame = remember(morph, compactDiameterPx, padLeftPx, padRightPx, padTopPx, padBottomPx, tabSpacingPx, tabCount, isRtl) {
        derivedStateOf {
            if (morph == null || rowSize.width == 0 || rowSize.height == 0 || tabCount < 2) null
            else frameForSize(rowSize.width + padLeftPx.roundToInt() + padRightPx.roundToInt().toFloat(),
                rowSize.height + padTopPx.roundToInt() + padBottomPx.roundToInt().toFloat())
        }
    }
    val searchExposed by remember(morphFrame) { derivedStateOf { morphFrame.value?.searchExposed == true } }
    val compactNavigation by remember(morph) { derivedStateOf { (morph?.progress?.invoke() ?: 0f) >= .55f } }
    val compactMain = compactMainIndex(selectedTabIndex, tabCount)
    val rowHeightPx = rowSize.height.toFloat()
    val currentRowHeightPx by rememberUpdatedState(rowHeightPx)
    val restSize = Size(tabWidthPx, rowHeightPx)
    val liftedHeightPx = rowHeightPx + padTopPx + padBottomPx +
        with(density) { PILL_GROW_HEIGHT.toPx() * glassIndicator.lift }
    val liftedSize = if (morph != null && rowHeightPx > 0f) {
        Size(tabWidthPx * (1f + DockMetrics.raisedWidthFraction * glassIndicator.lift),
            rowHeightPx * (1f + DockMetrics.raisedHeightFraction * glassIndicator.lift))
    } else if (rowHeightPx > 0f) {
        Size(liftedHeightPx * tabWidthPx / rowHeightPx, liftedHeightPx)
    } else {
        restSize
    }
    // Where the pill's centre is in the row, for a position in tab steps.
    val pillCenterInRow: (Float) -> Offset = { position ->
        val x = position * tabStepPx + tabWidthPx / 2f
        val natural = Offset(if (isRtl) rowSize.width - x else x, rowHeightPx / 2f)
        val frame = morphFrame.value
        if (frame == null || frame.progress == 0f || selectedTabIndex < 0) natural
        else Offset(
            morphLerp(natural.x + padLeftPx, frame.compactX(selectedTabIndex), frame.progress) - padLeftPx,
            frame.iconY(natural.y + padTopPx) - padTopPx,
        )
    }
    val morphPillSize: (Size) -> Size = { natural ->
        val frame = morphFrame.value
        if (frame == null || frame.progress == 0f) natural
        else {
            val inset = (frame.diameter - padTopPx - padBottomPx).coerceAtLeast(1f)
            Size(morphLerp(natural.width, inset, frame.progress), morphLerp(natural.height, inset, frame.progress))
        }
    }
    val raisedAtRest = false
    val raisedHeightPx = with(density) { 10.dp.toPx() }
    val showPill = selectedTabIndex >= 0 && tabWidthPx > 0f
    // Geser tepi depan lensa saat ditarik melewati ujung, searah tarikan (dibalik untuk RTL).
    val overShiftPx: () -> Float = {
        (if (isRtl) -1f else 1f) * pill.over * (tabWidthPx * 0.3f + tabStepPx * 0.1f)
    }

    // Both the optical surface and the foreground mask use these exact row-local bounds.
    val livePillCenter: () -> Offset = {
        val remaining = 1f - (morphFrame.value?.progress ?: 0f)
        pillCenterInRow(pill.position) + Offset(overShiftPx(), 0f) * remaining
    }
    val livePillSize: () -> Size = {
        val live = pill.liveSize(restSize, liftedSize)
        morphPillSize(if (raisedAtRest) Size(live.width, maxOf(live.height, restSize.height + raisedHeightPx)) else live)
    }
    val livePillBounds = { dockPillBounds(livePillCenter(), livePillSize()) }
    val lowerMaterialBoundsInLens = {
        val lens = livePillBounds()
        val frame = morphFrame.value
        if (frame == null || frame.progress == 0f) {
            Rect(-padLeftPx - lens.left, -padTopPx - lens.top,
                rowSize.width + padRightPx - lens.left, rowHeightPx + padBottomPx - lens.top)
        } else {
            val body = if (selectedTabIndex == tabCount - 1 && frame.searchGap > 0f) frame.search else frame.main
            Rect(body.left - padLeftPx - lens.left, body.top - padTopPx - lens.top,
                body.right - padLeftPx - lens.left, body.bottom - padTopPx - lens.top)
        }
    }
    val pillMask = remember { TabPillMask() }
    pillMask.rect = livePillBounds
    val currentLivePillBounds by rememberUpdatedState(livePillBounds)
    val maskForeground = {
        val position = pill.position
        showPill && (raisedAtRest || !pill.isFlat || pill.isHeld ||
            kotlin.math.abs(position - currentSelectedTabIndex) > .001f)
    }
    pillMask.active = maskForeground
    val currentMaskForeground by rememberUpdatedState(maskForeground)

    LaunchedEffect(selectedTabIndex, reduceAnimation) {
        if (selectedTabIndex >= 0) {
            // Back from the standalone tab (Search): the pill flies in from where
            // that tab sits, one step past the last tab, instead of just appearing.
            if (reduceAnimation) {
                pill.snapTo(selectedTabIndex)
            } else if (lastSelectedTabIndex < 0) {
                pill.enterFrom((tabCount - 1).toDouble(), selectedTabIndex)
            } else {
                pill.animateTo(selectedTabIndex)
            }
        }
        lastSelectedTabIndex = selectedTabIndex
    }

    // Unclipped: the lifted pill stands past the bar's edges, so it is drawn
    // here, over the bar, rather than inside the bar's clip.
    Box(
        modifier = modifier
            .sharedElement(
                sharedContentState = rememberSharedContentState("tabGroup"),
                boundsTransform = LiquidBounds,
                animatedVisibilityScope = animatedVisibilityScope,
                zIndexInOverlay = 1f
            )
            // The whole bar swells a little while the pill is lifted (a drag, or a
            // tap carrying it to another tab). It rides the pill's own lift spring,
            // so the two grow together and the bar eases back as the pill lands.
            .graphicsLayer {
                val swell = if (reduceAnimation || morph != null) 0f else pill.liftY.coerceAtLeast(0f)
                scaleX = 1f + 0.03f * swell
                scaleY = 1f + 0.06f * swell
            }
    ) {
        // The actual rendered lower glass is a separate sibling: its recorded
        // pixels are composited over the live page before the selection lens.
        Box(
            modifier = if (morph == null) Modifier
                .shadow(
                    shape = shapes.tabBarShape,
                    elevation = elevations.expandedElevation,
                    clip = false
                )
                .background(
                    color = colors.backgroundColor,
                    shape = shapes.tabBarShape
                ) else Modifier
        ) {
            if (morph == null) {
                Box(
                    Modifier.matchParentSize()
                        .then(if (barGlass != null) Modifier.recordDockMaterial(barGlass) else Modifier)
                        .then(tabBarContentModifier())
                )
            } else {
                // Both real, measured lower surfaces are recorded together, once.
                // Search only contributes exposed pixels while the shapes intersect.
                Box(Modifier.matchParentSize()
                    .then(if (barGlass != null) Modifier.recordDockMaterial(barGlass) else Modifier)) {
                    Box(Modifier.matchParentSize()
                        .placeDockMorph(frameForSize) { it.mainMaterial }
                        .background(colors.backgroundColor, shapes.tabBarShape)
                        .then(tabBarContentModifier()))
                    if (searchExposed) {
                        Box(Modifier.matchParentSize()
                            .maskDockSearchOverlap(frameForSize)
                            .placeDockMorph(frameForSize) { it.searchMaterial }
                            .background(colors.backgroundColor, shapes.tabBarShape)
                            .then(tabBarContentModifier()))
                    }
                }
            }
            Box(Modifier.padding(contentPadding)) {
                if (showPill && !raisedAtRest && (!glassPill || pill.isFlat || pill.flatVisible)) {
                    FlatSelectionPill(
                        color = colors.indicatorColor,
                        barGlass = barGlass,
                        modifier = Modifier
                            .matchParentSize()
                            .pillPlacement(
                                center = { pillCenterInRow(pill.position) },
                                size = { morphPillSize(pill.flatSize(restSize, liftedSize)) },
                            ),
                    )
                }

                if (barGlass != null && showPill && (raisedAtRest || !pill.isFlat)) {
                    GlassSelectionPill(
                        motion = pill,
                        fillColor = colors.indicatorColor,
                        barGlass = barGlass,
                        tabRow = tabRow,
                        modifier = Modifier.matchParentSize().pillPlacement(
                            center = livePillCenter,
                            size = livePillSize,
                        ),
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(sizes.tabSpacing),
                    modifier = Modifier
                        .animateContentSize()
                        .fillMaxWidth()
                        .onSizeChanged { rowSize = it }
                        .onGloballyPositioned { pillMask.rowCoordinates = it }
                        .layerBackdrop(tabRow)
                        // One pointer owner handles press, two-axis drag, commit and
                        // cancellation. Ordinary taps on other tabs remain selectable.
                        .then(if (!compactNavigation) Modifier.pointerInput(Unit) {
                            val slop = viewConfiguration.touchSlop
                            var pending: Job? = null
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                                pending?.cancel()
                                val committed = currentSelectedTabIndex
                                val step = currentTabStepPx
                                if (committed < 0 || step <= 0f) return@awaitEachGesture
                                val direction = if (currentIsRtl) -1f else 1f
                                val x = if (currentIsRtl) size.width - down.position.x else down.position.x
                                val tapped = (x / step).toInt().coerceIn(0, scope.tabs.lastIndex)
                                val pickingUpMovingLens = !pill.isFlat && currentLivePillBounds().contains(down.position)
                                val ownTap = morph != null || glassPill
                                if (down.isConsumed || (!ownTap && tapped != committed && !pickingUpMovingLens)) {
                                    if (pill.isHeld) pill.release(committed)
                                    return@awaitEachGesture
                                }

                                // Pick up the actual current position, not the committed tab's
                                // center; undo endpoint resistance to keep the first move continuous.
                                var initialPosition = pill.position + inverseRubberOvershoot(pill.over)
                                val dragMax = scope.tabs.lastIndex.toFloat() +
                                    if (scope.standaloneTab != null) STANDALONE_DRAG_REACH else 0f
                                var rawPosition = initialPosition
                                var dragged = false
                                var normalUp = false
                                val pressedAt = SystemClock.uptimeMillis()

                                pill.startDrag()
                                val previewingOther = ownTap && tapped != committed && !pickingUpMovingLens
                                if (ownTap) down.consume()

                                try {
                                    while (true) {
                                        val event = awaitPointerEvent(PointerEventPass.Initial)
                                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                        if (event.changes.any { it.id != down.id && it.pressed }) {
                                            // A second pointer cannot inherit or commit this preview.
                                            event.changes.forEach { it.consume() }
                                            break
                                        }
                                        if (change.isConsumed) break
                                        val delta = change.position - down.position
                                        if (change.pressed && delta.getDistance() > slop && !dragged) {
                                            dragged = true
                                            if (previewingOther) initialPosition = pill.position
                                        }
                                        if (dragged) {
                                            // Full displacement from contact, including the initial
                                            // slop distance, so fast motion and reversals do not lag.
                                            change.consume()
                                            rawPosition = initialPosition + delta.x * direction / step
                                            val clamped = rawPosition.coerceIn(0f, dragMax)
                                            pill.pullOver(rubberOvershoot(rawPosition - clamped))
                                            pill.dragTo(clamped)
                                        }
                                        if (!change.pressed) {
                                            if (ownTap) change.consume()
                                            normalUp = true
                                            break
                                        }

                                        if (!dragged) {
                                            // A parent that won a gesture must cancel the preview.
                                            val finalChange = awaitPointerEvent(PointerEventPass.Final)
                                                .changes.firstOrNull { it.id == down.id }
                                            if (!ownTap && finalChange?.isConsumed == true) break
                                        }
                                    }
                                } finally {

                                    if (!normalUp && pill.isHeld) {
                                        pill.release(currentSelectedTabIndex.coerceAtLeast(0))
                                    }
                                }
                                if (!normalUp) return@awaitEachGesture
                                if (dragged) {
                                    val absoluteIndex = rawPosition.coerceIn(0f, dragMax)
                                    val standalone = scope.standaloneTab
                                    if (standalone != null && absoluteIndex > scope.tabs.lastIndex + .5f) {
                                        pill.release(scope.tabs.lastIndex)
                                        standalone.onClick()
                                    } else {
                                        val next = absoluteIndex.roundToInt().coerceIn(0, scope.tabs.lastIndex)
                                        pill.release(next)
                                        if (next != currentSelectedTabIndex) scope.tabs[next].onClick()
                                    }
                                } else {
                                    // Keep a very short tap visible; a new pointer cancels this
                                    // delayed release and takes ownership of the existing shape.
                                    val wait = ((if (morph != null) 110L else MIN_LIFT_HOLD_MS) - (SystemClock.uptimeMillis() - pressedAt))
                                        .coerceAtLeast(0L)
                                    if (ownTap) {
                                        if (tapped != committed) pill.release(tapped)
                                        scope.tabs[tapped].onClick()
                                    }
                                    pending = coroutineScope.launch {
                                        if (wait > 0L) delay(wait)
                                        if (pill.isHeld) pill.release(currentSelectedTabIndex.coerceAtLeast(0))
                                    }
                                }
                            }
                        } else Modifier)
                ) {
                    scope.tabs.forEachIndexed { tabIndex, tab ->
                        val isSelected = tab.key == selectedTabKey
                        val selectionState = stringResource(if (isSelected) R.string.nav_item_selected else R.string.nav_item_not_selected)
                        val visualCoverage = remember(tabIndex, morphFrame) {
                            {
                                val natural = if (currentSelectedTabIndex < 0) 0f
                                    else (1f - abs(pill.position - tabIndex)).coerceIn(0f, 1f)
                                val p = morphFrame.value?.progress ?: 0f
                                morphLerp(natural, if (currentSelectedTabIndex == tabIndex) 1f else 0f, p)
                            }
                        }
                        val tabCoverage = remember(tabIndex) {
                            {
                                // While the upper lens is active the row is neutral;
                                // its actual silhouette supplies the accent pixel mask.
                                if (currentGlassPill && currentMaskForeground()) 0f else visualCoverage()
                            }
                        }
                        val tabPillGeometry = remember(tabIndex) {
                            {
                                if (currentSelectedTabIndex < 0) {
                                    // Pill hidden: far enough away to cover nothing.
                                    Offset(1_000_000f, 0f)
                                } else {
                                    val dx = (pill.position - tabIndex) * currentTabStepPx
                                    Offset(if (currentIsRtl) -dx else dx, currentTabWidthPx)
                                }
                            }
                        }
                        val iconScale by animateFloatAsState(
                            targetValue = if (isSelected) 1.08f else 1f,
                            animationSpec = selectionSpec,
                            label = "glassTabScale"
                        )
                        Tab(
                            icon = {
                                Box(
                                    modifier = (if (tab.key == inlineTab?.key) {
                                        Modifier.sharedElement(
                                            sharedContentState = rememberSharedContentState("tab#${tab.key}-icon"),
                                            boundsTransform = LiquidBounds,
                                            animatedVisibilityScope = animatedVisibilityScope,
                                            zIndexInOverlay = 1f
                                        )
                                    } else {
                                        Modifier.animateEnterExitTab(
                                            sharedTransitionScope = this@ExpandedTabs,
                                            animatedVisibilityScope = animatedVisibilityScope
                                        )
                                    }).graphicsLayer {
                                        val coverage = visualCoverage()
                                        val scale = if (glassPill) {
                                            if (morph != null) 1f
                                            else 1f + .08f * coverage + .20f * glassIndicator.iconLift * pill.material * coverage
                                        } else iconScale
                                        val frame = morphFrame.value
                                        if (frame != null) {
                                            translationX = frame.iconX(tabIndex) - frame.tabCenterX(tabIndex)
                                            val startY = iconTopPx + size.height / 2f
                                            translationY = frame.iconY(startY) - startY
                                            alpha = frame.iconAlpha(tabIndex, currentSelectedTabIndex)
                                            val survives = tabIndex == compactMainIndex(currentSelectedTabIndex, tabCount) || tabIndex == tabCount - 1
                                            val compactScale = morphLerp(1f, if (survives) 1.04f else .72f, frame.progress)
                                            scaleX = scale * compactScale
                                            scaleY = scale * compactScale
                                        } else {
                                            scaleX = scale
                                            scaleY = scale
                                        }
                                    }
                                ) {
                                    CompositionLocalProvider(
                                        LocalTabPillMask provides pillMask,
                                        LocalTabPillCoverage provides tabCoverage,
                                        LocalTabPillGeometry provides tabPillGeometry,
                                    ) {
                                        tab.icon()
                                    }
                                }
                            },
                            title = {
                                Box(
                                    Modifier.animateEnterExitTab(
                                        sharedTransitionScope = this@ExpandedTabs,
                                        animatedVisibilityScope = animatedVisibilityScope
                                    ).graphicsLayer {
                                        val scale = if (glassPill) {
                                            1f + (if (morph != null) 0f else .16f) * glassIndicator.iconLift * pill.material * visualCoverage()
                                        } else 1f
                                        val frame = morphFrame.value
                                        if (frame != null) {
                                            translationX = frame.iconX(tabIndex) - frame.tabCenterX(tabIndex)
                                            alpha = frame.labelAlpha()
                                            val compactScale = morphLerp(1f, .72f, frame.progress)
                                            scaleX = scale * compactScale
                                            scaleY = scale * compactScale
                                        } else {
                                            scaleX = scale
                                            scaleY = scale
                                        }
                                    }
                                ) {
                                    CompositionLocalProvider(
                                        LocalTabPillMask provides pillMask,
                                        LocalTabPillCoverage provides tabCoverage,
                                        LocalTabPillGeometry provides tabPillGeometry,
                                    ) {
                                        tab.title()
                                    }
                                }
                            },
                            isInline = false,
                            // An equal share of the pill each, the way the plain nav bar
                            // divides its own width, rather than each tab being as wide as
                            // its label happens to be.
                            modifier = Modifier
                                .weight(1f)
                                .skipToLookaheadSize()
                                .then(if (morph == null) Modifier.clip(shapes.tabShape) else Modifier.graphicsLayer {
                                    shape = shapes.tabShape
                                    clip = morph.progress() <= 0f
                                })
                                .then(if (compactNavigation) Modifier.clearAndSetSemantics { hideFromAccessibility() }
                                else Modifier.selectable(
                                    selected = isSelected,
                                    role = Role.Tab,
                                    onClick = tab.onClick,
                                    // The optical press owns its feedback; recording the
                                    // default ripple here would tint a background oval with
                                    // the foreground glyph mask. Retain ordinary feedback
                                    // for solid/reduced-motion controls and unselected taps.
                                    indication = if (glassPill && !reduceAnimation && (isSelected || !pill.isFlat)) null
                                    else tab.indication?.invoke(),
                                    interactionSource = remember { MutableInteractionSource() }
                                )
                                .semantics(mergeDescendants = true) {
                                    // Expose the actual selectable control, not its independently
                                    // animated glyph/text descendants, to accessibility and UI tests.
                                    stateDescription = selectionState
                                    if (morph != null) contentDescription = morph.labels[tabIndex]
                                    testTagsAsResourceId = true
                                    testTag = "player-dock-tab-${tab.key}"
                                    if (isSelected && tabIndex == 0 && morph != null) customActions = morph.homeActions()
                                })
                                .padding(sizes.tabExpandedContentPadding)
                        )
                    }
                }
            }
            if (compactNavigation && morph != null) {
                // Only two real compact actions. Their foreground remains in the
                // original row, so no duplicate icon or label is cross-faded in.
                for (index in listOf(compactMain, tabCount - 1)) {
                    val tab = scope.tabs[index]
                    val isSelected = tab.key == selectedTabKey
                    val selectionState = stringResource(if (isSelected) R.string.nav_item_selected else R.string.nav_item_not_selected)
                    Box(Modifier.matchParentSize()
                        .placeDockMorph(frameForSize) { it.compactHitBounds(index, expandedIconY) }
                        .clip(CircleShape)
                        .clickable(
                            role = Role.Button,
                            onClick = tab.onClick,
                            indication = tab.indication?.invoke(),
                            interactionSource = remember { MutableInteractionSource() },
                        )
                        .semantics {
                            contentDescription = morph.labels[index]
                            selected = isSelected
                            stateDescription = selectionState
                            testTagsAsResourceId = true
                            testTag = "player-dock-tab-${tab.key}"
                            if (isSelected && index == 0) customActions = morph.homeActions()
                        })
                }
            }
        }
    }
}

@Composable
private fun SharedTransitionScope.ExpandedStandaloneTab(
    standaloneTab: FloatingTabBarTab,
    shapes: FloatingTabBarShapes,
    colors: FloatingTabBarColors,
    elevations: FloatingTabBarElevations,
    animatedVisibilityScope: AnimatedVisibilityScope,
    modifier: Modifier,
    tabBarContentModifier: @Composable () -> Modifier
) {
    StandaloneTabBody(
        standaloneTab = standaloneTab,
        isInline = false,
        shapes = shapes,
        colors = colors,
        elevation = elevations.expandedElevation,
        animatedVisibilityScope = animatedVisibilityScope,
        tabBarContentModifier = tabBarContentModifier,
        modifier = modifier,
    )
}

@Composable
private fun Tab(
    icon: @Composable () -> Unit,
    title: @Composable () -> Unit,
    isInline: Boolean,
    modifier: Modifier = Modifier,
    isStandalone: Boolean = false
) {
    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        icon()
        if (!isStandalone && !isInline) {
            title()
        }
    }
}

/**
 * A custom modifier that provides smooth enter/exit animations without clipping shadows or other content.
 * This is an alternative to animateEnterExit that uses renderInSharedTransitionScopeOverlay to prevent clipping.
 */
@Composable
private fun Modifier.animateEnterExitAccessory(
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope
): Modifier = with(sharedTransitionScope) {
    with(animatedVisibilityScope) {
        val animatedAlpha by transition.animateFloat { targetState ->
            when (targetState) {
                EnterExitState.Visible -> 1f
                else -> 0f
            }
        }

        this@animateEnterExitAccessory
            .renderInSharedTransitionScopeOverlay()
            .graphicsLayer(
                compositingStrategy = CompositingStrategy.ModulateAlpha,
                alpha = animatedAlpha
            )
    }
}

/**
 * A custom modifier that provides smooth enter/exit animations with fade and blur effects.
 */
@Composable
private fun Modifier.animateEnterExitTab(
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope
): Modifier = with(sharedTransitionScope) {
    with(animatedVisibilityScope) {
        val enterStartFraction = 0.5f
        val enterEndFraction = 0.8f
        val durationMs = 150

        val animatedAlpha by transition.animateFloat(
            transitionSpec = {
                keyframes {
                    durationMillis = durationMs
                    if (targetState == EnterExitState.Visible) {
                        0f atFraction enterStartFraction using FastOutSlowInEasing
                        1f atFraction enterEndFraction
                    }
                }
            }
        ) { targetState ->
            when (targetState) {
                EnterExitState.Visible -> 1f
                else -> 0f
            }
        }

        // 12dp, down from the library's 50. A tab glyph is 28dp across, so a 50dp
        // radius is twice the thing it is blurring — everything past about half
        // the element's width has already dissolved it to nothing and is spent
        // on a wider and wider sample of empty space. 12 reaches the same nothing
        // over a quarter of the area, and there are six of these running at once
        // in the middle of the fold, over glass that is sampling the screen.
        val blurRadius = with(LocalDensity.current) { 12.dp.toPx() }
        val animatedBlur by transition.animateFloat(
            transitionSpec = {
                keyframes {
                    durationMillis = durationMs
                    if (targetState == EnterExitState.Visible) {
                        blurRadius atFraction enterStartFraction using FastOutSlowInEasing
                        0f atFraction enterEndFraction
                    }
                }
            }
        ) { targetState ->
            when (targetState) {
                EnterExitState.Visible -> 0f
                else -> blurRadius
            }
        }

        graphicsLayer {
            alpha = animatedAlpha
            // Null at rest, rather than a zero-radius BlurEffect. A layer holding
            // any render effect at all is composited offscreen for as long as it
            // holds one, so the library's unconditional BlurEffect(0, 0) bought
            // every tab glyph and every tab label a permanent offscreen buffer to
            // pay for a blur of nothing — on a bar that is on screen the whole
            // time the app is.
            renderEffect =
                if (animatedBlur > 0f) BlurEffect(animatedBlur, animatedBlur) else null
        }
    }
}

/** Jarak maksimum, dalam langkah tab, indikator boleh tertarik melewati ujung pill. */
private const val OVERSHOOT_LIMIT = 0.3f

/** Hambatan karet: makin jauh ditarik melewati ujung, makin berat, mendekati [OVERSHOOT_LIMIT]. */
private fun rubberOvershoot(over: Float): Float {
    if (over == 0f) return 0f
    val r = abs(over) / OVERSHOOT_LIMIT
    val v = OVERSHOOT_LIMIT * (r / (r + 1f))
    return if (over < 0f) -v else v
}

/** Inverse of the bounded rubber curve, for picking up an interrupted endpoint recovery. */
private fun inverseRubberOvershoot(over: Float): Float {
    val magnitude = abs(over).coerceAtMost(OVERSHOOT_LIMIT * .99f)
    return kotlin.math.sign(over) * OVERSHOOT_LIMIT * magnitude / (OVERSHOOT_LIMIT - magnitude)
}

/** How far past the last tab, in tab steps, a drag may carry the indicator towards the standalone tab. */
private const val STANDALONE_DRAG_REACH = 0f

private class FloatingTabBarScopeImpl(
    private val inlineSplitLast: Boolean = false,
) : FloatingTabBarScope {
    val tabs = mutableStateListOf<FloatingTabBarTab>()
    var standaloneTab: FloatingTabBarTab? by mutableStateOf(null)
        private set
    private var inlineTab: FloatingTabBarTab? = null

    /**
     * Standalone tab untuk bentuk inline. Jika tidak ada standalone asli,
     * tab terakhir dipisah jadi lingkaran (ikon saja) saat [inlineSplitLast] aktif.
     * Bentuk expanded tetap memakai [standaloneTab] (satu pil).
     */
    val inlineStandaloneTab: FloatingTabBarTab?
        get() = standaloneTab ?: if (inlineSplitLast && tabs.size > 1) {
            tabs.last().let { t ->
                FloatingTabBarTab(
                    key = t.key,
                    inlineLabel = t.inlineLabel,
                    title = {},
                    icon = t.icon,
                    onClick = t.onClick,
                    indication = t.indication
                )
            }
        } else {
            null
        }

    fun getInlineTab(selectedTabKey: Any?): FloatingTabBarTab? {
        return if (selectedTabKey != inlineStandaloneTab?.key) {
            val selectedTab = tabs.find { it.key == selectedTabKey }
            if (selectedTab != null) {
                inlineTab = selectedTab
                selectedTab
            } else {
                inlineTab ?: tabs.firstOrNull()
            }
        } else {
            inlineTab ?: tabs.firstOrNull()
        }
    }

    override fun tab(
        key: Any,
        title: @Composable () -> Unit,
        icon: @Composable () -> Unit,
        onClick: () -> Unit,
        inlineLabel: String?,
        indication: (@Composable () -> Indication)?
    ) {
        tabs.add(
            FloatingTabBarTab(
                key = key,
                title = title,
                icon = icon,
                onClick = onClick,
                inlineLabel = inlineLabel,
                indication = indication
            )
        )
    }

    override fun standaloneTab(
        key: Any,
        icon: @Composable () -> Unit,
        onClick: () -> Unit,
        indication: (@Composable () -> Indication)?
    ) {
        standaloneTab = FloatingTabBarTab(
            key = key,
            title = {},
            icon = icon,
            onClick = onClick,
            indication = indication
        )
    }
}

private data class FloatingTabBarTab(
    val inlineLabel: String? = null,
    val key: Any,
    val title: @Composable () -> Unit,
    val icon: @Composable () -> Unit,
    val onClick: () -> Unit,
    val indication: (@Composable () -> Indication)?
)

/**
 * Represents the colors used in [FloatingTabBar].
 */
@Immutable
data class FloatingTabBarColors(
    val backgroundColor: Color,
    val accessoryBackgroundColor: Color,
    val indicatorColor: Color,
    /** Colour the tab row is masked to inside the lifted glass pill; Unspecified keeps each tab's own colour. */
    val selectedContentColor: Color = Color.Unspecified,
)

/**
 * Represents the shapes used in [FloatingTabBar].
 */
@Immutable
data class FloatingTabBarShapes(
    val tabBarShape: Shape,
    val tabShape: Shape,
    val standaloneTabShape: Shape,
    val accessoryShape: Shape,
)

/**
 * Represents the elevations used in [FloatingTabBar].
 */
@Immutable
data class FloatingTabBarElevations(
    val inlineElevation: Dp,
    val expandedElevation: Dp,
)

/**
 * Represents the sizes and spacing used in [FloatingTabBar].
 */
@Immutable
data class FloatingTabBarSizes(
    val tabBarContentPadding: PaddingValues,
    val tabInlineContentPadding: PaddingValues,
    val tabExpandedContentPadding: PaddingValues,
    val componentSpacing: Dp,
    val tabSpacing: Dp,
    val inlineComponentSpacing: Dp = componentSpacing,
    val inlineBarPadding: PaddingValues = PaddingValues(),
)

/**
 * Contains the default values used by [FloatingTabBar].
 */
object FloatingTabBarDefaults {
    /**
     * Creates a [FloatingTabBarColors] that represents the default colors used in a [FloatingTabBar].
     *
     * @param backgroundColor the color used for the tab bar background
     * @param accessoryBackgroundColor the color used for the accessory background
     * @param indicatorColor the color used behind the selected tab in expanded state
     */
    @Composable
    fun colors(
        backgroundColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
        accessoryBackgroundColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
        indicatorColor: Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
        selectedContentColor: Color = Color.Unspecified,
    ): FloatingTabBarColors = FloatingTabBarColors(
        backgroundColor = backgroundColor,
        accessoryBackgroundColor = accessoryBackgroundColor,
        indicatorColor = indicatorColor,
        selectedContentColor = selectedContentColor,
    )

    /**
     * Creates a [FloatingTabBarShapes] that represents the default shapes used in a [FloatingTabBar].
     *
     * @param tabBarShape the shape used to clip the tab bar
     * @param tabShape the shape used to clip individual tabs. Can be useful for example to control the click ripple effect shape
     * @param standaloneTabShape the shape used to clip the standalone tab
     * @param accessoryShape the shape used to clip the accessory container
     */
    @Composable
    fun shapes(
        tabBarShape: Shape = RoundedCornerShape(100),
        tabShape: Shape = RoundedCornerShape(100),
        standaloneTabShape: Shape = CircleShape,
        accessoryShape: Shape = RoundedCornerShape(100),
    ): FloatingTabBarShapes = FloatingTabBarShapes(
        tabBarShape = tabBarShape,
        tabShape = tabShape,
        standaloneTabShape = standaloneTabShape,
        accessoryShape = accessoryShape,
    )

    /**
     * Creates a [FloatingTabBarSizes] that represents the default sizes used in a [FloatingTabBar].
     *
     * @param tabBarContentPadding the padding applied to the tab bar content. This also applies to the standalone tab content.
     * @param tabInlineContentPadding the padding applied to tabs in inline state
     * @param tabExpandedContentPadding the padding applied to tabs in expanded state
     * @param componentSpacing the spacing between components
     * @param tabSpacing the spacing between tabs in expanded state
     * @param inlineComponentSpacing the spacing between components in inline state
     * @param inlineBarPadding padding around the whole bar in inline state, inside the bar's own
     */
    @Composable
    fun sizes(
        tabBarContentPadding: PaddingValues = PaddingValues(vertical = 4.dp, horizontal = 4.dp),
        tabInlineContentPadding: PaddingValues = PaddingValues(10.dp),
        tabExpandedContentPadding: PaddingValues = PaddingValues(vertical = 6.dp, horizontal = 20.dp),
        componentSpacing: Dp = 8.dp,
        tabSpacing: Dp = 0.dp,
        inlineComponentSpacing: Dp = componentSpacing,
        inlineBarPadding: PaddingValues = PaddingValues(),
    ): FloatingTabBarSizes = FloatingTabBarSizes(
        tabBarContentPadding = tabBarContentPadding,
        tabInlineContentPadding = tabInlineContentPadding,
        tabExpandedContentPadding = tabExpandedContentPadding,
        componentSpacing = componentSpacing,
        tabSpacing = tabSpacing,
        inlineComponentSpacing = inlineComponentSpacing,
        inlineBarPadding = inlineBarPadding,
    )

    /**
     * Creates a [FloatingTabBarElevations] that represents the default elevations used in a [FloatingTabBar].
     *
     * @param inlineElevation the elevation used for tabs in inline state
     * @param expandedElevation the elevation used for tabs in expanded state
     */
    @Composable
    fun elevations(
        inlineElevation: Dp = 6.dp,
        expandedElevation: Dp = 12.dp,
    ): FloatingTabBarElevations = FloatingTabBarElevations(
        inlineElevation = inlineElevation,
        expandedElevation = expandedElevation,
    )
}

internal val LocalRaisedDockLens = androidx.compose.runtime.staticCompositionLocalOf { false }
