package com.mangoloads.player.ui.library

import android.content.Intent
import android.graphics.Rect
import android.os.Bundle
import android.os.SystemClock
import android.view.MotionEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.mangoloads.player.ui.cinema.cinemaGlass
import com.mangoloads.player.ui.glass.LocalAppBackdrop
import com.mangoloads.player.ui.glass.LocalLiquidGlassEnabled
import com.mangoloads.player.ui.glass.PlayerGlassDock
import com.mangoloads.player.ui.glass.backdrop.backdrops.emptyBackdrop
import com.mangoloads.player.ui.glass.glassJelly
import com.mangoloads.player.ui.glass.backdrop.backdrops.rememberLayerBackdrop
import com.mangoloads.player.ui.glass.backdrop.backdrops.layerBackdrop
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.test.platform.app.InstrumentationRegistry
import com.mangoloads.player.R
import com.mangoloads.player.ui.player.PlayerFullscreenButton
import com.mangoloads.player.ui.player.PlayerResizeButton
import com.mangoloads.player.ui.player.PlayerSpeedButton
import com.mangoloads.player.ui.player.PlaybackResumePoint
import com.mangoloads.player.ui.player.nextPlayerResizeMode
import androidx.media3.ui.AspectRatioFrameLayout
import com.mangoloads.player.ui.theme.PlayerTheme
import android.os.ParcelFileDescriptor
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference
import org.junit.Assert.*
import org.junit.Test
import org.json.JSONObject

/** All screenshots and interactions use owned synthetic names, never device media. */
class PreviewUiAndroidTest {
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private val context get() = instrumentation.targetContext
    private val automation get() = instrumentation.uiAutomation

    private fun launch() = instrumentation.startActivitySync(
        Intent(context, PreviewTestActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK),
    ) as PreviewTestActivity

    @Test(timeout = 20_000)
    fun liquidLensRefractsARecordedSiblingAndKeepsTheActionClickable() {
        val activity = launch()
        val activations = AtomicInteger()
        val enabled = mutableStateOf(true)
        try {
            instrumentation.runOnMainSync {
                activity.setContent {
                    PlayerTheme {
                        val source = rememberLayerBackdrop()
                        val glass = enabled.value
                        CompositionLocalProvider(LocalLiquidGlassEnabled provides glass) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Box(Modifier.matchParentSize()
                                    .then(if (glass) Modifier.layerBackdrop(source) else Modifier)
                                    .background(Brush.horizontalGradient(
                                        .0f to Color(0xFF14151D), .49f to Color(0xFF24394F),
                                        .5f to Color(0xFFE5AB59), 1f to Color(0xFF2B353D),
                                    )))
                                TextButton(
                                    onClick = { activations.incrementAndGet() },
                                    modifier = Modifier.glassJelly().size(76.dp)
                                        .cinemaGlass(source, glass, CircleShape),
                                ) { Text("Play", color = Color.White) }
                            }
                        }
                    }
                }
            }
            text("Play")
            captureSyntheticScreenshot("liquid-lens-on-artwork")
            click(text("Play"))
            assertTrue(awaitCondition(2_000) { activations.get() == 1 })
            instrumentation.runOnMainSync { enabled.value = false }
            click(text("Play"))
            assertTrue(awaitCondition(2_000) { activations.get() == 2 })
        } finally {
            instrumentation.runOnMainSync { activity.finish() }
        }
    }

    @Test(timeout = 20_000)
    fun floatingDockAllowsThePageColorThroughItsClearMaterial() {
        val activity = launch()
        try {
            instrumentation.runOnMainSync {
                activity.setContent {
                    PlayerTheme {
                        // An empty recorded source isolates the dock's underlying fill.
                        CompositionLocalProvider(
                            LocalLiquidGlassEnabled provides true,
                            LocalAppBackdrop provides emptyBackdrop(),
                        ) {
                            Box(Modifier.fillMaxSize().background(Color(0xFFCF742B)),
                                contentAlignment = Alignment.Center) {
                                PlayerGlassDock(selected = 0, onSelected = {},
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp))
                            }
                        }
                    }
                }
            }
            val movies = Rect().also(text("Movies")::getBoundsInScreen)
            val shows = Rect().also(text("Shows")::getBoundsInScreen)
            instrumentation.waitForIdleSync()
            captureSyntheticScreenshot("floating-dock-clear-material")
            val bitmap = checkNotNull(automation.takeScreenshot())
            try {
                // The four-tab layout can place an antialiased glyph or highlight on a single pixel.
                // Sample the interior between the middle tabs, away from the capsule edges.
                val centerX = (movies.centerX() + shows.centerX()) / 2
                val centerY = (movies.centerY() + shows.centerY()) / 2
                val offsets = listOf(-4, 0, 4)
                val colors = offsets.flatMap { dx -> offsets.map { dy ->
                    android.graphics.Color.valueOf(bitmap.getPixel(centerX + dx, centerY + dy))
                } }
                val warm = colors.count { it.red() > .45f && it.red() > it.green() + .16f }
                assertTrue("Expected warm page pixels through the dock at $centerX,$centerY, found $colors", warm >= 5)
            } finally {
                bitmap.recycle()
            }
        } finally {
            instrumentation.runOnMainSync { activity.finish() }
        }
    }

    @Test(timeout = 20_000)
    fun glassDockTracksContactThroughVerticalPullWithoutChangingDestination() {
        val activity = launch()
        var downTime = SystemClock.uptimeMillis()
        var resting: android.graphics.Bitmap? = null
        var stationary: android.graphics.Bitmap? = null
        var held: android.graphics.Bitmap? = null
        var settled: android.graphics.Bitmap? = null
        var cancelledHeld: android.graphics.Bitmap? = null
        var cancelledSettled: android.graphics.Bitmap? = null
        try {
            instrumentation.runOnMainSync {
                activity.setContent {
                    PlayerTheme {
                        CompositionLocalProvider(
                            LocalLiquidGlassEnabled provides true,
                            LocalAppBackdrop provides emptyBackdrop(),
                        ) {
                            Box(
                                Modifier.fillMaxSize().background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFF0B1722), Color(0xFF657E91), Color(0xFFE2A04A)),
                                    ),
                                ),
                                contentAlignment = Alignment.Center,
                            ) {
                                PlayerGlassDock(selected = 0, onSelected = {}, modifier = Modifier.fillMaxWidth())
                            }
                        }
                    }
                }
            }
            val home = text("Home")
            val bounds = Rect().also(home::getBoundsInScreen)
            val x = bounds.exactCenterX()
            val y = bounds.exactCenterY()
            instrumentation.waitForIdleSync()
            resting = checkNotNull(automation.takeScreenshot())

            fun inject(action: Int, px: Float, py: Float) {
                val event = MotionEvent.obtain(downTime, SystemClock.uptimeMillis(), action, px, py, 0)
                try {
                    assertTrue("Synthetic pointer event should reach the dock", automation.injectInputEvent(event, true))
                } finally {
                    event.recycle()
                }
            }
            inject(MotionEvent.ACTION_DOWN, x, y)
            SystemClock.sleep(180)
            stationary = checkNotNull(automation.takeScreenshot())
            inject(MotionEvent.ACTION_MOVE, x + 2f, y - 26f)
            SystemClock.sleep(180)
            held = checkNotNull(automation.takeScreenshot())
            assertTrue("Vertical dock pull keeps Home as the only committed destination", hasSelectedSemanticsOnLabelOrParent("Home"))
            inject(MotionEvent.ACTION_UP, x + 2f, y - 26f)
            SystemClock.sleep(550)
            settled = checkNotNull(automation.takeScreenshot())

            // A framework cancellation must settle the exact same lens without committing
            // navigation or leaving the contact illumination attached to an absent finger.
            downTime = SystemClock.uptimeMillis()
            inject(MotionEvent.ACTION_DOWN, x, y)
            SystemClock.sleep(180)
            inject(MotionEvent.ACTION_MOVE, x - 3f, y - 30f)
            SystemClock.sleep(180)
            cancelledHeld = checkNotNull(automation.takeScreenshot())
            inject(MotionEvent.ACTION_CANCEL, x - 3f, y - 30f)
            SystemClock.sleep(550)
            cancelledSettled = checkNotNull(automation.takeScreenshot())
            assertTrue("Pointer cancellation preserves the single committed Home destination", hasSelectedSemanticsOnLabelOrParent("Home"))

            var changedWhileHeld = 0
            var changedWithFingerMove = 0
            var returnedAfterRelease = 0
            var returnedAfterCancel = 0
            val left = (bounds.left - 18).coerceAtLeast(0)
            val right = (bounds.right + 18).coerceAtMost(held!!.width)
            val top = (bounds.top - 18).coerceAtLeast(0)
            val bottom = (bounds.bottom + 18).coerceAtMost(held!!.height)
            for (py in top until bottom) for (px in left until right) {
                val a = resting!!.getPixel(px, py)
                val s = stationary!!.getPixel(px, py)
                val b = held!!.getPixel(px, py)
                val c = settled!!.getPixel(px, py)
                val cancelBefore = cancelledHeld!!.getPixel(px, py)
                val cancelAfter = cancelledSettled!!.getPixel(px, py)
                if (android.graphics.Color.red(a) != android.graphics.Color.red(s) ||
                    android.graphics.Color.green(a) != android.graphics.Color.green(s) ||
                    android.graphics.Color.blue(a) != android.graphics.Color.blue(s)
                ) changedWhileHeld++
                if (android.graphics.Color.red(s) != android.graphics.Color.red(b) ||
                    android.graphics.Color.green(s) != android.graphics.Color.green(b) ||
                    android.graphics.Color.blue(s) != android.graphics.Color.blue(b)
                ) changedWithFingerMove++
                if (kotlin.math.abs(android.graphics.Color.red(b) - android.graphics.Color.red(c)) > 8 ||
                    kotlin.math.abs(android.graphics.Color.green(b) - android.graphics.Color.green(c)) > 8 ||
                    kotlin.math.abs(android.graphics.Color.blue(b) - android.graphics.Color.blue(c)) > 8
                ) returnedAfterRelease++
                if (kotlin.math.abs(android.graphics.Color.red(cancelBefore) - android.graphics.Color.red(cancelAfter)) > 8 ||
                    kotlin.math.abs(android.graphics.Color.green(cancelBefore) - android.graphics.Color.green(cancelAfter)) > 8 ||
                    kotlin.math.abs(android.graphics.Color.blue(cancelBefore) - android.graphics.Color.blue(cancelAfter)) > 8
                ) returnedAfterCancel++
            }
            assertTrue("Engagement and finger-linked haze visibly alter the lens; changed=$changedWhileHeld", changedWhileHeld >= 8)
            assertTrue("Moving the pointer updates the engaged lens; changed=$changedWithFingerMove", changedWithFingerMove >= 4)
            assertTrue("The moved contact light and lifted geometry settle after release; changed=$returnedAfterRelease", returnedAfterRelease >= 8)
            assertTrue("Cancelling the pointer settles the contact light and lifted geometry; changed=$returnedAfterCancel", returnedAfterCancel >= 8)
        } finally {
            resting?.recycle()
            stationary?.recycle()
            held?.recycle()
            settled?.recycle()
            cancelledHeld?.recycle()
            cancelledSettled?.recycle()
            instrumentation.runOnMainSync { activity.finish() }
        }
    }

    private fun find(predicate: (AccessibilityNodeInfo) -> Boolean): AccessibilityNodeInfo? {
        fun visit(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
            if (predicate(node)) return node
            for (i in 0 until node.childCount) {
                val child = node.getChild(i) ?: continue
                visit(child)?.let { return it }
            }
            return null
        }
        return automation.rootInActiveWindow?.let(::visit)
    }

    private fun findAll(predicate: (AccessibilityNodeInfo) -> Boolean): List<AccessibilityNodeInfo> {
        val matches = mutableListOf<AccessibilityNodeInfo>()
        fun visit(node: AccessibilityNodeInfo) {
            if (predicate(node)) matches += node
            for (index in 0 until node.childCount) {
                node.getChild(index)?.let(::visit)
            }
        }
        automation.rootInActiveWindow?.let(::visit)
        return matches
    }

    private fun awaitCondition(timeoutMs: Long, predicate: () -> Boolean): Boolean {
        val deadline = SystemClock.uptimeMillis() + timeoutMs
        while (SystemClock.uptimeMillis() < deadline) {
            if (predicate()) return true
            SystemClock.sleep(50)
        }
        return predicate()
    }

    private fun awaitNode(predicate: (AccessibilityNodeInfo) -> Boolean): AccessibilityNodeInfo {
        val deadline = SystemClock.uptimeMillis() + 10_000
        while (SystemClock.uptimeMillis() < deadline) {
            find(predicate)?.let { return it }
            SystemClock.sleep(100)
        }
        error("Synthetic interface node did not appear; active window: ${activeWindowSummary()}")
    }

    /**
     * Include a short synthetic accessibility snapshot on failure so a missing label can be
     * distinguished from a window/lifecycle problem in CI without uploading user media.
     */
    private fun activeWindowSummary(): String {
        val root = automation.rootInActiveWindow ?: return "none"
        val entries = mutableListOf<String>()
        fun visit(node: AccessibilityNodeInfo, depth: Int) {
            if (entries.size >= 60 || depth > 14) return
            val label = node.text?.toString()?.take(80)
            val description = node.contentDescr