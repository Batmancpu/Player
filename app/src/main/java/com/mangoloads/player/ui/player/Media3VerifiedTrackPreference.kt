package com.mangoloads.player.ui.player

import androidx.media3.common.C
import androidx.media3.common.Format
import androidx.media3.common.Player
import androidx.media3.common.Tracks
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.TrackSelectionParameters
import androidx.media3.common.util.UnstableApi
import androidx.media3.common.util.Util

private fun StoredTrackType.nativeType(): Int = if (this == StoredTrackType.AUDIO) C.TRACK_TYPE_AUDIO else C.TRACK_TYPE_TEXT

@androidx.annotation.OptIn(UnstableApi::class)
private fun Format.preferenceFingerprint(type: StoredTrackType, approvedGeneratedIds: Set<String>): String {
    if (type == StoredTrackType.SUBTITLES) {
        generatedCaptionContentDigest(id)?.takeIf { "brr-caption-$it" in approvedGeneratedIds }?.let { digest ->
            // A retained provider caption uses its stable content, not a mutable order or label.
            return semanticTrackFingerprint(type, "en", "brr-caption-digest-v1", digest, 0, false, 0)
        }
    }
    return semanticTrackFingerprint(type, language, sampleMimeType, label, roleFlags,
        selectionFlags and C.SELECTION_FLAG_FORCED != 0, channelCount)
}

@androidx.annotation.OptIn(UnstableApi::class)
internal fun currentVerifiedTrackPreference(
    player: Player,
    type: StoredTrackType,
    automaticOverride: TrackSelectionOverride? = null,
    approvedGeneratedIds: Set<String> = emptySet(),
): VerifiedTrackPreference? {
    val native = type.nativeType()
    val current = player.trackSelectionParameters
    if (native in current.disabledTrackTypes) {
        return VerifiedTrackPreference.Off.takeIf { type == StoredTrackType.SUBTITLES }
    }
    val overrides = current.overrides.values.filter { it.type == native }
    if (overrides.isEmpty() || (automaticOverride != null && overrides.singleOrNull() == automaticOverride)) return VerifiedTrackPreference.Automatic
    val choice = overrides.singleOrNull() ?: return null
    val index = choice.trackIndices.singleOrNull() ?: return null
    val group = player.currentTracks.groups.singleOrNull {
        it.type == native && it.mediaTrackGroup == choice.mediaTrackGroup && index in 0 until it.length && it.isTrackSupported(index)
    } ?: return null
    val fingerprint = group.getTrackFormat(index).preferenceFingerprint(type, approvedGeneratedIds)
    return VerifiedTrackPreference.Match(fingerprint).takeIf {
        findUniqueSupportedTrack(player.currentTracks, type, fingerprint, approvedGeneratedIds) != null
    }
}

@androidx.annotation.OptIn(UnstableApi::class)
private fun findUniqueSupportedTrack(
    tracks: Tracks, type: StoredTrackType, fingerprint: String, approvedGeneratedIds: Set<String>,
): Pair<Tracks.Group, Int>? {
    var result: Pair<Tracks.Group, Int>? = null
    for (group in tracks.groups) {
        if (group.type != type.nativeType()) continue
        for (index in 0 until group.length) {
            if (!group.isTrackSupported(index) || group.getTrackFormat(index).preferenceFingerprint(type, approvedGeneratedIds) != fingerprint) continue
            if (result != null) return null
            result = group to index
        }
    }
    return result
}

@androidx.annotation.OptIn(UnstableApi::class)
internal fun applyVerifiedTrackPreference(
    player: Player, type: StoredTrackType, choice: VerifiedTrackPreference, approvedGeneratedIds: Set<String> = emptySet(),
): Boolean {
    if (!player.isCommandAvailable(Player.COMMAND_SET_TRACK_SELECTION_PARAMETERS)) return false
    val native = type.nativeType()
    return when (choice) {
        VerifiedTrackPreference.Automatic -> applyPlayerTrackSelection(player, native, null, null)
        VerifiedTrackPreference.Off -> type == StoredTrackType.SUBTITLES &&
            applyPlayerTrackSelection(player, native, null, null, disabled = true)
        is VerifiedTrackPreference.Match -> {
            val (group, index) = findUniqueSupportedTrack(player.currentTracks, type, choice.fingerprint, approvedGeneratedIds) ?: return false
            applyPlayerTrackSelection(player, native, group, index)
        }
    }
}

@androidx.annotation.OptIn(UnstableApi::class)
internal fun selectedAudioLanguage(player: Player): PreferredTrackLanguage? =
    selectedTrackLanguage(player, StoredTrackType.AUDIO)

@androidx.annotation.OptIn(UnstableApi::class)
internal fun selectedTrackLanguage(player: Player, type: StoredTrackType): PreferredTrackLanguage? {
    val selected = player.currentTracks.groups.filter { it.type == type.nativeType() }.flatMap { group ->
        (0 until group.length).filter { group.isTrackSupported(it) && group.isTrackSelected(it) }.map { index ->
            PreferredTrackLanguage.read(group.getTrackFormat(index).language?.let(Util::normalizeLanguageCode))
        }
    }
    return selected.distinct().singleOrNull()
}

@androidx.annotation.OptIn(UnstableApi::class)
internal fun applyPreferredSubtitleLanguage(
    player: Player,
    language: PreferredTrackLanguage?,
    original: TrackSelectionParameters,
    systemCaptionsEnabled: Boolean,
) {
    if (!player.isCommandAvailable(Player.COMMAND_SET_TRACK_SELECTION_PARAMETERS)) return
    val wanted: String? = language?.tag?.let { Util.normalizeLanguageCode(it) }
    val present = wanted != null && player.currentTracks.groups.any { group ->
        group.type == C.TRACK_TYPE_TEXT && (0 until group.length).any { index ->
            group.isTrackSupported(index) &&
                matchesCaptionLanguage(wanted, group.getTrackFormat(index).language?.let(Util::normalizeLanguageCode))
        }
    }
    val current = player.trackSelectionParameters
    val next = current.buildUpon().apply {
        if (!present && original.usePreferredTextLanguagesAndRoleFlagsFromCaptioningManager) {
            // Even setPreferredTextLanguages() with an empty vararg turns this flag off.
            setPreferredTextLanguageAndRoleFlagsToCaptioningManagerSettings()
        } else {
            setPreferredTextLanguages(*(listOfNotNull(wanted?.takeIf { present }) + original.preferredTextLanguages)
                .distinct().toTypedArray())
            val accessibilityRoles = if (present && systemCaptionsEnabled &&
                original.usePreferredTextLanguagesAndRoleFlagsFromCaptioningManager
            ) C.ROLE_FLAG_CAPTION or C.ROLE_FLAG_DESCRIBES_MUSIC_AND_SOUND else 0
            setPreferredTextRoleFlags(original.preferredTextRoleFlags or accessibilityRoles)
        }
        // Do not replace the per-file track identity, disabled (Off) state or local label ranking.
    }.build()
    if (next != current) player.trackSelectionParameters = next
}


/** Correct only the native audio selection; do not change the media, video renderer or clock. */
@androidx.annotation.OptIn(UnstableApi::class)
internal fun applySafeAutomaticAudio(
    player: Player,
    desired: PreferredTrackLanguage?,
    priorAutomatic: TrackSelectionOverride?,
): TrackSelectionOverride? {
    if (!player.isCommandAvailable(Player.COMMAND_SET_TRACK_SELECTION_PARAMETERS)) return priorAutomatic
    val before = player.trackSelectionParameters
    if (C.TRACK_TYPE_AUDIO in before.disabledTrackTypes) return null
    val existing = before.overrides.values.filter { it.type == C.TRACK_TYPE_AUDIO }
    // A remembered or manually chosen override is not ours even when the track has the same language.
    if (existing.any { it != priorAutomatic }) return null
    val roles = C.ROLE_FLAG_COMMENTARY or C.ROLE_FLAG_DESCRIBES_VIDEO or C.ROLE_FLAG_AUXILIARY or
        C.ROLE_FLAG_SUPPLEMENTARY or C.ROLE_FLAG_DESCRIBES_MUSIC_AND_SOUND
    val entries = player.currentTracks.groups.filter { it.type == C.TRACK_TYPE_AUDIO }.flatMap { group ->
        (0 until group.length).filter(group::isTrackSupported).map { index -> group to index }
    }
    val choices = entries.mapIndexed { snapshot, (group, index) ->
        val format = group.getTrackFormat(index)
        AutomaticAudioCandidate(snapshot, format.language?.let(Util::normalizeLanguageCode), format.label,
            supported = true, nativeSelected = group.isTrackSelected(index),
            main = format.roleFlags and C.ROLE_FLAG_MAIN != 0,
            defaultTrack = format.selectionFlags and C.SELECTION_FLAG_DEFAULT != 0,
            dubbed = format.roleFlags and C.ROLE_FLAG_DUB != 0,
            secondaryRole = format.roleFlags and roles != 0)
    }
    if (entries.isEmpty()) return priorAutomatic
    val chosen = bestAutomaticAudio(choices, desired?.tag)
    val next = chosen?.let {
        val (group, index) = entries[it]
        when {
            group.isTrackSelected(index) -> existing.singleOrNull()
            else -> TrackSelectionOverride(group.mediaTrackGroup, listOf(index))
        }
    }
    if (existing.singleOrNull() != next) {
        player.trackSelectionParameters = before.buildUpon().clearOverridesOfType(C.TRACK_TYPE_AUDIO).apply {
            if (next != null) addOverride(next)
        }.build()
    }
    return next
}

/** Add a corrective text selection only when the current automatic track is observably worse. */
@androidx.annotation.OptIn(UnstableApi::class)
internal fun applySafeAutomaticCaptions(
    player: Player,
    desired: PreferredTrackLanguage?,
    systemCaptionsEnabled: Boolean,
    priorAutomatic: TrackSelectionOverride?,
): TrackSelectionOverride? {
    if (!player.isCommandAvailable(Player.COMMAND_SET_TRACK_SELECTION_PARAMETERS)) return priorAutomatic
    val before = player.trackSelectionParameters
    if (C.TRACK_TYPE_TEXT in before.disabledTrackTypes) return null
    val existing = before.overrides.values.filter { it.type == C.TRACK_TYPE_TEXT }
    if (existing.any { it != priorAutomatic }) return null
    // An explicit in-app language can still be ranked, but do not replace a system-managed
    // caption selection without it (including an Android accessibility language or role).
    if (systemCaptionsEnabled && desired == null) {
        if (priorAutomatic != null && existing.singleOrNull() == priorAutomatic) {
            player.trackSelectionParameters = before.buildUpon().clearOverridesOfType(C.TRACK_TYPE_TEXT).build()
        }
        return null
    }
    val entries = player.currentTracks.groups.filter { it.type == C.TRACK_TYPE_TEXT }.flatMap { group ->
        (0 until group.length).filter(group::isTrackSupported).map { index -> group to index }
    }
    if (entries.isEmpty()) return priorAutomatic
    val roles = C.ROLE_FLAG_CAPTION or C.ROLE_FLAG_DESCRIBES_MUSIC_AND_SOUND
    val best = bestAutomaticCaption(entries.mapIndexed { position, (group, index) ->
        val format = group.getTrackFormat(index)
        AutomaticCaptionCandidate(position, format.language?.let(Util::normalizeLanguageCode), format.label,
            supported = true, selected = group.isTrackSelected(index),
            forced = format.selectionFlags and C.SELECTION_FLAG_FORCED != 0,
            accessibility = format.roleFlags and roles != 0,
            generated = generatedCaptionContentDigest(format.id) != null)
    }, desired?.tag, preferAccessibility = systemCaptionsEnabled)
    val next = best?.let {
        val (group, index) = entries[it]
        if (group.isTrackSelected(index)) existing.singleOrNull()
        else TrackSelectionOverride(group.mediaTrackGroup, listOf(index))
    }
    if (existing.singleOrNull() != next) {
        player.trackSelectionParameters = before.buildUpon().clearOverridesOfType(C.TRACK_TYPE_TEXT).apply {
            if (next != null) addOverride(next)
        }.build()
    }
    return next
}
