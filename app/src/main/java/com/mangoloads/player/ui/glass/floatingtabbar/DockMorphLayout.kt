package com.mangoloads.player.ui.glass.floatingtabbar

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/** Only the production Cinema rail opts into this continuous path. */
internal class DockMorphState(
    val progress: () -> Float, val labels: List<String>, val iconSize: Dp,
    val homeActions: () -> List<CustomAccessibilityAction> = { emptyList() },
)
internal val LocalDockMorph = compositionLocalOf<DockMorphState?> { null }

internal fun Modifier.placeDockMorph(
    frame: (Float, Float) -> DockMorphFrame,
    bounds: (DockMorphFrame) -> DockMorphBounds,
): Modifier = layout { measurable, constraints ->
    if (!constraints.hasBoundedWidth || !constraints.hasBoundedHeight) {
        val natural = measurable.measure(constraints)
        return@layout layout(natural.width, natural.height) { natural.place(0, 0) }
    }
    val w = constraints.maxWidth
    val h = constraints.maxHeight
    val rect = bounds(frame(w.toFloat(), h.toFloat()))
    val left = rect.left.roundToInt().coerceIn(0, w)
    val top = rect.top.roundToInt().coerceIn(0, h)
    val right = rect.right.roundToInt().coerceIn(left, w)
    val bottom = rect.bottom.roundToInt().coerceIn(top, h)
    val child = measurable.measure(Constraints.fixed(right - left, bottom - top))
    layout(w, h) { child.place(left, top) }
}

/** Keep the emerging Search circle from applying a second optical pass inside the main surface. */
internal fun Modifier.maskDockSearchOverlap(frame: (Float, Float) -> DockMorphFrame): Modifier =
    drawWithCache {
        val path = Path()
        onDrawWithContent {
            val main = frame(size.width, size.height).mainMaterial
            val radius = minOf(30.dp.toPx(), main.width / 2f, main.height / 2f)
            path.reset()
            path.addRoundRect(RoundRect(Rect(main.left, main.top, main.right, main.bottom), CornerRadius(radius)))
            clipPath(path, ClipOp.Difference) { this@onDrawWithContent.drawContent() }
        }
    }
