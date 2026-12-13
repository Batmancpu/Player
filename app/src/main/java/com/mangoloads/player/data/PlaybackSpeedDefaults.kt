package com.mangoloads.player.data

internal object PlaybackSpeedDefaults {
    const val FACTORY = 1f
    val options = listOf(.75f, FACTORY, 1.25f, 1.5f, 2f)

    fun isSupported(speed: Float) = speed in options

    /** Invalid old values never silently become another nonstandard playback rate. */
    fun read(value: Float): Float = if (isSupported(value)) value else FACTORY
}
