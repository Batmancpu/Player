package com.mangoloads.player.ui.library

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import coil3.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mangoloads.player.R
import com.mangoloads.player.data.backup.PortableBackupRuntime
import com.mangoloads.player.ui.cinema.CinemaDock
import com.mangoloads.player.ui.cinema.cinemaGlass
import com.mangoloads.player.ui.cinema.rememberCinemaDockScrollState
import com.mangoloads.player.ui.glass.LocalLiquidGlassEnabled
import com.mangoloads.player.ui.glass.LocalReduceMotion
import com.mangoloads.player.ui.glass.isGlassSupported
import com.mangoloads.player.ui.glass.PlayerUiSettingsStore
import com.mangoloads.player.ui.glass.rememberSystemReduceMotion
import com.mangoloads.player.ui.icons.PlayerGlyph
import com.mangoloads.player.ui.icons.PlayerGlyphIcon
import com.mangoloads.player.ui.player.PlaybackResumePoint
import com.mangoloads.player.ui.player.formatPlaybackTime
import com.mangoloads.player.ui.theme.PlayerPalette
import io.github.neoruaa.glasmio.glass.GlasmioBackdropProvider
import io.github.neoruaa.glasmio.glass.render.backdrops.layerBackdrop
import io.github.neoruaa.glasmio.glass.render.backdrops.rememberLayerBackdrop
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LocalLibraryScreen(
    model: LibraryViewModel,
) {
    val context = LocalContext.current
    val folderState by model.folder.collectAsState()
    val library by model.session.state.collectAsState()
    val snapshot by model.catalogue.collectAsState()
    val resumeSnapshot by model.resumeCatalogue.collectAsState()
    val hiddenLibrary by model.hiddenLibrary.collectAsState()
    val folder = folderState.folder
    if (folder == null || folderState.busy) {
        FolderSetupScreen(model)
        return
    }
    LaunchedEffect(folder.tree, library.tree, library.media, library.isLoading) {
        if (library.tree == folder.tree && !library.isLoading) {
            model.loadResumePositions(
                folder.tree,
                library.media,
            )
        }
    }
    LaunchedEffect(folder.tree, library.tree, library.media, library.isLoading, library.isMutating, library.isScanning, library.isRefreshing) {
        if (library.tree == folder.tree && !library.isLoading && !library.isMutating && !library.isScanning && !library.isRefreshing) {
            model.refreshHiddenTitles(folder.tree)
        }
    }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) model.connectFolder(uri.toString())
    }
    LocalLibraryContent(
        folder, library, snapshot,
        onScan = model.session::startScan,
        onCancel = model.session::cancelScan,
        scanStillRunning = { model.session.state.value.isScanning },
        onChooseFolder = { picker.launch(Uri.parse(folder.tree)) },
        onPlay = model::play,
        onForgetFolder = model::forgetFolder,
        resumePositions = resumeSnapshot.takeIf { it.tree == folder.tree }?.positions.orEmpty(),
        hiddenTitles = hiddenLibrary.titles.takeIf { hiddenLibrary.tree == folder.tree }.orEmpty(),
        hiddenItemsLoading = hiddenLibrary.tree != folder.tree || hiddenLibrary.isLoading,
        hiddenItemsFailed = hiddenLibrary.hasError,
        onHideTitle = model::hideTitle,
        onRestoreTitle = model::restoreTitle,
        onRefreshHiddenTitles = { model.refreshHiddenTitles(folder.tree) },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LocalLibraryContent(
    folder: LocalFolder,
    library: LibrarySessionState,
    snapshot: CatalogueSnapshot,
    onScan: () -> Unit,
    onCancel: () -> Unit,
    scanStillRunning: () -> Boolean,
    onChooseFolder: () -> Unit,
    onPlay: (DiscoveredLocalMedia) -> Unit,
    onForgetFolder: () -> Unit = {},
    resumePositions: Map<String, PlaybackResumePoint> = emptyMap(),
    hiddenTitles: List<LocalTitle> = emptyList(),
    hiddenItemsLoading: Boolean = false,
    hiddenItemsFailed: Boolean = false,
    onHideTitle: (LocalTitle) -> Unit = {},
    onRestoreTitle: (LocalTitle) -> Unit = {},
    onRefreshHiddenTitles: () -> Unit = {},
) {
    val titles = snapshot.takeIf { it.tree == folder.tree }?.titles.orEmpty()
    val matchingLibrary = library.takeIf { it.tree == folder.tree }
    val loading = matchingLibrary == null || library.isLoading || snapshot.tree != folder.tree
    var query by rememberSaveable { mutableStateOf("") }
    var selectedDestination by rememberSaveable { mutableIntStateOf(0) }
    val filter = when (selectedDestination) {
        1 -> CatalogueFilter.MOVIES
        2 -> CatalogueFilter.SERIES
        else -> CatalogueFilter.ALL
    }
    val searchFocusRequester = remember { FocusRequester() }
    var selectedKey by rememberSaveable { mutableStateOf<String?>(null) }
    var settings by rememberSaveable { mutableStateOf(false) }
    var showHiddenItems by rememberSaveable { mutableStateOf(false) }
    var titlePendingHide by remember { mutableStateOf<LocalTitle?>(null) }
    var confirmForget by rememberSaveable { mutableStateOf(false) }
    val results = remember(titles, query, filter) { LocalCatalogue.search(titles, query, filter) }
    val movieShelf = remember(results) { results.filterNot(LocalTitle::isSeries) }
    val seriesShelf = remember(results) { results.filter(LocalTitle::isSeries) }
    val continueWatching = remember(titles, resumePositions) {
        LocalCatalogue.continueWatching(titles, resumePositions).take(MAX_CONTINUE_WATCHING_ITEMS)
    }
    val selected = titles.firstOrNull { it.key == selectedKey }
    val context = LocalContext.current
    val localArtworkResolver = remember(context, folder.tree) {
        LocalArtworkResolver.create(context, folder.tree)
    }
    val uiSettings = remember(context) { PlayerUiSettingsStore(context) }
    val initialGlass = remember(uiSettings) { uiSettings.glassEnabled() }
    val confirmedGlass by PortableBackupRuntime.confirmedGlass.collectAsState()
    val glassEnabled = confirmedGlass ?: initialGlass
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val focus = LocalFocusManager.current
    val started = stringResource(R.string.catalogue_scan_started)
    val cancelled = stringResource(R.string.library_scan_cancelled)
    val finished = stringResource(R.string.catalogue_scan_finished)
    fun scanAction() {
        if (library.isScanning) {
            val wasRunning = scanStillRunning()
            onCancel()
            scope.launch { snackbar.showSnackbar(if (wasRunning) cancelled else finished) }
        } else {
            onScan()
            scope.launch { snackbar.showSnackbar(started) }
        }
    }
    val appBackdrop = rememberLayerBackdrop()
    val dockScroll = rememberCinemaDockScrollState(initialIsInline = false)
    val reduceMotion = rememberSystemReduceMotion()
    CompositionLocalProvider(
        LocalLiquidGlassEnabled provides glassEnabled,
        LocalReduceMotion provides reduceMotion,
    ) {
    GlasmioBackdropProvider(backdrop = appBackdrop) {
    Box(Modifier.fillMaxSize()) {
    val glassSource = if (glassEnabled && isGlassSupported()) Modifier.layerBackdrop(appBackdrop) else Modifier
    val headerBackdrop = rememberLayerBackdrop()
    Box(Modifier.matchParentSize()
        .then(if (glassEnabled && isGlassSupported()) Modifier.layerBackdrop(headerBackdrop) else Modifier)
        .background(Brush.linearGradient(listOf(Color(0xFF263349), PlayerPalette.background, PlayerPalette.surface))))
    Scaffold(
        modifier = Modifier.then(glassSource)
            .semantics { stateDescription = if (dockScroll.isInline) "Compact navigation" else "Expanded navigation" },
        containerColor = Color.Transparent,
        contentColor = PlayerPalette.textPrimary,
        snackbarHost = { SnackbarHost(snackbar, modifier = Modifier.padding(bottom = 112.dp)) },
        contentWindowInsets = WindowInsets.safeDrawing.only(
            androidx.compose.foundation.layout.WindowInsetsSides.Horizontal + androidx.compose.foundation.layout.WindowInsetsSides.Top,
        ),
    ) { padding ->
        GlasmioBackdropProvider(backdrop = headerBackdrop) {
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp)) {
            Row(Modifier.fillMaxWidth().padding(top = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.catalogue_kicker), style = MaterialTheme.typography.labelSmall, color = PlayerPalette.accentMuted)
                    Text(
                        stringResource(if (selectedDestination == 3) R.string.nav_search else R.string.catalogue_title),
                        style = MaterialTheme.typography.headlineLarge,
                    )
                }
                TextButton(
                    onClick = { settings = true },
                    modifier = Modifier.cinemaGlass(headerBackdrop, glassEnabled, RoundedCornerShape(18.dp), PlayerPalette.surface.copy(alpha = 0.6f)),
                ) { Text(stringResource(R.string.catalogue_manage)) }
            }
            Row(Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.catalogue_counts, library.media.count { it.kind == LocalMediaKind.VIDEO }, library.media.count { it.kind == LocalMediaKind.SUBTITLE }),
                    color = PlayerPalette.textSecondary, style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
                TextButton(
                    onClick = ::scanAction,
                    enabled = !loading && !library.isMutating,
                    modifier = Modifier.cinemaGlass(headerBackdrop, glassEnabled, RoundedCornerShape(18.dp), PlayerPalette.surface.copy(alpha = 0.6f)),
                ) {
                    Text(stringResource(if (library.isScanning) R.string.library_scan_cancel else R.string.catalogue_refresh))
                }
            }
            OutlinedTextField(
                value = query, onValueChange = { query = it }, singleLine = true,
                label = { Text(stringResource(R.string.catalogue_search)) },
                leadingIcon = { PlayerGlyphIcon(PlayerGlyph.SEARCH, null) },
                modifier = Modifier.fillMaxWidth()
                    .cinemaGlass(headerBackdrop, glassEnabled, RoundedCornerShape(24.dp), PlayerPalette.surface.copy(alpha = 0.6f))
                    .focusRequester(searchFocusRequester),
                shape = RoundedCornerShape(24.dp),
            )
            Spacer(Modifier.height(12.dp))
            when {
                library.isScanning -> {
                    LinearProgressIndicator(Modifier.fillMaxWidth())
                    Text(stringResource(R.string.library_scan_progress), style = MaterialTheme.typography.bodySmall, color = PlayerPalette.textSecondary)
                }
                    library.isMutating -> {
                        LinearProgressIndicator(Modifier.fillMaxWidth())
                        Text(stringResource(R.string.library_updating), style = MaterialTheme.typography.bodySmall, color = PlayerPalette.textSecondary)
                    }
                    library.mutationFailed -> Text(stringResource(R.string.library_update_failed), color = PlayerPalette.accentMuted)
                library.hasError -> Text(stringResource(R.string.library_scan_error), color = PlayerPalette.accentMuted)
                library.wasCancelled -> Text(cancelled, color = PlayerPalette.textSecondary, style = MaterialTheme.typography.bodySmall)
                library.hasCompletedScan -> Text(finished, color = PlayerPalette.textSecondary, style = MaterialTheme.typography.bodySmall)
            }
            if (loading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            } else if (results.isEmpty()) {
                Column(Modifier.fillMaxWidth().padding(vertical = 40.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    when {
                        titles.isEmpty() && hiddenTitles.isNotEmpty() -> {
                            Text(stringResource(R.string.library_all_titles_hidden), style = MaterialTheme.typography.titleLarge)
                            TextButton(onClick = {
                                settings = true
                                showHiddenItems = true
                                onRefreshHiddenTitles()
                            }) { Text(stringResource(R.string.library_view_hidden_titles)) }
                        }
                        titles.isEmpty() -> {
                            Text(stringResource(R.string.library_index_empty), style = MaterialTheme.typography.titleLarge)
                            Button(onClick = ::scanAction) { Text(stringResource(R.string.library_scan_start)) }
                        }
                        else -> {
                            Text(stringResource(R.string.catalogue_no_matches), style = MaterialTheme.typography.titleLarge)
                            TextButton(onClick = { query = ""; selectedDestination = 0; focus.clearFocus() }) { Text(stringResource(R.string.catalogue_clear_search)) }
                        }
                    }
                }
            } else if (selectedDestination == 3 && query.isBlank()) {
                Box(Modifier.fillMaxWidth().padding(vertical = 40.dp), contentAlignment = Alignment.Center) {
                    Text(
                        stringResource(R.string.catalogue_search_prompt),
                        color = PlayerPalette.textSecondary,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            } else if (query.isBlank() && filter == CatalogueFilter.ALL) {
                val featuredTitle = movieShelf.firstOrNull() ?: seriesShelf.firstOrNull()
                LazyColumn(
                    contentPadding = PaddingValues(top = 16.dp, bottom = 112.dp),
                    verticalArrangement = Arrangement.spacedBy(26.dp),
                ) {
                    if (featuredTitle != null) {
                        item(key = "catalogue-featured") {
                            CatalogueFeatureHero(
                                tree = folder.tree,
                                title = featuredTitle,
                                localArtworkResolver = localArtworkResolver,
                                onPlay = { onPlay(featuredTitle.files.first()); selectedKey = null },
                                onDetails = { focus.clearFocus(); selectedKey = featuredTitle.key },
                            )
                        }
                    }
                    if (continueWatching.isNotEmpty()) {
                        item(key = "shelf-continue-watching") {
                            ContinueWatchingShelf(
                                tree = folder.tree,
                                entries = continueWatching,
                                localArtworkResolver = localArtworkResolver,
                                onPlay = { onPlay(it.media) },
                            )
                        }
                    }
                    if (movieShelf.isNotEmpty()) {
                        item(key = "shelf-movies") {
                            CatalogueShelf(
                                tree = folder.tree,
                                title = R.string.nav_movies,
                                titles = movieShelf,
                                localArtworkResolver = localArtworkResolver,
                                onSelect = { focus.clearFocus(); selectedKey = it.key },
                            )
                        }
                    }
                    if (seriesShelf.isNotEmpty()) {
                        item(key = "shelf-series") {
                            CatalogueShelf(
                                tree = folder.tree,
                                title = R.string.catalogue_shelf_series,
                                titles = seriesShelf,
                                localArtworkResolver = localArtworkResolver,
                                onSelect = { focus.clearFocus(); selectedKey = it.key },
                            )
                        }
                    }
                    item(key = "catalogue-local-note") {
                        Text(stringResource(R.string.catalogue_local_note), color = PlayerPalette.textTertiary, style = MaterialTheme.typography.bodySmall)
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(132.dp),
                    contentPadding = PaddingValues(top = 16.dp, bottom = 112.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp), verticalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    items(results, key = { it.key }) { title ->
                        LocalTitleCard(
                            folder.tree, title, localArtworkResolver,
                        ) { focus.clearFocus(); selectedKey = title.key }
                    }
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Text(stringResource(R.string.catalogue_local_note), color = PlayerPalette.textTertiary, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
    }
    if (selected != null) {
        val episodesBySeason = remember(selected.key, selected.files) {
            selected.files.mapNotNull { file ->
                (MediaNameParser.parse(file.displayName) as? ParsedMediaName.Episode)?.let { file to it }
            }.groupBy(keySelector = { it.second.season }, valueTransform = { it }).toSortedMap()
        }
        var detailBackdrop by remember(folder.tree, selected.key) { mutableStateOf<Uri?>(null) }
        LaunchedEffect(folder.tree, selected.key) {
            detailBackdrop = localArtworkResolver?.findBackdrop(selected)
        }
        val listing = rememberStoreListing(folder.tree, selected)
        val context = LocalContext.current
        var looking by remember(selected.key) { mutableStateOf(false) }
        var message by remember(selected.key) { mutableStateOf("") }
        LaunchedEffect(selected.key, looking) {
            if (looking) {
                message = try {
                    if (lookupListing(context, folder.tree, selected, requireCurrentSelection = true)) "" else "No unique Cinemeta match found. Your saved details are unchanged."
                } catch (e: java.io.IOException) {
                    "Cinemeta lookup unavailable. Try again later."
                } catch (e: org.json.JSONException) {
                    "Cinemeta returned an unreadable listing."
                }
                looking = false
            }
        }
        val detailsPaneTitle = stringResource(R.string.catalogue_detail_pane_title, selected.title)
        val detailsSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { selectedKey = null },
            sheetState = detailsSheetState,
            containerColor = PlayerPalette.surface,
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().semantics { paneTitle = detailsPaneTitle },
                contentPadding = PaddingValues(start = 24.dp, end = 24.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                item(key = "hero") {
                    val artworkDescription = stringResource(
                        if (detailBackdrop == null && listing?.backdrop.isNullOrBlank()) R.string.catalogue_detail_placeholder_description
                        else R.string.catalogue_detail_artwork_description,
                        selected.title,
                    )
                    val heroPalette = listOf(Color(0xFF26344A), Color(0xFF45364A), Color(0xFF24433D), Color(0xFF514033))
                    val heroColor = heroPalette[selected.key.hashCode().ushr(1) % heroPalette.size]
                    Box(
                        Modifier.fillMaxWidth().height(218.dp).clip(RoundedCornerShape(26.dp)),
                    ) {
                        if (detailBackdrop != null || !listing?.backdrop.isNullOrBlank()) {
                            AsyncImage(
                                model = catalogueArtwork(detailBackdrop, listing?.backdrop),
                                contentDescription = artworkDescription,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        } else {
                            Box(
                                Modifier.fillMaxSize()
                                    .background(Brush.linearGradient(listOf(heroColor, PlayerPalette.background)))
                                    .semantics { contentDescription = artworkDescription },
                            )
                            Text(
                                selected.title.take(1).uppercase(),
                                modifier = Modifier.align(Alignment.Center),
                                style = MaterialTheme.typography.displayLarge,
                                color = Color.White.copy(alpha = .24f),
                            )
                        }
                        Box(Modifier.fillMaxSize().background(
                            Brush.verticalGradient(listOf(Color.Black.copy(alpha = .10f), Color.Transparent, Color.Black.copy(alpha = .82f))),
                        ))
                        TextButton(
                            onClick = { selectedKey = null },
                            modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
                        ) { Text(stringResource(R.string.catalogue_close_details), color = Color.White) }
                        Column(
                            Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(selected.title, style = MaterialTheme.typography.headlineLarge, color = Color.White, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text(
                                selected.year?.toString() ?: stringResource(R.string.catalogue_on_device),
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = .82f),
                            )
                        }
                    }
                }
                item(key = "apple-listing") {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        listing?.let {
                            Text("Cinemeta · " + it.genre, style = MaterialTheme.typography.labelLarge)
                            if (it.summary.isNotBlank()) Text(it.summary)
                        }
                        if (listing == null) TextButton(enabled = !looking, onClick = { looking = true }) {
                            Text(if (looking) "Searching Cinemeta…" else "Search Cinemeta for this title")
                        }
                        if (message.isNotEmpty()) Text(message)
                    }
                }
                if (!selected.isSeries) {
                    item(key = "filename") {
                        Text(selected.files.first().displayName, color = PlayerPalette.textSecondary)
                    }
                    item(key = "play") {
                        Button(onClick = { onPlay(selected.files.first()); selectedKey = null }, modifier = Modifier.fillMaxWidth()) {
                            Text(stringResource(R.string.catalogue_play))
                        }
                    }
                } else {
                    item(key = "episode-count") {
                        Text(pluralStringResource(R.plurals.catalogue_episodes, selected.files.size, selected.files.size), color = PlayerPalette.textSecondary)
                    }
                    episodesBySeason.forEach { (season, episodes) ->
                        item(key = "season-$season") {
                            Text(
                                stringResource(R.string.catalogue_season, season),
                                modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 2.dp),
                                style = MaterialTheme.typography.labelLarge,
                                color = PlayerPalette.accentMuted,
                            )
                        }
                        items(episodes, key = { it.first.documentId }) { (file, episode) ->
                            TextButton(onClick = { onPlay(file); selectedKey = null }, modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    stringResource(R.string.catalogue_episode_label, episode.season, episode.episode),
                                    modifier = Modifier.fillMaxWidth(),
                                    color = PlayerPalette.textPrimary,
                                )
                            }
                        }
                    }
                }
                item(key = "hide-title") {
                    OutlinedButton(
                        onClick = { titlePendingHide = selected },
                        enabled = !library.isScanning && !library.isMutating,
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text(stringResource(R.string.catalogue_hide_title)) }
                }
                }
            }
        }
    CinemaDock(
        selected = selectedDestination,
        collapsed = dockScroll.isInline,
        source = appBackdrop,
        glass = glassEnabled,
        onSelected = { index, _ ->
            selectedDestination = index
            selectedKey = null
            if (index == 3) searchFocusRequester.requestFocus() else {
                query = ""
                focus.clearFocus()
            }
        },
        modifier = Modifier.align(Alignment.BottomCenter)
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 18.dp, vertical = 8.dp),
    )
    }
    }
    }
    if (settings) {
        ModalBottomSheet(
            onDismissRequest = { settings = false; showHiddenItems = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = PlayerPalette.surface,
        ) {
            if (showHiddenItems) {
                LazyColumn(
                    Modifier.fillMaxWidth().fillMaxHeight(.82f)
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(horizontal = 24.dp),
                    contentPadding = PaddingValues(top = 8.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item(key = "hidden-items-header") {
                        TextButton(onClick = { showHiddenItems = false }) {
                            Text(stringResource(R.string.hidden_items_back))
                        }
                        Text(stringResource(R.string.settings_hidden_items), style = MaterialTheme.typography.headlineMedium, color = PlayerPalette.textPrimary)
                        Text(stringResource(R.string.hidden_items_explanation), color = PlayerPalette.textSecondary, style = MaterialTheme.typography.bodySmall)
                    }
                    when {
                        hiddenItemsLoading -> item(key = "hidden-items-loading") {
                            Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator()
                            }
                        }
                        hiddenItemsFailed -> item(key = "hidden-items-error") {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(stringResource(R.string.hidden_items_load_failed), color = PlayerPalette.accentMuted)
                                TextButton(onClick = onRefreshHiddenTitles, modifier = Modifier.heightIn(min = 48.dp)) {
                                    Text(stringResource(R.string.hidden_items_retry))
                                }
                            }
                        }
                        hiddenTitles.isEmpty() -> item(key = "hidden-items-empty") {
                            Text(stringResource(R.string.hidden_items_empty), color = PlayerPalette.textSecondary, modifier = Modifier.padding(vertical = 24.dp))
                        }
                        else -> items(hiddenTitles, key = { "hidden:${it.key}" }) { title ->
                            Row(
                                Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(title.title, color = PlayerPalette.textPrimary, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        if (title.isSeries) pluralStringResource(R.plurals.catalogue_episodes, title.files.size, title.files.size)
                                        else stringResource(R.string.catalogue_card_movie),
                                        color = PlayerPalette.textSecondary,
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                }
                                TextButton(
                                    onClick = { onRestoreTitle(title) },
                                    enabled = !library.isScanning && !library.isMutating,
                                    modifier = Modifier.heightIn(min = 48.dp),
                                ) { Text(stringResource(R.string.hidden_items_restore)) }
                            }
                        }
                    }
                }
            } else {
            Column(
                Modifier.fillMaxWidth()
                    // Keep the last settings controls above Android's gesture/navigation area.
                    // Applying the inset before scrolling also leaves them reachable by touch.
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(stringResource(R.string.catalogue_settings), style = MaterialTheme.typography.headlineMedium, color = PlayerPalette.textPrimary)
                Text(folder.label, color = PlayerPalette.textSecondary)
                OutlinedButton(
                    onClick = { showHiddenItems = true; onRefreshHiddenTitles() },
                    enabled = !library.isScanning && !library.isMutating,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(R.string.settings_hidden_items_count, hiddenTitles.size))
                }
                Button(onClick = { settings = false; scanAction() }, enabled = !loading && !library.isMutating, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(if (library.isScanning) R.string.library_scan_cancel else R.string.library_scan_start))
                }
                OutlinedButton(onClick = { settings = false; onChooseFolder() }, enabled = !library.isMutating, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.folder_setup_change_folder))
                }
                OutlinedButton(onClick = { confirmForget = true }, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.catalogue_forget_folder))
                }
                val glassDescription = stringResource(R.string.settings_glass_accessibility)
                val glassStateDescription = stringResource(if (glassEnabled) R.string.settings_glass_on else R.string.settings_glass_off)
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(stringResource(R.string.settings_glass_title), color = PlayerPalette.textPrimary)
                        Text(stringResource(R.string.settings_glass_description), color = PlayerPalette.textSecondary,
                            style = MaterialTheme.typography.bodySmall)
                    }
                    fun updateGlassPreference(enabled: Boolean) {
                        PortableBackupRuntime.saveGlassEdit(context, enabled)
                    }
                    Switch(
                        checked = glassEnabled,
                        onCheckedChange = ::updateGlassPreference,
                        modifier = Modifier.clearAndSetSemantics {
                            role = Role.Switch
                            toggleableState = if (glassEnabled) ToggleableState.On else ToggleableState.Off
                            // Include the localized state in the label as well as the native
                            // Switch state so Android accessibility services announce it clearly.
                            contentDescription = "$glassDescription, $glassStateDescription"
                            stateDescription = glassStateDescription
                            onClick(label = glassDescription) {
                                updateGlassPreference(!glassEnabled)
                                true
                            }
                        },
                    )
                }
            }
            }
        }
    }
    if (titlePendingHide != null) {
        val title = checkNotNull(titlePendingHide)
        AlertDialog(
            onDismissRequest = { titlePendingHide = null },
            title = { Text(stringResource(R.string.catalogue_hide_title_confirm_title)) },
            text = { Text(stringResource(R.string.catalogue_hide_title_explanation, title.title)) },
            confirmButton = {
                TextButton(onClick = {
                    titlePendingHide = null
                    selectedKey = null
                    onHideTitle(title)
                }) { Text(stringResource(R.string.catalogue_hide_title_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { titlePendingHide = null }) {
                    Text(stringResource(R.string.catalogue_forget_cancel))
                }
            },
        )
    }
    if (confirmForget) {
        AlertDialog(
            onDismissRequest = { confirmForget = false },
            title = { Text(stringResource(R.string.catalogue_forget_title)) },
            text = { Text(stringResource(R.string.catalogue_forget_explanation)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmForget = false
                    settings = false
                    onForgetFolder()
                }) { Text(stringResource(R.string.catalogue_forget_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { confirmForget = false }) {
                    Text(stringResource(R.string.catalogue_forget_cancel))
                }
            },
        )
    }
}

@Composable
private fun LocalTitleCard(
    tree: String,
    title: LocalTitle,
    localArtworkResolver: LocalArtworkResolver?,
    onClick: () -> Unit,
) {
    val palettes = listOf(Color(0xFF3B465C), Color(0xFF514350), Color(0xFF294D47), Color(0xFF5A4835))
    val color = palettes[title.key.hashCode().ushr(1) % palettes.size]
    val titleKind = stringResource(if (title.isSeries) R.string.catalogue_card_series else R.string.catalogue_card_movie)
    val titleContext = if (title.isSeries) {
        pluralStringResource(R.plurals.catalogue_episodes, title.files.size, title.files.size)
    } else {
        title.year?.toString() ?: stringResource(R.string.catalogue_on_device)
    }
    val cardAccessibilityDescription = stringResource(
        R.string.catalogue_card_accessibility,
        title.title,
        titleKind,
        titleContext,
    )
    val listing = rememberStoreListing(tree, title)
    var localArtwork by remember(tree, title.key) { mutableStateOf<Uri?>(null) }
    LaunchedEffect(tree, title.key) { localArtwork = localArtworkResolver?.find(title) }
    Card(
        onClick = onClick,
        modifier = Modifier.semantics(mergeDescendants = true) {
            contentDescription = cardAccessibilityDescription
        },
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = PlayerPalette.surface),
    ) {
        Box(Modifier.fillMaxWidth().aspectRatio(2f / 3f)) {
            if (localArtwork != null || !listing?.poster.isNullOrBlank()) {
                AsyncImage(
                    model = catalogueArtwork(localArtwork, listing?.poster),
                    // The clickable card's title/year provide its accessible name. Artwork is
                    // decorative here; a child contentDescription would replace that name.
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = .78f)))))
            } else {
                Box(
                    Modifier.fillMaxSize()
                        .background(Brush.linearGradient(listOf(color, PlayerPalette.surface))),
                )
                Text(
                    title.title.take(1).uppercase(),
                    modifier = Modifier.align(Alignment.Center),
                    style = MaterialTheme.typography.displayLarge,
                    color = Color.White.copy(alpha = .25f),
                )
                PlayerGlyphIcon(
                    if (title.isSeries) PlayerGlyph.SHOWS else PlayerGlyph.MOVIES, null,
                    modifier = Modifier.align(Alignment.Center), size = 38.dp, tint = Color.White.copy(alpha = .7f),
                )
            }
            Text(
                stringResource(if (title.isSeries) R.string.nav_shows else R.string.catalogue_on_device),
                color = Color.White.copy(alpha = .9f), style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.align(Alignment.BottomStart).padding(14.dp),
            )
        }
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title.title, style = MaterialTheme.typography.titleMedium, color = PlayerPalette.textPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(
                if (title.isSeries) pluralStringResource(R.plurals.catalogue_episodes, title.files.size, title.files.size)
                else title.year?.toString() ?: stringResource(R.string.catalogue_local_video),
                color = PlayerPalette.textSecondary, style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun ContinueWatchingShelf(
    tree: String,
    entries: List<ContinueWatchingEntry>,
    localArtworkResolver: LocalArtworkResolver?,
    onPlay: (ContinueWatchingEntry) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(stringResource(R.string.catalogue_shelf_continue_watching), style = MaterialTheme.typography.titleLarge, color = PlayerPalette.textPrimary)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            items(entries, key = { "resume:${it.media.documentId}" }) { entry ->
                ContinueWatchingCard(tree, entry, localArtworkResolver) { onPlay(entry) }
            }
        }
    }
}

@Composable
private fun ContinueWatchingCard(
    tree: String,
    entry: ContinueWatchingEntry,
    localArtworkResolver: LocalArtworkResolver?,
    onClick: () -> Unit,
) {
    val title = entry.title
    val seconds = formatPlaybackTime(entry.resume.positionMs)
    val episode = MediaNameParser.parse(entry.media.displayName) as? ParsedMediaName.Episode
    val resumeLabel = if (title.isSeries && episode != null) {
        stringResource(R.string.catalogue_resume_episode, episode.season, episode.episode, seconds)
    } else {
        stringResource(R.string.catalogue_resume_at, seconds)
    }
    val description = stringResource(R.string.catalogue_continue_accessibility, title.title, resumeLabel)
    val palette = listOf(Color(0xFF3B465C), Color(0xFF514350), Color(0xFF294D47), Color(0xFF5A4835))
    val accent = palette[title.key.hashCode().ushr(1) % palette.size]
    val listing = rememberStoreListing(tree, title)
    var localBackdrop by remember(tree, title.key) { mutableStateOf<Uri?>(null) }
    LaunchedEffect(tree, title.key) { localBackdrop = localArtworkResolver?.findBackdrop(title) }
    Card(
        onClick = onClick,
        modifier = Modifier.width(204.dp).semantics(mergeDescendants = true) {
            contentDescription = description
        },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = PlayerPalette.surface),
    ) {
        Column {
            Box(
                Modifier.fillMaxWidth().aspectRatio(16f / 9f)
                    .background(Brush.linearGradient(listOf(accent, PlayerPalette.surfaceElevated))),
            ) {
                if (localBackdrop != null || !listing?.backdrop.isNullOrBlank()) {
                    AsyncImage(
                        model = catalogueArtwork(localBackdrop, listing?.backdrop),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                Box(
                    Modifier.fillMaxSize().background(
                        Brush.verticalGradient(listOf(Color.Black.copy(alpha = .08f), Color.Black.copy(alpha = .46f))),
                    ),
                )
                Box(
                    Modifier.align(Alignment.Center).size(42.dp).clip(CircleShape)
                        .background(Color.Black.copy(alpha = .48f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("▶", color = Color.White, style = MaterialTheme.typography.titleMedium)
                }
                if (entry.resume.durationMs > 0L) {
                    val progress = (entry.resume.positionMs.toDouble() / entry.resume.durationMs.toDouble())
                        .coerceIn(0.0, 1.0).toFloat()
                    Box(
                        Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(4.dp)
                            .background(Color.White.copy(alpha = .44f)),
                    ) {
                        Box(
                            Modifier.fillMaxHeight().fillMaxWidth(progress)
                                .background(PlayerPalette.accentMuted),
                        )
                    }
                }
            }
            Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp)) {
                Text(title.title, color = PlayerPalette.textPrimary, style = MaterialTheme.typography.titleSmall,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(resumeLabel, color = PlayerPalette.textSecondary, style = MaterialTheme.typography.bodySmall,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun CatalogueFeatureHero(
    tree: String,
    title: LocalTitle,
    localArtworkResolver: LocalArtworkResolver?,
    onPlay: () -> Unit,
    onDetails: () -> Unit,
) {
    val listing = rememberStoreListing(tree, title)
    var localBackdrop by remember(tree, title.key) { mutableStateOf<Uri?>(null) }
    LaunchedEffect(tree, title.key) { localBackdrop = localArtworkResolver?.findBackdrop(title) }
    val yearOrCount = if (title.isSeries) {
        pluralStringResource(R.plurals.catalogue_episodes, title.files.size, title.files.size)
    } else title.year?.toString() ?: stringResource(R.string.catalogue_local_video)
    val palette = listOf(Color(0xFF344661), Color(0xFF594358), Color(0xFF31544A), Color(0xFF66513C))
    val accent = palette[title.key.hashCode().ushr(1) % palette.size]
    val heroBackdrop = rememberLayerBackdrop()
    val capture = LocalLiquidGlassEnabled.current && isGlassSupported()
    Box(
        Modifier.fillMaxWidth().heightIn(min = 260.dp).clip(RoundedCornerShape(28.dp)),
    ) {
        Box(Modifier.matchParentSize()
            .then(if (capture) Modifier.layerBackdrop(heroBackdrop) else Modifier)
            .background(Brush.linearGradient(listOf(accent, PlayerPalette.surfaceElevated)))) {
        if (localBackdrop != null || !listing?.backdrop.isNullOrBlank()) {
            AsyncImage(
                model = catalogueArtwork(localBackdrop, listing?.backdrop),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Text(
                title.title.take(1).uppercase(),
                modifier = Modifier.align(Alignment.Center),
                style = MaterialTheme.typography.displayLarge,
                color = Color.White.copy(alpha = .11f),
            )
        }
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(listOf(Color.Black.copy(alpha = .04f), Color.Black.copy(alpha = .88f))),
            ),
        )
        }
        GlasmioBackdropProvider(backdrop = heroBackdrop) {
        Column(
            Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Text(
                stringResource(R.string.catalogue_featured_label),
                color = Color.White.copy(alpha = .76f),
                style = MaterialTheme.typography.labelSmall,
                letterSpacing = 1.2.sp,
            )
            Text(
                title.title,
                color = Color.White,
                style = MaterialTheme.typography.headlineMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(yearOrCount, color = Color.White.copy(alpha = .78f), style = MaterialTheme.typography.bodySmall)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Button(onClick = onPlay, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text(stringResource(R.string.catalogue_feature_play))
                }
                TextButton(onClick = onDetails, modifier = Modifier.heightIn(min = 48.dp).cinemaGlass(heroBackdrop, capture, CircleShape, PlayerPalette.surface.copy(alpha = 0.6f))) {
                    Text(stringResource(R.string.catalogue_details_action), color = Color.White)
                }
            }
        }
    }
}

}

@Composable
private fun CatalogueShelf(
    tree: String,
    title: Int,
    titles: List<LocalTitle>,
    localArtworkResolver: LocalArtworkResolver?,
    onSelect: (LocalTitle) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(stringResource(title), style = MaterialTheme.typography.titleLarge, color = PlayerPalette.textPrimary)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            items(titles, key = { it.key }) { item ->
                Box(Modifier.width(156.dp)) {
                    LocalTitleCard(
                        tree, item, localArtworkResolver,
                    ) { onSelect(item) }
                }
            }
        }
    }
}

private const val MAX_CONTINUE_WATCHING_ITEMS = 12
