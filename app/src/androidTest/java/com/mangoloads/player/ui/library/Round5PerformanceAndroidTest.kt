package com.mangoloads.player.ui.library

import android.content.Intent
import android.os.Debug
import android.os.Handler
import android.os.HandlerThread
import android.os.SystemClock
import android.view.FrameMetrics
import android.view.InputDevice
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.accessibility.AccessibilityNodeInfo
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.analytics.AnalyticsListener
import androidx.media3.ui.PlayerView
import androidx.test.platform.app.InstrumentationRegistry
import com.mangoloads.player.ui.player.LocalPlaybackTarget
import com.mangoloads.player.ui.player.LocalPlayerScreen
import com.mangoloads.player.ui.theme.PlayerTheme
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.io.File
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.ceil

/** Paired, opt-in measurements. Both revisions run this identical test and synthetic asset. */
class Round5PerformanceAndroidTest {
    private class Frames {
        private val values = LongArray(50_000)
        private var count = 0
        private var missed = 0
        private var missing = 0L
        private var overflow = 0
        @Synchronized fun add(duration: Long, deadline: Long, dropped: Int) {
            missing += dropped.coerceAtLeast(0)
            if (duration <= 0 || deadline <= 0 || dropped != 0) return
            if (count == values.size) { overflow++; return }
            values[count++] = duration
            if (duration > deadline) missed++
        }
        @Synchronized fun summary(): JSONObject {
            val sorted = values.copyOf(count).apply { sort() }
            fun percentile(p: Double) = if (count == 0) -1L else sorted[(ceil(count * p).toInt() - 1).coerceIn(0, count - 1)]
            return JSONObject().put("total", count).put("missed", missed).put("missingReports", missing)
                .put("overflow", overflow).put("p50Ns", percentile(.50)).put("p95Ns", percentile(.95))
                .put("p99Ns", percentile(.99)).put("worstNs", sorted.lastOrNull() ?: -1)
        }
    }

    @Test(timeout = 1_200_000)
    fun captureTrial() = runTrial(profileOnly = false)

    @Test(timeout = 300_000)
    fun captureDragProfile() = runTrial(profileOnly = true)

    private fun runTrial(profileOnly: Boolean) {
        val args = InstrumentationRegistry.getArguments()
        val side = args.getString("comparisonSide")
        assumeTrue(side in setOf("candidate", "baseline"))
        val trial = args.getString("trial")?.toIntOrNull() ?: error("Missing trial")
        require(trial in 0..2)
        val instrument = InstrumentationRegistry.getInstrumentation()
        val context = instrument.targetContext
        val originalFlags = instrument.uiAutomation.serviceInfo.flags
        instrument.uiAutomation.serviceInfo = instrument.uiAutomation.serviceInfo.apply {
            flags = originalFlags or android.accessibilityservice.AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS
        }
        val file = File.createTempFile("owned-r5-perf-", ".mp4", context.cacheDir)
        instrument.context.assets.open("round5-transport-grid.mp4").use { input -> file.outputStream().use { input.copyTo(it) } }
        SyntheticSafProvider.reset()
        SyntheticSafProvider.playbackFile = file
        val host = instrument.startActivitySync(Intent(context, PreviewTestActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)) as PreviewTestActivity
        val thread = HandlerThread("round5-metrics").apply { start() }
        val droppedVideo = AtomicLong()
        val samples = mutableListOf<JSONObject>()
        // Frame callbacks run on the dedicated thread; the active bucket is atomically published.
        val bucket = java.util.concurrent.atomic.AtomicReference<Frames?>()
        val stageIds = if (profileOnly) buildMap {
            put("input", FrameMetrics.INPUT_HANDLING_DURATION)
            put("animation", FrameMetrics.ANIMATION_DURATION)
            put("layout", FrameMetrics.LAYOUT_MEASURE_DURATION)
            put("draw", FrameMetrics.DRAW_DURATION)
            put("sync", FrameMetrics.SYNC_DURATION)
            put("commands", FrameMetrics.COMMAND_ISSUE_DURATION)
            put("swap", FrameMetrics.SWAP_BUFFERS_DURATION)
            if (android.os.Build.VERSION.SDK_INT >= 31) put("gpu", FrameMetrics.GPU_DURATION)
        } else emptyMap()
        val stageBucket = java.util.concurrent.atomic.AtomicReference<Map<String, Frames>?>(null)
        val listener = android.view.Window.OnFrameMetricsAvailableListener { _, m, dropped ->
            if (m.getMetric(FrameMetrics.FIRST_DRAW_FRAME) != 1L) {
                val deadline = if (android.os.Build.VERSION.SDK_INT >= 31) m.getMetric(FrameMetrics.DEADLINE) else -1L
                bucket.get()?.add(m.getMetric(FrameMetrics.TOTAL_DURATION), deadline, dropped)
                stageBucket.get()?.forEach { (name, frames) ->
                    val id = stageIds[name] ?: return@forEach
                    frames.add(m.getMetric(id), Long.MAX_VALUE, dropped)
                }
            }
        }
        val analytics = object : AnalyticsListener {
            override fun onDroppedVideoFrames(eventTime: AnalyticsListener.EventTime, count: Int, elapsedMs: Long) {
                droppedVideo.addAndGet(count.toLong())
            }
        }
        var open by mutableStateOf(true)
        var session by mutableStateOf(0)
        val disposedSession = java.util.concurrent.atomic.AtomicInteger(-1)
        fun <T> main(block: () -> T): T {
            val result = java.util.concurrent.atomic.AtomicReference<T>()
            instrument.runOnMainSync { result.set(block()) }
            return result.get()
        }
        fun waitFor(condition: () -> Boolean) {
            val end = SystemClock.uptimeMillis() + 15_000
            while (SystemClock.uptimeMillis() < end) {
                if (condition()) return
                SystemClock.sleep(40)
            }
            error("Timed out waiting for benchmark state")
        }
        fun player(): Player? = main {
            fun find(v: View): Player? {
                if (v is PlayerView) return v.player
                if (v is ViewGroup) for (i in 0 until v.childCount) find(v.getChildAt(i))?.let { return it }
                return null
            }
            find(host.window.decorView)
        }
        fun ready(): Player {
            var p: Player? = null
            waitFor {
                p = player()
                val current = p
                current != null && main { current.playbackState == Player.STATE_READY }
            }
            return checkNotNull(p)
        }
        fun attach(p: Player) = main {
            if (p is ExoPlayer) p.addAnalyticsListener(analytics)
            p.repeatMode = Player.REPEAT_MODE_ONE
        }
        fun phase(name: String, action: () -> Unit) {
            val frames = Frames()
            val before = droppedVideo.get()
            val start = SystemClock.elapsedRealtime()
            val stages = if (profileOnly) stageIds.keys.associateWith { Frames() } else emptyMap()
            if (profileOnly) stageBucket.set(stages)
            bucket.set(frames)
            try { action() } finally { bucket.set(null); stageBucket.set(null) }
            val memory = Debug.MemoryInfo().also { Debug.getMemoryInfo(it) }
            samples += JSONObject().put("phase", name).put("elapsedMs", SystemClock.elapsedRealtime() - start)
                .put("frames", frames.summary()).put("videoDrops", droppedVideo.get() - before)
                .put("pssKb", memory.totalPss).put("nativeHeapBytes", Debug.getNativeHeapAllocatedSize())
                .put("stages", JSONObject().apply { stages.forEach { (name, values) -> put(name, values.summary()) } })
            println("Round 5 $side trial $trial completed $name")
        }
        fun node(label: String): AccessibilityNodeInfo? {
            fun find(n: AccessibilityNodeInfo): AccessibilityNodeInfo? {
                if (n.isVisibleToUser && (n.contentDescription?.toString() == label || n.text?.toString() == label ||
                    n.viewIdResourceName == label)) return n
                for (i in 0 until n.childCount) {
                    val child = try { n.getChild(i) } catch (_: IndexOutOfBoundsException) { null }
                    if (child != null) find(child)?.let { return it }
                }
                return null
            }
            return instrument.uiAutomation.rootInActiveWindow?.let(::find)
        }
        fun touch(action: Int, start: Long, x: Float, y: Float) {
            val event = MotionEvent.obtain(start, SystemClock.uptimeMillis(), action, x, y, 0)
            event.source = InputDevice.SOURCE_TOUCHSCREEN
            try { check(instrument.uiAutomation.injectInputEvent(event, true)) } finally { event.recycle() }
        }
        fun ensureChrome() {
            if (node("Playback speed") != null) return
            val surface = node(context.getString(com.mangoloads.player.R.string.player_video_surface))
            surface?.performAction(AccessibilityNodeInfo.ACTION_CLICK)
        }
        fun tap(label: String) {
            var n: AccessibilityNodeInfo? = null
            var nextAttempt = 0L
            waitFor {
                n = node(label)
                if (n == null && SystemClock.uptimeMillis() >= nextAttempt) {
                    ensureChrome()
                    nextAttempt = SystemClock.uptimeMillis() + 750
                }
                n != null
            }
            var action: AccessibilityNodeInfo? = checkNotNull(n)
            repeat(4) {
                if (action?.isClickable != true) action = action?.parent
            }
            check(checkNotNull(action).performAction(AccessibilityNodeInfo.ACTION_CLICK)) { "Cannot activate $label" }
        }
        try {
            main {
                host.window.addOnFrameMetricsAvailableListener(listener, Handler(thread.looper))
                host.setContent {
                    if (open) androidx.compose.runtime.key(session) {
                        val currentSession = session
                        androidx.compose.runtime.DisposableEffect(currentSession) {
                            onDispose { disposedSession.set(currentSession) }
                        }
                        PlayerTheme {
                            LocalPlayerScreen(LocalPlaybackTarget("owned-r5-perf", "grid",
                                "content://com.mangoloads.player.synthetic/video", "Synthetic benchmark",
                                positionMs = 67_000, sessionId = session.toLong()), host.lifecycle,
                                onCheckpoint = { _, _, _ -> }, onClose = { open = false },
                                isFullScreen = false, onToggleFullScreen = {})
                        }
                    }
                }
            }
            var p = ready()
            attach(p)
            SystemClock.sleep(2_000) // Separate shader and decoder warmup from measured playback.
            if (!profileOnly) {
            phase("clean-30s") { SystemClock.sleep(30_000) }
            phase("20-toggles") {
                repeat(20) {
                    main { if (p.playWhenReady) p.pause() else p.play() }
                    SystemClock.sleep(180)
                }
            }
            phase("20-seeks") {
                repeat(20) {
                    main { p.seekTo(if (it % 2 == 0) 67_000 else 77_000) }
                    SystemClock.sleep(250)
                }
            }
            }
            main { p.pause() }
            phase("10-long-drags") {
                repeat(10) {
                    ensureChrome()
                    waitFor { node("Play") != null }
                    val r = android.graphics.Rect().also { checkNotNull(node("Play")).getBoundsInScreen(it) }
                    val down = SystemClock.uptimeMillis()
                    touch(MotionEvent.ACTION_DOWN, down, r.exactCenterX(), r.exactCenterY())
                    try {
                        repeat(8) { step ->
                            SystemClock.sleep(170)
                            touch(MotionEvent.ACTION_MOVE, down, r.exactCenterX() + step * 2, r.exactCenterY() - step)
                        }
                    } finally { touch(MotionEvent.ACTION_CANCEL, down, r.exactCenterX(), r.exactCenterY()) }
                    SystemClock.sleep(100)
                }
            }
            if (!profileOnly) {
            phase("20-menu-cycles") {
                repeat(20) {
                    tap("Playback speed")
                    fun menuVisible(): Boolean = if (side == "candidate") node("player-playback-menu") != null
                        else node("Speed") != null
                    waitFor { menuVisible() }
                    check(instrument.uiAutomation.performGlobalAction(android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_BACK))
                    waitFor { !menuVisible() && node("Playback speed") != null }
                }
            }
            phase("20-enter-exit") {
                repeat(20) {
                    // Chrome hides during the ten-minute clean playback phase.
                    if (node("Back to library") == null) {
                        val size = context.resources.displayMetrics
                        val down = SystemClock.uptimeMillis()
                        val x = size.widthPixels * .38f
                        val y = size.heightPixels * .35f
                        touch(MotionEvent.ACTION_DOWN, down, x, y)
                        touch(MotionEvent.ACTION_UP, down, x, y)
                    }
                    val closingSession = main { session }
                    tap("Back to library")
                    waitFor { disposedSession.get() == closingSession && player() == null }
                    instrument.waitForIdleSync()
                    main { session++; open = true }
                    p = ready()
                    attach(p)
                }
            }
            main { p.play() }
            phase("playback-10min") { SystemClock.sleep(600_000) }
            }
            val report = JSONObject().put("side", side).put("trial", trial).put("phases", JSONArray(samples))
            val output = File(checkNotNull(context.getExternalFilesDir(null)), "round5-performance").apply { mkdirs() }
            File(output, "${side}-${trial}.json").writeText(report.toString(2))
        } finally {
            main { host.window.removeOnFrameMetricsAvailableListener(listener); host.setContent {}; host.finish() }
            thread.quitSafely()
            instrument.uiAutomation.serviceInfo = instrument.uiAutomation.serviceInfo.apply { flags = originalFlags }
            SyntheticSafProvider.playbackFile = null
            file.delete()
        }
    }
}
