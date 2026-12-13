package com.mangoloads.player.ui.player

/** Stable storage keys independent of the particular renderer or its integer resize modes. */
internal enum class PlaybackFraming(val storageKey: String) {
    FIT("fit"),
    CROP("crop"),
    STRETCH("stretch");

    companion object {
        fun read(key: String?): PlaybackFraming? = entries.firstOrNull { it.storageKey == key }
    }
}
