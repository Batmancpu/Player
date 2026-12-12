package com.mangoloads.player.data.backup

import java.io.IOException
import java.io.InputStream
import java.nio.ByteBuffer

/** Only an allowlisted ordinary setting. Appearance presets are separately versioned elsewhere. */
internal data class PortableGeneralSettings(val glassEnabled: Boolean)

/** An absent optional section means "not supplied", not "restore defaults". */
internal data class PortableBackupBundle(
    val captions: PortableCaptions,
    val history: List<PortableHistoryRecord>,
    val general: PortableGeneralSettings? = null,
    val manualMatches: List<PortableManualMatch> = emptyList(),
)

/**
 * Reject unavailable sections as a whole at the external document boundary.
 * The internal authenticated journal uses exact typed plans independently of this gate.
 */
internal fun PortableBackupBundle.requireAvailableDocumentSections(
    generalSupported: Boolean = false,
    manualMatchesSupported: Boolean = false,
): PortableBackupBundle {
    if ((general != null && !generalSupported) || (manualMatches.isNotEmpty() && !manualMatchesSupported)) {
        throw IOException("This backup contains unsupported sections")
    }
    return this
}

/** Authenticated bundle framing independent of app state or provider permissions. */
internal object PortableBackupBundleCodec {
    private const val V1 = 0x42524231 // BRB1, captions and viewing history.
    private const val V2 = 0x42524232 // BRB2, adds optional ordinary settings and unbound public choices.
    private const val V1_HEADER = 12
    private const val V2_HEADER = 20
    const val MAX_PLAINTEXT_BYTES = V2_HEADER + PortableCaptionCodec.ENCODED_BYTES +
        PortableHistoryRecords.MAX_BYTES + 1 + PortableManualMatches.MAX_BYTES

    fun encrypt(value: PortableBackupBundle, password: CharArray): ByteArray {
        val payload = encodePlaintext(value)
        return try { PortableBackupEnvelope.encrypt(payload, password) }
        finally { payload.fill(0) }
    }

    /** In-memory only; caller must authenticate and clear these bytes. */
    internal fun encodePlaintext(value: PortableBackupBundle): ByteArray {
        val captions = PortableCaptionCodec.encode(value.captions)
        val history = PortableHistoryRecords.encode(value.history)
        try {
            val general = value.general
            if (general == null && value.manualMatches.isEmpty()) {
                return ByteBuffer.allocate(V1_HEADER + captions.size + history.size)
                    .putInt(V1).putInt(captions.size).putInt(history.size).put(captions).put(history).array()
            }
            val manual = if (value.manualMatches.isEmpty()) ByteArray(0) else PortableManualMatches.encode(value.manualMatches)
            try {
                val settingsSize = if (general == null) 0 else 1
                val parts = ByteBuffer.allocate(V2_HEADER + captions.size + history.size + settingsSize + manual.size)
                    .putInt(V2).putInt(captions.size).putInt(history.size).putInt(settingsSize).putInt(manual.size)
                    .put(captions).put(history)
                if (general != null) parts.put(if (general.glassEnabled) 1.toByte() else 0.toByte())
                return parts.put(manual).array()
            } finally { manual.fill(0) }
        } finally {
            captions.fill(0)
            history.fill(0)
        }
    }

    fun read(input: InputStream, password: CharArray): PortableBackupBundle {
        val payload = PortableBackupEnvelope.decrypt(input, password)
        return try { decodePlaintext(payload) }
        finally { payload.fill(0) }
    }

    /** Caller supplies already authenticated bytes. The complete typed result is all-or-nothing. */
    internal fun decodePlaintext(payload: ByteArray): PortableBackupBundle {
        if (payload.size !in V1_HEADER..MAX_PLAINTEXT_BYTES) throw IOException("Invalid backup sections")
        val parts = ByteBuffer.wrap(payload)
        val version = parts.int
        if (version != V1 && version != V2) throw IOException("Unsupported backup sections")
        if (version == V2 && payload.size < V2_HEADER) throw IOException("Incomplete backup sections")
        val captionSize = parts.int
        val historySize = parts.int
        val settingsSize = if (version == V2) parts.int else 0
        val manualSize = if (version == V2) parts.int else 0
        if (captionSize != PortableCaptionCodec.ENCODED_BYTES || historySize !in 8..PortableHistoryRecords.MAX_BYTES ||
            settingsSize !in 0..1 || (manualSize != 0 && manualSize !in 8..PortableManualMatches.MAX_BYTES) ||
            parts.remaining().toLong() != captionSize.toLong() + historySize + settingsSize + manualSize
        ) throw IOException("Invalid backup section lengths")
        val captions = ByteArray(captionSize).also { parts.get(it) }
        val history = ByteArray(historySize).also { parts.get(it) }
        val manual = ByteArray(manualSize)
        try {
            val settings = if (settingsSize == 0) null else when (parts.get().toInt()) {
                0 -> PortableGeneralSettings(glassEnabled = false)
                1 -> PortableGeneralSettings(glassEnabled = true)
                else -> throw IOException("Invalid backup interface setting")
            }
            parts.get(manual)
            return PortableBackupBundle(
                PortableCaptionCodec.decode(captions),
                PortableHistoryRecords.decode(history),
                settings,
                if (manual.isEmpty()) emptyList() else PortableManualMatches.decode(manual),
            )
        } finally {
            captions.fill(0)
            history.fill(0)
            manual.fill(0)
        }
    }
}
