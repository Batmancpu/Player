package com.mangoloads.player.ui.library

import android.content.Intent
import android.graphics.Rect
import android.os.SystemClock
import android.view.InputDevice
import android.view.MotionEvent
import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import androidx.activity.compose.setContent
import androidx.media3.common.Player
import androidx.media3.ui.PlayerView
import androidx.test.platform.app.InstrumentationRegistry
import com.mangoloads.player.ui.player.LocalPlaybackTarget
import com.mangoloads.player.ui.player.LocalPlayerScreen
import com.mangoloads.player.ui.theme.PlayerTheme
import java.io.File
import java.util.concurrent.atomic.AtomicReference
import org.junit.Assert.*
import org.junit.Test

@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
class Round5TransportAndroidTest {
    @Test(timeout = 90_000)
    fun pausedTransportAndMenuFrames() {
        val instrument = InstrumentationRegistry.getInstrumentation()
        val context = instrument.targetContext
        val video = File.createTempFile("owned-round5-", ".mp4", context.cacheDir)
        instrument.context.assets.open("round5-transport-grid.mp4").use { input ->
            video.outputStream().use { input.copyTo(it) }
        }
        SyntheticSafProvider.reset()
        SyntheticSafProvider.playbackFile = video
        val host = instrument.startActivitySync(Intent(context, PreviewTestActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)) as PreviewTestActivity
        val automation = instrument.uiAutomation
        val folder = File(checkNotNull(context.getExternalFilesDir(null)), "round5-visual").apply { mkdirs() }
        fun waitFor(condition: () -> Boolean) {
            val end = SystemClock.uptimeMillis() + 10_000
            while (SystemClock.uptimeMillis() < end) {
                if (condition()) return
                SystemClock.sleep(40)
            }
            error("Timed out waiting for synthetic playback")
        }
        fun node(label: String): AccessibilityNodeInfo? {
            fun search(n: AccessibilityNodeInfo): AccessibilityNodeInfo? {
                if (n.isVisibleToUser && (n.contentDescription?.toString() == label || n.text?.toString() == label)) return n
                for (i in 0 until n.childCount) {
                    val child = try { n.getChild(i) } catch (_: IndexOutOfBoundsException) { null }
                    if (child != null) search(child)?.let { return it }
                }
                return null
            }
            return automation.rootInActiveWindow?.let(::search)
        }
        fun point(label: String): Pair<Float, Float> {
            var found: AccessibilityNodeInfo? = null
            waitFor { found = node(label); found != null }
            val r = Rect().also { checkNotNull(found).getBoundsInScreen(it) }
            return r.exactCenterX() to r.exactCenterY()
        }
        fun send(action: Int, down: Long, x: Float, y: Float) {
            val event = MotionEvent.obtain(down, SystemClock.uptimeMillis(), action, x, y, 0)
            event.source = InputDevice.SOURCE_TOUCHSCREEN
            try { assertTrue(automation.injectInputEvent(event, true)) } finally { event.recycle() }
        }
        fun tap(label: String) {
            val (x, y) = point(label)
            val down = SystemClock.uptimeMillis()
            send(MotionEvent.ACTION_DOWN, down, x, y)
            send(MotionEvent.ACTION_UP, down, x, y)
        }
        fun player(): Player? {
            val result = AtomicReference<Player?>()
            fun read() {
                fun find(v: View): Player? {
                    if (v is PlayerView) return v.player
                    if (v is android.view.ViewGroup) for (i in 0 until v.childCount) find(v.getChildAt(i))?.let { return it }
                    return null
                }
                result.set(find(host.window.decorView))
            }
            if (android.os.Looper.myLooper() == android.os.Looper.getMainLooper()) read()
            else instrument.runOnMainSync { read() }
            return result.get()
        }
        fun liveFrame(): Boolean {
            val ready = java.util.concurrent.atomic.AtomicBoolean(false)
            instrument.runOnMainSync {
                fun visit(v: View) {
                    if (v is com.mangoloads.player.ui.player.LiveVideoGlassView && v.videoFrameAvailable) ready.set(true)
                    if (v is android.view.ViewGroup) for (i in 0 until v.childCount) visit(v.getChildAt(i))
                }
                visit(host.window.decorView)
            }
            return ready.get()
        }
        fun position(): Long {
            val p = AtomicReference(0L)
            instrument.runOnMainSync { p.set(player()?.currentPosition ?: 0L) }
            return p.get()
        }
        fun capture(name: String) {
            val bitmap = checkNotNull(automation.takeScreenshot())
            try { File(folder, "$name.png").outputStream().use { check(bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it)) } }
            finally { bitmap.recycle() }
        }
        fun captureSeries(prefix: String) {
            val start = SystemClock.uptimeMillis()
            for (at in listOf(0L, 33L, 67L, 100L, 150L, 200L, 270L, 350L)) {
                val wait = at - (SystemClock.uptimeMillis() - start)
                if (wait > 0) SystemClock.sleep(wait)
                val actual = SystemClock.uptimeMillis() - start
                capture("$prefix-$at")
                android.util.Log.i("Round5Frames", "$prefix requested=$at actual=$actual")
            }
        }
        try {
            instrument.runOnMainSync {
                host.setContent {
                    PlayerTheme {
                        LocalPlayerScreen(
                            LocalPlaybackTarget("owned-round5", "grid", "content://com.mangoloads.player.synthetic/video",
                                "Synthetic grid", positionMs = 67_000, playWhenReady = false),
                            host.lifecycle, onCheckpoint = { _, _, _ -> }, onClose = {},
                            isFullScreen = false, onToggleFullScreen = {},
                        )
                    }
                }
            }
            waitFor { position() in 66_800L..67_200L }
            waitFor { liveFrame() }
            point("Back 10 seconds")
            capture("round5-paused")
            tap("Forward 10 seconds")
            waitFor { position() in 76_800L..77_200L }
            tap("Back 10 seconds")
            waitFor { position() in 66_800L..67_200L }
            instrument.runOnMainSync { assertFalse(checkNotNull(player()).playWhenReady) }
            val (x, y) = point("Play")
            val down = SystemClock.uptimeMillis()
            send(MotionEvent.ACTION_DOWN, down, x, y)
            try {
                SystemClock.sleep(100)
                capture("round5-hold")
                send(MotionEvent.ACTION_MOVE, down, x + 12, y - 8)
                SystemClock.sleep(80)
                capture("round5-drag")
            } finally { send(MotionEvent.ACTION_CANCEL, down, x + 12, y - 8) }
            instrument.runOnMainSync { assertFalse(checkNotNull(player()).playWhenReady) }
            tap("Playback speed")
            captureSeries("round5-speed-open")
            capture("round5-speed")
            automation.performGlobalAction(android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_BACK)
            captureSeries("round5-speed-close")
            tap("Playback speed")
            point("1.5×")
            tap("1.5×")
            waitFor { val p = player(); var speed = 0f; instrument.runOnMainSync { speed = p?.playbackParameters?.speed ?: 0f }; speed == 1.5f }
            tap("Playback options")
            SystemClock.sleep(350)
            capture("round5-more")
            automation.performGlobalAction(android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_BACK)
            // Connected instrumentation may uninstall the target after the test.
            // Preserve only the owned synthetic screenshots in shared storage.
            fun shell(command: String): String = android.os.ParcelFileDescriptor.AutoCloseInputStream(
                automation.executeShellCommand(command),
            ).use { it.readBytes().toString(Charsets.UTF_8) }
            val shared = "/sdcard/Download/round5-visual"
            shell("mkdir -p $shared")
            val captures = checkNotNull(folder.listFiles()).filter { it.extension == "png" }
            check(captures.size >= 20)
            captures.forEach { shell("cp ${it.absolutePath} $shared/${it.name}") }
            val copied = shell("ls -1 $shared").lineSequence().toSet()
            check(captures.all { it.name in copied }) { "Synthetic frames were not copied" }
        } finally {
            instrument.runOnMainSync { host.setContent {}; host.finish() }
            SyntheticSafProvider.playbackFile = null
            video.delete()
        }
    }
}
