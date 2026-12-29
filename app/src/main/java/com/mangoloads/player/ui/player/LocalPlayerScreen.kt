package com.mangoloads.player.ui.player

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import com.mangoloads.player.ui.glass.forSystemPowerSaver
import com.mangoloads.player.ui.glass.rememberSystemPowerSaver
import com.mangoloads.player.ui.glass.forSystemThermalBudget
import com.mangoloads.player.ui.glass.rememberSystemThermalBudget
import com.mangoloads.player.ui.glass.GlassQualityBudget
import com.mangoloads.player.ui.glass.latestGlassDeadlineAdjustment
import com.mangoloads.player.ui.glass.rememberSustainedGlassBudget
import com.mangoloads.player.ui.glass.windowForGlassBudget
import com.mangoloads.player.ui.glass.withSustainedGlassBudget
import io.github.neoruaa.glasmio.glass.GlasmioBackdropProvider
import io.github.neoruaa.glasmio.glass.glasmioMenuAnchor
import io.github.neoruaa.glasmio.glass.rememberGlasmioMenuAnchorState
import io.github.neoruaa.glasmio.glass.render.Backdrop
import io.github.neoruaa.glasmio.glass.render.backdrops.emptyBackdrop
import io.github.neoruaa.glasmio.ui.GlasmioMenu
import io.github.neoruaa.glasmio.ui.GlasmioMenuItem
import io.github.neoruaa.glasmio.ui.GlasmioSlider
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.Canvas
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.content.Intent
import android.util.TypedValue
import android.net.Uri
import kotlin.math.roundToInt
import kotlinx.coroutines.launch
import kotlinx.coroutines.async
import kotlinx.coroutines.withTimeoutOrNull
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.onClick
import android.app.Activity
import android.media.AudioManager
import android.os.Build
import com.mangoloads.player.BuildConfig
import com.mangoloads.player.data.PlaybackSpeedDefaults
import com.mangoloads.player.data.backup.PortableBackupRuntime
import com.mangoloads.player.data.backup.PortableCaptionStyle
import com.mangoloads.player.ui.library.LocalResumeFrameExtractor
import com.mangoloads.player.ui.privacy.PlaybackDiagnostic
import com.mangoloads.player.ui.privacy.capturePlaybackMediaRuntimeFacts
import com.mangoloads.player.ui.privacy.PlaybackRouteDiagnostic
import com.mangoloads.player.ui.privacy.ScanDiagnostics
import com.mangoloads.player.ui.privacy.copyDiagnosticReport
import com.mangoloads.player.ui.privacy.captureDeviceRuntimeDiagnostic
import com.mangoloads.player.ui.privacy.captureGeneratedCacheDiagnostic
import android.content.ContextWrapper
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.zIndex
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.semantics.testTagsAsResourceId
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
import com.mangoloads.player.ui.glass.LocalLiquidGlassEnabled
import com.mangoloads.player.ui.glass.LocalPlayerAppearance
import com.mangoloads.player.ui.glass.LocalReduceDynamicBlur
import com.mangoloads.player.ui.glass.LocalReduceMotion
import com.mangoloads.player.ui.glass.isGlassSupported
import com.mangoloads.player.ui.cinema.cinemaGlass
import com.mangoloads.player.ui.glass.rememberSystemReduceMotion
import com.mangoloads.player.ui.glass.GlassAdjustment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.mangoloads.player.ui.library.RecurringEpisodeIntro
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.C
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.PlayerView
import androidx.media3.ui.CaptionStyleCompat
import androidx.media3.ui.SubtitleView
import androidx.media3.ui.R as Media3R
import androidx.media3.ui.AspectRatioFrameLayout
import io.github.anilbeesetti.nextlib.media3ext.ffdecoder.DecoderMode
import io.github.anilbeesetti.nextlib.media3ext.ffdecoder.FfmpegLibrary
import androidx.media3.exoplayer.ExoPlaybackException
import io.github.anilbeesetti.nextlib.media3ext.renderer.subtitleDelayMilliseconds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

private const val BOTTOM_CHROME_EXIT_MS = 140
private val CENTER_TRANSPORT_DIAMETER = 56.dp

private data class GeneratedCaptionRollback(
    val positionMs: Long,
    val playIntent: Boolean,
    val parameters: androidx.media3.common.TrackSelectionParameters,
)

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
    openingArtwork: android.net.Uri? = null,
    openingOrigin: PlaybackLaunchOrigin? = null,
    scanDiagnostics: ScanDiagnostics? = null,
    onWatchRendererSignal: (WatchRendererSignal) -> Unit = {},
    loadGeneratedCaptions: suspend () -> List<LocalPlaybackSubtitle> = { emptyList() },
    loadCachedOpening: suspend (Long, Boolean) -> RecurringEpisodeIntro? = { _, _ -> null },
    loadVerifiedNextEpisode: suspend () -> String? = { null },
    nextEpisodeFixtureDiagnostic: ((String) -> Unit)? = null,
) {
    val context = LocalContext.current
    val uiSettings = remember(context) { PlayerUiSettingsStore(context) }
    val initialGlass = remember(uiSettings) { uiSettings.glassEnabled() }
    val confirmedGlass by PortableBackupRuntime.confirmedGlass.collectAsState()
    val glassEnabled = confirmedGlass ?: initialGlass
    val savedAppearance = remember(context) { uiSettings.appearance() }
    var seekSteps by remember(uiSettings) { mutableStateOf(uiSettings.doubleTapSeekSteps()) }
    val currentSeekSteps by rememberUpdatedState(seekSteps)
    var seekChoiceSaving by remember(uiSettings) { mutableStateOf(false) }
    var seekChoiceFailed by remember(uiSettings) { mutableStateOf(false) }
    val seekGestureLabel = stringResource(R.string.player_double_tap_seek)
    val seekBackValue = stringResource(R.string.player_seek_seconds_option, seekSteps.backSeconds)
    val seekForwardValue = stringResource(R.string.player_seek_seconds_option, seekSteps.forwardSeconds)
    var chromeModel by remember(target.uri, target.sessionId) { mutableStateOf(PlaybackChromeReduction()) }
    fun dispatchChrome(event: ChromeEvent) {
        chromeModel = PlaybackChromeReducer.reduce(chromeModel, event).state
    }
    fun setChromeVisible(show: Boolean) = dispatchChrome(ChromeEvent.Visibility(show))
    val controlsVisible by remember(target.uri, target.sessionId) { derivedStateOf { chromeModel.visible } }
    var menu by remember(target.uri) { mutableStateOf<PlayerMenuPage?>(null) }
    val playerMenuExpanded = menu != null
    val saver = rememberSystemPowerSaver()
    val thermal = rememberSystemThermalBudget()
    val windowBudget = rememberSustainedGlassBudget(
        window = remember(context) { context.windowForGlassBudget() },
        lifecycle = lifecycle,
        requested = glassEnabled && isGlassSupported() && !savedAppearance.reduceBlur &&
            !saver && !thermal.deferOptionalWork && savedAppearance.qualityBudget != GlassQualityBudget.LIGHT &&
            (controlsVisible || playerMenuExpanded),
    )
    val appearance = remember(savedAppearance, saver, thermal, windowBudget) {
        savedAppearance.forSystemPowerSaver(saver).forSystemThermalBudget(thermal)
            .withSustainedGlassBudget(windowBudget)
    }
    val systemReduceMotion = rememberSystemReduceMotion()
    val reduceMotion = systemReduceMotion || appearance.reduceMotion
    LaunchedEffect(chromeModel.transition, chromeModel.visibility, reduceMotion) {
        val transition = chromeModel.transition
        when (chromeModel.visibility) {
            ChromeVisibility.REVEALING, ChromeVisibility.HIDING -> {
                if (!reduceMotion) delay(if (chromeModel.visible) 190L else 170L)
                dispatchChrome(ChromeEvent.Settled(transition))
            }
            else -> Unit
        }
    }
    val menuAnchor = remember(target.uri, target.sessionId) { PlayerMenuAnchor() }
    val menuMotion = remember(target.uri, target.sessionId) { Animatable(0f) }
    var retainedMenu by remember(target.uri, target.sessionId) { mutableStateOf<PlayerMenuPage?>(null) }
    SideEffect { if (menu != null) retainedMenu = menu }
    LaunchedEffect(menu != null, reduceMotion) {
        val destination = if (menu != null) 1f else 0f
        if (reduceMotion) menuMotion.snapTo(destination)
        else menuMotion.animateTo(destination, tween(if (destination > 0f) 300 else 230, easing = FastOutSlowInEasing))
    }
    val videoSurfaceDescription = stringResource(R.string.player_video_surface)
    val checkpoint by rememberUpdatedState(onCheckpoint)
    val playingChanged by rememberUpdatedState(onIsPlayingChanged)
    val archiveSignal by rememberUpdatedState(onWatchRendererSignal)
    val controlsVisibilityChanged by rememberUpdatedState(onControlsVisibilityChanged)
    var isPlaying by remember(target.uri) { mutableStateOf(false) }
    var playRequested by remember(target.uri) { mutableStateOf(target.playWhenReady) }
    var playbackState by remember(target.uri) { mutableIntStateOf(Player.STATE_IDLE) }
    var firstFrame by remember(target.uri) { mutableStateOf(false) }
    val entryProgress = remember(target.uri, openingOrigin) { Animatable(if (openingOrigin == null || reduceMotion) 1f else 0f) }
    val entryComplete by remember(entryProgress) { derivedStateOf { entryProgress.value >= 1f } }
    LaunchedEffect(openingOrigin, reduceMotion) {
        if (openingOrigin == null || reduceMotion) entryProgress.snapTo(1f)
        else entryProgress.animateTo(1f, tween(220, easing = FastOutSlowInEasing))
    }
    var error by remember(target.uri) { mutableStateOf(false) }
    var decoderRetryAvailable by remember(target.uri) { mutableStateOf(false) }
    var softwareDecoderForced by remember(target.uri) { mutableStateOf(false) }
    var hasAudioTracks by remember(target.uri) { mutableStateOf(false) }
    var availableTracks by remember(target.uri) { mutableStateOf(Tracks.EMPTY) }
    // A transient selector is part of player chrome: even if an older timeout
    // races state delivery, its anchor and the transport remain composed.
    val playerChromeVisible = controlsVisible || playerMenuExpanded
    var videoSize by remember(target.uri) { mutableStateOf(VideoSize.UNKNOWN) }
    var liveGlassFailed by remember(target.uri) { mutableStateOf(false) }
    var retryDirectVideo by remember(target.uri) { mutableStateOf<Pair<Long, Boolean>?>(null) }
    var videoMime by remember(target.uri) { mutableStateOf("unknown") }
    var selectedSourceFrameRate by remember(target.uri) { mutableFloatStateOf(0f) }
    var uprightVideo by remember(target.uri) { mutableStateOf(false) }
    var videoTransfer by remember(target.uri) { mutableStateOf("unknown") }
    var videoGlassFormat by remember(target.uri) { mutableStateOf(VideoGlassFormat.UNKNOWN) }
    val allowGpu = remember(context) {
        context.packageManager.hasSystemFeature(PackageManager.FEATURE_OPENGLES_EXTENSION_PACK) ||
            context.getSystemService(android.app.ActivityManager::class.java)?.deviceConfigurationInfo?.reqGlEsVersion
                ?.let { it >= 0x30000 } == true
    }
    // A thermal transition bypasses decorative optics without replacing a healthy decoder surface.
    // Existing user/system-saver routing still owns the established direct-video fallback.
    val glassMode = videoGlassMode(glassEnabled, savedAppearance.reduceBlur || saver, allowGpu,
        videoGlassFormat, liveGlassFailed, softwareDecoderForced)
    val useLiveGlass = glassMode == VideoGlassMode.LIVE
    val recentRoutes = remember(target.sessionId, scanDiagnostics) {
        scanDiagnostics?.let { PlaybackRouteDiagnostic() }
    }
    LaunchedEffect(recentRoutes, glassMode, videoGlassFormat) {
        recentRoutes?.record(glassMode, videoGlassFormat)
        if (context.applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE != 0) {
            android.util.Log.d("PlayerVideoGlass", "mode=$glassMode format=$videoGlassFormat")
        }
    }
    val livePatches = remember(target.uri) { VideoGlassPatches() }
    val controlPatches = livePatches.takeIf { useLiveGlass && !appearance.reduceBlur }
    val liveGlassActive by rememberUpdatedState(useLiveGlass)
    var chromeInteractionEpoch by remember(target.uri) { mutableIntStateOf(0) }
    var isScrubbing by remember(target.uri) { mutableStateOf(false) }
    val locked by remember(target.uri, target.sessionId) { derivedStateOf { chromeModel.interaction == ChromeInteraction.Locked } }
    var surfacePressed by remember(target.uri) { mutableStateOf(false) }
    var chromePressCount by remember(target.uri) { mutableIntStateOf(0) }
    val accessibility = remember(context) { context.getSystemService(android.view.accessibility.AccessibilityManager::class.java) }
    var touchExploration by remember(accessibility) { mutableStateOf(accessibility?.isTouchExplorationEnabled == true) }
    DisposableEffect(accessibility) {
        val listener = android.view.accessibility.AccessibilityManager.TouchExplorationStateChangeListener {
            touchExploration = it
        }
        accessibility?.addTouchExplorationStateChangeListener(listener)
        onDispose { accessibility?.removeTouchExplorationStateChangeListener(listener) }
    }
    fun chromeIdleDelayNow(): Long? = playbackChromeIdleDelayMillis(
        visible = controlsVisible && firstFrame,
        playing = isPlaying,
        pausedReady = !playRequested && playbackState == Player.STATE_READY,
        blocked = isScrubbing || locked || surfacePressed || chromePressCount > 0 || touchExploration ||
            menu != null || menuMotion.value > 0f || error ||
            !lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED),
    )
    var importedSubtitle by remember(target.uri) { mutableStateOf(savedPlayerSubtitle(context, target)) }
    var subtitleImportMessage by remember(target.uri) { mutableStateOf<String?>(null) }
    var attachedGenerated by remember(target.uri, target.sessionId) { mutableStateOf(target.startupGeneratedCaptions) }
    val approvedGeneratedTrackIds = remember(attachedGenerated) { attachedGenerated.mapNotNull { it.stableTrackId }.toSet() }
    val latestGeneratedTrackIds by rememberUpdatedState(approvedGeneratedTrackIds)
    var offeredGenerated by remember(target.uri) { mutableStateOf<List<LocalPlaybackSubtitle>>(emptyList()) }
    var pendingGeneratedId by remember(target.uri) { mutableStateOf<String?>(null) }
    var generatedAttach by remember(target.uri) { mutableStateOf<GeneratedCaptionRollback?>(null) }
    var generatedRollback by remember(target.uri) { mutableStateOf<GeneratedCaptionRollback?>(null) }
    var loadingGenerated by remember(target.uri) { mutableStateOf(false) }
    var generatedInteractionEpoch by remember(target.uri) { mutableIntStateOf(0) }
    val generatedSource by rememberUpdatedState(loadGeneratedCaptions)
    LaunchedEffect(target.uri, menu, attachedGenerated) {
        if (menu == PlayerMenuPage.SUBTITLES && attachedGenerated.isEmpty()) offeredGenerated = generatedSource()
    }
    var defaultSpeed by remember { mutableFloatStateOf(uiSettings.defaultPlaybackSpeed()) }
    val edition = target.preferenceEdition
    var editionSpeed by remember(edition) { mutableStateOf(edition?.let(uiSettings::editionPlaybackSpeed)) }
    val verifiedTitle = target.preferenceTitle
    var appAudioLanguage by remember(uiSettings) { mutableStateOf(uiSettings.defaultAudioLanguage()) }
    var titleAudioLanguage by remember(verifiedTitle) { mutableStateOf(verifiedTitle?.let(uiSettings::titleAudioLanguage)) }
    var appSubtitleLanguage by remember(uiSettings) {
        mutableStateOf(uiSettings.defaultTrackLanguage(StoredTrackType.SUBTITLES))
    }
    var titleSubtitleLanguage by remember(verifiedTitle) {
        mutableStateOf(verifiedTitle?.let { uiSettings.titleTrackLanguage(it, StoredTrackType.SUBTITLES) })
    }
    var titleSpeed by remember(verifiedTitle) { mutableStateOf(verifiedTitle?.let(uiSettings::titlePlaybackSpeed)) }
    var appFraming by remember(uiSettings) { mutableStateOf(uiSettings.defaultPlaybackFraming()) }
    var titleFraming by remember(verifiedTitle) { mutableStateOf(verifiedTitle?.let(uiSettings::titlePlaybackFraming)) }
    var editionFraming by remember(edition) { mutableStateOf(edition?.let(uiSettings::editionPlaybackFraming)) }
    var framing by remember(target.uri, target.sessionId) {
        mutableStateOf(editionFraming ?: titleFraming ?: appFraming)
    }
    var userChoseFraming by remember(target.uri, target.sessionId) { mutableStateOf(false) }
    var framingSaving by remember { mutableStateOf(false) }
    var framingNotice by remember(menu) { mutableStateOf<Int?>(null) }
    LaunchedEffect(target.uri, target.sessionId, edition, verifiedTitle) {
        if (!userChoseFraming) framing = editionFraming ?: titleFraming ?: appFraming
    }
    val resizeMode = when (framing) {
        PlaybackFraming.FIT -> AspectRatioFrameLayout.RESIZE_MODE_FIT
        PlaybackFraming.CROP -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
        PlaybackFraming.STRETCH -> AspectRatioFrameLayout.RESIZE_MODE_FILL
    }
    // Capture the play's inherited values separately from the save/reset status shown in the menu.
    // An explicit reset changes only future playback, even if the old value was inherited here.
    val openedAppCaption = remember(uiSettings, target.uri, target.sessionId) { uiSettings.playbackCaptionDefaults() }
    val openedTitleCaption = remember(verifiedTitle, target.sessionId) {
        verifiedTitle?.let(uiSettings::titleCaptionAppearance) ?: ScopedCaptionAppearance()
    }
    val openedFileCaption = remember(edition, target.sessionId) {
        edition?.let(uiSettings::editionCaptionAppearance) ?: ScopedCaptionAppearance()
    }
    var savedTitleCaption by remember(openedTitleCaption, verifiedTitle) { mutableStateOf(openedTitleCaption) }
    var savedFileCaption by remember(openedFileCaption, edition) { mutableStateOf(openedFileCaption) }
    var sessionCaptionEdits by remember(target.uri, target.sessionId) { mutableStateOf(ScopedCaptionAppearance()) }
    val activeCaption = resolveCaptionAppearance(openedAppCaption, openedTitleCaption, openedFileCaption, sessionCaptionEdits)
    val captionTextSize = activeCaption.textSize
    val captionBottomPadding = activeCaption.bottomPadding
    val captionDelayMs = activeCaption.delayMs
    val captionStyle = activeCaption.style.setting
    var captionDefaultsSaving by remember { mutableStateOf(false) }
    var captionDefaultsNotice by remember(menu) { mutableStateOf<Int?>(null) }
    var appDecoderRecovery by remember(uiSettings) { mutableStateOf(uiSettings.defaultDecoderRecovery()) }
    var titleDecoderRecovery by remember(verifiedTitle) { mutableStateOf(verifiedTitle?.let(uiSettings::titleDecoderRecovery)) }
    var editionDecoderRecovery by remember(edition) { mutableStateOf(edition?.let(uiSettings::editionDecoderRecovery)) }
    val storedDecoderRecovery = resolveDecoderRecovery(appDecoderRecovery, titleDecoderRecovery, editionDecoderRecovery)
    var sessionDecoderRecovery by remember(target.uri, target.sessionId) { mutableStateOf<PlaybackDecoderRecovery?>(null) }
    val effectiveDecoderRecovery by rememberUpdatedState(sessionDecoderRecovery ?: storedDecoderRecovery)
    var decoderRecoveryAttempted by remember(target.uri, target.sessionId) { mutableStateOf(false) }
    var pendingSoftwareRecovery by remember(target.uri, target.sessionId) { mutableStateOf<Pair<Long, Boolean>?>(null) }
    var decoderRecoverySaving by remember { mutableStateOf(false) }
    var decoderRecoveryNotice by remember(menu) { mutableStateOf<Int?>(null) }
    var userChoseSpeed by remember(target.uri, target.sessionId) { mutableStateOf(false) }
    var sessionAudioChosen by remember(target.uri, target.sessionId) { mutableStateOf(false) }
    var sessionAudioUsesAutomatic by remember(target.uri, target.sessionId) { mutableStateOf(false) }
    var sessionSubtitlesChosen by remember(target.uri, target.sessionId) { mutableStateOf(false) }
    var sessionSubtitlesUseAutomatic by remember(target.uri, target.sessionId) { mutableStateOf(false) }
    var restoredAudio by remember(edition) { mutableStateOf(false) }
    var restoredSubtitles by remember(edition) { mutableStateOf(false) }
    var savedAudio by remember(edition) { mutableStateOf(edition?.let { uiSettings.editionTrackPreference(it, StoredTrackType.AUDIO) }) }
    var savedSubtitles by remember(edition) { mutableStateOf(edition?.let { uiSettings.editionTrackPreference(it, StoredTrackType.SUBTITLES) }) }
    var trackPreferenceSaving by remember { mutableStateOf(false) }
    var trackPreferenceNotice by remember(menu) { mutableStateOf<Int?>(null) }
    var speedDefaultSaving by remember { mutableStateOf(false) }
    var speedDefaultNotice by remember { mutableStateOf<Int?>(null) }
    val playbackEngine = remember(target.uri, target.sessionId, target.documentId) {
        createLocalPlaybackEngine(context, uiSettings.captionDelayMs(), localSidecars = target.sidecarSubtitles).also { engine ->
            try {
                engine.player.apply {
                    subtitleDelayMilliseconds = SubtitleDelayPolicy.normalizeDelayMs(captionDelayMs).toLong()
                    (titleAudioLanguage ?: appAudioLanguage)?.let { language ->
                        trackSelectionParameters = trackSelectionParameters.buildUpon()
                            .setPreferredAudioLanguages(*preferredAudioLanguageOrder(language).toTypedArray()).build()
                    }
                    if (savedSubtitles == VerifiedTrackPreference.Off) {
                        trackSelectionParameters = trackSelectionParameters.buildUpon()
                            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true).build()
                    }
                    setMediaItem(createLocalMediaItem(target.copy(
                        sidecarSubtitles = target.sidecarSubtitles + listOfNotNull(importedSubtitle) + attachedGenerated,
                    )))
                    seekTo(target.positionMs)
                    val initialSpeed = editionSpeed ?: titleSpeed ?: defaultSpeed
                    if (initialSpeed != PlaybackSpeedDefaults.FACTORY) {
                        setPlaybackParameters(PlaybackParameters(initialSpeed, playbackParameters.pitch))
                    }
                    prepare()
                }
            } catch (failure: Throwable) {
                engine.release()
                throw failure
            }
        }
    }
    val player = playbackEngine.player
    var boostRestore by remember(player) { mutableStateOf<PlaybackParameters?>(null) }
    val scope = rememberCoroutineScope()
    val lifecycleStage by lifecycle.currentStateFlow.collectAsState()
    var matteRequested by remember(target.uri, edition) { mutableStateOf(false) }
    var mattePreview by remember(target.uri, edition) { mutableStateOf<LetterboxViewport?>(null) }
    var matteInconclusive by remember(target.uri, edition) { mutableStateOf(false) }
    val matteEligible = useLiveGlass && firstFrame && uprightVideo && videoMime == MimeTypes.VIDEO_H264 &&
        edition != null && framing == PlaybackFraming.FIT && !error &&
        lifecycleStage.isAtLeast(Lifecycle.State.RESUMED)
    val matteCanInspect = matteEligible && !playRequested && !isPlaying && !saver &&
        !thermal.deferOptionalWork && playbackState == Player.STATE_READY
    val displayedMatte = mattePreview.takeIf { matteEligible } ?: LetterboxViewport.ORIGINAL
    // Inspection is an optional read: the normal renderer never seeks, reloads or waits on it.
    // A real play intent, drawer close, lifecycle or surface change cancels pending work.
    LaunchedEffect(player, edition, matteRequested, matteEligible, matteCanInspect, menu) {
        if (!matteEligible) mattePreview = null
        if (!matteRequested) return@LaunchedEffect
        try {
            if (!matteCanInspect || menu != PlayerMenuPage.VIDEO) return@LaunchedEffect
            val expected = edition ?: return@LaunchedEffect
            val evidence = LocalResumeFrameExtractor.inspectLetterbox(
                context, android.net.Uri.parse(target.tree), target.documentId, player.duration,
            )
            if (player.playWhenReady || !lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED) ||
                menu != PlayerMenuPage.VIDEO) return@LaunchedEffect
            val sameEdition = evidence?.revision?.let {
                WatchEditionIdentity.fromVerifiedDocument(it.tree, it.documentId, it.sizeBytes, it.modifiedAtMs)
            } == expected
            mattePreview = evidence?.insets?.toViewport()?.takeIf { sameEdition }
            matteInconclusive = mattePreview == null
        } finally {
            matteRequested = false
        }
    }
    var pendingAudioChoice by remember(target.uri, target.sessionId) { mutableStateOf<VerifiedTrackPreference?>(null) }
    var pendingSubtitleChoice by remember(target.uri, target.sessionId) { mutableStateOf<VerifiedTrackPreference?>(null) }
    var pendingCaptionDelay by remember(target.uri, target.sessionId) { mutableStateOf<Int?>(null) }
    var latestAudioWrite by remember(target.uri, target.sessionId) { mutableIntStateOf(0) }
    var latestSubtitleWrite by remember(target.uri, target.sessionId) { mutableIntStateOf(0) }
    fun rememberTrack(type: StoredTrackType, choice: VerifiedTrackPreference?) {
        if (choice == null) return // Ambiguous native fingerprints are only valid for this session.
        val bound = edition
        if (bound == null) {
            if (type == StoredTrackType.AUDIO) pendingAudioChoice = choice else pendingSubtitleChoice = choice
            return
        }
        val audio = type == StoredTrackType.AUDIO
        val serial = if (audio) ++latestAudioWrite else ++latestSubtitleWrite
        val write = uiSettings.queueEditionTrackPreference(bound, type, choice)
        scope.launch {
            if (write.await() && serial == (if (audio) latestAudioWrite else latestSubtitleWrite)) {
                if (audio) savedAudio = choice else savedSubtitles = choice
            }
        }
    }
    fun rememberCaptionDelay(raw: Int) {
        val value = SubtitleDelayPolicy.normalizeDelayMs(raw)
        val bound = edition
        if (bound == null) {
            pendingCaptionDelay = value
            return
        }
        val write = uiSettings.queueEditionCaptionDelay(bound, value)
        scope.launch { if (write.await()) savedFileCaption = uiSettings.editionCaptionAppearance(bound) }
    }
    val applyRememberedTrackChoice by rememberUpdatedState<(StoredTrackType, VerifiedTrackPreference?) -> Unit>(::rememberTrack)
    LaunchedEffect(edition) {
        if (edition != null) {
            val audio = pendingAudioChoice.also { pendingAudioChoice = null }
            val subtitles = pendingSubtitleChoice.also { pendingSubtitleChoice = null }
            val delay = pendingCaptionDelay.also { pendingCaptionDelay = null }
            audio?.let { rememberTrack(StoredTrackType.AUDIO, it) }
            subtitles?.let { rememberTrack(StoredTrackType.SUBTITLES, it) }
            delay?.let(::rememberCaptionDelay)
        }
    }
    var automaticAudioOverride by remember(player) { mutableStateOf<TrackSelectionOverride?>(null) }
    var automaticAudioEpoch by remember(player) { mutableIntStateOf(0) }
    var automaticTextOverride by remember(player) { mutableStateOf<TrackSelectionOverride?>(null) }
    var automaticTextEpoch by remember(player) { mutableIntStateOf(0) }
    val captioning = remember(context) {
        context.getSystemService(android.view.accessibility.CaptioningManager::class.java)
    }
    var systemCaptionsEnabled by remember(captioning) { mutableStateOf(captioning?.isEnabled == true) }
    DisposableEffect(captioning) {
        val listener = object : android.view.accessibility.CaptioningManager.CaptioningChangeListener() {
            override fun onEnabledChanged(enabled: Boolean) { systemCaptionsEnabled = enabled }
        }
        captioning?.addCaptioningChangeListener(listener)
        onDispose { captioning?.removeCaptioningChangeListener(listener) }
    }
    LaunchedEffect(player, captionDelayMs) {
        val normalizedDelayMs = SubtitleDelayPolicy.normalizeDelayMs(captionDelayMs)
        player.subtitleDelayMilliseconds = normalizedDelayMs.toLong()
    }
    val originalSubtitleSelection = remember(player) { player.trackSelectionParameters }
    var appliedBroadSubtitleLanguage by remember(player) { mutableStateOf(false) }
    LaunchedEffect(player, verifiedTitle, availableTracks, titleSubtitleLanguage, appSubtitleLanguage, systemCaptionsEnabled, savedSubtitles) {
        val language = titleSubtitleLanguage ?: appSubtitleLanguage
        val lockedChoice = savedSubtitles is VerifiedTrackPreference.Match || savedSubtitles == VerifiedTrackPreference.Off
        if (!sessionSubtitlesChosen && !lockedChoice && !sessionSubtitlesUseAutomatic &&
            (language != null || appliedBroadSubtitleLanguage)) {
            applyPreferredSubtitleLanguage(
                player, language, originalSubtitleSelection,
                systemCaptionsEnabled,
            )
            appliedBroadSubtitleLanguage = language != null
        }
    }
    val boostActive = boostRestore != null
    LaunchedEffect(player, edition, verifiedTitle, boostActive) {
        val verifiedSpeed = editionSpeed ?: titleSpeed
        // Identity may finish loading during a hold. Reconsider it on release, but never
        // overwrite an explicit rate selection or touch the decoder or current media item.
        if (!userChoseSpeed && !boostActive && verifiedSpeed != null &&
            verifiedSpeed != player.playbackParameters.speed
        ) {
            player.setPlaybackParameters(PlaybackParameters(verifiedSpeed, player.playbackParameters.pitch))
        }
    }
    LaunchedEffect(player, verifiedTitle) {
        if (!sessionAudioChosen && player.isCommandAvailable(Player.COMMAND_SET_TRACK_SELECTION_PARAMETERS)) {
            val current = player.trackSelectionParameters
            val order = preferredAudioLanguageOrder(titleAudioLanguage ?: appAudioLanguage)
            if (current.preferredAudioLanguages != order) {
                // No track IDs here; leave exact file overrides and subtitle settings intact.
                player.trackSelectionParameters = current.buildUpon().setPreferredAudioLanguages(*order.toTypedArray()).build()
            }
        }
    }
    LaunchedEffect(player, edition, availableTracks, automaticAudioEpoch, titleAudioLanguage, appAudioLanguage) {
        if (!sessionAudioChosen) {
            val choice = savedAudio
            if (edition != null && !sessionAudioUsesAutomatic && !restoredAudio && choice != null) {
                restoredAudio = applyVerifiedTrackPreference(player, StoredTrackType.AUDIO, choice)
                if (restoredAudio) automaticAudioOverride = null
            }
            if (sessionAudioUsesAutomatic || !restoredAudio || choice !is VerifiedTrackPreference.Match) {
                automaticAudioOverride = applySafeAutomaticAudio(player, titleAudioLanguage ?: appAudioLanguage, automaticAudioOverride)
            }
        }
    }
    LaunchedEffect(player, edition, availableTracks, automaticTextEpoch, titleSubtitleLanguage, appSubtitleLanguage,
        systemCaptionsEnabled, attachedGenerated, importedSubtitle) {
        if (!sessionSubtitlesChosen) {
            val choice = savedSubtitles
            if (edition != null && !sessionSubtitlesUseAutomatic && !restoredSubtitles && choice != null) {
                restoredSubtitles = applyVerifiedTrackPreference(player, StoredTrackType.SUBTITLES, choice, approvedGeneratedTrackIds)
                if (restoredSubtitles) automaticTextOverride = null
            }
            if (sessionSubtitlesUseAutomatic || !restoredSubtitles || choice == VerifiedTrackPreference.Automatic) {
                automaticTextOverride = applySafeAutomaticCaptions(
                    player, titleSubtitleLanguage ?: appSubtitleLanguage, systemCaptionsEnabled, automaticTextOverride,
                )
            }
        }
    }
    LaunchedEffect(player, generatedAttach) {
        if (generatedAttach != null) {
            delay(15_000L)
            generatedAttach = null
        }
    }
    LaunchedEffect(player, generatedRollback) {
        val restore = generatedRollback ?: return@LaunchedEffect
        generatedRollback = null
        player.trackSelectionParameters = restore.parameters
        player.setMediaItem(createLocalMediaItem(target.copy(
            sidecarSubtitles = target.sidecarSubtitles + listOfNotNull(importedSubtitle),
        )), restore.positionMs)
        player.prepare()
        player.playWhenReady = restore.playIntent && lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
    }
    var directVideoView by remember(player) { mutableStateOf<android.view.SurfaceView?>(null) }
    var previousLiveSurface by remember(player) { mutableStateOf(false) }
    var videoDiagnostic by remember(player) { mutableStateOf("") }
    LaunchedEffect(player, menu, glassMode, videoMime, videoTransfer) {
        if (menu == PlayerMenuPage.VIDEO) {
            while (true) {
                val path = if (useLiveGlass) {
                    if (livePatches.view?.videoFrameAvailable == true) "Live decoded texture; ${livePatches.registeredCount} registered regions"
                    else "Live eligible; waiting for texture"
                } else "Direct surface: ${glassMode.name}"
                videoDiagnostic = "$path\n$videoMime · transfer $videoTransfer\nDecoder: ${playbackEngine.decoderManager.activeVideoMode ?: "unknown"}"
                delay(500)
            }
        }
    }
    val presentationMetrics = remember(player) {
        com.mangoloads.player.ui.privacy.PlaybackPresentationMetrics { android.os.SystemClock.elapsedRealtime() }
    }
    val transport = remember(player, target.sessionId) {
        PlaybackController(Media3PlaybackBackend(
            PlaybackIdentity(target.sessionId, target.documentId, target.displayTitle),
            player, playbackEngine::release,
        ))
    }
    var transportState by remember(transport) { mutableStateOf(checkNotNull(transport.snapshot())) }
    fun releaseBoost() {
        val previous = boostRestore ?: return
        boostRestore = null
        if (player.playbackParameters.speed == 2f) player.setPlaybackParameters(previous)
    }
    fun openPlayerMenu(page: PlayerMenuPage) {
        releaseBoost()
        // Opening a selector is an explicit interaction. Restore the chrome and
        // invalidate any idle timeout that may have been queued before this tap.
        setChromeVisible(true)
        menu = page
        chromeInteractionEpoch++
    }
    var savedPlayIntent by remember(target.uri) { mutableStateOf(target.playWhenReady) }
    fun saveCurrentCheckpoint(playIntent: Boolean = player.playWhenReady) {
        if ((error || player.playbackState == Player.STATE_IDLE || !firstFrame) &&
            player.currentPosition <= 0L && player.playbackState != Player.STATE_ENDED
        ) return
        val (position, effectivePlayIntent) = playbackResumeCheckpoint(
            player.playbackState, player.currentPosition, playIntent,
        )
        if (player.playbackState == Player.STATE_ENDED) savedPlayIntent = false
        checkpoint(position, effectivePlayIntent, player.duration.takeIf { it > 0L && it != C.TIME_UNSET } ?: 0L)
    }
    LaunchedEffect(player, pendingSoftwareRecovery) {
        val (position, playIntent) = pendingSoftwareRecovery ?: return@LaunchedEffect
        pendingSoftwareRecovery = null
        if (!lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            error = true
            return@LaunchedEffect
        }
        try {
            // Automatic recovery changes only the video decoder after the direct route was tried.
            val resume = playIntent && player.playWhenReady
            softwareDecoderForced = true
            playbackEngine.decoderManager.selectVideoDecoder(DecoderMode.FFMPEG)
            transport.resetSeekIntent()
            player.seekTo(position)
            player.prepare()
            player.playWhenReady = resume
            error = false
        } catch (_: RuntimeException) {
            error = true
        }
    }
    var leavingPlayer by remember(player) { mutableStateOf(false) }
    fun leavePlayer(action: () -> Unit) {
        if (leavingPlayer) return
        leavingPlayer = true
        releaseBoost()
        saveCurrentCheckpoint()
        player.pause()
        action()
    }
    fun closePlayer() = leavePlayer(onClose)
    BackHandler { closePlayer() }
    val watchSampler = remember(player, lifecycle) { WatchMedia3Sampler() }
    val watchRenderer = watchSampler.renderer
    val naturalEndGate = remember(player, target.sessionId) { NaturalEpisodeEndGate() }
    var naturalEpisodeEnd by remember(player, target.sessionId) { mutableStateOf(false) }
    fun sampleWatch(forcePaused: Boolean = false) = archiveSignal(watchSampler.sample(
        player, lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED), forcePaused,
    ))
    DisposableEffect(player, lifecycle) {
        val firstFrameTrace = com.mangoloads.player.diagnostics.QualityTraceSpan(
            com.mangoloads.player.diagnostics.QualityTracePoint.FIRST_FRAME,
        )
        fun watchPlaying(value: Boolean) = archiveSignal(WatchRendererSignal.Playing(
            watchRenderer, value && lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED),
        ))
        archiveSignal(WatchRendererSignal.Attached(
            watchRenderer, player.isPlaying && lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED),
        ))
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                player.playWhenReady = savedPlayIntent
                watchPlaying(player.isPlaying)
            } else if (event == Lifecycle.Event.ON_PAUSE) {
                naturalEndGate.reset()
                naturalEpisodeEnd = false
                sampleWatch(forcePaused = true)
                watchPlaying(false)
                releaseBoost()
                savedPlayIntent = player.playWhenReady
                saveCurrentCheckpoint(savedPlayIntent)
                player.pause()
            }
        }
        val listener = object : Player.Listener {
            override fun onRenderedFirstFrame() {
                firstFrameTrace.end()
                firstFrame = true
                presentationMetrics.firstFrame()
            }
            override fun onPlayerError(failure: PlaybackException) {
                firstFrameTrace.end()
                releaseBoost()
                generatedAttach?.let { prior ->
                    generatedAttach = null
                    pendingGeneratedId = null
                    attachedGenerated = emptyList()
                    offeredGenerated = emptyList()
                    subtitleImportMessage = context.getString(R.string.player_generated_caption_failed)
                    generatedRollback = prior
                    return
                }
                val isRendererOrVideoFailure = (failure as? ExoPlaybackException)?.type == ExoPlaybackException.TYPE_RENDERER ||
                    failure.errorCode == PlaybackException.ERROR_CODE_VIDEO_FRAME_PROCESSING_FAILED ||
                    failure.errorCode == PlaybackException.ERROR_CODE_VIDEO_FRAME_PROCESSOR_INIT_FAILED
                if (liveGlassActive && !liveGlassFailed && isRendererOrVideoFailure) {
                    liveGlassFailed = true
                    retryDirectVideo = player.currentPosition.coerceAtLeast(0L) to player.playWhenReady
                    return
                }
                decoderRetryAvailable = isDecoderFallbackError(failure.errorCodeName)
                val rendererFailure = failure as? ExoPlaybackException
                val failingVideo = rendererFailure?.rendererFormat
                val knownCodecError = rendererFailure?.type == ExoPlaybackException.TYPE_RENDERER &&
                    (failure.errorCode == PlaybackException.ERROR_CODE_DECODER_INIT_FAILED ||
                        failure.errorCode == PlaybackException.ERROR_CODE_DECODING_FAILED)
                val requested = playbackEngine.decoderManager
                val safeFormat = failingVideo?.let { format ->
                    val color = format.colorInfo
                    format.sampleMimeType == MimeTypes.VIDEO_H264 && format.drmInitData == null &&
                        color != null && color.colorTransfer == C.COLOR_TRANSFER_SDR && color.lumaBitdepth == 8 && color.chromaBitdepth == 8
                } == true
                if (canTrySoftwareDecoderRecovery(
                        effectiveDecoderRecovery, decoderRecoveryAttempted,
                        requested.videoMode == DecoderMode.FFMPEG || requested.activeVideoMode == DecoderMode.FFMPEG,
                        lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED), knownCodecError, safeFormat,
                        failingVideo?.width ?: -1, failingVideo?.height ?: -1, failingVideo?.frameRate ?: -1f,
                    ) && FfmpegLibrary.supportsFormat(MimeTypes.VIDEO_H264)
                ) {
                    decoderRecoveryAttempted = true
                    pendingSoftwareRecovery = player.currentPosition.coerceAtLeast(0L) to player.playWhenReady
                    return
                }
                error = true
            }
            override fun onPlaybackStateChanged(state: Int) {
                presentationMetrics.playbackChange()
                playbackState = state
                if (state == Player.STATE_IDLE || state == Player.STATE_ENDED) releaseBoost()
                if (state == Player.STATE_ENDED) {
                    // A completed item should start from the beginning when opened again.
                    savedPlayIntent = false
                    checkpoint(0L, false, player.duration.takeIf { it > 0L && it != C.TIME_UNSET } ?: 0L)
                    setChromeVisible(true)
                    chromeInteractionEpoch++
                }
            }
            override fun onPlaybackSuppressionReasonChanged(playbackSuppressionReason: Int) {
                if (playbackSuppressionReason != Player.PLAYBACK_SUPPRESSION_REASON_NONE) releaseBoost()
            }
            override fun onIsPlayingChanged(value: Boolean) {
                isPlaying = value
                if (!value && !player.playWhenReady && playbackState == Player.STATE_READY &&
                    !locked && lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) setChromeVisible(true)
                playingChanged(value)
                watchPlaying(value)
            }
            override fun onPositionDiscontinuity(
                oldPosition: Player.PositionInfo, newPosition: Player.PositionInfo, reason: Int,
            ) {
                if (reason == Player.DISCONTINUITY_REASON_SEEK) transport.markSeekSettled()
                watchSampler.onPositionDiscontinuity()
                nextEpisodeFixtureDiagnostic?.invoke("discontinuity=$reason from=${oldPosition.positionMs} to=${newPosition.positionMs}")
                naturalEndGate.reset()
                naturalEpisodeEnd = false
            }
            override fun onEvents(player: Player, events: Player.Events) {
                transport.snapshot()?.let { transportState = it }
                val foreground = lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
                watchSampler.onEvents(player, events, foreground)?.let(archiveSignal)
                val interrupted = events.contains(Player.EVENT_POSITION_DISCONTINUITY) ||
                    events.contains(Player.EVENT_MEDIA_ITEM_TRANSITION) || player.playerError != null
                val stateChanged = events.contains(Player.EVENT_PLAYBACK_STATE_CHANGED)
                if (interrupted || player.playbackState != Player.STATE_ENDED) naturalEpisodeEnd = false
                if (stateChanged || interrupted || events.contains(Player.EVENT_IS_PLAYING_CHANGED) ||
                    events.contains(Player.EVENT_PLAYBACK_PARAMETERS_CHANGED)
                ) {
                    val accepted = naturalEndGate.observe(
                        player.currentPosition, player.duration, android.os.SystemClock.elapsedRealtime(),
                        player.playbackParameters.speed, player.isPlaying,
                        stateChanged && player.playbackState == Player.STATE_ENDED && player.playWhenReady,
                        foreground, interrupted,
                    )
                    nextEpisodeFixtureDiagnostic?.invoke(
                        "state=${player.playbackState} stateEvent=$stateChanged playing=${player.isPlaying} " +
                            "intent=${player.playWhenReady} foreground=$foreground interrupted=$interrupted " +
                            "position=${player.currentPosition} duration=${player.duration} accepted=$accepted",
                    )
                    if (accepted) naturalEpisodeEnd = true
                }
            }
            override fun onVideoSizeChanged(size: VideoSize) {
                videoSize = size
            }
            override fun onTracksChanged(tracks: Tracks) {
                availableTracks = tracks
                val requested = pendingGeneratedId
                if (requested != null) {
                    val group = tracks.groups.firstOrNull { group ->
                        group.type == C.TRACK_TYPE_TEXT && (0 until group.length).any {
                            group.isTrackSupported(it) && recognizesGeneratedCaptionId(group.getTrackFormat(it).id, requested)
                        }
                    }
                    val index = group?.let { candidate -> (0 until candidate.length).firstOrNull {
                        candidate.isTrackSupported(it) && recognizesGeneratedCaptionId(candidate.getTrackFormat(it).id, requested)
                    } }
                    if (group != null && index != null) {
                        pendingGeneratedId = null
                        if (applyPlayerTrackSelection(player, C.TRACK_TYPE_TEXT, group, index)) {
                            applyRememberedTrackChoice(StoredTrackType.SUBTITLES,
                                currentVerifiedTrackPreference(player, StoredTrackType.SUBTITLES,
                                    approvedGeneratedIds = latestGeneratedTrackIds + requested))
                        }
                    }
                }
                val videoTrack = tracks.groups.firstOrNull { it.type == C.TRACK_TYPE_VIDEO && it.isSelected }
                val format = videoTrack?.let { group ->
                    (0 until group.length).firstOrNull(group::isTrackSelected)?.let(group::getTrackFormat)
                }
                videoMime = format?.sampleMimeType ?: "unknown"
                selectedSourceFrameRate = format?.frameRate?.takeIf { it.isFinite() && it > 0f } ?: 0f
                uprightVideo = format?.rotationDegrees == 0
                videoTransfer = format?.colorInfo?.colorTransfer?.toString() ?: "unknown"
                videoGlassFormat = when {
                    format == null || format.sampleMimeType == null -> VideoGlassFormat.UNKNOWN
                    format.sampleMimeType == MimeTypes.VIDEO_DOLBY_VISION -> VideoGlassFormat.DOLBY_VISION
                    ColorInfo.isTransferHdr(format.colorInfo) -> VideoGlassFormat.HDR
                    else -> VideoGlassFormat.SDR
                }
                hasAudioTracks = hasSupportedTrackType(tracks, C.TRACK_TYPE_AUDIO)
            }
            override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
                if (!playWhenReady) releaseBoost()
                playRequested = playWhenReady
                val externalPause = !playWhenReady && (
                    reason == Player.PLAY_WHEN_READY_CHANGE_REASON_AUDIO_BECOMING_NOISY ||
                        reason == Player.PLAY_WHEN_READY_CHANGE_REASON_AUDIO_FOCUS_LOSS
                    )
                if (externalPause || lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                    savedPlayIntent = playWhenReady
                }
            }
        }
        player.addListener(listener)
        // prepare() may have delivered tracks before this listener attached.
        listener.onTracksChanged(player.currentTracks)
        transport.snapshot()?.let { transportState = it }
        lifecycle.addObserver(observer)
        if (lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            player.playWhenReady = savedPlayIntent
            sampleWatch()
        }
        onDispose {
            firstFrameTrace.end()
            archiveSignal(WatchRendererSignal.Detached(watchRenderer))
            if (!leavingPlayer) saveCurrentCheckpoint(savedPlayIntent)
            lifecycle.removeObserver(observer)
            player.removeListener(listener)
            boostRestore = null
            livePatches.view?.close()
            transport.release()
        }
    }
    LaunchedEffect(player, retryDirectVideo, useLiveGlass) {
        val recovery = retryDirectVideo
        if (recovery != null && !useLiveGlass) {
            withFrameNanos { }
            retryDirectVideo = null
            savedPlayIntent = recovery.second
            transport.resetSeekIntent()
            player.seekTo(recovery.first)
            player.prepare()
            player.playWhenReady = recovery.second && lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
        }
    }
    LaunchedEffect(player, useLiveGlass, saver) {
        val fromLiveSurface = previousLiveSurface
        previousLiveSurface = useLiveGlass
        if (fromLiveSurface == useLiveGlass || (!useLiveGlass && !saver)) return@LaunchedEffect

        // The chosen rendition is already initialized on another output by the time we know
        // it is SDR. A video decoder can continue its clock after retargeting but send empty
        // buffers from the old output generation. Wait for the new exact output, then reopen
        // the same media at its current position once. Never do this for thermal-only changes.
        val outputReady = withTimeoutOrNull(1_500L) {
            while (if (useLiveGlass) livePatches.view?.decoderInputAttached != true
                else directVideoView?.let { it.isAttachedToWindow && it.holder.surface.isValid } != true) {
                withFrameNanos { }
            }
            true
        } == true
        // Don't reprepare an already healthy paused session when installing live glass.
        // Its exact input is already bound above and can accept the existing paused frame.
        if (useLiveGlass && !player.playWhenReady) return@LaunchedEffect
        if (outputReady && !leavingPlayer && !error && player.currentMediaItem != null &&
            player.playbackState != Player.STATE_ENDED && player.playbackState != Player.STATE_IDLE) {
            val position = player.currentPosition.coerceAtLeast(0L)
            val playIntent = player.playWhenReady
            transport.resetSeekIntent()
            player.stop()
            player.seekTo(position)
            player.prepare()
            player.playWhenReady = playIntent && lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
        }
    }
    LaunchedEffect(player, useLiveGlass, playRequested, playbackState) {
        if (useLiveGlass && playRequested && playbackState == Player.STATE_READY) {
            delay(3_000)
            if (livePatches.view?.videoFrameAvailable != true) {
                retryDirectVideo = player.currentPosition.coerceAtLeast(0L) to player.playWhenReady
                liveGlassFailed = true
            }
        }
    }
    LaunchedEffect(player, lifecycle) {
        while (true) {
            delay(5_000)
            if (lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                if (player.isPlaying) sampleWatch()
                if (player.playbackState != Player.STATE_ENDED) saveCurrentCheckpoint()
            }
        }
    }
    val chromeIdleDelay = if (lifecycleStage.isAtLeast(Lifecycle.State.RESUMED)) chromeIdleDelayNow() else null
    val shouldAutoHideControls = chromeIdleDelay != null
    LaunchedEffect(player, shouldAutoHideControls, chromeInteractionEpoch, chromeIdleDelay) {
        val scheduledDelay = chromeIdleDelay ?: return@LaunchedEffect
        val epoch = chromeInteractionEpoch
        delay(scheduledDelay)
        // Read the actual current gesture, menu and player state, even before the next recomposition.
        if (chromeIdleDelayNow() == scheduledDelay && epoch == chromeInteractionEpoch) setChromeVisible(false)
    }
    LaunchedEffect(controlsVisible) {
        controlsVisibilityChanged(controlsVisible)
    }
    val hostActivity = remember(context) {
        generateSequence(context) { (it as? ContextWrapper)?.baseContext?.takeUnless { base -> base === it } }
            .filterIsInstance<Activity>().firstOrNull()
    }
    val window = hostActivity?.window
    val metricPhase = when {
        error -> com.mangoloads.player.ui.privacy.PlaybackPresentationPhase.ERROR
        menu != null || menuMotion.value > 0f -> com.mangoloads.player.ui.privacy.PlaybackPresentationPhase.MENU
        isScrubbing -> com.mangoloads.player.ui.privacy.PlaybackPresentationPhase.SCRUB
        chromePressCount > 0 -> com.mangoloads.player.ui.privacy.PlaybackPresentationPhase.PRESS
        playerChromeVisible && !locked -> com.mangoloads.player.ui.privacy.PlaybackPresentationPhase.CHROME
        else -> com.mangoloads.player.ui.privacy.PlaybackPresentationPhase.HIDDEN
    }
    SideEffect { presentationMetrics.phase(metricPhase) }
    if (window != null && android.os.Build.VERSION.SDK_INT >= 31) {
        DisposableEffect(window, presentationMetrics, lifecycleStage) {
            var registered = false
            val worker = if (lifecycleStage.isAtLeast(Lifecycle.State.RESUMED)) {
                android.os.HandlerThread("playback-frame-metrics", android.os.Process.THREAD_PRIORITY_BACKGROUND).apply { start() }
            } else null
            val listener = android.view.Window.OnFrameMetricsAvailableListener { _, metrics, dropped ->
                if (metrics.getMetric(android.view.FrameMetrics.FIRST_DRAW_FRAME) != 1L) {
                    presentationMetrics.frame(metrics.getMetric(android.view.FrameMetrics.TOTAL_DURATION),
                        metrics.getMetric(android.view.FrameMetrics.DEADLINE), dropped)
                }
            }
            if (worker != null) {
                registered = try {
                    window.addOnFrameMetricsAvailableListener(listener, android.os.Handler(worker.looper))
                    true
                } catch (_: IllegalStateException) { false } catch (_: IllegalArgumentException) { false }
            }
            onDispose {
                if (registered) {
                    try {
                        window.removeOnFrameMetricsAvailableListener(listener)
                    } catch (_: IllegalArgumentException) {
                    }
                }
                worker?.quitSafely()
            }
        }
    }
    val mediaVolume = remember(context) {
        context.getSystemService(AudioManager::class.java)?.let(::SystemMediaVolume)
    }
    DisposableEffect(hostActivity) {
        val previousStream = hostActivity?.volumeControlStream
        hostActivity?.volumeControlStream = AudioManager.STREAM_MUSIC
        onDispose {
            if (hostActivity != null && previousStream != null &&
                hostActivity.volumeControlStream == AudioManager.STREAM_MUSIC
            ) hostActivity.volumeControlStream = previousStream
        }
    }
    val initialBrightness = remember(window, player) { window?.attributes?.screenBrightness }
    DisposableEffect(window, player) {
        onDispose {
            if (window != null && initialBrightness != null) {
                window.attributes = window.attributes.apply { screenBrightness = initialBrightness }
            }
        }
    }
    var gestureLabel by remember(player) { mutableStateOf<String?>(null) }
    var gestureEpoch by remember(player) { mutableIntStateOf(0) }
    LaunchedEffect(gestureEpoch) {
        if (gestureLabel != null) {
            delay(900)
            gestureLabel = null
        }
    }
    val videoInputEnabled = !locked && !playerMenuExpanded && !error
    var sideReading by remember(player) { mutableStateOf<PlaybackSideReading?>(null) }
    var showSideReading by remember(player) { mutableStateOf(false) }
    var sideTouch by remember(player) { mutableStateOf(false) }
    var sideDirectTouch by remember(player) { mutableStateOf(false) }
    var sideDirectEpoch by remember(player) { mutableIntStateOf(0) }
    var surfaceStretch by remember(player) { mutableStateOf(0f) }
    var sideEpoch by remember(player) { mutableIntStateOf(0) }
    val menuInMotion = menuMotion.value > 0f
    LaunchedEffect(menu, menuInMotion, isScrubbing, sideTouch, locked) {
        if (!locked) {
            val interaction = when {
                menu != null || menuInMotion -> ChromeInteraction.Menu
                isScrubbing -> ChromeInteraction.Scrub
                sideTouch -> ChromeInteraction.SideAdjust
                else -> ChromeInteraction.Idle
            }
            dispatchChrome(ChromeEvent.Mode(interaction))
        }
    }
    fun markSideInteraction(active: Boolean) {
        val changed = sideTouch != active
        sideTouch = active
        surfacePressed = active
        if (!active) surfaceStretch = 0f
        showSideReading = true
        if (changed || !active) {
            sideEpoch++
            chromeInteractionEpoch++
        }
    }
    LaunchedEffect(player, videoInputEnabled, showSideReading, sideTouch, sideEpoch, touchExploration) {
        if (!videoInputEnabled) {
            showSideReading = false
            if (sideTouch) surfacePressed = false
            sideTouch = false
            sideDirectTouch = false
        } else if (showSideReading && !sideTouch) {
            delay(if (touchExploration) 6_000 else 2_200)
            showSideReading = false
        }
    }
    LaunchedEffect(player, showSideReading, sideReading?.kind, sideTouch) {
        if (showSideReading && !sideTouch && sideReading?.kind == PlaybackAdjustmentKind.MEDIA_VOLUME) {
            while (true) {
                delay(200)
                val level = mediaVolume?.snapshot() ?: continue
                if (sideReading?.kind == PlaybackAdjustmentKind.MEDIA_VOLUME) sideReading = level.asSideReading()
            }
        }
    }
    fun setWindowBrightness(requested: Float): Boolean {
        if (window == null || !requested.isFinite()) return false
        window.attributes = window.attributes.apply { screenBrightness = requested.coerceIn(.02f, 1f) }
        val readback = window.attributes.screenBrightness.coerceIn(.02f, 1f)
        sideReading = PlaybackSideReading(
            PlaybackAdjustmentKind.WINDOW_BRIGHTNESS, readback, (readback * 100).roundToInt(),
        )
        return true
    }
    fun setMediaSlider(fraction: Float): Boolean {
        val level = mediaVolume?.snapshot() ?: return false
        val index = mediaSliderIndex(level, fraction) ?: return false
        val readback = mediaVolume.request(index) ?: return false
        sideReading = readback.asSideReading()
        return true
    }
    fun showMediaSlider(): Boolean {
        sideReading = mediaVolume?.snapshot()?.asSideReading() ?: return false
        markSideInteraction(false)
        return true
    }
    fun showBrightnessSlider(): Boolean {
        val windowLevel = window?.attributes?.screenBrightness ?: return false
        val fraction = windowLevel.takeIf { it in .02f..1f } ?: .5f
        sideReading = PlaybackSideReading(PlaybackAdjustmentKind.WINDOW_BRIGHTNESS, fraction,
            (fraction * 100).roundToInt(), automatic = windowLevel < 0f)
        markSideInteraction(false)
        return true
    }
    val canBoost by rememberUpdatedState(isPlaying && videoInputEnabled && transportState.capabilities.speed)
    val configuration = LocalConfiguration.current
    val orientation = configuration.orientation
    var viewportReady by remember(target.uri, orientation, useLiveGlass) { mutableStateOf(false) }
    val seekBackLabel = stringResource(R.string.player_seek_back, seekSteps.backSeconds)
    val seekForwardLabel = stringResource(R.string.player_seek_forward, seekSteps.forwardSeconds)
    val mediaSliderLabel = stringResource(R.string.player_media_slider)
    val brightnessSliderLabel = stringResource(R.string.player_brightness_slider)
    fun jump(direction: DoubleTapSeekDirection): Boolean {
        val step = currentSeekSteps
        if (!transport.seekRelative(step.deltaMs(direction))) return false
        val sign = if (direction == DoubleTapSeekDirection.BACK) "−" else "+"
        gestureLabel = context.getString(R.string.player_seek_feedback, sign, step.seconds(direction))
        gestureEpoch++
        chromeInteractionEpoch++
        return true
    }
    fun backInMenu() {
        menu = when (menu) {
            PlayerMenuPage.CAPTIONS -> PlayerMenuPage.SUBTITLES
            PlayerMenuPage.CAPTION_DEFAULTS -> PlayerMenuPage.CAPTIONS
            PlayerMenuPage.AUDIO_LANGUAGE -> PlayerMenuPage.AUDIO
            PlayerMenuPage.SUBTITLE_LANGUAGE -> PlayerMenuPage.SUBTITLES
            PlayerMenuPage.FRAMING_DEFAULTS, PlayerMenuPage.DECODER_RECOVERY -> PlayerMenuPage.VIDEO
            PlayerMenuPage.SEEK_BACK, PlayerMenuPage.SEEK_FORWARD -> PlayerMenuPage.SEEK
            PlayerMenuPage.AUDIO, PlayerMenuPage.SUBTITLES, PlayerMenuPage.VIDEO, PlayerMenuPage.SEEK,
            PlayerMenuPage.CHAPTERS, PlayerMenuPage.INFO -> PlayerMenuPage.MORE
            else -> null
        }
        chromeInteractionEpoch++
    }
    BackHandler(menu != null) { backInMenu() }
    fun reloadSubtitles(subtitle: LocalPlaybackSubtitle?, generated: List<LocalPlaybackSubtitle> = attachedGenerated) {
        if (leavingPlayer) return
        val position = player.currentPosition.coerceAtLeast(0L)
        val intent = if (lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) player.playWhenReady else savedPlayIntent
        transport.resetSeekIntent()
        importedSubtitle = subtitle
        attachedGenerated = generated
        player.setMediaItem(createLocalMediaItem(target.copy(
            sidecarSubtitles = target.sidecarSubtitles + listOfNotNull(subtitle) + generated,
        )), position)
        player.prepare()
        player.playWhenReady = intent && lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
    }
    val importSubtitle = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            val subtitle = importPlayerSubtitle(context, target, uri)
            if (subtitle == null) {
                subtitleImportMessage = "Could not import this subtitle."
            } else {
                reloadSubtitles(subtitle)
                subtitleImportMessage = "Subtitle imported. Select it from the track list."
            }
        }
    }
    BackHandler(locked) { dispatchChrome(ChromeEvent.Unlock); chromeInteractionEpoch++ }
    val audioTitle = stringResource(R.string.player_audio_tracks)
    val subtitleTitle = stringResource(R.string.player_subtitle_tracks)
    val menuLabels = stringResource(R.string.player_caption_appearance)
    val bottomChromeVisible = playerChromeVisible && !locked
    var bottomChromeHeightPx by remember { mutableIntStateOf(0) }
    var captionViewportHeightPx by remember { mutableIntStateOf(0) }
    var captionViewportWidthPx by remember { mutableIntStateOf(0) }
    var retainingBottomChrome by remember { mutableStateOf(bottomChromeVisible) }
    LaunchedEffect(bottomChromeVisible, reduceMotion) {
        if (!bottomChromeVisible && !reduceMotion) delay(BOTTOM_CHROME_EXIT_MS.toLong())
        retainingBottomChrome = bottomChromeVisible
    }
    val openingRuntime = transportState.durationMs
    val openingLoader by rememberUpdatedState(loadCachedOpening)
    var openingInterval by remember(transport, openingRuntime, target.preferenceEdition) { mutableStateOf<RecurringEpisodeIntro?>(null) }
    var openingForeground by remember(lifecycle) { mutableStateOf(lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) }
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { source, _ ->
            openingForeground = source.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(transport, openingRuntime, openingForeground, target.preferenceEdition) {
        openingInterval = if (openingRuntime != null && openingForeground) openingLoader(openingRuntime, false) else null
    }
    val openingAllowed = openingForeground && firstFrame && entryComplete && !locked && !playerMenuExpanded &&
        !showSideReading && !isScrubbing && !error && playbackState == Player.STATE_READY &&
        transportState.capabilities.seek && transportState.capabilities.customControls && configuration.screenHeightDp >= 240
    val currentOpeningAllowed by rememberUpdatedState(openingAllowed)
    val currentOpeningInterval by rememberUpdatedState(openingInterval)
    var insideOpening by remember(transport, openingInterval) { mutableStateOf(false) }
    LaunchedEffect(transport, openingInterval, openingAllowed) {
        val interval = openingInterval
        if (interval != null && openingAllowed) {
            while (true) {
                val fresh = transport.snapshot() ?: break
                insideOpening = fresh.capabilities.seek && fresh.durationMs == interval.key.durationMs &&
                    interval.targetFor(interval.key, fresh.positionMs) != null
                delay(if (fresh.positionMs in (interval.startMs - 1_000L)..(interval.endMs + 1_000L)) 250 else 1_000)
            }
        }
        insideOpening = false
    }
    val openingVisible = openingAllowed && insideOpening
    var openingHeight by remember(transport) { mutableIntStateOf(0) }
    var openingExitClearance by remember(transport) { mutableStateOf(false) }
    var checkingOpening by remember(transport) { mutableStateOf(false) }
    LaunchedEffect(openingVisible, reduceMotion) {
        if (!openingVisible && !reduceMotion) delay(130)
        openingExitClearance = openingVisible
    }
    val nextEpisodeLoader by rememberUpdatedState(loadVerifiedNextEpisode)
    var nextAtEnd by remember(transport, target.preferenceEdition, naturalEpisodeEnd) { mutableStateOf<String?>(null) }
    var verifyingNext by remember(transport) { mutableStateOf(false) }
    var autoplay by remember(uiSettings) { mutableStateOf(uiSettings.autoplayVerifiedEpisodes()) }
    var saveAutoplayInProgress by remember(uiSettings) { mutableStateOf(false) }
    var autoplayCancelled by remember(transport) { mutableStateOf(false) }
    var nextCountdown by remember(transport) { mutableIntStateOf(0) }
    val nextAtEndAllowed = naturalEpisodeEnd && openingForeground && !locked && !playerMenuExpanded &&
        !isScrubbing && !showSideReading && !error && playbackState == Player.STATE_ENDED && !leavingPlayer
    val latestNextAtEndAllowed by rememberUpdatedState(nextAtEndAllowed)
    LaunchedEffect(transport, target.preferenceEdition, nextAtEndAllowed) {
        nextAtEnd = if (nextAtEndAllowed) nextEpisodeLoader() else null
        nextEpisodeFixtureDiagnostic?.invoke("offerPolicy=$nextAtEndAllowed resolved=${nextAtEnd != null} end=$naturalEpisodeEnd")
    }
    val latestAutoplay by rememberUpdatedState(autoplay)
    fun advanceVerifiedNext(documentId: String, automatically: Boolean) {
        if (verifyingNext || leavingPlayer) return
        verifyingNext = true
        if (!automatically) autoplayCancelled = true
        scope.launch {
            try {
                val fresh = nextEpisodeLoader()
                if (fresh == documentId && latestNextAtEndAllowed &&
                    lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED) &&
                    player.playbackState == Player.STATE_ENDED &&
                    (!automatically || (latestAutoplay && !autoplayCancelled && hostActivity?.hasWindowFocus() == true))
                ) leavePlayer { onPlayAdjacentEpisode(documentId) }
            } finally { verifyingNext = false }
        }
    }
    val latestNextAtEnd by rememberUpdatedState(nextAtEnd)
    // The timer belongs to the transport session, not transient Compose presentation keys.
    // Collect readiness only until the first eligible offer; once interrupted, never re-arm.
    LaunchedEffect(transport) {
        val documentId = snapshotFlow {
            latestNextAtEnd.takeIf { latestNextAtEndAllowed && latestAutoplay && !autoplayCancelled }
        }.first { it != null } ?: return@LaunchedEffect
        val deadline = android.os.SystemClock.elapsedRealtime() + 6_000L
        nextEpisodeFixtureDiagnostic?.invoke("countdown started focus=${hostActivity?.hasWindowFocus()}")
        try {
            while (true) {
                if (!latestNextAtEndAllowed || !latestAutoplay || autoplayCancelled ||
                    latestNextAtEnd != documentId || hostActivity?.hasWindowFocus() != true ||
                    player.playbackState != Player.STATE_ENDED
                ) {
                    nextEpisodeFixtureDiagnostic?.invoke(
                        "countdown invalid allowed=$latestNextAtEndAllowed preference=$latestAutoplay " +
                            "cancelled=$autoplayCancelled focus=${hostActivity?.hasWindowFocus()} state=${player.playbackState}",
                    )
                    return@LaunchedEffect
                }
                val left = deadline - android.os.SystemClock.elapsedRealtime()
                if (left <= 0L) break
                nextCountdown = ((left + 999L) / 1_000L).toInt()
                delay(minOf(left, 150L))
            }
            advanceVerifiedNext(documentId, automatically = true)
        } finally {
            nextCountdown = 0
        }
    }
    val captionCenterClearancePx = with(LocalDensity.current) {
        val safe = WindowInsets.safeDrawing
        // The play button is centered in the full player; the captions use its inset viewport.
        (safe.getBottom(this) - safe.getTop(this)) / 2f +
            (CENTER_TRANSPORT_DIAMETER / 2f + 8.dp).toPx()
    }
    val captionChromeClearancePx = with(LocalDensity.current) {
        when {
            locked -> 62.dp.roundToPx()
            bottomChromeVisible || (retainingBottomChrome && !reduceMotion) ->
                bottomChromeHeightPx.takeIf { it > 0 } ?: 60.dp.roundToPx()
            else -> 0
        }.let { if (it == 0) 0 else it + 8.dp.roundToPx() } +
            (if (openingVisible || openingExitClearance) (openingHeight.takeIf { it > 0 } ?: 48.dp.roundToPx()) +
                16.dp.roundToPx() else 0)
    }
    CompositionLocalProvider(
        androidx.compose.material3.LocalContentColor provides Color.White,
        LocalLiquidGlassEnabled provides glassEnabled,
        LocalReduceMotion provides reduceMotion,
        LocalReduceDynamicBlur provides appearance.reduceBlur,
        LocalPlayerAppearance provides appearance,
        io.github.neoruaa.glasmio.core.LocalGlassAppearance provides appearance.toGlasmioAppearance(
            glassEnabled = glassEnabled,
            reduceBlurOverride = appearance.reduceBlur,
        ),
    ) {
        PlaybackChromeHost(
            transport = transport,
            state = transportState,
            chrome = PlaybackChromeState(playerChromeVisible, locked, playerMenuExpanded, reduceMotion, error),
            controlPatches = controlPatches,
            menuAnchor = menuAnchor,
            menuProgress = menuMotion.value,
            onBottomChromeHeight = { bottomChromeHeightPx = it },
            onClose = ::closePlayer,
            onOpenOptions = { openPlayerMenu(PlayerMenuPage.MORE) },
            onOpenAudio = if (transportState.capabilities.trackSelection && configuration.screenWidthDp >= 660 &&
                availableTracks.groups.filter { it.type == C.TRACK_TYPE_AUDIO && it.isSupported }.sumOf { it.length } > 1) {
                { openPlayerMenu(PlayerMenuPage.AUDIO) }
            } else null,
            onOpenSubtitles = { openPlayerMenu(PlayerMenuPage.SUBTITLES) },
            mediaVolume = mediaVolume,
            onOpenSpeed = { speedDefaultNotice = null; openPlayerMenu(PlayerMenuPage.SPEED) },
            onLock = { releaseBoost(); dispatchChrome(ChromeEvent.Lock); gestureLabel = null },
            onUnlock = { dispatchChrome(ChromeEvent.Unlock); chromeInteractionEpoch++ },
            onScrubbingChanged = { isScrubbing = it; chromeInteractionEpoch++ },
            onInteraction = { chromeInteractionEpoch++ },
            onChromePressChanged = { down ->
                chromePressCount = (chromePressCount + if (down) 1 else -1).coerceAtLeast(0)
                chromeInteractionEpoch++
            },
            videoContent = {
                if (useLiveGlass) {
                    AndroidView(
                        factory = {
                            presentationMetrics.attach()
                            LiveVideoGlassView(it, player) { presentationMetrics.shaderFailure(); liveGlassFailed = true }
                        },
                        update = { surface ->
                            if (livePatches.view !== surface) livePatches.view = surface
                            if (lifecycleStage.isAtLeast(Lifecycle.State.RESUMED)) surface.onResume() else surface.onPause()
                            viewportReady = surface.width > 0 && surface.height > 0 &&
                                videoSize.width > 0 && videoSize.height > 0
                            surface.updateVideo(
                                videoSize, resizeMode,
                                !appearance.reduceBlur && (playerChromeVisible || locked || showSideReading || openingVisible) && !error,
                                blur = (4f + 10f * appearance.blurScale) * appearance[GlassAdjustment.BLUR] *
                                    context.resources.displayMetrics.density,
                                saturation = appearance.saturation * appearance[GlassAdjustment.SATURATION],
                                rim = appearance[GlassAdjustment.RIM] * .26f,
                                lens = 22f * context.resources.displayMetrics.density *
                                    appearance.lensScale * appearance[GlassAdjustment.REFRACTION],
                                edge = 14f * context.resources.displayMetrics.density * appearance[GlassAdjustment.WIDTH],
                                sourceViewport = displayedMatte,
                                qualityBudget = appearance.qualityBudget,
                                sourceFramesPerSecond = if (isPlaying && !error && transportState.speed == 1f &&
                                    lifecycleStage.isAtLeast(Lifecycle.State.RESUMED)) selectedSourceFrameRate else 0f,
                            )
                        },
                        onRelease = { surface ->
                            presentationMetrics.detach()
                            if (livePatches.view === surface) livePatches.view = null
                            surface.close()
                        },
                        modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing),
                    )
                }
                key(useLiveGlass) {
                    AndroidView(
                        factory = { viewContext ->
                            if (!useLiveGlass) presentationMetrics.attach()
                            val view = if (useLiveGlass) {
                                LayoutInflater.from(viewContext).inflate(R.layout.player_overlay_view, null) as PlayerView
                            } else PlayerView(viewContext)
                            view.player = player
                            view.setUseController(false)
                            view
                        },
                        onRelease = {
                            if (!useLiveGlass) presentationMetrics.detach()
                            if (directVideoView === it.videoSurfaceView) directVideoView = null
                            it.player = null
                        },
                        update = {
                            it.player = player
                            if (!useLiveGlass) directVideoView = it.videoSurfaceView as? android.view.SurfaceView
                            it.keepScreenOn = isPlaying
                            it.setResizeMode(resizeMode)
                            if (!useLiveGlass) {
                                val view = it
                                view.post {
                                    val picture = view.findViewById<android.view.View>(Media3R.id.exo_content_frame)
                                    if (picture != null && videoViewportReady(
                                            picture.width, picture.height, videoSize.width, videoSize.height,
                                            videoSize.pixelWidthHeightRatio, resizeMode == AspectRatioFrameLayout.RESIZE_MODE_FIT,
                                        )) viewportReady = true
                                }
                            }
                            it.findViewById<SubtitleView>(Media3R.id.exo_subtitles)?.apply {
                                // Keep cues visible through menus. The measured menu reserves a
                                // side lane or a lower inset in this subtitle view.
                                if (visibility != android.view.View.VISIBLE) visibility = android.view.View.VISIBLE
                                val customStyle = captionStyle != "System"
                                setApplyEmbeddedStyles(!customStyle)
                                setApplyEmbeddedFontSizes(false)
                                if (customStyle) {
                                    val black = android.graphics.Color.BLACK
                                    val transparent = android.graphics.Color.TRANSPARENT
                                    val outline = captionStyle == "Outline"
                                    setStyle(CaptionStyleCompat(android.graphics.Color.WHITE,
                                        if (outline) transparent else black, transparent,
                                        if (outline) CaptionStyleCompat.EDGE_TYPE_OUTLINE else CaptionStyleCompat.EDGE_TYPE_NONE,
                                        black, null))
                                } else setUserDefaultStyle()
                                val inWideFit = resizeMode == AspectRatioFrameLayout.RESIZE_MODE_FIT &&
                                    videoSize.width > 0 && videoSize.height > 0 && width > 0 && height > 0
                                val pictureFraction = if (inWideFit) {
                                    (width.toFloat() / height / displayedMatte.adjustAspect(
                                        videoSize.width * videoSize.pixelWidthHeightRatio / videoSize.height))
                                        .coerceIn(0f, 1f)
                                } else 1f
                                val fitLift = ((1f - pictureFraction) * .5f).coerceAtMost(.28f)
                                val centerTransportVisible = bottomChromeVisible && !error &&
                                    transportState.capabilities.customControls && transportState.capabilities.playPause
                                val letterbox = if (centerTransportVisible && height > width) {
                                    limitCaptionLetterboxLift(
                                        captionBottomPadding, fitLift, captionViewportHeightPx,
                                        captionViewportHeightPx / 2f + captionCenterClearancePx, captionTextSize,
                                    )
                                } else fitLift
                                val menuRect = menuAnchor.captionExclusion
                                val location = IntArray(2)
                                getLocationInWindow(location)
                                val menuInsets = if (menuRect == null) CaptionExclusionInsets() else captionMenuExclusion(
                                    width, height, (menuRect.left - location[0]).roundToInt(),
                                    (menuRect.top - location[1]).roundToInt(), (menuRect.right - location[0]).roundToInt(),
                                    (menuRect.bottom - location[1]).roundToInt(),
                                    (180 * resources.displayMetrics.density).roundToInt(),
                                    (8 * resources.displayMetrics.density).roundToInt(),
                                )
                                val transportInsets = if (centerTransportVisible) captionTransportExclusion(
                                    width, height, maxOf(captionChromeClearancePx, menuInsets.bottom),
                                    height / 2f + captionCenterClearancePx,
                                    (140 * resources.displayMetrics.density).roundToInt(),
                                    (180 * resources.displayMetrics.density).roundToInt(),
                                    (captionTextSize * height * 2.5f).roundToInt(),
                                    (8 * resources.displayMetrics.density).roundToInt(),
                                ) else CaptionExclusionInsets()
                                val viewport = captionViewportLayout(
                                    captionBottomPadding, letterbox,
                                    maxOf(captionChromeClearancePx, menuInsets.bottom, transportInsets.bottom),
                                    captionViewportHeightPx,
                                    maxInsetFraction = if (openingVisible || openingExitClearance) .75f else .48f,
                                )
                                val rightInset = maxOf(menuInsets.right, transportInsets.right)
                                if (paddingBottom != viewport.bottomInsetPx || paddingRight != rightInset) {
                                    setPadding(paddingLeft, paddingTop, rightInset, viewport.bottomInsetPx)
                                }
                                if (captionViewportHeightPx > 0) {
                                    setFixedTextSize(TypedValue.COMPLEX_UNIT_PX,
                                        captionTextSize * minOf(captionViewportHeightPx, captionViewportWidthPx.coerceAtLeast(1)))
                                } else {
                                    setFractionalTextSize(captionTextSize, true)
                                }
                                setBottomPaddingFraction(viewport.remainingBottomFraction)
                            }
                        },
                        modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)
                            .onSizeChanged { captionViewportHeightPx = it.height; captionViewportWidthPx = it.width },
                    )
                }
                AnimatedVisibility(
                    visible = keepOpeningArtwork(firstFrame && viewportReady && entryComplete, error, playbackState == Player.STATE_ENDED),
                    modifier = Modifier.matchParentSize(),
                    enter = androidx.compose.animation.EnterTransition.None,
                    exit = fadeOut(tween(if (reduceMotion) 0 else 180)),
                ) {
                    Box(Modifier.fillMaxSize().background(Color.Black)) {
                        PlaybackArtworkLayer(target.displayTitle, openingArtwork, openingOrigin.takeUnless { reduceMotion }, { entryProgress.value })
                    }
                }
                if (videoInputEnabled) Box(
                    Modifier.fillMaxSize()
                        .pointerInput(player, orientation, touchExploration) {
                            if (touchExploration) return@pointerInput
                            detectTapGestures(
                                onPress = {
                                    surfacePressed = true
                                    try {
                                        tryAwaitRelease()
                                    } finally {
                                        releaseBoost()
                                        surfacePressed = false
                                        chromeInteractionEpoch++
                                    }
                                },
                                onTap = { setChromeVisible(!controlsVisible); chromeInteractionEpoch++ },
                                onDoubleTap = { jump(if (it.x < size.width / 2f) DoubleTapSeekDirection.BACK else DoubleTapSeekDirection.FORWARD) },
                                onLongPress = {
                                    if (canBoost && boostRestore == null) {
                                        boostRestore = player.playbackParameters
                                        player.setPlaybackParameters(PlaybackParameters(2f, player.playbackParameters.pitch))
                                        gestureLabel = "2×"
                                        gestureEpoch++
                                    }
                                },
                            )
                        }
                        .pointerInput(window, mediaVolume, orientation, touchExploration) {
                            if (touchExploration) return@pointerInput
                            var zone: PlaybackAdjustmentKind? = null
                            var value = 0f
                            var rawSide = 0f
                            var rawEpoch = 0
                            var volumeDrag: MediaVolumeDrag? = null
                            detectVerticalDragGestures(
                                onDragStart = { start ->
                                    rawEpoch = sideDirectEpoch
                                    zone = if (sideDirectTouch) null else
                                        PlaybackAdjustmentKind.forSurfaceStart(start.x / size.width.coerceAtLeast(1))
                                    volumeDrag = if (zone == PlaybackAdjustmentKind.MEDIA_VOLUME) {
                                        mediaVolume?.snapshot()?.let(::MediaVolumeDrag)
                                    } else null
                                    if ((zone == PlaybackAdjustmentKind.MEDIA_VOLUME && volumeDrag == null) ||
                                        (zone == PlaybackAdjustmentKind.WINDOW_BRIGHTNESS && window == null)) zone = null
                                    value = window?.attributes?.screenBrightness?.takeIf { it >= 0f } ?: .5f
                                    rawSide = volumeDrag?.current?.let(::mediaSliderFraction)
                                        ?: ((value - .02f) / .98f).coerceIn(0f, 1f)
                                    surfaceStretch = 0f
                                },
                                onDragEnd = {
                                    if (zone != null && sideTouch && rawEpoch == sideDirectEpoch) markSideInteraction(false)
                                },
                                onDragCancel = {
                                    if (zone != null && sideTouch && rawEpoch == sideDirectEpoch) markSideInteraction(false)
                                },
                                onVerticalDrag = { change, amount ->
                                    val kind = zone ?: return@detectVerticalDragGestures
                                    if (rawEpoch != sideDirectEpoch || sideDirectTouch) return@detectVerticalDragGestures
                                    change.consume()
                                    val delta = -amount / size.height.coerceAtLeast(1)
                                    val nextRaw = (rawSide + delta).coerceIn(-2f, 3f)
                                    // Pay off the elastic displacement before changing the actual value on reversal.
                                    val validDelta = nextRaw.coerceIn(0f, 1f) - rawSide.coerceIn(0f, 1f)
                                    rawSide = nextRaw
                                    if (kind == PlaybackAdjustmentKind.MEDIA_VOLUME) {
                                        val drag = volumeDrag ?: return@detectVerticalDragGestures
                                        val requested = drag.move(validDelta)
                                        if (requested != null) mediaVolume?.request(requested)?.let(drag::observed)
                                        sideReading = drag.current.asSideReading()
                                    } else {
                                        value = (value + validDelta * .98f).coerceIn(.02f, 1f)
                                        setWindowBrightness(value)
                                    }
                                    val reading = sideReading
                                    if (reading?.adjustable == true) {
                                        when {
                                            rawSide < 0f && reading.fraction <= (if (kind == PlaybackAdjustmentKind.WINDOW_BRIGHTNESS) .02f else 0f) ->
                                                surfaceStretch = PlaybackSidePosition.fromFraction(rawSide).stretch
                                            rawSide > 1f && reading.fraction >= 1f ->
                                                surfaceStretch = PlaybackSidePosition.fromFraction(rawSide).stretch
                                            else -> {
                                                surfaceStretch = 0f
                                                rawSide = rawSide.coerceIn(0f, 1f)
                                            }
                                        }
                                    }
                                    gestureLabel = null
                                    markSideInteraction(true)
                                },
                            )
                        }
                        .semantics {
                            contentDescription = videoSurfaceDescription
                            onClick(videoSurfaceDescription) { setChromeVisible(!controlsVisible); chromeInteractionEpoch++; true }
                            customActions = buildList {
                                if (transportState.capabilities.seek) {
                                    add(CustomAccessibilityAction(seekBackLabel) { jump(DoubleTapSeekDirection.BACK) })
                                    add(CustomAccessibilityAction(seekForwardLabel) { jump(DoubleTapSeekDirection.FORWARD) })
                                }
                                if (mediaVolume != null) add(CustomAccessibilityAction(mediaSliderLabel, ::showMediaSlider))
                                if (window != null) add(CustomAccessibilityAction(brightnessSliderLabel, ::showBrightnessSlider))
                            }
                        },
                )
                val side = sideReading
                if (side != null) {
                    AnimatedVisibility(
                        visible = showSideReading && videoInputEnabled,
                        modifier = Modifier.align(
                            if (side.kind.sliderOnLeft) androidx.compose.ui.AbsoluteAlignment.CenterLeft
                            else androidx.compose.ui.AbsoluteAlignment.CenterRight,
                        ).windowInsetsPadding(WindowInsets.safeDrawing).padding(horizontal = 8.dp)
                            // The full-width chrome observes presses in its bounds. Keep this
                            // independently interactive control above it and clear of the
                            // bottom action row on short landscape displays.
                            .offset(y = if (configuration.screenHeightDp < 360) (-32).dp else 0.dp)
                            .zIndex(1f),
                        enter = fadeIn(tween(if (reduceMotion) 0 else 120)),
                        exit = fadeOut(tween(if (reduceMotion) 0 else 130)),
                    ) {
                        val volume = side.kind == PlaybackAdjustmentKind.MEDIA_VOLUME
                        val name = stringResource(if (volume) R.string.player_media_slider else R.string.player_brightness_slider)
                        val reading = if (side.automatic) stringResource(R.string.player_brightness_automatic)
                        else stringResource(
                            if (volume) R.string.player_media_volume_percent else R.string.player_brightness_percent,
                            side.percent,
                        )
                        PlaybackSideSlider(
                            Modifier, side.kind, name, reading,
                            valueLabel = if (side.automatic) reading else stringResource(R.string.player_slider_percent, side.percent),
                            fraction = side.fraction,
                            enabled = side.adjustable && videoInputEnabled, steps = side.steps,
                            height = if (configuration.screenHeightDp < 360) 98.dp else 130.dp,
                            surfaceStretch = surfaceStretch,
                            onRequest = if (volume) ::setMediaSlider else ::setWindowBrightness,
                            onTouch = { active ->
                                if (active) { sideDirectEpoch++; surfaceStretch = 0f }
                                sideDirectTouch = active
                                markSideInteraction(active)
                            },
                            material = { videoControlGlass(controlPatches, RoundedCornerShape(50)) },
                        )
                    }
                }
                val openingLabel = stringResource(R.string.player_skip_intro)
                val openingBottom = with(LocalDensity.current) {
                    if (bottomChromeVisible || retainingBottomChrome) {
                        (bottomChromeHeightPx.takeIf { it > 0 } ?: 60.dp.roundToPx()).toDp() + 8.dp
                    } else 14.dp
                }
                AnimatedVisibility(
                    visible = openingVisible,
                    modifier = Modifier.align(Alignment.BottomEnd).windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(end = 14.dp, bottom = openingBottom),
                    enter = fadeIn(tween(if (reduceMotion) 0 else 150)),
                    exit = fadeOut(tween(if (reduceMotion) 0 else 130)),
                ) {
                    Box(Modifier.onSizeChanged { openingHeight = it.height }
                        .videoControlGlass(controlPatches, RoundedCornerShape(50))) {
                        TextButton(
                            enabled = openingVisible && !checkingOpening,
                            modifier = Modifier.heightIn(min = 48.dp).semantics { contentDescription = openingLabel },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.textButtonColors(
                                containerColor = Color.Transparent, contentColor = Color.White,
                                disabledContainerColor = Color.Transparent, disabledContentColor = Color.White,
                            ),
                            contentPadding = PaddingValues(horizontal = 17.dp, vertical = 11.dp),
                            onClick = {
                                val offered = openingInterval ?: return@TextButton
                                checkingOpening = true
                                scope.launch {
                                    try {
                                        val verified = openingLoader(offered.key.durationMs, true)
                                        val fresh = transport.snapshot()
                                        if (verified == offered && currentOpeningInterval == offered && currentOpeningAllowed &&
                                            lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED) &&
                                            fresh != null && fresh.capabilities.seek && fresh.durationMs == offered.key.durationMs
                                        ) {
                                            val seek = offered.targetFor(offered.key, fresh.positionMs)
                                            if (seek != null && transport.seekTo(seek)) {
                                                insideOpening = false
                                                chromeInteractionEpoch++
                                            }
                                        }
                                    } finally { checkingOpening = false }
                                }
                            },
                        ) {
                            Text(openingLabel, Modifier.clearAndSetSemantics {}, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
                val nextDocument = nextAtEnd
                if (nextAtEndAllowed && nextDocument != null) {
                    Row(Modifier.align(Alignment.BottomEnd).windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(end = 14.dp, bottom = openingBottom)
                        .videoControlGlass(controlPatches, RoundedCornerShape(50)),
                        verticalAlignment = Alignment.CenterVertically) {
                        if (nextCountdown > 0) {
                            val cancelLabel = stringResource(R.string.player_cancel_episode_countdown)
                            TextButton(
                                onClick = { autoplayCancelled = true; nextCountdown = 0 },
                                modifier = Modifier.semantics { contentDescription = cancelLabel },
                            ) {
                                Text(cancelLabel, Modifier.clearAndSetSemantics {})
                            }
                        }
                        val nextLabel = stringResource(R.string.player_next_episode)
                        val visibleLabel = if (nextCountdown > 0)
                            stringResource(R.string.player_next_episode_in_seconds, nextCountdown) else nextLabel
                        TextButton(
                            enabled = !verifyingNext,
                            modifier = Modifier.heightIn(min = 48.dp).semantics {
                                contentDescription = nextLabel
                                if (nextCountdown > 0) stateDescription = visibleLabel
                            },
                            colors = ButtonDefaults.textButtonColors(contentColor = Color.White),
                            onClick = { advanceVerifiedNext(nextDocument, automatically = false) },
                        ) {
                            Text(visibleLabel, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
                gestureLabel?.takeUnless { locked || showSideReading }?.let { label ->
                    Text(label, Modifier.align(Alignment.TopCenter).windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(top = 66.dp).background(Color.Black.copy(alpha = .72f), CircleShape)
                        .padding(horizontal = 14.dp, vertical = 6.dp), color = Color.White)
                }
            },
            errorContent = {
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
                                        transport.resetSeekIntent()
                                        player.seekTo(player.currentPosition.coerceAtLeast(0L))
                                        player.prepare()
                                        player.playWhenReady = savedPlayIntent && lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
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
                            Button(onClick = ::closePlayer) { Text(stringResource(R.string.player_back)) }
                        }
                    }
                }
            },
            menuContent = {
                (menu ?: retainedMenu)?.takeIf { menu != null || menuMotion.value > 0f }?.let { page ->
                    val chapters = remember(page, player, availableTracks, transportState.durationMs, transportState.capabilities.seek) {
                        if ((page == PlayerMenuPage.MORE || page == PlayerMenuPage.CHAPTERS) && transportState.capabilities.seek)
                            currentEmbeddedChapters(player) else emptyList()
                    }
                    BoxWithConstraints(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
                        Box(Modifier.matchParentSize().clickable(indication = null,
                            interactionSource = remember { MutableInteractionSource() }) {
                            if (menu != null) { menu = null; chromeInteractionEpoch++ }
                        })
                        val safeBottom = with(LocalDensity.current) { WindowInsets.safeDrawing.getBottom(this) }
                        val menuBottomClearance = (captionChromeClearancePx - safeBottom).coerceAtLeast(0)
                        val speedIndex = if (page == PlayerMenuPage.SPEED) {
                            (PLAYBACK_SPEED_OPTIONS + listOf(2f, 1.5f, 1.25f, 1f, .5f, transportState.speed))
                                .filter { it.isFinite() && it > 0f }.distinct().sortedDescending()
                                .indexOf(transportState.speed).takeIf { it >= 0 }
                        } else null
                        PlayerMenuPanel(menuAnchor, menuMotion.value, controlPatches, page,
                            menuBottomClearance, speedIndex) {
                            if (page != PlayerMenuPage.SPEED) Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                if (page != PlayerMenuPage.MORE) {
                                    val backLabel = if (page == PlayerMenuPage.SEEK_BACK || page == PlayerMenuPage.SEEK_FORWARD)
                                        stringResource(R.string.player_back_to_double_tap_seek) else "Back to playback options"
                                    IconButton(onClick = ::backInMenu) { PlayerGlyphIcon(PlayerGlyph.ARROW_BACK, backLabel, tint = Color.White) }
                                }
                                Text(when (page) {
                                    PlayerMenuPage.MORE -> "Playback options"
                                    PlayerMenuPage.INFO -> "Info"
                                    PlayerMenuPage.CHAPTERS -> stringResource(R.string.player_embedded_chapters)
                                    PlayerMenuPage.SPEED -> "Speed"
                                    PlayerMenuPage.SEEK -> seekGestureLabel
                                    PlayerMenuPage.SEEK_BACK -> stringResource(R.string.player_double_tap_back)
                                    PlayerMenuPage.SEEK_FORWARD -> stringResource(R.string.player_double_tap_forward)
                                    PlayerMenuPage.VIDEO -> "Video"
                                    PlayerMenuPage.FRAMING_DEFAULTS -> stringResource(R.string.player_framing_defaults)
                                    PlayerMenuPage.DECODER_RECOVERY -> stringResource(R.string.player_decoder_recovery)
                                    PlayerMenuPage.AUDIO -> audioTitle
                                    PlayerMenuPage.AUDIO_LANGUAGE -> stringResource(R.string.player_audio_language_defaults)
                                    PlayerMenuPage.SUBTITLE_LANGUAGE -> stringResource(R.string.player_subtitle_language_defaults)
                                    PlayerMenuPage.SUBTITLES -> subtitleTitle
                                    PlayerMenuPage.CAPTIONS -> menuLabels
                                    PlayerMenuPage.CAPTION_DEFAULTS -> stringResource(R.string.player_caption_defaults)
                                }, Modifier.weight(1f), style = MaterialTheme.typography.titleSmall, color = Color.White)
                                if (page != PlayerMenuPage.MORE) IconButton(onClick = { menu = null; chromeInteractionEpoch++ }) { PlayerGlyphIcon(PlayerGlyph.CLOSE, "Close playback menu", tint = Color.White) }
                            }
                            when (page) {
                                PlayerMenuPage.INFO -> {
                                    Text(target.displayTitle, Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                        color = Color.White, style = MaterialTheme.typography.titleMedium)
                                    transportState.durationMs?.takeIf { it > 0 }?.let {
                                        Text(formatPlaybackTime(it), Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                            color = Color.White.copy(alpha = .82f), style = MaterialTheme.typography.bodyMedium)
                                    }
                                    if (videoSize.width > 0 && videoSize.height > 0) Text(
                                        "${videoSize.width} × ${videoSize.height}",
                                        Modifier.padding(horizontal = 16.dp, vertical = 8.dp), color = Color.White,
                                    )
                                }
                                PlayerMenuPage.MORE -> {
                                    DropdownMenuItem(text = { Text("Info") }, onClick = { menu = PlayerMenuPage.INFO })
                                    if (hasAudioTracks && transportState.capabilities.trackSelection) DropdownMenuItem(text = { Text(audioTitle) }, onClick = { menu = PlayerMenuPage.AUDIO })
                                    DropdownMenuItem(text = { Text(subtitleTitle) }, onClick = { menu = PlayerMenuPage.SUBTITLES })
                                    DropdownMenuItem(text = { Text("Video") }, onClick = { menu = PlayerMenuPage.VIDEO })
                                    if (chapters.isNotEmpty()) DropdownMenuItem(
                                        text = { Text(stringResource(R.string.player_embedded_chapters)) },
                                        onClick = { menu = PlayerMenuPage.CHAPTERS },
                                    )
                                    DropdownMenuItem(text = { Text(seekGestureLabel) }, onClick = {
                                        seekChoiceFailed = false
                                        menu = PlayerMenuPage.SEEK
                                    })
                                    target.previousEpisodeDocumentId?.let { doc ->
                                        DropdownMenuItem(text = { Text(stringResource(R.string.player_previous_episode)) },
                                            onClick = { menu = null; leavePlayer { onPlayAdjacentEpisode(doc) } })
                                    }
                                    if (target.nextEpisodeDocumentId != null || target.previousEpisodeDocumentId != null) DropdownMenuItem(
                                        text = { Text(stringResource(R.string.player_autoplay_verified_next)) },
                                        enabled = !saveAutoplayInProgress,
                                        trailingIcon = { Switch(checked = autoplay, onCheckedChange = null, enabled = !saveAutoplayInProgress) },
                                        onClick = {
                                            val choice = !autoplay
                                            saveAutoplayInProgress = true
                                            scope.launch {
                                                try {
                                                    if (uiSettings.saveAutoplayVerifiedEpisodes(choice)) autoplay = choice
                                                } finally { saveAutoplayInProgress = false }
                                            }
                                        },
                                    )
                                    target.nextEpisodeDocumentId?.let { doc ->
                                        DropdownMenuItem(text = { Text(stringResource(R.string.player_next_episode)) },
                                            onClick = { menu = null; leavePlayer { onPlayAdjacentEpisode(doc) } })
                                    }
                                    if (scanDiagnostics != null) DropdownMenuItem(
                                        text = { Text(stringResource(R.string.diagnostics_copy_title)) },
                                        onClick = {
                                            val liveView = livePatches.view.takeIf { useLiveGlass }
                                            val snapshot = PlaybackDiagnostic(
                                                renderMode = glassMode,
                                                format = videoGlassFormat,
                                                firstFrameRendered = firstFrame,
                                                liveTextureReady = liveView?.videoFrameAvailable,
                                                registeredRegions = liveView?.let { livePatches.registeredCount },
                                                widthPx = videoSize.width,
                                                heightPx = videoSize.height,
                                                positionMs = player.currentPosition,
                                                isPlaying = player.isPlaying,
                                                systemVolume = mediaVolume?.snapshot(),
                                                playerGain = player.volume,
                                                recentRoutes = recentRoutes?.snapshot(),
                                                presentation = presentationMetrics.snapshot(),
                                                mediaRuntime = capturePlaybackMediaRuntimeFacts(
                                                    player, playbackEngine.decoderManager.activeVideoMode?.name, captionDelayMs,
                                                ),
                                            )
                                            val device = captureDeviceRuntimeDiagnostic(context, BuildConfig.SOURCE_COMMIT, reduceMotion)
                                            val windowInfo = com.mangoloads.player.ui.privacy.captureDiagnosticWindowInfo(context)
                                            val saverOn = context.getSystemService(android.os.PowerManager::class.java)?.isPowerSaveMode == true
                                            chromeInteractionEpoch++
                                            scope.launch {
                                                val cache = async {
                                                    withTimeoutOrNull(900L) { captureGeneratedCacheDiagnostic(context, target.tree) }
                                                }
                                                val optics = liveView?.let { view ->
                                                    withTimeoutOrNull(300L) { view.observeSubmittedOptics() }
                                                        ?.takeIf { livePatches.view === view }
                                                }
                                                val aToZ = withContext(Dispatchers.IO) {
                                                    com.mangoloads.player.ui.privacy.captureAppAtoZDiagnostic(
                                                        context = context,
                                                        appearance = appearance,
                                                        glassEnabled = glassEnabled,
                                                        adaptiveFallback = windowBudget == com.mangoloads.player.ui.glass.GlassQualityBudget.LIGHT,
                                                        reduceMotion = reduceMotion,
                                                        userAppearance = appearance,
                                                        systemPowerSaver = saverOn,
                                                        windowBudget = windowBudget.name,
                                                        windowInfo = windowInfo,
                                                    )
                                                }
                                                copyDiagnosticReport(context, scanDiagnostics.report(
                                                    BuildConfig.VERSION_CODE, Build.VERSION.SDK_INT,
                                                    snapshot.copy(liveOptical = optics), device, cache.await(),
                                                    glassDeadline = latestGlassDeadlineAdjustment,
                                                    aToZ = aToZ,
                                                ))
                                            }
                                        },
                                    )
                                }
                                PlayerMenuPage.VIDEO -> {
                                    if (matteEligible) {
                                        val previewing = mattePreview != null
                                        val label = when {
                                            previewing -> R.string.player_black_bars_original
                                            matteRequested -> R.string.player_black_bars_checking
                                            !matteCanInspect -> R.string.player_black_bars_pause
                                            else -> R.string.player_black_bars_preview
                                        }
                                        DropdownMenuItem(
                                            text = { Text(stringResource(label)) },
                                            enabled = previewing || (matteCanInspect && !matteRequested),
                                            onClick = {
                                                matteInconclusive = false
                                                if (previewing) mattePreview = null else matteRequested = true
                                            },
                                        )
                                        if (matteInconclusive) Text(
                                            stringResource(R.string.player_black_bars_no_safe_crop),
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                            style = MaterialTheme.typography.bodySmall,
                                        )
                                    }
                                    for (mode in PlaybackFraming.entries) {
                                        val label = stringResource(mode.labelRes())
                                        val chosen = framing == mode
                                        DropdownMenuItem(
                                            text = { Text(if (chosen) "✓  $label" else label) },
                                            modifier = Modifier.semantics { selected = chosen },
                                            onClick = {
                                                userChoseFraming = true
                                                framing = mode
                                                mattePreview = null
                                                matteRequested = false
                                                menu = null
                                                chromeInteractionEpoch++
                                            },
                                        )
                                    }
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.player_framing_defaults)) },
                                        onClick = { menu = PlayerMenuPage.FRAMING_DEFAULTS },
                                    )
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.player_decoder_recovery)) },
                                        onClick = { menu = PlayerMenuPage.DECODER_RECOVERY },
                                    )
                                    DropdownMenuItem(text = {
                                        Text(stringResource(if (isFullScreen) R.string.player_exit_fullscreen else R.string.player_enter_fullscreen))
                                    }, onClick = { menu = null; onToggleFullScreen(); chromeInteractionEpoch++ })
                                    if (onRotate != null) DropdownMenuItem(text = { Text("Rotate") }, onClick = { menu = null; onRotate() })
                                    Text(videoDiagnostic, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = .85f))
                                }
                                PlayerMenuPage.DECODER_RECOVERY -> {
                                    val choice = sessionDecoderRecovery ?: storedDecoderRecovery
                                    Text(stringResource(R.string.player_decoder_recovery_help), Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        style = MaterialTheme.typography.bodySmall)
                                    for (option in PlaybackDecoderRecovery.entries) TrackOptionRow(
                                        label = stringResource(option.labelRes()),
                                        selected = choice == option,
                                        onActivate = { sessionDecoderRecovery = option },
                                    )
                                    fun savePolicy(write: suspend () -> Boolean, committed: () -> Unit) {
                                        if (decoderRecoverySaving) return
                                        sessionDecoderRecovery = choice
                                        decoderRecoverySaving = true
                                        decoderRecoveryNotice = null
                                        scope.launch {
                                            try {
                                                val saved = write()
                                                if (saved) committed()
                                                decoderRecoveryNotice = if (saved) R.string.player_framing_saved else R.string.player_decoder_recovery_save_failed
                                            } finally {
                                                decoderRecoverySaving = false
                                            }
                                        }
                                    }
                                    DecoderRecoveryScopeActions(stringResource(R.string.player_framing_scope_app),
                                        appDecoderRecovery, choice, decoderRecoverySaving,
                                        onSave = { savePolicy({ uiSettings.saveDefaultDecoderRecovery(choice) }, { appDecoderRecovery = choice }) },
                                        onReset = { savePolicy({ uiSettings.saveDefaultDecoderRecovery(null) }, { appDecoderRecovery = null }) })
                                    if (verifiedTitle != null) DecoderRecoveryScopeActions(
                                        stringResource(if (verifiedTitle.isSeries) R.string.player_speed_scope_series else R.string.player_speed_scope_movie),
                                        titleDecoderRecovery, choice, decoderRecoverySaving,
                                        onSave = { savePolicy({ uiSettings.saveTitleDecoderRecovery(verifiedTitle, choice) }, { titleDecoderRecovery = choice }) },
                                        onReset = { savePolicy({ uiSettings.saveTitleDecoderRecovery(verifiedTitle, null) }, { titleDecoderRecovery = null }) })
                                    if (edition != null) DecoderRecoveryScopeActions(stringResource(R.string.player_framing_scope_file),
                                        editionDecoderRecovery, choice, decoderRecoverySaving,
                                        onSave = { savePolicy({ uiSettings.saveEditionDecoderRecovery(edition, choice) }, { editionDecoderRecovery = choice }) },
                                        onReset = { savePolicy({ uiSettings.saveEditionDecoderRecovery(edition, null) }, { editionDecoderRecovery = null }) })
                                    decoderRecoveryNotice?.let { notice ->
                                        Text(stringResource(notice), Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                            style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                                PlayerMenuPage.FRAMING_DEFAULTS -> {
                                    Text(
                                        stringResource(R.string.player_framing_current, stringResource(framing.labelRes())),
                                        Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                    fun saveFraming(write: suspend () -> Boolean, onSaved: () -> Unit) {
                                        if (framingSaving) return
                                        userChoseFraming = true
                                        framingSaving = true
                                        framingNotice = null
                                        scope.launch {
                                            try {
                                                val saved = write()
                                                if (saved) onSaved()
                                                framingNotice = if (saved) R.string.player_framing_saved else R.string.player_framing_failed
                                            } finally {
                                                framingSaving = false
                                            }
                                        }
                                    }
                                    val current = framing
                                    FramingScopeActions(
                                        stringResource(R.string.player_framing_scope_app), appFraming, current, framingSaving,
                                        canReset = appFraming != PlaybackFraming.FIT,
                                        onSave = { saveFraming({ uiSettings.saveDefaultPlaybackFraming(current) }, { appFraming = current }) },
                                        onReset = { saveFraming({ uiSettings.saveDefaultPlaybackFraming(null) }, { appFraming = PlaybackFraming.FIT }) },
                                    )
                                    if (verifiedTitle != null) FramingScopeActions(
                                        stringResource(if (verifiedTitle.isSeries) R.string.player_speed_scope_series else R.string.player_speed_scope_movie),
                                        titleFraming, current, framingSaving, canReset = titleFraming != null,
                                        onSave = { saveFraming({ uiSettings.saveTitlePlaybackFraming(verifiedTitle, current) }, { titleFraming = current }) },
                                        onReset = { saveFraming({ uiSettings.saveTitlePlaybackFraming(verifiedTitle, null) }, { titleFraming = null }) },
                                    )
                                    if (edition != null) FramingScopeActions(
                                        stringResource(R.string.player_framing_scope_file), editionFraming, current,
                                        framingSaving, canReset = editionFraming != null,
                                        onSave = { saveFraming({ uiSettings.saveEditionPlaybackFraming(edition, current) }, { editionFraming = current }) },
                                        onReset = { saveFraming({ uiSettings.saveEditionPlaybackFraming(edition, null) }, { editionFraming = null }) },
                                    )
                                    framingNotice?.let { notice ->
                                        Text(stringResource(notice), Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                            style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                                PlayerMenuPage.CHAPTERS -> {
                                    chapters.forEachIndexed { index, chapter ->
                                        val label = chapter.title ?: stringResource(R.string.player_embedded_chapter_number, index + 1)
                                        DropdownMenuItem(
                                            text = { Text(label, maxLines = 2) },
                                            trailingIcon = { Text(formatPlaybackTime(chapter.positionMs), style = MaterialTheme.typography.labelSmall) },
                                            onClick = {
                                                val stillThere = currentEmbeddedChapters(player).any { it == chapter }
                                                val current = transport.snapshot()
                                                if (stillThere && current?.capabilities?.seek == true &&
                                                    current.durationMs?.let { chapter.positionMs in 0 until it } == true &&
                                                    transport.seekTo(chapter.positionMs)
                                                ) {
                                                    menu = null
                                                    chromeInteractionEpoch++
                                                }
                                            },
                                        )
                                    }
                                }
                                PlayerMenuPage.SEEK -> {
                                    DropdownMenuItem(text = { Text(stringResource(R.string.player_double_tap_back_choice, seekBackValue)) },
                                        onClick = { seekChoiceFailed = false; menu = PlayerMenuPage.SEEK_BACK })
                                    DropdownMenuItem(text = { Text(stringResource(R.string.player_double_tap_forward_choice, seekForwardValue)) },
                                        onClick = { seekChoiceFailed = false; menu = PlayerMenuPage.SEEK_FORWARD })
                                }
                                PlayerMenuPage.SEEK_BACK, PlayerMenuPage.SEEK_FORWARD -> {
                                    val direction = if (page == PlayerMenuPage.SEEK_BACK) DoubleTapSeekDirection.BACK else DoubleTapSeekDirection.FORWARD
                                    DoubleTapSeekSteps.supportedSeconds.forEach { seconds ->
                                        TrackOptionRow(
                                            label = stringResource(R.string.player_seek_seconds_option, seconds),
                                            selected = seekSteps.seconds(direction) == seconds,
                                        ) {
                                            if (!seekChoiceSaving) {
                                                seekChoiceSaving = true
                                                seekChoiceFailed = false
                                                scope.launch {
                                                    try {
                                                        if (uiSettings.saveDoubleTapSeekStep(direction, seconds)) {
                                                            seekSteps = uiSettings.doubleTapSeekSteps()
                                                            if (menu == page) menu = PlayerMenuPage.SEEK
                                                        } else seekChoiceFailed = true
                                                    } finally {
                                                        seekChoiceSaving = false
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    if (seekChoiceFailed) Text(stringResource(R.string.player_seek_choice_not_saved),
                                        color = Color.White, modifier = Modifier.padding(12.dp))
                                }
                                PlayerMenuPage.SPEED -> {
                                    fun saveSpeed(
                                        confirmationText: Int, write: suspend () -> Boolean, onSaved: () -> Unit,
                                    ) {
                                        if (speedDefaultSaving) return
                                        userChoseSpeed = true
                                        speedDefaultNotice = null
                                        speedDefaultSaving = true
                                        scope.launch {
                                            try {
                                                val saved = write()
                                                if (saved) onSaved()
                                                speedDefaultNotice = if (saved) confirmationText else R.string.player_speed_default_failed
                                            } finally {
                                                speedDefaultSaving = false
                                            }
                                        }
                                    }
                                    fun saveSpeedDefault(next: Float) = saveSpeed(R.string.player_speed_default_saved,
                                        { uiSettings.saveDefaultPlaybackSpeed(next) }, { defaultSpeed = next })
                                    val rates = (PLAYBACK_SPEED_OPTIONS + listOf(2f, 1.5f, 1.25f, 1f, .5f, transportState.speed))
                                        .filter { it.isFinite() && it > 0f }.distinct().sortedDescending()
                                    rates.forEach { speed ->
                                        val selectedSpeed = transportState.speed == speed
                                        DropdownMenuItem(
                                            text = { Text(formatPlayerSpeed(speed), color = Color.White) },
                                            modifier = Modifier.semantics { selected = selectedSpeed },
                                            leadingIcon = { Box(Modifier.size(20.dp), contentAlignment = Alignment.Center) {
                                                if (selectedSpeed) Text("✓", color = Color.White)
                                            } },
                                            enabled = transportState.capabilities.speed,
                                            onClick = {
                                                if (transport.setSpeed(speed)) {
                                                    userChoseSpeed = true
                                                    menu = null
                                                    chromeInteractionEpoch++
                                                } else speedDefaultNotice = R.string.player_speed_default_failed
                                            },
                                        )
                                    }
                                    Text(stringResource(R.string.player_speed_default_current, formatPlayerSpeed(defaultSpeed)),
                                        Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        color = Color.White.copy(alpha = .82f), style = MaterialTheme.typography.bodySmall)
                                    val currentSpeed = transportState.speed
                                    if (PlaybackSpeedDefaults.isSupported(currentSpeed) && currentSpeed != defaultSpeed) {
                                        DropdownMenuItem(
                                            text = { Text(stringResource(R.string.player_speed_save_default, formatPlayerSpeed(currentSpeed))) },
                                            enabled = transportState.capabilities.speed && !speedDefaultSaving,
                                            onClick = { saveSpeedDefault(currentSpeed) },
                                        )
                                    }
                                    if (defaultSpeed != PlaybackSpeedDefaults.FACTORY) {
                                        DropdownMenuItem(text = { Text(stringResource(R.string.player_speed_reset_default)) },
                                            enabled = !speedDefaultSaving,
                                            onClick = { saveSpeedDefault(PlaybackSpeedDefaults.FACTORY) })
                                    }
                                    if (verifiedTitle != null) {
                                        val group = verifiedTitle
                                        val label = stringResource(if (group.isSeries) R.string.player_speed_scope_series else R.string.player_speed_scope_movie)
                                        Text(
                                            stringResource(
                                                if (titleSpeed == null) R.string.player_speed_title_inherits else R.string.player_speed_title_current,
                                                label, formatPlayerSpeed(titleSpeed ?: defaultSpeed),
                                            ),
                                            Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                            color = Color.White.copy(alpha = .82f), style = MaterialTheme.typography.bodySmall,
                                        )
                                        fun saveTitleSpeed(next: Float?) = saveSpeed(R.string.player_speed_title_saved,
                                            { uiSettings.saveTitlePlaybackSpeed(group, next) }, { titleSpeed = next })
                                        if (PlaybackSpeedDefaults.isSupported(currentSpeed) && currentSpeed != titleSpeed) {
                                            DropdownMenuItem(
                                                text = { Text(stringResource(
                                                    R.string.player_speed_save_title, formatPlayerSpeed(currentSpeed), label,
                                                )) },
                                                enabled = transportState.capabilities.speed && !speedDefaultSaving,
                                                onClick = { saveTitleSpeed(currentSpeed) },
                                            )
                                        }
                                        if (titleSpeed != null) {
                                            DropdownMenuItem(text = { Text(stringResource(R.string.player_speed_reset_title, label)) },
                                                enabled = !speedDefaultSaving, onClick = { saveTitleSpeed(null) })
                                        }
                                    }
                                    if (edition != null) {
                                        val thisFile = edition
                                        Text(
                                            editionSpeed?.let { value ->
                                                stringResource(R.string.player_speed_edition_current, formatPlayerSpeed(value))
                                            } ?: stringResource(
                                                if (titleSpeed == null) R.string.player_speed_edition_inherits
                                                else R.string.player_speed_edition_inherits_title
                                            ),
                                            Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                            color = Color.White.copy(alpha = .82f), style = MaterialTheme.typography.bodySmall,
                                        )
                                        fun saveEditionSpeed(next: Float?) = saveSpeed(R.string.player_speed_edition_saved,
                                            { uiSettings.saveEditionPlaybackSpeed(thisFile, next) }, { editionSpeed = next })
                                        if (PlaybackSpeedDefaults.isSupported(currentSpeed) && currentSpeed != editionSpeed) {
                                            DropdownMenuItem(
                                                text = { Text(stringResource(R.string.player_speed_save_edition, formatPlayerSpeed(currentSpeed))) },
                                                enabled = transportState.capabilities.speed && !speedDefaultSaving,
                                                onClick = { saveEditionSpeed(currentSpeed) },
                                            )
                                        }
                                        if (editionSpeed != null) {
                                            DropdownMenuItem(text = { Text(stringResource(
                                                if (titleSpeed == null) R.string.player_speed_reset_edition
                                                else R.string.player_speed_reset_edition_title,
                                            )) }, enabled = !speedDefaultSaving, onClick = { saveEditionSpeed(null) })
                                        }
                                    }
                                    speedDefaultNotice?.let { notice ->
                                        Text(stringResource(notice), Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                            style = MaterialTheme.typography.bodySmall)
                                    }

                                }
                                PlayerMenuPage.AUDIO_LANGUAGE, PlayerMenuPage.SUBTITLE_LANGUAGE -> {
                                    val audio = page == PlayerMenuPage.AUDIO_LANGUAGE
                                    val type = if (audio) StoredTrackType.AUDIO else StoredTrackType.SUBTITLES
                                    val language = remember(player, type, availableTracks) { selectedTrackLanguage(player, type) }
                                    val global = if (audio) appAudioLanguage else appSubtitleLanguage
                                    val grouped = if (audio) titleAudioLanguage else titleSubtitleLanguage
                                    val fallback = stringResource(if (audio) R.string.player_audio_language_fallback else R.string.player_subtitle_language_fallback)
                                    fun saveLanguage(write: suspend () -> Boolean, onSaved: () -> Unit) {
                                        if (trackPreferenceSaving) return
                                        // Writing a preference changes later playback, not the currently audible track.
                                        if (audio) sessionAudioChosen = true else sessionSubtitlesChosen = true
                                        trackPreferenceSaving = true
                                        trackPreferenceNotice = null
                                        scope.launch {
                                            try {
                                                val saved = write()
                                                if (saved) onSaved()
                                                trackPreferenceNotice = if (saved) R.string.player_framing_saved
                                                    else R.string.player_track_preference_failed
                                            } finally {
                                                trackPreferenceSaving = false
                                            }
                                        }
                                    }
                                    Text(
                                        if (language == null) stringResource(if (audio) R.string.player_audio_language_unavailable else R.string.player_subtitle_language_unavailable)
                                        else stringResource(if (audio) R.string.player_audio_language_current else R.string.player_subtitle_language_current, language.displayName()),
                                        Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                    TrackLanguageScopeActions(
                                        stringResource(R.string.player_framing_scope_app),
                                        global?.displayName() ?: fallback,
                                        language, global, trackPreferenceSaving, audio,
                                        onSave = { saveLanguage({ uiSettings.saveDefaultTrackLanguage(type, language) }, {
                                            if (audio) appAudioLanguage = language else appSubtitleLanguage = language
                                        }) },
                                        onReset = { saveLanguage({ uiSettings.saveDefaultTrackLanguage(type, null) }, {
                                            if (audio) appAudioLanguage = null else appSubtitleLanguage = null
                                        }) },
                                    )
                                    if (verifiedTitle != null) TrackLanguageScopeActions(
                                        stringResource(if (verifiedTitle.isSeries) R.string.player_speed_scope_series else R.string.player_speed_scope_movie),
                                        grouped?.displayName() ?: stringResource(R.string.player_framing_inherits),
                                        language, grouped, trackPreferenceSaving, audio,
                                        onSave = { saveLanguage({ uiSettings.saveTitleTrackLanguage(verifiedTitle, type, language) }, {
                                            if (audio) titleAudioLanguage = language else titleSubtitleLanguage = language
                                        }) },
                                        onReset = { saveLanguage({ uiSettings.saveTitleTrackLanguage(verifiedTitle, type, null) }, {
                                            if (audio) titleAudioLanguage = null else titleSubtitleLanguage = null
                                        }) },
                                    )
                                    trackPreferenceNotice?.let { notice ->
                                        Text(stringResource(notice), Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                            style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                                PlayerMenuPage.AUDIO, PlayerMenuPage.SUBTITLES -> PlayerTrackSelectionSheet(
                                    player = player,
                                    tracks = availableTracks,
                                    trackType = if (page == PlayerMenuPage.AUDIO) C.TRACK_TYPE_AUDIO else C.TRACK_TYPE_TEXT,
                                    onDismiss = { generatedInteractionEpoch++; menu = null; chromeInteractionEpoch++ },
                                    onSelectionApplied = {
                                        if (page == PlayerMenuPage.AUDIO) {
                                            sessionAudioChosen = true
                                            sessionAudioUsesAutomatic = false
                                            automaticAudioOverride = null
                                            rememberTrack(StoredTrackType.AUDIO, currentVerifiedTrackPreference(player, StoredTrackType.AUDIO))
                                        }
                                        if (page == PlayerMenuPage.SUBTITLES) {
                                            sessionSubtitlesChosen = true
                                            sessionSubtitlesUseAutomatic = false
                                            automaticTextOverride = null
                                            rememberTrack(StoredTrackType.SUBTITLES, currentVerifiedTrackPreference(
                                                player, StoredTrackType.SUBTITLES, approvedGeneratedIds = approvedGeneratedTrackIds,
                                            ))
                                            generatedInteractionEpoch++
                                            pendingGeneratedId = null
                                            generatedAttach = generatedAttach?.copy(parameters = player.trackSelectionParameters)
                                        }
                                        availableTracks = player.currentTracks
                                    },
                                    onAutomaticApplied = if (page == PlayerMenuPage.AUDIO) {
                                        {
                                            automaticAudioOverride = null
                                            sessionAudioChosen = false
                                            sessionAudioUsesAutomatic = true
                                            automaticAudioEpoch++
                                            rememberTrack(StoredTrackType.AUDIO, VerifiedTrackPreference.Automatic)
                                            availableTracks = player.currentTracks
                                        }
                                    } else {
                                        {
                                            automaticTextOverride = null
                                            sessionSubtitlesChosen = false
                                            sessionSubtitlesUseAutomatic = true
                                            automaticTextEpoch++
                                            rememberTrack(StoredTrackType.SUBTITLES, VerifiedTrackPreference.Automatic)
                                            generatedInteractionEpoch++
                                            pendingGeneratedId = null
                                            generatedAttach = generatedAttach?.copy(parameters = player.trackSelectionParameters)
                                            availableTracks = player.currentTracks
                                        }
                                    },
                                    automaticOverride = if (page == PlayerMenuPage.AUDIO) automaticAudioOverride else automaticTextOverride,
                                    inline = true,
                                    hasAdditionalSubtitleChoices = attachedGenerated.isEmpty() && offeredGenerated.isNotEmpty(),
                                    trackPreferenceActions = {
                                        val audio = page == PlayerMenuPage.AUDIO
                                        DropdownMenuItem(
                                            text = { Text(stringResource(if (audio) R.string.player_audio_language_defaults else R.string.player_subtitle_language_defaults)) },
                                            onClick = { menu = if (audio) PlayerMenuPage.AUDIO_LANGUAGE else PlayerMenuPage.SUBTITLE_LANGUAGE },
                                        )
                                        if (edition != null) {
                                            val type = if (page == PlayerMenuPage.AUDIO) StoredTrackType.AUDIO else StoredTrackType.SUBTITLES
                                            val saved = if (type == StoredTrackType.AUDIO) savedAudio else savedSubtitles
                                            if (saved != null) {
                                                DropdownMenuItem(
                                                    text = { Text(stringResource(R.string.player_track_preference_reset_file)) },
                                                    enabled = !trackPreferenceSaving,
                                                    onClick = {
                                                        if (type == StoredTrackType.AUDIO) sessionAudioChosen = true else sessionSubtitlesChosen = true
                                                        val resetSerial = if (audio) ++latestAudioWrite else ++latestSubtitleWrite
                                                        val write = uiSettings.queueEditionTrackPreference(edition, type, null)
                                                        trackPreferenceSaving = true
                                                        trackPreferenceNotice = null
                                                        scope.launch {
                                                            try {
                                                                val changed = write.await()
                                                                if (changed && resetSerial == (if (audio) latestAudioWrite else latestSubtitleWrite)) {
                                                                    if (audio) savedAudio = null else savedSubtitles = null
                                                                }
                                                                trackPreferenceNotice = if (changed) R.string.player_track_preference_applies_next
                                                                else R.string.player_track_preference_failed
                                                            } finally {
                                                                trackPreferenceSaving = false
                                                            }
                                                        }
                                                    },
                                                )
                                            }
                                            trackPreferenceNotice?.let { notice -> Text(stringResource(notice),
                                                Modifier.padding(horizontal = 8.dp, vertical = 4.dp), style = MaterialTheme.typography.bodySmall) }
                                        }
                                    },
                                    subtitleActions = {
                                        if (attachedGenerated.isEmpty()) offeredGenerated.forEach { option ->
                                            DropdownMenuItem(text = { Text(option.displayName) }, enabled = !loadingGenerated,
                                                onClick = {
                                                    val id = option.stableTrackId
                                                    if (id != null && !loadingGenerated) {
                                                        sessionSubtitlesChosen = true
                                                        loadingGenerated = true
                                                        val request = ++generatedInteractionEpoch
                                                        scope.launch {
                                                            try {
                                                                val verified = generatedSource()
                                                                if (menu != PlayerMenuPage.SUBTITLES ||
                                                                    generatedInteractionEpoch != request
                                                                ) return@launch
                                                                if (verified.any { it.stableTrackId == id }) {
                                                                    generatedAttach = GeneratedCaptionRollback(
                                                                        player.currentPosition.coerceAtLeast(0L),
                                                                        player.playWhenReady, player.trackSelectionParameters,
                                                                    )
                                                                    pendingGeneratedId = id
                                                                    reloadSubtitles(importedSubtitle, verified)
                                                                    menu = null
                                                                    chromeInteractionEpoch++
                                                                } else {
                                                                    offeredGenerated = verified
                                                                    subtitleImportMessage = context.getString(R.string.player_generated_caption_unavailable)
                                                                }
                                                            } finally {
                                                                loadingGenerated = false
                                                            }
                                                        }
                                                    }
                                                })
                                        }
                                        DropdownMenuItem(text = { Text(menuLabels) }, onClick = { menu = PlayerMenuPage.CAPTIONS })
                                        DropdownMenuItem(text = { Text("Import subtitle") },
                                            onClick = {
                                                generatedInteractionEpoch++
                                                pendingGeneratedId = null
                                                importSubtitle.launch(arrayOf("*/*"))
                                            })
                                        if (importedSubtitle != null) DropdownMenuItem(text = { Text("Remove imported subtitle") }, onClick = {
                                            sessionSubtitlesChosen = true
                                            generatedInteractionEpoch++
                                            pendingGeneratedId = null
                                            if (player.isCommandAvailable(Player.COMMAND_SET_TRACK_SELECTION_PARAMETERS)) {
                                                player.trackSelectionParameters = player.trackSelectionParameters.buildUpon()
                                                    .clearOverridesOfType(C.TRACK_TYPE_TEXT)
                                                    .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                                                    .build()
                                            }
                                            removePlayerSubtitle(context, target)
                                            reloadSubtitles(null)
                                            subtitleImportMessage = "Imported subtitle removed."
                                        })
                                        DropdownMenuItem(text = { Text("Open subtitle website") }, onClick = {
                                            try {
                                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.opensubtitles.com/en")))
                                            } catch (_: android.content.ActivityNotFoundException) {
                                                subtitleImportMessage = "A browser is needed to download subtitles."
                                            }
                                        })
                                        subtitleImportMessage?.let { Text(it) }
                                    },
                                )
                                PlayerMenuPage.CAPTIONS -> PlayerCaptionSettingsSheet(
                                    textSize = captionTextSize,
                                    bottomPadding = captionBottomPadding,
                                    onTextSizeChange = { sessionCaptionEdits = sessionCaptionEdits.copy(textSize = it) },
                                    onTextSizeChangeFinished = {},
                                    onBottomPaddingChange = { sessionCaptionEdits = sessionCaptionEdits.copy(bottomPadding = it) },
                                    onBottomPaddingChangeFinished = {},
                                    subtitleDelayMs = captionDelayMs,
                                    onSubtitleDelayChange = {
                                        sessionCaptionEdits = sessionCaptionEdits.copy(delayMs = SubtitleDelayPolicy.normalizeDelayMs(it))
                                    },
                                    onSubtitleDelayChangeFinished = { rememberCaptionDelay(it); chromeInteractionEpoch++ },
                                    onDismiss = ::backInMenu,
                                    inline = true,
                                    style = captionStyle,
                                    onStyleChange = { value ->
                                        PortableCaptionStyle.fromSetting(value)?.let { style ->
                                            sessionCaptionEdits = sessionCaptionEdits.copy(style = style)
                                        }
                                    },
                                    onOpenDefaults = { menu = PlayerMenuPage.CAPTION_DEFAULTS },
                                )
                                PlayerMenuPage.CAPTION_DEFAULTS -> {
                                    fun saveCaptionScope(write: suspend () -> Boolean, onSaved: () -> Unit = {}) {
                                        if (captionDefaultsSaving) return
                                        captionDefaultsSaving = true
                                        captionDefaultsNotice = null
                                        scope.launch {
                                            try {
                                                val saved = write()
                                                if (saved) onSaved()
                                                captionDefaultsNotice = if (saved) R.string.player_framing_saved
                                                    else R.string.player_caption_defaults_failed
                                            } finally {
                                                captionDefaultsSaving = false
                                            }
                                        }
                                    }
                                    val edits = sessionCaptionEdits.readSafe()
                                    val hasEdits = edits != ScopedCaptionAppearance()
                                    Text(
                                        stringResource(if (hasEdits) R.string.player_caption_defaults_merge else R.string.player_caption_defaults_no_edits),
                                        Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                    if (hasEdits) DropdownMenuItem(
                                        text = { Text(stringResource(R.string.player_caption_defaults_save,
                                            stringResource(R.string.player_framing_scope_app))) },
                                        enabled = !captionDefaultsSaving,
                                        onClick = { saveCaptionScope({ PortableBackupRuntime.saveGlobalCaptionDefaults(context, edits) }) },
                                    )
                                    if (verifiedTitle != null) {
                                        val label = stringResource(if (verifiedTitle.isSeries) R.string.player_speed_scope_series else R.string.player_speed_scope_movie)
                                        if (hasEdits) DropdownMenuItem(
                                            text = { Text(stringResource(R.string.player_caption_defaults_save, label)) },
                                            enabled = !captionDefaultsSaving,
                                            onClick = { saveCaptionScope({ uiSettings.saveTitleCaptionAppearance(verifiedTitle, edits) },
                                                { savedTitleCaption = savedTitleCaption.mergeEdited(edits) }) },
                                        )
                                        if (savedTitleCaption != ScopedCaptionAppearance()) DropdownMenuItem(
                                            text = { Text(stringResource(R.string.player_caption_defaults_clear, label)) },
                                            enabled = !captionDefaultsSaving,
                                            onClick = { saveCaptionScope({ uiSettings.saveTitleCaptionAppearance(verifiedTitle, null) },
                                                { savedTitleCaption = ScopedCaptionAppearance() }) },
                                        )
                                    }
                                    if (edition != null) {
                                        val label = stringResource(R.string.player_framing_scope_file)
                                        if (hasEdits) DropdownMenuItem(
                                            text = { Text(stringResource(R.string.player_caption_defaults_save, label)) },
                                            enabled = !captionDefaultsSaving,
                                            onClick = { saveCaptionScope({ uiSettings.saveEditionCaptionAppearance(edition, edits) },
                                                { savedFileCaption = savedFileCaption.mergeEdited(edits) }) },
                                        )
                                        if (savedFileCaption != ScopedCaptionAppearance()) DropdownMenuItem(
                                            text = { Text(stringResource(R.string.player_caption_defaults_clear, label)) },
                                            enabled = !captionDefaultsSaving,
                                            onClick = { saveCaptionScope({ uiSettings.saveEditionCaptionAppearance(edition, null) },
                                                { savedFileCaption = ScopedCaptionAppearance() }) },
                                        )
                                    }
                                    captionDefaultsNotice?.let {
                                        Text(stringResource(it), Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                            style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                        if (menu == null) Box(Modifier.matchParentSize().pointerInput(Unit) {
                            awaitPointerEventScope { while (true) { awaitPointerEvent().changes.forEach { it.consume() } } }
                        })
                    }
                }
            },
        )
    }
}

/** The one application-owned playback presentation. Source adapters provide a
 * video/gesture layer and specialized menu/error contents, not another chrome.
 * Platform-owned surfaces must keep their required controls unobscured. */
@Composable
internal fun PlaybackChromeHost(
    transport: PlaybackController,
    state: PlaybackSnapshot,
    chrome: PlaybackChromeState,
    controlPatches: VideoGlassPatches?,
    menuAnchor: PlayerMenuAnchor = remember { PlayerMenuAnchor() },
    menuProgress: Float = 0f,
    onBottomChromeHeight: (Int) -> Unit = {},
    onClose: () -> Unit,
    onOpenOptions: (() -> Unit)?,
    onOpenAudio: (() -> Unit)?,
    onOpenSpeed: () -> Unit,
    onOpenSubtitles: (() -> Unit)? = null,
    mediaVolume: SystemMediaVolume? = null,
    onLock: () -> Unit,
    onUnlock: () -> Unit,
    onScrubbingChanged: (Boolean) -> Unit,
    onInteraction: () -> Unit,
    onChromePressChanged: (Boolean) -> Unit = {},
    videoContent: @Composable BoxScope.() -> Unit,
    errorContent: @Composable BoxScope.() -> Unit = {},
    menuContent: @Composable BoxScope.() -> Unit = {},
) {
    val orientation = androidx.compose.ui.platform.LocalConfiguration.current.orientation
    Box(Modifier.fillMaxSize().background(Color.Black)
        .singlePlaybackPointer(state.identity, chrome.locked, chrome.menuExpanded, orientation)) {
        videoContent()
        val shade by androidx.compose.animation.core.animateFloatAsState(
            if (state.capabilities.customControls && chrome.visible && !chrome.locked && !chrome.error) .14f else 0f,
            tween(if (chrome.reduceMotion) 0 else 180), label = "playback chrome shade",
        )
        if (shade > 0f) Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = shade)))
        if (state.capabilities.customControls) {
            val locked = chrome.locked
            val playerChromeVisible = chrome.visible
            val playerMenuExpanded = chrome.menuExpanded
            val reduceMotion = chrome.reduceMotion
            val error = chrome.error
            if (locked) IconButton(
                onClick = onUnlock,
                modifier = Modifier.align(Alignment.BottomStart).windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(14.dp).size(48.dp).videoControlGlass(controlPatches, CircleShape)
                    .semantics { contentDescription = "Unlock playback" },
            ) { PlayerGlyphIcon(PlayerGlyph.UNLOCK, null, tint = Color.White) }
            val modalSemantics = if (playerMenuExpanded) Modifier.clearAndSetSemantics {} else Modifier
            val chromeEnter = if (reduceMotion) fadeIn(tween(0)) else fadeIn(tween(190)) + scaleIn(tween(190), initialScale = .94f)
            val chromeExit = if (reduceMotion) fadeOut(tween(0)) else fadeOut(tween(170)) + scaleOut(tween(170), targetScale = .94f)
            AnimatedVisibility(
                visible = playerChromeVisible && !locked,
                modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth().then(modalSemantics)
                    .observePlaybackChromePress(onChromePressChanged),
                enter = chromeEnter, exit = chromeExit,
            ) {
                Row(
                    Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PlayerBackButton(onClick = onClose, patches = controlPatches)
                    Spacer(Modifier.weight(1f))
                    if (mediaVolume != null) PlaybackVolumeControl(mediaVolume, controlPatches, reduceMotion, onInteraction)
                }
            }
            AnimatedVisibility(
                visible = playerChromeVisible && !locked && !error && state.capabilities.playPause,
                modifier = Modifier.align(Alignment.Center).then(modalSemantics)
                    .observePlaybackChromePress(onChromePressChanged),
                enter = chromeEnter, exit = chromeExit,
            ) {
                PlaybackTransportCluster(transport, state, controlPatches, reduceMotion, onInteraction)
            }
            AnimatedVisibility(
                visible = playerChromeVisible && !locked,
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().then(modalSemantics)
                    .observePlaybackChromePress(onChromePressChanged),
                enter = chromeEnter, exit = chromeExit,
            ) {
                BoxWithConstraints(
                    Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.safeDrawing)
                        .onSizeChanged { onBottomChromeHeight(it.height) }
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                ) {
                    val wide = maxWidth >= 480.dp
                    Column {
                        Row(Modifier.fillMaxWidth().padding(bottom = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = onLock, modifier = Modifier.size(44.dp)
                                .liquidPressBounce(reduceMotion = reduceMotion)
                                .videoControlGlass(controlPatches, CircleShape)
                                .semantics { contentDescription = "Lock playback" }) {
                                PlayerGlyphIcon(PlayerGlyph.LOCK, null, size = 18.dp, tint = Color.White)
                            }
                            Spacer(Modifier.weight(1f))
                            if (wide) {
                                if (onOpenSubtitles != null) IconButton(onClick = onOpenSubtitles, modifier = Modifier.size(44.dp)
                                    .liquidPressBounce(reduceMotion = reduceMotion)
                                    .videoControlGlass(controlPatches, CircleShape)
                                    .semantics { contentDescription = "Subtitles" }) {
                                    PlayerGlyphIcon(PlayerGlyph.CAPTIONS, null, size = 18.dp, tint = Color.White)
                                }
                                if (onOpenAudio != null) IconButton(onClick = onOpenAudio, modifier = Modifier.size(44.dp)
                                    .liquidPressBounce(reduceMotion = reduceMotion)
                                    .videoControlGlass(controlPatches, CircleShape)
                                    .semantics { contentDescription = "Audio tracks" }) {
                                    PlayerGlyphIcon(PlayerGlyph.AUDIO, null, size = 18.dp, tint = Color.White)
                                }
                            }
                            Row(Modifier.capturePlayerMenuAnchor(menuAnchor)
                                .then(if (playerMenuExpanded || menuProgress > .12f) Modifier.clearAndSetSemantics {} else Modifier)
                                .graphicsLayer { alpha = if (playerMenuExpanded) 0f else (1f - menuProgress / .12f).coerceIn(0f, 1f) }
                                .videoControlGlass(if (playerMenuExpanded || menuProgress > .12f) null else controlPatches, RoundedCornerShape(50)),
                                verticalAlignment = Alignment.CenterVertically) {
                                if (state.capabilities.speed) TextButton(onClick = onOpenSpeed,
                                    modifier = Modifier.sizeIn(minWidth = 44.dp, minHeight = 44.dp)
                                        .liquidPressBounce(reduceMotion = reduceMotion)
                                        .semantics { contentDescription = "Playback speed" }) {
                                    Text(formatPlayerSpeed(state.speed), color = Color.White)
                                }
                                if (onOpenOptions != null) IconButton(onClick = onOpenOptions,
                                    modifier = Modifier.size(44.dp).liquidPressBounce(reduceMotion = reduceMotion)
                                        .semantics { contentDescription = "Playback options" }) {
                                    PlayerGlyphIcon(PlayerGlyph.MORE, null, size = 18.dp, tint = Color.White)
                                }
                            }
                        }
                        PlayerTransportControls(
                            modifier = Modifier.fillMaxWidth(), transport = transport, state = state,
                            controlsVisible = playerChromeVisible, patches = controlPatches,
                            onScrubbingChanged = onScrubbingChanged,
                        )
                    }
                }
            }
            if (!error && state.playRequested && state.readiness == PlaybackReadiness.BUFFERING) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center).offset(y = 54.dp).size(22.dp),
                    color = Color.White,
                )
            }
            errorContent()
            menuContent()
        }
    }
}

internal data class PlaybackChromeState(
    val visible: Boolean,
    val locked: Boolean,
    val menuExpanded: Boolean,
    val reduceMotion: Boolean,
    val error: Boolean,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlayerTransportControls(
    modifier: Modifier,
    transport: PlaybackController,
    state: PlaybackSnapshot,
    controlsVisible: Boolean,
    patches: VideoGlassPatches?,
    onScrubbingChanged: (Boolean) -> Unit,
) {
    var positionMs by remember(transport) { mutableLongStateOf(state.positionMs) }
    var durationMs by remember(transport) { mutableLongStateOf(state.durationMs ?: 0L) }
    var scrubPositionMs by remember(transport) { mutableLongStateOf(positionMs) }
    var isScrubbing by remember(transport) { mutableStateOf(false) }
    val scrubbingChanged by rememberUpdatedState(onScrubbingChanged)
    DisposableEffect(transport) {
        onDispose { if (isScrubbing) scrubbingChanged(false) }
    }
    LaunchedEffect(transport, controlsVisible, isScrubbing) {
        while (controlsVisible && !isScrubbing) {
            val current = transport.snapshot() ?: break
            positionMs = current.positionMs
            durationMs = current.durationMs ?: 0L
            delay(250)
        }
    }
    val duration = durationMs.coerceAtLeast(0L)
    val seekEnabled = state.capabilities.seek && duration > 0L
    val displayedPositionMs = playbackSliderPositionMs(positionMs, scrubPositionMs, isScrubbing, duration)
    var showTotal by remember(transport) { mutableStateOf(false) }
    val positionLabel = stringResource(R.string.player_position)
    val positionValue = stringResource(
        R.string.player_position_value,
        formatPlaybackTime(displayedPositionMs),
        formatPlaybackTime(duration),
    )
    val seekInteractionSource = remember(transport) { MutableInteractionSource() }
    LaunchedEffect(seekInteractionSource) {
        seekInteractionSource.interactions.collect { interaction ->
            if (interaction is androidx.compose.foundation.interaction.DragInteraction.Cancel && isScrubbing) {
                isScrubbing = false
                scrubbingChanged(false)
            }
        }
    }
    val reduceMotion = LocalReduceMotion.current
    Row(
        modifier.padding(horizontal = 6.dp, vertical = 3.dp)
            .videoControlGlass(patches, prominent = true)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            formatPlaybackTime(displayedPositionMs),
            color = Color.White,
            style = MaterialTheme.typography.labelMedium,
        )
        PlayerScrubBar(
            positionMs = displayedPositionMs,
            durationMs = duration,
            enabled = seekEnabled,
            reduceMotion = reduceMotion,
            contentDescription = positionLabel,
            stateDescription = positionValue,
            onScrub = { target ->
                if (!isScrubbing) onScrubbingChanged(true)
                isScrubbing = true
                scrubPositionMs = target.coerceIn(0L, duration)
            },
            onScrubFinished = { target ->
                val finalPosition = target.coerceIn(0L, duration)
                if (transport.seekTo(finalPosition)) positionMs = finalPosition
                isScrubbing = false
                onScrubbingChanged(false)
            },
            modifier = Modifier.weight(1f).height(44.dp),
        )
        val remaining = (duration - displayedPositionMs).coerceAtLeast(0L)
        Text(
            if (duration <= 0L) "—" else if (showTotal || remaining == 0L) formatPlaybackTime(if (showTotal) duration else 0L)
            else "−" + formatPlaybackTime(remaining),
            Modifier.clickable { showTotal = !showTotal }.padding(4.dp),
            color = Color.White, style = MaterialTheme.typography.labelMedium,
        )
    }
}

@Composable
private fun PlayerScrubBar(
    positionMs: Long,
    durationMs: Long,
    enabled: Boolean,
    reduceMotion: Boolean,
    contentDescription: String,
    stateDescription: String,
    onScrub: (Long) -> Unit,
    onScrubFinished: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    var dragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }
    val latestDuration by rememberUpdatedState(durationMs)
    val latestScrub by rememberUpdatedState(onScrub)
    val latestFinish by rememberUpdatedState(onScrubFinished)
    val liveFraction = if (durationMs > 0L) (positionMs.toFloat() / durationMs).coerceIn(0f, 1f) else 0f
    val shownFraction = if (dragging) dragFraction else liveFraction
    val trackHeight by animateFloatAsState(
        targetValue = if (dragging) 8.5f else 5f,
        animationSpec = if (reduceMotion) tween(0) else spring(dampingRatio = 0.56f, stiffness = 460f),
        label = "scrub track height",
    )
    val thumbScale by animateFloatAsState(
        targetValue = if (dragging) 1.38f else 1f,
        animationSpec = if (reduceMotion) tween(0) else spring(dampingRatio = 0.46f, stiffness = 480f),
        label = "scrub thumb scale",
    )
    Box(
        modifier = modifier
            .semantics {
                this.contentDescription = contentDescription
                this.stateDescription = stateDescription
            }
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val w = size.width.toFloat().coerceAtLeast(1f)
                    val dur = latestDuration
                    if (dur <= 0L) return@awaitEachGesture
                    dragging = true
                    fun update(x: Float): Long {
                        val f = (x / w).coerceIn(0f, 1f)
                        dragFraction = f
                        val target = (f * dur).toLong().coerceIn(0L, dur)
                        latestScrub(target)
                        return target
                    }
                    var lastTarget = update(down.position.x)
                    down.consume()
                    try {
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (!change.pressed) {
                                change.consume()
                                break
                            }
                            lastTarget = update(change.position.x)
                            change.consume()
                        }
                    } finally {
                        dragging = false
                        latestFinish(lastTarget)
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxWidth().height(24.dp)) {
            val h = trackHeight.dp.toPx()
            val y = (size.height - h) / 2f
            val r = h / 2f
            val fillW = (size.width * shownFraction).coerceIn(0f, size.width)
            drawRoundRect(
                color = Color.White.copy(alpha = 0.24f),
                topLeft = Offset(0f, y),
                size = androidx.compose.ui.geometry.Size(size.width, h),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(r, r),
            )
            if (fillW > 0f) {
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.96f),
                    topLeft = Offset(0f, y),
                    size = androidx.compose.ui.geometry.Size(fillW, h),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(r, r),
                )
            }
            val thumbW = (if (dragging) 20.dp else 13.dp).toPx() * thumbScale.coerceAtMost(1.3f)
            val thumbH = (if (dragging) 13.dp else 13.dp).toPx() * thumbScale.coerceAtMost(1.2f)
            val cx = fillW.coerceIn(thumbW / 2f, (size.width - thumbW / 2f).coerceAtLeast(thumbW / 2f))
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(cx - thumbW / 2f, (size.height - thumbH) / 2f),
                size = androidx.compose.ui.geometry.Size(thumbW, thumbH),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(thumbH / 2f, thumbH / 2f),
            )
        }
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
    val reduceMotion = LocalReduceMotion.current
    IconButton(
        onClick = onClick,
        modifier = Modifier.size(44.dp).liquidPressBounce(reduceMotion = reduceMotion)
            .videoControlGlass(patches).semantics { contentDescription = label },
    ) {
        PlayerGlyphIcon(PlayerGlyph.CLOSE, null, size = 18.dp, tint = Color.White)
    }
}


private enum class PlayerMenuPage { MORE, INFO, AUDIO, AUDIO_LANGUAGE, SUBTITLES, SUBTITLE_LANGUAGE, CAPTIONS, CAPTION_DEFAULTS, VIDEO, FRAMING_DEFAULTS, DECODER_RECOVERY, SPEED, SEEK, SEEK_BACK, SEEK_FORWARD, CHAPTERS }

private fun PreferredTrackLanguage.displayName(): String =
    java.util.Locale.forLanguageTag(tag).getDisplayName(java.util.Locale.getDefault())

@Composable
private fun TrackLanguageScopeActions(
    scopeLabel: String,
    savedLabel: String,
    current: PreferredTrackLanguage?,
    saved: PreferredTrackLanguage?,
    saving: Boolean,
    audio: Boolean,
    onSave: () -> Unit,
    onReset: () -> Unit,
) {
    Text(
        stringResource(R.string.player_framing_scope_value, scopeLabel, savedLabel),
        Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        style = MaterialTheme.typography.bodySmall,
    )
    if (current != null && saved != current) DropdownMenuItem(
        text = { Text(stringResource(R.string.player_audio_language_save, current.displayName(), scopeLabel)) },
        enabled = !saving, onClick = onSave,
    )
    if (saved != null) DropdownMenuItem(
        text = { Text(stringResource(if (audio) R.string.player_audio_language_reset else R.string.player_subtitle_language_reset, scopeLabel)) },
        enabled = !saving, onClick = onReset,
    )
}

private fun PlaybackDecoderRecovery.labelRes(): Int = when (this) {
    PlaybackDecoderRecovery.MANUAL -> R.string.player_decoder_recovery_manual
    PlaybackDecoderRecovery.SOFTWARE_ONCE -> R.string.player_decoder_recovery_once
}

@Composable
private fun DecoderRecoveryScopeActions(
    scopeLabel: String,
    saved: PlaybackDecoderRecovery?,
    current: PlaybackDecoderRecovery,
    saving: Boolean,
    onSave: () -> Unit,
    onReset: () -> Unit,
) {
    val value = saved?.let { stringResource(it.labelRes()) } ?: stringResource(R.string.player_framing_inherits)
    Text(stringResource(R.string.player_framing_scope_value, scopeLabel, value),
        Modifier.padding(horizontal = 12.dp, vertical = 6.dp), style = MaterialTheme.typography.bodySmall)
    if (saved != current) DropdownMenuItem(
        text = { Text(stringResource(R.string.player_decoder_recovery_save, scopeLabel)) },
        enabled = !saving, onClick = onSave,
    )
    if (saved != null) DropdownMenuItem(
        text = { Text(stringResource(R.string.player_decoder_recovery_reset, scopeLabel)) },
        enabled = !saving, onClick = onReset,
    )
}

private fun PlaybackFraming.labelRes(): Int = when (this) {
    PlaybackFraming.FIT -> R.string.player_resize_fit
    PlaybackFraming.CROP -> R.string.player_framing_crop
    PlaybackFraming.STRETCH -> R.string.player_framing_stretch
}

@Composable
private fun FramingScopeActions(
    scopeLabel: String,
    saved: PlaybackFraming?,
    current: PlaybackFraming,
    saving: Boolean,
    canReset: Boolean,
    onSave: () -> Unit,
    onReset: () -> Unit,
) {
    val savedLabel = if (saved == null) stringResource(R.string.player_framing_inherits)
        else stringResource(saved.labelRes())
    Text(
        stringResource(R.string.player_framing_scope_value, scopeLabel, savedLabel),
        Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        style = MaterialTheme.typography.bodySmall,
    )
    if (saved != current) DropdownMenuItem(
        text = { Text(stringResource(R.string.player_framing_save, scopeLabel)) },
        enabled = !saving, onClick = onSave,
    )
    if (canReset) DropdownMenuItem(
        text = { Text(stringResource(R.string.player_framing_reset, scopeLabel)) },
        enabled = !saving, onClick = onReset,
    )
}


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
    val menuAnchor = rememberGlasmioMenuAnchorState()
    Box {
        GlasmioMenu(
            expanded = expanded,
            onExpandedChange = onMenuExpandedChange,
            itemCount = PLAYBACK_SPEED_OPTIONS.size,
            menuWidth = 184.dp,
            backdrop = emptyBackdrop(),
            menuAnchorState = menuAnchor,
            anchor = { onClick ->
                TextButton(
                    onClick = onClick,
                    modifier = Modifier.glasmioMenuAnchor(menuAnchor, onClick).semantics { contentDescription = description },
                ) {
                    Text(currentSpeed, color = Color.White)
                }
            },
        ) { _, close ->
            PLAYBACK_SPEED_OPTIONS.forEach { option ->
                val optionLabel = formatPlayerSpeed(option)
                val isSelected = option == speed
                val selectedState = stringResource(R.string.nav_item_selected)
                val unselectedState = stringResource(R.string.nav_item_not_selected)
                GlasmioMenuItem(
                    title = optionLabel,
                    checked = isSelected,
                    onClick = {
                        close()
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

private val PLAYBACK_SPEED_OPTIONS = PlaybackSpeedDefaults.options

@Composable
internal fun Modifier.videoControlGlass(
    patches: VideoGlassPatches?,
    shape: CornerBasedShape = RoundedCornerShape(50),
    tint: Color = Color.White.copy(alpha = .18f),
    prominent: Boolean = false,
    frosted: Boolean = false,
): Modifier {
    val appearance = LocalPlayerAppearance.current
    val accessibleSolid = !LocalLiquidGlassEnabled.current || appearance.reduceBlur
    val fill = when {
        patches != null && frosted -> Color(0x661C1C22)
        patches != null -> tint.copy(
            alpha = (tint.alpha * .40f * appearance.tintScale * appearance[GlassAdjustment.TINT]).coerceIn(0f, .14f),
        )
        accessibleSolid -> Color(0xD91C1C22)
        // Direct surfaces cannot be sampled by this shader. A translucent
        // neutral contrast layer is honest compatibility material, not refraction.
        else -> Color(0xB31C1C22)
    }
    return videoGlassPatch(patches, shape, prominent, frosted).background(fill, shape)
        .border(.75.dp, Color.White.copy(alpha = (.26f * appearance[GlassAdjustment.RIM]).coerceIn(0f, .45f)), shape)
}

/** Window coordinates keep the source aligned when the player has nonzero safe insets. */
internal class PlayerMenuAnchor {
    var bounds by mutableStateOf<androidx.compose.ui.geometry.Rect?>(null)
    var captionExclusion by mutableStateOf<androidx.compose.ui.geometry.Rect?>(null)
}

@Composable
internal fun Modifier.capturePlayerMenuAnchor(anchor: PlayerMenuAnchor): Modifier =
    onGloballyPositioned { if (it.isAttached) anchor.bounds = it.boundsInWindow() }

@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
@Composable
private fun PlayerMenuPanel(
    anchor: PlayerMenuAnchor,
    progress: Float,
    patches: VideoGlassPatches?,
    pageKey: Any,
    bottomClearancePx: Int,
    selectedIndex: Int?,
    content: @Composable ColumnScope.() -> Unit,
) {
    val density = LocalDensity.current
    val configuration = androidx.compose.ui.platform.LocalConfiguration.current
    val reduceMotion = LocalReduceMotion.current
    val scroll = remember(pageKey) { androidx.compose.foundation.ScrollState(0) }
    val p = progress.coerceIn(0f, 1f)
    DisposableEffect(anchor) {
        onDispose { anchor.captionExclusion = null }
    }
    if (p <= 0.01f) {
        LaunchedEffect(anchor) { anchor.captionExclusion = null }
        return
    }
    val marginDp = 12.dp
    val maxWidthDp = 264.dp
    val maxHeightDp = (configuration.screenHeightDp.dp - with(density) { bottomClearancePx.toDp() } - 96.dp)
        .coerceAtLeast(160.dp)
    val anchorBounds = anchor.bounds
    var rootOrigin by remember { mutableStateOf(Offset.Zero) }
    BoxWithConstraints(
        Modifier.fillMaxSize().onGloballyPositioned {
            if (it.isAttached) rootOrigin = it.boundsInWindow().topLeft
        },
    ) {
        val boxWidthPx = constraints.maxWidth
        val boxHeightPx = constraints.maxHeight
        var panelSize by remember { mutableStateOf(androidx.compose.ui.unit.IntSize.Zero) }
        val marginPx = with(density) { marginDp.roundToPx() }
        val bottomPadPx = bottomClearancePx + with(density) { 12.dp.roundToPx() }
        val localRight = anchorBounds?.let { it.right - rootOrigin.x }
        val localTop = anchorBounds?.let { it.top - rootOrigin.y }
        val x = if (localRight != null && panelSize.width > 0) {
            (localRight - panelSize.width).roundToInt()
                .coerceIn(marginPx, (boxWidthPx - panelSize.width - marginPx).coerceAtLeast(marginPx))
        } else (boxWidthPx - panelSize.width - marginPx).coerceAtLeast(marginPx)
        val y = if (localTop != null && panelSize.height > 0) {
            (localTop - panelSize.height - marginPx).roundToInt()
                .coerceIn(marginPx, (boxHeightPx - panelSize.height - bottomPadPx).coerceAtLeast(marginPx))
        } else (boxHeightPx - panelSize.height - bottomPadPx).coerceAtLeast(marginPx)
        val pivotX = if (panelSize.width > 0 && localRight != null) {
            ((localRight - x) / panelSize.width.toFloat()).coerceIn(0.1f, 0.96f)
        } else 0.9f
        val cornerDp = androidx.compose.ui.unit.lerp(42.dp, 26.dp, p)
        val shape = RoundedCornerShape(cornerDp)
        val liftY = (1f - p) * with(density) { 18.dp.toPx() }
        Column(
            modifier = Modifier
                .offset { androidx.compose.ui.unit.IntOffset(x, y) }
                .widthIn(min = 216.dp, max = maxWidthDp)
                .heightIn(max = maxHeightDp)
                .onSizeChanged { panelSize = it }
                .onGloballyPositioned { coords ->
                    if (coords.isAttached) anchor.captionExclusion = coords.boundsInWindow()
                }
                .graphicsLayer {
                    alpha = (p * 1.15f).coerceIn(0f, 1f)
                    transformOrigin = androidx.compose.ui.graphics.TransformOrigin(pivotX, 1f)
                    val sx = 0.62f + 0.38f * p
                    val sy = 0.36f + 0.64f * p
                    scaleX = if (reduceMotion) 1f else sx
                    scaleY = if (reduceMotion) 1f else sy
                    translationY = if (reduceMotion) 0f else liftY
                }
                .then(
                    if (reduceMotion) Modifier
                    else Modifier.animateContentSize(
                        androidx.compose.animation.core.spring(dampingRatio = 0.78f, stiffness = 380f),
                    ),
                )
                .clip(shape)
                .videoControlGlass(patches, shape, frosted = true)
                .verticalScroll(scroll)
                .padding(vertical = 8.dp)
                .semantics {
                    testTagsAsResourceId = true
                    testTag = "player-menu-panel"
                },
            content = content,
        )
    }
}

