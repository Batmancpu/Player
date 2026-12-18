package com.mangoloads.player.ui.privacy

import java.util.Locale

internal data class DiagnosticPixels(val width: Int, val height: Int)
internal data class DiagnosticInsets(val left: Int, val top: Int, val right: Int, val bottom: Int)
internal enum class DiagnosticThermal { NONE, LIGHT, MODERATE, SEVERE, CRITICAL, EMERGENCY, SHUTDOWN }

/** Only observations safe to include in the explicitly copied local report. */
internal data class DeviceRuntimeDiagnostic(
    val sourceCommit: String?,
    val displayMode: DiagnosticPixels?,
    val renderedWindow: DiagnosticPixels?,
    val insets: DiagnosticInsets?,
    val refreshHz: Float?,
    val densityDpi: Int?,
    val powerSaver: Boolean?,
    val systemAnimationScale: Float?,
    val effectiveReducedMotion: Boolean?,
    val thermal: DiagnosticThermal?,
    val heapUsedBytes: Long?,
    val heapLimitBytes: Long?,
    val deviceManufacturer: String? = null,
    val deviceModel: String? = null,
    val chipsetVendor: String? = null,
    val chipsetModel: String? = null,
    val nativeHeapBytes: Long? = null,
) {
    fun appendTo(output: StringBuilder) = with(output) {
        appendLine("Observed runtime:")
        appendLine("  Source commit: ${sourceCommit?.takeIf(sha::matches) ?: UNKNOWN}")
        appendLine("  Build hardware class: ${hardware(deviceManufacturer)} / ${hardware(deviceModel)}")
        appendLine("  Chipset class: ${hardware(chipsetVendor)} / ${hardware(chipsetModel)}")
        appendLine("  Display mode: ${pixels(displayMode)}")
        appendLine("  Rendered window: ${pixels(renderedWindow)}")
        val margins = insets?.takeIf { listOf(it.left, it.top, it.right, it.bottom).all { n -> n in 0..MAX_PX } }
        appendLine("  System/cutout insets (left/top/right/bottom px): ${margins?.let { "${it.left}/${it.top}/${it.right}/${it.bottom}" } ?: UNKNOWN}")
        appendLine("  Display refresh (not rendered FPS): ${decimal(refreshHz, 1f..1_000f, " Hz")}")
        appendLine("  Logical density: ${densityDpi?.takeIf { it in 1..3_000 }?.let { "$it dpi" } ?: UNKNOWN}")
        appendLine("  System battery saver: ${flag(powerSaver)}")
        appendLine("  System animator scale: ${decimal(systemAnimationScale, 0f..100f, "x")}")
        appendLine("  App reduced motion: ${flag(effectiveReducedMotion)}")
        appendLine("  Thermal status: ${thermal?.name ?: UNKNOWN}")
        val maximum = heapLimitBytes?.takeIf { it > 0 }
        val used = heapUsedBytes?.takeIf { maximum != null && it in 0..maximum }
        appendLine("  JVM heap used / limit: ${used?.let { "${it / MIB} MiB" } ?: UNKNOWN} / ${maximum?.let { "${it / MIB} MiB" } ?: UNKNOWN}")
        appendLine("  Native heap allocated: ${nativeHeapBytes?.takeIf { it >= 0 }?.let { "${it / MIB} MiB" } ?: UNKNOWN}")
    }

    private companion object {
        const val UNKNOWN = "unknown"
        const val MAX_PX = 65_536
        const val MIB = 1_048_576L
        val sha = Regex("[a-f0-9]{40}")
        val modelLabel = Regex("[A-Za-z0-9][A-Za-z0-9 ._+()-]{0,47}")
        fun hardware(value: String?): String =
            value?.takeIf { modelLabel.matches(it) && !it.equals(UNKNOWN, true) } ?: UNKNOWN

        fun pixels(value: DiagnosticPixels?): String = value
            ?.takeIf { it.width in 1..MAX_PX && it.height in 1..MAX_PX }
            ?.let { "${it.width}x${it.height} px" } ?: UNKNOWN
        fun decimal(value: Float?, range: ClosedFloatingPointRange<Float>, unit: String): String =
            value?.takeIf { it.isFinite() && it in range }
                ?.let { String.format(Locale.ROOT, "%.2f", it) + unit } ?: UNKNOWN
        fun flag(value: Boolean?): String = when (value) {
            true -> "on"
            false -> "off"
            null -> UNKNOWN
        }
    }
}
