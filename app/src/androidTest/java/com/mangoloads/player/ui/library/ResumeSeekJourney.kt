package com.mangoloads.player.ui.library

import android.os.Bundle
import android.os.ParcelFileDescriptor
import android.os.SystemClock
import android.view.accessibility.AccessibilityNodeInfo
import androidx.activity.compose.setContent
import androidx.compose.runtime.key
import androidx.lifecycle.lifecycleScope
import androidx.test.platform.app.InstrumentationRegistry
import com.mangoloads.player.R
import com.mangoloads.player.ui.player.LocalPlaybackTarget
import com.mangoloads.player.ui.player.LocalPlayerScreen
import com.mangoloads.player.ui.player.ResumePositions
import com.mangoloads.player.ui.theme.PlayerTheme
import java.util.Collections
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue

/** Real production player with the fixture's already-selected, read-only SAF source. */
internal suspend fun verifySeekExitAndReopen(activity: PreviewTestActivity, target: LocalPlaybackTarget) {
    val instrument = InstrumentationRegistry.getInstrumentation()
    val app = instrument.targetContext
    val automation = instrument.uiAutomation
    val timelineLabel = app.getString(R.string.player_position)
    val backLabel = app.getString(R.string.player_back)
    val closes = AtomicInteger()
    val opens = AtomicInteger()
    val writes = Collections.synchronizedList(mutableListOf<Job>())
    fun launchPlayer(position: Long) {
        val session = opens.incrementAndGet()
        instrument.runOnMainSync {
            activity.setContent {
                PlayerTheme {
                    // Back and reopen use different production playback instances even
                    // when the host coalesces the intervening empty composition.
                    key(session) {
                        LocalPlayerScreen(
                            target.copy(positionMs = position, playWhenReady = false, sessionId = session.toLong()),
                            lifecycle = activity.lifecycle,
                            onCheckpoint = { saved, _, duration ->
                                writes.add(activity.lifecycleScope.launch { ResumePositions.save(app, target, saved, duration) })
                            },
                            onClose = {
                                activity.setContent {}
                                closes.incrementAndGet()
                            },
                            isFullScreen = false,
                            onToggleFullScreen = {},
                        )
                    }
                }
            }
        }
    }

    fun shell(command: String) {
        ParcelFileDescriptor.AutoCloseInputStream(automation.executeShellCommand(command)).use { it.readBytes() }
    }
    fun waitNode(label: String, predicate: (AccessibilityNodeInfo) -> Boolean): AccessibilityNodeInfo {
        val deadline = SystemClock.uptimeMillis() + 10_000L
        fun search(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
            if (node.isVisibleToUser && node.isEnabled && predicate(node)) return node
            for (i in 0 until node.childCount) {
                node.getChild(i)?.let(::search)?.let { return it }
            }
            return null
        }
        while (SystemClock.uptimeMillis() < deadline) {
            automation.rootInActiveWindow?.let(::search)?.let { return it }
            SystemClock.sleep(150)
        }
        shell("mkdir -p /sdcard/Download/player-preview-screens")
        shell("screencap -p /sdcard/Download/player-preview-screens/resume-seek-journey-failure.png")
        error("Real playback UI did not expose $label")
    }
    fun timeline(position: Long): AccessibilityNodeInfo =
        waitNode("paused timeline at the expected checkpoint") { node ->
            val range = node.rangeInfo
            node.contentDescription?.toString() == timelineLabel && range != null &&
                range.max >= 3_800f && range.current in (position - 160).toFloat()..(position + 160).toFloat()
        }
    suspend fun leavePlayer() {
        val previousCloses = closes.get()
        val back = waitNode("Back to library") { it.contentDescription?.toString() == backLabel }
        val control = generateSequence(back) { it.parent }.firstOrNull { it.isClickable && it.isEnabled }
        assertTrue("The real player Back action must exit", control?.performAction(AccessibilityNodeInfo.ACTION_CLICK) == true)
        withTimeout(5_000L) {
            while (closes.get() == previousCloses) delay(50)
            synchronized(writes) { writes.toList().also { writes.clear() } }.forEach { it.join() }
        }
    }

    val previous = ResumePositions.load(app, target.tree, target.documentId)
    assertTrue("Fixture must begin with its blue checkpoint", previous in 2_500L..3_100L)
    launchPlayer(previous)
    val slider = timeline(previous)
    val seekTo = 900L
    val args = Bundle().apply {
        putFloat(AccessibilityNodeInfo.ACTION_ARGUMENT_PROGRESS_VALUE, seekTo.toFloat())
    }
    assertTrue("The actual playback slider must accept a seek",
        slider.performAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SET_PROGRESS.id, args))
    timeline(seekTo)
    leavePlayer()
    val persisted = withTimeout(6_000L) {
        var result = ResumePositions.load(app, target.tree, target.documentId)
        while (result !in 740L..1_060L) {
            delay(100)
            result = ResumePositions.load(app, target.tree, target.documentId)
        }
        result
    }
    launchPlayer(persisted)
    val reopened = timeline(persisted)
    assertEquals(persisted.toFloat(), reopened.rangeInfo.current, 160f)
    shell("mkdir -p /sdcard/Download/player-preview-screens")
    shell("screencap -p /sdcard/Download/player-preview-screens/resume-seek-reopened-player.png")
    leavePlayer()
}
