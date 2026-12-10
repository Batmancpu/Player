package com.mangoloads.player.ui.cinema

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mangoloads.player.ui.glass.LocalPlayerAppearance
import com.mangoloads.player.ui.glass.LocalReduceMotion
import com.mangoloads.player.ui.glass.PlayerGlassDock
import com.mangoloads.player.ui.glass.backdrop.Backdrop
import com.mangoloads.player.ui.glass.glassJelly

@Composable
internal fun CinemaDock(
    selected: Int,
    collapsed: Boolean,
    source: Backdrop,
    glass: Boolean,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = LocalReduceMotion.current || !LocalPlayerAppearance.current.glassMotion
    val progress = animateFloatAsState(
        if (collapsed) 1f else 0f,
        if (reduceMotion) snap() else spring(dampingRatio = .83f, stiffness = 195f, visibilityThreshold = .002f),
        label = "Library dock",
    )
    val readProgress = remember(progress) { { progress.value.coerceIn(0f, 1f) } }
    // The compact rail has only its actual two hit targets; the transparent gap
    // must not retain the expanded row's full-width pointer observer.
    val expandedInput by remember(progress) { derivedStateOf { progress.value < .55f } }
    Box(modifier.fillMaxWidth().height(80.dp)) {
        PlayerGlassDock(
            selected = selected,
            onSelected = onSelected,
            collapseProgress = readProgress,
            reportAnchors = false,
            modifier = Modifier.align(Alignment.BottomCenter)
                .padding(horizontal = 18.dp, vertical = 12.dp).widthIn(max = 520.dp).fillMaxWidth()
                .then(if (expandedInput) Modifier.glassJelly(trackChildDrag = true) else Modifier),
        )
    }
}
