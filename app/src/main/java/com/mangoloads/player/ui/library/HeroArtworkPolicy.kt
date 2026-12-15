package com.mangoloads.player.ui.library

import android.net.Uri
import kotlin.math.abs

internal fun isPortraitArtwork(width: Int, height: Int): Boolean = width > 0 && height > width

internal fun isTitleLogoArtwork(width: Int, height: Int): Boolean =
    width in 2..8192 && height in 1..4096 && width > height

// Usable local portrait first, then approved remote poster, then other local candidates.
internal fun heroPosterQuality(width: Int, height: Int): Int = when {
    !isPortraitArtwork(width, height) -> 0
    width >= 480 -> 2
    else -> 1
}

internal enum class PortraitHeroRole(val tag: String, val targetAspect: Float) {
    HOME("homehero", .60f),
    DETAILS("detailshero", .69f),
}

internal data class LocalHeroPosterCandidate(
    val uri: Uri, val width: Int, val height: Int, val textless: Boolean = false,
    val dedicatedRole: PortraitHeroRole? = null,
) {
    val preferred: Boolean get() = heroPosterQuality(width, height) == 2
}

/** An explicit textless portrait can pair with a separate title mark; otherwise retain the established order. */
internal fun orderHeroPosters(
    local: List<LocalHeroPosterCandidate>, remotePoster: String?, preferTextless: Boolean, pinnedPoster: String? = null,
    role: PortraitHeroRole = PortraitHeroRole.DETAILS,
): List<Any> = buildList<Any> {
    val matching = local.filter { it.dedicatedRole == null || it.dedicatedRole == role }
    val aspectOrder = compareBy<LocalHeroPosterCandidate> { abs(it.width.toFloat() / it.height - role.targetAspect) }
        .thenByDescending { it.width.toLong() * it.height }
    if (pinnedPoster != null) {
        matching.firstOrNull { !it.textless && isPortraitArtwork(it.width, it.height) &&
            localPosterToken(it.uri) == pinnedPoster }?.let { add(it.uri) }
    }
    val dedicated = matching.filter { it.dedicatedRole == role && isPortraitArtwork(it.width, it.height) }
    addAll(dedicated.filter { it.preferred && (!it.textless || preferTextless) }.sortedWith(aspectOrder).map { it.uri })
    if (preferTextless) {
        addAll(matching.filter { it.textless && isPortraitArtwork(it.width, it.height) }.map { it.uri })
    }
    val ordinary = matching.filter { !it.textless && isPortraitArtwork(it.width, it.height) }
    addAll(ordinary.filter { it.preferred }.sortedWith(aspectOrder).map { it.uri })
    remotePoster?.takeIf(String::isNotBlank)?.let(::add)
    addAll(ordinary.filterNot { it.preferred }.sortedWith(aspectOrder).map { it.uri })
}.distinct()
