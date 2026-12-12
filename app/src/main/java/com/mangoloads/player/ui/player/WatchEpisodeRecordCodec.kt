package com.mangoloads.player.ui.player

import com.mangoloads.player.ui.library.WatchMatchEvidence
import com.mangoloads.player.ui.library.WatchPublicIdentity
import com.mangoloads.player.ui.library.WatchPublicMatch
import java.io.IOException
import java.nio.ByteBuffer

/** Bounded public episode identity inside an already-authenticated BRW6 checkpoint. */
internal object WatchEpisodeRecordCodec {
    private const val FIXED = 2 + 2 + 2 // origin, string length, unsigned season and episode
    const val MIN_BYTES = FIXED + 9
    const val MAX_BYTES = FIXED + 14

    fun encode(match: WatchPublicMatch): ByteArray {
        val ep = match.identity
        val season = ep.season
        val episode = ep.episode
        if (!ep.isSeries || season == null || episode == null) throw IOException("Expected an archived episode")
        val id = ep.imdbId.encodeToByteArray()
        if (id.size !in 9..14) throw IOException("Invalid archived episode identity")
        val origin = when (match.provenance) {
            WatchMatchEvidence.USER_CONFIRMED -> 1
            WatchMatchEvidence.CACHED_LOCAL_SIDECAR -> 2
            WatchMatchEvidence.CACHED_CATALOGUE_MATCH -> 3
        }
        return ByteBuffer.allocate(FIXED + id.size).put(origin.toByte()).put(id.size.toByte()).put(id)
            .putShort(season.toShort()).putShort(episode.toShort()).array()
    }

    fun decode(fields: ByteArray): WatchPublicMatch {
        if (fields.size !in MIN_BYTES..MAX_BYTES) throw IOException("Invalid archived episode size")
        val input = ByteBuffer.wrap(fields)
        val origin = when (input.get().toInt()) {
            1 -> WatchMatchEvidence.USER_CONFIRMED
            2 -> WatchMatchEvidence.CACHED_LOCAL_SIDECAR
            3 -> WatchMatchEvidence.CACHED_CATALOGUE_MATCH
            else -> throw IOException("Unknown archived episode evidence")
        }
        val size = input.get().toInt()
        if (size !in 9..14 || fields.size != FIXED + size) throw IOException("Invalid archived episode ID size")
        val id = ByteArray(size).also { input.get(it) }.decodeToString()
        val season = input.short.toInt() and 0xffff
        val episode = input.short.toInt() and 0xffff
        val identity = WatchPublicIdentity.fromMatch(id, true, season, episode)
            ?: throw IOException("Invalid archived episode identity")
        return WatchPublicMatch(identity, origin)
    }
}
