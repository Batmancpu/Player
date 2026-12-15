package com.mangoloads.player.ui.glass

import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.os.SystemClock
import android.view.View
import androidx.activity.compose.setContent
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.viewinterop.AndroidView
import androidx.test.platform.app.InstrumentationRegistry
import com.mangoloads.player.ui.library.PreviewTestActivity
import com.mangoloads.player.ui.privacy.ScanDiagnostics
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AndroidGlassFrameBudgetTest {
    @Test(timeout = 55_000)
    fun actualWindowDeadlinesReduceAndRestoreOnlyTheEffectiveGlassCap() {
        val instrument = InstrumentationRegistry.getInstrumentation()
        val context = instrument.targetContext
        val activity = instrument.startActivitySync(Intent(context, PreviewTestActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)) as PreviewTestActivity
        val deliberateDelay = AtomicBoolean(false)
        val keepDrawing = AtomicBoolean(true)
        val visible = mutableStateOf(true)
        val observed = AtomicReference<GlassQualityBudget>()
        val normal = PlayerAppearance(amoledBackgrounds = true, fullBleed = false)
        try {
            instrument.runOnMainSync {
                activity.setContent {
                    val cap = rememberSustainedGlassBudget(activity.window, activity.lifecycle, visible.value)
                    val appearance = normal.withSustainedGlassBudget(cap)
                    SideEffect { observed.set(appearance.qualityBudget) }
                    AndroidView(factory = { viewContext ->
                        object : View(viewContext) {
                            private var alternating = false
                            override fun onDraw(canvas: Canvas) {
                                if (deliberateDelay.get()) SystemClock.sleep(41L)
                                alternating = !alternating
                                canvas.drawColor(if (alternating) Color.rgb(44, 68, 92) else Color.rgb(61, 81, 101))
                                if (keepDrawing.get()) postInvalidateOnAnimation()
                            }
                        }
                    }, modifier = Modifier.fillMaxSize())
                }
            }
            assertTrue("An ordinary visible window initially uses the saved full budget",
                await(5_000L) { observed.get() == GlassQualityBudget.FULL })
            deliberateDelay.set(true)
            assertTrue("Repeated real Window deadlines from owned slow drawing lower the effective filter",
                await(14_000L) { observed.get()?.let { it != GlassQualityBudget.FULL } == true })
            assertTrue(ScanDiagnostics().report(0, 35, glassDeadline = latestGlassDeadlineAdjustment)
                .contains("sustained missed Android UI deadlines"))
            deliberateDelay.set(false)
            assertTrue("Sustained healthy frames return to the original cap",
                await(15_000L) { observed.get() == GlassQualityBudget.FULL })
            assertTrue(ScanDiagnostics().report(0, 35, glassDeadline = latestGlassDeadlineAdjustment)
                .contains("sustained recovered Android UI deadlines"))
            assertEquals("No synthetic frame timing changes the saved appearance", GlassQualityBudget.FULL, normal.qualityBudget)
            assertTrue(normal.amoledBackgrounds)
            instrument.runOnMainSync { visible.value = false }
            deliberateDelay.set(true)
            SystemClock.sleep(3_600L)
            assertEquals("No quality cap is applied when this capture path is inactive", GlassQualityBudget.FULL, observed.get())
        } finally {
            keepDrawing.set(false)
            deliberateDelay.set(false)
            instrument.runOnMainSync { activity.finish() }
        }
    }

    private fun await(timeoutMs: Long, ready: () -> Boolean): Boolean {
        val deadline = SystemClock.uptimeMillis() + timeoutMs
        do {
            if (ready()) return true
            SystemClock.sleep(30L)
        } while (SystemClock.uptimeMillis() < deadline)
        return false
    }
}
