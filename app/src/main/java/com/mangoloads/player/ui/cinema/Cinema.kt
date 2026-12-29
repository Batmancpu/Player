package com.mangoloads.player.ui.cinema

import android.net.Uri
import android.graphics.BitmapFactory
import android.os.Build
import android.content.ActivityNotFoundException
import android.content.Intent
import android.util.Log
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import com.mangoloads.player.ui.glass.forSystemPowerSaver
import com.mangoloads.player.ui.glass.rememberSystemPowerSaver
import com.mangoloads.player.ui.glass.forSystemThermalBudget
import com.mangoloads.player.ui.glass.rememberSystemThermalBudget
import com.mangoloads.player.ui.glass.GlassQualityBudget
import com.mangoloads.player.ui.glass.latestGlassDeadlineAdjustment
import com.mangoloads.player.ui.glass.rememberSustainedGlassBudget
import com.mangoloads.player.ui.glass.windowForGlassBudget
import com.mangoloads.player.ui.glass.withSustainedGlassBudget
import com.mangoloads.player.data.backup.ImportedPortableManualMatches
import com.mangoloads.player.data.backup.PortableBackupRuntime
import com.mangoloads.player.data.backup.PortableManualMatch
import com.mangoloads.player.ui.library.TitleWatchProgress
import com.mangoloads.player.ui.library.selectedEdition
import com.mangoloads.player.ui.library.rememberConfirmedMovieEditionGroups
import com.mangoloads.player.ui.library.collapseConfirmedMovieCopies
import com.mangoloads.player.ui.library.WatchPublicIdentity
import com.mangoloads.player.ui.library.PreferredLocalEditionStore
import com.mangoloads.player.ui.library.ConfirmedEditionGroup
import com.mangoloads.player.ui.library.LocalWatchMarks
import com.mangoloads.player.ui.player.WatchEditionIdentity
import com.mangoloads.player.ui.replay.ReplayScreen
import com.mangoloads.player.ui.library.titleWatchProgress
import com.mangoloads.player.ui.library.indexedWatchEdition
import com.mangoloads.player.ui.library.watchedTitlesLast
import com.mangoloads.player.ui.library.AndroidIndexObservationStore
import com.mangoloads.player.ui.library.recentlyIndexedTitles
import com.mangoloads.player.ui.library.resolveSavedManualMatch
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.MutatePriority
import androidx.compose.foundation.gestures.stopScroll
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.zIndex
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil3.compose.AsyncImage
import coil3.request.crossfade
import com.mangoloads.player.ui.glass.*
import com.mangoloads.player.ui.icons.PlayerGlyph
import com.mangoloads.player.ui.icons.PlayerGlyphIcon
import io.github.neoruaa.glasmio.core.LocalGlassAppearance
import io.github.neoruaa.glasmio.glass.GlassEmphasis
import io.github.neoruaa.glasmio.glass.GlasmioBackdropProvider
import io.github.neoruaa.glasmio.glass.glasmioMenuAnchor
import io.github.neoruaa.glasmio.glass.rememberGlasmioMenuAnchorState
import io.github.neoruaa.glasmio.glass.trackBackdropPosition
import io.github.neoruaa.glasmio.glass.render.Backdrop
import io.github.neoruaa.glasmio.glass.render.backdrops.LayerBackdrop
import io.github.neoruaa.glasmio.glass.render.backdrops.emptyBackdrop
import io.github.neoruaa.glasmio.glass.render.backdrops.layerBackdrop
import io.github.neoruaa.glasmio.glass.render.backdrops.rememberLayerBackdrop
import io.github.neoruaa.glasmio.icons.SfIcon
import io.github.neoruaa.glasmio.icons.SfSymbol
import io.github.neoruaa.glasmio.scaffold.GlasmioAdaptiveNavigationScaffold
import io.github.neoruaa.glasmio.scaffold.GlasmioOverscrollHost
import io.github.neoruaa.glasmio.scaffold.glasmioNavigationLayout
import io.github.neoruaa.glasmio.scaffold.rememberGlasmioAdaptiveNavigationState
import io.github.neoruaa.glasmio.scaffold.rememberGlasmioFlingBehavior
import io.github.neoruaa.glasmio.scaffold.rememberGlasmioHeaderScrollEdge
import io.github.neoruaa.glasmio.scaffold.rememberGlasmioHeaderScrollEdgeState
import io.github.neoruaa.glasmio.ui.GlasmioBottomSheet
import io.github.neoruaa.glasmio.ui.GlasmioButton
import io.github.neoruaa.glasmio.ui.GlasmioButtonSize
import io.github.neoruaa.glasmio.ui.GlasmioMenu
import io.github.neoruaa.glasmio.ui.GlasmioMenuItem
import io.github.neoruaa.glasmio.ui.GlasmioSheetToolbarButton
import io.github.neoruaa.glasmio.ui.GlasmioSheetTopToolbar
import io.github.neoruaa.glasmio.ui.LocalGlasmioSheetContentPadding
import io.github.neoruaa.glasmio.ui.rememberGlasmioSheetState
import com.mangoloads.player.ui.library.*
import com.mangoloads.player.ui.library.LocalTrailerSidecar
import com.mangoloads.player.ui.library.SafLocalMediaSource
import com.mangoloads.player.ui.player.LocalTrailerDialog
import com.mangoloads.player.ui.player.OwnedTrailerHero
import com.mangoloads.player.ui.player.trailerHeroViewportReady
import com.mangoloads.player.ui.player.rememberTrailerHeroForeground
import kotlinx.coroutines.CancellationException
import com.mangoloads.player.ui.player.PlaybackResumePoint
import com.mangoloads.player.ui.player.PlaybackLaunchOrigin
import com.mangoloads.player.BuildConfig
import com.mangoloads.player.R
import com.mangoloads.player.ui.privacy.CatalogueCountsSummary
import com.mangoloads.player.ui.privacy.DiagnosticStage
import com.mangoloads.player.ui.privacy.DiagnosticTimeline
import com.mangoloads.player.ui.privacy.PreviewEvidence
import com.mangoloads.player.ui.privacy.captureAppAtoZDiagnostic
import com.mangoloads.player.ui.privacy.copyDiagnosticReport
import com.mangoloads.player.ui.privacy.captureDeviceRuntimeDiagnostic
import com.mangoloads.player.ui.privacy.captureGeneratedCacheDiagnostic
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal val Ink = cinemaCanvasColor(amoled = false)
internal val Panel = Color(0xFF2B2B2D)
internal val Muted = Color(0xFFC2C2C5)
private val Capsule = RoundedCornerShape(50)

private class SearchFieldAnchor {
    var x by mutableIntStateOf(0)
    var y by mutableIntStateOf(0)
    var width by mutableIntStateOf(0)
    var height by mutableIntStateOf(0)
    var floating by mutableFloatStateOf(0f)
    var anchorRootY by mutableIntStateOf(-1)
    var anchorWindowY by mutableIntStateOf(-1)
    var itemOffset by mutableIntStateOf(Int.MIN_VALUE)
    var baselineOffset by mutableIntStateOf(Int.MIN_VALUE)
    var actualRootY by mutableIntStateOf(Int.MIN_VALUE)
    var actualWindowY by mutableIntStateOf(Int.MIN_VALUE)

    fun updateGeometry(position: Offset, windowPosition: Offset, size: IntSize) {
        x = position.x.toInt()
        anchorRootY = position.y.toInt()
        anchorWindowY = windowPosition.y.toInt()
        width = size.width
        height = size.height
    }

    fun updateFromList(restTop: Int, itemOffset: Int, restingItemOffset: Int, topInset: Int) {
        // LazyListItemInfo follows the actual content scroll; global coordinates of
        // sticky/animated children can remain unchanged while the list is moving.
        val contentY = restTop + itemOffset - restingItemOffset
        val pinnedY = contentY.coerceAtLeast(topInset)
        y = pinnedY
        val travel = (restTop - topInset).coerceAtLeast(1)
        floating = ((restTop - pinnedY).toFloat() / travel).coerceIn(0f, 1f)
    }

    fun pin(topInset: Int, restTop: Int) {
        y = topInset
        floating = ((restTop - topInset).toFloat() / (restTop - topInset).coerceAtLeast(1)).coerceIn(0f, 1f)
    }
}
private val LocalPosterBounds = compositionLocalOf<@Composable (String) -> Modifier> { { Modifier } }

internal const val CONTINUE_WATCHING_CAPTURED_FRAME = "player-continue-watching-captured-frame"

@Composable
internal fun Modifier.cinemaPosterBounds(key: String): Modifier = then(LocalPosterBounds.current(key))

@Composable
internal fun Cinema(
    model: LibraryViewModel,
    onPlaybackArtwork: (String, Uri?) -> Unit = { _, _ -> },
    onSelectMediaToPlay: (DiscoveredLocalMedia) -> Unit = model::play,
    onPlaybackOrigin: (String, PlaybackLaunchOrigin?) -> Unit = { _, _ -> },
) {
    val context = LocalContext.current
    val reportScope = rememberCoroutineScope()
    val folderState by model.folder.collectAsState()
    val library by model.session.state.collectAsState()
    val playback by model.playback.collectAsState()
    val snapshot by model.catalogue.collectAsState()
    val resume by model.resumeCatalogue.collectAsState()
    val hidden by model.hiddenLibrary.collectAsState()
    val folder = folderState.folder
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) {
        it?.let { uri -> model.connectFolder(uri.toString()) }
    }
    val launchSurface = libraryLaunchSurface(
        folderState, library, snapshot.tree, snapshot.sourceMedia == library.media, snapshot.titles.isNotEmpty(),
    )
    LaunchedEffect(launchSurface) { DiagnosticTimeline.record(DiagnosticStage.valueOf(launchSurface.name)) }
    if (launchSurface == LibraryLaunchSurface.RESTORING || launchSurface == LibraryLaunchSurface.RETRY) {
        val waiting = launchSurface == LibraryLaunchSurface.RESTORING
        val diagnosticReady by produceState(false, waiting, model) {
            value = false
            if (waiting) {
                delay(launchDiagnosticDelayMs(model.launchStartedElapsedMs, android.os.SystemClock.elapsedRealtime()))
                value = true
            }
        }
        Box(Modifier.fillMaxSize().background(Ink).safeDrawingPadding(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (waiting) ScanIndicator(null) else {
                    Text("The library could not be loaded.", color = Color.White)
                    Button(onClick = { if (folder == null) model.restoreFolder() else model.session.startScan() }) { Text("Retry") }
                }
                if (!waiting || diagnosticReady) TextButton(onClick = {
                    val device = captureDeviceRuntimeDiagnostic(context, BuildConfig.SOURCE_COMMIT, false)
                    val windowInfo = com.mangoloads.player.ui.privacy.captureDiagnosticWindowInfo(context)
                    val uiStore = PlayerUiSettingsStore(context)
                    val rawAppearance = uiStore.appearance()
                    val saverOn = context.getSystemService(android.os.PowerManager::class.java)?.isPowerSaveMode == true
                    val glassOn = PortableBackupRuntime.confirmedGlass.value ?: uiStore.glassEnabled()
                    reportScope.launch {
                        val aToZ = withContext(Dispatchers.IO) {
                            captureAppAtoZDiagnostic(
                                context = context,
                                appearance = rawAppearance.forSystemPowerSaver(saverOn),
                                glassEnabled = glassOn,
                                adaptiveFallback = latestGlassDeadlineAdjustment?.cap == GlassQualityBudget.LIGHT,
                                reduceMotion = false,
                                userAppearance = rawAppearance,
                                systemPowerSaver = saverOn,
                                windowInfo = windowInfo,
                            )
                        }
                        copyDiagnosticReport(context, model.session.scanDiagnostics.report(
                            BuildConfig.VERSION_CODE, Build.VERSION.SDK_INT, device = device,
                            libraryWork = model.session.workAtCopy(), glassDeadline = latestGlassDeadlineAdjustment,
                            aToZ = aToZ,
                        ))
                    }
                }) { Text("Copy diagnostic report") }
            }
        }
        return
    }
    if (folder == null) {
        var showBackup by rememberSaveable { mutableStateOf(false) }
        var showReplay by rememberSaveable { mutableStateOf(false) }
        if (showReplay) {
            ReplayScreen { showReplay = false }
            return
        }
        if (showBackup) {
            BackHandler { showBackup = false }
            val actions = portableBackupActions()
            Column(
                Modifier.fillMaxSize().background(Ink).safeDrawingPadding().verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                TextButton(onClick = { showBackup = false }) { Text(stringResource(R.string.portable_back_to_setup)) }
                PortableBackupSettingsRow(actions)
            }
            return
        }
        Box(Modifier.fillMaxSize().background(Ink).safeDrawingPadding().padding(28.dp), contentAlignment = Alignment.CenterStart) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("brrPlayer", color = Color.White, style = MaterialTheme.typography.displayLarge)
                Text(if (launchSurface == LibraryLaunchSurface.RECONNECT) "Library access was lost. Choose the folder again to reconnect." else "Choose a folder to build your movie and TV library.", color = Muted)
                if (folderState.busy) ScanIndicator("Loading…")
                else Button(onClick = { picker.launch(null) }) { Text("Choose library folder") }
                TextButton(onClick = { showBackup = true }) { Text(stringResource(R.string.portable_backup_title)) }
                TextButton(onClick = { showReplay = true }) { Text("Open Replay") }
                if (folderState.unsupported || folderState.error) Text("This folder is unavailable. Choose a folder on this device.", color = Muted)
            }
        }
        return
    }
    LaunchedEffect(folder.tree, library.media, library.isLoading) {
        if (library.tree == folder.tree && !library.isLoading) model.loadResumePositions(folder.tree, library.media)
    }
    LaunchedEffect(folder.tree, library.isMutating, library.isScanning, library.isRefreshing) {
        if (!library.isMutating && !library.isScanning && !library.isRefreshing) model.refreshHiddenTitles(folder.tree)
    }
    val indexedAdditions by produceState<Pair<String, List<LocalTitle>>?>(null,
        folder.tree, snapshot, library.committedScanRevision, library.isLoading, library.isRefreshing, library.isScanning) {
        val activeTree = folder.tree
        if (snapshot.tree != activeTree || library.tree != activeTree || snapshot.sourceMedia != library.media ||
            library.isLoading || library.isScanning || library.isRefreshing
        ) return@produceState
        val loaded = try {
            AndroidIndexObservationStore.load(context, activeTree)
        } catch (cancelled: kotlinx.coroutines.CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            value = null
            return@produceState
        }
        val additions = withContext(Dispatchers.Default) {
            val work = currentCoroutineContext()
            recentlyIndexedTitles(activeTree, snapshot.titles, loaded) { work.ensureActive() }
        }
        value = activeTree to additions
    }
    val markRevision by model.localWatchMarksRevision.collectAsState()
    val completedRevision by model.watchCompletionRevision.collectAsState()
    val naturalWatchKeys by produceState<Set<WatchEditionIdentity>>(emptySet(), completedRevision, playback.target == null) {
        if (playback.target == null) value = model.loadCompletedWatchEditions().orEmpty()
    }
    val manualWatchKeys by produceState<Pair<String, LocalWatchMarks>?>(null, folder.tree, markRevision) {
        value = folder.tree to model.loadManualWatchMarks(folder.tree)
    }
    val watchProjection by produceState<Pair<String, Map<String, TitleWatchProgress>>?>(null,
        folder.tree, snapshot, library, manualWatchKeys, naturalWatchKeys, playback.target == null) {
        val activeTree = folder.tree
        if (playback.target != null || snapshot.tree != activeTree || library.tree != activeTree ||
            snapshot.sourceMedia != library.media || library.isLoading || library.isScanning ||
            library.isRefreshing || library.isMutating
        ) return@produceState
        val manual = manualWatchKeys?.takeIf { it.first == activeTree }?.second ?: return@produceState
        val natural = naturalWatchKeys
        val resolved = withContext(Dispatchers.Default) {
            val work = currentCoroutineContext()
            snapshot.titles.associate { title ->
                work.ensureActive()
                title.key to titleWatchProgress(activeTree, title, natural, manual)
            }
        }
        currentCoroutineContext().ensureActive()
        value = activeTree to resolved
    }
    val probedMovieEditions = rememberConfirmedMovieEditionGroups(folder.tree, snapshot, library)
    val editionStore = remember(folder.tree) { PreferredLocalEditionStore(context, folder.tree) }
    val editionProjection by key(editionStore, probedMovieEditions) {
        produceState<Pair<List<ConfirmedEditionGroup>, Map<WatchPublicIdentity, String>>?>(null) {
            value = probedMovieEditions to editionStore.load(probedMovieEditions)
        }
    }
    // Do not show a grouped Play button until its remembered choice has been read.
    val confirmedMovieEditions = editionProjection?.first.orEmpty()
    val storedEditions = editionProjection?.second.orEmpty()
    var chosenOverrides by remember(editionStore, confirmedMovieEditions) {
        mutableStateOf(emptyMap<WatchPublicIdentity, String>())
    }
    var heroReady by rememberSaveable(folder.tree) { mutableStateOf(false) }
    var catalogueLaidOut by rememberSaveable(folder.tree) { mutableStateOf(false) }
    var revealed by rememberSaveable(folder.tree) { mutableStateOf(false) }
    val localReady = resume.tree == folder.tree && resume.loaded && manualWatchKeys?.first == folder.tree
    LaunchedEffect(folder.tree, localReady, catalogueLaidOut, heroReady, snapshot.titles.isEmpty()) {
        if (!revealed && localReady && catalogueLaidOut) {
            if (!heroReady && snapshot.titles.isNotEmpty()) delay(700)
            androidx.compose.runtime.withFrameNanos { }
            revealed = true
        }
    }
    val launchReduceMotion = com.mangoloads.player.ui.glass.rememberSystemReduceMotion()
    val launchDiagnostic by produceState(false, folder.tree, revealed) {
        if (!revealed) {
            delay(launchDiagnosticDelayMs(model.launchStartedElapsedMs, android.os.SystemClock.elapsedRealtime()))
            value = true
        } else value = false
    }
    Box(Modifier.fillMaxSize()) {
    Box(Modifier.fillMaxSize().onGloballyPositioned { if (it.size.width > 0 && it.size.height > 0) catalogueLaidOut = true }
        .then(if (!revealed) Modifier.clearAndSetSemantics {} else Modifier)) {
    CinemaLibrary(
        onHeroArtworkReady = { heroReady = true },
        tree = folder.tree,
        movieEditionGroups = confirmedMovieEditions,
        episodeVersionsReady = library.hasCompletedScan && snapshot.enrichmentRevision(library) != null,
        onPrepareOpening = model::prepareVerifiedOpening,
        chosenEditions = storedEditions + chosenOverrides,
        onChooseEdition = { group, video ->
            val token = editionStore.save(group, video)
            if (token != null) chosenOverrides = chosenOverrides + (group.identity to token)
            token != null
        },
        folderName = folder.label,
        titles = snapshot.takeIf { it.tree == folder.tree }?.titles.orEmpty(),
        loading = folderState.busy || library.isLoading || library.isScanning ||
            library.tree != folder.tree || snapshot.tree != folder.tree ||
            (snapshot.titles.isEmpty() && snapshot.sourceMedia != library.media),
        refreshBusy = library.isLoading || library.isScanning || library.isMutating,
        artworkRevision = library.committedScanRevision,
        scanFailed = library.hasError,
        resume = resume.takeIf { it.tree == folder.tree }?.positions.orEmpty(),
        loadResumeFrames = !playback.loading && playback.target == null,
        recentlyAdded = indexedAdditions?.takeIf { it.first == folder.tree }?.second.orEmpty(),
        watchProgress = watchProjection?.takeIf { it.first == folder.tree }?.second.orEmpty(),
        onMarkTitleWatched = { title, watched -> model.markTitleWatched(folder.tree, title, watched) },
        hiddenContinue = manualWatchKeys?.takeIf { it.first == folder.tree }?.second?.hiddenContinue.orEmpty(),
        continueVisibilityReady = manualWatchKeys?.first == folder.tree,
        onRemoveContinue = { media -> model.hideContinueWatching(folder.tree, media) },
        manageGeneratedCache = true,
        hidden = hidden.takeIf { it.tree == folder.tree }?.titles.orEmpty(),
        hiddenLoading = hidden.tree != folder.tree || hidden.isLoading,
        hiddenFailed = hidden.tree == folder.tree && hidden.hasError,
        onRetryHidden = { model.refreshHiddenTitles(folder.tree) },
        onPlay = {
            onPlaybackOrigin(it.documentId, null)
            onPlaybackArtwork(it.documentId, null)
            model.play(it)
        },
        onPlayWithArtwork = { media, artwork ->
            onPlaybackOrigin(media.documentId, null)
            onPlaybackArtwork(media.documentId, artwork)
            onSelectMediaToPlay(media)
        },
        onPlayFromControl = { media, artwork, origin ->
            onPlaybackOrigin(media.documentId, origin)
            onPlaybackArtwork(media.documentId, artwork)
            onSelectMediaToPlay(media)
        },
        onScan = model.session::startScan,
        indexedMedia = library.media,
        onChooseFolder = { picker.launch(Uri.parse(folder.tree)) },
        onForget = model::forgetFolder,
        onHide = model::hideTitle,
        onRestore = model::restoreTitle,
        onCopyDiagnostics = { reduced ->
            val device = captureDeviceRuntimeDiagnostic(context, BuildConfig.SOURCE_COMMIT, reduced)
            val windowInfo = com.mangoloads.player.ui.privacy.captureDiagnosticWindowInfo(context)
            val work = model.session.workAtCopy()
            val uiStore = PlayerUiSettingsStore(context)
            val rawAppearance = uiStore.appearance()
            val cfg = context.resources.configuration
            val navLabel = when {
                cfg.screenWidthDp > cfg.screenHeightDp && cfg.screenHeightDp in 1 until 600 -> "BottomBar-Horizontal"
                cfg.screenWidthDp > cfg.screenHeightDp && cfg.screenHeightDp > 0 -> "TopTabs"
                else -> "BottomBar-Portrait"
            }
            val counts = CatalogueCountsSummary(
                totalTitles = snapshot.titles.size,
                movies = snapshot.titles.count { !it.isSeries },
                series = snapshot.titles.count { it.isSeries },
                episodes = snapshot.titles.filter { it.isSeries }.sumOf { it.files.size },
                hiddenTitles = hidden.titles.size,
                resumePoints = resume.positions.size,
            )
            val saverOn = context.getSystemService(android.os.PowerManager::class.java)?.isPowerSaveMode == true
            val effective = rawAppearance.forSystemPowerSaver(saverOn)
            val glassOn = PortableBackupRuntime.confirmedGlass.value ?: uiStore.glassEnabled()
            val adaptiveFallback = latestGlassDeadlineAdjustment?.cap == GlassQualityBudget.LIGHT
            reportScope.launch {
                val cache = withTimeoutOrNull(900L) { captureGeneratedCacheDiagnostic(context, folder.tree) }
                val aToZ = withContext(Dispatchers.IO) {
                    captureAppAtoZDiagnostic(
                        context = context,
                        appearance = effective,
                        glassEnabled = glassOn,
                        adaptiveFallback = adaptiveFallback,
                        reduceMotion = reduced,
                        navigationLayout = navLabel,
                        catalogueCounts = counts,
                        userAppearance = rawAppearance,
                        systemPowerSaver = saverOn,
                        windowInfo = windowInfo,
                    )
                }
                copyDiagnosticReport(context, model.session.scanDiagnostics.report(
                    BuildConfig.VERSION_CODE, Build.VERSION.SDK_INT, device = device, cache = cache, libraryWork = work,
                    glassDeadline = latestGlassDeadlineAdjustment, aToZ = aToZ,
                ))
            }
        },
    )
    }
    androidx.compose.animation.AnimatedVisibility(
        visible = !revealed,
        enter = androidx.compose.animation.EnterTransition.None,
        exit = androidx.compose.animation.fadeOut(tween(if (launchReduceMotion) 0 else 180)),
        modifier = Modifier.fillMaxSize().zIndex(10f),
    ) {
        Box(Modifier.fillMaxSize().background(Ink).safeDrawingPadding()
            .pointerInput(Unit) { awaitPointerEventScope { while (true) awaitPointerEvent().changes.forEach { it.consume() } } }
            .semantics { contentDescription = "Restoring library" }, contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                ScanIndicator(null)
                if (launchDiagnostic) TextButton(onClick = {
                    val device = captureDeviceRuntimeDiagnostic(context, BuildConfig.SOURCE_COMMIT, launchReduceMotion)
                    val windowInfo = com.mangoloads.player.ui.privacy.captureDiagnosticWindowInfo(context)
                    val uiStore = PlayerUiSettingsStore(context)
                    val rawAppearance = uiStore.appearance()
                    val saverOn = context.getSystemService(android.os.PowerManager::class.java)?.isPowerSaveMode == true
                    val glassOn = PortableBackupRuntime.confirmedGlass.value ?: uiStore.glassEnabled()
                    reportScope.launch {
                        val aToZ = withContext(Dispatchers.IO) {
                            captureAppAtoZDiagnostic(
                                context = context,
                                appearance = rawAppearance.forSystemPowerSaver(saverOn),
                                glassEnabled = glassOn,
                                adaptiveFallback = latestGlassDeadlineAdjustment?.cap == GlassQualityBudget.LIGHT,
                                reduceMotion = launchReduceMotion,
                                userAppearance = rawAppearance,
                                systemPowerSaver = saverOn,
                                windowInfo = windowInfo,
                            )
                        }
                        copyDiagnosticReport(context, model.session.scanDiagnostics.report(
                            BuildConfig.VERSION_CODE, Build.VERSION.SDK_INT, device = device,
                            libraryWork = model.session.workAtCopy(), glassDeadline = latestGlassDeadlineAdjustment,
                            aToZ = aToZ,
                        ))
                    }
                }) { Text("Copy diagnostic report") }
            }
        }
    }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
internal fun CinemaLibrary(
    tree: String,
    folderName: String,
    titles: List<LocalTitle>,
    loading: Boolean = false,
    scanFailed: Boolean = false,
    resume: Map<String, PlaybackResumePoint> = emptyMap(),
    hidden: List<LocalTitle> = emptyList(),
    onPlay: (DiscoveredLocalMedia) -> Unit,
    onScan: () -> Unit = {},
    indexedMedia: List<DiscoveredLocalMedia> = emptyList(),
    onChooseFolder: () -> Unit = {},
    onForget: () -> Unit = {},
    onHide: (LocalTitle) -> Unit = {},
    onRestore: (LocalTitle) -> Unit = {},
    onPlayWithArtwork: (DiscoveredLocalMedia, Uri?) -> Unit = { media, _ -> onPlay(media) },
    onPlayFromControl: (DiscoveredLocalMedia, Uri?, PlaybackLaunchOrigin?) -> Unit = { media, artwork, _ -> onPlayWithArtwork(media, artwork) },
    hiddenLoading: Boolean = false,
    hiddenFailed: Boolean = false,
    onRetryHidden: () -> Unit = {},
    onCopyDiagnostics: ((Boolean) -> Unit)? = null,
    loadResumeFrames: Boolean = false,
    manageGeneratedCache: Boolean = false,
    catalogueFetch: (String) -> org.json.JSONObject = ProductionFetch,
    recentlyAdded: List<LocalTitle> = emptyList(),
    watchProgress: Map<String, TitleWatchProgress> = emptyMap(),
    onMarkTitleWatched: ((LocalTitle, Boolean) -> Unit)? = null,
    hiddenContinue: Set<String> = emptySet(),
    continueVisibilityReady: Boolean = true,
    onRemoveContinue: ((DiscoveredLocalMedia) -> Unit)? = null,
    movieEditionGroups: List<ConfirmedEditionGroup> = emptyList(),
    episodeVersionsReady: Boolean = false,
    chosenEditions: Map<WatchPublicIdentity, String> = emptyMap(),
    onChooseEdition: (suspend (ConfirmedEditionGroup, DiscoveredLocalMedia) -> Boolean)? = null,
    onPrepareOpening: (suspend (String, DiscoveredLocalMedia) -> Unit)? = null,
    refreshBusy: Boolean = loading,
    artworkRevision: Long = 0,
    onHeroArtworkReady: () -> Unit = {},
) {
    val context = LocalContext.current
    val imdbSnapshot = rememberImdbRatings(tree, titles)
    val resolver = remember(context, tree, artworkRevision) { LocalArtworkResolver.create(context, tree) }
    val settingsStore = remember(context) { PlayerUiSettingsStore(context) }
    val scopedContinueResume by produceState<Pair<String, Map<String, PlaybackResumePoint>>?>(null,
        tree, titles, resume, hiddenContinue, continueVisibilityReady) {
        if (!continueVisibilityReady) return@produceState
        val visible = if (hiddenContinue.isEmpty() || resume.isEmpty()) resume else withContext(Dispatchers.Default) {
            val work = currentCoroutineContext()
            val hiddenIds = HashSet<String>()
            for (title in titles) for (file in title.files) {
                work.ensureActive()
                val token = if (file.documentId in resume) indexedWatchEdition(tree, file)?.cacheBindingToken() else null
                if (token != null && token in hiddenContinue) hiddenIds += file.documentId
            }
            resume.filterKeys { it !in hiddenIds }
        }
        value = tree to visible
    }
    val visibleContinueResume = scopedContinueResume?.takeIf { it.first == tree }?.second.orEmpty()
    val watchedKeys = remember(watchProgress) {
        watchProgress.filterValues(TitleWatchProgress::allWatched).keys
    }
    var appearance by remember { mutableStateOf(settingsStore.appearance()) }
    val pageInk = cinemaCanvasColor(appearance.amoledBackgrounds)
    var showFiles by rememberSaveable(tree) { mutableStateOf(false) }
    var returnToFiles by rememberSaveable(tree) { mutableStateOf(false) }
    var appearanceSettings by rememberSaveable { mutableStateOf(false) }
    var glassSettingsSection by rememberSaveable { mutableStateOf("root") }
    val backupActions = portableBackupActions(tree)
    val initialGlass = remember(settingsStore) { settingsStore.glassEnabled() }
    val confirmedGlass by PortableBackupRuntime.confirmedGlass.collectAsState()
    val glass = confirmedGlass ?: initialGlass
    var tab by rememberSaveable(tree) { mutableStateOf(CinemaTab.HOME) }
    var query by rememberSaveable(tree) { mutableStateOf("") }
    var selection by rememberSaveable(tree) { mutableStateOf<String?>(null) }
    var settings by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(settings) { if (!settings) glassSettingsSection = "root" }
    var profileMenu by remember(tree) { mutableStateOf<ProfileMenuRequest?>(null) }
    var replayOpen by rememberSaveable { mutableStateOf(false) }
    val title = titles.firstOrNull { it.key == selection }
    val groupsByPoster = remember(movieEditionGroups) {
        movieEditionGroups.associateBy { it.representativeTitle.key }
    }
    val selectedMovies = remember(tree, groupsByPoster, chosenEditions) {
        groupsByPoster.mapValues { (_, group) -> selectedEdition(tree, group, chosenEditions[group.identity]) }
    }
    val visibleWatchedKeys = remember(watchedKeys, groupsByPoster) {
        watchedKeys.toMutableSet().apply {
            for ((key, group) in groupsByPoster) {
                if (!group.copies.all { "file:${it.documentId}" in watchedKeys }) remove(key)
            }
        }
    }
    val profile = rememberCinemaProfile()
    val catalogueGenres = rememberCatalogueGenres(tree, titles)
    val density = LocalDensity.current
    val imeHeight = WindowInsets.ime.getBottom(density)
    val ime = imeHeight > 0
    var recentSearches by rememberSaveable(tree) { mutableStateOf(arrayListOf<String>()) }
    var genre by rememberSaveable(tree) { mutableStateOf<String?>(null) }
    var searchAutoFocus by remember(tree) { mutableStateOf(false) }
    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current
    var searchImeWasVisible by remember(tree) { mutableStateOf(false) }
    LaunchedEffect(ime, tab) {
        if (tab != CinemaTab.SEARCH) {
            searchImeWasVisible = false
        } else if (ime) {
            searchImeWasVisible = true
            searchAutoFocus = false
        } else if (searchImeWasVisible) {
            searchImeWasVisible = false
            searchAutoFocus = false
            focusManager.clearFocus(force = true)
        }
    }
    val searchFieldAnchor = remember(tree) { SearchFieldAnchor() }
    var searchRestingTop by remember(tree) { mutableIntStateOf(-1) }
    var searchRestingWidth by remember(tree) { mutableIntStateOf(-1) }
    var searchRestingItemOffset by remember(tree) { mutableIntStateOf(Int.MIN_VALUE) }
    var searchListRootTop by remember(tree) { mutableIntStateOf(-1) }
    var searchListWindowTop by remember(tree) { mutableIntStateOf(-1) }
    var history by rememberSaveable(tree) { mutableStateOf(arrayListOf<String>()) }
    // A query revision never clears the last accepted rows. A new tree gets a
    // fresh holder immediately, and obsolete work is cancelled by LaunchedEffect.
    var searchProjection by remember(tree) { mutableStateOf<CinemaSearchProjection?>(null) }
    LaunchedEffect(tree, titles, query) {
        val input = query.trim()
        val rows = if (input.isEmpty()) titles else withContext(Dispatchers.Default) {
            val work = currentCoroutineContext()
            findCinemaTitles(titles, input) { work.ensureActive() }
        }
        currentCoroutineContext().ensureActive()
        val oldKeys = searchProjection?.rows.orEmpty().mapTo(HashSet()) { it.key }
        val newKeys = rows.mapTo(HashSet()) { it.key }
        DiagnosticTimeline.record(DiagnosticStage.SEARCH_COMMITTED,
            (oldKeys intersect newKeys).size, (newKeys - oldKeys).size, (oldKeys - newKeys).size)
        searchProjection = CinemaSearchProjection(input, titles, rows)
    }
    val localMatches = remember(searchProjection, titles) { retainedSearchRows(searchProjection, titles) }
    val searchReady = query.isBlank() || searchProjection?.isCurrent(query, titles) == true
    val route = CinemaRoute(tab, title?.key, showFiles, false, false)
    var posterLinks by rememberSaveable(tree, stateSaver = listSaver<PosterLinkStack, String>(
        save = { it.saveFields() }, restore = { PosterLinkStack.restoreFields(it) },
    )) { mutableStateOf(PosterLinkStack()) }
    var activePosterLink by remember(tree) { mutableStateOf<PosterLink?>(null) }
    fun openTitle(item: LocalTitle, slot: String) {
        if (tab == CinemaTab.SEARCH && (!searchReady || titles.none { it.key == item.key })) return
        if (tab == CinemaTab.SEARCH) {
            searchAutoFocus = false
            focusManager.clearFocus(force = true)
        }
        val link = PosterLink("$slot:${item.key}", route, route.copy(title = item.key, files = false))
        if (route.title == null) {
            history = arrayListOf()
            returnToFiles = false
        }
        posterLinks = posterLinks.push(link)
        activePosterLink = link
        selection = item.key
    }
    val returnFromTitle = {
        val parentTitle = history.lastOrNull()
        val parent = route.copy(title = parentTitle, files = parentTitle == null && returnToFiles)
        val (remaining, link) = posterLinks.pop(route, parent)
        posterLinks = remaining
        activePosterLink = link
        selection = parentTitle
        history = ArrayList(history.dropLast(1))
        if (selection == null && returnToFiles) {
            showFiles = true
            returnToFiles = false
        }
    }
    val screenStates = rememberSaveableStateHolder()
    val backdrop = key(title?.key ?: tab.name) { rememberLayerBackdrop() }
    // Cinema exclusively uses the authoritative LazyListState observer below.
    val dockScroll = rememberCinemaDockScrollState(initialIsInline = false)
    val collapsePx = with(density) { 28.dp.toPx() }
    val catalogueDirection = remember(route, collapsePx) { CinemaDockDirection(collapsePx) }
    // Retain the established minimum clearance, including larger system nav insets.
    val navigationBottom = WindowInsets.navigationBars.getBottom(density)
    val dockClearance = maxOf(108.dp, with(density) { navigationBottom.toDp() } + 92.dp)
    val systemReduceMotion = rememberSystemReduceMotion()
    val reduceMotion = systemReduceMotion || appearance.reduceMotion
    val chooseTab: (CinemaTab) -> Unit = { destination ->
        selection = null
        activePosterLink = null
        posterLinks = PosterLinkStack()
        history = arrayListOf()
        returnToFiles = false
        showFiles = false
        searchAutoFocus = destination == CinemaTab.SEARCH
        tab = destination
    }
    val saver = rememberSystemPowerSaver()
    val thermal = rememberSystemThermalBudget()
    val allowOptionalVisualWork = !replayOpen && !saver && !thermal.deferOptionalWork
    val windowBudget = rememberSustainedGlassBudget(
        window = remember(context) { context.windowForGlassBudget() },
        lifecycle = LocalLifecycleOwner.current.lifecycle,
        requested = glass && isGlassSupported() && !appearance.reduceBlur && allowOptionalVisualWork &&
            appearance.qualityBudget != GlassQualityBudget.LIGHT,
    )
    val appliedWindowBudget = com.mangoloads.player.ui.glass.LocalGlassBudgetOverride.current ?: windowBudget
    val effectiveAppearance = remember(appearance, saver, thermal, appliedWindowBudget) {
        appearance.forSystemPowerSaver(saver).forSystemThermalBudget(thermal)
            .withSustainedGlassBudget(appliedWindowBudget)
    }
    // Retain the readable fallback during sustained runtime stalls.
    val adaptiveFallback = appliedWindowBudget == com.mangoloads.player.ui.glass.GlassQualityBudget.LIGHT
    val capture = glass && isGlassSupported() && !effectiveAppearance.reduceBlur && !adaptiveFallback
    val homeScroll = rememberLazyListState()
    val movieScroll = rememberLazyListState()
    val showScroll = rememberLazyListState()
    val searchScroll = rememberLazyListState()
    var restoringSearchScroll by remember(searchScroll) {
        mutableStateOf(query.isNotBlank() && (searchScroll.firstVisibleItemIndex > 0 || searchScroll.firstVisibleItemScrollOffset > 0))
    }
    LaunchedEffect(localMatches) {
        if (localMatches != null) restoringSearchScroll = false
    }
    val browseScroll = when (tab) {
        CinemaTab.HOME -> homeScroll
        CinemaTab.MOVIES -> movieScroll
        CinemaTab.SHOWS -> showScroll
        CinemaTab.SEARCH -> searchScroll
    }
    val activationScope = rememberCoroutineScope()
    var homeActivation by remember(tree) { mutableStateOf(HomeActivationState()) }
    var explicitDockTab by remember(tree) { mutableStateOf<CinemaTab?>(null) }
    var topReturn by remember(tree) { mutableStateOf<kotlinx.coroutines.Job?>(null) }
    val homeAvailable = tab == CinemaTab.HOME && title == null && !settings && profileMenu == null && !showFiles
    fun cancelHomeActivation() {
        homeActivation = HomeActivationState()
        topReturn?.cancel()
        topReturn = null
    }
    LaunchedEffect(tree, tab, title?.key, settings, showFiles) {
        if (!homeAvailable) {
            cancelHomeActivation()
            if (explicitDockTab != tab || title != null || settings || showFiles) explicitDockTab = null
        }
    }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle, tree) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_STOP) {
                cancelHomeActivation()
                explicitDockTab = null
            }
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer); topReturn?.cancel() }
    }
    val activateDock: (CinemaTab, Boolean) -> Unit = { destination, renderedCompact ->
        val now = android.os.SystemClock.uptimeMillis()
        val compactAction = renderedCompact && explicitDockTab != tab
        if (destination != tab || title != null || showFiles) {
            cancelHomeActivation()
            if (destination == tab && compactAction) {
                explicitDockTab = tab
                catalogueDirection.reset()
                dockScroll.expand()
            } else {
                explicitDockTab = destination.takeIf { it == CinemaTab.HOME }
                catalogueDirection.reset()
                if (destination == CinemaTab.HOME) dockScroll.expand()
                chooseTab(destination)
                if (destination == CinemaTab.HOME && homeScroll.isAtDockTop() && !refreshBusy)
                    homeActivation = HomeActivationState.armAfterStep(now)
            }
        } else if (destination == CinemaTab.HOME) {
            val (command, next) = homeActivation.activate(
                compactAction, homeScroll.isAtDockTop() && !homeScroll.isScrollInProgress,
                topReturn?.isActive == true, refreshBusy, now,
                android.view.ViewConfiguration.getDoubleTapTimeout().toLong(),
            )
            homeActivation = next
            when (command) {
                HomeActivationAction.EXPAND -> {
                    explicitDockTab = tab
                    catalogueDirection.reset()
                    dockScroll.expand()
                    activationScope.launch { homeScroll.stopScroll(MutatePriority.PreventUserInput) }
                }
                HomeActivationAction.RETURN_TO_TOP -> {
                    explicitDockTab = tab
                    catalogueDirection.reset()
                    dockScroll.expand()
                    val finishing = topReturn?.isActive == true
                    topReturn?.cancel()
                    topReturn = activationScope.launch {
                        if (reduceMotion || finishing) homeScroll.scrollToItem(0) else homeScroll.animateScrollToItem(0)
                        if (homeScroll.isAtDockTop()) homeActivation =
                            HomeActivationState.armAfterStep(android.os.SystemClock.uptimeMillis())
                    }
                }
                HomeActivationAction.REFRESH -> onScan()
                HomeActivationAction.ARM, HomeActivationAction.NONE -> Unit
            }
        } else if (compactAction) {
            explicitDockTab = tab
            catalogueDirection.reset()
            dockScroll.expand()
            activationScope.launch { browseScroll.stopScroll(MutatePriority.PreventUserInput) }
        }
    }
    val searchTopInset = WindowInsets.statusBars.getTop(density)
    LaunchedEffect(tab, searchScroll, searchTopInset) {
        if (tab != CinemaTab.SEARCH) return@LaunchedEffect
        // LazyListState.layoutInfo changes on every measure/scroll. Collect it as a
        // snapshot stream so overlay placement follows the measured item offset,
        // instead of relying on a composition key to relay layout-phase updates.
        snapshotFlow {
            val itemOffset = searchScroll.layoutInfo.visibleItemsInfo
                .firstOrNull { it.key == "search-field-anchor" }?.offset
            Triple(itemOffset, searchRestingTop, searchFieldAnchor.width)
        }.collect { (itemOffset, restingTop, anchorWidth) ->
            if (restingTop < 0 || anchorWidth <= 0) return@collect
            searchFieldAnchor.itemOffset = itemOffset ?: Int.MIN_VALUE
            if (itemOffset == null) {
                searchFieldAnchor.baselineOffset = searchRestingItemOffset
                if (searchRestingItemOffset != Int.MIN_VALUE) {
                    searchFieldAnchor.pin(searchTopInset, restingTop)
                }
            } else {
                if (searchRestingItemOffset == Int.MIN_VALUE) {
                    searchRestingItemOffset = itemOffset
                }
                searchFieldAnchor.baselineOffset = searchRestingItemOffset
                searchFieldAnchor.updateFromList(restingTop, itemOffset, searchRestingItemOffset, searchTopInset)
            }
            if (BuildConfig.DEBUG) Log.i(
                "G21Search",
                "offset=$itemOffset baseline=${searchRestingItemOffset} restRootY=$restingTop " +
                    "listRootY=$searchListRootTop listWindowY=$searchListWindowTop " +
                    "anchorRootY=${searchFieldAnchor.anchorRootY} anchorWindowY=${searchFieldAnchor.anchorWindowY} " +
                    "targetX=${searchFieldAnchor.x} targetY=${searchFieldAnchor.y} " +
                    "overlayWidth=${searchFieldAnchor.width} overlayHeight=${searchFieldAnchor.height} " +
                    "statusInset=$searchTopInset",
            )
        }
    }
    if (replayOpen) {
        ReplayScreen { replayOpen = false }
        return
    }
    BackHandler(title != null || settings || showFiles || tab != CinemaTab.HOME) {
        when {
            appearanceSettings -> appearanceSettings = false
            settings -> settings = false
            title != null -> returnFromTitle()
            showFiles -> showFiles = false
            else -> chooseTab(CinemaTab.HOME)
        }
    }

    val browseEdgeProgress = rememberGlasmioHeaderScrollEdgeState(browseScroll, distance = 80.dp)
    val adaptiveNavState = rememberGlasmioAdaptiveNavigationState()
    val diagnosticAction: (() -> Unit)? = onCopyDiagnostics?.let { copy -> { copy(reduceMotion) } }
    fun openSettings() {
        settings = true
    }
    CompositionLocalProvider(
        LocalImdbSnapshot provides imdbSnapshot,
        LocalProfileDiagnostics provides diagnosticAction,
        LocalProfileMenu provides ProfileMenuController(profileMenu?.token) { request ->
            if (profileMenu == null && !settings) profileMenu = request
        },
        LocalCatalogueArtworkRevision provides artworkRevision,
        LocalHeroArtworkContinuity provides remember(tree) { HeroArtworkContinuity() },
        LocalContentColor provides Color.White,
        LocalLiquidGlassEnabled provides glass,
        LocalReduceMotion provides reduceMotion,
        LocalPlayerAppearance provides effectiveAppearance,
        LocalReduceDynamicBlur provides (effectiveAppearance.reduceBlur || adaptiveFallback),
        LocalGlassAppearance provides effectiveAppearance.toGlasmioAppearance(
            glassEnabled = glass,
            reduceBlurOverride = adaptiveFallback,
        ),
    ) {
        GlasmioBackdropProvider(backdrop = backdrop) {
        GlasmioAdaptiveNavigationScaffold(
            state = adaptiveNavState,
            sidebar = {},
            layout = glasmioNavigationLayout(),
            sidebarEnabled = false,
            contentBackdrop = null,
        ) {
        Box(Modifier.fillMaxSize().background(pageInk)) {
        Box(Modifier.fillMaxSize().background(pageInk)
                .then(if (settings) Modifier.clearAndSetSemantics {} else Modifier).semantics { paneTitle = "Library" }) {
            Box(Modifier.fillMaxSize().background(pageInk)
                .then(if (profileMenu != null) Modifier.clearAndSetSemantics {} else Modifier)) {
            SharedTransitionLayout(Modifier.fillMaxSize()
                .then(if (profileMenu != null) Modifier.clearAndSetSemantics {} else Modifier)) {
                AnimatedContent(route, transitionSpec = {
                    val link = activePosterLink
                    val animate = !reduceMotion && link?.connects(initialState, targetState) == true
                    val detailFallback = !reduceMotion && initialState.title != targetState.title
                    when {
                        // Keep text and actions from both pages from ghosting through one another.
                        // The registered, independently animated artwork stays in the shared overlay.
                        animate -> fadeIn(tween(durationMillis = 150, delayMillis = 105)) togetherWith
                            fadeOut(tween(durationMillis = 95))
                        detailFallback || initialState.tab != targetState.tab -> fadeIn(tween(160)) togetherWith fadeOut(tween(160))
                        else -> EnterTransition.None togetherWith ExitTransition.None
                    }
                }, contentKey = { it.sceneKey }, label = "Cinema route") { displayedRoute ->
                    val visibility = this
                    val current = displayedRoute == route
                    val displayTitle = titles.firstOrNull { it.key == displayedRoute.title }
                    val tab = displayedRoute.tab
                    val showingSettings = displayedRoute.settings
                    val showingFiles = displayedRoute.files
                    val showingAppearance = displayedRoute.appearance
                    val title = displayTitle
                    // AnimatedContent can keep a previous Details page composed while the active
                    // route has already returned to browse. Resolve actions from this scene.
                    val titleForActions = title?.let { routeTitle ->
                        selectedMovies[routeTitle.key]?.let { selected ->
                            titles.firstOrNull { it.key == "file:${selected.documentId}" }
                        } ?: routeTitle
                    }
                    val relatedTitles = remember(titles, movieEditionGroups, title, titleForActions) {
                        if (title == null) emptyList() else collapseConfirmedMovieCopies(titles, movieEditionGroups).filter {
                            it.key != title.key && it.key != titleForActions?.key
                        }
                    }
                    val browseScroll = when (tab) {
                        CinemaTab.HOME -> homeScroll
                        CinemaTab.MOVIES -> movieScroll
                        CinemaTab.SHOWS -> showScroll
                        CinemaTab.SEARCH -> searchScroll
                    }
                    val capture = capture && current
                    val link = activePosterLink.takeUnless { reduceMotion }
                    val sharedPoster: @Composable (String) -> Modifier = { key ->
                        // Keep each displayed source anchor registered at its real measured position.
                        // Attaching only on the tap registered origin (0,0) in the first overlay frame.
                        val anchor = if (reduceMotion) null else posterTransitionAnchor(displayedRoute, key, link)
                        if (anchor != null) Modifier.sharedBounds(
                            rememberSharedContentState(anchor),
                            animatedVisibilityScope = visibility,
                            resizeMode = androidx.compose.animation.SharedTransitionScope.ResizeMode.RemeasureToBounds,
                            boundsTransform = androidx.compose.animation.BoundsTransform { _, _ ->
                                androidx.compose.animation.core.spring(dampingRatio = .88f, stiffness = 340f)
                            },
                        ).clipToBounds() else Modifier
                    }
                    CompositionLocalProvider(
                        LocalPosterBounds provides sharedPoster,
                        LocalLiquidGlassEnabled provides (glass && current),
                    ) {
                        Column(
                            Modifier.fillMaxSize()
                                .then(
                                    if (capture && title == null && !showingSettings && !showingFiles) {
                                        Modifier.layerBackdrop(backdrop, reuseContent = true).trackBackdropPosition(backdrop)
                                    } else Modifier,
                                )
                                .background(pageInk),
                        ) {
                            GlasmioBackdropProvider(
                                backdrop = if (capture && title == null && !showingSettings && !showingFiles) emptyBackdrop() else backdrop,
                            ) {
                            when {
                                showingFiles -> screenStates.SaveableStateProvider(displayedRoute.sceneKey) { CinemaFileManager(tree, titles, loading, onTitle = {
                                    openTitle(it, "files")
                                    showFiles = false
                                    returnToFiles = true
                                }, onPlay = onPlay, onHide = onHide, onBack = { showFiles = false }, resolver = resolver,
                                    watchProgress = watchProgress, onMarkTitleWatched = onMarkTitleWatched) }
                                showingSettings && showingAppearance -> AppearanceSettings(appearance, settingsStore, {
                                    appearance = it
                                    settingsStore.setAppearance(it)
                                }) { appearanceSettings = false }
                                showingSettings -> LibrarySettings(backupActions, folderName, glass, profile, hidden, onScan, onChooseFolder, onForget, onRestore, {
                                    PortableBackupRuntime.saveGlassEdit(context, it)
                                }, { appearanceSettings = true }, {
                                    settings = false
                                    showFiles = true
                                }, { settings = false }, hiddenLoading, hiddenFailed, onRetryHidden, onCopyDiagnostics, tree,
                                    tree.takeIf { manageGeneratedCache }, onReplay = { replayOpen = true },
                                    embeddedSection = glassSettingsSection, onEmbeddedSection = { glassSettingsSection = it }, legacyHeader = true )
                                displayedRoute.title != null -> {
                                    // If a title disappears during exit, leave that scene empty
                                    // rather than mounting the incoming browse provider a second time.
                                    if (title != null && titleForActions != null) screenStates.SaveableStateProvider(displayedRoute.sceneKey) {
                                        TitlePage(tree, titleForActions, resolver, onPlayWithArtwork, {
                                            onHide(titleForActions)
                                            selection = null
                                            history = arrayListOf()
                                            posterLinks = PosterLinkStack()
                                            activePosterLink = null
                                            returnToFiles = false
                                        }, returnFromTitle, relatedTitles, catalogueGenres, indexedMedia, resume,
                                            dockScroll, catalogueDirection, current, backdrop, { related ->
                                                history = ArrayList(history + title.key)
                                                openTitle(related, "related:${title.key}")
                                            }, onPlayFromControl, catalogueFetch, watchProgress[titleForActions.key],
                                            onMarkTitleWatched = onMarkTitleWatched,
                                            movieEditions = groupsByPoster[title.key], preferredCopy = selectedMovies[title.key],
                                            onChooseEdition = onChooseEdition, navigationAnchorKey = title.key,
                                            episodeVersionsReady = episodeVersionsReady,
                                            allowAmbientTrailer = allowOptionalVisualWork && !visibility.transition.isRunning,
                                            onPrepareOpening = onPrepareOpening,
                                        )
                                    }
                                }
                                else -> screenStates.SaveableStateProvider(displayedRoute.sceneKey) {
                                    val results = remember(titles, tab, localMatches, visibleWatchedKeys, movieEditionGroups) {
                                        val raw = when (tab) {
                                            CinemaTab.HOME -> titles
                                            CinemaTab.MOVIES -> titles.filterNot { it.isSeries }
                                            CinemaTab.SHOWS -> titles.filter { it.isSeries }
                                            CinemaTab.SEARCH -> localMatches.orEmpty()
                                        }
                                        if (tab == CinemaTab.SEARCH) raw else watchedTitlesLast(
                                            collapseConfirmedMovieCopies(raw, movieEditionGroups), visibleWatchedKeys,
                                        )
                                    }
                                    val filtering = tab == CinemaTab.SEARCH && localMatches == null
                                    val home = tab == CinemaTab.HOME
                                    val allRecent = remember(titles, visibleContinueResume, home) {
                                        if (home) LocalCatalogue.continueWatching(titles, visibleContinueResume) else emptyList()
                                    }
                                    val recent = remember(allRecent) { allRecent.take(12) }
                                    val featuredResume = remember(allRecent) { allRecent.associate { it.title.key to it.media } }
                                    val catalogueLayout = rememberCatalogueLayout()
                                    val completions = remember(titles, query) { cinemaSearchCompletions(titles, query) }
                                    val displayed = remember(results, tab, genre, catalogueGenres, movieEditionGroups) {
                                        val matching = if (tab == CinemaTab.SEARCH && genre != null) results.filter {
                                            catalogueGenres[it.key]?.contains(genre) == true
                                        } else results
                                        if (tab == CinemaTab.SEARCH) collapseConfirmedMovieCopies(matching, movieEditionGroups) else matching
                                    }
                                    val overscroll = rememberArtworkOverscroll(home && appearance.artworkMotion && !reduceMotion)
                                    var showInitialProgress by remember { mutableStateOf(false) }
                                    LaunchedEffect(loading, titles.isEmpty()) {
                                        showInitialProgress = false
                                        if (loading && titles.isEmpty()) {
                                            kotlinx.coroutines.delay(200)
                                            showInitialProgress = true
                                        }
                                    }
                                    val catalogueDockObserver = rememberCatalogueDockObserver(
                                        browseScroll, catalogueDirection, dockScroll, current,
                                        holdExpanded = { explicitDockTab == tab },
                                        onUserVertical = {
                                            if (explicitDockTab == tab) {
                                                explicitDockTab = null
                                                catalogueDirection.reset()
                                            }
                                            if (tab == CinemaTab.HOME) cancelHomeActivation()
                                        },
                                    )
                                    if (filtering && restoringSearchScroll) {
                                        // Do not measure the restored list against an empty temporary result set.
                                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { ScanIndicator(null) }
                                    } else if (loading && titles.isEmpty()) {
                                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                            if (showInitialProgress) ScanIndicator("Scanning folder…")
                                        }
                                    } else Box(Modifier.fillMaxSize()) {
                                    LazyColumn(
                                        modifier = Modifier.fillMaxSize().nestedScroll(catalogueDockObserver).semantics {
                                            testTagsAsResourceId = true
                                            testTag = "cinema-catalogue-${tab.name}"
                                            if (BuildConfig.DEBUG) stateDescription =
                                                "Dock scroll ${browseScroll.firstVisibleItemIndex}:${browseScroll.firstVisibleItemScrollOffset}"
                                        }.onGloballyPositioned { coordinates ->
                                            val rootY = coordinates.positionInRoot().y.toInt()
                                            val windowY = coordinates.positionInWindow().y.toInt()
                                            if (searchListRootTop != rootY) searchListRootTop = rootY
                                            if (searchListWindowTop != windowY) searchListWindowTop = windowY
                                        },
                                        state = browseScroll,
                                        overscrollEffect = if (home) overscroll else androidx.compose.foundation.rememberOverscrollEffect(),
                                        contentPadding = PaddingValues(bottom = if (ime) with(density) { imeHeight.toDp() } + 76.dp else dockClearance),
                                        verticalArrangement = Arrangement.spacedBy(22.dp),
                                    ) {
                                        if (!home || titles.isEmpty()) item {
                                            if (tab == CinemaTab.SEARCH) {
                                                Row(Modifier.fillMaxWidth().statusBarsPadding().padding(end = 12.dp),
                                                    horizontalArrangement = Arrangement.End) {
                                                    ProfileButton(profile) { openSettings() }
                                                }
                                            } else CatalogueHeader(tab.label, profile, { openSettings() })
                                        }
                                        if (tab == CinemaTab.SEARCH) {
                                            item(key = "search-field-anchor") {
                                                SearchFieldAnchorContent { position, windowPosition, size ->
                                                    if (searchRestingTop < 0 || searchRestingWidth != size.width) {
                                                        searchRestingTop = position.y.toInt()
                                                        searchRestingWidth = size.width
                                                    }
                                                    searchFieldAnchor.updateGeometry(position, windowPosition, size)
                                                }
                                            }
                                            if (genre != null) item {
                                                Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp), verticalAlignment = Alignment.CenterVertically) {
                                                    Text(genre.orEmpty(), Modifier.weight(1f).semantics { heading() }, style = MaterialTheme.typography.titleLarge,
                                                        maxLines = 2, overflow = TextOverflow.Ellipsis)
                                                    IconButton(onClick = { genre = null }, modifier = Modifier.size(48.dp)) {
                                                        PlayerGlyphIcon(PlayerGlyph.CLOSE, "Clear genre filter")
                                                    }
                                                }
                                            }
                                        }
                                        if (tab == CinemaTab.SEARCH && query.isBlank() && genre == null) {
                                            val recents = recentSearches.mapNotNull { key -> titles.firstOrNull { it.key == key } }
                                            if (recents.isNotEmpty()) item(key = "search-recents") {
                                                Column(Modifier.padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Text("Recently Searched", Modifier.weight(1f).semantics { heading() }, style = MaterialTheme.typography.titleLarge)
                                                        TextButton(onClick = { recentSearches = arrayListOf() }) { Text("Clear") }
                                                    }
                                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                                        items(recents.distinctBy { it.key }.take(10), key = { it.key }) { entry ->
                                                            val width = (androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp * .87f).dp
                                                            Row(Modifier.width(width).height(92.dp).clip(RoundedCornerShape(12.dp))
                                                                .background(Panel).clickable(role = Role.Button) { openTitle(entry, "recent") }
                                                                .padding(10.dp), verticalAlignment = Alignment.CenterVertically,
                                                                horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                                                Box(Modifier.size(48.dp, 72.dp).cinemaPosterBounds("recent:${entry.key}").clip(RoundedCornerShape(6.dp))) {
                                                                    CinemaArt(tree, entry, resolver, wide = false)
                                                                }
                                                                Column(Modifier.weight(1f)) {
                                                                    Text(entry.title, maxLines = 2, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleMedium)
                                                                    Text(entry.caption(), color = Muted, style = MaterialTheme.typography.bodySmall)
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                            item(key = "search-genres") {
                                                BrowseGenres(tree, titles, catalogueGenres, resolver) { genre = it }
                                            }
                                        }
                                        if (scanFailed) item { Text("Folder scan failed. Open Settings to retry.", color = Muted) }
                                        if (!loading && !scanFailed && !filtering && displayed.isEmpty()) item(key = "catalogue-empty") {
                                            Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Text(
                                                    if (tab == CinemaTab.SEARCH && query.isNotBlank()) "No matches for “$query”"
                                                    else if (tab == CinemaTab.SEARCH && genre != null) "No titles in ${genre.orEmpty()}."
                                                    else if (titles.isEmpty()) "No videos found in this library."
                                                    else "No titles in this view.",
                                                    color = Muted, style = MaterialTheme.typography.bodyLarge,
                                                )
                                                if (titles.isEmpty()) Button(onClick = onScan) { Text("Scan folder") }
                                            }
                                        }
                                        if (tab == CinemaTab.HOME) {
                                            if (results.isNotEmpty()) item(key = "home-featured") {
                                                val heroInView by remember(browseScroll) {
                                                    derivedStateOf {
                                                        val layout = browseScroll.layoutInfo
                                                        val hero = layout.visibleItemsInfo.firstOrNull { it.key == "home-featured" }
                                                        !browseScroll.isScrollInProgress && hero != null &&
                                                            trailerHeroViewportReady(hero.size, hero.offset, layout.viewportStartOffset, layout.viewportEndOffset)
                                                    }
                                                }
                                                FeaturedPager(tree, results.take(6), resolver, profile,
                                                    onHeroArtworkReady = onHeroArtworkReady,
                                                    pull = { overscroll?.pullDownPx ?: 0f },
                                                    onSettings = { openSettings() }, onOpen = { openTitle(it, "featured") },
                                                    resume = featuredResume, onPlay = onPlay, onPlayFromControl = onPlayFromControl, showHeader = false,
                                                    selectedLocalCopies = selectedMovies, rawPositions = visibleContinueResume,
                                                    allowAmbientTrailer = current && !settings && profileMenu == null && allowOptionalVisualWork && heroInView &&
                                                        !visibility.transition.isRunning,
                                                    indexedMedia = indexedMedia)
                                            }
                                            if (recent.isNotEmpty()) item(key = "home-continue-watching") {
                                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                                    Text("Continue Watching", Modifier.padding(horizontal = 18.dp).semantics { heading() }, style = MaterialTheme.typography.titleLarge)
                                                    // Native edge stretch bends the entire photo shelf, not just the gesture affordance.
                                                    LazyRow(contentPadding = PaddingValues(horizontal = 18.dp),
                                                        horizontalArrangement = Arrangement.spacedBy(12.dp), overscrollEffect = null) {
                                                        items(recent, key = { it.title.key }) { entry ->
                                                            val artwork = rememberCinemaArtwork(tree, entry.title, resolver, wide = true)
                                                            val resumeFrame = if (loadResumeFrames) rememberShelfFrame(tree, entry, allowFreshDecode = allowOptionalVisualWork) else null
                                                            var acceptedArtwork by remember(entry.media.documentId, artwork, resumeFrame != null) {
                                                                mutableStateOf<Uri?>(null)
                                                            }
                                                            var coordinates by remember(entry.media.documentId) { mutableStateOf<LayoutCoordinates?>(null) }
                                                            val progress = remember(entry.resume) { catalogueResumeProgress(entry.resume.positionMs, entry.resume.durationMs) }
                                                            val frameSemantics = if (BuildConfig.DEBUG && resumeFrame != null) Modifier.semantics {
                                                                testTag = CONTINUE_WATCHING_CAPTURED_FRAME
                                                            } else Modifier
                                                            var continueMenu by remember(entry.media.documentId) { mutableStateOf(false) }
                                                            val remove = onRemoveContinue?.takeIf {
                                                                entry.media.sizeBytes?.let { size -> size > 0 } == true &&
                                                                    entry.media.modifiedAtEpochMs?.let { date -> date > 0 } == true
                                                            }
                                                            val removeLabel = stringResource(R.string.player_remove_continue_watching)
                                                            Column(Modifier.width(catalogueLayout.resumeWidthDp.dp).clip(RoundedCornerShape(12.dp))
                                                                .then(frameSemantics)
                                                                .then(if (remove != null) Modifier.semantics {
                                                                    customActions = listOf(CustomAccessibilityAction(removeLabel) {
                                                                        remove(entry.media)
                                                                        true
                                                                    })
                                                                } else Modifier)
                                                                .clickable(role = Role.Button, onClickLabel = "Resume ${entry.title.title}") {
                                                                    onPlayFromControl(entry.media, acceptedArtwork, coordinates.playbackOrigin())
                                                                }) {
                                                                Box(Modifier.fillMaxWidth().aspectRatio(16f / 9).onGloballyPositioned { coordinates = it }.clip(RoundedCornerShape(12.dp))) {
                                                                    if (resumeFrame != null) {
                                                                        Image(
                                                                            resumeFrame, null,
                                                                            Modifier.fillMaxSize(),
                                                                            contentScale = ContentScale.Crop,
                                                                        )
                                                                    } else CinemaArtwork(entry.title, artwork, resolver, onResolved = { acceptedArtwork = it })
                                                                    if (progress != null) {
                                                                        LinearProgressIndicator(
                                                                            progress = { progress },
                                                                            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
                                                                            color = Color.White,
                                                                            trackColor = Color.Black.copy(alpha = .6f),
                                                                        )
                                                                    }
                                                                }
                                                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                                                    Text(entry.title.title, Modifier.weight(1f).padding(top = 7.dp),
                                                                        style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                                                    if (remove != null) {
                                                                        val continueAnchor = rememberGlasmioMenuAnchorState()
                                                                        GlasmioMenu(
                                                                            expanded = continueMenu,
                                                                            onExpandedChange = { continueMenu = it },
                                                                            itemCount = 1,
                                                                            backdrop = backdrop,
                                                                            menuWidth = 264.dp,
                                                                            menuAnchorState = continueAnchor,
                                                                            anchor = { onClick ->
                                                                                IconButton(
                                                                                    onClick = onClick,
                                                                                    modifier = Modifier.glasmioMenuAnchor(continueAnchor, onClick),
                                                                                ) {
                                                                                    PlayerGlyphIcon(PlayerGlyph.MORE, stringResource(R.string.player_continue_watching_options))
                                                                                }
                                                                            },
                                                                        ) { _, close ->
                                                                            GlasmioMenuItem(removeLabel, {
                                                                                close()
                                                                                remove(entry.media)
                                                                            })
                                                                        }
                                                                    }
                                                                }
                                                                val episode = remember(entry.media.displayName) { MediaNameParser.parse(entry.media.displayName) as? ParsedMediaName.Episode }
                                                                Text(episode?.let { "Season ${it.season}, Episode ${it.episode}" } ?: entry.title.caption(),
                                                                    color = Muted, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                            val additions = if (recentlyAdded.isEmpty()) emptyList() else {
                                                val visibleKeys = results.mapTo(HashSet()) { it.key }
                                                collapseConfirmedMovieCopies(recentlyAdded, movieEditionGroups).filter { it.key in visibleKeys }
                                            }
                                            if (additions.isNotEmpty()) item(key = "home-recently-added") {
                                                PosterShelf(stringResource(R.string.player_recently_added), "home-recently-added", tree, additions, resolver, watchedKeys = visibleWatchedKeys) {
                                                    openTitle(it, "home-recently-added")
                                                }
                                            }
                                            val movies = results.filterNot { it.isSeries }
                                            val shows = results.filter { it.isSeries }
                                            if (movies.isNotEmpty()) item(key = "home-movies") { PosterShelf("Movies", "home-movies", tree, movies, resolver, onBrowse = { chooseTab(CinemaTab.MOVIES) }, watchedKeys = visibleWatchedKeys) { openTitle(it, "home-movies") } }
                                            if (shows.isNotEmpty()) item(key = "home-shows") { PosterShelf("TV Shows", "home-shows", tree, shows, resolver, onBrowse = { chooseTab(CinemaTab.SHOWS) }, watchedKeys = visibleWatchedKeys) { openTitle(it, "home-shows") } }
                                        } else if (tab == CinemaTab.SEARCH && query.isNotBlank() && genre == null) {
                                            if (completions.isNotEmpty()) item(key = "search-completions") {
                                                Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp)) {
                                                    completions.forEach { completion ->
                                                        Text(completion, Modifier.fillMaxWidth().clickable { query = completion }
                                                            .heightIn(min = 48.dp).padding(vertical = 12.dp), style = MaterialTheme.typography.bodyLarge)
                                                        HorizontalDivider(color = Color.White.copy(alpha = .12f))
                                                    }
                                                }
                                            }
                                            items(displayed, key = { "search-result:${it.key}" }) { entry ->
                                                Row(Modifier.animateItem().fillMaxWidth().padding(horizontal = 18.dp).heightIn(min = 84.dp),
                                                    verticalAlignment = Alignment.CenterVertically) {
                                                    Row(Modifier.weight(1f).semantics { contentDescription = "${entry.title}, ${entry.caption()}" }.clickable(enabled = searchReady, role = Role.Button) {
                                                        recentSearches = ArrayList((listOf(entry.key) + recentSearches).distinct().take(10))
                                                        openTitle(entry, "search-result")
                                                    }, verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                                        Box(Modifier.size(48.dp, 72.dp).cinemaPosterBounds("search-result:${entry.key}")
                                                            .clip(RoundedCornerShape(7.dp))) { CinemaArt(tree, entry, resolver, wide = false) }
                                                        Column(Modifier.weight(1f)) {
                                                            Text(entry.title, maxLines = 2, overflow = TextOverflow.Ellipsis,
                                                                style = MaterialTheme.typography.titleMedium)
                                                            Text(entry.caption(), color = Muted, style = MaterialTheme.typography.bodySmall)
                                                        }
                                                    }
                                                    var menu by remember(entry.key) { mutableStateOf(false) }
                                                    val searchAnchor = rememberGlasmioMenuAnchorState()
                                                    val firstFile = entry.files.firstOrNull()
                                                    GlasmioMenu(
                                                        expanded = menu,
                                                        onExpandedChange = { menu = it },
                                                        itemCount = if (firstFile != null) 2 else 1,
                                                        backdrop = backdrop,
                                                        menuAnchorState = searchAnchor,
                                                        anchorEnabled = searchReady,
                                                        anchor = { onClick ->
                                                            IconButton(
                                                                onClick = onClick,
                                                                enabled = searchReady,
                                                                modifier = Modifier.glasmioMenuAnchor(searchAnchor, onClick),
                                                            ) {
                                                                PlayerGlyphIcon(PlayerGlyph.MORE, "Title actions")
                                                            }
                                                        },
                                                    ) { _, close ->
                                                        GlasmioMenuItem("Details", {
                                                            close()
                                                            openTitle(entry, "search-result")
                                                        })
                                                        firstFile?.let { file ->
                                                            GlasmioMenuItem("Play", { close(); if (searchReady) onPlay(file) })
                                                        }
                                                    }
                                                }
                                            }
                                        } else if (tab != CinemaTab.SEARCH || query.isNotBlank() || genre != null) {
                                            items(displayed.chunked(catalogueLayout.gridColumns), key = { it.first().key }) { row ->
                                                Row(Modifier.padding(horizontal = 18.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                                    row.forEach { item ->
                                                        Poster(tree, item, resolver, Modifier.weight(1f), "grid:${tab.name}", watched = item.key in visibleWatchedKeys) {
                                                    if (tab == CinemaTab.SEARCH) recentSearches =
                                                        ArrayList((listOf(item.key) + recentSearches).distinct().take(10))
                                                    openTitle(item, "grid:${tab.name}")
                                                }
                                                    }
                                                    repeat(catalogueLayout.gridColumns - row.size) { Spacer(Modifier.weight(1f)) }
                                                }
                                            }
                                        }
                                    }
                                    if (home && loading) {
                                        Box(Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = 8.dp)) {
                                            ScanIndicator(null)
                                        }
                                    }
                                    }
                                }
                            }
                            }
                        }
                    }
                }
            }
            if (title == null && !ime && !showFiles) {
                CinemaScrollEdge(
                    backdrop,
                    capture && appearance.progressiveBlur,
                    { browseEdgeProgress.value },
                    pageInk,
                    Modifier.align(Alignment.TopCenter),
                    fixedExtentDp = 80f,
                )

            }
            if (tab == CinemaTab.HOME && title == null && !showFiles && !settings && titles.isNotEmpty()) {
                fun displacementDp(): Float = if (browseScroll.firstVisibleItemIndex > 0) 80f
                    else browseScroll.firstVisibleItemScrollOffset / density.density
                val visibleHeader by remember(browseScroll, density) {
                    derivedStateOf { homeHeaderPose(displacementDp()).alpha > .01f }
                }
                val usableHeader by remember(browseScroll, density) {
                    derivedStateOf { homeHeaderPose(displacementDp()).interactive }
                }
                // Bounded cached header effects; no full-width painted rectangle.
                val headerBlur = remember(density, effectiveAppearance.reduceBlur) {
                    if (Build.VERSION.SDK_INT < 31 || effectiveAppearance.reduceBlur) emptyList()
                    else listOf(1f, 2f, 3.5f).map { radius ->
                        androidx.compose.ui.graphics.BlurEffect(radius * density.density, radius * density.density)
                    }
                }
                if (visibleHeader) CatalogueHeader("Home", profile, { openSettings() },
                    Modifier.align(Alignment.TopCenter).graphicsLayer {
                        val pose = homeHeaderPose(displacementDp())
                        translationY = pose.translationDp.dp.toPx()
                        alpha = pose.alpha
                        renderEffect = headerBlur.getOrNull(pose.blurTier - 1)
                    }.then(if (usableHeader) Modifier else Modifier.clearAndSetSemantics {}),
                    interactive = usableHeader && profileMenu == null && !settings)
            }
            }
            if (tab == CinemaTab.SEARCH && title == null && !settings && !showFiles && searchFieldAnchor.width > 0) {
                val anchor = searchFieldAnchor
                val scrimAlpha = (anchor.floating.coerceIn(0f, 1f)).coerceAtLeast(if (ime) 1f else 0f)
                if (!ime && scrimAlpha > 0.01f) {
                    val scrimHeight = with(density) { (anchor.y + anchor.height).toDp() } + 24.dp
                    Box(
                        Modifier.align(Alignment.TopCenter).fillMaxWidth().height(scrimHeight)
                            .zIndex(1.5f)
                            .background(
                                Brush.verticalGradient(
                                    0f to pageInk.copy(alpha = 0.96f * scrimAlpha),
                                    0.72f to pageInk.copy(alpha = 0.88f * scrimAlpha),
                                    1f to Color.Transparent,
                                ),
                            ),
                    )
                }
                if (ime) {
                    val imeBottomDp = with(density) { imeHeight.toDp() }
                    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(start = 10.dp, end = 10.dp, bottom = imeBottomDp + 8.dp)
                            .zIndex(2.5f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(Modifier.weight(1f)) {
                            CinemaSearchField(
                                query,
                                { query = it; genre = null },
                                "Search your library",
                                source = backdrop,
                                floating = { 1f },
                                focusOnMount = true,
                            )
                        }
                        io.github.neoruaa.glasmio.ui.GlasmioIconButton(
                            onClick = { focusManager.clearFocus() },
                            backdrop = backdrop,
                            nativeNavigationFlex = true,
                            size = 48.dp,
                        ) {
                            SfIcon(SfSymbol.Close, contentDescription = "Close search", size = 18.dp, tint = Color.White)
                        }
                    }
                } else Box(
                    Modifier.layout { measurable, _ ->
                        val width = anchor.width
                        val height = anchor.height
                        val placeable = measurable.measure(Constraints.fixed(width, height))
                        layout(width, height) { placeable.place(anchor.x, anchor.y) }
                    }.onGloballyPositioned { coordinates ->
                        anchor.actualRootY = coordinates.positionInRoot().y.toInt()
                        anchor.actualWindowY = coordinates.positionInWindow().y.toInt()
                        if (BuildConfig.DEBUG) Log.i(
                            "G21Search",
                            "actualRootY=${anchor.actualRootY} actualWindowY=${anchor.actualWindowY} " +
                                "requestedRootY=${anchor.y} requestedX=${anchor.x} " +
                                "listRootY=$searchListRootTop listWindowY=$searchListWindowTop statusInset=$searchTopInset",
                        )
                    }
                        .semantics {
                            if (BuildConfig.DEBUG) contentDescription =
                                "G21 trace itemOffset=${anchor.itemOffset} baseline=${anchor.baselineOffset} " +
                                    "restRootY=$searchRestingTop listRootY=$searchListRootTop " +
                                    "listWindowY=$searchListWindowTop anchorRootY=${anchor.anchorRootY} " +
                                    "anchorWindowY=${anchor.anchorWindowY} requestedX=${anchor.x} requestedY=${anchor.y} " +
                                    "actualRootY=${anchor.actualRootY} actualWindowY=${anchor.actualWindowY} " +
                                    "width=${anchor.width} height=${anchor.height} statusInset=$searchTopInset"
                        }
                        .zIndex(2f),
                ) {
                    CinemaSearchField(
                        query,
                        { query = it; genre = null },
                        "Search your library",
                        source = backdrop,
                        floating = { anchor.floating },
                        focusOnMount = searchAutoFocus,
                    )
                }
            }
            if (title == null && !ime && !showFiles && !settings) {
                CinemaDock(
                    selected = tab.ordinal,
                    collapsed = dockScroll.isInline,
                    source = backdrop,
                    glass = capture,
                    onSelected = { index, compact -> if (profileMenu == null && !settings) activateDock(CinemaTab.entries[index], compact) },
                    homeActions = {
                        if (!homeAvailable) emptyList()
                        else buildList {
                            if (dockScroll.isInline) add(CustomAccessibilityAction(context.getString(R.string.nav_expand_navigation)) {
                                activateDock(CinemaTab.HOME, true); true
                            }) else if (!homeScroll.isAtDockTop() || homeScroll.isScrollInProgress) {
                                add(CustomAccessibilityAction(context.getString(R.string.nav_scroll_to_top)) {
                                    activateDock(CinemaTab.HOME, false); true
                                })
                            } else if (!refreshBusy) {
                                add(CustomAccessibilityAction(context.getString(R.string.nav_refresh_library)) {
                                    cancelHomeActivation(); onScan(); true
                                })
                            }
                        }
                    },
                    modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding()
                        .then(if (profileMenu != null) Modifier.clearAndSetSemantics {} else Modifier),
                )
            }
            profileMenu?.let { request ->
                key(request.token) {
                    ProfileMenuHost(request, backdrop, capture, onClosed = { profileMenu = null })
                }
            }
        }
        }
        }
        if (settings) {
            val settingsListState = rememberLazyListState()
            val appearanceListState = rememberLazyListState()
            val activeList = if (appearanceSettings) appearanceListState else settingsListState
            val sheetEdgeBlur = rememberGlasmioHeaderScrollEdge(activeList, distance = 56.dp)
            val sheetTitle = if (appearanceSettings) "Appearance" else "Settings"
            val sheetState = rememberGlasmioSheetState(skipPartiallyExpanded = true)
            com.mangoloads.player.ui.theme.PlayerSheetGlassColors {
                GlasmioBottomSheet(
                    onDismissRequest = { if (appearanceSettings) appearanceSettings = false else settings = false },
                    sheetState = sheetState,
                    skipPartiallyExpanded = true,
                    title = sheetTitle,
                    topBarBlurProgress = sheetEdgeBlur,
                    topBar = {
                        GlasmioSheetTopToolbar(
                            title = sheetTitle,
                            navigation = if (appearanceSettings) {
                                {
                                    GlasmioSheetToolbarButton(onClick = { appearanceSettings = false }) {
                                        SfIcon(SfSymbol.ChevronBack, contentDescription = "Back to settings", size = 18.dp, tint = Color.White)
                                    }
                                }
                            } else null,
                            actions = {
                                GlasmioSheetToolbarButton(onClick = { settings = false; appearanceSettings = false }) {
                                    SfIcon(SfSymbol.Close, contentDescription = "Close settings", size = 18.dp, tint = Color.White)
                                }
                            },
                        )
                    },
                ) {
                    val sheetTop = LocalGlasmioSheetContentPadding.current.calculateTopPadding()
                    Box(Modifier.fillMaxWidth().weight(1f)) {
                        if (appearanceSettings) {
                            BackHandler { appearanceSettings = false }
                            AppearanceSettings(
                                appearance,
                                settingsStore,
                                {
                                    appearance = it
                                    settingsStore.setAppearance(it)
                                },
                                onBack = { appearanceSettings = false },
                                topInset = sheetTop,
                                listState = appearanceListState,
                                embedded = true,
                            )
                        } else {
                            LibrarySettings(
                                backupActions,
                                folderName,
                                glass,
                                profile,
                                hidden,
                                onScan,
                                onChooseFolder,
                                onForget,
                                onRestore,
                                { PortableBackupRuntime.saveGlassEdit(context, it) },
                                { appearanceSettings = true },
                                { settings = false; showFiles = true },
                                { settings = false },
                                hiddenLoading,
                                hiddenFailed,
                                onRetryHidden,
                                onCopyDiagnostics,
                                tree,
                                tree.takeIf { manageGeneratedCache },
                                onReplay = { replayOpen = true },
                                topInset = sheetTop,
                                listState = settingsListState,
                                useProvidedListState = true,
                            )
                        }
                    }
                }
            }
        }
        }
    }
}

internal fun cinemaSearchCompletions(titles: List<LocalTitle>, query: String): List<String> {
    val words = searchWords(query)
    if (words.isEmpty()) return emptyList()
    val normalized = words.joinToString(" ")
    return titles.asSequence().map { it.title }.distinct().mapNotNull { title ->
        val label = searchWords(title)
        val text = label.joinToString(" ")
        if (text == normalized || !words.all { word -> label.any { it.startsWith(word) } }) null
        else Triple(if (text.startsWith(normalized)) 0 else 1, text, title)
    }.sortedWith(compareBy<Triple<Int, String, String>> { it.first }.thenBy { it.second }.thenBy { it.third })
        .take(3).map { it.third }.toList()
}


@Composable
private fun SearchFieldAnchorContent(onPositioned: (Offset, Offset, IntSize) -> Unit) {
    Box(
        Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 18.dp).height(56.dp)
            .onGloballyPositioned { coordinates: LayoutCoordinates ->
                onPositioned(coordinates.positionInRoot(), coordinates.positionInWindow(), coordinates.size)
            },
    )
}

@Composable
internal fun CinemaSearchField(
    value: String,
    onChange: (String) -> Unit,
    hint: String,
    source: Backdrop,
    focusOnMount: Boolean = false,
    floating: () -> Float,
    externalFocus: FocusRequester? = null,
    materialOwned: Boolean = false,
) {
    val shape = Capsule
    val localFocusRequester = remember { FocusRequester() }
    val focusRequester = externalFocus ?: localFocusRequester
    val optical = LocalLiquidGlassEnabled.current && isGlassSupported() && !LocalReduceDynamicBlur.current
    LaunchedEffect(focusOnMount) {
        if (focusOnMount) focusRequester.requestFocus()
    }
    BasicTextField(
        value = value,
        onValueChange = onChange,
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color.White),
        cursorBrush = SolidColor(Color.White),
        modifier = Modifier.fillMaxWidth().height(56.dp)
            .then(if (focusOnMount || externalFocus != null) Modifier.focusRequester(focusRequester) else Modifier)
            .semantics {
                testTagsAsResourceId = true
                testTag = hint
            },
        decorationBox = { input ->
            Row(
                Modifier.fillMaxSize().then(
                    if (materialOwned) Modifier.background(Panel.copy(alpha = .14f), shape)
                    else Modifier.cinemaGlass(
                        source = source,
                        enabled = optical && source != emptyBackdrop(),
                        shape = shape,
                        tint = Panel.copy(alpha = 0.34f + 0.16f * floating().coerceIn(0f, 1f)),
                    ),
                ).padding(start = 16.dp, end = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                PlayerGlyphIcon(PlayerGlyph.SEARCH, null)
                Box(Modifier.weight(1f).padding(vertical = 15.dp)) {
                    if (value.isEmpty()) Text(hint, color = Muted)
                    input()
                }
                if (value.isNotEmpty()) TextButton(onClick = { onChange("") }) { Text("Clear") }
            }
        },
    )
}

@Composable
private fun PosterShelf(
    label: String, slot: String, tree: String, titles: List<LocalTitle>, resolver: LocalArtworkResolver?,
    onBrowse: (() -> Unit)? = null, watchedKeys: Set<String> = emptySet(), onOpen: (LocalTitle) -> Unit,
) {
    val width = rememberCatalogueLayout().posterWidthDp.dp
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(label, Modifier.weight(1f).semantics { heading() }, style = MaterialTheme.typography.titleLarge)
            if (onBrowse != null) IconButton(onClick = onBrowse, modifier = Modifier.size(48.dp)) {
                PlayerGlyphIcon(PlayerGlyph.CHEVRON_RIGHT, "Browse $label", size = 20.dp)
            }
        }
        LazyRow(contentPadding = PaddingValues(horizontal = 18.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(titles, key = { it.key }) {
                Poster(tree, it, resolver, Modifier.width(width), slot, watched = it.key in watchedKeys) { onOpen(it) }
            }
        }
    }
}

@Composable
private fun Poster(
    tree: String, title: LocalTitle, resolver: LocalArtworkResolver?, modifier: Modifier, slot: String,
    watched: Boolean = false, onOpen: () -> Unit,
) {
    val watchedLabel = stringResource(R.string.player_watched_badge)
    val countExactEpisodes = remember(title.isSeries, title.files) {
        if (!title.isSeries) false else {
            val episodes = title.files.mapNotNull { MediaNameParser.parse(it.displayName) as? ParsedMediaName.Episode }
            episodes.size == title.files.size && episodes.map { it.season to it.episode }.distinct().size == episodes.size &&
                episodes.mapNotNull { it.year }.distinct().size <= 1
        }
    }
    val filesLabel = if (title.isSeries && !countExactEpisodes)
        stringResource(R.string.player_series_local_files_count, title.files.size) else null
    val accessibilityLabel = buildList {
        add(title.title)
        title.year?.let { add(it.toString()) }
        add(if (title.isSeries) "TV show" else "Movie")
        if (title.isSeries) add(filesLabel ?: "${title.files.size} episodes")
        if (watched) add(watchedLabel)
    }.joinToString(", ")
    Column(
        modifier.semantics { contentDescription = accessibilityLabel }
            .clip(RoundedCornerShape(16.dp))
            .clickable(role = Role.Button, onClick = onOpen),
    ) {
        Box(Modifier.fillMaxWidth().aspectRatio(2f / 3f).cinemaPosterBounds("$slot:${title.key}").clip(RoundedCornerShape(16.dp))) {
            CinemaArt(tree, title, resolver, wide = false)
            if (watched) Text(watchedLabel,
                Modifier.align(Alignment.BottomEnd).padding(7.dp)
                    .background(Color.Black.copy(alpha = .82f), RoundedCornerShape(50))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                color = Color.White, style = MaterialTheme.typography.labelSmall)
        }
        Text(title.title, Modifier.padding(top = 7.dp), maxLines = 2, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleSmall)
        Text(title.caption(), color = Muted, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
internal fun CinemaArt(tree: String, title: LocalTitle, resolver: LocalArtworkResolver?, wide: Boolean) {
    CinemaArtwork(title, rememberCinemaArtwork(tree, title, resolver, wide), resolver)
}

private data class CinemaArtworkChoice(val model: Any, val role: LocalArtworkRole, val logoAllowed: Boolean = true)

internal data class AcceptedHeroArtwork(val painter: Painter, val wide: Boolean, val logoAllowed: Boolean, val uri: Uri?)

/** Bounded in-memory route handoff; never retains media bytes or crosses a folder. */
internal class HeroArtworkContinuity {
    private val accepted = LinkedHashMap<Pair<String, List<DiscoveredLocalMedia>>, AcceptedHeroArtwork>()
    fun get(title: LocalTitle): AcceptedHeroArtwork? = accepted[title.key to title.files]
    fun put(title: LocalTitle, value: AcceptedHeroArtwork) {
        val key = title.key to title.files
        accepted.remove(key)
        accepted[key] = value
        while (accepted.size > 2) accepted.remove(accepted.keys.first())
    }
}
internal val LocalHeroArtworkContinuity = staticCompositionLocalOf<HeroArtworkContinuity?> { null }


@Composable
private fun rememberCinemaArtwork(
    tree: String, title: LocalTitle, resolver: LocalArtworkResolver?, wide: Boolean,
): List<CinemaArtworkChoice>? {
    val listing = rememberStoreListing(tree, title)
    val pinnedPoster = rememberLocalPosterToken(tree, title.key)
    val local by key(resolver, title.key, title.files, wide) {
        produceState<List<CinemaArtworkChoice>?>(null) {
            val roles = if (wide) listOf(LocalArtworkRole.BACKDROP, LocalArtworkRole.POSTER) else listOf(LocalArtworkRole.POSTER)
            value = roles.flatMap { role ->
                resolver?.findSidecarArtworkChoices(title, role).orEmpty().map { CinemaArtworkChoice(it, role) }
            }
        }
    }
    return remember(local, listing, wide, pinnedPoster) {
        local?.let { candidates ->
            buildList {
                addAll(candidates.filter { it.role == LocalArtworkRole.BACKDROP })
                val posters = candidates.filter { it.role == LocalArtworkRole.POSTER }.mapNotNull { it.model as? Uri }
                addAll(preferPinnedLocalPoster(posters, pinnedPoster).map { CinemaArtworkChoice(it, LocalArtworkRole.POSTER) })
                if (wide) approvedCatalogueArtwork(listing?.backdrop)?.let {
                    add(CinemaArtworkChoice(it, LocalArtworkRole.BACKDROP))
                }
                approvedCatalogueArtwork(listing?.poster)?.let {
                    add(CinemaArtworkChoice(it, LocalArtworkRole.POSTER))
                }
            }.distinct()
        }
    }
}

/** Only a settled Home card, never the live player or periodic checkpoint callbacks. */
@Composable
private fun rememberShelfFrame(tree: String, entry: ContinueWatchingEntry, allowFreshDecode: Boolean): ImageBitmap? {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var foreground by remember(lifecycle) { mutableStateOf(lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) }
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, _ ->
            foreground = lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    val documentId = entry.media.documentId
    val positionMs = entry.resume.positionMs
    val frame by key(context, tree, documentId, positionMs, foreground, allowFreshDecode) {
        produceState<ImageBitmap?>(null) {
            if (!foreground) return@produceState
            if (allowFreshDecode) delay(500) // Do not decode for cards swept past in a quick scroll.
            val observed = ResumeShelfFrames.load(context, tree, documentId, positionMs, allowFreshDecode)
                ?: return@produceState
            value = withContext(Dispatchers.Default) {
                BitmapFactory.decodeByteArray(observed.jpeg, 0, observed.jpeg.size)?.asImageBitmap()
            }
        }
    }
    return frame
}

/** Tall cinematic artwork is distinct from the landscape Continue Watching role. */
@Composable
internal fun rememberTitleLogoCandidates(title: LocalTitle, resolver: LocalArtworkResolver?, remoteLogo: String?): List<Any> {
    val local by key(resolver, title.key, title.files) {
        produceState<List<Uri>?>(null) { value = resolver?.findHeroLogos(title).orEmpty() }
    }
    return remember(local, remoteLogo) {
        local?.let { sources ->
            buildList<Any> {
                addAll(sources)
                approvedCatalogueArtwork(remoteLogo, logo = true)?.let(::add)
            }.distinct()
        }.orEmpty()
    }
}

@Composable
internal fun rememberHeroArtwork(
    tree: String, title: LocalTitle, resolver: LocalArtworkResolver?, remotePoster: String?, hasSeparateLogo: Boolean,
    heroRole: PortraitHeroRole = PortraitHeroRole.DETAILS,
    remoteBackdrop: String? = null,
): List<Any>? {
    val pinnedPoster = rememberLocalPosterToken(tree, title.key)
    val local by key(resolver, title.key, title.files, heroRole) {
        // Keep the last artwork visible while a newly loaded logo changes the candidate order.
        produceState<List<LocalHeroPosterCandidate>?>(null, hasSeparateLogo) {
            value = resolver?.findHeroPosterCandidates(title, preferTextless = hasSeparateLogo, heroRole = heroRole).orEmpty()
        }
    }
    return remember(local, remotePoster, remoteBackdrop, hasSeparateLogo, pinnedPoster, heroRole) {
        local?.let {
            buildList {
                val addonPoster = approvedAddonArtwork(remotePoster)?.takeIf { url -> approvedCatalogueArtwork(url) == null }
                if (addonPoster != null) add(HeroPortraitArtwork(addonPoster, hasSeparateLogo))
                addAll(orderHeroPosters(it, approvedCatalogueArtwork(remotePoster), hasSeparateLogo, pinnedPoster, heroRole).map { model ->
                    // Explicitly textless local assets or remote posters paired with a loaded transparent logo allow separate branding.
                    HeroPortraitArtwork(model, it.any { candidate -> candidate.uri == model && candidate.textless } || (hasSeparateLogo && model is String))
                })
                val addonBackdrop = approvedAddonArtwork(remoteBackdrop)?.takeIf { path -> path != remotePoster && approvedCatalogueArtwork(path) == null }
                addonBackdrop?.let { path -> add(HeroLandscapeArtwork(path)) }
                approvedCatalogueArtwork(remoteBackdrop)?.takeIf { path -> path != remotePoster }
                    ?.let { path -> add(HeroLandscapeArtwork(path)) }
            }
        }
    }
}

private data class HeroLandscapeArtwork(val model: Any)
private data class HeroPortraitArtwork(val model: Any, val logoAllowed: Boolean)

@Composable
internal fun CinemaHeroArtwork(title: LocalTitle, artwork: List<Any>?, resolver: LocalArtworkResolver?,
    crop: HeroCrop = HeroCrop.CENTER,
    onBrandingResolved: (Boolean) -> Unit = {}, onResolved: (Uri?) -> Unit) {
    val choices = remember(artwork) { artwork?.map {
        when (it) {
            is HeroLandscapeArtwork -> CinemaArtworkChoice(it.model, LocalArtworkRole.BACKDROP, false)
            is HeroPortraitArtwork -> CinemaArtworkChoice(it.model, LocalArtworkRole.POSTER, it.logoAllowed)
            else -> CinemaArtworkChoice(it, LocalArtworkRole.POSTER, false)
        }
    } }
    val alignment = when (crop) {
        HeroCrop.CENTER -> Alignment.Center
        HeroCrop.TOP -> Alignment.TopCenter
        HeroCrop.BOTTOM -> Alignment.BottomCenter
    }
    CinemaArtwork(title, choices, resolver, portraitOnly = true, artworkAlignment = alignment,
        onResolved = onResolved, onBrandingResolved = onBrandingResolved)
}

@Composable
private fun CinemaArtwork(
    title: LocalTitle,
    images: List<CinemaArtworkChoice>?,
    resolver: LocalArtworkResolver?,
    portraitOnly: Boolean = false,
    artworkAlignment: Alignment = Alignment.Center,
    onResolved: (Uri?) -> Unit = {},
    onBrandingResolved: (Boolean) -> Unit = {},
) {
    val continuity = LocalHeroArtworkContinuity.current.takeIf { portraitOnly }
    val prior = remember(continuity, title.key, title.files) { continuity?.get(title) }
    var index by remember(title.key, images) { mutableIntStateOf(0) }
    val useFrame = images != null && index >= images.size
    val frame by key(resolver, title.key, title.files, useFrame) {
        produceState<Uri?>(null) { value = if (useFrame) resolver?.findVideoFrame(title) else null }
    }
    var frameFailed by remember(frame) { mutableStateOf(false) }
    var acceptedPainter by remember(title.key, title.files) { mutableStateOf(prior?.painter) }
    var acceptedWide by remember(title.key, title.files) { mutableStateOf(prior?.wide ?: false) }
    LaunchedEffect(prior) {
        if (prior != null) {
            onBrandingResolved(prior.logoAllowed)
            onResolved(prior.uri)
        }
    }
    val latestImages by rememberUpdatedState(images)
    val choice = images?.getOrNull(index)
    val image = choice?.model ?: frame.takeUnless { frameFailed }
    val request = catalogueArtworkRequest(image)
    Box(Modifier.fillMaxSize().background(Panel), contentAlignment = Alignment.Center) {
        if (portraitOnly && acceptedPainter == null) {
            HeroArtworkPlaceholder(title.title)
        } else if (!portraitOnly) {
            Text(title.title.take(1).uppercase(), Modifier.clearAndSetSemantics { },
                style = MaterialTheme.typography.displayLarge, color = Color.White.copy(alpha = .35f))
        }
        val accepted = remember(title.key, images, index, request) { mutableStateOf(false) }
        if (!accepted.value) acceptedPainter?.let { painter ->
            // Retain the decoded image across the route handoff until the destination
            // has actually decoded its replacement, even for the same request.
            Image(painter, null, Modifier.fillMaxSize(),
                alignment = if (acceptedWide) Alignment.TopCenter else artworkAlignment,
                contentScale = if (acceptedWide) ContentScale.Fit else ContentScale.Crop)
        }
        if (image != null) {
            val attempt = index
            // A wide image in a tall hero keeps every face at its original aspect.
            // The surrounding hero treatment/gradient, rather than the image, fills the spare height.
            val wideFallback = false
            AsyncImage(request, null, Modifier.fillMaxSize(),
                alignment = if (wideFallback) Alignment.TopCenter else artworkAlignment,
                contentScale = if (wideFallback) ContentScale.Fit else ContentScale.Crop,
                alpha = if (accepted.value) 1f else 0f,
                onSuccess = { state ->
                    if (attempt == index && latestImages == images) {
                        val decoded = state.result.image
                        val wideEnough = decoded.width > decoded.height && decoded.height > 0
                        val portraitOrSquare = decoded.width > 0 && decoded.height >= decoded.width
                        val matchesRole = when (choice?.role) {
                            LocalArtworkRole.BACKDROP -> wideEnough
                            LocalArtworkRole.POSTER -> if (portraitOnly) isPortraitArtwork(decoded.width, decoded.height) else portraitOrSquare
                            LocalArtworkRole.LOGO -> false // Marks have a separate foreground loader.
                            null -> useFrame
                        }
                        if (!matchesRole) {
                            if (useFrame) frameFailed = true else index++
                        } else {
                            accepted.value = true
                            acceptedPainter = state.painter
                            acceptedWide = wideFallback
                            val logoAllowed = choice?.logoAllowed ?: true
                            if (portraitOnly) {
                                if (request != null) continuity?.put(title, AcceptedHeroArtwork(state.painter, wideFallback, logoAllowed, image as? Uri))
                                onBrandingResolved(logoAllowed)
                            }
                            onResolved(image as? Uri)
                        }
                    }
                },
                onError = {
                    if (attempt == index && latestImages == images && !useFrame) index++
                    if (useFrame) frameFailed = true
                })
        }
    }
}

/** A quiet, stable poster when the library has no usable portrait artwork. */
@Composable
private fun HeroArtworkPlaceholder(title: String) {
    Box(
        Modifier.fillMaxSize().background(Brush.verticalGradient(
            listOf(Color(0xFF343442), Color(0xFF252630), Color(0xFF19181B)),
        )).clearAndSetSemantics { },
        contentAlignment = Alignment.Center,
    ) {
        val shape = RoundedCornerShape(18.dp)
        Box(
            Modifier.size(84.dp, 120.dp).clip(shape)
                .background(Brush.verticalGradient(listOf(Color(0xFF464656), Color(0xFF30313B))))
                .border(1.dp, Color.White.copy(alpha = .13f), shape),
            contentAlignment = Alignment.Center,
        ) {
            Text(personInitials(title), color = Color.White.copy(alpha = .65f),
                style = MaterialTheme.typography.headlineMedium)
        }
    }
}

private fun LocalTitle.caption(): String = listOfNotNull(
    if (isSeries) "TV Show" else "Movie",
    year?.toString(),
).joinToString(" · ")

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun TitlePage(
    tree: String,
    title: LocalTitle,
    resolver: LocalArtworkResolver?,
    onPlay: (DiscoveredLocalMedia, Uri?) -> Unit,
    onHide: () -> Unit,
    onBack: () -> Unit,
    otherTitles: List<LocalTitle>,
    genres: Map<String, List<String>>,
    indexedMedia: List<DiscoveredLocalMedia>,
    resume: Map<String, PlaybackResumePoint>,
    dockScroll: CinemaDockScrollState,
    dockDirection: CinemaDockDirection,
    active: Boolean,
    backdrop: LayerBackdrop,
    onRelated: (LocalTitle) -> Unit,
    onPlayFromControl: (DiscoveredLocalMedia, Uri?, PlaybackLaunchOrigin?) -> Unit,
    catalogueFetch: (String) -> org.json.JSONObject,
    watchProgress: TitleWatchProgress? = null,
    onMarkTitleWatched: ((LocalTitle, Boolean) -> Unit)? = null,
    movieEditions: ConfirmedEditionGroup? = null,
    preferredCopy: DiscoveredLocalMedia? = null,
    onChooseEdition: (suspend (ConfirmedEditionGroup, DiscoveredLocalMedia) -> Boolean)? = null,
    navigationAnchorKey: String = title.key,
    episodeVersionsReady: Boolean = false,
    allowAmbientTrailer: Boolean = false,
    onPrepareOpening: (suspend (String, DiscoveredLocalMedia) -> Unit)? = null,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val metadata = rememberCinemaMetadata(tree, title)
    val listing = metadata.listing
    val addonMeta = rememberAddonTitleMetadata(listing?.id, title.isSeries)
    var showRatingsSheet by remember(title.key) { mutableStateOf(false) }
    val imdbSnapshot = LocalImdbSnapshot.current
    val availableRatings = remember(metadata.score, listing?.id, imdbSnapshot, addonMeta) {
        val seen = linkedMapOf<String, RatingCardItem>()
        metadata.score?.let { score ->
            val snapRating = listing?.id?.let { imdbSnapshot?.ratings?.get(it) }
            seen["imdb"] = RatingCardItem(
                source = "IMDb",
                scoreText = String.format(java.util.Locale.US, "%.1f", score.value),
                accentColor = Color(0xFFF5C518),
                scoreColor = Color.White,
                voteCount = snapRating?.votes?.toLong(),
                snapshotDate = imdbSnapshot?.let { java.text.DateFormat.getDateInstance().format(java.util.Date(it.importedAt)) },
                detailNote = score.source,
            )
        }
        addonMeta?.toRatingCards().orEmpty().forEach { card ->
            val key = card.source.lowercase(java.util.Locale.ROOT)
            if (key == "imdb" && seen.containsKey("imdb")) {
                val existing = seen.getValue("imdb")
                if (existing.voteCount == null && card.voteCount != null) {
                    seen["imdb"] = existing.copy(voteCount = card.voteCount)
                }
            } else {
                seen.putIfAbsent(key, card)
            }
        }
        seen.values.toList()
    }
    LaunchedEffect(tree, title.key, listing?.id) {
        listing?.id?.let { loadTitleCredits(context.applicationContext, tree, title, it) }
    }
    var onlineQuery by rememberSaveable(tree, title.key) { mutableStateOf(title.title) }
    var matches by remember(tree, title.key) { mutableStateOf(emptyList<ListingMatch>()) }
    var manualSuggestions by remember(tree, title.key) { mutableStateOf<List<PortableManualMatch>?>(null) }
    var suggestionResultId by remember(tree, title.key) { mutableStateOf<String?>(null) }
    var searching by remember(tree, title.key) { mutableStateOf(false) }
    var feedback by remember(tree, title.key) { mutableStateOf("") }
    var showLookup by rememberSaveable(tree, title.key) { mutableStateOf(false) }
    var confirmHide by rememberSaveable(tree, title.key) { mutableStateOf(false) }
    var matchReset by remember(tree, title.key) { mutableStateOf<ManualMatchResetTarget?>(null) }
    var showPosterChoices by remember(tree, title.key) { mutableStateOf(false) }
    var showHeroPresentation by rememberSaveable(tree, title.key) { mutableStateOf(false) }
    var requestToken by remember(tree, title.key) { mutableIntStateOf(0) }
    fun request(action: suspend () -> Unit) {
        val token = ++requestToken
        searching = true
        feedback = ""
        scope.launch {
            try {
                action()
            } catch (_: java.io.IOException) {
                if (requestToken == token) feedback = "Cinemeta is unavailable. Try again."
            } catch (_: org.json.JSONException) {
                if (requestToken == token) feedback = "Cinemeta returned an unreadable listing."
            } finally {
                if (requestToken == token) searching = false
            }
        }
    }
    val listState = key(title.key) { rememberLazyListState() }
    val revealLookupInset = with(LocalDensity.current) { WindowInsets.statusBars.getTop(this) + 64.dp.roundToPx() }
    val showsVersions = movieEditions != null && onChooseEdition != null
    suspend fun revealLookup() = listState.animateScrollToItem(if (showsVersions) 2 else 1, scrollOffset = -revealLookupInset)
    val detailEdgeProgressValue = rememberGlasmioHeaderScrollEdgeState(listState, distance = 80.dp)
    val detailDockObserver = rememberCatalogueDockObserver(listState, dockDirection, dockScroll, active)
    val playFile = remember(title, resume, preferredCopy) {
        preferredCopy ?: LocalCatalogue.continueWatching(listOf(title), resume).firstOrNull()?.media ?: title.files.first()
    }
    var showVersions by remember(tree, title.key, movieEditions?.identity) { mutableStateOf(false) }
    var savingVersion by remember(tree, title.key, movieEditions?.identity) { mutableStateOf(false) }
    var versionError by remember(tree, title.key, movieEditions?.identity) { mutableStateOf(false) }
    val facts by produceState<LocalTrackFacts?>(null, tree, playFile, indexedMedia) {
        value = null
        value = readLocalTrackFacts(context.applicationContext, tree, playFile, indexedMedia)
    }
    val related = remember(title.key, otherTitles, genres) {
        val tags = genres[title.key].orEmpty().toSet()
        otherTitles.filter { entry -> genres[entry.key].orEmpty().any { it in tags } }
            .sortedWith(compareByDescending<LocalTitle> { entry -> genres[entry.key].orEmpty().count { it in tags } }
                .thenBy { it.title }.thenBy { it.key }).take(12)
    }
    var showCredits by rememberSaveable(title.key) { mutableStateOf(false) }
    var creditFromRail by rememberSaveable(title.key) { mutableStateOf(false) }
    var person by remember(title.key) { mutableStateOf<TitleCredit?>(null) }
    val creditScroll = key(title.key) { rememberLazyListState() }
    var showLanguages by rememberSaveable(title.key) { mutableStateOf(false) }
    var audioLanguages by rememberSaveable(title.key) { mutableStateOf(false) }
    var showSynopsis by rememberSaveable(title.key) { mutableStateOf(false) }
    var detailMenu by remember(title.key) { mutableStateOf(false) }
    val detailIme = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    val localEpisodes = remember(title.files) {
        title.files.mapNotNull { file ->
            val parsed = MediaNameParser.parse(file.displayName) as? ParsedMediaName.Episode ?: return@mapNotNull null
            (parsed.season to parsed.episode) to file
        }.groupBy({ it.first }, { it.second })
    }
    val episodeVersions = rememberEpisodeVersions(tree, title.key, title.isSeries && episodeVersionsReady, localEpisodes)
    var episodeVersionSlot by remember(tree, title.key, episodeVersions?.provenCandidates) { mutableStateOf<Pair<Int, Int>?>(null) }
    var episodeVersionSaving by remember(tree, title.key) { mutableStateOf(false) }
    var episodeVersionError by remember(tree, title.key) { mutableStateOf(false) }
    val onlineEpisodes = remember(listing) {
        listing?.episodes.orEmpty().associateBy { it.season to it.number }
    }
    val seasons = remember(localEpisodes, onlineEpisodes) {
        (localEpisodes.keys + onlineEpisodes.keys).map { it.first }.distinct().sorted()
    }
    var requestedSeason by rememberSaveable(title.key) { mutableStateOf<Int?>(null) }
    val season = requestedSeason?.takeIf { it in seasons } ?: localEpisodes.keys.minOfOrNull { it.first } ?: seasons.firstOrNull()
    var showEpisodeFiles by rememberSaveable(tree, title.key, season) { mutableStateOf(false) }
    val ownedTrailer by key(tree, playFile, indexedMedia) {
        produceState<DiscoveredLocalMedia?>(null) {
            value = withContext(Dispatchers.Default) { LocalTrailerSidecar.select(playFile, indexedMedia) }
        }
    }
    var pendingTrailer by remember(tree, playFile, ownedTrailer) { mutableStateOf(false) }
    var localTrailerUri by remember(tree, playFile, ownedTrailer) { mutableStateOf<Uri?>(null) }
    var localTrailerError by remember(tree, playFile, ownedTrailer) { mutableStateOf(false) }
    fun requestLocalTrailer() {
        if (active && ownedTrailer != null && !pendingTrailer) {
            localTrailerError = false
            pendingTrailer = true
        }
    }
    LaunchedEffect(tree, playFile, ownedTrailer, active, pendingTrailer) {
        if (!active) {
            pendingTrailer = false
            localTrailerUri = null
            return@LaunchedEffect
        }
        val source = ownedTrailer?.takeIf { pendingTrailer } ?: return@LaunchedEffect
        val resolved = try {
            SafLocalMediaSource(context.applicationContext, Uri.parse(tree)).resolveTrailer(playFile, source)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            null
        }
        currentCoroutineContext().ensureActive()
        localTrailerUri = resolved
        localTrailerError = resolved == null
        pendingTrailer = false
    }
    val foreground = rememberTrailerHeroForeground()
    val heroInView by remember(listState) {
        derivedStateOf {
            val info = listState.layoutInfo
            val item = info.visibleItemsInfo.firstOrNull { it.key == "title-header" }
            !listState.isScrollInProgress && item != null &&
                trailerHeroViewportReady(item.size, item.offset, info.viewportStartOffset, info.viewportEndOffset)
        }
    }
    var suppressHeroForMovie by remember(tree, playFile) { mutableStateOf(false) }
    val ambientEligible = active && foreground && allowAmbientTrailer && heroInView &&
        LocalPlayerAppearance.current.artworkMotion && !LocalReduceMotion.current &&
        !pendingTrailer && localTrailerUri == null && !suppressHeroForMovie && !detailMenu && !detailIme &&
        !showSynopsis && !showCredits && !showLanguages && !showVersions && !showPosterChoices &&
        person == null && episodeVersionSlot == null && !confirmHide && matchReset == null
    val openingPrepare by rememberUpdatedState(onPrepareOpening)
    val openingEligible = onPrepareOpening != null && title.isSeries && active && foreground && heroInView &&
        allowAmbientTrailer && ownedTrailer == null && !pendingTrailer && localTrailerUri == null &&
        !suppressHeroForMovie && !detailMenu && !detailIme && !showSynopsis && !showCredits &&
        !showLanguages && !showVersions && !showPosterChoices && person == null && episodeVersionSlot == null &&
        !confirmHide && matchReset == null
    LaunchedEffect(tree, playFile, listing?.id, listing?.manualMatchLocked, openingEligible) {
        if (openingEligible) {
            delay(2_400L)
            openingPrepare?.invoke(tree, playFile)
        }
    }
    val heroTrailerUri by key(tree, playFile, ownedTrailer, ambientEligible) {
        produceState<Uri?>(null) {
            val source = ownedTrailer?.takeIf { ambientEligible } ?: return@produceState
            delay(700L) // A settled hero only; leave scrolling and primary playback alone.
            value = try {
                SafLocalMediaSource(context.applicationContext, Uri.parse(tree)).resolveTrailer(playFile, source)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                null
            }
        }
    }
    val useGlass = LocalLiquidGlassEnabled.current && isGlassSupported() && !LocalReduceDynamicBlur.current
    val overscroll = rememberArtworkOverscroll(LocalPlayerAppearance.current.artworkMotion && !LocalReduceMotion.current)
    val pageInk = cinemaCanvasColor(LocalPlayerAppearance.current.amoledBackgrounds)
    val edgeEnabled = useGlass && LocalPlayerAppearance.current.progressiveBlur && !detailIme
    val preview by key(resolver, title.key, playFile) {
        produceState<Uri?>(null) { value = resolver?.findVideoFrame(title.copy(files = listOf(playFile))) }
    }
    Box(Modifier.fillMaxSize()) {
    Box(Modifier.fillMaxSize()) {
    GlasmioBackdropProvider(backdrop = emptyBackdrop()) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().nestedScroll(detailDockObserver)
            .semantics { testTag = "cinema-title-details"; testTagsAsResourceId = true }
            .then(if (useGlass) Modifier.layerBackdrop(backdrop, reuseContent = true).trackBackdropPosition(backdrop) else Modifier)
            .background(pageInk)
            .then(if (detailIme) Modifier.imePadding() else Modifier),
        state = listState,
        flingBehavior = rememberGlasmioFlingBehavior(),
        overscrollEffect = overscroll,
        contentPadding = PaddingValues(bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item(key = "title-header") {
            DetailHeader(tree, title, resolver, listing, listState, { origin, localArtwork ->
                suppressHeroForMovie = true
                onPlayFromControl(playFile, preview ?: localArtwork, origin)
            },
                localResumeAvailable(resume[playFile.documentId]?.positionMs), pull = { overscroll?.pullDownPx ?: 0f },
                onSynopsis = { showSynopsis = true }, navigationAnchorKey = navigationAnchorKey,
                ambientTrailer = heroTrailerUri.takeIf { ambientEligible }, addonMeta = addonMeta)
        }
        if (showsVersions) item(key = "local-versions") {
            Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp).heightIn(min = 52.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Text(playFile.displayName, Modifier.weight(1f), maxLines = 2, overflow = TextOverflow.Ellipsis,
                    color = Muted, style = MaterialTheme.typography.bodyMedium)
                TextButton(onClick = { showVersions = true }) { Text(stringResource(R.string.player_local_versions)) }
            }
        }
        if (showLookup) item {
            Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Find artwork and details", Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge)
                Text("Search sends this title to Cinemeta. Your video files stay on this device.", color = Muted, style = MaterialTheme.typography.bodyMedium)
                if (listing?.manualMatchLocked == true) {
                    Text("Manual match locked. Library refreshes keep your choice.", color = Muted,
                        style = MaterialTheme.typography.bodyMedium)
                }
                CinemaSearchField(onlineQuery, { onlineQuery = it }, "Title to look up", emptyBackdrop(), floating = { 0f })
                GlasmioButton(
                    enabled = onlineQuery.isNotBlank(),
                    loading = searching,
                    backdrop = emptyBackdrop(),
                    sampleBackdrop = false,
                    emphasis = GlassEmphasis.Prominent,
                    size = GlasmioButtonSize.Medium,
                    onClick = {
                        val term = onlineQuery.trim()
                        manualSuggestions = null
                        suggestionResultId = null
                        matches = emptyList()
                        request {
                            matches = findListings(title, term, catalogueFetch)
                            if (matches.isEmpty()) feedback = "No results. Try a shorter title."
                        }
                    },
                ) { Text("Search Cinemeta") }
                if (manualSuggestions == null) TextButton(
                    enabled = !searching,
                    onClick = {
                        matches = emptyList()
                        suggestionResultId = null
                        request {
                            manualSuggestions = PortableBackupRuntime.recovery(context).withSettledStores {
                                ImportedPortableManualMatches.read(context).filter { it.identity.isSeries == title.isSeries }
                            }
                        }
                    },
                ) { Text(stringResource(R.string.portable_open_saved_matches)) }
                else {
                    TextButton(enabled = !searching, onClick = { manualSuggestions = null }) {
                        Text(stringResource(R.string.portable_hide_saved_matches))
                    }
                    val choices = manualSuggestions.orEmpty()
                    Text(stringResource(
                        if (choices.isEmpty()) R.string.portable_no_saved_matches else R.string.portable_pick_saved_match,
                    ), color = Muted, style = MaterialTheme.typography.bodyMedium)
                }
                if (searching) LinearProgressIndicator(Modifier.fillMaxWidth())
                if (feedback.isNotEmpty()) Text(feedback, color = Muted)
                if (matches.isNotEmpty()) Text("Choose the matching title", style = MaterialTheme.typography.titleMedium)
            }
        }
        if (showLookup) items(manualSuggestions.orEmpty(), key = { "saved-match:${it.identity.key}" }) { suggestion ->
            ListItem(
                headlineContent = { Text(suggestion.identity.imdbId) },
                modifier = Modifier.clip(RoundedCornerShape(16.dp)).clickable(enabled = !searching, role = Role.Button) {
                    manualSuggestions = null
                    matches = emptyList()
                    request {
                        val verified = resolveSavedManualMatch(title, suggestion.identity, catalogueFetch)
                        if (verified == null) {
                            feedback = context.getString(R.string.portable_saved_match_unavailable)
                        } else {
                            suggestionResultId = verified.id
                            matches = listOf(verified)
                        }
                        // The saved list is gone; bring its review/result back into view.
                        listState.scrollToItem(if (showsVersions) 2 else 1)
                    }
                },
                colors = ListItemDefaults.colors(containerColor = Panel),
            )
        }
        if (showLookup) items(matches.distinctBy { it.id }, key = { "listing:${it.id}" }) { match ->
            ListItem(
                headlineContent = { Text(match.name) },
                supportingContent = if (match.year.isBlank()) null else ({ Text(match.year) }),
                leadingContent = {
                    AsyncImage(
                        match.poster.takeIf(String::isNotBlank),
                        null,
                        Modifier.size(36.dp, 54.dp).clip(RoundedCornerShape(5.dp)).background(Ink),
                        contentScale = ContentScale.Crop,
                    )
                },
                modifier = Modifier.clip(RoundedCornerShape(16.dp)).clickable(enabled = !searching, role = Role.Button) {
                    request {
                        saveListing(context, tree, title, match, requireCurrentSelection = true, fetch = catalogueFetch)
                        suggestionResultId = null
                        matches = emptyList()
                        feedback = "Artwork and details updated."
                    }
                },
                colors = ListItemDefaults.colors(containerColor = Panel),
            )
        }
        item(key = "video-preview") {
            preview?.let { image ->
                var coordinates by remember(playFile.documentId) { mutableStateOf<LayoutCoordinates?>(null) }
                val playPreview: () -> Unit = {
                    suppressHeroForMovie = true
                    onPlayFromControl(playFile, image, coordinates.playbackOrigin())
                }
                Column(Modifier.padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Keep the play affordance above the image so the floating dock does not
                    // cover it on compact screens. The preview still remains tappable.
                    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        .semantics { testTag = "cinema-local-preview-play"; testTagsAsResourceId = true }
                        .clickable(role = Role.Button, onClickLabel = "Play local video", onClick = playPreview),
                        verticalAlignment = Alignment.CenterVertically) {
                        Text("Play from local still", Modifier.weight(1f).semantics { heading() },
                            style = MaterialTheme.typography.titleLarge)
                        Box(Modifier.size(32.dp).clip(CircleShape).background(Panel), contentAlignment = Alignment.Center) {
                            PlayerGlyphIcon(PlayerGlyph.PLAY, null, tint = Color.White, size = 15.dp)
                        }
                    }
                    var frameRatio by remember(playFile.documentId) { mutableStateOf(16f / 9f) }
                    Box(Modifier.fillMaxWidth().aspectRatio(frameRatio).onGloballyPositioned { coordinates = it }
                        .clip(RoundedCornerShape(16.dp)).background(Color.Black)
                        .clickable(role = Role.Button, onClickLabel = "Play local video", onClick = playPreview)) {
                        AsyncImage(
                            model = image,
                            contentDescription = "Frame from ${title.title}",
                            modifier = Modifier.matchParentSize(),
                            contentScale = if (frameRatio in 1.6f..2.4f) ContentScale.Crop else ContentScale.Fit,
                            onSuccess = { state ->
                                val img = state.result.image
                                if (img.height > 0) {
                                    frameRatio = (img.width.toFloat() / img.height).coerceIn(1.33f, 2.39f)
                                }
                            },
                        )
                    }
                    Text("Still frame from your local video", color = Muted, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        if (title.isSeries && season != null) {
            item(key = "season-menu") {
                SeasonSelector(
                    seasons, season,
                    // The catalogue supplies episode stills, not verified season posters.
                    artwork = { listing?.poster },
                    menuBackdrop = backdrop,
                    onChange = { requestedSeason = it },
                )
            }
            val rows = (localEpisodes.keys + onlineEpisodes.keys).filter { it.first == season }.distinct().sortedBy { it.second }
                .flatMap { slot ->
                    val copies = localEpisodes[slot].orEmpty()
                    val candidates = episodeVersions?.provenCandidates?.get(slot)
                    val record = candidates?.let { episodeVersions?.records?.get(it.slotKey) }
                    val preferred = candidates?.let { record?.chosenFile(it) }
                    when {
                        copies.isEmpty() -> listOf(Triple(slot, null, false))
                        preferred == null || candidates == null || record == null -> copies.map { Triple(slot, it, false) }
                        else -> listOf(Triple(slot, preferred, true)) +
                            copies.filterNot { it in record.activeCopies(candidates) }.map { Triple(slot, it, false) }
                    }
                }
            item(key = "episode-rail:$season") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Episodes", Modifier.padding(horizontal = 18.dp).semantics { heading() },
                        style = MaterialTheme.typography.titleLarge)
                    LazyRow(contentPadding = PaddingValues(horizontal = 18.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        val slots = rows.groupBy { it.first }.entries.toList()
                        items(slots, key = { "episode-card:${it.key.first}:${it.key.second}" }) { (slot, versions) ->
                            val local = versions.firstOrNull { it.third }?.second
                                ?: versions.singleOrNull()?.second
                            val episode = onlineEpisodes[slot]?.takeUnless { localEpisodes[slot].orEmpty().size > 1 && versions.none { it.third } }
                            val image = episode?.image?.takeIf(String::isNotBlank)
                            var imageFailed by remember(tree, title.key, slot, local, image) { mutableStateOf(false) }
                            val frame by key(tree, title.key, slot, local, image, imageFailed) {
                                produceState<Uri?>(null) {
                                    if ((image == null || imageFailed) && local != null) {
                                        value = resolver?.findVideoFrame(title.copy(files = listOf(local)))
                                    }
                                }
                            }
                            var coordinates by remember(slot) { mutableStateOf<LayoutCoordinates?>(null) }
                            val saved = local?.let { resume[it.documentId] }
                            EpisodeCard(
                                number = slot.second, episode = episode,
                                image = if (imageFailed) frame else image ?: frame,
                                width = catalogueEpisodeWidth(androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp).dp,
                                durationMs = saved?.durationMs,
                                progress = saved?.let { catalogueResumeProgress(it.positionMs, it.durationMs) },
                                onImageError = { if (image != null && !imageFailed) imageFailed = true },
                                onPositioned = { coordinates = it },
                                onPlay = local?.let { file -> {
                                    suppressHeroForMovie = true
                                    onPlayFromControl(file, frame, coordinates.playbackOrigin())
                                } },
                                onFiles = { showEpisodeFiles = true },
                                menuBackdrop = backdrop,
                            )
                        }
                    }
                    TextButton(onClick = { showEpisodeFiles = !showEpisodeFiles }, modifier = Modifier.padding(horizontal = 18.dp)) {
                        Text(if (showEpisodeFiles) "Hide episode files" else "Show all episode files")
                    }
                }
            }
            if (showEpisodeFiles) items(rows, key = { (slot, local, grouped) ->
                "episode:${slot.first}:${slot.second}:${if (grouped) "confirmed" else local?.let { "file:${it.documentId}" } ?: "listing"}"
            }) { (episodeKey, local, grouped) ->
                val candidates = episodeVersions?.provenCandidates?.get(episodeKey)
                val record = candidates?.let { episodeVersions?.records?.get(it.slotKey) }
                val original = localEpisodes[episodeKey].orEmpty()
                val ambiguous = original.size > 1
                val canManage = candidates != null && (grouped || (record == null && original.firstOrNull() == local))
                // Same filename coordinate is not proof they are different versions of the same episode.
                val online = onlineEpisodes[episodeKey]?.takeUnless { ambiguous }
                val titleText = if (ambiguous && !grouped && local != null) local.displayName
                    else online?.name?.takeIf(String::isNotBlank) ?: "Episode ${episodeKey.second}"
                val onlineImage = online?.image?.takeIf(String::isNotBlank)
                var onlineImageFailed by remember(tree, title.key, episodeKey, local, onlineImage) { mutableStateOf(false) }
                val useLocalFrame = onlineImage == null || onlineImageFailed
                // Restart with no bitmap when the row, tree, or file revision changes.
                val localFrame by key(tree, title.key, episodeKey, local, resolver, useLocalFrame) {
                    produceState<Uri?>(null) {
                        if (useLocalFrame && local != null) {
                            value = resolver?.findVideoFrame(title.copy(files = listOf(local)))
                        }
                    }
                }
                val image: Any? = if (useLocalFrame) localFrame else onlineImage
                var episodeCoordinates by remember(local?.documentId) { mutableStateOf<LayoutCoordinates?>(null) }
                // Keep the management action below the row so compact widths and
                // larger fonts can use the full text column for the exact filename.
                Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp)
                    .clip(RoundedCornerShape(16.dp)).background(Panel)) {
                    ListItem(
                        headlineContent = { Text(titleText, maxLines = 2, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleMedium) },
                        supportingContent = {
                            Text(when {
                                grouped -> stringResource(R.string.player_episode_with_confirmed_versions,
                                    episodeKey.second, record?.revisions?.size ?: 0)
                                ambiguous -> stringResource(R.string.player_ambiguous_local_episode, episodeKey.second)
                                local == null -> "Episode ${episodeKey.second} · Artwork and details only"
                                else -> "Episode ${episodeKey.second} · Play"
                            })
                        },
                        leadingContent = {
                            AsyncImage(
                                image, null,
                                Modifier.size(92.dp, 52.dp).onGloballyPositioned { episodeCoordinates = it }.clip(RoundedCornerShape(8.dp)).background(Ink),
                                contentScale = ContentScale.Crop,
                                onError = { if (!useLocalFrame) onlineImageFailed = true },
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                            .semantics { testTag = "cinema-episode-row"; testTagsAsResourceId = true }
                            .clickable(enabled = local != null, role = Role.Button) { local?.let {
                                suppressHeroForMovie = true
                                onPlayFromControl(it, localFrame, episodeCoordinates.playbackOrigin())
                            } },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                    )
                    if (canManage) {
                        val details = stringResource(if (grouped) R.string.player_local_versions else R.string.player_confirm_episode_versions)
                        TextButton(
                            onClick = {
                                episodeVersionError = false
                                episodeVersionSlot = episodeKey
                            },
                            modifier = Modifier.align(Alignment.End).padding(end = 10.dp)
                                .semantics { contentDescription = details },
                        ) {
                            Text(details)
                        }
                    }
                }
            }
        }
        if (related.isNotEmpty()) item(key = "related") { PosterShelf("Related", "related:${title.key}", tree, related, resolver, onOpen = onRelated) }
        val credits = listing?.credits.orEmpty()
        if (credits.isNotEmpty()) item(key = "cast") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Cast & Crew", Modifier.weight(1f).semantics { heading() }, style = MaterialTheme.typography.titleLarge)
                    IconButton(onClick = { showCredits = true }) { PlayerGlyphIcon(PlayerGlyph.CHEVRON_RIGHT, "View all cast and crew") }
                }
                LazyRow(contentPadding = PaddingValues(horizontal = 18.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(credits) { credit ->
                        CreditPortrait(credit) {
                            person = credit
                            creditFromRail = true
                            showCredits = true
                        }
                    }
                }
                if (listing?.tvMazeCredits == true) TvMazeCreditSource()
            }
        }
        if (metadata.synopsis != null || metadata.genres.isNotEmpty() || availableRatings.isNotEmpty()) item(key = "about") {
            Column(Modifier.padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("About", style = MaterialTheme.typography.titleLarge)
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Panel).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(title.title, style = MaterialTheme.typography.titleMedium)
                    metadata.genres.takeIf { it.isNotEmpty() }?.let { Text(it.joinToString(" · "), color = Muted) }
                    if (availableRatings.isNotEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(role = Role.Button) { showRatingsSheet = true },
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Ratings", style = MaterialTheme.typography.titleSmall, color = Color.White)
                                Spacer(Modifier.width(4.dp))
                                PlayerGlyphIcon(PlayerGlyph.CHEVRON_RIGHT, null, size = 14.dp, tint = Muted)
                            }
                            AdaptiveRatingsBento(ratings = availableRatings, awardsText = addonMeta?.awards)
                        }
                    }
                    metadata.synopsis?.let { synopsis -> ExpandableSynopsis(synopsis, { showSynopsis = true }, Modifier.padding(top = 2.dp)) }
                }
            }
        }
        item(key = "information") {
            Column(Modifier.padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("Information", style = MaterialTheme.typography.titleLarge)
                DetailFact("Studio", metadata.studio)
                DetailFact("Released", metadata.release ?: title.year?.toString())
                DetailFact("Local file run time", localRuntimeLabel(facts?.runtimeMinutes, facts == null))
                DetailFact("Listed run time", metadata.runtime)
                DetailFact("Rated", metadata.certificate)
                ImdbDetailFact(listing) {
                    showLookup = true
                    scope.launch { revealLookup() }
                }
                DetailFact("Regions of Origin", metadata.regions)
                Text("Languages", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 12.dp))
                val episode = MediaNameParser.parse(playFile.displayName) as? ParsedMediaName.Episode
                if (episode != null) Text("Season ${episode.season}, Episode ${episode.episode}", color = Muted)
                Text("Detected in the selected local file and matching subtitles", color = Muted, style = MaterialTheme.typography.bodySmall)
                DetailTrackFact("Audio", facts?.audio, facts?.complete == true) {
                    audioLanguages = true
                    showLanguages = true
                }
                DetailTrackFact("Subtitles", facts?.subtitles, facts?.complete == true) {
                    audioLanguages = false
                    showLanguages = true
                }
            }
        }
    }
    }
    val statusTopDp = with(LocalDensity.current) { WindowInsets.statusBars.getTop(this).toDp().value }
    if (!detailIme) CinemaScrollEdge(
        backdrop,
        edgeEnabled,
        { detailEdgeProgressValue.value },
        pageInk,
        Modifier.align(Alignment.TopCenter),
        fixedExtentDp = statusTopDp + 88f,
    )
    }
    Row(
        Modifier.align(Alignment.TopCenter).fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack, modifier = Modifier.size(48.dp).cinemaGlass(backdrop, useGlass)) {
            SfIcon(
                SfSymbol.ChevronBack,
                contentDescription = "Back to library",
                size = 20.dp,
                tint = Color.White,
            )
        }
        Text(
            title.title,
            Modifier.weight(1f).padding(horizontal = 8.dp).graphicsLayer {
                alpha = if (listState.firstVisibleItemIndex > 0) 1f
                else {
                    val heroHeight = listState.layoutInfo.visibleItemsInfo.firstOrNull { it.index == 0 }?.size ?: 0
                    if (heroHeight == 0) 0f else ((listState.firstVisibleItemScrollOffset / heroHeight.toFloat() - .45f) / .35f).coerceIn(0f, 1f)
                }
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.titleMedium,
        )
        Box {
            val detailMenuAnchor = rememberGlasmioMenuAnchorState()
            val canMark = onMarkTitleWatched != null && watchProgress != null && watchProgress.canMarkWholeTitle
            val menuCount = 4 + (if (canMark) 1 else 0) + (if (ownedTrailer != null) 1 else 0) + (if (listing?.manualMatchLocked == true) 1 else 0)
            GlasmioMenu(
                expanded = detailMenu,
                onExpandedChange = { detailMenu = it },
                itemCount = menuCount,
                backdrop = backdrop,
                menuAnchorState = detailMenuAnchor,
                anchor = { onClick ->
                    IconButton(
                        onClick = onClick,
                        modifier = Modifier.size(48.dp).cinemaGlass(backdrop, useGlass)
                            .glasmioMenuAnchor(detailMenuAnchor, onClick)
                            .semantics { contentDescription = "More" },
                    ) {
                        SfIcon(
                            SfSymbol.Ellipsis,
                            contentDescription = null,
                            size = 20.dp,
                            tint = Color.White,
                        )
                    }
                },
            ) { _, close ->
                if (onMarkTitleWatched != null && watchProgress != null && watchProgress.canMarkWholeTitle) {
                    GlasmioMenuItem(
                        stringResource(if (watchProgress.allWatched) R.string.player_mark_unwatched else R.string.player_mark_watched),
                        { close(); onMarkTitleWatched(title, !watchProgress.allWatched) },
                    )
                }
                if (ownedTrailer != null) GlasmioMenuItem(
                    "Watch local trailer",
                    { close(); requestLocalTrailer() },
                    enabled = active && !pendingTrailer,
                )
                GlasmioMenuItem("Find artwork and details", {
                    close()
                    showLookup = !showLookup
                    if (showLookup) scope.launch { revealLookup() }
                })
                GlasmioMenuItem("Choose local poster", {
                    close()
                    showPosterChoices = true
                }, enabled = resolver != null)
                GlasmioMenuItem("Artwork presentation", {
                    close()
                    showHeroPresentation = true
                })
                if (listing?.manualMatchLocked == true) {
                    GlasmioMenuItem("Reset manual match", {
                        close()
                        scope.launch {
                            val target = prepareManualMatchReset(context, tree, title)
                            if (target != null) matchReset = target else {
                                showLookup = true
                                feedback = "The saved match or selected library changed."
                                revealLookup()
                            }
                        }
                    }, enabled = !searching)
                }
                GlasmioMenuItem("Hide from library", { close(); confirmHide = true }, destructive = true)
            }
        }
    }
    }
    if (active) localTrailerUri?.let { uri ->
        LocalTrailerDialog(uri, reduceMotion = LocalReduceMotion.current) { localTrailerUri = null }
    }
    if (showHeroPresentation) {
        HeroPresentationSheet(tree, title.key, rememberHeroPresentationOverride(tree, title.key)) {
            showHeroPresentation = false
        }
    }
    if (showPosterChoices && resolver != null) {
        LocalPosterChoiceSheet(tree, title, resolver) { showPosterChoices = false }
    }
    matchReset?.let { expected ->
        Confirmation("Reset manual match?",
            "Remove the locked details and artwork for this title. Your video and watch history stay unchanged.",
            onConfirm = {
                scope.launch {
                    val cleared = resetManualMatch(context, tree, title, expected)
                    showLookup = true
                    matches = emptyList()
                    feedback = if (cleared) "Manual match reset." else "The saved match changed or could not be reset."
                    revealLookup()
                }
            },
            onCancel = { matchReset = null })
    }
    if (showVersions && movieEditions != null && onChooseEdition != null) {
        CinemaEditionPicker(tree, movieEditions.copies, playFile, indexedMedia, savingVersion, versionError, { copy ->
            if (!savingVersion) {
                savingVersion = true
                versionError = false
                scope.launch {
                    try {
                        if (onChooseEdition(movieEditions, copy)) showVersions = false else versionError = true
                    } finally {
                        savingVersion = false
                    }
                }
            }
        }) { if (!savingVersion) { showVersions = false; versionError = false } }
    }
    val managedEpisodeSlot = episodeVersionSlot?.let { episodeVersions?.provenCandidates?.get(it) }
    if (managedEpisodeSlot != null && episodeVersions != null) {
        val proof = episodeVersions.records[managedEpisodeSlot.slotKey]
        val active = proof?.chosenFile(managedEpisodeSlot)
        fun dismissEpisodeDialog() {
            if (!episodeVersionSaving) {
                episodeVersionSlot = null
                episodeVersionError = false
            }
        }
        fun episodeChange(change: suspend () -> Boolean) {
            if (!episodeVersionSaving) {
                episodeVersionSaving = true
                episodeVersionError = false
                scope.launch {
                    try {
                        if (change()) episodeVersionSlot = null else episodeVersionError = true
                    } finally {
                        episodeVersionSaving = false
                    }
                }
            }
        }
        if (proof != null && active != null) {
            CinemaEditionPicker(tree, proof.activeCopies(managedEpisodeSlot), active, indexedMedia,
                episodeVersionSaving, episodeVersionError,
                choose = { copy -> episodeChange { episodeVersions.choose(managedEpisodeSlot, proof, copy) } },
                removeGroup = { episodeChange { episodeVersions.unlink(managedEpisodeSlot) } },
                dismiss = ::dismissEpisodeDialog)
        } else CinemaConfirmEpisodeVersions(managedEpisodeSlot, episodeVersionSaving, episodeVersionError,
            submit = { checked -> episodeChange { episodeVersions.confirm(managedEpisodeSlot, checked) } },
            dismiss = ::dismissEpisodeDialog)
    }
    if (confirmHide) Confirmation("Hide ${title.title}?", "You can restore it from Settings. Your video and subtitle files stay untouched.", onHide) { confirmHide = false }
    if (showSynopsis) {
        CinemaSynopsisSheet(title.title, metadata.synopsis.orEmpty()) { showSynopsis = false }
    }
    if (showRatingsSheet) {
        RatingsDetailSheet(
            ratings = availableRatings,
            awardsText = addonMeta?.awards,
            onDismiss = { showRatingsSheet = false },
        )
    }
    if (showCredits) {
        val rosterScroll = rememberLazyListState()
        fun backFromRoster() {
            if (person != null) {
                person = null
                if (creditFromRail) { creditFromRail = false; showCredits = false }
            } else showCredits = false
        }
        val useGlassRoster = true
        val personScroll = rememberScrollState()
        val rosterBlur = rememberGlasmioHeaderScrollEdge(rosterScroll, distance = 56.dp)
        val rosterContent: @Composable () -> Unit = {
            val sheetTop = LocalGlasmioSheetContentPadding.current.calculateTopPadding()
            Surface(Modifier.fillMaxSize(), color = Color.Transparent) {
                Column(Modifier.fillMaxSize().navigationBarsPadding().padding(top = sheetTop)) {
                    BackHandler { backFromRoster() }
                    val selected = person
                    if (selected != null) {
                        Column(Modifier.verticalScroll(personScroll).padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            CreditImage(selected)
                            Text(selected.role.ifBlank { "Cast" }, color = Muted)
                            if (listing?.tvMazeCredits == true) TvMazeCreditSource()
                            if (listing?.wikidataCredits == true) Text("Credits from Wikidata", color = Muted)
                            if (selected.portraitCredit.isNotBlank()) {
                                Text(selected.portraitCredit, color = Muted)
                                if (selected.portraitPage.isNotBlank()) TextButton(onClick = {
                                    try { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(selected.portraitPage))) }
                                    catch (_: ActivityNotFoundException) { }
                                }) { Text("Photo credit") }
                            }
                        }
                    } else LazyColumn(state = rosterScroll, contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp)) {
                        items(listing?.credits.orEmpty().distinctBy { it.name to it.role }) { credit ->
                            Row(Modifier.fillMaxWidth().heightIn(min = 76.dp).clickable { person = credit }
                                .padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                CreditImage(credit)
                                Column(Modifier.weight(1f)) {
                                    Text(credit.name, style = MaterialTheme.typography.titleMedium)
                                    Text(credit.role.ifBlank { "Cast" }, color = Muted, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                            HorizontalDivider(Modifier.padding(start = 68.dp), color = Color.White.copy(alpha = .12f))
                        }
                    }
                }
            }
        }
        com.mangoloads.player.ui.theme.PlayerSheetGlassColors {
        GlasmioBottomSheet(
            onDismissRequest = { person = null; showCredits = false; creditFromRail = false },
            sheetState = rememberGlasmioSheetState(skipPartiallyExpanded = true),
            skipPartiallyExpanded = true,
            title = person?.name ?: "Cast & Crew",
            topBarBlurProgress = rosterBlur,
            topBar = {
                GlasmioSheetTopToolbar(
                    title = person?.name ?: "Cast & Crew",
                    navigation = {
                        GlasmioSheetToolbarButton(onClick = ::backFromRoster) {
                            SfIcon(SfSymbol.ChevronBack, contentDescription = "Back", size = 18.dp, tint = Color.White)
                        }
                    },
                    actions = {
                        GlasmioSheetToolbarButton(onClick = { person = null; showCredits = false; creditFromRail = false }) {
                            SfIcon(SfSymbol.Close, contentDescription = "Close cast", size = 18.dp, tint = Color.White)
                        }
                    },
                )
            },
        ) { rosterContent() }
        }
    }
    if (showLanguages) {
        val closeDetails: () -> Unit = { person = null; showCredits = false; showLanguages = false }
        val subtitleScroll = rememberLazyListState()
        val trackBlur = rememberGlasmioHeaderScrollEdge(if (showCredits) creditScroll else subtitleScroll, distance = 56.dp)
        val sheetTitle = if (showCredits) "Cast & Crew" else if (audioLanguages) "Audio tracks" else "Subtitle tracks"
        val trackContent: @Composable () -> Unit = {
            val sheetTop = LocalGlasmioSheetContentPadding.current.calculateTopPadding()
            val reduceCreditMotion = LocalReduceMotion.current
            val travel = with(LocalDensity.current) { 10.dp.roundToPx() }
            BackHandler(person != null) { person = null }
            Column(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = sheetTop)) {
                AnimatedContent(
                    targetState = person,
                    modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
                    transitionSpec = {
                        if (reduceCreditMotion) {
                            (EnterTransition.None togetherWith ExitTransition.None).using(null)
                        } else {
                            val direction = if (targetState != null) 1 else -1
                            (fadeIn(tween(260, easing = FastOutSlowInEasing), initialAlpha = .76f) +
                                slideInVertically(tween(340, easing = FastOutSlowInEasing)) { direction * travel })
                                .togetherWith(ExitTransition.None)
                        }
                    },
                    label = "Cast person",
                ) { selectedPerson ->
                    val personScroll = rememberLazyListState()
                    Column(
                        Modifier.fillMaxWidth()
                            // AnimatedContent can retain the old body for the size transition.
                            // Only the selected body may draw or expose its accessibility nodes.
                            .drawWithContent { if (selectedPerson == person) drawContent() }
                            .then(if (selectedPerson == person) Modifier else Modifier.clearAndSetSemantics {}),
                    ) {
                        if (selectedPerson != null) {
                            TextButton(onClick = { person = null }, enabled = selectedPerson == person) { Text("Back to Cast & Crew") }
                        }
                        LazyColumn(
                            Modifier.fillMaxWidth().weight(1f, fill = false).padding(top = 18.dp, bottom = 24.dp),
                            state = when {
                                selectedPerson != null -> personScroll
                                showCredits -> creditScroll
                                else -> subtitleScroll
                            },
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            if (selectedPerson != null) item(key = "person") {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    CreditImage(selectedPerson)
                                    Text(selectedPerson.name, style = MaterialTheme.typography.headlineSmall)
                                    Text(selectedPerson.role.ifBlank { "Cast" }, color = Muted)
                                    if (listing?.tvMazeCredits == true) TvMazeCreditSource(enabled = selectedPerson == person)
                                    if (listing?.wikidataCredits == true) Text("Credits from Wikidata", color = Muted)
                                    if (selectedPerson.portraitCredit.isNotBlank()) {
                                        Text(selectedPerson.portraitCredit, color = Muted)
                                        if (selectedPerson.portraitPage.isNotBlank()) TextButton(enabled = selectedPerson == person, onClick = {
                                            try {
                                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(selectedPerson.portraitPage)))
                                            } catch (_: ActivityNotFoundException) {
                                                // Attribution remains visible without a browser.
                                            }
                                        }) { Text("Photo credit") }
                                    }
                                }
                            }
                            else if (showCredits) items(listing?.credits.orEmpty()) { credit ->
                                ListItem(
                                    headlineContent = { Text(credit.name) },
                                    supportingContent = { Text(credit.role.ifBlank { "Cast" }) },
                                    leadingContent = { CreditImage(credit, 64.dp) },
                                    modifier = Modifier.heightIn(min = 74.dp).clickable(enabled = person == null, role = Role.Button) { person = credit },
                                    colors = ListItemDefaults.colors(containerColor = Ink),
                                )
                            }
                            else items((if (audioLanguages) facts?.audio else facts?.subtitles).orEmpty().size) { index ->
                                DetailFact("Track ${index + 1}", (if (audioLanguages) facts?.audio else facts?.subtitles)?.getOrNull(index))
                            }
                        }
                    }
                }
            }
        }
        com.mangoloads.player.ui.theme.PlayerSheetGlassColors {
        GlasmioBottomSheet(
            onDismissRequest = closeDetails,
            sheetState = rememberGlasmioSheetState(skipPartiallyExpanded = true),
            skipPartiallyExpanded = true,
            fitContent = true,
            title = sheetTitle,
            topBarBlurProgress = trackBlur,
            topBar = {
                GlasmioSheetTopToolbar(
                    title = sheetTitle,
                    actions = {
                        GlasmioSheetToolbarButton(onClick = closeDetails) {
                            SfIcon(SfSymbol.Close, contentDescription = "Close sheet", size = 18.dp, tint = Color.White)
                        }
                    },
                )
            },
        ) { trackContent() }
        }
    }
}

@Composable
private fun HeroPresentationSheet(tree: String, titleKey: String, current: HeroPresentationOverride, onClose: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var draft by remember(tree, titleKey, current) { mutableStateOf(current) }
    var saving by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    CinemaActionSheet("Artwork presentation", onClose, body = {
        Text("Title display", style = MaterialTheme.typography.titleMedium)
        for ((option, label) in listOf(
            HeroBranding.AUTOMATIC to "Automatic",
            HeroBranding.SYSTEM_TITLE to "Show app title",
            HeroBranding.PRINTED_TITLE to "Use printed artwork title",
        )) {
            Row(Modifier.fillMaxWidth().clickable { draft = draft.copy(branding = option) },
                verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = draft.branding == option, onClick = { draft = draft.copy(branding = option) })
                Text(label, Modifier.padding(start = 12.dp))
            }
        }
        Text("Crop position", style = MaterialTheme.typography.titleMedium)
        for ((option, label) in listOf(HeroCrop.TOP to "Top", HeroCrop.CENTER to "Center", HeroCrop.BOTTOM to "Bottom")) {
            Row(Modifier.fillMaxWidth().clickable { draft = draft.copy(crop = option) },
                verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = draft.crop == option, onClick = { draft = draft.copy(crop = option) })
                Text(label, Modifier.padding(start = 12.dp))
            }
        }
        if (failed) Text("The selected library is no longer available.", color = Muted)
    }) {
        TextButton(onClick = onClose, enabled = !saving) { Text("Cancel") }
        TextButton(enabled = !saving, onClick = {
            saving = true
            scope.launch {
                if (saveHeroPresentationOverride(context, tree, titleKey, draft)) onClose()
                else { failed = true; saving = false }
            }
        }) { Text("Save") }
    }
}

@Composable
private fun DetailFact(label: String, value: String?) {
    if (value.isNullOrBlank()) return
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(label, style = MaterialTheme.typography.labelLarge)
        Text(value, color = Muted, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun TvMazeCreditSource(enabled: Boolean = true) {
    val context = LocalContext.current
    TextButton(enabled = enabled, onClick = {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.tvmaze.com/api")))
        } catch (_: ActivityNotFoundException) {
            // Attribution stays visible without a browser.
        }
    }) { Text("Credits and portraits by TVmaze", style = MaterialTheme.typography.labelSmall) }
}

@Composable
private fun LocalPosterChoiceSheet(
    tree: String, title: LocalTitle, resolver: LocalArtworkResolver, onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val pinned = rememberLocalPosterToken(tree, title.key)
    var busy by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf("") }
    val choices by produceState<List<Uri>?>(null, resolver, title) {
        value = localPosterOptions(resolver, title)
    }
    fun store(choice: Uri?) {
        if (busy) return
        busy = true
        scope.launch {
            if (setLocalPoster(context, tree, title, choice)) onDismiss()
            else {
                busy = false
                feedback = "The folder or poster is no longer readable."
            }
        }
    }
    CinemaPosterActionSheet("Choose local poster", onDismiss, body = {
        val options = choices
        when {
            options == null -> ScanIndicator("Checking local posters…")
            options.isEmpty() -> Text("No matching portrait posters in this folder.", color = Muted)
            else -> LazyColumn(Modifier.heightIn(max = 320.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                itemsIndexed(options, key = { _, uri -> uri }) { index, uri ->
                    val selected = remember(uri, pinned) { pinned != null && localPosterToken(uri) == pinned }
                    // localPosterOptions already verifies portrait dimensions and current scope.
                    // Saving revalidates the grant and candidate before writing.
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Panel)
                        .clickable(enabled = !busy, role = Role.Button,
                            onClickLabel = "Use poster ${index + 1}") { store(uri) }
                        .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        AsyncImage(uri, null, Modifier.size(width = 54.dp, height = 81.dp).clip(RoundedCornerShape(6.dp)),
                            contentScale = ContentScale.Crop)
                        Column {
                            Text("Poster ${index + 1}", style = MaterialTheme.typography.titleMedium)
                            if (selected) Text("Selected", color = Muted, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
        if (feedback.isNotEmpty()) Text(feedback, color = Muted)
    }) {
        if (pinned != null) TextButton(enabled = !busy, onClick = { store(null) }) { Text("Use automatic poster") }
    }
}

@Composable
private fun CreditPortrait(credit: TitleCredit, onOpen: () -> Unit) {
    val fontScale = LocalDensity.current.fontScale.coerceAtLeast(1f)
    Column(
        Modifier.width(96.dp).heightIn(min = 88.dp + 72.dp * fontScale)
            .clickable(role = Role.Button, onClick = onOpen),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CreditImage(credit, 88.dp)
        Text(credit.name, Modifier.padding(top = 6.dp), maxLines = 2, overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.labelLarge, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        if (credit.role.isNotBlank()) Text(credit.role, maxLines = 2, overflow = TextOverflow.Ellipsis,
            color = Muted, style = MaterialTheme.typography.bodySmall,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}

@Composable
private fun CreditImage(credit: TitleCredit, size: androidx.compose.ui.unit.Dp = 60.dp) {
    var portraitFailed by remember(credit.name, credit.role, credit.portrait) { mutableStateOf(false) }
    Box(Modifier.size(size).clip(CircleShape)
        .background(Brush.verticalGradient(listOf(Color(0xFF333742), Color(0xFF2C313A), Color(0xFF23272F)))),
        contentAlignment = Alignment.Center) {
        Text(personInitials(credit.name), Modifier.clearAndSetSemantics {},
            color = Color(0xFFE8EBF1), style = MaterialTheme.typography.headlineSmall)
        if (credit.portrait.isNotBlank() && !portraitFailed) key(credit.portrait) {
            val context = LocalContext.current
            val request = remember(context, credit.portrait) {
                coil3.request.ImageRequest.Builder(context).data(credit.portrait).crossfade(180).build()
            }
            AsyncImage(request, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop,
                onError = { portraitFailed = true })
        }
    }
}

/*
 * Title reveal adapted from brrMusic CoverTransition.kt and DetailScreen.kt
 * at 20be225bed5f188312915fe7a1449d3312e8b338 (GPL-3.0).
 */
@Composable
private fun DetailHeader(
    tree: String,
    title: LocalTitle,
    resolver: LocalArtworkResolver?,
    listing: StoreListing?,
    state: LazyListState,
    onPlay: (PlaybackLaunchOrigin?, Uri?) -> Unit,
    resume: Boolean,
    pull: () -> Float,
    onSynopsis: () -> Unit,
    navigationAnchorKey: String,
    ambientTrailer: Uri? = null,
    addonMeta: AddonTitleMetadata? = null,
) {
    val reduceMotion = LocalReduceMotion.current
    val reveal = remember(title.key) { Animatable(if (reduceMotion) 1f else 0f) }
    LaunchedEffect(reveal, reduceMotion) {
        if (reduceMotion) reveal.snapTo(1f)
        else reveal.animateTo(1f, tween(durationMillis = 320, easing = FastOutSlowInEasing))
    }
    val appearance = LocalPlayerAppearance.current
    val heroBounds = if (appearance.fullBleed) Modifier else Modifier.padding(horizontal = 18.dp)
    val baseLogoCandidates = rememberTitleLogoCandidates(title, resolver, listing?.logo)
    val logoCandidates = remember(baseLogoCandidates, addonMeta?.logoUrl) {
        buildList {
            addonMeta?.logoUrl?.let(::add)
            addAll(baseLogoCandidates)
        }.distinct()
    }
    val heroPresentation = rememberHeroPresentationOverride(tree, title.key)
    var logoReady by remember(title.key, logoCandidates) { mutableStateOf(false) }
    val artwork = rememberHeroArtwork(tree, title, resolver, upgradeMetaHubPosterUrl(addonMeta?.posterUrl ?: listing?.poster), logoReady,
        heroRole = PortraitHeroRole.DETAILS, remoteBackdrop = addonMeta?.backdropUrl ?: listing?.backdrop)
    var resolvedArtwork by remember(tree, title.key) { mutableStateOf<Uri?>(null) }
    var separateLogoAllowed by remember(tree, title.key) { mutableStateOf(false) }
    var controlCoordinates by remember(title.key) { mutableStateOf<LayoutCoordinates?>(null) }
    Box(heroBounds.clipToBounds().fillMaxWidth().heightIn(min = 600.dp).reserveArtworkPull(pull)) {
        CinemaHeroBackground(Modifier.matchParentSize(),
            cleanFooter = !separateLogoAllowed && heroPresentation.branding != HeroBranding.PRINTED_TITLE) {
            Box(Modifier.matchParentSize().cinemaPosterBounds("hero:$navigationAnchorKey")
                .semantics { contentDescription = "Title artwork for ${title.title}" }
                .graphicsLayer {
                if (!reduceMotion && state.firstVisibleItemIndex == 0) {
                    translationY = (state.firstVisibleItemScrollOffset * .20f).coerceAtMost(size.height * .16f)
                }
            }) {
                Box(Modifier.matchParentSize().cinemaArtworkRunout(!appearance.reduceBlur)) {
                    CinemaHeroArtwork(title, artwork, resolver, heroPresentation.crop,
                        onBrandingResolved = { separateLogoAllowed = it }) { resolvedArtwork = it }
                }
                ambientTrailer?.let {
                    OwnedTrailerHero(it, com.mangoloads.player.ui.player.PreviewOwnerKey(tree, "details", title.key), Modifier.matchParentSize(), allowLiveRunout = !appearance.reduceBlur)
                }
            }
        }
        Column(
            Modifier.align(Alignment.BottomStart).fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 84.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // The action stays visible and still; only supporting title information settles.
            Column(
                Modifier.fillMaxWidth().graphicsLayer {
                    compositingStrategy = CompositingStrategy.ModulateAlpha
                    val progress = if (reduceMotion) 1f else reveal.value
                    alpha = .58f + .42f * progress
                    translationY = -(1f - progress) * 6.dp.toPx()
                },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                CinemaTitleMark(title.title, logoCandidates, showLogo = separateLogoAllowed,
                    branding = heroPresentation.branding) { logoReady = it }
                Text(title.caption(), color = Color.White, style = cinemaHeroForegroundStyle(MaterialTheme.typography.bodyMedium))
            }
            GlasmioButton(
                onClick = {
                    val origin = controlCoordinates?.takeIf { it.isAttached }?.let { coordinates ->
                        val bounds = coordinates.boundsInRoot()
                        val root = generateSequence(coordinates) { it.parentLayoutCoordinates }.last().size
                        PlaybackLaunchOrigin.fromPixels(bounds.left, bounds.top, bounds.right, bounds.bottom, root.width, root.height)
                    }
                    onPlay(origin, resolvedArtwork)
                },
                backdrop = emptyBackdrop(),
                sampleBackdrop = false,
                emphasis = GlassEmphasis.Prominent,
                size = GlasmioButtonSize.Large,
                modifier = Modifier.widthIn(min = 150.dp).heightIn(min = 48.dp)
                    .semantics { testTag = "cinema-detail-play"; testTagsAsResourceId = true }
                    .onGloballyPositioned { controlCoordinates = it },
            ) {
                PlayerGlyphIcon(PlayerGlyph.PLAY, null, size = 17.dp)
                Spacer(Modifier.width(8.dp))
                Text(if (resume) "Resume" else "Play", style = MaterialTheme.typography.labelLarge)
            }
            listing?.summary?.takeIf(String::isNotBlank)?.let { summary ->
                ExpandableSynopsis(summary, onSynopsis)
            }

        }
    }
}

@Composable
private fun SeasonSelector(
    seasons: List<Int>,
    season: Int,
    artwork: (Int) -> String?,
    menuBackdrop: Backdrop = emptyBackdrop(),
    onChange: (Int) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val menuAnchor = rememberGlasmioMenuAnchorState()
    val label: (Int) -> String = { if (it == 0) "Specials" else "Season $it" }
    Box {
        GlasmioMenu(
            expanded = expanded,
            onExpandedChange = { expanded = it },
            itemCount = seasons.size,
            backdrop = menuBackdrop,
            menuWidth = 208.dp,
            menuAnchorState = menuAnchor,
            anchor = { onClick ->
                TextButton(
                    onClick = onClick,
                    modifier = Modifier.glasmioMenuAnchor(menuAnchor, onClick)
                        .background(Panel.copy(alpha = 0.72f), Capsule),
                ) { Text("${label(season)} ▾", color = Color.White) }
            },
        ) { _, close ->
            seasons.forEach { number ->
                GlasmioMenuItem(
                    title = label(number),
                    checked = number == season,
                    icon = {
                        AsyncImage(
                            artwork(number), null,
                            Modifier.size(44.dp, 32.dp).clip(RoundedCornerShape(6.dp)).background(Ink),
                            contentScale = ContentScale.Crop,
                        )
                    },
                    onClick = { onChange(number); close() },
                )
            }
        }
    }
}

@Composable
private fun LibrarySettings(
    backupActions: PortableBackupActions,
    folder: String,
    glass: Boolean,
    profile: CinemaProfile,
    hidden: List<LocalTitle>,
    onScan: () -> Unit,
    onChooseFolder: () -> Unit,
    onForget: () -> Unit,
    onRestore: (LocalTitle) -> Unit,
    onGlass: (Boolean) -> Unit,
    onAppearance: () -> Unit,
    onFiles: () -> Unit,
    onBack: () -> Unit,
    hiddenLoading: Boolean,
    hiddenFailed: Boolean,
    onRetryHidden: () -> Unit,
    onCopyDiagnostics: ((Boolean) -> Unit)?,
    selectedLibraryTree: String,
    generatedCacheTree: String?,
    onReplay: () -> Unit,
    listModifier: Modifier = Modifier,
    topInset: androidx.compose.ui.unit.Dp = 0.dp,
    listState: androidx.compose.foundation.lazy.LazyListState = rememberLazyListState(),
    embeddedSection: String? = null,
    legacyHeader: Boolean = false,
    onEmbeddedSection: (String) -> Unit = {},
    useProvidedListState: Boolean = false,
) {
    val links = androidx.compose.ui.platform.LocalUriHandler.current
    val protection by PreviewEvidence.state.collectAsState()
    var confirmForget by rememberSaveable { mutableStateOf(false) }
    val updates = remember { playerUpdates(BuildConfig.VERSION_CODE) }
    var localSection by rememberSaveable { mutableStateOf("root") }
    val section = embeddedSection ?: localSection
    val setSection: (String) -> Unit = { if (embeddedSection == null) localSection = it else onEmbeddedSection(it) }
    BackHandler(section != "root") { setSection("root") }
    // Keep the root position when returning, and start each legacy page at its heading.
    val rootList = rememberLazyListState()
    val pageList = rememberLazyListState()
    val visibleList = if ((embeddedSection != null && !legacyHeader) || (useProvidedListState && section == "root")) listState
        else if (section == "root") rootList else pageList
    LaunchedEffect(section, embeddedSection) {
        if ((embeddedSection == null || legacyHeader) && section != "root") pageList.scrollToItem(0)
    }
    LazyColumn(
        Modifier.fillMaxSize().then(listModifier).navigationBarsPadding(),
        state = visibleList,
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 20.dp + topInset, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (section == "root") {
            item(key = "settings-identity") {
                CinemaSettingsGroup("My library") {
                    Row(Modifier.fillMaxWidth().heightIn(min = 60.dp)
                        .clickable(role = Role.Button) { setSection("Profile") }.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        ProfileAvatar(profile, Modifier.size(40.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(profile.initials.ifBlank { "BR" }, style = MaterialTheme.typography.titleMedium)
                            Text("Edit Profile", color = Muted, style = MaterialTheme.typography.bodySmall)
                        }
                        PlayerGlyphIcon(PlayerGlyph.CHEVRON_RIGHT, null, tint = Muted, size = 18.dp)
                    }
                    CinemaSettingsAction("Open Replay", onReplay)
                }
            }
            item(key = "settings-general") {
                CinemaSettingsGroup("Preferences") {
                    listOf("Appearance", "Playback", "Trailers", "Audio & Subtitles").forEach { name ->
                        CinemaSettingsAction(name) { setSection(name) }
                    }
                }
            }
            item(key = "settings-library") {
                CinemaSettingsGroup("Library") {
                    listOf("Library & Files", "IMDb ratings", "Hidden Titles", "Storage", "Backup & Restore").forEach { name ->
                        CinemaSettingsAction(name) { setSection(name) }
                    }
                }
            }
            item(key = "settings-support") {
                CinemaSettingsGroup("Support") {
                    CinemaSettingsAction("Diagnostics & Privacy") { setSection("Diagnostics & Privacy") }
                    CinemaSettingsAction("About & Updates") { setSection("About & Updates") }
                }
            }
        } else if (embeddedSection == null || legacyHeader) item {
            TextButton(onClick = { setSection("root") }) { Text("‹ Settings") }
            Text(section, Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge)
        }
        if (section == "IMDb ratings") item { ImdbRatingsSettings() }
        if (section == "Playback") item { LibraryPlaybackSettings() }
        if (section == "Appearance") item {
            CinemaSettingsGroup("Appearance") {
                CinemaSettingsSwitch("Liquid Glass", glass, onGlass)
                CinemaSettingsAction("Appearance and Liquid Glass", onAppearance)
            }
        }
        if (section == "Trailers") item(key = "online-trailer-privacy") {
            CinemaSettingsGroup(stringResource(R.string.player_trailer_settings_title)) {
                Text(stringResource(R.string.player_trailer_settings_privacy),
                    Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    color = Muted, style = MaterialTheme.typography.bodySmall)
                if (protection.suspended) {
                    Text("Previous preview incident: ${protection.incident.name.lowercase()}. The native cause is not established.",
                        Modifier.padding(horizontal = 16.dp, vertical = 6.dp), color = Muted)
                    val reduced = LocalReduceMotion.current
                    if (onCopyDiagnostics != null) CinemaSettingsAction("Copy Diagnostic Report") {
                        onCopyDiagnostics(reduced)
                    }
                }
                CinemaSettingsAction(stringResource(R.string.player_trailer_google_privacy)) {
                    try { links.openUri("https://policies.google.com/privacy") } catch (_: android.content.ActivityNotFoundException) {}
                }
                CinemaSettingsAction(stringResource(R.string.player_trailer_kinocheck_privacy)) {
                    try { links.openUri("https://kinocheck.com/privacy-policy") } catch (_: android.content.ActivityNotFoundException) {}
                }
            }
        }
        if (section == "Library & Files") item {
            CinemaSettingsGroup("Library") {
                Text(folder, Modifier.padding(horizontal = 16.dp, vertical = 12.dp), color = Muted)
                CinemaSettingsAction("Manage files", onFiles)
                HorizontalDivider(Modifier.padding(start = 16.dp))
                CinemaSettingsAction("Scan folder") { onScan(); onBack() }
                HorizontalDivider(Modifier.padding(start = 16.dp))
                CinemaSettingsAction("Change folder", onChooseFolder)
                HorizontalDivider(Modifier.padding(start = 16.dp))
                CinemaSettingsAction("Forget folder") { confirmForget = true }
            }
        }
        if (section == "Storage" && generatedCacheTree != null) {
            item(key = "generated-cache") { GeneratedCacheSettings(generatedCacheTree) }
        }
        if (section == "Audio & Subtitles") item(key = "subdl-subtitles") { SubDlSettings() }
        if (section == "Backup & Restore") item(key = "portable-backup") { PortableBackupSettingsRow(backupActions) }
        if (section == "Diagnostics & Privacy" && onCopyDiagnostics != null) {
            item(key = "diagnostics") {
                var copied by remember { mutableStateOf(false) }
                LaunchedEffect(copied) {
                    if (copied) {
                        delay(2_000L)
                        copied = false
                    }
                }
                CinemaSettingsGroup(stringResource(R.string.diagnostics_section_title)) {
                    val reduced = LocalReduceMotion.current
                    Column(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            "Includes Water/glass flags, frame stage times, GC, threads, open FDs, cache sizes, memory, native libs, and MediaCodec decoders. Zero filenames, paths, URLs, or keys.",
                            color = Muted,
                            style = MaterialTheme.typography.bodySmall,
                        )
                        GlasmioButton(
                            onClick = {
                                onCopyDiagnostics(reduced)
                                copied = true
                            },
                            emphasis = GlassEmphasis.Prominent,
                            size = GlasmioButtonSize.Medium,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            SfIcon(
                                systemName = if (copied) "checkmark" else "doc.on.doc",
                                contentDescription = null,
                                size = 16.dp,
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(if (copied) "Copied" else "Copy Full")
                        }
                        GlasmioButton(
                            onClick = { PreviewEvidence.clearHistory() },
                            destructive = true,
                            size = GlasmioButtonSize.Medium,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            SfIcon(systemName = "trash", contentDescription = null, size = 16.dp)
                            Spacer(Modifier.width(6.dp))
                            Text("Delete Diagnostic History")
                        }
                    }
                }
            }
        }
        if (section == "Profile") item { ProfileSettings(profile) }
        if (section == "Hidden Titles") item(key = "hidden-header") { Text("Hidden titles", Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge) }
        if (section == "Hidden Titles" && hiddenLoading) item(key = "hidden-loading") { ScanIndicator("Loading hidden titles…") }
        else if (section == "Hidden Titles" && hiddenFailed) item(key = "hidden-error") {
            Text("Could not load hidden titles.", color = Muted)
            TextButton(onClick = onRetryHidden) { Text("Retry") }
        }
        else if (section == "Hidden Titles" && hidden.isEmpty()) item(key = "hidden-empty") { Text("No hidden titles.", color = Muted, style = MaterialTheme.typography.bodyMedium) }
        if (section == "Hidden Titles") items(hidden, key = { "hidden:${it.key}" }) { entry ->
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Panel).padding(start = 14.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f).padding(vertical = 12.dp)) {
                    Text(entry.title, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text(entry.caption(), color = Muted, style = MaterialTheme.typography.bodySmall)
                }
                TextButton(onClick = { onRestore(entry) }, modifier = Modifier.heightIn(min = 48.dp)) { Text("Restore") }
            }
        }
        if (section == "About & Updates") item { Text("Updates", Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge) }
        if (section == "About & Updates") items(updates, key = { "update-${it.versionCode}" }) { update ->
            CinemaSettingsGroup("v0.1.${update.versionCode}" + if (update.versionCode == com.mangoloads.player.BuildConfig.VERSION_CODE) " · Installed" else "") {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    update.date?.let { Text(it, color = Muted, style = MaterialTheme.typography.labelMedium) }
                    update.changes.forEach { change -> Text("• $change", style = MaterialTheme.typography.bodyMedium) }
                }
            }
        }

    }
    if (confirmForget) Confirmation("Forget this folder?", "Removes this library connection and its index. Original media files stay untouched.", onForget) {
        confirmForget = false
    }
}

@Composable
private fun LibraryPlaybackSettings() {
    val context = LocalContext.current
    val store = remember(context) { PlayerUiSettingsStore(context) }
    val scope = rememberCoroutineScope()
    var speed by remember { mutableFloatStateOf(store.defaultPlaybackSpeed()) }
    var steps by remember { mutableStateOf(store.doubleTapSeekSteps()) }
    var autoplay by remember { mutableStateOf(store.autoplayVerifiedEpisodes()) }
    var saving by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    fun save(change: suspend () -> Boolean) {
        if (saving) return
        saving = true
        scope.launch {
            try {
                failed = !change()
                speed = store.defaultPlaybackSpeed()
                steps = store.doubleTapSeekSteps()
                autoplay = store.autoplayVerifiedEpisodes()
            } finally { saving = false }
        }
    }
    CinemaSettingsGroup("Playback defaults") {
        LibraryChoice("Speed", "${speed}×", speed, com.mangoloads.player.data.PlaybackSpeedDefaults.options, !saving) { value ->
            save { store.saveDefaultPlaybackSpeed(value) }
        }
        LibraryChoice("Double tap back", "${steps.backSeconds}s", steps.backSeconds, com.mangoloads.player.ui.player.DoubleTapSeekSteps.supportedSeconds, !saving) { value ->
            save { store.saveDoubleTapSeekStep(com.mangoloads.player.ui.player.DoubleTapSeekDirection.BACK, value) }
        }
        LibraryChoice("Double tap forward", "${steps.forwardSeconds}s", steps.forwardSeconds, com.mangoloads.player.ui.player.DoubleTapSeekSteps.supportedSeconds, !saving) { value ->
            save { store.saveDoubleTapSeekStep(com.mangoloads.player.ui.player.DoubleTapSeekDirection.FORWARD, value) }
        }
        CinemaSettingsSwitch("Play verified next episode", autoplay) { value ->
            if (!saving) save { store.saveAutoplayVerifiedEpisodes(value) }
        }
        if (failed) Text("Could not save this setting.", Modifier.padding(16.dp), color = Muted)
    }
}

@Composable
private fun <T> LibraryChoice(label: String, current: String, selectedOption: T, options: List<T>, enabled: Boolean, onSelect: (T) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val menuAnchor = rememberGlasmioMenuAnchorState()
    Box {
        GlasmioMenu(
            expanded = expanded,
            onExpandedChange = { expanded = it },
            itemCount = options.size,
            menuAnchorState = menuAnchor,
            anchorEnabled = enabled,
            anchor = { onClick ->
                Box(Modifier.glasmioMenuAnchor(menuAnchor, onClick)) {
                    CinemaSettingsAction("$label · $current") { if (enabled) onClick() }
                }
            },
        ) { _, close ->
            options.forEach { option ->
                GlasmioMenuItem(
                    title = option.toString(),
                    checked = option == selectedOption,
                    onClick = {
                        close()
                        onSelect(option)
                    },
                )
            }
        }
    }
}

@Composable
private fun Confirmation(title: String, message: String, onConfirm: () -> Unit, onCancel: () -> Unit) {
    CinemaActionSheet(title, onCancel, body = { Text(message, color = Muted) }) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GlasmioButton(onClick = onCancel, size = GlasmioButtonSize.Small) { Text("Cancel") }
            GlasmioButton(onClick = { onConfirm(); onCancel() }, size = GlasmioButtonSize.Small, destructive = true) { Text("Confirm") }
        }
    }
}

@Composable
private fun CinemaSheetHeader(title: String, onClose: () -> Unit) {
    Box(Modifier.fillMaxWidth().heightIn(min = 52.dp), contentAlignment = Alignment.Center) {
        Text(title, Modifier.padding(horizontal = 52.dp), style = MaterialTheme.typography.titleLarge,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        IconButton(onClick = onClose, modifier = Modifier.align(Alignment.CenterEnd).semantics { contentDescription = "Close sheet" }) {
            PlayerGlyphIcon(PlayerGlyph.CLOSE, null)
        }
    }
}

/** Keep the poster list as the only vertical scroll owner in its sheet. */
@Composable
private fun CinemaPosterActionSheet(
    title: String, onDismissRequest: () -> Unit,
    body: @Composable () -> Unit, actions: @Composable RowScope.() -> Unit,
) {
    com.mangoloads.player.ui.theme.PlayerSheetGlassColors {
    GlasmioBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = rememberGlasmioSheetState(skipPartiallyExpanded = true),
        skipPartiallyExpanded = true,
        title = title,
        topBar = {
            GlasmioSheetTopToolbar(
                title = title,
                actions = {
                    GlasmioSheetToolbarButton(onClick = onDismissRequest) {
                        SfIcon(SfSymbol.Close, contentDescription = "Close sheet", size = 18.dp, tint = Color.White)
                    }
                },
            )
        },
    ) {
        val sheetTop = LocalGlasmioSheetContentPadding.current.calculateTopPadding()
        Column(Modifier.fillMaxWidth().weight(1f).imePadding().navigationBarsPadding()
            .padding(start = 20.dp, end = 20.dp, top = sheetTop)) {
            // Keep the footer inside the sheet even on compact or landscape displays.
            Box(Modifier.fillMaxWidth().weight(1f)) { body() }
            Row(Modifier.fillMaxWidth().padding(bottom = 12.dp), horizontalArrangement = Arrangement.End, content = actions)
        }
    }
    }
}

@Composable
internal fun CinemaActionSheet(
    title: String,
    onDismissRequest: () -> Unit,
    body: @Composable () -> Unit,
    actions: @Composable RowScope.() -> Unit,
) {
    val scroll = rememberScrollState()
    val blurRangePx = with(LocalDensity.current) { 56.dp.toPx() }.coerceAtLeast(1f)
    val blurProgress = (scroll.value / blurRangePx).coerceIn(0f, 1f)
    com.mangoloads.player.ui.theme.PlayerSheetGlassColors {
    GlasmioBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = rememberGlasmioSheetState(skipPartiallyExpanded = true),
        skipPartiallyExpanded = true,
        fitContent = true,
        title = title,
        topBarBlurProgress = blurProgress,
        topBar = {
            GlasmioSheetTopToolbar(
                title = title,
                actions = {
                    GlasmioSheetToolbarButton(onClick = onDismissRequest) {
                        SfIcon(SfSymbol.Close, contentDescription = "Close sheet", size = 18.dp, tint = Color.White)
                    }
                },
            )
        },
    ) {
        val sheetTop = LocalGlasmioSheetContentPadding.current.calculateTopPadding()
        Column(Modifier.fillMaxWidth().imePadding().padding(start = 20.dp, end = 20.dp, top = sheetTop)) {
            Column(
                Modifier.fillMaxWidth().weight(1f, fill = false).verticalScroll(scroll)
                    .padding(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) { body() }
            Row(Modifier.fillMaxWidth().padding(bottom = 24.dp), horizontalArrangement = Arrangement.End, content = actions)
        }
    }
    }
}

