package com.mangoloads.player.ui.player

import java.nio.ByteBuffer
import java.security.MessageDigest
import java.util.Locale

internal enum class StoredTrackType { AUDIO, SUBTITLES }

internal sealed interface VerifiedTrackPreference {
    data object Automatic : VerifiedTrackPreference
    data object Off : VerifiedTrackPreference
    data class Match(val fingerprint: String) : VerifiedTrackPreference {
        init { require(OPAQUE.matches(fingerprint)) }
    }

    fun encode(): String = when (this) {
        Automatic -> "automatic"
        Off -> "off"
        is Match -> fingerprint
    }

    companion object {
        private val OPAQUE = Regex("[0-9a-f]{64}")
        fun read(raw: String?, type: StoredTrackType): VerifiedTrackPreference? = when {
            raw == "automatic" -> Automatic
            raw == "off" && type == StoredTrackType.SUBTITLES -> Off
            raw != null && OPAQUE.matches(raw) -> Match(raw)
            else -> null
        }
    }
}

/** Persist the fingerprint only. Decoder group and track indices may change between preparations. */
internal fun semanticTrackFingerprint(
    type: StoredTrackType, language: String?, mime: String?, label: String?, roles: Int, forced: Boolean, channels: Int,
): String {
    val digest = MessageDigest.getInstance("SHA-256")
    listOf(
        "brrPlayer edition track v1", type.name,
        language.orEmpty().take(36).trim().replace('_', '-').lowercase(Locale.ROOT),
        mime.orEmpty().take(80).trim().lowercase(Locale.ROOT),
        label.orEmpty().take(256).trim().lowercase(Locale.ROOT),
        roles.toString(), forced.toString(), if (type == StoredTrackType.AUDIO) channels.toString() else "",
    ).forEach { text ->
        val bytes = text.encodeToByteArray()
        digest.update(ByteBuffer.allocate(4).putInt(bytes.size).array())
        digest.update(bytes)
    }
    return digest.digest().joinToString("") { "%02x".format(Locale.ROOT, it) }
}
