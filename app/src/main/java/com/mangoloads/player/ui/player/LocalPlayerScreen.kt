package com.mangoloads.player.ui.player

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import com.mangoloads.player.ui.glass.LiquidMenu
import com.mangoloads.player.ui.glass.glassJelly
import com.mangoloads.player.ui.glass.backdrop.Backdrop
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.viewinterop.AndroidView
import android.view.LayoutInflater
import android.content.pm.PackageManager
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.media3.common.ColorInfo
import androidx.media3.common.MimeTypes
import androidx.media3.common.VideoSize
import com.mangoloads.player.R
import com.mangoloads.player.ui.icons.PlayerGlyph
import com.mangoloads.player.ui.icons.PlayerGlyphIcon
import com.mangoloads.player.ui.glass.PlayerUiSettingsStore
import com.mangoloads.player.ui.glass.LocalAppBackdrop
import com.mangoloads.player.ui.glass.LocalLiquidGlassEnabled
import com.mangoloads.player.ui.glass.LocalPlayerAppearance
import com.mangoloads.player.ui.glass.LocalReduceDynamicBlur
import com.mangoloads.player.ui.glass.LocalReduceMotion
import com.mangoloads.player.ui.glass.isGlassSupported
import com.mangoloads.player.ui.cinema.cinemaGlass
import com.mangoloads.player.ui.glass.liquidGlassOrFallback
import com.mangoloads.player.ui.glass.playerSliderColors
import com.mangoloads.player.ui.glass.rememberSystemReduceMotion
import com.mangoloads.player.ui.glass.backdrop.backdrops.emptyBackdrop
import com.mangoloads.player.ui.glass.GlassAdjustment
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
    onRotate: (() -> Unit)? = null,
    onIsPlayingChanged: (Boolean) -> Unit = {},
    onControlsVisibilityChanged: (Boolean) -> Unit = {},
) {
    val context = LocalContext.current
    val uiSettings = remember(context) { PlayerUiSettingsStore(context) }
    val glassEnabled = remember(context) { uiSettings.glassEnabled() }
    val playerBackdrop = remember { emptyBackdrop() }
    val appearance = remember(context) { uiSettings.appearance() }
    val systemReduceMotion = rememberSystemReduceMotion()
    val reduceMotion = systemReduceMotion || appearance.reduceMotion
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
    var videoSize by remember(target.uri) { mutableStateOf(VideoSize.UNKNOWN) }
    var liveGlassFailed by remember(target.uri) { mutableStateOf(false) }
    var retryDirectVideo by remember(target.uri) { mutableStateOf(false) }
    var allowLiveVideo by remember(target.uri) { mutableStateOf(false) }
    val allowGpu = remember(context) {
        context.packageManager.hasSystemFeature(PackageManager.FEATURE_OPENGLES_EXTENSION_PACK) ||
            context.getSystemService(android.app.ActivityManager::class.java)?.deviceConfigurationInfo?.reqGlEsVersion
                ?.let { it >= 0x30000 } == true
    }
    val useLiveGlass = glassEnabled && !appearance.reduceBlur && allowGpu && allowLiveVideo &&
        !liveGlassFailed && !softwareDecoderForced
    val livePatches = remember(target.uri) { VideoGlassPatches() }
    val controlPatches = livePatches.takeIf { useLiveGlass }
    val liveGlassActive by rememberUpdatedState(useLiveGlass)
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
                if (liveGlassActive && !liveGlassFailed) {
                    liveGlassFailed = true
                    retryDirectVideo = true
                    return
                }
                error = true
                decoderRetryAvailable = isDecoderFallbackError(failure.errorCodeName)
            }
            override fun onRenderedFirstFrame() {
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
            override fun onVideoSizeChanged(size: VideoSize) {
                videoSize = size
            }
            override fun onTracksChanged(tracks: Tracks) {
                chromeInteractionEpoch++
                availableTracks = tracks
                val videoTrack = tracks.groups.firstOrNull { it.type == C.TRACK_TYPE_VIDEO && it.isSelected }
                val format = videoTrack?.let { group ->
                    (0 until group.length).firstOrNull(group::isTrackSelected)?.let(group::getTrackFormat)
                }
                if (format != null) {
                    allowLiveVideo = format.sampleMimeType != MimeTypes.VIDEO_DOLBY_VISION &&
                        !ColorInfo.isTransferHdr(format.colorInfo)
                }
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
            lifecycle.removeObserver(observer)
            player.removeListener(listener)
            livePatches.view?.close()
            playbackEngine.release()
        }
    }
    LaunchedEffect(player, retryDirectVideo, useLiveGlass) {
        if (retryDirectVideo && !useLiveGlass) {
            withFrameNanos { }
            retryDirectVideo = false
            player.prepare()
        }
    }
    LaunchedEffect(player, useLiveGlass, playRequested, playbackState) {
        if (useLiveGlass && playRequested && playbackState == Player.STATE_READY) {
            delay(3_000)
            if (livePatches.view?.videoFrameAvailable != true) liveGlassFailed = true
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
        LocalReduceDynamicBlur provides appearance.reduceBlur,
        LocalPlayerAppearance provides appearance,
    ) {
        Box(Modifier.fillMaxSize().background(Color.Black)) {
            if (useLiveGlass) {
                AndroidView(
                    factory = { LiveVideoGlassView(it, player) { liveGlassFailed = true } },
                    update = { surface ->
                        if (livePatches.view !== surface) livePatches.view = surface
                        surface.updateVideo(
                            videoSize, resizeMode, playerChromeVisible && !error,
                            blur = 10f * appearance.blurScale * appearance[GlassAdjustment.BLUR],
                            lens = 14f * appearance.lensScale * appearance[GlassAdjustment.REFRACTION],
                        )
                    },
                    onRelease = { surface ->
                        if (livePatches.view === surface) livePatches.view = null
                        surface.close()
                    },
                    modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing),
                )
            }
            key(useLiveGlass) {
                AndroidView(
                    factory = { viewContext ->
                        val view = if (useLiveGlass) {
                            LayoutInflater.from(viewContext).inflate(R.layout.player_overlay_view, null) as PlayerView
                        } else PlayerView(viewContext)
                        view.player = player
                        view.setUseController(false)
                        view
                    },
                    onRelease = { it.player = null },
                    update = {
                        it.player = player
                        it.keepScreenOn = isPlaying
                        it.setResizeMode(resizeMode)
                        it.findViewById<SubtitleView>(Media3R.id.exo_subtitles)?.apply {
                            setFractionalTextSize(captionTextSize, true)
                            setBottomPaddingFraction(captionBottomPadding)
                        }
                    },
                    modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing),
                )
            }
            Box(
                Modifier.fillMaxSize()
                    .clickable(
                        interactionSource = videoSurfaceInteraction,
                        indication = null,
                        onClickLabel = videoSurfaceDescription,
                    ) {
                        controlsVisible = !controlsVisible
                        chromeInteractionEpoch++
                    }
                    .semantics { contentDescription = videoSurfaceDescription },
            )
            val audioTitle = stringResource(R.string.player_audio_tracks)
            val subtitleTitle = stringResource(R.string.player_subtitle_tracks)
            val menuLabels = stringResource(R.string.player_caption_appearance)
            AnimatedVisibility(
                visible = playerChromeVisible,
                modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth(),
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                Row(
                    Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.safeDrawing).padding(horizontal = 14.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PlayerBackButton(
                        onClick = onClose,
                        patches = controlPatches,
                    )
                    Text(target.displayTitle, color = Color.White, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f).padding(horizontal = 10.dp),
                        style = MaterialTheme.typography.titleSmall.copy(
                            shadow = androidx.compose.ui.graphics.Shadow(Color.Black, blurRadius = 8f),
                        ))
                    Box {
                        IconButton(
                            onClick = { speedMenuExpanded = true; chromeInteractionEpoch++ },
                            modifier = Modifier.glassJelly().size(48.dp).videoControlGlass(controlPatches)
                                .semantics { contentDescription = "Playback options" },
                        ) { Text("•••", color = Color.White) }
                        LiquidMenu(expanded = speedMenuExpanded, source = playerBackdrop,
                            panelModifier = { Modifier.videoControlGlass(controlPatches, RoundedCornerShape(24.dp), tint = Color(0x8C18181C)) },
                            onDismissRequest = {
                            speedMenuExpanded = false
                            chromeInteractionEpoch++
                        }) {
                            fun dismiss() { speedMenuExpanded = false; chromeInteractionEpoch++ }
                            if (hasAudioTracks) DropdownMenuItem(text = { Text(audioTitle) }, onClick = {
                                dismiss(); trackPickerType = C.TRACK_TYPE_AUDIO
                            })
                            if (hasSubtitleTracks) {
                                DropdownMenuItem(text = { Text(subtitleTitle) }, onClick = {
                                    dismiss(); trackPickerType = C.TRACK_TYPE_TEXT
                                })
                                DropdownMenuItem(text = { Text(menuLabels) }, onClick = {
                                    dismiss(); captionSettingsVisible = true
                                })
                            }
                            val resizeLabel = when (resizeMode) {
                                AspectRatioFrameLayout.RESIZE_MODE_ZOOM -> "Fit"
                                AspectRatioFrameLayout.RESIZE_MODE_FILL -> "Zoom"
                                else -> "Fill"
                            }
                            DropdownMenuItem(text = { Text("Video size · $resizeLabel") }, onClick = {
                                dismiss(); resizeMode = nextPlayerResizeMode(resizeMode)
                            })
                            DropdownMenuItem(text = {
                                Text(stringResource(if (isFullScreen) R.string.player_exit_fullscreen else R.string.player_enter_fullscreen))
                            }, onClick = { dismiss(); onToggleFullScreen() })
                            if (onRotate != null) DropdownMenuItem(text = { Text("Rotate") }, onClick = { dismiss(); onRotate() })
                            target.previousEpisodeDocumentId?.let { doc ->
                                DropdownMenuItem(text = { Text(stringResource(R.string.player_previous_episode)) },
                                    onClick = { dismiss(); onPlayAdjacentEpisode(doc) })
                            }
                            target.nextEpisodeDocumentId?.let { doc ->
                                DropdownMenuItem(text = { Text(stringResource(R.string.player_next_episode)) },
                                    onClick = { dismiss(); onPlayAdjacentEpisode(doc) })
                            }
                            for (speed in PLAYER_SPEED_OPTIONS) {
                                DropdownMenuItem(
                                    text = { Text((if (playbackSpeed == speed) "✓  " else "") + formatPlayerSpeed(speed)) },
                                    onClick = { dismiss(); player.setPlaybackParameters(PlaybackParameters(speed)) },
                                )
                            }
                        }
                    }
                }
            }
            AnimatedVisibility(visible = playerChromeVisible && !error && !speedMenuExpanded, modifier = Modifier.align(Alignment.Center),
                enter = fadeIn() + scaleIn(initialScale = if (reduceMotion) 1f else .94f),
                exit = fadeOut() + scaleOut(targetScale = if (reduceMotion) 1f else .97f)) {
                val active = playRequested && playbackState != Player.STATE_ENDED
                val playLabel = stringResource(if (active) R.string.player_pause else R.string.player_play)
                val backLabel = stringResource(R.string.player_seek_back)
                val forwardLabel = stringResource(R.string.player_seek_forward)
                fun jump(delta: Long) {
                    val end = player.duration.takeIf { it > 0L && it != C.TIME_UNSET } ?: Long.MAX_VALUE
                    player.seekTo((player.currentPosition + delta).coerceIn(0L, end))
                    chromeInteractionEpoch++
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { jump(-10_000) }, modifier = Modifier.glassJelly().videoControlGlass(controlPatches)
                        .semantics { contentDescription = backLabel }) { Text("−10", color = Color.White) }
                    Button(onClick = {
                        if (player.playbackState == Player.STATE_ENDED) { player.seekTo(0L); player.play() }
                        else if (player.playWhenReady) player.pause() else player.play()
                        chromeInteractionEpoch++
                    }, colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = Color.White),
                        modifier = Modifier.sizeIn(minWidth = 62.dp, minHeight = 52.dp).glassJelly()
                            .videoControlGlass(controlPatches, tint = Color(0x44282830))
                            .semantics {
                            contentDescription = playLabel
                            stateDescription = playLabel
                        }) {
                        Text(if (active) "Ⅱ" else "▶")
                    }
                    TextButton(onClick = { jump(10_000) }, modifier = Modifier.glassJelly().videoControlGlass(controlPatches)
                        .semantics { contentDescription = forwardLabel }) { Text("+10", color = Color.White) }
                }
            }
            AnimatedVisibility(
                visible = playerChromeVisible && !speedMenuExpanded,
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
                enter = fadeIn() + slideInVertically { it / 6 },
                exit = fadeOut() + slideOutVertically { it / 6 },
            ) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    PlayerTransportControls(
                        modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth(),
                        player = player,
                        controlsVisible = playerChromeVisible,
                        patches = controlPatches,
                        onScrubbingChanged = { isScrubbing = it; chromeInteractionEpoch++ },
                    )
                }
            }
            if (!error && playRequested && playbackState == Player.STATE_BUFFERING) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center).offset(y = 54.dp).size(22.dp),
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
    controlsVisible: Boolean,
    patches: VideoGlassPatches?,
    onScrubbingChanged: (Boolean) -> Unit,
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
    val duration = durationMs.coerceAtLeast(0L)
    val displayedPositionMs = playbackSliderPositionMs(positionMs, scrubPositionMs, isScrubbing, duration)
    val positionLabel = stringResource(R.string.player_position)
    val positionValue = stringResource(
        R.string.player_position_value,
        formatPlaybackTime(displayedPositionMs),
        formatPlaybackTime(duration),
    )
    val seekInteractionSource = remember(player) { MutableInteractionSource() }
    Row(
        modifier.windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 18.dp, vertical = 3.dp)
            .videoControlGlass(patches, tint = Color(0x4015151B))
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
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
            track = { sliderState ->
                PlaybackTimelineTrack(
                    fraction = sliderState.value / duration.coerceAtLeast(1L).toFloat(),
                    enabled = duration > 0L,
                )
            },
            thumb = { PlaybackTimelineThumb(seekInteractionSource, duration > 0L, patches) },
            modifier = Modifier.weight(1f).heightIn(min = 48.dp).semantics {
                contentDescription = positionLabel
                stateDescription = positionValue
            },
        )
        Text(formatPlaybackTime(duration), color = Color.White, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun PlaybackTimelineTrack(fraction: Float, enabled: Boolean) {
    Canvas(Modifier.fillMaxWidth().height(5.dp)) {
        val radius = (size.height / 2f).coerceAtMost(size.width / 2f)
        if (radius <= 0f) return@Canvas
        val left = radius
        val right = size.width - radius
        val start = if (layoutDirection == LayoutDirection.Ltr) left else right
        val end = if (layoutDirection == LayoutDirection.Ltr) right else left
        val y = size.height / 2f
        val played = fraction.coerceIn(0f, 1f)
        drawLine(Color.White.copy(alpha = if (enabled) .34f else .18f),
            Offset(left, y), Offset(right, y), radius * 2f, StrokeCap.Round)
        if (enabled && played > 0f) {
            drawLine(Color.White.copy(alpha = .9f), Offset(start, y),
                Offset(start + (end - start) * played, y), radius * 2f, StrokeCap.Round)
        }
    }
}

@Composable
private fun PlaybackTimelineThumb(
    interactionSource: MutableInteractionSource,
    enabled: Boolean,
    patches: VideoGlassPatches?,
) {
    val pressed by interactionSource.collectIsPressedAsState()
    val dragged by interactionSource.collectIsDraggedAsState()
    val focused by interactionSource.collectIsFocusedAsState()
    val active = enabled && (pressed || dragged || focused)
    Box(Modifier.size(14.dp), contentAlignment = Alignment.Center) {
        if (active) Box(
            Modifier.size(14.dp)
                .videoControlGlass(patches, CircleShape, Color.White.copy(alpha = .24f))
                .border(1.dp, Color.White.copy(alpha = .92f), CircleShape),
        )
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
private fun PlayerBackButton(onClick: () -> Unit, patches: VideoGlassPatches?) {
    val label = stringResource(R.string.player_back)
    IconButton(
        onClick = onClick,
        modifier = Modifier.glassJelly().size(48.dp).videoControlGlass(patches).semantics { contentDescription = label },
    ) {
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

@Composable
private fun Modifier.videoControlGlass(
    patches: VideoGlassPatches?,
    shape: CornerBasedShape = RoundedCornerShape(50),
    tint: Color = Color(0x4028282E),
): Modifier = videoGlassPatch(patches)
    .background(if (patches == null) Color(0xD0252529) else tint, shape)
    .border(.65.dp, Color.White.copy(alpha = .19f), shape)
