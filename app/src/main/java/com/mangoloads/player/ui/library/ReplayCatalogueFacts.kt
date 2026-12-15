package com.mangoloads.player.ui.library

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.IOException
import java.text.Normalizer
import java.util.Locale

/**
 * Minimal already-held public catalogue facts for an exact watch identity. This type has no
 * local filename, path, source URI, credentials, arbitrary provider JSON, or display artwork.
 */
internal data class ReplayCatalogueFacts private constructor(
    val title: String?,
    val releaseYear: Int?,
    val runtimeMs: Long?,
    val originalLanguage: String?,
    val genres: List<String>,
    val actors: List<String>,
    val directors: List<String>,
) {
    companion object {
        private val languageCodes = Locale.getISOLanguages().toSet()
        private val whitespace = Regex("\\s+")
        private val unsafeCharacters = Regex("[\\p{Cc}\\p{Cf}\\p{Cs}]")
        private val unsafeLocator = Regex("(?i)(?:[a-z][a-z0-9+.-]{1,18}://|\\b[a-z]:[\\\\/]|@[^ ]+\\.[a-z]{2,}(?:$|\\s)|\\.(?:mkv|mp4|m4v|avi|mov|webm|srt|ass|ssa|vtt)$)")
        internal const val MAX_GENRES = 6
        internal const val MAX_ACTORS = 6
        internal const val MAX_DIRECTORS = 4

        fun fromVerifiedCatalogue(
            title: String? = null,
            releaseYear: Int? = null,
            runtimeMs: Long? = null,
            originalLanguage: String? = null,
            genres: List<String> = emptyList(),
            actors: List<String> = emptyList(),
            directors: List<String> = emptyList(),
        ): ReplayCatalogueFacts? {
            val normalized = ReplayCatalogueFacts(
                acceptedText(title, 160),
                releaseYear?.takeIf { it in 1880..2200 },
                runtimeMs?.takeIf { it in 1_000L..21_600_000L },
                originalLanguage?.trim()?.lowercase(Locale.ROOT)?.takeIf(languageCodes::contains),
                acceptedList(genres, MAX_GENRES, 52),
                acceptedList(actors, MAX_ACTORS, 96),
                acceptedList(directors, MAX_DIRECTORS, 96),
            )
            return normalized.takeUnless { it.title == null && it.releaseYear == null && it.runtimeMs == null &&
                it.originalLanguage == null && it.genres.isEmpty() && it.actors.isEmpty() && it.directors.isEmpty() }
        }

        private fun acceptedList(raw: List<String>, max: Int, bytes: Int): List<String> = raw.asSequence()
            .take(32).mapNotNull { acceptedText(it, bytes) }.distinctBy { it.lowercase(Locale.ROOT) }.take(max).toList()

        private fun acceptedText(raw: String?, bytes: Int): String? {
            if (raw == null || raw.length > bytes * 2 || unsafeCharacters.containsMatchIn(raw)) return null
            val text = Normalizer.normalize(raw, Normalizer.Form.NFC).trim().replace(whitespace, " ")
            if (text.isEmpty() || text.startsWith('/') || text.startsWith('~') || '\\' in text ||
                unsafeLocator.containsMatchIn(text) || text.encodeToByteArray().size > bytes) return null
            return text
        }
    }
}

/** Typed optional facts, suitable for an enclosing authenticated record, never a standalone vault. */
internal object ReplayCatalogueFactsCodec {
    private const val MAGIC = 0x42524631 // BRF1
    const val MAX_BYTES = 3_072

    fun encode(facts: ReplayCatalogueFacts): ByteArray {
        if (ReplayCatalogueFacts.fromVerifiedCatalogue(facts.title, facts.releaseYear, facts.runtimeMs,
                facts.originalLanguage, facts.genres, facts.actors, facts.directors) != facts)
            throw IOException("Invalid Replay facts")
        val bytes = ByteArrayOutputStream()
        DataOutputStream(bytes).use { output ->
            output.writeInt(MAGIC)
            output.writeUTF(facts.title.orEmpty())
            output.writeInt(facts.releaseYear ?: 0)
            output.writeLong(facts.runtimeMs ?: 0L)
            output.writeUTF(facts.originalLanguage.orEmpty())
            for (names in listOf(facts.genres, facts.actors, facts.directors)) {
                output.writeByte(names.size)
                names.forEach(output::writeUTF)
            }
        }
        return bytes.toByteArray().also { if (it.size > MAX_BYTES) throw IOException("Oversized Replay facts") }
    }

    fun decode(bytes: ByteArray): ReplayCatalogueFacts {
        if (bytes.size !in 23..MAX_BYTES) throw IOException("Invalid Replay facts size")
        DataInputStream(ByteArrayInputStream(bytes)).use { input ->
            if (input.readInt() != MAGIC) throw IOException("Unsupported Replay facts")
            val title = input.readUTF().ifEmpty { null }
            val year = input.readInt().takeUnless { it == 0 }
            val duration = input.readLong().takeUnless { it == 0L }
            val language = input.readUTF().ifEmpty { null }
            fun names(max: Int): List<String> {
                val count = input.readUnsignedByte()
                if (count > max) throw IOException("Too many Replay facts")
                return List(count) { input.readUTF() }
            }
            val genres = names(ReplayCatalogueFacts.MAX_GENRES)
            val actors = names(ReplayCatalogueFacts.MAX_ACTORS)
            val directors = names(ReplayCatalogueFacts.MAX_DIRECTORS)
            if (input.read() != -1) throw IOException("Unexpected Replay facts fields")
            val facts = ReplayCatalogueFacts.fromVerifiedCatalogue(title, year, duration, language, genres, actors, directors)
                ?: throw IOException("Empty Replay facts")
            if (facts.title != title || facts.releaseYear != year || facts.runtimeMs != duration ||
                facts.originalLanguage != language || facts.genres != genres || facts.actors != actors ||
                facts.directors != directors) throw IOException("Malformed Replay facts")
            return facts
        }
    }
}
