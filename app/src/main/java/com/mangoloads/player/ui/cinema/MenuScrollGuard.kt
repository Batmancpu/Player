package com.mangoloads.player.ui.cinema

import android.os.SystemClock
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource

/**
 * Prevents parent LazyColumn / LazyRow containers from drifting while a Water
 * popup menu is open or playing its close animation.
 */
@Stable
internal class MenuScrollGuard {
    private var blockUntilMs = 0L
    var anyMenuExpanded by mutableStateOf(false)

    fun notifyClosing(durationMs: Long = 320L) {
        blockUntilMs = SystemClock.uptimeMillis() + durationMs
    }

    val nestedScrollConnection = object : NestedScrollConnection {
        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
            if (source != NestedScrollSource.UserInput) return Offset.Zero
            val now = SystemClock.uptimeMillis()
            return if (anyMenuExpanded || now < blockUntilMs) available else Offset.Zero
        }
    }
}
