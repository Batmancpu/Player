package com.mangoloads.player.ui.library

import com.mangoloads.player.ui.player.WatchEditionIdentity
import java.time.LocalDate
import java.util.Locale

/** Use first observation from a completed scan, not the provider's file date or a resume date. */
internal fun recentlyIndexedTitles(
    tree: String,
    titles: List<LocalTitle>,
    history: IndexObservationHistory,
    checkActive: () -> Unit = {},
): List<LocalTitle> {
    val reference = history.lastTrustedDay ?: return emptyList()
    if (reference.year !in 2000..2200 || history.editions.isEmpty()) return emptyList()
    val firstEligibleDay = reference.minusDays(29)
    var visited = 0
    val candidates = titles.mapNotNull { title ->
        var newestAddition: LocalDate? = null
        for (media in title.files) {
            if ((visited++ and 255) == 0) checkActive()
            if (media.kind != LocalMediaKind.VIDEO) continue
            val size = media.sizeBytes ?: continue
            val modified = media.modifiedAtEpochMs ?: continue
            val identity = WatchEditionIdentity.fromVerifiedDocument(tree, media.documentId, size, modified) ?: continue
            val observation = history.editions[identity]?.takeIf { it.presentAtLastCompleteScan } ?: continue
            val day = observation.firstObservedDay?.takeIf { it in firstEligibleDay..reference } ?: continue
            if (newestAddition == null || day > newestAddition) newestAddition = day
        }
        // A show receives one poster when it gains a genuinely new indexed episode.
        newestAddition?.let { title to it }
    }
    return candidates.sortedWith(compareByDescending<Pair<LocalTitle, LocalDate>> { it.second }
        .thenBy { it.first.title.lowercase(Locale.ROOT) }.thenBy { it.first.key })
        .take(24).map { it.first }
}
