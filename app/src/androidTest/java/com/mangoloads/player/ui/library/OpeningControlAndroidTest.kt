package com.mangoloads.player.ui.library

import android.content.pm.ActivityInfo
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Rect
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.os.SystemClock
import android.view.accessibility.AccessibilityNodeInfo
import androidx.activity.compose.setContent
import androidx.compose.runtime.mutableStateOf
import com.mangoloads.player.ui.player.WatchEditionIdentity
import androidx.core.view.WindowCompat
import androidx.media3.ui.SubtitleView
import androidx.test.platform.app.InstrumentationRegistry
import com.mangoloads.player.R
import com.mangoloads.player.ui.player.LocalPlaybackSubtitle
import com.mangoloads.player.ui.player.LocalPlaybackTarget
import com.mangoloads.player.ui.player.LocalPlayerScreen
import com.mangoloads.player.ui.theme.PlayerTheme
import java.io.File
import java.util.concurrent.atomic.AtomicInteger
import org.junit.Assert.*
import org.junit.Test

@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
class OpeningControlAndroidTest {
    private val instrument get() = InstrumentationRegistry.getInstrumentation()
    private val app get() = instrument.targetContext
    private val automation get() = instrument.uiAutomation

    @Test(timeout = 120_000)
    fun realPlayerOnlySeeksOnValidatedSkipTapInBothOrientations() {
        val source = File.createTempFile("skip-test-source-", ".mp4", app.cacheDir)
        val video = File.createTempFile("skip-test-video-", ".mp4", app.cacheDir)
        val subtitle = File.createTempFile("skip-test-caption-", ".vtt", app.cacheDir)
        try {
            instrument.context.assets.open("synthetic-video.mp4").use { input -> source.outputStream().use { output -> input.copyTo(output) } }
            OwnedOpeningEpisodeFixture.write(source, video, 1)
            subtitle.writeText("WEBVTT\n\n00:00:05.000 --> 00:00:35.000\nOwned test caption, first line\nSecond test caption line\n")
            verify(video, subtitle, ActivityInfo.SCREEN_ORIENTATION_PORTRAIT, Configuration.ORIENTATION_PORTRAIT, "portrait")
            verify(video, subtitle, ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE, Configuration.ORIENTATION_LANDSCAPE, "landscape")
        } finally {
            subtitle.delete(); video.delete(); source.delete()
        }
    }

    private fun verify(video: File, subtitle: File, rotation: Int, orientation: Int, suffix: String) {
        val activity = instrument.startActivitySync(Intent(app, PreviewTestActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)) as PreviewTestActivity
        val taps = AtomicInteger()
        val freshReads = AtomicInteger()
        val lastRuntime = java.util.concurrent.atomic.AtomicLong(-1L)
        try {
            instrument.runOnMainSync { activity.requestedOrientation = rotation }
            if (!waitFor { activity.resources.configuration.orientation == orientation }) {
                val actual = activity.resources.configuration
                fail("Own activity did not reach $suffix: orientation=${actual.orientation}, " +
                    "viewport=${actual.screenWidthDp}x${actual.screenHeightDp} dp")
            }
            val interval = RecurringEpisodeIntro(
                LocalEpisodeFingerprintKey("a".repeat(64), 2, 1, "b".repeat(64), OwnedOpeningEpisodeFixture.DurationMs),
                OwnedOpeningEpisodeFixture.StartMs, OwnedOpeningEpisodeFixture.EndMs,
            )
            val clip = LocalPlaybackTarget(tree = "owned-synthetic", documentId = "test-episode",
                uri = Uri.fromFile(video).toString(), label = "Owned test episode", positionMs = 8_000L,
                playWhenReady = false, sidecarSubtitles = listOf(LocalPlaybackSubtitle("test-caption", "test",
                    "Owned test caption", "text/vtt", Uri.fromFile(subtitle).toString(), "skip-en", "en")))
            val openingTarget = mutableStateOf(clip)
            val syntheticEdition = WatchEditionIdentity.fromDigest(ByteArray(32) { 0x33 })
            instrument.runOnMainSync {
                WindowCompat.setDecorFitsSystemWindows(activity.window, false)
                activity.setContent {
                    PlayerTheme {
                        val currentTarget = openingTarget.value
                        LocalPlayerScreen(target = currentTarget, lifecycle = activity.lifecycle, onCheckpoint = { _, _, _ -> },
                            onClose = { activity.finish() }, isFullScreen = true, onToggleFullScreen = {},
                            loadCachedOpening = { duration, confirm ->
                                lastRuntime.set(duration)
                                if (confirm) {
                                    // Simulate library revision changing under the first tap.
                                    if (taps.incrementAndGet() == 1) null else interval.takeIf { duration == it.key.durationMs }
                                } else {
                                    freshReads.incrementAndGet()
                                    interval.takeIf { currentTarget.preferenceEdition == syntheticEdition && duration == it.key.durationMs }
                                }
                            })
                    }
                }
            }
            val label = app.getString(R.string.player_skip_intro)
            fun labeledPill() = node { it.contentDescription?.toString() == label || it.text?.toString() == label }
            fun accessibleAction() = labeledPill()?.let { labelNode ->
                val labelBounds = Rect().also(labelNode::getBoundsInScreen)
                var candidate: AccessibilityNodeInfo? = labelNode
                repeat(3) {
                    val current = candidate ?: return@let null
                    val bounds = Rect().also(current::getBoundsInScreen)
                    if (bounds.width() <= labelBounds.width() + 48 && bounds.height() <= labelBounds.height() + 48 &&
                        current.isEnabled && current.actionList.contains(AccessibilityNodeInfo.AccessibilityAction.ACTION_CLICK)
                    ) return@let current
                    candidate = current.parent
                }
                null
            }
            assertTrue("The renderer must be ready before edition binding", waitFor { freshReads.get() >= 1 })
            assertNull("No opening before the edition is bound", labeledPill())
            instrument.runOnMainSync { openingTarget.value = clip.copy(preferenceEdition = syntheticEdition) }
            if (!waitFor { labeledPill() != null }) {
                capture("g03-opening-$suffix-missing")
                fail("Opening pill absent ($suffix): runtime=${lastRuntime.get()}, reads=${freshReads.get()}, " +
                    "position=${positionMs()}, window=${syntheticWindowSummary()}")
            }
            assertTrue("Edition binding refreshes the ready cache", freshReads.get() >= 2)
            assertEquals("Displaying the pill must never initiate a seek", 0, taps.get())
            assertTrue("Paused position stays at the requested 8 seconds", waitFor { positionMs() in 7_900f..8_100f })
            val bounds = Rect().also { checkNotNull(labeledPill()).getBoundsInScreen(it) }
            val timeline = Rect().also { checkNotNull(timeline()).getBoundsInScreen(it) }
            assertTrue("Pill must sit above the actual timeline in $suffix", bounds.bottom <= timeline.top)
            assertTrue("Caption viewport and opening pill do not overlap in $suffix", waitFor {
                val viewport = Rect()
                instrument.runOnMainSync {
                    val view = activity.findViewById<SubtitleView>(androidx.media3.ui.R.id.exo_subtitles)
                    if (view != null && view.isShown) {
                        val xy = IntArray(2); view.getLocationOnScreen(xy)
                        viewport.set(xy[0] + view.paddingLeft, xy[1] + view.paddingTop,
                            xy[0] + view.width - view.paddingRight, xy[1] + view.height - view.paddingBottom)
                    }
                }
                !viewport.isEmpty && !Rect.intersects(viewport, bounds)
            })
            capture("g03-opening-$suffix-before")
            val semanticBefore = accessibleAction() != null
            val beforeNodeChain = openingNodeChain(labeledPill())
            tapOpeningAt(bounds)
            assertTrue("A physical tap must invoke independent validation. UI: $beforeNodeChain",
                waitFor { taps.get() == 1 && labeledPill() != null })
            assertTrue("A rejected edition check must not move the playhead", positionMs() in 7_900f..8_100f)
            val action = accessibleAction()
            val performed = action?.performAction(AccessibilityNodeInfo.ACTION_CLICK) == true
            if (!performed) {
                // Still collect real-tap evidence, but never pass ambiguous accessibility.
                tapOpeningAt(Rect().also { checkNotNull(labeledPill()).getBoundsInScreen(it) })
            }
            assertTrue("Explicit verified tap seeks to the exact end", waitFor { taps.get() == 2 && positionMs() in 21_950f..22_050f })
            assertTrue("No second Skip Intro at or beyond the cutoff", waitFor { labeledPill() == null })
            assertTrue("Opening must also expose a labeled accessible action. UI: $beforeNodeChain",
                semanticBefore && performed)
            capture("g03-opening-$suffix-after")
        } finally { instrument.runOnMainSync { activity.finish() } }
    }

    private fun tapOpeningAt(bounds: Rect) {
        assertFalse("Opening control requires a real touch area", bounds.isEmpty)
        val whenDown = SystemClock.uptimeMillis()
        for (action in intArrayOf(android.view.MotionEvent.ACTION_DOWN, android.view.MotionEvent.ACTION_UP)) {
            val motion = android.view.MotionEvent.obtain(whenDown, SystemClock.uptimeMillis(), action,
                bounds.exactCenterX(), bounds.exactCenterY(), 0)
            try {
                motion.source = android.view.InputDevice.SOURCE_TOUCHSCREEN
                assertTrue("Inject owned player touch", automation.injectInputEvent(motion, true))
            } finally { motion.recycle() }
        }
    }

    private fun openingNodeChain(node: AccessibilityNodeInfo?): String {
        var ancestor = node
        return buildList {
            repeat(4) {
                val current = ancestor ?: return@repeat
                val bounds = Rect().also(current::getBoundsInScreen)
                add("${current.className} enabled=${current.isEnabled} clickable=${current.isClickable} " +
                    "bounds=$bounds actions=${current.actionList.map { it.id }} children=${current.childCount}")
                ancestor = current.parent
            }
        }.joinToString(" | ")
    }

    private fun timeline() = node {
        it.isVisibleToUser && it.contentDescription?.toString() == app.getString(R.string.player_position) && it.rangeInfo != null
    }
    private fun positionMs() = timeline()?.rangeInfo?.current ?: -1f

    private fun node(predicate: (AccessibilityNodeInfo) -> Boolean): AccessibilityNodeInfo? {
        val root = automation.rootInActiveWindow ?: return null
        val stack = ArrayDeque<AccessibilityNodeInfo>()
        stack.add(root)
        while (stack.isNotEmpty()) {
            val next = stack.removeLast()
            if (next.isVisibleToUser && predicate(next)) return next
            for (index in 0 until next.childCount) next.getChild(index)?.let(stack::add)
        }
        return null
    }

    private fun syntheticWindowSummary(): String {
        val root = automation.rootInActiveWindow ?: return "no active window"
        val ownPackage = app.packageName
        if (root.packageName?.toString() != ownPackage) return "not the owned app window"
        val queue = ArrayDeque<AccessibilityNodeInfo>()
        queue.add(root)
        val result = mutableListOf<String>()
        repeat(100) {
            val current = queue.removeFirstOrNull() ?: return result.joinToString(" | ")
            if (current.isVisibleToUser) {
                val text = listOfNotNull(current.text, current.contentDescription, current.stateDescription)
                    .joinToString(" ").take(80)
                if (text.isNotBlank()) result += "${current.className}:$text/click=${current.isClickable}"
            }
            for (index in 0 until current.childCount) current.getChild(index)?.let(queue::add)
        }
        return result.take(28).joinToString(" | ")
    }

    private fun waitFor(timeout: Long = 9_000L, condition: () -> Boolean): Boolean {
        val end = SystemClock.uptimeMillis() + timeout
        do {
            if (condition()) return true
            SystemClock.sleep(65)
        } while (SystemClock.uptimeMillis() < end)
        return false
    }
    private fun capture(name: String) {
        fun shell(command: String) {
            ParcelFileDescriptor.AutoCloseInputStream(automation.executeShellCommand(command)).use { it.readBytes() }
        }
        shell("mkdir -p /sdcard/Download/player-preview-screens")
        shell("screencap -p /sdcard/Download/player-preview-screens/$name.png")
    }
}
