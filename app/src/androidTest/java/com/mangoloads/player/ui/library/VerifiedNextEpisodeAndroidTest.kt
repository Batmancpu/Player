package com.mangoloads.player.ui.library

import android.content.Intent
import android.net.Uri
import android.os.SystemClock
import android.view.accessibility.AccessibilityNodeInfo
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import androidx.test.platform.app.InstrumentationRegistry
import com.mangoloads.player.R
import com.mangoloads.player.ui.glass.PlayerUiSettingsStore
import com.mangoloads.player.ui.player.LocalPlaybackTarget
import com.mangoloads.player.ui.player.LocalPlayerScreen
import com.mangoloads.player.ui.theme.PlayerTheme
import java.io.File
import java.util.concurrent.atomic.AtomicReference
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class VerifiedNextEpisodeAndroidTest {
    private val instrument get() = InstrumentationRegistry.getInstrumentation()
    private val context get() = instrument.targetContext

    @Test(timeout = 105_000)
    fun naturalEndingOffersTheNextEpisodeAndAutoplayCanBeCancelled() {
        val original = File.createTempFile("owned-next-source-", ".mp4", context.cacheDir)
        val episode = File.createTempFile("owned-next-episode-", ".mp4", context.cacheDir)
        val store = PlayerUiSettingsStore(context)
        val old = store.autoplayVerifiedEpisodes()
        try {
            instrument.context.assets.open("synthetic-video.mp4").use { input -> original.outputStream().use { input.copyTo(it) } }
            OwnedOpeningEpisodeFixture.write(original, episode, 1)
            runBlocking { assertTrue(store.saveAutoplayVerifiedEpisodes(false)) }
            exercise(episode, autoplay = false)
            runBlocking { assertTrue(store.saveAutoplayVerifiedEpisodes(true)) }
            exercise(episode, autoplay = true)
            exercise(episode, autoplay = true, cancelCountdown = false)
        } finally {
            runBlocking { store.saveAutoplayVerifiedEpisodes(old) }
            episode.delete()
            original.delete()
        }
    }

    private fun exercise(episode: File, autoplay: Boolean, cancelCountdown: Boolean = true) {
        val result = AtomicReference<String?>(null)
        val events = java.util.concurrent.ConcurrentLinkedQueue<String>()
        val activity = instrument.startActivitySync(Intent(context, PreviewTestActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)) as PreviewTestActivity
        val label = context.getString(R.string.player_next_episode)
        val cancel = context.getString(R.string.player_cancel_episode_countdown)
        try {
            instrument.runOnMainSync {
                WindowCompat.setDecorFitsSystemWindows(activity.window, false)
                activity.setContent {
                    PlayerTheme {
                        LocalPlayerScreen(
                            target = LocalPlaybackTarget("owned-next-test", "owned-current", Uri.fromFile(episode).toString(),
                                "Owned ending", positionMs = 66_000L, playWhenReady = true,
                                nextEpisodeDocumentId = "verified-next-edition"),
                            lifecycle = activity.lifecycle, onCheckpoint = { _, _, _ -> }, onClose = activity::finish,
                            onPlayAdjacentEpisode = result::set, isFullScreen = true, onToggleFullScreen = {},
                            loadVerifiedNextEpisode = { "verified-next-edition" },
                            nextEpisodeFixtureDiagnostic = { if (events.size < 60) events.add(it) },
                        )
                    }
                }
            }
            assertTrue("Active video surface with a natural tail still to play", waitFor {
                node(context.getString(R.string.player_video_surface)) != null
            })
            assertNull("No advance on initial composition", result.get())
            assertNull("Do not expose the contextual action before actual EOF", node(label))
            if (!waitFor(15_000L) { node(label) != null }) fail(
                "Verified natural end did not offer next (autoplay=$autoplay): " + events.joinToString(" | "),
            )
            assertNull("No immediate transition at EOF", result.get())
            if (autoplay) {
                if (!waitFor { action(cancel) != null }) fail(
                    "Opted-in countdown did not expose accessible Cancel: handoff=${result.get() != null}, " +
                        "labelVisible=${node(cancel) != null}; " + events.joinToString(" | "),
                )
                if (!cancelCountdown) {
                    assertTrue("An uninterrupted opt-in countdown opens only the verified episode", waitFor(9_000L) {
                        result.get() == "verified-next-edition"
                    })
                    return
                }
                assertTrue(checkNotNull(action(cancel)).performAction(AccessibilityNodeInfo.ACTION_CLICK))
                assertTrue("Countdown retires after cancel", waitFor { node(cancel) == null })
                SystemClock.sleep(6_200L)
                assertNull("Cancelled countdown must not advance or restart", result.get())
            } else {
                assertNull("Default-off mode offers no countdown", node(cancel))
            }
            assertTrue("Explicit action remains available after no countdown or cancellation", waitFor { action(label) != null })
            assertTrue(checkNotNull(action(label)).performAction(AccessibilityNodeInfo.ACTION_CLICK))
            assertTrue("Only the verified next edition is handed to playback", waitFor {
                result.get() == "verified-next-edition"
            })
        } finally { instrument.runOnMainSync { activity.finish() } }
    }

    private fun action(label: String): AccessibilityNodeInfo? {
        val anchor = node(label) ?: return null
        var current: AccessibilityNodeInfo? = anchor
        repeat(3) {
            val here = current ?: return null
            if (here.isEnabled && here.actionList.contains(AccessibilityNodeInfo.AccessibilityAction.ACTION_CLICK)) return here
            current = here.parent
        }
        return null
    }

    private fun node(label: String): AccessibilityNodeInfo? {
        val root = instrument.uiAutomation.rootInActiveWindow ?: return null
        if (root.packageName?.toString() != context.packageName) return null
        val pending = ArrayDeque<AccessibilityNodeInfo>()
        pending.add(root)
        while (pending.isNotEmpty()) {
            val node = pending.removeFirst()
            if (node.isVisibleToUser && (node.text?.toString() == label || node.contentDescription?.toString() == label)) return node
            for (i in 0 until node.childCount) node.getChild(i)?.let(pending::add)
        }
        return null
    }

    private fun waitFor(ms: Long = 6_000L, predicate: () -> Boolean): Boolean {
        val deadline = SystemClock.uptimeMillis() + ms
        do {
            if (predicate()) return true
            SystemClock.sleep(65)
        } while (SystemClock.uptimeMillis() < deadline)
        return false
    }
}
