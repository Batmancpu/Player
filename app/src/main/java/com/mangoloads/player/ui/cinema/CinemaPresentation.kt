package com.mangoloads.player.ui.cinema

import androidx.compose.ui.zIndex

import com.mangoloads.player.ui.player.PlaybackResumePoint
import android.content.Context
import android.graphics.ImageDecoder
import android.net.Uri
import android.util.AtomicFile
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.text.style.TextAlign
import com.mangoloads.player.ui.icons.PlayerGlyph
import com.mangoloads.player.ui.icons.PlayerGlyphIcon
import com.mangoloads.player.ui.player.PlaybackLaunchOrigin
import com.mangoloads.player.ui.player.OwnedTrailerHero
import com.mangoloads.player.ui.player.rememberTrailerHeroForeground
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.sp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.mangoloads.player.ui.glass.LocalLiquidGlassEnabled
import com.mangoloads.player.ui.library.displayAudienceScore
import com.mangoloads.player.ui.library.HeroBranding
import com.mangoloads.player.ui.glass.LocalPlayerAppearance
import com.mangoloads.player.ui.glass.LocalReduceMotion
import com.mangoloads.player.ui.library.*
import io.github.neoruaa.glasmio.glass.GlasmioBackdropProvider
import io.github.neoruaa.glasmio.glass.trackBackdropPosition
import io.github.neoruaa.glasmio.glass.render.backdrops.layerBackdrop
import io.github.neoruaa.glasmio.glass.render.backdrops.rememberLayerBackdrop
import io.github.neoruaa.glasmio.icons.SfIcon
import io.github.neoruaa.glasmio.icons.SfSymbol
import io.github.neoruaa.glasmio.ui.GlasmioMenu
import io.github.neoruaa.glasmio.ui.GlasmioMenuItem
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.cos
import kotlin.math.sin

@Composable
internal fun ScanIndicator(label: String?) {
    val motion = !LocalReduceMotion.current
    val phase = if (motion) {
        val transition = rememberInfiniteTransition(label = "Scan progress")
        transition.animateFloat(
            0f, 12f, infiniteRepeatable(tween(1_250, easing = LinearEasing)), label = "Spokes",
        )
    } else null
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.semantics { contentDescription = label ?: "Scanning folder" },
    ) {
        Canvas(Modifier.size(28.dp)) {
            // Read animation in draw so a scan does not recompose the label or layout on each frame.
            val rotation = phase?.value ?: 0f
            for (index in 0 until 12) {
                val angle = index * Math.PI / 6
                val direction = Offset(cos(angle).toFloat(), sin(angle).toFloat())
                val offset = (rotation - index + 12f) % 12f
                val intensity = if (offset < 10f) 1f - offset / 10f else (offset - 10f) / 2f
                drawLine(
                    Color.White.copy(alpha = .18f + .6f * intensity),
                    center + direction * (size.minDimension * .24f),
                    center + direction * (size.minDimension * .43f),
                    strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round,
                )
            }
        }
        label?.let { Text(it, color = Color.LightGray) }
    }
}

internal class CinemaProfile(context: Context) {
    private val prefs = context.getSharedPreferences("player_profile", Context.MODE_PRIVATE)
    val file = AtomicFile(context.filesDir.resolve("profile-avatar.jpg"))
    var initials by mutableStateOf(prefs.getString("initials", "BR").orEmpty())
        private set
    var color by mutableIntStateOf(prefs.getInt("color", 0).coerceIn(0, 2))
        private set
    var revision by mutableLongStateOf(file.baseFile.lastModified())
    fun updateInitials(value: String) {
        initials = value.take(3)
        prefs.edit().putString("initials", initials).apply()
    }
    fun updateColor(value: Int) {
        color = value.coerceIn(0, 2)
        prefs.edit().putInt("color", color).apply()
    }
}

@Composable
internal fun rememberCinemaProfile(): CinemaProfile {
    val context = LocalContext.current.applicationContext
    return remember(context) { CinemaProfile(context) }
}

private val ProfileColors = listOf(Color(0xFF304C70), Color(0xFF644158), Color(0xFF315A50))
private val ProfileEdgeLight = Brush.verticalGradient(
    0f to Color.White.copy(alpha = .36f),
    .50f to Color.White.copy(alpha = .10f),
    1f to Color.White.copy(alpha = .25f),
)

internal val LocalProfileDiagnostics = androidx.compose.runtime.staticCompositionLocalOf<(() -> Unit)?> { null }

internal data class ProfileMenuRequest(
    val token: Any,
    val anchor: androidx.compose.ui.geometry.Rect,
    val profile: CinemaProfile,
    val openSettings: () -> Unit,
    val copyDiagnostics: (() -> Unit)?,
)

internal class ProfileMenuController(val activeToken: Any?, val open: (ProfileMenuRequest) -> Unit)
internal val LocalProfileMenu = staticCompositionLocalOf<ProfileMenuController?> { null }

@Composable
internal fun ProfileAvatar(profile: CinemaProfile, modifier: Modifier = Modifier) {
    val rim = if (LocalLiquidGlassEnabled.current) Modifier.border(.85.dp, ProfileEdgeLight, CircleShape) else Modifier
    Box(
        modifier.clip(CircleShape)
            .background(Brush.verticalGradient(listOf(
                androidx.compose.ui.graphics.lerp(ProfileColors[profile.color], Color.White, .14f),
                ProfileColors[profile.color],
            )))
            .then(rim),
        contentAlignment = Alignment.Center,
    ) {
        Text(profile.initials.ifBlank { "BR" }, color = Color.White, style = MaterialTheme.typography.labelLarge)
        if (profile.revision > 0) key(profile.revision) {
            AsyncImage(profile.file.baseFile.toUriForAvatar(profile.revision), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        }
    }
}

@Composable
internal fun ProfileButton(profile: CinemaProfile, enabled: Boolean = true, onOpen: () -> Unit) {
    val protection by com.mangoloads.player.ui.privacy.PreviewEvidence.state.collectAsState()
    val copyDiagnostics = LocalProfileDiagnostics.current
    val controller = LocalProfileMenu.current
    if (controller == null) {
        var expanded by remember { mutableStateOf(false) }
        GlasmioMenu(
            expanded = expanded,
            onExpandedChange = { expanded = it },
            itemCount = 1,
            anchor = { onClick ->
                Box(
                    Modifier.size(52.dp).clickable(enabled = enabled, onClick = onClick)
                        .semantics { contentDescription = "Open profile" },
                    contentAlignment = Alignment.Center,
                ) {
                    ProfileAvatar(profile, Modifier.size(41.dp))
                }
            },
        ) { _, close ->
            GlasmioMenuItem(title = "Account Settings", onClick = { close(); onOpen() })
        }
        return
    }
    val token = remember { Any() }
    var anchor by remember { mutableStateOf(androidx.compose.ui.geometry.Rect.Zero) }
    val ownsPresentation = controller.activeToken == token
    Box(
        Modifier.size(52.dp).graphicsLayer { alpha = if (ownsPresentation) 0f else 1f }
            .clickable(
                enabled = enabled && !ownsPresentation,
                onClickLabel = "Open profile",
                onClick = {
                    if (anchor.width > 0 && anchor.height > 0) {
                        val request = ProfileMenuRequest(
                            token,
                            anchor,
                            profile,
                            onOpen,
                            copyDiagnostics.takeIf { protection.suspended },
                        )
                        controller.open(request)
                    }
                },
            ).semantics { contentDescription = "Open profile" },
        contentAlignment = Alignment.Center,
    ) {
        ProfileAvatar(
            profile,
            Modifier.size(41.dp)
                .onGloballyPositioned { if (it.isAttached) anchor = it.boundsInWindow() }
                .graphicsLayer { alpha = if (ownsPresentation) 0f else 1f },
        )
    }
}

private fun java.io.File.toUriForAvatar(revision: Long) =
    android.net.Uri.fromFile(this).buildUpon().fragment(revision.toString()).build()

@Composable
internal fun ProfileSettings(profile: CinemaProfile) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var error by remember { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch {
            error = !withContext(Dispatchers.IO) {
                runCatching {
                    val bitmap = ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri)) { decoder, info, _ ->
                        val scale = (256f / maxOf(info.size.width, info.size.height)).coerceAtMost(1f)
                        decoder.setTargetSize((info.size.width * scale).toInt().coerceAtLeast(1), (info.size.height * scale).toInt().coerceAtLeast(1))
                        decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                    }
                    val output = profile.file.startWrite()
                    try {
                        check(bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 88, output))
                        profile.file.finishWrite(output)
                    } catch (failure: Exception) {
                        profile.file.failWrite(output)
                        throw failure
                    } finally {
                        bitmap.recycle()
                    }
                }.isSuccess
            }
            if (!error) profile.revision = profile.file.baseFile.lastModified()
        }
    }
    Text("Profile", style = MaterialTheme.typography.titleLarge)
    OutlinedTextField(profile.initials, profile::updateInitials, label = { Text("Initials") }, singleLine = true)
    Row {
        ProfileColors.indices.forEach { index ->
            TextButton(onClick = { profile.updateColor(index) }) {
                Text(listOf("Blue", "Plum", "Pine")[index])
            }
        }
    }
    TextButton(onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) { Text("Choose profile photo") }
    if (profile.revision > 0) TextButton(onClick = {
        profile.file.delete()
        profile.revision = 0
    }) { Text("Remove photo") }
    if (error) Text("Could not open this photo.")
}

@Composable
internal fun rememberCatalogueLayout(): CatalogueLayout {
    val configuration = LocalConfiguration.current
    val fontScale = LocalDensity.current.fontScale
    return remember(configuration.screenWidthDp, configuration.screenHeightDp, fontScale) {
        CatalogueLayout.resolve(configuration.screenWidthDp, configuration.screenHeightDp, fontScale)
    }
}

internal fun LayoutCoordinates?.playbackOrigin(): PlaybackLaunchOrigin? = this?.takeIf { it.isAttached }?.let { coordinates ->
    val bounds = coordinates.boundsInRoot()
    val root = generateSequence(coordinates) { it.parentLayoutCoordinates }.last().size
    PlaybackLaunchOrigin.fromPixels(bounds.left, bounds.top, bounds.right, bounds.bottom, root.width, root.height)
}

@Composable
internal fun CatalogueHeader(label: String, profile: CinemaProfile, onSettings: () -> Unit, modifier: Modifier = Modifier,
                             interactive: Boolean = true) {
    Row(modifier.fillMaxWidth().statusBarsPadding().padding(start = 18.dp, end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f).semantics { heading() }, style = MaterialTheme.typography.displaySmall,
            maxLines = 1, overflow = TextOverflow.Ellipsis)
        ProfileButton(profile, enabled = interactive, onOpen = onSettings)
    }
}

@Composable
internal fun FeaturedPager(
    tree: String,
    titles: List<LocalTitle>,
    resolver: LocalArtworkResolver?,
    profile: CinemaProfile,
    pull: () -> Float,
    onSettings: () -> Unit,
    onOpen: (LocalTitle) -> Unit,
    resume: Map<String, DiscoveredLocalMedia>,
    onPlay: (DiscoveredLocalMedia) -> Unit,
    onPlayFromControl: (DiscoveredLocalMedia, android.net.Uri?, PlaybackLaunchOrigin?) -> Unit = { media, _, _ -> onPlay(media) },
    showHeader: Boolean = true,
    selectedLocalCopies: Map<String, DiscoveredLocalMedia> = emptyMap(),
    rawPositions: Map<String, PlaybackResumePoint> = emptyMap(),
    allowAmbientTrailer: Boolean = false,
    indexedMedia: List<DiscoveredLocalMedia> = emptyList(),
    onHeroArtworkReady: () -> Unit = {},
) {
    if (titles.isEmpty()) return
    val state = rememberPagerState { titles.size }
    val context = LocalContext.current.applicationContext
    val foreground = rememberTrailerHeroForeground()
    val ambientAllowed = allowAmbientTrailer && foreground &&
        LocalPlayerAppearance.current.artworkMotion && !LocalReduceMotion.current
    val height = rememberCatalogueLayout().heroHeightDp.dp
    val bounds = if (LocalPlayerAppearance.current.fullBleed) Modifier else Modifier.padding(horizontal = 18.dp)
    // Clip the effect outside the reserved pull height, not the pulled artwork inside it.
    // The render effect otherwise paints repeated edge pixels below the Home pager.
    Box(bounds.clipToBounds().fillMaxWidth()) {
        // Keep artwork geometry independent of the platform horizontal edge-stretch effect.
        // Prepare the neighboring still image before it enters a held swipe. Ambient media stays settled-page only.
        HorizontalPager(state = state, key = { titles[it].key }, beyondViewportPageCount = 1, overscrollEffect = null) { page ->
            val title = titles[page]
            val listing = rememberStoreListing(tree, title)
            val addonMeta = rememberAddonTitleMetadata(listing?.id, title.isSeries)
            val baseLogoCandidates = rememberTitleLogoCandidates(title, resolver, listing?.logo)
            val logoCandidates = remember(baseLogoCandidates, addonMeta?.logoUrl) {
                buildList {
                    addonMeta?.logoUrl?.let(::add)
                    addAll(baseLogoCandidates)
                }.distinct()
            }
            val heroPresentation = rememberHeroPresentationOverride(tree, title.key)
            var logoReady by remember(title.key, logoCandidates) { mutableStateOf(false) }
            val heroPosterUrl = upgradeMetaHubPosterUrl(addonMeta?.posterUrl ?: listing?.poster)
            val artwork = rememberHeroArtwork(tree, title, resolver, heroPosterUrl, logoReady,
                heroRole = com.mangoloads.player.ui.library.PortraitHeroRole.HOME, remoteBackdrop = addonMeta?.backdropUrl ?: listing?.backdrop)
            // The control samples artwork only. Sampling the enclosing catalogue
            // would record the control into its own source and create a RenderNode cycle.
            val heroBackdrop = rememberLayerBackdrop()
            val heroGlass = LocalLiquidGlassEnabled.current
            var resolvedArtwork by remember(tree, title.key) { mutableStateOf<android.net.Uri?>(null) }
            var separateLogoAllowed by remember(tree, title.key) { mutableStateOf(false) }
            var playCoordinates by remember(title.key) { mutableStateOf<LayoutCoordinates?>(null) }
            val preferred = selectedLocalCopies[title.key]
            val media = preferred ?: resume[title.key] ?: title.files.firstOrNull()
            var opening by remember(tree, title.key, media, foreground, ambientAllowed) { mutableStateOf(false) }
            val settled = !state.isScrollInProgress && state.settledPage == page && state.currentPage == page
            val ambient = ambientAllowed && settled && !opening && media != null
            val heroTrailer by key(tree, media, indexedMedia, ambient) {
                produceState<Uri?>(null) {
                    val movie = media?.takeIf { ambient } ?: return@produceState
                    delay(700L)
                    val selected = withContext(Dispatchers.Default) { LocalTrailerSidecar.select(movie, indexedMedia) }
                    if (selected == null) return@produceState
                    value = try {
                        SafLocalMediaSource(context, Uri.parse(tree)).resolveTrailer(movie, selected)
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (_: Exception) { null }
                }
            }
            fun openDetails() {
                opening = true
                onOpen(title)
            }
            val pageOffset = ((state.currentPage - page) + state.currentPageOffsetFraction)
            val absOffset = kotlin.math.abs(pageOffset).coerceIn(0f, 1f)
            Box(
                Modifier.fillMaxWidth().heightIn(min = height).reserveArtworkPull(pull)
                    .zIndex(1f - absOffset)
                    .graphicsLayer {
                        val t = absOffset.coerceIn(0f, 1f)
                        alpha = 1f - (t * t * (3f - 2f * t))
                        scaleX = 1f
                        scaleY = 1f
                        translationX = pageOffset * size.width * 0.22f
                    }
                    .clickable(onClickLabel = "Title details") { openDetails() }
                    .semantics { contentDescription = "Title details" },
            ) {
                CinemaHeroBackground(Modifier.matchParentSize().cinemaPosterBounds("featured:${title.key}"),
                    cleanFooter = !separateLogoAllowed && heroPresentation.branding != HeroBranding.PRINTED_TITLE) {
                    val allowRunout = !LocalPlayerAppearance.current.reduceBlur
                    Box(
                        Modifier.matchParentSize()
                            .then(
                                if (heroGlass) Modifier
                                    .layerBackdrop(heroBackdrop, reuseContent = true)
                                    .trackBackdropPosition(heroBackdrop)
                                else Modifier,
                            )
                            .cinemaArtworkRunout(allowRunout),
                    ) {
                        GlasmioBackdropProvider(backdrop = io.github.neoruaa.glasmio.glass.render.backdrops.emptyBackdrop()) {
                            CinemaHeroArtwork(title, artwork, resolver, heroPresentation.crop,
                                onBrandingResolved = { separateLogoAllowed = it; if (page == 0) onHeroArtworkReady() }) { resolvedArtwork = it }
                        }
                    }
                    if (ambient) heroTrailer?.let {
                        OwnedTrailerHero(it, com.mangoloads.player.ui.player.PreviewOwnerKey(tree, "home", title.key), Modifier.matchParentSize(), allowLiveRunout = allowRunout)
                    }
                }
                Column(
                    Modifier.align(Alignment.BottomCenter).widthIn(max = 480.dp).fillMaxWidth()
                        .padding(horizontal = 22.dp, vertical = 35.dp)
                        .graphicsLayer {
                            alpha = (1f - absOffset * 1.4f).coerceIn(0f, 1f)
                            translationX = -pageOffset * 28.dp.toPx()
                        },
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(9.dp),
                ) {
                    CinemaTitleMark(title.title, logoCandidates, showLogo = separateLogoAllowed,
                        branding = heroPresentation.branding) { logoReady = it }
                    val score = listing?.displayAudienceScore(LocalImdbSnapshot.current)
                    val primaryGenres = listing?.genre?.split(" · ")?.filter { it.isNotBlank() }?.take(2)?.joinToString(" · ")?.takeIf { it.isNotBlank() }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        primaryGenres?.let {
                            Text(
                                it,
                                style = cinemaHeroForegroundStyle(MaterialTheme.typography.bodyMedium),
                                color = Color.White,
                            )
                        }
                        score?.let {
                            ImdbRatingBadge(
                                value = it.value,
                                textColor = seriesRatingScoreColor(it.value, title.isSeries),
                            )
                        }
                    }
                    val offerResume = if (preferred == null) resume.containsKey(title.key)
                        else (rawPositions[preferred.documentId]?.positionMs ?: 0L) > 0L
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        io.github.neoruaa.glasmio.ui.GlasmioButton(
                            onClick = { media?.let {
                                opening = true
                                onPlayFromControl(it, resolvedArtwork, playCoordinates.playbackOrigin())
                            } },
                            backdrop = heroBackdrop,
                            enabled = media != null,
                            emphasis = io.github.neoruaa.glasmio.glass.GlassEmphasis.Prominent,
                            size = io.github.neoruaa.glasmio.ui.GlasmioButtonSize.Large,
                            modifier = Modifier.widthIn(min = 150.dp).heightIn(min = 48.dp)
                                .onGloballyPositioned { playCoordinates = it },
                        ) {
                            PlayerGlyphIcon(PlayerGlyph.PLAY, null, size = 17.dp)
                            Spacer(Modifier.width(8.dp))
                            Text(if (offerResume) "Resume" else "Play", style = MaterialTheme.typography.labelLarge)
                        }

                        io.github.neoruaa.glasmio.ui.GlasmioIconButton(
                            onClick = { openDetails() },
                            backdrop = heroBackdrop,
                            nativeNavigationFlex = true,
                            size = 48.dp,
                        ) {
                            SfIcon(
                                SfSymbol.InfoCircle,
                                contentDescription = "Title information",
                                size = 22.dp,
                                tint = Color.White,
                            )
                        }
                    }
                }
            }
        }
        if (showHeader) CatalogueHeader("Home", profile, onSettings)
        if (titles.size > 1) Row(
            Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp).semantics {
                contentDescription = "Spotlight page ${state.currentPage + 1} of ${state.pageCount}"
            },
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            repeat(titles.size) { page ->
                val selected = state.currentPage == page
                val targetWidth = if (selected) 15.dp else 5.dp
                val targetAlpha = if (selected) .9f else .36f
                val width = if (LocalReduceMotion.current) targetWidth else
                    animateDpAsState(targetWidth, spring(stiffness = Spring.StiffnessMedium), label = "Spotlight dot width").value
                val alpha = if (LocalReduceMotion.current) targetAlpha else
                    animateFloatAsState(targetAlpha, spring(stiffness = Spring.StiffnessMedium), label = "Spotlight dot opacity").value
                Box(Modifier.width(width).height(5.dp)
                    .clip(CircleShape).background(Color.White.copy(alpha = alpha)))
            }
        }
    }
}

@Composable
internal fun CinemaTitleMark(title: String, candidates: List<Any>, showLogo: Boolean = true,
    branding: HeroBranding = HeroBranding.AUTOMATIC, onLoaded: (Boolean) -> Unit) {
    var index by remember(title, candidates) { mutableIntStateOf(0) }
    val logo = candidates.getOrNull(index)
    val logoRequest = catalogueArtworkRequest(logo)
    var loaded by remember(title, logoRequest) { mutableStateOf(false) }
    LaunchedEffect(title, candidates, loaded, branding) { onLoaded(loaded && branding == HeroBranding.AUTOMATIC) }
    val markHeight = catalogueTitleMarkHeight(LocalDensity.current.fontScale).dp
    Box(Modifier.fillMaxWidth().heightIn(min = markHeight), contentAlignment = Alignment.Center) {
        if (branding == HeroBranding.PRINTED_TITLE) {
            Box(Modifier.matchParentSize().semantics { contentDescription = title })
        } else if (branding == HeroBranding.SYSTEM_TITLE || !showLogo || !loaded) Text(title, Modifier
            .then(if (!showLogo) Modifier.background(Brush.radialGradient(
                listOf(Color.Black.copy(alpha = .55f), Color.Transparent),
            )) else Modifier)
            .padding(horizontal = 8.dp), style = cinemaHeroForegroundStyle(MaterialTheme.typography.displaySmall),
            textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis)
        if (logo != null) {
            val attempt = index
            AsyncImage(
                logoRequest, if (loaded && showLogo && branding == HeroBranding.AUTOMATIC) title else null, Modifier.matchParentSize().padding(horizontal = 24.dp, vertical = 4.dp),
                alpha = if (loaded && showLogo && branding == HeroBranding.AUTOMATIC) 1f else 0f,
                contentScale = ContentScale.Fit,
                onSuccess = { state ->
                    if (attempt == index) {
                        val decoded = state.result.image
                        if (isTitleLogoArtwork(decoded.width, decoded.height)) loaded = true else index++
                    }
                },
                onError = { if (attempt == index) index++ },
            )
        }
    }
}

@Composable
internal fun BrowseGenres(
    tree: String,
    titles: List<LocalTitle>,
    genres: Map<String, List<String>>,
    resolver: LocalArtworkResolver?,
    onSelect: (String) -> Unit,
) {
    val representatives = remember(titles, genres) { browseGenreCovers(titles, genres) }
    if (representatives.isEmpty()) return
    val columns = rememberCatalogueLayout().genreColumns
    Column(Modifier.padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Browse", Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge)
        representatives.entries.sortedBy { it.key }.chunked(columns).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { (genre, title) ->
                    Box(Modifier.weight(1f).aspectRatio(.76f).clip(RoundedCornerShape(14.dp))
                        .clickable(role = Role.Button, onClickLabel = "Browse $genre") { onSelect(genre) }) {
                        if (title != null) CinemaArt(tree, title, resolver, wide = false)
                        else Box(Modifier.matchParentSize().background(
                            Brush.linearGradient(genreFallbackColors(genre)),
                        ))
                        Box(Modifier.matchParentSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = .78f)))))
                        Text(genre, Modifier.align(Alignment.BottomStart).padding(10.dp), style = MaterialTheme.typography.titleSmall,
                            color = Color.White, maxLines = 3, overflow = TextOverflow.Ellipsis)
                    }
                }
                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

private val GenrePalettes = listOf(
    listOf(Color(0xFF3E4E6E), Color(0xFF1E2433)),
    listOf(Color(0xFF5A3D52), Color(0xFF241B25)),
    listOf(Color(0xFF3B5A53), Color(0xFF1B2726)),
    listOf(Color(0xFF664A36), Color(0xFF261E19)),
    listOf(Color(0xFF47426B), Color(0xFF1F1D2E)),
    listOf(Color(0xFF335266), Color(0xFF18242C)),
)

private fun genreFallbackColors(genre: String): List<Color> {
    val idx = (genre.lowercase(java.util.Locale.ROOT).hashCode() and Int.MAX_VALUE) % GenrePalettes.size
    return GenrePalettes[idx]
}

/** Each genre keeps its filter. When it has no unused cover, its tile is typographic. */
internal fun browseGenreCovers(titles: List<LocalTitle>, genres: Map<String, List<String>>): Map<String, LocalTitle?> {
    val usedTitles = mutableSetOf<Pair<List<String>, Int?>>()
    return genres.values.flatten().distinct().sorted().associateWith { genre ->
        titles.firstOrNull { title ->
            genre in genres[title.key].orEmpty() &&
                usedTitles.add(searchWords(title.title) to title.year)
        }
    }
}

@Composable
internal fun ImdbRatingBadge(value: Double, textColor: Color = Color.White, modifier: Modifier = Modifier) {
    ImdbSquircleBadge(rating = value.toFloat(), scoreColor = textColor, modifier = modifier)
}
