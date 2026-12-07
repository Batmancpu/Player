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
import com.mangoloads.player.ui.glass.LiquidMenu
import com.mangoloads.player.ui.glass.glassJelly
import com.mangoloads.player.ui.library.DiscoveredLocalMedia
import com.mangoloads.player.ui.library.LocalArtworkResolver
import com.mangoloads.player.ui.library.LocalTitle
import com.mangoloads.player.ui.library.LocalVideoArtworkCache
import com.mangoloads.player.ui.library.rememberStoreListing
import com.mangoloads.player.ui.library.searchWords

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
    ALL("All files"), UNMATCHED("Unmatched"), EDITIONS("Multiple editions"), WATCHLIST("Watchlist"), WATCHED("Watched"),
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
) {
    val context = LocalContext.current
    val marks = remember(context, tree) { LibraryMarks(context, tree) }
    var watchlist by remember(marks) { mutableStateOf(marks.load("watchlist")) }
    var watched by remember(marks) { mutableStateOf(marks.load("watched")) }
    var filter by rememberSaveable { mutableStateOf(FileFilter.ALL) }
    var query by rememberSaveable { mutableStateOf("") }
    var reverse by rememberSaveable { mutableStateOf(false) }
    var selected by rememberSaveable { mutableStateOf(emptyArray<String>()) }
    val groups = remember(titles) {
        titles.filterNot(LocalTitle::isSeries).groupBy { searchWords(it.title) to it.year }
    }
    val editions = remember(groups) {
        groups.values.filter { it.size > 1 }.flatten().map(LocalTitle::key).toSet()
    }
    val rows = remember(titles, query, reverse) {
        val words = searchWords(query)
        val sorted = titles.filter { title ->
            val searchable = searchWords(title.title + " " + title.year?.toString().orEmpty()) +
                title.files.flatMap { searchWords(it.displayName) }
            words.all { word -> searchable.any { it.contains(word) } }
        }.sortedBy { it.title.lowercase() }
        if (reverse) sorted.reversed() else sorted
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
                items(FileFilter.entries) { option ->
                    FilterChip(filter == option, { filter = option }, { Text(option.label) })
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
        items(rows, key = LocalTitle::key) { title ->
            val listing = if (filter == FileFilter.UNMATCHED) rememberStoreListing(tree, title) else null
            val visible = when (filter) {
                FileFilter.ALL -> true
                FileFilter.UNMATCHED -> listing?.id.isNullOrBlank()
                FileFilter.EDITIONS -> title.key in editions
                FileFilter.WATCHLIST -> title.key in watchlist
                FileFilter.WATCHED -> title.key in watched
            }
            if (visible) {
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
                            TextButton(onClick = { menu = true }, modifier = Modifier.glassJelly()) { Text("Actions") }
                            LiquidMenu(expanded = menu, onDismissRequest = { menu = false }) {
                                DropdownMenuItem({ Text("Open title details") }, { menu = false; onTitle(title) })
                                DropdownMenuItem({ Text(if (title.key in watchlist) "Remove from watchlist" else "Add to watchlist") }, {
                                    watchlist = if (title.key in watchlist) watchlist - title.key else watchlist + title.key
                                    marks.save("watchlist", watchlist)
                                    menu = false
                                })
                                DropdownMenuItem({ Text(if (title.key in watched) "Mark unwatched" else "Mark watched") }, {
                                    watched = if (title.key in watched) watched - title.key else watched + title.key
                                    marks.save("watched", watched)
                                    menu = false
                                })
                                DropdownMenuItem({ Text("Hide from library") }, { menu = false; onHide(title) })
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
    }
}
