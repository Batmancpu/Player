package com.mangoloads.player.ui.library

import android.net.Uri

internal fun isPortraitArtwork(width: Int, height: Int): Boolean = width > 0 && height > width

// Usable local portrait first, then approved remote poster, then other local candidates.
internal fun heroPosterQuality(width: Int, height: Int): Int = when {
    !isPortraitArtwork(width, height) -> 0
    width >= 480 -> 2
    else -> 1
}

internal data class LocalHeroPosterCandidate(val uri: Uri, val width: Int, val height: Int, val textless: Boolean = false) {
    val preferred: Boolean get() = heroPosterQuality(width, height) == 2
}

/** An explicit textless portrait can pair with a separate title mark; otherwise retain the established order. */
internal fun orderHeroPosters(
    local: List<LocalHeroPosterCandidate>, remotePoster: String?, preferTextless: Boolean,
): List<Any> = buildList<Any> {
    if (preferTextless) {
        addAll(local.filter { it.textless && isPortraitArtwork(it.width, it.height) }.map { it.uri })
    }
    val ordinary = local.filterNot { it.textless }
    addAll(ordinary.filter { it.preferred }.map { it.uri })
    remotePoster?.takeIf(String::isNotBlank)?.let(::add)
    addAll(ordinary.filterNot { it.preferred }.map { it.uri })
}.distinct()
