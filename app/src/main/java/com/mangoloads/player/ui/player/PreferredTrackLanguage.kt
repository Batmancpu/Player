package com.mangoloads.player.ui.player

import java.util.IllformedLocaleException
import java.util.Locale

/** A broad preference uses a known public language tag, never a track label or group index. */
internal class PreferredTrackLanguage private constructor(val tag: String) {
    override fun equals(other: Any?): Boolean = other is PreferredTrackLanguage && other.tag == tag
    override fun hashCode(): Int = tag.hashCode()

    companion object {
        private val LANGUAGE_TAG = Regex("[A-Za-z]{2,3}(?:-[A-Za-z]{4})?(?:-[A-Za-z]{2}|-[0-9]{3})?")
        private val NON_LANGUAGES = setOf("und", "mul", "mis", "zxx")

        fun read(raw: String?): PreferredTrackLanguage? {
            if (raw == null || raw.length !in 2..12) return null
            val candidate = raw.replace('_', '-')
            if (!LANGUAGE_TAG.matches(candidate)) return null
            val locale = try {
                Locale.Builder().setLanguageTag(candidate).build()
            } catch (_: IllformedLocaleException) {
                return null
            }
            val language = locale.language
            if (language.isEmpty() || language in NON_LANGUAGES ||
                locale.getDisplayLanguage(Locale.ENGLISH).equals(language, ignoreCase = true)
            ) return null
            return PreferredTrackLanguage(locale.toLanguageTag())
        }
    }
}

/** Preserve the original English preference and native default fallback when not matched. */
internal fun preferredAudioLanguageOrder(language: PreferredTrackLanguage?): List<String> =
    listOfNotNull(language?.tag, "en").distinct()

/** Media3 can fall back from a regional language tag to a supported track in the same language. */
internal fun matchesCaptionLanguage(desired: String, available: String?): Boolean =
    available != null && desired.substringBefore('-') == available.substringBefore('-')
