package com.mangoloads.player.ui.library

import android.content.Intent
import android.net.Uri
import android.os.SystemClock
import android.view.InputDevice
import android.view.MotionEvent
import android.view.View
import androidx.activity.compose.setContent
import androidx.compose.runtime.mutableStateOf
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.PlayerView
import androidx.test.platform.app.InstrumentationRegistry
import com.mangoloads.player.ui.glass.PlayerUiSettingsStore
import com.mangoloads.player.ui.player.LocalPlaybackTarget
import com.mangoloads.player.ui.player.LocalPlayerScreen
import com.mangoloads.player.ui.player.WatchEditionIdentity
import com.mangoloads.player.ui.theme.PlayerTheme
import java.io.File
import java.security.SecureRandom
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

@androidx.annotation.OptIn(UnstableApi::class)
class TemporaryBoostAndroidTest {
    private val instrument get() = InstrumentationRegistry.getInstrumentation()

    @Test(timeout = 75_000)
    fun heldRateDoesNotReplaceLateEditionPreferenceAndCancelRestoresPitchAndRate() {
        val app = instrument.targetContext
        val source = File.createTempFile("boost-proof-source-", ".mp4", app.cacheDir)
        val video = File.createTempFile("boost-proof-video-", ".mp4", app.cacheDir)
        val edition = WatchEditionIdentity.fromDigest(ByteArray(32).also { SecureRandom().nextBytes(it) })
        val settings = PlayerUiSettingsStore(app)
        try {
            instrument.context.assets.open("synthetic-video.mp4").use { input ->
                source.outputStream().use { input.copyTo(it) }
            }
            OwnedOpeningEpisodeFixture.write(source, video, 1)
            assertTrue(runBlocking { settings.saveEditionPlaybackSpeed(edition, 1.25f) })
            val activity = instrument.startActivitySync(Intent(app, PreviewTestActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)) as PreviewTestActivity
            val target = mutableStateOf(LocalPlaybackTarget(
                tree = "owned-boost-fixture", documentId = "owned-boost",
                uri = Uri.fromFile(video).toString(), label = "Owned temporary rate clip",
                playWhenReady = true,
            ))
            var fingerDown = 0L
            val tap = FloatArray(2)
            fun touch(action: Int) {
                if (action == MotionEvent.ACTION_DOWN) fingerDown = SystemClock.uptimeMillis()
                val event = MotionEvent.obtain(fingerDown, SystemClock.uptimeMillis(), action, tap[0], tap[1], 0)
                event.source = InputDevice.SOURCE_TOUCHSCREEN
                try {
                    assertTrue("Deliver test screen touch", instrument.uiAutomation.injectInputEvent(event, true))
                } finally {
                    event.recycle()
                    if (action != MotionEvent.ACTION_DOWN) fingerDown = 0L
                }
            }
            fun player(): Player? {
                val cue = activity.findViewById<View>(androidx.media3.ui.R.id.exo_subtitles)
                return generateSequence(cue) { it.parent as? View }.filterIsInstance<PlayerView>().firstOrNull()?.player
            }
            fun observe(action: (Player) -> Boolean): Boolean {
                var result = false
                instrument.runOnMainSync { result = player()?.let(action) ?: false }
                return result
            }
            try {
                instrument.runOnMainSync {
                    activity.setContent {
                        PlayerTheme {
                            LocalPlayerScreen(target = target.value, lifecycle = activity.lifecycle,
                                onCheckpoint = { _, _, _ -> }, onClose = {}, isFullScreen = true, onToggleFullScreen = {})
                        }
                    }
                }
                assertTrue("Owned fixture advances before the gesture", waitFor {
                    observe { it.isPlaying && it.currentPosition >= 450L && it.playerError == null }
                })
                var original: Player? = null
                var start = 0L
                instrument.runOnMainSync {
                    original = player()
                    start = checkNotNull(original).currentPosition
                    original!!.setPlaybackParameters(PlaybackParameters(1f, 1.125f))
                    val decor = activity.window.decorView
                    val location = IntArray(2).also(decor::getLocationOnScreen)
                    tap[0] = location[0] + decor.width * .34f
                    tap[1] = location[1] + decor.height * .31f
                }
                fun currentRate(rate: Float) = observe {
                    it === original && it.playbackParameters.speed == rate && it.playbackParameters.pitch == 1.125f
                }
                touch(MotionEvent.ACTION_DOWN)
                assertTrue("Real long press activates temporary 2× without changing pitch", waitFor { currentRate(2f) })
                instrument.runOnMainSync { target.value = target.value.copy(preferenceEdition = edition) }
                instrument.waitForIdleSync()
                assertTrue("The verified edition arriving mid-hold does not end 2×", currentRate(2f))
                touch(MotionEvent.ACTION_UP)
                assertTrue("The saved edition rate is respected on release, with the same pitch and player",
                    waitFor { currentRate(1.25f) })
                touch(MotionEvent.ACTION_DOWN)
                assertTrue("A repeated hold uses the restored baseline", waitFor { currentRate(2f) })
                touch(MotionEvent.ACTION_CANCEL)
                assertTrue("Cancelled hold restores the exact rate and pitch, with no playhead reset",
                    waitFor { currentRate(1.25f) && observe { it.isPlaying && it.currentPosition > start + 500L } })
                assertNotNull(original)
                assertEquals(1.25f, settings.editionPlaybackSpeed(edition) ?: -1f, 0f)
            } finally {
                try {
                    if (fingerDown != 0L) touch(MotionEvent.ACTION_CANCEL)
                } finally {
                    instrument.runOnMainSync { activity.finish() }
                }
            }
        } finally {
            runBlocking { settings.saveEditionPlaybackSpeed(edition, null) }
            source.delete()
            video.delete()
        }
    }

    private fun waitFor(condition: () -> Boolean): Boolean {
        val deadline = SystemClock.uptimeMillis() + 6_000L
        do {
            if (condition()) return true
            SystemClock.sleep(40)
        } while (SystemClock.uptimeMillis() < deadline)
        return false
    }
}
