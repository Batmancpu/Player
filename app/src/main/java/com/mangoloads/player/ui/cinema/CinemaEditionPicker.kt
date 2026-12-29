package com.mangoloads.player.ui.cinema

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mangoloads.player.R
import com.mangoloads.player.ui.library.DiscoveredLocalMedia
import com.mangoloads.player.ui.library.LocalTrackFacts
import com.mangoloads.player.ui.library.readLocalTrackFacts
import io.github.neoruaa.glasmio.icons.SfIcon
import io.github.neoruaa.glasmio.icons.SfSymbol
import io.github.neoruaa.glasmio.ui.GlasmioBottomSheet
import io.github.neoruaa.glasmio.ui.GlasmioButton
import io.github.neoruaa.glasmio.ui.GlasmioButtonSize
import io.github.neoruaa.glasmio.ui.GlasmioSheetToolbarButton
import io.github.neoruaa.glasmio.ui.GlasmioSheetTopToolbar
import io.github.neoruaa.glasmio.ui.LocalGlasmioSheetContentPadding
import io.github.neoruaa.glasmio.ui.rememberGlasmioSheetState

@Composable
internal fun CinemaEditionPicker(
    tree: String,
    copies: List<DiscoveredLocalMedia>,
    selected: DiscoveredLocalMedia,
    indexedMedia: List<DiscoveredLocalMedia>,
    saving: Boolean,
    saveError: Boolean,
    choose: (DiscoveredLocalMedia) -> Unit,
    removeGroup: (() -> Unit)? = null,
    dismiss: () -> Unit,
) {
    val context = LocalContext.current.applicationContext
    val title = stringResource(R.string.player_local_versions)
    val sheetState = rememberGlasmioSheetState(skipPartiallyExpanded = true)
    com.mangoloads.player.ui.theme.PlayerSheetGlassColors {
    GlasmioBottomSheet(
        onDismissRequest = dismiss,
        sheetState = sheetState,
        skipPartiallyExpanded = true,
        fitContent = true,
        title = title,
        topBar = {
            GlasmioSheetTopToolbar(
                title = title,
                actions = {
                    GlasmioSheetToolbarButton(onClick = dismiss) {
                        SfIcon(SfSymbol.Close, contentDescription = "Close", size = 18.dp, tint = Color.White)
                    }
                },
            )
        },
    ) {
        val topInset = LocalGlasmioSheetContentPadding.current.calculateTopPadding()
        Column(Modifier.fillMaxWidth().padding(top = topInset, start = 20.dp, end = 20.dp)) {
            Text(
                stringResource(R.string.player_local_versions_explanation),
                Modifier.padding(vertical = 8.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
            if (saveError) Text(
                stringResource(R.string.player_local_version_not_saved),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
            )
            LazyColumn(
                Modifier.heightIn(max = 440.dp).selectableGroup(),
                contentPadding = PaddingValues(bottom = 20.dp),
            ) {
                items(copies, key = DiscoveredLocalMedia::documentId) { copy ->
                    val facts by key(tree, copy, indexedMedia) {
                        produceState<LocalTrackFacts?>(null) {
                            value = readLocalTrackFacts(context, tree, copy, indexedMedia)
                        }
                    }
                    val raster = facts?.videoRaster
                    val details = when {
                        raster != null -> {
                            val measured = stringResource(R.string.player_local_video_raster, raster.width, raster.height)
                            val wide = maxOf(raster.width, raster.height)
                            val tall = minOf(raster.width, raster.height)
                            val classLabel = when {
                                wide == 1280 && tall == 720 -> "720p"
                                wide == 1920 && tall == 1080 -> "1080p"
                                wide == 3840 && tall == 2160 -> "4K"
                                else -> null
                            }
                            classLabel?.let { stringResource(R.string.player_local_video_raster_with_class, it, measured) } ?: measured
                        }
                        facts == null -> stringResource(R.string.player_local_video_checking_raster)
                        else -> stringResource(R.string.player_local_video_unknown_raster)
                    }
                    val checked = selected == copy
                    val state = stringResource(if (checked) R.string.nav_item_selected else R.string.nav_item_not_selected)
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = 56.dp)
                            .selectable(selected = checked, enabled = !saving, role = Role.RadioButton, onClick = { choose(copy) })
                            .clearAndSetSemantics {
                                role = Role.RadioButton
                                this.selected = checked
                                contentDescription = "${copy.displayName}, $details"
                                stateDescription = state
                                if (saving) disabled() else onClick {
                                    choose(copy)
                                    true
                                }
                            }.padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(Modifier.size(22.dp), contentAlignment = Alignment.Center) {
                            if (checked) SfIcon(systemName = "checkmark", contentDescription = null, size = 16.dp, tint = Color.White)
                        }
                        Column {
                            Text(
                                com.mangoloads.player.ui.library.localEditionLabel(copy.displayName),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.bodyLarge,
                            )
                            Text(
                                details,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodySmall,
                            )
                            facts?.let { com.mangoloads.player.ui.library.editionTrackSummary(it) }
                                ?.takeIf { it.isNotEmpty() }?.let { labels ->
                                    Text(
                                        labels.joinToString(" · "),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                }
                        }
                    }
                }
                if (removeGroup != null) item("separate-versions") {
                    GlasmioButton(
                        onClick = removeGroup,
                        enabled = !saving,
                        destructive = true,
                        size = GlasmioButtonSize.Small,
                        modifier = Modifier.padding(top = 8.dp),
                    ) {
                        Text(stringResource(R.string.player_separate_episode_versions))
                    }
                }
            }
        }
    }
    }
}
