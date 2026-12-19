package com.mangoloads.player.ui.player

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput

/** Observe ownership without consuming the child's input. Disposal releases the idle hold. */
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

/** The first pointer owns the gesture across the whole player. */
internal fun Modifier.singlePlaybackPointer(vararg ownerKeys: Any?): Modifier = pointerInput(*ownerKeys) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        android.util.Log.i("PlaybackSideProbe", "root down=${down.position} size=$size")
        do {
            val event = awaitPointerEvent(PointerEventPass.Initial)
            event.changes.filter { it.id != down.id && it.pressed }.forEach { it.consume() }
        } while (event.changes.any { it.pressed })
    }
}

/** Stable hit geometry and a reducer-backed, cancellable pointer capture. */
internal class PlaybackPointerCapture(
    private val pointer: Long,
    private val width: Float,
    private val height: Float,
    private val slop: Float,
) {
    private var state = PlaybackChromeReducer.reduce(
        PlaybackChromeReduction(), ChromeEvent.Down(pointer, "transport"),
    ).state
    val armed: Boolean get() = when (val p = state.interaction) {
        is ChromeInteraction.Press -> p.armed
        is ChromeInteraction.Repeating -> p.armed
        else -> false
    }
    val repeating: Boolean get() = state.interaction is ChromeInteraction.Repeating

    fun update(id: Long, x: Float, y: Float, consumed: Boolean): Boolean {
        if (id != pointer) return false
        val inside = x >= -slop && y >= -slop && x <= width + slop && y <= height + slop
        state = PlaybackChromeReducer.reduce(state, ChromeEvent.Move(id, inside, consumed)).state
        return true
    }

    fun startRepeat(): Boolean {
        state = PlaybackChromeReducer.reduce(state, ChromeEvent.Repeat(pointer)).state
        return repeating && armed
    }

    fun cancel() { state = PlaybackChromeReducer.reduce(state, ChromeEvent.Cancel).state }
    fun shouldActivate(): Boolean =
        PlaybackChromeReducer.reduce(state, ChromeEvent.Up(pointer)).activate != null
}
