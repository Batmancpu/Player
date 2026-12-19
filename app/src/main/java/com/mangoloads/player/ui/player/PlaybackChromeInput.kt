package com.mangoloads.player.ui.player

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput

/** Observe ownership without consuming the child's input. Disposal always releases the idle hold. */
@Composable
internal fun Modifier.observePlaybackChromePress(onChanged: (Boolean) -> Unit): Modifier {
    val changed by rememberUpdatedState(onChanged)
    return pointerInput(Unit) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            changed(true)
            try {
                do {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                } while (event.changes.any { it.id == down.id && it.pressed })
            } finally {
                changed(false)
            }
        }
    }
}

/** A stable hit cell owns one pointer. Leaving the slop permanently disarms this gesture. */
internal class PlaybackPointerCapture(
    private val pointer: Long,
    private val width: Float,
    private val height: Float,
    private val slop: Float,
) {
    var armed = true
        private set
    var repeating = false
        private set

    fun update(id: Long, x: Float, y: Float, consumed: Boolean): Boolean {
        if (id != pointer) return false
        if (consumed || x < -slop || y < -slop || x > width + slop || y > height + slop) armed = false
        return true
    }

    fun startRepeat(): Boolean {
        if (!armed) return false
        repeating = true
        return true
    }

    fun cancel() { armed = false }
    fun shouldActivate(): Boolean = armed && !repeating
}
