package com.mangoloads.player.ui.library

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.os.ParcelFileDescriptor
import android.os.SystemClock
import android.view.PixelCopy
import android.view.accessibility.AccessibilityNodeInfo
import androidx.activity.compose.setContent
import androidx.compose.runtime.mutableStateOf
import androidx.media3.common.Player
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.SubtitleView
import io.github.anilbeesetti.nextlib.media3ext.ffdecoder.DecoderMode
import androidx.compose.ui.graphics.toPixelMap
import android.view.SurfaceView
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.platform.io.PlatformTestStorageRegistry
import com.mangoloads.player.ui.player.*
import com.mangoloads.player.ui.theme.PlayerTheme
import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.junit.After
import org.junit.Assert.*
import org.junit.Test

@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
class LocalPlaybackAndroidTest {
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private val context get() = instrumentation.targetContext
    private val automation get() = instrumentation.uiAutomation
    private var uiPreferencesSnapshot: SharedPreferencesSnapshot? = null

    @After
    fun restoreUiPreferences() {
        uiPreferencesSnapshot?.restore()
        uiPreferencesSnapshot = null
    }

    private fun containsText(value: String): Boolean {
        return automation.rootInActiveWindow?.let { treeContainsText(it, value) } == true
    }

    private fun treeContainsText(node: AccessibilityNodeInfo, value: String): Boolean {
        if (node.text?.toString() == value || node.contentDescription?.toString() == value) return true
        for (index in 0 until node.childCount) {
            val child = node.getChild(index) ?: continue
            if (treeContainsText(child, value)) return true
        }
        return false
    }

    private fun awaitNode(predicate: (AccessibilityNodeInfo) -> Boolean): AccessibilityNodeInfo {
        val deadline = SystemClock.uptimeMillis() + 10_000
        while (SystemClock.uptimeMillis() < deadline) {
            fun visit(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
                if (predicate(node)) return node
                for (index in 0 until node.childCount) {
                    val child = node.getChild(index) ?: continue
                    visit(child)?.let { return it }
                }
                return null
            }
            automation.rootInActiveWindow?.let(::visit)?.let { return it }
            PlayerTestMenuScroll.step()
            SystemClock.sleep(100)
        }
        error("Expected accessibility node was not visible")
    }

    private fun awaitSelectedRow(label: String): AccessibilityNodeInfo = awaitNode {
        it.contentDescription?.toString() == label &&
            (it.isSelected || it.stateDescription?.toString() == context.getString(com.mangoloads.player.R.string.nav_item_selected))
    }

    private fun summarizeTracks(tracks: Tracks): String = tracks.groups.joinToString(prefix = "[", postfix = "]") { group ->
        val formats = (0 until group.mediaTrackGroup.length).joinToString { index ->
            val format = group.mediaTrackGroup.getFormat(index)
            "${format.sampleMimeType}(codecs=${format.codecs ?: "unknown"}, ${format.width}x${format.height})"
        }
        "type=${group.type},supported=${group.isSupported},selected=${group.isSelected},formats=[$formats]"
    }

    private fun awaitText(value: String, expected: Boolean, timeoutMs: Long = 8_000): Boolean {
        val deadline = SystemClock.uptimeMillis() + timeoutMs
        while (SystemClock.uptimeMillis() < deadline) {
            if (containsText(value) == expected) return true
            if (expected) PlayerTestMenuScroll.step()
            SystemClock.sleep(50)
        }
        return containsText(value) == expected
    }

    private fun captureSyntheticScreenshot(name: String, settleMs: Long = 350) {
        if (settleMs > 0) SystemClock.sleep(settleMs)
        fun shell(command: String) {
            ParcelFileDescriptor.AutoCloseInputStream(automation.executeShellCommand(command)).use { it.readBytes() }
        }
        shell("mkdir -p /sdcard/Download/player-preview-screens")
        shell("screencap -p /sdcard/Download/player-preview-screens/$name.png")
    }

    @Test(timeout = 30_000) fun localVideoArtworkUsesBoundedPrivateCacheAndLeavesSourceUnchanged() = runBlocking<Unit> {
        val fixture = File(context.cacheDir, "synthetic-local-artwork.mp4")
        instrumentation.context.assets.open("synthetic-video.mp4").use { input ->
            fixture.outputStream().use { output -> input.copyTo(output) }
        }
        val initialLength = fixture.length()
        val initialModified = fixture.lastModified()
        SyntheticSafProvider.reset()
        SyntheticSafProvider.playbackFile = fixture
        try {
            val source = Uri.parse("content://com.mangoloads.player.synthetic/video")
            val thumbnailUri = LocalVideoArtworkCache.getOrCreate(
                context,
                source,
                treeIdentity = "synthetic-local-tree",
                documentId = "synthetic-video",
                sizeBytes = initialLength,
                modifiedAtEpochMs = initialModified,
            )
            assertNotNull("A frame from the selected local video should be generated", thumbnailUri)
            val thumbnail = File(checkNotNull(thumbnailUri).path!!)
            val cacheRoot = File(context.cacheDir, "brr-local-video-art").canonicalFile
            assertEquals("Thumbnail stays inside app-private cache", cacheRoot, thumbnail.canonicalFile.parentFile)
            assertTrue("Generated JPEG stays small", thumbnail.length() in 1L..200_000L)
            val bitmap = BitmapFactory.decodeFile(thumbnail.path)
            assertNotNull("Generated thumbnail is a decodable image", bitmap)
            checkNotNull(bitmap).also {
                assertTrue(it.width <= 480)
                assertTrue(it.height <= 720)
                assertEquals("Video frame keeps its source aspect ratio", 16f / 9f, it.width.toFloat() / it.height, 0.04f)
                it.recycle()
            }
            val cachedAgain = LocalVideoArtworkCache.getOrCreate(
                context,
                source,
                treeIdentity = "synthetic-local-tree",
                documentId = "synthetic-video",
                sizeBytes = initialLength,
                modifiedAtEpochMs = initialModified,
            )
            assertEquals("Repeated card composition reuses the same private frame", thumbnailUri, cachedAgain)
            assertEquals("Thumbnail generation never changes source video bytes", initialLength, fixture.length())
            assertEquals("Thumbnail generation never changes source timestamps", initialModified, fixture.lastModified())

            val otherTreeIdentity = "other-synthetic-local-tree"
            val otherTreeFrame = File(
                cacheRoot,
                "${LocalVideoArtworkCache.treeCachePrefix(otherTreeIdentity)}-${LocalVideoArtworkCache.cacheKey(otherTreeIdentity, "other-video", 10L, 20L)}.jpg",
            ).apply { writeBytes(byteArrayOf(1, 2, 3)) }
            val selectedPartial = File(
                cacheRoot,
                "${LocalVideoArtworkCache.treeCachePrefix("synthetic-local-tree")}-${LocalVideoArtworkCache.cacheKey("synthetic-local-tree", "partial", 10L, 20L)}.tmp",
            ).apply { writeText("partial") }
            LocalVideoArtworkCache.clearForTree(context, "synthetic-local-tree")
            assertFalse("Forgetting a tree removes its generated frame", thumbnail.exists())
            assertFalse("Forgetting a tree removes its interrupted frame", selectedPartial.exists())
            assertTrue("Forgetting one tree preserves another tree's frames", otherTreeFrame.exists())
            otherTreeFrame.delete()
        } finally {
            LocalVideoArtworkCache.clearForTree(context, "synthetic-local-tree")
            SyntheticSafProvider.playbackFile = null
            fixture.delete()
        }
    }

    @Test(timeout = 30_000) fun contentOnlyEngineRendersOwnedH264Fixture() {
        val fixture = File(context.cacheDir, "synthetic-video.mp4")
        instrumentation.context.assets.open("synthetic-video.mp4").use { input -> fixture.outputStream().use { output -> input.copyTo(output) } }
        SyntheticSafProvider.reset()
        SyntheticSafProvider.playbackFile = fixture
        SyntheticSafProvider.subtitleContents = "1\n00:00:00,000 --> 00:00:02,000\nSynthetic local subtitle\n".toByteArray()
        val frame = CountDownLatch(1)
        val subtitleCue = CountDownLatch(1)
        val subtitleCuePositionMs = AtomicReference<Long?>()
        val failure = AtomicReference<String?>()
        val reference = AtomicReference<ExoPlayer>()
        val engineReference = AtomicReference<LocalPlaybackEngine>()
        val renderedView = AtomicReference<PlayerView>()
        val activity = instrumentation.startActivitySync(Intent(context, PreviewTestActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
        try {
            instrumentation.runOnMainSync {
                val engine = createLocalPlaybackEngine(context, initialSubtitleDelayMs = 500)
                engineReference.set(engine)
                val player = engine.player
                reference.set(player)
                player.volume = 0f
                activity.setContentView(PlayerView(activity).apply {
                    this.player = player
                    renderedView.set(this)
                })
                player.addListener(object : Player.Listener {
                    override fun onRenderedFirstFrame() { frame.countDown() }
                    override fun onCues(cueGroup: androidx.media3.common.text.CueGroup) {
                        if (cueGroup.cues.any { it.text?.contains("Synthetic local subtitle") == true }) {
                            subtitleCuePositionMs.compareAndSet(null, reference.get()?.currentPosition ?: 0L)
                            subtitleCue.countDown()
                        }
                    }
                    override fun onPlayerError(error: PlaybackException) { failure.set(error.errorCodeName); frame.countDown() }
                })
                player.setMediaItem(createLocalMediaItem(LocalPlaybackTarget(
                    tree = "synthetic-tree", documentId = "synthetic-video",
                    uri = "content://com.mangoloads.player.synthetic/video", label = "Synthetic",
                    sidecarSubtitles = listOf(LocalPlaybackSubtitle(
                        documentId = "synthetic-subtitle", parentDocumentId = "synthetic-parent",
                        displayName = "Synthetic.en.srt", mimeType = "application/x-subrip",
                        uri = "content://com.mangoloads.player.synthetic/subtitle",
                    )),
                )))
                player.prepare(); player.play()
            }
            assertTrue("No synthetic first frame", frame.await(20, TimeUnit.SECONDS))
            assertNull(failure.get())
            val videoSurface = renderedView.get().videoSurfaceView as? SurfaceView
            assertNotNull("Media3 exposes its local video SurfaceView", videoSurface)
            fun blueSampleCount(capturedFrame: BackdropFrame): Int {
                val framePixels = capturedFrame.bitmap.toPixelMap()
                val sampleXs = listOf(.40f, .50f, .60f).map { (capturedFrame.bitmap.width * it).toInt() }
                val sampleYs = listOf(.40f, .50f, .60f).map { (capturedFrame.bitmap.height * it).toInt() }
                return sampleXs.flatMap { x -> sampleYs.map { y -> framePixels[x, y] } }
                    .count { it.blue > it.red }
            }
            val glassFrame = runBlocking {
                copyVideoFrameForGlass(checkNotNull(videoSurface)) { blueSampleCount(it) >= 5 }
            }
            assertNotNull("A reduced-size still is available for playback Glass", glassFrame)
            val capturedFrame = checkNotNull(glassFrame)
            assertEquals(checkNotNull(videoSurface).width, capturedFrame.surfaceSize.width)
            assertEquals(videoSurface.height, capturedFrame.surfaceSize.height)
            assertTrue(maxOf(capturedFrame.bitmap.width, capturedFrame.bitmap.height) <= 900)
            val blueSamples = blueSampleCount(capturedFrame)
            assertTrue("Glass still contains the rendered blue test frame at interior samples; found $blueSamples/9", blueSamples >= 5)
            instrumentation.runOnMainSync {
                val player = reference.get()
                val subtitleGroup = player.currentTracks.groups.firstOrNull {
                    it.type == C.TRACK_TYPE_TEXT && it.isSupported
                }
                assertNotNull("Synthetic SRT sidecar is exposed as a supported track", subtitleGroup)
                player.trackSelectionParameters = player.trackSelectionParameters.buildUpon()
                    .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                    .setOverrideForType(TrackSelectionOverride(checkNotNull(subtitleGroup).mediaTrackGroup, listOf(0)))
                    .build()
                player.seekTo(0L)
                player.play()
            }
            assertTrue("Local sidecar cue reaches Media3's subtitle renderer", subtitleCue.await(5, TimeUnit.SECONDS))
            assertTrue(
                "The +0.5-second subtitle adjustment must delay the sidecar cue",
                checkNotNull(subtitleCuePositionMs.get()) in 350L..2_500L,
            )
            instrumentation.runOnMainSync {
                val player = reference.get()
                assertTrue(player.duration > 0)
                assertTrue("Synthetic MP4 must expose embedded audio", hasSupportedTrackType(player.currentTracks, C.TRACK_TYPE_AUDIO))
                assertTrue("Synthetic local SRT sidecar was not decoded", hasSupportedTrackType(player.currentTracks, C.TRACK_TYPE_TEXT))
                player.pause()
                player.seekTo(1000)
                assertEquals(1000L, player.currentPosition)
            }

            val player = checkNotNull(reference.get())
            instrumentation.runOnMainSync {
                assertEquals(listOf("en"), player.trackSelectionParameters.preferredAudioLanguages)
            }
            val trackSnapshot = AtomicReference(mutableStateOf(androidx.media3.common.Tracks.EMPTY))
            val selectedTrackType = mutableStateOf(C.TRACK_TYPE_TEXT)
            val trackListener = object : Player.Listener {
                override fun onTracksChanged(tracks: androidx.media3.common.Tracks) { trackSnapshot.get().value = tracks }
            }
            instrumentation.runOnMainSync {
                trackSnapshot.set(mutableStateOf(player.currentTracks))
                player.addListener(trackListener)
                (activity as PreviewTestActivity).setContent {
                    PlayerTheme {
                        PlayerTrackSelectionSheet(
                            player = player,
                            tracks = trackSnapshot.get().value,
                            trackType = selectedTrackType.value,
                            onDismiss = {},
                            onSelectionApplied = { trackSnapshot.get().value = player.currentTracks },
                        )
                    }
                }
            }
            assertTrue("Custom subtitle picker opens", awaitText("Subtitles", true))
            captureSyntheticScreenshot("player-subtitle-picker")
            val offLabel = context.getString(com.mangoloads.player.R.string.player_subtitles_off)
            var previousBounds: android.graphics.Rect? = null
            var previousWindow = -1
            var stableSamples = 0
            fun stableOffBounds() = awaitNode { node ->
                if (!node.isVisibleToUser || !node.isEnabled || !node.isClickable ||
                    node.contentDescription?.toString() != offLabel) return@awaitNode false
                val currentBounds = android.graphics.Rect().also(node::getBoundsInScreen)
                if (currentBounds.isEmpty) {
                    stableSamples = 0
                    previousBounds = null
                    return@awaitNode false
                }
                stableSamples = if (currentBounds == previousBounds && node.windowId == previousWindow) {
                    stableSamples + 1
                } else 1
                previousBounds = currentBounds
                previousWindow = node.windowId
                stableSamples >= 3
            }.let { android.graphics.Rect().also(it::getBoundsInScreen) }
            // Do not tap a footer position measured while the modal is still moving.
            val bounds = stableOffBounds()
            assertFalse("Subtitles-off row has visible bounds", bounds.isEmpty)
            val down = SystemClock.uptimeMillis()
            for (action in intArrayOf(android.view.MotionEvent.ACTION_DOWN, android.view.MotionEvent.ACTION_UP)) {
                val event = android.view.MotionEvent.obtain(
                    down, SystemClock.uptimeMillis(), action, bounds.exactCenterX(), bounds.exactCenterY(), 0,
                ).apply { source = android.view.InputDevice.SOURCE_TOUCHSCREEN }
                try {
                    assertTrue("Physical subtitle tap was injected", automation.injectInputEvent(event, true))
                } finally {
                    event.recycle()
                }
            }
            val offSelected = try {
                awaitSelectedRow(offLabel)
            } catch (failure: IllegalStateException) {
                captureSyntheticScreenshot("player-subtitles-off-not-selected", settleMs = 0)
                throw failure
            }
            val textTracksDisabled = AtomicReference(false)
            instrumentation.runOnMainSync {
                textTracksDisabled.set(C.TRACK_TYPE_TEXT in player.trackSelectionParameters.disabledTrackTypes)
            }
            assertTrue("Subtitles-off action updates Media3 track parameters", textTracksDisabled.get())
            assertTrue("Selecting subtitles off marks the accessible row selected", offSelected.isSelected ||
                offSelected.stateDescription?.toString() == context.getString(com.mangoloads.player.R.string.nav_item_selected))
            val automaticOption = awaitNode { it.contentDescription?.toString() == context.getString(com.mangoloads.player.R.string.player_tracks_automatic) }
            assertTrue("Automatic track selection is accessible", automaticOption.performAction(AccessibilityNodeInfo.ACTION_CLICK))
            val automaticSelected = awaitSelectedRow(context.getString(com.mangoloads.player.R.string.player_tracks_automatic))
            assertTrue("Automatic selection restores the default track policy", automaticSelected.isSelected || automaticSelected.stateDescription?.toString() == context.getString(com.mangoloads.player.R.string.nav_item_selected))
            val sidecarOption = awaitNode { it.contentDescription?.toString()?.startsWith("Synthetic.en.srt") == true }
            assertTrue("Selecting the local sidecar is accessible", sidecarOption.performAction(AccessibilityNodeInfo.ACTION_CLICK))
            val sidecarSelected = awaitNode {
                it.contentDescription?.toString()?.startsWith("Synthetic.en.srt") == true &&
                    (it.isSelected || it.stateDescription?.toString() == context.getString(com.mangoloads.player.R.string.nav_item_selected))
            }
            assertTrue("Selecting a supported sidecar marks its row selected", sidecarSelected.isSelected || sidecarSelected.stateDescription?.toString() == context.getString(com.mangoloads.player.R.string.nav_item_selected))
            instrumentation.runOnMainSync { selectedTrackType.value = C.TRACK_TYPE_AUDIO }
            assertTrue("Audio picker replaces the subtitle picker", awaitText("Audio", true))
            captureSyntheticScreenshot("player-audio-picker")
            val audioOption = awaitNode {
                it.isCheckable && it.contentDescription?.toString() != context.getString(com.mangoloads.player.R.string.player_tracks_automatic)
            }
            assertTrue("Supported audio track can be selected", audioOption.performAction(AccessibilityNodeInfo.ACTION_CLICK))
            assertTrue("Audio selection exposes its selected state", awaitNode {
                it.isCheckable && it.contentDescription?.toString() != context.getString(com.mangoloads.player.R.string.player_tracks_automatic) &&
                    (it.isSelected || it.stateDescription?.toString() == context.getString(com.mangoloads.player.R.string.nav_item_selected))
            }.let { it.isSelected || it.stateDescription?.toString() == context.getString(com.mangoloads.player.R.string.nav_item_selected) })
            instrumentation.runOnMainSync { player.removeListener(trackListener) }
        } finally {
            instrumentation.runOnMainSync { engineReference.get()?.release(); activity.finish() }
            SyntheticSafProvider.playbackFile = null
            SyntheticSafProvider.subtitleContents = null
            fixture.delete()
        }
    }

    @Test(timeout = 45_000) fun localAssSidecarUsesNativeRendererAndHonorsSubtitleDelay() {
        val fixture = File(context.cacheDir, "synthetic-ass-video.mp4")
        instrumentation.context.assets.open("synthetic-video.mp4").use { input ->
            fixture.outputStream().use { output -> input.copyTo(output) }
        }
        SyntheticSafProvider.reset()
        SyntheticSafProvider.playbackFile = fixture
        SyntheticSafProvider.subtitleAssContents = """
            [Script Info]
            Title: Synthetic local ASS
            ScriptType: v4.00+
            WrapStyle: 2
            PlayResX: 1280
            PlayResY: 720

            [V4+ Styles]
            Format: Name, Fontname, Fontsize, PrimaryColour, SecondaryColour, OutlineColour, BackColour, Bold, Italic, Underline, StrikeOut, ScaleX, ScaleY, Spacing, Angle, BorderStyle, Outline, Shadow, Alignment, MarginL, MarginR, MarginV, Encoding
            Style: Default,Arial,40,&H00FFFFFF,&H000000FF,&H00000000,&H80000000,0,0,0,0,100,100,0,0,1,2,1,2,20,20,30,1

            [Events]
            Format: Layer, Start, End, Style, Name, MarginL, MarginR, MarginV, Effect, Text
            Dialogue: 0,0:00:00.25,0:00:02.50,Default,,0,0,0,,Synthetic ASS subtitle
        """.trimIndent().toByteArray()
        val activity = instrumentation.startActivitySync(
            Intent(context, PreviewTestActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK),
        )
        val engineReference = AtomicReference<LocalPlaybackEngine>()
        val playerReference = AtomicReference<ExoPlayer>()
        val renderedView = AtomicReference<PlayerView>()
        val supportedAssTrack = CountDownLatch(1)
        val bitmapCue = CountDownLatch(1)
        val bitmapCuePositionMs = AtomicReference<Long?>()
        val failure = AtomicReference<String?>()
        try {
            instrumentation.runOnMainSync {
                val engine = createLocalPlaybackEngine(context, initialSubtitleDelayMs = 500)
                engineReference.set(engine)
                val player = engine.player
                playerReference.set(player)
                player.volume = 0f
                activity.setContentView(PlayerView(activity).apply {
                    this.player = player
                    renderedView.set(this)
                })
                player.addListener(object : Player.Listener {
                    override fun onTracksChanged(tracks: androidx.media3.common.Tracks) {
                        if (tracks.groups.any { group ->
                                group.type == C.TRACK_TYPE_TEXT && group.isSupported &&
                                    (0 until group.length).any { group.getTrackFormat(it).sampleMimeType == "text/x-ssa" }
                            }) supportedAssTrack.countDown()
                    }

                    override fun onCues(cueGroup: androidx.media3.common.text.CueGroup) {
                        if (cueGroup.cues.any { it.bitmap != null }) {
                            bitmapCuePositionMs.compareAndSet(null, player.currentPosition)
                            bitmapCue.countDown()
                        }
                    }

                    override fun onPlayerError(error: PlaybackException) { failure.set(error.errorCodeName) }
                })
                player.setMediaItem(createLocalMediaItem(LocalPlaybackTarget(
                    tree = "synthetic-tree", documentId = "synthetic-ass-video",
                    uri = "content://com.mangoloads.player.synthetic/video", label = "Synthetic ASS",
                    sidecarSubtitles = listOf(LocalPlaybackSubtitle(
                        documentId = "synthetic-subtitle-ass", parentDocumentId = "synthetic-parent",
                        displayName = "Synthetic.en.ass", mimeType = "text/x-ssa",
                        uri = "content://com.mangoloads.player.synthetic/subtitle-ass",
                    )),
                )))
                player.prepare()
                player.play()
            }
            assertTrue("The native ASS sidecar is exposed as a supported local subtitle track", supportedAssTrack.await(20, TimeUnit.SECONDS))
            instrumentation.runOnMainSync {
                val player = checkNotNull(playerReference.get())
                val group = checkNotNull(player.currentTracks.groups.firstOrNull { trackGroup ->
                    trackGroup.type == C.TRACK_TYPE_TEXT && trackGroup.isSupported &&
                        (0 until trackGroup.length).any { trackGroup.getTrackFormat(it).sampleMimeType == "text/x-ssa" }
                })
                val index = (0 until group.length).first { group.getTrackFormat(it).sampleMimeType == "text/x-ssa" }
                player.trackSelectionParameters = player.trackSelectionParameters.buildUpon()
                    .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                    .setOverrideForType(TrackSelectionOverride(group.mediaTrackGroup, listOf(index)))
                    .build()
            }
            assertTrue("ASS is rendered as an independent bitmap cue", bitmapCue.await(15, TimeUnit.SECONDS))
            assertNull("Native local subtitle playback reports no error", failure.get())
            assertTrue(
                "The renderer-level +0.5-second delay applies to native ASS subtitles",
                checkNotNull(bitmapCuePositionMs.get()) in 500L..2_500L,
            )
            val view = checkNotNull(renderedView.get())
            val videoFrame = view.findViewById<AspectRatioFrameLayout>(androidx.media3.ui.R.id.exo_content_frame)
            val subtitleView = view.findViewById<SubtitleView>(androidx.media3.ui.R.id.exo_subtitles)
            assertNotNull(videoFrame)
            assertNotNull(subtitleView)
            assertNotSame("ASS cues share the independent subtitle overlay, outside the video zoom frame", videoFrame, subtitleView.parent)
        } finally {
            instrumentation.runOnMainSync { engineReference.get()?.release(); activity.finish() }
            SyntheticSafProvider.playbackFile = null
            SyntheticSafProvider.subtitleAssContents = null
            fixture.delete()
        }
    }

    @Test(timeout = 45_000) fun bundledFfmpegAndPlatformDecodersCanShareTheLocalVideoSurface() {
        val fixture = File(context.cacheDir, "synthetic-decoder-switch.mp4")
        instrumentation.context.assets.open("synthetic-video.mp4").use { input ->
            fixture.outputStream().use { output -> input.copyTo(output) }
        }
        SyntheticSafProvider.reset()
        SyntheticSafProvider.playbackFile = fixture
        val engineReference = AtomicReference<LocalPlaybackEngine>()
        val awaitingPlatformFrame = java.util.concurrent.atomic.AtomicBoolean(false)
        val ffmpegFrame = CountDownLatch(1)
        val platformFrame = CountDownLatch(1)
        val failure = AtomicReference<String?>()
        val activity = instrumentation.startActivitySync(
            Intent(context, PreviewTestActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK),
        )
        try {
            instrumentation.runOnMainSync {
                val engine = createLocalPlaybackEngine(context)
                engineReference.set(engine)
                val player = engine.player
                player.volume = 0f
                activity.setContentView(PlayerView(activity).apply { this.player = player })
                player.addListener(object : Player.Listener {
                    override fun onRenderedFirstFrame() {
                        if (awaitingPlatformFrame.get()) platformFrame.countDown() else ffmpegFrame.countDown()
                    }

                    override fun onPlayerError(error: PlaybackException) { failure.set(error.errorCodeName) }
                })
                engine.decoderManager.selectVideoDecoder(DecoderMode.FFMPEG)
                player.setMediaItem(MediaItem.Builder().setUri("content://com.mangoloads.player.synthetic/video").build())
                player.prepare()
                player.play()
            }
            assertTrue("Bundled FFmpeg should render a frame from the selected local content URI", ffmpegFrame.await(20, TimeUnit.SECONDS))
            assertNull(failure.get())
            assertEquals("Forced decoder should report the bundled FFmpeg renderer", DecoderMode.FFMPEG,
                engineReference.get().decoderManager.activeVideoMode)

            instrumentation.runOnMainSync {
                val engine = checkNotNull(engineReference.get())
                awaitingPlatformFrame.set(true)
                engine.decoderManager.selectVideoDecoder(DecoderMode.AUTO)
                engine.player.seekTo(0L)
                engine.player.play()
            }
            assertTrue("Returning to automatic hardware-first decoding should render on the same surface", platformFrame.await(15, TimeUnit.SECONDS))
            assertNull(failure.get())
            assertTrue("Automatic mode should leave the forced software decoder", engineReference.get().decoderManager.activeVideoMode != DecoderMode.FFMPEG)
        } finally {
            instrumentation.runOnMainSync { engineReference.get()?.release(); activity.finish() }
            SyntheticSafProvider.playbackFile = null
            fixture.delete()
        }
    }

    @Test(timeout = 45_000) fun bundledFfmpegDecodesLegacyXvidAndLocalSidecarFromSelectedContentUri() {
        val fixture = File(context.cacheDir, "synthetic-xvid.avi")
        instrumentation.context.assets.open("synthetic-xvid.avi").use { input ->
            fixture.outputStream().use { output -> input.copyTo(output) }
        }
        SyntheticSafProvider.reset()
        SyntheticSafProvider.playbackFile = fixture
        SyntheticSafProvider.subtitleContents =
            "1\n00:00:00,000 --> 00:00:03,000\nSynthetic Xvid sidecar caption\n".toByteArray()
        val firstFrame = CountDownLatch(1)
        val videoTrack = CountDownLatch(1)
        val subtitleTrack = CountDownLatch(1)
        val subtitleCue = AtomicReference<CountDownLatch?>(null)
        val failure = AtomicReference<String?>()
        val engineReference = AtomicReference<LocalPlaybackEngine>()
        val playbackState = AtomicReference(Player.STATE_IDLE)
        val tracksSnapshot = AtomicReference(Tracks.EMPTY)
        val decoderMode = AtomicReference<DecoderMode?>(null)
        val mediaItem = createLocalMediaItem(
            LocalPlaybackTarget(
                tree = "synthetic-tree",
                documentId = "synthetic-video",
                uri = "content://com.mangoloads.player.synthetic/video",
                label = "Synthetic Xvid.avi",
                sidecarSubtitles = listOf(
                    LocalPlaybackSubtitle(
                        documentId = "synthetic-subtitle",
                        parentDocumentId = "synthetic-parent",
                        displayName = "Synthetic Xvid.en.srt",
                        mimeType = "application/x-subrip",
                        uri = "content://com.mangoloads.player.synthetic/subtitle",
                    ),
                ),
            ),
        )
        assertEquals("video/x-msvideo", mediaItem.localConfiguration?.mimeType)
        val activity = instrumentation.startActivitySync(
            Intent(context, PreviewTestActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK),
        )
        try {
            instrumentation.runOnMainSync {
                val engine = createLocalPlaybackEngine(context)
                engineReference.set(engine)
                val player = engine.player
                player.volume = 0f
                activity.setContentView(PlayerView(activity).apply { this.player = player })
                player.addListener(object : Player.Listener {
                    override fun onRenderedFirstFrame() {
                        playbackState.set(player.playbackState)
                        tracksSnapshot.set(player.currentTracks)
                        decoderMode.set(engine.decoderManager.activeVideoMode)
                        firstFrame.countDown()
                    }
                    override fun onPlaybackStateChanged(state: Int) { playbackState.set(state) }
                    override fun onTracksChanged(tracks: androidx.media3.common.Tracks) {
                        tracksSnapshot.set(tracks)
                        if (hasSupportedTrackType(tracks, C.TRACK_TYPE_VIDEO)) videoTrack.countDown()
                        if (tracks.groups.any { it.type == C.TRACK_TYPE_TEXT && it.isSupported }) subtitleTrack.countDown()
                    }
                    override fun onCues(cueGroup: androidx.media3.common.text.CueGroup) {
                        if (cueGroup.cues.any { it.text?.contains("Synthetic Xvid sidecar caption") == true }) {
                            subtitleCue.get()?.countDown()
                        }
                    }
                    override fun onPlayerError(error: PlaybackException) {
                        failure.set("${error.errorCodeName}: ${error.message}")
                        firstFrame.countDown()
                        videoTrack.countDown()
                        subtitleCue.get()?.countDown()
                    }
                })
                engine.decoderManager.selectVideoDecoder(DecoderMode.FFMPEG)
                player.setMediaItem(mediaItem)
                player.prepare()
                player.play()
            }
            val rendered = firstFrame.await(20, TimeUnit.SECONDS)
            val trackFound = videoTrack.await(1, TimeUnit.SECONDS)
            assertTrue(
                "Bundled FFmpeg should demux and decode Xvid/MPEG-4 from selected content URI " +
                    "(track=$trackFound, state=${playbackState.get()}, " +
                    "tracks=${summarizeTracks(tracksSnapshot.get())}, error=${failure.get()})",
                rendered,
            )
            assertNull(failure.get())
            assertEquals(DecoderMode.FFMPEG, decoderMode.get())
            val observedTracks = tracksSnapshot.get()
            assertTrue(
                "Legacy AVI fixture should expose a supported video track " +
                    "(state=${playbackState.get()}, tracks=${summarizeTracks(observedTracks)}, error=${failure.get()})",
                hasSupportedTrackType(observedTracks, C.TRACK_TYPE_VIDEO),
            )
            val subtitleTrackFound = subtitleTrack.await(5, TimeUnit.SECONDS)
            assertTrue(
                "Legacy FFmpeg source should expose its local SRT sidecar track " +
                    "(state=${playbackState.get()}, tracks=${summarizeTracks(tracksSnapshot.get())}, error=${failure.get()})",
                subtitleTrackFound,
            )
            val subtitleGroup = tracksSnapshot.get().groups.firstOrNull {
                it.type == C.TRACK_TYPE_TEXT && it.isSupported
            }
            assertNotNull("Legacy FFmpeg source should merge a local SRT sidecar track", subtitleGroup)
            val cue = CountDownLatch(1)
            subtitleCue.set(cue)
            instrumentation.runOnMainSync {
                val player = checkNotNull(engineReference.get()).player
                player.trackSelectionParameters = player.trackSelectionParameters.buildUpon()
                    .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                    .setOverrideForType(TrackSelectionOverride(checkNotNull(subtitleGroup).mediaTrackGroup, listOf(0)))
                    .build()
                player.seekTo(0L)
                player.play()
            }
            assertTrue(
                "Legacy FFmpeg source should decode its selected local SRT cue " +
                    "(state=${playbackState.get()}, tracks=${tracksSnapshot.get().groups}, error=${failure.get()})",
                cue.await(5, TimeUnit.SECONDS),
            )
            assertNull(failure.get())
        } finally {
            instrumentation.runOnMainSync { engineReference.get()?.release(); activity.finish() }
            SyntheticSafProvider.playbackFile = null
            SyntheticSafProvider.subtitleContents = null
            fixture.delete()
        }
    }

    @Test fun subtitleViewportIsIndependentFromVideoResizeFrame() {
        val reference = AtomicReference<PlayerView>()
        instrumentation.runOnMainSync { reference.set(PlayerView(context)) }
        val view = reference.get()
        val videoFrame = view.findViewById<AspectRatioFrameLayout>(androidx.media3.ui.R.id.exo_content_frame)
        val subtitles = view.findViewById<SubtitleView>(androidx.media3.ui.R.id.exo_subtitles)
        assertNotNull(videoFrame)
        assertNotNull(subtitles)
        assertSame("Video keeps its resize-managed content frame", view, videoFrame.parent)
        assertSame("Captions use the independent player viewport", view, subtitles.parent)
        assertNotSame("Caption layout is never nested in the zoomable video frame", videoFrame, subtitles.parent)
        subtitles.setFractionalTextSize(0.08f, true)
        subtitles.setBottomPaddingFraction(0.18f)
        view.setResizeMode(AspectRatioFrameLayout.RESIZE_MODE_ZOOM)
        assertEquals(1f, subtitles.scaleX)
        assertEquals(1f, subtitles.scaleY)
    }

    @Test fun captionAppearancePreferencesPersistAndClampToSupportedValues() {
        val preferences = context.getSharedPreferences(
            com.mangoloads.player.ui.glass.PlayerUiSettingsStore.PREFERENCES_NAME,
            android.content.Context.MODE_PRIVATE,
        )
        uiPreferencesSnapshot = SharedPreferencesSnapshot(preferences).also { it.clearForTest() }
        val store = com.mangoloads.player.ui.glass.PlayerUiSettingsStore(context)
        assertEquals(0.0533f, store.captionTextSize(), 0.0001f)
        assertEquals(0.08f, store.captionBottomPadding(), 0.0001f)
        assertEquals(0, store.captionDelayMs())
        store.setCaptionTextSize(0.072f)
        store.setCaptionBottomPadding(0.16f)
        store.setCaptionDelayMs(1_250)
        store.setCaptionTextSize(0.4f)
        val reopened = com.mangoloads.player.ui.glass.PlayerUiSettingsStore(context)
        assertEquals(0.09f, reopened.captionTextSize(), 0.0001f)
        assertEquals(1_300, reopened.captionDelayMs())
        reopened.setCaptionTextSize(0.072f)
        assertEquals(0.072f, reopened.captionTextSize(), 0.0001f)
        assertEquals(0.16f, reopened.captionBottomPadding(), 0.0001f)
        reopened.setCaptionBottomPadding(-0.5f)
        assertEquals(0f, com.mangoloads.player.ui.glass.PlayerUiSettingsStore(context).captionBottomPadding(), 0.0001f)
        reopened.setCaptionDelayMs(-1_250)
        assertEquals(-1_300, reopened.captionDelayMs())
        reopened.setCaptionDelayMs(Int.MAX_VALUE)
        assertEquals(10_000, reopened.captionDelayMs())
    }

    @Test(timeout = 90_000)
    fun speedSelectionIsSessionOnlyUntilExplicitlySavedAndReset() = verifySpeedDefaults(includeEdition = false)

    @Test(timeout = 120_000)
    fun verifiedFileSpeedIsIsolatedAndCanInheritAgain() = verifySpeedDefaults(includeEdition = true)

    @Test(timeout = 120_000)
    fun verifiedSeriesSpeedAppliesAcrossEpisodesUntilExplicitlyReset() =
        verifySpeedDefaults(includeEdition = false, includeGroup = true)

    @Test(timeout = 115_000)
    fun verifiedFileFramingOverridesSeriesAndResetOnlyAffectsFuturePlays() {
        val store = com.mangoloads.player.ui.glass.PlayerUiSettingsStore(context)
        val prefs = context.getSharedPreferences(
            com.mangoloads.player.ui.glass.PlayerUiSettingsStore.PREFERENCES_NAME, Context.MODE_PRIVATE,
        )
        uiPreferencesSnapshot = SharedPreferencesSnapshot(prefs)
        val fixture = File.createTempFile("owned-framing-", ".mp4", context.cacheDir)
        instrumentation.context.assets.open("resume-sdr-proof.mp4").use { input ->
            fixture.outputStream().use { output -> input.copyTo(output) }
        }
        val edition = checkNotNull(WatchEditionIdentity.fromVerifiedDocument(
            "owned-framing", fixture.name, fixture.length(), fixture.lastModified(),
        ))
        val changed = checkNotNull(WatchEditionIdentity.fromVerifiedDocument(
            "owned-framing", fixture.name, fixture.length(), fixture.lastModified() + 1,
        ))
        val group = checkNotNull(PlaybackTitleScope.fromVerifiedMatch("owned-framing", WatchPublicMatch(
            checkNotNull(WatchPublicIdentity.fromMatch("tt1234567", true, 1, 1)), WatchMatchEvidence.USER_CONFIRMED,
        )))
        SyntheticSafProvider.reset()
        SyntheticSafProvider.playbackFile = fixture
        val activity = instrumentation.startActivitySync(
            Intent(context, PreviewTestActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK),
        ) as PreviewTestActivity
        fun mount(id: Int, file: WatchEditionIdentity?, scope: PlaybackTitleScope?) {
            instrumentation.runOnMainSync {
                activity.setContent {
                    androidx.compose.runtime.key(id) {
                        PlayerTheme {
                            LocalPlayerScreen(
                                LocalPlaybackTarget("owned-framing", fixture.name,
                                    "content://com.mangoloads.player.synthetic/video",
                                    "Owned framing proof $id", playWhenReady = false, sessionId = id.toLong(),
                                    preferenceEdition = file, preferenceTitle = scope),
                                activity.lifecycle, onCheckpoint = { _, _, _ -> }, onClose = {},
                                isFullScreen = false, onToggleFullScreen = {},
                            )
                        }
                    }
                }
            }
            assertTrue(awaitText("Back to library", true))
        }
        fun assertNativeMode(expected: Int) {
            var actual: Int? = null
            val deadline = SystemClock.uptimeMillis() + 4_000L
            do {
                instrumentation.runOnMainSync {
                    val captions = activity.findViewById<android.view.View>(androidx.media3.ui.R.id.exo_subtitles)
                    actual = generateSequence(captions) { it.parent as? android.view.View }
                        .filterIsInstance<PlayerView>().firstOrNull()?.resizeMode
                }
                if (actual == expected) return
                SystemClock.sleep(50)
            } while (SystemClock.uptimeMillis() < deadline)
            assertEquals("Existing PlayerView receives the selected framing without changing the media", expected, actual)
        }
        fun click(label: String) {
            val root = checkNotNull(automation.rootInActiveWindow)
            val rootBounds = android.graphics.Rect().also(root::getBoundsInScreen)
            var node: AccessibilityNodeInfo? = awaitNode {
                it.isVisibleToUser && (it.contentDescription?.toString() == label || it.text?.toString() == label)
            }
            while (node != null) {
                val candidate = node
                if (android.graphics.Rect().also(candidate::getBoundsInScreen) == rootBounds) break
                if (candidate.isClickable && candidate.isVisibleToUser && candidate.isEnabled &&
                    candidate.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return
                node = candidate.parent
            }
            captureSyntheticScreenshot("e05-framing-unreachable")
            error("Unable to activate $label")
        }
        fun openVideo() { click("Playback options"); click("Video") }
        val defaults = context.getString(com.mangoloads.player.R.string.player_framing_defaults)
        val scopeLabel = context.getString(com.mangoloads.player.R.string.player_framing_scope_file)
        val save = context.getString(com.mangoloads.player.R.string.player_framing_save, scopeLabel)
        val reset = context.getString(com.mangoloads.player.R.string.player_framing_reset, scopeLabel)
        val updated = context.getString(com.mangoloads.player.R.string.player_framing_saved)
        try {
            assertTrue(runBlocking { store.saveDefaultPlaybackFraming(PlaybackFraming.CROP) })
            assertTrue(runBlocking { store.saveTitlePlaybackFraming(group, PlaybackFraming.STRETCH) })
            mount(1, edition, group)
            assertNativeMode(AspectRatioFrameLayout.RESIZE_MODE_FILL)
            openVideo()
            click(context.getString(com.mangoloads.player.R.string.player_resize_fit))
            assertNativeMode(AspectRatioFrameLayout.RESIZE_MODE_FIT)
            assertNull("Adjusting framing is session-only until explicitly saved", store.editionPlaybackFraming(edition))
            openVideo()
            click(defaults)
            click(save)
            assertTrue(awaitText(updated, true))
            assertEquals(PlaybackFraming.FIT, store.editionPlaybackFraming(edition))
            assertEquals(PlaybackFraming.STRETCH, store.titlePlaybackFraming(group))
            assertEquals(PlaybackFraming.CROP, store.defaultPlaybackFraming())
            captureSyntheticScreenshot("e05-framing-saved-file")

            mount(2, changed, group)
            assertNativeMode(AspectRatioFrameLayout.RESIZE_MODE_FILL)
            mount(3, edition, group)
            assertNativeMode(AspectRatioFrameLayout.RESIZE_MODE_FIT)
            openVideo()
            click(defaults)
            click(reset)
            assertTrue(awaitText(updated, true))
            assertNull(store.editionPlaybackFraming(edition))
            assertNativeMode(AspectRatioFrameLayout.RESIZE_MODE_FIT)
            captureSyntheticScreenshot("e05-framing-reset-file")
            mount(4, edition, group)
            assertNativeMode(AspectRatioFrameLayout.RESIZE_MODE_FILL)
            mount(5, changed, null)
            assertNativeMode(AspectRatioFrameLayout.RESIZE_MODE_ZOOM)
        } finally {
            instrumentation.runOnMainSync { activity.setContent {}; activity.finish() }
            SyntheticSafProvider.playbackFile = null
            fixture.delete()
        }
    }

    private fun verifySpeedDefaults(includeEdition: Boolean, includeGroup: Boolean = false) {
        val store = com.mangoloads.player.ui.glass.PlayerUiSettingsStore(context)
        val prefs = context.getSharedPreferences(
            com.mangoloads.player.ui.glass.PlayerUiSettingsStore.PREFERENCES_NAME, android.content.Context.MODE_PRIVATE,
        )
        uiPreferencesSnapshot = SharedPreferencesSnapshot(prefs)
        assertTrue(runBlocking { store.saveDefaultPlaybackSpeed(1f) })
        val fixture = File.createTempFile("owned-speed-", ".mp4", context.cacheDir)
        instrumentation.context.assets.open("synthetic-video.mp4").use { input ->
            fixture.outputStream().use { input.copyTo(it) }
        }
        SyntheticSafProvider.reset()
        SyntheticSafProvider.playbackFile = fixture
        val activity = instrumentation.startActivitySync(
            Intent(context, PreviewTestActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK),
        ) as PreviewTestActivity
        val mountedSession = java.util.concurrent.atomic.AtomicInteger()
        val lateEdition = mutableStateOf<com.mangoloads.player.ui.player.WatchEditionIdentity?>(null)
        fun mount(
            id: Int, edition: com.mangoloads.player.ui.player.WatchEditionIdentity? = null, loadEditionLater: Boolean = false,
            title: com.mangoloads.player.ui.player.PlaybackTitleScope? = null,
        ) = instrumentation.runOnMainSync {
            activity.setContent {
                androidx.compose.runtime.key(id) {
                    PlayerTheme {
                        LocalPlayerScreen(
                            LocalPlaybackTarget(
                                "owned-speed", "fixture-$id", "content://com.mangoloads.player.synthetic/video",
                                "Owned speed fixture $id", playWhenReady = false, sessionId = id.toLong(),
                                preferenceEdition = if (loadEditionLater) lateEdition.value else edition,
                                preferenceTitle = title,
                            ),
                            activity.lifecycle, onCheckpoint = { _, _, _ -> }, onClose = {},
                            isFullScreen = false, onToggleFullScreen = {},
                            onControlsVisibilityChanged = { if (it) mountedSession.set(id) },
                        )
                    }
                }
            }
        }
        fun awaitMounted(id: Int): Boolean {
            val end = SystemClock.uptimeMillis() + 6_000
            while (SystemClock.uptimeMillis() < end && mountedSession.get() != id) SystemClock.sleep(40)
            return mountedSession.get() == id
        }
        fun selectedRate(rate: String): Boolean {
            val end = SystemClock.uptimeMillis() + 6_000
            fun find(node: AccessibilityNodeInfo): Boolean {
                fun containsRate(n: AccessibilityNodeInfo): Boolean {
                    if (n.text?.toString()?.contains(rate) == true || n.contentDescription?.toString()?.contains(rate) == true) return true
                    for (i in 0 until n.childCount) n.getChild(i)?.let { if (containsRate(it)) return true }
                    return false
                }
                fun hasCheck(n: AccessibilityNodeInfo): Boolean {
                    if (n.text?.toString()?.contains("✓") == true) return true
                    for (i in 0 until n.childCount) if (n.getChild(i)?.let(::hasCheck) == true) return true
                    return false
                }
                val bounds = android.graphics.Rect().also(node::getBoundsInScreen)
                if (node.isVisibleToUser && node.isClickable && bounds.height() <= 120 &&
                    (node.isSelected || hasCheck(node)) && containsRate(node)) return true
                for (i in 0 until node.childCount) {
                    val child = try { node.getChild(i) } catch (_: IndexOutOfBoundsException) { null }
                    if (child != null && find(child)) return true
                }
                return false
            }
            while (SystemClock.uptimeMillis() < end) {
                if (automation.rootInActiveWindow?.let(::find) == true) return true
                PlayerTestMenuScroll.step()
                SystemClock.sleep(60)
            }
            return false
        }
        fun activate(label: String) {
            val deadline = SystemClock.uptimeMillis() + 6_000
            while (SystemClock.uptimeMillis() < deadline) {
                val root = automation.rootInActiveWindow
                fun find(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
                    if (node.isVisibleToUser && node.isEnabled &&
                        (node.text?.toString() == label || node.contentDescription?.toString() == label)
                    ) return node
                    for (index in 0 until node.childCount) node.getChild(index)?.let { find(it) }?.let { return it }
                    return null
                }
                val bounds = android.graphics.Rect().also { root?.getBoundsInScreen(it) }
                var candidate = root?.let { find(it) }
                while (candidate != null) {
                    val node = candidate
                    if (android.graphics.Rect().also(node::getBoundsInScreen) == bounds) break
                    if (node.isClickable && node.isVisibleToUser && node.isEnabled &&
                        node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                    ) return
                    candidate = node.parent
                }
                PlayerTestMenuScroll.step()
                SystemClock.sleep(60)
            }
            captureSyntheticScreenshot("e05-speed-default-unreachable")
            error("Cannot activate owned control $label")
        }
        fun openSpeed() = activate("Playback speed")
        fun currentDefault(value: String) =
            context.getString(com.mangoloads.player.R.string.player_speed_default_current, value)

        try {
            mount(1)
            assertTrue(awaitMounted(1))
            openSpeed()
            assertTrue(awaitText(currentDefault("1×"), true))
            activate("1.25×")
            assertEquals("Ordinary speed changes must not change the global value", 1f, store.defaultPlaybackSpeed(), 0f)
            openSpeed()
            activate(context.getString(com.mangoloads.player.R.string.player_speed_save_default, "1.25×"))
            assertTrue(awaitText(currentDefault("1.25×"), true))
            assertEquals(1.25f, store.defaultPlaybackSpeed(), 0f)
            captureSyntheticScreenshot("e05-speed-default-saved")

            mount(2)
            assertTrue(awaitMounted(2))
            openSpeed()
            assertTrue("A fresh video applies the explicit default", selectedRate("1.25×"))
            activate(context.getString(com.mangoloads.player.R.string.player_speed_reset_default))
            assertTrue(awaitText(currentDefault("1×"), true))
            assertTrue("Reset is for new videos, not an unsolicited change to the current speed", selectedRate("1.25×"))
            assertEquals(1f, store.defaultPlaybackSpeed(), 0f)
            captureSyntheticScreenshot("e05-speed-default-reset")

            mount(3)
            assertTrue(awaitMounted(3))
            openSpeed()
            assertTrue(selectedRate("1×"))
            if (includeEdition) {
                val edition = checkNotNull(com.mangoloads.player.ui.player.WatchEditionIdentity.fromVerifiedDocument(
                    "owned-speed", "same-opaque-document", 200, 100,
                ))
                val changed = checkNotNull(com.mangoloads.player.ui.player.WatchEditionIdentity.fromVerifiedDocument(
                    "owned-speed", "same-opaque-document", 200, 200,
                ))
                assertTrue(runBlocking { store.saveDefaultPlaybackSpeed(1.25f) })
                mount(4, edition)
                assertTrue(awaitMounted(4))
                openSpeed()
                assertTrue(selectedRate("1.25×"))
                activate("1×")
                openSpeed()
                activate(context.getString(com.mangoloads.player.R.string.player_speed_save_edition, "1×"))
                assertTrue(awaitText(context.getString(com.mangoloads.player.R.string.player_speed_edition_current, "1×"), true))
                assertEquals(1f, checkNotNull(store.editionPlaybackSpeed(edition)), 0f)
                assertEquals(1.25f, store.defaultPlaybackSpeed(), 0f)
                assertNull(store.editionPlaybackSpeed(changed))
                captureSyntheticScreenshot("e05-speed-this-file-saved")

                mount(5, changed)
                assertTrue(awaitMounted(5))
                openSpeed()
                assertTrue("A changed file revision must inherit the app default", selectedRate("1.25×"))
                mount(6, edition)
                assertTrue(awaitMounted(6))
                openSpeed()
                assertTrue("This exact file's explicit 1× survives reopening", selectedRate("1×"))
                activate(context.getString(com.mangoloads.player.R.string.player_speed_reset_edition))
                assertTrue(awaitText(context.getString(com.mangoloads.player.R.string.player_speed_edition_inherits), true))
                assertNull(store.editionPlaybackSpeed(edition))
                assertTrue("Reset must not change the current session", selectedRate("1×"))
                captureSyntheticScreenshot("e05-speed-this-file-reset")
                mount(7, edition)
                assertTrue(awaitMounted(7))
                openSpeed()
                assertTrue(selectedRate("1.25×"))

                assertTrue(runBlocking { store.saveEditionPlaybackSpeed(edition, .75f) })
                mount(8, loadEditionLater = true)
                assertTrue(awaitMounted(8))
                openSpeed()
                activate("1.5×")
                instrumentation.runOnMainSync { lateEdition.value = edition }
                openSpeed()
                assertTrue(awaitText(context.getString(com.mangoloads.player.R.string.player_speed_edition_current, "0.75×"), true))
                assertTrue("A late verified identity must not override a session choice", selectedRate("1.5×"))

                instrumentation.runOnMainSync { lateEdition.value = null }
                mount(9, loadEditionLater = true)
                assertTrue(awaitMounted(9))
                openSpeed()
                assertTrue(selectedRate("1.25×"))
                instrumentation.runOnMainSync { lateEdition.value = edition }
                assertTrue("An untouched session may receive its verified file speed without restart", selectedRate("0.75×"))
            }
            if (includeGroup) {
                fun series(id: String, episode: Int): com.mangoloads.player.ui.player.PlaybackTitleScope = checkNotNull(
                    com.mangoloads.player.ui.player.PlaybackTitleScope.fromVerifiedMatch("owned-speed", WatchPublicMatch(
                        checkNotNull(WatchPublicIdentity.fromMatch(id, true, 1, episode)), WatchMatchEvidence.USER_CONFIRMED,
                    )),
                )
                val episodeOne = series("tt1234567", 1)
                val episodeTwo = series("tt1234567", 2)
                val unrelated = series("tt7654321", 1)
                val exactFile = checkNotNull(com.mangoloads.player.ui.player.WatchEditionIdentity.fromVerifiedDocument(
                    "owned-speed", "owned-series-episode-two", 200, 100,
                ))
                val seriesLabel = context.getString(com.mangoloads.player.R.string.player_speed_scope_series)
                assertTrue(runBlocking { store.saveDefaultPlaybackSpeed(1.25f) })
                mount(10, title = episodeOne)
                assertTrue(awaitMounted(10))
                openSpeed()
                activate("1.5×")
                openSpeed()
                activate(context.getString(com.mangoloads.player.R.string.player_speed_save_title, "1.5×", seriesLabel))
                assertTrue(awaitText(context.getString(com.mangoloads.player.R.string.player_speed_title_current, seriesLabel, "1.5×"), true))
                assertEquals(1.5f, checkNotNull(store.titlePlaybackSpeed(episodeTwo)), 0f)
                assertNull(store.titlePlaybackSpeed(unrelated))
                captureSyntheticScreenshot("e05-speed-series-saved")

                assertTrue(runBlocking { store.saveEditionPlaybackSpeed(exactFile, 1f) })
                mount(11, edition = exactFile, title = episodeTwo)
                assertTrue(awaitMounted(11))
                openSpeed()
                assertTrue("The exact file overrides the series rate", selectedRate("1×"))
                activate(context.getString(com.mangoloads.player.R.string.player_speed_reset_edition_title))
                assertTrue(awaitText(context.getString(com.mangoloads.player.R.string.player_speed_edition_inherits_title), true))

                mount(12, edition = exactFile, title = episodeTwo)
                assertTrue(awaitMounted(12))
                openSpeed()
                assertTrue("Another episode inherits the series rate before the app default", selectedRate("1.5×"))
                activate(context.getString(com.mangoloads.player.R.string.player_speed_reset_title, seriesLabel))
                assertTrue(awaitText(context.getString(com.mangoloads.player.R.string.player_speed_title_inherits, seriesLabel, "1.25×"), true))
                assertTrue("Reset is prospective", selectedRate("1.5×"))
                captureSyntheticScreenshot("e05-speed-series-reset")

                mount(13, title = episodeOne)
                assertTrue(awaitMounted(13))
                openSpeed()
                assertTrue(selectedRate("1.25×"))
            }
        } finally {
            instrumentation.runOnMainSync { activity.setContent {}; activity.finish() }
            SyntheticSafProvider.playbackFile = null
            fixture.delete()
        }
    }

    @Test(timeout = 95_000)
    fun configuredDoubleTapAndAccessibilityUseTheSameExactSignedSeekSteps() {
        val prefs = context.getSharedPreferences(
            com.mangoloads.player.ui.glass.PlayerUiSettingsStore.PREFERENCES_NAME, Context.MODE_PRIVATE,
        )
        uiPreferencesSnapshot = SharedPreferencesSnapshot(prefs)
        uiPreferencesSnapshot?.clearForTest()
        val store = com.mangoloads.player.ui.glass.PlayerUiSettingsStore(context)
        val fixture = File.createTempFile("owned-double-tap-", ".mp4", context.cacheDir)
        instrumentation.context.assets.open("synthetic-video.mp4").use { input ->
            fixture.outputStream().use { input.copyTo(it) }
        }
        val oldLength = fixture.length()
        val oldModified = fixture.lastModified()
        val originalDigest = java.security.MessageDigest.getInstance("SHA-256").digest(fixture.readBytes())
        SyntheticSafProvider.reset()
        SyntheticSafProvider.playbackFile = fixture
        val activity = instrumentation.startActivitySync(
            Intent(context, PreviewTestActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK),
        ) as PreviewTestActivity
        fun native(): Player? {
            val captions = activity.findViewById<android.view.View>(androidx.media3.ui.R.id.exo_subtitles)
            return generateSequence(captions) { it.parent as? android.view.View }
                .filterIsInstance<PlayerView>().firstOrNull()?.player
        }
        fun position(): Long {
            var value = -1L
            instrumentation.runOnMainSync { value = native()?.currentPosition ?: -1L }
            return value
        }
        fun awaitPosition(expected: Long, tolerance: Long = 750L) {
            val until = SystemClock.uptimeMillis() + 8_000
            while (SystemClock.uptimeMillis() < until && kotlin.math.abs(position() - expected) > tolerance)
                SystemClock.sleep(80)
            assertEquals("Exact local native seek position", expected.toDouble(), position().toDouble(), tolerance.toDouble())
        }
        fun activate(label: String) {
            val root = checkNotNull(automation.rootInActiveWindow)
            val bounds = android.graphics.Rect().also(root::getBoundsInScreen)
            val node = awaitNode {
                it.isVisibleToUser && (it.text?.toString() == label || it.contentDescription?.toString() == label)
            }
            for (parent in generateSequence(node) { it.parent }.take(5)) {
                val parentBounds = android.graphics.Rect().also(parent::getBoundsInScreen)
                if (parentBounds == bounds) break
                if (parent.isClickable && parent.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return
            }
            error("The fixture option '$label' has no screen action")
        }
        fun awaitChromeAfterMenuExit() {
            var stableSince = 0L
            val deadline = SystemClock.uptimeMillis() + 6_000
            while (SystemClock.uptimeMillis() < deadline) {
                val root = automation.rootInActiveWindow
                fun hasMenu(node: AccessibilityNodeInfo): Boolean {
                    if (node.isVisibleToUser && node.contentDescription?.toString() == "Close playback menu") return true
                    for (i in 0 until node.childCount) if (node.getChild(i)?.let(::hasMenu) == true) return true
                    return false
                }
                if (root != null && !hasMenu(root)) {
                    if (stableSince == 0L) stableSince = SystemClock.uptimeMillis()
                    if (SystemClock.uptimeMillis() - stableSince >= 260) return
                } else stableSince = 0L
                SystemClock.sleep(40)
            }
            error("Playback menu did not finish its reverse transition")
        }
        fun injectVideoDoubleTap(right: Boolean) {
            val root = checkNotNull(automation.rootInActiveWindow)
            val area = android.graphics.Rect().also(root::getBoundsInScreen)
            val x = area.left + area.width() * if (right) .75f else .25f
            // Above the center transport cluster, below the top toolbar.
            val y = area.top + area.height() * .32f
            repeat(2) { tap ->
                val down = SystemClock.uptimeMillis()
                for (action in intArrayOf(android.view.MotionEvent.ACTION_DOWN, android.view.MotionEvent.ACTION_UP)) {
                    val event = android.view.MotionEvent.obtain(down, SystemClock.uptimeMillis(), action, x, y, 0)
                    event.source = android.view.InputDevice.SOURCE_TOUCHSCREEN
                    try {
                        assertTrue("Owned test video receives a real touch gesture", automation.injectInputEvent(event, true))
                    } finally { event.recycle() }
                }
                if (tap == 0) SystemClock.sleep(105)
            }
        }
        fun accessibleSeek(label: String) {
            val surface = awaitNode { node ->
                node.isVisibleToUser && node.actionList.any { it.label?.toString() == label }
            }
            val action = surface.actionList.single { it.label?.toString() == label }
            assertTrue("The exact configured seek action is accessible", surface.performAction(action.id))
        }
        try {
            instrumentation.runOnMainSync {
                activity.setContent {
                    PlayerTheme {
                        LocalPlayerScreen(
                            LocalPlaybackTarget("owned-synthetic-seek", fixture.name,
                                "content://com.mangoloads.player.synthetic/video", "Owned seek sample",
                                positionMs = 9_000L, playWhenReady = false),
                            activity.lifecycle, onCheckpoint = { _, _, _ -> }, onClose = {},
                            isFullScreen = false, onToggleFullScreen = {},
                        )
                    }
                }
            }
            assertTrue(awaitText("Back to library", true))
            awaitPosition(9_000L)
            var duration = 0L
            instrumentation.runOnMainSync { duration = native()?.duration ?: 0L }
            assertTrue("The owned 30-second asset is loaded", duration in 29_000L..31_000L)
            assertEquals(10, store.doubleTapSeekSteps().backSeconds)
            assertEquals(10, store.doubleTapSeekSteps().forwardSeconds)
            activate("Playback options")
            activate("Double-tap seek")
            activate("Seek back · 10 seconds")
            activate("5 seconds")
            activate("Seek forward · 10 seconds")
            activate("20 seconds")
            assertTrue(awaitText("Seek back · 5 seconds", true))
            assertTrue(awaitText("Seek forward · 20 seconds", true))
            captureSyntheticScreenshot("e08-configured-seek-intervals")
            assertEquals(5, store.doubleTapSeekSteps().backSeconds)
            assertEquals(20, store.doubleTapSeekSteps().forwardSeconds)
            activate("Close playback menu")
            awaitPosition(9_000L)
            val mediaVolume = checkNotNull(context.getSystemService(android.media.AudioManager::class.java))
            val volumeBefore = mediaVolume.getStreamVolume(android.media.AudioManager.STREAM_MUSIC)
            var brightnessBefore = Float.NaN
            instrumentation.runOnMainSync { brightnessBefore = activity.window.attributes.screenBrightness }
            // Exercise both clamps in one user-driven sequence. The duration boundary
            // can enter Media3's terminal state, so leave it last instead of injecting
            // a native seek during the transition to set up the lower-bound case.
            awaitChromeAfterMenuExit()
            injectVideoDoubleTap(right = false)
            awaitPosition(4_000L)
            injectVideoDoubleTap(right = false)
            awaitPosition(0L, tolerance = 500L)
            injectVideoDoubleTap(right = true)
            awaitPosition(20_000L)
            accessibleSeek("Seek back 5 seconds")
            awaitPosition(15_000L)
            accessibleSeek("Seek forward 20 seconds")
            awaitPosition(duration, tolerance = 500L)
            assertEquals("Seeking must not alter system media volume", volumeBefore,
                mediaVolume.getStreamVolume(android.media.AudioManager.STREAM_MUSIC))
            instrumentation.runOnMainSync {
                assertEquals("Seeking must not alter the separate brightness gesture", brightnessBefore,
                    activity.window.attributes.screenBrightness, .001f)
            }
            assertEquals(oldLength, fixture.length())
            assertEquals(oldModified, fixture.lastModified())
            assertArrayEquals(originalDigest, java.security.MessageDigest.getInstance("SHA-256").digest(fixture.readBytes()))
        } catch (failure: Throwable) {
            runCatching { captureSyntheticScreenshot("e08-configured-seek-failed", settleMs = 0) }
            throw failure
        } finally {
            instrumentation.runOnMainSync { activity.finish() }
            SyntheticSafProvider.reset()
            fixture.delete()
        }
    }

    @Test(timeout = 45_000) fun playerOverlayFollowsTransportControllerVisibility() {
        val uiSettings = com.mangoloads.player.ui.glass.PlayerUiSettingsStore(context)
        val originalGlassEnabled = uiSettings.glassEnabled()
        val fixture = File(context.cacheDir, "synthetic-player-overlay.mp4")
        instrumentation.context.assets.open("synthetic-video.mp4").use { input -> fixture.outputStream().use { output -> input.copyTo(output) } }
        SyntheticSafProvider.reset()
        SyntheticSafProvider.playbackFile = fixture
        val fullScreen = mutableStateOf(false)
        val playbackStarted = CountDownLatch(1)
        val selectedAdjacentEpisode = AtomicReference<String?>()
        val controlsVisible = AtomicReference<Boolean?>(null)
        val activity = instrumentation.startActivitySync(Intent(context, PreviewTestActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)) as PreviewTestActivity
        try {
            uiSettings.commitPortableGeneral(com.mangoloads.player.data.backup.PortableGeneralSettings(true))
            runBlocking { com.mangoloads.player.data.backup.PortableBackupRuntime.refreshConfirmedGlass(context) }
            instrumentation.runOnMainSync {
                activity.setContent {
                    PlayerTheme {
                        LocalPlayerScreen(
                            LocalPlaybackTarget(
                                tree = "synthetic-tree", documentId = "synthetic-video",
                                uri = "content://com.mangoloads.player.synthetic/video", label = "Synthetic feature",
                                previousEpisodeDocumentId = "previous-episode",
                                nextEpisodeDocumentId = "next-episode",
                            ),
                            activity.lifecycle,
                            onCheckpoint = { _, _, _ -> },
                            onClose = {},
                            onPlayAdjacentEpisode = selectedAdjacentEpisode::set,
                            isFullScreen = fullScreen.value,
                            onToggleFullScreen = { fullScreen.value = !fullScreen.value },
                            onIsPlayingChanged = { if (it) playbackStarted.countDown() },
                            onControlsVisibilityChanged = controlsVisible::set,
                            scanDiagnostics = com.mangoloads.player.ui.privacy.ScanDiagnostics(),
                        )
                    }
                }
            }
            assertTrue("Player header should appear with transport controls", awaitText("Back to library", true))
            assertTrue("Compose transport should expose play/pause", awaitText("Pause", true))
            assertTrue("Compose transport should expose a seek slider", awaitText("Playback position", true))
            assertTrue("Compose transport exposes the lock", awaitText("Lock playback", true))
            fun awaitControlsState(expected: Boolean, timeoutMs: Long = 4_000): Boolean {
                val deadline = SystemClock.uptimeMillis() + timeoutMs
                while (SystemClock.uptimeMillis() < deadline) {
                    if (controlsVisible.get() == expected) return true
                    SystemClock.sleep(50)
                }
                return controlsVisible.get() == expected
            }
            fun clickPlayerOption(label: String, description: Boolean = false) {
                val deadline = SystemClock.uptimeMillis() + 4_000
                val actionId = AccessibilityNodeInfo.AccessibilityAction.ACTION_CLICK.id
                var evidence = "not present"
                while (SystemClock.uptimeMillis() < deadline) {
                    val root = automation.rootInActiveWindow
                    if (root == null || root.packageName?.toString() != context.packageName) {
                        evidence = "active package=${root?.packageName}"
                        SystemClock.sleep(50)
                        continue
                    }
                    val rootBounds = android.graphics.Rect().also(root::getBoundsInScreen)
                    val candidates = mutableListOf<AccessibilityNodeInfo>()
                    fun visit(node: AccessibilityNodeInfo) {
                        val matches = if (description) node.contentDescription?.toString() == label
                            else node.text?.toString() == label
                        if (matches) candidates += node
                        for (index in 0 until node.childCount) node.getChild(index)?.let(::visit)
                    }
                    visit(root)
                    for (candidate in candidates) {
                        if (!candidate.refresh() || !candidate.isVisibleToUser || !candidate.isEnabled) continue
                        val labelBounds = android.graphics.Rect().also(candidate::getBoundsInScreen)
                        var actionNode: AccessibilityNodeInfo? = candidate
                        // Inspect the real advertised action rather than a stale isClickable flag.
                        // A text/glyph child may belong to a larger row, but never click the
                        // fullscreen video surface just because it is a clickable ancestor.
                        while (actionNode != null) {
                            val node = actionNode
                            if (!node.refresh()) break
                            val bounds = android.graphics.Rect().also(node::getBoundsInScreen)
                            if (bounds == rootBounds || !bounds.contains(labelBounds)) break
                            val available = node.isVisibleToUser && node.isEnabled &&
                                node.actionList.any { it.id == actionId }
                            evidence = "label=$labelBounds node=${node.className} bounds=$bounds clickable=${node.isClickable} action=$available visible=${controlsVisible.get()}"
                            if (available) {
                                if (node.performAction(actionId)) return
                                // The node may be invalidated by a transition. Re-read the tree,
                                // do not fall through to unrelated ancestors.
                                break
                            }
                            actionNode = node.parent
                        }
                    }
                    PlayerTestMenuScroll.step()
                    SystemClock.sleep(50)
                }
                captureSyntheticScreenshot("player-option-${label.lowercase().replace(Regex("[^a-z0-9]+"), "-")}-failed")
                throw AssertionError("$label did not become actionable after the player transition; $evidence")
            }
            clickPlayerOption("Playback options", description = true)
            assertTrue("Recognized series playback exposes its previous episode", awaitText("Previous episode", true))
            assertTrue("Recognized series playback exposes its next episode", awaitText("Next episode", true))
            clickPlayerOption("Subtitles")
            assertTrue("Nested subtitle page exposes the off option", awaitText("Subtitles off", true))
            assertTrue("Subtitle appearance remains in the nested player menu", awaitText("Caption appearance", true))
            assertTrue("Subtitle import remains in the nested player menu", awaitText("Import subtitle", true))
            captureSyntheticScreenshot("player-subtitles-inline-live-glass")
            clickPlayerOption("Back to playback options", description = true)
            assertTrue("Back returns to the original More menu", awaitText("Next episode", true))
            clickPlayerOption(context.getString(com.mangoloads.player.R.string.diagnostics_copy_title))
            val clipboard = activity.getSystemService(android.content.ClipboardManager::class.java)
            val report = AtomicReference<String>()
            val copyDeadline = SystemClock.uptimeMillis() + 2_500
            while (SystemClock.uptimeMillis() < copyDeadline) {
                instrumentation.runOnMainSync {
                    report.set(clipboard?.primaryClip?.getItemAt(0)?.text?.toString())
                }
                if (report.get()?.contains("Recent render decisions") == true) break
                SystemClock.sleep(50)
            }
            val copied = checkNotNull(report.get())
            val selectedPath = Regex("Selected render path: ([A-Z_]+)").find(copied)?.groupValues?.get(1)
            val observedFormat = Regex("Observed format class: ([A-Z_]+)").find(copied)?.groupValues?.get(1)
            val transitions = copied.lineSequence().single { it.contains("Recent render decisions") }
            assertNotNull(selectedPath)
            assertEquals("SDR", observedFormat)
            assertTrue(transitions.endsWith("$selectedPath/$observedFormat"))
            assertFalse("No media label, filename, tree or URI in copied report",
                listOf("Synthetic feature", "synthetic-video", "synthetic-tree", "content://").any { it in copied })
            instrumentation.runOnMainSync {
                assertTrue(clipboard?.primaryClipDescription?.extras
                    ?.getBoolean(android.content.ClipDescription.EXTRA_IS_SENSITIVE) == true)
                clipboard?.clearPrimaryClip()
            }
            assertTrue("Copy keeps playback options open", awaitText("Next episode", true))
            assertTrue("Back dismisses the root playback menu", automation.performGlobalAction(
                android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_BACK))
            assertTrue("The menu must close before testing its idle timer", awaitText("Next episode", false))
            assertTrue("Playback must remain active before its idle timer starts", awaitText("Pause", true))
            assertTrue("Synthetic video should begin before the auto-hide check", playbackStarted.await(15, TimeUnit.SECONDS))
            captureSyntheticScreenshot("player-controls")
            assertTrue("Header should auto-hide during active playback", awaitText("Back to library", false, 8_000))
            assertTrue("The live controller reports its hidden state", awaitControlsState(false))
            val videoSurface = awaitNode {
                it.contentDescription?.toString() == context.getString(com.mangoloads.player.R.string.player_video_surface)
            }
            assertTrue("Video surface exposes an accessible tap action", videoSurface.isClickable)
            assertTrue("Activating the video surface restores player controls", videoSurface.performAction(AccessibilityNodeInfo.ACTION_CLICK))
            assertTrue("Touching the video restores the header", awaitText("Back to library", true, 4_000))
            assertTrue("The live controller reports its restored state", awaitControlsState(true))
            clickPlayerOption("Playback speed", description = true)
            assertTrue("Speed options are visible", awaitText("1.25×", true, 2_000))
            captureSyntheticScreenshot("player-speed-menu-glass")
            SystemClock.sleep(3_000)
            assertTrue("Open speed menu remains visible while being used", awaitText("1.25×", true, 1_000))
            assertTrue("Background transport is inaccessible while the menu is open", awaitText("Playback position", false, 2_000))
            captureSyntheticScreenshot("player-speed-menu-after-idle-glass")
            assertEquals("Open speed menu suspends the transport auto-hide timer", true, controlsVisible.get())
            clickPlayerOption("1.25×")
            clickPlayerOption("Playback options", description = true)
            clickPlayerOption("Video")
            assertTrue("Full-screen action is reachable", awaitText("Full screen", true, 2_000))
            SystemClock.sleep(3_400)
            assertTrue("An open nested player menu remains available after the idle timeout", awaitText("Full screen", true, 2_000))
            clickPlayerOption("Full screen")
            assertTrue("Toggle enters full-screen state", fullScreen.value)
            clickPlayerOption("Lock playback", description = true)
            assertTrue("Unlock remains reachable", awaitText("Unlock playback", true))
            assertTrue("Lock removes the seek control", awaitText("Playback position", false))
            clickPlayerOption("Unlock playback", description = true)
            clickPlayerOption("Pause", description = true)
            SystemClock.sleep(3_400)
            assertTrue("Paused transport stays visible after three seconds", awaitText("Playback position", true))
            clickPlayerOption("Playback options", description = true)
            // Selecting another episode correctly pauses this player and starts leaving.
            // The fixture does not navigate to a second player, so exercise it last.
            clickPlayerOption("Next episode")
            assertEquals("next-episode", selectedAdjacentEpisode.get())
        } finally {
            instrumentation.runOnMainSync { activity.finish() }
            uiSettings.commitPortableGeneral(com.mangoloads.player.data.backup.PortableGeneralSettings(originalGlassEnabled))
            runBlocking { com.mangoloads.player.data.backup.PortableBackupRuntime.refreshConfirmedGlass(context) }
            SyntheticSafProvider.playbackFile = null
            fixture.delete()
        }
    }

    @Test(timeout = 75_000)
    fun leftSwipeChangesAndroidMediaStreamAndVolumeKeyUsesTheSameStream() {
        val audio = checkNotNull(context.getSystemService(android.media.AudioManager::class.java))
        val stream = android.media.AudioManager.STREAM_MUSIC
        val original = audio.getStreamVolume(stream)
        val min = audio.getStreamMinVolume(stream)
        val max = audio.getStreamMaxVolume(stream)
        assertTrue("The hosted Android test route must have adjustable media volume", !audio.isVolumeFixed && max - min >= 5)
        val initial = min + ((max - min + 5) / 10).coerceAtLeast(1)
        val fixture = File(context.cacheDir, "synthetic-volume-test.mp4")
        instrumentation.context.assets.open("synthetic-video.mp4").use { input -> fixture.outputStream().use(input::copyTo) }
        SyntheticSafProvider.reset()
        SyntheticSafProvider.playbackFile = fixture
        var testActivity: PreviewTestActivity? = null
        val checkpoint = "Volume transport fixture"
        val automationFlags = automation.serviceInfo.flags
        try {
            automation.serviceInfo = automation.serviceInfo.apply {
                flags = automationFlags or android.accessibilityservice.AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS
            }
            audio.setStreamVolume(stream, initial, 0)
            assertEquals("Synthetic emulator begins near 10% volume", initial, audio.getStreamVolume(stream))
            val activity = instrumentation.startActivitySync(Intent(context, PreviewTestActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)) as PreviewTestActivity
            testActivity = activity
            instrumentation.runOnMainSync {
                activity.setContent {
                    PlayerTheme {
                        LocalPlayerScreen(
                            LocalPlaybackTarget(
                                tree = "synthetic-volume-tree",
                                documentId = "synthetic-volume-doc",
                                uri = "content://com.mangoloads.player.synthetic/video",
                                label = checkpoint,
                                playWhenReady = false,
                            ),
                            activity.lifecycle,
                            onCheckpoint = { _, _, _ -> },
                            onClose = {},
                            isFullScreen = false,
                            onToggleFullScreen = {},
                        )
                    }
                }
            }
            assertTrue(awaitText("Back to library", true))
            val surface = awaitNode {
                it.contentDescription?.toString() == context.getString(com.mangoloads.player.R.string.player_video_surface)
            }
            val bounds = android.graphics.Rect().also(surface::getBoundsInScreen)
            assertTrue(bounds.width() > 0 && bounds.height() > 0)
            instrumentation.runOnMainSync { assertEquals(stream, activity.volumeControlStream) }
            val x = bounds.left + bounds.width() / 8
            val from = bounds.top + bounds.height() * 13 / 20
            val to = bounds.top + bounds.height() * 7 / 25
            fun input(command: String) {
                ParcelFileDescriptor.AutoCloseInputStream(automation.executeShellCommand(command)).use { it.readBytes() }
            }
            input("input swipe $x $from $x $to 380")
            val afterSwipe = audio.getStreamVolume(stream)
            assertTrue("Left swipe must change actual Android STREAM_MUSIC, not just player gain", afterSwipe > initial)
            val level = MediaVolumeLevel(min, max, afterSwipe, false)
            val expectedReading = context.getString(com.mangoloads.player.R.string.player_media_volume_percent, level.percent)
            captureSyntheticScreenshot("side-slider-volume-raw", settleMs = 0)
            val volumeReading = awaitNode { it.viewIdResourceName == "player-side-slider-volume" && it.isVisibleToUser }
            android.util.Log.i("CinemaUiTest", "Volume swipe Android=$afterSwipe expected=$expectedReading " +
                "slider label=${volumeReading.contentDescription} reading=${volumeReading.stateDescription} " +
                "range=${volumeReading.rangeInfo?.current}")
            assertEquals("The range control also exposes its accessible name",
                context.getString(com.mangoloads.player.R.string.player_media_slider),
                volumeReading.contentDescription?.toString())
            assertEquals("Swipe label must match actual Android stream readback", expectedReading,
                volumeReading.stateDescription?.toString())
            assertEquals("Swipe range also matches the Android operating range",
                (afterSwipe - min).toFloat() / (max - min), checkNotNull(volumeReading.rangeInfo).current, .001f)
            val priorBrightness = AtomicReference<Float>()
            instrumentation.runOnMainSync { priorBrightness.set(activity.window.attributes.screenBrightness) }
            val right = bounds.left + bounds.width() * 7 / 8
            input("input swipe $right $from $right $to 380")
            instrumentation.runOnMainSync {
                val changed = activity.window.attributes.screenBrightness
                assertTrue("Right swipe adjusts the player's window brightness",
                    changed in 0.02f..1f && changed > priorBrightness.get())
            }
            assertEquals("Right swipe must not change Android media volume", afterSwipe, audio.getStreamVolume(stream))
            // Exercise direct touch left for volume, right for brightness after the raw gestures.
            // A prior side control can overlap the next video gesture. Wait for
            // its exit so each raw gesture begins on the video surface.
            fun awaitSideControlsHidden() {
                val deadline = SystemClock.uptimeMillis() + 7_000L
                fun hasSlider(node: AccessibilityNodeInfo): Boolean {
                    if (node.isVisibleToUser && node.viewIdResourceName in
                        setOf("player-side-slider-volume", "player-side-slider-brightness")) return true
                    for (i in 0 until node.childCount) if (node.getChild(i)?.let(::hasSlider) == true) return true
                    return false
                }
                while (SystemClock.uptimeMillis() < deadline) {
                    val root = automation.rootInActiveWindow
                    if (root != null && !hasSlider(root)) return
                    SystemClock.sleep(120L)
                }
                error("Side controls did not finish hiding")
            }
            awaitSideControlsHidden()
            input("input swipe $x $from $x $to 380")
            val beforeDirectVolume = audio.getStreamVolume(stream)
            val leftSlider = awaitNode { it.viewIdResourceName == "player-side-slider-volume" && it.isVisibleToUser }
            val volumeBounds = android.graphics.Rect().also(leftSlider::getBoundsInScreen)
            assertTrue("Volume is shown at the physical left", volumeBounds.centerX() < bounds.centerX())
            val brightnessBeforeVolume = AtomicReference<Float>()
            val playerActivity = checkNotNull(testActivity)
            instrumentation.runOnMainSync { brightnessBeforeVolume.set(playerActivity.window.attributes.screenBrightness) }
            input("input swipe ${volumeBounds.centerX()} ${volumeBounds.top + 16} ${volumeBounds.centerX()} ${volumeBounds.bottom - 18} 280")
            val volumeDeadline = SystemClock.uptimeMillis() + 3_000L
            while (audio.getStreamVolume(stream) >= beforeDirectVolume &&
                SystemClock.uptimeMillis() < volumeDeadline) SystemClock.sleep(80L)
            assertTrue("The visible left volume slider changes the Android stream (before=$beforeDirectVolume, after=${audio.getStreamVolume(stream)})",
                audio.getStreamVolume(stream) < beforeDirectVolume)
            instrumentation.runOnMainSync {
                assertEquals("Direct left volume must not leak into brightness", brightnessBeforeVolume.get(),
                    playerActivity.window.attributes.screenBrightness)
            }
            captureSyntheticScreenshot("side-slider-volume-left")

            awaitSideControlsHidden()
            input("input swipe $right $from $right $to 380")
            val rightSlider = awaitNode { it.viewIdResourceName == "player-side-slider-brightness" && it.isVisibleToUser }
            val brightnessBounds = android.graphics.Rect().also(rightSlider::getBoundsInScreen)
            assertTrue("Brightness is shown at the physical right", brightnessBounds.centerX() > bounds.centerX())
            val beforeDirectBrightness = AtomicReference<Float>()
            instrumentation.runOnMainSync { beforeDirectBrightness.set(playerActivity.window.attributes.screenBrightness) }
            val mediaBeforeBrightness = audio.getStreamVolume(stream)
            input("input swipe ${brightnessBounds.centerX()} ${brightnessBounds.top + 16} ${brightnessBounds.centerX()} ${brightnessBounds.bottom - 18} 280")
            instrumentation.runOnMainSync {
                assertTrue("The visible right brightness slider changes the real playback window",
                    playerActivity.window.attributes.screenBrightness < beforeDirectBrightness.get())
            }
            assertEquals("Direct right brightness must not leak into Android volume", mediaBeforeBrightness, audio.getStreamVolume(stream))
            captureSyntheticScreenshot("side-slider-brightness-right")
            val accessibleBrightness = awaitNode {
                it.viewIdResourceName == "player-side-slider-brightness" && it.isVisibleToUser
            }
            val requestedBrightness = android.os.Bundle().apply {
                putFloat(AccessibilityNodeInfo.ACTION_ARGUMENT_PROGRESS_VALUE, .45f)
            }
            assertTrue("Android accessibility can adjust the same visible brightness slider",
                accessibleBrightness.performAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SET_PROGRESS.id,
                    requestedBrightness))
            instrumentation.runOnMainSync {
                assertEquals("Accessibility adjusts the real window, not an independent value", .45f,
                    playerActivity.window.attributes.screenBrightness, .015f)
            }
            assertEquals(mediaBeforeBrightness, audio.getStreamVolume(stream))
            audio.setStreamVolume(stream, afterSwipe, 0)
            assertEquals("Restore the earlier index before testing hardware-key readback", afterSwipe, audio.getStreamVolume(stream))
            fun awaitMediaKeyReadback(timeoutMs: Long): Int {
                val deadline = SystemClock.uptimeMillis() + timeoutMs
                var observed = audio.getStreamVolume(stream)
                while (observed == afterSwipe && SystemClock.uptimeMillis() < deadline) {
                    SystemClock.sleep(50)
                    observed = audio.getStreamVolume(stream)
                }
                return observed
            }
            input("input keyevent 25")
            // With playback paused, Android may use the first key to open its
            // volume panel without adjusting. The next key after the long-press
            // threshold must perform the actual adjustment on the same stream.
            var afterKey = awaitMediaKeyReadback(android.view.ViewConfiguration.getLongPressTimeout() + 200L)
            if (afterKey == afterSwipe) {
                input("input keyevent 25")
                afterKey = awaitMediaKeyReadback(2_000)
            }
            if (afterKey >= afterSwipe) captureSyntheticScreenshot("system-volume-key-readback-failed")
            assertTrue("The Android volume-key must decrease STREAM_MUSIC ($afterSwipe -> $afterKey)",
                afterKey < afterSwipe)

        } finally {
            automation.serviceInfo = automation.serviceInfo.apply { flags = automationFlags }
            testActivity?.let { activity -> instrumentation.runOnMainSync { activity.finish() } }
            audio.setStreamVolume(stream, original, 0)
            SyntheticSafProvider.playbackFile = null
            fixture.delete()
        }
    }

    @Test(timeout = 65_000)
    fun oppositeSideSlidersSurviveLandscapeReversalAndCancellation() {
        val audio = checkNotNull(context.getSystemService(android.media.AudioManager::class.java))
        val stream = android.media.AudioManager.STREAM_MUSIC
        val previous = audio.getStreamVolume(stream)
        val min = audio.getStreamMinVolume(stream)
        val max = audio.getStreamMaxVolume(stream)
        assertTrue("The landscape fixture needs an adjustable emulator stream", !audio.isVolumeFixed && max - min >= 5)
        val fixture = File(context.cacheDir, "synthetic-side-slider-landscape.mp4")
        instrumentation.context.assets.open("synthetic-video.mp4").use { input -> fixture.outputStream().use(input::copyTo) }
        SyntheticSafProvider.reset()
        SyntheticSafProvider.playbackFile = fixture
        val activity = instrumentation.startActivitySync(Intent(context, PreviewTestActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)) as PreviewTestActivity
        val previousOrientation = activity.requestedOrientation
        val originalFlags = automation.serviceInfo.flags
        val checkpoint = "Landscape side sliders"
        val volumeLabel = context.getString(com.mangoloads.player.R.string.player_media_slider)
        val brightnessLabel = context.getString(com.mangoloads.player.R.string.player_brightness_slider)
        val surfaceLabel = context.getString(com.mangoloads.player.R.string.player_video_surface)
        fun awaitChange(label: String, condition: () -> Boolean) {
            val end = SystemClock.uptimeMillis() + 3_000
            while (!condition() && SystemClock.uptimeMillis() < end) SystemClock.sleep(40)
            assertTrue(label, condition())
        }
        fun inject(action: Int, down: Long, x: Float, y: Float) {
            // Bounds from accessibility are screen coordinates. Dispatch to the real
            // Activity view tree in window coordinates, including after rotation.
            instrumentation.runOnMainSync {
                val location = IntArray(2)
                activity.window.decorView.getLocationOnScreen(location)
                val event = android.view.MotionEvent.obtain(down, SystemClock.uptimeMillis(), action,
                    x - location[0], y - location[1], 0)
                event.source = android.view.InputDevice.SOURCE_TOUCHSCREEN
                try {
                    val delivered = activity.dispatchTouchEvent(event)
                    android.util.Log.i("PlaybackSideProbe", "test action=$action x=$x y=$y delivered=$delivered location=${location.toList()}")
                    if (action == android.view.MotionEvent.ACTION_DOWN) assertTrue("Activity accepts the slider down", delivered)
                } finally {
                    event.recycle()
                }
            }
        }

        try {
            automation.serviceInfo = automation.serviceInfo.apply {
                flags = originalFlags or android.accessibilityservice.AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS
            }
            audio.setStreamVolume(stream, min + 2, 0)
            instrumentation.runOnMainSync {
                activity.requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                activity.setContent {
                    PlayerTheme {
                        LocalPlayerScreen(
                            LocalPlaybackTarget(
                                tree = "synthetic-slider-tree",
                                documentId = "slider-landscape",
                                uri = "content://com.mangoloads.player.synthetic/video",
                                label = checkpoint,
                                playWhenReady = false,
                            ),
                            activity.lifecycle,
                            onCheckpoint = { _, _, _ -> },
                            onClose = {},
                            isFullScreen = false,
                            onToggleFullScreen = {},
                        )
                    }
                }
            }
            assertTrue(awaitText("Back to library", true))
            assertFalse("Rotation keeps the owning playback Activity", activity.isDestroyed)
            awaitChange("Artwork and controls are laid out in actual landscape") {
                val root = automation.rootInActiveWindow ?: return@awaitChange false
                val bounds = android.graphics.Rect().also(root::getBoundsInScreen)
                bounds.width() > bounds.height()
            }
            val seek = awaitNode {
                it.isVisibleToUser && it.contentDescription?.toString() ==
                    context.getString(com.mangoloads.player.R.string.player_position)
            }
            val timeline = android.graphics.Rect().also(seek::getBoundsInScreen)
            assertFalse("Landscape timeline has a visible target", timeline.isEmpty)
            val surface = awaitNode { it.contentDescription?.toString() == surfaceLabel }
            val viewport = android.graphics.Rect().also(surface::getBoundsInScreen)
            val volumeAction = surface.actionList.single { it.label?.toString() == volumeLabel }
            assertTrue(surface.performAction(volumeAction.id))
            val volume = awaitNode { it.viewIdResourceName == "player-side-slider-volume" && it.isVisibleToUser }
            assertEquals(volumeLabel, volume.contentDescription?.toString())
            val left = android.graphics.Rect().also(volume::getBoundsInScreen)
            assertTrue("Left slider fits within the landscape viewport", viewport.contains(left))
            assertTrue(left.centerX() < viewport.centerX())
            assertFalse("Volume does not cover the timeline", android.graphics.Rect.intersects(timeline, left))
            assertNotNull("Volume exposes a real accessibility range", volume.rangeInfo)
            val originalBrightness = AtomicReference<Float>()
            instrumentation.runOnMainSync { originalBrightness.set(activity.window.attributes.screenBrightness) }
            captureSyntheticScreenshot("side-slider-landscape-volume")

            // Reopen after the screenshot, which may outlast the readout timeout.
            audio.setStreamVolume(stream, min, 0)
            awaitChange("Volume returns to the lower bound before the direct drag") { audio.getStreamVolume(stream) == min }
            val reopenedSurface = awaitNode { it.contentDescription?.toString() == surfaceLabel }
            assertTrue(reopenedSurface.performAction(reopenedSurface.actionList.single { it.label?.toString() == volumeLabel }.id))
            val freshVolume = awaitNode { it.viewIdResourceName == "player-side-slider-volume" && it.isVisibleToUser }
            SystemClock.sleep(250)
            val settledVolume = awaitNode { it.viewIdResourceName == "player-side-slider-volume" && it.isVisibleToUser }
            val freshLeft = android.graphics.Rect().also(settledVolume::getBoundsInScreen)
            val x = freshLeft.exactCenterX()
            val middle = freshLeft.exactCenterY()
            val beyondBottom = (left.bottom + 25).coerceAtMost(viewport.bottom - 10).toFloat()
            assertTrue("Room remains for bounded overdrag", beyondBottom > left.bottom.toFloat())
            // Accessibility tree traversal may take longer than the readout timeout on
            // a loaded emulator. Renew it immediately before sending the real touch.
            val touchSurface = awaitNode { it.contentDescription?.toString() == surfaceLabel }
            assertTrue(touchSurface.performAction(touchSurface.actionList.single { it.label?.toString() == volumeLabel }.id))
            val drawn = java.util.concurrent.CountDownLatch(1)
            instrumentation.runOnMainSync {
                val decor = activity.window.decorView
                decor.viewTreeObserver.addOnPreDrawListener(object : android.view.ViewTreeObserver.OnPreDrawListener {
                    var frames = 0
                    override fun onPreDraw(): Boolean {
                        if (++frames >= 3) {
                            if (decor.viewTreeObserver.isAlive) decor.viewTreeObserver.removeOnPreDrawListener(this)
                            drawn.countDown()
                        } else decor.postInvalidateOnAnimation()
                        return true
                    }
                })
                decor.postInvalidateOnAnimation()
            }
            assertTrue("The reopened slider has been drawn", drawn.await(3, java.util.concurrent.TimeUnit.SECONDS))
            val beforeTouch = audio.getStreamVolume(stream)
            val started = SystemClock.uptimeMillis()
            inject(android.view.MotionEvent.ACTION_DOWN, started, x, middle)
            awaitChange("The direct slider owns the initial down; bounds=$freshLeft viewport=$viewport x=$x y=$middle before=$beforeTouch") {
                audio.getStreamVolume(stream) != beforeTouch
            }
            inject(android.view.MotionEvent.ACTION_MOVE, started, x, beyondBottom)
            awaitChange("A bottom overdrag clamps the OS media index at its actual minimum") {
                audio.getStreamVolume(stream) == min
            }
            inject(android.view.MotionEvent.ACTION_MOVE, started, x, middle)
            awaitChange("Reversing the direct drag brings the OS media value back above minimum") {
                audio.getStreamVolume(stream) > min
            }
            val adjustedVolume = audio.getStreamVolume(stream)
            inject(android.view.MotionEvent.ACTION_CANCEL, started, x, middle)
            instrumentation.runOnMainSync {
                assertEquals("Landscape volume gesture never writes the window brightness",
                    originalBrightness.get(), activity.window.attributes.screenBrightness)
            }

            val freshSurface = awaitNode { it.contentDescription?.toString() == surfaceLabel }
            val brightnessAction = freshSurface.actionList.single { it.label?.toString() == brightnessLabel }
            assertTrue("After ACTION_CANCEL a different control can claim the input",
                freshSurface.performAction(brightnessAction.id))
            val brightness = awaitNode { it.viewIdResourceName == "player-side-slider-brightness" && it.isVisibleToUser }
            assertEquals(brightnessLabel, brightness.contentDescription?.toString())
            val right = android.graphics.Rect().also(brightness::getBoundsInScreen)
            assertTrue("Right slider fits within the landscape viewport", viewport.contains(right))
            assertTrue(right.centerX() > viewport.centerX())
            assertFalse("Brightness does not cover the timeline", android.graphics.Rect.intersects(timeline, right))
            assertNotNull("Brightness exposes a real accessibility range", brightness.rangeInfo)
            assertFalse("The opposite-side controls have separate tap bounds", android.graphics.Rect.intersects(left, right))
            val second = SystemClock.uptimeMillis()
            inject(android.view.MotionEvent.ACTION_DOWN, second, right.exactCenterX(), right.exactCenterY())
            inject(android.view.MotionEvent.ACTION_UP, second, right.exactCenterX(), right.exactCenterY())
            instrumentation.runOnMainSync {
                assertTrue("Direct right slider still applies real brightness after cancellation",
                    activity.window.attributes.screenBrightness in .02f..1f)
            }
            assertEquals("Landscape brightness leaves the adjusted volume untouched", adjustedVolume, audio.getStreamVolume(stream))
            captureSyntheticScreenshot("side-slider-landscape-brightness")
        } catch (failure: AssertionError) {
            captureSyntheticScreenshot("side-slider-landscape-failed")
            throw failure
        } finally {
            automation.serviceInfo = automation.serviceInfo.apply { flags = originalFlags }
            instrumentation.runOnMainSync {
                activity.requestedOrientation = previousOrientation
                activity.finish()
            }
            audio.setStreamVolume(stream, previous, 0)
            SyntheticSafProvider.playbackFile = null
            fixture.delete()
        }
    }

    @Test(timeout = 85_000)
    fun actualBatterySaverUsesDirectVideoAndRestoresGlassWithoutSavingAnOverride() = verifySystemMaterialFallback(thermal = false)

    @Test(timeout = 85_000)
    fun actualThermalSeverityKeepsTheSameVideoSurfaceAndRestoresSavedGlass() = verifySystemMaterialFallback(thermal = true)

    private fun verifySystemMaterialFallback(thermal: Boolean) {
        val power = checkNotNull(context.getSystemService(android.os.PowerManager::class.java))
        val savedMode = power.isPowerSaveMode
        val modeName = if (thermal) "Thermal protection" else "Battery Saver"
        val evidenceName = if (thermal) "player-thermal" else "player-saver"
        val fixture = File(context.cacheDir, "synthetic-material-budget.mp4")
        instrumentation.context.assets.open("synthetic-video.mp4").use { input -> fixture.outputStream().use(input::copyTo) }
        SyntheticSafProvider.reset()
        SyntheticSafProvider.playbackFile = fixture
        val preferences = context.getSharedPreferences(
            com.mangoloads.player.ui.glass.PlayerUiSettingsStore.PREFERENCES_NAME,
            android.content.Context.MODE_PRIVATE,
        )
        uiPreferencesSnapshot = SharedPreferencesSnapshot(preferences).also { it.clearForTest() }
        val store = com.mangoloads.player.ui.glass.PlayerUiSettingsStore(context)
        val savedAppearance = store.appearance().copy(amoledBackgrounds = true, reduceBlur = false)
        store.setAppearance(savedAppearance)
        val expectedSettings = preferences.all.toMap()
        val position = AtomicReference(0L)
        val playing = AtomicReference(false)
        var host: PreviewTestActivity? = null
        var batteryWasSimulated = false

        fun shell(command: String): String =
            ParcelFileDescriptor.AutoCloseInputStream(automation.executeShellCommand(command))
                .bufferedReader().use { it.readText() }

        fun waitFor(label: String, consecutive: Int = 1, condition: () -> Boolean) {
            val end = SystemClock.uptimeMillis() + 9_000L
            var observed = 0
            do {
                observed = if (condition()) observed + 1 else 0
                if (observed == consecutive) return
                SystemClock.sleep(85)
            } while (SystemClock.uptimeMillis() < end)
            throw AssertionError("$label (playing=${playing.get()}, checkpoint=${position.get()})")
        }

        fun setBatterySaver(on: Boolean) {
            val response = shell("cmd power set-mode " + (if (on) "1" else "0"))
            waitFor("Android Battery Saver state must be $on (shell response=$response)") {
                power.isPowerSaveMode == on
            }
        }

        fun setSystemMode(on: Boolean) {
            if (!thermal) {
                setBatterySaver(on)
                return
            }
            val status = if (on) android.os.PowerManager.THERMAL_STATUS_SEVERE
                else android.os.PowerManager.THERMAL_STATUS_NONE
            val response = shell("cmd thermalservice override-status $status")
            waitFor("The owned emulator must report thermal status $status ($response)") {
                power.currentThermalStatus == status
            }
        }

        fun livePicture(view: android.view.View): LiveVideoGlassView? {
            if (view is LiveVideoGlassView) return view
            if (view is android.view.ViewGroup) for (i in 0 until view.childCount) {
                livePicture(view.getChildAt(i))?.let { return it }
            }
            return null
        }

        try {
            // This instrumentation runs on the hosted, isolated Android test device.
            // Battery Saver cannot be held while charging, so remove only that simulated source.
            shell("dumpsys battery unplug")
            batteryWasSimulated = true
            setBatterySaver(false)
            if (thermal) setSystemMode(false)
            val activity = instrumentation.startActivitySync(
                Intent(context, PreviewTestActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK),
            ) as PreviewTestActivity
            host = activity
            instrumentation.runOnMainSync {
                activity.setContent {
                    PlayerTheme {
                        LocalPlayerScreen(
                            LocalPlaybackTarget(
                                tree = "synthetic-saver-tree",
                                documentId = "saver-fixture",
                                uri = "content://com.mangoloads.player.synthetic/video",
                                label = "$modeName transport fixture",
                                positionMs = 2_000L,
                            ),
                            activity.lifecycle,
                            onCheckpoint = { current, _, _ -> position.set(current) },
                            onClose = {},
                            isFullScreen = false,
                            onToggleFullScreen = {},
                            onIsPlayingChanged = { playing.set(it) },
                        )
                    }
                }
            }

            fun directSurface(view: android.view.View): android.view.SurfaceView? {
                if (view is androidx.media3.ui.PlayerView) {
                    return (view.videoSurfaceView as? android.view.SurfaceView)
                        ?.takeIf { it.holder.surface.isValid }
                }
                if (view is android.view.ViewGroup) for (i in 0 until view.childCount) {
                    directSurface(view.getChildAt(i))?.let { return it }
                }
                return null
            }

            fun routeReady(liveExpected: Boolean): Boolean {
                val result = AtomicReference(false)
                instrumentation.runOnMainSync {
                    val decor = activity.window.decorView
                    val live = livePicture(decor)
                    result.set(!activity.isDestroyed && activity.lifecycle.currentState.isAtLeast(
                        androidx.lifecycle.Lifecycle.State.RESUMED,
                    ) && if (liveExpected) live?.videoFrameAvailable == true else live == null && directSurface(decor) != null)
                }
                return result.get()
            }

            fun isSlate(color: Int): Boolean {
                val red = android.graphics.Color.red(color)
                val green = android.graphics.Color.green(color)
                val blue = android.graphics.Color.blue(color)
                return red in 32..68 && green in 48..84 && blue in 70..110
            }

            fun pictureColor(frame: Bitmap): Int {
                // Chrome can cover the quarter-width point. Sample the center band.
                val samples = (1..19).map { frame.getPixel(frame.width * it / 20, frame.height / 2) }
                return samples.firstOrNull(::isSlate) ?: samples.first()
            }

            fun decodedSurfaceFrame(liveExpected: Boolean): Bitmap? {
                val bitmap = Bitmap.createBitmap(80, 80, Bitmap.Config.ARGB_8888)
                val done = CountDownLatch(1)
                val result = AtomicReference<Int?>()
                var handedOff = false
                try {
                    instrumentation.runOnMainSync {
                        val decor = activity.window.decorView
                        val view = if (liveExpected) livePicture(decor) else directSurface(decor)
                        val surface = view?.holder?.surface
                        if (surface == null || !surface.isValid) {
                            done.countDown()
                        } else {
                            try {
                                PixelCopy.request(surface, bitmap, { status ->
                                    result.set(status)
                                    done.countDown()
                                }, Handler(Looper.getMainLooper()))
                            } catch (_: IllegalArgumentException) {
                                done.countDown()
                            }
                        }
                    }
                    if (!done.await(2, TimeUnit.SECONDS) || result.get() != PixelCopy.SUCCESS) return null
                    handedOff = true
                    return bitmap
                } finally {
                    // Only recycle after the native request has finished or never started.
                    if (!handedOff && done.count == 0L) bitmap.recycle()
                }
            }

            fun decodedSurfaceColor(liveExpected: Boolean): Int? {
                val frame = decodedSurfaceFrame(liveExpected) ?: return null
                return try { pictureColor(frame) } finally { frame.recycle() }
            }

            fun visibleFixturePicture(liveExpected: Boolean = true): Boolean {
                if (thermal) return decodedSurfaceColor(liveExpected)?.let(::isSlate) == true
                val frame = automation.takeScreenshot() ?: return false
                return try { isSlate(pictureColor(frame)) } finally { frame.recycle() }
            }

            fun writeFixturePng(bitmap: Bitmap, file: String) {
                // UiAutomation executes argv directly, so there is no shell redirection.
                val encoded = java.io.ByteArrayOutputStream().apply {
                    check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, this)) { "PNG encoding failed" }
                }.toByteArray()
                val pipes = automation.executeShellCommandRw("dd of=$file")
                ParcelFileDescriptor.AutoCloseInputStream(pipes[0]).use { stdout ->
                    ParcelFileDescriptor.AutoCloseOutputStream(pipes[1]).use { it.write(encoded) }
                    stdout.readBytes()
                }
                assertEquals("Exact PNG reached the synthetic artifact path", encoded.size,
                    shell("wc -c $file").trim().substringBefore(' ').toIntOrNull())
            }

            fun recordDirectSurfaceOnFailure(file: String) {
                // This bitmap is only for the owned flat SDR fixture in this test.
                val result = AtomicReference<Int?>()
                val ready = CountDownLatch(1)
                val bitmap = Bitmap.createBitmap(64, 36, Bitmap.Config.ARGB_8888)
                try {
                    instrumentation.runOnMainSync {
                        val surface = directSurface(activity.window.decorView)?.holder?.surface
                        if (surface == null) {
                            ready.countDown()
                        } else {
                            try {
                                PixelCopy.request(surface, bitmap, { status ->
                                    result.set(status)
                                    ready.countDown()
                                }, Handler(Looper.getMainLooper()))
                            } catch (_: IllegalArgumentException) {
                                ready.countDown()
                            }
                        }
                    }
                    if (ready.await(2, TimeUnit.SECONDS) && result.get() == PixelCopy.SUCCESS) {
                        android.util.Log.i("SaverFixture", "directSurfaceColor=${pictureColor(bitmap).toUInt().toString(16)}")
                        writeFixturePng(bitmap, file)
                    } else {
                        android.util.Log.i("SaverFixture", "directSurfaceCopy=${result.get()}")
                    }
                } finally {
                    if (ready.count == 0L) bitmap.recycle()
                }
            }

            fun recordOwnedPairedFrame(phase: String, liveExpected: Boolean, window: Bitmap? = null): Int? {
                val output = androidx.test.platform.io.PlatformTestStorageRegistry.getInstance()
                fun save(bitmap: Bitmap, role: String) {
                    output.openOutputFile("$evidenceName-$phase-$role.png").use { stream ->
                        check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream))
                    }
                }
                val screen = window ?: automation.takeScreenshot()
                if (screen != null) {
                    try { save(screen, "window") } finally { if (window == null) screen.recycle() }
                }
                val raw = decodedSurfaceFrame(liveExpected) ?: return null
                return try {
                    save(raw, "surface")
                    pictureColor(raw)
                } finally { raw.recycle() }
            }

            fun captureSteadyPicture(phase: String, liveExpected: Boolean) {
                val folder = "/sdcard/Download/player-preview-screens"
                shell("mkdir -p $folder")
                repeat(3) { sample ->
                    SystemClock.sleep(300)
                    val frame = checkNotNull(automation.takeScreenshot()) { "Cannot sample $phase fixture picture" }
                    try {
                        val color = if (thermal) checkNotNull(decodedSurfaceColor(liveExpected)) {
                            "The $phase decoded surface was not readable"
                        } else pictureColor(frame)
                        val stillCorrectRoute = routeReady(liveExpected)
                        if (!thermal && (sample == 0 || !isSlate(color))) {
                            runCatching { recordOwnedPairedFrame("$phase-$sample", liveExpected, frame) }
                                .onSuccess { raw -> android.util.Log.i("SaverFixture",
                                    "paired=$phase/$sample directColor=${raw?.toUInt()?.toString(16)} windowColor=${color.toUInt().toString(16)}") }
                                .onFailure { problem -> android.util.Log.i("SaverFixture", "Paired frame unavailable: ${problem.javaClass.simpleName}") }
                        }
                        android.util.Log.i("SaverFixture", "phase=$phase sample=$sample color=${color.toUInt().toString(16)} route=$stillCorrectRoute playing=${playing.get()} checkpoint=${position.get()}")
                        // Save the very sample we assert; a later shell capture can show another frame.
                        writeFixturePng(frame, "$folder/$evidenceName-$phase-$sample.png")
                        if (!liveExpected && !isSlate(color)) {
                            runCatching { recordDirectSurfaceOnFailure("$folder/$evidenceName-direct-buffer.png") }
                                .onFailure { android.util.Log.i("SaverFixture", "directSurfaceCapture=${it.javaClass.simpleName}") }
                        }
                        assertTrue("The $phase fixture keeps showing its slate picture (sample $sample, color=${color.toUInt().toString(16)}, route=$stillCorrectRoute)", isSlate(color))
                        assertTrue("The same route is ready and playing at $phase sample $sample", stillCorrectRoute && playing.get())
                    } finally {
                        frame.recycle()
                    }
                }
            }

            try {
                waitFor("The same normal SDR fixture uses the live path and draws a decoded frame") {
                    playing.get() && routeReady(liveExpected = true) && visibleFixturePicture()
                }
            } catch (failure: AssertionError) {
                val route = AtomicReference("host state unavailable")
                instrumentation.runOnMainSync {
                    val decor = activity.window.decorView
                    val live = livePicture(decor)
                    route.set("resumed=${activity.lifecycle.currentState}, focus=${decor.hasWindowFocus()}, " +
                        "livePresent=${live != null}, liveFrame=${live?.videoFrameAvailable}, " +
                        "directValid=${directSurface(decor) != null}, saver=${power.isPowerSaveMode}")
                }
                var pixels = "screen unavailable"
                runCatching {
                    val frame = checkNotNull(automation.takeScreenshot())
                    try {
                        pixels = "${frame.width}x${frame.height}, " +
                            "sample=${pictureColor(frame).toUInt().toString(16)}, " +
                            "center=${frame.getPixel(frame.width / 2, frame.height / 2).toUInt().toString(16)}"
                        val folder = "/sdcard/Download/player-preview-screens"
                        shell("mkdir -p $folder")
                        writeFixturePng(frame, "$folder/$evidenceName-initial-route-failed.png")
                    } finally { frame.recycle() }
                }
                val decoded = runCatching {
                    recordOwnedPairedFrame("initial-route-failed", liveExpected = true)
                }.getOrNull()?.toUInt()?.toString(16)
                throw AssertionError("${failure.message}; ${route.get()}; $pixels; decodedSurface=$decoded", failure)
            }
            fun liveSurface(): LiveVideoGlassView? {
                val result = AtomicReference<LiveVideoGlassView?>()
                instrumentation.runOnMainSync { result.set(livePicture(activity.window.decorView)) }
                return result.get()
            }
            fun submittedPatches(view: LiveVideoGlassView): Int? = runBlocking {
                withContext(Dispatchers.Main) {
                    withTimeoutOrNull(2_500L) { view.observeSubmittedOptics()?.submittedPatches }
                }
            }
            val before = position.get()
            val originalLive = if (thermal) checkNotNull(liveSurface()) else null
            captureSyntheticScreenshot("$evidenceName-before")
            setSystemMode(true)
            waitFor("$modeName keeps the expected healthy playback route and picture") {
                routeReady(liveExpected = thermal) && visibleFixturePicture(liveExpected = thermal) &&
                    (!thermal || liveSurface() === originalLive)
            }
            val afterProtection = position.get()
            waitFor("Playback advances without reopening the film") {
                playing.get() && position.get() > maxOf(before, afterProtection)
            }
            if (thermal) {
                assertEquals("Severe heat submits no decorative glass on the retained live surface",
                    0, submittedPatches(checkNotNull(originalLive)) ?: -1)
            }
            assertEquals("$modeName must not persist an appearance override", expectedSettings, preferences.all)
            captureSteadyPicture("active", liveExpected = thermal)
            setSystemMode(false)
            waitFor("Leaving $modeName restores the live path on the same active title", consecutive = 3) {
                playing.get() && routeReady(liveExpected = true) && visibleFixturePicture()
            }
            val afterRestore = position.get()
            waitFor("Playback advances after restoring the preferred material") {
                playing.get() && position.get() > afterRestore
            }
            assertEquals("Leaving $modeName keeps AMOLED and the saved appearance", savedAppearance.encode(),
                store.appearance().encode())
            assertEquals(expectedSettings, preferences.all)
            captureSteadyPicture("restored", liveExpected = true)
            if (thermal) {
                assertSame("Changing thermal status must not replace the movie's live surface", originalLive, liveSurface())
                // Pausing is an explicit test action after continuity is established, so chrome
                // is visible to check real resumption of optical work regardless of idle time.
                instrumentation.runOnMainSync {
                    val cue = activity.findViewById<android.view.View>(androidx.media3.ui.R.id.exo_subtitles)
                    val player = generateSequence(cue) { it.parent as? android.view.View }
                        .filterIsInstance<androidx.media3.ui.PlayerView>().firstOrNull()?.player
                    checkNotNull(player).pause()
                }
                waitFor("Cooling restores real decorative patches on the same movie surface") {
                    (submittedPatches(checkNotNull(originalLive)) ?: 0) > 0
                }
            }
        } finally {
            try {
                host?.let { activity -> instrumentation.runOnMainSync { activity.finish() } }
                if (batteryWasSimulated) {
                    try {
                        if (thermal) shell("cmd thermalservice reset")
                        setBatterySaver(savedMode)
                    } finally {
                        shell("dumpsys battery reset")
                    }
                }
            } finally {
                SyntheticSafProvider.playbackFile = null
                fixture.delete()
            }
        }
    }

    @Test(timeout = 35_000)
    fun liveGlassPatchChangesWithTheDecodedFrame() {
        val fixture = File(context.cacheDir, "synthetic-glass-colors.mp4")
        instrumentation.context.assets.open("synthetic-glass-colors.mp4").use { input ->
            fixture.outputStream().use(input::copyTo)
        }
        SyntheticSafProvider.reset()
        SyntheticSafProvider.playbackFile = fixture
        val activity = instrumentation.startActivitySync(
            Intent(context, PreviewTestActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK),
        )
        var liveRef: LiveVideoGlassView? = null
        var engineRef: LocalPlaybackEngine? = null
        val failure = AtomicReference<String?>()
        val firstFrame = CountDownLatch(1)
        val sample = android.graphics.Point()
        val frameSample = android.graphics.Point()
        try {
            instrumentation.runOnMainSync {
                val engine = createLocalPlaybackEngine(context).also { engineRef = it }
                val player = engine.player
                val live = LiveVideoGlassView(activity, player) { failure.set("Live video surface failed") }
                    .also { liveRef = it }
                activity.setContentView(live)
                player.addListener(object : Player.Listener {
                    override fun onVideoSizeChanged(size: androidx.media3.common.VideoSize) {
                        live.updateVideo(size, androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FIT, true, 5f, 9f)
                    }
                    override fun onRenderedFirstFrame() {
                        firstFrame.countDown()
                    }
                    override fun onPlayerError(error: PlaybackException) {
                        failure.set(error.errorCodeName)
                        firstFrame.countDown()
                    }
                })
                player.setMediaItem(createLocalMediaItem(LocalPlaybackTarget(
                    tree = "synthetic-tree", documentId = "glass-colors",
                    uri = "content://com.mangoloads.player.synthetic/video", label = "Glass colors",
                )))
                player.playWhenReady = true
                player.prepare()
            }
            assertTrue("The player rendered a first frame", firstFrame.await(10, TimeUnit.SECONDS))
            assertNull("Playback failed before the first frame", failure.get())
            instrumentation.runOnMainSync {
                val live = checkNotNull(liveRef)
                assertTrue("The glass surface has a viewport", live.width > 0 && live.height > 0)
                val origin = IntArray(2).also(live::getLocationOnScreen)
                sample.set(origin[0] + live.width / 2, origin[1] + live.height / 2)
            }
            fun copyGlassSurface(): Bitmap? {
                val live = checkNotNull(liveRef)
                val surface = live.holder.surface
                if (!surface.isValid || live.width <= 0 || live.height <= 0) return null
                val scale = (900f / maxOf(live.width, live.height)).coerceAtMost(1f)
                val bitmap = try {
                    Bitmap.createBitmap(
                        (live.width * scale).toInt().coerceAtLeast(1),
                        (live.height * scale).toInt().coerceAtLeast(1),
                        Bitmap.Config.ARGB_8888,
                    )
                } catch (_: OutOfMemoryError) {
                    return null
                }
                val copyFinished = CountDownLatch(1)
                val copyResult = AtomicReference<Int?>()
                try {
                    PixelCopy.request(surface, bitmap, { result ->
                        copyResult.set(result)
                        copyFinished.countDown()
                    }, Handler(Looper.getMainLooper()))
                } catch (_: RuntimeException) {
                    bitmap.recycle()
                    return null
                }
                if (!copyFinished.await(2, TimeUnit.SECONDS) || copyResult.get() != PixelCopy.SUCCESS) {
                    bitmap.recycle()
                    return null
                }
                frameSample.set(bitmap.width / 2, bitmap.height / 2)
                return bitmap
            }
            fun awaitColor(isRed: Boolean): Boolean {
                val until = SystemClock.uptimeMillis() + 8_000
                while (SystemClock.uptimeMillis() < until) {
                    if (failure.get() != null) return false
                    val bitmap = copyGlassSurface()
                    val dominantSamples = bitmap?.let { image ->
                        try {
                            var dominant = 0
                            val offsetX = (image.width / 24).coerceAtLeast(4)
                            val offsetY = (image.height / 60).coerceAtLeast(4)
                            for (dy in listOf(-offsetY, 0, offsetY)) for (dx in listOf(-offsetX, 0, offsetX)) {
                                val color = image.getPixel(frameSample.x + dx, frameSample.y + dy)
                                val red = android.graphics.Color.red(color)
                                val blue = android.graphics.Color.blue(color)
                                if (if (isRed) red > blue + 70 else blue > red + 70) dominant++
                            }
                            dominant
                        } finally { image.recycle() }
                    } ?: 0
                    // The sample grid avoids the synthetic white stripe and tolerates a pixel of
                    // Surface/PixelCopy alignment drift on different Android 15 runner images.
                    if (dominantSamples >= 5) {
                        if (isRed) instrumentation.runOnMainSync { checkNotNull(engineRef).player.pause() }
                        return true
                    }
                    SystemClock.sleep(200)
                }
                return false
            }
            assertTrue("The decoder's red frame is visible. Error: ${failure.get()}", awaitColor(true))
            fun stripePeak(): Int? {
                val bitmap = copyGlassSurface() ?: return null
                return try {
                    val stripeOffset = (bitmap.width / 40).coerceAtLeast(2)
                    val startX = (frameSample.x - stripeOffset).coerceAtLeast(0)
                    val endX = (frameSample.x - 2).coerceAtLeast(startX)
                    (startX..endX).maxOf {
                        android.graphics.Color.blue(bitmap.getPixel(it, frameSample.y))
                    }
                } finally { bitmap.recycle() }
            }
            val sharpStripe = checkNotNull(stripePeak())
            assertTrue("The sharp source has a bright stripe on red", sharpStripe > 95)
            instrumentation.runOnMainSync {
                checkNotNull(liveRef).setPatches(listOf(androidx.compose.ui.geometry.Rect(
                    sample.x - 36f, sample.y - 24f, sample.x + 36f, sample.y + 24f,
                )))
            }
            var softenedStripe = sharpStripe
            val settleUntil = SystemClock.uptimeMillis() + 3_000
            while (softenedStripe >= sharpStripe - 12 && SystemClock.uptimeMillis() < settleUntil) {
                SystemClock.sleep(80)
                stripePeak()?.let { softenedStripe = it }
            }
            assertTrue("The glass softens a real source edge ($sharpStripe → $softenedStripe)", softenedStripe < sharpStripe - 12)
            assertTrue("The open glass patch samples the red frame", awaitColor(true))
            val submitted = runBlocking {
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                    kotlinx.coroutines.withTimeoutOrNull(3_000L) { checkNotNull(liveRef).observeSubmittedOptics() }
                }
            }
            val optics = checkNotNull(submitted) { "Expected submitted uniforms from the already-rendering GL surface" }
            assertTrue(optics.viewport.width > 0 && optics.viewport.height > 0)
            assertEquals(1, optics.submittedPatches)
            assertEquals(0, optics.clippedPatches)
            assertEquals(com.mangoloads.player.ui.privacy.SubmittedOpticalRange(74f, 74f), optics.scissorWidthPx)
            assertEquals(com.mangoloads.player.ui.privacy.SubmittedOpticalRange(50f, 50f), optics.scissorHeightPx)
            assertEquals(com.mangoloads.player.ui.privacy.SubmittedOpticalRange(5f, 5f), optics.blurPx)
            assertEquals(com.mangoloads.player.ui.privacy.SubmittedOpticalRange(9f, 9f), optics.requestedLensPx)
            assertEquals(com.mangoloads.player.ui.privacy.SubmittedOpticalRange(24f, 24f), optics.cornerRadiusPx)
            assertFalse(buildString { optics.appendTo(this) }.contains(fixture.name))
            fun captureVerifiedFixture(name: String) {
                val saved = runCatching {
                    val frame = checkNotNull(automation.takeScreenshot())
                    try {
                        PlatformTestStorageRegistry.getInstance().openOutputFile("$name.png").use { out ->
                            check(frame.compress(Bitmap.CompressFormat.PNG, 100, out))
                        }
                    } finally {
                        frame.recycle()
                    }
                }.isSuccess
                if (!saved) captureSyntheticScreenshot(name)
            }
            captureVerifiedFixture("live-optics-red-frame")
            fun unpatchedRed(): Int? = copyGlassSurface()?.let { image ->
                try {
                    image.getPixel((image.width * .70f).toInt(), image.height / 2)
                } finally { image.recycle() }
            }
            val sharpRed = checkNotNull(unpatchedRed())
            assertTrue("The comparison must sample actual decoded red: $sharpRed",
                android.graphics.Color.red(sharpRed) > android.graphics.Color.blue(sharpRed) + 70)
            assertEquals("Full quality keeps nine optical taps", 9, optics.patchBlurTaps ?: -1)
            val steadyPosition = longArrayOf(-1L)
            instrumentation.runOnMainSync { steadyPosition[0] = checkNotNull(engineRef).player.currentPosition }
            val qualityLevels = listOf(
                .25f to com.mangoloads.player.ui.glass.GlassQualityBudget.LIGHT,
                .50f to com.mangoloads.player.ui.glass.GlassQualityBudget.BALANCED,
                1f to com.mangoloads.player.ui.glass.GlassQualityBudget.FULL,
            )
            for ((quality, expected) in qualityLevels) {
                val appearance = com.mangoloads.player.ui.glass.PlayerAppearance().with(
                    com.mangoloads.player.ui.glass.GlassAdjustment.GRAPHICS_QUALITY, quality,
                )
                val restored = checkNotNull(com.mangoloads.player.ui.glass.PlayerAppearance.decode(appearance.encode()))
                assertEquals("Appearance export/import keeps the graphics quality", expected, restored.qualityBudget)
                instrumentation.runOnMainSync {
                    val player = checkNotNull(engineRef).player
                    checkNotNull(liveRef).updateVideo(player.videoSize,
                        androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FIT,
                        true, 5f, 9f, qualityBudget = restored.qualityBudget)
                }
                val budgetEvidence = checkNotNull(runBlocking {
                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                        kotlinx.coroutines.withTimeoutOrNull(3_000L) { checkNotNull(liveRef).observeSubmittedOptics() }
                    }
                })
                assertEquals("The actual draw retains one small glass patch", 1, budgetEvidence.submittedPatches)
                assertEquals("Submitted glass filter taps match $expected", expected.patchBlurTaps,
                    budgetEvidence.patchBlurTaps ?: -1)
                assertEquals("Changing glass must not affect unpatched movie pixels ($expected)", sharpRed,
                    checkNotNull(unpatchedRed()))
                instrumentation.runOnMainSync {
                    assertEquals("Changing glass must not seek playback", steadyPosition[0], checkNotNull(engineRef).player.currentPosition)
                }
                captureVerifiedFixture("h04-optical-${expected.name.lowercase()}")
            }
            instrumentation.runOnMainSync {
                checkNotNull(engineRef).player.seekTo(10_500L)
                checkNotNull(engineRef).player.play()
            }
            assertTrue("The same open glass patch samples the blue frame during playback. ${failure.get()}", awaitColor(false))
            captureVerifiedFixture("live-optics-blue-frame")
        } finally {
            instrumentation.runOnMainSync {
                liveRef?.close()
                engineRef?.release()
                activity.finish()
            }
            SyntheticSafProvider.playbackFile = null
            fixture.delete()
        }
    }

    @Test(timeout = 60_000)
    fun playingLocalVideoSurvivesWindowRotation() {
        val fixture = File(context.cacheDir, "synthetic-rotation.mp4")
        instrumentation.context.assets.open("synthetic-video.mp4").use { input ->
            fixture.outputStream().use { output -> input.copyTo(output) }
        }
        SyntheticSafProvider.reset()
        SyntheticSafProvider.playbackFile = fixture
        val latestPosition = AtomicReference(0L)
        val started = CountDownLatch(1)
        val activity = instrumentation.startActivitySync(
            Intent(context, PreviewTestActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK),
        ) as PreviewTestActivity
        fun waitUntil(message: String, condition: () -> Boolean) {
            val end = SystemClock.uptimeMillis() + 10_000L
            while (!condition() && SystemClock.uptimeMillis() < end) SystemClock.sleep(100)
            assertTrue(message, condition())
        }
        val previousOrientation = activity.requestedOrientation
        try {
            instrumentation.runOnMainSync {
                activity.setContent {
                    PlayerTheme {
                        LocalPlayerScreen(
                            LocalPlaybackTarget(
                                tree = "synthetic-tree", documentId = "rotation",
                                uri = "content://com.mangoloads.player.synthetic/video", label = "Rotation fixture",
                                positionMs = 6_000L,
                            ),
                            activity.lifecycle,
                            onCheckpoint = { position, _, _ -> latestPosition.set(position) },
                            onClose = {},
                            isFullScreen = false,
                            onToggleFullScreen = {},
                            onIsPlayingChanged = { if (it) started.countDown() },
                        )
                    }
                }
            }
            assertTrue("Local movie starts", started.await(10, TimeUnit.SECONDS))
            val orientation = activity.resources.configuration.orientation
            val landscape = orientation != android.content.res.Configuration.ORIENTATION_LANDSCAPE
            instrumentation.runOnMainSync {
                activity.requestedOrientation = if (landscape) android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                else android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            }
            waitUntil("Playback window changes orientation") { activity.resources.configuration.orientation != orientation }
            assertFalse("The activity and player owner survive the rotation", activity.isDestroyed)
            waitUntil("Playback advances beyond its original resume point after rotation") { latestPosition.get() >= 9_000L }
            val afterRotation = latestPosition.get()
            instrumentation.runOnMainSync {
                activity.requestedOrientation = if (landscape) android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                else android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
            }
            waitUntil("Playback advances after returning to its initial orientation") {
                activity.resources.configuration.orientation == orientation && latestPosition.get() > afterRotation
            }
        } finally {
            instrumentation.runOnMainSync {
                activity.requestedOrientation = previousOrientation
                activity.finish()
            }
            SyntheticSafProvider.playbackFile = null
            fixture.delete()
        }
    }

    @Test fun rejectsRemoteAndUnselectedProvidersBeforeOpeningDocuments() {
        assertThrows(IllegalArgumentException::class.java) { runBlocking { LocalPlaybackAccess.resolve(context, "https://invalid.example/video", "id", "Synthetic") } }
        assertThrows(IllegalArgumentException::class.java) { runBlocking { LocalPlaybackAccess.resolve(context, "content://unknown/tree/root", "id", "Synthetic") } }
        assertThrows(SecurityException::class.java) { runBlocking { LocalPlaybackAccess.resolve(context, "content://com.android.externalstorage.documents/tree/synthetic-root", "synthetic-child", "Synthetic") } }
    }

    @Test fun completedPlaybackCheckpointStaysAtBeginningAcrossLaterSaves() {
        assertEquals(0L to false, playbackResumeCheckpoint(Player.STATE_ENDED, 98_765L, true))
        assertEquals(4321L to true, playbackResumeCheckpoint(Player.STATE_READY, 4321L, true))
        assertEquals(0L to false, playbackResumeCheckpoint(Player.STATE_BUFFERING, -12L, false))
    }

    @Test fun playbackTimeFormattingHandlesLongMediaAndNegativePositions() {
        assertEquals("0:00", formatPlaybackTime(-10L))
        assertEquals("1:05", formatPlaybackTime(65_999L))
        assertEquals("1:02:03", formatPlaybackTime(3_723_000L))
    }

    @Test fun resumePositionsAreScopedToFolderAndDocument() = runBlocking {
        val target = LocalPlaybackTarget("synthetic-A", "document", "content://synthetic/video", "Synthetic")
        ResumePositions.save(context, target, 1234, 10_000)
        assertEquals(1234L, ResumePositions.load(context, target.tree, target.documentId))
        assertEquals(0L, ResumePositions.load(context, "synthetic-B", target.documentId))
        assertEquals(0L, ResumePositions.load(context, target.tree, "different"))
        val point = ResumePositions.loadForDocuments(context, target.tree, listOf(target.documentId)).getValue(target.documentId)
        assertEquals(1234L, point.positionMs)
        assertEquals(10_000L, point.durationMs)
        assertTrue("A persisted play date is available for ordering", point.updatedAtEpochMs > 0L)
        assertTrue(ResumePositions.loadForDocuments(context, "synthetic-B", listOf(target.documentId)).isEmpty())
        ResumePositions.save(context, target, 0L, 10_000)
        assertTrue("Completed playback is removed from Continue Watching", ResumePositions.loadForDocuments(context, target.tree, listOf(target.documentId)).isEmpty())
        assertTrue("Completed playback removes its private preference keys", context.getSharedPreferences("player_resume_positions", Context.MODE_PRIVATE).all.isEmpty())
    }

    @Test fun forgettingLibraryClearsAppPrivateResumeCheckpoints() = runBlocking {
        val first = LocalPlaybackTarget("synthetic-A", "document-A", "content://synthetic/video-a", "Synthetic")
        val second = LocalPlaybackTarget("synthetic-old-tree", "document-B", "content://synthetic/video-b", "Synthetic")
        ResumePositions.save(context, first, 1234)
        ResumePositions.save(context, second, 5678)
        ResumePositions.clearAll(context)
        assertEquals(0L, ResumePositions.load(context, first.tree, first.documentId))
        assertEquals(0L, ResumePositions.load(context, second.tree, second.documentId))
    }

    @Test(timeout = 35_000) fun completedPlaybackResetsResumeCheckpointToBeginning() {
        val fixture = File(context.cacheDir, "synthetic-completion.mp4")
        instrumentation.context.assets.open("synthetic-video.mp4").use { input ->
            fixture.outputStream().use { output -> input.copyTo(output) }
        }
        SyntheticSafProvider.reset()
        SyntheticSafProvider.playbackFile = fixture
        val finished = CountDownLatch(1)
        val checkpoint = AtomicReference<Pair<Long, Boolean>?>()
        val activity = instrumentation.startActivitySync(
            Intent(context, PreviewTestActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK),
        ) as PreviewTestActivity
        try {
            instrumentation.runOnMainSync {
                activity.setContent {
                    PlayerTheme {
                        LocalPlayerScreen(
                            LocalPlaybackTarget(
                                tree = "synthetic-tree",
                                documentId = "synthetic-video",
                                uri = "content://com.mangoloads.player.synthetic/video",
                                label = "Synthetic completion",
                                positionMs = 29_000L,
                                playWhenReady = true,
                            ),
                            activity.lifecycle,
                            onCheckpoint = { position, playing, _ ->
                                if (!playing && position == 0L) {
                                    checkpoint.set(position to playing)
                                    finished.countDown()
                                }
                            },
                            onClose = {},
                            isFullScreen = false,
                            onToggleFullScreen = {},
                        )
                    }
                }
            }
            assertTrue("Playback should reach its natural end", finished.await(20, TimeUnit.SECONDS))
            assertEquals(0L to false, checkpoint.get())
            // Let the five-second checkpoint timer run once after completion.
            SystemClock.sleep(5_500)
            assertEquals("Later lifecycle checkpoints must not restore the EOF position", 0L to false, checkpoint.get())
        } finally {
            instrumentation.runOnMainSync { activity.finish() }
            SyntheticSafProvider.playbackFile = null
            fixture.delete()
        }
    }
}
