/*
 * Pull resistance and return spring adapted from brrMusic 20be225 (GPL-3.0),
 * which credits Convx's IosOverscroll.kt: https://github.com/cosmictaserdev-creator/Convx
 */
package com.mangoloads.player.ui.cinema

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.foundation.OverscrollEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

/** A visual pull affordance. Only the leading vertical artwork zooms. */
internal class ArtworkOverscroll(private val maximumPull: Float) : OverscrollEffect {
    private val pull = mutableFloatStateOf(0f)
    private val resistance = ArtworkPullResistance(maximumPull)
    private var returnSpring: Job? = null

    val pullDownPx: Float
        get() = resistance.visible(pull.floatValue)

    override val isInProgress: Boolean get() = pull.floatValue > 0f

    // There is no scroll-container effect to draw or place. The artwork observes pullDownPx.
    override val node: Modifier.Node = object : Modifier.Node() {}

    override fun applyToScroll(
        delta: Offset,
        source: NestedScrollSource,
        performScroll: (Offset) -> Offset,
    ): Offset {
        if (source != NestedScrollSource.UserInput) return performScroll(delta)
        returnSpring?.cancel()

        // Pay the displayed displacement, not the larger unresisted drag debt.
        // Any remaining movement reaches the normal scroll immediately.
        val repayment = resistance.repay(pull.floatValue, -delta.y)
        val paid = repayment.consumed
        pull.floatValue = repayment.raw
        val remaining = Offset(delta.x, delta.y + paid)
        val consumed = performScroll(remaining)
        val pullAdded = (remaining.y - consumed.y).coerceAtLeast(0f)
        pull.floatValue += pullAdded
        return Offset(consumed.x, consumed.y - paid + pullAdded)
    }

    override suspend fun applyToFling(
        velocity: Velocity,
        performFling: suspend (Velocity) -> Velocity,
    ) {
        val consumed = performFling(velocity)
        if (!isInProgress) return

        returnSpring?.cancel()
        val remaining = (velocity.y - consumed.y).coerceIn(-10_000f, 10_000f)
        coroutineScope {
            val springJob = launch {
                animate(
                    initialValue = pull.floatValue,
                    targetValue = 0f,
                    initialVelocity = remaining,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = if (remaining > 5_000f) 130f else 247f,
                    ),
                ) { value, _ -> pull.floatValue = value.coerceAtLeast(0f) }
            }
            returnSpring = springJob
            springJob.join()
            if (returnSpring === springJob) returnSpring = null
        }
    }
}

@Composable
internal fun rememberArtworkOverscroll(enabled: Boolean): ArtworkOverscroll? {
    val maximumPull = with(LocalDensity.current) { 140.dp.toPx() }
    return remember(enabled, maximumPull) {
        if (enabled) ArtworkOverscroll(maximumPull) else null
    }
}

internal fun Modifier.zoomArtworkOnPull(pull: () -> Float): Modifier = drawWithContent {
    val distance = pull()
    if (distance > 0f && size.height > 0f) {
        val zoom = 1f + distance / size.height
        scale(zoom, zoom, pivot = Offset(size.width / 2f, 0f)) { this@drawWithContent.drawContent() }
    } else {
        drawContent()
    }
}

/** Gives the enlarged artwork smooth GPU-only pull scaling without triggering relayouts. */
internal fun Modifier.reserveArtworkPull(pull: () -> Float): Modifier = graphicsLayer {
    val extra = pull().coerceAtLeast(0f)
    if (extra > 0f && size.height > 0f) {
        val zoom = 1f + (extra / size.height) * 0.6f
        scaleX = zoom
        scaleY = zoom
        transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 0f)
        translationY = extra * 0.15f
    } else {
        scaleX = 1f
        scaleY = 1f
        translationY = 0f
    }
}
