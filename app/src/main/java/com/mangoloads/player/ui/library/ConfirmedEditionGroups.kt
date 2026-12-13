package com.mangoloads.player.ui.library

import com.mangoloads.player.ui.player.WatchEditionIdentity

/** Matches collected from local proof for this exact indexed revision. Never filename guesses. */
internal data class ConfirmedEditionEvidence(
    val revision: WatchEditionIdentity,
    val match: WatchPublicMatch,
)

/**
 * Projections only: raw library rows and their original metadata/title keys remain intact.
 * Consumers launch and resume a chosen document, never the group key or a sibling's position.
 */
internal data class ConfirmedEditionGroup(
    val identity: WatchPublicIdentity,
    val copies: List<DiscoveredLocalMedia>,
    val representativeTitle: LocalTitle,
)

internal fun confirmedEditionGroups(
    tree: String,
    orderedTitles: List<LocalTitle>,
    proofByDocument: Map<String, ConfirmedEditionEvidence>,
    checkActive: () -> Unit = {},
): List<ConfirmedEditionGroup> {
    val grouped = linkedMapOf<WatchPublicIdentity, MutableList<Pair<LocalTitle, DiscoveredLocalMedia>>>()
    val seen = hashSetOf<String>()
    for (title in orderedTitles) {
        checkActive()
        for (file in title.files) {
            checkActive()
            val proof = proofByDocument[file.documentId] ?: continue
            if (proof.match.provenance == WatchMatchEvidence.CACHED_CATALOGUE_MATCH ||
                indexedWatchEdition(tree, file) != proof.revision
            ) continue
            val identity = proof.match.identity
            if (title.isSeries != identity.isSeries) continue
            if (title.isSeries) {
                val parsed = MediaNameParser.parse(file.displayName) as? ParsedMediaName.Episode ?: continue
                if (identity.season != parsed.season || identity.episode != parsed.episode) continue
            }
            if (seen.add(file.documentId)) grouped.getOrPut(identity) { mutableListOf() }.add(title to file)
        }
    }
    return grouped.mapNotNull { (identity, copies) ->
        checkActive()
        if (copies.size < 2) null
        else ConfirmedEditionGroup(identity, copies.map { it.second }, copies.first().first)
    }
}

/** Keep the first matched position, even when the group was found via another local filename. */
internal fun collapseConfirmedMovieCopies(
    candidates: List<LocalTitle>,
    groups: List<ConfirmedEditionGroup>,
): List<LocalTitle> {
    if (groups.isEmpty()) return candidates
    val byDocument = buildMap {
        for (group in groups) {
            if (group.identity.isSeries) continue
            for (copy in group.copies) put(copy.documentId, group.representativeTitle)
        }
    }
    return candidates.map { title ->
        val document = if (title.isSeries) null else title.files.singleOrNull()?.documentId
        document?.let(byDocument::get) ?: title
    }.distinctBy(LocalTitle::key)
}

/** A changed or missing revision can never inherit the removed copy's preference. */
internal fun selectedEdition(
    tree: String,
    group: ConfirmedEditionGroup,
    chosenToken: String?,
): DiscoveredLocalMedia = group.copies.firstOrNull {
    chosenToken != null && indexedWatchEdition(tree, it)?.cacheBindingToken() == chosenToken
} ?: group.copies.first()
