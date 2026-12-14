package com.mangoloads.player.ui.player

import android.content.Context
import android.net.Uri
import androidx.annotation.OptIn
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.ContentDataSource
import androidx.media3.datasource.DataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.MediaSource
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView

/** A separate foreground player for an explicitly selected, revalidated SAF clip.
 * No movie session, indexing updates, profile settings, resume or archive calls. */
@Composable
@OptIn(UnstableApi::class)
internal fun LocalTrailerDialog(uri: Uri, reduceMotion: Boolean, onClose: () -> Unit) {
    val context = LocalContext.current.applicationContext
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val close by rememberUpdatedState(onClose)
    Dialog(
        onDismissRequest = { close() },
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        // The factory is content-only and progressive. It cannot open manifests, remote
        // redirects, provider video hints or network inputs. SAF access was revalidated
        // immediately before presentation.
        val player = remember(uri, context) {
            require(uri.scheme == "content" && uri.authority == "com.android.externalstorage.documents")
            ExoPlayer.Builder(context)
                .setUsePlatformDiagnostics(false)
                .setAudioAttributes(
                    AudioAttributes.Builder().setUsage(C.USAGE_MEDIA).setContentType(C.AUDIO_CONTENT_TYPE_MOVIE).build(),
                    true,
                )
                .setHandleAudioBecomingNoisy(true)
                .build()
        }
        val transport = remember(player) {
            PlaybackController(Media3PlaybackBackend(
                PlaybackIdentity(1L, "owned-local-trailer", "Trailer"), player, player::release,
            ))
        }
        var state by remember(transport) { mutableStateOf(checkNotNull(transport.snapshot())) }
        var locked by remember(transport) { mutableStateOf(false) }

        DisposableEffect(transport, lifecycle, uri) {
            val listener = object : Player.Listener {
                override fun onEvents(player: Player, events: Player.Events) {
                    transport.snapshot()?.let { state = it }
                }
            }
            val observer = LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                    transport.pause()
                    close()
                }
            }
            lifecycle.addObserver(observer)
            player.addListener(listener)
            if (lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                player.setMediaSource(ownedTrailerMediaSource(context, uri))
                player.prepare()
                transport.play()
            } else close()
            onDispose {
                lifecycle.removeObserver(observer)
                player.removeListener(listener)
                transport.release()
            }
        }

        val failed = state.readiness == PlaybackReadiness.ERROR
        UniversalPlaybackPresentation(
            transport = transport,
            state = state.copy(capabilities = state.capabilities.copy(speed = false, trackSelection = false)),
            chrome = PlaybackChromeState(visible = true, locked = locked, menuExpanded = false,
                reduceMotion = reduceMotion, error = failed),
            controlPatches = null,
            onClose = { close() },
            onOpenOptions = null,
            onOpenAudio = null,
            onOpenSpeed = {},
            onLock = { locked = true },
            onUnlock = { locked = false },
            onScrubbingChanged = {},
            onInteraction = {},
            videoContent = {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { viewContext ->
                        PlayerView(viewContext).apply {
                            useController = false
                            resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                            this.player = player
                        }
                    },
                    onRelease = { it.player = null },
                )
            },
            errorContent = {
                if (failed) Text("This local trailer couldn't be played.",
                    Modifier.align(Alignment.Center).padding(18.dp), color = Color.White)
            },
        )
    }
}

/** The explicit and decorative trailer paths share exactly the same local admission boundary. */
@OptIn(UnstableApi::class)
internal fun ownedTrailerMediaSource(context: Context, uri: Uri): MediaSource {
    require(uri.scheme == "content" && uri.authority == "com.android.externalstorage.documents")
    val item = MediaItem.Builder()
        .setMediaId("owned-local-trailer")
        .setUri(uri)
        .setMimeType(MimeTypes.VIDEO_MP4)
        .build()
    val contentOnly = DataSource.Factory { ContentDataSource(context) }
    return ProgressiveMediaSource.Factory(contentOnly).createMediaSource(item)
}
