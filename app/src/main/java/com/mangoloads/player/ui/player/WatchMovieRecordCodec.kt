package com.mangoloads.player.ui.player

import com.mangoloads.player.ui.library.RevisionBoundMovieWatchMetadata
import com.mangoloads.player.ui.library.WatchMatchEvidence
import com.mangoloads.player.ui.library.WatchPublicArtwork
import com.mangoloads.player.ui.library.WatchPublicIdentity
import com.mangoloads.player.ui.library.WatchPublicMatch
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.IOException

/** Bounded typed movie fields inside the authenticated archive, never an untrusted JSON blob. */
internal object WatchMovieRecordCodec {
    const val MAX_BYTES = 1_560

    fun encode(snapshot: RevisionBoundMovieWatchMetadata): ByteArray {
        val bytes = ByteArrayOutputStream()
        DataOutputStream(bytes).use { out ->
            require(!snapshot.match.identity.isSeries)
            out.writeUTF(snapshot.match.identity.imdbId)
            out.writeByte(when (snapshot.match.provenance) {
                WatchMatchEvidence.USER_CONFIRMED -> 1
                WatchMatchEvidence.CACHED_LOCAL_SIDECAR -> 2
                WatchMatchEvidence.CACHED_CATALOGUE_MATCH -> 3
            })
            listOf(snapshot.poster, snapshot.backdrop, snapshot.logo).forEach { art ->
                out.writeUTF(art?.takeIf { it.belongsTo(snapshot.match.identity) }?.url.orEmpty())
            }
        }
        return bytes.toByteArray().also { if (it.size > MAX_BYTES) throw IOException("Oversized movie metadata") }
    }

    fun decode(fields: ByteArray): RevisionBoundMovieWatchMetadata {
        if (fields.size !in 1..MAX_BYTES) throw IOException("Invalid movie metadata size")
        DataInputStream(ByteArrayInputStream(fields)).use { input ->
            val id = WatchPublicIdentity.fromMatch(input.readUTF(), isSeries = false)
                ?: throw IOException("Invalid public movie ID")
            val evidence = when (input.readUnsignedByte()) {
                1 -> WatchMatchEvidence.USER_CONFIRMED
                2 -> WatchMatchEvidence.CACHED_LOCAL_SIDECAR
                3 -> WatchMatchEvidence.CACHED_CATALOGUE_MATCH
                else -> throw IOException("Invalid movie match evidence")
            }
            fun art(): WatchPublicArtwork? {
                val url = input.readUTF()
                if (url.isEmpty()) return null
                val reference = WatchPublicArtwork.fromCachedReference(url)
                    ?: throw IOException("Invalid public artwork reference")
                // BRW4 could retain another valid title's art. Preserve the authenticated history,
                // but never use mismatched artwork in Replay.
                return reference.takeIf { it.belongsTo(id) }
            }
            val snapshot = RevisionBoundMovieWatchMetadata(WatchPublicMatch(id, evidence), art(), art(), art())
            if (input.read() != -1) throw IOException("Unexpected movie metadata fields")
            return snapshot
        }
    }
}
