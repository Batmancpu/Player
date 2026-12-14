package com.mangoloads.player.ui.library

import android.content.Context
import android.content.Intent
import android.os.ParcelFileDescriptor
import android.os.SystemClock
import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import androidx.activity.compose.setContent
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.ui.PlayerView
import androidx.test.platform.app.InstrumentationRegistry
import com.mangoloads.player.ui.glass.PlayerUiSettingsStore
import com.mangoloads.player.ui.player.LocalPlaybackTarget
import com.mangoloads.player.ui.player.LocalPlayerScreen
import com.mangoloads.player.ui.player.WatchEditionIdentity
import com.mangoloads.player.ui.theme.PlayerTheme
import java.io.File
import java.security.MessageDigest
import java.util.concurrent.atomic.AtomicInteger
import org.junit.Assert.*
import org.junit.Test

class AutomaticAudioAndroidTest {
    @Test(timeout = 65_000) fun completeEnglishBeatsCommentaryButTheExplicitChoiceWinsUntilAutomaticReturns() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val app = instrumentation.targetContext
        val automation = instrumentation.uiAutomation
        val fixture = File.createTempFile("owned-audio-role-", ".mkv", app.cacheDir)
        instrumentation.context.assets.open("synthetic-audio-role.mkv").use { input ->
            fixture.outputStream().use { output -> input.copyTo(output) }
        }
        fun digest() = MessageDigest.getInstance("SHA-256").digest(fixture.readBytes())
        val original = digest()
        val preferences = SharedPreferencesSnapshot(app.getSharedPreferences(PlayerUiSettingsStore.PREFERENCES_NAME, Context.MODE_PRIVATE))
        preferences.clearForTest()
        SyntheticSafProvider.reset()
        SyntheticSafProvider.playbackFile = fixture
        var activity: PreviewTestActivity? = null

        fun awaitNode(label: String, prefix: Boolean = false): AccessibilityNodeInfo {
            fun find(node: AccessibilityNodeInfo?): AccessibilityNodeInfo? {
                node ?: return null
                val values = listOfNotNull(node.text?.toString(), node.contentDescription?.toString())
                if (node.isVisibleToUser && values.any { if (prefix) it.startsWith(label) else it == label }) return node
                for (i in 0 until node.childCount) find(node.getChild(i))?.let { return it }
                return null
            }
            val end = SystemClock.uptimeMillis() + 8_000
            while (SystemClock.uptimeMillis() < end) {
                find(automation.rootInActiveWindow)?.let { return it }
                SystemClock.sleep(60)
            }
            error("Expected visible owned-fixture control: $label")
        }

        fun isSelected(node: AccessibilityNodeInfo): Boolean =
            node.isSelected || (node.isCheckable && node.isChecked) ||
                node.stateDescription?.toString() == app.getString(com.mangoloads.player.R.string.nav_item_selected)

        fun activate(label: String, prefix: Boolean = false) {
            val node = awaitNode(label, prefix)
            assertTrue("Control is actionable: $label", generateSequence(node) { it.parent }.take(5).any {
                it.isClickable && it.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            })
        }

        try {
            val launched = instrumentation.startActivitySync(
                Intent(app, PreviewTestActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK),
            ) as PreviewTestActivity
            activity = launched
            val markers = AtomicInteger(0)
            fun native(): Player? {
                val subtitle = launched.findViewById<View>(androidx.media3.ui.R.id.exo_subtitles)
                return generateSequence(subtitle) { it.parent as? View }.filterIsInstance<PlayerView>().firstOrNull()?.player
            }
            fun waitForTrack(expected: String): Player {
                var last: String? = null
                var successful: Player? = null
                val limit = SystemClock.uptimeMillis() + 8_000L
                while (SystemClock.uptimeMillis() < limit && successful == null) {
                    instrumentation.runOnMainSync {
                        val player = native() ?: return@runOnMainSync
                        val chosen = player.currentTracks.groups.filter { it.type == C.TRACK_TYPE_AUDIO }
                            .flatMap { group -> (0 until group.length).filter(group::isTrackSelected).map { group.getTrackFormat(it).label } }
                        last = chosen.singleOrNull()
                        if (last == expected && player.playbackState == Player.STATE_READY) successful = player
                    }
                    if (successful == null) SystemClock.sleep(60)
                }
                assertEquals("Actual decoder track", expected, last)
                return checkNotNull(successful) { "Owned player did not become ready" }
            }
            instrumentation.runOnMainSync {
                launched.setContent {
                    PlayerTheme {
                        LocalPlayerScreen(
                            LocalPlaybackTarget(
                                "owned-audio-role-tree", fixture.name,
                                "content://com.mangoloads.player.synthetic/video", "Owned audio choices",
                                positionMs = 1_000L, playWhenReady = false,
                                preferenceEdition = WatchEditionIdentity.fromDigest(ByteArray(32) { 17 }),
                            ),
                            launched.lifecycle, onCheckpoint = { _, _, _ -> }, onClose = {},
                            isFullScreen = false, onToggleFullScreen = {},
                        )
                    }
                }
            }
            val player = waitForTrack("English Main Track")
            instrumentation.runOnMainSync {
                player.addListener(object : Player.Listener {
                    override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                        markers.incrementAndGet()
                    }
                })
            }
            fun openAudio() { activate("Playback options"); activate("Audio") }
            openAudio()
            assertTrue("Automatic default remains the selected radio", isSelected(awaitNode("Automatic")))
            val commentary = awaitNode("Director Commentary", prefix = true)
            assertFalse(isSelected(commentary))
            fun shell(command: String) {
                ParcelFileDescriptor.AutoCloseInputStream(automation.executeShellCommand(command)).use { it.readBytes() }
            }
            shell("mkdir -p /sdcard/Download/player-preview-screens")
            shell("screencap -p /sdcard/Download/player-preview-screens/e04-native-audio-automatic.png")
            activate("Director Commentary", prefix = true)
            assertSame(player, waitForTrack("Director Commentary"))
            openAudio()
            assertTrue(isSelected(awaitNode("Director Commentary", prefix = true)))
            activate("Automatic")
            assertSame(player, waitForTrack("English Main Track"))
            assertEquals("Track choice must not replace the media item", 0, markers.get())
            instrumentation.runOnMainSync {
                assertEquals(1_000.0, player.currentPosition.toDouble(), 200.0)
                assertFalse(player.playWhenReady)
            }
            assertArrayEquals(original, digest())
        } finally {
            activity?.let { launched -> instrumentation.runOnMainSync { launched.finish() } }
            SyntheticSafProvider.reset()
            preferences.restore()
            fixture.delete()
        }
    }
}
