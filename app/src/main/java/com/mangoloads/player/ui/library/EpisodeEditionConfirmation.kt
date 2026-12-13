package com.mangoloads.player.ui.library

import com.mangoloads.player.ui.player.WatchEditionIdentity
import java.nio.ByteBuffer
import java.security.MessageDigest

/**
 * Structural candidates for a local confirmation screen, not proof. A season/episode
 * filename alone never records an association or becomes an archive or subtitle ID.
 */
internal class EpisodeEditionCandidates private constructor(
    val slotKey: String,
    val filesByRevision: Map<String, DiscoveredLocalMedia>,
    val knownYearsByRevision: Map<String, Int?>,
) {
    /** Accept only the exact subset checked in the matching episode dialog. */
    fun explicitlyConfirm(tokens: Set<String>): LocalEpisodeEditionConfirmation? {
        if (tokens.size !in 2..MAX_COPIES || !filesByRevision.keys.containsAll(tokens)) return null
        if (tokens.mapNotNull { knownYearsByRevision[it] }.toSet().size > 1) return null
        return LocalEpisodeEditionConfirmation(tokens.sorted(), preferredRevision = null)
    }

    companion object {
        const val MAX_COPIES = 16
        fun forSlot(
            tree: String,
            seriesKey: String,
            season: Int,
            episode: Int,
            currentFiles: List<DiscoveredLocalMedia>,
        ): EpisodeEditionCandidates? {
            if (tree.isBlank() || tree.length > 4_096 || !seriesKey.startsWith("series:") || seriesKey.length > 4_096 ||
                season !in 0..999 || episode !in 1..9_999 || currentFiles.size !in 2..MAX_COPIES
            ) return null
            val files = linkedMapOf<String, DiscoveredLocalMedia>()
            val years = linkedMapOf<String, Int?>()
            val documents = hashSetOf<String>()
            for (media in currentFiles) {
                val parsed = MediaNameParser.parse(media.displayName) as? ParsedMediaName.Episode ?: return null
                if (parsed.season != season || parsed.episode != episode ||
                    "series:${parsed.series.lowercase()}" != seriesKey || !documents.add(media.documentId)
                ) return null
                val revision = indexedWatchEdition(tree, media)?.cacheBindingToken() ?: continue
                files[revision] = media
                years[revision] = parsed.year
            }
            if (files.size < 2) return null
            return EpisodeEditionCandidates(opaqueEpisodeSlot(tree, seriesKey, season, episode), files.toMap(), years.toMap())
        }
    }
}

/** Local app preference only; no pathname, file label, public identity, or media bytes. */
internal data class LocalEpisodeEditionConfirmation(
    val revisions: List<String>,
    val preferredRevision: String?,
) {
    fun activeCopies(candidates: EpisodeEditionCandidates): List<DiscoveredLocalMedia> {
        if (!isWellFormed()) return emptyList()
        // Any changed/disconnected member unlinks this presentation until confirmed again.
        if (!candidates.filesByRevision.keys.containsAll(revisions)) return emptyList()
        if (revisions.mapNotNull { candidates.knownYearsByRevision[it] }.toSet().size > 1) return emptyList()
        // Preserve index copy order; storage order is only for a deterministic record.
        return candidates.filesByRevision.filterKeys { it in revisions }.values.toList()
    }

    fun chosenFile(candidates: EpisodeEditionCandidates): DiscoveredLocalMedia? {
        val copies = activeCopies(candidates)
        val chosen = preferredRevision?.let(candidates.filesByRevision::get)
        return chosen?.takeIf { it in copies } ?: copies.firstOrNull()
    }

    fun withPreferred(revision: WatchEditionIdentity): LocalEpisodeEditionConfirmation? {
        val token = revision.cacheBindingToken()
        return copy(preferredRevision = token).takeIf { token in revisions && it.isWellFormed() }
    }

    fun isWellFormed(): Boolean =
        revisions.size in 2..EpisodeEditionCandidates.MAX_COPIES &&
            revisions.distinct().size == revisions.size && revisions.all(LOCAL_EDITION_KEY::matches) &&
            (preferredRevision == null || preferredRevision in revisions)
}

internal val LOCAL_EDITION_KEY = Regex("[a-f0-9]{64}")

private fun opaqueEpisodeSlot(tree: String, seriesKey: String, season: Int, episode: Int): String {
    val digest = MessageDigest.getInstance("SHA-256")
    digest.update("brrPlayer local episode owner association v1".encodeToByteArray())
    for (part in listOf(tree, seriesKey)) {
        val bytes = part.encodeToByteArray()
        digest.update(ByteBuffer.allocate(Int.SIZE_BYTES).putInt(bytes.size).array())
        digest.update(bytes)
    }
    digest.update(ByteBuffer.allocate(2 * Int.SIZE_BYTES).putInt(season).putInt(episode).array())
    return digest.digest().joinToString("") { "%02x".format(it.toInt() and 255) }
}
