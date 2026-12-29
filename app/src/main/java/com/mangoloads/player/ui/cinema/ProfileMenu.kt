package com.mangoloads.player.ui.cinema

import androidx.compose.foundation.verticalScroll

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.neoruaa.glasmio.glass.render.Backdrop
import io.github.neoruaa.glasmio.ui.GlasmioMenu
import io.github.neoruaa.glasmio.ui.GlasmioMenuItem

/** Profile actions use Water's GlasmioMenu morphing directly from the avatar bounds. */
@Composable
internal fun ProfileMenuHost(
    request: ProfileMenuRequest,
    backdrop: Backdrop,
    glass: Boolean,
    onClosed: () -> Unit,
) {
    var expanded by remember(request.token) { mutableStateOf(true) }
    var editing by remember(request.token) { mutableStateOf(false) }
    var showAddons by remember(request.token) { mutableStateOf(false) }
    var pending by remember(request.token) { mutableStateOf<(() -> Unit)?>(null) }
    var editPending by remember(request.token) { mutableStateOf(false) }
    var addonsPending by remember(request.token) { mutableStateOf(false) }
    val itemCount = if (request.copyDiagnostics == null) 4 else 5

    fun choose(action: (() -> Unit)? = null, edit: Boolean = false, addons: Boolean = false) {
        if (expanded) {
            pending = action
            editPending = edit
            addonsPending = addons
            expanded = false
        }
    }

    if (!editing && !showAddons) {
        GlasmioMenu(
            expanded = expanded,
            onExpandedChange = { open -> if (!open) choose() },
            itemCount = itemCount,
            backdrop = backdrop,
            externalAnchorBounds = request.anchor.takeIf { it.width > 0f && it.height > 0f },
            menuWidth = 258.dp,
            onClosed = {
                when {
                    editPending -> editing = true
                    addonsPending -> showAddons = true
                    else -> {
                        val action = pending
                        pending = null
                        action?.invoke()
                        onClosed()
                    }
                }
            },
            anchor = { _ -> Spacer(Modifier.size(0.dp)) },
        ) { _, _ ->
            GlasmioMenuItem(
                title = "My library",
                onClick = { choose() },
                checked = true,
                icon = { ProfileAvatar(request.profile, Modifier.size(28.dp)) },
            )
            GlasmioMenuItem(
                title = "Edit Profile",
                onClick = { choose(edit = true) },
                systemName = "pencil",
            )
            GlasmioMenuItem(
                title = "Add-ons & APIs",
                onClick = { choose(addons = true) },
                systemName = "gearshape",
            )
            GlasmioMenuItem(
                title = "Account Settings",
                onClick = { choose(request.openSettings) },
                systemName = "gearshape",
            )
            request.copyDiagnostics?.let { action ->
                GlasmioMenuItem(
                    title = "Copy Diagnostic Report",
                    onClick = { choose(action) },
                    systemName = "doc.on.doc",
                )
            }
        }
    }

    if (editing) {
        val editScroll = androidx.compose.foundation.rememberScrollState()
        val blurPx = with(androidx.compose.ui.platform.LocalDensity.current) { 56.dp.toPx() }.coerceAtLeast(1f)
        val blurProgress = (editScroll.value / blurPx).coerceIn(0f, 1f)
        com.mangoloads.player.ui.theme.PlayerSheetGlassColors {
            io.github.neoruaa.glasmio.ui.GlasmioBottomSheet(
                onDismissRequest = onClosed,
                sheetState = io.github.neoruaa.glasmio.ui.rememberGlasmioSheetState(
                    skipPartiallyExpanded = false,
                    initialValue = io.github.neoruaa.glasmio.ui.GlasmioSheetValue.Medium,
                ),
                skipPartiallyExpanded = false,
                fitContent = false,
                title = "Edit Profile",
                topBarBlurProgress = blurProgress,
                topBar = {
                    io.github.neoruaa.glasmio.ui.GlasmioSheetTopToolbar(
                        title = "Edit Profile",
                        actions = {
                            io.github.neoruaa.glasmio.ui.GlasmioSheetToolbarButton(onClick = onClosed) {
                                io.github.neoruaa.glasmio.icons.SfIcon(
                                    io.github.neoruaa.glasmio.icons.SfSymbol.Close,
                                    contentDescription = "Done",
                                    size = 18.dp,
                                    tint = Color.White,
                                )
                            }
                        },
                    )
                },
            ) {
                val topInset = io.github.neoruaa.glasmio.ui.LocalGlasmioSheetContentPadding.current.calculateTopPadding()
                Column(
                    Modifier
                        .fillMaxWidth()
                        .verticalScroll(editScroll)
                        .imePadding()
                        .navigationBarsPadding()
                        .padding(start = 20.dp, end = 20.dp, top = topInset, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    ProfileSettings(request.profile)
                    io.github.neoruaa.glasmio.ui.GlasmioButton(
                        onClick = onClosed,
                        emphasis = io.github.neoruaa.glasmio.glass.GlassEmphasis.Prominent,
                        size = io.github.neoruaa.glasmio.ui.GlasmioButtonSize.Large,
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("Done") }
                }
            }
        }
    }
    if (showAddons) {
        val addonsScroll = androidx.compose.foundation.rememberScrollState()
        val blurPx = with(androidx.compose.ui.platform.LocalDensity.current) { 56.dp.toPx() }.coerceAtLeast(1f)
        val blurProgress = (addonsScroll.value / blurPx).coerceIn(0f, 1f)
        com.mangoloads.player.ui.theme.PlayerSheetGlassColors {
            io.github.neoruaa.glasmio.ui.GlasmioBottomSheet(
                onDismissRequest = onClosed,
                sheetState = io.github.neoruaa.glasmio.ui.rememberGlasmioSheetState(skipPartiallyExpanded = true),
                skipPartiallyExpanded = true,
                title = "Add-ons & APIs",
                topBarBlurProgress = blurProgress,
                topBar = {
                    io.github.neoruaa.glasmio.ui.GlasmioSheetTopToolbar(
                        title = "Add-ons & APIs",
                        actions = {
                            io.github.neoruaa.glasmio.ui.GlasmioSheetToolbarButton(onClick = onClosed) {
                                io.github.neoruaa.glasmio.icons.SfIcon(
                                    io.github.neoruaa.glasmio.icons.SfSymbol.Close,
                                    contentDescription = "Done",
                                    size = 18.dp,
                                    tint = Color.White,
                                )
                            }
                        },
                    )
                },
            ) {
                val topInset = io.github.neoruaa.glasmio.ui.LocalGlasmioSheetContentPadding.current.calculateTopPadding()
                AddonsSettingsScreen(
                    onClose = onClosed,
                    embedded = true,
                    topInset = topInset,
                    scrollState = addonsScroll,
                )
            }
        }
    }
}

