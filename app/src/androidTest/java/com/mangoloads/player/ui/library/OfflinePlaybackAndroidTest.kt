package com.mangoloads.player.ui.library

import android.content.Intent
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.os.SystemClock
import android.provider.Settings
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import androidx.test.platform.app.InstrumentationRegistry
import com.mangoloads.player.ui.player.LocalPlaybackEngine
import com.mangoloads.player.ui.player.LocalPlaybackTarget
import com.mangoloads.player.ui.player.createLocalMediaItem
import com.mangoloads.player.ui.player.createLocalPlaybackEngine
import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
class OfflinePlaybackAndroidTest {
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private val context get() = instrumentation.targetContext

    private fun shell(command: String): String =
        ParcelFileDescriptor.AutoCloseInputStream(instrumentation.uiAutomation.executeShellCommand(command))
            .bufferedReader().use { it.readText().trim() }

    private fun awaitAirplaneMode(enabled: Boolean) {
        val expected = if (enabled) 1 else 0
        val deadline = SystemClock.uptimeMillis() + 10_000
        while (SystemClock.uptimeMillis() < deadline &&
            Settings.Global.getInt(context.contentResolver, Settings.Global.AIRPLANE_MODE_ON, 0) != expected
        ) {
            SystemClock.sleep(100)
        }
        assertEquals("Airplane mode state", expected,
            Settings.Global.getInt(context.contentResolver, Settings.Global.AIRPLANE_MODE_ON, 0))
    }

    @Test(timeout = 45_000)
    fun localH264RendersAndPlaysWithAirplaneModeEnabled() {
        val previousAirplaneMode = shell("settings get global airplane_mode_on") == "1"
        val fixture = File(context.cacheDir, "synthetic-offline-video.mp4")
        val frameRendered = CountDownLatch(1)
        val playbackFailure = AtomicReference<String?>(null)
        val playerReference = AtomicReference<ExoPlayer?>()
        var engine: LocalPlaybackEngine? = null
        var activity: PreviewTestActivity? = null
        try {
            shell("cmd connectivity airplane-mode enable")
            awaitAirplaneMode(enabled = true)
            instrumentation.context.assets.open("synthetic-video.mp4").use { input ->
                fixture.outputStream().use { output -> input.copyTo(output) }
            }
            SyntheticSafProvider.reset()
            SyntheticSafProvider.playbackFile = fixture
            activity = instrumentation.startActivitySync(
                Intent(context, PreviewTestActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK),
            ) as PreviewTestActivity
            instrumentation.runOnMainSync {
                val testActivity = checkNotNull(activity)
                val localEngine = createLocalPlaybackEngine(context)
                engine = localEngine
                val player = localEngine.player
                playerReference.set(player)
                player.volume = 0f
                testActivity.setContentView(PlayerView(testActivity).apply { this.player = player })
                player.addListener(object : Player.Listener {
                    override fun onRenderedFirstFrame() { frameRendered.countDown() }
                    override fun onPlayerError(error: PlaybackException) {
                        playbackFailure.set(error.errorCodeName)
                        frameRendered.countDown()
                    }
                })
                player.setMediaItem(createLocalMediaItem(LocalPlaybackTarget(
                    tree = "offline-synthetic-tree",
                    documentId = "synthetic-offline-video",
                    uri = "content://com.mangoloads.player.synthetic/video",
                    label = "Synthetic local video",
                )))
                player.prepare()
                player.play()
            }
            assertTrue("The local video did not render a frame while airplane mode was enabled",
                frameRendered.await(20, TimeUnit.SECONDS))
            assertNull("Offline local playback failed: ${playbackFailure.get()}", playbackFailure.get())
            val deadline = SystemClock.uptimeMillis() + 5_000
            var advanced = false
            while (!advanced && playbackFailure.get() == null && SystemClock.uptimeMillis() < deadline) {
                instrumentation.runOnMainSync {
                    advanced = (playerReference.get()?.currentPosition ?: 0L) >= 250L
                }
                if (!advanced) SystemClock.sleep(50)
            }
            assertNull("Offline local playback failed: ${playbackFailure.get()}", playbackFailure.get())
            assertTrue("Local playback should advance after rendering its first frame", advanced)
        } finally {
            instrumentation.runOnMainSync {
                engine?.release()
                activity?.finish()
            }
            SyntheticSafProvider.playbackFile = null
            fixture.delete()
            shell(if (previousAirplaneMode) "cmd connectivity airplane-mode enable" else "cmd connectivity airplane-mode disable")
            awaitAirplaneMode(enabled = previousAirplaneMode)
        }
    }
}
