package com.mangoloads.player.ui.library

import java.text.Normalizer
import java.util.Locale

/**
 * Matches only supported local subtitle documents from the same immediate SAF parent.
 * Document IDs remain opaque identities; filenames are compared only as display names.
 */
internal object LocalSubtitleMatcher {
    private val suffixFlags = setOf("forced", "sdh", "cc", "default")
    private val twoLetterLanguages = Locale.getISOLanguages().map(String::lowercase).toSet()
    private val threeLetterLanguages = Locale.getAvailableLocales().mapNotNull { locale ->
        runCatching { locale.isO3Language.lowercase() }.getOrNull()?.takeIf(String::isNotBlank)
    }.toSet()

    fun forVideo(
        video: DiscoveredLocalMedia,
        indexedMedia: List<DiscoveredLocalMedia>,
        maxResults: Int = 8,
        checkActive: () -> Unit = {},
    ): List<DiscoveredLocalMedia> {
        require(maxResults in 1..32)
        if (video.kind != LocalMediaKind.VIDEO || video.parentDocumentId.isBlank()) return emptyList()
        val videoStem = normalizedStem(video.displayName, LocalMediaFileTypes.videoExtensions)
            ?: return emptyList()
        val matches = mutableListOf<DiscoveredLocalMedia>()
        indexedMedia.forEachIndexed { index, subtitle ->
            if ((index and CANCELLATION_CHECK_MASK) == 0) checkActive()
            if (subtitle.kind != LocalMediaKind.SUBTITLE || subtitle.parentDocumentId != video.parentDocumentId) {
                return@forEachIndexed
            }
            val subtitleStem = normalizedStem(subtitle.displayName, LocalMediaFileTypes.subtitleExtensions)
                ?: return@forEachIndexed
            if (subtitleStem == videoStem || stripSubtitleSuffixes(subtitleStem) == videoStem) matches += subtitle
        }
        return matches.distinctBy { it.documentId }
            .sortedBy { it.displayName.lowercase(Locale.ROOT) }
            .take(maxResults)
    }

    /** Tag only an unambiguous full English sidecar matched to the same local video stem. */
    fun verifiedEnglishLanguage(videoName: String, subtitleName: String): String? {
        val video = normalizedStem(videoName, LocalMediaFileTypes.videoExtensions) ?: return null
        val subtitle = normalizedStem(subtitleName, LocalMediaFileTypes.subtitleExtensions) ?: return null
        if (!subtitle.startsWith("$video.") || stripSubtitleSuffixes(subtitle) != video) return null
        val suffixes = subtitle.removePrefix("$video.").split('.').map { it.replace('_', '-') }
        if ("forced" in suffixes) return null
        val tag = suffixes.filterNot(suffixFlags::contains).singleOrNull() ?: return null
        return if (tag.substringBefore('-') in setOf("en", "eng")) "en" else null
    }

    private fun normalizedStem(name: String, extensions: Set<String>): String? {
        if (name.isBlank() || name.any { it == '/' || it == '\\' || it.isISOControl() }) return null
        val extension = LocalMediaFileTypes.extensionOf(name)
        if (extension !in extensions) return null
        val stem = name.dropLast(extension.length + 1).trim()
        if (stem.isBlank()) return null
        return Normalizer.normalize(stem, Normalizer.Form.NFKC).lowercase(Locale.ROOT)
    }

    private fun stripSubtitleSuffixes(stem: String): String {
        var result = stem
        repeat(3) {
            val suffix = result.substringAfterLast('.', "")
            val normalized = suffix.replace('_', '-')
            val language = normalized.substringBefore('-')
            val isLocale = language.isNotBlank() && (language in twoLetterLanguages || language in threeLetterLanguages)
            val region = normalized.substringAfter('-', "")
            val validRegion = region.isEmpty() || region.matches(Regex("[a-z]{2}|[0-9]{3}"))
            if (suffixFlags.contains(normalized) || (isLocale && validRegion)) {
                result = result.substringBeforeLast('.', "")
            }
        }
        return result
    }
    private const val CANCELLATION_CHECK_MASK = 255
}
