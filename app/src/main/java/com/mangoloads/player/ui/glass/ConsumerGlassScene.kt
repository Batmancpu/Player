package com.mangoloads.player.ui.glass

import android.view.View
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.clickable
import io.github.batmancpu.mangoglass.compose.glassPress
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.batmancpu.mangoglass.Region
import io.github.batmancpu.mangoglass.SourceKey
import io.github.batmancpu.mangoglass.compose.GlassMenu
import io.github.batmancpu.mangoglass.compose.GlassSceneState
import io.github.batmancpu.mangoglass.compose.glassSource
import io.github.batmancpu.mangoglass.compose.rememberGlassHost

internal fun Rect.region() = Region(left, top, right, bottom)

internal data class ConsumerMenuRequest(
    val token: Any, val anchor: Rect, val width: Dp, val dismiss: () -> Unit,
    val anchorContent: @Composable () -> Unit,
    val content: @Composable ColumnScope.() -> Unit,
)

internal data class ConsumerButtonRequest(
    val token: Any, val bounds: Rect, val enabled: Boolean, val label: String,
    val click: () -> Unit, val content: @Composable BoxScope.() -> Unit,
)

@Stable
internal class ConsumerGlassScene(
    val engine: GlassSceneState, val view: View, val enabled: Boolean, val reduced: Boolean,
) {
    val source = SourceKey(1, 1)
    var bounds by mutableStateOf(Rect.Zero)
    var menu by mutableStateOf<ConsumerMenuRequest?>(null)
    var button by mutableStateOf<ConsumerButtonRequest?>(null)
    var expanded by mutableStateOf(false)
    var sheet by mutableStateOf<ConsumerSheetRequest?>(null)
    fun open(request: ConsumerMenuRequest) {
        if (menu == null || menu?.token == request.token) {
            menu = request
            expanded = true
        }
    }
    fun close(token: Any) { if (menu?.token == token) expanded = false }
    fun release(token: Any) {
        if (menu?.token == token) { menu = null; expanded = false }
    }
}

internal val LocalConsumerGlassObserver = staticCompositionLocalOf<((ConsumerGlassScene) -> Unit)?> { null }

internal val LocalMangoMenusEnabled = staticCompositionLocalOf { true }

internal val LocalConsumerGlass = staticCompositionLocalOf<ConsumerGlassScene?> { null }

@Composable
internal fun rememberConsumerGlass(enabled: Boolean, reduced: Boolean): ConsumerGlassScene {
    val view = LocalView.current
    val engine = rememberGlassHost(1, reduced)
    return remember(engine, view, enabled, reduced) { ConsumerGlassScene(engine, view, enabled, reduced) }
}

internal fun Modifier.consumerBase(scene: ConsumerGlassScene): Modifier =
    onGloballyPositioned {
        val p = it.positionInWindow()
        scene.bounds = Rect(p.x, p.y, p.x + it.size.width, p.y + it.size.height)
    }.then(if (scene.enabled) Modifier.glassSource(scene.engine, scene.source) else Modifier)

/** One root overlay owns each menu. Dialog windows retain the existing local menu. */
@Composable
internal fun ConsumerAnchoredMenu(
    expanded: Boolean, onDismissRequest: () -> Unit, menuWidth: Dp = 264.dp,
    panelModifier: (@Composable () -> Modifier)? = null,
    anchor: @Composable () -> Unit, content: @Composable ColumnScope.() -> Unit,
) {
    val scene = LocalConsumerGlass.current
    val view = LocalView.current
    if (scene == null || view.rootView !== scene.view.rootView) {
        AnchoredLiquidMenu(expanded = expanded, onDismissRequest = onDismissRequest,
            menuWidth = menuWidth, panelModifier = panelModifier, anchor = anchor, content = content)
        return
    }
    val token = remember { Any() }
    var anchorBounds by remember { mutableStateOf(Rect.Zero) }
    val dismiss by rememberUpdatedState(onDismissRequest)
    val currentAnchor by rememberUpdatedState(anchor)
    val currentContent by rememberUpdatedState(content)
    val owns = scene.menu?.token == token
    Box(Modifier.onGloballyPositioned {
        val p = it.positionInWindow()
        anchorBounds = Rect(p.x, p.y, p.x + it.size.width, p.y + it.size.height)
    }.graphicsLayer { alpha = if (owns) 0f else 1f }
        .then(if (owns) Modifier.clearAndSetSemantics {} else Modifier)) { anchor() }
    LaunchedEffect(expanded, anchorBounds, scene) {
        if (expanded && anchorBounds.width > 0 && anchorBounds.height > 0) {
            scene.open(ConsumerMenuRequest(token, anchorBounds, menuWidth, { dismiss() },
                { currentAnchor() }, { currentContent() }))
        } else if (!expanded) scene.close(token)
    }
    DisposableEffect(scene, token) { onDispose { scene.release(token) } }
}

@Composable
internal fun ConsumerMenuLayer(scene: ConsumerGlassScene) {
    val request = scene.menu ?: return
    val window = scene.bounds
    if (window.width <= 0 || window.height <= 0) return
    val a = request.anchor
    val density = LocalDensity.current
    val margin = with(density) { 11.dp.toPx() }
    val width = with(density) { request.width.toPx() }.coerceAtMost((window.width-2*margin).coerceAtLeast(1f))
    // Measure the stable content at its destination width. Long menus scroll within the safe window.
    var measured by remember(request.token) { mutableFloatStateOf(with(density) { 216.dp.toPx() }) }
    val height = measured.coerceIn(1f, (window.height-2*margin).coerceAtLeast(1f))
    val left = (a.right-width).coerceIn(window.left+margin, (window.right-margin-width).coerceAtLeast(window.left+margin))
    val preferred = if (a.top+height <= window.bottom-margin) a.top else a.bottom-height
    val top = preferred.coerceIn(window.top+margin, (window.bottom-margin-height).coerceAtLeast(window.top+margin))
    val dest = Region(left,top,left+width,top+height)
    val anchor = request.anchor.region()
    GlassMenu(scene.engine, scene.source, System.identityHashCode(request.token).toLong(), anchor, anchor,
        dest, with(density) { 24.dp.toPx() }, scene.expanded, "Menu",
        onDismiss = { request.dismiss(); scene.close(request.token) },
        onReturned = { scene.release(request.token) }, reducedMotion = scene.reduced,
        anchorContent = { request.anchorContent() }) {
        Column(Modifier.fillMaxWidth().wrapContentHeight(Alignment.Top, unbounded = true)
            .heightIn(max = with(density) { (window.height-2*margin).coerceAtLeast(1f).toDp() })
            .onGloballyPositioned { measured = it.size.height.toFloat().coerceAtLeast(1f) }
            .verticalScroll(rememberScrollState()), content = request.content)
    }
}

/** Draw a floating button outside the recorded base so it can never sample itself. */
@Composable
internal fun ConsumerButtonLayer(scene: ConsumerGlassScene, hidden: Boolean) {
    val request=scene.button ?: return
    val window=scene.bounds
    if (window.width <= 0f || window.height <= 0f || request.bounds.width <= 0f) return
    val b=request.bounds
    val density=LocalDensity.current
    Box(Modifier.absoluteOffset {
        androidx.compose.ui.unit.IntOffset((b.left-window.left).toInt(),(b.top-window.top).toInt())
    }.size(with(density) { b.width.toDp() },with(density) { b.height.toDp() })
        .graphicsLayer { alpha=if (hidden) 0f else 1f }
        .then(if (scene.enabled && !hidden) Modifier.glassPress(scene.engine,
            System.identityHashCode(request.token).toLong(),scene.source,26.dp) else Modifier)
        .then(if (hidden) Modifier.clearAndSetSemantics {} else Modifier
            .semantics { contentDescription=request.label }
            .clickable(enabled=request.enabled, role=Role.Button, onClick=request.click)),
        contentAlignment=Alignment.Center, content=request.content)
}

internal data class ConsumerSheetRequest(
    val token: Any, val title: () -> String, val dismiss: () -> Unit,
    val canScrollBack: () -> Boolean, val content: @Composable () -> Unit,
)

@Composable
internal fun canUseConsumerSheet(): Boolean {
    val scene = LocalConsumerGlass.current
    val view = LocalView.current
    return scene != null && scene.enabled && view.rootView === scene.view.rootView
}

/** Register content with the root window so the sheet never samples itself. */
@Composable
internal fun ConsumerSheet(
    title: String, onDismiss: () -> Unit, canScrollBack: () -> Boolean, content: @Composable () -> Unit,
) {
    val scene = checkNotNull(LocalConsumerGlass.current)
    val token = remember { Any() }
    val latestTitle by rememberUpdatedState(title)
    val latestDismiss by rememberUpdatedState(onDismiss)
    val latestScroll by rememberUpdatedState(canScrollBack)
    val latestContent by rememberUpdatedState(content)
    DisposableEffect(scene, token) {
        val request = ConsumerSheetRequest(token, { latestTitle }, { latestDismiss() },
            { latestScroll() }, { latestContent() })
        scene.sheet = request
        onDispose { if (scene.sheet?.token === token) scene.sheet = null }
    }
}

@Composable
internal fun ConsumerSheetLayer(scene: ConsumerGlassScene) {
    val request = scene.sheet ?: return
    androidx.compose.runtime.key(request.token) {
        io.github.batmancpu.mangoglass.compose.GlassSheet(
            scene.engine, scene.source, System.identityHashCode(request.token).toLong(), request.title(),
            onDismiss = request.dismiss, childCanScrollBackward = request.canScrollBack, reducedMotion = scene.reduced,
        ) {
            CompositionLocalProvider(LocalConsumerGlass provides scene) {
                Box(Modifier.fillMaxWidth().weight(1f)) { request.content() }
            }
        }
    }
}
