package com.mangoloads.player.data.backup

import android.content.ContentValues
import android.content.Intent
import android.os.Bundle
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.os.SystemClock
import android.provider.MediaStore
import android.view.accessibility.AccessibilityNodeInfo
import androidx.activity.compose.setContent
import androidx.test.platform.app.InstrumentationRegistry
import com.mangoloads.player.MainActivity
import com.mangoloads.player.R
import com.mangoloads.player.ui.cinema.CinemaLibrary
import com.mangoloads.player.ui.glass.PlayerUiSettingsStore
import com.mangoloads.player.ui.library.DiscoveredLocalMedia
import com.mangoloads.player.ui.library.LocalCatalogue
import com.mangoloads.player.ui.library.LocalMediaKind
import com.mangoloads.player.ui.library.PreviewTestActivity
import com.mangoloads.player.ui.theme.PlayerTheme
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class PortableBackupSettingsAndroidTest {
    private val instrument = InstrumentationRegistry.getInstrumentation()
    private val app = instrument.targetContext
    private val automation get() = instrument.uiAutomation

    @Test(timeout = 25_000)
    fun productionLauncherMountsLibraryWhenNoRestoreIsPending() {
        // This class is run against the clean synthetic emulator, not an owner's library.
        assertFalse(runBlocking { PortableBackupRuntime.recovery(app).hasPendingRestore() })
        val activity = instrument.startActivitySync(
            Intent(app, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
        try {
            waitForText("Choose library folder")
            click(waitForText(app.getString(R.string.portable_backup_title)))
            waitForText(app.getString(R.string.portable_preview_action))
            click(waitForText(app.getString(R.string.portable_back_to_setup)))
            waitForText("Choose library folder")
        } finally {
            instrument.runOnMainSync { activity.finish() }
        }
    }

    @Test(timeout = 90_000)
    fun previewIsReadOnlyAndCaptionRestoreRequiresExplicitOptInAndApply() {
        val resolver = app.contentResolver
        val state = PlayerUiSettingsStore(app)
        val original = checkNotNull(state.portableCaptionSnapshot())
        val incoming = original.copy(delayMs = if (original.delayMs == 400) -400 else 400)
        val originalGrants = resolver.persistedUriPermissions.map { it.uri }.toSet()
        val key = "synthetic settings backup phrase".toCharArray()
        val bytes = try {
            PortableBackupBundleCodec.encrypt(PortableBackupBundle(incoming, emptyList()), key)
        } finally {
            key.fill(0.toChar())
        }
        val chosenName = "brr-settings-" + UUID.randomUUID().toString().take(9) + ".brrbackup"
        val fixture = checkNotNull(resolver.insert(
            MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY),
            ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, chosenName)
                put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/")
                put(MediaStore.Downloads.MIME_TYPE, "application/octet-stream")
                put(MediaStore.Downloads.IS_PENDING, 1)
            },
        ))
        var host: PreviewTestActivity? = null
        try {
            checkNotNull(resolver.openOutputStream(fixture, "w")).use { it.write(bytes) }
            assertEquals(1, resolver.update(fixture, ContentValues().apply {
                put(MediaStore.Downloads.IS_PENDING, 0)
            }, null, null))
            val act = instrument.startActivitySync(
                Intent(app, PreviewTestActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            ) as PreviewTestActivity
            host = act
            instrument.runOnMainSync {
                act.setContent {
                    PlayerTheme {
                        CinemaLibrary(
                            tree = "synthetic-backup-preview",
                            folderName = "Synthetic backup library",
                            titles = LocalCatalogue.build(listOf(
                                DiscoveredLocalMedia("synthetic-preview-title", "Synthetic.Film.2020.mp4", LocalMediaKind.VIDEO),
                            )),
                            onPlay = {},
                        )
                    }
                }
            }
            click(waitForText("Open settings"))
            waitForText("Library Settings")
            val previewAction = app.getString(R.string.portable_preview_action)
            click(scrollToText(previewAction))
            var chosen = waitForOrNull(3_500) { node ->
                node.text?.toString() == chosenName || node.contentDescription?.toString() == chosenName
            }
            if (chosen == null) {
                val drawer = find { it.contentDescription?.toString() == "Show roots" } ?:
                    find { it.contentDescription?.toString() == "Open navigation drawer" }
                drawer?.let(::click)
                find { it.text?.toString() == "Downloads" }?.let(::click)
                chosen = waitFor(9_000) { node ->
                    node.text?.toString() == chosenName || node.contentDescription?.toString() == chosenName
                }
            }
            val pickerNode = checkNotNull(chosen)
            assertTrue(pickerNode.packageName?.toString()?.endsWith(".documentsui") == true)
            click(pickerNode)
            val input = waitFor(8_000) { it.isEditable && it.isPassword }
            assertTrue(input.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, Bundle().apply {
                putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, "synthetic settings backup phrase")
            }))
            click(waitForText(app.getString(R.string.portable_preview_button)))
            waitForText(app.getString(R.string.portable_review_title))
            val confirm = app.getString(R.string.portable_apply)
            assertFalse(actionState(waitForText(confirm)).isEnabled)
            assertEquals("The validated preview must not apply captions", original, state.portableCaptionSnapshot())
            screenshot("portable-restore-review-before-opt-in")

            click(waitForText(app.getString(R.string.portable_include_captions, 1)))
            val confirmed = waitFor(6_000) {
                it.text?.toString() == confirm && actionState(it).isEnabled
            }
            screenshot("portable-restore-review-opted-in")
            click(confirmed)
            waitForText(app.getString(R.string.portable_restore_saved))
            assertEquals(incoming, state.portableCaptionSnapshot())
            assertFalse(runBlocking { PortableBackupRuntime.recovery(app).hasPendingRestore() })
            assertEquals(originalGrants, resolver.persistedUriPermissions.map { it.uri }.toSet())
            assertArrayEquals(bytes, checkNotNull(resolver.openInputStream(fixture)).use { it.readBytes() })
            screenshot("portable-restore-confirmed")
        } finally {
            try {
                if (state.portableCaptionSnapshot() != original) state.commitPortableCaptions(original)
                resolver.delete(fixture, null, null)
            } finally {
                host?.let { act -> instrument.runOnMainSync { act.finish() } }
            }
        }
    }

    private fun waitForText(value: String) = waitFor(10_000) {
        it.text?.toString() == value || it.contentDescription?.toString() == value
    }

    private fun scrollToText(value: String): AccessibilityNodeInfo {
        repeat(9) {
            find { it.text?.toString() == value }?.let { return it }
            val bounds = android.graphics.Rect()
            checkNotNull(automation.rootInActiveWindow).getBoundsInScreen(bounds)
            shell("input swipe ${bounds.centerX()} ${bounds.top + bounds.height() * 3 / 4} ${bounds.top + bounds.height() / 3} 460")
            SystemClock.sleep(200)
        }
        return waitForText(value)
    }

    private fun waitFor(timeout: Long, match: (AccessibilityNodeInfo) -> Boolean): AccessibilityNodeInfo =
        checkNotNull(waitForOrNull(timeout, match)) { "Expected accessibility node never appeared" }

    private fun waitForOrNull(timeout: Long, match: (AccessibilityNodeInfo) -> Boolean): AccessibilityNodeInfo? {
        val limit = SystemClock.uptimeMillis() + timeout
        while (SystemClock.uptimeMillis() < limit) {
            find(match)?.let { return it }
            SystemClock.sleep(120)
        }
        return null
    }

    private fun find(match: (AccessibilityNodeInfo) -> Boolean): AccessibilityNodeInfo? {
        fun visit(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
            if (node.isVisibleToUser && match(node)) return node
            for (i in 0 until node.childCount) node.getChild(i)?.let(::visit)?.let { return it }
            return null
        }
        return automation.rootInActiveWindow?.let(::visit)
    }

    private fun actionState(node: AccessibilityNodeInfo) =
        generateSequence(node) { it.parent }.firstOrNull {
            !it.isEnabled || it.isClickable || it.className?.toString() == "android.widget.Button"
        } ?: node

    private fun clickTarget(node: AccessibilityNodeInfo) =
        generateSequence(node) { it.parent }.firstOrNull { it.isClickable } ?: node

    private fun click(node: AccessibilityNodeInfo) {
        assertTrue(clickTarget(node).performAction(AccessibilityNodeInfo.ACTION_CLICK))
    }

    private fun screenshot(label: String) {
        shell("mkdir -p /sdcard/Download/player-preview-screens")
        shell("screencap -p /sdcard/Download/player-preview-screens/$label.png")
    }

    private fun shell(command: String) =
        ParcelFileDescriptor.AutoCloseInputStream(automation.executeShellCommand(command)).use { it.readBytes() }
}
