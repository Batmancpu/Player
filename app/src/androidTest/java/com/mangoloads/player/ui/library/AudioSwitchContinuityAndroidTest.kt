package com.mangoloads.player.ui.library

import android.content.Intent
import android.os.SystemClock
import androidx.media3.common.C
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.analytics.AnalyticsListener
import androidx.media3.ui.PlayerView
import androidx.test.platform.app.InstrumentationRegistry
import com.mangoloads.player.ui.player.LocalPlaybackEngine
import com.mangoloads.player.ui.player.LocalPlaybackSubtitle
import com.mangoloads.player.ui.player.LocalPlaybackTarget
import com.mangoloads.player.ui.player.applyPlayerTrackSelection
import com.mangoloads.player.ui.player.createLocalMediaItem
import com.mangoloads.player.ui.player.createLocalPlaybackEngine
import java.io.File
import java.util.concurrent.atomic.AtomicLong
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

@androidx.annotation.OptIn(UnstableApi::class)
class AudioSwitchContinuityAndroidTest {
    @Test(timeout = 45_000)
    fun switchingCompatibleAudioPreservesVideoPlayheadAndCaptions() {
        val instrument = InstrumentationRegistry.getInstrumentation()
        val app = instrument.targetContext
        val fixture = File.createTempFile("audio-switch-proof-", ".mp4", app.cacheDir)
        var activity: PreviewTestActivity? = null
        var engine: LocalPlaybackEngine? = null
        var view: PlayerView? = null
        val lastVideoPts = AtomicLong(-1)
        var firstFrame = false
        var decoderStarts = 0
        var seeks = 0
        var itemTransitions = 0
        var phase = "not started"
        var marked = false
        val en = setOf("en", "eng")
        val fr = setOf("fr", "fra", "fre")
        fun selectedAudio(player: Player): List<String?> = player.currentTracks.groups.filter { it.type == C.TRACK_TYPE_AUDIO }
            .flatMap { group -> (0 until group.length).filter(group::isTrackSelected).map { group.getTrackFormat(it).language } }
        fun captionVisible(player: Player) = player.currentTracks.isTypeSelected(C.TRACK_TYPE_TEXT) &&
            player.currentCues.cues.any { it.text?.toString() == "Owned continuity caption" }
        fun awaitPlaying(timeoutMs: Long, condition: (Player) -> Boolean): Boolean {
            val until = SystemClock.uptimeMillis() + timeoutMs
            do {
                var good = false
                var error: PlaybackException? = null
                instrument.runOnMainSync {
                    val local = checkNotNull(engine).player
                    phase = "position=${local.currentPosition}, audio=${selectedAudio(local)}, state=${local.playbackState}, " +
                        "videoPTS=${lastVideoPts.get()}, started=$decoderStarts, caption=${captionVisible(local)}"
                    error = local.playerError
                    good = error == null && condition(local)
                }
                error?.let { throw AssertionError("Owned bilingual playback failed", it) }
                if (good) return true
                SystemClock.sleep(20)
            } while (SystemClock.uptimeMillis() < until)
            return false
        }
        try {
            instrument.context.assets.open("synthetic-bilingual.mp4").use { asset ->
                fixture.outputStream().use { asset.copyTo(it) }
            }
            SyntheticSafProvider.reset()
            SyntheticSafProvider.playbackFile = fixture
            SyntheticSafProvider.subtitleContents =
                "1\n00:00:00,000 --> 00:00:03,900\nOwned continuity caption\n".encodeToByteArray()
            val foreground = instrument.startActivitySync(Intent(app, PreviewTestActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)) as PreviewTestActivity
            activity = foreground
            val focusDeadline = SystemClock.uptimeMillis() + 5_000
            var focused = false
            do {
                instrument.runOnMainSync { focused = foreground.hasWindowFocus() }
                if (!focused) SystemClock.sleep(30)
            } while (!focused && SystemClock.uptimeMillis() < focusDeadline)
            assertTrue("Real foreground focus before audio playback", focused)
            instrument.runOnMainSync {
                val local = createLocalPlaybackEngine(app)
                engine = local
                val player = local.player
                view = PlayerView(foreground).apply { this.player = player }
                foreground.setContentView(view!!)
                player.setVideoFrameMetadataListener { pts, _, _, _ -> lastVideoPts.set(pts) }
                player.addAnalyticsListener(object : AnalyticsListener {
                    override fun onVideoDecoderInitialized(
                        eventTime: AnalyticsListener.EventTime, decoderName: String,
                        initializedTimestampMs: Long, initializationDurationMs: Long,
                    ) { decoderStarts++ }
                })
                player.addListener(object : Player.Listener {
                    override fun onRenderedFirstFrame() { firstFrame = true }
                    override fun onPositionDiscontinuity(
                        oldPosition: Player.PositionInfo, newPosition: Player.PositionInfo, reason: Int,
                    ) { if (marked && reason == Player.DISCONTINUITY_REASON_SEEK) seeks++ }
                    override fun onMediaItemTransition(mediaItem: androidx.media3.common.MediaItem?, reason: Int) {
                        if (marked) itemTransitions++
                    }
                })
                player.setMediaItem(createLocalMediaItem(LocalPlaybackTarget("owned-audio-switch", "owned-aac",
                    "content://com.mangoloads.player.synthetic/video", "Owned AAC switch",
                    sidecarSubtitles = listOf(LocalPlaybackSubtitle("owned-caption", "owned-parent",
                        "Owned continuity caption", "application/x-subrip",
                        "content://com.mangoloads.player.synthetic/subtitle", language = "en")))))
                player.prepare()
                player.play()
            }
            val ready = awaitPlaying(7_000) {
                firstFrame && it.isPlaying && it.currentPosition >= 250L && decoderStarts > 0 &&
                    selectedAudio(it).singleOrNull()?.let(en::contains) == true && captionVisible(it)
            }
            assertTrue("English audio, selected English caption and a rendered first frame (last $phase)", ready)
            var startPosition = 0L
            var startPts = -1L
            var startDecoderCount = 0
            var speed = 0f
            var pitch = 0f
            instrument.runOnMainSync {
                val player = checkNotNull(engine).player
                startPosition = player.currentPosition
                startPts = lastVideoPts.get()
                startDecoderCount = decoderStarts
                speed = player.playbackParameters.speed
                pitch = player.playbackParameters.pitch
                assertTrue("Switch must occur while the 4s fixture still plays", startPosition in 250L..1_700L)
                val candidates = player.currentTracks.groups.filter { it.type == C.TRACK_TYPE_AUDIO }.flatMap { group ->
                    (0 until group.length).filter { group.isTrackSupported(it) && group.getTrackFormat(it).language?.let(fr::contains) == true }
                        .map { group to it }
                }
                val (group, track) = candidates.single()
                marked = true
                assertTrue("Apply the app's regular audio selection", applyPlayerTrackSelection(player, C.TRACK_TYPE_AUDIO, group, track))
            }
            var lowestPosition = Long.MAX_VALUE
            val switched = awaitPlaying(2_400) {
                lowestPosition = minOf(lowestPosition, it.currentPosition)
                it.isPlaying && it.currentPosition >= startPosition + 350L &&
                    lastVideoPts.get() > startPts && captionVisible(it) &&
                    selectedAudio(it).singleOrNull()?.let(fr::contains) == true &&
                    it.playbackParameters.speed == speed && it.playbackParameters.pitch == pitch
            }
            assertTrue("French audio and the same caption/video advance without resetting (last $phase)", switched)
            assertTrue("Playhead did not reset across the switch ($lowestPosition from $startPosition)",
                lowestPosition >= startPosition - 150L)
            assertEquals("No app seek during selection", 0, seeks)
            assertEquals("No media-item reload during selection", 0, itemTransitions)
            assertEquals("No video decoder recreation for compatible AAC switching", startDecoderCount, decoderStarts)
        } finally {
            try {
                instrument.runOnMainSync {
                    view?.player = null
                    engine?.release()
                    activity?.finish()
                }
            } finally {
                SyntheticSafProvider.reset()
                fixture.delete()
            }
        }
    }
}
