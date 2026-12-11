package com.mangoloads.player.ui.player

import android.net.Uri
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.mangoloads.player.ui.glass.PlayerUiSettingsStore
import com.mangoloads.player.ui.glass.rememberSystemReduceMotion

internal data class PlaybackExitArtwork(val title: String, val artwork: Uri?, val origin: PlaybackLaunchOrigin)

@Composable
internal fun PlaybackArtworkLayer(
    title: String, artwork: Uri?, origin: PlaybackLaunchOrigin?, progress: () -> Float,
    modifier: Modifier = Modifier,
) {
    var artworkReady by remember(artwork) { mutableStateOf(false) }
    // Clip the artwork rather than scaling the decoded video surface or distorting its aspect.
    Box(
        modifier.fillMaxSize().clearAndSetSemantics { }.drawWithContent {
            val bounds = origin?.takeIf { it.compatible(size.width, size.height) }?.expanded(progress())
            if (bounds == null) drawContent()
            else clipRect(bounds.left * size.width, bounds.top * size.height,
                bounds.right * size.width, bounds.bottom * size.height) { this@drawWithContent.drawContent() }
        }.background(Color(0xFF18181A)),
        contentAlignment = Alignment.Center,
    ) {
        if (!artworkReady) Text(title, Modifier.padding(32.dp), color = Color.White.copy(alpha = .65f),
            style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
        if (artwork != null) AsyncImage(artwork, null, Modifier.fillMaxSize(), contentScale = ContentScale.Fit,
            onSuccess = { artworkReady = true }, onError = { artworkReady = false })
    }
}

@Composable
internal fun PlaybackExitTransition(exit: PlaybackExitArtwork, onFinished: () -> Unit) {
    val context = LocalContext.current
    val appearance = remember(context) { PlayerUiSettingsStore(context).appearance() }
    val reduceMotion = rememberSystemReduceMotion() || appearance.reduceMotion
    val progress = remember(exit) { Animatable(1f) }
    LaunchedEffect(exit, reduceMotion) {
        if (!reduceMotion) progress.animateTo(0f, tween(220, easing = FastOutSlowInEasing))
        onFinished()
    }
    if (!reduceMotion) PlaybackArtworkLayer(exit.title, exit.artwork, exit.origin, { progress.value },
        Modifier.pointerInput(exit) {
            // The restored catalogue is visible but must not receive a tap through the departing artwork.
            awaitPointerEventScope {
                while (true) awaitPointerEvent(PointerEventPass.Initial).changes.forEach { it.consume() }
            }
        }.graphicsLayer { alpha = progress.value.coerceIn(0f, 1f) })
}
