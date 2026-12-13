package com.mangoloads.player.ui.library

import android.content.Intent
import android.os.ParcelFileDescriptor
import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.PlayerView
import androidx.test.platform.app.InstrumentationRegistry
import com.mangoloads.player.ui.player.GeneratedCaptionMediaStore
import com.mangoloads.player.ui.player.LocalPlaybackEngine
import com.mangoloads.player.ui.player.LocalPlaybackSubtitle
import com.mangoloads.player.ui.player.LocalPlaybackTarget
import com.mangoloads.player.ui.player.SubtitleDownloadValidation
import com.mangoloads.player.ui.player.SubtitleLedgerToken
import com.mangoloads.player.ui.player.SubtitleQueueKey
import com.mangoloads.player.ui.player.WatchEditionIdentity
import com.mangoloads.player.ui.player.createLocalMediaItem
import com.mangoloads.player.ui.player.createLocalPlaybackEngine
import com.mangoloads.player.ui.player.generatedCaptionPlaybackOptions
import java.io.File
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

@OptIn(UnstableApi::class)
class GeneratedCaptionEngineAndroidTest {
    @Test(timeout = 65_000)
    fun localEngineRendersBothGeneratedOptionsAndRespectsExplicitOffWithoutReload() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val app = instrumentation.targetContext
        val nonce = UUID.randomUUID().toString()
        val video = File(app.cacheDir, "owned-generated-caption-$nonce.mp4")
        instrumentation.context.assets.open("synthetic-video.mp4").use { source ->
            video.outputStream().use { output -> source.copyTo(output) }
        }
        val key = SubtitleQueueKey(WatchEditionIdentity.fromVerifiedDocument("owned-engine-tree", nonce,
            video.length(), video.lastModified())!!, WatchPublicIdentity.fromMatch("tt1234567", false)!!)
        val folder = File(app.filesDir, "generated-subtitles-v1/${SubtitleLedgerToken.derive(key).binding}")
        val engine = AtomicReference<LocalPlaybackEngine>()
        val errors = AtomicReference<String?>()
        val primary = "Owned English first"
        val alternate = "Owned English alternate"
        val manual = "Owned manual track"
        val cueLatches = listOf(primary, alternate, manual).associateWith { CountDownLatch(1) }
        val ready = CountDownLatch(1)
        val offRequested = AtomicBoolean(false)
        val offCue = CountDownLatch(1)
        val activity = instrumentation.startActivitySync(Intent(app, PreviewTestActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
        try {
            val first = SubtitleDownloadValidation.read("first.srt",
                "1\n00:00:00,020 --> 00:00:08,000\n$primary\n".byteInputStream())!!.single()
            val second = SubtitleDownloadValidation.read("second.vtt",
                "WEBVTT\n\n00:00.020 --> 00:08.000\n$alternate\n".byteInputStream())!!.single()
            val stored = runBlocking { GeneratedCaptionMediaStore.save(app, key, listOf(first, second)) { true } }
            val options = generatedCaptionPlaybackOptions(app.packageName, key, "English (Downloaded)",
                "English (Alternate)", stored)
            assertEquals(2, options.size)
            assertTrue(generatedCaptionPlaybackOptions(app.packageName, key.copy(identity =
                WatchPublicIdentity.fromMatch("tt1234568", false)!!), "First", "Alternate", stored).isEmpty())
            SyntheticSafProvider.reset()
            SyntheticSafProvider.playbackFile = video
            SyntheticSafProvider.subtitleContents = "1\n00:00:00,000 --> 00:00:08,000\n$manual\n".toByteArray()

            instrumentation.runOnMainSync {
                val sidecar = LocalPlaybackSubtitle("owned-srt", "owned-parent", "Owned manual sidecar",
                    "application/x-subrip", "content://com.mangoloads.player.synthetic/subtitle", language = "en")
                val playback = createLocalPlaybackEngine(app, localSidecars = listOf(sidecar))
                engine.set(playback)
                val player = playback.player
                player.volume = 0f
                activity.setContentView(PlayerView(activity).also { it.player = player })
                player.addListener(object : Player.Listener {
                    override fun onPlaybackStateChanged(state: Int) {
                        if (state == Player.STATE_READY) ready.countDown()
                    }
                    override fun onCues(cueGroup: androidx.media3.common.text.CueGroup) {
                        if (offRequested.get() && cueGroup.cues.isEmpty()) offCue.countDown()
                        cueGroup.cues.forEach { cue ->
                            val latch = cue.text?.toString()?.let(cueLatches::get)
                            if (latch != null && latch.count > 0) {
                                // Hold the owned test frame for the next switch and screenshot.
                                player.pause()
                                latch.countDown()
                            }
                        }
                    }
                    override fun onPlayerError(error: PlaybackException) {
                        errors.set(error.errorCodeName)
                        ready.countDown()
                    }
                })
                val target = LocalPlaybackTarget("owned-engine-tree", nonce, "content://com.mangoloads.player.synthetic/video",
                    "Owned fixture", sidecarSubtitles = listOf(sidecar) + options)
                player.setMediaItem(createLocalMediaItem(target))
                player.prepare()
            }
            assertTrue("The authored fixture must prepare", ready.await(18, TimeUnit.SECONDS))
            assertNull(errors.get())

            instrumentation.runOnMainSync {
                val player = engine.get().player
                val manualGroup = player.currentTracks.groups.first { group ->
                    group.type == C.TRACK_TYPE_TEXT && (0 until group.length).any {
                        group.getTrackFormat(it).label == "Owned manual sidecar"
                    }
                }
                val index = (0 until manualGroup.length).single { manualGroup.getTrackFormat(it).label == "Owned manual sidecar" }
                assertTrue("The known English sidecar is selected before user overrides", manualGroup.isTrackSelected(index))
                assertTrue(player.trackSelectionParameters.overrides.values.none { it.type == C.TRACK_TYPE_TEXT })
                player.play()
            }
            assertTrue("The existing English sidecar renders by default", cueLatches.getValue(manual).await(6, TimeUnit.SECONDS))
            options.zip(listOf(primary, alternate)).forEachIndexed { i, (option, text) ->
                instrumentation.runOnMainSync {
                    val player = engine.get().player
                    player.pause()
                    val group = player.currentTracks.groups.first { candidate ->
                        candidate.type == C.TRACK_TYPE_TEXT && (0 until candidate.length).any {
                            candidate.getTrackFormat(it).label == option.displayName
                        }
                    }
                    val index = (0 until group.length).single { group.getTrackFormat(it).label == option.displayName }
                    assertTrue(group.getTrackFormat(index).id.orEmpty().endsWith(checkNotNull(option.stableTrackId)))
                    val position = player.currentPosition
                    player.trackSelectionParameters = player.trackSelectionParameters.buildUpon()
                        .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                        .setOverrideForType(TrackSelectionOverride(group.mediaTrackGroup, listOf(index)))
                        .build()
                    assertEquals("Switching captions must not seek", position, player.currentPosition)
                    player.play()
                }
                assertTrue("Generated cue reaches real renderer: $text", cueLatches.getValue(text).await(6, TimeUnit.SECONDS))
                instrumentation.runOnMainSync { engine.get().player.pause() }
                fun shell(command: String) =
                    ParcelFileDescriptor.AutoCloseInputStream(instrumentation.uiAutomation.executeShellCommand(command)).use { it.readBytes() }
                shell("mkdir -p /sdcard/Download/player-preview-screens")
                shell("screencap -p /sdcard/Download/player-preview-screens/e04-generated-cue-$i.png")
            }
            instrumentation.runOnMainSync {
                val player = engine.get().player
                val position = player.currentPosition
                val before = player.currentMediaItem
                offRequested.set(true)
                player.trackSelectionParameters = player.trackSelectionParameters.buildUpon()
                    .clearOverridesOfType(C.TRACK_TYPE_TEXT)
                    .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
                    .build()
                assertTrue(player.trackSelectionParameters.disabledTrackTypes.contains(C.TRACK_TYPE_TEXT))
                assertEquals(position, player.currentPosition)
                assertEquals(before, player.currentMediaItem)
            }
            assertTrue("Explicit Off clears the rendered subtitle", offCue.await(4, TimeUnit.SECONDS))
            assertNull(errors.get())
        } finally {
            instrumentation.runOnMainSync { engine.get()?.release(); activity.finish() }
            SyntheticSafProvider.playbackFile = null
            SyntheticSafProvider.subtitleContents = null
            folder.deleteRecursively()
            video.delete()
        }
    }
}
