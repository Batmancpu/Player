package com.mangoloads.player.ui.player

import java.util.Locale

/** Index refers to a current native snapshot only. Never persist or expose it as a preference. */
internal data class AutomaticAudioCandidate(
    val snapshotIndex: Int,
    val language: String?,
    val label: String?,
    val supported: Boolean,
    val nativeSelected: Boolean,
    val main: Boolean,
    val defaultTrack: Boolean,
    val dubbed: Boolean,
    val secondaryRole: Boolean,
)

private val secondarySoundtrack = Regex(
    """(?:^|[^a-z0-9])(?:commentary|commentaries|audio description|descriptive audio|described video|isolated score|isolated soundtrack|music and effects)(?:[^a-z0-9]|$)""",
)

private val soundtrackDelimiters = Regex("""[-_]+""")
private val soundtrackWhitespace = Regex("""\s+""")

private fun audioLanguageBase(raw: String?): String? =
    raw?.takeIf { it.length in 2..24 }?.lowercase(Locale.ROOT)?.substringBefore('-')?.substringBefore('_')
        ?.let { if (it == "eng") "en" else it }

private fun audioLanguageExact(raw: String?): String? =
    raw?.takeIf { it.length in 2..24 }?.lowercase(Locale.ROOT)?.replace('_', '-')
        ?.let { if (it == "eng") "en" else it }

/**
 * Never try to improve a suitable choice already made by the renderer using real output limits.
 * Override only a demonstrably unsuitable default or a better language tier. Explicit track choices
 * stay outside this policy and are applied with their existing exact-edition semantic identity.
 */
internal fun bestAutomaticAudio(candidates: List<AutomaticAudioCandidate>, savedLanguage: String? = null): Int? {
    val suitable = candidates.filter { choice ->
        choice.supported && !choice.secondaryRole &&
            !secondarySoundtrack.containsMatchIn(choice.label.orEmpty().take(180).lowercase(Locale.ROOT)
                .replace(soundtrackDelimiters, " ").replace(soundtrackWhitespace, " "))
    }
    // Leave native fallback untouched when nothing can be proved suitable.
    if (suitable.isEmpty()) return null
    val explicitExact = audioLanguageExact(savedLanguage)
    val explicitBase = audioLanguageBase(savedLanguage)
    val savedExact = explicitExact?.let { desired -> suitable.filter { audioLanguageExact(it.language) == desired } }.orEmpty()
    val savedBase = explicitBase?.let { desired -> suitable.filter { audioLanguageBase(it.language) == desired } }.orEmpty()
    val saved = if (savedExact.isNotEmpty()) savedExact else savedBase
    val originalMainAll = suitable.filter { it.main && !it.dubbed }
    val english = suitable.filter { audioLanguageBase(it.language) == "en" }
    val englishNonDub = english.filter { !it.dubbed }
    val pool = when {
        saved.isNotEmpty() -> saved
        englishNonDub.isNotEmpty() -> englishNonDub
        originalMainAll.isNotEmpty() -> originalMainAll
        english.isNotEmpty() -> english
        else -> suitable
    }
    val originalMain = pool.filter { it.main && !it.dubbed }
    val nonDub = pool.filter { !it.dubbed }
    val tier = when {
        originalMain.isNotEmpty() -> originalMain
        nonDub.isNotEmpty() -> nonDub
        else -> pool
    }
    return tier.firstOrNull { it.nativeSelected }?.snapshotIndex
        ?: tier.firstOrNull { it.main && it.defaultTrack }?.snapshotIndex
        ?: tier.firstOrNull { it.main }?.snapshotIndex
        ?: tier.firstOrNull { it.defaultTrack && !it.dubbed }?.snapshotIndex
        ?: tier.first().snapshotIndex
}
