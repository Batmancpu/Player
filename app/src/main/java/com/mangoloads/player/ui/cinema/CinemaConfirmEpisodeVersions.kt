package com.mangoloads.player.ui.cinema

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mangoloads.player.R
import com.mangoloads.player.ui.library.EpisodeEditionCandidates

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CinemaConfirmEpisodeVersions(
    candidates: EpisodeEditionCandidates,
    saving: Boolean,
    saveError: Boolean,
    submit: (Set<String>) -> Unit,
    dismiss: () -> Unit,
) {
    // The proposal deliberately starts unconfirmed, even when every filename matches.
    var checked by remember(candidates.slotKey, candidates.filesByRevision.keys) { mutableStateOf(emptySet<String>()) }
    val eligible = remember(candidates, checked) { candidates.explicitlyConfirm(checked) != null }
    ModalBottomSheet(
        onDismissRequest = { if (!saving) dismiss() },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(stringResource(R.string.player_confirm_episode_versions), Modifier.semantics { heading() },
                style = MaterialTheme.typography.titleLarge)
            Text(stringResource(R.string.player_confirm_episode_versions_explanation),
                color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
            LazyColumn(Modifier.heightIn(max = 300.dp), contentPadding = PaddingValues(vertical = 3.dp)) {
                items(candidates.filesByRevision.entries.toList(), key = { it.key }) { (revision, file) ->
                    val selected = revision in checked
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = 52.dp)
                            .toggleable(value = selected, enabled = !saving, role = Role.Checkbox) { checkedNow ->
                                checked = if (checkedNow) checked + revision else checked - revision
                            }.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Checkbox(checked = selected, onCheckedChange = null, enabled = !saving)
                        Text(file.displayName, maxLines = 2, overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
            if (saveError || checked.size >= 2 && !eligible) {
                Text(stringResource(if (saveError) R.string.player_episode_versions_confirmation_error
                    else R.string.player_episode_versions_choose_same_release),
                    color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            }
            Button(onClick = { submit(checked) }, enabled = eligible && !saving,
                modifier = Modifier.align(Alignment.End).padding(bottom = 16.dp)) {
                Text(stringResource(R.string.player_confirm_episode_versions_action))
            }
        }
    }
}
