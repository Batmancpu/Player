package com.mangoloads.player.ui.player

import java.nio.ByteBuffer
import java.security.MessageDigest

/** Local-only edition identity. Caller supplies a current verified read-granted SAF revision. */
@JvmInline
internal value class WatchEditionIdentity private constructor(private val hex: String) {
    internal fun bytes(): ByteArray = ByteArray(BYTE_COUNT) { i ->
        ((hex[i * 2].digitToInt(16) shl 4) or hex[i * 2 + 1].digitToInt(16)).toByte()
    }

    internal fun cacheBindingToken(): String = hex

    override fun toString(): String = "WatchEditionIdentity(redacted)"

    companion object {
        const val BYTE_COUNT = 32
        private const val MAX_ID_CHARS = 4_096
        private const val HEX = "0123456789abcdef"
        private val domain = "brrPlayer local archive edition v1".encodeToByteArray()

        internal fun fromDigest(bytes: ByteArray): WatchEditionIdentity {
            require(bytes.size == BYTE_COUNT)
            return WatchEditionIdentity(buildString(BYTE_COUNT * 2) {
                for (byte in bytes) {
                    val unsigned = byte.toInt() and 255
                    append(HEX[unsigned shr 4])
                    append(HEX[unsigned and 15])
                }
            })
        }

        fun fromVerifiedDocument(
            tree: String, documentId: String, sizeBytes: Long, modifiedAtMs: Long,
        ): WatchEditionIdentity? {
            if (tree.isBlank() || documentId.isBlank() || tree.length > MAX_ID_CHARS ||
                documentId.length > MAX_ID_CHARS || sizeBytes <= 0 || modifiedAtMs <= 0
            ) return null
            val digest = MessageDigest.getInstance("SHA-256")
            digest.update(domain)
            for (id in listOf(tree, documentId)) {
                val bytes = id.encodeToByteArray()
                digest.update(ByteBuffer.allocate(4).putInt(bytes.size).array())
                digest.update(bytes)
            }
            digest.update(ByteBuffer.allocate(16).putLong(sizeBytes).putLong(modifiedAtMs).array())
            return fromDigest(digest.digest())
        }
    }
}
