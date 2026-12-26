package com.mangoloads.player.ui.cinema

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import io.github.neoruaa.glasmio.glass.glasmioMenuAnchor
import io.github.neoruaa.glasmio.glass.rememberGlasmioMenuAnchorState
import io.github.neoruaa.glasmio.ui.GlasmioMenu
import io.github.neoruaa.glasmio.ui.GlasmioMenuItem
import com.mangoloads.player.ui.library.DiscoveredLocalMedia
import com.mangoloads.player.ui.library.LocalArtworkResolver
import com.mangoloads.player.ui.library.LocalTitle
import com.mangoloads.player.ui.library.LocalVideoArtworkCache
import com.mangoloads.player.ui.library.rememberMatchedTitleKeys
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import com.mangoloads.player.ui.library.searchWords
import com.mangoloads.player.ui.library.TitleWatchProgress
import com.mangoloads.player.R
import androidx.compose.ui.res.stringResource

internal class LibraryMarks(context: Context, tree: String) {
    private val preferences = context.applicationContext.getSharedPreferences(
        "cinema_marks_" + LocalVideoArtworkCache.treeCachePrefix(tree), Context.MODE_PRIVATE,
    )

    fun load(mark: String): Set<String> = preferences.getStringSet(mark, emptySet()).orEmpty().toSet()

    fun save(mark: String, keys: Set<String>) {
        preferences.edit().putStringSet(mark, keys).apply()
    }
}

private enum class FileFilter(val label: String) {
    ALL("All files"), UNMATCHED("Unmatched"), EDITIONS("Multiple editions"), WATCHLIST("Watchlist"), WATCHED("Watched"), OLDER_WATCHED("Older watched marks"),
}

@Composable
internal fun CinemaFileManager(
    tree: String,
    titles: List<LocalTitle>,
    loading: Boolean,
    onTitle: (LocalTitle) -> Unit,
    onPlay: (DiscoveredLocalMedia) -> Unit,
    onHide: (LocalTitle) -> Unit,
    onBack: () -> Unit,
    resolver: LocalArtworkResolver? = null,
    watchProgress: Map<String, TitleWatchProgress> = emptyMap(),
    onMarkTitleWatched: ((LocalTitle, Boolean) -> Unit)? = null,
) {
    val context = LocalContext.current
    val marks = remember(context, tree) { LibraryMarks(context, tree) }
    var watchlist by remember(marks) { mutableStateOf(marks.load("watchlist")) }
    var watched by remember(marks) { mutableStateOf(marks.load("watched")) }
    var filter by rememberSaveable { mutableStateOf(FileFilter.ALL) }
    var query by rememberSaveable { mutableStateOf("") }
    var reverse by rememberSaveable { mutableStateOf(false) }
    var selected by rememberSaveable(tree) { mutableStateOf(emptyArray<String>()) }
    LaunchedEffect(titles) {
        val valid = titles.mapTo(HashSet()) { it.key }
        val pruned = selected.filter { it in valid }.toTypedArray()
        if (pruned.size != selected.size) selected = pruned
    }
    var pendingHide by remember { mutableStateOf<LocalTitle?>(null) }
    val groups = remember(titles) {
        titles.filterNot(LocalTitle::isSeries).groupBy { searchWords(it.title) to it.year }
    }
    val editions = remember(groups) {
        groups.values.filter { it.size > 1 }.flatten().map(LocalTitle::key).toSet()
    }
    val matched = if (filter == FileFilter.UNMATCHED) rememberMatchedTitleKeys(tree, titles) else null
    val rows by produceState<List<LocalTitle>?>(null, titles, query, reverse, filter, editions, watchlist, watched, matched, watchProgress) {
        value = null
        if (filter == FileFilter.UNMATCHED && matched == null) return@produceState
        value = withContext(Dispatchers.Default) {
            val context = currentCoroutineContext()
            val candidates = titles.filter { title ->
                context.ensureActive()
                when (filter) {
                    FileFilter.ALL -> true
                    FileFilter.UNMATCHED -> title.key !in matched.orEmpty()
                    FileFilter.EDITIONS -> title.key in editions
                    FileFilter.WATCHLIST -> title.key in watchlist
                    FileFilter.WATCHED -> if (onMarkTitleWatched == null) title.key in watched
                        else watchProgress[title.key]?.allWatched == true
                    FileFilter.OLDER_WATCHED -> title.key in watched
                }
            }
            val filtered = if (query.isBlank()) {
                candidates.sortedWith(compareBy({ it.title.lowercase(java.util.Locale.ROOT) }, { it.key }))
            } else {
                findCinemaTitles(candidates, query) { context.ensureActive() }
            }
            if (reverse) filtered.reversed() else filtered
        }
    }
    LazyColumn(
        Modifier.fillMaxSize().safeDrawingPadding(),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            TextButton(onClick = onBack) { Text("Back to library") }
            Text("Files", style = MaterialTheme.typography.displaySmall)
            if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
        }
        item {
            OutlinedTextField(query, { query = it }, modifier = Modifier.fillMaxWidth(),
                label = { Text("Filter by title or filename") }, singleLine = true)
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val filters = FileFilter.entries.filter { it != FileFilter.OLDER_WATCHED || (onMarkTitleWatched != null && watched.isNotEmpty()) }
                items(filters, key = { it.name }) { option ->
                    val label = if (option == FileFilter.OLDER_WATCHED) stringResource(R.string.player_previous_watched_marks)
                        else option.label
                    FilterChip(filter == option, { filter = option }, { Text(label) })
                }
            }
        }
        item {
            TextButton(onClick = { reverse = !reverse }) { Text(if (reverse) "Sort A to Z" else "Sort Z to A") }
            if (selected.isNotEmpty()) {
                Column {
                    Text("${selected.size} selected")
                    TextButton(onClick = {
                        watchlist = watchlist + selected
                        marks.save("watchlist", watchlist)
                        selected = emptyArray()
                    }) { Text("Add selected to watchlist") }
                }
            }
        }
        if (rows == null) item(key = "file-filter-loading") { LinearProgressIndicator(Modifier.fillMaxWidth()) }
        if (!loading && rows?.isEmpty() == true) item(key = "file-filter-empty") { Text("No titles match this filter.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        items(rows.orEmpty(), key = LocalTitle::key) { title ->
                var expanded by rememberSaveable { mutableStateOf(false) }
                var menu by remember { mutableStateOf(false) }
                Column {
                    Row(Modifier.fillMaxWidth()) {
                        Checkbox(checked = title.key in selected, onCheckedChange = { checked ->
                            selected = (if (checked) selected.toSet() + title.key else selected.toSet() - title.key).toTypedArray()
                        })
                        Box(Modifier.size(30.dp, 45.dp).cinemaPosterBounds("files:${title.key}")) {
                            CinemaArt(tree, title, resolver, wide = false)
                        }
                        TextButton(onClick = { expanded = !expanded }, modifier = Modifier.weight(1f)) {
                            Text(title.title + title.year?.let { " ($it)" }.orEmpty())
                        }
                        Box {
                            val rowMenuAnchor = rememberGlasmioMenuAnchorState()
                            val progress = watchProgress[title.key]
                            val showMark = (onMarkTitleWatched != null && progress != null && progress.canMarkWholeTitle) || onMarkTitleWatched == null
                            GlasmioMenu(
                                expanded = menu,
                                onExpandedChange = { menu = it },
                                itemCount = if (showMark) 4 else 3,
                                menuAnchorState = rowMenuAnchor,
                                anchor = { onClick ->
                                    TextButton(
                                        onClick = onClick,
                                        modifier = Modifier.glasmioMenuAnchor(rowMenuAnchor, onClick),
                                    ) { Text("Actions") }
                                },
                            ) { _, close ->
                                GlasmioMenuItem("Open title details", { close(); onTitle(title) })
                                GlasmioMenuItem(
                                    if (title.key in watchlist) "Remove from watchlist" else "Add to watchlist",
                                    {
                                        watchlist = if (title.key in watchlist) watchlist - title.key else watchlist + title.key
                                        marks.save("watchlist", watchlist)
                                        close()
                                    },
                                )
                                if (onMarkTitleWatched != null && progress != null && progress.canMarkWholeTitle) {
                                    GlasmioMenuItem(
                                        stringResource(if (progress.allWatched) R.string.player_mark_unwatched else R.string.player_mark_watched),
                                        {
                                            onMarkTitleWatched(title, !progress.allWatched)
                                            close()
                                        },
                                    )
                                } else if (onMarkTitleWatched == null) {
                                    GlasmioMenuItem(
                                        if (title.key in watched) "Mark unwatched" else "Mark watched",
                                        {
                                            watched = if (title.key in watched) watched - title.key else watched + title.key
                                            marks.save("watched", watched)
                                            close()
                                        },
                                    )
                                }
                                GlasmioMenuItem("Hide from library", { close(); pendingHide = title }, destructive = true)
                            }
                        }
                    }
                    if (expanded) title.files.groupBy { it.parentDocumentId }.forEach { (parent, files) ->
                        val folder = parent.substringAfterLast('/').substringAfter(':').ifBlank { "Library folder" }
                        Text(folder, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 16.dp))
                        files.forEach { file ->
                            TextButton(onClick = { onPlay(file) }) { Text(file.displayName) }
                        }
                    }
                    HorizontalDivider()
                }
        }
    }
    pendingHide?.let { title ->
        CinemaActionSheet("Hide ${title.title}?", { pendingHide = null }, body = {
            Text("Restore this title from Settings. Original video and subtitle files stay untouched.")
        }) {
            TextButton(onClick = { pendingHide = null }) { Text("Cancel") }
            TextButton(onClick = { pendingHide = null; onHide(title) }) { Text("Confirm") }
        }
    }
}
