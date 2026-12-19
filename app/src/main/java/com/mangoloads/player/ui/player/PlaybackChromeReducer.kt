package com.mangoloads.player.ui.player

/** Visibility and pointer ownership are independent of playback and rendering. */
internal enum class ChromeVisibility { HIDDEN, REVEALING, VISIBLE, HIDING }

internal sealed interface ChromeInteraction {
    data object Idle : ChromeInteraction
    data class Press(val pointer: Long, val target: String, val armed: Boolean = true) : ChromeInteraction
    data class Repeating(val pointer: Long, val target: String, val armed: Boolean = true) : ChromeInteraction
    data object Scrub : ChromeInteraction
    data object SideAdjust : ChromeInteraction
    data object Menu : ChromeInteraction
    data object Locked : ChromeInteraction
}

internal data class PlaybackChromeReduction(
    val visibility: ChromeVisibility = ChromeVisibility.VISIBLE,
    val interaction: ChromeInteraction = ChromeInteraction.Idle,
    val transition: Long = 0L,
) {
    val visible: Boolean get() = visibility == ChromeVisibility.VISIBLE || visibility == ChromeVisibility.REVEALING
}

internal sealed interface ChromeEvent {
    data class Visibility(val show: Boolean) : ChromeEvent
    data class Settled(val transition: Long) : ChromeEvent
    data class Down(val pointer: Long, val target: String) : ChromeEvent
    data class Move(val pointer: Long, val inside: Boolean, val consumed: Boolean) : ChromeEvent
    data class Repeat(val pointer: Long) : ChromeEvent
    data class Up(val pointer: Long) : ChromeEvent
    data class Mode(val interaction: ChromeInteraction) : ChromeEvent
    data object Cancel : ChromeEvent
    data object Lock : ChromeEvent
    data object Unlock : ChromeEvent
}

/** Activation is returned as an effect and is never produced by animation completion. */
internal data class ChromeDecision(val state: PlaybackChromeReduction, val activate: String? = null)

internal object PlaybackChromeReducer {
    fun reduce(state: PlaybackChromeReduction, event: ChromeEvent): ChromeDecision {
        fun visibility(show: Boolean): PlaybackChromeReduction {
            if (state.visible == show) return state
            return state.copy(
                visibility = if (show) ChromeVisibility.REVEALING else ChromeVisibility.HIDING,
                transition = state.transition + 1,
            )
        }
        val next = when (event) {
            is ChromeEvent.Visibility -> if (state.interaction == ChromeInteraction.Locked && event.show) state
                else visibility(event.show)
            is ChromeEvent.Settled -> if (event.transition != state.transition) state else state.copy(
                visibility = when (state.visibility) {
                    ChromeVisibility.REVEALING -> ChromeVisibility.VISIBLE
                    ChromeVisibility.HIDING -> ChromeVisibility.HIDDEN
                    else -> state.visibility
                },
            )
            ChromeEvent.Lock -> visibility(false).copy(interaction = ChromeInteraction.Locked)
            ChromeEvent.Unlock -> visibility(true).copy(interaction = ChromeInteraction.Idle)
            is ChromeEvent.Mode -> if (state.interaction == ChromeInteraction.Locked) state
                else if (event.interaction == ChromeInteraction.Idle || event.interaction == ChromeInteraction.Scrub ||
                    event.interaction == ChromeInteraction.SideAdjust || event.interaction == ChromeInteraction.Menu)
                    state.copy(interaction = event.interaction) else state
            ChromeEvent.Cancel -> if (state.interaction == ChromeInteraction.Locked) state
                else state.copy(interaction = ChromeInteraction.Idle)
            is ChromeEvent.Down -> if (state.interaction == ChromeInteraction.Idle)
                state.copy(interaction = ChromeInteraction.Press(event.pointer, event.target)) else state
            is ChromeEvent.Move -> {
                val interaction = when (val p = state.interaction) {
                    is ChromeInteraction.Press -> if (p.pointer == event.pointer)
                        p.copy(armed = p.armed && event.inside && !event.consumed) else p
                    is ChromeInteraction.Repeating -> if (p.pointer == event.pointer)
                        p.copy(armed = p.armed && event.inside && !event.consumed) else p
                    else -> p
                }
                state.copy(interaction = interaction)
            }
            is ChromeEvent.Repeat -> {
                val p = state.interaction
                if (p is ChromeInteraction.Press && p.pointer == event.pointer && p.armed)
                    state.copy(interaction = ChromeInteraction.Repeating(p.pointer, p.target)) else state
            }
            is ChromeEvent.Up -> {
                val p = state.interaction
                if (p is ChromeInteraction.Press && p.pointer == event.pointer)
                    return ChromeDecision(state.copy(interaction = ChromeInteraction.Idle), p.target.takeIf { p.armed })
                if (p is ChromeInteraction.Repeating && p.pointer == event.pointer)
                    state.copy(interaction = ChromeInteraction.Idle) else state
            }
        }
        return ChromeDecision(next)
    }
}
