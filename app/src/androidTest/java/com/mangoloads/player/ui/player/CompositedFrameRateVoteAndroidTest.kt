package com.mangoloads.player.ui.player

import android.content.Intent
import android.os.SystemClock
import android.view.SurfaceView
import android.widget.FrameLayout
import androidx.test.platform.app.InstrumentationRegistry
import com.mangoloads.player.ui.library.PreviewTestActivity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CompositedFrameRateVoteAndroidTest {
    @Test(timeout = 35_000)
    fun appliesCompatibleRequestAndClearsItOnNeutralAndSurfaceLoss() {
        val instrument = InstrumentationRegistry.getInstrumentation()
        val ctx = instrument.targetContext
        val host = instrument.startActivitySync(Intent(ctx, PreviewTestActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)) as PreviewTestActivity
        var installed: SurfaceView? = null
        var vote: CompositedFrameRateVote? = null
        try {
            instrument.runOnMainSync {
                val view = SurfaceView(host)
                installed = view
                vote = CompositedFrameRateVote(view.holder) { view.display }
                host.setContentView(view)
            }
            fun await(check: (CompositedFrameRateVote, SurfaceView) -> Boolean): Boolean {
                val end = SystemClock.uptimeMillis() + 6_000L
                do {
                    var observed = false
                    instrument.runOnMainSync { observed = check(checkNotNull(vote), checkNotNull(installed)) }
                    if (observed) return true
                    SystemClock.sleep(40L)
                } while (SystemClock.uptimeMillis() < end)
                return false
            }
            assertTrue("A valid visible Android compositor surface is required",
                await { _, view -> view.holder.surface.isValid && view.display != null && view.hasWindowFocus() })
            var content = 0f
            instrument.runOnMainSync {
                val refresh = checkNotNull(checkNotNull(installed).display).mode.refreshRate
                content = if (refresh >= 45f) refresh / 2f else refresh
                assertTrue("Test cadence must be a measurable normal content rate: $content", content in 15f..120f)
                checkNotNull(vote).update(content)
            }
            assertTrue("Surface accepted the current-resolution content-rate request",
                await { actual, _ -> actual.recordedRequest == content })
            instrument.runOnMainSync {
                checkNotNull(vote).update(Float.NaN)
                assertEquals("Unknown/neutral state clears the previous surface request",
                    0f, checkNotNull(vote).recordedRequest, 0f)
                checkNotNull(vote).update(content)
            }
            assertTrue("An observed supported rate can be requested again", await { actual, _ -> actual.recordedRequest == content })
            instrument.runOnMainSync { host.setContentView(FrameLayout(host)) }
            assertTrue("A destroyed surface cannot retain the app's advisory vote",
                await { actual, view -> actual.recordedRequest == 0f && !view.holder.surface.isValid })
        } finally {
            instrument.runOnMainSync {
                vote?.close()
                host.finish()
            }
        }
    }
}
