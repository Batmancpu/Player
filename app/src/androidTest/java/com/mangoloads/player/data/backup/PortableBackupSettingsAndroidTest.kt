package com.mangoloads.player.data.backup

import android.content.ContentValues
import android.content.Intent
import android.os.Bundle
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.os.SystemClock
import android.provider.MediaStore
import android.view.InputDevice
import android.view.MotionEvent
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
import java.io.File
import com.mangoloads.player.ui.library.WatchPublicIdentity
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

    @Test(timeout = 150_000)
    fun previewIsReadOnlyAndOptionalSectionsRequireIndependentOptInAndApply() {
        val resolver = app.contentResolver
        val state = PlayerUiSettingsStore(app)
        val original = checkNotNull(state.portableCaptionSnapshot())
        val incoming = original.copy(delayMs = if (original.delayMs == 400) -400 else 400)
        val originalGlass = state.readPortableGeneral()
        val incomingGlass = PortableGeneralSettings(!originalGlass.glassEnabled)
        val suggestion = PortableManualMatch(checkNotNull(WatchPublicIdentity.fromMatch("tt0123456", false)))
        val suggestionsFile = File(app.noBackupFilesDir, "imported-manual-matches-v1.sealed")
        assertFalse("Use an isolated emulator that has not imported manual suggestions", suggestionsFile.exists())
        assertTrue(runBlocking { ImportedPortableManualMatches.read(app) }.isEmpty())
        val appearance = state.appearance()
        val namedAppearances = state.namedAppearances()
        val originalGrants = resolver.persistedUriPermissions.map { it.uri }.toSet()
        val key = "synthetic settings backup phrase".toCharArray()
        val bytes = try {
            PortableBackupBundleCodec.encrypt(PortableBackupBundle(incoming, emptyList(), incomingGlass, listOf(suggestion)), key)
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
            click(waitForText("Open profile"))
            click(waitForText("Account Settings"))
            click(scrollToText("Backup & Restore"))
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
            clickReadyText(app.getString(R.string.portable_preview_button))
            // Keep the same authentication/consent assertions. The platform KDF
            // runs off-main and may need longer than an ordinary accessibility update.
            val reviewTitle = app.getString(R.string.portable_review_title)
            waitFor(35_000) { it.text?.toString() == reviewTitle || it.contentDescription?.toString() == reviewTitle }
            val confirm = app.getString(R.string.portable_apply)
            assertFalse(actionState(waitForText(confirm)).isEnabled)
            assertEquals("The validated preview must not apply captions", original, state.portableCaptionSnapshot())
            assertEquals("The validated preview must not apply Glass", originalGlass, state.readPortableGeneral())
            assertFalse("Reading the backup must not store any manual suggestion", suggestionsFile.exists())
            screenshot("portable-restore-review-before-opt-in")

            waitForText(app.getString(R.string.portable_preview_history_unchanged))
            click(waitForText(app.resources.getQuantityString(R.plurals.portable_include_captions, 1, 1)))
            val glassReview = app.getString(
                if (incomingGlass.glassEnabled) R.string.portable_include_glass_on else R.string.portable_include_glass_off,
            )
            click(waitForText(glassReview))
            assertEquals("Selecting the option still must not apply Glass", originalGlass, state.readPortableGeneral())
            val manualChoice = app.resources.getQuantityString(R.plurals.portable_include_manual_matches, 1, 1)
            click(scrollToText(manualChoice))
            assertFalse("Selecting the checkbox still must not store the suggestion", suggestionsFile.exists())
            val confirmed = waitFor(6_000) {
                it.text?.toString() == confirm && actionState(it).isEnabled
            }
            screenshot("portable-restore-review-opted-in")
            assertTrue(actionState(confirmed).isEnabled)
            clickReadyText(confirm)
            scrollToText(app.getString(R.string.portable_restore_saved))
            assertEquals(incoming, state.portableCaptionSnapshot())
            assertEquals(incomingGlass, PlayerUiSettingsStore(app).readPortableGeneral())
            assertEquals(incomingGlass.glassEnabled, PortableBackupRuntime.confirmedGlass.value)
            assertEquals(appearance, state.appearance())
            assertEquals(namedAppearances, state.namedAppearances())
            assertEquals(listOf(suggestion), runBlocking { ImportedPortableManualMatches.read(app) })
            assertTrue("Manual suggestions are stored independently of the library", suggestionsFile.isFile)
            assertFalse(runBlocking { PortableBackupRuntime.recovery(app).hasPendingRestore() })
            assertEquals(originalGrants, resolver.persistedUriPermissions.map { it.uri }.toSet())
            assertArrayEquals(bytes, checkNotNull(resolver.openInputStream(fixture)).use { it.readBytes() })
            screenshot("portable-restore-confirmed")
        } catch (failure: Exception) {
            captureNonsecretFailure("portable-restore-confirmed-diagnostic")
            throw failure
        } catch (failure: AssertionError) {
            captureNonsecretFailure("portable-restore-confirmed-diagnostic")
            throw failure
        } finally {
            try {
                if (state.portableCaptionSnapshot() != original) state.commitPortableCaptions(original)
                if (state.readPortableGeneral() != originalGlass) state.commitPortableGeneral(originalGlass)
                runBlocking { PortableBackupRuntime.refreshConfirmedGlass(app) }
                if (suggestionsFile.isFile && runBlocking { ImportedPortableManualMatches.read(app) } == listOf(suggestion)) {
                    assertTrue(suggestionsFile.delete())
                }
                resolver.delete(fixture, null, null)
            } finally {
                host?.let { act -> instrument.runOnMainSync { act.finish() } }
            }
        }
    }

    @Test(timeout = 85_000)
    fun firstRunExportUsesSystemCreateDocumentAndWritesValidCiphertext() {
        // v0.1.534 uses these exact preference keys, numeric types, and appearance v1 format.
        val prefs = app.getSharedPreferences(PlayerUiSettingsStore.PREFERENCES_NAME, android.content.Context.MODE_PRIVATE)
        val compatibility = "appearance_v1"
        val delay = PlayerUiSettingsStore.CAPTION_DELAY_MS_KEY
        val previousAppearance = prefs.getString(compatibility, null)
        val previousDelay = prefs.all[delay] as? Int
        val legacyAppearance = """{"format":"brrplayer-appearance","version":1,"reduceMotion":true,"depth":false}"""
        val grants = app.contentResolver.persistedUriPermissions.map { it.uri }.toSet()
        val name = "brr-ui-export-" + UUID.randomUUID().toString().take(12) + ".brrbackup"
        val output = "/sdcard/Download/$name"
        val activity = instrument.startActivitySync(
            Intent(app, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
        var fixtureCreated = false
        val passphrase = "synthetic export verification phrase"
        try {
            assertTrue(prefs.edit().putString(compatibility, legacyAppearance).putInt(delay, 200).commit())
            val original = runBlocking { PortableBackupRuntime.recovery(app).readForBackup() }
            assertEquals(200, original.captions.delayMs)
            assertTrue(PlayerUiSettingsStore(app).appearance().reduceMotion)
            waitForText("Choose library folder")
            click(waitForText(app.getString(R.string.portable_backup_title)))
            click(waitForText(app.getString(R.string.portable_export_action)))
            val nameInput = openDownloadsSaveField()
            setText(nameInput, name)
            val selected = waitFor(6_000) { it.isEditable && it.text?.toString() == name }
            assertTrue(selected.packageName?.toString()?.endsWith(".documentsui") == true)
            click(waitFor(6_000) { it.text?.toString()?.equals("Save", ignoreCase = true) == true })
            val confirm = app.getString(R.string.portable_write_encrypted)
            waitForText(confirm)
            // Shell userdata is this clean Android test device. Never inspect another file.
            fixtureCreated = shell("ls $output").decodeToString().trim() == output
            assertTrue("System Save should create the exactly named synthetic Download", fixtureCreated)
            assertFalse(actionState(waitForText(confirm)).isEnabled)
            enterPassword(0, passphrase)
            enterPassword(1, "different synthetic verification phrase")
            assertFalse(actionState(waitForText(confirm)).isEnabled)
            enterPassword(1, passphrase)
            click(waitFor(6_000) { it.text?.toString() == confirm && actionState(it).isEnabled })

            val confirmation = waitForText(app.getString(R.string.portable_export_saved))
            assertReadableOnDarkCard(confirmation)
            val sealed = shell("cat $output")
            assertTrue(sealed.size > 24)
            val key = passphrase.toCharArray()
            val actual = try {
                PortableBackupBundleCodec.read(sealed.inputStream(), key)
            } finally {
                key.fill(0.toChar())
            }
            assertEquals(original, actual)
            assertEquals(original, runBlocking { PortableBackupRuntime.recovery(app).readForBackup() })
            assertEquals(grants, app.contentResolver.persistedUriPermissions.map { it.uri }.toSet())
            assertEquals(legacyAppearance, prefs.getString(compatibility, null))
            assertEquals(200, prefs.getInt(delay, -1))
            screenshot("portable-export-verified")
        } catch (failure: Exception) {
            captureNonsecretFailure("portable-export-verified-diagnostic")
            throw failure
        } catch (failure: AssertionError) {
            captureNonsecretFailure("portable-export-verified-diagnostic")
            throw failure
        } finally {
            try {
                // Only the exact random fixture verified after Save, not any preexisting file.
                if (fixtureCreated) shell("rm -f $output")
            } finally {
                try {
                    val restore = prefs.edit()
                    if (previousAppearance == null) restore.remove(compatibility)
                    else restore.putString(compatibility, previousAppearance)
                    if (previousDelay == null) restore.remove(delay) else restore.putInt(delay, previousDelay)
                    assertTrue(restore.commit())
                } finally {
                    instrument.runOnMainSync { activity.finish() }
                }
            }
        }
    }

    private fun awaitDocumentsUi() = waitFor(10_000) {
        it.packageName?.toString()?.endsWith(".documentsui") == true
    }

    /** CreateDocument may retain the previous test's root. Select the settled drawer row, not its breadcrumb. */
    private fun openDownloadsSaveField(): AccessibilityNodeInfo {
        awaitDocumentsUi()
        fun isDocuments(node: AccessibilityNodeInfo) =
            node.packageName?.toString()?.endsWith(".documentsui") == true
        fun drawerHeader() = find { isDocuments(it) && it.text?.toString() == "Save to" }
        automation.waitForIdle(300L, 5_000L)
        if (drawerHeader() == null) {
            val openDrawer = waitFor(8_000) {
                isDocuments(it) && it.contentDescription?.toString() in setOf("Show roots", "Open navigation drawer")
            }
            click(openDrawer)
        }
        waitFor(8_000) { isDocuments(it) && it.text?.toString() == "Save to" }
        automation.waitForIdle(350L, 5_000L)
        val root = waitFor(8_000) { label ->
            if (!isDocuments(label) || label.text?.toString() != "Downloads") return@waitFor false
            val header = drawerHeader() ?: return@waitFor false
            val titleBounds = android.graphics.Rect().also(header::getBoundsInScreen)
            val rowBounds = android.graphics.Rect().also(label::getBoundsInScreen)
            val click = clickTarget(label)
            // A toolbar/breadcrumb can also expose Downloads during drawer transitions.
            click.isEnabled && click.isClickable && !rowBounds.isEmpty &&
                rowBounds.left >= titleBounds.left && rowBounds.top >= titleBounds.bottom
        }
        if (!clickTarget(root).performAction(AccessibilityNodeInfo.ACTION_CLICK)) {
            val bounds = android.graphics.Rect().also(root::getBoundsInScreen)
            val now = SystemClock.uptimeMillis()
            val x = bounds.exactCenterX()
            val y = bounds.exactCenterY()
            for (action in intArrayOf(MotionEvent.ACTION_DOWN, MotionEvent.ACTION_UP)) {
                val event = MotionEvent.obtain(now, SystemClock.uptimeMillis(), action, x, y, 0).apply {
                    source = InputDevice.SOURCE_TOUCHSCREEN
                }
                try {
                    assertTrue("Could not tap the verified Downloads root", automation.injectInputEvent(event, true))
                } finally {
                    event.recycle()
                }
            }
        }
        return waitFor(9_000) { isDocuments(it) && it.isEditable && !it.isPassword && drawerHeader() == null }
    }

    private fun setText(node: AccessibilityNodeInfo, value: String) {
        assertTrue(node.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, Bundle().apply {
            putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, value)
        }))
    }

    private fun enterPassword(index: Int, password: String) {
        waitFor(8_000) { it.isEditable && it.isPassword }
        val fields = mutableListOf<AccessibilityNodeInfo>()
        fun walk(node: AccessibilityNodeInfo) {
            if (node.isVisibleToUser && node.isEditable && node.isPassword) fields += node
            for (i in 0 until node.childCount) node.getChild(i)?.let(::walk)
        }
        walk(checkNotNull(automation.rootInActiveWindow))
        val order = fields.sortedBy {
            val bounds = android.graphics.Rect()
            it.getBoundsInScreen(bounds)
            bounds.top
        }
        setText(order[index], password)
    }

    private fun waitForText(value: String) = waitFor(10_000) {
        it.text?.toString() == value || it.contentDescription?.toString() == value
    }

    private fun scrollToText(value: String): AccessibilityNodeInfo {
        fun visibleAction(): AccessibilityNodeInfo? = find { node ->
            if (node.text?.toString() != value) return@find false
            val rect = android.graphics.Rect().also(clickTarget(node)::getBoundsInScreen)
            val window = android.graphics.Rect().also { bounds ->
                automation.rootInActiveWindow?.getBoundsInScreen(bounds)
            }
            !rect.isEmpty && !window.isEmpty && rect.top >= window.top && rect.bottom <= window.bottom
        }
        val deadline = SystemClock.uptimeMillis() + 40_000L
        var attempts = 0
        while (SystemClock.uptimeMillis() < deadline) {
            visibleAction()?.let { return it }
            val root = automation.rootInActiveWindow
            if (root == null || root.packageName?.toString() !=
                InstrumentationRegistry.getInstrumentation().targetContext.packageName) {
                SystemClock.sleep(150)
                continue
            }
            val bounds = android.graphics.Rect()
            val list = find { it.isScrollable }
            if (list != null) list.getBoundsInScreen(bounds) else root.getBoundsInScreen(bounds)
            if (!bounds.isEmpty) {
                val x = bounds.left + bounds.width() / 10
                val mid = bounds.top + bounds.height() / 2
                val distance = (bounds.height() / 3).coerceAtLeast(24)
                // Search toward the bottom first, then reverse at the end.
                val direction = if (attempts++ % 20 < 14) 1 else -1
                shell("input swipe $x ${mid + direction * distance} $x ${mid - direction * distance} 450")
            }
            SystemClock.sleep(250)
        }
        return checkNotNull(visibleAction()) { "Backup preview row did not scroll into the Settings viewport" }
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
        if (android.os.Build.VERSION.SDK_INT >= 34) automation.clearCache()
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

    private fun clickReadyText(label: String) {
        val deadline = SystemClock.uptimeMillis() + 10_000
        while (SystemClock.uptimeMillis() < deadline) {
            val node = find { it.text?.toString() == label && actionState(it).isEnabled }
            if (node != null && clickTarget(node).performAction(AccessibilityNodeInfo.ACTION_CLICK)) return
            SystemClock.sleep(120)
        }
        error("Enabled action could not be activated: $label")
    }

    private fun click(node: AccessibilityNodeInfo) {
        assertTrue(clickTarget(node).performAction(AccessibilityNodeInfo.ACTION_CLICK))
    }

    // Accessibility alone did not catch black status text on the dark setup card.
    private fun assertReadableOnDarkCard(node: AccessibilityNodeInfo) {
        val bounds = android.graphics.Rect().also(node::getBoundsInScreen)
        val shot = checkNotNull(automation.takeScreenshot())
        try {
            bounds.inset(2, 2)
            assertTrue(bounds.intersect(0, 0, shot.width, shot.height))
            var light = 0
            var dark = 0
            for (y in bounds.top until bounds.bottom) for (x in bounds.left until bounds.right) {
                val tone = android.graphics.Color.luminance(shot.getPixel(x, y))
                if (tone >= 0.30f) light++
                if (tone <= 0.08f) dark++
            }
            assertTrue("Expected light confirmation text within its dark card", light >= 12 && dark > light)
        } finally {
            shot.recycle()
        }
    }

    private fun captureNonsecretFailure(label: String) {
        runCatching {
            if (find { it.isPassword } == null) screenshot(label)
        }
    }

    private fun screenshot(label: String) {
        shell("mkdir -p /sdcard/Download/player-preview-screens")
        shell("screencap -p /sdcard/Download/player-preview-screens/$label.png")
    }

    private fun shell(command: String) =
        ParcelFileDescriptor.AutoCloseInputStream(automation.executeShellCommand(command)).use { it.readBytes() }
}
