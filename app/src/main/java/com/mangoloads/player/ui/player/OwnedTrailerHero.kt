package com.mangoloads.player.ui.player

import android.graphics.Matrix
import android.net.Uri
import android.view.TextureView
import androidx.annotation.OptIn
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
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
import kotlinx.coroutines.flow.first
import com.mangoloads.player.ui.privacy.DiagnosticStage
import com.mangoloads.player.ui.privacy.DiagnosticTimeline

internal data class TrailerHeroWindow(val beginMs: Long, val endMs: Long)

internal fun trailerHeroWindow(durationMs: Long, seekable: Boolean): TrailerHeroWindow? {
    if (!seekable || durationMs !in 2_500L..300_000L) return null
    val edge = durationMs / 10L
    return TrailerHeroWindow(edge, durationMs - edge)
}

/**
 * Wide footage gets a bounded, edge-to-edge moving region and a soft transition
 * into the retained artwork rather than a reflected strip or extreme portrait crop.
 * Portrait footage can cover the complete hero. All dimensions are in the same units.
 */
internal data class HeroVideoFraming(val height: Float, val feather: Boolean)

internal fun heroVideoFraming(width: Float, height: Float, ratio: Float, allowBlend: Boolean): HeroVideoFraming {
    if (!width.isFinite() || !height.isFinite() || !ratio.isFinite() ||
        width <= 0f || height <= 0f || ratio <= 0f) return HeroVideoFraming(height, false)
    val fittedHeight = width / ratio
    if (!allowBlend || height <= fittedHeight * 1.75f) return HeroVideoFraming(height, false)
    return HeroVideoFraming(minOf(height, fittedHeight * 1.75f), true)
}

/** TextureView's default stretch is corrected by a uniform source-space cover. */
private fun TextureView.applyHeroCover(ratio: Float) {
    if (width <= 0 || height <= 0 || !ratio.isFinite() || ratio <= 0f) return
    val viewRatio = width.toFloat() / height
    val scaleX = maxOf(1f, ratio / viewRatio)
    val scaleY = maxOf(1f, viewRatio / ratio)
    setTransform(Matrix().apply { setScale(scaleX, scaleY, width / 2f, height / 2f) })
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
    val view = androidx.compose.ui.platform.LocalView.current
    var focused by remember(view) { mutableStateOf(view.hasWindowFocus()) }
    DisposableEffect(view) {
        val listener = android.view.ViewTreeObserver.OnWindowFocusChangeListener { focused = it }
        view.viewTreeObserver.addOnWindowFocusChangeListener(listener)
        onDispose {
            if (view.viewTreeObserver.isAlive) view.viewTreeObserver.removeOnWindowFocusChangeListener(listener)
        }
    }
    var foreground by remember(lifecycle) { mutableStateOf(lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) }
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, _ ->
            foreground = lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    val context = androidx.compose.ui.platform.LocalContext.current
    val keyguard = remember(context) { context.getSystemService(android.app.KeyguardManager::class.java) }
    val power = remember(context) { context.getSystemService(android.os.PowerManager::class.java) }
    return foreground && focused && keyguard?.isDeviceLocked != true && power?.isInteractive != false
}

/** Purely decorative. The poster stays underneath until the centered clip actually plays. */
@Composable
@OptIn(UnstableApi::class)
internal fun OwnedTrailerHero(
    uri: Uri, owner: PreviewOwnerKey, modifier: Modifier = Modifier, allowLiveRunout: Boolean = false,
) {
    val coordinator = PreviewCoordinator.shared
    val reservation by coordinator.onlineReservation.collectAsState()
    if (reservation != null || previewPosterReason(PreviewInput(
            visible = true, foreground = rememberTrailerHeroForeground(), focused = true,
            modal = false, settled = true, powerAllowed = true, sourceEligible = true,
        )) != null) return
    var lease by remember(owner, uri) { mutableStateOf<PreviewLease?>(null) }
    var finished by remember(owner, uri) { mutableStateOf(false) }
    LaunchedEffect(owner, uri) {
        while (isActive && lease == null && !finished) {
            coordinator.onlineReservation.first { it == null }
            coordinator.owner.first { it == null }
            lease = coordinator.acquire(owner)
        }
    }
    val active = lease ?: return
    DisposableEffect(active) {
        onDispose { coordinator.release(active) }
    }
    if (!finished) key(active) {
        OwnedTrailerContent(uri, active, modifier, allowLiveRunout) { finished = true }
    }
}

@Composable
@OptIn(UnstableApi::class)
private fun OwnedTrailerContent(uri: Uri, lease: PreviewLease, modifier: Modifier, allowLiveRunout: Boolean, onFinished: () -> Unit) {
    val context = LocalContext.current.applicationContext
    val player = remember(uri, lease, context) {
        val selector = DefaultTrackSelector(context)
        selector.setParameters(selector.buildUponParameters()
            .setExceedVideoConstraintsIfNecessary(false)
            .setTrackTypeDisabled(C.TRACK_TYPE_AUDIO, true)
            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
            .setMaxVideoSize(1280, 720)
            .setMaxVideoFrameRate(30)
            .build())
        ExoPlayer.Builder(context).setTrackSelector(selector).setUsePlatformDiagnostics(false).build().apply {
            volume = 0f
        }
    }
    val session by PreviewCoordinator.shared.session.collectAsState()
    val presentation = session.presentation.takeIf { session.lease == lease }
    val muted = presentation != PreviewPresentation.VisibleAudible
    val playingMiddle = presentation == PreviewPresentation.VisibleMuted || presentation == PreviewPresentation.VisibleAudible
    var hasAudio by remember(player) { mutableStateOf(false) }
    var rendered by remember(player) { mutableStateOf(false) }
    var size by remember(player) { mutableStateOf(VideoSize.UNKNOWN) }
    var failed by remember(player) { mutableStateOf(false) }
    val revealAlpha by animateFloatAsState(
        if (playingMiddle && !failed) 1f else 0f,
        tween(if (playingMiddle && !failed) 240 else 180),
        label = "Owned trailer reveal",
    )
    DisposableEffect(player, uri) {
        val listener = object : Player.Listener {
            override fun onRenderedFirstFrame() { rendered = true }
            override fun onVideoSizeChanged(videoSize: VideoSize) { size = videoSize }
            override fun onPlayerError(error: PlaybackException) { failed = true }
            override fun onTracksChanged(tracks: androidx.media3.common.Tracks) {
                hasAudio = tracks.groups.any { it.type == C.TRACK_TYPE_AUDIO && it.isSupported }
            }
        }
        PreviewCoordinator.shared.present(lease, PreviewPresentation.Preparing)
        DiagnosticTimeline.record(DiagnosticStage.PREVIEW_ELIGIBLE)
        player.addListener(listener)
        player.setMediaSource(ownedTrailerMediaSource(context, uri))
        player.prepare()
        onDispose {
            player.volume = 0f
            player.removeListener(listener)
            player.release()
            PreviewCoordinator.shared.release(lease)
            DiagnosticTimeline.record(DiagnosticStage.PREVIEW_RELEASED)
        }
    }
    LaunchedEffect(player) {
        var window: TrailerHeroWindow? = null
        var lastProgressAt = android.os.SystemClock.uptimeMillis()
        var previousPosition = Long.MIN_VALUE
        var advancingSamples = 0
        var recoveries = 0
        var revealed = false
        var completed = false
        var playing = false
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
                val moving = rendered && size.width > 0 && size.height > 0 &&
                    player.isPlaying && previousPosition != Long.MIN_VALUE &&
                    position > previousPosition && position - previousPosition < 800L &&
                    position in (window.beginMs + 70L) until window.endMs
                advancingSamples = if (moving) advancingSamples + 1 else 0
                if (moving) lastProgressAt = now
                if (advancingSamples >= 2) {
                    if (!playing && revealed) recoveries++
                    if (recoveries > 1) break
                    if (!playing) PreviewCoordinator.shared.present(lease, PreviewPresentation.VisibleMuted)
                    playing = true
                    if (!revealed) DiagnosticTimeline.record(DiagnosticStage.PREVIEW_FIRST_FRAME)
                    revealed = true
                }
                previousPosition = position
                if (position >= window.endMs - 240L || player.playbackState == Player.STATE_ENDED) {
                    completed = true
                    break
                }
            }
            if (now - lastProgressAt > 4_000L) break
            if (playing && now - lastProgressAt > 750L) {
                playing = false
                PreviewCoordinator.shared.present(lease, PreviewPresentation.Buffering)
                DiagnosticTimeline.record(DiagnosticStage.PREVIEW_BUFFERING)
                player.volume = 0f
                player.trackSelectionParameters = player.trackSelectionParameters.buildUpon()
                    .setTrackTypeDisabled(C.TRACK_TYPE_AUDIO, true).build()
            }
            delay(100)
        }
        player.volume = 0f
        PreviewCoordinator.shared.present(lease, if (completed) PreviewPresentation.Poster(PreviewPosterReason.FINISHED) else PreviewPresentation.Failed)
        player.pause()
        // Keep the last frame while the short poster reveal reverses, then stop.
        delay(180L)
        player.stop()
        failed = true
        // Remove the content after the fade so disposal releases the decoder and lease.
        onFinished()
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
        BoxWithConstraints(Modifier.fillMaxSize().clipToBounds().graphicsLayer { alpha = revealAlpha }) {
            // A single uniformly covered surface fills the hero throughout reveal.
            val framing = HeroVideoFraming(maxHeight.value, false)
            val blend = if (framing.feather) Modifier.graphicsLayer {
                compositingStrategy = CompositingStrategy.Offscreen
            }.drawWithContent {
                drawContent()
                drawRect(Brush.verticalGradient(0f to Color.Black, .82f to Color.Black, 1f to Color.Transparent),
                    blendMode = BlendMode.DstIn)
            } else Modifier
            key(player) {
                AndroidView(
                    modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth().height(framing.height.dp).then(blend),
                    factory = { TextureView(it).apply {
                        isOpaque = false
                        player.setVideoTextureView(this)
                        addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
                            (tag as? Float)?.let { applyHeroCover(it) }
                        }
                    } },
                    update = { it.tag = ratio; it.applyHeroCover(ratio) },
                )
            }
        }
        if (playingMiddle && !failed && hasAudio) {
            TrailerSoundControl(muted, {
                val nextMuted = !muted
                PreviewCoordinator.shared.present(lease, if (nextMuted) PreviewPresentation.VisibleMuted else PreviewPresentation.VisibleAudible)
                // Start with the audio renderer disabled; only this deliberate tap can enable it.
                player.setAudioAttributes(androidx.media3.common.AudioAttributes.DEFAULT, !nextMuted)
                player.volume = if (nextMuted) 0f else 1f
                player.trackSelectionParameters = player.trackSelectionParameters.buildUpon()
                    .setTrackTypeDisabled(C.TRACK_TYPE_AUDIO, nextMuted).build()
            }, Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(top = 2.dp, end = 68.dp), sampleBackdrop = false)
        }
    }
}
