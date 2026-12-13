package com.mangoloads.player.ui.player

internal enum class DoubleTapSeekDirection { BACK, FORWARD }

/** Local control distances, not a playback preset or an adaptation of the source. */
internal class DoubleTapSeekSteps(backSeconds: Int?, forwardSeconds: Int?) {
    val backSeconds = accepted(backSeconds)
    val forwardSeconds = accepted(forwardSeconds)

    fun seconds(direction: DoubleTapSeekDirection): Int =
        if (direction == DoubleTapSeekDirection.BACK) backSeconds else forwardSeconds

    fun deltaMs(direction: DoubleTapSeekDirection): Long =
        seconds(direction) * if (direction == DoubleTapSeekDirection.BACK) -1_000L else 1_000L

    companion object {
        const val FACTORY_SECONDS = 10
        val supportedSeconds = listOf(5, 10, 15, 20, 30, 60)

        fun isSupported(seconds: Int): Boolean = seconds in supportedSeconds

        private fun accepted(value: Int?): Int = value?.takeIf(::isSupported) ?: FACTORY_SECONDS
    }
}
