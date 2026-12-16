package com.mangoloads.player.ui.player

import android.net.Uri
import android.view.TextureView
import androidx.annotation.OptIn
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.C
import androidx.media3.common.ColorInfo
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import com.mangoloads.player.BuildConfig
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

internal data class TrailerHeroWindow(val beginMs: Long, val endMs: Long)

internal fun trailerHeroWindow(durationMs: Long, seekable: Boolean): TrailerHeroWindow? {
    if (!seekable || durationMs !in 2_500L..300_000L) return null
    val edge = durationMs / 10L
    return TrailerHeroWindow(edge, durationMs - edge)
}

internal fun trailerHeroViewportReady(size: Int, offset: Int, viewportStart: Int, viewportEnd: Int): Boolean {
    val span = viewportEnd.toLong() - viewportStart
    if (size <= 0 || span <= 0L) return false
    val visible = (minOf(offset.toLong() + size, viewportEnd.toLong()) - maxOf(offset, viewportStart)).coerceAtLeast(0L)
    return visible * 4L >= minOf(size.toLong(), span) * 3L
}

@Composable
internal fun rememberTrailerHeroForeground(): Boolean {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var foreground by remember(lifecycle) { mutableStateOf(lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) }
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, _ ->
            foreground = lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    return foreground
}

/** Purely decorative. The poster stays underneath until the centered clip actually plays. */
@Composable
@OptIn(UnstableApi::class)
internal fun OwnedTrailerHero(uri: Uri, modifier: Modifier = Modifier, allowLiveRunout: Boolean = false) {
    val context = LocalContext.current.applicationContext
    val player = remember(uri, context) {
        val selector = DefaultTrackSelector(context)
        selector.setParameters(selector.buildUponParameters()
            .setExceedVideoConstraintsIfNecessary(false)
            .setTrackTypeDisabled(C.TRACK_TYPE_AUDIO, true)
            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
            .setMaxVideoSize(1280, 1280)
            .setMaxVideoFrameRate(30)
            .build())
        ExoPlayer.Builder(context).setTrackSelector(selector).setUsePlatformDiagnostics(false).build().apply {
            volume = 0f
        }
    }
    var muted by remember(player) { mutableStateOf(true) }
    var hasAudio by remember(player) { mutableStateOf(false) }
    var rendered by remember(player) { mutableStateOf(false) }
    var size by remember(player) { mutableStateOf(VideoSize.UNKNOWN) }
    var failed by remember(player) { mutableStateOf(false) }
    var playingMiddle by remember(player) { mutableStateOf(false) }
    val revealAlpha by animateFloatAsState(if (playingMiddle && !failed) 1f else 0f, tween(240), label = "Owned trailer reveal")
    DisposableEffect(player, uri) {
        val listener = object : Player.Listener {
            override fun onRenderedFirstFrame() { rendered = true }
            override fun onVideoSizeChanged(videoSize: VideoSize) { size = videoSize }
            override fun onPlayerError(error: PlaybackException) { failed = true }
            override fun onTracksChanged(tracks: androidx.media3.common.Tracks) {
                hasAudio = tracks.groups.any { it.type == C.TRACK_TYPE_AUDIO && it.isSupported }
            }
        }
        player.addListener(listener)
        player.setMediaSource(ownedTrailerMediaSource(context, uri))
        player.prepare()
        onDispose {
            player.removeListener(listener)
            player.release()
        }
    }
    LaunchedEffect(player) {
        var window: TrailerHeroWindow? = null
        var lastProgressAt = android.os.SystemClock.uptimeMillis()
        var previousPosition = Long.MIN_VALUE
        while (isActive && !failed) {
            // Deliberately do not compose HDR through the decorative SDR texture.
            if (ColorInfo.isTransferHdr(player.videoFormat?.colorInfo) || size.width.toLong() * size.height > 1280L * 720) break
            if (window == null && player.playbackState == Player.STATE_READY) {
                val selected = trailerHeroWindow(player.duration, player.isCurrentMediaItemSeekable) ?: break
                window = selected
                player.seekTo(selected.beginMs)
                player.play()
            }
            val now = android.os.SystemClock.uptimeMillis()
            if (window != null) {
                val position = player.currentPosition
                if (rendered && player.isPlaying && position != previousPosition &&
                    position in (window.beginMs + 70L) until window.endMs
                ) {
                    playingMiddle = true
                    lastProgressAt = now
                }
                previousPosition = position
                if (position >= window.endMs || player.playbackState == Player.STATE_ENDED) {
                    player.seekTo(window.beginMs)
                    player.play()
                }
            }
            if (now - lastProgressAt > 4_000L) break
            if (now - lastProgressAt > 1_200L) playingMiddle = false
            delay(100)
        }
        player.pause()
        player.stop()
        failed = true
    }
    val visibleTag = if (BuildConfig.DEBUG && playingMiddle && !failed) {
        Modifier.semantics(mergeDescendants = true) {
            testTag = "owned-trailer-hero-visible"
            testTagsAsResourceId = true
        }
    } else Modifier
    val measuredRatio = if (size.height > 0) (size.width * size.pixelWidthHeightRatio) / size.height else 0f
    val ratio = measuredRatio.takeIf { it.isFinite() && it > 0f } ?: (16f / 9f)
    Box(modifier.then(visibleTag)) {
        BoxWithConstraints(Modifier.fillMaxSize().graphicsLayer { alpha = revealAlpha }
            .ownedTrailerRunout(allowLiveRunout && rendered && !failed, ratio)) {
            val width = minOf(maxWidth, maxHeight * ratio)
            key(player) {
                AndroidView(
                    modifier = Modifier.align(Alignment.TopCenter).size(width, width / ratio),
                    factory = { TextureView(it).apply { isOpaque = false; player.setVideoTextureView(this) } },
                )
            }
        }
        if (playingMiddle && !failed && hasAudio) {
            TrailerSoundControl(muted, {
                muted = !muted
                // Start with the audio renderer disabled; only this deliberate tap can enable it.
                player.setAudioAttributes(androidx.media3.common.AudioAttributes.DEFAULT, !muted)
                player.volume = if (muted) 0f else 1f
                player.trackSelectionParameters = player.trackSelectionParameters.buildUpon()
                    .setTrackTypeDisabled(C.TRACK_TYPE_AUDIO, muted).build()
            }, Modifier.align(Alignment.CenterEnd).padding(end = 16.dp))
        }
    }
}
