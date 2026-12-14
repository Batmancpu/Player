package com.mangoloads.player.ui.library

import android.content.Intent
import android.net.Uri
import android.os.SystemClock
import android.view.accessibility.AccessibilityNodeInfo
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import androidx.test.platform.app.InstrumentationRegistry
import com.mangoloads.player.R
import com.mangoloads.player.ui.player.LocalPlaybackTarget
import com.mangoloads.player.ui.player.LocalPlayerScreen
import com.mangoloads.player.ui.theme.PlayerTheme
import java.io.File
import org.junit.Assert.*
import org.junit.Test

class EmbeddedChaptersAndroidTest {
    private val instrument get() = InstrumentationRegistry.getInstrumentation()
    private val app get() = instrument.targetContext

    @Test(timeout = 90_000)
    fun localPlayerNavigatesOnlyRealEmbeddedChapters() {
        val input = File.createTempFile("owned-chapter-input-", ".mp4", app.cacheDir)
        val plain = File.createTempFile("owned-chapter-none-", ".mp4", app.cacheDir)
        val withChapters = File.createTempFile("owned-chapter-mp4-", ".mp4", app.cacheDir)
        try {
            instrument.context.assets.open("synthetic-video.mp4").use { source -> input.outputStream().use { source.copyTo(it) } }
            OwnedOpeningEpisodeFixture.write(input, plain, 1)
            writeOwnedChapterFixture(plain, withChapters)
            journey(plain, false)
            journey(withChapters, true)
        } finally {
            withChapters.delete(); plain.delete(); input.delete()
        }
    }

    private fun journey(file: File, embedded: Boolean) {
        val activity = instrument.startActivitySync(Intent(app, PreviewTestActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)) as PreviewTestActivity
        try {
            instrument.runOnMainSync {
                WindowCompat.setDecorFitsSystemWindows(activity.window, false)
                activity.setContent {
                    PlayerTheme {
                        LocalPlayerScreen(LocalPlaybackTarget("owned-chapter-test", "owned-video", Uri.fromFile(file).toString(),
                            "Owned chapter test", positionMs = 4_000L, playWhenReady = false),
                            activity.lifecycle, onCheckpoint = { _, _, _ -> }, onClose = activity::finish,
                            isFullScreen = true, onToggleFullScreen = {})
                    }
                }
            }
            assertTrue("Actual local playback is open at 4 s", waitFor { position() in 3950f..4050f })
            assertTrue("Open actual playback options", waitFor { click("Playback options") })
            assertTrue("Actual menu opened", waitFor { find { it.text?.toString() == "Playback options" } != null })
            val chapters = app.getString(R.string.player_embedded_chapters)
            if (!embedded) {
                assertNull("Chapterless synthetic movie must not offer Chapters", labeled(chapters))
                return
            }
            assertTrue("Actual embedded metadata creates a Chapters entry", waitFor { click(chapters) })
            // Accessibility clicks dispatch asynchronously; the menu heading and rows
            // must be observed in the new composition, not in the departing More page.
            assertTrue("The actual Chapters submenu must open", waitFor { labeled(chapters) != null &&
                find { it.text?.toString() == chapters && !it.isClickable } != null })
            if (!waitFor { labeled("Owned opening") != null }) {
                fail("The authored first chapter is absent from the settled menu: " + labelsInOwnedWindow())
            }
            assertTrue("Tap the embedded 11 s chapter", waitFor { click("Owned second chapter") })
            assertTrue("The real transport seeks to the embedded absolute position", waitFor { position() in 10_950f..11_050f })
        } finally { instrument.runOnMainSync { activity.finish() } }
    }

    private fun position() = find {
        it.contentDescription?.toString() == app.getString(R.string.player_position) && it.rangeInfo != null
    }?.rangeInfo?.current ?: -1f

    private fun labeled(label: String) = find {
        it.text?.toString() == label || it.contentDescription?.toString() == label
    }

    private fun click(label: String): Boolean {
        val node = labeled(label) ?: return false
        var current: AccessibilityNodeInfo? = node
        repeat(3) {
            val here = current ?: return false
            if (here.isEnabled && here.isClickable && here.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return true
            current = here.parent
        }
        return false
    }

    private fun find(predicate: (AccessibilityNodeInfo) -> Boolean): AccessibilityNodeInfo? {
        val root = instrument.uiAutomation.rootInActiveWindow ?: return null
        val nodes = ArrayDeque<AccessibilityNodeInfo>()
        nodes.add(root)
        while (nodes.isNotEmpty()) {
            val next = nodes.removeFirst()
            if (next.isVisibleToUser && predicate(next)) return next
            for (i in 0 until next.childCount) next.getChild(i)?.let(nodes::add)
        }
        return null
    }

    private fun labelsInOwnedWindow(): String {
        val root = instrument.uiAutomation.rootInActiveWindow ?: return "no window"
        if (root.packageName?.toString() != app.packageName) return "different window"
        val stack = ArrayDeque<AccessibilityNodeInfo>()
        stack.add(root)
        val labels = mutableListOf<String>()
        repeat(80) {
            val node = stack.removeFirstOrNull() ?: return labels.joinToString(" | ")
            if (node.isVisibleToUser) {
                val text = (node.text ?: node.contentDescription)?.toString()?.take(80)
                if (!text.isNullOrBlank()) labels += text
            }
            for (i in 0 until node.childCount) node.getChild(i)?.let(stack::add)
        }
        return labels.joinToString(" | ")
    }

    private fun waitFor(met: () -> Boolean): Boolean {
        val end = SystemClock.uptimeMillis() + 10_000L
        do {
            if (met()) return true
            SystemClock.sleep(70L)
        } while (SystemClock.uptimeMillis() < end)
        return false
    }
}
