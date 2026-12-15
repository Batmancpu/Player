package com.mangoloads.player.ui.library

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.os.Handler
import android.os.Looper
import android.view.PixelCopy
import android.os.SystemClock
import android.os.ParcelFileDescriptor
import android.view.InputDevice
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import androidx.activity.compose.setContent
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.PlayerView
import androidx.test.platform.app.InstrumentationRegistry
import com.mangoloads.player.data.backup.PortableBackupRuntime
import com.mangoloads.player.ui.glass.PlayerUiSettingsStore
import com.mangoloads.player.ui.player.LiveVideoGlassView
import com.mangoloads.player.ui.player.LocalPlaybackTarget
import com.mangoloads.player.ui.player.LocalPlayerScreen
import com.mangoloads.player.ui.theme.PlayerTheme
import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.atomic.AtomicReference
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@androidx.annotation.OptIn(UnstableApi::class)
class PlaybackChromeIdleAndroidTest {
    @Test(timeout = 75_000)
    fun actualPlayingAndPausedControlsRespectTheirOwnIdleWindows() {
        val instrument = InstrumentationRegistry.getInstrumentation()
        val context = instrument.targetContext
        val video = File.createTempFile("owned-idle-video-", ".mp4", context.cacheDir)
        var activity: PreviewTestActivity? = null
        val visible = AtomicBoolean()
        val visibilityTime = AtomicLong()
        val playing = AtomicBoolean()
        val playingTime = AtomicLong()
        val preferences = context.getSharedPreferences(PlayerUiSettingsStore.PREFERENCES_NAME, android.content.Context.MODE_PRIVATE)
        val previousSettings = SharedPreferencesSnapshot(preferences).also { it.clearForTest() }
        try {
            runBlocking { PortableBackupRuntime.refreshConfirmedGlass(context) }
            // The exact pre-encoded 30s slate was already validated through this live surface.
            instrument.context.assets.open("synthetic-video.mp4").use { inFile -> video.outputStream().use { inFile.copyTo(it) } }
            SyntheticSafProvider.reset()
            SyntheticSafProvider.playbackFile = video
            val store = PlayerUiSettingsStore(context)
            store.setAppearance(store.appearance().copy(amoledBackgrounds = true, reduceBlur = false))
            val host = instrument.startActivitySync(Intent(context, PreviewTestActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)) as PreviewTestActivity
            activity = host
            val target = LocalPlaybackTarget("owned-idle", "clip", "content://com.mangoloads.player.synthetic/video",
                "Owned playback controls", positionMs = 2_000L)
            instrument.runOnMainSync {
                host.setContent {
                    PlayerTheme {
                        LocalPlayerScreen(target, host.lifecycle, onCheckpoint = { _, _, _ -> }, onClose = {},
                            isFullScreen = false, onToggleFullScreen = {},
                            onIsPlayingChanged = { update ->
                                playingTime.set(SystemClock.uptimeMillis())
                                playing.set(update)
                            },
                            onControlsVisibilityChanged = { update ->
                                visibilityTime.set(SystemClock.uptimeMillis())
                                visible.set(update)
                            })
                    }
                }
            }
            fun currentPlayer(): Player? {
                val cue = host.findViewById<View>(androidx.media3.ui.R.id.exo_subtitles)
                return generateSequence(cue) { it.parent as? View }.filterIsInstance<PlayerView>().firstOrNull()?.player
            }
            fun livePicture(view: View): LiveVideoGlassView? {
                if (view is LiveVideoGlassView) return view
                if (view is ViewGroup) for (i in 0 until view.childCount) {
                    livePicture(view.getChildAt(i))?.let { return it }
                }
                return null
            }
            fun currentSurface(): LiveVideoGlassView? {
                val present = AtomicReference<LiveVideoGlassView?>()
                instrument.runOnMainSync { present.set(livePicture(host.window.decorView)) }
                return present.get()
            }
            fun patches(view: LiveVideoGlassView): Int? = runBlocking {
                withContext(Dispatchers.Main) {
                    withTimeoutOrNull(1_200L) { view.observeSubmittedOptics()?.submittedPatches }
                }
            }
            fun decodedPixels(view: LiveVideoGlassView): List<Int>? {
                val bitmap = Bitmap.createBitmap(80, 80, Bitmap.Config.ARGB_8888)
                val done = CountDownLatch(1)
                val result = AtomicReference<Int?>()
                try {
                    instrument.runOnMainSync {
                        val surface = view.holder.surface
                        if (!surface.isValid) done.countDown()
                        else try {
                            PixelCopy.request(surface, bitmap, { code ->
                                result.set(code)
                                done.countDown()
                            }, Handler(Looper.getMainLooper()))
                        } catch (_: IllegalArgumentException) {
                            done.countDown()
                        }
                    }
                    if (!done.await(1, TimeUnit.SECONDS) || result.get() != PixelCopy.SUCCESS) return null
                    // Portrait or landscape fitting can letterbox at a single fixed coordinate.
                    return listOf(3, 4, 5).map { horizontalEighth ->
                        bitmap.getPixel(bitmap.width * horizontalEighth / 8, bitmap.height / 2)
                    }
                } finally {
                    if (done.count == 0L) bitmap.recycle()
                }
            }
            fun awaitDecodedSlate(view: LiveVideoGlassView, phase: String) {
                var latest: List<Int>? = null
                val correct = waitUntil(if (phase == "playing-before-pause") 7_000L else 2_500L) {
                    val frameReady = AtomicBoolean()
                    instrument.runOnMainSync { frameReady.set(view.videoFrameAvailable) }
                    if (!frameReady.get()) return@waitUntil false
                    val pixels = decodedPixels(view)
                    latest = pixels
                    // Require the complete center strip, not one accidental slate pixel.
                    pixels != null && pixels.all { pixel ->
                        Color.red(pixel) in 32..68 && Color.green(pixel) in 48..84 &&
                            Color.blue(pixel) in 70..110
                    }
                }
                android.util.Log.i("OwnedIdleFixture", "phase=$phase decoded=${latest?.map { it.toUInt().toString(16) }}")
                assertTrue("Owned decoded slate must remain visible at $phase (actual=${latest?.map { it.toUInt().toString(16) }})", correct)
            }
            fun capture(phase: String) {
                val folder = "/sdcard/Download/player-preview-screens"
                for (command in listOf("mkdir -p $folder", "screencap -p $folder/player-idle-$phase.png")) {
                    ParcelFileDescriptor.AutoCloseInputStream(instrument.uiAutomation.executeShellCommand(command)).use {
                        it.readBytes()
                    }
                }
            }
            fun tapVideo() {
                val point = FloatArray(2)
                instrument.runOnMainSync {
                    val decor = host.window.decorView
                    val xy = IntArray(2).also(decor::getLocationOnScreen)
                    point[0] = xy[0] + decor.width * .30f
                    point[1] = xy[1] + decor.height * .34f
                }
                val start = SystemClock.uptimeMillis()
                for (action in intArrayOf(MotionEvent.ACTION_DOWN, MotionEvent.ACTION_UP)) {
                    val event = MotionEvent.obtain(start, SystemClock.uptimeMillis(), action, point[0], point[1], 0)
                    event.source = InputDevice.SOURCE_TOUCHSCREEN
                    try {
                        assertTrue("Deliver touch to the owned video", instrument.uiAutomation.injectInputEvent(event, true))
                    } finally { event.recycle() }
                }
            }
            assertTrue("Real footage starts with controls shown", waitUntil(12_000L) { playing.get() && visible.get() })
            val liveBeforePause = checkNotNull(currentSurface()) { "Expected the actual live surface before pausing" }
            awaitDecodedSlate(liveBeforePause, "playing-before-pause")
            if (!visible.get()) tapVideo()
            assertTrue("Controls are shown before the real pause", waitUntil(2_000L) { visible.get() })
            instrument.runOnMainSync { checkNotNull(currentPlayer()).pause() }
            assertTrue("The player really paused", waitUntil(3_000L) { !playing.get() && visible.get() })
            val pauseStart = maxOf(playingTime.get(), visibilityTime.get())
            val live = checkNotNull(currentSurface()) { "Expected the owned SDR movie on the live surface" }
            assertTrue("Pause must retain the established decoded surface", live === liveBeforePause)
            assertTrue("Visible paused controls actually submit glass patches",
                waitUntil(2_500L) { (patches(live) ?: 0) > 0 })
            awaitDecodedSlate(live, "paused-visible")
            capture("paused-visible")
            assertTrue("Paused controls eventually hide", waitUntil(7_000L) { !visible.get() })
            val pauseDuration = visibilityTime.get() - pauseStart
            assertTrue("Paused controls hide near 5s, not the playing delay: ${pauseDuration}ms", pauseDuration in 4_800L..6_700L)
            assertFalse("The app is still paused while the controls are hidden", playing.get())
            assertTrue("Hidden paused chrome clears actual optical patches on the same surface",
                waitUntil(2_500L) { currentSurface() === live && patches(live) == 0 })
            awaitDecodedSlate(live, "paused-hidden")
            capture("paused-hidden")

            tapVideo()
            assertTrue("Actual video touch exposes paused controls again", waitUntil(3_500L) { visible.get() })
            instrument.runOnMainSync { checkNotNull(currentPlayer()).play() }
            assertTrue("Resume actually advances the player", waitUntil(3_500L) { playing.get() && visible.get() })
            val playStart = maxOf(playingTime.get(), visibilityTime.get())
            assertTrue("Playing controls eventually hide", waitUntil(5_000L) { !visible.get() })
            val playDuration = visibilityTime.get() - playStart
            assertTrue("Playing controls hide near 3s, not the paused delay: ${playDuration}ms", playDuration in 2_800L..4_500L)
            assertTrue("Hidden playing chrome stops actual optical work on the same decoded surface",
                waitUntil(2_500L) { currentSurface() === live && patches(live) == 0 })
            awaitDecodedSlate(live, "playing-hidden")
            capture("playing-hidden")
            assertTrue("Playback keeps running after the idle controls hide", playing.get())
            val position = AtomicLong()
            instrument.runOnMainSync { position.set(checkNotNull(currentPlayer()).currentPosition) }
            SystemClock.sleep(550L)
            instrument.runOnMainSync {
                val actual = checkNotNull(currentPlayer())
                assertTrue("The same movie advances while chrome is hidden", actual.currentPosition > position.get())
            }
        } finally {
            try {
                activity?.let { host -> instrument.runOnMainSync { host.setContent {}; host.finish() } }
            } finally {
                SyntheticSafProvider.playbackFile = null
                previousSettings.restore()
                runBlocking { PortableBackupRuntime.refreshConfirmedGlass(context) }
                video.delete()
            }
        }
    }

    private fun waitUntil(timeoutMs: Long, condition: () -> Boolean): Boolean {
        val deadline = SystemClock.uptimeMillis() + timeoutMs
        do {
            if (condition()) return true
            SystemClock.sleep(30L)
        } while (SystemClock.uptimeMillis() < deadline)
        return false
    }
}
