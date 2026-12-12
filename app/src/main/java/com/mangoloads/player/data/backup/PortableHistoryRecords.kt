package com.mangoloads.player.data.backup

import com.mangoloads.player.ui.library.WatchPublicIdentity
import com.mangoloads.player.ui.player.isWatchObservationTime
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.IOException
import java.nio.ByteBuffer
import java.security.MessageDigest
import java.util.UUID

/** Stable transfer identity derived only from a random archive-session ID, never a media/document ID. */
internal fun portableHistorySessionKey(localRandomSession: UUID): UUID {
    val domain = "brrPlayer portable history session v1".encodeToByteArray()
    val bytes = ByteBuffer.allocate(16).putLong(localRandomSession.mostSignificantBits)
        .putLong(localRandomSession.leastSignificantBits).array()
    val sha256 = MessageDigest.getInstance("SHA-256")
    sha256.update(domain)
    val digest = ByteBuffer.wrap(sha256.digest(bytes))
    return UUID(digest.long, digest.long)
}

/** No filenames, edition hashes, local URIs, artwork URLs, account IDs, or provider grants. */
internal data class PortableHistoryRecord(
    val transferKey: UUID,
    val playedMs: Long,
    val recordedAtEpochMs: Long?,
    val finalized: Boolean,
    val naturallyCompleted: Boolean,
    val title: WatchPublicIdentity?,
) {
    init {
        require(playedMs > 0)
        require(recordedAtEpochMs == null || isWatchObservationTime(recordedAtEpochMs))
    }
}

/** Versioned bounded history section for an already authenticated portable backup payload. */
internal object PortableHistoryRecords {
    const val MAX_RECORDS = 4_096
    private const val MAGIC = 0x42524831 // BRH1
    private const val HEADER_BYTES = 8
    private const val MAX_RECORD_BYTES = 16 + 8 + 8 + 1 + 1 + 1 + 14 + 4 + 4
    const val MAX_BYTES = HEADER_BYTES + MAX_RECORDS * MAX_RECORD_BYTES

    fun encode(records: List<PortableHistoryRecord>): ByteArray {
        if (records.size > MAX_RECORDS) throw IOException("History exceeds the portable limit")
        val keys = HashSet<UUID>()
        val buffer = ByteArrayOutputStream()
        DataOutputStream(buffer).use { out ->
            out.writeInt(MAGIC)
            out.writeInt(records.size)
            records.forEach { record ->
                if (!keys.add(record.transferKey)) throw IOException("Duplicate history transfer identity")
                out.writeLong(record.transferKey.mostSignificantBits)
                out.writeLong(record.transferKey.leastSignificantBits)
                out.writeLong(record.playedMs)
                out.writeLong(record.recordedAtEpochMs ?: 0)
                out.writeByte((if (record.finalized) 1 else 0) or (if (record.naturallyCompleted) 2 else 0))
                val title = record.title
                val kind = when {
                    title == null -> 0
                    !title.isSeries -> 1
                    title.season == null -> 2
                    else -> 3
                }
                out.writeByte(kind)
                if (title != null) {
                    val id = title.imdbId.encodeToByteArray()
                    out.writeByte(id.size)
                    out.write(id)
                    if (kind == 3) {
                        out.writeInt(checkNotNull(title.season))
                        out.writeInt(checkNotNull(title.episode))
                    }
                }
            }
        }
        return buffer.toByteArray()
    }

    fun decode(bytes: ByteArray): List<PortableHistoryRecord> {
        if (bytes.size !in HEADER_BYTES..MAX_BYTES) throw IOException("Invalid history section size")
        val keys = HashSet<UUID>()
        DataInputStream(ByteArrayInputStream(bytes)).use { data ->
            if (data.readInt() != MAGIC) throw IOException("Unsupported history section")
            val count = data.readInt()
            if (count !in 0..MAX_RECORDS) throw IOException("Invalid history record count")
            val records = List(count) {
                val key = UUID(data.readLong(), data.readLong())
                if (!keys.add(key)) throw IOException("Duplicate history transfer identity")
                val played = data.readLong()
                val date = data.readLong().takeUnless { it == 0L }
                val flags = data.readUnsignedByte()
                if (flags !in 0..3) throw IOException("Unexpected history flags")
                val kind = data.readUnsignedByte()
                if (kind !in 0..3) throw IOException("Unsupported history title kind")
                val title = if (kind == 0) null else {
                    val size = data.readUnsignedByte()
                    if (size !in 9..14) throw IOException("Invalid public history identifier size")
                    val id = ByteArray(size).also { data.readFully(it) }.decodeToString()
                    val season = if (kind == 3) data.readInt() else null
                    val episode = if (kind == 3) data.readInt() else null
                    WatchPublicIdentity.fromMatch(id, kind != 1, season, episode)
                        ?: throw IOException("Invalid public history identity")
                }
                try {
                    PortableHistoryRecord(key, played, date, (flags and 1) != 0, (flags and 2) != 0, title)
                } catch (_: IllegalArgumentException) {
                    throw IOException("Invalid history observation")
                }
            }
            if (data.read() != -1) throw IOException("Unexpected data after history")
            return records
        }
    }
}
