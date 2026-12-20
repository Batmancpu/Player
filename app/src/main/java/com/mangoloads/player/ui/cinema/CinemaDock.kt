package com.mangoloads.player.ui.cinema

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.semantics.CustomAccessibilityAction
import com.mangoloads.player.ui.glass.LocalPlayerAppearance
import com.mangoloads.player.ui.glass.LocalReduceMotion
import com.mangoloads.player.ui.glass.PlayerGlassDock
import com.mangoloads.player.ui.glass.DockMetrics
import com.mangoloads.player.ui.glass.LocalAppBackdrop
import com.mangoloads.player.ui.glass.LocalLiquidGlassEnabled
import com.mangoloads.player.ui.glass.backdrop.Backdrop
import com.mangoloads.player.ui.glass.glassJelly
import com.mangoloads.player.ui.glass.LocalConsumerGlass

@Composable
internal fun CinemaDock(
    selected: Int,
    collapsed: Boolean,
    source: Backdrop,
    glass: Boolean,
    onSelected: (Int, Boolean) -> Unit,
    modifier: Modifier = Modifier,
    homeActions: () -> List<CustomAccessibilityAction> = { emptyList() },
) {
    val scene = LocalConsumerGlass.current
    if (scene != null && scene.enabled && glass) {
        MangoCinemaDock(scene, selected, collapsed, onSelected, modifier, homeActions)
        return
    }
    val reduceMotion = LocalReduceMotion.current || !LocalPlayerAppearance.current.glassMotion
    val progress = animateFloatAsState(
        if (collapsed) 1f else 0f,
        // brrMusic's LiquidBounds spring; only the material may pass the resting
        // boundary. Navigation geometry remains based on clamped progress.
        if (reduceMotion) snap() else spring(dampingRatio = .62f, stiffness = 320f, visibilityThreshold = .002f),
        label = "Library dock",
    )
    val reduced = rememberUpdatedState(reduceMotion)
    val target = rememberUpdatedState(if (collapsed) 1f else 0f)
    val readProgress = remember(progress) { { if (reduced.value) target.value else progress.value } }
    // The compact rail has only its actual two hit targets; the transparent gap
    // must not retain the expanded row's full-width pointer observer.
    val expandedInput by remember(readProgress) { derivedStateOf { readProgress() < .55f } }
    Box(modifier.fillMaxWidth().heightIn(min = DockMetrics.wrapperHeight)) {
        CompositionLocalProvider(LocalAppBackdrop provides source, LocalLiquidGlassEnabled provides glass) {
        PlayerGlassDock(
            selected = selected,
            onSelected = { index -> onSelected(index, readProgress() >= .55f) },
            collapseProgress = readProgress,
            reportAnchors = false,
            homeActions = homeActions,
            modifier = Modifier.align(Alignment.BottomCenter)
                .padding(horizontal = DockMetrics.horizontalInset, vertical = DockMetrics.bottomInset).widthIn(max = 520.dp).fillMaxWidth()
                .then(if (expandedInput) Modifier.glassJelly(trackChildDrag = true) else Modifier),
        )
        }
    }
}
