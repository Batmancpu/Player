package com.mangoloads.player.data.backup

import com.mangoloads.player.ui.library.WatchPublicIdentity
import java.io.IOException
import java.nio.ByteBuffer

/**
 * A prior manual catalogue choice, deliberately without an automatic binding to a local title.
 * Applying to an edition must run through an explicit reviewed selection in the destination library.
 */
internal data class PortableManualMatch(val identity: WatchPublicIdentity) {
    init {
        require(identity.season == null && identity.episode == null)
    }
}

/** Bounded typed section for inclusion only inside an authenticated portable backup. */
internal object PortableManualMatches {
    const val MAX_RECORDS = 2_048
    private const val MAGIC = 0x42524D43 // BRMC
    private const val HEADER_BYTES = Int.SIZE_BYTES * 2
    private const val MIN_ID = 9
    private const val MAX_ID = 14
    const val MAX_BYTES = HEADER_BYTES + MAX_RECORDS * (2 + MAX_ID)

    fun encode(matches: List<PortableManualMatch>): ByteArray {
        if (matches.size > MAX_RECORDS) throw IOException("Too many portable manual matches")
        if (matches.map { it.identity.imdbId }.toSet().size != matches.size) throw IOException("Duplicate portable manual match")
        val ordered = matches.sortedBy { it.identity.groupKey }
        val size = HEADER_BYTES + ordered.sumOf { 2 + it.identity.imdbId.length }
        val result = ByteBuffer.allocate(size).putInt(MAGIC).putInt(ordered.size)
        for (row in ordered) {
            val publicId = row.identity.imdbId.encodeToByteArray()
            if (publicId.size !in MIN_ID..MAX_ID) throw IOException("Invalid portable public identity size")
            result.put(if (row.identity.isSeries) 1.toByte() else 0.toByte())
            result.put(publicId.size.toByte()).put(publicId)
        }
        return result.array()
    }

    fun decode(bytes: ByteArray): List<PortableManualMatch> {
        if (bytes.size !in HEADER_BYTES..MAX_BYTES) throw IOException("Invalid portable manual match size")
        val data = ByteBuffer.wrap(bytes)
        if (data.int != MAGIC) throw IOException("Unsupported portable manual matches")
        val count = data.int
        if (count !in 0..MAX_RECORDS || count * (MIN_ID + 2) > data.remaining()) {
            throw IOException("Invalid portable manual match count")
        }
        val keys = HashSet<String>()
        val rows = List(count) {
            if (data.remaining() < 2) throw IOException("Incomplete manual match header")
            val kind = data.get().toInt()
            val size = data.get().toInt()
            if (kind !in 0..1 || size !in MIN_ID..MAX_ID || size > data.remaining()) {
                throw IOException("Invalid portable manual match")
            }
            val id = ByteArray(size).also { data.get(it) }.decodeToString()
            val identity = WatchPublicIdentity.fromMatch(id, kind == 1)
                ?: throw IOException("Invalid portable public identity")
            if (!keys.add(identity.imdbId)) throw IOException("Duplicate portable manual match")
            PortableManualMatch(identity)
        }
        if (data.hasRemaining()) throw IOException("Unexpected bytes after manual matches")
        return rows.sortedBy { it.identity.groupKey }
    }
}
