package com.mangoloads.player.ui.cinema

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.mangoloads.player.ui.glass.*
import com.mangoloads.player.ui.glass.backdrop.backdrops.*
import com.mangoloads.player.ui.icons.PlayerGlyph
import com.mangoloads.player.ui.icons.PlayerGlyphIcon
import com.mangoloads.player.ui.library.*
import com.mangoloads.player.ui.player.PlaybackResumePoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val Ink = Color(0xFF0B0C12)
private val Panel = Color(0xFF252735)
private val Muted = Color(0xFFBFC3D1)
private val Capsule = RoundedCornerShape(50)

internal enum class CinemaTab(val label: String, val icon: PlayerGlyph) {
    HOME("Home", PlayerGlyph.HOME),
    MOVIES("Movies", PlayerGlyph.MOVIES),
    SHOWS("Shows", PlayerGlyph.SHOWS),
    SEARCH("Search", PlayerGlyph.SEARCH),
}

@Composable
internal fun Cinema(model: LibraryViewModel) {
    val folderState by model.folder.collectAsState()
    val library by model.session.state.collectAsState()
    val snapshot by model.catalogue.collectAsState()
    val resume by model.resumeCatalogue.collectAsState()
    val hidden by model.hiddenLibrary.collectAsState()
    val folder = folderState.folder
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) {
        it?.let { uri -> model.connectFolder(uri.toString()) }
    }
    if (folder == null) {
        Box(Modifier.fillMaxSize().background(Ink).safeDrawingPadding().padding(28.dp), contentAlignment = Alignment.CenterStart) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("brrPlayer", color = Color.White, style = MaterialTheme.typography.displayLarge)
                Text("Choose a folder to build your movie and TV library.", color = Muted)
                if (folderState.busy) CircularProgressIndicator()
                else Button(onClick = { picker.launch(null) }) { Text("Choose library folder") }
                if (folderState.unsupported || folderState.error) Text("This folder is unavailable. Choose a folder on this device.", color = Muted)
            }
        }
        return
    }
    LaunchedEffect(folder.tree, library.media, library.isLoading) {
        if (library.tree == folder.tree && !library.isLoading) model.loadResumePositions(folder.tree, library.media)
    }
    LaunchedEffect(folder.tree, library.isMutating, library.isScanning) {
        if (!library.isMutating && !library.isScanning) model.refreshHiddenTitles(folder.tree)
    }
    CinemaLibrary(
        tree = folder.tree,
        folderName = folder.label,
        titles = snapshot.takeIf { it.tree == folder.tree }?.titles.orEmpty(),
        loading = folderState.busy || library.isLoading || library.isScanning,
        scanFailed = library.hasError,
        resume = resume.takeIf { it.tree == folder.tree }?.positions.orEmpty(),
        hidden = hidden.takeIf { it.tree == folder.tree }?.titles.orEmpty(),
        onPlay = model::play,
        onScan = model.session::startScan,
        onChooseFolder = { picker.launch(Uri.parse(folder.tree)) },
        onForget = model::forgetFolder,
        onHide = model::hideTitle,
        onRestore = model::restoreTitle,
    )
}

@Composable
internal fun CinemaLibrary(
    tree: String,
    folderName: String,
    titles: List<LocalTitle>,
    loading: Boolean = false,
    scanFailed: Boolean = false,
    resume: Map<String, PlaybackResumePoint> = emptyMap(),
    hidden: List<LocalTitle> = emptyList(),
    onPlay: (DiscoveredLocalMedia) -> Unit,
    onScan: () -> Unit = {},
    onChooseFolder: () -> Unit = {},
    onForget: () -> Unit = {},
    onHide: (LocalTitle) -> Unit = {},
    onRestore: (LocalTitle) -> Unit = {},
) {
    val context = LocalContext.current
    val resolver = remember(context, tree) { LocalArtworkResolver.create(context, tree) }
    val settingsStore = remember(context) { PlayerUiSettingsStore(context) }
    var glass by rememberSaveable { mutableStateOf(settingsStore.glassEnabled()) }
    var tab by rememberSaveable(tree) { mutableStateOf(CinemaTab.HOME) }
    var query by rememberSaveable(tree) { mutableStateOf("") }
    var selection by rememberSaveable(tree) { mutableStateOf<String?>(null) }
    var settings by rememberSaveable { mutableStateOf(false) }
    val title = titles.firstOrNull { it.key == selection }
    val backdrop = rememberLayerBackdrop()
    val reduceMotion = rememberSystemReduceMotion()
    val capture = glass && isGlassSupported()
    BackHandler(title != null || settings || tab != CinemaTab.HOME) {
        when {
            settings -> settings = false
            title != null -> selection = null
            else -> tab = CinemaTab.HOME
        }
    }

    CompositionLocalProvider(
        LocalContentColor provides Color.White,
        LocalLiquidGlassEnabled provides glass,
        LocalReduceMotion provides reduceMotion,
    ) {
        Box(Modifier.fillMaxSize().background(Ink)) {
            Column(
                Modifier.fillMaxSize()
                    .then(if (capture) Modifier.layerBackdrop(backdrop) else Modifier)
                    .background(Brush.linearGradient(listOf(Color(0xFF20334C), Ink, Color(0xFF32203E))))
                    .safeDrawingPadding(),
            ) {
                when {
                    settings -> LibrarySettings(folderName, glass, hidden, onScan, onChooseFolder, onForget, onRestore, {
                        glass = it
                        settingsStore.setGlassEnabled(it)
                    }, { settings = false })
                    title != null -> TitlePage(tree, title, resolver, onPlay, {
                        onHide(title)
                        selection = null
                    }, { selection = null })
                    else -> key(tab) {
                        val localMatches by produceState<List<LocalTitle>?>(null, titles, tab, query) {
                            if (tab == CinemaTab.SEARCH) {
                                value = null
                                value = withContext(Dispatchers.Default) { findCinemaTitles(titles, query) }
                            }
                        }
                        val results = remember(titles, tab, localMatches) {
                            when (tab) {
                                CinemaTab.HOME -> titles
                                CinemaTab.MOVIES -> titles.filterNot { it.isSeries }
                                CinemaTab.SHOWS -> titles.filter { it.isSeries }
                                CinemaTab.SEARCH -> localMatches.orEmpty()
                            }
                        }
                        val filtering = tab == CinemaTab.SEARCH && localMatches == null
                        val recent = remember(titles, resume) { LocalCatalogue.continueWatching(titles, resume).take(12) }
                        LazyColumn(
                            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 108.dp),
                            verticalArrangement = Arrangement.spacedBy(22.dp),
                        ) {
                            item {
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        if (tab == CinemaTab.HOME) "Library" else tab.label,
                                        Modifier.weight(1f),
                                        style = MaterialTheme.typography.displaySmall,
                                    )
                                    TextButton(onClick = { settings = true }) { Text("Manage") }
                                }
                            }
                            if (tab == CinemaTab.SEARCH) item {
                                CinemaSearchField(query, { query = it }, "Search your library")
                            }
                            if (loading || filtering) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
                            if (scanFailed) item { Text("Folder scan failed. Use Manage to retry.", color = Muted) }
                            if (!loading && !filtering && results.isEmpty()) item {
                                Text(
                                    if (tab == CinemaTab.SEARCH && query.isNotBlank()) "No matches for “$query”"
                                    else if (titles.isEmpty()) "No videos found in this library."
                                    else "No titles in this view.",
                                    color = Muted,
                                )
                                if (titles.isEmpty()) Button(onClick = onScan) { Text("Scan folder") }
                            }
                            if (tab == CinemaTab.HOME) {
                                val featured = results.firstOrNull()
                                if (featured != null) item {
                                    Feature(tree, featured, resolver, onPlay = { onPlay(featured.files.first()) }) {
                                        selection = featured.key
                                    }
                                }
                                if (recent.isNotEmpty()) item {
                                    PosterShelf("Continue Watching", tree, recent.map { it.title }.distinctBy { it.key }, resolver) { entry ->
                                        recent.firstOrNull { it.title.key == entry.key }?.let { onPlay(it.media) }
                                    }
                                }
                                val movies = results.filterNot { it.isSeries }
                                val shows = results.filter { it.isSeries }
                                if (movies.isNotEmpty()) item { PosterShelf("Movies", tree, movies, resolver) { selection = it.key } }
                                if (shows.isNotEmpty()) item { PosterShelf("TV Shows", tree, shows, resolver) { selection = it.key } }
                            } else {
                                items(results.chunked(2), key = { it.first().key }) { row ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                        row.forEach { item ->
                                            Poster(tree, item, resolver, Modifier.weight(1f)) { selection = item.key }
                                        }
                                        if (row.size == 1) Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if (title == null && !settings) {
                Row(
                    Modifier.align(Alignment.BottomCenter).navigationBarsPadding().imePadding()
                        .padding(horizontal = 18.dp, vertical = 12.dp).widthIn(max = 520.dp).fillMaxWidth()
                        .cinemaGlass(backdrop, glass)
                        .padding(5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CinemaTab.entries.forEach { destination ->
                        val active = destination == tab
                        Box(
                            Modifier.weight(1f).heightIn(min = 48.dp).clip(Capsule)
                                .background(if (active) Color.White.copy(alpha = .23f) else Color.Transparent)
                                .semantics { selected = active }
                                .clickable(role = Role.Tab) { tab = destination },
                            contentAlignment = Alignment.Center,
                        ) {
                            val color = if (active) Color.White else Muted
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                PlayerGlyphIcon(destination.icon, null, size = 18.dp, tint = color)
                                Text(destination.label, color = color, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}

internal fun findCinemaTitles(titles: List<LocalTitle>, query: String): List<LocalTitle> {
    val words = searchWords(query)
    if (words.isEmpty()) return titles
    return titles.filter { title ->
        val label = searchWords("${title.title} ${title.year?.toString().orEmpty()}")
        val unmatched = words.filterNot { word -> label.any { it.contains(word) } }
        if (unmatched.isEmpty()) return@filter true
        val filenames = title.files.flatMap { searchWords(it.displayName) }
        unmatched.all { word -> filenames.any { it.contains(word) } }
    }
}

@Composable
private fun CinemaSearchField(value: String, onChange: (String) -> Unit, hint: String) {
    BasicTextField(
        value = value,
        onValueChange = onChange,
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color.White),
        cursorBrush = SolidColor(Color.White),
        modifier = Modifier.fillMaxWidth().semantics { testTag = hint },
        decorationBox = { input ->
            Row(
                Modifier.fillMaxWidth().clip(Capsule).background(Panel).padding(start = 16.dp, end = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                PlayerGlyphIcon(PlayerGlyph.SEARCH, null)
                Box(Modifier.weight(1f).padding(vertical = 15.dp)) {
                    if (value.isEmpty()) Text(hint, color = Muted)
                    input()
                }
                if (value.isNotEmpty()) TextButton(onClick = { onChange("") }) { Text("Clear") }
            }
        },
    )
}

@Composable
private fun Feature(tree: String, title: LocalTitle, resolver: LocalArtworkResolver?, onPlay: () -> Unit, onDetails: (() -> Unit)? = null) {
    val source = rememberLayerBackdrop()
    val capture = LocalLiquidGlassEnabled.current && isGlassSupported()
    Box(Modifier.fillMaxWidth().heightIn(min = 306.dp).clip(RoundedCornerShape(28.dp))) {
        Box(Modifier.matchParentSize().then(if (capture) Modifier.layerBackdrop(source) else Modifier)) {
            CinemaArt(tree, title, resolver, wide = true)
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xED080A10)))))
        }
        Column(Modifier.align(Alignment.BottomStart).padding(20.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Text(title.title, style = MaterialTheme.typography.displaySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(title.caption(), color = Muted)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Button(onClick = onPlay) { Text("Play") }
                if (onDetails != null) TextButton(onClick = onDetails, modifier = Modifier.cinemaGlass(source, capture)) { Text("Details", color = Color.White) }
            }
        }
    }
}

@Composable
private fun PosterShelf(label: String, tree: String, titles: List<LocalTitle>, resolver: LocalArtworkResolver?, onOpen: (LocalTitle) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(label, style = MaterialTheme.typography.titleLarge)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(titles, key = { it.key }) {
                Poster(tree, it, resolver, Modifier.width(134.dp)) { onOpen(it) }
            }
        }
    }
}

@Composable
private fun Poster(tree: String, title: LocalTitle, resolver: LocalArtworkResolver?, modifier: Modifier, onOpen: () -> Unit) {
    Column(modifier.clip(RoundedCornerShape(16.dp)).clickable(role = Role.Button, onClick = onOpen)) {
        Box(Modifier.fillMaxWidth().aspectRatio(2f / 3f).clip(RoundedCornerShape(16.dp))) {
            CinemaArt(tree, title, resolver, wide = false)
        }
        Text(title.title, Modifier.padding(top = 7.dp), maxLines = 2, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleSmall)
        Text(title.caption(), color = Muted, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun CinemaArt(tree: String, title: LocalTitle, resolver: LocalArtworkResolver?, wide: Boolean) {
    val listing = rememberStoreListing(tree, title)
    val local by produceState<Uri?>(null, resolver, title.key, wide) {
        value = if (wide) resolver?.findBackdrop(title) else resolver?.find(title)
    }
    val image = catalogueArtwork(local, if (wide) listing?.backdrop else listing?.poster)
    val colors = listOf(Color(0xFF395575), Color(0xFF624360), Color(0xFF315B58), Color(0xFF6D5140))
    val color = colors[title.key.hashCode().ushr(1) % colors.size]
    Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(color, Ink))), contentAlignment = Alignment.Center) {
        if (image == null) Text(title.title.take(1).uppercase(), style = MaterialTheme.typography.displayLarge, color = Color.White.copy(alpha = .35f))
        else AsyncImage(image, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
    }
}

private fun LocalTitle.caption(): String = listOfNotNull(
    if (isSeries) "TV Show" else "Movie",
    year?.toString(),
).joinToString(" · ")

@Composable
private fun TitlePage(
    tree: String,
    title: LocalTitle,
    resolver: LocalArtworkResolver?,
    onPlay: (DiscoveredLocalMedia) -> Unit,
    onHide: () -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listing = rememberStoreListing(tree, title)
    var onlineQuery by rememberSaveable(tree, title.key) { mutableStateOf(title.title) }
    var matches by remember(tree, title.key) { mutableStateOf(emptyList<ListingMatch>()) }
    var searching by remember(tree, title.key) { mutableStateOf(false) }
    var feedback by remember(tree, title.key) { mutableStateOf("") }
    var showLookup by rememberSaveable(tree, title.key) { mutableStateOf(false) }
    var confirmHide by rememberSaveable(tree, title.key) { mutableStateOf(false) }
    fun request(action: suspend () -> Unit) {
        searching = true
        feedback = ""
        scope.launch {
            try {
                action()
            } catch (_: java.io.IOException) {
                feedback = "Cinemeta is unavailable. Try again."
            } catch (_: org.json.JSONException) {
                feedback = "Cinemeta returned an unreadable listing."
            } finally {
                searching = false
            }
        }
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 30.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item { TextButton(onClick = onBack) { Text("Back to library") } }
        item { Feature(tree, title, resolver, { onPlay(title.files.first()) }) }
        listing?.let {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (it.genre.isNotBlank()) Text(it.genre, color = Muted)
                    if (it.summary.isNotBlank()) Text(it.summary, style = MaterialTheme.typography.bodyLarge)
                    Text("Cinemeta", color = Muted, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
        item {
            TextButton(onClick = { showLookup = !showLookup }) {
                Text(if (showLookup) "Close online lookup" else "Find artwork and details")
            }
        }
        if (showLookup) item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Search sends this title to Cinemeta.", color = Muted)
                CinemaSearchField(onlineQuery, { onlineQuery = it }, "Title to look up")
                Button(
                    enabled = onlineQuery.isNotBlank() && !searching,
                    onClick = {
                        val term = onlineQuery.trim()
                        matches = emptyList()
                        request {
                            matches = findListings(title, term)
                            if (matches.isEmpty()) feedback = "No results. Try a shorter title."
                        }
                    },
                ) { Text("Search Cinemeta") }
                if (searching) LinearProgressIndicator(Modifier.fillMaxWidth())
                if (feedback.isNotEmpty()) Text(feedback, color = Muted)
                if (matches.isNotEmpty()) Text("Choose the matching title", style = MaterialTheme.typography.titleMedium)
            }
        }
        if (showLookup) items(matches, key = { "listing:${it.id}" }) { match ->
            ListItem(
                headlineContent = { Text(match.name) },
                supportingContent = if (match.year.isBlank()) null else ({ Text(match.year) }),
                leadingContent = {
                    AsyncImage(
                        match.poster.takeIf(String::isNotBlank),
                        null,
                        Modifier.size(36.dp, 54.dp).clip(RoundedCornerShape(5.dp)).background(Ink),
                        contentScale = ContentScale.Crop,
                    )
                },
                modifier = Modifier.clip(RoundedCornerShape(16.dp)).clickable(enabled = !searching, role = Role.Button) {
                    request {
                        saveListing(context, tree, title, match)
                        matches = emptyList()
                        feedback = "Artwork and details updated."
                    }
                },
                colors = ListItemDefaults.colors(containerColor = Panel),
            )
        }
        item(key = "video-preview") {
            val frame by produceState<Uri?>(null, resolver, title.key) {
                value = resolver?.findVideoFrame(title)
            }
            frame?.let { image ->
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Video preview", style = MaterialTheme.typography.titleMedium)
                    AsyncImage(
                        image,
                        "Frame from ${title.title}",
                        Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(RoundedCornerShape(16.dp))
                            .clickable(role = Role.Button, onClickLabel = "Play") { onPlay(title.files.first()) },
                        contentScale = ContentScale.Fit,
                    )
                }
            }
        }
        if (title.isSeries) {
            item { Text("Episodes", style = MaterialTheme.typography.titleLarge) }
            items(title.files, key = { it.documentId }) { episode ->
                val parsed = MediaNameParser.parse(episode.displayName) as? ParsedMediaName.Episode
                ListItem(
                    headlineContent = { Text(parsed?.let { "Season ${it.season} · Episode ${it.episode}" } ?: episode.displayName) },
                    supportingContent = { if (parsed != null) Text(episode.displayName, maxLines = 2) },
                    modifier = Modifier.clip(RoundedCornerShape(16.dp)).clickable { onPlay(episode) },
                    colors = ListItemDefaults.colors(containerColor = Panel),
                )
            }
        }
        item { TextButton(onClick = { confirmHide = true }) { Text("Hide from library") } }
    }
    if (confirmHide) Confirmation("Hide ${title.title}?", "You can restore it from Manage.", onHide) { confirmHide = false }
}

@Composable
private fun LibrarySettings(
    folder: String,
    glass: Boolean,
    hidden: List<LocalTitle>,
    onScan: () -> Unit,
    onChooseFolder: () -> Unit,
    onForget: () -> Unit,
    onRestore: (LocalTitle) -> Unit,
    onGlass: (Boolean) -> Unit,
    onBack: () -> Unit,
) {
    var confirmForget by rememberSaveable { mutableStateOf(false) }
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { TextButton(onClick = onBack) { Text("Back to library") } }
        item { Text("Manage Library", style = MaterialTheme.typography.displaySmall) }
        item { Text(folder, color = Muted)
            Text("Artwork and details are looked up automatically using title names and media type.", color = Muted) }
        item {
            Row(
                Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    .toggleable(value = glass, role = Role.Switch, onValueChange = onGlass),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(if (glass) "Liquid Glass on" else "Liquid Glass off", Modifier.weight(1f))
                Switch(checked = glass, onCheckedChange = null)
            }
        }
        item { TextButton(onClick = { onScan(); onBack() }) { Text("Scan folder") } }
        item { TextButton(onClick = onChooseFolder) { Text("Change folder") } }
        item { TextButton(onClick = { confirmForget = true }) { Text("Forget folder") } }
        if (hidden.isNotEmpty()) {
            item { Text("Hidden titles", style = MaterialTheme.typography.titleLarge) }
            items(hidden, key = { it.key }) { entry ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(entry.title, Modifier.weight(1f))
                    TextButton(onClick = { onRestore(entry) }) { Text("Restore") }
                }
            }
        }
    }
    if (confirmForget) Confirmation("Forget this folder?", "Choose a folder again to rebuild the library.", onForget) {
        confirmForget = false
    }
}

@Composable
private fun Confirmation(title: String, message: String, onConfirm: () -> Unit, onCancel: () -> Unit) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = { TextButton(onClick = { onCancel(); onConfirm() }) { Text("Confirm") } },
        dismissButton = { TextButton(onClick = onCancel) { Text("Cancel") } },
    )
}
