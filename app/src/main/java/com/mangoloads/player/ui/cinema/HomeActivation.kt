package com.mangoloads.player.ui.cinema

/** Explicit activation is independent of passive scroll-driven dock collapse. */
internal enum class HomeActivationAction { EXPAND, RETURN_TO_TOP, ARM, REFRESH, NONE }

internal data class HomeActivationState(val armedUntilMs: Long? = null) {
    fun activate(
        compact: Boolean,
        atTop: Boolean,
        returning: Boolean,
        refreshBusy: Boolean,
        nowMs: Long,
        doubleTapMs: Long,
    ): Pair<HomeActivationAction, HomeActivationState> {
        val clear = HomeActivationState()
        if (compact) return HomeActivationAction.EXPAND to
            if (atTop && !refreshBusy) armAfterStep(nowMs) else clear
        if (returning || !atTop) return HomeActivationAction.RETURN_TO_TOP to clear
        if (refreshBusy) return HomeActivationAction.NONE to clear
        if (armedUntilMs != null && nowMs <= armedUntilMs) return HomeActivationAction.REFRESH to clear
        return HomeActivationAction.ARM to HomeActivationState(nowMs + doubleTapMs.coerceAtLeast(1L))
    }

    companion object {
        fun armAfterStep(nowMs: Long): HomeActivationState = HomeActivationState(nowMs + 1_500L)
    }
}
