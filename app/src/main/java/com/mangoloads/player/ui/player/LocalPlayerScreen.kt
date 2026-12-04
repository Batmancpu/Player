package com.mangoloads.player.ui.player

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import android.view.SurfaceView
import com.mangoloads.player.R
import com.mangoloads.player.ui.icons.PlayerGlyph
import com.mangoloads.player.ui.icons.PlayerGlyphIcon
import com.mangoloads.player.ui.glass.PlayerUiSettingsStore
import com.mangoloads.player.ui.glass.LocalAppBackdrop
import com.mangoloads.player.ui.glass.LocalLiquidGlassEnabled
import com.mangoloads.player.ui.glass.LocalReduceMotion
import com.mangoloads.player.ui.glass.PlayerGlassSliderThumb
import com.mangoloads.player.ui.glass.isGlassSupported
import com.mangoloads.player.ui.cinema.cinemaGlass
import com.mangoloads.player.ui.glass.liquidGlassOrFallback
import com.mangoloads.player.ui.glass.playerSliderColors
import com.mangoloads.player.ui.glass.rememberSystemReduceMotion
import com.mangoloads.player.ui.glass.backdrop.backdrops.rememberSnapshotBackdrop
import com.mangoloads.player.ui.glass.backdrop.backdrops.snapshotBackdropSource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.Tracks
import androidx.media3.common.C
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.PlayerView
import androidx.media3.ui.SubtitleView
import androidx.media3.ui.R as Media3R
import androidx.media3.ui.AspectRatioFrameLayout
import io.github.anilbeesetti.nextlib.media3ext.ffdecoder.DecoderMode
import io.github.anilbeesetti.nextlib.media3ext.renderer.subtitleDelayMilliseconds
import kotlinx.coroutines.delay
import java.util.concurrent.atomic.AtomicReference

@androidx.annotation.OptIn(UnstableApi::class)
@Composable
internal fun LocalPlayerScreen(
    target: LocalPlaybackTarget,
    lifecycle: Lifecycle,
    onCheckpoint: (Long, Boolean, Long) -> Unit,
    onClose: () -> Unit,
    onPlayAdjacentEpisode: (String) -> Unit = {},
    isFullScreen: Boolean,
    onToggleFullScreen: () -> Unit,
    onIsPlayingChanged: (Boolean) -> Unit = {},
    onControlsVisibilityChanged: (Boolean) -> Unit = {},
) {
    val context = LocalContext.current
    val uiSettings = remember(context) { PlayerUiSettingsStore(context) }
    val glassEnabled = remember(context) { uiSettings.glassEnabled() }
    val playerBackdrop = rememberSnapshotBackdrop()
    val playerViewReference = remember { AtomicReference<PlayerView?>(null) }
    val videoSurfaceDescription = stringResource(R.string.player_video_surface)
    val checkpoint by rememberUpdatedState(onCheckpoint)
    val playingChanged by rememberUpdatedState(onIsPlayingChanged)
    val controlsVisibilityChanged by rememberUpdatedState(onControlsVisibilityChanged)
    var isPlaying by remember(target.uri) { mutableStateOf(false) }
    var playRequested by remember(target.uri) { mutableStateOf(target.playWhenReady) }
    var playbackState by remember(target.uri) { mutableIntStateOf(Player.STATE_IDLE) }
    var error by remember(target.uri) { mutableStateOf(false) }
    var decoderRetryAvailable by remember(target.uri) { mutableStateOf(false) }
    var softwareDecoderForced by remember(target.uri) { mutableStateOf(false) }
    var hasAudioTracks by remember(target.uri) { mutableStateOf(false) }
    var hasSubtitleTracks by remember(target.uri) { mutableStateOf(false) }
    var availableTracks by remember(target.uri) { mutableStateOf(Tracks.EMPTY) }
    var trackPickerType by remember(target.uri) { mutableIntStateOf(C.TRACK_TYPE_UNKNOWN) }
    var playbackSpeed by remember(target.uri) { mutableFloatStateOf(1f) }
    var controlsVisible by remember(target.uri) { mutableStateOf(true) }
    var speedMenuExpanded by remember(target.uri) { mutableStateOf(false) }
    // A transient selector is part of player chrome: even if an older timeout
    // races state delivery, its anchor and the transport remain composed.
    val playerChromeVisible = controlsVisible || speedMenuExpanded
    var hasRenderedFirstFrame by remember(target.uri) { mutableStateOf(false) }
    val glassSource = if (glassEnabled && playerChromeVisible && isGlassSupported()) {
        Modifier.snapshotBackdropSource(playerBackdrop)
    } else Modifier
    val reduceMotion = rememberSystemReduceMotion()
    var chromeInteractionEpoch by remember(target.uri) { mutableIntStateOf(0) }
    var resizeMode by remember(target.uri) { mutableIntStateOf(AspectRatioFrameLayout.RESIZE_MODE_FIT) }
    var isScrubbing by remember(target.uri) { mutableStateOf(false) }
    var captionSettingsVisible by remember(target.uri) { mutableStateOf(false) }
    var captionTextSize by remember(target.uri) { mutableFloatStateOf(uiSettings.captionTextSize()) }
    var captionBottomPadding by remember(target.uri) { mutableFloatStateOf(uiSettings.captionBottomPadding()) }
    var captionDelayMs by remember(target.uri) { mutableIntStateOf(uiSettings.captionDelayMs()) }
    val shouldAutoHideControls by rememberUpdatedState(
        controlsVisible && isPlaying && !isScrubbing && !captionSettingsVisible &&
            !speedMenuExpanded && trackPickerType == C.TRACK_TYPE_UNKNOWN,
    )
    val playbackEngine = remember(target.uri) {
        createLocalPlaybackEngine(context, uiSettings.captionDelayMs()).also { engine ->
            try {
                engine.player.apply {
                    setMediaItem(createLocalMediaItem(target))
                    seekTo(target.positionMs)
                    prepare()
                }
            } catch (failure: Throwable) {
                engine.release()
                throw failure
            }
        }
    }
    val player = playbackEngine.player
    val videoSurfaceInteraction = remember(player) { MutableInteractionSource() }
    var savedPlayIntent by remember(target.uri) { mutableStateOf(target.playWhenReady) }
    fun saveCurrentCheckpoint(playIntent: Boolean = player.playWhenReady) {
        val (position, effectivePlayIntent) = playbackResumeCheckpoint(
            player.playbackState, player.currentPosition, playIntent,
        )
        if (player.playbackState == Player.STATE_ENDED) savedPlayIntent = false
        checkpoint(position, effectivePlayIntent, player.duration.takeIf { it > 0L && it != C.TIME_UNSET } ?: 0L)
    }
    DisposableEffect(player, lifecycle) {
        var firstResume = true
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && firstResume) {
                firstResume = false
                player.playWhenReady = savedPlayIntent
            } else if (event == Lifecycle.Event.ON_PAUSE) {
                savedPlayIntent = player.playWhenReady
                saveCurrentCheckpoint(savedPlayIntent)
                player.pause()
            }
        }
        val listener = object : Player.Listener {
            override fun onPlayerError(failure: PlaybackException) {
                error = true
                decoderRetryAvailable = isDecoderFallbackError(failure.errorCodeName)
            }
            override fun onRenderedFirstFrame() {
                hasRenderedFirstFrame = true
                chromeInteractionEpoch++
            }
            override fun onPlaybackStateChanged(state: Int) {
                playbackState = state
                if (state == Player.STATE_ENDED) {
                    // A completed item should start from the beginning when opened again.
                    savedPlayIntent = false
                    checkpoint(0L, false, player.duration.takeIf { it > 0L && it != C.TIME_UNSET } ?: 0L)
                    controlsVisible = true
                    chromeInteractionEpoch++
                }
            }
            override fun onIsPlayingChanged(value: Boolean) {
                isPlaying = value
                playingChanged(value)
            }
            override fun onPositionDiscontinuity(
                oldPosition: androidx.media3.common.Player.PositionInfo,
                newPosition: androidx.media3.common.Player.PositionInfo,
                reason: Int,
            ) {
                chromeInteractionEpoch++
            }
            override fun onPlaybackParametersChanged(playbackParameters: PlaybackParameters) {
                playbackSpeed = playbackParameters.speed
            }
            override fun onTracksChanged(tracks: Tracks) {
                chromeInteractionEpoch++
                availableTracks = tracks
                hasAudioTracks = hasSupportedTrackType(tracks, C.TRACK_TYPE_AUDIO)
                hasSubtitleTracks = hasSupportedTrackType(tracks, C.TRACK_TYPE_TEXT)
            }
            override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
                playRequested = playWhenReady
                if (lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) savedPlayIntent = playWhenReady
            }
        }
        player.addListener(listener)
        lifecycle.addObserver(observer)
        if (lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            firstResume = false
            player.playWhenReady = savedPlayIntent
        }
        onDispose {
            saveCurrentCheckpoint(savedPlayIntent)
            playerBackdrop.release()
            playerViewReference.set(null)
            lifecycle.removeObserver(observer)
            player.removeListener(listener)
            playbackEngine.release()
        }
    }
    LaunchedEffect(player) {
        while (true) {
            delay(5_000)
            if (lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                saveCurrentCheckpoint()
            }
        }
    }
    LaunchedEffect(player, playerChromeVisible, chromeInteractionEpoch, hasRenderedFirstFrame, glassEnabled) {
        if (!playerChromeVisible || !glassEnabled || !isGlassSupported()) {
            playerBackdrop.release()
            return@LaunchedEffect
        }
        if (!hasRenderedFirstFrame) return@LaunchedEffect
        // This is event-driven. We copy once after a reveal, seek or track change,
        // never once per decoded video frame.
        delay(48)
        val surface = playerViewReference.get()?.videoSurfaceView as? SurfaceView
            ?: return@LaunchedEffect
        copyVideoFrameForGlass(surface)?.let(playerBackdrop::showStill)
    }
    LaunchedEffect(player, controlsVisible, isPlaying, isScrubbing, captionSettingsVisible, trackPickerType, speedMenuExpanded, chromeInteractionEpoch) {
        if (shouldAutoHideControls) {
            delay(PLAYER_CHROME_AUTO_HIDE_MS)
            // The coroutine's captured values may already be stale while
            // Compose is cancelling/restarting an idle timer. Read live state
            // so a newly opened popup or sheet cannot be hidden by the old job.
            if (shouldAutoHideControls) {
                controlsVisible = false
            }
        }
    }
    LaunchedEffect(controlsVisible) {
        controlsVisibilityChanged(controlsVisible)
    }
    CompositionLocalProvider(
        LocalLiquidGlassEnabled provides glassEnabled,
        LocalAppBackdrop provides playerBackdrop,
        LocalReduceMotion provides reduceMotion,
    ) {
        Box(Modifier.fillMaxSize().background(Color.Black)) {
            AndroidView(
                factory = { viewContext ->
                    PlayerView(viewContext).apply {
                        this.player = player
                        setUseController(false)
                        playerViewReference.set(this)
                    }
                },
                update = {
                    playerViewReference.set(it)
                    it.player = player
                    it.keepScreenOn = isPlaying
                    it.setResizeMode(resizeMode)
                    it.findViewById<SubtitleView>(Media3R.id.exo_subtitles)?.apply {
                        setFractionalTextSize(captionTextSize, true)
                        setBottomPaddingFraction(captionBottomPadding)
                    }
                },
                modifier = Modifier.fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .then(glassSource),
            )
            Box(
                Modifier.fillMaxSize()
                    .clickable(
                        interactionSource = videoSurfaceInteraction,
                        indication = null,
                        onClickLabel = videoSurfaceDescription,
                    ) {
                        if (!controlsVisible) {
                            controlsVisible = true
                        }
                        chromeInteractionEpoch++
                    }
                    .semantics { contentDescription = videoSurfaceDescription },
            )
            val audioTitle = stringResource(R.string.player_audio_tracks)
            val subtitleTitle = stringResource(R.string.player_subtitle_tracks)
            val topChromeShape = RoundedCornerShape(24.dp)
            AnimatedVisibility(
                visible = playerChromeVisible,
                modifier = Modifier.align(Alignment.TopStart).fillMaxWidth(),
                enter = fadeIn() + slideInVertically { -it / 5 },
                exit = fadeOut() + slideOutVertically { -it / 5 },
            ) {
                Column(
                    Modifier.fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .cinemaGlass(playerBackdrop, glassEnabled && hasRenderedFirstFrame, topChromeShape)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PlayerBackButton(onClick = onClose)
                        Text(target.label, color = Color.White, maxLines = 1, modifier = Modifier.weight(1f))
                        PlayerResizeButton(resizeMode) {
                            resizeMode = nextPlayerResizeMode(resizeMode)
                            chromeInteractionEpoch++
                        }
                        PlayerFullscreenButton(isFullScreen) {
                            controlsVisible = true
                            chromeInteractionEpoch++
                            onToggleFullScreen()
                        }
                    }
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (hasAudioTracks) TextButton(onClick = {
                                chromeInteractionEpoch++
                                trackPickerType = C.TRACK_TYPE_AUDIO
                            }) { Text(audioTitle, color = Color.White) }
                            if (hasSubtitleTracks) TextButton(onClick = {
                                chromeInteractionEpoch++
                                trackPickerType = C.TRACK_TYPE_TEXT
                            }) { Text(subtitleTitle, color = Color.White) }
                            if (hasSubtitleTracks) {
                                val captionDescription = stringResource(R.string.player_caption_appearance)
                                IconButton(onClick = {
                                    chromeInteractionEpoch++
                                    captionSettingsVisible = true
                                }) {
                                    PlayerGlyphIcon(PlayerGlyph.CAPTIONS, contentDescription = captionDescription, tint = Color.White)
                                }
                            }
                        }
                        Spacer(Modifier.weight(1f))
                        PlayerSpeedButton(
                            speed = playbackSpeed,
                            expanded = speedMenuExpanded,
                            onSpeedSelected = { speed ->
                                player.setPlaybackParameters(PlaybackParameters(speed))
                                chromeInteractionEpoch++
                            },
                            onMenuExpandedChange = { expanded ->
                                speedMenuExpanded = expanded
                                // Restart the grace period on both opening and
                                // dismissal, including after a timer race.
                                controlsVisible = true
                                chromeInteractionEpoch++
                            },
                        )
                    }
                }
            }
            AnimatedVisibility(
                visible = playerChromeVisible,
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
                enter = fadeIn() + slideInVertically { it / 6 },
                exit = fadeOut() + slideOutVertically { it / 6 },
            ) {
                PlayerTransportControls(
                    modifier = Modifier.fillMaxWidth(),
                    player = player,
                    target = target,
                    controlsVisible = playerChromeVisible,
                    playRequested = playRequested && playbackState != Player.STATE_ENDED,
                    onScrubbingChanged = { isScrubbing = it },
                    onPlayPause = {
                        when {
                            player.playbackState == Player.STATE_ENDED -> {
                                player.seekTo(0L)
                                player.play()
                            }
                            player.playWhenReady -> player.pause()
                            else -> player.play()
                        }
                        chromeInteractionEpoch++
                    },
                    onSeekBy = { delta ->
                        val end = player.duration.takeIf { it > 0L && it != C.TIME_UNSET } ?: Long.MAX_VALUE
                        player.seekTo((player.currentPosition + delta).coerceIn(0L, end))
                        chromeInteractionEpoch++
                    },
                    onPlayAdjacentEpisode = { documentId ->
                        onPlayAdjacentEpisode(documentId)
                        chromeInteractionEpoch++
                    },
                )
            }
            if (!error && playRequested && playbackState == Player.STATE_BUFFERING) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center).size(38.dp),
                    color = Color.White,
                )
            }
            if (error) {
                Surface(Modifier.align(Alignment.Center).padding(24.dp), shape = MaterialTheme.shapes.large) {
                    Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(stringResource(R.string.player_unavailable), style = MaterialTheme.typography.titleLarge)
                        Text(stringResource(R.string.player_error_detail))
                        if (decoderRetryAvailable) {
                            Button(onClick = {
                                val mode = if (softwareDecoderForced) DecoderMode.AUTO else DecoderMode.FFMPEG
                                softwareDecoderForced = mode == DecoderMode.FFMPEG
                                try {
                                    playbackEngine.decoderManager.selectAudioDecoder(mode)
                                    playbackEngine.decoderManager.selectVideoDecoder(mode)
                                    player.seekTo(player.currentPosition.coerceAtLeast(0L))
                                    player.prepare()
                                    player.playWhenReady = true
                                    error = false
                                    chromeInteractionEpoch++
                                } catch (_: RuntimeException) {
                                    error = true
                                }
                            }) {
                                Text(stringResource(
                                    if (softwareDecoderForced) R.string.player_retry_device_decoder
                                    else R.string.player_retry_software_decoder,
                                ))
                            }
                        }
                        Button(onClick = onClose) { Text(stringResource(R.string.player_back)) }
                    }
                }
            }
            if (trackPickerType != C.TRACK_TYPE_UNKNOWN) {
                PlayerTrackSelectionSheet(
                    player = player,
                    tracks = availableTracks,
                    trackType = trackPickerType,
                    onDismiss = { trackPickerType = C.TRACK_TYPE_UNKNOWN },
                    onSelectionApplied = { availableTracks = player.currentTracks },
                )
            }
            if (captionSettingsVisible) {
                PlayerCaptionSettingsSheet(
                    textSize = captionTextSize,
                    bottomPadding = captionBottomPadding,
                    onTextSizeChange = { captionTextSize = it },
                    onTextSizeChangeFinished = uiSettings::setCaptionTextSize,
                    onBottomPaddingChange = { captionBottomPadding = it },
                    onBottomPaddingChangeFinished = uiSettings::setCaptionBottomPadding,
                    subtitleDelayMs = captionDelayMs,
                    onSubtitleDelayChange = { captionDelayMs = it },
                    onSubtitleDelayChangeFinished = { delayMs ->
                        val normalizedDelayMs = SubtitleDelayPolicy.normalizeDelayMs(delayMs)
                        captionDelayMs = normalizedDelayMs
                        uiSettings.setCaptionDelayMs(normalizedDelayMs)
                        player.subtitleDelayMilliseconds = normalizedDelayMs.toLong()
                        chromeInteractionEpoch++
                    },
                    onDismiss = {
                        captionSettingsVisible = false
                        chromeInteractionEpoch++
                    },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlayerTransportControls(
    modifier: Modifier,
    player: Player,
    target: LocalPlaybackTarget,
    controlsVisible: Boolean,
    playRequested: Boolean,
    onScrubbingChanged: (Boolean) -> Unit,
    onPlayPause: () -> Unit,
    onSeekBy: (Long) -> Unit,
    onPlayAdjacentEpisode: (String) -> Unit,
) {
    var positionMs by remember(player) { mutableLongStateOf(player.currentPosition.coerceAtLeast(0L)) }
    var durationMs by remember(player) {
        mutableLongStateOf(player.duration.takeIf { it > 0L && it != C.TIME_UNSET } ?: 0L)
    }
    var scrubPositionMs by remember(player) { mutableLongStateOf(positionMs) }
    var isScrubbing by remember(player) { mutableStateOf(false) }
    LaunchedEffect(player, controlsVisible, isScrubbing) {
        while (controlsVisible && !isScrubbing) {
            positionMs = player.currentPosition.coerceAtLeast(0L)
            durationMs = player.duration.takeIf { it > 0L && it != C.TIME_UNSET } ?: 0L
            delay(250)
        }
    }
    val playLabel = stringResource(if (playRequested) R.string.player_pause else R.string.player_play)
    val seekBack = stringResource(R.string.player_seek_back)
    val seekForward = stringResource(R.string.player_seek_forward)
    val previousEpisode = stringResource(R.string.player_previous_episode)
    val nextEpisode = stringResource(R.string.player_next_episode)
    val previousLabel = stringResource(R.string.player_previous)
    val nextLabel = stringResource(R.string.player_next)
    val duration = durationMs.coerceAtLeast(0L)
    val displayedPositionMs = playbackSliderPositionMs(positionMs, scrubPositionMs, isScrubbing, duration)
    val positionLabel = stringResource(R.string.player_position)
    val positionValue = stringResource(
        R.string.player_position_value,
        formatPlaybackTime(displayedPositionMs),
        formatPlaybackTime(duration),
    )
    val playbackStateLabel = stringResource(if (playRequested) R.string.player_playing else R.string.player_paused)
    val transportShape = RoundedCornerShape(28.dp)
    val seekInteractionSource = remember(player) { MutableInteractionSource() }
    Column(modifier
        .windowInsetsPadding(WindowInsets.navigationBars)
        .padding(horizontal = 12.dp, vertical = 8.dp)
        .cinemaGlass(LocalAppBackdrop.current, LocalLiquidGlassEnabled.current, transportShape)
        .padding(horizontal = 16.dp, vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(formatPlaybackTime(displayedPositionMs), color = Color.White, style = MaterialTheme.typography.labelMedium)
            Slider(
                value = displayedPositionMs.toFloat(),
                onValueChange = {
                    if (!isScrubbing) onScrubbingChanged(true)
                    isScrubbing = true
                    scrubPositionMs = it.toLong().coerceIn(0L, duration)
                },
                onValueChangeFinished = {
                    val finalPosition = scrubPositionMs.coerceIn(0L, duration)
                    player.seekTo(finalPosition)
                    positionMs = finalPosition
                    isScrubbing = false
                    onScrubbingChanged(false)
                },
                valueRange = 0f..duration.coerceAtLeast(1L).toFloat(),
                enabled = duration > 0L,
                colors = playerSliderColors(),
                interactionSource = seekInteractionSource,
                thumb = { PlayerGlassSliderThumb(seekInteractionSource, duration > 0L) },
                modifier = Modifier.weight(1f).semantics {
                    contentDescription = positionLabel
                    stateDescription = positionValue
                },
            )
            Text(formatPlaybackTime(duration), color = Color.White, style = MaterialTheme.typography.labelMedium)
        }
        if (target.previousEpisodeDocumentId != null || target.nextEpisodeDocumentId != null) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                target.previousEpisodeDocumentId?.let { documentId ->
                    TextButton(
                        onClick = { onPlayAdjacentEpisode(documentId) },
                        modifier = Modifier.semantics { contentDescription = previousEpisode },
                    ) {
                        PlayerGlyphIcon(PlayerGlyph.SKIP_PREVIOUS, null, tint = Color.White)
                        Spacer(Modifier.width(4.dp))
                        Text(previousLabel, color = Color.White)
                    }
                } ?: Spacer(Modifier.width(48.dp))
                target.nextEpisodeDocumentId?.let { documentId ->
                    TextButton(
                        onClick = { onPlayAdjacentEpisode(documentId) },
                        modifier = Modifier.semantics { contentDescription = nextEpisode },
                    ) {
                        Text(nextLabel, color = Color.White)
                        Spacer(Modifier.width(4.dp))
                        PlayerGlyphIcon(PlayerGlyph.SKIP_NEXT, null, tint = Color.White)
                    }
                } ?: Spacer(Modifier.width(48.dp))
            }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            TextButton(onClick = { onSeekBy(-10_000L) }, modifier = Modifier.semantics { contentDescription = seekBack }) { Text("−10", color = Color.White) }
            Button(onClick = onPlayPause, modifier = Modifier.semantics {
                contentDescription = playLabel
                role = Role.Button
                stateDescription = playbackStateLabel
            }) { Text(if (playRequested) "Ⅱ" else "▶") }
            TextButton(onClick = { onSeekBy(10_000L) }, modifier = Modifier.semantics { contentDescription = seekForward }) { Text("+10", color = Color.White) }
        }
    }
}

internal fun formatPlaybackTime(positionMs: Long): String {
    val seconds = positionMs.coerceAtLeast(0L) / 1_000L
    val hours = seconds / 3_600L
    val minutes = (seconds % 3_600L) / 60L
    val remainder = seconds % 60L
    return if (hours > 0L) "%d:%02d:%02d".format(hours, minutes, remainder)
    else "%d:%02d".format(minutes, remainder)
}


@Composable
internal fun PlayerFullscreenButton(isFullScreen: Boolean, onToggle: () -> Unit) {
    val label = stringResource(if (isFullScreen) R.string.player_exit_fullscreen else R.string.player_enter_fullscreen)
    IconButton(onClick = onToggle, modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp).semantics { contentDescription = label }) {
        PlayerGlyphIcon(if (isFullScreen) PlayerGlyph.FULLSCREEN_EXIT else PlayerGlyph.FULLSCREEN, null, tint = Color.White)
    }
}


internal fun nextPlayerResizeMode(current: Int): Int = when (current) {
    AspectRatioFrameLayout.RESIZE_MODE_FIT -> AspectRatioFrameLayout.RESIZE_MODE_FILL
    AspectRatioFrameLayout.RESIZE_MODE_FILL -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
    else -> AspectRatioFrameLayout.RESIZE_MODE_FIT
}

@Composable
internal fun PlayerResizeButton(resizeMode: Int, onNext: () -> Unit) {
    val label = stringResource(
        when (resizeMode) {
            AspectRatioFrameLayout.RESIZE_MODE_FILL -> R.string.player_resize_fill
            AspectRatioFrameLayout.RESIZE_MODE_ZOOM -> R.string.player_resize_zoom
            else -> R.string.player_resize_fit
        },
    )
    val description = stringResource(R.string.player_resize_description, label)
    IconButton(onClick = onNext, modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp).semantics { contentDescription = description }) {
        PlayerGlyphIcon(PlayerGlyph.ASPECT_RATIO, null, tint = Color.White)
    }
}

@Composable
private fun PlayerBackButton(onClick: () -> Unit) {
    val label = stringResource(R.string.player_back)
    IconButton(onClick = onClick, modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp).semantics { contentDescription = label }) {
        PlayerGlyphIcon(PlayerGlyph.ARROW_BACK, null, tint = Color.White)
    }
}


private const val PLAYER_CHROME_AUTO_HIDE_MS = 2_500L

/** Only codec failures warrant retrying with the alternate local decoder. */
internal fun isDecoderFallbackError(errorCodeName: String): Boolean =
    errorCodeName.contains("DECODER", ignoreCase = true) || errorCodeName.contains("DECODING", ignoreCase = true)

/** Completed playback is stored as a paused start point, even during later lifecycle saves. */
internal fun playbackResumeCheckpoint(
    playbackState: Int,
    positionMs: Long,
    playWhenReady: Boolean,
): Pair<Long, Boolean> =
    if (playbackState == Player.STATE_ENDED) 0L to false
    else positionMs.coerceAtLeast(0L) to playWhenReady


@Composable
internal fun PlayerSpeedButton(
    speed: Float,
    expanded: Boolean = false,
    onMenuExpandedChange: (Boolean) -> Unit = {},
    onSpeedSelected: (Float) -> Unit,
) {
    val currentSpeed = formatPlayerSpeed(speed)
    val description = stringResource(R.string.player_speed_accessibility, currentSpeed)
    Box {
        TextButton(onClick = { onMenuExpandedChange(true) }, modifier = Modifier.semantics { contentDescription = description }) {
            Text(currentSpeed, color = Color.White)
        }
        val menuShape = RoundedCornerShape(18.dp)
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = {
                onMenuExpandedChange(false)
            },
            modifier = Modifier.liquidGlassOrFallback(
                menuShape,
                surfaceTint = Color.Black.copy(alpha = .30f),
                fallbackColor = Color(0xF21A1B20),
            ),
            shape = menuShape,
            containerColor = Color.Transparent,
            tonalElevation = 0.dp,
            shadowElevation = 8.dp,
        ) {
            PLAYER_SPEED_OPTIONS.forEach { option ->
                val optionLabel = formatPlayerSpeed(option)
                val isSelected = option == speed
                val selectedState = stringResource(R.string.nav_item_selected)
                val unselectedState = stringResource(R.string.nav_item_not_selected)
                DropdownMenuItem(
                    text = {
                        Text(
                            optionLabel,
                            color = if (isSelected) Color.White else Color.White.copy(alpha = .82f),
                        )
                    },
                    onClick = {
                        onMenuExpandedChange(false)
                        onSpeedSelected(option)
                    },
                    modifier = Modifier.semantics {
                        selected = isSelected
                        stateDescription = if (isSelected) selectedState else unselectedState
                    },
                )
            }
        }
    }
}

internal fun formatPlayerSpeed(speed: Float): String =
    if (speed % 1f == 0f) "${speed.toInt()}×" else "${speed}×"

private val PLAYER_SPEED_OPTIONS = listOf(0.75f, 1f, 1.25f, 1.5f, 2f)
