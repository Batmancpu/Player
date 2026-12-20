package com.mangoloads.player.ui.library

import android.content.Intent
import android.os.SystemClock
import android.util.Log
import androidx.media3.ui.PlayerView
import androidx.test.platform.app.InstrumentationRegistry
import com.mangoloads.player.ui.player.*
import java.io.File
import java.util.concurrent.atomic.AtomicLong
import org.junit.Assert.*
import org.junit.Test

/** Paired synthetic decoder trials. No screenshots or media identities in the measurements. */
@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
class GlassSeekPerformanceAndroidTest {
    @Test(timeout = 120_000)
    fun pairedBurstLanding() {
        val instrument = InstrumentationRegistry.getInstrumentation()
        val context = instrument.targetContext
        val video = File.createTempFile("owned-seek-", ".mp4", context.cacheDir)
        instrument.context.assets.open("round5-transport-grid.mp4").use { input ->
            video.outputStream().use { input.copyTo(it) }
        }
        SyntheticSafProvider.reset()
        SyntheticSafProvider.playbackFile = video
        val activity = instrument.startActivitySync(Intent(context, PreviewTestActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)) as PreviewTestActivity
        val pts = AtomicLong(-1)
        var engine: LocalPlaybackEngine? = null
        var controller: PlaybackController? = null
        fun awaitFrame(positionMs: Long) {
            val deadline = SystemClock.uptimeMillis() + 8_000
            while (SystemClock.uptimeMillis() < deadline) {
                val observed = pts.get()
                if (observed >= 0 && kotlin.math.abs(observed / 1000 - positionMs) <= 1_000) return
                SystemClock.sleep(10)
            }
            fail("No presented synthetic frame near target $positionMs; last PTS ${pts.get()}")
        }
        try {
            instrument.runOnMainSync {
                val local = createLocalPlaybackEngine(context)
                engine = local
                val player = local.player
                player.volume = 0f
                activity.setContentView(PlayerView(activity).apply { this.player = player })
                player.setVideoFrameMetadataListener { timeUs, _, _, _ -> pts.set(timeUs) }
                player.setMediaItem(createLocalMediaItem(LocalPlaybackTarget(
                    "owned-seek", "owned-grid", "content://com.mangoloads.player.synthetic/video", "Owned grid",
                )))
                controller = PlaybackController(Media3PlaybackBackend(
                    PlaybackIdentity(1, "owned-grid", "Owned grid"), player, {},
                ))
                player.playWhenReady = false
                player.prepare()
            }
            awaitFrame(0)
            for (trial in 0 until 3) for (candidate in listOf(false, true)) {
                pts.set(-1)
                instrument.runOnMainSync { checkNotNull(controller).seekTo(40_000) }
                awaitFrame(40_000)
                val start = SystemClock.elapsedRealtimeNanos()
                for (tap in 0 until 4) {
                    instrument.runOnMainSync {
                        val player = checkNotNull(engine).player
                        if (candidate) assertTrue(checkNotNull(controller).seekRelative(10_000))
                        else player.seekTo(player.currentPosition + 10_000)
                    }
                    if (tap < 3) SystemClock.sleep(85)
                }
                val lastInput = SystemClock.elapsedRealtimeNanos()
                awaitFrame(80_000)
                val end = SystemClock.elapsedRealtimeNanos()
                instrument.runOnMainSync {
                    assertEquals(80_000L, checkNotNull(engine).player.currentPosition)
                }
                Log.i("GlassSeekBench", "trial=$trial candidate=$candidate burstMs=${(lastInput-start)/1_000_000} " +
                    "lastInputToFrameMs=${(end-lastInput)/1_000_000} ptsUs=${pts.get()}")
            }
        } finally {
            instrument.runOnMainSync {
                engine?.release()
                activity.finish()
            }
            SyntheticSafProvider.reset()
            video.delete()
        }
    }
}
