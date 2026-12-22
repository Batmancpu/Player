package com.mangoloads.player.ui.player

import java.util.Locale

/** A native track snapshot, not a persisted preference. */
internal data class AutomaticCaptionCandidate(
    val snapshotIndex: Int,
    val language: String?,
    val label: String?,
    val supported: Boolean,
    val selected: Boolean,
    val forced: Boolean,
    val accessibility: Boolean,
    val generated: Boolean,
)

private val incompleteCaptionLabel = Regex(
    """(?:^|[^a-z0-9])(?:forced|signs(?:[ &+/]+(?:and[ +]+)?songs)?|songs[ +]+only|foreign[ +]+parts|partial|commentary)(?:[^a-z0-9]|$)""",
)

private fun AutomaticCaptionCandidate.fullDialogue(): Boolean =
    !forced && !incompleteCaptionLabel.containsMatchIn(
        label.orEmpty().take(180).lowercase(Locale.ROOT).replace('-', ' ').replace('_', ' '),
    )

private fun captionLanguageExact(raw: String?): String? =
    raw?.takeIf { it.length in 2..24 }?.lowercase(Locale.ROOT)?.replace('_', '-')
        ?.let { if (it == "eng") "en" else it }

private fun captionLanguageBase(raw: String?): String? =
    raw?.takeIf { it.length in 2..24 }?.lowercase(Locale.ROOT)?.substringBefore('-')?.substringBefore('_')
        ?.let { if (it == "eng") "en" else it }

/**
 * Correct an automatic selection only when a full candidate is supported and its language is known.
 * A remembered track/Off and platform captioning preferences are handled before invoking this policy.
 * Prefer the renderer's selection within the same tier; neither source class proves synchronization.
 */
internal fun bestAutomaticCaption(
    candidates: List<AutomaticCaptionCandidate>,
    preferredLanguage: String? = null,
    preferAccessibility: Boolean = false,
): Int? {
    val complete = candidates.filter { it.supported && it.fullDialogue() }
    val desiredExact = captionLanguageExact(preferredLanguage) ?: "en"
    val desiredBase = captionLanguageBase(preferredLanguage) ?: "en"
    val preferredExact = complete.filter { captionLanguageExact(it.language) == desiredExact }
    val preferred = if (preferredExact.isNotEmpty()) preferredExact
        else complete.filter { captionLanguageBase(it.language) == desiredBase }
    val alternatives = if (preferred.isNotEmpty() || desiredBase == "en") preferred
        else complete.filter { captionLanguageBase(it.language) == "en" }
    if (alternatives.isEmpty()) return null
    val accessibility = if (preferAccessibility) alternatives.filter { it.accessibility } else emptyList()
    val tier = accessibility.ifEmpty { alternatives }
    return tier.firstOrNull { it.selected }?.snapshotIndex
        ?: tier.firstOrNull { !it.generated }?.snapshotIndex
        ?: tier.first().snapshotIndex
}

private val generatedCaptionId = Regex("brr-caption-([0-9a-f]{64})")

/** A merged child ID may include source prefixes; only the exact private digest format is stable. */
internal fun generatedCaptionContentDigest(trackId: String?): String? =
    trackId?.takeIf { it.length <= 192 }?.substringAfterLast(':')?.let(generatedCaptionId::matchEntire)
        ?.groupValues?.get(1)
