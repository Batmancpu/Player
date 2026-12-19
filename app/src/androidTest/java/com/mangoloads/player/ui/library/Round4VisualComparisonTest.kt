package com.mangoloads.player.ui.library

import android.graphics.Rect
import android.os.Handler
import android.os.HandlerThread
import android.os.SystemClock
import android.view.FrameMetrics
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.activity.compose.setContent
import androidx.test.platform.app.InstrumentationRegistry
import com.mangoloads.player.ui.cinema.CinemaLibrary
import com.mangoloads.player.ui.theme.PlayerTheme
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.util.Collections

/** The same synthetic routes run on the pinned baseline and the candidate on one emulator. */
class Round4VisualComparisonTest {
    private data class FrameSample(val phase: String, val duration: Long, val deadline: Long)
    @Test(timeout = 1_200_000)
    fun captureMatchedRoutes() {
        // This benchmark needs paired candidate/baseline workflow setup.
        org.junit.Assume.assumeTrue(
            InstrumentationRegistry.getArguments().getString("comparisonSide") in setOf("candidate", "baseline"),
        )
        repeat(3) { trial -> captureTrial(trial) }
    }

    private fun captureTrial(trial: Int) {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        val automation = instrumentation.uiAutomation
        val buildSide = InstrumentationRegistry.getArguments().getString("comparisonSide") ?: "candidate"
        require(buildSide == "baseline" || buildSide == "candidate")
        val side = "$buildSide-$trial"
        val output = File(checkNotNull(context.getExternalFilesDir(null)), "round4-comparison").apply { mkdirs() }
        val activity = instrumentation.startActivitySync(
            android.content.Intent(context, PreviewTestActivity::class.java)
                .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK),
        ) as PreviewTestActivity
        val phase = java.util.concurrent.atomic.AtomicReference("setup")
        val frames = Collections.synchronizedList(mutableListOf<FrameSample>())
        val thread = HandlerThread("round4-frame-metrics").apply { start() }
        val listener = android.view.Window.OnFrameMetricsAvailableListener { _, metrics, _ ->
            val current = phase.get()
            if (current == "navigation" || current == "scrub") {
                frames.add(FrameSample(current, metrics.getMetric(FrameMetrics.TOTAL_DURATION),
                    if (android.os.Build.VERSION.SDK_INT >= 31) metrics.getMetric(FrameMetrics.DEADLINE) else -1L))
            }
        }
        try {
            val titles = LocalCatalogue.build((1..8).map {
                DiscoveredLocalMedia("comparison-$it", "Comparison Film $it 2024.mp4", LocalMediaKind.VIDEO)
            })
            val tree = "content://synthetic-comparison/tree/library"
            val artwork = File(context.cacheDir, "round4-comparison-art.png")
            instrumentation.context.assets.open("round4-printed.png").use { input ->
                artwork.outputStream().use { output -> input.copyTo(output) }
            }
            val prefs = context.getSharedPreferences(
                "cinemeta_" + LocalVideoArtworkCache.treeCachePrefix(tree), android.content.Context.MODE_PRIVATE)
            val edit = prefs.edit()
            titles.forEach { title ->
                edit.putString(title.key, JSONObject().put("id", "tt1234567")
                    .put("poster", android.net.Uri.fromFile(artwork).toString())
                    .put("summary", "Original synthetic comparison artwork.").toString())
            }
            check(edit.commit())
            instrumentation.runOnMainSync {
                activity.window.addOnFrameMetricsAvailableListener(listener, Handler(thread.looper))
                activity.setContent {
                    PlayerTheme {
                        CinemaLibrary(tree, "Synthetic comparison",
                            titles, onPlay = {}, catalogueFetch = { JSONObject() })
                    }
                }
            }
            // Reuse the accessibility path for repeated identical routes. Walking
            // the entire Compose tree on every cycle dominates software emulators.
            fun child(node: AccessibilityNodeInfo, index: Int): AccessibilityNodeInfo? = try {
                node.getChild(index)
            } catch (_: IndexOutOfBoundsException) {
                // The virtual tree may be replaced between childCount and getChild.
                null
            }
            val labelPaths = mutableMapOf<String, List<Int>>()
            fun find(root: AccessibilityNodeInfo, label: String): AccessibilityNodeInfo? {
                fun matches(node: AccessibilityNodeInfo) = node.isVisibleToUser &&
                    (node.contentDescription?.toString() == label || node.text?.toString() == label)
                labelPaths[label]?.let { path ->
                    var node: AccessibilityNodeInfo? = root
                    for (index in path) node = node?.let { child(it, index) }
                    if (node != null && matches(node)) return node
                }
                fun search(node: AccessibilityNodeInfo, path: List<Int>): AccessibilityNodeInfo? {
                    if (matches(node)) {
                        labelPaths[label] = path
                        return node
                    }
                    for (i in 0 until node.childCount) {
                        child(node, i)?.let { search(it, path + i) }?.let { return it }
                    }
                    return null
                }
                return search(root, emptyList())
            }
            fun awaitLabel(label: String): AccessibilityNodeInfo {
                val deadline = SystemClock.uptimeMillis() + 8_000
                while (SystemClock.uptimeMillis() < deadline) {
                    automation.rootInActiveWindow?.let { find(it, label) }?.let { return it }
                    SystemClock.sleep(40)
                }
                error("Visible synthetic route missing: $label")
            }
            fun capture(name: String, start: Long) {
                val bitmap = checkNotNull(automation.takeScreenshot())
                try {
                    File(output, "$side-$name.png").outputStream().use {
                        check(bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it))
                    }
                    android.util.Log.i("Round4Comparison", "$side $name elapsedMs=${SystemClock.uptimeMillis() - start}")
                } finally { bitmap.recycle() }
            }
            fun tapHero() {
                val bounds = Rect().also(awaitLabel("Title details")::getBoundsInScreen)
                val x = bounds.exactCenterX()
                val y = bounds.top + bounds.height() * .25f
                val down = SystemClock.uptimeMillis()
                for (action in listOf(MotionEvent.ACTION_DOWN, MotionEvent.ACTION_UP)) {
                    val event = MotionEvent.obtain(down, SystemClock.uptimeMillis(), action, x, y, 0)
                    event.source = android.view.InputDevice.SOURCE_TOUCHSCREEN
                    try { assertTrue(automation.injectInputEvent(event, true)) } finally { event.recycle() }
                }
            }
            awaitLabel("Title details")
            SystemClock.sleep(350) // Bounded settling; the animated dock may never report idle.
            // Wait for the actual owned blue artwork on both builds. A time-only
            // delay can capture the loading monogram on a slow software GPU.
            val artworkDeadline = SystemClock.uptimeMillis() + 45_000
            var artworkVisible = false
            while (!artworkVisible && SystemClock.uptimeMillis() < artworkDeadline) {
                automation.takeScreenshot()?.let { shot ->
                    try {
                        val pixel = shot.getPixel(shot.width / 2, shot.height / 3)
                        val red = android.graphics.Color.red(pixel)
                        val green = android.graphics.Color.green(pixel)
                        val blue = android.graphics.Color.blue(pixel)
                        artworkVisible = blue > red + 30 && blue > green + 12
                    } finally { shot.recycle() }
                }
                if (!artworkVisible) SystemClock.sleep(150)
            }
            assertTrue("The actual synthetic artwork must render before paired timing", artworkVisible)
            SystemClock.sleep(350)
            capture("home", SystemClock.uptimeMillis())
            val memoryBefore = android.os.Debug.getPss()
            val nativeBefore = android.os.Debug.getNativeHeapAllocatedSize()
            // The first pass captures visual evidence outside the timed trials.
            repeat(31) { cycle ->
                phase.set(if (cycle == 0) "visual" else "navigation")
                val start = SystemClock.uptimeMillis()
                tapHero()
                if (cycle == 0) {
                    capture("forward-early", start)
                    capture("forward-middle", start)
                }
                awaitLabel("Back to library")
                SystemClock.sleep(350) // Bounded settling; the animated dock may never report idle.
                if (cycle == 0) capture("details", start)
                val back = SystemClock.uptimeMillis()
                instrumentation.sendKeyDownUpSync(KeyEvent.KEYCODE_BACK)
                if (cycle == 0) {
                    capture("back-early", back)
                    capture("back-middle", back)
                }
                awaitLabel("Title details")
                SystemClock.sleep(350) // Bounded settling; the animated dock may never report idle.
                if (cycle == 0) capture("returned", back)
            }
            fun dockBounds(label: String): Rect {
                val screenHeight = context.resources.displayMetrics.heightPixels
                fun locate(node: AccessibilityNodeInfo): Rect? {
                    val bounds = Rect().also(node::getBoundsInScreen)
                    if (node.isVisibleToUser && bounds.top > screenHeight * 0.72 &&
                        (node.contentDescription?.toString() == label || node.text?.toString() == label)) return bounds
                    for (i in 0 until node.childCount) {
                        child(node, i)?.let { locate(it) }?.let { return it }
                    }
                    return null
                }
                return checkNotNull(automation.rootInActiveWindow?.let(::locate)) { "Missing dock target $label" }
            }
            val home = dockBounds("Home")
            val movies = dockBounds("Movies")
            repeat(21) { cycle ->
                phase.set(if (cycle == 0) "visual" else "scrub")
                val down = SystemClock.uptimeMillis()
                fun inject(action: Int, x: Float, y: Float) {
                    val event = MotionEvent.obtain(down, SystemClock.uptimeMillis(), action, x, y, 0)
                    event.source = android.view.InputDevice.SOURCE_TOUCHSCREEN
                    try { assertTrue(automation.injectInputEvent(event, true)) } finally { event.recycle() }
                }
                inject(MotionEvent.ACTION_DOWN, home.exactCenterX(), home.exactCenterY())
                try {
                    for (step in 1..4) {
                        val fraction = step / 4f
                        inject(MotionEvent.ACTION_MOVE,
                            home.exactCenterX() + (movies.exactCenterX() - home.exactCenterX()) * fraction,
                            home.exactCenterY() - 8f * fraction)
                    }
                    if (cycle == 0) capture("dock-held", SystemClock.uptimeMillis())
                } finally {
                    inject(MotionEvent.ACTION_CANCEL, movies.exactCenterX(), movies.exactCenterY())
                }
                SystemClock.sleep(350) // Bounded settling; the animated dock may never report idle.
            }
            phase.set("done")
            SystemClock.sleep(350)
            val samples = synchronized(frames) { frames.filter { it.duration > 0 }.toList() }
            val sorted = samples.map { it.duration }.sorted()
            check(sorted.isNotEmpty())
            fun percentile(p: Double) = sorted[((sorted.size - 1) * p).toInt()] / 1_000_000.0
            fun phaseReport(name: String): JSONObject {
                val selected = samples.filter { it.phase == name }
                val times = selected.map { it.duration }.sorted()
                fun p(q: Double) = if (times.isEmpty()) JSONObject.NULL else times[((times.size - 1) * q).toInt()] / 1_000_000.0
                return JSONObject().put("frames", times.size).put("p50Ms", p(.50)).put("p95Ms", p(.95))
                    .put("p99Ms", p(.99)).put("missedDeadlines", selected.count { it.deadline > 0 && it.duration > it.deadline })
            }
            val report = JSONObject().put("side", side)
                .put("navigation", phaseReport("navigation")).put("scrub", phaseReport("scrub")).put("frames", sorted.size)
                .put("p50Ms", percentile(.50)).put("p95Ms", percentile(.95))
                .put("p99Ms", percentile(.99)).put("worstMs", percentile(1.0))
                .put("navigationCycles", 30).put("dockScrubs", 20)
                .put("pssBeforeKiB", memoryBefore).put("pssAfterKiB", android.os.Debug.getPss())
                .put("nativeBeforeBytes", nativeBefore).put("nativeAfterBytes", android.os.Debug.getNativeHeapAllocatedSize())
                .put("widthPx", context.resources.displayMetrics.widthPixels)
                .put("heightPx", context.resources.displayMetrics.heightPixels)
            File(output, "$side-metrics.json").writeText(report.toString(2))
            // The test runner may uninstall the target after instrumentation.
            // Copy synthetic evidence to the shared Download directory first.
            fun shell(command: String): String = android.os.ParcelFileDescriptor.AutoCloseInputStream(
                automation.executeShellCommand(command),
            ).use { it.readBytes().toString(Charsets.UTF_8) }
            val shared = "/sdcard/Download/round4-comparison"
            shell("mkdir -p $shared")
            val captures = checkNotNull(output.listFiles()).filter { it.name.startsWith("$side-") }
            check(captures.isNotEmpty())
            captures.forEach { file -> shell("cp ${file.absolutePath} $shared/${file.name}") }
            val copied = shell("ls -1 $shared").lineSequence().toSet()
            check(captures.all { it.name in copied }) { "Synthetic comparison evidence was not copied" }
        } finally {
            instrumentation.runOnMainSync {
                activity.window.removeOnFrameMetricsAvailableListener(listener)
                activity.finish()
            }
            thread.quitSafely()
        }
    }
}
