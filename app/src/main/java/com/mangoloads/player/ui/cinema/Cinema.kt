package com.mangoloads.player.ui.cinema

import android.net.Uri
import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.mangoloads.player.ui.glass.*
import com.mangoloads.player.ui.glass.floatingtabbar.rememberFloatingTabBarScrollConnection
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

internal enum class CinemaTab(val label: String) { HOME("Home"), MOVIES("Movies"), SHOWS("Shows"), SEARCH("Search") }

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
    val dockScroll = rememberFloatingTabBarScrollConnection()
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
        LocalAppBackdrop provides backdrop,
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
                            modifier = Modifier.nestedScroll(dockScroll),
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
                PlayerGlassDock(
                    selected = tab.ordinal,
                    onSelected = { tab = CinemaTab.entries[it] },
                    scrollConnection = dockScroll,
                    modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().imePadding()
                        .padding(horizontal = 18.dp, vertical = 12.dp).widthIn(max = 520.dp).fillMaxWidth(),
                )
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
    val listState = rememberLazyListState()
    var trailerError by remember(title.key) { mutableStateOf(false) }
    val localEpisodes = remember(title.files) {
        title.files.mapNotNull { file ->
            val parsed = MediaNameParser.parse(file.displayName) as? ParsedMediaName.Episode ?: return@mapNotNull null
            (parsed.season to parsed.episode) to file
        }.toMap()
    }
    val onlineEpisodes = remember(listing) {
        listing?.episodes.orEmpty().associateBy { it.season to it.number }
    }
    val seasons = remember(localEpisodes, onlineEpisodes) {
        (localEpisodes.keys + onlineEpisodes.keys).map { it.first }.distinct().sorted()
    }
    var requestedSeason by rememberSaveable(title.key) { mutableStateOf<Int?>(null) }
    val season = requestedSeason?.takeIf { it in seasons } ?: localEpisodes.keys.minOfOrNull { it.first } ?: seasons.firstOrNull()
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        state = listState,
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 30.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(key = "title-header") {
            DetailHeader(tree, title, resolver, listing, listState, onBack, { onPlay(title.files.first()) }) {
                val url = if (listing?.trailerId != null) {
                    Uri.parse("https://www.youtube.com/watch").buildUpon().appendQueryParameter("v", listing.trailerId).build()
                } else {
                    Uri.parse("https://www.youtube.com/results").buildUpon()
                        .appendQueryParameter("search_query", "${title.title} ${title.year ?: ""} official trailer").build()
                }
                try {
                    context.startActivity(Intent(Intent.ACTION_VIEW, url))
                } catch (_: ActivityNotFoundException) {
                    trailerError = true
                }
            }
        }
        if (trailerError) item { Text("No app can open YouTube.", color = Muted) }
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
        if (title.isSeries && season != null) {
            item(key = "season-menu") {
                SeasonSelector(
                    seasons, season,
                    artwork = { number ->
                        listing?.episodes.orEmpty().firstOrNull { it.season == number && it.image.isNotBlank() }?.image
                            ?: listing?.poster
                    },
                    onChange = { requestedSeason = it },
                )
            }
            val keys = (localEpisodes.keys + onlineEpisodes.keys).filter { it.first == season }.distinct().sortedBy { it.second }
            items(keys, key = { "episode:${it.first}:${it.second}" }) { key ->
                val local = localEpisodes[key]
                val online = onlineEpisodes[key]
                val titleText = online?.name?.takeIf(String::isNotBlank) ?: "Episode ${key.second}"
                val localFrame by produceState<Uri?>(null, local, resolver, online?.image) {
                    if (local != null && online?.image.isNullOrBlank()) {
                        value = resolver?.findVideoFrame(title.copy(files = listOf(local)))
                    }
                }
                val image: Any? = online?.image?.takeIf(String::isNotBlank) ?: localFrame
                ListItem(
                    headlineContent = { Text(titleText) },
                    supportingContent = { Text("Episode ${key.second}" + if (local == null) " · Artwork and details only" else " · Play") },
                    leadingContent = {
                        AsyncImage(
                            image, null,
                            Modifier.size(92.dp, 52.dp).clip(RoundedCornerShape(8.dp)).background(Ink),
                            contentScale = ContentScale.Crop,
                        )
                    },
                    modifier = Modifier.clip(RoundedCornerShape(16.dp))
                        .clickable(enabled = local != null, role = Role.Button) { local?.let(onPlay) },
                    colors = ListItemDefaults.colors(containerColor = Panel),
                )
            }
        }
        item { TextButton(onClick = { confirmHide = true }) { Text("Hide from library") } }
        if (!listing?.cast.isNullOrEmpty()) item(key = "cast") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Cast", style = MaterialTheme.typography.titleLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(listing?.cast.orEmpty().distinct()) { person ->
                        Text(person, Modifier.background(Panel, Capsule).padding(horizontal = 16.dp, vertical = 12.dp))
                    }
                }
            }
        }
    }
    if (confirmHide) Confirmation("Hide ${title.title}?", "You can restore it from Manage.", onHide) { confirmHide = false }
}

/*
 * Title reveal adapted from brrMusic CoverTransition.kt and DetailScreen.kt
 * at 20be225bed5f188312915fe7a1449d3312e8b338 (GPL-3.0).
 */
@Composable
private fun DetailHeader(
    tree: String,
    title: LocalTitle,
    resolver: LocalArtworkResolver?,
    listing: StoreListing?,
    state: LazyListState,
    onBack: () -> Unit,
    onPlay: () -> Unit,
    onTrailer: () -> Unit,
) {
    val reduceMotion = LocalReduceMotion.current
    val reveal = remember(title.key) { Animatable(if (reduceMotion) 1f else 0f) }
    LaunchedEffect(reduceMotion) {
        if (reduceMotion) reveal.snapTo(1f)
        else reveal.animateTo(1f, tween(durationMillis = 420, delayMillis = 120, easing = FastOutSlowInEasing))
    }
    var logoLoaded by remember(listing?.logo) { mutableStateOf(false) }
    Box(Modifier.fillMaxWidth().heightIn(min = 338.dp).clip(RoundedCornerShape(28.dp))) {
        Box(Modifier.matchParentSize().graphicsLayer {
            if (!reduceMotion && state.firstVisibleItemIndex == 0) {
                translationY = (state.firstVisibleItemScrollOffset * .28f).coerceAtMost(size.height * .3f)
            }
        }) { CinemaArt(tree, title, resolver, wide = true) }
        Box(Modifier.matchParentSize().background(
            Brush.verticalGradient(listOf(Color(0x99212536), Color.Transparent, Color(0xF5090A10))),
        ))
        TextButton(onClick = onBack, modifier = Modifier.align(Alignment.TopStart).padding(8.dp)) {
            Text("Back to library", color = Color.White)
        }
        Column(
            Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(20.dp).graphicsLayer {
                compositingStrategy = CompositingStrategy.ModulateAlpha
                alpha = reveal.value
                translationY = (1f - reveal.value) * 14.dp.toPx()
            },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            val logo = listing?.logo?.takeIf { it.isNotBlank() }
            Box(contentAlignment = Alignment.Center) {
                if (logo != null) {
                    AsyncImage(
                        logo, if (logoLoaded) title.title else null,
                        Modifier.fillMaxWidth(.75f).height(72.dp),
                        contentScale = ContentScale.Fit,
                        onSuccess = { logoLoaded = true },
                        onError = { logoLoaded = false },
                    )
                }
                if (!logoLoaded) Text(title.title, style = MaterialTheme.typography.displaySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            Text(title.caption(), color = Muted)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onPlay) { Text("Play") }
                TextButton(
                    onClick = onTrailer,
                    modifier = Modifier.glassJelly().lightweightLiquidGlass(Capsule, Panel),
                ) { Text(if (listing?.trailerId != null) "Watch trailer" else "Find trailer on YouTube", color = Color.White) }
            }
        }
    }
}

@Composable
private fun SeasonSelector(seasons: List<Int>, season: Int, artwork: (Int) -> String?, onChange: (Int) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val label: (Int) -> String = { if (it == 0) "Specials" else "Season $it" }
    Box {
        TextButton(
            onClick = { expanded = true },
            modifier = Modifier.glassJelly().lightweightLiquidGlass(Capsule, Panel),
        ) { Text("${label(season)} ▾", color = Color.White) }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, shape = RoundedCornerShape(22.dp)) {
            seasons.forEach { number ->
                DropdownMenuItem(
                    text = { Text(label(number)) },
                    leadingIcon = {
                        AsyncImage(
                            artwork(number), null,
                            Modifier.size(44.dp, 32.dp).clip(RoundedCornerShape(6.dp)).background(Ink),
                            contentScale = ContentScale.Crop,
                        )
                    },
                    trailingIcon = { if (number == season) Text("✓") },
                    onClick = { onChange(number); expanded = false },
                )
            }
        }
    }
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
