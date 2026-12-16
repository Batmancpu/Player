package com.mangoloads.player.ui.replay

import android.content.Intent
import android.graphics.Rect
import android.graphics.Bitmap
import androidx.test.platform.io.PlatformTestStorageRegistry
import android.os.SystemClock
import android.view.InputDevice
import android.view.MotionEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.activity.compose.setContent
import androidx.test.platform.app.InstrumentationRegistry
import com.mangoloads.player.data.backup.PortableBackupRuntime
import com.mangoloads.player.ui.cinema.CinemaLibrary
import com.mangoloads.player.ui.library.PreviewTestActivity
import com.mangoloads.player.ui.library.ReplayCatalogueFacts
import com.mangoloads.player.ui.library.RevisionBoundMovieWatchMetadata
import com.mangoloads.player.ui.library.WatchMatchEvidence
import com.mangoloads.player.ui.library.WatchPublicIdentity
import com.mangoloads.player.ui.library.WatchPublicMatch
import com.mangoloads.player.ui.player.WatchArchiveCheckpoint
import com.mangoloads.player.ui.player.WatchEditionIdentity
import com.mangoloads.player.ui.player.WatchSessionArchive
import com.mangoloads.player.ui.theme.PlayerTheme
import java.io.File
import java.time.Instant
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Test

class ReplayScreenAndroidTest {
    @Test(timeout = 85_000)
    fun opensReplayFromTheRealLibraryProfileAndCanChangePeriodAndTurnAStoryPage() {
        val instrument = InstrumentationRegistry.getInstrumentation()
        val auto = instrument.uiAutomation
        val app = instrument.targetContext
        val session = UUID.randomUUID()
        val owned = File(app.noBackupFilesDir, "watch-history-v1/$session.checkpoint")
        val public = checkNotNull(WatchPublicIdentity.fromMatch("tt78787870", false))
        val edition = WatchEditionIdentity.fromDigest(ByteArray(WatchEditionIdentity.BYTE_COUNT) { 12 })
        val movie = RevisionBoundMovieWatchMetadata(WatchPublicMatch(public, WatchMatchEvidence.USER_CONFIRMED), null, null, null)
        val facts = checkNotNull(ReplayCatalogueFacts.fromVerifiedCatalogue(title = "Owned Midnight Film",
            releaseYear = 2021, genres = listOf("Mystery"), actors = listOf("Owned Actor")))
        var host: PreviewTestActivity? = null

        fun find(predicate: (AccessibilityNodeInfo) -> Boolean): AccessibilityNodeInfo? {
            fun visit(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
                if (node.isVisibleToUser && predicate(node)) return node
                for (i in 0 until node.childCount) node.getChild(i)?.let(::visit)?.let { return it }
                return null
            }
            return auto.rootInActiveWindow?.let(::visit)
        }

        fun label(text: String): AccessibilityNodeInfo? = find {
            it.text?.toString() == text || it.contentDescription?.toString() == text
        }

        fun waitFor(text: String, stableSamples: Int = 2): AccessibilityNodeInfo {
            val end = SystemClock.uptimeMillis() + 9_000L
            var previous: Rect? = null
            var stable = 0
            do {
                val item = label(text)
                if (item != null) {
                    val area = Rect().also(item::getBoundsInScreen)
                    stable = if (!area.isEmpty && area == previous) stable + 1 else 1
                    if (!area.isEmpty && stable >= stableSamples) return item
                    previous = area
                } else {
                    previous = null
                    stable = 0
                }
                SystemClock.sleep(85L)
            } while (SystemClock.uptimeMillis() < end)
            throw AssertionError("The real Replay journey did not show: $text")
        }

        fun touch(text: String) {
            // A rapidly scrolling list can consume the first down event to stop its fling.
            // Use the actual clickable ancestor after several consistent layouts.
            val content = waitFor(text, stableSamples = 5)
            val button = generateSequence(content) { it.parent }.firstOrNull { it.isClickable } ?: content
            val area = Rect().also(button::getBoundsInScreen)
            check(!area.isEmpty) { "The visible button has no touch target: $text" }
            val down = SystemClock.uptimeMillis()
            for (event in intArrayOf(MotionEvent.ACTION_DOWN, MotionEvent.ACTION_UP)) {
                val input = MotionEvent.obtain(down, SystemClock.uptimeMillis(), event,
                    area.exactCenterX(), area.exactCenterY(), 0)
                input.source = InputDevice.SOURCE_TOUCHSCREEN
                try {
                    assertTrue("Deliver real touchscreen action to $text", auto.injectInputEvent(input, true))
                } finally {
                    input.recycle()
                }
            }
        }

        fun scrollTo(text: String, forward: Boolean) {
            val window = Rect().also(checkNotNull(auto.rootInActiveWindow)::getBoundsInScreen)
            check(window.width() > 100 && window.height() > 200)
            val x = window.exactCenterX()
            val start = window.top + window.height() * if (forward) .77f else .31f
            val end = window.top + window.height() * if (forward) .31f else .77f
            repeat(10) {
                if (label(text) != null) { waitFor(text); return }
                val time = SystemClock.uptimeMillis()
                for (i in 0..15) {
                    val action = when (i) {
                        0 -> MotionEvent.ACTION_DOWN
                        15 -> MotionEvent.ACTION_UP
                        else -> MotionEvent.ACTION_MOVE
                    }
                    val event = MotionEvent.obtain(time, SystemClock.uptimeMillis(), action, x,
                        start + (end - start) * i / 15f, 0)
                    event.source = InputDevice.SOURCE_TOUCHSCREEN
                    try { assertTrue("Swipe the Replay summary", auto.injectInputEvent(event, true)) }
                    finally { event.recycle() }
                    SystemClock.sleep(20L)
                }
                SystemClock.sleep(400L)
            }
            waitFor(text)
        }

        fun capture(phase: String) {
            val frame = checkNotNull(auto.takeScreenshot()) { "No Replay screenshot for $phase" }
            try {
                PlatformTestStorageRegistry.getInstance().openOutputFile("i03-replay-$phase.png").use { out ->
                    check(frame.compress(Bitmap.CompressFormat.PNG, 100, out))
                }
            } finally {
                frame.recycle()
            }
        }

        try {
            runBlocking {
                PortableBackupRuntime.recovery(app).withSettledStores {
                    WatchSessionArchive.checkpoint(app, session,
                        WatchArchiveCheckpoint(720_000L, true, edition, true, movie, Instant.now().toEpochMilli(),
                            catalogue = facts))
                }
            }
            val summary = runBlocking { readLocalReplay(app, ReplayPeriod.ALL_TIME) }
            assertTrue(summary.history.any { it.title == public && it.playedMs == 720_000L && it.completed })
            val activity = instrument.startActivitySync(Intent(app, PreviewTestActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)) as PreviewTestActivity
            host = activity
            instrument.runOnMainSync {
                activity.setContent {
                    PlayerTheme {
                        CinemaLibrary(tree = "owned-test-catalogue", folderName = "Owned fixture library",
                            titles = emptyList(), onPlay = {})
                    }
                }
            }
            touch("Open profile")
            touch("Account Settings")
            touch("Open Replay")
            waitFor("Replay")
            touch("This year")
            touch("All time")
            waitFor("Actual time watched")
            capture("summary")
            scrollTo("Owned Midnight Film", forward = true)
            capture("history")
            scrollTo("Open your story", forward = false)
            capture("before-story")
            touch("Open your story")
            waitFor("Close story")
            touch("Next")
            waitFor("${summary.completedSessions} finished")
            capture("story")
            touch("Close story")
            waitFor("Actual time watched")
            touch("Back")
            waitFor("Library Settings")
        } catch (failure: Throwable) {
            runCatching { capture("failure") }
            throw failure
        } finally {
            try {
                host?.let { activity -> instrument.runOnMainSync { activity.setContent {}; activity.finish() } }
            } finally {
                owned.delete()
            }
        }
    }
}
