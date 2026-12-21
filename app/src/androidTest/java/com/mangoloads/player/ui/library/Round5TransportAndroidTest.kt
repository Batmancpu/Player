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
            waitFor {
                found = node(label)
                if (found == null && label.contains("×")) PlayerTestMenuScroll.step()
                found != null
            }
            val r = Rect().also { checkNotNull(found).getBoundsInScreen(it) }
            return r.exactCenterX() to r.exactCenterY()
        }
        fun send(action: Int, down: Long, x: Float, y: Float) {
            val event = MotionEvent.obtain(down, SystemClock.uptimeMillis(), action, x, y, 0)
            event.source = InputDevice.SOURCE_TOUCHSCREEN
            try { assertTrue(automation.injectInputEvent(event, true)) } finally { event.recycle() }
        }
        fun tap(label: String) {
            point(label)
            var action = node(label)
            repeat(4) {
                if (action?.isClickable != true) action = action?.parent
            }
            check(checkNotNull(action).performAction(AccessibilityNodeInfo.ACTION_CLICK)) { "Cannot activate $label" }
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
        fun colorCount(bitmap: android.graphics.Bitmap): Int {
            var count = 0
            for (y in 0 until bitmap.height step 8) for (x in 0 until bitmap.width step 8) {
                val pixel = bitmap.getPixel(x, y)
                if (android.graphics.Color.green(pixel) > android.graphics.Color.red(pixel) + 10 &&
                    android.graphics.Color.blue(pixel) > android.graphics.Color.red(pixel) + 10) count++
            }
            return count
        }
        fun captureSurface(direct: Boolean = false): Int {
            val surface = AtomicReference<android.view.SurfaceView?>()
            instrument.runOnMainSync {
                fun visit(v: View) {
                    if (v is android.view.SurfaceView &&
                        (v is com.mangoloads.player.ui.player.LiveVideoGlassView) != direct) surface.set(v)
                    if (v is android.view.ViewGroup) for (i in 0 until v.childCount) visit(v.getChildAt(i))
                }
                visit(host.window.decorView)
            }
            val view = checkNotNull(surface.get())
            check(view.width > 0 && view.height > 0)
            val bitmap = android.graphics.Bitmap.createBitmap(view.width, view.height, android.graphics.Bitmap.Config.ARGB_8888)
            val latch = java.util.concurrent.CountDownLatch(1)
            val result = java.util.concurrent.atomic.AtomicInteger(-1)
            android.view.PixelCopy.request(view, bitmap, { result.set(it); latch.countDown() },
                android.os.Handler(android.os.Looper.getMainLooper()))
            check(latch.await(10, java.util.concurrent.TimeUnit.SECONDS))
            try {
                check(result.get() == android.view.PixelCopy.SUCCESS) { "Surface copy failed: ${result.get()}" }
                File(folder, if (direct) "round5-direct-surface.png" else "round5-surface.png").outputStream().use {
                    check(bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it))
                }
                return colorCount(bitmap)
            } finally { bitmap.recycle() }
        }
        fun capture(name: String): Int {
            val bitmap = checkNotNull(automation.takeScreenshot())
            try { File(folder, "$name.png").outputStream().use { check(bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it)) } }
            finally { bitmap.recycle() }
            val checkBitmap = android.graphics.BitmapFactory.decodeFile(File(folder, "$name.png").absolutePath)
            return try { colorCount(checkNotNull(checkBitmap)) } finally { checkBitmap?.recycle() }
        }
        fun prepareTap(label: String): () -> Unit {
            point(label)
            var action = node(label)
            repeat(4) { if (action?.isClickable != true) action = action?.parent }
            val target = checkNotNull(action)
            return {
                check(target.performAction(AccessibilityNodeInfo.ACTION_CLICK)) { "Cannot activate $label" }
            }
        }
        // Test-only optical markers synchronize the recording's frame timestamps
        // with the action. Emulator screenrecord startup has variable latency.
        val marker = android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT)
        marker.setBounds(12, 40, 36, 64)
        instrument.runOnMainSync { host.window.decorView.overlay.add(marker) }
        fun captureSeries(prefix: String, action: () -> Unit) {
            val color = when (prefix) {
                "round5-skip-forward" -> android.graphics.Color.RED
                "round5-speed-open" -> android.graphics.Color.MAGENTA
                "round5-speed-close" -> android.graphics.Color.YELLOW
                else -> error("Unknown motion marker")
            }
            val drawn = java.util.concurrent.CountDownLatch(1)
            instrument.runOnMainSync {
                marker.color = color
                host.window.decorView.postOnAnimation {
                    host.window.decorView.postOnAnimation { drawn.countDown() }
                }
            }
            check(drawn.await(5, java.util.concurrent.TimeUnit.SECONDS))
            // Accessibility actions can block while the main thread is busy.
            val start = SystemClock.uptimeMillis()
            File(folder, "round5-motion-times.txt").appendText("$prefix bootMs=${SystemClock.elapsedRealtime()}\n")
            val task = java.util.concurrent.FutureTask<Unit> { action() }
            Thread(task, "round5-motion-action").start()
            for (at in listOf(0L, 33L, 67L, 100L, 150L, 200L, 270L, 350L)) {
                val wait = at - (SystemClock.uptimeMillis() - start)
                if (wait > 0) SystemClock.sleep(wait)
                val actual = SystemClock.uptimeMillis() - start
                capture("$prefix-$at")
                File(folder, "round5-motion-times.txt").appendText("$prefix requested=$at actual=$actual\n")
            }
            task.get(10, java.util.concurrent.TimeUnit.SECONDS)
        }

        try {
            instrument.runOnMainSync {
                host.setContent {
                    PlayerTheme {
                        LocalPlayerScreen(
                            LocalPlaybackTarget("owned-round5", "grid", "content://com.mangoloads.player.synthetic/video",
                                "Synthetic grid", positionMs = 67_000, playWhenReady = true),
                            host.lifecycle, onCheckpoint = { _, _, _ -> }, onClose = {},
                            isFullScreen = false, onToggleFullScreen = {},
                        )
                    }
                }
            }
            // A first-frame notification can refer to the pre-seek frame. Keep
            // playback running until both actual surfaces contain the fixture.
            point("Back 10 seconds")
            val firstFrameDeadline = SystemClock.uptimeMillis() + 25_000
            var composedColorSamples = 0
            var liveSamples = 0
            do {
                if (liveFrame()) {
                    composedColorSamples = capture("round5-paused")
                    liveSamples = captureSurface()
                }
                if (composedColorSamples > 20 && liveSamples > 20) break
                SystemClock.sleep(100)
            } while (SystemClock.uptimeMillis() < firstFrameDeadline)
            check(composedColorSamples > 20 && liveSamples > 20) {
                "Synthetic grid missing from composed=$composedColorSamples or live=$liveSamples frame"
            }
            instrument.runOnMainSync {
                val p = checkNotNull(player())
                p.pause()
                p.seekTo(67_000L)
            }
            waitFor { position() in 66_800L..67_200L }
            instrument.runOnMainSync { assertFalse(checkNotNull(player()).playWhenReady) }
            captureSeries("round5-skip-forward", prepareTap("Forward 10 seconds"))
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
            captureSeries("round5-speed-open", prepareTap("Playback speed"))
            capture("round5-speed")
            captureSeries("round5-speed-close") {
                check(automation.performGlobalAction(android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_BACK))
            }
            tap("Playback speed")
            point("1.5×")
            val speedNode = checkNotNull(node("1.5×"))
            var speedAction: AccessibilityNodeInfo? = speedNode
            repeat(3) {
                if (speedAction?.actionList?.contains(AccessibilityNodeInfo.AccessibilityAction.ACTION_CLICK) != true)
                    speedAction = speedAction?.parent
            }
            assertTrue("Select the visible speed row", checkNotNull(speedAction)
                .performAction(AccessibilityNodeInfo.ACTION_CLICK))
            waitFor { val p = player(); var speed = 0f; instrument.runOnMainSync { speed = p?.playbackParameters?.speed ?: 0f }; speed == 1.5f }
            tap("Playback options")
            waitFor { node("Info") != null }
            capture("round5-more")
            automation.performGlobalAction(android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_BACK)
            check(folder.listFiles()?.any { it.extension == "png" } == true) { "No synthetic frames captured" }

        } finally {
            // Connected instrumentation may uninstall the target after the test.
            // Preserve only the owned synthetic screenshots in shared storage.
            fun shell(command: String): String = android.os.ParcelFileDescriptor.AutoCloseInputStream(
                automation.executeShellCommand(command),
            ).use { it.readBytes().toString(Charsets.UTF_8) }
            val shared = "/sdcard/Download/round5-visual"
            shell("mkdir -p $shared")
            val captures = checkNotNull(folder.listFiles()).filter { it.extension == "png" }
            captures.forEach { shell("cp ${it.absolutePath} $shared/${it.name}") }
            shell("cp ${File(folder, "round5-motion-times.txt").absolutePath} $shared/round5-motion-times.txt")
            val copied = shell("ls -1 $shared").lineSequence().toSet()
            check(captures.all { it.name in copied }) { "Synthetic frames were not copied" }
            instrument.runOnMainSync { host.setContent {}; host.finish() }
            SyntheticSafProvider.playbackFile = null
            video.delete()
        }
    }
}
