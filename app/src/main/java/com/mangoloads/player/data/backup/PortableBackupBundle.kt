package com.mangoloads.player.data.backup

import java.io.IOException
import java.io.InputStream
import java.nio.ByteBuffer

/** The two typed sections currently supported. Not an Android preferences or filesystem export. */
internal data class PortableBackupBundle(
    val captions: PortableCaptions,
    val history: List<PortableHistoryRecord>,
)

/** Authenticated bundle framing independent of all Android state and provider permissions. */
internal object PortableBackupBundleCodec {
    private const val MAGIC = 0x42524231 // BRB1
    private const val HEADER_BYTES = 12

    fun encrypt(value: PortableBackupBundle, password: CharArray): ByteArray {
        val captions = PortableCaptionCodec.encode(value.captions)
        val history = PortableHistoryRecords.encode(value.history)
        val payload = ByteBuffer.allocate(HEADER_BYTES + captions.size + history.size)
            .putInt(MAGIC).putInt(captions.size).putInt(history.size).put(captions).put(history).array()
        return try {
            PortableBackupEnvelope.encrypt(payload, password)
        } finally {
            captions.fill(0)
            history.fill(0)
            payload.fill(0)
        }
    }

    fun read(input: InputStream, password: CharArray): PortableBackupBundle {
        val payload = PortableBackupEnvelope.decrypt(input, password)
        try {
            if (payload.size < HEADER_BYTES) throw IOException("Incomplete backup sections")
            val parts = ByteBuffer.wrap(payload)
            if (parts.int != MAGIC) throw IOException("Unsupported backup sections")
            val captionSize = parts.int
            val historySize = parts.int
            if (captionSize != PortableCaptionCodec.ENCODED_BYTES || historySize !in 8..PortableHistoryRecords.MAX_BYTES ||
                captionSize > parts.remaining() || historySize != parts.remaining() - captionSize
            ) throw IOException("Invalid backup section lengths")
            val captions = ByteArray(captionSize).also { parts.get(it) }
            val history = ByteArray(historySize).also { parts.get(it) }
            try {
                return PortableBackupBundle(
                    PortableCaptionCodec.decode(captions),
                    PortableHistoryRecords.decode(history),
                )
            } finally {
                captions.fill(0)
                history.fill(0)
            }
        } finally {
            payload.fill(0)
        }
    }
}
