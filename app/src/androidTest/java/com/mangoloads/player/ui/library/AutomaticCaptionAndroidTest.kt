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
import com.mangoloads.player.ui.player.LocalPlaybackSubtitle
import com.mangoloads.player.ui.player.LocalPlaybackTarget
import com.mangoloads.player.ui.player.LocalPlayerScreen
import com.mangoloads.player.ui.theme.PlayerTheme
import java.io.File
import java.security.MessageDigest
import java.util.concurrent.atomic.AtomicInteger
import org.junit.Assert.*
import org.junit.Test

class AutomaticCaptionAndroidTest {
    @Test(timeout = 60_000)
    fun fullEnglishDialogueRendersAndExplicitOffSurvivesWithoutReplacingTheVideo() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val app = instrumentation.targetContext
        val automation = instrumentation.uiAutomation
        val fixture = File.createTempFile("owned-full-caption-", ".mp4", app.cacheDir)
        instrumentation.context.assets.open("synthetic-video.mp4").use { input ->
            fixture.outputStream().use { output -> input.copyTo(output) }
        }
        fun digest() = MessageDigest.getInstance("SHA-256").digest(fixture.readBytes())
        val original = digest()
        val preferences = SharedPreferencesSnapshot(
            app.getSharedPreferences(PlayerUiSettingsStore.PREFERENCES_NAME, Context.MODE_PRIVATE),
        )
        preferences.clearForTest()
        val sign = "Owned sign only"
        val full = "Owned full English dialogue"
        val contents = "1\n00:00:00,100 --> 00:00:03,900\n$sign\n"
        val ass = """
            [Script Info]
            ScriptType: v4.00+
            PlayResX: 320
            PlayResY: 180

            [V4+ Styles]
            Format: Name, Fontname, Fontsize, PrimaryColour, SecondaryColour, OutlineColour, BackColour, Bold, Italic, Underline, StrikeOut, ScaleX, ScaleY, Spacing, Angle, BorderStyle, Outline, Shadow, Alignment, MarginL, MarginR, MarginV, Encoding
            Style: Default,Arial,14,&H00FFFFFF,&H000000FF,&H00000000,&H60000000,0,0,0,0,100,100,0,0,1,1,0,2,4,4,8,1

            [Events]
            Format: Layer, Start, End, Style, Name, MarginL, MarginR, MarginV, Effect, Text
            Dialogue: 0,0:00:00.10,0:00:03.90,Default,,0,0,0,,$full
        """.trimIndent()
        SyntheticSafProvider.reset()
        SyntheticSafProvider.playbackFile = fixture
        SyntheticSafProvider.subtitleContents = contents.toByteArray()
        SyntheticSafProvider.subtitleAssContents = ass.toByteArray()
        var activity: PreviewTestActivity? = null

        fun activate(label: String) {
            fun find(node: AccessibilityNodeInfo?): AccessibilityNodeInfo? {
                node ?: return null
                if (node.isVisibleToUser &&
                    (node.text?.toString() == label || node.contentDescription?.toString() == label)) return node
                for (i in 0 until node.childCount) find(node.getChild(i))?.let { return it }
                return null
            }
            val until = SystemClock.uptimeMillis() + 6_000L
            while (SystemClock.uptimeMillis() < until) {
                val node = find(automation.rootInActiveWindow)
                if (node != null && generateSequence(node) { it.parent }.take(5).any {
                    it.isClickable && it.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                }) return
                SystemClock.sleep(50)
            }
            error("Unable to activate owned-fixture control: $label")
        }

        try {
            val opened = instrumentation.startActivitySync(Intent(app, PreviewTestActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)) as PreviewTestActivity
            activity = opened
            val transitions = AtomicInteger()
            val target = LocalPlaybackTarget("owned-subtitle-default-tree", fixture.name,
                "content://com.mangoloads.player.synthetic/video", "Owned subtitle defaults", positionMs = 500L,
                playWhenReady = false, sidecarSubtitles = listOf(
                    LocalPlaybackSubtitle("sign", "owner", "English Forced", "application/x-subrip",
                        "content://com.mangoloads.player.synthetic/subtitle", language = "en"),
                    LocalPlaybackSubtitle("full", "owner", "Owned full English", "text/x-ssa",
                        "content://com.mangoloads.player.synthetic/subtitle-ass", language = "en"),
                ))
            fun native(): Player? {
                val subtitle = opened.findViewById<View>(androidx.media3.ui.R.id.exo_subtitles)
                return generateSequence(subtitle) { it.parent as? View }.filterIsInstance<PlayerView>().firstOrNull()?.player
            }
            fun awaitPlayer(why: String, matches: (Player) -> Boolean): Player {
                var found: Player? = null
                val until = SystemClock.uptimeMillis() + 7_000L
                while (found == null && SystemClock.uptimeMillis() < until) {
                    instrumentation.runOnMainSync { found = native()?.takeIf(matches) }
                    if (found == null) SystemClock.sleep(50)
                }
                return checkNotNull(found) { why }
            }
            instrumentation.runOnMainSync {
                opened.setContent {
                    PlayerTheme {
                        LocalPlayerScreen(target, opened.lifecycle, onCheckpoint = { _, _, _ -> }, onClose = {},
                            isFullScreen = false, onToggleFullScreen = {})
                    }
                }
            }
            fun selectedLabel(player: Player) = player.currentTracks.groups.filter { it.type == C.TRACK_TYPE_TEXT }
                .flatMap { group -> (0 until group.length).filter(group::isTrackSelected).map { group.getTrackFormat(it).label } }
                .singleOrNull()
            val player = awaitPlayer("The ready player should choose full English over signs-only English") {
                it.playbackState == Player.STATE_READY && selectedLabel(it) == "Owned full English"
            }
            instrumentation.runOnMainSync {
                player.addListener(object : Player.Listener {
                    override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) { transitions.incrementAndGet() }
                })
                player.seekTo(750L)
                player.play()
            }
            var cueRetries = 0
            awaitPlayer("The owned full ASS must draw a bitmap cue in the real renderer") { candidate ->
                val hasBitmap = candidate.currentCues.cues.any { cue ->
                    cue.bitmap?.let { it.width > 1 && it.height > 1 } == true
                }
                // A slow emulator can pass the short cue window before the test samples it.
                if (!hasBitmap && candidate.currentPosition > 2600L && cueRetries < 2) {
                    cueRetries++
                    candidate.seekTo(750L)
                }
                (selectedLabel(candidate) == "Owned full English" && hasBitmap).also {
                    if (it) candidate.pause()
                }
            }
            fun shell(command: String) {
                ParcelFileDescriptor.AutoCloseInputStream(automation.executeShellCommand(command)).use { it.readBytes() }
            }
            shell("mkdir -p /sdcard/Download/player-preview-screens")
            shell("screencap -p /sdcard/Download/player-preview-screens/e04-automatic-full-dialogue.png")
            activate("Playback options")
            activate("Subtitles")
            activate("Subtitles off")
            assertSame(player, awaitPlayer("Explicit Off must clear the active ASS cue") {
                C.TRACK_TYPE_TEXT in it.trackSelectionParameters.disabledTrackTypes && it.currentCues.cues.isEmpty()
            })
            assertEquals(0, transitions.get())
            assertArrayEquals(original, digest())
        } finally {
            activity?.let { launched -> instrumentation.runOnMainSync { launched.finish() } }
            SyntheticSafProvider.reset()
            preferences.restore()
            fixture.delete()
        }
    }
}
