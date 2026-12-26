package com.mangoloads.player.ui.glass

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.FrameMetrics
import android.view.Window
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle

internal data class GlassDeadlineDiagnostic(val cap: GlassQualityBudget, val recovered: Boolean)

@Volatile
internal var latestGlassDeadlineAdjustment: GlassDeadlineDiagnostic? = null
    private set

@Composable
internal fun rememberSustainedGlassBudget(window: Window?, lifecycle: Lifecycle, requested: Boolean): GlassQualityBudget {
    val state by lifecycle.currentStateFlow.collectAsState()
    if (window == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return GlassQualityBudget.FULL
    return observeSustainedGlassBudget(window, requested && state.isAtLeast(Lifecycle.State.RESUMED))
}

@RequiresApi(Build.VERSION_CODES.S)
@Composable
private fun observeSustainedGlassBudget(window: Window, enabled: Boolean): GlassQualityBudget {
    var budget by remember(window, enabled) { mutableStateOf(GlassQualityBudget.FULL) }
    if (!enabled) return budget
    DisposableEffect(window, enabled) {
        val policy = SustainedGlassBudget()
        var listening = true
        val listener = Window.OnFrameMetricsAvailableListener { _, metrics, dropped ->
            // Android reuses the metrics object. Read only system numbers inside this callback.
            if (listening && metrics.getMetric(FrameMetrics.FIRST_DRAW_FRAME) != 1L) {
                val totalNs = metrics.getMetric(FrameMetrics.TOTAL_DURATION)
                val deadlineNs = metrics.getMetric(FrameMetrics.DEADLINE)
                com.mangoloads.player.ui.privacy.uiFrameDeadlineSamples.record(totalNs, deadlineNs, dropped)
                com.mangoloads.player.ui.privacy.uiFrameStageSamples.record(
                    totalNs = totalNs,
                    layoutMeasureNs = metrics.getMetric(FrameMetrics.LAYOUT_MEASURE_DURATION),
                    drawNs = metrics.getMetric(FrameMetrics.DRAW_DURATION),
                    syncNs = metrics.getMetric(FrameMetrics.SYNC_DURATION),
                    commandIssueNs = metrics.getMetric(FrameMetrics.COMMAND_ISSUE_DURATION),
                    swapBuffersNs = metrics.getMetric(FrameMetrics.SWAP_BUFFERS_DURATION),
                    deadlineNs = deadlineNs,
                    droppedReports = dropped,
                )
            }
            if (listening && metrics.getMetric(FrameMetrics.FIRST_DRAW_FRAME) != 1L) {
                policy.record(
                    metrics.getMetric(FrameMetrics.TOTAL_DURATION),
                    metrics.getMetric(FrameMetrics.DEADLINE),
                    SystemClock.uptimeMillis(), dropped,
                )?.let { cap ->
                    // Retain only the last coarse change for the explicit local diagnostic copy.
                    latestGlassDeadlineAdjustment = GlassDeadlineDiagnostic(cap, cap.ordinal > budget.ordinal)
                    budget = cap
                }
            }
        }
        val registered = try {
            window.addOnFrameMetricsAvailableListener(listener, Handler(Looper.getMainLooper()))
            true
        } catch (_: IllegalStateException) {
            false
        } catch (_: IllegalArgumentException) {
            false
        }
        onDispose {
            listening = false
            if (registered) window.removeOnFrameMetricsAvailableListener(listener)
        }
    }
    return budget
}

/** Apply the lower cap as an effective view only. Full restores the input appearance exactly. */
internal fun PlayerAppearance.withSustainedGlassBudget(cap: GlassQualityBudget): PlayerAppearance =
    if (qualityBudget.ordinal <= cap.ordinal) this else with(
        GlassAdjustment.GRAPHICS_QUALITY,
        when (cap) {
            GlassQualityBudget.LIGHT -> .25f
            GlassQualityBudget.BALANCED -> .5f
            GlassQualityBudget.FULL -> 1f
        },
    )

internal fun Context.windowForGlassBudget(): Window? = generateSequence(this) { context ->
    (context as? ContextWrapper)?.baseContext?.takeUnless { it === context }
}.filterIsInstance<Activity>().firstOrNull()?.window

// Deterministic visual tests can hold a quality tier while the adaptive policy is tested separately.
internal val LocalGlassBudgetOverride = androidx.compose.runtime.staticCompositionLocalOf<GlassQualityBudget?> { null }
