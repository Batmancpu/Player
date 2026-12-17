package com.mangoloads.player.ui.cinema

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.unit.Velocity

/** One normalized displacement for entrance, touch, spring return and exit. */
internal class SettingsSheetMotion(reduced: Boolean) {
    var height = 0f
    var offset by mutableFloatStateOf(if (reduced) 0f else 1f)
        private set
    var dragging by mutableStateOf(false)
        private set
    var releaseCount by mutableIntStateOf(0)
        private set
    private var releaseVelocity = 0f

    fun move(delta: Float): Float {
        if (height <= 0f || delta == 0f) return 0f
        val previous = offset
        val next = (previous + delta / height).coerceIn(0f, 1f)
        if (previous != next) {
            dragging = true
            offset = next
        }
        return (next - previous) * height
    }

    fun release(velocity: Float, distanceThreshold: Float, speedThreshold: Float): Boolean {
        if (!dragging) return false
        dragging = false
        releaseCount++
        releaseVelocity = velocity / height.coerceAtLeast(1f)
        return offset > .30f || (offset * height >= distanceThreshold && velocity > speedThreshold)
    }

    suspend fun settle(open: Boolean, reduced: Boolean) {
        val target = if (open) 0f else 1f
        if (reduced) {
            offset = target
            return
        }
        val generation = releaseCount
        val velocity = releaseVelocity
        releaseVelocity = 0f
        animate(
            initialValue = offset, targetValue = target, initialVelocity = velocity,
            animationSpec = if (open && generation > 0) spring(dampingRatio = .92f, stiffness = 410f)
                else tween(if (open) 420 else 250, easing = FastOutSlowInEasing),
        ) { value, _ ->
            if (!open || (!dragging && releaseCount == generation)) offset = value.coerceIn(0f, 1f)
        }
    }
}

/** Let the list reach its top first. A reversal repays the displacement before scrolling. */
internal class SettingsSheetScroll(
    private val motion: SettingsSheetMotion,
    private val enabled: () -> Boolean,
    private val release: (Float) -> Unit,
) : NestedScrollConnection {
    override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset =
        if (enabled() && source == NestedScrollSource.UserInput && motion.dragging && available.y < 0f)
            Offset(0f, motion.move(available.y)) else Offset.Zero

    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset =
        if (enabled() && source == NestedScrollSource.UserInput && available.y > 0f)
            Offset(0f, motion.move(available.y)) else Offset.Zero

    override suspend fun onPreFling(available: Velocity): Velocity {
        if (!motion.dragging) return Velocity.Zero
        val displaced = motion.offset > 0f
        release(available.y)
        return if (displaced) Velocity(0f, available.y) else Velocity.Zero
    }
}
