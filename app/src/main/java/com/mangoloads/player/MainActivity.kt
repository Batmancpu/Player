package com.mangoloads.player

import android.graphics.Color as AndroidColor
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.os.Bundle
import android.os.SystemClock
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.runtime.key
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.WindowInsetsCompat
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.mangoloads.player.ui.cinema.Cinema
import com.mangoloads.player.ui.cinema.CinemaActionSheet
import com.mangoloads.player.ui.player.LocalPlayerScreen
import com.mangoloads.player.ui.player.PlaybackLaunchOrigin
import com.mangoloads.player.ui.player.PlaybackExitArtwork
import com.mangoloads.player.ui.player.PlaybackExitTransition
import androidx.compose.material3.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mangoloads.player.data.backup.PortableBackupRuntime
import com.mangoloads.player.ui.privacy.PreviewEvidence
import com.mangoloads.player.ui.privacy.LegacyProviderDataCleanup
import com.mangoloads.player.ui.library.LibraryViewModel
import com.mangoloads.player.ui.theme.PlayerTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private var portableStartup: Job? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        PreviewEvidence.initialize(applicationContext)

        lifecycleScope.launch { LegacyProviderDataCleanup.run(applicationContext) }

        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = AndroidColor.TRANSPARENT
        window.navigationBarColor = AndroidColor.TRANSPARENT
        window.isStatusBarContrastEnforced = false
        window.isNavigationBarContrastEnforced = false
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }

        recoverBeforeLibrary()
    }

    private fun recoverBeforeLibrary() {
        if (portableStartup?.isActive == true) return
        portableStartup = lifecycleScope.launch {
            val ready = try {
                PortableBackupRuntime.refreshConfirmedGlass(applicationContext)
                true
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                false
            }
            if (ready) mountLibrary() else setContent {
                PlayerTheme {
                    Surface(Modifier.fillMaxSize()) {
                        Box(Modifier.fillMaxSize().safeDrawingPadding().padding(24.dp), contentAlignment = Alignment.Center) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(stringResource(R.string.portable_recovery_failed), style = MaterialTheme.typography.titleLarge)
                                Text(stringResource(R.string.portable_recovery_retry_detail))
                                Button(onClick = ::recoverBeforeLibrary) {
                                    Text(stringResource(R.string.portable_recovery_retry))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private fun mountLibrary() {
        val libraryModel = ViewModelProvider(this)[LibraryViewModel::class.java]
        lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onStart(owner: LifecycleOwner) {
                libraryModel.onLibraryForeground(SystemClock.elapsedRealtime())
            }

            override fun onStop(owner: LifecycleOwner) {
                libraryModel.onLibraryBackground(SystemClock.elapsedRealtime())
            }
        })
        setContent {
            var immersivePlayback by rememberSaveable { mutableStateOf(true) }

            var playbackArtwork by remember { mutableStateOf<Pair<String, Uri>?>(null) }
            var playbackOrigin by remember { mutableStateOf<Pair<String, PlaybackLaunchOrigin>?>(null) }
            var exitArtwork by remember { mutableStateOf<PlaybackExitArtwork?>(null) }
            val screens = rememberSaveableStateHolder()
            val playback by libraryModel.playback.collectAsState()
            val inPlayback = playback.target != null
            var showOpeningSheet by remember { mutableStateOf(false) }
            LaunchedEffect(playback.loading) {
                showOpeningSheet = false
                if (playback.loading) {
                    delay(180)
                    showOpeningSheet = true
                }
            }
            LaunchedEffect(inPlayback) { immersivePlayback = true }
            DisposableEffect(inPlayback) {
                val previousOrientation = requestedOrientation
                if (inPlayback) requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_FULL_USER
                onDispose { if (inPlayback) requestedOrientation = previousOrientation }
            }
            DisposableEffect(playback.target?.uri, immersivePlayback) {
                val controller = WindowInsetsControllerCompat(window, window.decorView)
                if (playback.target != null && immersivePlayback) {
                    controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                    controller.hide(WindowInsetsCompat.Type.systemBars())
                } else {
                    controller.show(WindowInsetsCompat.Type.systemBars())
                }
                onDispose { controller.show(WindowInsetsCompat.Type.systemBars()) }
            }
            val closePlayback: () -> Unit = {
                val target = playback.target
                val origin = playbackOrigin?.takeIf { it.first == target?.documentId }?.second
                exitArtwork = if (target != null && origin != null) PlaybackExitArtwork(
                    target.displayTitle, playbackArtwork?.takeIf { it.first == target.documentId }?.second, origin,
                ) else null
                playbackArtwork = null
                playbackOrigin = null
                libraryModel.closePlayback()
            }
            BackHandler(enabled = playback.target != null || playback.loading || playback.failed) { closePlayback() }
            PlayerTheme {
                Box(Modifier.fillMaxSize()) {
                val target = playback.target
                when {
                    target != null -> key(target.uri, target.sessionId) { LocalPlayerScreen(
                        target = target,
                        openingArtwork = playbackArtwork?.takeIf { it.first == target.documentId }?.second,
                        openingOrigin = playbackOrigin?.takeIf { it.first == target.documentId }?.second,
                        lifecycle = lifecycle,
                        scanDiagnostics = libraryModel.session.scanDiagnostics,
                        onCheckpoint = { position, play, duration -> libraryModel.checkpoint(target, position, play, duration) },
                        onWatchRendererSignal = { libraryModel.observeLocalWatch(target.sessionId, it) },
                        loadGeneratedCaptions = { libraryModel.generatedCaptionOptions(target) },
                        loadCachedOpening = { duration, verify -> libraryModel.cachedPlayerOpening(target, duration, verify) },
                        loadVerifiedNextEpisode = { libraryModel.verifiedNextEpisode(target) },
                        onClose = closePlayback,
                        onPlayAdjacentEpisode = { documentId ->
                            playbackArtwork = null
                            playbackOrigin = null
                            libraryModel.playDocument(documentId)
                        },
                        isFullScreen = immersivePlayback,
                        onToggleFullScreen = { immersivePlayback = !immersivePlayback },
                        onRotate = {
                            requestedOrientation = when (requestedOrientation) {
                                ActivityInfo.SCREEN_ORIENTATION_FULL_USER ->
                                    if (resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE)
                                        ActivityInfo.SCREEN_ORIENTATION_PORTRAIT else ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                                else -> ActivityInfo.SCREEN_ORIENTATION_FULL_USER
                            }
                        },
                    ) }
                    else -> screens.SaveableStateProvider("library") {
                        Cinema(libraryModel, onPlaybackArtwork = { documentId, artwork ->
                            exitArtwork = null
                            playbackArtwork = artwork?.let { documentId to it }
                        }, onPlaybackOrigin = { documentId, origin ->
                            playbackOrigin = origin?.let { documentId to it }
                        })
                    }
                }
                if (target == null && !playback.loading) exitArtwork?.let { exit ->
                    PlaybackExitTransition(exit) { if (exitArtwork == exit) exitArtwork = null }
                }
                }
                if ((playback.loading && showOpeningSheet) || playback.failed) {
                    CinemaActionSheet(
                        title = stringResource(if (playback.loading) R.string.player_opening else R.string.player_unavailable),
                        onDismissRequest = closePlayback,
                        body = {
                            if (playback.loading) LinearProgressIndicator(Modifier.fillMaxWidth())
                            else Text(stringResource(R.string.player_access_error))
                        },
                    ) {
                        TextButton(onClick = closePlayback) {
                            Text(stringResource(if (playback.loading) android.R.string.cancel else android.R.string.ok))
                        }
                    }
                }
            }
        }
    }
}

