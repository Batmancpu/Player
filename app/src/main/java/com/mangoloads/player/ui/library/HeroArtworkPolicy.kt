package com.mangoloads.player.ui.library

import android.net.Uri

internal fun isPortraitArtwork(width: Int, height: Int): Boolean = width > 0 && height > width

// Usable local portrait first, then approved remote poster, then other local candidates.
internal fun heroPosterQuality(width: Int, height: Int): Int = when {
    !isPortraitArtwork(width, height) -> 0
    width >= 480 -> 2
    else -> 1
}

internal data class LocalHeroPosterCandidate(val uri: Uri, val width: Int, val height: Int) {
    val preferred: Boolean get() = heroPosterQuality(width, height) == 2
}
