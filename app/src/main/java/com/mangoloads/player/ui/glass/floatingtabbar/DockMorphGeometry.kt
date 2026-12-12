package com.mangoloads.player.ui.glass.floatingtabbar

/** Pixel-space geometry shared by the lower material, foreground, and compact controls. */
internal data class DockMorphBounds(val left: Float, val top: Float, val width: Float, val height: Float) {
    val right get() = left + width
    val bottom get() = top + height
    val centerX get() = left + width / 2f
    val centerY get() = top + height / 2f
}

internal class DockMorphFrame(
    val width: Float,
    val height: Float,
    compactDiameter: Float,
    rawProgress: Float,
    private val paddingLeft: Float,
    private val paddingRight: Float,
    private val spacing: Float,
    private val count: Int,
    private val rtl: Boolean,
) {
    val progress = if (rawProgress.isFinite()) rawProgress.coerceIn(0f, 1f) else 0f
    val diameter = compactDiameter.coerceAtMost(minOf(width / 2f, height)).coerceAtLeast(0f)
    private val bodyWidth = morphLerp(width, diameter, this.progress)
    private val bodyHeight = morphLerp(height, diameter, this.progress)
    val main = DockMorphBounds(if (rtl) width - bodyWidth else 0f, height - bodyHeight, bodyWidth, bodyHeight)
    private val searchX = iconX(count - 1).coerceIn(diameter / 2f, width - diameter / 2f)
    val search = DockMorphBounds(searchX - diameter / 2f, main.centerY - diameter / 2f, diameter, diameter)
    // A softly narrowing lower surface, independent of icon layout/hit targets.
    // The .62 spring's normal first excursion is about .08; cap interruptions.
    private val contraction = if (rawProgress.isFinite())
        diameter * .045f * ((rawProgress - 1f) / .08f).coerceIn(0f, 1f) else 0f
    val mainMaterial get() = main.insetForSettle(contraction)
    val searchMaterial get() = search.insetForSettle(contraction)
    // The two capsules share a centreline; only draw the Search portion outside the main capsule.
    val searchExposed get() = this.progress > 0f && if (rtl) search.left < main.left else search.right > main.right
    val searchGap get() = (if (rtl) main.left - search.right else search.left - main.right).coerceAtLeast(0f)

    fun tabCenterX(index: Int): Float {
        val available = (width - paddingLeft - paddingRight - spacing * (count - 1)).coerceAtLeast(0f)
        val cell = available / count
        val distance = cell / 2f + index * (cell + spacing)
        return if (rtl) width - paddingRight - distance else paddingLeft + distance
    }

    fun compactX(index: Int): Float = if ((index == count - 1) != rtl) width - diameter / 2f else diameter / 2f
    fun iconX(index: Int): Float = morphLerp(tabCenterX(index), compactX(index), progress)
    fun iconY(expandedY: Float): Float = morphLerp(expandedY, height - diameter / 2f, progress)
    fun iconAlpha(index: Int, selected: Int): Float =
        if (index == compactMainIndex(selected, count) || index == count - 1) 1f
        else 1f - morphPhase(progress, .06f, .64f)
    fun labelAlpha(): Float = 1f - morphPhase(progress, .02f, .58f)
    fun compactHitBounds(index: Int, expandedY: Float): DockMorphBounds = DockMorphBounds(
        (iconX(index) - diameter / 2f).coerceIn(0f, (width - diameter).coerceAtLeast(0f)),
        (iconY(expandedY) - diameter / 2f).coerceIn(0f, (height - diameter).coerceAtLeast(0f)),
        diameter, diameter,
    )
}

private fun DockMorphBounds.insetForSettle(inset: Float): DockMorphBounds =
    if (inset <= 0f) this else DockMorphBounds(left + inset, top + inset, width - 2f * inset, height - 2f * inset)

internal fun compactMainIndex(selected: Int, count: Int = 4): Int = if (selected in 0 until count - 1) selected else 0
internal fun morphLerp(start: Float, end: Float, p: Float): Float = start + (end - start) * p
internal fun morphPhase(p: Float, start: Float, end: Float): Float {
    val t = ((p - start) / (end - start)).coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}
