package com.mangoloads.player.ui.library

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Intent
import android.graphics.Rect
import android.os.SystemClock
import android.view.InputDevice
import android.view.MotionEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import com.mangoloads.player.ui.glass.LocalAppBackdrop
import com.mangoloads.player.ui.glass.backdrop.backdrops.layerBackdrop
import com.mangoloads.player.ui.glass.backdrop.backdrops.rememberLayerBackdrop
import com.mangoloads.player.ui.player.OnlineTrailerPanel
import com.mangoloads.player.ui.theme.PlayerTheme
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test

/** One public licensed-metadata lookup; explicit focus only, never part of offline regression. */
class PublicOnlineTrailerAndroidTest {
    @Test(timeout = 80_000)
    fun cataloguedPublicTrailerPlaysMutedInTheOfficialEmbed() =
        verifyOfficialPlayback("cataloguedPublicTrailerPlaysMutedInTheOfficialEmbed", "tt4154796")

    @Test(timeout = 80_000)
    fun anotherPublicTitlePlaysMutedInTheOfficialEmbed() =
        verifyOfficialPlayback("anotherPublicTitlePlaysMutedInTheOfficialEmbed", "tt29623480")

    @Test(timeout = 80_000)
    fun youtubeDocumentationEmbedPlaysMuted() =
        verifyOfficialPlayback("youtubeDocumentationEmbedPlaysMuted", null)

    // Null selects only Google's documented embeddable sample in this isolated opt-in test.
    // It cannot supply an unrelated video in the production catalogue.
    private fun verifyOfficialPlayback(method: String, publicImdbId: String?) {
        val target = "com.mangoloads.player.ui.library.PublicOnlineTrailerAndroidTest#$method"
        assumeTrue("Live provider probe requires an explicit focused CI launch",
            InstrumentationRegistry.getArguments().getString("class") == target)
        val instrument = InstrumentationRegistry.getInstrumentation()
        val automation = instrument.uiAutomation
        val priorFlags = automation.serviceInfo.flags
        automation.serviceInfo = automation.serviceInfo.apply {
            this.flags = priorFlags or AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS or
                AccessibilityServiceInfo.FLAG_INCLUDE_NOT_IMPORTANT_VIEWS
        }
        val app = instrument.targetContext
        var host: PreviewTestActivity? = null
        val show = mutableStateOf(true)
        fun find(predicate: (AccessibilityNodeInfo) -> Boolean): AccessibilityNodeInfo? {
            fun scan(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
                if (node.isVisibleToUser && predicate(node)) return node
                for (i in 0 until node.childCount) node.getChild(i)?.let(::scan)?.let { return it }
                return null
            }
            return automation.rootInActiveWindow?.takeIf { it.packageName == app.packageName }?.let(::scan)
        }
        fun waitNode(label: String, timeoutMs: Long = 18_000L, predicate: (AccessibilityNodeInfo) -> Boolean): AccessibilityNodeInfo {
            val deadline = SystemClock.uptimeMillis() + timeoutMs
            do {
                find(predicate)?.let { return it }
                SystemClock.sleep(120L)
            } while (SystemClock.uptimeMillis() < deadline)
            throw AssertionError("Official trailer probe did not show $label; no media was saved")
        }
        fun tap(node: AccessibilityNodeInfo) {
            val bounds = Rect().also(node::getBoundsInScreen)
            assertTrue(!bounds.isEmpty)
            val down = SystemClock.uptimeMillis()
            for (action in intArrayOf(MotionEvent.ACTION_DOWN, MotionEvent.ACTION_UP)) {
                val event = MotionEvent.obtain(down, SystemClock.uptimeMillis(), action,
                    bounds.exactCenterX(), bounds.exactCenterY(), 0)
                event.source = InputDevice.SOURCE_TOUCHSCREEN
                try { assertTrue(automation.injectInputEvent(event, true)) } finally { event.recycle() }
            }
        }
        try {
            val trailer = runBlocking {
                if (publicImdbId == null) KinoCheckTrailer("M7lc1UVf-VE")
                else withTimeout(10_000L) { KinoCheckTrailerCatalogue.find(OnlineTrailerTitle(publicImdbId, false)) }
            }
            assertNotNull("The approved standard endpoint returned an exact official English movie result", trailer)
            val credit = app.getString(com.mangoloads.player.R.string.player_trailer_youtube_credit)
            val unmute = app.getString(com.mangoloads.player.R.string.player_trailer_unmute)
            val mute = app.getString(com.mangoloads.player.R.string.player_trailer_mute)
            val candidates = checkNotNull(trailer).orderedIds.size
            android.util.Log.i("CinemaUiTest", if (publicImdbId == null) "Trying the documented official embed control"
                else "Official trailer probe received $candidates catalogue candidates")
            val activity = instrument.startActivitySync(Intent(app, PreviewTestActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)) as PreviewTestActivity
            host = activity
            instrument.runOnMainSync {
                activity.setContent {
                    PlayerTheme {
                        val backdrop = rememberLayerBackdrop()
                        Box(Modifier.fillMaxSize()) {
                            Box(Modifier.fillMaxSize().layerBackdrop(backdrop))
                            CompositionLocalProvider(LocalAppBackdrop provides backdrop) {
                                if (show.value) OnlineTrailerPanel(checkNotNull(trailer),
                                    Modifier.fillMaxWidth().padding(12.dp))
                            }
                        }
                    }
                }
            }
            waitNode("provider attribution") { it.text?.toString() == credit }
            waitNode("a moving official-player timestamp", timeoutMs = 40_000L) {
                it.viewIdResourceName == "online-trailer-playing" ||
                    it.viewIdResourceName?.endsWith(":id/online-trailer-playing") == true
            }
            tap(waitNode("trailer starts muted") { it.contentDescription?.toString() == unmute })
            tap(waitNode("trailer can mute again") { it.contentDescription?.toString() == mute })
            waitNode("trailer returns to muted") { it.contentDescription?.toString() == unmute }
            instrument.runOnMainSync { show.value = false }
            automation.waitForIdle(700L, 3_000L)
            assertNull("Removing the eligible slot detaches the player and its audio control",
                find { it.text?.toString() == credit || it.contentDescription?.toString() == unmute })
        } finally {
            host?.let { instrument.runOnMainSync { it.setContent {}; it.finish() } }
            automation.serviceInfo = automation.serviceInfo.apply { this.flags = priorFlags }
        }
    }
}
