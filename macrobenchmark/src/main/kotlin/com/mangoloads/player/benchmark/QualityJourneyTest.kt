package com.mangoloads.player.benchmark

import android.os.SystemClock
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Unmeasured lifecycle stress. Only the separate benchmark package is ever opened. */
@RunWith(AndroidJUnit4::class)
class QualityJourneyTest {
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private val device get() = UiDevice.getInstance(instrumentation)

    private fun requireVisible(label: String, description: Boolean = true) {
        val selector = if (description) By.desc(label) else By.text(label)
        assertTrue("Missing benchmark action", device.wait(Until.hasObject(selector), 15_000))
    }

    @Test(timeout = 2_100_000)
    fun homeDetailsPlayBack() {
        val mode = InstrumentationRegistry.getArguments().getString("qualityMode") ?: "smoke"
        require(mode in setOf("smoke", "full", "soak"))
        val minimum = when (mode) { "smoke" -> 1; else -> 100 }
        val duration = if (mode == "soak") 30 * 60_000L else 0L
        val packageName = "com.mangoloads.player.benchmark"
        val launch = requireNotNull(instrumentation.context.packageManager.getLaunchIntentForPackage(packageName))
        val start = SystemClock.elapsedRealtime()
        var cycles = 0
        val samples = ArrayList<Long>()
        do {
            val cycle = SystemClock.elapsedRealtime()
            instrumentation.context.startActivity(launch.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK))
            assertTrue("Benchmark library unavailable", device.wait(Until.hasObject(By.res("cinema-catalogue-HOME")), 15_000))
            requireVisible("Title details")
            requireNotNull(device.findObject(By.desc("Title details"))).click()
            requireVisible("Back to library")
            requireNotNull(device.findObject(By.desc("Back to library"))).click()
            assertTrue("Library did not return", device.wait(Until.hasObject(By.res("cinema-catalogue-HOME")), 15_000))
            val play = device.wait(Until.findObject(By.text(java.util.regex.Pattern.compile("^(Play|Resume)$"))), 15_000)
            requireNotNull(play) { "Benchmark fixture has no playable action" }.click()
            requireVisible("Video surface")
            device.pressBack()
            assertTrue("Playback did not return to library", device.wait(Until.hasObject(By.res("cinema-catalogue-HOME")), 15_000))
            assertTrue("Benchmark app lost foreground", device.currentPackageName == packageName)
            samples.add(SystemClock.elapsedRealtime() - cycle)
            cycles++
        } while (cycles < minimum || SystemClock.elapsedRealtime() - start < duration)
        val sorted = samples.sorted()
        instrumentation.sendStatus(0, android.os.Bundle().apply {
            putString("player_quality_journey", "cycles=$cycles;p50_ms=${sorted[(sorted.size - 1) / 2]};p95_ms=${sorted[((sorted.size - 1) * 95) / 100]}")
        })
        if (mode == "soak") SystemClock.sleep(3 * 60_000L)
    }
}
