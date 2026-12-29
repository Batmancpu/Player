package com.mangoloads.player.ui.replay

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mangoloads.player.data.backup.PortableBackupRuntime
import com.mangoloads.player.data.backup.ReplayHistoryReset
import com.mangoloads.player.ui.glass.LocalLiquidGlassEnabled
import com.mangoloads.player.ui.glass.LocalPlayerAppearance
import com.mangoloads.player.ui.glass.LocalReduceDynamicBlur
import com.mangoloads.player.ui.glass.PlayerUiSettingsStore
import com.mangoloads.player.ui.cinema.cinemaGlass
import com.mangoloads.player.ui.glass.forSystemPowerSaver
import com.mangoloads.player.ui.glass.forSystemThermalBudget
import com.mangoloads.player.ui.glass.isGlassSupported
import com.mangoloads.player.ui.glass.rememberSystemPowerSaver
import com.mangoloads.player.ui.glass.rememberSystemReduceMotion
import com.mangoloads.player.ui.glass.rememberSystemThermalBudget
import io.github.neoruaa.glasmio.glass.glasmioMenuAnchor
import io.github.neoruaa.glasmio.glass.rememberGlasmioMenuAnchorState
import io.github.neoruaa.glasmio.glass.render.Backdrop
import io.github.neoruaa.glasmio.glass.trackBackdropPosition
import io.github.neoruaa.glasmio.glass.render.backdrops.layerBackdrop
import io.github.neoruaa.glasmio.glass.render.backdrops.rememberLayerBackdrop
import io.github.neoruaa.glasmio.ui.GlasmioMenu
import io.github.neoruaa.glasmio.ui.GlasmioMenuItem
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private val ReplayInk = Color(0xff090b12)
private val ReplayCream = Color(0xfff9f4eb)
private val ReplayMuted = Color(0xffbbb7c9)
private val ReplayRose = Color(0xffe6a59b)
private val ReplayBlue = Color(0xff9dbaff)
private val ReplayGold = Color(0xfff4c694)
private val ReplayPurple = Color(0xffc8aafa)
private val ReplayPanel = Color(0xff222432)
private val Pill = RoundedCornerShape(24.dp)
private val EditorialCard = RoundedCornerShape(28.dp)
private val LocalReplayInk = staticCompositionLocalOf { ReplayInk }

private sealed interface ReplayUi {
    data object Loading : ReplayUi
    data object Unavailable : ReplayUi
    data class Ready(val summary: ReplayViewingSummary) : ReplayUi
}

@Composable
internal fun ReplayScreen(onClose: () -> Unit) {
    val context = LocalContext.current
    val saved = remember(context) { PlayerUiSettingsStore(context) }
    val base = remember(saved) { saved.appearance() }
    val saver = rememberSystemPowerSaver()
    val thermal = rememberSystemThermalBudget()
    val appearance = remember(base, saver, thermal) { base.forSystemPowerSaver(saver).forSystemThermalBudget(thermal) }
    val systemMotion = rememberSystemReduceMotion()
    val reduceMotion = systemMotion || appearance.reduceMotion || saver || thermal.deferOptionalWork
    val confirmedGlass by PortableBackupRuntime.confirmedGlass.collectAsState()
    val optical = (confirmedGlass ?: saved.glassEnabled()) && isGlassSupported() && !appearance.reduceBlur &&
        !saver && !thermal.deferOptionalWork
    var period by rememberSaveable { mutableStateOf(ReplayPeriod.YEAR) }
    var story by rememberSaveable { mutableStateOf(false) }
    var expandedHistory by rememberSaveable(period) { mutableStateOf(false) }
    var retry by remember { mutableIntStateOf(0) }
    var showClearConfirmation by rememberSaveable { mutableStateOf(false) }
    var clearingHistory by remember { mutableStateOf(false) }
    var clearIssue by remember { mutableStateOf(false) }
    val userActions = rememberCoroutineScope()
    val archive by produceState<Result<LocalReplaySnapshot>?>(null, context, retry) {
        value = null
        value = try {
            Result.success(loadLocalReplaySnapshot(context))
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            Result.failure(failure)
        }
    }
    val state by produceState<ReplayUi>(ReplayUi.Loading, archive, period) {
        value = ReplayUi.Loading
        val captured = archive ?: return@produceState
        value = try {
            ReplayUi.Ready(captured.getOrThrow().project(period))
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            ReplayUi.Unavailable
        }
    }
    val backdrop = rememberLayerBackdrop()
    var toolbarHeight by remember { mutableIntStateOf(0) }
    val topSpacing = maxOf(68.dp, with(LocalDensity.current) { toolbarHeight.toDp() })
    BackHandler {
        if (!clearingHistory) {
            if (showClearConfirmation) showClearConfirmation = false
            else if (story) story = false else onClose()
        }
    }
    CompositionLocalProvider(
        LocalPlayerAppearance provides appearance,
        LocalReplayInk provides (if (appearance.amoledBackgrounds) Color.Black else ReplayInk),
        LocalLiquidGlassEnabled provides optical,
        LocalReduceDynamicBlur provides !optical,
    ) {
        io.github.neoruaa.glasmio.glass.GlasmioBackdropProvider(backdrop = backdrop) {
        Box(Modifier.fillMaxSize().background(LocalReplayInk.current).safeDrawingPadding().semantics { paneTitle = "Replay" }) {
            val recorded = if (optical) Modifier.layerBackdrop(backdrop, reuseContent = true).trackBackdropPosition(backdrop) else Modifier
            val current = state
            Box(Modifier.fillMaxSize().then(recorded)) {
                if (story && current is ReplayUi.Ready && current.summary.playedSessions > 0) {
                    ReplayStories(current.summary, reduceMotion, topSpacing)
                } else {
                    when (current) {
                        ReplayUi.Loading -> ReplayEmpty("Finding your viewing history", "Reading saved activity on this device.", true, topSpacing)
                        ReplayUi.Unavailable -> ReplayEmpty("Replay is unavailable",
                            if (clearIssue) "The confirmed reset could not finish yet. Try again to recheck it."
                            else "Replay couldn’t read the saved viewing history.", false, topSpacing,
                            action = "Try again", onAction = { retry++ },
                            secondary = "Clear viewing history", onSecondary = { showClearConfirmation = true })
                        is ReplayUi.Ready -> if (current.summary.playedSessions == 0)
                            ReplayEmpty("Nothing played in this period", "Try another period or play something to start your Replay.", false, topSpacing)
                        else ReplaySummary(current.summary, period, expandedHistory, topSpacing,
                            onHistory = { expandedHistory = !expandedHistory }, onStory = { story = true },
                            onClearHistory = { showClearConfirmation = true })
                    }
                }
            }
            Box(Modifier.align(Alignment.TopCenter).fillMaxWidth().height(topSpacing + 12.dp)
                .background(Brush.verticalGradient(listOf(LocalReplayInk.current, LocalReplayInk.current.copy(alpha = .88f), Color.Transparent))))
            Row(
                Modifier.align(Alignment.TopCenter).widthIn(max = 880.dp).fillMaxWidth()
                    .onSizeChanged { toolbarHeight = it.height }.padding(horizontal = 20.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically,
            ) {
                ReplayChromeButton(if (story) "Close story" else "Back", optical, backdrop) {
                    if (!clearingHistory) {
                        if (story) story = false else onClose()
                    }
                }
                if (!story) ReplayPeriodControl(period, optical, backdrop) {
                    period = it
                    story = false
                }
                else Text("YOUR REPLAY", color = ReplayCream, style = MaterialTheme.typography.labelMedium)
            }
            if (clearIssue && !clearingHistory) {
                Snackbar(
                    modifier = Modifier.align(Alignment.BottomCenter).widthIn(max = 520.dp).padding(14.dp),
                    action = {
                        TextButton(onClick = { clearIssue = false; retry++ }) { Text("Recheck") }
                    },
                ) { Text("The reset could not be confirmed.") }
            }
            if (showClearConfirmation) {
                AlertDialog(
                    onDismissRequest = { if (!clearingHistory) showClearConfirmation = false },
                    title = { Text("Clear viewing history?") },
                    text = {
                        Text(if (clearingHistory) "Clearing recorded viewing history…"
                            else "This removes recorded playback from Replay on this device. Movies, resume positions, manual watched marks and backup files are kept.")
                    },
                    confirmButton = {
                        TextButton(enabled = !clearingHistory, onClick = {
                            clearingHistory = true
                            clearIssue = false
                            userActions.launch {
                                try {
                                    ReplayHistoryReset.request(context)
                                } catch (cancelled: CancellationException) {
                                    throw cancelled
                                } catch (_: Exception) {
                                    clearIssue = true
                                } finally {
                                    clearingHistory = false
                                    showClearConfirmation = false
                                    expandedHistory = false
                                    retry++
                                }
                            }
                        }) { Text("Clear history") }
                    },
                    dismissButton = { TextButton(enabled = !clearingHistory, onClick = {
                        showClearConfirmation = false
                    }) { Text("Cancel") } },
                )
            }
        }
        }
    }
}

@Composable
private fun ReplaySummary(
    state: ReplayViewingSummary, period: ReplayPeriod, expandedHistory: Boolean, topSpacing: Dp,
    onHistory: () -> Unit, onStory: () -> Unit, onClearHistory: () -> Unit,
) {
    val formatter = remember { DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM) }
    val rows = if (expandedHistory) state.history else state.history.take(7)
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(Modifier.widthIn(max = 880.dp).fillMaxSize().testTag("replay-summary-list"),
            contentPadding = PaddingValues(start = 21.dp, end = 21.dp, top = topSpacing + 8.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(15.dp)) {
            item {
                Column(Modifier.fillMaxWidth().clip(EditorialCard).replayAtmosphere(ReplayRose)
                    .border(1.dp, Color.White.copy(alpha = .10f), EditorialCard).padding(26.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("THE VIEWING EDIT  /  ${period.label().uppercase(Locale.ROOT)}", color = ReplayGold,
                        style = MaterialTheme.typography.labelMedium)
                    Text("Replay", Modifier.semantics { heading() }, color = ReplayCream,
                        style = MaterialTheme.typography.displayLarge, fontWeight = FontWeight.Light)
                    Text(replayDuration(state.playedMs), color = ReplayCream, style = MaterialTheme.typography.headlineLarge)
                    Text("Actual time watched", color = ReplayMuted, style = MaterialTheme.typography.bodyLarge)
                    Spacer(Modifier.height(4.dp))
                    ReplayChromeButton("Open your story", false, null, onClick = onStory)
                }
            }
            item { ReplayHighlights(state) }
            if (state.days.size >= 2) item { ReplayTrend(state) }
            if (state.catalogue.genres.isNotEmpty()) item { ReplayRanking("Your genres", state.catalogue.genres) }
            if (state.catalogue.actors.isNotEmpty()) item { ReplayRanking("On screen", state.catalogue.actors) }
            if (state.catalogue.directors.isNotEmpty()) item { ReplayRanking("Behind the camera", state.catalogue.directors) }
            if (state.catalogue.decades.isNotEmpty()) item { ReplayRanking("Through the decades", state.catalogue.decades) }
            if (state.catalogue.originalLanguages.isNotEmpty()) item {
                ReplayRanking("Original languages", state.catalogue.originalLanguages.map {
                    it.copy(label = Locale.forLanguageTag(it.label).getDisplayLanguage(Locale.getDefault()).ifBlank { it.label })
                })
            }
            if (state.catalogue.runtime.isNotEmpty()) item { ReplayRuntimes(state.catalogue) }
            item { Text("Viewing history", Modifier.semantics { heading() }, color = ReplayCream,
                style = MaterialTheme.typography.headlineSmall) }
            itemsIndexed(rows) { _, row ->
                Row(Modifier.fillMaxWidth().clip(Pill).background(ReplayPanel).padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        val label = row.catalogueTitle ?: if (row.title?.isSeries == true) "Series title unavailable" else "Title unavailable"
                        Text(label, color = ReplayCream, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        val episode = row.title?.takeIf { it.season != null && it.episode != null }
                            ?.let { " · S${it.season} E${it.episode}" }.orEmpty()
                        Text((row.date?.format(formatter) ?: "Date unavailable") + episode, color = ReplayMuted,
                            style = MaterialTheme.typography.bodySmall)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(replayDuration(row.playedMs), color = ReplayCream, style = MaterialTheme.typography.labelMedium)
                        if (row.completed) Text("Finished", color = ReplayGold, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
            if (state.history.size > 7) item {
                ReplayChromeButton(if (expandedHistory) "Show less history" else "Show all history", false, null, onClick = onHistory)
            }
            if (state.withoutVerifiedDate > 0) item {
                Text("Older sessions without a verified date are included in all time only.", color = ReplayMuted,
                    style = MaterialTheme.typography.bodySmall)
            }
            item(key = "clear-recorded-history") { TextButton(onClick = onClearHistory) { Text("Clear viewing history") } }
        }
    }
}

@Composable
private fun ReplayHighlights(state: ReplayViewingSummary) {
    Column(Modifier.fillMaxWidth().clip(EditorialCard).background(ReplayPanel).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ReplayStat("Films", state.filmsPlayed, Modifier.weight(1f))
            ReplayStat("Series", state.seriesPlayed, Modifier.weight(1f))
            ReplayStat("Episodes", state.episodesPlayed, Modifier.weight(1f))
        }
        Text("${state.completedSessions} ${if (state.completedSessions == 1) "session" else "sessions"} finished · " +
            "${state.repeatCompletions} confirmed ${if (state.repeatCompletions == 1) "rewatch" else "rewatches"}",
            color = ReplayMuted, style = MaterialTheme.typography.bodyMedium)
        if (state.unclassifiedEditions > 0 || state.catalogue.sessionsWithFacts < state.playedSessions) {
            Text("Some history has no verified title or catalogue details.", color = ReplayMuted,
                style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun ReplayStat(label: String, count: Int, modifier: Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text(count.toString(), color = ReplayCream, style = MaterialTheme.typography.headlineMedium)
        Text(label, color = ReplayMuted, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun ReplayTrend(state: ReplayViewingSummary) {
    val days = state.days.takeLast(12)
    val maximum = days.maxOf { it.playedMs }.coerceAtLeast(1L)
    val formatter = remember { DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM) }
    Column(Modifier.fillMaxWidth().clip(EditorialCard).background(ReplayPanel).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Recent viewing days", Modifier.semantics { heading() }, color = ReplayCream, style = MaterialTheme.typography.titleLarge)
        Row(Modifier.fillMaxWidth().height(70.dp), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.Bottom) {
            for (day in days) {
                val fraction = (day.playedMs.toDouble() / maximum).toFloat().coerceIn(.07f, 1f)
                val spoken = "${day.date.format(formatter)}: ${replayDuration(day.playedMs)}"
                Box(Modifier.weight(1f).fillMaxHeight(fraction).clip(Pill).background(ReplayBlue.copy(alpha = .72f))
                    .semantics { contentDescription = spoken })
            }
        }
        Text("Longest streak in this period: ${state.longestDatedStreak} days", color = ReplayMuted,
            style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun ReplayRanking(title: String, values: List<ReplayRank>) {
    Column(Modifier.fillMaxWidth().clip(EditorialCard).background(ReplayPanel).padding(19.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, Modifier.semantics { heading() }, color = ReplayCream, style = MaterialTheme.typography.titleLarge)
        for (rank in values.take(5)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(rank.label, Modifier.weight(1f), color = ReplayCream, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text("${rank.moviesOrSeries} ${if (rank.moviesOrSeries == 1) "title" else "titles"}", color = ReplayMuted, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
private fun ReplayRuntimes(facts: ReplayCatalogueRanks) {
    val ranked = facts.runtime.entries.sortedBy { it.key.ordinal }.map { (band, count) ->
        val label = when (band) {
            ReplayRuntimeBand.UNDER_45_MINUTES -> "Under 45 min"
            ReplayRuntimeBand.FROM_45_TO_119_MINUTES -> "45 to 119 min"
            ReplayRuntimeBand.AT_LEAST_120_MINUTES -> "2 hours or more"
        }
        ReplayRank(label, count, 0L)
    }
    ReplayRanking("Catalogue runtimes", ranked)
}

@Composable
private fun ReplayEmpty(
    head: String, detail: String, loading: Boolean, topSpacing: Dp,
    action: String? = null, onAction: () -> Unit = {},
    secondary: String? = null, onSecondary: () -> Unit = {},
) {
    Box(Modifier.fillMaxSize().replayAtmosphere(ReplayPurple)
        .padding(start = 22.dp, end = 22.dp, bottom = 22.dp, top = topSpacing + 10.dp), Alignment.Center) {
        Column(Modifier.widthIn(max = 520.dp).fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)) {
            if (loading) CircularProgressIndicator(Modifier.size(26.dp), color = ReplayGold, strokeWidth = 2.dp)
            Text(head, Modifier.semantics { heading() }, color = ReplayCream, style = MaterialTheme.typography.headlineMedium)
            Text(detail, color = ReplayMuted)
            if (action != null) ReplayChromeButton(action, false, null, onClick = onAction)
            if (secondary != null) TextButton(onClick = onSecondary) { Text(secondary) }
        }
    }
}

@Composable
private fun ReplayPeriodControl(period: ReplayPeriod, optical: Boolean, backdrop: Backdrop, onPick: (ReplayPeriod) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val menuAnchor = rememberGlasmioMenuAnchorState()
    Box {
        GlasmioMenu(
            expanded = expanded,
            onExpandedChange = { expanded = it },
            itemCount = ReplayPeriod.entries.size,
            backdrop = backdrop,
            menuAnchorState = menuAnchor,
            anchor = { onClick ->
                ReplayChromeButton(
                    label = period.label(),
                    optical = optical,
                    backdrop = backdrop,
                    modifier = Modifier.glasmioMenuAnchor(menuAnchor, onClick),
                    onClick = onClick,
                )
            },
        ) { _, close ->
            for (candidate in ReplayPeriod.entries) {
                GlasmioMenuItem(
                    title = candidate.label(),
                    checked = candidate == period,
                    onClick = { close(); onPick(candidate) },
                )
            }
        }
    }
}

@Composable
private fun ReplayChromeButton(
    label: String,
    optical: Boolean,
    backdrop: Backdrop?,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    io.github.neoruaa.glasmio.ui.GlasmioButton(
        onClick = onClick,
        backdrop = backdrop ?: io.github.neoruaa.glasmio.glass.render.backdrops.emptyBackdrop(),
        sampleBackdrop = optical && backdrop != null,
        size = io.github.neoruaa.glasmio.ui.GlasmioButtonSize.Medium,
        modifier = modifier,
    ) {
        Text(label, color = ReplayCream, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
    }
}

private data class ReplayStory(val tag: String, val headline: String, val body: String, val color: Color)

@Composable
private fun ReplayStories(summary: ReplayViewingSummary, reduceMotion: Boolean, topSpacing: Dp) {
    val pages = remember(summary) {
        buildList {
            add(ReplayStory("01  /  THE VIEWING EDIT", replayDuration(summary.playedMs),
                "The time you spent with films and series, measured from actual playback.", ReplayRose))
            add(ReplayStory("02  /  THE SCREEN", "${summary.completedSessions} finished",
                "${summary.filmsPlayed} ${if (summary.filmsPlayed == 1) "film" else "films"} · " +
                "${summary.seriesPlayed} series · ${summary.episodesPlayed} ${if (summary.episodesPlayed == 1) "episode" else "episodes"}", ReplayBlue))
            summary.catalogue.genres.firstOrNull()?.let {
                add(ReplayStory("03  /  YOUR GENRES", it.label, "Featured across ${it.moviesOrSeries} titles you played.", ReplayGold))
            }
            if (summary.longestDatedStreak > 0) add(ReplayStory("THE RUN", "${summary.longestDatedStreak} days",
                "Your longest run of consecutive viewing days in this period.", ReplayPurple))
        }
    }
    val pager = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()
    val scene by animateColorAsState(pages[pager.currentPage].color, if (reduceMotion) snap() else tween(320),
        label = "Replay scene colour")
    Box(Modifier.fillMaxSize().replayAtmosphere(scene)) {
        HorizontalPager(pager, modifier = Modifier.fillMaxSize()) { index ->
            val page = pages[index]
            Box(Modifier.fillMaxSize().padding(start = 26.dp, end = 26.dp, top = topSpacing + 8.dp, bottom = 76.dp),
                contentAlignment = Alignment.Center) {
                Column(Modifier.widthIn(max = 650.dp).fillMaxWidth().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(13.dp)) {
                    Text(page.tag, color = page.color, style = MaterialTheme.typography.labelLarge)
                    Text(page.headline, Modifier.semantics { heading() }, color = ReplayCream,
                        style = MaterialTheme.typography.displayLarge, fontWeight = FontWeight.Light)
                    Text(page.body, color = ReplayMuted, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
        Row(Modifier.align(Alignment.BottomCenter).padding(22.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (pager.currentPage > 0) ReplayChromeButton("Previous", false, null) {
                scope.launch { if (reduceMotion) pager.scrollToPage(pager.currentPage - 1) else pager.animateScrollToPage(pager.currentPage - 1) }
            }
            Text("${pager.currentPage + 1} of ${pages.size}", color = ReplayMuted, style = MaterialTheme.typography.labelMedium)
            if (pager.currentPage < pages.lastIndex) ReplayChromeButton("Next", false, null) {
                scope.launch { if (reduceMotion) pager.scrollToPage(pager.currentPage + 1) else pager.animateScrollToPage(pager.currentPage + 1) }
            }
        }
    }
}

@Composable
private fun Modifier.replayAtmosphere(color: Color): Modifier {
    val ink = LocalReplayInk.current
    return drawWithCache {
    val radius = (maxOf(size.width, size.height) * .88f).coerceAtLeast(1f)
    val top = Offset(x = size.width * .78f, y = size.height * .24f)
    val lower = Offset(x = size.width * .18f, y = size.height * .76f)
    val warm = Brush.radialGradient(listOf(color.copy(alpha = .33f), Color.Transparent), top, radius)
    val cool = Brush.radialGradient(listOf(ReplayBlue.copy(alpha = .14f), Color.Transparent), lower, radius)
    onDrawBehind {
            drawRect(ink)
            drawRect(warm)
            drawRect(cool)
        }
    }
}

private fun ReplayPeriod.label(): String = when (this) {
    ReplayPeriod.WEEK -> "This week"
    ReplayPeriod.MONTH -> "This month"
    ReplayPeriod.YEAR -> "This year"
    ReplayPeriod.ALL_TIME -> "All time"
}

private fun replayDuration(ms: Long): String {
    val minutes = ms / 60_000L
    return when {
        minutes >= 60 -> "${minutes / 60} h ${minutes % 60} min"
        minutes > 0 -> "$minutes min"
        ms >= 1_000 -> "${ms / 1_000} sec"
        else -> "Under 1 sec"
    }
}
