package com.mangoloads.player.ui.cinema

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.mangoloads.player.ui.library.DiscoveredLocalMedia
import com.mangoloads.player.ui.library.EpisodeEditionCandidates
import com.mangoloads.player.ui.library.LocalEpisodeEditionConfirmation
import com.mangoloads.player.ui.library.LocalEpisodeEditionStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

internal data class CinemaEpisodeVersionSnapshot(
    val provenCandidates: Map<Pair<Int, Int>, EpisodeEditionCandidates>,
    val records: Map<String, LocalEpisodeEditionConfirmation>,
    val confirm: suspend (EpisodeEditionCandidates, Set<String>) -> Boolean,
    val choose: suspend (EpisodeEditionCandidates, LocalEpisodeEditionConfirmation, DiscoveredLocalMedia) -> Boolean,
    val unlink: suspend (EpisodeEditionCandidates) -> Boolean,
)

private data class LoadedEpisodeVersions(
    val candidates: Map<Pair<Int, Int>, EpisodeEditionCandidates>,
    val records: Map<String, LocalEpisodeEditionConfirmation>,
)

/** Projection only. A changed scan or selection immediately removes the stale presentation. */
@Composable
internal fun rememberEpisodeVersions(
    tree: String,
    seriesKey: String,
    ready: Boolean,
    indexedSlots: Map<Pair<Int, Int>, List<DiscoveredLocalMedia>>,
): CinemaEpisodeVersionSnapshot? {
    val context = LocalContext.current.applicationContext
    val store = remember(tree) { LocalEpisodeEditionStore(context, tree) }
    val loaded by key(tree, seriesKey, ready, indexedSlots) {
        produceState<LoadedEpisodeVersions?>(null) {
            if (!ready || !seriesKey.startsWith("series:")) return@produceState
            val candidates = withContext(Dispatchers.Default) {
                buildMap {
                    for ((slot, files) in indexedSlots) {
                        coroutineContext.ensureActive()
                        EpisodeEditionCandidates.forSlot(tree, seriesKey, slot.first, slot.second, files)
                            ?.let { put(slot, it) }
                    }
                }
            }
            if (candidates.isNotEmpty()) value = LoadedEpisodeVersions(candidates, store.load(candidates.values))
        }
    }
    val current by rememberUpdatedState(loaded.takeIf { ready })
    val baseline = loaded?.takeIf { ready } ?: return null
    var edits by remember(store, baseline) { mutableStateOf<Map<String, LocalEpisodeEditionConfirmation?>>(emptyMap()) }
    val records = remember(baseline, edits) {
        baseline.records.toMutableMap().apply {
            for ((slot, saved) in edits) {
                if (saved == null) remove(slot) else put(slot, saved)
            }
        }.toMap()
    }
    return CinemaEpisodeVersionSnapshot(
        baseline.candidates,
        records,
        confirm = { slot, revisions ->
            val saved = store.confirm(slot, revisions) { current === baseline }
            if (saved == null || current !== baseline) false
            else { edits = edits + (slot.slotKey to saved); true }
        },
        choose = { slot, record, file ->
            val saved = store.choose(slot, record, file) { current === baseline }
            if (saved == null || current !== baseline) false
            else { edits = edits + (slot.slotKey to saved); true }
        },
        unlink = { slot ->
            val saved = store.unlink(slot) { current === baseline }
            if (!saved || current !== baseline) false
            else { edits = edits + (slot.slotKey to null); true }
        },
    )
}
