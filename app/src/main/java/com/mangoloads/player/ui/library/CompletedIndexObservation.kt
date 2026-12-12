package com.mangoloads.player.ui.library

import com.mangoloads.player.ui.player.WatchEditionIdentity

/**
 * Only a complete revision-bearing scan may imply absence. If even one video is unverified,
 * defer the observation instead of misclassifying a previously confirmed edition as missing.
 */
internal fun completeObservedEditions(
    tree: String,
    fullScan: List<DiscoveredLocalMedia>,
    checkActive: () -> Unit = {},
): List<WatchEditionIdentity>? {
    val editions = ArrayList<WatchEditionIdentity>()
    for (media in fullScan) {
        checkActive()
        if (media.kind != LocalMediaKind.VIDEO) continue
        if (editions.size >= IndexObservationHistory.MAX_EDITIONS) return null
        val size = media.sizeBytes ?: return null
        val date = media.modifiedAtEpochMs ?: return null
        val verified = WatchEditionIdentity.fromVerifiedDocument(tree, media.documentId, size, date) ?: return null
        editions += verified
    }
    return editions
}
