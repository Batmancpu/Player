package com.mangoloads.player.benchmark

import android.content.Intent
import android.os.SystemClock
import androidx.benchmark.macro.FrameTimingMetric
import androidx.benchmark.macro.ExperimentalMetricApi
import androidx.benchmark.macro.MemoryUsageMetric
import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.StartupTimingMetric
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Direction
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Real-device journeys. CI compiles these but must never report emulator timings as device data. */
@RunWith(AndroidJUnit4::class)
@OptIn(ExperimentalMetricApi::class)
class LibraryMacrobenchmark {
    @get:Rule
    val benchmarkRule = MacrobenchmarkRule()

    private val device by lazy { UiDevice.getInstance(InstrumentationRegistry.getInstrumentation()) }
    private var originalGlassSetting: Boolean? = null

    @Test
    fun coldStartFromSavedLibrary() {
        benchmarkRule.measureRepeated(
            packageName = TARGET_PACKAGE,
            metrics = listOf(StartupTimingMetric()),
            iterations = STARTUP_ITERATIONS,
            startupMode = StartupMode.COLD,
            setupBlock = {
                startActivityAndWait()
                requireSavedLibrary()
                pressHome()
            },
            measureBlock = {
                startActivityAndWait()
                requireSavedLibrary()
            },
        )
    }

    @Test
    fun warmStartFromSavedLibrary() {
        benchmarkRule.measureRepeated(
            packageName = TARGET_PACKAGE,
            metrics = listOf(StartupTimingMetric()),
            iterations = STARTUP_ITERATIONS,
            startupMode = StartupMode.WARM,
            setupBlock = {
                startActivityAndWait()
                requireSavedLibrary()
                pressHome()
            },
            measureBlock = {
                startActivityAndWait()
                requireSavedLibrary()
            },
        )
    }

    @Test
    fun libraryScrollWithGlassEnabled() = benchmarkLibraryScroll(glassEnabled = true)

    @Test
    fun libraryScrollWithGlassDisabled() = benchmarkLibraryScroll(glassEnabled = false)

    @Test
    fun titleDetailsTransitionWithGlassEnabled() = benchmarkTitleDetailsTransition(glassEnabled = true)

    @Test
    fun titleDetailsTransitionWithGlassDisabled() = benchmarkTitleDetailsTransition(glassEnabled = false)

    @Test
    fun playerSeekingWithGlassEnabled() = benchmarkPlayerSeeking(glassEnabled = true)

    @Test
    fun playerSeekingWithGlassDisabled() = benchmarkPlayerSeeking(glassEnabled = false)

    private fun benchmarkLibraryScroll(glassEnabled: Boolean) {
        try {
            benchmarkRule.measureRepeated(
                packageName = TARGET_PACKAGE,
                metrics = listOf(FrameTimingMetric(), MemoryUsageMetric(mode = MemoryUsageMetric.Mode.Max)),
                iterations = SCROLL_ITERATIONS,
                startupMode = StartupMode.WARM,
                setupBlock = {
                    startActivityAndWait()
                    if (device.wait(Until.hasObject(By.text(DETAILS_CLOSE_LABEL)), CONTROL_TIMEOUT_MS)) {
                        device.pressBack()
                    }
                    if (device.wait(Until.hasObject(By.desc(VIDEO_SURFACE_LABEL)), 250L)) {
                        device.pressBack()
                    }
                    requireSavedLibrary()
                    configureGlass(glassEnabled)
                },
                measureBlock = {
                    val centerX = device.displayWidth / 2
                    val startY = (device.displayHeight * SCROLL_START_FRACTION).toInt()
                    val endY = (device.displayHeight * SCROLL_END_FRACTION).toInt()
                    repeat(SCROLL_PAIRS) {
                        device.swipe(centerX, startY, centerX, endY, SWIPE_STEPS)
                        device.swipe(centerX, endY, centerX, startY, SWIPE_STEPS)
                    }
                },
            )
        } finally {
            restoreOriginalGlassSetting()
        }
    }

    private fun benchmarkPlayerSeeking(glassEnabled: Boolean) {
        try {
            benchmarkRule.measureRepeated(
                packageName = TARGET_PACKAGE,
                metrics = listOf(FrameTimingMetric(), MemoryUsageMetric(mode = MemoryUsageMetric.Mode.Max)),
                iterations = PLAYER_ITERATIONS,
                startupMode = StartupMode.WARM,
                setupBlock = {
                    startActivityAndWait()
                    if (device.wait(Until.hasObject(By.desc(VIDEO_SURFACE_LABEL)), 250L)) {
                        device.pressBack()
                    }
                    requireSavedLibrary()
                    configureGlass(glassEnabled)
                    val playButton = device.wait(Until.findObject(By.text(FEATURE_PLAY_LABEL)), APP_READY_TIMEOUT_MS)
                    assertNotNull(
                        "Prepare the benchmark app with at least one locally playable video; the featured Play action is missing.",
                        playButton,
                    )
                    requireNotNull(playButton).click()
                    requireReadyPlaybackSlider()
                },
                measureBlock = {
                    val slider = requireReadyPlaybackSlider()
                    val bounds = slider.getVisibleBounds()
                    assertTrue("Playback slider is too narrow for a stable seek gesture: $bounds", bounds.width() >= MIN_SEEK_SLIDER_WIDTH_PX)
                    val y = bounds.centerY()
                    val startX = bounds.left + bounds.width() / SEEK_INSET_DIVISOR
                    val endX = bounds.right - bounds.width() / SEEK_INSET_DIVISOR
                    repeat(SEEK_DRAGS) {
                        device.swipe(startX, y, endX, y, SEEK_STEPS)
                        device.swipe(endX, y, startX, y, SEEK_STEPS)
                    }
                },
            )
        } finally {
            restoreOriginalGlassSetting()
        }
    }

    private fun benchmarkTitleDetailsTransition(glassEnabled: Boolean) {
        try {
            benchmarkRule.measureRepeated(
                packageName = TARGET_PACKAGE,
                metrics = listOf(FrameTimingMetric(), MemoryUsageMetric(mode = MemoryUsageMetric.Mode.Max)),
                iterations = TRANSITION_ITERATIONS,
                startupMode = StartupMode.WARM,
                setupBlock = {
                    startActivityAndWait()
                    if (device.wait(Until.hasObject(By.text(DETAILS_CLOSE_LABEL)), CONTROL_TIMEOUT_MS)) {
                        device.pressBack()
                    }
                    if (device.wait(Until.hasObject(By.desc(VIDEO_SURFACE_LABEL)), 250L)) {
                        device.pressBack()
                    }
                    requireSavedLibrary()
                    configureGlass(glassEnabled)
                    requireDetailsAction()
                },
                measureBlock = {
                    requireDetailsAction().click()
                    assertTrue(
                        "Movie details sheet did not finish opening",
                        device.wait(Until.hasObject(By.text(DETAILS_CLOSE_LABEL)), APP_READY_TIMEOUT_MS),
                    )
                    SystemClock.sleep(SHEET_TRANSITION_SETTLE_MS)
                    val close = device.wait(Until.findObject(By.text(DETAILS_CLOSE_LABEL)), CONTROL_TIMEOUT_MS)
                    assertNotNull("Movie details close button is unavailable", close)
                    requireNotNull(close).click()
                    assertTrue(
                        "Movie details sheet did not return to the library",
                        device.wait(Until.hasObject(By.text(LIBRARY_MANAGE_LABEL)), APP_READY_TIMEOUT_MS),
                    )
                    SystemClock.sleep(SHEET_TRANSITION_SETTLE_MS)
                },
            )
        } finally {
            if (device.wait(Until.hasObject(By.text(DETAILS_CLOSE_LABEL)), CONTROL_TIMEOUT_MS)) {
                device.pressBack()
            }
            restoreOriginalGlassSetting()
        }
    }

    private fun androidx.benchmark.macro.MacrobenchmarkScope.requireSavedLibrary() {
        val libraryHeading = device.wait(Until.findObject(By.text(LIBRARY_MANAGE_LABEL)), APP_READY_TIMEOUT_MS)
        assertNotNull(
            "Prepare brrPlayer first: select one local folder and complete a library scan so the library is visible.",
            libraryHeading,
        )
    }

    private fun requireDetailsAction(): UiObject2 {
        val details = device.wait(Until.findObject(By.text(DETAILS_LABEL)), APP_READY_TIMEOUT_MS)
        assertNotNull(
            "Prepare brrPlayer with at least one scanned local title so its featured Details action is visible.",
            details,
        )
        assertTrue("Featured title Details action is not clickable", requireNotNull(details).isClickable)
        return requireNotNull(details)
    }

    private fun requireReadyPlaybackSlider(): UiObject2 {
        val deadline = SystemClock.uptimeMillis() + APP_READY_TIMEOUT_MS
        var latestSlider: UiObject2? = null
        while (SystemClock.uptimeMillis() < deadline) {
            latestSlider = device.findObject(By.desc(PLAYBACK_POSITION_LABEL))
            if (latestSlider?.isEnabled == true) return requireNotNull(latestSlider)
            // The player hides chrome during playback; a surface tap reveals it again.
            device.findObject(By.desc(VIDEO_SURFACE_LABEL))?.click()
            SystemClock.sleep(250L)
        }
        assertNotNull(
            "No enabled playback slider appeared. Prepare a readable local video with a known duration; latest slider=$latestSlider",
            latestSlider,
        )
        assertTrue("The selected video has no seekable duration", requireNotNull(latestSlider).isEnabled)
        return requireNotNull(latestSlider)
    }

    private fun androidx.benchmark.macro.MacrobenchmarkScope.configureGlass(enabled: Boolean) {
        val manage = device.wait(Until.findObject(By.text(LIBRARY_MANAGE_LABEL)), APP_READY_TIMEOUT_MS)
        assertNotNull("Library settings button is unavailable", manage)
        requireNotNull(manage).click()

        val toggle = findGlassSwitch()
        val isEnabled = isGlassEnabled(toggle)
        if (originalGlassSetting == null) originalGlassSetting = isEnabled
        if (isEnabled != enabled) toggle.click()
        device.pressBack()
        assertTrue("Library settings did not close", device.wait(Until.hasObject(By.text(LIBRARY_MANAGE_LABEL)), APP_READY_TIMEOUT_MS))
    }

    private fun findGlassSwitch(): UiObject2 {
        var toggle = device.wait(Until.findObject(By.descContains(GLASS_ACCESSIBILITY_LABEL)), CONTROL_TIMEOUT_MS)
        repeat(SETTINGS_SCROLL_ATTEMPTS) {
            if (toggle == null) {
                val sheet = device.findObject(By.scrollable(true))
                assertNotNull("Library settings sheet did not expose a scrollable control area", sheet)
                requireNotNull(sheet).scroll(Direction.DOWN, SETTINGS_SCROLL_FRACTION)
                toggle = device.wait(Until.findObject(By.descContains(GLASS_ACCESSIBILITY_LABEL)), CONTROL_TIMEOUT_MS)
            }
        }
        assertNotNull("Glass accessibility switch is missing from Library settings", toggle)
        return requireNotNull(toggle)
    }

    private fun isGlassEnabled(toggle: UiObject2): Boolean =
        toggle.contentDescription?.toString()?.endsWith(GLASS_ON_SUFFIX) == true

    private fun restoreOriginalGlassSetting() {
        val original = originalGlassSetting ?: return
        originalGlassSetting = null
        val instrumentationContext = InstrumentationRegistry.getInstrumentation().context
        val launchIntent = instrumentationContext.packageManager.getLaunchIntentForPackage(TARGET_PACKAGE)
        assertNotNull("brrPlayer launch activity is not queryable by the benchmark module", launchIntent)
        device.pressHome()
        instrumentationContext.startActivity(
            requireNotNull(launchIntent).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
        )
        if (device.wait(Until.hasObject(By.desc(VIDEO_SURFACE_LABEL)), CONTROL_TIMEOUT_MS)) {
            device.pressBack()
        }
        assertTrue("brrPlayer library did not reopen after the benchmark", device.wait(Until.hasObject(By.text(LIBRARY_MANAGE_LABEL)), APP_READY_TIMEOUT_MS))
        val manage = device.findObject(By.text(LIBRARY_MANAGE_LABEL))
        assertNotNull("Library settings button is unavailable during preference restore", manage)
        requireNotNull(manage).click()
        val toggle = findGlassSwitch()
        if (isGlassEnabled(toggle) != original) toggle.click()
        device.pressBack()
    }

    private companion object {
        const val TARGET_PACKAGE = "com.mangoloads.player.benchmark"
        const val LIBRARY_MANAGE_LABEL = "Manage"
        const val FEATURE_PLAY_LABEL = "Play"
        const val VIDEO_SURFACE_LABEL = "Video surface"
        const val PLAYBACK_POSITION_LABEL = "Playback position"
        const val GLASS_ACCESSIBILITY_LABEL = "Liquid Glass effects"
        const val DETAILS_LABEL = "Details"
        const val DETAILS_CLOSE_LABEL = "Close"
        const val GLASS_ON_SUFFIX = ", On"
        const val APP_READY_TIMEOUT_MS = 15_000L
        const val CONTROL_TIMEOUT_MS = 1_000L
        const val SETTINGS_SCROLL_ATTEMPTS = 4
        const val SETTINGS_SCROLL_FRACTION = 0.8f
        const val SCROLL_START_FRACTION = 0.80f
        const val SCROLL_END_FRACTION = 0.34f
        const val SCROLL_PAIRS = 4
        const val SCROLL_ITERATIONS = 5
        const val STARTUP_ITERATIONS = 10
        const val PLAYER_ITERATIONS = 5
        const val TRANSITION_ITERATIONS = 5
        const val SHEET_TRANSITION_SETTLE_MS = 500L
        const val SEEK_DRAGS = 2
        const val SEEK_STEPS = 24
        const val MIN_SEEK_SLIDER_WIDTH_PX = 120
        const val SEEK_INSET_DIVISOR = 10
        const val SWIPE_STEPS = 24
    }
}
