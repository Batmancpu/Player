package com.mangoloads.player.ui.cinema

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.AbsoluteAlignment
import com.mangoloads.player.ui.icons.PlayerGlyph
import com.mangoloads.player.ui.icons.PlayerGlyphIcon
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.*
import com.mangoloads.player.ui.glass.*
import io.github.batmancpu.mangoglass.compose.GlassMenu
import com.mangoloads.player.ui.glass.backdrop.Backdrop
import kotlin.math.roundToInt

/** Profile actions share the same root-owned Mango shell as title and episode menus. */
@Composable
internal fun ProfileMenuHost(
    request: ProfileMenuRequest, backdrop: Backdrop, glass: Boolean, onClosed: () -> Unit,
) {
    val scene = LocalConsumerGlass.current
    if (scene == null || scene.bounds.width <= 0 || scene.bounds.height <= 0) {
        LegacyProfileMenuHost(request, backdrop, glass, onClosed)
        return
    }
    val density = LocalDensity.current
    val window = scene.bounds
    val source = request.anchor
    val margin = with(density) { 11.dp.toPx() }
    val width = with(density) { 258.dp.toPx() }.coerceAtMost((window.width-2*margin).coerceAtLeast(1f))
    val rows = if (request.copyDiagnostics == null) 4 else 5
    val height = with(density) { (rows*54+20).dp.toPx() }.coerceAtMost((window.height-2*margin).coerceAtLeast(1f))
    val left = (source.right-width).coerceIn(window.left+margin, (window.right-margin-width).coerceAtLeast(window.left+margin))
    val top = source.top.coerceIn(window.top+margin, (window.bottom-margin-height).coerceAtLeast(window.top+margin))
    val destination = Rect(left, top, left+width, top+height)
    var expanded by remember(request.token) { mutableStateOf(true) }
    var editing by remember(request.token) { mutableStateOf(false) }
    var showAddons by remember(request.token) { mutableStateOf(false) }
    var pending by remember(request.token) { mutableStateOf<(() -> Unit)?>(null) }
    var editPending by remember(request.token) { mutableStateOf(false) }
    var addonsPending by remember(request.token) { mutableStateOf(false) }
    fun choose(action: (() -> Unit)? = null, edit: Boolean = false, addons: Boolean = false) {
        if (expanded) { pending = action; editPending = edit; addonsPending = addons; expanded = false }
    }
    io.github.batmancpu.mangoglass.compose.GlassMenu(
        scene.engine, scene.source, System.identityHashCode(request.token).toLong(),
        source.region(), source.region(), destination.region(), with(density) { 24.dp.toPx() },
        expanded, "Profile menu", onDismiss = { choose() },
        onReturned = {
            if (editPending) editing = true
            else if (addonsPending) showAddons = true
            else { pending?.invoke(); pending = null; onClosed() }
        },
        reducedMotion = scene.reduced,
        anchorContent = { ProfileAvatar(request.profile, Modifier.fillMaxSize()) },
    ) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 8.dp)) {
            Row(Modifier.fillMaxWidth().heightIn(min = 54.dp).clickable { choose() }
                .padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                ProfileAvatar(request.profile, Modifier.size(32.dp))
                Spacer(Modifier.width(12.dp))
                Text("My library", Modifier.weight(1f), color = Color.White)
                PlayerGlyphIcon(PlayerGlyph.PROFILE_CHECK, "Current library", size = 18.dp, tint = Color(0xff438a61))
            }
            ProfileMenuRow("Edit Profile", { PlayerGlyphIcon(PlayerGlyph.PROFILE_EDIT, null, size = 21.dp) }, true) {
                choose(edit = true)
            }
            HorizontalDivider(Modifier.padding(start = 60.dp, end = 16.dp), color = Color.White.copy(alpha = .12f))
            ProfileMenuRow("Add-ons & APIs", { PlayerGlyphIcon(PlayerGlyph.PROFILE_SETTINGS, null, size = 21.dp) }, true) {
                choose(addons = true)
            }
            ProfileMenuRow("Account Settings", { PlayerGlyphIcon(PlayerGlyph.PROFILE_SETTINGS, null, size = 22.dp) }, true) {
                choose(request.openSettings)
            }
            request.copyDiagnostics?.let { action ->
                ProfileMenuRow("Copy Diagnostic Report", { PlayerGlyphIcon(PlayerGlyph.PROFILE_COPY, null, size = 21.dp) }, true) {
                    choose(action)
                }
            }
        }
    }
    if (editing) androidx.compose.ui.window.Dialog(onDismissRequest = onClosed) {
        Surface(shape = RoundedCornerShape(28.dp), color = Color(0xFF262528)) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ProfileSettings(request.profile)
                TextButton(onClick = onClosed) { Text("Done") }
            }
        }
    }
    if (showAddons) androidx.compose.ui.window.Dialog(
        onDismissRequest = onClosed,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
    ) {
        AddonsSettingsScreen(onClose = onClosed)
    }
}

/** One root-coordinate material whose bounds, not a scaled raster, grow from the avatar. */
@Composable
private fun LegacyProfileMenuHost(
    request: ProfileMenuRequest,
    backdrop: Backdrop,
    glass: Boolean,
    onClosed: () -> Unit,
) {
    val reduced = LocalReduceMotion.current
    var expanded by remember(request.token) { mutableStateOf(true) }
    var afterClose by remember(request.token) { mutableStateOf<(() -> Unit)?>(null) }
    var editing by remember(request.token) { mutableStateOf(false) }
    val progress = remember(request.token) { Animatable(0f) }
    val close = {
        afterClose = null
        expanded = false
    }
    fun choose(action: () -> Unit, handoff: Boolean = false) {
        if (expanded) {
            if (handoff) action() else afterClose = action
            expanded = false
        }
    }
    BackHandler(!editing) { close() }
    LaunchedEffect(expanded, reduced) {
        if (reduced) progress.snapTo(if (expanded) 1f else 0f)
        else progress.animateTo(if (expanded) 1f else 0f,
            spring(dampingRatio = if (expanded) .77f else .92f, stiffness = if (expanded) 380f else 620f))
        if (!expanded) {
            val action = afterClose
            afterClose = null
            action?.invoke()
            if (!editing) onClosed()
        }
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val density = LocalDensity.current
        val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
        val margin = with(density) { 11.dp.toPx() }
        val widthPx = constraints.maxWidth.toFloat()
        val heightPx = constraints.maxHeight.toFloat()
        val targetWidth = (widthPx - margin * 2).coerceAtMost(with(density) { 258.dp.toPx() }).coerceAtLeast(1f)
        val source = request.anchor
        val targetLeft = if (rtl) source.left.coerceIn(margin, (widthPx - margin - targetWidth).coerceAtLeast(margin))
            else (source.right - targetWidth).coerceIn(margin, (widthPx - margin - targetWidth).coerceAtLeast(margin))
        val targetTop = source.top.coerceIn(margin, (heightPx - margin - 100f).coerceAtLeast(margin))
        val maxMenuHeight = (heightPx - targetTop - margin).coerceAtLeast(1f)
        val rows = if (request.copyDiagnostics == null) 3 else 4
        var measuredHeight by remember(request.token) { mutableIntStateOf(with(density) { (rows * 54 + 20).dp.roundToPx() }) }
        val targetHeight = measuredHeight.toFloat().coerceAtMost(maxMenuHeight)
        Box(Modifier.matchParentSize().clickable(
            interactionSource = remember { MutableInteractionSource() }, indication = null,
            onClickLabel = "Dismiss profile menu", onClick = close,
        ))
        val p = progress.value.coerceIn(0f, 1.025f)
        fun mix(a: Float, b: Float) = a + (b - a) * p
        val left = mix(source.left, targetLeft)
        val top = mix(source.top, targetTop)
        val w = mix(source.width, targetWidth).coerceAtLeast(1f)
        val h = mix(source.height, targetHeight).coerceAtLeast(1f)
        val radius = with(density) { minOf(32.dp.toPx(), w / 2, h / 2).toDp() }
        val shape = RoundedCornerShape(radius)
        if (!editing) Box(
            Modifier.absoluteOffset { IntOffset(left.roundToInt(), top.roundToInt()) }
                .requiredSize(with(density) { w.toDp() }, with(density) { h.toDp() })
                .then(if (glass) Modifier.liquidSurface(shape, backdrop, Color.White.copy(alpha = .10f), foregroundContrast = .55f)
                    else Modifier.background(Color(0xFF29292E), shape))
                .clip(shape)
                .semantics { paneTitle = "Profile menu"; isTraversalGroup = true },
            contentAlignment = Alignment.TopEnd,
        ) {
            Column(
                Modifier.wrapContentWidth(Alignment.End, unbounded = true).width(with(density) { targetWidth.toDp() })
                    .wrapContentHeight(Alignment.Top, unbounded = true)
                    .heightIn(max = with(density) { maxMenuHeight.toDp() })
                    .onSizeChanged { measuredHeight = it.height }
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 8.dp)
                    .graphicsLayer { alpha = ((progress.value - .18f) / .55f).coerceIn(0f, 1f) }
                    .then(if (p < .65f) Modifier.clearAndSetSemantics {} else Modifier),
            ) {
                Row(Modifier.fillMaxWidth().heightIn(min = 54.dp).clickable(enabled = p >= .65f) { close() }
                    .padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Spacer(Modifier.size(32.dp))
                    Spacer(Modifier.width(12.dp))
                    Text("My library", Modifier.weight(1f), color = Color.White)
                    Box(Modifier.size(24.dp).background(Color(0xFF438A61), CircleShape),
                        contentAlignment = Alignment.Center) {
                        PlayerGlyphIcon(PlayerGlyph.PROFILE_CHECK, "Current library", size = 15.dp, tint = Color.White)
                    }
                }
                ProfileMenuRow("Edit Profile", { PlayerGlyphIcon(PlayerGlyph.PROFILE_EDIT, null, size = 21.dp) }, p >= .65f) {
                    choose(action = { editing = true })
                }
                HorizontalDivider(Modifier.padding(start = 60.dp, end = 16.dp), color = Color.White.copy(alpha = .12f))
                ProfileMenuRow("Account Settings", { PlayerGlyphIcon(PlayerGlyph.PROFILE_SETTINGS, null, size = 22.dp) }, p >= .65f) {
                    choose(request.openSettings, handoff = true)
                }
                request.copyDiagnostics?.let { action ->
                    ProfileMenuRow("Copy Diagnostic Report", { PlayerGlyphIcon(PlayerGlyph.PROFILE_COPY, null, size = 21.dp) }, p >= .65f) { choose(action) }
                }
            }
            // The single visible avatar travels towards the first row while its containing
            // material expands. The title and actions stay at their real type size.
            val tokenSize = mix(source.width, with(density) { 32.dp.toPx() })
            val rowX = if (rtl) targetLeft + targetWidth - with(density) { 48.dp.toPx() }
                else targetLeft + with(density) { 16.dp.toPx() }
            val rowY = targetTop + with(density) { 19.dp.toPx() }
            ProfileAvatar(request.profile, Modifier.align(AbsoluteAlignment.TopLeft)
                .absoluteOffset { IntOffset((mix(source.left, rowX) - left).roundToInt(), (mix(source.top, rowY) - top).roundToInt()) }
                .size(with(density) { tokenSize.toDp() }))
        }
    }
    if (editing) androidx.compose.ui.window.Dialog(onDismissRequest = { onClosed() }) {
        Surface(shape = RoundedCornerShape(28.dp), color = Color(0xFF262528)) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ProfileSettings(request.profile)
                TextButton(onClick = onClosed) { Text("Done") }
            }
        }
    }
}

@Composable
private fun ProfileMenuRow(label: String, icon: @Composable () -> Unit, enabled: Boolean, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 54.dp).clickable(enabled = enabled, onClick = onClick)
        .padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(32.dp), contentAlignment = Alignment.Center) { icon() }
        Spacer(Modifier.width(12.dp))
        Text(label, color = Color.White)
    }
}
