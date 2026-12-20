package com.mangoloads.player.ui.cinema

import androidx.compose.runtime.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import io.github.batmancpu.mangoglass.EdgeMotion

@Stable
internal class MangoScrollEdge(limit: Float) {
    private val motion=EdgeMotion(limit)
    var pose by mutableStateOf(motion.pose())
        private set
    var generation by mutableIntStateOf(0)
        private set
    val connection=object : NestedScrollConnection {
        override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
            pose=motion.scroll(-consumed.y,-available.y)
            generation++
            return Offset.Zero
        }
        override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
            motion.fling(-available.y)
            generation++
            return Velocity.Zero
        }
    }
    fun advance(dt: Float): Boolean {
        pose=motion.advance(dt)
        return pose.strength != 0f
    }
}

@Composable
internal fun rememberMangoScrollEdge(key: Any): MangoScrollEdge {
    val limit=with(LocalDensity.current) { 32.dp.toPx() }
    val edge=remember(key,limit) { MangoScrollEdge(limit) }
    LaunchedEffect(edge,edge.generation) {
        if (edge.pose.strength != 0f) {
            var last=withFrameNanos { it }
            while (true) {
                val now=withFrameNanos { it }
                if (!edge.advance((now-last)/1e9f)) break
                last=now
            }
        }
    }
    return edge
}
