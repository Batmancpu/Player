package com.mangoloads.player.ui.privacy

import java.util.Locale

internal data class SubmittedOpticalRange(val low: Float, val high: Float) {
    fun format(): String? {
        if (!low.isFinite() || !high.isFinite() || low < 0f || high < low || high > 65_536f) return null
        return if (low == high) String.format(Locale.ROOT, "%.2f", low)
        else String.format(Locale.ROOT, "%.2f–%.2f", low, high)
    }
}

/** Numeric uniforms submitted on one requested live draw, not measured displacement or FPS. */
internal data class LiveOpticalDiagnostic(
    val viewport: DiagnosticPixels,
    val submittedPatches: Int,
    val blurPx: SubmittedOpticalRange?,
    val requestedLensPx: SubmittedOpticalRange?,
    val cornerRadiusPx: SubmittedOpticalRange?,
    val saturation: Float?,
    val rim: Float?,
    val edgePx: Float?,
    val graphicsClass: String?,
    val scissorWidthPx: SubmittedOpticalRange?,
    val scissorHeightPx: SubmittedOpticalRange?,
    val clippedPatches: Int,
    val patchBlurTaps: Int? = null,
) {
    fun appendTo(output: StringBuilder) = with(output) {
        fun number(value: Float?, limit: Float): String =
            value?.takeIf { it.isFinite() && it in 0f..limit }?.let { String.format(Locale.ROOT, "%.2f", it) } ?: "unknown"
        val dimensions = if (viewport.width in 1..65_536 && viewport.height in 1..65_536)
            "${viewport.width}x${viewport.height} px" else "unknown"
        appendLine("  Live glass submitted draw: $dimensions; patches: ${submittedPatches.takeIf { it >= 0 } ?: "unknown"}")
        appendLine("  Live glass graphics class: ${graphicsClass?.takeIf(safeGraphics::matches) ?: "unknown"}")
        if (submittedPatches > 0) {
            patchBlurTaps?.takeIf { it == 1 || it == 5 || it == 9 }?.let {
                appendLine("  Submitted decorative blur taps: $it")
            }
            appendLine("  Submitted scissor width / height (px): ${scissorWidthPx?.format() ?: "unknown"} / ${scissorHeightPx?.format() ?: "unknown"}; clipped patches: ${clippedPatches.takeIf { it in 0..submittedPatches } ?: "unknown"}")
            appendLine("  Submitted blur / lens / radius (px): ${blurPx?.format() ?: "unknown"} / ${requestedLensPx?.format() ?: "unknown"} / ${cornerRadiusPx?.format() ?: "unknown"}")
            appendLine("  Submitted saturation / rim / edge width: ${number(saturation, 2.5f)} / ${number(rim, .65f)} / ${number(edgePx, 96f)} px")
        }
    }

    private companion object {
        val safeGraphics = Regex("[A-Za-z0-9][A-Za-z0-9 ._+(),-]{0,119}")
    }
}

/** Allocate only for an explicit diagnostic request, never on ordinary frames. */
internal class LiveOpticalDrawSample(private val viewport: DiagnosticPixels) {
    private var count = 0
    private var clipped = 0
    private var widthLow = Float.POSITIVE_INFINITY
    private var widthHigh = Float.NEGATIVE_INFINITY
    private var heightLow = Float.POSITIVE_INFINITY
    private var heightHigh = Float.NEGATIVE_INFINITY
    private var blurLow = Float.POSITIVE_INFINITY
    private var blurHigh = Float.NEGATIVE_INFINITY
    private var lensLow = Float.POSITIVE_INFINITY
    private var lensHigh = Float.NEGATIVE_INFINITY
    private var radiusLow = Float.POSITIVE_INFINITY
    private var radiusHigh = Float.NEGATIVE_INFINITY
    private var saturation: Float? = null
    private var rim: Float? = null
    private var edge: Float? = null

    fun record(
        blurPx: Float, lensPx: Float, radiusPx: Float, saturation: Float, rim: Float, edgePx: Float,
        scissorWidth: Int? = null, scissorHeight: Int? = null, wasClipped: Boolean = false,
    ) {
        count++
        if (wasClipped) clipped++
        if (scissorWidth != null && scissorWidth in 1..65_536) {
            widthLow = minOf(widthLow, scissorWidth.toFloat())
            widthHigh = maxOf(widthHigh, scissorWidth.toFloat())
        }
        if (scissorHeight != null && scissorHeight in 1..65_536) {
            heightLow = minOf(heightLow, scissorHeight.toFloat())
            heightHigh = maxOf(heightHigh, scissorHeight.toFloat())
        }
        if (blurPx.isFinite() && blurPx in .001f..24f) {
            blurLow = minOf(blurLow, blurPx)
            blurHigh = maxOf(blurHigh, blurPx)
        }
        if (lensPx.isFinite() && lensPx in 0f..96f) {
            lensLow = minOf(lensLow, lensPx)
            lensHigh = maxOf(lensHigh, lensPx)
        }
        if (radiusPx.isFinite() && radiusPx in 0f..65_536f) {
            radiusLow = minOf(radiusLow, radiusPx)
            radiusHigh = maxOf(radiusHigh, radiusPx)
        }
        this.saturation = saturation.takeIf { it.isFinite() && it in 0f..2.5f }
        this.rim = rim.takeIf { it.isFinite() && it in 0f..0.65f }
        edge = edgePx.takeIf { it.isFinite() && it in 1f..96f }
    }

    fun finish(graphicsClass: String?): LiveOpticalDiagnostic {
        fun range(min: Float, max: Float) = if (min.isFinite() && max.isFinite()) SubmittedOpticalRange(min, max) else null
        return LiveOpticalDiagnostic(
            viewport, count, range(blurLow, blurHigh), range(lensLow, lensHigh), range(radiusLow, radiusHigh),
            saturation, rim, edge, graphicsClass, range(widthLow, widthHigh), range(heightLow, heightHigh), clipped,
        )
    }
}
