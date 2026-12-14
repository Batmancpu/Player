package com.mangoloads.player.ui.player

import android.content.Context
import android.content.Intent
import android.os.ParcelFileDescriptor
import android.os.SystemClock
import android.view.accessibility.AccessibilityNodeInfo
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import com.mangoloads.player.ui.cinema.SubDlSettings
import com.mangoloads.player.ui.library.PreviewTestActivity
import com.mangoloads.player.ui.theme.PlayerTheme
import java.io.File
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class SubDlConsentAndroidTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val app get() = instrumentation.targetContext
    private class Fixture(val app: Context) {
        val name = "owned-subdl-consent-${UUID.randomUUID()}"
        private val directory = File(app.noBackupFilesDir, name).apply { assertTrue(mkdir()) }
        val store get() = SubDlConsent(app, name, SubDlKeyVault(directory, name))
        suspend fun close() {
            store.clearKey()
            app.deleteSharedPreferences(name)
            directory.deleteRecursively()
        }
    }

    @Test fun replacesAndRejectsOnlyCurrentOptInWithoutPersistingTheKeyInSettings() = runBlocking {
        val f = Fixture(app)
        val first = "owned-first-subdl-consent-token"
        val second = "owned-second-subdl-consent-token"
        try {
            assertEquals(SubDlConfiguration.KEY_REQUIRED, f.store.state())
            assertFalse(f.store.enable(true))
            assertNull(f.store.authorized())
            f.store.replaceKey(checkNotNull(SubDlKey.parse(first)))
            assertEquals(SubDlConfiguration.OFF, f.store.state())
            assertNull(f.store.authorized())
            assertTrue(f.store.enable(true))
            val initial = checkNotNull(f.store.authorized())
            assertTrue(f.store.isCurrent(initial.generation))
            assertFalse(initial.toString().contains(first))

            assertTrue(f.store.enable(false))
            assertFalse(f.store.isCurrent(initial.generation))
            assertTrue(f.store.enable(true))
            val latest = checkNotNull(f.store.authorized())
            assertNotEquals(initial.generation, latest.generation)
            f.store.markRejected(initial.generation)
            assertEquals(SubDlConfiguration.READY, f.store.state())
            f.store.markRejected(latest.generation)
            assertEquals(SubDlConfiguration.KEY_REJECTED, f.store.state())
            assertFalse(f.store.enable(true))
            assertNull(f.store.authorized())

            f.store.replaceKey(checkNotNull(SubDlKey.parse(second)))
            assertEquals(SubDlConfiguration.OFF, f.store.state())
            assertTrue(f.store.enable(true))
            assertEquals("Bearer $second", f.store.authorized()?.key?.authorizationHeader())
            val values = app.getSharedPreferences(f.name, Context.MODE_PRIVATE).all.values
            assertTrue(values.none { it.toString().contains(first) || it.toString().contains(second) })
            f.store.clearKey()
            assertEquals(SubDlConfiguration.KEY_REQUIRED, f.store.state())
            assertNull(f.store.authorized())
        } finally {
            f.close()
        }
    }

    @Test(timeout = 45_000) fun previewSettingsShowOptInWithoutDisplayingTheSavedKey() {
        val f = Fixture(app)
        val fixtureToken = "owned-settings-preview-token"
        var activity: PreviewTestActivity? = null
        try {
            val consent = f.store
            runBlocking { consent.replaceKey(checkNotNull(SubDlKey.parse(fixtureToken))) }
            val opened = instrumentation.startActivitySync(
                Intent(app, PreviewTestActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK),
            ) as PreviewTestActivity
            activity = opened
            instrumentation.runOnMainSync {
                opened.setContent {
                    PlayerTheme {
                        Surface(Modifier.fillMaxSize()) {
                            Column(Modifier.safeDrawingPadding().padding(20.dp)) { SubDlSettings(consent) }
                        }
                    }
                }
            }
            assertNotNull(awaitNode("Key saved · Downloads off"))
            assertNotNull(awaitNode("Allow English subtitle downloads"))
            assertNull(node(fixtureToken))
            val replace = checkNotNull(awaitNode("Replace API key"))
            assertTrue(generateSequence(replace) { it.parent }.take(5).any {
                it.isClickable && it.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            })
            assertNotNull(awaitNode("Personal SubDL API key"))
            assertNull(node(fixtureToken))
            val cancel = checkNotNull(awaitNode("Cancel"))
            assertTrue(generateSequence(cancel) { it.parent }.take(5).any {
                it.isClickable && it.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            })
            assertNotNull(awaitNode("Key saved · Downloads off"))
            SystemClock.sleep(250)
            assertNull(node(fixtureToken))
            val automation = instrumentation.uiAutomation
            fun shell(command: String) {
                ParcelFileDescriptor.AutoCloseInputStream(automation.executeShellCommand(command)).use { it.readBytes() }
            }
            shell("mkdir -p /sdcard/Download/player-preview-screens")
            shell("screencap -p /sdcard/Download/player-preview-screens/e04-subdl-consent.png")
        } finally {
            activity?.let { opened -> instrumentation.runOnMainSync { opened.finish() } }
            runBlocking { f.close() }
        }
    }

    private fun node(text: String): AccessibilityNodeInfo? {
        fun find(current: AccessibilityNodeInfo?): AccessibilityNodeInfo? {
            current ?: return null
            if (current.isVisibleToUser &&
                (current.text?.toString() == text || current.contentDescription?.toString() == text)) return current
            for (i in 0 until current.childCount) find(current.getChild(i))?.let { return it }
            return null
        }
        return find(instrumentation.uiAutomation.rootInActiveWindow)
    }

    private fun awaitNode(text: String): AccessibilityNodeInfo? {
        val end = SystemClock.uptimeMillis() + 8_000
        while (SystemClock.uptimeMillis() < end) {
            node(text)?.let { return it }
            SystemClock.sleep(60)
        }
        return node(text)
    }
}
