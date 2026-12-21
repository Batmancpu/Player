package com.mangoloads.player.ui.library

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Intent
import android.graphics.Rect
import android.os.Bundle
import android.os.SystemClock
import android.view.MotionEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.geometry.Offset
import com.mangoloads.player.ui.cinema.CinemaScrollEdge
import com.mangoloads.player.ui.cinema.cinemaArtworkRunout
import com.mangoloads.player.ui.glass.searchFieldMaterial
import com.mangoloads.player.ui.cinema.cinemaGlass
import com.mangoloads.player.ui.glass.LocalAppBackdrop
import com.mangoloads.player.ui.glass.LocalLiquidGlassEnabled
import com.mangoloads.player.ui.glass.PlayerGlassDock
import com.mangoloads.player.ui.glass.backdrop.backdrops.emptyBackdrop
import com.mangoloads.player.ui.glass.glassJelly
import com.mangoloads.player.ui.glass.backdrop.backdrops.rememberLayerBackdrop
import com.mangoloads.player.ui.glass.backdrop.backdrops.layerBackdrop
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.platform.io.PlatformTestStorageRegistry
import com.mangoloads.player.R
import com.mangoloads.player.ui.player.PlayerFullscreenButton
import com.mangoloads.player.ui.player.PlayerResizeButton
import com.mangoloads.player.ui.player.PlayerSpeedButton
import com.mangoloads.player.ui.player.PlaybackResumePoint
import com.mangoloads.player.ui.player.nextPlayerResizeMode
import androidx.media3.ui.AspectRatioFrameLayout
import com.mangoloads.player.ui.theme.PlayerTheme
import android.os.ParcelFileDescriptor
import java.io.File
import java.util.UUID
import kotlinx.coroutines.runBlocking
import com.mangoloads.player.ui.player.LocalPlaybackTarget
import com.mangoloads.player.ui.player.ResumePositions
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference
import org.junit.After
import org.junit.Assert.*
import org.junit.Test
import org.json.JSONObject

/** All screenshots and interactions use owned synthetic names, never device media. */
class PreviewUiAndroidTest {
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private val context get() = instrumentation.targetContext
    private val automation get() = instrumentation.uiAutomation
    private var uiPreferencesSnapshot: SharedPreferencesSnapshot? = null
    private var originalAutomationFlags: Int? = null

    private fun isolateUiPreferences(): android.content.SharedPreferences {
        val preferences = context.getSharedPreferences(
            com.mangoloads.player.ui.glass.PlayerUiSettingsStore.PREFERENCES_NAME,
            android.content.Context.MODE_PRIVATE,
        )
        val snapshot = uiPreferencesSnapshot ?: SharedPreferencesSnapshot(preferences).also {
            uiPreferencesSnapshot = it
        }
        snapshot.clearForTest()
        kotlinx.coroutines.runBlocking { com.mangoloads.player.data.backup.PortableBackupRuntime.refreshConfirmedGlass(context) }
        return preferences
    }

    @After
    fun restoreUiPreferences() {
        uiPreferencesSnapshot?.restore()
        if (uiPreferencesSnapshot != null) {
            kotlinx.coroutines.runBlocking { com.mangoloads.player.data.backup.PortableBackupRuntime.refreshConfirmedGlass(context) }
        }
        uiPreferencesSnapshot = null
        originalAutomationFlags?.let { flags ->
            val info = automation.serviceInfo
            info.flags = flags
            automation.serviceInfo = info
        }
        originalAutomationFlags = null
    }

    private fun launch() = instrumentation.startActivitySync(
        Intent(context, PreviewTestActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK),
    ) as PreviewTestActivity

    private fun enableAutomationViewIds() {
        val info = automation.serviceInfo
        if (originalAutomationFlags == null) originalAutomationFlags = info.flags
        if (info.flags and AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS == 0) {
            info.flags = info.flags or AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS
            automation.serviceInfo = info
        }
    }

    /** Compose the real MainActivity catalogue route with only owned local fixtures. */
    private fun setProductionCinema(
        activity: PreviewTestActivity,
        treeId: String,
        files: List<DiscoveredLocalMedia>,
        mangoMenus: androidx.compose.runtime.State<Boolean>? = null,
        glassObserver: ((com.mangoloads.player.ui.glass.ConsumerGlassScene) -> Unit)? = null,
        modeApplied: java.util.concurrent.atomic.AtomicReference<Boolean?>? = null,
        onPlay: (DiscoveredLocalMedia) -> Unit = {},
    ) {
        enableAutomationViewIds()
        val tree = "content://$treeId/tree/library"
        val model = LibraryViewModel(
            context.applicationContext as android.app.Application,
            FolderUiState(folder = LocalFolder(tree, "Synthetic local folder"), busy = false),
            LibrarySessionState(tree = tree, media = files, hasCompletedScan = true),
            restorePersistedFolder = false,
            enableCatalogueEnrichment = false,
        )
        isolateUiPreferences()
        val activityScopedModel = ViewModelProvider(activity, object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                check(modelClass.isAssignableFrom(LibraryViewModel::class.java))
                return model as T
            }
        })[LibraryViewModel::class.java]
        instrumentation.runOnMainSync {
            androidx.core.view.WindowCompat.setDecorFitsSystemWindows(activity.window, false)
            activity.window.statusBarColor = android.graphics.Color.TRANSPARENT
            activity.window.navigationBarColor = android.graphics.Color.TRANSPARENT
            androidx.core.view.WindowInsetsControllerCompat(activity.window, activity.window.decorView).apply {
                isAppearanceLightStatusBars = false
                isAppearanceLightNavigationBars = false
            }
            activity.setContent {
                DeterministicGlassTestTheme {
                    val currentMode = mangoMenus?.value ?: true
                    androidx.compose.runtime.SideEffect { modeApplied?.set(currentMode) }
                    CompositionLocalProvider(com.mangoloads.player.ui.glass.LocalMangoMenusEnabled provides currentMode,
                        com.mangoloads.player.ui.glass.LocalConsumerGlassObserver provides glassObserver) {
                        com.mangoloads.player.ui.cinema.Cinema(
                            activityScopedModel,
                            onSelectMediaToPlay = onPlay,
                        )
                    }
                }
            }
        }
        assertNotNull(
            "The production Cinema route must publish its Library pane before navigation assertions; ${activeWindowSummary()}",
            awaitNode { it.paneTitle?.toString() == "Library" },
        )
        val homeSelected = awaitCondition(5_000) { hasCommittedDockSelection(0) }
        if (!homeSelected) captureSyntheticScreenshot("production-home-selection-failed", settleMs = 0)
        assertTrue("The seeded production Cinema route selects Home before interaction; ${activeWindowSummary()}",
            homeSelected)
        val expectedTitleCount = LocalCatalogue.build(files).size
        assertTrue("Production Cinema publishes the complete seeded catalogue before interaction; " +
            "folder=${model.folder.value.folder?.tree}, session=${model.session.state.value.tree}, " +
            "loading=${model.session.state.value.isLoading}, titles=${model.catalogue.value.titles.size}, " +
            "expected=$expectedTitleCount", awaitCondition(5_000) {
                model.folder.value.folder?.tree == tree &&
                    model.session.state.value.tree == tree &&
                    !model.session.state.value.isLoading &&
                    model.catalogue.value.tree == tree &&
                    model.catalogue.value.titles.size == expectedTitleCount
            })
    }

    @Test(timeout = 45_000)
    fun productionRecentlyAddedUsesPrivateFirstIndexObservation() {
        val activity = launch()
        val treeId = "owned-recent-index-" + java.util.UUID.randomUUID().toString()
        val tree = "content://$treeId/tree/library"
        val current = DiscoveredLocalMedia("owned-new", "New Index Proof.mp4", LocalMediaKind.VIDEO, "root", 200, 100)
        val old = DiscoveredLocalMedia("owned-old", "Old Index Proof.mp4", LocalMediaKind.VIDEO, "root", 301, 300)
        val unknown = DiscoveredLocalMedia("owned-null", "Unknown Index Proof.mp4", LocalMediaKind.VIDEO, "root")
        val hiddenHistoryOnly = DiscoveredLocalMedia("owned-absent", "Absent Index Proof.mp4", LocalMediaKind.VIDEO, "root", 500, 999)
        val day = java.time.LocalDate.of(2026, 12, 13)
        val dir = java.io.File(context.noBackupFilesDir, "index-observations-v1")
        val priorFiles = dir.listFiles().orEmpty().toSet()
        fun key(media: DiscoveredLocalMedia) = checkNotNull(com.mangoloads.player.ui.player.WatchEditionIdentity.fromVerifiedDocument(
            tree, media.documentId, checkNotNull(media.sizeBytes), checkNotNull(media.modifiedAtEpochMs),
        ))
        fun label(node: AccessibilityNodeInfo) = node.text?.toString() ?: node.contentDescription?.toString()
        val heading = context.getString(com.mangoloads.player.R.string.player_recently_added)
        var ownedRecord: java.io.File? = null
        try {
            kotlinx.coroutines.runBlocking {
                assertTrue(AndroidIndexObservationStore.recordCommittedScan(context, tree, listOf(key(old)), day.minusDays(40)) { true })
                assertTrue(AndroidIndexObservationStore.recordCommittedScan(context, tree,
                    listOf(key(old), key(current), key(hiddenHistoryOnly)), day) { true })
            }
            ownedRecord = (dir.listFiles().orEmpty().toSet() - priorFiles)
                .single { it.name.matches(Regex("[a-f0-9]{64}\\.brx")) }
            setProductionCinema(activity, treeId, listOf(current, old, unknown))
            fun section() = find { node -> node.isVisibleToUser && label(node) == heading }
            fun posterBelowSection(): AccessibilityNodeInfo? {
                val shelf = section() ?: return null
                val shelfBounds = android.graphics.Rect().also(shelf::getBoundsInScreen)
                return find { node ->
                    if (!node.isVisibleToUser || label(node)?.contains("New Index Proof") != true) false
                    else {
                        val bounds = android.graphics.Rect().also(node::getBoundsInScreen)
                        bounds.top >= shelfBounds.bottom && bounds.top - shelfBounds.bottom < 80
                    }
                }
            }
            repeat(5) {
                if (posterBelowSection() == null) {
                    swipeProductionHome(upward = true)
                    SystemClock.sleep(360)
                }
            }
            assertNotNull("Home should render the authenticated recently-added shelf", section())
            assertNotNull("The recently indexed verified poster appears immediately under its shelf heading", posterBelowSection())
            assertNull(find { it.isVisibleToUser && label(it)?.contains("Absent Index Proof") == true })
            captureSyntheticScreenshot("e06-recently-added-home")
        } finally {
            instrumentation.runOnMainSync { activity.finish() }
            ownedRecord?.delete()
        }
    }

    @Test(timeout = 80_000)
    fun productionWatchedMarksReorderAndRemovingContinueWatchingKeepsResume() {
        val activity = launch()
        val treeId = "owned-watch-shelf-" + java.util.UUID.randomUUID().toString()
        val tree = "content://$treeId/tree/library"
        val first = DiscoveredLocalMedia("watch-a", "Alpha Proof.mp4", LocalMediaKind.VIDEO, "root", 200, 100)
        val second = DiscoveredLocalMedia("watch-b", "Bravo Proof.mp4", LocalMediaKind.VIDEO, "root", 300, 200)
        val target = LocalPlaybackTarget(tree, first.documentId, "content://$treeId/document/${first.documentId}", "Alpha Proof")
        val edition = checkNotNull(indexedWatchEdition(tree, first))
        val marks = LocalWatchMarkStore(context, tree)
        val recentArchive = java.io.File(context.noBackupFilesDir, "index-observations-v1")
        val priorArchiveFiles = recentArchive.listFiles().orEmpty().toSet()
        var ownedArchive: java.io.File? = null
        val e06Saved = context.getSharedPreferences(
            "cinema_marks_" + LocalVideoArtworkCache.treeCachePrefix(tree), android.content.Context.MODE_PRIVATE,
        )
        val moreResume = context.getString(com.mangoloads.player.R.string.player_continue_watching_options)
        val remove = context.getString(com.mangoloads.player.R.string.player_remove_continue_watching)
        val mark = context.getString(com.mangoloads.player.R.string.player_mark_watched)
        val unmark = context.getString(com.mangoloads.player.R.string.player_mark_unwatched)
        val watchedLabel = context.getString(com.mangoloads.player.R.string.player_watched_badge)
        fun visible(label: String): AccessibilityNodeInfo? = find {
            it.isVisibleToUser && (it.contentDescription?.toString() == label || it.text?.toString() == label)
        }
        fun button(label: String) = click(awaitNode {
            it.isVisibleToUser && (it.contentDescription?.toString() == label || it.text?.toString() == label)
        })
        fun moviePoster(name: String): AccessibilityNodeInfo? = find {
            it.isVisibleToUser && it.contentDescription?.toString()?.startsWith("$name, Movie") == true
        }
        fun bravoBeforeAlpha(): Boolean {
            val a = moviePoster("Alpha Proof") ?: return false
            val b = moviePoster("Bravo Proof") ?: return false
            val ar = Rect().also(a::getBoundsInScreen)
            val br = Rect().also(b::getBoundsInScreen)
            return if (kotlin.math.abs(ar.top - br.top) < 10) br.left < ar.left else br.top < ar.top
        }
        try {
            kotlinx.coroutines.runBlocking {
                ResumePositions.save(context, target, 1900L, 30_000L)
                assertTrue(AndroidIndexObservationStore.recordCommittedScan(
                    context, tree, listOf(edition), java.time.LocalDate.of(2026, 12, 13),
                ) { true })
            }
            ownedArchive = (recentArchive.listFiles().orEmpty().toSet() - priorArchiveFiles)
                .single { it.name.matches(Regex("[a-f0-9]{64}\\.brx")) }
            setProductionCinema(activity, treeId, listOf(first, second))
            awaitNode { it.viewIdResourceName == "cinema-catalogue-HOME" && it.isVisibleToUser }
            val recentlyAdded = context.getString(com.mangoloads.player.R.string.player_recently_added)
            // At 320x640 an ordinary fling can clear both the hero and entire resume shelf.
            // Let the initial effects settle, then advance in small real touches. If the next
            // shelf has crossed the center, reverse instead of overscrolling past the target.
            awaitCondition(1_000) { visible(moreResume) != null }
            repeat(12) {
                if (visible(moreResume) == null) {
                    val screen = activeScreenBounds()
                    val next = visible(recentlyAdded)?.let { Rect().also(it::getBoundsInScreen) }
                    val up = next == null || next.top > screen.centerY()
                    swipeProductionHome(upward = up, stepPx = maxOf(44, screen.height() / 7))
                    awaitCondition(350) { visible(moreResume) != null }
                }
            }
            button(moreResume)
            button(remove)
            assertTrue("Removal is a durable edition-scoped preference", awaitCondition(6_000) {
                kotlinx.coroutines.runBlocking { marks.load().hidesContinue(edition) }
            })
            assertTrue("Removed card stays off the Continue Watching shelf", awaitCondition(6_000) {
                visible(moreResume) == null && visible("Continue Watching") == null
            })
            assertEquals("Removing the card does not delete its saved position", 1900L,
                kotlinx.coroutines.runBlocking { ResumePositions.load(context, tree, first.documentId) })
            captureSyntheticScreenshot("e06-continue-hidden-resume-retained")
            fun recentPosterClearOfDock(): Boolean {
                val header = visible(recentlyAdded) ?: return false
                val headingBounds = Rect().also(header::getBoundsInScreen)
                val dockTop = visibleDockTabs().minOfOrNull { Rect().also(it::getBoundsInScreen).top } ?: return false
                return find { node ->
                    if (!node.isVisibleToUser || node.contentDescription?.toString()?.startsWith("Alpha Proof, Movie") != true) false
                    else {
                        val poster = Rect().also(node::getBoundsInScreen)
                        poster.top >= headingBounds.bottom && poster.top - headingBounds.bottom < 80 &&
                            poster.height() >= 120 && poster.bottom <= dockTop
                    }
                } != null
            }
            repeat(12) {
                if (!recentPosterClearOfDock()) {
                    val screen = activeScreenBounds()
                    val header = visible(recentlyAdded)?.let { Rect().also(it::getBoundsInScreen) }
                    val up = header == null || header.top >= screen.top + screen.height() / 7
                    swipeProductionHome(upward = up, stepPx = maxOf(44, screen.height() / 7))
                    awaitCondition(350, ::recentPosterClearOfDock)
                }
            }
            assertTrue("The entire recent poster can scroll above the floating dock", recentPosterClearOfDock())
            captureSyntheticScreenshot("e06-recently-added-clear-of-dock")
            // Round 2 retires the pinned Home toolbar. At a deep shelf, the
            // source heading and its profile action must no longer intercept content.
            assertTrue("The scrolled Home header and profile action retreat offscreen",
                awaitCondition(5_000) { find { it.contentDescription?.toString() == "Open profile" &&
                    it.isVisibleToUser } == null })
            captureSyntheticScreenshot("round2-home-header-retreated")
            fun actualHomeTop(): Boolean = find {
                it.viewIdResourceName == "cinema-catalogue-HOME" &&
                    it.stateDescription?.toString() == "Dock scroll 0:0"
            } != null
            repeat(4) {
                if (!actualHomeTop()) {
                    assertTrue("Home accepts the reverse scroll that reveals its dock destinations", swipeProductionHome(upward = false))
                    awaitCondition(750, ::actualHomeTop)
                }
            }
            assertTrue("Home returns to the actual top before opening Movies", actualHomeTop())
            clickDockTab(1)
            assertTrue(awaitCondition(6_000) { moviePoster("Alpha Proof") != null && moviePoster("Bravo Proof") != null })
            click(checkNotNull(moviePoster("Alpha Proof")))
            button("More")
            button(mark)
            assertTrue("Explicit watched marker is stored for the exact file", awaitCondition(6_000) {
                kotlinx.coroutines.runBlocking { marks.load().forEdition(edition) } == LocalWatchMark.WATCHED
            })
            button("Back to library")
            assertTrue("Default Movies puts the watched poster last and exposes its badge", awaitCondition(6_000) {
                moviePoster("Alpha Proof")?.contentDescription?.toString()?.contains(watchedLabel) == true && bravoBeforeAlpha()
            })
            captureSyntheticScreenshot("e06-watched-movie-ordered-last")
            click(checkNotNull(moviePoster("Alpha Proof")))
            button("More")
            button(unmark)
            assertTrue("Explicit unwatched marker is stored separately", awaitCondition(6_000) {
                kotlinx.coroutines.runBlocking { marks.load().forEdition(edition) } == LocalWatchMark.UNWATCHED
            })
            button("Back to library")
            assertTrue("Default order and badge reflect the explicit undo", awaitCondition(6_000) {
                moviePoster("Alpha Proof")?.contentDescription?.toString()?.contains(watchedLabel) == false &&
                    moviePoster("Bravo Proof") != null && !bravoBeforeAlpha()
            })
            assertEquals(1900L, kotlinx.coroutines.runBlocking { ResumePositions.load(context, tree, first.documentId) })
        } catch (failure: Throwable) {
            runCatching { captureSyntheticScreenshot("e06-watched-resume-failed", settleMs = 0) }
            throw failure
        } finally {
            instrumentation.runOnMainSync { activity.finish() }
            kotlinx.coroutines.runBlocking { ResumePositions.save(context, target, 0L) }
            e06Saved.edit().clear().commit()
            ownedArchive?.delete()
        }
    }

    @Test(timeout = 20_000)
    fun liquidLensRefractsARecordedSiblingAndKeepsTheActionClickable() {
        val activity = launch()
        val activations = AtomicInteger()
        val enabled = mutableStateOf(true)
        try {
            instrumentation.runOnMainSync {
                activity.setContent {
                    DeterministicGlassTestTheme {
                        val source = rememberLayerBackdrop()
                        val glass = enabled.value
                        CompositionLocalProvider(LocalLiquidGlassEnabled provides glass) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Box(Modifier.matchParentSize()
                                    .then(if (glass) Modifier.layerBackdrop(source) else Modifier)
                                    .background(Brush.horizontalGradient(
                                        .0f to Color(0xFF14151D), .49f to Color(0xFF24394F),
                                        .5f to Color(0xFFE5AB59), 1f to Color(0xFF2B353D),
                                    )))
                                TextButton(
                                    onClick = { activations.incrementAndGet() },
                                    modifier = Modifier.glassJelly().size(76.dp)
                                        .cinemaGlass(source, glass, CircleShape),
                                ) { Text("Play", color = Color.White) }
                            }
                        }
                    }
                }
            }
            text("Play")
            captureSyntheticScreenshot("liquid-lens-on-artwork")
            click(text("Play"))
            assertTrue(awaitCondition(2_000) { activations.get() == 1 })
            instrumentation.runOnMainSync { enabled.value = false }
            click(text("Play"))
            assertTrue(awaitCondition(2_000) { activations.get() == 2 })
        } finally {
            instrumentation.runOnMainSync { activity.finish() }
        }
    }

    @Test(timeout = 30_000)
    fun progressiveTopBlurHalvesRenderedBandWithoutChangingSource() {
        val activity = launch()
        val fractions = listOf(null, 1f, .5f)
        val panelRects = List(fractions.size) { AtomicReference<Rect>() }
        val bandRects = List(fractions.size) { AtomicReference<Rect>() }
        val insetAndDensity = AtomicReference<Pair<Int, Float>>()
        var screenshot: android.graphics.Bitmap? = null
        try {
            instrumentation.runOnMainSync {
                androidx.core.view.WindowCompat.setDecorFitsSystemWindows(activity.window, false)
                WindowInsetsControllerCompat(activity.window, activity.window.decorView)
                    .show(WindowInsetsCompat.Type.statusBars())
                activity.setContent {
                    DeterministicGlassTestTheme {
                        val density = androidx.compose.ui.platform.LocalDensity.current
                        val inset = WindowInsets.statusBars.getTop(density)
                        androidx.compose.runtime.SideEffect {
                            insetAndDensity.set(inset to density.density)
                        }
                        Box(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
                            // Compare three independent recordings in one rendered frame. All
                            // receive the same live status inset; no phase can save an earlier
                            // pre-dispatch inset as its baseline.
                            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                fractions.forEachIndexed { index, fraction ->
                                    val source = rememberLayerBackdrop()
                                    CompositionLocalProvider(LocalLiquidGlassEnabled provides true, LocalAppBackdrop provides source) {
                                        Box(Modifier.weight(1f).height(160.dp)
                                            .onGloballyPositioned { c ->
                                                val origin = c.localToScreen(Offset.Zero)
                                                panelRects[index].set(Rect(origin.x.toInt(), origin.y.toInt(),
                                                    origin.x.toInt() + c.size.width, origin.y.toInt() + c.size.height))
                                            }) {
                                            Box(Modifier.matchParentSize().layerBackdrop(source).drawBehind {
                                                val stripe = 4.dp.toPx()
                                                for (i in 0..(size.height / stripe).toInt()) {
                                                    drawRect(if (i % 2 == 0) Color(0xFFFF7030) else Color(0xFF205CFF),
                                                        topLeft = Offset(0f, i * stripe),
                                                        size = androidx.compose.ui.geometry.Size(size.width, stripe))
                                                }
                                            })
                                            if (fraction != null) CinemaScrollEdge(source, true, { 1f }, Color.Black,
                                                Modifier.onGloballyPositioned { c ->
                                                    val origin = c.localToScreen(Offset.Zero)
                                                    bandRects[index].set(Rect(origin.x.toInt(), origin.y.toInt(),
                                                        origin.x.toInt() + c.size.width, origin.y.toInt() + c.size.height))
                                                }, extentFraction = fraction)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            data class EdgeGeometry(
                val insetPx: Int, val density: Float, val panels: List<Rect>,
                val legacy: Rect, val half: Rect,
            )
            fun geometry(): EdgeGeometry? {
                val (inset, density) = insetAndDensity.get() ?: return null
                val panels = panelRects.map { it.get() ?: return null }
                val legacy = bandRects[1].get() ?: return null
                val half = bandRects[2].get() ?: return null
                return EdgeGeometry(inset, density, panels, legacy, half)
            }
            // The status bar is explicitly shown. Wait for its actual nonzero
            // inset and for both measured bands to agree with that same inset.
            var settled: EdgeGeometry? = null
            var stableSamples = 0
            assertTrue("Both blur bands must settle with the same real status inset",
                awaitCondition(6_000) {
                    val g = geometry()
                    val consistent = g != null && g.insetPx > 0 && g.density > 0f &&
                        kotlin.math.abs(g.legacy.height() - (g.insetPx + 34f * g.density)) <= 1f &&
                        kotlin.math.abs(g.half.height() - maxOf(g.insetPx.toFloat(),
                            (g.insetPx + 34f * g.density) / 2f)) <= 1f
                    stableSamples = if (consistent && g == settled) stableSamples + 1 else 0
                    settled = if (consistent) g else null
                    stableSamples >= 5
                })
            val g = checkNotNull(settled)
            val areas = g.panels
            instrumentation.waitForIdleSync()
            val frame = awaitStableScreenshot(areas)
            screenshot = frame
            captureSyntheticScreenshot("batch4-edge-paired", settleMs = 0)
            assertEquals("Inset and all panel/band bounds remain unchanged across the single-frame capture", g, geometry())
            val oldHeight = g.legacy.height()
            val newHeight = g.half.height()
            val expectedLegacy = g.insetPx + 34f * g.density
            val expectedHalf = maxOf(g.insetPx.toFloat(), expectedLegacy / 2f)
            assertEquals(expectedLegacy, oldHeight.toFloat(), 1f)
            assertEquals(expectedHalf, newHeight.toFloat(), 1f)
            assertTrue("Half band cannot shrink the real status inset", newHeight >= g.insetPx)
            assertTrue("The new band must be shorter", newHeight < oldHeight)
            assertTrue("Identical source heights", areas.all { it.height() == areas[0].height() })
            fun changedRows(index: Int): Int {
                var last = 0
                for (dy in 0 until areas[0].height()) {
                    val a = frame.getPixel(areas[0].centerX(), areas[0].top + dy)
                    val b = frame.getPixel(areas[index].centerX(), areas[index].top + dy)
                    val distance = kotlin.math.abs(android.graphics.Color.red(a) - android.graphics.Color.red(b)) +
                        kotlin.math.abs(android.graphics.Color.green(a) - android.graphics.Color.green(b)) +
                        kotlin.math.abs(android.graphics.Color.blue(a) - android.graphics.Color.blue(b))
                    if (distance > 24) last = dy + 1
                }
                return last
            }
            val before = changedRows(1)
            val after = changedRows(2)
            android.util.Log.i("CinemaUiTest", "Batch4 paired top blur inset=${g.insetPx}px density=${g.density}; bounds ${oldHeight}->${newHeight}px; changed rows ${before}->${after}px")
            assertTrue("Legacy blur must affect actual source pixels: $before", before >= oldHeight / 2)
            assertTrue("Half band must still blur source pixels: $after", after >= newHeight / 2)
            assertTrue("Legacy band must not affect rows outside it: $before / $oldHeight", before <= oldHeight + 1)
            assertTrue("Half band must not affect rows outside it: $after / $newHeight", after <= newHeight + 1)
            assertTrue("Effective changed extent must shrink", after < before)
        } finally {
            screenshot?.recycle()
            instrumentation.runOnMainSync { activity.finish() }
        }
    }

    @Test(timeout = 30_000)
    fun heroJoinPreservesUpperArtworkAndEndsInTheLiveCanvasColor() {
        val activity = launch()
        val bounds = AtomicReference<Rect>()
        val amoled = mutableStateOf(false)
        val reduceBlur = mutableStateOf(false)
        val bright = Color(0xFFFF702B)
        val dark = Color(0xFF101C3D)
        try {
            instrumentation.runOnMainSync {
                activity.setContent {
                    DeterministicGlassTestTheme {
                        val appearance = com.mangoloads.player.ui.glass.PlayerAppearance(
                            amoledBackgrounds = amoled.value, reduceBlur = reduceBlur.value,
                        )
                        val canvas = com.mangoloads.player.ui.cinema.cinemaCanvasColor(amoled.value)
                        CompositionLocalProvider(com.mangoloads.player.ui.glass.LocalPlayerAppearance provides appearance) {
                            Box(Modifier.fillMaxSize().background(canvas), contentAlignment = Alignment.Center) {
                                Box(Modifier.widthIn(max = 280.dp).fillMaxWidth().height(240.dp)
                                    .onGloballyPositioned {
                                        val top = it.localToScreen(Offset.Zero)
                                        bounds.set(Rect(top.x.toInt(), top.y.toInt(),
                                            top.x.toInt() + it.size.width, top.y.toInt() + it.size.height))
                                    }) {
                                    com.mangoloads.player.ui.cinema.CinemaHeroBackground(Modifier.matchParentSize()) {
                                        Row(Modifier.matchParentSize()) {
                                            Box(Modifier.weight(1f).fillMaxHeight().background(bright))
                                            Box(Modifier.weight(1f).fillMaxHeight().background(dark))
                                        }
                                    }
                                    Box(Modifier.align(Alignment.BottomCenter).size(14.dp).background(Color.White))
                                }
                            }
                        }
                    }
                }
            }
            assertTrue(awaitCondition(5_000) { bounds.get() != null })
            val rect = checkNotNull(bounds.get())
            fun verify(name: String, expected: Color) {
                val frame = awaitStableScreenshot(listOf(rect))
                try {
                    val left = rect.left + rect.width() / 4
                    val right = rect.right - rect.width() / 4
                    val upper = rect.top + rect.height() / 7
                    val base = rect.bottom - 2
                    assertEquals("Upper bright artwork remains unshaded", bright.toArgb(), frame.getPixel(left, upper))
                    assertEquals("Upper dark artwork remains unshaded", dark.toArgb(), frame.getPixel(right, upper))
                    assertEquals("Bright and dark sources end in the actual page color", expected.toArgb(), frame.getPixel(left, base))
                    assertEquals(expected.toArgb(), frame.getPixel(right, base))
                    assertEquals("Foreground remains crisp and unmodified", Color.White.toArgb(),
                        frame.getPixel(rect.centerX(), base))
                } finally { frame.recycle() }
                captureSyntheticScreenshot(name, settleMs = 0)
            }
            verify("hero-canvas-standard-join", Color(0xFF19181B))
            instrumentation.runOnMainSync { amoled.value = true }
            instrumentation.waitForIdleSync()
            verify("hero-canvas-amoled-join", Color.Black)
            instrumentation.runOnMainSync { reduceBlur.value = true }
            instrumentation.waitForIdleSync()
            verify("hero-canvas-amoled-solid-fallback", Color.Black)
        } finally {
            instrumentation.runOnMainSync { activity.finish() }
        }
    }

    /** Owned stripes: raw and filtered in one frame; compare source edge energy. */
    @Test(timeout = 30_000)
    fun heroRunoutSoftensLowerSourceWithoutBlurringUpperArtwork() {
        org.junit.Assume.assumeTrue(android.os.Build.VERSION.SDK_INT >= 33)
        val activity = launch()
        val panels = List(2) { AtomicReference<Rect>() }
        var screenshot: android.graphics.Bitmap? = null
        try {
            instrumentation.runOnMainSync {
                activity.setContent {
                    DeterministicGlassTestTheme {
                        Box(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
                            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(false, true).forEachIndexed { index, filtered ->
                                    Box(Modifier.weight(1f).height(240.dp).onGloballyPositioned { c ->
                                        val origin = c.localToScreen(Offset.Zero)
                                        panels[index].set(Rect(origin.x.toInt(), origin.y.toInt(),
                                            origin.x.toInt() + c.size.width, origin.y.toInt() + c.size.height))
                                    }) {
                                        // Clip each independent stripe source to its measured panel.
                                        // The last partial stripe must not paint outside this reference.
                                        Canvas(Modifier.matchParentSize().clipToBounds().cinemaArtworkRunout(filtered)) {
                                            val stripe = 6.dp.toPx()
                                            drawRect(Color(0xFFFF7030))
                                            var left = stripe
                                            while (left < size.width) {
                                                drawRect(Color(0xFF205CFF), topLeft = Offset(left, 0f),
                                                    size = androidx.compose.ui.geometry.Size(minOf(stripe, size.width - left), size.height))
                                                left += 2f * stripe
                                            }
                                        }
                                        Box(Modifier.align(Alignment.BottomCenter).size(12.dp).background(Color.White))
                                    }
                                }
                            }
                        }
                    }
                }
            }
            assertTrue("Both synthetic hero bounds must be available",
                awaitCondition(6_000) { panels.all { it.get() != null } })
            val bounds = panels.map { checkNotNull(it.get()) }
            val frame = awaitStableScreenshot(bounds)
            screenshot = frame
            captureSyntheticScreenshot("additional-a-hero-runout-paired", settleMs = 0)
            fun edgeEnergy(rect: Rect, fraction: Float): Float {
                val y = rect.top + (rect.height() * fraction).toInt()
                val start = rect.left + rect.width() / 4
                val end = rect.right - rect.width() / 4
                var total = 0f
                for (x in start + 1 until end) {
                    val a = frame.getPixel(x - 1, y)
                    val b = frame.getPixel(x, y)
                    total += kotlin.math.abs(android.graphics.Color.red(a) - android.graphics.Color.red(b))
                    total += kotlin.math.abs(android.graphics.Color.blue(a) - android.graphics.Color.blue(b))
                }
                return total / (end - start)
            }
            val rawTop = edgeEnergy(bounds[0], .20f)
            val filteredTop = edgeEnergy(bounds[1], .20f)
            val rawBottom = edgeEnergy(bounds[0], .82f)
            val filteredBottom = edgeEnergy(bounds[1], .82f)
            assertTrue("Fixture has genuine edges", rawTop > 0f && rawBottom > 0f)
            assertTrue("Upper artwork stays sharp", kotlin.math.abs(filteredTop - rawTop) <= rawTop * .25f)
            assertTrue("Lower artwork is optically softened", filteredBottom < rawBottom * .85f)
            for (rect in bounds) {
                assertEquals("Separate foreground stays crisp", android.graphics.Color.WHITE,
                    frame.getPixel(rect.centerX(), rect.bottom - 2))
            }
        } finally {
            screenshot?.recycle()
            instrumentation.runOnMainSync { activity.finish() }
        }
    }

    @Test(timeout = 25_000)
    fun floatingSearchMaterialPreservesSpatialHueAndReturnsToRest() {
        val activity = launch()
        val floating = mutableFloatStateOf(0f)
        val bounds = AtomicReference<Rect>()
        val frames = mutableListOf<android.graphics.Bitmap>()
        try {
            instrumentation.runOnMainSync {
                activity.setContent {
                    DeterministicGlassTestTheme {
                        val source = rememberLayerBackdrop()
                        CompositionLocalProvider(LocalLiquidGlassEnabled provides true, LocalAppBackdrop provides source) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Box(Modifier.matchParentSize().layerBackdrop(source).drawBehind {
                                    drawRect(Color(0xFFFF5020), size = androidx.compose.ui.geometry.Size(size.width / 2f, size.height))
                                    drawRect(Color(0xFF204CFF), topLeft = Offset(size.width / 2f, 0f),
                                        size = androidx.compose.ui.geometry.Size(size.width / 2f, size.height))
                                })
                                Box(Modifier.fillMaxWidth().padding(horizontal = 24.dp).height(56.dp)
                                    .onGloballyPositioned { c ->
                                        val origin = c.localToScreen(Offset.Zero)
                                        bounds.set(Rect(origin.x.toInt(), origin.y.toInt(),
                                            origin.x.toInt() + c.size.width, origin.y.toInt() + c.size.height))
                                    }
                                    .searchFieldMaterial(CircleShape, source, { floating.floatValue }, Color(0xFF29292C)),
                                    contentAlignment = Alignment.Center) {
                                    Text("Search", color = Color.White)
                                }
                            }
                        }
                    }
                }
            }
            assertTrue(awaitCondition(4_000) { bounds.get() != null })
            val area = checkNotNull(bounds.get())
            fun shot(name: String): android.graphics.Bitmap {
                instrumentation.waitForIdleSync()
                val frame = awaitStableScreenshot(listOf(area))
                frames.add(frame)
                captureSyntheticScreenshot(name, settleMs = 0)
                return frame
            }
            val rest = shot("batch4-search-rest")
            instrumentation.runOnMainSync { floating.floatValue = 1f }
            val live = shot("batch4-search-live")
            val leftX = area.left + area.width() / 4
            val rightX = area.right - area.width() / 4
            val y = area.centerY()
            fun redMinusBlue(bitmap: android.graphics.Bitmap, x: Int): Int {
                val c = bitmap.getPixel(x, y)
                return android.graphics.Color.red(c) - android.graphics.Color.blue(c)
            }
            assertTrue("Floating material retains warm source hue", redMinusBlue(live, leftX) > 30)
            assertTrue("Floating material retains cool source hue", redMinusBlue(live, rightX) < -30)
            assertTrue("Resting field is neutral", kotlin.math.abs(redMinusBlue(rest, leftX)) < 20)
            instrumentation.runOnMainSync { floating.floatValue = 0f }
            val returned = shot("batch4-search-return")
            assertEquals(rest.getPixel(leftX, y), returned.getPixel(leftX, y))
            assertEquals(rest.getPixel(rightX, y), returned.getPixel(rightX, y))
        } finally {
            frames.forEach { it.recycle() }
            instrumentation.runOnMainSync { activity.finish() }
        }
    }

    @Test(timeout = 20_000)
    fun floatingDockAllowsThePageColorThroughItsClearMaterial() {
        val activity = launch()
        try {
            instrumentation.runOnMainSync {
                activity.setContent {
                    DeterministicGlassTestTheme {
                        // An empty recorded source isolates the dock's underlying fill.
                        CompositionLocalProvider(
                            LocalLiquidGlassEnabled provides true,
                            LocalAppBackdrop provides emptyBackdrop(),
                        ) {
                            Box(Modifier.fillMaxSize().background(Color(0xFFCF742B)),
                                contentAlignment = Alignment.Center) {
                                PlayerGlassDock(selected = 0, onSelected = {},
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp))
                            }
                        }
                    }
                }
            }
            val movies = Rect().also(text("Movies")::getBoundsInScreen)
            val shows = Rect().also(text("Shows")::getBoundsInScreen)
            instrumentation.waitForIdleSync()
            captureSyntheticScreenshot("floating-dock-clear-material")
            val bitmap = checkNotNull(automation.takeScreenshot())
            try {
                // The four-tab layout can place an antialiased glyph or highlight on a single pixel.
                // Sample the interior between the middle tabs, away from the capsule edges.
                val centerX = (movies.centerX() + shows.centerX()) / 2
                val centerY = (movies.centerY() + shows.centerY()) / 2
                val offsets = listOf(-4, 0, 4)
                val colors = offsets.flatMap { dx -> offsets.map { dy ->
                    android.graphics.Color.valueOf(bitmap.getPixel(centerX + dx, centerY + dy))
                } }
                val warm = colors.count { it.red() > .45f && it.red() > it.green() + .16f }
                assertTrue("Expected warm page pixels through the dock at $centerX,$centerY, found $colors", warm >= 5)
            } finally {
                bitmap.recycle()
            }
        } finally {
            instrumentation.runOnMainSync { activity.finish() }
        }
    }

    @Test(timeout = 25_000)
    fun heldDockLensRetainsRenderedLowerMaterialOnWhiteFixture() {
        val activity = launch()
        val showDock = mutableStateOf(true)
        var rest: android.graphics.Bitmap? = null
        var held: android.graphics.Bitmap? = null
        var raw: android.graphics.Bitmap? = null
        try {
            instrumentation.runOnMainSync {
                activity.setContent {
                    DeterministicGlassTestTheme {
                        val source = rememberLayerBackdrop()
                        CompositionLocalProvider(
                            LocalLiquidGlassEnabled provides true,
                            LocalAppBackdrop provides source,
                        ) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Box(Modifier.matchParentSize().layerBackdrop(source).background(Color.White))
                                if (showDock.value) {
                                    PlayerGlassDock(selected = 0, onSelected = {},
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp))
                                }
                            }
                        }
                    }
                }
            }
            val home = Rect().also(text("Home")::getBoundsInScreen)
            val movies = Rect().also(text("Movies")::getBoundsInScreen)
            val shows = Rect().also(text("Shows")::getBoundsInScreen)
            val region = Rect(home.left, home.top - 12, shows.right, home.bottom + 12)
            fun recordMeasuredFrame(phase: String, frame: android.graphics.Bitmap) {
                androidx.test.platform.io.PlatformTestStorageRegistry.getInstance()
                    .openOutputFile("compound-dock-white-$phase.png").use { output ->
                        check(frame.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, output))
                    }
            }
            rest = awaitStableScreenshot(listOf(region))
            recordMeasuredFrame("rest", checkNotNull(rest))
            val downTime = SystemClock.uptimeMillis()
            fun inject(action: Int) {
                val event = MotionEvent.obtain(downTime, SystemClock.uptimeMillis(), action,
                    home.exactCenterX(), home.exactCenterY(), 0)
                event.source = android.view.InputDevice.SOURCE_TOUCHSCREEN
                try {
                    assertTrue(automation.injectInputEvent(event, true))
                } finally {
                    event.recycle()
                }
            }
            inject(MotionEvent.ACTION_DOWN)
            try {
                // R17 measures a sustained press. Three identical pre-render frames
                // immediately after DOWN can still belong to the resting dock.
                SystemClock.sleep(2_000)
                held = awaitStableScreenshot(listOf(region))
            } finally {
                inject(MotionEvent.ACTION_CANCEL)
            }
            recordMeasuredFrame("held", checkNotNull(held))
            assertTrue(hasSelectedSemanticsOnLabelOrParent("Home"))
            instrumentation.runOnMainSync { showDock.value = false }
            raw = awaitStableScreenshot(listOf(region))
            recordMeasuredFrame("raw", checkNotNull(raw))

            // Compare glyph-free inter-tab areas in the same viewport. The middle
            // gap is an unselected lower-material control; the first gap sits
            // inside the lifted Home lens. A raw white replacement loses the
            // lower layer's attenuation even though its artificial rim may bend.
            fun medianLight(bitmap: android.graphics.Bitmap, x: Int, y: Int): Int {
                val samples = (-3..3).flatMap { dx ->
                    (-3..3).map { dy ->
                        val pixel = bitmap.getPixel(x + dx, y + dy)
                        (android.graphics.Color.red(pixel) + android.graphics.Color.green(pixel) +
                            android.graphics.Color.blue(pixel)) / 3
                    }
                }.sorted()
                return samples[samples.size / 2]
            }
            val y = home.centerY()
            val baseX = (movies.centerX() + shows.centerX()) / 2
            val lensX = (home.centerX() + movies.centerX()) / 2
            val baseDrop = medianLight(checkNotNull(raw), baseX, y) -
                medianLight(checkNotNull(rest), baseX, y)
            val lensDrop = medianLight(checkNotNull(raw), lensX, y) -
                medianLight(checkNotNull(held), lensX, y)
            assertTrue("Lower dock must attenuate the white fixture; baseDrop=$baseDrop", baseDrop > 12)
            // The donor clear finish deliberately transmits page color. Verify its
            // attenuation and the held surface's attachment on a real white frame.
            assertTrue("The held lens retains the lower material; baseDrop=$baseDrop lensDrop=$lensDrop",
                lensDrop >= baseDrop / 3)
            fun rowLight(bitmap: android.graphics.Bitmap, py: Int): Int {
                val values = (-2..2).map { dx ->
                    val color = bitmap.getPixel(bitmap.width / 6 + dx, py)
                    (android.graphics.Color.red(color) + android.graphics.Color.green(color) +
                        android.graphics.Color.blue(color)) / 3
                }.sorted()
                return values[2]
            }
            val range = (home.top - 100).coerceAtLeast(0)..(home.bottom + 100).coerceAtMost(checkNotNull(raw).height - 1)
            fun materialCenter(frame: android.graphics.Bitmap): Float {
                val rows = range.filter { rowLight(checkNotNull(raw), it) - rowLight(frame, it) > 12 }
                assertTrue("The translucent material has a visible extent", rows.size > home.height() / 2)
                return (rows.first() + rows.last()) / 2f
            }
            val restCenter = materialCenter(checkNotNull(rest))
            val heldCenter = materialCenter(checkNotNull(held))
            val tolerance = 8 * activity.resources.displayMetrics.density
            assertTrue("Held glass remains attached to the rail; rest=$restCenter held=$heldCenter",
                kotlin.math.abs(restCenter - heldCenter) <= tolerance)
        } finally {
            listOfNotNull(rest, held, raw).forEach(android.graphics.Bitmap::recycle)
            instrumentation.runOnMainSync { activity.finish() }
        }
    }

    @Test(timeout = 25_000)
    fun compoundDockPreservesSpatialHueAcrossSharpArtworkBoundaries() {
        val activity = launch()
        val showDock = mutableStateOf(true)
        var rest: android.graphics.Bitmap? = null
        var held: android.graphics.Bitmap? = null
        var raw: android.graphics.Bitmap? = null
        try {
            instrumentation.runOnMainSync {
                activity.setContent {
                    DeterministicGlassTestTheme {
                        val source = rememberLayerBackdrop()
                        CompositionLocalProvider(
                            LocalLiquidGlassEnabled provides true,
                            LocalAppBackdrop provides source,
                        ) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Box(Modifier.matchParentSize().layerBackdrop(source).drawBehind {
                                    val mid = size.width / 2f
                                    drawRect(Color(0xFFFF7043))
                                    drawRect(Color(0xFF36A5FF),
                                        topLeft = androidx.compose.ui.geometry.Offset(mid, 0f),
                                        size = androidx.compose.ui.geometry.Size(mid, size.height))
                                    // Sharp horizontal and vertical boundaries expose any false
                                    // replacement, duplicated edge or rectangular texture seam.
                                    drawRect(Color.White,
                                        topLeft = androidx.compose.ui.geometry.Offset(0f, center.y - 18.dp.toPx()),
                                        size = androidx.compose.ui.geometry.Size(size.width, 2.dp.toPx()))
                                    drawRect(Color.Black,
                                        topLeft = androidx.compose.ui.geometry.Offset(0f, center.y + 18.dp.toPx()),
                                        size = androidx.compose.ui.geometry.Size(size.width, 2.dp.toPx()))
                                })
                                if (showDock.value) PlayerGlassDock(selected = 0, onSelected = {},
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp))
                            }
                        }
                    }
                }
            }
            val home = Rect().also(text("Home")::getBoundsInScreen)
            val movies = Rect().also(text("Movies")::getBoundsInScreen)
            val shows = Rect().also(text("Shows")::getBoundsInScreen)
            val search = Rect().also(text("Search")::getBoundsInScreen)
            val region = Rect(home.left, home.top - 20, search.right, home.bottom + 20)
            rest = awaitStableScreenshot(listOf(region))
            captureSyntheticScreenshot("compound-dock-split-rest", settleMs = 0)
            val split = (movies.exactCenterX() + shows.exactCenterX()) / 2f
            val y = home.exactCenterY()
            val downTime = SystemClock.uptimeMillis()
            fun inject(action: Int, x: Float) {
                val event = MotionEvent.obtain(downTime, SystemClock.uptimeMillis(), action, x, y, 0)
                try {
                    event.source = android.view.InputDevice.SOURCE_TOUCHSCREEN
                    assertTrue(automation.injectInputEvent(event, true))
                } finally {
                    event.recycle()
                }
            }
            inject(MotionEvent.ACTION_DOWN, home.exactCenterX())
            inject(MotionEvent.ACTION_MOVE, split)
            val resting = checkNotNull(rest)
            assertTrue("The held lens must render before its pixels are sampled", awaitCondition(8_000) {
                val frame = checkNotNull(automation.takeScreenshot())
                try {
                    var changed = 0
                    var samples = 0
                    for (sy in region.top until region.bottom step 4) for (sx in region.left until region.right step 4) {
                        if (frame.getPixel(sx, sy) != resting.getPixel(sx, sy)) changed++
                        samples++
                    }
                    changed > samples / 50
                } finally { frame.recycle() }
            })
            held = awaitStableScreenshot(listOf(region))
            captureSyntheticScreenshot("compound-dock-split-crossing", settleMs = 0)
            assertTrue(hasSelectedSemanticsOnLabelOrParent("Home"))
            inject(MotionEvent.ACTION_CANCEL, split)
            instrumentation.runOnMainSync { showDock.value = false }
            raw = awaitStableScreenshot(listOf(region))
            captureSyntheticScreenshot("compound-dock-split-raw", settleMs = 0)

            fun redMinusBlue(bitmap: android.graphics.Bitmap, x: Int): Int {
                val samples = (-2..2).flatMap { dx -> (-2..2).map { dy ->
                    val c = bitmap.getPixel(x + dx, y.toInt() + dy)
                    android.graphics.Color.red(c) - android.graphics.Color.blue(c)
                } }.sorted()
                return samples[samples.size / 2]
            }
            val left = ((home.centerX() + movies.centerX()) / 2)
            val right = ((shows.centerX() + search.centerX()) / 2)
            assertTrue(redMinusBlue(checkNotNull(raw), left) > 80)
            assertTrue(redMinusBlue(checkNotNull(raw), right) < -80)
            assertTrue("The actual lower material retains warm local chroma",
                redMinusBlue(checkNotNull(rest), left) > 20)
            assertTrue("The actual lower material retains cool local chroma",
                redMinusBlue(checkNotNull(rest), right) < -20)
            val leftOfSplit = split.toInt() - 10
            val rightOfSplit = split.toInt() + 10
            val heldLeft = redMinusBlue(checkNotNull(held), leftOfSplit)
            val heldRight = redMinusBlue(checkNotNull(held), rightOfSplit)
            android.util.Log.i("CinemaUiTest", "compoundDock heldLeft=$heldLeft heldRight=$heldRight split=$split y=$y")
            assertTrue("Held lens samples warm and cool regions separately across the artwork boundary; left=$heldLeft right=$heldRight",
                heldLeft > 10 && heldRight < -10)
        } finally {
            listOfNotNull(rest, held, raw).forEach(android.graphics.Bitmap::recycle)
            instrumentation.runOnMainSync { activity.finish() }
        }
    }

    @Test(timeout = 20_000)
    fun glassDockTracksContactThroughVerticalPullWithoutChangingDestination() {
        val activity = launch()
        var downTime = SystemClock.uptimeMillis()
        var resting: android.graphics.Bitmap? = null
        var stationary: android.graphics.Bitmap? = null
        var held: android.graphics.Bitmap? = null
        var settled: android.graphics.Bitmap? = null
        var cancelledHeld: android.graphics.Bitmap? = null
        var cancelledSettled: android.graphics.Bitmap? = null
        try {
            instrumentation.runOnMainSync {
                activity.setContent {
                    DeterministicGlassTestTheme {
                        CompositionLocalProvider(
                            LocalLiquidGlassEnabled provides true,
                            LocalAppBackdrop provides emptyBackdrop(),
                        ) {
                            Box(
                                Modifier.fillMaxSize().background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFF0B1722), Color(0xFF657E91), Color(0xFFE2A04A)),
                                    ),
                                ),
                                contentAlignment = Alignment.Center,
                            ) {
                                PlayerGlassDock(selected = 0, onSelected = {}, modifier = Modifier.fillMaxWidth())
                            }
                        }
                    }
                }
            }
            val home = text("Home")
            val homeBounds = Rect().also(home::getBoundsInScreen)
            val searchBounds = Rect().also(text("Search")::getBoundsInScreen)
            val bounds = Rect(
                homeBounds.left - 24,
                minOf(homeBounds.top, searchBounds.top) - 24,
                searchBounds.right + 24,
                maxOf(homeBounds.bottom, searchBounds.bottom) + 24,
            )
            val x = homeBounds.exactCenterX()
            val y = homeBounds.exactCenterY()
            resting = awaitStableScreenshot(listOf(bounds))

            fun inject(action: Int, px: Float, py: Float) {
                val event = MotionEvent.obtain(downTime, SystemClock.uptimeMillis(), action, px, py, 0)
                try {
                    assertTrue("Synthetic pointer event should reach the dock", automation.injectInputEvent(event, true))
                } finally {
                    event.recycle()
                }
            }
            inject(MotionEvent.ACTION_DOWN, x, y)
            stationary = awaitStableScreenshot(listOf(bounds))
            inject(MotionEvent.ACTION_MOVE, x + 20f, y - 26f)
            held = awaitStableScreenshot(listOf(bounds))
            assertTrue("Vertical dock pull keeps Home as the only committed destination", hasSelectedSemanticsOnLabelOrParent("Home"))
            inject(MotionEvent.ACTION_UP, x + 20f, y - 26f)
            settled = awaitStableScreenshot(listOf(bounds))

            // A framework cancellation must settle the exact same lens without committing
            // navigation or leaving the contact illumination attached to an absent finger.
            downTime = SystemClock.uptimeMillis()
            inject(MotionEvent.ACTION_DOWN, x, y)
            awaitStableScreenshot(listOf(bounds)).also { it.recycle() }
            inject(MotionEvent.ACTION_MOVE, x - 20f, y - 30f)
            cancelledHeld = awaitStableScreenshot(listOf(bounds))
            inject(MotionEvent.ACTION_CANCEL, x - 20f, y - 30f)
            cancelledSettled = awaitStableScreenshot(listOf(bounds))
            assertTrue("Pointer cancellation preserves the single committed Home destination", hasSelectedSemanticsOnLabelOrParent("Home"))

            var changedWhileHeld = 0
            var changedWithFingerMove = 0
            var returnedAfterRelease = 0
            var returnedAfterCancel = 0
            val left = (bounds.left - 18).coerceAtLeast(0)
            val right = (bounds.right + 18).coerceAtMost(held!!.width)
            val top = (bounds.top - 18).coerceAtLeast(0)
            val bottom = (bounds.bottom + 18).coerceAtMost(held!!.height)
            for (py in top until bottom) for (px in left until right) {
                val a = resting!!.getPixel(px, py)
                val s = stationary!!.getPixel(px, py)
                val b = held!!.getPixel(px, py)
                val c = settled!!.getPixel(px, py)
                val cancelBefore = cancelledHeld!!.getPixel(px, py)
                val cancelAfter = cancelledSettled!!.getPixel(px, py)
                if (android.graphics.Color.red(a) != android.graphics.Color.red(s) ||
                    android.graphics.Color.green(a) != android.graphics.Color.green(s) ||
                    android.graphics.Color.blue(a) != android.graphics.Color.blue(s)
                ) changedWhileHeld++
                if (android.graphics.Color.red(s) != android.graphics.Color.red(b) ||
                    android.graphics.Color.green(s) != android.graphics.Color.green(b) ||
                    android.graphics.Color.blue(s) != android.graphics.Color.blue(b)
                ) changedWithFingerMove++
                if (kotlin.math.abs(android.graphics.Color.red(b) - android.graphics.Color.red(c)) > 8 ||
                    kotlin.math.abs(android.graphics.Color.green(b) - android.graphics.Color.green(c)) > 8 ||
                    kotlin.math.abs(android.graphics.Color.blue(b) - android.graphics.Color.blue(c)) > 8
                ) returnedAfterRelease++
                if (kotlin.math.abs(android.graphics.Color.red(cancelBefore) - android.graphics.Color.red(cancelAfter)) > 8 ||
                    kotlin.math.abs(android.graphics.Color.green(cancelBefore) - android.graphics.Color.green(cancelAfter)) > 8 ||
                    kotlin.math.abs(android.graphics.Color.blue(cancelBefore) - android.graphics.Color.blue(cancelAfter)) > 8
                ) returnedAfterCancel++
            }
            assertTrue("Engagement visibly alters the lens; changed=$changedWhileHeld", changedWhileHeld >= 8)
            assertTrue("Diagonal movement updates the engaged lens; changed=$changedWithFingerMove", changedWithFingerMove >= 4)
            assertTrue("The moved contact light and lifted geometry settle after release; changed=$returnedAfterRelease", returnedAfterRelease >= 8)
            assertTrue("Cancelling the pointer settles the contact light and lifted geometry; changed=$returnedAfterCancel", returnedAfterCancel >= 8)
        } finally {
            resting?.recycle()
            stationary?.recycle()
            held?.recycle()
            settled?.recycle()
            cancelledHeld?.recycle()
            cancelledSettled?.recycle()
            instrumentation.runOnMainSync { activity.finish() }
        }
    }

    @Test(timeout = 30_000)
    fun decodedHeroPersistsAcrossDestinationWhileArtworkIsUnresolved() {
        val activity = launch()
        val file = java.io.File(context.cacheDir, "synthetic-hero-handoff-${java.util.UUID.randomUUID()}.png")
        val bitmap = android.graphics.Bitmap.createBitmap(120, 180, android.graphics.Bitmap.Config.ARGB_8888)
        bitmap.eraseColor(android.graphics.Color.rgb(220, 22, 30))
        try {
            file.outputStream().use { assertTrue(bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it)) }
            bitmap.recycle()
            val uri = android.net.Uri.fromFile(file)
            val title = LocalCatalogue.build(listOf(
                DiscoveredLocalMedia("hero-fixture", "Hero Fixture 2024.mp4", LocalMediaKind.VIDEO),
            )).single()
            val source = mutableStateOf(true)
            val resolved = java.util.concurrent.atomic.AtomicBoolean(false)
            val continuity = com.mangoloads.player.ui.cinema.HeroArtworkContinuity()
            instrumentation.runOnMainSync {
                activity.setContent {
                    DeterministicGlassTestTheme {
                        CompositionLocalProvider(
                            com.mangoloads.player.ui.cinema.LocalHeroArtworkContinuity provides continuity,
                        ) {
                            Box(Modifier.fillMaxSize()) {
                                if (source.value) {
                                    com.mangoloads.player.ui.cinema.CinemaHeroArtwork(title, listOf(uri), null,
                                        onResolved = { if (it == uri) resolved.set(true) })
                                } else {
                                    com.mangoloads.player.ui.cinema.CinemaHeroArtwork(title, null, null, onResolved = {})
                                }
                            }
                        }
                    }
                }
            }
            fun redAtCenter(): Boolean {
                val shot = automation.takeScreenshot() ?: return false
                return try {
                    val color = shot.getPixel(shot.width / 2, shot.height / 2)
                    android.graphics.Color.red(color) > 170 && android.graphics.Color.green(color) < 70
                } finally { shot.recycle() }
            }
            assertTrue("Source artwork actually decoded", awaitCondition(8_000) { resolved.get() && redAtCenter() })
            instrumentation.runOnMainSync { source.value = false }
            instrumentation.waitForIdleSync()
            assertTrue("Destination retains the decoded painter while its artwork is unresolved",
                awaitCondition(5_000) { redAtCenter() })
            captureSyntheticScreenshot("hero-handoff-decoded-retained", settleMs = 0)
        } finally {
            if (!bitmap.isRecycled) bitmap.recycle()
            instrumentation.runOnMainSync { activity.finish() }
            file.delete()
        }
    }

    @Test(timeout = 25_000)
    fun glassDockPreviewTintFollowsLensWhileNavigationRemainsCommitted() {
        val activity = launch()
        var resting: android.graphics.Bitmap? = null
        var moving: android.graphics.Bitmap? = null
        var cancelled: android.graphics.Bitmap? = null
        try {
            instrumentation.runOnMainSync {
                activity.setContent {
                    DeterministicGlassTestTheme {
                        CompositionLocalProvider(
                            LocalLiquidGlassEnabled provides true,
                            LocalAppBackdrop provides emptyBackdrop(),
                        ) {
                            Box(Modifier.fillMaxSize().background(Color(0xFF17212B)), contentAlignment = Alignment.Center) {
                                PlayerGlassDock(selected = 0, onSelected = {}, collapseProgress = { 0f }, modifier = Modifier.fillMaxWidth())
                            }
                        }
                    }
                }
            }
            val home = Rect().also(text("Home")::getBoundsInScreen)
            val movies = Rect().also(text("Movies")::getBoundsInScreen)
            assertTrue("Home glyph bounds are visible", isInsideVisibleAppBounds(text("Home")))
            assertTrue("Movies glyph bounds are visible", isInsideVisibleAppBounds(text("Movies")))
            val dockRegions = listOf(home, movies)
            resting = awaitStableScreenshot(dockRegions)
            val downTime = SystemClock.uptimeMillis()
            fun inject(action: Int, x: Float, y: Float) {
                val event = MotionEvent.obtain(downTime, SystemClock.uptimeMillis(), action, x, y, 0).apply {
                    source = android.view.InputDevice.SOURCE_TOUCHSCREEN
                }
                try {
                    assertTrue("Synthetic pointer event should reach the dock", automation.injectInputEvent(event, true))
                } finally {
                    event.recycle()
                }
            }
            inject(MotionEvent.ACTION_DOWN, home.exactCenterX(), home.exactCenterY())
            val partialX = home.exactCenterX() + (movies.exactCenterX() - home.exactCenterX()) * .40f
            inject(MotionEvent.ACTION_MOVE, partialX, home.exactCenterY())
            SystemClock.sleep(50)
            inject(MotionEvent.ACTION_MOVE, movies.exactCenterX(), movies.exactCenterY())
            SystemClock.sleep(750) // Let the donor spring reach the held pointer.
            moving = awaitStableScreenshot(dockRegions)
            captureSyntheticScreenshot("dock-transient-selection-tint", settleMs = 0)
            assertTrue("A moving tint is only a visual preview; Home remains the committed destination",
                hasSelectedSemanticsOnLabelOrParent("Home"))

            fun cyanSignal(bitmap: android.graphics.Bitmap, bounds: Rect): Long {
                var signal = 0L
                for (y in bounds.top.coerceAtLeast(0) until bounds.bottom.coerceAtMost(bitmap.height)) {
                    for (x in bounds.left.coerceAtLeast(0) until bounds.right.coerceAtMost(bitmap.width)) {
                        val color = bitmap.getPixel(x, y)
                        val red = android.graphics.Color.red(color)
                        val green = android.graphics.Color.green(color)
                        val blue = android.graphics.Color.blue(color)
                        signal += minOf(green - red, blue - red).minus(24).coerceAtLeast(0)
                    }
                }
                return signal
            }
            val homeBefore = cyanSignal(checkNotNull(resting), home)
            val homeDuring = cyanSignal(moving!!, home)
            val moviesBefore = cyanSignal(checkNotNull(resting), movies)
            val moviesDuring = cyanSignal(moving!!, movies)
            assertTrue("Selected Home is tinted at rest; signal=$homeBefore", homeBefore > 100)
            assertTrue(
                "Home foreground tint leaves with the stable lens; before=$homeBefore during=$homeDuring, " +
                    "pointerStart=${home.exactCenterX()},${home.exactCenterY()} " +
                    "pointerEnd=${movies.exactCenterX()},${movies.exactCenterY()}",
                homeDuring < homeBefore / 2,
            )
            assertTrue("Movies acquires tint under the stable lens; before=$moviesBefore during=$moviesDuring",
                moviesDuring > moviesBefore + 100)
            inject(MotionEvent.ACTION_CANCEL, movies.exactCenterX(), movies.exactCenterY())
            cancelled = awaitStableScreenshot(dockRegions)
            val homeAfterCancel = cyanSignal(checkNotNull(cancelled), home)
            assertTrue("Cancel returns Home tint without committing Movies; before=$homeBefore after=$homeAfterCancel",
                hasSelectedSemanticsOnLabelOrParent("Home") && homeAfterCancel > homeBefore / 2)
        } finally {
            listOfNotNull(resting, moving, cancelled).forEach(android.graphics.Bitmap::recycle)
            instrumentation.runOnMainSync { activity.finish() }
        }
    }

    @Test(timeout = 35_000)
    fun dockDiagonalReversalCancellationAndInterruptedRecoveryCommitOnlyOnRelease() {
        val activity = launch()
        val selected = mutableIntStateOf(0)
        val commits = AtomicInteger()
        var downTime = SystemClock.uptimeMillis()
        try {
            enableAutomationViewIds()
            instrumentation.runOnMainSync {
                activity.setContent {
                    DeterministicGlassTestTheme {
                        val backdrop = rememberLayerBackdrop()
                        CompositionLocalProvider(
                            LocalLiquidGlassEnabled provides true,
                            LocalAppBackdrop provides backdrop,
                        ) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Box(Modifier.matchParentSize().layerBackdrop(backdrop).background(
                                    Brush.linearGradient(listOf(Color(0xFF16222B), Color(0xFF465966), Color(0xFF18334A)))
                                ))
                                PlayerGlassDock(selected = selected.intValue, onSelected = {
                                    commits.incrementAndGet()
                                    selected.intValue = it
                                }, modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp))
                            }
                        }
                    }
                }
            }
            fun bounds(index: Int) = Rect().also(awaitNode {
                it.viewIdResourceName == dockTabId(index) && it.isVisibleToUser
            }::getBoundsInScreen)
            val home = bounds(0)
            val movies = bounds(1)
            val shows = bounds(2)
            val regions = listOf(home, movies, shows)
            assertTrue(awaitCondition(5_000) { hasCommittedDockSelection(0) })
            fun inject(action: Int, x: Float, y: Float) {
                if (action == MotionEvent.ACTION_DOWN) downTime = SystemClock.uptimeMillis()
                val event = MotionEvent.obtain(downTime, SystemClock.uptimeMillis(), action, x, y, 0)
                try {
                    assertTrue("Pointer event reaches the real dock", automation.injectInputEvent(event, true))
                } finally {
                    event.recycle()
                }
            }
            fun uncommitted() {
                assertEquals("An uncompleted gesture never calls navigation", 0, commits.get())
                assertTrue("Home remains the single committed destination", hasCommittedDockSelection(0))
            }
            inject(MotionEvent.ACTION_DOWN, home.exactCenterX(), home.exactCenterY())
            inject(MotionEvent.ACTION_MOVE, shows.exactCenterX(), shows.exactCenterY() - 25f)
            awaitStableScreenshot(regions).recycle()
            captureSyntheticScreenshot("dock-diagonal-preview", settleMs = 0)
            uncommitted()
            inject(MotionEvent.ACTION_MOVE, movies.exactCenterX(), movies.exactCenterY() + 18f)
            awaitStableScreenshot(regions).recycle()
            captureSyntheticScreenshot("dock-reversal-preview", settleMs = 0)
            uncommitted()
            inject(MotionEvent.ACTION_CANCEL, movies.exactCenterX(), movies.exactCenterY() + 18f)
            // Re-enter while the previous spring is still recovering, then cancel
            // an endpoint pull. The preview may move but cannot change the route.
            inject(MotionEvent.ACTION_DOWN, home.exactCenterX(), home.exactCenterY())
            inject(MotionEvent.ACTION_MOVE, home.exactCenterX() - 30f, home.exactCenterY() - 18f)
            awaitStableScreenshot(regions).recycle()
            captureSyntheticScreenshot("dock-interrupted-endpoint-pull", settleMs = 0)
            uncommitted()
            inject(MotionEvent.ACTION_CANCEL, home.exactCenterX() - 30f, home.exactCenterY() - 18f)
            awaitStableScreenshot(regions).recycle()
            uncommitted()
            inject(MotionEvent.ACTION_DOWN, home.exactCenterX(), home.exactCenterY())
            inject(MotionEvent.ACTION_MOVE, movies.exactCenterX(), movies.exactCenterY())
            uncommitted()
            inject(MotionEvent.ACTION_UP, movies.exactCenterX(), movies.exactCenterY())
            assertTrue("Release commits Movies exactly once", awaitCondition(5_000) {
                commits.get() == 1 && hasCommittedDockSelection(1)
            })
            awaitStableScreenshot(regions).recycle()
            assertEquals("Recovery cannot commit again", 1, commits.get())
            captureSyntheticScreenshot("dock-committed-after-recovery", settleMs = 0)
        } finally {
            instrumentation.runOnMainSync { activity.finish() }
        }
    }

    @Test(timeout = 30_000)
    fun dockMotionOptOutAndSolidFallbackRetainAccessibleNavigation() {
        val activity = launch()
        val selected = mutableIntStateOf(0)
        val mode = mutableIntStateOf(0)
        val commits = AtomicInteger()
        try {
            enableAutomationViewIds()
            instrumentation.runOnMainSync {
                activity.setContent {
                    DeterministicGlassTestTheme {
                        val source = rememberLayerBackdrop()
                        val appearance = com.mangoloads.player.ui.glass.PlayerAppearance(glassMotion = mode.intValue != 1)
                        CompositionLocalProvider(
                            LocalLiquidGlassEnabled provides (mode.intValue != 3),
                            LocalAppBackdrop provides source,
                            com.mangoloads.player.ui.glass.LocalPlayerAppearance provides appearance,
                            com.mangoloads.player.ui.glass.LocalGlassIndicator provides appearance.indicator,
                            com.mangoloads.player.ui.glass.LocalReduceMotion provides (mode.intValue == 0),
                            com.mangoloads.player.ui.glass.LocalReduceDynamicBlur provides (mode.intValue == 2),
                        ) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Box(Modifier.matchParentSize().layerBackdrop(source).background(Color.Black))
                                PlayerGlassDock(selected = selected.intValue, onSelected = {
                                    commits.incrementAndGet()
                                    selected.intValue = it
                                }, modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp))
                            }
                        }
                    }
                }
            }
            for (setting in 0..3) {
                instrumentation.runOnMainSync { mode.intValue = setting; selected.intValue = 0 }
                assertTrue("Fallback mode $setting exposes the committed destination",
                    awaitCondition(5_000) { hasCommittedDockSelection(0) && visibleDockTabs().size == 4 })
                val home = Rect().also(awaitNode {
                    it.viewIdResourceName == dockTabId(0) && it.isVisibleToUser
                }::getBoundsInScreen)
                val region = Rect(home.left - 10, home.top - 15, home.right + 10, home.bottom + 15)
                val rest = awaitStableScreenshot(listOf(region))
                try {
                    if (setting <= 1) {
                        val down = SystemClock.uptimeMillis()
                        fun send(action: Int) {
                            val event = MotionEvent.obtain(down, SystemClock.uptimeMillis(), action,
                                home.exactCenterX(), home.exactCenterY(), 0)
                            try { assertTrue(automation.injectInputEvent(event, true)) } finally { event.recycle() }
                        }
                        captureSyntheticScreenshot("dock-motion-opt-out-$setting-rest", settleMs = 0)
                        send(MotionEvent.ACTION_DOWN)
                        val held = awaitStableScreenshot(listOf(region))
                        try {
                            captureSyntheticScreenshot("dock-motion-opt-out-$setting-held", settleMs = 0)
                            // The ordinary Material indication remains enabled in
                            // reduced motion and is clipped to the selectable tab.
                            // Test the region where an optical lift would overhang
                            // the tab, independently of normal press feedback.
                            var changedOutside = 0
                            var testedOutside = 0
                            for (py in region.top until region.bottom) for (px in region.left until region.right) {
                                if (home.contains(px, py)) continue
                                testedOutside++
                                val before = rest.getPixel(px, py)
                                val during = held.getPixel(px, py)
                                if (kotlin.math.abs(android.graphics.Color.red(before) - android.graphics.Color.red(during)) > 8 ||
                                    kotlin.math.abs(android.graphics.Color.green(before) - android.graphics.Color.green(during)) > 8 ||
                                    kotlin.math.abs(android.graphics.Color.blue(before) - android.graphics.Color.blue(during)) > 8
                                ) changedOutside++
                            }
                            assertTrue("Motion opt-out must not lift or illuminate outside the stable tab; mode=$setting changed=$changedOutside of $testedOutside",
                                testedOutside > 0 && changedOutside <= maxOf(4, testedOutside / 100))
                        } finally {
                            held.recycle()
                            send(MotionEvent.ACTION_CANCEL)
                        }
                    }
                    captureSyntheticScreenshot("dock-fallback-mode-$setting", settleMs = 0)
                    clickDockTab(1)
                    assertTrue("Mode $setting permits one navigation action", awaitCondition(5_000) {
                        commits.get() == setting + 1 && hasCommittedDockSelection(1)
                    })
                } finally {
                    rest.recycle()
                }
            }
        } finally {
            instrumentation.runOnMainSync { activity.finish() }
        }
    }

    private fun find(predicate: (AccessibilityNodeInfo) -> Boolean): AccessibilityNodeInfo? {
        if (android.os.Build.VERSION.SDK_INT >= 34) automation.clearCache()
        fun visit(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
            if (predicate(node)) return node
            for (i in 0 until node.childCount) {
                val child = node.getChild(i) ?: continue
                visit(child)?.let { return it }
            }
            return null
        }
        return automation.rootInActiveWindow?.let(::visit)
    }

    private fun findAll(predicate: (AccessibilityNodeInfo) -> Boolean): List<AccessibilityNodeInfo> {
        if (android.os.Build.VERSION.SDK_INT >= 34) automation.clearCache()
        val matches = mutableListOf<AccessibilityNodeInfo>()
        fun visit(node: AccessibilityNodeInfo) {
            if (predicate(node)) matches += node
            for (index in 0 until node.childCount) {
                node.getChild(index)?.let(::visit)
            }
        }
        automation.rootInActiveWindow?.let(::visit)
        return matches
    }

    private fun awaitCondition(timeoutMs: Long, predicate: () -> Boolean): Boolean {
        val deadline = SystemClock.uptimeMillis() + timeoutMs
        while (SystemClock.uptimeMillis() < deadline) {
            if (predicate()) return true
            SystemClock.sleep(50)
        }
        return predicate()
    }

    /** Wait for rendered geometry to stop changing instead of guessing a spring duration. */
    private fun awaitStableScreenshot(regions: List<Rect>, timeoutMs: Long = 6_000): android.graphics.Bitmap {
        val deadline = SystemClock.uptimeMillis() + timeoutMs
        var previous: Long? = null
        var stableSamples = 0
        var latest: android.graphics.Bitmap? = null
        while (SystemClock.uptimeMillis() < deadline) {
            val bitmap = checkNotNull(automation.takeScreenshot()) { "Screenshot capture returned no frame" }
            var signature = -3750763034362895579L
            for (region in regions) {
                val left = region.left.coerceIn(0, bitmap.width)
                val right = region.right.coerceIn(left, bitmap.width)
                val top = region.top.coerceIn(0, bitmap.height)
                val bottom = region.bottom.coerceIn(top, bitmap.height)
                for (y in top until bottom step 2) for (x in left until right step 2) {
                    signature = (signature xor bitmap.getPixel(x, y).toLong()) * 1099511628211L
                }
            }
            latest?.recycle()
            latest = bitmap
            if (signature == previous) stableSamples++ else stableSamples = 0
            if (stableSamples >= 2) return checkNotNull(latest)
            previous = signature
            SystemClock.sleep(40)
        }
        latest?.recycle()
        error("Rendered dock did not stabilize within ${timeoutMs}ms; ${activeWindowSummary()}")
    }

    private fun awaitNode(predicate: (AccessibilityNodeInfo) -> Boolean): AccessibilityNodeInfo {
        val deadline = SystemClock.uptimeMillis() + 10_000
        while (SystemClock.uptimeMillis() < deadline) {
            find(predicate)?.let { return it }
            SystemClock.sleep(100)
        }
        error("Synthetic interface node did not appear; active window: ${activeWindowSummary()}")
    }

    /**
     * Include a short synthetic accessibility snapshot on failure so a missing label can be
     * distinguished from a window/lifecycle problem in CI without uploading user media.
     */
    private fun activeWindowSummary(): String {
        val root = automation.rootInActiveWindow ?: return "none"
        val entries = mutableListOf<String>()
        fun visit(node: AccessibilityNodeInfo, depth: Int) {
            if (entries.size >= 60 || depth > 14) return
            val label = node.text?.toString()?.take(80)
            val description = node.contentDescription?.toString()?.take(80)
            val pane = node.paneTitle?.toString()?.take(80)
            if (!label.isNullOrBlank() || !description.isNullOrBlank() || !pane.isNullOrBlank() || node.isScrollable ||
                node.isClickable || node.viewIdResourceName != null || node.stateDescription != null) {
                val bounds = Rect().also(node::getBoundsInScreen)
                entries += "${node.className}[text=$label, description=$description, pane=$pane, id=${node.viewIdResourceName}, clickable=${node.isClickable}, visible=${node.isVisibleToUser}, bounds=$bounds, selected=${node.isSelected}, checkable=${node.isCheckable}, checked=${node.isChecked}, state=${node.stateDescription}, scrollable=${node.isScrollable}]"
            }
            for (index in 0 until node.childCount) {
                val child = node.getChild(index) ?: continue
                visit(child, depth + 1)
                if (entries.size >= 60) break
            }
        }
        visit(root, 0)
        return "package=${root.packageName}, class=${root.className}, labels=${entries.joinToString(limit = 60)}"
    }

    private fun isInsideVisibleAppBounds(node: AccessibilityNodeInfo): Boolean {
        val bounds = Rect()
        node.getBoundsInScreen(bounds)
        val screen = activeScreenBounds()
        val safeBottom = screen.bottom - maxOf(24, screen.height() / 20)
        return bounds.width() > 0 && bounds.height() > 0 && bounds.top >= screen.top && bounds.bottom <= safeBottom
    }

    /** Accessibility bounds and DisplayMetrics used different scales in CI; stay in one coordinate space. */
    private fun activeScreenBounds(): Rect = Rect().also { bounds ->
        automation.rootInActiveWindow?.getBoundsInScreen(bounds)
    }

    private fun text(value: String) = awaitNode {
        it.text?.toString() == value || it.contentDescription?.toString() == value
    }
    private fun titleCard(value: String) = awaitNode {
        it.contentDescription?.toString()?.startsWith("$value,") == true
    }
    private fun clickTitleCard(value: String) = click(titleCard(value))

    private fun tapPosterForCapture(bounds: Rect) {
        assertFalse("A visible route target has actual touch bounds", bounds.isEmpty)
        val down = SystemClock.uptimeMillis()
        for (action in intArrayOf(MotionEvent.ACTION_DOWN, MotionEvent.ACTION_UP)) {
            val event = MotionEvent.obtain(down, SystemClock.uptimeMillis(), action,
                bounds.exactCenterX(), bounds.exactCenterY(), 0)
            event.source = android.view.InputDevice.SOURCE_TOUCHSCREEN
            try { assertTrue("The route tap must reach the actual Android window", automation.injectInputEvent(event, true)) }
            finally { event.recycle() }
        }
    }

    /** Capture actual compositor frames from the touch through the route settling. */
    private fun capturePosterTransition(direction: String, action: () -> Unit) {
        val frames = ArrayList<Pair<Long, android.graphics.Bitmap>>(12)
        val started = SystemClock.uptimeMillis()
        try {
            action()
            var lastElapsed = -60L
            for (index in 0 until 12) {
                val waitMs = lastElapsed + 54L - (SystemClock.uptimeMillis() - started)
                if (waitMs > 0) SystemClock.sleep(waitMs)
                val elapsed = SystemClock.uptimeMillis() - started
                val screenshot = checkNotNull(automation.takeScreenshot()) { "No compositor frame for $direction at $elapsed ms" }
                val frame = if (screenshot.width <= 480) screenshot else {
                    val scaled = android.graphics.Bitmap.createScaledBitmap(
                        screenshot, 480, (screenshot.height * 480L / screenshot.width).toInt(), true,
                    )
                    screenshot.recycle()
                    scaled
                }
                frames += elapsed to frame
                lastElapsed = elapsed
            }
            for ((index, sample) in frames.withIndex()) {
                val (elapsed, frame) = sample
                val name = "navigation-poster-${direction}-${index.toString().padStart(2, '0')}-${elapsed}ms.png"
                PlatformTestStorageRegistry.getInstance().openOutputFile(name).use {
                    assertTrue("Persist the real motion frame $name", frame.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it))
                }
            }
        } finally { frames.forEach { it.second.recycle() } }
    }

    private fun captureSyntheticScreenshot(name: String, settleMs: Long = 350) {
        SystemClock.sleep(settleMs)
        fun shell(command: String) {
            ParcelFileDescriptor.AutoCloseInputStream(automation.executeShellCommand(command)).use { it.readBytes() }
        }
        shell("mkdir -p /sdcard/Download/player-preview-screens")
        shell("screencap -p /sdcard/Download/player-preview-screens/$name.png")
    }

    private fun dockTabId(index: Int) = "player-dock-tab-$index"

    // Compose intentionally removes ACTION_CLICK from an already-selected Role.Tab.
    // Inspect selection independently of clickability; only the action lookup below
    // requires a clickable node.
    private fun visibleDockTabs(): List<AccessibilityNodeInfo> {
        // Compose virtual nodes can retain the previous selected state in the
        // accessibility interaction cache after a route change.
        if (android.os.Build.VERSION.SDK_INT >= 34) automation.clearCache()
        return findAll {
            it.viewIdResourceName?.startsWith("player-dock-tab-") == true && it.isVisibleToUser
        }
    }

    private fun hasCommittedDockSelection(index: Int): Boolean {
        val selectedState = context.getString(com.mangoloads.player.R.string.nav_item_selected)
        val selectedTabs = visibleDockTabs().filter {
            val description = it.stateDescription?.toString()
            if (description != null) description == selectedState else it.isSelected
        }
        return selectedTabs.size == 1 && selectedTabs.single().viewIdResourceName == dockTabId(index)
    }

    private fun clickDockTab(index: Int) {
        fun target(): AccessibilityNodeInfo? {
            if (android.os.Build.VERSION.SDK_INT >= 34) automation.clearCache()
            val screen = activeScreenBounds()
            return findAll { it.viewIdResourceName == dockTabId(index) && it.isEnabled }
                .filter { node -> Rect().also(node::getBoundsInScreen).let { !it.isEmpty && Rect.intersects(it, screen) } }
                .maxByOrNull { node -> Rect().also(node::getBoundsInScreen).let { it.width().toLong() * it.height() } }
        }
        var node: AccessibilityNodeInfo? = null
        assertTrue("Dock target $index has rendered bounds", awaitCondition(12_000) {
            node = target()
            node != null
        })
        val action = checkNotNull(node)
        val bounds = Rect().also(action::getBoundsInScreen)
        if (hasCommittedDockSelection(index)) {
            tapPosterForCapture(bounds)
            return
        }
        if (action.isClickable) action.performAction(AccessibilityNodeInfo.ACTION_CLICK)
        fun committed(): Boolean = hasCommittedDockSelection(index) ||
            (index == 3 && find { it.viewIdResourceName == "cinema-catalogue-SEARCH" } != null)
        if (!awaitCondition(2_500) { committed() }) {
            val fresh = checkNotNull(target()) { "Dock target $index disappeared before touch" }
            tapPosterForCapture(Rect().also(fresh::getBoundsInScreen))
        }
        assertTrue("Dock tab $index commits selection; ${activeWindowSummary()}",
            awaitCondition(8_000) { committed() })
    }

    private fun dismissKeyboard(activity: PreviewTestActivity) {
        // All callers have just entered the autofocus Search field. A focused
        // EditText or populated results do not guarantee the pending IME show
        // has completed. Observe actual stable visible insets before hiding;
        // otherwise Android may cancel the hide and finish the earlier show.
        var previousBottom = -1
        var shownSamples = 0
        assertTrue("The Search keyboard has visibly settled before dismissal", awaitCondition(8_000) {
            var bottom = 0
            instrumentation.runOnMainSync {
                val insets = ViewCompat.getRootWindowInsets(activity.window.decorView)
                if (insets?.isVisible(WindowInsetsCompat.Type.ime()) == true) {
                    bottom = insets.getInsets(WindowInsetsCompat.Type.ime()).bottom
                }
            }
            shownSamples = if (bottom > 0 && bottom == previousBottom) shownSamples + 1 else 0
            previousBottom = bottom
            shownSamples >= 3
        })
        // Hide the IME without changing navigation. The platform can report
        // hidden before Compose has drawn the dock, so observe both.
        instrumentation.runOnMainSync {
            WindowInsetsControllerCompat(activity.window, activity.window.decorView)
                .hide(WindowInsetsCompat.Type.ime())
            val input = activity.getSystemService(android.content.Context.INPUT_METHOD_SERVICE)
                as android.view.inputmethod.InputMethodManager
            input.hideSoftInputFromWindow(activity.window.decorView.windowToken, 0)
        }
        var hiddenSamples = 0
        assertTrue("The Search IME closes and the dock is rendered again", awaitCondition(12_000) {
            var imeHidden = false
            instrumentation.runOnMainSync {
                val insets = ViewCompat.getRootWindowInsets(activity.window.decorView)
                imeHidden = insets?.isVisible(WindowInsetsCompat.Type.ime()) == false &&
                    insets.getInsets(WindowInsetsCompat.Type.ime()).bottom == 0
            }
            val dockReady = hasCommittedDockSelection(3)
            hiddenSamples = if (imeHidden && dockReady) hiddenSamples + 1 else 0
            hiddenSamples >= 4
        })
    }

    private fun hasSelectedSemanticsOnLabelOrParent(value: String): Boolean {
        var selected = false
        val selectedState = context.getString(com.mangoloads.player.R.string.nav_item_selected)
        fun visit(node: AccessibilityNodeInfo) {
            if (node.text?.toString() == value || node.contentDescription?.toString() == value) {
                var ancestor: AccessibilityNodeInfo? = node
                repeat(8) {
                    if (ancestor?.isSelected == true || ancestor?.stateDescription?.toString() == selectedState) selected = true
                    ancestor = ancestor?.parent
                }
            }
            for (index in 0 until node.childCount) node.getChild(index)?.let(::visit)
        }
        automation.rootInActiveWindow?.let(::visit)
        return selected
    }

    private fun click(node: AccessibilityNodeInfo) {
        val label = node.text?.toString()
        val description = node.contentDescription?.toString()
        val deadline = SystemClock.uptimeMillis() + 3_000
        while (SystemClock.uptimeMillis() < deadline) {
            val fresh = if (label != null || description != null) {
                find { (label == null || it.text?.toString() == label) &&
                    (description == null || it.contentDescription?.toString() == description) &&
                    it.isVisibleToUser && it.isEnabled } ?: node
            } else node
            var target: AccessibilityNodeInfo? = fresh
            while (target != null && !target.isClickable) target = target.parent
            if (target?.performAction(AccessibilityNodeInfo.ACTION_CLICK) == true) return
            // A virtual text node can lose its parent during a Compose transition.
            val bounds = Rect().also(fresh::getBoundsInScreen)
            if (fresh.isVisibleToUser && fresh.isEnabled && !bounds.isEmpty && isInsideVisibleAppBounds(fresh)) {
                tapPosterForCapture(bounds)
                return
            }
            SystemClock.sleep(50)
        }
        error("No accessible action for $label / $description; ${activeWindowSummary()}")
    }

    private fun clickLastClickableLabel(label: String) {
        val deadline = SystemClock.uptimeMillis() + 3_000
        while (SystemClock.uptimeMillis() < deadline) {
            var target: AccessibilityNodeInfo? = null
            fun visit(node: AccessibilityNodeInfo) {
                if (node.text?.toString() == label || node.contentDescription?.toString() == label) {
                    var clickable: AccessibilityNodeInfo? = node
                    while (clickable != null && !clickable.isClickable) clickable = clickable.parent
                    if (clickable != null) target = clickable
                }
                for (index in 0 until node.childCount) node.getChild(index)?.let(::visit)
            }
            automation.rootInActiveWindow?.let(::visit)
            if (target?.performAction(AccessibilityNodeInfo.ACTION_CLICK) == true) return
            SystemClock.sleep(50)
        }
        error("No clickable navigation item for $label; ${activeWindowSummary()}")
    }

    private fun visibleGlassSetting(): AccessibilityNodeInfo {
        val headingLabel = context.getString(com.mangoloads.player.R.string.catalogue_settings)
        var previousHeadingBounds: Rect? = null
        var stableHeadingSamples = 0
        for (attempt in 0 until 30) {
            val heading = find {
                it.text?.toString() == headingLabel && isInsideVisibleAppBounds(it)
            }
            if (heading != null) {
                val bounds = Rect().also(heading::getBoundsInScreen)
                if (bounds == previousHeadingBounds) stableHeadingSamples++ else stableHeadingSamples = 0
                previousHeadingBounds = bounds
                if (stableHeadingSamples >= 2) break
            }
            SystemClock.sleep(100)
        }
        assertTrue(
            "Settings sheet did not expose its heading; ${activeWindowSummary()}",
            stableHeadingSamples >= 2,
        )
        var previousBounds: Rect? = null
        var stableSamples = 0
        repeat(12) {
            val switch = find {
                it.contentDescription?.toString()?.startsWith("Liquid Glass effects,") == true &&
                    isInsideVisibleAppBounds(it)
            }
            if (switch != null) {
                val bounds = Rect().also(switch::getBoundsInScreen)
                if (bounds == previousBounds) stableSamples++ else stableSamples = 0
                previousBounds = bounds
                if (stableSamples >= 2) return switch
            } else {
                previousBounds = null
                stableSamples = 0
                if (!scrollForwardOnSmallestScrollable()) {
                    assertTrue("Could not scroll settings to the Glass switch; ${activeWindowSummary()}", swipeUpFromVisibleSheetText())
                }
            }
            SystemClock.sleep(150)
        }
        return awaitNode {
            it.contentDescription?.toString()?.startsWith("Liquid Glass effects,") == true &&
                isInsideVisibleAppBounds(it)
        }
    }

    private fun scrollForwardOnSmallestScrollable(): Boolean {
        val root = automation.rootInActiveWindow ?: return false
        val scrollableNodes = mutableListOf<Pair<Int, AccessibilityNodeInfo>>()
        fun visit(node: AccessibilityNodeInfo) {
            if (node.isScrollable && node.actionList.any {
                    it.id == AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_FORWARD.id
                }) {
                val bounds = Rect()
                node.getBoundsInScreen(bounds)
                scrollableNodes += (bounds.width() * bounds.height()) to node
            }
            for (index in 0 until node.childCount) node.getChild(index)?.let(::visit)
        }
        visit(root)
        // Prefer the innermost list/sheet so test scrolling cannot move the background catalogue.
        return scrollableNodes.maxByOrNull { it.first }?.second
            ?.performAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD) == true
    }

    private fun scrollLargestVerticalCatalogueForward(): Boolean {
        val root = automation.rootInActiveWindow ?: return false
        val screen = activeScreenBounds()
        val candidates = mutableListOf<Pair<Int, AccessibilityNodeInfo>>()
        fun visit(node: AccessibilityNodeInfo) {
            if (node.isScrollable && node.actionList.any {
                    it.id == AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_FORWARD.id
                }) {
                val bounds = Rect()
                node.getBoundsInScreen(bounds)
                if (bounds.height() > bounds.width()) candidates += bounds.width() * bounds.height() to node
            }
            for (index in 0 until node.childCount) node.getChild(index)?.let(::visit)
        }
        visit(root)
        // Accessibility can expose the whole decor/content wrapper as scrollable in
        // addition to the actual LazyColumn. Prefer the largest scrollable viewport
        // that ends above the dock/system gesture area; otherwise a successful
        // ACTION_SCROLL can target a wrapper that cannot move the catalogue.
        val catalogueCandidates = candidates.filter { (_, node) ->
            val bounds = Rect().also(node::getBoundsInScreen)
            bounds.height() < screen.height() * .96f && bounds.bottom <= screen.bottom - screen.height() / 12
        }
        return (catalogueCandidates.ifEmpty { candidates }).maxByOrNull { it.first }?.second
            ?.performAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD) == true
    }

    /** Exercise the same nested-scroll path used by a user's finger, not only accessibility paging. */
    private fun swipeLargestVerticalCatalogue(upward: Boolean): Boolean {
        val root = automation.rootInActiveWindow ?: return false
        val screen = activeScreenBounds()
        if (screen.isEmpty) return false
        val candidates = mutableListOf<Pair<Int, Rect>>()
        fun visit(node: AccessibilityNodeInfo) {
            if (node.isScrollable && node.actionList.any {
                    it.id == AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_FORWARD.id
                }) {
                val bounds = Rect()
                node.getBoundsInScreen(bounds)
                if (bounds.height() > bounds.width()) candidates += bounds.width() * bounds.height() to bounds
            }
            for (index in 0 until node.childCount) node.getChild(index)?.let(::visit)
        }
        visit(root)
        // Do not mistake Android's full-screen decor wrapper for the catalogue.
        // The wrapper may advertise scrolling while the actual Compose LazyColumn
        // is a smaller child above the floating navigation dock.
        val catalogueCandidates = candidates.filter { (_, bounds) ->
            bounds.height() < screen.height() * .96f && bounds.bottom <= screen.bottom - screen.height() / 12
        }
        val listBounds = (catalogueCandidates.ifEmpty { candidates }).maxByOrNull { it.first }?.second ?: return false
        // Keep the gesture inside the catalogue, clear of the floating dock and system navigation area.
        val safeTop = maxOf(listBounds.top + listBounds.height() / 8, screen.top + screen.height() / 8)
        // The cinema dock is 80 dp tall and navigationBarsPadding moves it above the system inset;
        // reserving the bottom quarter avoids starting a vertical drag on its hit region.
        val safeBottom = minOf(listBounds.bottom - listBounds.height() / 8, screen.bottom - screen.height() / 4)
        if (safeBottom - safeTop < 120) return false
        val startY = if (upward) safeBottom else safeTop
        val endY = if (upward) safeTop else safeBottom
        ParcelFileDescriptor.AutoCloseInputStream(
            automation.executeShellCommand("input swipe ${listBounds.centerX()} $startY ${listBounds.centerX()} $endY 280"),
        ).use { it.readBytes() }
        return true
    }

    /** Read a fresh accessibility snapshot: a selected or end-of-list node need not offer forward scroll. */
    private fun freshVisibleBounds(resourceId: String): Rect? {
        // Compose virtual nodes may reject refresh even while visible. Read
        // a fresh tree instead of refreshing the old virtual node.
        if (android.os.Build.VERSION.SDK_INT >= 34) automation.clearCache()
        val screen = activeScreenBounds()
        // Compose can report a clipped lazy container as invisible while its
        // on-screen bounds and scroll semantics remain valid. Require real
        // intersecting screen geometry before injecting any gesture.
        return findAll { it.viewIdResourceName == resourceId }.mapNotNull { node ->
            Rect().also(node::getBoundsInScreen).takeIf { !it.isEmpty && Rect.intersects(it, screen) }
        }.maxByOrNull { it.width().toLong() * it.height() }
    }

    /** Use the actual Home LazyColumn, not its nested horizontally scrollable spotlight. */
    private fun swipeProductionHome(upward: Boolean, stepPx: Int? = null): Boolean {
        if (automation.rootInActiveWindow?.packageName?.toString() != context.packageName) return false
        val viewport = freshVisibleBounds("cinema-catalogue-HOME") ?: return false
        val screen = activeScreenBounds()
        if (!viewport.intersect(screen)) return false
        val margin = maxOf(8, screen.height() / 40)
        val dockTop = visibleDockTabs().map { Rect().also(it::getBoundsInScreen).top }.minOrNull()
            ?: screen.bottom - screen.height() / 5
        val top = maxOf(viewport.top + margin, screen.top + screen.height() / 8)
        val bottom = minOf(viewport.bottom - margin, dockTop - margin, screen.bottom - screen.height() / 5)
        if (bottom - top < screen.height() / 5) return false
        val x = viewport.left + viewport.width() / 4
        val startY = if (upward) bottom else top
        val endY = if (upward) stepPx?.let { maxOf(top, bottom - it) } ?: top
            else stepPx?.let { minOf(bottom, top + it) } ?: bottom
        val durationMs = if (stepPx == null) 280 else 440
        ParcelFileDescriptor.AutoCloseInputStream(
            automation.executeShellCommand("input swipe $x $startY $x $endY $durationMs"),
        ).use { it.readBytes() }
        return true
    }

    private fun searchFieldBounds(): Rect? = freshVisibleBounds("Search your library")

    private fun firstSearchPosterBounds(): Rect? {
        val node = find { it.contentDescription?.toString()?.startsWith("Film 1,") == true } ?: return null
        if (!node.refresh() || !node.isVisibleToUser) return null
        return Rect().also(node::getBoundsInScreen).takeUnless { it.isEmpty }
    }

    /** Swipe within the tagged production LazyColumn, below the live field and above the dock. */
    private fun swipeProductionSearch(upward: Boolean): Boolean {
        if (automation.rootInActiveWindow?.packageName?.toString() != context.packageName) return false
        val viewport = freshVisibleBounds("cinema-catalogue-SEARCH") ?: return false
        val field = searchFieldBounds() ?: return false
        val screen = activeScreenBounds()
        if (!viewport.intersect(screen)) return false
        val margin = maxOf(8, screen.height() / 40)
        val top = maxOf(viewport.top + margin, field.bottom + margin)
        val dockTop = visibleDockTabs().map { Rect().also(it::getBoundsInScreen).top }.minOrNull()
            ?: screen.bottom - screen.height() / 5
        val bottom = minOf(viewport.bottom - margin, dockTop - margin, screen.bottom - screen.height() / 4)
        if (bottom - top < maxOf(32, screen.height() / 10)) return false
        val startY = if (upward) bottom else top
        val endY = if (upward) top else bottom
        // Use real touch input, not ACTION_SCROLL_FORWARD (which is absent at a list boundary).
        ParcelFileDescriptor.AutoCloseInputStream(
            automation.executeShellCommand("input swipe ${viewport.centerX()} $startY ${viewport.centerX()} $endY 280"),
        ).use { it.readBytes() }
        return true
    }

    private fun swipeUpFromVisibleSheetText(): Boolean {
        val root = automation.rootInActiveWindow ?: return false
        val screen = activeScreenBounds()
        if (screen.isEmpty) return false
        val safeTop = screen.top + screen.height() / 3
        // Stay clear of Android's bottom gesture/navigation region: an upward swipe there can
        // leave the app and make a sheet-scroll test look like a product dismissal bug.
        val safeBottom = screen.bottom - maxOf(24, screen.height() / 20)
        val candidates = mutableListOf<Pair<Rect, AccessibilityNodeInfo>>()
        fun visit(node: AccessibilityNodeInfo) {
            val bounds = Rect()
            node.getBoundsInScreen(bounds)
            if ((!node.text.isNullOrBlank() || !node.contentDescription.isNullOrBlank()) &&
                bounds.width() > 0 && bounds.height() > 0 && bounds.bottom <= safeBottom
            ) candidates += bounds to node
            for (index in 0 until node.childCount) node.getChild(index)?.let(::visit)
        }
        visit(root)
        // Anchor the gesture to the actual modal sheet, then stay clear of both its drag
        // handle and Android's bottom Home gesture area.
        val handleBounds = Rect()
        find { it.contentDescription?.toString() == "Drag handle" }?.getBoundsInScreen(handleBounds)
        val sheetContentTop = maxOf(safeTop, handleBounds.bottom + maxOf(16, screen.height() / 40))
        val target = candidates
            .filter { it.first.centerY() in sheetContentTop..safeBottom }
            .maxByOrNull { it.first.bottom }
        if (target == null) {
            // LazyColumn may keep offscreen virtual descendants in the accessibility tree. If
            // none are currently safe to anchor on, swipe inside the known bottom-sheet body.
            if (handleBounds.isEmpty || handleBounds.bottom >= safeBottom) return false
            val startY = (safeBottom - maxOf(24, screen.height() / 18)).coerceAtLeast(sheetContentTop + 1)
            val endY = (startY - screen.height() / 3).coerceAtLeast(sheetContentTop + maxOf(32, screen.height() / 12))
            if (endY >= startY) return false
            val centerX = screen.centerX()
            ParcelFileDescriptor.AutoCloseInputStream(
                automation.executeShellCommand("input swipe $centerX $startY $centerX $endY 300"),
            ).use { it.readBytes() }
            return true
        }
        val fromX = target.first.centerX()
        val fromY = target.first.centerY().coerceAtMost(safeBottom)
        val toY = (fromY - screen.height() / 3).coerceAtLeast(safeTop)
        if (toY >= fromY) return false
        ParcelFileDescriptor.AutoCloseInputStream(
            automation.executeShellCommand("input swipe $fromX $fromY $fromX $toY 300"),
        ).use { it.readBytes() }
        return true
    }

    private fun openAccountSettings() {
        val deadline = SystemClock.uptimeMillis() + 20_000
        while (SystemClock.uptimeMillis() < deadline) {
            if (find { it.contentDescription?.toString() == "Close settings" } != null) return
            val action = find { it.text?.toString() == "Account Settings" && it.isVisibleToUser }
            if (action != null) click(action)
            else {
                val profile = find { it.contentDescription?.toString() == "Open profile" && it.isVisibleToUser }
                if (profile != null) click(profile)
            }
            if (awaitCondition(3_000) { find { it.contentDescription?.toString() == "Close settings" } != null }) return
        }
        error("Account Settings did not open; ${activeWindowSummary()}")
    }

    /** Navigation is idempotent. Wait for its destination before continuing the test. */
    private fun openSettingsPage(label: String, destination: String) {
        val deadline = SystemClock.uptimeMillis() + 15_000
        while (SystemClock.uptimeMillis() < deadline) {
            if (find { it.text?.toString() == destination && it.isVisibleToUser } != null) return
            val action = find { it.text?.toString() == label && it.isVisibleToUser }
            if (action != null) {
                var clickable: AccessibilityNodeInfo? = action
                while (clickable != null && !clickable.isClickable) clickable = clickable.parent
                clickable?.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            }
            if (awaitCondition(1_500) { find { it.text?.toString() == destination && it.isVisibleToUser } != null }) return
        }
        error("Settings page $label did not open; ${activeWindowSummary()}")
    }

    private fun revealSettingsAction(value: String): AccessibilityNodeInfo {
        fun visible() = findAll { it.isVisibleToUser && isInsideVisibleAppBounds(it) &&
            (it.text?.toString() == value || it.contentDescription?.toString() == value) }.lastOrNull()
        fun scroll(forward: Boolean): Boolean {
            val action = if (forward) AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_FORWARD.id
                else AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_BACKWARD.id
            val candidates = findAll { node ->
                node.isVisibleToUser && node.isScrollable && node.actionList.any { it.id == action }
            }
            return candidates.lastOrNull()?.performAction(action) == true
        }
        // Scroll the list through its accessibility action. A downward touch at
        // the top of a sheet is a dismiss gesture, so it cannot be used to reset it.
        for (forward in listOf(true, false)) {
            repeat(20) {
                visible()?.let { return it }
                if (!scroll(forward)) return@repeat
                SystemClock.sleep(250)
            }
        }
        return awaitNode { it.isVisibleToUser && isInsideVisibleAppBounds(it) &&
            (it.text?.toString() == value || it.contentDescription?.toString() == value) }
    }

    private fun revealByScrolling(value: String, forward: Boolean = true): AccessibilityNodeInfo {
        repeat(12) {
            find { it.text?.toString() == value && isInsideVisibleAppBounds(it) }?.let { return it }
            // ModalBottomSheet and LazyColumn semantics can settle after the first content node
            // appears. Give an already-visible target time to enter the accessibility tree before
            // requiring a scroll action; short details sheets do not need to scroll at all.
            var visibleTarget: AccessibilityNodeInfo? = null
            if (awaitCondition(1_000) {
                    visibleTarget = find {
                        it.text?.toString() == value && isInsideVisibleAppBounds(it)
                    }
                    visibleTarget != null
                }
            ) {
                return visibleTarget
                    ?: error("Visible details action disappeared after settling; ${activeWindowSummary()}")
            }
            val moved = scrollWithinDetailsPane(forward)
            assertTrue(
                "The accessibility details pane must expose ${if (forward) "forward" else "backward"} scrolling to reveal $value; ${activeWindowSummary()}",
                moved,
            )
            SystemClock.sleep(150)
        }
        return awaitNode { it.text?.toString() == value && isInsideVisibleAppBounds(it) }
    }
    private fun scrollWithinDetailsPane(forward: Boolean): Boolean {
        val scrollAction = if (forward) AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_FORWARD.id
            else AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_BACKWARD.id
        val root = automation.rootInActiveWindow ?: return false
        val scrollableNodes = mutableListOf<Pair<Int, AccessibilityNodeInfo>>()
        fun visit(node: AccessibilityNodeInfo, insideDetailsPane: Boolean) {
            val inDetailsPane = insideDetailsPane || !node.paneTitle.isNullOrBlank()
            val bounds = Rect().also(node::getBoundsInScreen)
            if (inDetailsPane && node.isScrollable && bounds.height() > 0 &&
                node.actionList.any { it.id == scrollAction }
            ) {
                scrollableNodes += bounds.width() * bounds.height() to node
            }
            for (index in 0 until node.childCount) node.getChild(index)?.let { visit(it, inDetailsPane) }
        }
        visit(root, insideDetailsPane = false)
        return scrollableNodes.minByOrNull { it.first }?.second
            ?.performAction(scrollAction) == true
    }

    private fun screenshot(name: String) {
        SystemClock.sleep(400) // Let the finite sheet/selection transition finish.
        // AGP uninstalls tested packages after connected tests and removes their external dirs.
        // Shell-owned, synthetic screenshots survive that cleanup without app storage permissions.
        fun shell(command: String) {
            ParcelFileDescriptor.AutoCloseInputStream(automation.executeShellCommand(command)).use { it.readBytes() }
        }
        shell("mkdir -p /sdcard/Download/player-preview-screens")
        shell("screencap -p /sdcard/Download/player-preview-screens/$name.png")
    }

    @Test(timeout = 60_000)
    fun continuousDockRendererRetainsCommittedIdentityAndReverses() {
        val activity = launch()
        val selection = mutableIntStateOf(0)
        val phase = mutableFloatStateOf(0f)
        val glass = mutableStateOf(false)
        val progress = { phase.floatValue }
        try {
            enableAutomationViewIds()
            isolateUiPreferences()
            instrumentation.runOnMainSync {
                activity.setContent {
                    DeterministicGlassTestTheme {
                        val source = rememberLayerBackdrop()
                        CompositionLocalProvider(
                            LocalLiquidGlassEnabled provides glass.value,
                            LocalAppBackdrop provides source,
                        ) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Box(
                                    Modifier.matchParentSize().layerBackdrop(source)
                                        .background(if (glass.value) Brush.horizontalGradient(
                                            listOf(Color(0xFF13203A), Color(0xFFF6E5C8), Color(0xFF7A311B)),
                                        ) else Brush.horizontalGradient(listOf(Color.Black, Color.Black))),
                                )
                                PlayerGlassDock(
                                    selected = selection.intValue,
                                    onSelected = { selection.intValue = it },
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                                    collapseProgress = progress,
                                )
                            }
                        }
                    }
                }
            }
            fun frame(p: Float, selected: Int) {
                instrumentation.runOnMainSync {
                    selection.intValue = selected
                    phase.floatValue = p
                }
                instrumentation.waitForIdleSync()
                val expected = if (p < .55f) (0..3).map(::dockTabId).toSet()
                    else setOf(dockTabId(if (selected == 3) 0 else selected), dockTabId(3))
                assertTrue("phase=$p selected=$selected expected=$expected", awaitCondition(5_000) {
                    val nodes = visibleDockTabs()
                    nodes.size == expected.size &&
                        nodes.map { it.viewIdResourceName }.toSet() == expected &&
                        hasCommittedDockSelection(selected)
                })
            }
            frame(0f, 0)
            val expanded = Rect()
            visibleDockTabs().forEach { node -> expanded.union(Rect().also(node::getBoundsInScreen)) }
            assertTrue(expanded.width() > 0 && expanded.height() > 0)
            val region = Rect(expanded).apply { inset(-16, -16) }
            fun materialWidth(): Int {
                val bitmap = awaitStableScreenshot(listOf(region))
                return try {
                    val y = expanded.centerY()
                    (region.left.coerceAtLeast(0) until region.right.coerceAtMost(bitmap.width))
                        .count { x ->
                            val pixel = bitmap.getPixel(x, y)
                            android.graphics.Color.red(pixel) > 12 ||
                                android.graphics.Color.green(pixel) > 12 ||
                                android.graphics.Color.blue(pixel) > 12
                        }
                } finally { bitmap.recycle() }
            }
            val initialWidth = materialWidth()
            captureSyntheticScreenshot("dock-morph-solid-expanded", settleMs = 0)
            frame(.35f, 0)
            val middleWidth = materialWidth()
            captureSyntheticScreenshot("dock-morph-solid-middle", settleMs = 0)
            frame(1f, 0)
            val compactWidth = materialWidth()
            captureSyntheticScreenshot("dock-morph-solid-compact", settleMs = 0)
            fun compactBounds() = visibleDockTabs().map { Rect().also(it::getBoundsInScreen) }.sortedBy { it.left }
            val restBounds = compactBounds()
            frame(1.08f, 0)
            val contractedWidth = materialWidth()
            assertTrue("The material contracts past compact rest: $contractedWidth < $compactWidth",
                contractedWidth < compactWidth)
            assertEquals("Overshoot must not shrink or move either touch target", restBounds, compactBounds())
            captureSyntheticScreenshot("dock-morph-solid-overshoot", settleMs = 0)
            frame(1f, 0)
            assertEquals("The material returns to compact rest", compactWidth.toDouble(), materialWidth().toDouble(), 1.0)
            assertEquals(restBounds, compactBounds())
            assertTrue("Measured dock material should contract: $initialWidth > $middleWidth > $compactWidth",
                initialWidth > middleWidth && middleWidth > compactWidth)
            frame(.35f, 0)
            assertEquals("Reversal at the same progress restores the same geometry", middleWidth.toDouble(),
                materialWidth().toDouble(), 4.0)
            frame(0f, 0)
            assertEquals(initialWidth.toDouble(), materialWidth().toDouble(), 4.0)
            for (selected in 0..3) {
                frame(1f, selected)
                val nodes = visibleDockTabs()
                assertTrue(nodes.all { it.isClickable })
                val bounds = nodes.map { Rect().also(it::getBoundsInScreen) }.sortedBy { it.left }
                assertTrue("Compact actions must remain disjoint", bounds[0].right < bounds[1].left)
                val minimumPx = (48 * context.resources.displayMetrics.density).toInt() - 2
                assertTrue(bounds.all { it.width() >= minimumPx && it.height() >= minimumPx })
                frame(0f, selected)
            }
            frame(1f, 2)
            clickDockTab(3)
            assertTrue(awaitCondition(5_000) { hasCommittedDockSelection(3) })
            clickDockTab(0)
            assertTrue(awaitCondition(5_000) { hasCommittedDockSelection(0) })
            instrumentation.runOnMainSync { glass.value = true }
            for ((index, p) in listOf(0f, .12f, .35f, .55f, .8f, 1f, 1.08f, 1f, .8f, .35f, 0f).withIndex()) {
                frame(p, 0)
                awaitStableScreenshot(listOf(region)).recycle()
                captureSyntheticScreenshot("dock-morph-glass-$index", settleMs = 0)
            }
        } finally {
            instrumentation.runOnMainSync { activity.finish() }
        }
    }

    @Test(timeout = 50_000)
    fun amoledSwitchPersistsBlackCanvasWithoutChangingStoredOptics() {
        val activity = launch()
        isolateUiPreferences()
        val settings = com.mangoloads.player.ui.glass.PlayerUiSettingsStore(context)
        val before = settings.appearance().copy(
            settingsTheme = com.mangoloads.player.ui.glass.SettingsTheme.DARK,
        ).with(com.mangoloads.player.ui.glass.GlassAdjustment.BLUR, 1.25f)
        settings.setAppearance(before)
        val encoded = org.json.JSONObject(before.encode())
        assertFalse("Old preset documents remain opted out",
            checkNotNull(com.mangoloads.player.ui.glass.PlayerAppearance.decode(
                encoded.apply { remove("amoledBackgrounds") }.toString(),
            )).amoledBackgrounds)
        try {
            instrumentation.runOnMainSync {
                activity.setContent {
                    DeterministicGlassTestTheme {
                        com.mangoloads.player.ui.cinema.CinemaLibrary(
                            tree = "synthetic-amoled",
                            folderName = "Synthetic AMOLED fixture",
                            titles = emptyList(),
                            onPlay = {},
                        )
                    }
                }
            }
            fun assertCanvas(expected: Int, description: String) {
                assertTrue(description, awaitCondition(5_000) {
                    val frame = automation.takeScreenshot() ?: return@awaitCondition false
                    try {
                        // A narrow physical gutter left of all catalogue/settings cards.
                        val offset = (4f * context.resources.displayMetrics.density).toInt().coerceAtLeast(1)
                        frame.getPixel(offset, frame.height / 2) == expected
                    } finally { frame.recycle() }
                })
            }
            text("Home")
            assertCanvas(0xFF19181B.toInt(), "The default library canvas stays unchanged")
            click(awaitNode { it.contentDescription?.toString() == "Open profile" })
            openAccountSettings()
            openSettingsPage("Appearance", "Appearance and Liquid Glass")
            click(text("Appearance and Liquid Glass"))
            val label = context.getString(R.string.appearance_amoled_backgrounds)
            click(text(label))
            assertCanvas(android.graphics.Color.BLACK, "The opted-in dark Appearance page renders exact black")
            captureSyntheticScreenshot("amoled-dark-appearance")
            click(awaitNode { it.text?.toString() == "Back to library settings" ||
                it.contentDescription?.toString() == "Back to settings" })
            assertCanvas(android.graphics.Color.BLACK, "Library Settings retains black at its page gutter")
            click(awaitNode { it.contentDescription?.toString() == "Close settings" })
            text("Home")
            assertCanvas(android.graphics.Color.BLACK, "Home canvas renders exact black")
            captureSyntheticScreenshot("amoled-home")
            val stored = com.mangoloads.player.ui.glass.PlayerUiSettingsStore(context).appearance()
            assertTrue("The explicit preference is durable", stored.amoledBackgrounds)
            assertEquals(before.encode(), stored.copy(amoledBackgrounds = false).encode())
        } finally {
            instrumentation.runOnMainSync { activity.finish() }
        }
    }

    @Test(timeout = 45_000)
    fun filteredAppearanceAdjustsAndResetsOnlyTheSelectedOptic() {
        val activity = launch()
        isolateUiPreferences()
        val settings = com.mangoloads.player.ui.glass.PlayerUiSettingsStore(context)
        val width = com.mangoloads.player.ui.glass.GlassAdjustment.WIDTH
        val before = settings.appearance().copy(
            settingsTheme = com.mangoloads.player.ui.glass.SettingsTheme.DARK,
            amoledBackgrounds = true,
        ).with(com.mangoloads.player.ui.glass.GlassAdjustment.INDICATOR_SATURATION, 1.18f)
            .with(width, 1.32f)
        settings.setAppearance(before)
        try {
            instrumentation.runOnMainSync {
                activity.setContent {
                    DeterministicGlassTestTheme {
                        com.mangoloads.player.ui.cinema.CinemaLibrary(
                            tree = "synthetic-appearance",
                            folderName = "Synthetic Appearance fixture",
                            titles = emptyList(),
                            onPlay = {},
                        )
                    }
                }
            }
            text("Home")
            click(awaitNode { it.contentDescription?.toString() == "Open profile" })
            openAccountSettings()
            openSettingsPage("Appearance", "Appearance and Liquid Glass")
            click(text("Appearance and Liquid Glass"))
            val input = awaitNode { it.isEditable }
            assertTrue(input.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, Bundle().apply {
                putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, width.label)
            }))
            val preview = text("Glass preview")
            captureSyntheticScreenshot("appearance-filtered-width-before")
            val slider = awaitNode { it.contentDescription?.toString() == width.label && it.rangeInfo != null }
            assertTrue("The preview is still visible when filtering an optical control", isInsideVisibleAppBounds(preview))
            assertTrue("The independent range is fully visible", isInsideVisibleAppBounds(slider))
            val targetWidth = .36f
            assertTrue(slider.performAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SET_PROGRESS.id, Bundle().apply {
                putFloat(AccessibilityNodeInfo.ACTION_ARGUMENT_PROGRESS_VALUE, targetWidth)
            }))
            assertTrue("Set progress persists only the selected optical setting", awaitCondition(5_000) {
                before.with(width, targetWidth).encode() == settings.appearance().encode()
            })
            assertTrue(isInsideVisibleAppBounds(text("Glass preview")))
            captureSyntheticScreenshot("appearance-filtered-width-adjusted")
            val reset = context.getString(R.string.appearance_reset_adjustment, width.label)
            click(awaitNode { it.contentDescription?.toString() == reset })
            assertTrue("Reset restores the original precision and preserves all other choices", awaitCondition(5_000) {
                before.with(width, width.default).encode() == settings.appearance().encode()
            })
            captureSyntheticScreenshot("appearance-filtered-width-reset")
        } finally {
            instrumentation.runOnMainSync { activity.finish() }
        }
    }

    @Test(timeout = 180_000) fun rebuiltLibrarySearchFindsAccentedTitleAndOpensDetails() {
        val activity = launch()
        val movie = DiscoveredLocalMedia("movie-search", "Amélie.2001.mp4", LocalMediaKind.VIDEO)
        val other = DiscoveredLocalMedia("movie-other", "Arrival.2016.mp4", LocalMediaKind.VIDEO)
        val series = DiscoveredLocalMedia("home-scroll-series", "North.Star.S01E01.mkv", LocalMediaKind.VIDEO)
        val played = AtomicReference<DiscoveredLocalMedia?>()
        val scans = AtomicInteger()
        try {
            enableAutomationViewIds()
            isolateUiPreferences()
            instrumentation.runOnMainSync {
                activity.setContent {
                    DeterministicGlassTestTheme {
                        com.mangoloads.player.ui.cinema.CinemaLibrary(
                            tree = "synthetic-cinema",
                            folderName = "Synthetic movies",
                            titles = LocalCatalogue.build(listOf(movie, other, series)),
                            // Give the compact synthetic Home page enough vertical content to
                            // cross the real dock-collapse threshold during a user-like swipe.
                            resume = mapOf(movie.documentId to PlaybackResumePoint(30_000L, 120_000L, 123L)),
                            onPlay = { played.set(it) },
                            onScan = { scans.incrementAndGet() },
                        )
                    }
                }
            }
            text("Home")
            captureSyntheticScreenshot("rebuilt-home")
            android.util.Log.i("CinemaUiTest", "Home displayed")
            fun clickableDockActionAtEdge(index: Int, atStart: Boolean): AccessibilityNodeInfo? {
                val screen = activeScreenBounds()
                return visibleDockTabs().firstOrNull { node ->
                    val bounds = Rect().also(node::getBoundsInScreen)
                    val atRequestedEdge = if (atStart) bounds.centerX() < screen.left + screen.width() / 4
                    else bounds.centerX() > screen.right - screen.width() / 4
                    node.viewIdResourceName == dockTabId(index) && node.isClickable &&
                        atRequestedEdge && bounds.centerY() >= screen.bottom - screen.height() / 5 &&
                        !bounds.isEmpty
                }
            }
            fun dockAtEdges(): Boolean {
                val visibleIds = visibleDockTabs().map { checkNotNull(it.viewIdResourceName) }.sorted()
                return visibleIds == listOf(dockTabId(0), dockTabId(3)).sorted() &&
                    clickableDockActionAtEdge(0, atStart = true) != null &&
                    clickableDockActionAtEdge(3, atStart = false) != null &&
                    hasCommittedDockSelection(0)
            }
            fun dockEvidence(): String {
                val tabs = visibleDockTabs().map { node ->
                    "${node.viewIdResourceName}(clickable=${node.isClickable}, bounds=${Rect().also(node::getBoundsInScreen)}, state=${node.stateDescription})"
                }
                return "screen=${activeScreenBounds()}, dockTabs=$tabs, " +
                    "titleOpen=${find { it.contentDescription?.toString() == "Back to library" } != null}"
            }
            // Observe the actual catalogue geometry, and let each artwork-pull spring
            // settle before sending a new gesture. A reverse drag otherwise pays off the
            // remaining overscroll distance before the vertical list can move.
            fun continueWatchingBounds(): Rect? {
                if (android.os.Build.VERSION.SDK_INT >= 34) automation.clearCache()
                val node = find { it.text?.toString() == "Continue Watching" && it.isVisibleToUser } ?: return null
                return Rect().also(node::getBoundsInScreen).takeUnless { it.isEmpty }
            }
            text("Continue Watching")
            val resting = checkNotNull(continueWatchingBounds())
            repeat(2) {
                assertTrue("The library accepts a downward artwork pull", swipeProductionHome(upward = false))
                var settledSamples = 0
                assertTrue("Artwork pull returns to the resting catalogue geometry; ${activeWindowSummary()}",
                    awaitCondition(5_000) {
                        val current = continueWatchingBounds()
                        settledSamples = if (current != null && kotlin.math.abs(current.top - resting.top) <= 2) {
                            settledSamples + 1
                        } else 0
                        settledSamples >= 3
                    })
                assertEquals("The artwork pull never rescans the folder", 0, scans.get())
            }
            text("Shows")
            assertTrue("The tagged Home catalogue accepts an upward swipe", swipeProductionHome(upward = true))
            assertTrue("A real Home swipe moves the catalogue rather than the artwork pager; ${activeWindowSummary()}",
                awaitCondition(5_000) {
                    val current = continueWatchingBounds()
                    current == null || current.top < resting.top - 28
                })
            val edgeActionsVisible = awaitCondition(5_000) { dockAtEdges() }
            if (!edgeActionsVisible) captureSyntheticScreenshot("rebuilt-home-edge-dock-failed")
            assertTrue("Collapsed navigation puts Home and Search on opposite edges; ${dockEvidence()}; ${activeWindowSummary()}", edgeActionsVisible)
            captureSyntheticScreenshot("rebuilt-home-edge-dock")
            val collapsedHome = clickableDockActionAtEdge(0, atStart = true)
            assertTrue("Collapsed Home action is live", collapsedHome?.performAction(AccessibilityNodeInfo.ACTION_CLICK) == true)
            android.util.Log.i("CinemaUiTest", "Dock collapsed")
            // A partially visible settings avatar is not proof of the actual list top.
            // Preserve the four-tab expectation by explicitly reaching the production offset zero.
            fun actualHomeTop(): Boolean = find {
                it.viewIdResourceName == "cinema-catalogue-HOME" &&
                    it.stateDescription?.toString() == "Dock scroll 0:0"
            } != null
            for (attempt in 0 until 4) {
                if (actualHomeTop()) break
                assertTrue("The catalogue accepts a reverse scroll to reveal its header",
                    swipeProductionHome(upward = false))
                awaitCondition(750) { actualHomeTop() }
            }
            assertTrue("Actual Home offset must be zero; ${activeWindowSummary()}", actualHomeTop())
            assertTrue("Actual top expands all four dock destinations; ${dockEvidence()}",
                awaitCondition(5_000) {
                    visibleDockTabs().map { it.viewIdResourceName }.toSet() == (0..3).map(::dockTabId).toSet()
                })
            val settingsAction = find { it.contentDescription?.toString() == "Open profile" }
            assertNotNull("Home returns to its header after reverse scrolling; ${activeWindowSummary()}", settingsAction)
            text("Shows")
            click(checkNotNull(settingsAction))
            openAccountSettings()
            openSettingsPage("Appearance", "Appearance and Liquid Glass")
            fun glassSwitch() = awaitNode { it.isCheckable && (it.contentDescription?.toString() == "Liquid Glass" || it.text?.toString() == "Liquid Glass" ||
                (0 until it.childCount).any { i -> it.getChild(i)?.let { child -> child.text?.toString() == "Liquid Glass" || child.contentDescription?.toString() == "Liquid Glass" } == true }) }
            val initiallyChecked = glassSwitch().isChecked
            click(glassSwitch())
            assertTrue(awaitCondition(5_000) { glassSwitch().isChecked != initiallyChecked })
            click(awaitNode { it.contentDescription?.toString() == "Close settings" })
            text("Home")
            captureSyntheticScreenshot("rebuilt-home-glass-toggle")
            click(awaitNode { it.contentDescription?.toString() == "Open profile" })
            openAccountSettings()
            openSettingsPage("Appearance", "Appearance and Liquid Glass")
            click(glassSwitch())
            assertTrue(awaitCondition(5_000) { glassSwitch().isChecked == initiallyChecked })
            click(text("Appearance and Liquid Glass"))
            android.util.Log.i("CinemaUiTest", "Appearance opened")
            text("Glass preview")
            val appearanceStore = com.mangoloads.player.ui.glass.PlayerUiSettingsStore(context)
            val panelBefore = appearanceStore.appearance().panelFinish
            click(revealSettingsAction("Dock finish Regular"))
            assertTrue("Dock finish persists independently", awaitCondition(5_000) {
                appearanceStore.appearance().dockFinish == com.mangoloads.player.ui.glass.GlassFinish.REGULAR &&
                    appearanceStore.appearance().panelFinish == panelBefore
            })
            click(revealSettingsAction("Dock finish Clear"))
            assertTrue("Restoring clear dock persists", awaitCondition(5_000) {
                appearanceStore.appearance().dockFinish == com.mangoloads.player.ui.glass.GlassFinish.CLEAR &&
                    appearanceStore.appearance().panelFinish == panelBefore
            })
            click(revealSettingsAction("Menus & panels Tinted"))
            assertTrue("Panel finish persists without changing dock", awaitCondition(5_000) {
                appearanceStore.appearance().panelFinish == com.mangoloads.player.ui.glass.GlassFinish.TINTED &&
                    appearanceStore.appearance().dockFinish == com.mangoloads.player.ui.glass.GlassFinish.CLEAR
            })
            click(revealSettingsAction("Menus & panels ${panelBefore.label}"))
            click(revealSettingsAction("Back to library settings"))
            click(awaitNode { it.contentDescription?.toString() == "Close settings" })
            awaitNode { it.contentDescription?.toString() == "Open profile" }
            click(text("Search"))
            val input = awaitNode { it.className?.toString()?.contains("EditText") == true }
            assertTrue(input.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, Bundle().apply {
                putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, "amelie 2001")
            }))
            awaitNode { it.contentDescription?.toString()?.startsWith("Amélie,") == true }
            assertTrue(awaitCondition(10_000) { find { it.contentDescription?.toString()?.startsWith("Arrival,") == true } == null })
            captureSyntheticScreenshot("rebuilt-search")
            // The result may be opened while the IME still occupies the bottom half
            // of a small emulator. Establish the full details viewport explicitly.
            dismissKeyboard(activity)
            click(awaitNode { it.contentDescription?.toString()?.startsWith("Amélie,") == true })
            awaitNode { it.contentDescription?.toString() == "Back to library" }
            // This fixture has a saved checkpoint, so the detail action is Resume.
            click(revealByScrolling("Resume"))
            assertEquals(movie, played.get())
        } finally {
            instrumentation.runOnMainSync { activity.finish() }
        }
    }

    @Test(timeout = 55_000)
    fun castSheetPersonCanReverseToTheOwnedRoster() {
        val tree = "synthetic-cast-motion:" + UUID.randomUUID()
        val actor = "River Fixture"
        val anotherActor = "North Fixture"
        val role = "The guide"
        val titles = LocalCatalogue.build(listOf(
            DiscoveredLocalMedia("cast-fixture", "Sheet.Journey.2025.mp4", LocalMediaKind.VIDEO),
        ))
        val preferences = context.getSharedPreferences("cinemeta_" + LocalVideoArtworkCache.treeCachePrefix(tree), 0)
        val snapshot = SharedPreferencesSnapshot(preferences)
        snapshot.clearForTest()
        val credits = org.json.JSONArray()
            .put(JSONObject().put("name", actor).put("role", role))
            .put(JSONObject().put("name", anotherActor).put("role", "The navigator"))
        for (unconfirmed in listOf(null, "local", "wikidata", "unknown")) {
            val row = JSONObject().put("credits", credits)
            if (unconfirmed != null) row.put("creditsSource", unconfirmed)
            val before = row.toString()
            val listing = readListing(row)
            assertFalse("Only explicit TVmaze provenance may display the TVmaze link", listing.tvMazeCredits)
            assertEquals(listOf(actor, anotherActor), listing.credits.map { it.name })
            assertEquals(before, row.toString())
        }
        val fixture = JSONObject().put("creditsSource", "tvmaze").put("credits", credits)
        assertTrue(readListing(fixture).tvMazeCredits)
        assertTrue(preferences.edit().putString(titles.single().key, fixture.toString()).commit())
        val activity = launch()
        try {
            instrumentation.runOnMainSync {
                activity.setContent {
                    DeterministicGlassTestTheme {
                        com.mangoloads.player.ui.cinema.CinemaLibrary(
                            tree = tree, folderName = "Synthetic credits", titles = titles, onPlay = {},
                        )
                    }
                }
            }
            click(text("Search"))
            val input = awaitNode { it.isEditable }
            assertTrue(input.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, Bundle().apply {
                putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, "Sheet Journey")
            }))
            text("Sheet Journey")
            dismissKeyboard(activity)
            click(text("Sheet Journey"))
            awaitNode { it.contentDescription?.toString() == "Back to library" }
            revealByScrolling("Cast & Crew")
            click(awaitNode { it.contentDescription?.toString() == "View all cast and crew" })
            text(anotherActor)
            fun castCapture(name: String, settleMs: Long = 350) {
                SystemClock.sleep(settleMs)
                val saved = runCatching {
                    val bitmap = checkNotNull(automation.takeScreenshot())
                    try {
                        PlatformTestStorageRegistry.getInstance().openOutputFile("$name.png").use { out ->
                            check(bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, out))
                        }
                    } finally {
                        bitmap.recycle()
                    }
                }.isSuccess
                if (!saved) captureSyntheticScreenshot(name, settleMs = 0)
            }
            castCapture("cast-sheet-roster")
            val recordingPath = "/sdcard/Download/player-preview-screens/cast-sheet-transition.mp4"
            // Record only this owned fixture with the existing emulator screenshot artifact.
            val recording = runCatching {
                ParcelFileDescriptor.AutoCloseInputStream(automation.executeShellCommand(
                    "mkdir -p /sdcard/Download/player-preview-screens",
                )).use { it.readBytes() }
                automation.executeShellCommand(
                    "screenrecord --time-limit 6 --bit-rate 1000000 $recordingPath",
                )
            }.getOrNull()
            try {
                if (recording != null) SystemClock.sleep(300)
                click(text(actor))
                awaitNode { it.contentDescription?.toString() == "Back" }
                castCapture("cast-sheet-person-early", settleMs = 0)
                text(role)
                val creditLink = text("Credits and portraits by TVmaze")
                assertTrue("Provider attribution is an enabled accessible action",
                    generateSequence(creditLink) { it.parent }.any { it.isClickable && it.isEnabled })
                castCapture("cast-sheet-person-settled")
                click(awaitNode { it.contentDescription?.toString() == "Back" })
                text(anotherActor)
                assertTrue("The person pane leaves the actual sheet accessibility tree on return", awaitCondition(3_000) {
                    find { it.text?.toString() == "Back to Cast & Crew" } == null
                })
                castCapture("cast-sheet-returned")
            } finally {
                recording?.let { descriptor ->
                    runCatching {
                        ParcelFileDescriptor.AutoCloseInputStream(descriptor).use { it.readBytes() }
                        ParcelFileDescriptor.AutoCloseInputStream(
                            automation.executeShellCommand("cat $recordingPath"),
                        ).use { bytes ->
                            val recordingBytes = bytes.readBytes()
                            if (recordingBytes.isNotEmpty()) PlatformTestStorageRegistry.getInstance()
                                .openOutputFile("cast-sheet-transition.mp4").use { it.write(recordingBytes) }
                        }
                    }.onFailure { android.util.Log.i("CastFixture", "Recording could not be collected") }
                }
            }
            click(text(actor))
            click(awaitNode { it.contentDescription?.toString() == "Back" })
            text(anotherActor)
        } finally {
            instrumentation.runOnMainSync { activity.finish() }
            snapshot.restore()
        }
    }

    @Test(timeout = 35_000) fun searchedMovieOpensWithAnUnreadableOptionalCreditsCache() {
        val tree = "synthetic-credit-cache"
        val movie = DiscoveredLocalMedia("movie-fixture", "Bugonia.2025.2160p.DV.mkv", LocalMediaKind.VIDEO)
        val titles = LocalCatalogue.build(listOf(movie))
        val title = titles.single()
        val id = "tt12300742"
        val prefs = context.getSharedPreferences("cinemeta_" + LocalVideoArtworkCache.treeCachePrefix(tree), 0)
        val prefsSnapshot = SharedPreferencesSnapshot(prefs)
        prefsSnapshot.clearForTest()
        prefs.edit().putString(title.key, JSONObject().put("id", id).put("genre", "Comedy, Crime, Sci-Fi")
            .put("summary", "A synthetic plot summary remains available while optional credits are unavailable. ".repeat(3))
            .toString()).putString("movie-credits:${title.key}:$id", "invalid old record").commit()
        val activity = launch()
        val played = AtomicReference<DiscoveredLocalMedia?>()
        try {
            instrumentation.runOnMainSync {
                activity.setContent {
                    DeterministicGlassTestTheme {
                        com.mangoloads.player.ui.cinema.CinemaLibrary(
                            tree = tree, folderName = "Synthetic movie", titles = titles,
                            onPlay = { played.set(it) }, onScan = {},
                        )
                    }
                }
            }
            click(text("Search"))
            val input = awaitNode { it.className?.toString()?.contains("EditText") == true }
            assertTrue(input.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, Bundle().apply {
                putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, "bugonia")
            }))
            click(text("Bugonia"))
            awaitNode { it.contentDescription?.toString() == "Back to library" }
            click(text("Play"))
            assertEquals(movie, played.get())
        } finally {
            instrumentation.runOnMainSync { activity.finish() }
            prefsSnapshot.restore()
        }
    }

    @Test(timeout = 90_000)
    fun generatedCacheSettingsClearsOnlyTheSelectedCategoryAndKeepsPlaybackPosition() {
        isolateUiPreferences()
        enableAutomationViewIds()
        val tree = "synthetic-cache-ui:" + UUID.randomUUID()
        val otherTree = "$tree:other"
        val document = "synthetic-film"
        val frame = ObservedResumeFrame(3_000L, byteArrayOf(1, 2, 3, 4))
        val edition = ResumeFrameEdition(tree, document, 10_000L, 300L)
        val target = LocalPlaybackTarget(tree, document, "content://synthetic/unused", "Synthetic film")
        val artworkDir = File(context.cacheDir, "brr-local-video-art").apply { mkdirs() }
        val prefix = LocalVideoArtworkCache.treeCachePrefix(tree)
        val artKey = LocalVideoArtworkCache.cacheKey(tree, document, 10_000L, 300L)
        val artwork = File(artworkDir, "$prefix-$artKey.jpg")
        val metadata = context.getSharedPreferences("cinemeta_$prefix", android.content.Context.MODE_PRIVATE)
        val otherMetadata = context.getSharedPreferences(
            "cinemeta_" + LocalVideoArtworkCache.treeCachePrefix(otherTree), android.content.Context.MODE_PRIVATE,
        )
        val generatedValue = """{"manual":false,"summary":"Synthetic generated metadata"}"""
        val manualValue = """{"manual":true,"id":"tt101"}"""
        val activity = launch()
        try {
            artwork.writeBytes(ByteArray(32))
            assertTrue(metadata.edit().putString("file:generated", generatedValue).putString("file:manual", manualValue).commit())
            assertTrue(otherMetadata.edit().putString("file:generated", generatedValue).commit())
            runBlocking {
                assertTrue(ResumeFrameCache.store(context, edition, 2_725L, frame))
                assertTrue(ResumeFrameCache.store(context, edition.copy(tree = otherTree), 2_725L, frame))
                ResumePositions.save(context, target, 2_725L, 10_000L)
            }
            instrumentation.runOnMainSync {
                activity.setContent {
                    DeterministicGlassTestTheme {
                        com.mangoloads.player.ui.cinema.CinemaLibrary(
                            tree = tree,
                            folderName = "Synthetic cache library",
                            titles = LocalCatalogue.build(listOf(
                                DiscoveredLocalMedia(document, "Synthetic.Film.2020.mp4", LocalMediaKind.VIDEO),
                            )),
                            onPlay = {},
                            manageGeneratedCache = true,
                        )
                    }
                }
            }
            click(text("Open profile"))
            openAccountSettings()
            text("Settings")
            click(revealSettingsAction("Storage"))
            val artworkClear = com.mangoloads.player.ui.cinema.CLEAR_GENERATED_THUMBNAILS
            val resumeClear = com.mangoloads.player.ui.cinema.CLEAR_GENERATED_RESUME_IMAGES
            val metadataClear = com.mangoloads.player.ui.cinema.CLEAR_GENERATED_METADATA
            val cacheHeading = context.getString(R.string.generated_cache_title)
            fun button(tag: String) = find {
                it.viewIdResourceName == tag && it.isVisibleToUser && isInsideVisibleAppBounds(it)
            }
            fun heading() = find {
                it.text?.toString()?.equals(cacheHeading, ignoreCase = true) == true &&
                    it.isVisibleToUser && isInsideVisibleAppBounds(it)
            }
            for (attempt in 0 until 18) {
                val all = button(artworkClear) != null && button(resumeClear) != null && button(metadataClear) != null
                val headed = heading() != null
                if (all && headed) break
                val bounds = activeScreenBounds()
                val start = bounds.top + bounds.height() * 2 / 3
                val distance = bounds.height() / 9
                val end = if (all && !headed) start + distance else start - distance
                val gutter = bounds.left + bounds.width() / 12
                ParcelFileDescriptor.AutoCloseInputStream(automation.executeShellCommand(
                    "input swipe $gutter $start $gutter $end 460",
                )).use { it.readBytes() }
                SystemClock.sleep(250)
            }
            val loaded = awaitCondition(5_000) {
                button(artworkClear)?.isEnabled == true && button(resumeClear)?.isEnabled == true &&
                    button(metadataClear)?.isEnabled == true && heading() != null
            }
            screenshot("generated-cache-before-clear")
            assertTrue("Three category buttons and the heading loaded; ${activeWindowSummary()}", loaded)
            assertTrue("Metadata clear action is clickable", checkNotNull(button(metadataClear))
                .performAction(AccessibilityNodeInfo.ACTION_CLICK))
            assertTrue("Only metadata was cleared", awaitCondition(5_000) {
                button(metadataClear)?.isEnabled == false && button(artworkClear)?.isEnabled == true &&
                    button(resumeClear)?.isEnabled == true
            })
            screenshot("generated-cache-metadata-cleared")
            assertFalse(metadata.contains("file:generated"))
            assertEquals(manualValue, metadata.getString("file:manual", null))
            assertEquals(generatedValue, otherMetadata.getString("file:generated", null))
            assertTrue(artwork.isFile)
            runBlocking {
                assertEquals(GeneratedCacheUsage(1, 28L), ResumeShelfFrames.usageForTree(context, tree))
                assertEquals(2_725L, ResumePositions.load(context, tree, document))
            }

            assertTrue("Resume clear action is clickable", checkNotNull(button(resumeClear))
                .performAction(AccessibilityNodeInfo.ACTION_CLICK))
            assertTrue("Resume image button disables after cleanup", awaitCondition(5_000) {
                button(resumeClear)?.isEnabled == false && button(artworkClear)?.isEnabled == true
            })
            screenshot("generated-cache-resume-cleared")
            assertTrue("Artwork category is untouched", artwork.isFile)
            runBlocking {
                assertEquals(GeneratedCacheUsage(), ResumeShelfFrames.usageForTree(context, tree))
                assertEquals(GeneratedCacheUsage(1, 28L), ResumeShelfFrames.usageForTree(context, otherTree))
                assertEquals(2_725L, ResumePositions.load(context, tree, document))
            }

            val until = SystemClock.uptimeMillis() + 4_000
            var previousBounds: Rect? = null
            var previousWindow = -1
            var same = 0
            var clearAction: AccessibilityNodeInfo? = null
            while (SystemClock.uptimeMillis() < until && clearAction == null) {
                val node = button(artworkClear)?.takeIf { it.isEnabled && it.isClickable }
                val rect = node?.let { Rect().also(it::getBoundsInScreen) }
                if (node != null && rect != null && !rect.isEmpty) {
                    same = if (rect == previousBounds && node.windowId == previousWindow) same + 1 else 1
                    if (same >= 3) clearAction = node
                    previousBounds = rect
                    previousWindow = node.windowId
                } else {
                    same = 0
                    previousBounds = null
                }
                if (clearAction == null) SystemClock.sleep(100)
            }
            assertTrue("The settled Artwork clear action is clickable",
                checkNotNull(clearAction).performAction(AccessibilityNodeInfo.ACTION_CLICK))
            val artworkClean = awaitCondition(5_000) {
                !artwork.exists() && button(artworkClear)?.isEnabled == false
            }
            if (!artworkClean) screenshot("generated-cache-artwork-clear-failed")
            assertTrue("Artwork removed and button disabled; still exists=${artwork.exists()}; ${activeWindowSummary()}", artworkClean)
            assertFalse(artwork.exists())
            runBlocking { assertEquals(2_725L, ResumePositions.load(context, tree, document)) }
        } finally {
            instrumentation.runOnMainSync { activity.finish() }
            artwork.delete()
            runBlocking {
                ResumeShelfFrames.clearTree(context, tree)
                ResumeShelfFrames.clearTree(context, otherTree)
                ResumePositions.save(context, target, 0L)
                clearGeneratedTitleListings(context, tree)
                clearGeneratedTitleListings(context, otherTree)
            }
            metadata.edit().clear().commit()
            otherMetadata.edit().clear().commit()
        }
    }

    @Test(timeout = 35_000) fun rebuiltSeriesSeasonSelectsTheLocalEpisode() {
        val activity = launch()
        val first = DiscoveredLocalMedia("season-one", "North.Star.2020.S01E01.mp4", LocalMediaKind.VIDEO)
        val second = DiscoveredLocalMedia("season-two", "North.Star.2020.S02E02.mp4", LocalMediaKind.VIDEO)
        val played = AtomicReference<DiscoveredLocalMedia?>()
        try {
            instrumentation.runOnMainSync {
                activity.setContent {
                    DeterministicGlassTestTheme {
                        com.mangoloads.player.ui.cinema.CinemaLibrary(
                            tree = "synthetic-seasons",
                            folderName = "Synthetic shows",
                            titles = LocalCatalogue.build(listOf(first, second)),
                            onPlay = { played.set(it) },
                        )
                    }
                }
            }
            click(awaitNode { it.contentDescription?.toString() == "Title details" })
            awaitNode { it.contentDescription?.toString() == "Back to library" }
            android.util.Log.i("CinemaUiTest", "Series detail displayed")
            click(revealByScrolling("Season 1 ▾"))
            android.util.Log.i("CinemaUiTest", "Season menu displayed")
            click(awaitNode { it.text?.toString() == "Season 2" && it.isVisibleToUser })
            click(revealByScrolling("Show all episode files"))
            click(revealByScrolling("Episode 2 · Play"))
            assertEquals(second, played.get())
        } finally {
            instrumentation.runOnMainSync { activity.finish() }
        }
    }

    @Test(timeout = 20_000) fun playerFullscreenButtonHasReversibleAccessibleState() {
        val activity = launch()
        val fullScreen = mutableStateOf(false)
        try {
            instrumentation.runOnMainSync {
                activity.setContent {
                    DeterministicGlassTestTheme {
                        PlayerFullscreenButton(fullScreen.value) { fullScreen.value = !fullScreen.value }
                    }
                }
            }
            click(text("Full screen"))
            assertTrue("Toggle enters immersive mode", fullScreen.value)
            click(text("Exit full screen"))
            assertFalse("Toggle restores normal mode", fullScreen.value)
        } finally {
            instrumentation.runOnMainSync { activity.finish() }
        }
    }

    @Test(timeout = 20_000) fun videoResizeModesCycleAccessibly() {
        val activity = launch()
        val mode = mutableStateOf(AspectRatioFrameLayout.RESIZE_MODE_FIT)
        try {
            instrumentation.runOnMainSync {
                activity.setContent {
                    DeterministicGlassTestTheme {
                        PlayerResizeButton(mode.value) { mode.value = nextPlayerResizeMode(mode.value) }
                    }
                }
            }
            click(awaitNode { it.contentDescription?.toString() == "Video scaling: Fit" })
            assertEquals(AspectRatioFrameLayout.RESIZE_MODE_FILL, mode.value)
            click(awaitNode { it.contentDescription?.toString() == "Video scaling: Fill" })
            assertEquals(AspectRatioFrameLayout.RESIZE_MODE_ZOOM, mode.value)
            click(awaitNode { it.contentDescription?.toString() == "Video scaling: Zoom" })
            assertEquals(AspectRatioFrameLayout.RESIZE_MODE_FIT, mode.value)
        } finally {
            instrumentation.runOnMainSync { activity.finish() }
        }
    }

    @Test(timeout = 30_000) fun playbackSpeedMenuOffersAccessibleCommonRates() {
        val activity = launch()
        val speed = mutableStateOf(1f)
        val expanded = mutableStateOf(false)
        try {
            instrumentation.runOnMainSync {
                activity.setContent {
                    DeterministicGlassTestTheme {
                        PlayerSpeedButton(
                            speed = speed.value,
                            expanded = expanded.value,
                            onMenuExpandedChange = { expanded.value = it },
                            onSpeedSelected = { speed.value = it },
                        )
                    }
                }
            }
            click(text("1×"))
            assertTrue(
                "Current speed is announced as selected on the menu item or its merged accessibility node",
                awaitCondition(2_000) { hasSelectedSemanticsOnLabelOrParent("1×") },
            )
            assertNotNull("Speed options appear after opening the control", awaitNode { it.text?.toString() == "1.25×" })
            captureSyntheticScreenshot("player-speed-menu")
            click(text("1.5×"))
            assertEquals(1.5f, speed.value)
        } finally {
            instrumentation.runOnMainSync { activity.finish() }
        }
    }

    @Test(timeout = 30_000) fun captionAppearanceExposesAccessibleControlsAndReset() {
        val activity = launch()
        val textSize = mutableFloatStateOf(com.mangoloads.player.ui.player.DEFAULT_CAPTION_TEXT_SIZE)
        val position = mutableFloatStateOf(com.mangoloads.player.ui.player.DEFAULT_CAPTION_BOTTOM_PADDING)
        val delay = mutableIntStateOf(com.mangoloads.player.ui.player.DEFAULT_CAPTION_DELAY_MS)
        val committedSize = AtomicReference(0f)
        val committedPosition = AtomicReference(0f)
        val committedDelay = AtomicReference(Int.MIN_VALUE)
        try {
            instrumentation.runOnMainSync {
                activity.setContent {
                    DeterministicGlassTestTheme {
                        com.mangoloads.player.ui.player.PlayerCaptionSettingsSheet(
                            textSize = textSize.floatValue,
                            bottomPadding = position.floatValue,
                            onTextSizeChange = { textSize.floatValue = it },
                            onTextSizeChangeFinished = { committedSize.set(it) },
                            onBottomPaddingChange = { position.floatValue = it },
                            onBottomPaddingChangeFinished = { committedPosition.set(it) },
                            subtitleDelayMs = delay.intValue,
                            onSubtitleDelayChange = { delay.intValue = it },
                            onSubtitleDelayChangeFinished = { committedDelay.set(it) },
                            onDismiss = {},
                        )
                    }
                }
            }
            assertNotNull("Caption appearance sheet opens", awaitNode {
                it.text?.toString() == context.getString(com.mangoloads.player.R.string.player_caption_appearance)
            })
            captureSyntheticScreenshot("caption-settings")
            val sizeControl = awaitNode {
                it.contentDescription?.toString() == context.getString(com.mangoloads.player.R.string.player_caption_size)
            }
            val positionControl = awaitNode {
                it.contentDescription?.toString() == context.getString(com.mangoloads.player.R.string.player_caption_position)
            }
            val delayControl = awaitNode {
                it.contentDescription?.toString() == context.getString(com.mangoloads.player.R.string.player_caption_delay)
            }
            assertNotNull("Subtitle size exposes an adjustable range", sizeControl.rangeInfo)
            assertNotNull("Subtitle height exposes an independent adjustable range", positionControl.rangeInfo)
            assertNotNull("Subtitle timing exposes an adjustable range", delayControl.rangeInfo)
            val args = Bundle().apply {
                putFloat(AccessibilityNodeInfo.ACTION_ARGUMENT_PROGRESS_VALUE, 0.075f)
            }
            val setProgressAction = AccessibilityNodeInfo.AccessibilityAction.ACTION_SET_PROGRESS.id
            assertTrue("Subtitle size slider accepts accessible progress", sizeControl.performAction(setProgressAction, args))
            assertTrue("Subtitle height slider accepts accessible progress", positionControl.performAction(setProgressAction, args))
            args.putFloat(AccessibilityNodeInfo.ACTION_ARGUMENT_PROGRESS_VALUE, 1.25f)
            assertTrue("Subtitle timing slider accepts accessible progress", delayControl.performAction(setProgressAction, args))
            assertEquals(0.075f, committedSize.get(), 0.001f)
            assertEquals(0.075f, committedPosition.get(), 0.001f)
            assertEquals(1_300, committedDelay.get())
            val reset = text(context.getString(com.mangoloads.player.R.string.player_caption_reset))
            assertTrue("Caption reset remains reachable above the navigation area", isInsideVisibleAppBounds(reset))
            click(reset)
            assertEquals(com.mangoloads.player.ui.player.DEFAULT_CAPTION_TEXT_SIZE, textSize.floatValue, 0.0001f)
            assertEquals(com.mangoloads.player.ui.player.DEFAULT_CAPTION_BOTTOM_PADDING, position.floatValue, 0.0001f)
            assertEquals(com.mangoloads.player.ui.player.DEFAULT_CAPTION_DELAY_MS, delay.intValue)
            assertEquals(com.mangoloads.player.ui.player.DEFAULT_CAPTION_DELAY_MS, committedDelay.get())
        } finally {
            instrumentation.runOnMainSync { activity.finish() }
        }
    }

    @Test(timeout = 40_000) fun legacyLocalLibraryGlassPreferenceSurvivesReopen() {
        val preferences = isolateUiPreferences()
        val files = listOf(DiscoveredLocalMedia("movie-A", "Aurora.2022.mp4", LocalMediaKind.VIDEO))
        fun install(activity: PreviewTestActivity) {
            instrumentation.runOnMainSync {
                activity.setContent {
                    DeterministicGlassTestTheme {
                        LocalLibraryContent(
                            LocalFolder("synthetic-tree", "Synthetic local folder"),
                            LibrarySessionState(tree = "synthetic-tree", media = files, hasCompletedScan = true),
                            CatalogueSnapshot("synthetic-tree", LocalCatalogue.build(files)),
                            onScan = {}, onCancel = {}, scanStillRunning = { false }, onChooseFolder = {},
                            onPlay = {},
                        )
                    }
                }
            }
        }
        var activity = launch()
        try {
            install(activity)
            awaitNode { it.text?.toString() == context.getString(com.mangoloads.player.R.string.catalogue_title) }
            screenshot("catalogue-glass-on")
            click(text("Manage"))
            assertNull("The production settings sheet must not route to a fake Glass demo", find {
                it.text?.toString() == "Glass preview" || it.contentDescription?.toString() == "Glass preview"
            })
            val announcedOn = context.getString(com.mangoloads.player.R.string.settings_glass_on)
            val announcedOff = context.getString(com.mangoloads.player.R.string.settings_glass_off)
            val glassSwitch = visibleGlassSetting()
            assertTrue("Glass switch announces its enabled state", glassSwitch.contentDescription?.toString()?.endsWith(", $announcedOn") == true)
            assertTrue("Glass starts enabled and announced; ${activeWindowSummary()}", glassSwitch.isCheckable && glassSwitch.isChecked)
            click(glassSwitch)
            assertTrue("Glass off preference is saved", awaitCondition(3_000) {
                !preferences.getBoolean(com.mangoloads.player.ui.glass.PlayerUiSettingsStore.GLASS_ENABLED_KEY, true)
            })
            assertTrue("Glass off state is announced", awaitCondition(3_000) {
                find {
                    it.contentDescription?.toString()?.let { label ->
                        label.startsWith("Liquid Glass effects,") && label.endsWith(", $announcedOff")
                    } == true
                }?.let { it.isCheckable && !it.isChecked } == true
            })
            assertTrue("Settings sheet dismisses through Android Back", automation.performGlobalAction(
                android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_BACK,
            ))
            val settingsHeading = context.getString(com.mangoloads.player.R.string.catalogue_settings)
            assertTrue("Back removes the settings sheet from the accessibility tree", awaitCondition(4_000) {
                find { it.text?.toString() == settingsHeading } == null
            })
            awaitNode { it.text?.toString() == "Manage" }
            screenshot("catalogue-glass-off")
            instrumentation.runOnMainSync { activity.finish() }
            activity = launch()
            install(activity)
            click(text("Manage"))
            val restoredSwitch = visibleGlassSetting()
            assertFalse("Glass off preference survives screen/activity recreation", preferences.getBoolean(
                com.mangoloads.player.ui.glass.PlayerUiSettingsStore.GLASS_ENABLED_KEY, true,
            ))
            assertTrue("Glass switch announces its restored disabled state", restoredSwitch.contentDescription?.toString()?.endsWith(", $announcedOff") == true)
            assertTrue("Restored Glass switch exposes its off state; ${activeWindowSummary()}", restoredSwitch.isCheckable && !restoredSwitch.isChecked)
            assertTrue(restoredSwitch.isClickable)
        } finally {
            instrumentation.runOnMainSync { activity.finish() }
        }
    }

    @Test(timeout = 45_000) fun legacyLocalLibrarySearchDetailsAndPlayUseIndexedIdentity() {
        val activity = launch()
        val files = listOf(
            DiscoveredLocalMedia("movie-A", "Aurora.2022.mp4", LocalMediaKind.VIDEO),
            DiscoveredLocalMedia("movie-B", "Blue.Harbour.2020.mkv", LocalMediaKind.VIDEO),
            DiscoveredLocalMedia("episode", "North.Star.S01E01.mkv", LocalMediaKind.VIDEO),
        )
        val played = AtomicReference<DiscoveredLocalMedia?>()
        try {
            instrumentation.runOnMainSync {
                activity.setContent {
                    DeterministicGlassTestTheme {
                        LocalLibraryContent(
                            LocalFolder("synthetic-tree", "Synthetic local folder"),
                            LibrarySessionState(tree = "synthetic-tree", media = files, hasCompletedScan = true),
                            CatalogueSnapshot("synthetic-tree", LocalCatalogue.build(files)),
                            onScan = {}, onCancel = {}, scanStillRunning = { false }, onChooseFolder = {},
                            onPlay = { played.set(it) },
                        )
                    }
                }
            }
            fun cardBounds(title: String): Rect {
                var target: AccessibilityNodeInfo? = titleCard(title)
                while (target != null && !target.isClickable) target = target.parent
                val card = checkNotNull(target) { "No clickable catalogue card for $title" }
                return Rect().also { card.getBoundsInScreen(it) }
            }
            val first = cardBounds("Aurora")
            val second = cardBounds("Blue Harbour")
            assertTrue("The cards are distinct side-by-side columns", first.right <= second.left)
            text("Shows")
            screenshot("catalogue")
            val input = awaitNode { it.className?.toString()?.contains("EditText") == true }
            assertTrue(input.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, Bundle().apply {
                putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, "2022")
            }))
            titleCard("Aurora")
            assertTrue(
                "Nonmatching title must disappear after the asynchronous edit",
                awaitCondition(10_000) { find { it.contentDescription?.toString()?.startsWith("Blue Harbour,") == true } == null },
            )
            assertNull(find { it.contentDescription?.toString()?.startsWith("Blue Harbour,") == true })
            screenshot("search")
            clickTitleCard("Aurora")
            text("Aurora.2022.mp4")
            val detailArtwork = awaitNode { it.contentDescription?.toString() == "Title artwork for Aurora" }
            val detailArtworkBounds = Rect()
            detailArtwork.getBoundsInScreen(detailArtworkBounds)
            assertTrue("Title details use a cinematic landscape hero", detailArtworkBounds.width() > detailArtworkBounds.height())
            screenshot("details")
            click(text("Close"))
            assertTrue("Close returns to the library without removing its item", awaitCondition(2_000) {
                find { it.text?.toString() == "Play video" } == null
            })
            clickTitleCard("Aurora")
            text("Aurora.2022.mp4")
            click(text("Play video"))
            assertTrue("Play action reaches the selected indexed file", awaitCondition(3_000) { played.get()?.documentId == "movie-A" })
            assertEquals("movie-A", played.get()?.documentId)
        } finally {
            instrumentation.runOnMainSync { activity.finish() }
        }
    }

    @Test(timeout = 35_000) fun productionCinemaSeriesDetailsPlaySelectedEpisode() {
        val activity = launch()
        val files = listOf(
            DiscoveredLocalMedia("episode-s2e1", "North.Star.S02E01.mkv", LocalMediaKind.VIDEO),
            DiscoveredLocalMedia("episode-s1e2", "North.Star.S01E02.mkv", LocalMediaKind.VIDEO),
            DiscoveredLocalMedia("episode-s1e1", "North.Star.S01E01.mkv", LocalMediaKind.VIDEO),
        )
        val played = AtomicReference<DiscoveredLocalMedia?>()
        try {
            setProductionCinema(activity, "synthetic-series-details", files) { played.set(it) }
            clickDockTab(2)
            assertTrue("Shows destination is selected", awaitCondition(5_000) {
                hasCommittedDockSelection(2)
            })
            clickTitleCard("North Star")
            revealByScrolling("Season 1 ▾")
            // The episode rail precedes the complete, independently accessible file list.
            click(revealByScrolling("Show all episode files"))
            revealByScrolling("Episode 1 · Play")
            revealByScrolling("Episode 2 · Play")
            click(revealByScrolling("Season 1 ▾", forward = false))
            click(text("Season 2"))
            text("Season 2 ▾")
            click(revealByScrolling("Show all episode files"))
            click(revealByScrolling("Episode 1 · Play"))
            assertTrue(
                "Episode button must play its indexed document",
                awaitCondition(3_000) { played.get()?.documentId == "episode-s2e1" },
            )
            assertEquals("episode-s2e1", played.get()?.documentId)
        } finally {
            instrumentation.runOnMainSync { activity.finish() }
        }
    }

    @Test(timeout = 55_000)
    fun productionSeriesKeepsBothUnconfirmedEpisodeFilesIndividuallyPlayable() {
        val activity = launch()
        val cutA = DiscoveredLocalMedia("episode-cut-a", "North.Star.S01E01.1080p.mkv", LocalMediaKind.VIDEO)
        val cutB = DiscoveredLocalMedia("episode-cut-b", "North.Star.S01E01.720p.mkv", LocalMediaKind.VIDEO)
        val next = DiscoveredLocalMedia("episode-next", "North.Star.S01E02.mp4", LocalMediaKind.VIDEO)
        val played = AtomicReference<DiscoveredLocalMedia?>()
        try {
            setProductionCinema(activity, "synthetic-episode-versions", listOf(cutA, cutB, next)) { played.set(it) }
            clickDockTab(2)
            assertTrue(awaitCondition(5_000) { hasCommittedDockSelection(2) })
            clickTitleCard("North Star")
            revealByScrolling("Season 1 ▾")
            click(revealByScrolling("Show all episode files"))
            val firstCopy = revealByScrolling(cutA.displayName)
            assertTrue("Ambiguous local files are explicitly labelled", find {
                it.isVisibleToUser && it.text?.toString() ==
                    context.getString(com.mangoloads.player.R.string.player_ambiguous_local_episode, 1)
            } != null)
            click(firstCopy)
            assertTrue("The first file gets its own playback action", awaitCondition(3_000) { played.get() == cutA })
            val secondCopy = revealByScrolling(cutB.displayName)
            captureSyntheticScreenshot("e07-episode-separate-copies")
            click(secondCopy)
            assertTrue("The second file gets a separate playback action", awaitCondition(3_000) { played.get() == cutB })
            click(revealByScrolling("Episode 2 · Play"))
            assertTrue("The next episode stays separately available", awaitCondition(3_000) { played.get() == next })
        } catch (failure: Throwable) {
            runCatching { captureSyntheticScreenshot("e07-episode-separate-failed", settleMs = 0) }
            throw failure
        } finally {
            instrumentation.runOnMainSync { activity.finish() }
        }
    }

    @Test(timeout = 25_000) fun legacyLocalLibraryFolderForgetCancellationDoesNotDelete() {
        val activity = launch()
        val files = listOf(DiscoveredLocalMedia("movie-A", "Aurora.2022.mp4", LocalMediaKind.VIDEO))
        val forgotten = AtomicInteger(0)
        try {
            instrumentation.runOnMainSync {
                activity.setContent {
                    DeterministicGlassTestTheme {
                        LocalLibraryContent(
                            LocalFolder("synthetic-tree", "Synthetic local folder"),
                            LibrarySessionState(tree = "synthetic-tree", media = files, hasCompletedScan = true),
                            CatalogueSnapshot("synthetic-tree", LocalCatalogue.build(files)),
                            onScan = {}, onCancel = {}, scanStillRunning = { false }, onChooseFolder = {},
                            onPlay = {}, onForgetFolder = { forgotten.incrementAndGet() },
                        )
                    }
                }
            }
            click(text("Manage"))
            click(text("Remove folder from brrPlayer"))
            text("Remove this library?")
            text("brrPlayer will remove its saved library index, playback resume points and folder access. Your original videos and subtitles stay in the folder and will not be deleted.")
            click(text("Keep library"))
            assertEquals("Cancel must leave the library connected", 0, forgotten.get())
            click(text("Remove folder from brrPlayer"))
            click(text("Remove from brrPlayer"))
            assertEquals("Only explicit confirmation starts removal", 1, forgotten.get())
        } finally {
            instrumentation.runOnMainSync { activity.finish() }
        }
    }

    @Test(timeout = 25_000) fun legacyLocalLibraryTitleDetailsDoNotOfferRemoteActions() {
        val activity = launch()
        val file = DiscoveredLocalMedia("movie-A", "Aurora.2022.mp4", LocalMediaKind.VIDEO)
        try {
            instrumentation.runOnMainSync {
                activity.setContent {
                    DeterministicGlassTestTheme {
                        LocalLibraryContent(
                            LocalFolder("synthetic-tree", "Synthetic local folder"),
                            LibrarySessionState(tree = "synthetic-tree", media = listOf(file), hasCompletedScan = true),
                            CatalogueSnapshot("synthetic-tree", LocalCatalogue.build(listOf(file))),
                            onScan = {}, onCancel = {}, scanStillRunning = { false }, onChooseFolder = {},
                            onPlay = {},
                        )
                    }
                }
            }
            clickTitleCard("Aurora")
            screenshot("offline-details")
            text("Aurora")
            text("2022")
            text("Play video")
            assertNull("Details must not expose network lookup or metadata settings", find {
                val label = (it.text?.toString().orEmpty() + " " + it.contentDescription?.toString().orEmpty())
                label.contains("TMDB", ignoreCase = true) || label.contains("metadata", ignoreCase = true)
            })
        } finally {
            instrumentation.runOnMainSync { activity.finish() }
        }
    }

    @Test(timeout = 30_000) fun legacyLocalLibraryHideExplainsOriginalFilesStayUntouched() {
        val activity = launch()
        val file = DiscoveredLocalMedia("movie-A", "Aurora.2022.mp4", LocalMediaKind.VIDEO)
        val hidden = AtomicReference<LocalTitle?>()
        try {
            instrumentation.runOnMainSync {
                activity.setContent {
                    DeterministicGlassTestTheme {
                        LocalLibraryContent(
                            LocalFolder("synthetic-tree", "Synthetic local folder"),
                            LibrarySessionState(tree = "synthetic-tree", media = listOf(file), hasCompletedScan = true),
                            CatalogueSnapshot("synthetic-tree", LocalCatalogue.build(listOf(file))),
                            onScan = {}, onCancel = {}, scanStillRunning = { false }, onChooseFolder = {},
                            onPlay = {}, onHideTitle = { hidden.set(it) },
                        )
                    }
                }
            }
            clickLastClickableLabel("Movies")
            assertTrue("Movies destination is selected", awaitCondition(3_000) {
                hasSelectedSemanticsOnLabelOrParent("Movies")
            })
            clickTitleCard("Aurora")
            text("Play video") // Unique details-sheet control; avoids matching the Home shelf title.
            val expectedPaneTitle = context.getString(R.string.catalogue_detail_pane_title, "Aurora")
            assertTrue("Details exposes its title as an accessible pane", awaitCondition(2_000) {
                find { it.paneTitle?.toString() == expectedPaneTitle } != null
            })
            revealByScrolling("Hide from brrPlayer")
            click(text("Hide from brrPlayer"))
            text("Hide this title?")
            awaitNode { it.text?.toString()?.contains("original video files and subtitles stay untouched") == true }
            assertNull("Dismissal must not hide the title", hidden.get())
            click(text("Keep library"))
            assertNull(hidden.get())
            assertTrue("Canceling the hide confirmation returns to the open details pane", awaitCondition(3_000) {
                find { it.text?.toString() == "Hide this title?" } == null &&
                    find { it.text?.toString() == "Play video" && isInsideVisibleAppBounds(it) } != null
            })

            revealByScrolling("Hide from brrPlayer")
            click(text("Hide from brrPlayer"))
            click(text("Hide title"))
            assertTrue("Confirming passes the indexed title to the app-owned hide action", awaitCondition(2_000) {
                hidden.get()?.key == "file:movie-A"
            })
            assertEquals("Aurora.2022.mp4", file.displayName)
        } finally {
            instrumentation.runOnMainSync { activity.finish() }
        }
    }

    @Test(timeout = 30_000) fun legacyLocalLibraryHiddenItemsCanRestoreTheIndexedTitle() {
        val activity = launch()
        val file = DiscoveredLocalMedia("movie-A", "Aurora.2022.mp4", LocalMediaKind.VIDEO)
        val title = LocalCatalogue.build(listOf(file)).single()
        val restored = AtomicReference<LocalTitle?>()
        try {
            instrumentation.runOnMainSync {
                activity.setContent {
                    DeterministicGlassTestTheme {
                        LocalLibraryContent(
                            LocalFolder("synthetic-tree", "Synthetic local folder"),
                            LibrarySessionState(tree = "synthetic-tree", media = emptyList(), hasCompletedScan = true),
                            CatalogueSnapshot("synthetic-tree", emptyList()),
                            onScan = {}, onCancel = {}, scanStillRunning = { false }, onChooseFolder = {},
                            onPlay = {}, hiddenTitles = listOf(title), onRestoreTitle = { restored.set(it) },
                        )
                    }
                }
            }
            click(text("Manage"))
            click(text("Hidden items (1)"))
            text("These titles are hidden only in brrPlayer. Restore one to show it in your library again.")
            click(text("Restore"))
            assertEquals("file:movie-A", restored.get()?.key)
            assertEquals("The restore operation receives the same local identity", file.documentId, restored.get()?.files?.single()?.documentId)
        } finally {
            instrumentation.runOnMainSync { activity.finish() }
        }
    }

    @Test(timeout = 25_000) fun legacyLocalLibraryAllHiddenStateOffersRestore() {
        val activity = launch()
        val file = DiscoveredLocalMedia("movie-A", "Aurora.2022.mp4", LocalMediaKind.VIDEO)
        val hiddenTitle = LocalCatalogue.build(listOf(file)).single()
        val restored = AtomicReference<LocalTitle?>()
        try {
            instrumentation.runOnMainSync {
                activity.setContent {
                    DeterministicGlassTestTheme {
                        LocalLibraryContent(
                            LocalFolder("synthetic-tree", "Synthetic local folder"),
                            LibrarySessionState(tree = "synthetic-tree", media = emptyList(), hasCompletedScan = true),
                            CatalogueSnapshot("synthetic-tree", emptyList()),
                            onScan = {}, onCancel = {}, scanStillRunning = { false }, onChooseFolder = {},
                            onPlay = {}, hiddenTitles = listOf(hiddenTitle), onRestoreTitle = { restored.set(it) },
                        )
                    }
                }
            }
            text("All your indexed titles are hidden from this library.")
            click(text("View hidden titles"))
            text("Hidden items")
            click(text("Restore"))
            assertEquals("file:movie-A", restored.get()?.key)
        } finally {
            instrumentation.runOnMainSync { activity.finish() }
        }
    }

    @Test(timeout = 25_000) fun legacyLocalLibraryCancelledScanKeepsCachedLibraryAvailable() {
        val activity = launch()
        val file = DiscoveredLocalMedia("movie-A", "Aurora.2022.mp4", LocalMediaKind.VIDEO)
        val played = AtomicReference<String?>()
        try {
            instrumentation.runOnMainSync {
                activity.setContent {
                    DeterministicGlassTestTheme {
                        LocalLibraryContent(
                            LocalFolder("synthetic-tree", "Synthetic local folder"),
                            LibrarySessionState(
                                tree = "synthetic-tree",
                                media = listOf(file),
                                hasCompletedScan = true,
                                wasCancelled = true,
                            ),
                            CatalogueSnapshot("synthetic-tree", LocalCatalogue.build(listOf(file))),
                            onScan = {}, onCancel = {}, scanStillRunning = { false }, onChooseFolder = {},
                            onPlay = { played.set(it.documentId) },
                        )
                    }
                }
            }
            text(context.getString(com.mangoloads.player.R.string.library_scan_cancelled))
            text("Aurora")
            assertNull("A completed cancellation should not still announce scanning", find {
                it.text?.toString() == context.getString(com.mangoloads.player.R.string.library_scan_progress)
            })
            clickTitleCard("Aurora")
            click(text("Play video"))
            assertEquals("movie-A", played.get())
        } finally {
            instrumentation.runOnMainSync { activity.finish() }
        }
    }

    @Test(timeout = 35_000) fun legacyLocalLibraryNavigationAndPlaybackContract() {
        val activity = launch()
        val files = listOf(
            DiscoveredLocalMedia("movie-A", "Aurora.2022.mp4", LocalMediaKind.VIDEO),
            DiscoveredLocalMedia("episode-A", "North.Star.S01E01.mkv", LocalMediaKind.VIDEO),
        )
        val playedDocument = AtomicReference<String?>()
        try {
            instrumentation.runOnMainSync {
                activity.setContent {
                    DeterministicGlassTestTheme {
                        LocalLibraryContent(
                            LocalFolder("synthetic-tree", "Synthetic local folder"),
                            LibrarySessionState(tree = "synthetic-tree", media = files, hasCompletedScan = true),
                            CatalogueSnapshot("synthetic-tree", LocalCatalogue.build(files)),
                            onScan = {}, onCancel = {}, scanStillRunning = { false }, onChooseFolder = {},
                            onPlay = { playedDocument.set(it.documentId) },
                            resumePositions = mapOf("episode-A" to PlaybackResumePoint(10_000L, 60_000L, 123L)),
                        )
                    }
                }
            }
            text("FROM YOUR LIBRARY")
            val featurePlay = text("Play")
            click(featurePlay)
            assertEquals("movie-A", playedDocument.get())
            // Home is lazy: the Continue Watching shelf can keep the Movies row offscreen.
            // The filtered Movies screen below owns the card visibility assertion.
            assertTrue("Home is selected initially", hasSelectedSemanticsOnLabelOrParent("Home"))
            val tabs = (0..3).map { index ->
                Rect().also { awaitNode { it.viewIdResourceName == dockTabId(index) }.getBoundsInScreen(it) }
            }
            assertTrue("Legacy Glass dock stays inside the visible safe app bounds", isInsideVisibleAppBounds(
                awaitNode { it.viewIdResourceName == dockTabId(0) },
            ))
            assertTrue("Legacy dock tabs have visible bounds", tabs.all { it.width() > 0 && it.height() > 0 })
            assertTrue("Legacy dock tabs do not overlap", tabs.zipWithNext().all { (left, right) -> left.right <= right.left })
            screenshot("catalogue-glass-home")

            val continueHeading = context.getString(com.mangoloads.player.R.string.catalogue_shelf_continue_watching)
            for (attempt in 0 until 10) {
                if (find { it.text?.toString() == continueHeading } != null) break
                assertTrue("Home list should scroll vertically to Continue Watching; ${activeWindowSummary()}", scrollLargestVerticalCatalogueForward())
                SystemClock.sleep(100)
            }
            val continueCardDescription = "Continue watching North Star, S01 · E01 · 0:10"
            for (attempt in 0 until 8) {
                if (find { it.contentDescription?.toString() == continueCardDescription } != null) break
                assertTrue("Home list should scroll the resume card into view; ${activeWindowSummary()}", scrollLargestVerticalCatalogueForward())
                SystemClock.sleep(100)
            }
            assertTrue("Continue card describes the resumed episode and play position", awaitCondition(3_000) {
                find { it.contentDescription?.toString() == continueCardDescription } != null
            })
            screenshot("continue-watching")
            clickLastClickableLabel(continueCardDescription)
            assertEquals("Continue Watching opens the indexed episode", "episode-A", playedDocument.get())
            // This legacy fixture uses the shared bar's inline layout. The inline
            // group has different semantics and can be taller than an expanded
            // tab, so identify its actual destinations instead of comparing heights.
            fun legacyInline(): Boolean = find {
                it.stateDescription?.toString() == "Compact navigation"
            } != null
            fun legacyExpanded(): Boolean = find {
                it.stateDescription?.toString() == "Expanded navigation"
            } != null
            for (attempt in 0 until 4) {
                if (awaitCondition(500) { legacyInline() }) break
                assertTrue("Catalogue accepts a real upward swipe", swipeLargestVerticalCatalogue(upward = true))
                SystemClock.sleep(100)
            }
            assertTrue("Legacy dock collapses while scrolling down", awaitCondition(3_000) {
                legacyInline()
            })
            screenshot("dock-collapsed")
            for (attempt in 0 until 4) {
                if (awaitCondition(500) { legacyExpanded() }) break
                assertTrue("Home catalogue accepts a real reverse swipe", swipeLargestVerticalCatalogue(upward = false))
                SystemClock.sleep(100)
            }
            assertTrue("Legacy dock expands on reverse scroll", awaitCondition(3_000) {
                legacyExpanded()
            })

            clickLastClickableLabel("Movies")
            assertTrue("Movies selection filters the catalogue", awaitCondition(3_000) {
                find { it.contentDescription?.toString()?.startsWith("Aurora,") == true } != null &&
                    find { it.contentDescription?.toString()?.startsWith("North Star,") == true } == null
            })
            assertTrue("Movies tab exposes selected semantics; ${activeWindowSummary()}", awaitCondition(3_000) {
                hasSelectedSemanticsOnLabelOrParent("Movies")
            })
            screenshot("movies")
            val titleNode = titleCard("Aurora")
            var cardNode: AccessibilityNodeInfo? = titleNode
            while (cardNode != null && !cardNode.isClickable) cardNode = cardNode.parent
            val artworkBounds = Rect()
            checkNotNull(cardNode) { "The title must remain accessible on its movie card" }.getBoundsInScreen(artworkBounds)
            assertTrue("Movie card artwork uses a portrait composition; bounds=$artworkBounds", artworkBounds.height() >= artworkBounds.width() * 1.4f)

            clickLastClickableLabel("Shows")
            assertTrue("Shows selection filters the catalogue", awaitCondition(3_000) {
                find { it.contentDescription?.toString()?.startsWith("North Star,") == true } != null &&
                    find { it.contentDescription?.toString()?.startsWith("Aurora,") == true } == null
            })
            assertTrue("Shows tab exposes selected semantics", awaitCondition(3_000) {
                hasSelectedSemanticsOnLabelOrParent("Shows")
            })

            clickLastClickableLabel("Search")
            assertTrue("Search destination focuses the accessible title field", awaitCondition(3_000) {
                find { it.className?.toString()?.contains("EditText") == true }?.isFocused == true
            })
        } finally {
            instrumentation.runOnMainSync { activity.finish() }
        }
    }

    @Test(timeout = 30_000) fun productionCinemaNavigationUsesVisibleDestinationsAndKeepsSelectionState() {
        val activity = launch()
        val files = listOf(
            DiscoveredLocalMedia("cinema-movie", "Aurora.2022.mp4", LocalMediaKind.VIDEO),
            DiscoveredLocalMedia("cinema-episode", "North.Star.S01E01.mkv", LocalMediaKind.VIDEO),
        )
        try {
            setProductionCinema(activity, "synthetic-production-navigation", files)
            assertTrue("Home starts selected", awaitCondition(5_000) { hasCommittedDockSelection(0) })
            clickDockTab(1)
            assertTrue("Movies shows the movie and excludes the series", awaitCondition(3_000) {
                find { it.contentDescription?.toString()?.startsWith("Aurora,") == true } != null &&
                    find { it.contentDescription?.toString()?.startsWith("North Star,") == true } == null
            })
            assertTrue("Movies selection is committed", awaitCondition(5_000) { hasCommittedDockSelection(1) })

            clickDockTab(2)
            assertTrue("Shows exposes the indexed series", awaitCondition(3_000) {
                find { it.contentDescription?.toString()?.startsWith("North Star,") == true } != null
            })
            assertTrue("Shows selection is committed", awaitCondition(5_000) { hasCommittedDockSelection(2) })

            clickDockTab(3)
            assertTrue("Search focuses its accessible field", awaitCondition(3_000) {
                find { it.className?.toString()?.contains("EditText") == true }?.isFocused == true
            })
            // The production dock intentionally hides while the IME is visible.
            dismissKeyboard(activity)
            assertTrue("Search selection is committed after IME dismissal; ${activeWindowSummary()}",
                awaitCondition(5_000) { hasCommittedDockSelection(3) })
        } finally {
            instrumentation.runOnMainSync { activity.finish() }
        }
    }

    @Test(timeout = 60_000)
    fun selectedHomeActivationExpandsThenReturnsThenRefreshesExactlyOnce() {
        val activity = launch()
        val scans = AtomicInteger()
        val files = (1..20).map { number ->
            DiscoveredLocalMedia("home-activation-$number", "Activation Film $number 2024.mp4", LocalMediaKind.VIDEO)
        }
        try {
            enableAutomationViewIds()
            isolateUiPreferences()
            instrumentation.runOnMainSync {
                activity.setContent {
                    DeterministicGlassTestTheme {
                        com.mangoloads.player.ui.cinema.CinemaLibrary(
                            tree = "synthetic-home-activation",
                            folderName = "Synthetic activation fixture",
                            titles = LocalCatalogue.build(files),
                            onPlay = {},
                            onScan = { scans.incrementAndGet() },
                        )
                    }
                }
            }
            fun position() = find { it.viewIdResourceName == "cinema-catalogue-HOME" }
                ?.stateDescription?.toString()
            fun tapHome() {
                val node = awaitNode { it.viewIdResourceName == dockTabId(0) && it.isVisibleToUser }
                val bounds = Rect().also(node::getBoundsInScreen)
                ParcelFileDescriptor.AutoCloseInputStream(
                    automation.executeShellCommand("input tap ${bounds.centerX()} ${bounds.centerY()}"),
                ).use { it.readBytes() }
            }
            assertTrue(awaitCondition(5_000) { visibleDockTabs().size == 4 && position() == "Dock scroll 0:0" })
            repeat(2) { assertTrue(swipeProductionHome(upward = true)) }
            assertTrue(awaitCondition(5_000) { visibleDockTabs().size == 2 && position() != "Dock scroll 0:0" })
            var previous: String? = null
            var stableSamples = 0
            assertTrue("Home scroll settles before activation", awaitCondition(10_000) {
                val current = position()
                stableSamples = if (current != null && current == previous) stableSamples + 1 else 0
                previous = current
                stableSamples >= 16
            })
            val retained = checkNotNull(previous)
            tapHome()
            assertTrue("Selected compact Home expands without resetting content at $retained; current=${position()}",
                awaitCondition(5_000) { visibleDockTabs().size == 4 && position() == retained })
            assertEquals(0, scans.get())
            captureSyntheticScreenshot("round2-home-expanded-in-place", settleMs = 0)
            tapHome()
            assertTrue("Second Home activation returns to the actual top",
                awaitCondition(5_000) { position() == "Dock scroll 0:0" && visibleDockTabs().size == 4 })
            assertEquals(0, scans.get())
            tapHome()
            assertTrue("Next activation after arrival requests one refresh",
                awaitCondition(2_000) { scans.get() == 1 })
            captureSyntheticScreenshot("round2-home-restored-top", settleMs = 0)
            assertEquals(1, scans.get())
        } finally { instrumentation.runOnMainSync { activity.finish() } }
    }

    @Test(timeout = 180_000)
    fun productionDockHomeExpandsOnlyAtActualTop() = exerciseProductionDockBoundary(0, "HOME")

    @Test(timeout = 180_000)
    fun productionDockMoviesExpandsOnlyAtActualTop() = exerciseProductionDockBoundary(1, "MOVIES")

    @Test(timeout = 180_000)
    fun productionDockShowsExpandsOnlyAtActualTop() = exerciseProductionDockBoundary(2, "SHOWS")

    @Test(timeout = 180_000)
    fun productionDockSearchExpandsOnlyAtActualTop() = exerciseProductionDockBoundary(3, "SEARCH")

    /** Separate activity/fixture lifetimes keep the four real destination journeys diagnosable. */
    private fun exerciseProductionDockBoundary(index: Int, tag: String) {
        val activity = launch()
        val files = (1..14).flatMap { number ->
            listOf(
                DiscoveredLocalMedia("dock-film-$number", "Dock Film $number 2024.mp4", LocalMediaKind.VIDEO),
                DiscoveredLocalMedia("dock-show-$number", "Dock Show $number.S01E01.mkv", LocalMediaKind.VIDEO),
            )
        }
        try {
            setProductionCinema(activity, "synthetic-production-dock-$tag", files)
            fun expect(destination: Int, compact: Boolean) {
                val expected = if (compact) setOf(dockTabId(if (destination == 3) 0 else destination), dockTabId(3))
                    else (0..3).map(::dockTabId).toSet()
                val reached = awaitCondition(15_000) {
                    val tabs = visibleDockTabs()
                    tabs.size == expected.size && tabs.map { it.viewIdResourceName }.toSet() == expected &&
                        hasCommittedDockSelection(destination)
                }
                if (!reached) {
                    captureSyntheticScreenshot("production-dock-$tag-expected-state-failed", settleMs = 0)
                    fail("Expected destination=$destination compact=$compact; ${activeWindowSummary()}")
                }
            }
            fun position(route: String): Pair<Int, Int>? {
                val description = find { it.viewIdResourceName == "cinema-catalogue-$route" }
                    ?.stateDescription?.toString()?.removePrefix("Dock scroll ") ?: return null
                val parts = description.split(':')
                return if (parts.size == 2) {
                    val item = parts[0].toIntOrNull() ?: return null
                    val offset = parts[1].toIntOrNull() ?: return null
                    item to offset
                } else null
            }
            fun stablePosition(route: String): Pair<Int, Int> {
                var previous: Pair<Int, Int>? = null
                var samples = 0
                assertTrue("The actual $route scroll position settles", awaitCondition(5_000) {
                    val now = position(route)
                    samples = if (now != null && now == previous) samples + 1 else 0
                    previous = now
                    samples >= 4
                })
                return checkNotNull(previous)
            }
            fun milestone(stage: String) {
                android.util.Log.i("CinemaUiTest", "Dock $tag $stage position=${position(tag)}")
            }
            fun swipe(
                route: String, upward: Boolean, duration: Int, partial: Boolean = false,
                homeGutter: Boolean = false,
            ) {
                var measured: Rect? = null
                assertTrue("The $route viewport is visible", awaitCondition(8_000) {
                    measured = freshVisibleBounds("cinema-catalogue-$route")
                    measured != null
                })
                val viewport = checkNotNull(measured)
                val screen = activeScreenBounds()
                val margin = maxOf(12, screen.height() / 30)
                val fieldBottom = if (route == "SEARCH") searchFieldBounds()?.bottom ?: viewport.top else viewport.top
                val top = maxOf(viewport.top + screen.height() / 5, fieldBottom + margin)
                val bottom = minOf(viewport.bottom - margin, screen.bottom - screen.height() / 4)
                assertTrue("Usable scroll viewport $viewport field=$fieldBottom", bottom - top > 60)
                val start = if (upward) bottom else top
                val travel = if (partial) (bottom - top) / 3 else bottom - top
                val end = if (upward) start - travel else start + travel
                // Cover both an artwork-column drag and the outer Home list gutter. The
                // latter is inside the tagged LazyColumn but outside the clickable cards.
                val x = if (homeGutter && route == "HOME") {
                    viewport.left + maxOf(8, (12 * context.resources.displayMetrics.density).toInt())
                } else viewport.centerX()
                android.util.Log.i("CinemaUiTest", "Dock $route swipe x=$x start=$start end=$end duration=$duration position=${position(route)}")
                val output = ParcelFileDescriptor.AutoCloseInputStream(
                    automation.executeShellCommand("input swipe $x $start $x $end $duration"),
                ).bufferedReader().use { it.readText().trim() }
                assertTrue("Android input swipe reported an error: $output", output.isEmpty())
                android.util.Log.i("CinemaUiTest", "Dock $route swipe injected")
            }
            fun enterSearch(populate: Boolean) {
                clickDockTab(3)
                val input = awaitNode { it.className?.toString()?.contains("EditText") == true && it.isFocused }
                if (populate) {
                    assertTrue(input.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, Bundle().apply {
                        putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, "Dock")
                    }))
                    assertTrue(awaitCondition(5_000) {
                        find { it.contentDescription?.toString()?.startsWith("Dock Film", true) == true } != null
                    })
                }
                dismissKeyboard(activity)
            }
            val atTop = 0 to 0
            if (index == 3) enterSearch(populate = true) else if (index != 0) clickDockTab(index)
            assertTrue("Actual list starts at its leading boundary", awaitCondition(5_000) { position(tag) == atTop })
            expect(index, false)
            milestone("expanded at top")
            if (index == 0) {
                val profileLabel = awaitNode {
                    it.contentDescription?.toString() == "Open profile" && it.isVisibleToUser
                }
                val labelBounds = Rect().also(profileLabel::getBoundsInScreen)
                // The accessibility label may be a child of the same-size action node.
                val profile = checkNotNull(generateSequence(profileLabel) { it.parent }.firstOrNull {
                    it.isVisibleToUser && it.isEnabled && it.isClickable &&
                        Rect().also(it::getBoundsInScreen) == labelBounds &&
                        it.actionList.any { action -> action.id == AccessibilityNodeInfo.ACTION_CLICK }
                }) { "Profile label does not identify a matching accessible action" }
                val profileBounds = Rect().also(profile::getBoundsInScreen)
                val targetPx = (48 * context.resources.displayMetrics.density).toInt() - 1
                assertTrue("The thin visual rim must not shrink the profile action", profileBounds.width() >= targetPx &&
                    profileBounds.height() >= targetPx)
                captureSyntheticScreenshot("production-profile-rim", settleMs = 0)
                val hero = awaitNode { it.contentDescription?.toString() == "Title details" }
                val bounds = Rect().also(hero::getBoundsInScreen)
                val first = awaitNode { it.contentDescription?.toString() == "Spotlight page 1 of 6" }
                assertTrue(isInsideVisibleAppBounds(first))
                ParcelFileDescriptor.AutoCloseInputStream(
                    automation.executeShellCommand("input swipe ${bounds.centerX() + 90} ${bounds.centerY()} ${bounds.centerX() - 90} ${bounds.centerY()} 260"),
                ).use { it.readBytes() }
                awaitNode { it.contentDescription?.toString() == "Spotlight page 2 of 6" }
                assertEquals("Horizontal artwork movement cannot displace the vertical list", atTop, stablePosition(tag))
                expect(index, false)
                milestone("horizontal pager changed page without dock collapse")
            }

            // Move deep enough for a genuine reversal away from the leading boundary.
            repeat(3) { swipe(tag, true, 650) }
            val deep = stablePosition(tag)
            assertNotEquals("Real content left the top", atTop, deep)
            expect(index, true)
            SystemClock.sleep(400)
            expect(index, true)
            captureSyntheticScreenshot("production-dock-$tag-compact", settleMs = 0)
            milestone("stationary compact")

            swipe(tag, false, 650, partial = true)
            val partial = stablePosition(tag)
            assertTrue("Partial upward movement displaces content without reaching top; deep=$deep current=$partial",
                partial != deep && partial != atTop)
            expect(index, true)
            captureSyntheticScreenshot("production-dock-$tag-partial-reverse", settleMs = 0)
            milestone("partial reverse remains compact")

            swipe(tag, true, 650)
            expect(index, true)
            val secondDeep = stablePosition(tag)
            swipe(tag, false, 650, partial = true, homeGutter = index == 0)
            // Do not treat four unchanged accessibility reads immediately after the
            // injection as a legitimate new settled position.
            if (!awaitCondition(2_000) { position(tag)?.let { it != secondDeep } == true }) {
                captureSyntheticScreenshot("production-dock-$tag-repeated-reverse-no-motion", settleMs = 0)
                fail("Repeated reversal did not move content; before=$secondDeep current=${position(tag)}")
            }
            val secondPartial = stablePosition(tag)
            if (secondPartial == secondDeep || secondPartial == atTop) {
                captureSyntheticScreenshot("production-dock-$tag-repeated-reverse-unexpected", settleMs = 0)
            }
            assertTrue("Repeated reversal remains away from top; before=$secondDeep after=$secondPartial",
                secondPartial != secondDeep && secondPartial != atTop)
            expect(index, true)
            if (index == 0) captureSyntheticScreenshot("production-dock-HOME-repeated-reverse", settleMs = 0)
            milestone("repeated reversal")

            // A short, fast upward-content fling must stop short of the real top.
            swipe(tag, true, 650)
            val flingStart = stablePosition(tag)
            swipe(tag, false, 110, partial = true)
            val flingEnd = stablePosition(tag)
            assertTrue("Short return fling must move content and stop before top; start=$flingStart end=$flingEnd",
                flingEnd != flingStart && flingEnd != atTop)
            expect(index, true)
            milestone("short return fling remains compact")

            // Real route round trip, not clicking the already selected Role.Tab.
            // Compose deliberately removes ACTION_CLICK on selected tabs.
            val retained = stablePosition(tag)
            if (index == 3) {
                clickDockTab(0)
                assertEquals("Home destination is genuinely at top", atTop, stablePosition("HOME"))
                expect(0, false)
                enterSearch(populate = false)
                assertTrue("Search query survives the navigation round trip", awaitCondition(5_000) {
                    find { it.className?.toString()?.contains("EditText") == true && it.text?.toString() == "Dock" } != null
                })
            } else {
                enterSearch(populate = false)
                assertEquals("Search destination is genuinely at top", atTop, stablePosition("SEARCH"))
                expect(3, false)
                clickDockTab(index)
            }
            assertEquals("Returning to the destination retains its actual list position", retained, stablePosition(tag))
            // Explicit Home entry has priority, unlike passive top-only scrolling.
            // Other destinations retain their compact deep restoration.
            expect(index, index != 0)
            captureSyntheticScreenshot("production-dock-$tag-retained", settleMs = 0)
            milestone("navigation restored non-top position")

            for (attempt in 0 until 10) {
                if (position(tag) == atTop) break
                swipe(tag, false, 160)
            }
            assertTrue("Actual top reached before expansion", awaitCondition(5_000) { position(tag) == atTop })
            expect(index, false)
            captureSyntheticScreenshot("production-dock-$tag-expanded", settleMs = 0)
            milestone("restored expanded at actual top")
        } finally {
            instrumentation.runOnMainSync { activity.finish() }
        }
    }

    @Test(timeout = 45_000) fun searchFieldFloatsOverResultsAndReturnsWithReverseScroll() {
        val activity = launch()
        val files = (1..20).map { index ->
            DiscoveredLocalMedia("search-$index", "Film $index 2024.mp4", LocalMediaKind.VIDEO)
        }
        try {
            setProductionCinema(activity, "synthetic-search", files)
            clickDockTab(3)
            assertTrue("Production Search initially focuses its title field", awaitCondition(3_000) {
                find { it.className?.toString()?.contains("EditText") == true }?.isFocused == true
            })
            val input = awaitNode { it.className?.toString()?.contains("EditText") == true }
            assertTrue(input.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, Bundle().apply {
                putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, "Film")
            }))
            assertTrue("Search results are populated before scrolling; ${activeWindowSummary()}", awaitCondition(5_000) {
                find { it.contentDescription?.toString()?.startsWith("Film 1,") == true } != null
            })
            dismissKeyboard(activity)
            val searchDockRestored = awaitCondition(5_000) {
                find { it.className?.toString()?.contains("EditText") == true && it.isVisibleToUser } != null &&
                    find { it.contentDescription?.toString()?.startsWith("Film 1,") == true } != null &&
                    hasCommittedDockSelection(3)
            }
            if (!searchDockRestored) captureSyntheticScreenshot("search-ime-dismissal-failed", settleMs = 0)
            assertTrue("Dismissing the keyboard keeps Search selected and restores its dock; ${activeWindowSummary()}",
                searchDockRestored)
            assertTrue("Production Search viewport and field are visible; ${activeWindowSummary()}", awaitCondition(5_000) {
                freshVisibleBounds("cinema-catalogue-SEARCH") != null && searchFieldBounds() != null &&
                    firstSearchPosterBounds() != null
            })
            val resting = checkNotNull(searchFieldBounds())
            val firstPoster = checkNotNull(firstSearchPosterBounds())
            captureSyntheticScreenshot("search-resting")

            fun resultsMoved(): Boolean {
                val first = firstSearchPosterBounds()
                return if (first != null) first.top < firstPoster.top - 12
                else find { it.contentDescription?.toString()?.matches(Regex("Film [0-9]+,.*")) == true && it.isVisibleToUser } != null
            }
            var moved = false
            for (attempt in 0 until 5) {
                if (awaitCondition(2_000) {
                    (searchFieldBounds()?.top ?: resting.top) < resting.top - 12 && resultsMoved()
                }) { moved = true; break }
                if (!swipeProductionSearch(upward = true)) {
                    // A transition can invalidate a node between measurements; re-check the
                    // actual outcome rather than treating a missing forward action as failure.
                    moved = awaitCondition(2_000) {
                        (searchFieldBounds()?.top ?: resting.top) < resting.top - 12 && resultsMoved()
                    }
                    break
                }
            }
            moved = moved || awaitCondition(2_000) {
                (searchFieldBounds()?.top ?: resting.top) < resting.top - 12 && resultsMoved()
            }
            captureSyntheticScreenshot("search-after-scroll", settleMs = 0)
            val floating = searchFieldBounds()
            val coordinateTrace = find { it.contentDescription?.toString()?.startsWith("G21 trace ") == true }
                ?.contentDescription?.toString() ?: "not emitted by the app debug build"
            assertTrue("The live Search field and results move upward; resting=$resting floating=$floating; $coordinateTrace; ${activeWindowSummary()}",
                moved)
            val pinned = checkNotNull(floating)
            assertTrue("The pinned field remains fully inside the visible app viewport",
                activeScreenBounds().contains(pinned))
            captureSyntheticScreenshot("search-floating")

            fun restored(): Boolean {
                val field = searchFieldBounds() ?: return false
                val first = firstSearchPosterBounds() ?: return false
                return kotlin.math.abs(field.top - resting.top) <= 8 &&
                    kotlin.math.abs(first.top - firstPoster.top) <= 12
            }
            var returned = false
            for (attempt in 0 until 5) {
                if (awaitCondition(2_000) { restored() }) { returned = true; break }
                if (!swipeProductionSearch(upward = false)) {
                    returned = awaitCondition(2_000) { restored() }
                    break
                }
            }
            returned = returned || awaitCondition(2_000) { restored() }
            if (!returned) captureSyntheticScreenshot("search-reverse-failed", settleMs = 0)
            assertTrue("Reverse scroll restores both field and results; resting=$resting returned=${searchFieldBounds()}; ${activeWindowSummary()}",
                returned)
            assertTrue("Reverse scroll preserves the query and selected Search destination", awaitCondition(3_000) {
                find { it.contentDescription?.toString()?.startsWith("Film 1,") == true && it.isVisibleToUser } != null &&
                    find { it.viewIdResourceName == "Search your library" && it.isVisibleToUser } != null &&
                    hasCommittedDockSelection(3)
            })
            captureSyntheticScreenshot("search-restored")
        } finally {
            instrumentation.runOnMainSync { activity.finish() }
        }
    }

    @Test(timeout = 55_000)
    fun productionDetailsKeepsPlayInPlaceAndScanMotionCanStop() {
        val activity = launch()
        val plays = AtomicInteger()
        val selected = AtomicReference<String?>()
        val fixture = DiscoveredLocalMedia("detail-motion", "Motion Fixture 2024.mp4", LocalMediaKind.VIDEO)
        try {
            setProductionCinema(activity, "synthetic-detail-motion", listOf(fixture)) {
                selected.set(it.documentId)
                plays.incrementAndGet()
            }
            clickDockTab(1)
            repeat(2) { attempt ->
                clickTitleCard("Motion Fixture")
                fun playButton() = awaitNode {
                    it.viewIdResourceName == "cinema-detail-play" && it.isVisibleToUser && it.isClickable
                }
                val initial = playButton()
                val before = Rect().also(initial::getBoundsInScreen)
                assertTrue("Play is on screen when Details appears", isInsideVisibleAppBounds(initial))
                assertFalse("Play has a nonempty action area", before.isEmpty)
                captureSyntheticScreenshot("detail-action-visible-" + attempt, settleMs = 0)
                awaitStableScreenshot(listOf(before)).recycle()
                val after = Rect().also(playButton()::getBoundsInScreen)
                assertEquals("The title reveal does not move the Play action", before, after)
                click(playButton())
                assertTrue("Play reaches the actual Details selection callback",
                    awaitCondition(2_000) { plays.get() == attempt + 1 })
                assertEquals(fixture.documentId, selected.get())
                click(awaitNode { it.contentDescription?.toString() == "Back to library" })
                awaitNode { it.contentDescription?.toString()?.startsWith("Motion Fixture,") == true }
            }

            val reduced = mutableStateOf(false)
            val indicatorBounds = AtomicReference<Rect>()
            instrumentation.runOnMainSync {
                activity.setContent {
                    DeterministicGlassTestTheme {
                        Box(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
                            Box(Modifier.onGloballyPositioned {
                                val top = it.localToScreen(Offset.Zero)
                                indicatorBounds.set(Rect(top.x.toInt(), top.y.toInt(),
                                    top.x.toInt() + it.size.width, top.y.toInt() + it.size.height))
                            }) {
                                CompositionLocalProvider(com.mangoloads.player.ui.glass.LocalReduceMotion provides reduced.value) {
                                    com.mangoloads.player.ui.cinema.ScanIndicator(null)
                                }
                            }
                        }
                    }
                }
            }
            assertTrue(awaitCondition(4_000) { indicatorBounds.get() != null })
            val scan = checkNotNull(indicatorBounds.get())
            fun sampleScan(): IntArray {
                val frame = checkNotNull(automation.takeScreenshot())
                return try {
                    IntArray(scan.width() * scan.height()).also {
                        frame.getPixels(it, 0, scan.width(), scan.left, scan.top, scan.width(), scan.height())
                    }
                } finally { frame.recycle() }
            }
            assertTrue("The scan indicator is painted before motion sampling",
                awaitCondition(2_000) { sampleScan().any { it != android.graphics.Color.BLACK } })
            val rotating = sampleScan()
            assertTrue("The normal scan indicator changes its drawn spokes",
                awaitCondition(2_000) { !sampleScan().contentEquals(rotating) })
            captureSyntheticScreenshot("scan-motion-enabled", settleMs = 0)
            instrumentation.runOnMainSync { reduced.value = true }
            val nowStill = awaitStableScreenshot(listOf(scan))
            nowStill.recycle()
            val staticFrame = sampleScan()
            assertTrue("Reduced motion leaves a visible scanner", staticFrame.any { it != android.graphics.Color.BLACK })
            repeat(3) {
                SystemClock.sleep(120)
                assertTrue("Reduced motion keeps the frame still", sampleScan().contentEquals(staticFrame))
            }
            captureSyntheticScreenshot("scan-reduced-motion", settleMs = 0)
        } finally {
            instrumentation.runOnMainSync { activity.finish() }
        }
    }

    @Test(timeout = 60_000) fun detailsReturnToTheSameScrolledPosterAndShelfPosition() {
        val activity = launch()
        val files = (1..18).map { index ->
            DiscoveredLocalMedia("nav-$index", "Film $index 2024.mp4", LocalMediaKind.VIDEO)
        }
        try {
            setProductionCinema(activity, "synthetic-navigation", files)
            clickDockTab(1)
            val targetName = "Film 9"
            var target = find { it.contentDescription?.toString()?.startsWith("$targetName,") == true }
            for (attempt in 0 until 10) {
                if (target?.let(::isInsideVisibleAppBounds) == true) break
                assertTrue("The movie grid accepts vertical scrolling", swipeLargestVerticalCatalogue(upward = true))
                awaitCondition(2_000) {
                    target = find { it.contentDescription?.toString()?.startsWith("$targetName,") == true }
                    target?.let(::isInsideVisibleAppBounds) == true
                }
            }
            if (target?.let(::isInsideVisibleAppBounds) != true) {
                captureSyntheticScreenshot("navigation-poster-source-out-of-viewport")
            }
            assertTrue("The target poster is fully visible above the dock and system bars; " +
                "bounds=${target?.let { Rect().also(it::getBoundsInScreen) }}, ${activeWindowSummary()}",
                target?.let(::isInsideVisibleAppBounds) == true)
            // The swipe may reveal the poster before its fling is finished. Freeze the
            // expectation only after both its bounds and the real parent offset settle.
            fun parentOffset(): String? = find {
                it.viewIdResourceName == "cinema-catalogue-MOVIES"
            }?.stateDescription?.toString()
            var sourceBounds = Rect()
            var sourceOffset: String? = null
            var stableSamples = 0
            assertTrue("Poster and parent scroll position settle before opening details",
                awaitCondition(6_000) {
                    val fresh = find { it.contentDescription?.toString()?.startsWith("$targetName,") == true }
                    val offset = parentOffset()
                    if (fresh == null || offset == null || !isInsideVisibleAppBounds(fresh)) {
                        stableSamples = 0
                        return@awaitCondition false
                    }
                    val bounds = Rect().also(fresh::getBoundsInScreen)
                    stableSamples = if (bounds == sourceBounds && offset == sourceOffset) stableSamples + 1 else 0
                    sourceBounds = bounds
                    sourceOffset = offset
                    target = fresh
                    stableSamples >= 6
                })
            captureSyntheticScreenshot("navigation-poster-source", settleMs = 0)
            android.util.Log.i("CinemaUiTest", "Poster return source=$sourceBounds parent=$sourceOffset")
            val tapped = awaitNode { it.contentDescription?.toString()?.startsWith("$targetName,") == true }
            assertEquals("Source bounds are still stable at tap", sourceBounds, Rect().also(tapped::getBoundsInScreen))
            assertEquals("Source parent offset is still stable at tap", sourceOffset, parentOffset())
            capturePosterTransition("forward") { tapPosterForCapture(sourceBounds) }
            val heroBounds = Rect()
            // The production detail uses a full-width, tall hero, not the legacy landscape artwork.
            val expanded = awaitCondition(5_000) {
                val hero = find { it.contentDescription?.toString() == "Title artwork for $targetName" }
                    ?: return@awaitCondition false
                hero.getBoundsInScreen(heroBounds)
                heroBounds.width() > sourceBounds.width() && heroBounds.height() > sourceBounds.height()
            }
            if (!expanded) captureSyntheticScreenshot("navigation-poster-hero-failed", settleMs = 0)
            assertTrue("The selected poster expands into the larger production detail hero; source=$sourceBounds hero=$heroBounds; ${activeWindowSummary()}",
                expanded)
            captureSyntheticScreenshot("navigation-poster-details")
            val back = text("Back to library")
            capturePosterTransition("reverse") { tapPosterForCapture(Rect().also(back::getBoundsInScreen)) }

            assertTrue("Back restores the scrolled Movies poster", awaitCondition(5_000) {
                find { it.contentDescription?.toString()?.startsWith("$targetName,") == true } != null
            })
            var actualReturn = Rect()
            var actualOffset: String? = null
            var returnSamples = 0
            val returnedToSource = awaitCondition(6_000) {
                val poster = find { it.contentDescription?.toString()?.startsWith("$targetName,") == true } ?: return@awaitCondition false
                actualReturn = Rect().also(poster::getBoundsInScreen)
                actualOffset = parentOffset()
                val matches = actualReturn.top in (sourceBounds.top - 12)..(sourceBounds.top + 12) &&
                    actualReturn.left in (sourceBounds.left - 12)..(sourceBounds.left + 12) &&
                    actualOffset == sourceOffset
                returnSamples = if (matches) returnSamples + 1 else 0
                returnSamples >= 3
            }
            if (!returnedToSource) captureSyntheticScreenshot("navigation-poster-return-failed", settleMs = 0)
            android.util.Log.i("CinemaUiTest", "Poster return expected=$sourceBounds/$sourceOffset actual=$actualReturn/$actualOffset")
            assertTrue("The shared return transition settles onto the saved parent coordinates; " +
                "expected=$sourceBounds/$sourceOffset actual=$actualReturn/$actualOffset; ${activeWindowSummary()}", returnedToSource)
            val returned = awaitNode { it.contentDescription?.toString()?.startsWith("$targetName,") == true }
            val returnedBounds = Rect().also(returned::getBoundsInScreen)
            assertTrue("The original selected poster remains visible after returning", isInsideVisibleAppBounds(returned))
            assertTrue("The parent vertical position is retained",
                returnedBounds.top in (sourceBounds.top - 12)..(sourceBounds.top + 12))
            assertTrue("The poster returns to the same horizontal shelf position",
                returnedBounds.left in (sourceBounds.left - 12)..(sourceBounds.left + 12))
            captureSyntheticScreenshot("navigation-poster-return")
        } finally {
            instrumentation.runOnMainSync { activity.finish() }
        }
    }

    @Test(timeout = 45_000)
    fun round4EpisodeAndHeroSurfacesRenderTogether() {
        val activity = launch()
        try {
            enableAutomationViewIds()
            val printed = instrumentation.context.assets.open("round4-printed.png").use {
                android.graphics.BitmapFactory.decodeStream(it)
            }
            val still = instrumentation.context.assets.open("round4-grid.png").use {
                android.graphics.BitmapFactory.decodeStream(it)
            }
            instrumentation.runOnMainSync {
                activity.setContent {
                    DeterministicGlassTestTheme {
                        Column(Modifier.fillMaxSize().background(Color(0xFF19181B))) {
                            com.mangoloads.player.ui.cinema.CinemaHeroBackground(
                                Modifier.fillMaxWidth().height(250.dp), cleanFooter = true
                            ) {
                                androidx.compose.foundation.Image(printed.asImageBitmap(), null,
                                    Modifier.matchParentSize().cinemaArtworkRunout(true),
                                    contentScale = androidx.compose.ui.layout.ContentScale.Crop)
                                Text("Orbit", Modifier.align(Alignment.BottomCenter), color = Color.White)
                            }
                            androidx.compose.foundation.lazy.LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                contentPadding = PaddingValues(horizontal = 18.dp)
                            ) {
                                items(2) { index ->
                                    com.mangoloads.player.ui.cinema.EpisodeCard(
                                        number = index + 1,
                                        episode = EpisodeListing(1, index + 1,
                                            if (index == 0) "Arrival" else "A considerably longer episode title",
                                            "", if (index == 0) null else "A synthetic plot for visual verification.", 42),
                                        image = still, width = 230.dp, durationMs = null, progress = if (index == 0) null else .5f,
                                        onImageError = {}, onPositioned = {}, onPlay = null, onFiles = {},
                                    )
                                }
                            }
                        }
                    }
                }
            }
            awaitNode { it.viewIdResourceName == "cinema-episode-card" && it.isVisibleToUser }
            val cards = findAll { it.viewIdResourceName == "cinema-episode-card" && it.isVisibleToUser }
            assertTrue("Both synthetic cards are visible", cards.size >= 2)
            val bounds = cards.map { Rect().also(it::getBoundsInScreen) }
            assertTrue("Episode bottoms share a pixel", bounds.maxOf { it.bottom } - bounds.minOf { it.bottom } <= 1)
            captureSyntheticScreenshot("round4-hero-episodes", settleMs = 0)
        } finally {
            instrumentation.runOnMainSync { activity.finish() }
        }
    }

    @Test(timeout = 180_000)
    fun glassB2ProfileMenuPairedAndRendered() {
        val activity = launch()
        val mango = mutableStateOf(false)
        val scene = AtomicReference<com.mangoloads.player.ui.glass.ConsumerGlassScene?>()
        try {
            setProductionCinema(activity, "glass-b2", listOf(
                DiscoveredLocalMedia("owned-glass", "Aurora.2022.mp4", LocalMediaKind.VIDEO),
            ), mangoMenus = mango, glassObserver = { scene.set(it) })
            val samples = mutableListOf<Pair<Boolean, Long>>()
            // Alternate the same production window and source. Time includes accessibility polling.
            for (enabled in listOf(false, true, true, false, false, true)) {
                instrumentation.runOnMainSync { mango.value = enabled }
                SystemClock.sleep(250)
                val trigger = awaitNode { it.contentDescription?.toString() == "Open profile" }
                val started = SystemClock.uptimeMillis()
                click(trigger)
                val ready = awaitNode { it.text?.toString() == "Account Settings" }
                samples += enabled to (SystemClock.uptimeMillis() - started)
                assertTrue("Settings action is visible", ready.isVisibleToUser)
                if (enabled && android.os.Build.VERSION.SDK_INT >= 33) {
                    assertTrue("The enabled menu must sample a live source on hardware", awaitCondition(5_000) {
                        scene.get()?.let { it.enabled && it.engine.lastRenderLive } == true
                    })
                }
                instrumentation.sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_BACK)
                awaitNode { it.contentDescription?.toString() == "Open profile" }
            }
            android.util.Log.i("GlassB2Perf", "accessibility_ready_ms=" + samples.joinToString { "${it.first}:${it.second}" })
            instrumentation.runOnMainSync { mango.value = true }
            SystemClock.sleep(250)
            capturePosterTransition("glass-b2-open") {
                click(awaitNode { it.contentDescription?.toString() == "Open profile" })
            }
            awaitNode { it.text?.toString() == "Account Settings" }
            capturePosterTransition("glass-b2-close") {
                instrumentation.sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_BACK)
            }
            click(awaitNode { it.contentDescription?.toString() == "Open profile" })
            click(text("Account Settings"))
            text("Appearance")
            click(awaitNode { it.contentDescription?.toString() == "Close settings" })
            text("Home")
        } finally { instrumentation.runOnMainSync { activity.finish() } }
    }

    @Test(timeout = 240_000)
    fun glassB3RailSearchAndEdgePaired() {
        val activity=launch()
        val mango=mutableStateOf(false)
        val scene=AtomicReference<com.mangoloads.player.ui.glass.ConsumerGlassScene?>()
        try {
            setProductionCinema(activity,"glass-b3",listOf(
                DiscoveredLocalMedia("rail-film","Aurora.2022.mp4",LocalMediaKind.VIDEO),
                DiscoveredLocalMedia("rail-film-2","Beacon.2023.mp4",LocalMediaKind.VIDEO)
            ) + (1..24).map { DiscoveredLocalMedia("rail-extra-$it","Synthetic Film $it 2024.mp4",LocalMediaKind.VIDEO) },mangoMenus=mango,glassObserver={ scene.set(it) })
            val times=mutableListOf<Pair<Boolean,Long>>()
            val frameThread=android.os.HandlerThread("glass-b3-frames").apply { start() }
            val frames=java.util.Collections.synchronizedList(mutableListOf<Long>())
            val listener=android.view.Window.OnFrameMetricsAvailableListener { _, metrics, _ ->
                frames.add(metrics.getMetric(android.view.FrameMetrics.TOTAL_DURATION))
            }
            instrumentation.runOnMainSync {
                activity.window.addOnFrameMetricsAvailableListener(listener,android.os.Handler(frameThread.looper))
            }
            try {
                for (enabled in listOf(false,true,true,false,false,true)) {
                    instrumentation.runOnMainSync { mango.value=enabled }
                    SystemClock.sleep(300)
                    frames.clear()
                    val start=SystemClock.uptimeMillis()
                    clickDockTab(1)
                    assertTrue("Movies selected",awaitCondition(5_000) { hasCommittedDockSelection(1) })
                    times+=enabled to (SystemClock.uptimeMillis()-start)
                    SystemClock.sleep(250)
                    val ordered=synchronized(frames) { frames.filter { it > 0 }.sorted() }
                    if (ordered.isNotEmpty()) android.util.Log.i("GlassB3Perf",
                        "mango=$enabled frames=${ordered.size} p50_ns=${ordered[(ordered.size-1)/2]} p95_ns=${ordered[((ordered.size-1)*.95).toInt()]}")
                    clickDockTab(0)
                    assertTrue("Home selected",awaitCondition(5_000) { hasCommittedDockSelection(0) })
                }
                fun gesture(points: List<Pair<Float,Float>>) {
                    val down=SystemClock.uptimeMillis()
                    fun send(action: Int, p: Pair<Float,Float>) {
                        val event=MotionEvent.obtain(down,SystemClock.uptimeMillis(),action,p.first,p.second,0)
                        event.source=android.view.InputDevice.SOURCE_TOUCHSCREEN
                        try { assertTrue(automation.injectInputEvent(event,true)) } finally { event.recycle() }
                    }
                    send(MotionEvent.ACTION_DOWN,points.first())
                    try {
                        for (p in points.drop(1)) { SystemClock.sleep(24); send(MotionEvent.ACTION_MOVE,p) }
                    } finally { send(MotionEvent.ACTION_UP,points.last()) }
                }
                fun reportFrames(label: String, enabled: Boolean) {
                    val ordered=synchronized(frames) { frames.filter { it > 0 }.sorted() }
                    if (ordered.isNotEmpty()) android.util.Log.i("GlassB3Perf",
                        "$label mango=$enabled frames=${ordered.size} p50_ns=${ordered[(ordered.size-1)/2]} p95_ns=${ordered[((ordered.size-1)*.95).toInt()]}")
                }
                for (enabled in listOf(false,true,true,false,false,true)) {
                    instrumentation.runOnMainSync { mango.value=enabled }
                    SystemClock.sleep(300)
                    val page=Rect().also { awaitNode { it.viewIdResourceName=="cinema-catalogue-HOME" }.getBoundsInScreen(it) }
                    val x=page.exactCenterX()
                    frames.clear()
                    gesture((0..12).map { x to (page.bottom*.80f-page.height()*.48f*it/12f) })
                    SystemClock.sleep(350)
                    reportFrames("scroll",enabled)
                    clickDockTab(0)
                    assertTrue("Home restored",awaitCondition(5_000) { hasCommittedDockSelection(0) })
                    SystemClock.sleep(500)
                    val home=Rect().also { awaitNode { it.viewIdResourceName==dockTabId(0) }.getBoundsInScreen(it) }
                    // Scrolling can leave the dock compact after returning
                    // Home. Search remains visible in both dock states.
                    val search=Rect().also { awaitNode { it.viewIdResourceName==dockTabId(3) }.getBoundsInScreen(it) }
                    frames.clear()
                    gesture(listOf(.25f,.5f,.75f,.5f,.25f,0f).map {
                        (home.exactCenterX()+(search.exactCenterX()-home.exactCenterX())*it) to home.exactCenterY()
                    })
                    SystemClock.sleep(250)
                    reportFrames("drag_reverse",enabled)
                }
            } finally {
                instrumentation.runOnMainSync { activity.window.removeOnFrameMetricsAvailableListener(listener) }
                frameThread.quitSafely()
            }
            android.util.Log.i("GlassB3Perf","selection_ready_ms="+times.joinToString { "${it.first}:${it.second}" })
            val home=Rect().also { awaitNode { it.viewIdResourceName==dockTabId(0) }.getBoundsInScreen(it) }
            val movies=Rect().also { awaitNode { it.viewIdResourceName==dockTabId(1) }.getBoundsInScreen(it) }
            val down=SystemClock.uptimeMillis()
            fun inject(action: Int,x: Float) {
                val event=MotionEvent.obtain(down,SystemClock.uptimeMillis(),action,x,home.exactCenterY(),0)
                event.source=android.view.InputDevice.SOURCE_TOUCHSCREEN
                try { assertTrue(automation.injectInputEvent(event,true)) } finally { event.recycle() }
            }
            inject(MotionEvent.ACTION_DOWN,home.exactCenterX())
            try {
                for (fraction in listOf(.25f,.5f,.75f,.5f,.25f)) {
                    SystemClock.sleep(60)
                    inject(MotionEvent.ACTION_MOVE,home.exactCenterX()+(movies.exactCenterX()-home.exactCenterX())*fraction)
                }
            } finally { inject(MotionEvent.ACTION_CANCEL,home.exactCenterX()) }
            assertTrue("Canceled drag leaves Home committed",awaitCondition(5_000) { hasCommittedDockSelection(0) })
            if (android.os.Build.VERSION.SDK_INT >= 33) assertTrue("Live rail",awaitCondition(5_000) {
                scene.get()?.engine?.lastRenderLive == true
            })
            val searchTarget = Rect().also { awaitNode { it.viewIdResourceName == dockTabId(3) }.getBoundsInScreen(it) }
            capturePosterTransition("glass-b3-search-open") { tapPosterForCapture(searchTarget) }
            val input=awaitNode { it.className?.toString()?.contains("EditText")==true && it.isFocused }
            for (prefix in listOf("A","Au","Aur","unmatched","")) {
                assertTrue(input.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, Bundle().apply {
                    putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,prefix)
                }))
                assertNotNull(awaitNode { it.className?.toString()?.contains("EditText")==true && it.isFocused })
            }
            instrumentation.sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_BACK)
            // Insets can report hidden before the Back event reaches the app.
            // Require a stable Search destination with a hidden IME before
            // sending a second Back. A pending route change must finish first.
            var hiddenSince: Long? = null
            var searchReady = false
            val firstBackSettled = awaitCondition(15_000) {
                if (hasCommittedDockSelection(0)) true else {
                    var hidden = false
                    instrumentation.runOnMainSync {
                        hidden = ViewCompat.getRootWindowInsets(activity.window.decorView)
                            ?.isVisible(WindowInsetsCompat.Type.ime()) == false
                    }
                    val search = hasCommittedDockSelection(3)
                    if (hidden && search) {
                        val since = hiddenSince ?: SystemClock.uptimeMillis().also { hiddenSince = it }
                        searchReady = SystemClock.uptimeMillis() - since >= 1000
                    } else { hiddenSince = null; searchReady = false }
                    searchReady
                }
            }
            assertTrue("First Back settles on Home or Search with IME hidden", firstBackSettled)
            if (!hasCommittedDockSelection(0) && searchReady) {
                instrumentation.sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_BACK)
            }
            assertTrue("Back returns to Home", awaitCondition(15_000) { hasCommittedDockSelection(0) })
        } finally { instrumentation.runOnMainSync { activity.finish() } }
    }

    @Test(timeout = 90_000) fun phoneParityNavigationCapturesRenderedFrames() {
        val activity = launch()
        val profile = androidx.test.platform.app.InstrumentationRegistry.getArguments().getString("playerProfile")
        if (profile != null) {
            val configuration = activity.resources.configuration
            val expectedWidth = listOf(320, 360, 412, 760)[profile.toInt()]
            val expectedScale = listOf(1.3f, 1f, 2f, 1.3f)[profile.toInt()]
            assertTrue("Visual profile width: ${configuration.screenWidthDp}, expected $expectedWidth",
                kotlin.math.abs(configuration.screenWidthDp - expectedWidth) <= 40)
            assertTrue("Visual profile font scale: ${configuration.fontScale}",
                kotlin.math.abs(configuration.fontScale - expectedScale) < .05f)
            if (profile == "0") assertEquals(android.view.View.LAYOUT_DIRECTION_RTL, configuration.layoutDirection)
            if (profile == "3") assertTrue(configuration.screenWidthDp > configuration.screenHeightDp)
        }
        val files = (1..11).map { index ->
            DiscoveredLocalMedia("parity-$index", "Parity Film $index 2024.mp4", LocalMediaKind.VIDEO)
        }
        try {
            setProductionCinema(activity, "synthetic-phone-parity", files)
            captureSyntheticScreenshot("parity-home")
            val profile = awaitNode { it.contentDescription?.toString() == "Open profile" }
            capturePosterTransition("parity-profile-opening") { click(profile) }
            awaitNode { it.text?.toString() == "Account Settings" && it.isVisibleToUser && it.isEnabled }
            captureSyntheticScreenshot("parity-profile-menu")
            capturePosterTransition("profile-settings") { click(text("Account Settings")) }
            awaitNode { it.contentDescription?.toString() == "Close settings" && it.isVisibleToUser }
            captureSyntheticScreenshot("parity-settings")
            click(awaitNode { it.contentDescription?.toString() == "Close settings" })
            clickDockTab(3)
            captureSyntheticScreenshot("parity-search")
            val input = awaitNode { it.className?.toString()?.contains("EditText") == true && it.isFocused }
            assertTrue(input.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, Bundle().apply {
                putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, "Parity Film")
            }))
            dismissKeyboard(activity)
            captureSyntheticScreenshot("parity-search-results")
            // Autocomplete suggestions share the title text. Only the result row
            // carries the caption in its accessibility description.
            fun visibleResult() = find {
                it.isVisibleToUser && it.contentDescription?.toString()?.startsWith("Parity Film 1,") == true
            }
            repeat(6) {
                if (visibleResult() == null) {
                    assertTrue("Scroll the Search catalogue to its result", swipeProductionSearch(upward = true))
                    awaitCondition(1_500) { visibleResult() != null }
                }
            }
            val result = awaitNode { it.isVisibleToUser && it.contentDescription?.toString()?.startsWith("Parity Film 1,") == true }
            val owner = generateSequence(result) { it.parent }.firstOrNull { it.isEnabled && it.isClickable } ?: result
            capturePosterTransition("parity-search-details") {
                if (!owner.performAction(AccessibilityNodeInfo.ACTION_CLICK)) tapPosterForCapture(Rect().also(owner::getBoundsInScreen))
            }
            if (!awaitCondition(3_000) { find { it.contentDescription?.toString() == "Title artwork for Parity Film 1" } != null }) {
                val fresh = awaitNode { it.isVisibleToUser && it.contentDescription?.toString()?.startsWith("Parity Film 1,") == true }
                val action = generateSequence(fresh) { it.parent }.firstOrNull { it.isEnabled && it.isClickable } ?: fresh
                tapPosterForCapture(Rect().also(action::getBoundsInScreen))
            }
            awaitNode { it.contentDescription?.toString() == "Title artwork for Parity Film 1" }
            awaitNode { it.contentDescription?.toString() == "Back to library" }
            captureSyntheticScreenshot("parity-details")
            val more = awaitNode { it.contentDescription?.toString() == "More" && it.isVisibleToUser }
            capturePosterTransition("parity-detail-menu-opening") { click(more) }
            awaitNode { it.text?.toString() == "Hide from library" && it.isVisibleToUser }
            captureSyntheticScreenshot("parity-detail-menu")
            instrumentation.sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_BACK)
            capturePosterTransition("parity-detail-menu-closing") { }
            awaitNode { it.contentDescription?.toString() == "Back to library" }
            InstrumentationRegistry.getInstrumentation().sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_BACK)
            capturePosterTransition("parity-details-return") { }
            captureSyntheticScreenshot("parity-search-return")
        } finally {
            instrumentation.runOnMainSync { activity.finish() }
        }
    }

    @Test(timeout = 45_000) fun homeSpotlightPaginationTracksItsBoundedLocalPages() {
        val activity = launch()
        val files = (1..8).map { index ->
            DiscoveredLocalMedia("spotlight-$index", "Spotlight Film $index 2024.mp4", LocalMediaKind.VIDEO)
        }
        try {
            setProductionCinema(activity, "synthetic-spotlight", files)
            val first = awaitNode { it.contentDescription?.toString() == "Spotlight page 1 of 6" }
            assertTrue("The accessible page state is attached to the visible spotlight indicator", isInsideVisibleAppBounds(first))
            captureSyntheticScreenshot("spotlight-pagination-first")

            val hero = awaitNode { it.contentDescription?.toString() == "Title details" }
            val bounds = Rect().also(hero::getBoundsInScreen)
            // Keep the real pointer down at a measured offset so the captured frame is
            // intermediate by construction, not a race against an ADB swipe finishing.
            fun dragHero(from: Float, to: Float, frame: String) {
                val y = (bounds.top + bounds.height() * .37f)
                val origin = bounds.left + bounds.width() * from
                val destination = bounds.left + bounds.width() * to
                val down = SystemClock.uptimeMillis()
                fun inject(action: Int, x: Float) {
                    val event = MotionEvent.obtain(down, SystemClock.uptimeMillis(), action, x, y, 0)
                    event.source = android.view.InputDevice.SOURCE_TOUCHSCREEN
                    try {
                        assertTrue("The real Home gesture must reach Android", automation.injectInputEvent(event, true))
                    } finally { event.recycle() }
                }
                inject(MotionEvent.ACTION_DOWN, origin)
                try {
                    for (step in 1..10) {
                        SystemClock.sleep(22)
                        inject(MotionEvent.ACTION_MOVE, origin + (destination - origin) * step / 10f)
                    }
                    // The pointer remains active through composition and window capture.
                    captureSyntheticScreenshot(frame, settleMs = 80)
                } finally {
                    inject(MotionEvent.ACTION_UP, destination)
                }
            }
            dragHero(.87f, .12f, "spotlight-pagination-mid-forward")
            assertNotNull("A horizontal hero swipe advances the local page count", awaitNode {
                it.contentDescription?.toString() == "Spotlight page 2 of 6"
            })
            captureSyntheticScreenshot("spotlight-pagination-second")
            dragHero(.12f, .87f, "spotlight-pagination-mid-reverse")
            assertNotNull("The reverse swipe restores the same first page", awaitNode {
                it.contentDescription?.toString() == "Spotlight page 1 of 6"
            })
            captureSyntheticScreenshot("spotlight-pagination-restored")
            dragHero(.12f, .87f, "spotlight-pagination-leading-edge")
            assertNotNull("Dragging beyond the first page cannot select a stale page", awaitNode {
                it.contentDescription?.toString() == "Spotlight page 1 of 6"
            })
        } finally {
            instrumentation.runOnMainSync { activity.finish() }
        }
    }
    @Test(timeout = 900_000)
    fun glassB4SettingsRoutesAndReturn() {
        val activity = launch()
        val mango = mutableStateOf(false)
        val applied = AtomicReference<Boolean?>()
        val scene = AtomicReference<com.mangoloads.player.ui.glass.ConsumerGlassScene>()
        fun setMode(enabled: Boolean) {
            instrumentation.runOnMainSync { mango.value = enabled }
            assertTrue("The requested sheet mode has recomposed", awaitCondition(6_000) {
                applied.get() == enabled && (!enabled || scene.get()?.enabled == true)
            })
        }
        try {
            setProductionCinema(activity, "glass-b4", listOf(
                DiscoveredLocalMedia("b4-film", "Aurora.2022.mp4", LocalMediaKind.VIDEO)
            ), mangoMenus = mango, glassObserver = { scene.set(it) }, modeApplied = applied)
            val frameThread=android.os.HandlerThread("glass-b4-frames").apply { start() }
            val frames=java.util.Collections.synchronizedList(mutableListOf<Long>())
            val listener=android.view.Window.OnFrameMetricsAvailableListener { _, metrics, _ ->
                frames.add(metrics.getMetric(android.view.FrameMetrics.TOTAL_DURATION))
            }
            instrumentation.runOnMainSync {
                activity.window.addOnFrameMetricsAvailableListener(listener, android.os.Handler(frameThread.looper))
            }
            try {
                for (enabled in listOf(false,true,true,false,false,true)) {
                    setMode(enabled)
                    click(awaitNode { it.contentDescription?.toString() == "Open profile" })
                    frames.clear()
                    val start=SystemClock.uptimeMillis()
                    click(text("Account Settings"))
                    awaitNode { it.contentDescription?.toString() == "Close settings" }
                    val elapsed=SystemClock.uptimeMillis()-start
                    SystemClock.sleep(250)
                    val ordered=synchronized(frames) { frames.filter { it > 0 }.sorted() }
                    assertTrue("Sheet frames recorded", ordered.isNotEmpty())
                    android.util.Log.i("GlassB4Perf", "mango=$enabled ready_ms=$elapsed frames=${ordered.size} p50_ns=${ordered[(ordered.size-1)/2]} p95_ns=${ordered[((ordered.size-1)*.95).toInt()]}")
                    click(awaitNode { it.contentDescription?.toString() == "Close settings" })
                    awaitNode { it.contentDescription?.toString() == "Open profile" }
                }
            } finally {
                instrumentation.runOnMainSync { activity.window.removeOnFrameMetricsAvailableListener(listener) }
                frameThread.quitSafely()
            }
            for (enabled in listOf(false, true)) {
                instrumentation.runOnMainSync { mango.value = enabled }
                click(awaitNode { it.contentDescription?.toString() == "Open profile" })
                if (enabled) capturePosterTransition("glass-b4-settings-open") { click(text("Account Settings")) }
                else click(text("Account Settings"))
                awaitNode { it.contentDescription?.toString() == "Close settings" }
                if (enabled) {
                    val closeBounds=Rect().also { awaitNode { it.contentDescription?.toString() == "Close settings" }.getBoundsInScreen(it) }
                    val x=activeScreenBounds().exactCenterX()
                    val y=(closeBounds.top-24).toFloat()
                    val down=SystemClock.uptimeMillis()
                    fun cancelTouch(action: Int, atY: Float) {
                        val event=MotionEvent.obtain(down,SystemClock.uptimeMillis(),action,x,atY,0)
                        event.source=android.view.InputDevice.SOURCE_TOUCHSCREEN
                        try { assertTrue(automation.injectInputEvent(event,true)) } finally { event.recycle() }
                    }
                    cancelTouch(MotionEvent.ACTION_DOWN,y)
                    cancelTouch(MotionEvent.ACTION_MOVE,y+40)
                    cancelTouch(MotionEvent.ACTION_CANCEL,y+40)
                    awaitNode { it.contentDescription?.toString() == "Close settings" }
                }
                for (route in listOf("Profile", "Appearance", "Playback", "Trailers", "Audio & Subtitles",
                    "Library & Files", "IMDb ratings", "Hidden Titles", "Storage", "Backup & Restore",
                    "Diagnostics & Privacy", "About & Updates")) {
                    android.util.Log.i("GlassB4Route", "opening mango=$enabled route=$route")
                    val label = if (route == "Profile") "Edit Profile" else route
                    tapSettledSettingsAction(label)
                    if (enabled) awaitNode { it.contentDescription?.toString() == "Back to settings" }
                    else awaitNode { it.text?.toString() == "‹ Settings" }
                    if (route == "Appearance") {
                        click(revealSettingsAction("Appearance and Liquid Glass"))
                        awaitNode { it.text?.toString() == "Find an appearance setting" ||
                            it.className?.toString()?.contains("EditText") == true }
                        click(text("Find an appearance setting"))
                        awaitNode { it.className?.toString()?.contains("EditText") == true && it.isFocused }
                        assertTrue("Appearance keyboard appears", awaitCondition(8_000) {
                            var visible=false
                            instrumentation.runOnMainSync {
                                visible=ViewCompat.getRootWindowInsets(activity.window.decorView)
                                    ?.isVisible(WindowInsetsCompat.Type.ime()) == true
                            }
                            visible
                        })
                        // Exercise the platform back gesture before navigating away from the field.
                        instrumentation.sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_BACK)
                        var hiddenSamples = 0
                        assertTrue("Appearance keyboard closes", awaitCondition(12_000) {
                            var hidden=false
                            instrumentation.runOnMainSync {
                                val insets=ViewCompat.getRootWindowInsets(activity.window.decorView)
                                hidden=insets?.isVisible(WindowInsetsCompat.Type.ime()) == false &&
                                    insets.getInsets(WindowInsetsCompat.Type.ime()).bottom == 0
                            }
                            hiddenSamples=if (hidden) hiddenSamples+1 else 0
                            hiddenSamples >= 4
                        })
                        instrumentation.sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_BACK)
                        awaitNode { it.contentDescription?.toString() == "Close settings" }
                        if (!enabled) continue
                    }
                    if (enabled) click(awaitNode { it.contentDescription?.toString() == "Back to settings" })
                    else click(text("‹ Settings"))
                }
                click(awaitNode { it.contentDescription?.toString() == "Close settings" })
                awaitNode { it.contentDescription?.toString() == "Open profile" }
            }
        } finally { instrumentation.runOnMainSync { activity.finish() } }
    }

    private fun tapSettledSettingsAction(label: String) {
        val screen = activeScreenBounds()
        val top = screen.top + screen.height() / 6
        val bottom = screen.bottom - screen.height() / 12
        fun scroll(forward: Boolean): Boolean {
            val list = findAll { it.isVisibleToUser && it.isScrollable }.maxByOrNull {
                val b = Rect().also(it::getBoundsInScreen)
                b.width() * b.height()
            } ?: return false
            val action = if (forward) AccessibilityNodeInfo.ACTION_SCROLL_FORWARD else AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD
            val moved = list.performAction(action)
            SystemClock.sleep(450)
            return moved
        }
        fun settled(): Rect? {
            var previous: Rect? = null
            repeat(4) {
                val node = findAll { it.isVisibleToUser && it.text?.toString() == label }.lastOrNull()
                val bounds = node?.let { Rect().also(it::getBoundsInScreen) }
                val valid = bounds != null && !bounds.isEmpty && bounds.top >= top && bounds.bottom <= bottom
                if (valid && bounds == previous) return bounds
                previous = if (valid) bounds else null
                SystemClock.sleep(150)
            }
            return null
        }
        settled()?.let { bounds ->
                val target = find { it.isVisibleToUser && it.text?.toString() == label &&
                    Rect().also(it::getBoundsInScreen) == bounds }
                if (target != null) click(target) else tapPosterForCapture(bounds)
                return
            }
        for (attempt in 0 until 8) {
            if (!scroll(false)) break
            settled()?.let { bounds ->
                val target = find { it.isVisibleToUser && it.text?.toString() == label &&
                    Rect().also(it::getBoundsInScreen) == bounds }
                if (target != null) click(target) else tapPosterForCapture(bounds)
                return
            }
        }
        for (attempt in 0 until 12) {
            settled()?.let { bounds ->
                val target = find { it.isVisibleToUser && it.text?.toString() == label &&
                    Rect().also(it::getBoundsInScreen) == bounds }
                if (target != null) click(target) else tapPosterForCapture(bounds)
                return
            }
            if (!scroll(true)) break
        }
        settled()?.let { bounds ->
                val target = find { it.isVisibleToUser && it.text?.toString() == label &&
                    Rect().also(it::getBoundsInScreen) == bounds }
                if (target != null) click(target) else tapPosterForCapture(bounds)
                return
            }
        error("Settings action $label was not in the unobscured viewport; ${activeWindowSummary()}")
    }
}

/** Keep visual assertions independent of emulator frame pressure. Adaptive policy has its own tests. */
@androidx.compose.runtime.Composable
private fun DeterministicGlassTestTheme(content: @androidx.compose.runtime.Composable () -> Unit) {
    CompositionLocalProvider(com.mangoloads.player.ui.glass.LocalGlassBudgetOverride provides
        com.mangoloads.player.ui.glass.GlassQualityBudget.FULL) {
        PlayerTheme { content() }
    }
}
