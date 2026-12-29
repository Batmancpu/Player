package com.mangoloads.player.ui.player

import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.media3.common.C
import androidx.media3.common.Format
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.TrackSelectionParameters
import androidx.media3.common.Tracks
import androidx.media3.common.util.UnstableApi
import com.mangoloads.player.R
import com.mangoloads.player.ui.theme.PlayerPalette
import io.github.neoruaa.glasmio.icons.SfIcon
import io.github.neoruaa.glasmio.icons.SfSymbol
import io.github.neoruaa.glasmio.ui.GlasmioBottomSheet
import io.github.neoruaa.glasmio.ui.GlasmioSheetToolbarButton
import io.github.neoruaa.glasmio.ui.GlasmioSheetTopToolbar
import io.github.neoruaa.glasmio.ui.rememberGlasmioSheetState
import java.util.Locale

/** Compact, accessible in-app picker for the decoder-supported audio or subtitle tracks. */
@androidx.annotation.OptIn(UnstableApi::class)
@Composable
internal fun PlayerTrackSelectionSheet(
    player: Player,
    tracks: Tracks,
    trackType: Int,
    onDismiss: () -> Unit,
    inline: Boolean = false,
    onSelectionApplied: () -> Unit = {},
    onAutomaticApplied: (() -> Unit)? = null,
    automaticOverride: TrackSelectionOverride? = null,
    hasAdditionalSubtitleChoices: Boolean = false,
    trackPreferenceActions: @Composable () -> Unit = {},
    subtitleActions: @Composable () -> Unit = {},
) {
    var trackParameters by remember(player) { mutableStateOf(player.trackSelectionParameters) }
    var isTrackTypeDisabled by remember(player, trackType) {
        mutableStateOf(trackType in player.trackSelectionParameters.disabledTrackTypes)
    }
    DisposableEffect(player, trackType) {
        val listener = object : Player.Listener {
            override fun onTrackSelectionParametersChanged(parameters: TrackSelectionParameters) {
                trackParameters = parameters
                isTrackTypeDisabled = trackType in parameters.disabledTrackTypes
            }
        }
        player.addListener(listener)
        onDispose { player.removeListener(listener) }
    }
    val title = stringResource(if (trackType == C.TRACK_TYPE_AUDIO) R.string.player_audio_tracks else R.string.player_subtitle_tracks)
    val isSubtitle = trackType == C.TRACK_TYPE_TEXT
    val hasOverride = trackParameters.overrides.values.any { it.type == trackType && it != automaticOverride }
    val options = remember(tracks, trackType, trackParameters, automaticOverride) { tracks.groups.filter { it.type == trackType && it.isSupported }.flatMap { group ->
        (0 until group.length).filter(group::isTrackSupported).map { index ->
            TrackOption(
                index,
                group,
                formatTrackLabel(group.getTrackFormat(index), index),
                trackParameters.overrides[group.mediaTrackGroup]?.takeUnless { it == automaticOverride }?.trackIndices?.contains(index) == true,
            )
        }
    } }
    val automaticSelected = !isTrackTypeDisabled && !hasOverride
    val offSelected = isSubtitle && isTrackTypeDisabled
    val scroll = rememberScrollState()
    val blurRangePx = with(LocalDensity.current) { 56.dp.toPx() }.coerceAtLeast(1f)
    val blurProgress = (scroll.value / blurRangePx).coerceIn(0f, 1f)

    val content: @Composable () -> Unit = {
        Column(
            Modifier.fillMaxWidth()
                .then(if (inline) Modifier else Modifier.verticalScroll(scroll))
                .selectableGroup().padding(horizontal = if (inline) 8.dp else 20.dp).padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            TrackOptionRow(
                label = stringResource(R.string.player_tracks_automatic),
                selected = automaticSelected,
                onActivate = {
                    applyPlayerTrackSelection(player, trackType, null, null)
                    trackParameters = player.trackSelectionParameters
                    isTrackTypeDisabled = trackType in player.trackSelectionParameters.disabledTrackTypes
                    (onAutomaticApplied ?: onSelectionApplied)()
                    onDismiss()
                },
            )
            if (isSubtitle) {
                TrackOptionRow(
                    label = stringResource(R.string.player_subtitles_off),
                    selected = offSelected,
                    onActivate = {
                        applyPlayerTrackSelection(player, trackType, null, null, disabled = true)
                        trackParameters = player.trackSelectionParameters
                        isTrackTypeDisabled = trackType in player.trackSelectionParameters.disabledTrackTypes
                        onSelectionApplied()
                        onDismiss()
                    },
                )
            }
            options.forEach { option ->
                TrackOptionRow(
                    label = option.label,
                    selected = option.selected,
                    onActivate = {
                        val applied = applyPlayerTrackSelection(player, trackType, option.group, option.trackIndex)
                        trackParameters = player.trackSelectionParameters
                        isTrackTypeDisabled = trackType in player.trackSelectionParameters.disabledTrackTypes
                        if (applied) {
                            onSelectionApplied()
                            onDismiss()
                        }
                    },
                )
            }
            trackPreferenceActions()
            if (isSubtitle) subtitleActions()
            if (options.isEmpty() && (!isSubtitle || !hasAdditionalSubtitleChoices)) {
                Text(if (isSubtitle) "No supported subtitle tracks detected in this video." else stringResource(R.string.player_tracks_unavailable),
                    color = PlayerPalette.textSecondary, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
    if (inline) CompositionLocalProvider(LocalContentColor provides PlayerPalette.textPrimary) { content() }
    else com.mangoloads.player.ui.theme.PlayerSheetGlassColors {
        GlasmioBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = rememberGlasmioSheetState(skipPartiallyExpanded = true),
            skipPartiallyExpanded = true,
            fitContent = true,
            title = title,
            topBarBlurProgress = blurProgress,
            topBar = {
                GlasmioSheetTopToolbar(
                    title = title,
                    actions = {
                        GlasmioSheetToolbarButton(onClick = onDismiss) {
                            SfIcon(SfSymbol.Close, contentDescription = "Close", size = 18.dp, tint = PlayerPalette.textPrimary)
                        }
                    },
                )
            },
        ) {
            val topInset = io.github.neoruaa.glasmio.ui.LocalGlasmioSheetContentPadding.current.calculateTopPadding()
            CompositionLocalProvider(LocalContentColor provides PlayerPalette.textPrimary) {
                Box(Modifier.padding(top = topInset)) { content() }
            }
        }
    }
}

@Composable
internal fun TrackOptionRow(label: String, selected: Boolean, onActivate: () -> Unit) {
    val state = stringResource(if (selected) R.string.nav_item_selected else R.string.nav_item_not_selected)
    Row(
        Modifier.fillMaxWidth()
            .clickable(role = Role.RadioButton, onClick = onActivate)
            .clearAndSetSemantics {
                role = Role.RadioButton
                contentDescription = label
                this.selected = selected
                stateDescription = state
                onClick(label) {
                    onActivate()
                    true
                }
            }
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(22.dp), contentAlignment = Alignment.Center) {
            if (selected) SfIcon(systemName = "checkmark", contentDescription = null, size = 16.dp, tint = PlayerPalette.textPrimary)
        }
        Text(label, modifier = Modifier.padding(start = 12.dp), style = MaterialTheme.typography.bodyLarge)
    }
}

private data class TrackOption(
    val trackIndex: Int,
    val group: Tracks.Group,
    val label: String,
    val selected: Boolean,
)

private fun formatTrackLabel(format: Format, index: Int): String {
    val label = format.label?.takeIf(String::isNotBlank)
        ?: format.language?.takeIf { it.isNotBlank() && it != "und" }?.let {
            Locale.forLanguageTag(it).getDisplayName(Locale.getDefault()).takeIf(String::isNotBlank)
        }
        ?: "Track ${index + 1}"
    val details = buildList {
        if (format.channelCount > 0) add("${format.channelCount} ch")
        if (format.sampleMimeType?.startsWith("text/") == true) add("Subtitle")
    }
    return if (details.isEmpty()) label else "$label · ${details.joinToString(" · ")}"
}

@androidx.annotation.OptIn(UnstableApi::class)
internal fun applyPlayerTrackSelection(
    player: Player,
    trackType: Int,
    group: Tracks.Group?,
    trackIndex: Int?,
    disabled: Boolean = false,
): Boolean {
    val liveGroup = if (group != null && trackIndex != null) {
        player.currentTracks.groups.firstOrNull { candidate ->
            candidate.type == trackType && candidate.mediaTrackGroup == group.mediaTrackGroup &&
                trackIndex in 0 until candidate.length && candidate.isTrackSupported(trackIndex)
        } ?: return false
    } else null
    val parameters = player.trackSelectionParameters.buildUpon()
        .setTrackTypeDisabled(trackType, disabled)
    if (liveGroup == null || trackIndex == null) {
        parameters.clearOverridesOfType(trackType)
    } else {
        parameters.setTrackTypeDisabled(trackType, false)
            .setOverrideForType(TrackSelectionOverride(liveGroup.mediaTrackGroup, listOf(trackIndex)))
    }
    player.trackSelectionParameters = parameters.build()
    return true
}
