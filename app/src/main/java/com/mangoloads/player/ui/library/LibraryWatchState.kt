package com.mangoloads.player.ui.library

import com.mangoloads.player.ui.player.WatchEditionIdentity

internal enum class LocalWatchMark { WATCHED, UNWATCHED }

internal data class LocalWatchMarks(
    val watched: Set<String> = emptySet(),
    val unwatched: Set<String> = emptySet(),
    val hiddenContinue: Set<String> = emptySet(),
) {
    fun forEdition(edition: WatchEditionIdentity): LocalWatchMark? {
        val key = edition.cacheBindingToken()
        return when {
            key in unwatched -> LocalWatchMark.UNWATCHED
            key in watched -> LocalWatchMark.WATCHED
            else -> null
        }
    }

    fun hidesContinue(edition: WatchEditionIdentity): Boolean = edition.cacheBindingToken() in hiddenContinue

    fun withExplicitMark(editions: Set<WatchEditionIdentity>, mark: LocalWatchMark): LocalWatchMarks {
        val tokens = editions.mapTo(HashSet(editions.size)) { it.cacheBindingToken() }
        return when (mark) {
            LocalWatchMark.WATCHED -> copy(watched = watched + tokens, unwatched = unwatched - tokens)
            LocalWatchMark.UNWATCHED -> copy(watched = watched - tokens, unwatched = unwatched + tokens)
        }
    }
}

internal data class TitleWatchProgress(
    val watchedFiles: Int,
    val availableFiles: Int,
    val verifiedEditions: Set<WatchEditionIdentity>,
) {
    val allWatched: Boolean get() = availableFiles > 0 && watchedFiles == availableFiles
    val canMarkWholeTitle: Boolean get() = availableFiles > 0 && verifiedEditions.size == availableFiles
}

internal fun indexedWatchEdition(tree: String, media: DiscoveredLocalMedia): WatchEditionIdentity? {
    if (media.kind != LocalMediaKind.VIDEO) return null
    val bytes = media.sizeBytes ?: return null
    val modified = media.modifiedAtEpochMs ?: return null
    return WatchEditionIdentity.fromVerifiedDocument(tree, media.documentId, bytes, modified)
}

/** Missing metadata does not silently certify an episode as watched. */
internal fun titleWatchProgress(
    tree: String,
    title: LocalTitle,
    naturallyCompleted: Set<WatchEditionIdentity>,
    manual: LocalWatchMarks,
): TitleWatchProgress {
    val files = title.files.filter { it.kind == LocalMediaKind.VIDEO }.distinctBy(DiscoveredLocalMedia::documentId)
    val editions = files.mapNotNull { indexedWatchEdition(tree, it) }.toSet()
    val watchedCount = editions.count { edition ->
        when (manual.forEdition(edition)) {
            LocalWatchMark.WATCHED -> true
            LocalWatchMark.UNWATCHED -> false
            null -> edition in naturallyCompleted
        }
    }
    return TitleWatchProgress(watchedCount, files.size, editions)
}

/** Retain the catalogue's established order within each side of the default partition. */
internal fun watchedTitlesLast(titles: List<LocalTitle>, watchedKeys: Set<String>): List<LocalTitle> {
    if (watchedKeys.isEmpty()) return titles
    val (available, watched) = titles.partition { it.key !in watchedKeys }
    return available + watched
}
