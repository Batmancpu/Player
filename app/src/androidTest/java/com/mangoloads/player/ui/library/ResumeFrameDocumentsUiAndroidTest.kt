package com.mangoloads.player.ui.library

import android.accessibilityservice.AccessibilityServiceInfo
import android.app.Application
import android.content.ContentValues
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Color
import android.graphics.Rect
import android.net.Uri
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.os.SystemClock
import android.provider.DocumentsContract
import android.provider.MediaStore
import android.util.Log
import android.view.InputDevice
import android.view.MotionEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.test.platform.app.InstrumentationRegistry
import com.mangoloads.player.ui.cinema.Cinema
import com.mangoloads.player.ui.cinema.CinemaLibrary
import com.mangoloads.player.ui.cinema.CONTINUE_WATCHING_CAPTURED_FRAME
import com.mangoloads.player.ui.player.LocalPlaybackTarget
import com.mangoloads.player.ui.player.AndroidSubtitleQueueRuntime
import com.mangoloads.player.ui.player.GeneratedCaptionMediaStore
import com.mangoloads.player.ui.player.SubtitleDurableLedger
import com.mangoloads.player.ui.player.SubtitleLedgerDisk
import com.mangoloads.player.ui.player.SubtitleQueueRunResult
import com.mangoloads.player.ui.player.SubtitleQueueStateAccess
import com.mangoloads.player.ui.player.ResumePositions
import com.mangoloads.player.ui.player.WatchEditionIdentity
import com.mangoloads.player.ui.player.WatchRendererSignal
import com.mangoloads.player.ui.player.WatchSessionArchive
import com.mangoloads.player.ui.theme.PlayerTheme
import java.io.File
import java.io.IOException
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancel
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

/** Real system picker/grant; the only shared file created or deleted is this test's fixture. */
class ResumeFrameDocumentsUiAndroidTest {
    @Test(timeout = 145_000)
    fun selectedReadOnlyEditionShowsNearbyFrameAndMissingFileDoesNotReuseIt() {
        val instrument = InstrumentationRegistry.getInstrumentation()
        val app = instrument.targetContext
        val resolver = app.contentResolver
        val folder = "brr-C04-" + UUID.randomUUID().toString().take(12)
        val fileName = "Resume Fixture.mp4"
        val rootId = "primary:${Environment.DIRECTORY_MOVIES}/$folder"
        val authority = "com.android.externalstorage.documents"
        val expectedTree = DocumentsContract.buildTreeDocumentUri(authority, rootId)
        val docId = "$rootId/$fileName"
        val tree = expectedTree.toString()
        val requestedMs = 2_725L
        val playback = LocalPlaybackTarget(
            tree, docId, DocumentsContract.buildDocumentUriUsingTree(expectedTree, docId).toString(), fileName,
        )
        val fixture = checkNotNull(resolver.insert(
            MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY),
            ContentValues().apply {
                put(MediaStore.Video.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                put(MediaStore.Video.Media.RELATIVE_PATH, "${Environment.DIRECTORY_MOVIES}/$folder/")
                put(MediaStore.Video.Media.IS_PENDING, 1)
            },
        ))
        val automation = instrument.uiAutomation
        val previousFlags = automation.serviceInfo.flags
        var host: PreviewTestActivity? = null
        var persisted = false
        var fixtureDeleted = false
        var savedPosition = false
        var coldTreeOwned = false
        try {
            automation.serviceInfo = automation.serviceInfo.apply {
                flags = previousFlags or AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS
            }
            instrument.context.assets.open("resume-sdr-proof.mp4").use { input ->
                checkNotNull(resolver.openOutputStream(fixture)).use { input.copyTo(it) }
            }
            assertEquals(1, resolver.update(fixture, ContentValues().apply {
                put(MediaStore.Video.Media.IS_PENDING, 0)
            }, null, null))
            val activity = instrument.startActivitySync(
                Intent(app, PreviewTestActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            ) as PreviewTestActivity
            host = activity
            val result = AtomicReference<Uri?>()
            val delivered = CountDownLatch(1)
            instrument.runOnMainSync {
                activity.setContent {
                    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) {
                        result.set(it)
                        delivered.countDown()
                    }
                    LaunchedEffect(Unit) {
                        picker.launch(DocumentsContract.buildDocumentUri(authority, rootId))
                    }
                }
            }
            // Never confirm a folder unless the picker displays the test's unique folder name.
            val breadcrumb = awaitPickerNode("synthetic folder breadcrumb") {
                it.text?.toString() == folder || it.contentDescription?.toString() == folder
            }
            // Wait for the initial picker content to settle before using on-screen controls.
            automation.waitForIdle(750L, 5_000L)
            val choose = awaitPickerNode("Use this folder") {
                it.windowId == breadcrumb.windowId && it.isEnabled &&
                    it.text?.toString()?.equals("Use this folder", ignoreCase = true) == true
            }
            Log.i("CinemaUiTest", "C04 synthetic folder visible in DocumentsUI")
            tap(choose)
            val confirm = awaitPickerNode("Allow confirmation dialog") {
                it.windowId != choose.windowId && it.isEnabled &&
                    it.text?.toString()?.equals("Allow", ignoreCase = true) == true
            }
            automation.waitForIdle(350L, 5_000L)
            val settledConfirm = awaitPickerNode("settled Allow confirmation dialog") {
                it.windowId == confirm.windowId && it.isEnabled &&
                    it.text?.toString()?.equals("Allow", ignoreCase = true) == true
            }
            Log.i("CinemaUiTest", "C04 explicit Allow dialog visible")
            tap(settledConfirm)
            val received = delivered.await(10, TimeUnit.SECONDS)
            assertTrue(
                "DocumentsUI did not return the selected tree; active package=" +
                    automation.rootInActiveWindow?.packageName,
                received,
            )
            Log.i("CinemaUiTest", "C04 result returned to test activity")
            assertEquals(expectedTree, result.get())
            runBlocking {
                val access = AndroidFolderAccessStore(app)
                access.takeRead(expectedTree.toString())
                persisted = true
                val grant = access.grants().single { it.tree == expectedTree.toString() }
                assertTrue(grant.read)
                assertFalse(grant.write)
                Log.i("CinemaUiTest", "C04 real persisted read-only grant verified")
                val frame = checkNotNull(ResumeShelfFrames.load(app, expectedTree.toString(), docId, 2_725L)) {
                    "Shelf did not resolve a frame through the selected local tree"
                }
                assertTrue(frame.presentationTimeMs in 2_000L..3_500L)
                assertNotEquals(2_725L, frame.presentationTimeMs)
                val power = checkNotNull(app.getSystemService(android.os.PowerManager::class.java))
                val previousSaver = power.isPowerSaveMode
                try {
                    // Emulate unplugging only in this owned hosted Android test. Android will
                    // otherwise decline Battery Saver while the emulator is charging.
                    shellOutput("dumpsys battery unplug")
                    shellOutput("dumpsys battery set status ${android.os.BatteryManager.BATTERY_STATUS_DISCHARGING}")
                    val unplugDeadline = SystemClock.uptimeMillis() + 7_000L
                    var observedPower = ""
                    do {
                        observedPower = shellOutput("dumpsys power").lineSequence()
                            .filter { it.contains("mIsPowered=") || it.contains("mPlugType=") }
                            .take(8).joinToString(" ")
                        if (observedPower.contains("mIsPowered=false")) break
                        SystemClock.sleep(100)
                    } while (SystemClock.uptimeMillis() < unplugDeadline)
                    assertTrue("Android's power service must process the owned unplug state: $observedPower",
                        observedPower.contains("mIsPowered=false"))
                    setOwnedHeroTestSaver(power, false)
                    setOwnedHeroTestSaver(power, true)
                    val cached = checkNotNull(ResumeShelfFrames.load(app, tree, docId, requestedMs))
                    assertArrayEquals("OS Saver retains the existing exact checkpoint image", frame.jpeg, cached.jpeg)
                    assertNull("OS Saver does not start a fresh decoder for an uncached checkpoint",
                        ResumeShelfFrames.load(app, tree, docId, 1_125L))
                    setOwnedHeroTestSaver(power, false)
                    assertNotNull("A missing image can be decoded when actual OS Saver ends",
                        ResumeShelfFrames.load(app, tree, docId, 1_125L))
                } finally {
                    try { setOwnedHeroTestSaver(power, previousSaver) } finally {
                        shellOutput("dumpsys battery reset")
                    }
                }
                val bitmap = checkNotNull(BitmapFactory.decodeByteArray(frame.jpeg, 0, frame.jpeg.size))
                try {
                    val center = bitmap.getPixel(bitmap.width / 2, bitmap.height / 2)
                    assertTrue("Expected blue checkpoint frame", Color.blue(center) > Color.red(center) + 60)
                } finally {
                    bitmap.recycle()
                }
                val scanned = SafLocalMediaSource(app, expectedTree).scan()
                assertEquals(docId, scanned.single { it.kind == LocalMediaKind.VIDEO }.documentId)
                ResumePositions.save(app, playback, requestedMs, 4_000L)
                savedPosition = true
                val positions = ResumePositions.loadForDocuments(app, tree, listOf(docId))
                assertEquals(requestedMs, positions[docId]?.positionMs)
                instrument.runOnMainSync {
                    activity.setContent {
                        PlayerTheme {
                            CinemaLibrary(
                                tree = tree,
                                folderName = "Synthetic resume library",
                                titles = LocalCatalogue.build(scanned),
                                indexedMedia = scanned,
                                resume = positions,
                                loadResumeFrames = true,
                                onPlay = {},
                            )
                        }
                    }
                }
                assertRenderedBlueResumeFrame()
                verifySeekExitAndReopen(activity, playback)
                // Dispose the screen before testing the missing-file cache/read boundary.
                instrument.runOnMainSync { activity.setContent {} }
                assertEquals(1, resolver.delete(fixture, null, null))
                fixtureDeleted = true
                assertNull(ResumeShelfFrames.load(app, expectedTree.toString(), docId, 2_725L))

                // The app remains read-only. Remove only this fixture's already-empty directory
                // with the emulator test shell, so the real SAF root becomes unavailable.
                assertTrue(folder.matches(Regex("brr-C04-[a-z0-9-]{12}")))
                val path = "/sdcard/${Environment.DIRECTORY_MOVIES}/$folder"
                check(Environment.DIRECTORY_MOVIES == "Movies")
                // UiAutomation launches an executable directly; no shell control flow or quoting.
                shellOutput("rmdir $path")
                assertTrue("The empty fixture directory must be absent", shellOutput("ls -d $path").isBlank())
                val unavailable = runCatching { withTimeout(5_000L) { access.probe(tree) } }.exceptionOrNull()
                assertTrue("The removed fixture must produce a real unavailable root",
                    unavailable is IOException || unavailable is IllegalArgumentException)
                Log.i("CinemaUiTest", "C02 synthetic SAF root genuinely unavailable before cold launch")
                assertNull("Use an isolated emulator without a selected user library", access.selected())
                coldTreeOwned = true
                OfflineLibraryIndex.saveSuccessfulScan(app, expectedTree, scanned)
                access.saveSelected(tree, "Synthetic cold startup")
                val model = AtomicReference<LibraryViewModel>()
                instrument.runOnMainSync {
                    val factory = viewModelFactory {
                        initializer { LibraryViewModel(activity.application, enableCatalogueEnrichment = false) }
                    }
                    val cold = ViewModelProvider(activity, factory)[LibraryViewModel::class.java]
                    model.set(cold)
                    activity.setContent { PlayerTheme { Cinema(cold) } }
                }
                val cold = checkNotNull(model.get())
                val state = withTimeout(10_000L) {
                    cold.session.state.first { it.refreshFailed && !it.isRefreshing }
                }
                assertFalse("A cold refresh must not replace the cached screen with an error", state.hasError)
                assertEquals(scanned.map { it.documentId }, state.media.map { it.documentId })
                assertCachedMovieRemainsVisible("Resume Fixture")
                assertEquals(scanned.map { it.documentId }, OfflineLibraryIndex.load(app, expectedTree).map { it.documentId })
                Log.i("CinemaUiTest", "C02 cold screen rendered cached title after actual SAF root disappeared")
            }
        } finally {
            try {
                if (coldTreeOwned) host?.let { activity ->
                    instrument.runOnMainSync { activity.setContent {}; activity.viewModelStore.clear() }
                }
                runBlocking {
                    if (coldTreeOwned) {
                        val owned = AndroidFolderAccessStore(app)
                        if (owned.selected() == tree) owned.clearSelected()
                        OfflineLibraryIndex.forgetTree(app, expectedTree)
                    }
                    if (savedPosition) ResumePositions.save(app, playback, 0L)
                    if (persisted) AndroidFolderAccessStore(app).release(expectedTree.toString(), read = true, write = false)
                    ResumeShelfFrames.clearTree(app, expectedTree.toString())
                }
            } finally {
                if (!fixtureDeleted) resolver.delete(fixture, null, null)
                host?.let { instrument.runOnMainSync { it.finish() } }
                automation.serviceInfo = automation.serviceInfo.apply { flags = previousFlags }
            }
        }
    }

    @Test(timeout = 155_000)
    fun realLocalSdrMatteIsPreviewedAndCanReturnToOriginalWithoutSeeking() {
        val instrument = InstrumentationRegistry.getInstrumentation()
        val auto = instrument.uiAutomation
        val app = instrument.targetContext
        val resolver = app.contentResolver
        val folder = "brr-H02-" + UUID.randomUUID().toString().take(12)
        val name = "Owned matte fixture.mp4"
        val authority = "com.android.externalstorage.documents"
        val rootId = "primary:${Environment.DIRECTORY_MOVIES}/$folder"
        val tree = DocumentsContract.buildTreeDocumentUri(authority, rootId)
        val doc = "$rootId/$name"
        val source = File.createTempFile("owned-matte-", ".mp4", app.cacheDir)
        var row: Uri? = null
        var activity: PreviewTestActivity? = null
        var hasGrant = false
        val oldFlags = auto.serviceInfo.flags
        try {
            OwnedLetterboxFixture.write(source)
            val inserted = checkNotNull(resolver.insert(MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY),
                ContentValues().apply {
                    put(MediaStore.Video.Media.DISPLAY_NAME, name)
                    put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                    put(MediaStore.Video.Media.RELATIVE_PATH, "${Environment.DIRECTORY_MOVIES}/$folder/")
                    put(MediaStore.Video.Media.IS_PENDING, 1)
                }))
            row = inserted
            checkNotNull(resolver.openOutputStream(inserted)).use { out -> source.inputStream().use { it.copyTo(out) } }
            assertEquals(1, resolver.update(inserted, ContentValues().apply {
                put(MediaStore.Video.Media.IS_PENDING, 0)
            }, null, null))
            assertNull("An unselected folder cannot be inspected", runBlocking {
                LocalResumeFrameExtractor.inspectLetterbox(app, tree, doc, OwnedLetterboxFixture.DurationMs)
            })
            auto.serviceInfo = auto.serviceInfo.apply { flags = oldFlags or AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS }
            val host = instrument.startActivitySync(Intent(app, PreviewTestActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) as PreviewTestActivity
            activity = host
            val picked = AtomicReference<Uri?>()
            val delivery = CountDownLatch(1)
            instrument.runOnMainSync {
                host.setContent {
                    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) {
                        picked.set(it)
                        delivery.countDown()
                    }
                    LaunchedEffect(Unit) { picker.launch(DocumentsContract.buildDocumentUri(authority, rootId)) }
                }
            }
            val breadcrumb = awaitPickerNode("owned matte folder") {
                it.text?.toString() == folder || it.contentDescription?.toString() == folder
            }
            auto.waitForIdle(750L, 5_000L)
            val choose = awaitPickerNode("Use this folder") {
                it.windowId == breadcrumb.windowId && it.isEnabled && it.text?.toString()?.equals("Use this folder", true) == true
            }
            tap(choose)
            awaitPickerNode("Allow confirmation") {
                it.windowId != choose.windowId && it.isEnabled && it.text?.toString()?.equals("Allow", true) == true
            }
            auto.waitForIdle(350L, 5_000L)
            tap(awaitPickerNode("settled Allow") {
                it.windowId != choose.windowId && it.isEnabled && it.text?.toString()?.equals("Allow", true) == true
            })
            assertTrue("Read-only picker returned the owned tree", delivery.await(10, TimeUnit.SECONDS))
            assertEquals(tree, picked.get())
            val access = AndroidFolderAccessStore(app)
            val identified = runBlocking {
                access.takeRead(tree.toString())
                hasGrant = true
                val grant = access.grants().single { it.tree == tree.toString() }
                assertTrue(grant.read)
                assertFalse(grant.write)
                val actual = checkNotNull(LocalResumeFrameExtractor.inspectLetterbox(app, tree, doc, OwnedLetterboxFixture.DurationMs)) {
                    "Owned matte did not produce valid exact SDR evidence"
                }
                assertEquals(0, actual.insets.left)
                assertEquals(0, actual.insets.right)
                assertTrue("Known 24px horizontal matte is detected conservatively: ${actual.insets}",
                    actual.insets.top in 4..7 && actual.insets.bottom in 4..7)
                val cached = checkNotNull(LocalResumeFrameExtractor.inspectLetterbox(app, tree, doc, OwnedLetterboxFixture.DurationMs))
                assertSame("Same verified file and duration reuse sampled geometry without another decode", actual.insets, cached.insets)
                val file = actual.revision
                checkNotNull(WatchEditionIdentity.fromVerifiedDocument(file.tree, file.documentId, file.sizeBytes, file.modifiedAtMs))
            }
            val target = LocalPlaybackTarget(tree.toString(), doc, DocumentsContract.buildDocumentUriUsingTree(tree, doc).toString(),
                "Owned matte playback", positionMs = 1_200L, playWhenReady = false, preferenceEdition = identified)
            instrument.runOnMainSync {
                host.requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                host.setContent {
                    PlayerTheme {
                        com.mangoloads.player.ui.player.LocalPlayerScreen(target, host.lifecycle,
                            onCheckpoint = { _, _, _ -> }, onClose = {}, isFullScreen = true, onToggleFullScreen = {})
                    }
                }
            }
            fun find(label: String): AccessibilityNodeInfo? {
                fun search(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
                    if (node.isVisibleToUser && (node.text?.toString() == label || node.contentDescription?.toString() == label)) return node
                    for (i in 0 until node.childCount) node.getChild(i)?.let(::search)?.let { return it }
                    return null
                }
                return auto.rootInActiveWindow?.let(::search)
            }
            fun activate(label: String) {
                val item = awaitStableTouchNode(label) { find(label) }
                var node: AccessibilityNodeInfo? = item
                for (i in 0..3) {
                    val next = node ?: break
                    if (next.isClickable && next.isEnabled && next.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return
                    node = next.parent
                }
                tap(item)
            }
            fun observedPlayer(): Player? {
                var player: Player? = null
                instrument.runOnMainSync {
                    val cue = host.findViewById<android.view.View>(androidx.media3.ui.R.id.exo_subtitles)
                    player = generateSequence(cue) { it.parent as? android.view.View }.filterIsInstance<androidx.media3.ui.PlayerView>()
                        .firstOrNull()?.player
                }
                return player
            }
            val preview = app.getString(com.mangoloads.player.R.string.player_black_bars_preview)
            val restore = app.getString(com.mangoloads.player.R.string.player_black_bars_original)
            shellOutput("mkdir -p /sdcard/Download/player-preview-screens")
            activate("Playback options")
            activate("Video")
            val before = checkNotNull(observedPlayer())
            val beforePosition = longArrayOf(-1)
            instrument.runOnMainSync { beforePosition[0] = before.currentPosition }
            assertTrue("Owned player must be paused away from the start", beforePosition[0] in 1_100L..1_300L)
            shellOutput("screencap -p /sdcard/Download/player-preview-screens/h02-matte-original.png")
            try {
                activate(preview)
            } catch (failure: IllegalStateException) {
                val labels = ArrayList<String>()
                fun visit(node: AccessibilityNodeInfo) {
                    if (labels.size >= 30) return
                    if (node.isVisibleToUser) {
                        (node.text ?: node.contentDescription)?.toString()?.let { labels.add(it.take(90)) }
                    }
                    for (i in 0 until node.childCount) node.getChild(i)?.let(::visit)
                }
                auto.rootInActiveWindow?.let(::visit)
                var native = "unknown"
                instrument.runOnMainSync {
                    val format = (before as? ExoPlayer)?.videoFormat
                    native = "mime=${format?.sampleMimeType}, rotation=${format?.rotationDegrees}, " +
                        "transfer=${format?.colorInfo?.colorTransfer}, state=${before.playbackState}, " +
                        "ready=${before.playWhenReady}, orientation=${host.resources.configuration.orientation}"
                }
                throw AssertionError("Owned preview row unreachable: $native; visible=$labels", failure)
            }
            val cropDeadline = SystemClock.uptimeMillis() + 14_000L
            while (find(restore) == null && SystemClock.uptimeMillis() < cropDeadline) SystemClock.sleep(100L)
            assertNotNull("Detected crop must expose explicit restore", find(restore))
            shellOutput("screencap -p /sdcard/Download/player-preview-screens/h02-matte-preview.png")
            activate(restore)
            awaitStableTouchNode(preview) { find(preview) }
            shellOutput("screencap -p /sdcard/Download/player-preview-screens/h02-matte-restored.png")
            assertSame("Preview did not replace the player", before, observedPlayer())
            instrument.runOnMainSync {
                assertEquals("Preview did not seek the video", beforePosition[0], before.currentPosition)
                assertFalse("Preview did not start playback", before.playWhenReady)
            }
            runBlocking {
                access.release(tree.toString(), read = true, write = false)
                hasGrant = false
                assertNull("Cached matte evidence never outlives the selected read grant",
                    LocalResumeFrameExtractor.inspectLetterbox(app, tree, doc, OwnedLetterboxFixture.DurationMs))
            }
        } catch (failure: Throwable) {
            runCatching { shellOutput("screencap -p /sdcard/Download/player-preview-screens/h02-matte-failure.png") }
            throw failure
        } finally {
            try {
                activity?.let { host -> instrument.runOnMainSync { host.setContent {}; host.finish() } }
                if (hasGrant) runBlocking { AndroidFolderAccessStore(app).release(tree.toString(), read = true, write = false) }
            } finally {
                row?.let { resolver.delete(it, null, null) }
                source.delete()
                auto.serviceInfo = auto.serviceInfo.apply { flags = oldFlags }
            }
        }
    }

    @Test(timeout = 85_000)
    fun realReadOnlyPortraitRendersInHomeAndDetails() = assertReadOnlyHeroWithOptionalLogo(independentLogo = false)

    @Test(timeout = 75_000)
    fun realReadOnlyHomeAndDetailsChooseIndependentOwnedPortraits() =
        assertReadOnlyHeroWithOptionalLogo(independentLogo = false, dedicatedPortraits = true)

    @Test(timeout = 95_000)
    fun continueWatchingRetainsRoundArtworkDuringRealSwipe() =
        assertReadOnlyHeroWithOptionalLogo(independentLogo = false, resumeSwipe = true)

    @Test(timeout = 85_000)
    fun realIndependentLocalLogoPairsWithExplicitTextlessPortrait() =
        assertReadOnlyHeroWithOptionalLogo(independentLogo = true)

    @Test(timeout = 85_000)
    fun realMovieCardFallsBackToItsLocalPortraitWhenEarlierArtIsWrongOrUnreadable() =
        assertReadOnlyHeroWithOptionalLogo(independentLogo = false, posterAlternates = true)

    @Test(timeout = 100_000)
    fun realDetailsManualResetCancelsThenClearsOnlyTheSelectedMatch() =
        assertReadOnlyHeroWithOptionalLogo(independentLogo = false, manualReset = true)

    @Test(timeout = 120_000)
    fun realPosterChoiceSurvivesLibraryRebuildAndCanReturnToAutomatic() =
        assertReadOnlyHeroWithOptionalLogo(independentLogo = false, manualPoster = true)

    @Test(timeout = 110_000)
    fun realDetailsSearchLetsTheOwnerSelectTheExactEdition() =
        assertReadOnlyHeroWithOptionalLogo(independentLogo = false, manualChoice = true)

    @Test(timeout = 120_000)
    fun realCaptionScopeRequiresCurrentReadOnlyEditionAndRechecksCorrection() =
        assertReadOnlyHeroWithOptionalLogo(independentLogo = false, manualChoice = true, verifyCaptionScope = true)

    @Test(timeout = 125_000)
    fun verifiedMovieCopiesShareOnePosterButPlayTheRememberedReadOnlyFile() =
        assertReadOnlyHeroWithOptionalLogo(independentLogo = false, multipleEditions = true)

    @Test(timeout = 160_000)
    fun explicitEpisodeGroupPersistsOnlyTheChosenExactReadOnlySubset() =
        assertReadOnlyHeroWithOptionalLogo(independentLogo = false, episodeEditionSubset = true)

    @Test(timeout = 100_000)
    fun ownedLocalTrailerRendersAndReturnsWithoutChangingMovieResume() =
        assertReadOnlyHeroWithOptionalLogo(independentLogo = false, ownedTrailerClip = true)

    @Test(timeout = 105_000)
    fun ownedHeroPresentsRealMotionThenStopsBeforeTrailerRow() =
        assertReadOnlyHeroWithOptionalLogo(independentLogo = false, ownedTrailerClip = true, ownedTrailerHeroClip = true)

    @Test(timeout = 105_000)
    fun ownedHomeHeroShowsRealMotionAndOpensDetailsWithoutStartingMovie() =
        assertReadOnlyHeroWithOptionalLogo(independentLogo = false, ownedTrailerClip = true,
            ownedTrailerHeroClip = true, ownedTrailerHeroHome = true)

    @Test(timeout = 105_000)
    fun ownedDetailsRunoutFollowsLiveVideoBelowSharpLandscapeSource() =
        assertReadOnlyHeroWithOptionalLogo(independentLogo = false, ownedTrailerClip = true,
            ownedTrailerHeroClip = true, ownedTrailerHeroRunout = true)

    @Test(timeout = 140_000)
    fun ownedDetailsPreviewStopsForRealBatterySaverAndRestartsWithoutChangingAppearance() {
        val power = checkNotNull(InstrumentationRegistry.getInstrumentation().targetContext
            .getSystemService(android.os.PowerManager::class.java))
        val priorSaver = power.isPowerSaveMode
        // The dedicated hosted emulator otherwise reports charging and won't engage Saver.
        shellOutput("dumpsys battery unplug")
        try {
            setOwnedHeroTestSaver(power, false)
            assertReadOnlyHeroWithOptionalLogo(independentLogo = false, ownedTrailerClip = true,
                ownedTrailerHeroClip = true, ownedTrailerHeroSaver = true)
        } finally {
            try { setOwnedHeroTestSaver(power, priorSaver) } finally { shellOutput("dumpsys battery reset") }
        }
    }

    private fun setOwnedHeroTestSaver(power: android.os.PowerManager, enabled: Boolean) {
        shellOutput("cmd power set-mode " + (if (enabled) "1" else "0"))
        val deadline = SystemClock.uptimeMillis() + 6_000L
        while (power.isPowerSaveMode != enabled && SystemClock.uptimeMillis() < deadline) SystemClock.sleep(100L)
        assertEquals("Android Battery Saver failed to change", enabled, power.isPowerSaveMode)
    }

    /**
     * Repeat the owned color clip so slow emulators can observe both real
     * rendered colors before the one-shot decorative hero finishes.
     */
    private fun writeExtendedHeroFixture(output: java.io.OutputStream) {
        val instrument = InstrumentationRegistry.getInstrumentation()
        val cache = instrument.targetContext.cacheDir
        val input = java.io.File.createTempFile("hero-source-", ".mp4", cache)
        val result = java.io.File.createTempFile("hero-long-", ".mp4", cache)
        try {
            instrument.context.assets.open("synthetic-glass-colors.mp4").use { source ->
                input.outputStream().use { source.copyTo(it) }
            }
            val muxer = android.media.MediaMuxer(result.absolutePath,
                android.media.MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            var started = false
            try {
                var offsetUs = 0L
                val buffer = java.nio.ByteBuffer.allocate(2 * 1024 * 1024)
                val info = android.media.MediaCodec.BufferInfo()
                var tracks = IntArray(0)
                repeat(12) {
                    val extractor = android.media.MediaExtractor()
                    try {
                        extractor.setDataSource(input.absolutePath)
                        if (!started) {
                            tracks = IntArray(extractor.trackCount) { index -> muxer.addTrack(extractor.getTrackFormat(index)) }
                            check(tracks.isNotEmpty())
                            muxer.start()
                            started = true
                        }
                        tracks.indices.forEach(extractor::selectTrack)
                        var lastUs = 0L
                        while (extractor.sampleTrackIndex >= 0) {
                            buffer.clear()
                            val size = extractor.readSampleData(buffer, 0)
                            if (size < 0) break
                            val timeUs = extractor.sampleTime
                            val flags = if (extractor.sampleFlags and android.media.MediaExtractor.SAMPLE_FLAG_SYNC != 0)
                                android.media.MediaCodec.BUFFER_FLAG_KEY_FRAME else 0
                            info.set(0, size, offsetUs + timeUs, flags)
                            muxer.writeSampleData(tracks[extractor.sampleTrackIndex], buffer, info)
                            lastUs = maxOf(lastUs, timeUs)
                            extractor.advance()
                        }
                        check(lastUs > 0)
                        offsetUs += lastUs + 100_000L
                    } finally { extractor.release() }
                }
            } finally {
                try { if (started) muxer.stop() } finally { muxer.release() }
            }
            result.inputStream().use { it.copyTo(output) }
        } finally {
            input.delete()
            result.delete()
        }
    }

    private fun assertReadOnlyHeroWithOptionalLogo(
        independentLogo: Boolean, posterAlternates: Boolean = false, manualReset: Boolean = false,
        manualPoster: Boolean = false, manualChoice: Boolean = false, verifyCaptionScope: Boolean = false,
        multipleEditions: Boolean = false, episodeEditionSubset: Boolean = false, ownedTrailerClip: Boolean = false,
        ownedTrailerHeroClip: Boolean = false, ownedTrailerHeroHome: Boolean = false,
        ownedTrailerHeroRunout: Boolean = false, ownedTrailerHeroSaver: Boolean = false,
        dedicatedPortraits: Boolean = false, resumeSwipe: Boolean = false,
    ) {
        val instrument = InstrumentationRegistry.getInstrumentation()
        val app = instrument.targetContext
        val resolver = app.contentResolver
        val automation = instrument.uiAutomation
        val folder = "brr-D04-" + UUID.randomUUID().toString().take(12)
        val directory = "${Environment.DIRECTORY_DCIM}/$folder"
        val rootId = "primary:$directory"
        val authority = "com.android.externalstorage.documents"
        val expectedTree = DocumentsContract.buildTreeDocumentUri(authority, rootId)
        val tree = expectedTree.toString()
        val fileName = if (episodeEditionSubset) "Sunset Fixture 2024 S01E01 720p.mp4" else "Sunset Fixture 2024.mp4"
        val otherVersion = if (episodeEditionSubset) "Sunset Fixture 2024 S01E01 Extended 4K.mp4" else "Sunset Fixture 2024 Extended 4K.mp4"
        val unconfirmedEpisode = "Sunset Fixture 2024 S01E01 Unconfirmed.mp4"
        val imageName = "Sunset Fixture 2024-poster.png"
        val landscapeName = "Sunset Fixture 2024.png"
        val unreadableName = "Sunset Fixture 2024-cover.png"
        val alternateName = "Sunset Fixture 2024-thumbnail.png"
        val logoName = "Sunset Fixture 2024-clearlogo.png"
        val textlessName = "Sunset Fixture 2024-poster-textless.png"
        val homeHeroName = "Sunset Fixture 2024-home-hero.png"
        val detailsHeroName = "Sunset Fixture 2024-details-hero.png"
        val capturePrefix = when {
            dedicatedPortraits -> "handset-artwork-roles"
            manualReset -> "e03-locked-title"
            manualPoster -> "e03-auto-poster"
            manualChoice -> "e03-manual-edition"
            independentLogo -> "e02-real-local-mark"
            else -> "d04-real-portrait"
        }
        val scopePreferences = "cinemeta_" + LocalVideoArtworkCache.treeCachePrefix(tree)
        var selectedByTest = false
        val originalFlags = automation.serviceInfo.flags
        val testPreferences = SharedPreferencesSnapshot(app.getSharedPreferences(
            com.mangoloads.player.ui.glass.PlayerUiSettingsStore.PREFERENCES_NAME,
            android.content.Context.MODE_PRIVATE,
        ))
        val fixtures = mutableListOf<Uri>()
        var persisted = false
        var host: PreviewTestActivity? = null
        var trailerMovieTarget: LocalPlaybackTarget? = null
        val resumeSwipeTargets = ArrayList<LocalPlaybackTarget>()

        fun putFixture(collection: Uri, name: String, mime: String, write: (java.io.OutputStream) -> Unit) {
            val item = checkNotNull(resolver.insert(collection, ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, name)
                put(MediaStore.MediaColumns.MIME_TYPE, mime)
                put(MediaStore.MediaColumns.RELATIVE_PATH, "$directory/")
                put(MediaStore.MediaColumns.IS_PENDING, 1)
            }))
            fixtures += item
            checkNotNull(resolver.openOutputStream(item)).use(write)
            assertEquals(1, resolver.update(item, ContentValues().apply {
                put(MediaStore.MediaColumns.IS_PENDING, 0)
            }, null, null))
        }

        try {
            testPreferences.clearForTest()
            if (ownedTrailerClip && !ownedTrailerHeroClip) {
                val store = com.mangoloads.player.ui.glass.PlayerUiSettingsStore(app)
                store.setAppearance(store.appearance().copy(artworkMotion = false))
            }
            automation.serviceInfo = automation.serviceInfo.apply {
                flags = originalFlags or AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS
                if (ownedTrailerHeroClip) flags = flags or AccessibilityServiceInfo.FLAG_INCLUDE_NOT_IMPORTANT_VIEWS
            }
            putFixture(MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY), fileName, "video/mp4") { out ->
                instrument.context.assets.open("resume-sdr-proof.mp4").use { it.copyTo(out) }
            }
            if (resumeSwipe) {
                listOf("Marigold Fixture 2025.mp4", "Lagoon Fixture 2026.mp4").forEach { extra ->
                    putFixture(MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY), extra, "video/mp4") { out ->
                        instrument.context.assets.open("resume-sdr-proof.mp4").use { it.copyTo(out) }
                    }
                }
            }
            if (ownedTrailerClip) {
                val sidecarName = fileName.substringBeforeLast('.') + ".brr-trailer.mp4"
                putFixture(MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY), sidecarName, "video/mp4") { out ->
                    if (ownedTrailerHeroClip) writeExtendedHeroFixture(out)
                    else instrument.context.assets.open("synthetic-glass-colors.mp4").use { it.copyTo(out) }
                }
            }
            if (multipleEditions || episodeEditionSubset) {
                putFixture(MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY), otherVersion, "video/mp4") { out ->
                    instrument.context.assets.open("synthetic-bilingual.mp4").use { it.copyTo(out) }
                }
            }
            if (episodeEditionSubset) {
                putFixture(MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY), unconfirmedEpisode, "video/mp4") { out ->
                    instrument.context.assets.open("synthetic-bilingual-reordered.mp4").use { it.copyTo(out) }
                }
            }
            val images = MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
            if (resumeSwipe) {
                listOf("Sunset Fixture 2024" to Color.rgb(188, 47, 76),
                    "Marigold Fixture 2025" to Color.rgb(35, 113, 184),
                    "Lagoon Fixture 2026" to Color.rgb(37, 150, 88)).forEach { (stem, fill) ->
                    putFixture(images, "$stem-home-hero.png", "image/png") { out ->
                        val portrait = Bitmap.createBitmap(720, 1200, Bitmap.Config.ARGB_8888)
                        try {
                            Canvas(portrait).apply {
                                drawColor(fill)
                                drawCircle(360f, 335f, 69f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })
                            }
                            check(portrait.compress(Bitmap.CompressFormat.PNG, 100, out))
                        } finally { portrait.recycle() }
                    }
                }
            }
            if (dedicatedPortraits) {
                fun putHero(name: String, width: Int, height: Int, left: Int, right: Int) {
                    putFixture(images, name, "image/png") { out ->
                        val image = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                        try {
                            Canvas(image).apply {
                                drawColor(right)
                                val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = left }
                                drawRect(0f, 0f, width / 2f, height.toFloat(), paint)
                                paint.color = Color.WHITE
                                drawCircle(width / 2f, height * .23f, width * .10f, paint)
                            }
                            check(image.compress(Bitmap.CompressFormat.PNG, 100, out))
                        } finally { image.recycle() }
                    }
                }
                putHero(homeHeroName, 780, 1280, Color.rgb(25, 178, 98), Color.rgb(133, 41, 184))
                putHero(detailsHeroName, 920, 1320, Color.rgb(230, 40, 160), Color.rgb(42, 202, 135))
            }
            if (posterAlternates) {
                putFixture(images, landscapeName, "image/png") { out ->
                    val wide = Bitmap.createBitmap(720, 405, Bitmap.Config.ARGB_8888)
                    try {
                        wide.eraseColor(Color.rgb(24, 201, 72))
                        check(wide.compress(Bitmap.CompressFormat.PNG, 100, out))
                    } finally {
                        wide.recycle()
                    }
                }
                putFixture(images, unreadableName, "image/png") { out ->
                    out.write("Synthetic invalid PNG candidate".toByteArray())
                }
            }
            if (manualPoster) {
                putFixture(images, alternateName, "image/png") { out ->
                    val alternate = Bitmap.createBitmap(720, 1080, Bitmap.Config.ARGB_8888)
                    try {
                        Canvas(alternate).apply {
                            drawColor(Color.rgb(133, 41, 184))
                            drawRect(0f, 0f, 360f, 1080f,
                                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(25, 178, 98) })
                        }
                        check(alternate.compress(Bitmap.CompressFormat.PNG, 100, out))
                    } finally {
                        alternate.recycle()
                    }
                }
            }
            if (independentLogo) {
                putFixture(images, imageName, "image/png") { out ->
                    val plain = Bitmap.createBitmap(720, 1080, Bitmap.Config.ARGB_8888)
                    try {
                        plain.eraseColor(Color.rgb(18, 104, 89))
                        check(plain.compress(Bitmap.CompressFormat.PNG, 100, out))
                    } finally {
                        plain.recycle()
                    }
                }
                putFixture(images, logoName, "image/png") { out ->
                    val mark = Bitmap.createBitmap(640, 160, Bitmap.Config.ARGB_8888)
                    try {
                        Canvas(mark).apply {
                            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(152, 241, 188) }
                            drawRoundRect(14f, 20f, 626f, 140f, 26f, 26f, paint)
                            paint.color = Color.rgb(17, 61, 50)
                            paint.typeface = android.graphics.Typeface.DEFAULT_BOLD
                            paint.textSize = 66f
                            paint.textAlign = Paint.Align.CENTER
                            drawText("SUNSET FIXTURE", 320f, 104f, paint)
                        }
                        check(mark.compress(Bitmap.CompressFormat.PNG, 100, out))
                    } finally {
                        mark.recycle()
                    }
                }
            }
            putFixture(images, if (independentLogo) textlessName else imageName, "image/png") { out ->
                val poster = Bitmap.createBitmap(720, 1080, Bitmap.Config.ARGB_8888)
                try {
                    val canvas = Canvas(poster)
                    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
                    canvas.drawColor(Color.rgb(22, 43, 129))
                    paint.color = Color.rgb(245, 96, 36)
                    canvas.drawRect(0f, 0f, 360f, 1080f, paint)
                    paint.color = Color.rgb(255, 202, 112)
                    canvas.drawCircle(360f, 216f, 96f, paint)
                    check(poster.compress(Bitmap.CompressFormat.PNG, 100, out))
                } finally {
                    poster.recycle()
                }
            }
            val activity = instrument.startActivitySync(
                Intent(app, PreviewTestActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            ) as PreviewTestActivity
            host = activity
            val result = AtomicReference<Uri?>()
            val delivered = CountDownLatch(1)
            instrument.runOnMainSync {
                activity.setContent {
                    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) {
                        result.set(it)
                        delivered.countDown()
                    }
                    LaunchedEffect(Unit) { picker.launch(DocumentsContract.buildDocumentUri(authority, rootId)) }
                }
            }
            val breadcrumb = awaitPickerNode("exact synthetic portrait folder breadcrumb") {
                it.text?.toString() == folder || it.contentDescription?.toString() == folder
            }
            automation.waitForIdle(750L, 5_000L)
            val choose = awaitPickerNode("Use this exact folder") {
                it.windowId == breadcrumb.windowId && it.isEnabled &&
                    it.text?.toString()?.equals("Use this folder", ignoreCase = true) == true
            }
            // Activate the focusable picker action, not a stale coordinate during a provider refresh.
            if (!choose.performAction(AccessibilityNodeInfo.ACTION_CLICK)) tap(choose)
            shellOutput("mkdir -p /sdcard/Download/player-preview-screens")
            val confirm = try {
                awaitPickerNode("Allow this exact folder") {
                    it.windowId != choose.windowId && it.isEnabled &&
                        it.text?.toString()?.trim()?.equals("Allow", ignoreCase = true) == true
                }
            } catch (failure: IllegalStateException) {
                shellOutput("screencap -p /sdcard/Download/player-preview-screens/d04-picker-confirmation-failed.png")
                throw failure
            }
            automation.waitForIdle(350L, 5_000L)
            val settled = awaitPickerNode("settled Allow for portrait fixture") {
                it.windowId == confirm.windowId && it.isEnabled &&
                    it.text?.toString()?.trim()?.equals("Allow", ignoreCase = true) == true
            }
            tap(settled)
            assertTrue("DocumentsUI must return the exact fixture tree", delivered.await(10, TimeUnit.SECONDS))
            assertEquals(expectedTree, result.get())

            if (resumeSwipe) {
                runBlocking {
                    val access = AndroidFolderAccessStore(app)
                    access.takeRead(tree)
                    persisted = true
                    val grant = access.grants().single { it.tree == tree }
                    assertTrue(grant.read && !grant.write)
                    val scanned = SafLocalMediaSource(app, expectedTree).scan()
                    val movies = scanned.filter { it.kind == LocalMediaKind.VIDEO }.sortedBy { it.displayName }
                    assertEquals(3, movies.size)
                    val colors = listOf(Color.rgb(188, 47, 76), Color.rgb(35, 113, 184), Color.rgb(37, 150, 88))
                    movies.forEachIndexed { index, movie ->
                        val uri = DocumentsContract.buildDocumentUriUsingTree(expectedTree, movie.documentId)
                        val target = LocalPlaybackTarget(tree, movie.documentId, uri.toString(), movie.displayName)
                        resumeSwipeTargets += target
                        val edition = checkNotNull(VerifiedLocalVideoRevision.read(app, expectedTree, movie.documentId))
                        val image = Bitmap.createBitmap(320, 180, Bitmap.Config.ARGB_8888)
                        val bytes = java.io.ByteArrayOutputStream()
                        try {
                            Canvas(image).apply {
                                drawColor(colors[index])
                                drawCircle(160f, 81f, 29f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })
                            }
                            assertTrue(image.compress(Bitmap.CompressFormat.JPEG, 92, bytes))
                        } finally { image.recycle() }
                        val requested = 2_725L
                        assertTrue(ResumeFrameCache.store(app, edition, requested, ObservedResumeFrame(2_750L, bytes.toByteArray())))
                        ResumePositions.save(app, target, requested, 4_000L)
                    }
                    val positions = ResumePositions.loadForDocuments(app, tree, movies.map { it.documentId })
                    assertEquals(3, positions.size)
                    instrument.runOnMainSync {
                        activity.setContent {
                            PlayerTheme {
                                CinemaLibrary(tree, "Owned resume carousel", LocalCatalogue.build(scanned),
                                    indexedMedia = scanned, resume = positions, loadResumeFrames = true, onPlay = {})
                            }
                        }
                    }
                }
                assertOwnedPortraitPagerMovesWithoutDeforming()
                assertResumeShelfMovesWithoutStretching()
                return
            }
            if (multipleEditions || episodeEditionSubset) {
                runBlocking {
                    val access = AndroidFolderAccessStore(app)
                    access.takeRead(tree)
                    persisted = true
                    val grant = access.grants().single { it.tree == tree }
                    assertTrue(grant.read)
                    assertFalse(grant.write)
                    assertNull("Do not replace an existing owner library", access.selected())
                    access.saveSelected(tree, folder)
                    selectedByTest = true
                }
                if (episodeEditionSubset) assertConfirmedEpisodeSubset(activity, app, expectedTree, fileName, otherVersion, unconfirmedEpisode)
                else assertRememberedReadOnlyMovieCopy(activity, expectedTree, listOf(fileName, otherVersion))
                return
            }
            val previewPlayed = AtomicReference<Pair<DiscoveredLocalMedia, Uri?>?>()
            var trailerFixtureIndex: List<DiscoveredLocalMedia> = emptyList()
            val titles = runBlocking {
                val access = AndroidFolderAccessStore(app)
                access.takeRead(tree)
                persisted = true
                val grant = access.grants().single { it.tree == tree }
                assertTrue(grant.read)
                assertFalse(grant.write)
                val scanned = SafLocalMediaSource(app, expectedTree).scan()
                assertEquals("$rootId/$fileName", scanned.single { it.kind == LocalMediaKind.VIDEO }.documentId)
                if (ownedTrailerClip) {
                    trailerFixtureIndex = scanned
                    val movie = scanned.single { it.kind == LocalMediaKind.VIDEO }
                    val clip = checkNotNull(LocalTrailerSidecar.select(movie, scanned))
                    assertEquals(LocalMediaKind.TRAILER, clip.kind)
                    val source = SafLocalMediaSource(app, expectedTree)
                    assertEquals(DocumentsContract.buildDocumentUriUsingTree(expectedTree, clip.documentId), source.resolveTrailer(movie, clip))
                    assertNull("A stale trailer observation must not open",
                        source.resolveTrailer(movie, clip.copy(modifiedAtEpochMs = checkNotNull(clip.modifiedAtEpochMs) + 1L)))
                    val target = LocalPlaybackTarget(tree, movie.documentId,
                        DocumentsContract.buildDocumentUriUsingTree(expectedTree, movie.documentId).toString(), "Owned feature")
                    trailerMovieTarget = target
                    ResumePositions.save(app, target, 2_725L, 4_000L)
                }
                val discovered = LocalCatalogue.build(scanned)
                val art = checkNotNull(LocalArtworkResolver.create(app, tree))
                val candidates = art.findHeroPosterCandidates(discovered.single(), preferTextless = false)
                val poster = candidates.single { it.uri == DocumentsContract.buildDocumentUriUsingTree(expectedTree, "$rootId/$imageName") }
                assertEquals(720, poster.width)
                assertEquals(1080, poster.height)
                if (dedicatedPortraits) {
                    val title = discovered.single()
                    val home = art.findHeroPosterCandidates(title, false, PortraitHeroRole.HOME)
                    val details = art.findHeroPosterCandidates(title, false, PortraitHeroRole.DETAILS)
                    assertEquals(DocumentsContract.buildDocumentUriUsingTree(expectedTree, "$rootId/$homeHeroName"),
                        orderHeroPosters(home, null, false, role = PortraitHeroRole.HOME).first())
                    assertEquals(DocumentsContract.buildDocumentUriUsingTree(expectedTree, "$rootId/$detailsHeroName"),
                        orderHeroPosters(details, null, false, role = PortraitHeroRole.DETAILS).first())
                    assertEquals(listOf(DocumentsContract.buildDocumentUriUsingTree(expectedTree, "$rootId/$imageName")),
                        art.findSidecarArtworkChoices(title, LocalArtworkRole.POSTER))
                }
                if (posterAlternates) {
                    assertEquals(listOf(landscapeName, unreadableName, imageName).map {
                        DocumentsContract.buildDocumentUriUsingTree(expectedTree, "$rootId/$it")
                    }, art.findSidecarArtworkChoices(discovered.single(), LocalArtworkRole.POSTER))
                }
                if (manualReset || manualPoster || manualChoice) {
                    assertNull("The fixture must not replace another selected library", access.selected())
                    access.saveSelected(tree, folder)
                    selectedByTest = true
                }
                if (manualPoster) {
                    val chosen = DocumentsContract.buildDocumentUriUsingTree(expectedTree, "$rootId/$alternateName")
                    assertEquals(listOf(imageName, alternateName).map {
                        DocumentsContract.buildDocumentUriUsingTree(expectedTree, "$rootId/$it")
                    }, localPosterOptions(art, discovered.single()))
                    val unrelated = discovered.single().copy(key = "file:other-poster", title = "Different Movie", files = emptyList())
                    assertFalse("A different title cannot pin this poster", setLocalPoster(app, tree, unrelated, chosen))
                }
                if (manualChoice) {
                    val owned = discovered.single()
                    val prefs = app.getSharedPreferences(scopePreferences, android.content.Context.MODE_PRIVATE)
                    assertTrue(prefs.edit().putLong("movie-credits:${owned.key}:tt1234567", System.currentTimeMillis()).commit())
                }
                if (manualReset) {
                    val owned = discovered.single()
                    val publicId = "tt1234567"
                    saveListing(app, tree, owned, ListingMatch(publicId, owned.title, "2024", ""), requireCurrentSelection = true) { url ->
                        assertTrue(url.endsWith("/meta/movie/$publicId.json"))
                        JSONObject().put("meta", JSONObject().put("id", publicId).put("type", "movie").put("name", owned.title))
                    }
                    val prefs = app.getSharedPreferences(scopePreferences, android.content.Context.MODE_PRIVATE)
                    // Owned local cooldown leaves provider calls disabled for the actual Details journey.
                    assertTrue(prefs.edit()
                        .putLong("movie-credits:${owned.key}:$publicId", System.currentTimeMillis())
                        .putLong("attempt:${owned.key}", 1234L)
                        .putString("file:unrelated-fixture", """{"manual":true,"id":"tt7654321","summary":"Keep peer"}""")
                        .putString("local-sidecar:${owned.key}", """{"summary":"Owned local sidecar"}""")
                        .commit())
                }
                if (independentLogo) {
                    assertEquals(listOf(DocumentsContract.buildDocumentUriUsingTree(expectedTree, "$rootId/$logoName")),
                        art.findHeroLogos(discovered.single()))
                    val tagged = art.findHeroPosterCandidates(discovered.single(), preferTextless = true).first()
                    assertTrue(tagged.textless)
                    assertEquals(DocumentsContract.buildDocumentUriUsingTree(expectedTree, "$rootId/$textlessName"), tagged.uri)
                    assertFalse(candidates.any { it.uri == tagged.uri })
                }
                discovered
            }
            val queries = java.util.concurrent.CopyOnWriteArrayList<String>()
            val fetchEdition: (String) -> JSONObject = { address ->
                queries.add(address)
                when (address) {
                    "https://v3-cinemeta.strem.io/catalog/movie/top/search=Sunset%20Fixture.json" -> {
                        fun result(id: String, type: String, name: String, year: String) = JSONObject()
                            .put("id", id).put("type", type).put("name", name).put("releaseInfo", year)
                        JSONObject().put("metas", JSONArray()
                            .put(result("tt1111111", "series", "Wrong scope fixture", "2024"))
                            .put(result("tt7654321", "movie", "Older fixture edition", "1998"))
                            .put(result("tt1234567", "movie", "Restored fixture edition", "2024")))
                    }
                    "https://v3-cinemeta.strem.io/meta/movie/tt1234567.json" ->
                        JSONObject().put("meta", JSONObject().put("id", "tt1234567").put("type", "movie")
                            .put("released", "2024-11-08").put("description", "Verified restored fixture"))
                    else -> error("Unexpected catalogue request from fixture: $address")
                }
            }
            instrument.runOnMainSync {
                androidx.core.view.WindowCompat.setDecorFitsSystemWindows(activity.window, false)
                activity.window.statusBarColor = Color.TRANSPARENT
                activity.window.navigationBarColor = Color.TRANSPARENT
                androidx.core.view.WindowInsetsControllerCompat(activity.window, activity.window.decorView).apply {
                    isAppearanceLightStatusBars = false
                    isAppearanceLightNavigationBars = false
                }
                activity.setContent {
                    PlayerTheme {
                        CinemaLibrary(tree, "Synthetic portrait fixture", titles, onPlay = {},
                            onPlayFromControl = { media, artwork, _ -> previewPlayed.set(media to artwork) },
                            indexedMedia = trailerFixtureIndex,
                            catalogueFetch = if (manualChoice) fetchEdition else ProductionFetch)
                    }
                }
            }
            if (posterAlternates) {
                assertOwnedAlternateMoviePoster()
            } else {
                if (ownedTrailerHeroHome) {
                    assertOwnedHeroJourney(previewPlayed, homeOnly = true)
                } else {
                    if (ownedTrailerHeroClip) tapVisibleOwnedHomeArtwork()
                    else tap(assertHeroShowsOwnedPortrait("Title details", "$capturePrefix-home", requireLogo = independentLogo,
                        alternateColors = dedicatedPortraits, recordExactFrame = dedicatedPortraits))
                    if (!ownedTrailerHeroClip) {
                        assertHeroShowsOwnedPortrait("Title artwork for Sunset Fixture", "$capturePrefix-details", requireLogo = independentLogo,
                            dedicatedDetailColors = dedicatedPortraits, recordExactFrame = dedicatedPortraits)
                    }
                }
                if (manualReset) {
                    assertActualManualReset(tree, app.getSharedPreferences(scopePreferences, android.content.Context.MODE_PRIVATE), titles.single())
                    val retained = runBlocking { SafLocalMediaSource(app, expectedTree).scan() }
                    assertEquals(titles.single().files.single().documentId, retained.single { it.kind == LocalMediaKind.VIDEO }.documentId)
                } else if (manualPoster) {
                    assertActualPortraitChoice(activity, tree, expectedTree, titles.single())
                } else if (manualChoice) {
                    assertActualEditionSelection(app.getSharedPreferences(scopePreferences, android.content.Context.MODE_PRIVATE),
                        titles.single(), queries)
                    if (verifyCaptionScope) assertActualCaptionScope(app, tree, expectedTree, titles.single(), scopePreferences)
                } else if (ownedTrailerClip) {
                    val target = checkNotNull(trailerMovieTarget)
                    when {
                        ownedTrailerHeroHome -> Unit // already exercised the real Home → Details handoff above
                        ownedTrailerHeroClip -> assertOwnedHeroJourney(previewPlayed,
                            checkRunout = ownedTrailerHeroRunout, checkSaver = ownedTrailerHeroSaver)
                        else -> assertOwnedTrailerJourney(previewPlayed)
                    }
                    val clip = trailerFixtureIndex.single { it.kind == LocalMediaKind.TRAILER }
                    runBlocking {
                        assertEquals(2_725L, ResumePositions.load(app, tree, target.documentId))
                        assertEquals(0L, ResumePositions.load(app, tree, clip.documentId))
                    }
                    val rescanned = runBlocking { SafLocalMediaSource(app, expectedTree).scan() }
                    assertEquals(trailerFixtureIndex.associateBy { it.documentId }, rescanned.associateBy { it.documentId })
                } else if (!independentLogo) assertOwnedPreviewPlayAboveDock(previewPlayed, titles.single().files.single())
            }
        } finally {
            try {
                host?.let { instrument.runOnMainSync { it.setContent {}; it.finish() } }
                trailerMovieTarget?.let { target -> runBlocking { ResumePositions.save(app, target, 0L) } }
                if (resumeSwipeTargets.isNotEmpty()) runBlocking {
                    resumeSwipeTargets.forEach { ResumePositions.save(app, it, 0L) }
                    ResumeShelfFrames.clearTree(app, tree)
                }
                if (persisted) runBlocking {
                    val access = AndroidFolderAccessStore(app)
                    if (selectedByTest && access.selected() == tree) access.clearSelected()
                    access.release(tree, read = true, write = false)
                }
                if (manualReset || manualChoice || multipleEditions) app.deleteSharedPreferences(scopePreferences)
                if (multipleEditions) app.deleteSharedPreferences("cinema_editions_" + LocalVideoArtworkCache.treeCachePrefix(tree))
                if (episodeEditionSubset) app.deleteSharedPreferences("cinema_episode_versions_" + LocalVideoArtworkCache.treeCachePrefix(tree))
                if (manualPoster) app.deleteSharedPreferences("manual_posters_" + LocalVideoArtworkCache.treeCachePrefix(tree))
            } finally {
                fixtures.asReversed().forEach { resolver.delete(it, null, null) }
                check(folder.matches(Regex("brr-D04-[a-z0-9-]{12}")))
                check(Environment.DIRECTORY_DCIM == "DCIM")
                shellOutput("rmdir /sdcard/$directory")
                testPreferences.restore()
                automation.serviceInfo = automation.serviceInfo.apply { flags = originalFlags }
            }
        }
    }

    private fun tapVisibleOwnedHomeArtwork() {
        val instrument = InstrumentationRegistry.getInstrumentation()
        val automation = instrument.uiAutomation
        val owner = instrument.targetContext.packageName
        fun playingArtwork(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
            if (node.isVisibleToUser && node.viewIdResourceName == "owned-trailer-hero-visible") return node
            for (i in 0 until node.childCount) node.getChild(i)?.let(::playingArtwork)?.let { return it }
            return null
        }
        val artwork = awaitStableTouchNode("playing Home artwork before touching Details") {
            automation.rootInActiveWindow?.takeIf { it.packageName?.toString() == owner }?.let(::playingArtwork)
        }
        val bounds = Rect().also(artwork::getBoundsInScreen)
        // Stay inside the moving image, away from its title and distinct Play button.
        shellOutput("input tap ${bounds.left + bounds.width() / 4} ${bounds.top + bounds.height() / 5}")
    }

    private fun assertOwnedHeroJourney(
        movieStarts: AtomicReference<Pair<DiscoveredLocalMedia, Uri?>?>, homeOnly: Boolean = false,
        checkRunout: Boolean = false, checkSaver: Boolean = false,
    ) {
        val instrument = InstrumentationRegistry.getInstrumentation()
        val automation = instrument.uiAutomation
        val capture = when {
            checkSaver -> "f05-saver"
            checkRunout -> "f04-detail"
            homeOnly -> "f03-home"
            else -> "f03-detail"
        }
        fun visible(tag: String): AccessibilityNodeInfo? {
            fun scan(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
                if (node.isVisibleToUser && node.viewIdResourceName == tag) return node
                for (i in 0 until node.childCount) node.getChild(i)?.let(::scan)?.let { return it }
                return null
            }
            return automation.rootInActiveWindow?.takeIf { it.packageName == instrument.targetContext.packageName }?.let(::scan)
        }
        fun awaitFrame(redFrame: Boolean) {
            val deadline = SystemClock.uptimeMillis() + 12_000L
            while (SystemClock.uptimeMillis() < deadline) {
                val found = automation.takeScreenshot()?.let { image ->
                    try {
                        val sharpY = image.height * 17 / 100
                        fun sourceColor(x: Int, y: Int, threshold: Int, gap: Int): Boolean {
                            val px = image.getPixel(x, y)
                            val red = Color.red(px)
                            val green = Color.green(px)
                            val blue = Color.blue(px)
                            return if (redFrame) red > threshold && red > green + gap && red > blue + gap
                            else blue > threshold && blue > green + gap && blue > red + gap
                        }
                        val sharp = listOf(image.width / 4, image.width * 3 / 4).all { x ->
                            sourceColor(x, sharpY, 140, 100)
                        }
                        val matched = if (!checkRunout) sharp else {
                            // Verify actual moving color below the former fit-only join,
                            // not a player-state tag. The new crop is aspect-correct.
                            val belowSourceY = image.width * 9 / 16 + image.height / 15
                            val below = belowSourceY in (sharpY + 1) until image.height &&
                                listOf(image.width / 4, image.width * 3 / 4).all { x ->
                                    sourceColor(x, belowSourceY, 94, 66)
                                }
                            sharp && below
                        }
                        if (matched) {
                            val phase = if (redFrame) "red" else "blue"
                            androidx.test.platform.io.PlatformTestStorageRegistry.getInstance()
                                .openOutputFile("$capture-owned-hero-validated-$phase.png").use {
                                    check(image.compress(Bitmap.CompressFormat.PNG, 100, it))
                                }
                        }
                        matched
                    } finally { image.recycle() }
                } ?: false
                if (found) return
                SystemClock.sleep(100L)
            }
            error("The settled owned trailer hero did not render the ${if (redFrame) "red" else "blue"} owned frame")
        }
        val power = checkNotNull(instrument.targetContext.getSystemService(android.os.PowerManager::class.java))
        val appearanceStore = com.mangoloads.player.ui.glass.PlayerUiSettingsStore(instrument.targetContext)
        val savedAppearance = appearanceStore.appearance().encode()
        try {
            awaitStableTouchNode("visible owned trailer hero") { visible("owned-trailer-hero-visible") }
            awaitFrame(redFrame = true)
            shellOutput("screencap -p /sdcard/Download/player-preview-screens/$capture-owned-hero-red.png")
            awaitFrame(redFrame = false)
            shellOutput("screencap -p /sdcard/Download/player-preview-screens/$capture-owned-hero-blue.png")
            if (homeOnly) {
                tapVisibleOwnedHomeArtwork()
                awaitStableTouchNode("Details after tapping the Home video background") { visible("cinema-title-details") }
                assertNull("Home title artwork opens Details, not the feature movie", movieStarts.get())
                return
            }
            if (checkSaver) {
                setOwnedHeroTestSaver(power, true)
                val deadline = SystemClock.uptimeMillis() + 6_000L
                while (visible("owned-trailer-hero-visible") != null && SystemClock.uptimeMillis() < deadline) SystemClock.sleep(100L)
                assertNull("Battery Saver must detach the decorative decoder", visible("owned-trailer-hero-visible"))
                assertHeroShowsOwnedPortrait("Title artwork for Sunset Fixture", "f05-saver-poster")
                assertEquals("Settings should not be rewritten on saver", savedAppearance, appearanceStore.appearance().encode())
                setOwnedHeroTestSaver(power, false)
                awaitStableTouchNode("Decorative trailer reattached after Battery Saver") { visible("owned-trailer-hero-visible") }
                awaitFrame(redFrame = true)
                assertEquals("Settings should not be rewritten after saver", savedAppearance, appearanceStore.appearance().encode())
                shellOutput("screencap -p /sdcard/Download/player-preview-screens/f05-saver-motion-restored.png")
            }
            val list = awaitStableTouchNode("Details before scrolling away") { visible("cinema-title-details") }
            val bounds = Rect().also(list::getBoundsInScreen)
            val x = bounds.centerX()
            shellOutput("input swipe $x ${bounds.top + bounds.height() * 4 / 5} $x ${bounds.top + bounds.height() / 5} 480")
            SystemClock.sleep(1_200L) // Past the hero's normal restart dwell.
            assertNull("A scrolled-away hero must remain detached after the normal restart dwell",
                visible("owned-trailer-hero-visible"))
            assertNull("Hero playback never starts the feature film", movieStarts.get())
            shellOutput("screencap -p /sdcard/Download/player-preview-screens/f03-detail-offscreen-stopped.png")
        } catch (failure: Throwable) {
            runCatching { shellOutput("screencap -p /sdcard/Download/player-preview-screens/$capture-hero-failed.png") }
            throw failure
        }
    }

    private fun assertOwnedTrailerJourney(movieStarts: AtomicReference<Pair<DiscoveredLocalMedia, Uri?>?>) {
        val instrument = InstrumentationRegistry.getInstrumentation()
        val automation = instrument.uiAutomation
        val ownerPackage = instrument.targetContext.packageName
        fun find(predicate: (AccessibilityNodeInfo) -> Boolean): AccessibilityNodeInfo? {
            fun scan(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
                if (node.isVisibleToUser && predicate(node)) return node
                for (i in 0 until node.childCount) node.getChild(i)?.let(::scan)?.let { return it }
                return null
            }
            return automation.rootInActiveWindow?.takeIf { it.packageName?.toString() == ownerPackage }?.let(::scan)
        }
        try {
            val more = awaitStableTouchNode("Details More menu") {
                find { it.contentDescription?.toString() == "More" && it.isEnabled && it.isClickable }
            }
            assertTrue("The Details menu is accessible", more.performAction(AccessibilityNodeInfo.ACTION_CLICK))
            val launch = awaitStableTouchNode("Watch local trailer action in More") {
                find { it.text?.toString() == "Watch local trailer" }
                    ?.let { label -> generateSequence(label) { it.parent }.take(4)
                        .firstOrNull { it.isEnabled && it.isClickable && it.actionList.any { action ->
                            action.id == AccessibilityNodeInfo.AccessibilityAction.ACTION_CLICK.id
                        } } }
            }
            assertTrue("The owned trailer action is accessible", launch.performAction(AccessibilityNodeInfo.ACTION_CLICK))
            awaitStableTouchNode("separate trailer presentation") {
                find { it.contentDescription?.toString() == "Back to library" }
            }
            fun awaitOwnedVideoColor(redFrame: Boolean) {
                val deadline = SystemClock.uptimeMillis() + 12_000L
                while (SystemClock.uptimeMillis() < deadline) {
                    val decoded = automation.takeScreenshot()?.let { bitmap ->
                        try {
                            // Compare actual pixels away from the play/pause overlay. The owned
                            // 14-second H.264 clip has one red-to-blue transition, at 10 seconds.
                            val windowMatches = listOf(bitmap.width / 4, bitmap.width * 3 / 4).all { x ->
                                listOf(bitmap.height * 7 / 16, bitmap.height * 9 / 16).all { y ->
                                    val pixel = bitmap.getPixel(x, y)
                                    val red = Color.red(pixel)
                                    val green = Color.green(pixel)
                                    val blue = Color.blue(pixel)
                                    if (redFrame) red > 140 && red > green + 100 && red > blue + 100
                                    else blue > 140 && blue > green + 100 && blue > red + 100
                                }
                            }
                            val bar = bitmap.getPixel(bitmap.width / 4, bitmap.height / 4)
                            windowMatches && Color.red(bar) < 12 && Color.green(bar) < 12 && Color.blue(bar) < 12
                        } finally { bitmap.recycle() }
                    } ?: false
                    if (decoded) return
                    SystemClock.sleep(100L)
                }
                error("The separate trailer did not display the owned ${if (redFrame) "red" else "blue"} H.264 frame")
            }
            awaitOwnedVideoColor(redFrame = true)
            shellOutput("screencap -p /sdcard/Download/player-preview-screens/f02-owned-trailer-red.png")
            awaitOwnedVideoColor(redFrame = false)
            shellOutput("screencap -p /sdcard/Download/player-preview-screens/f02-owned-trailer.png")
            assertNull("Opening a trailer must not start movie playback", movieStarts.get())
            assertTrue(automation.performGlobalAction(android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_BACK))
            awaitStableTouchNode("same Details after closing the trailer") {
                find { it.viewIdResourceName == "cinema-title-details" }
            }
            assertNull("Closing a trailer must not start movie playback", movieStarts.get())
        } catch (failure: Throwable) {
            runCatching { shellOutput("screencap -p /sdcard/Download/player-preview-screens/f02-owned-trailer-failed.png") }
            throw failure
        }
    }

    private fun assertConfirmedEpisodeSubset(
        host: PreviewTestActivity,
        app: android.content.Context,
        tree: Uri,
        firstName: String,
        chosenName: String,
        unknownName: String,
    ) = runBlocking {
        val t = tree.toString()
        val indexed = SafLocalMediaSource(app, tree).scan()
        val title = LocalCatalogue.build(indexed).single()
        assertTrue(title.isSeries)
        val first = indexed.single { it.displayName == firstName }
        val chosen = indexed.single { it.displayName == chosenName }
        val unknown = indexed.single { it.displayName == unknownName }
        val slot = checkNotNull(EpisodeEditionCandidates.forSlot(t, title.key, 1, 1, title.files))
        val token = { file: DiscoveredLocalMedia -> checkNotNull(indexedWatchEdition(t, file)).cacheBindingToken() }
        val picks = setOf(token(first), token(chosen))
        val store = LocalEpisodeEditionStore(app, t)
        assertTrue("A filename never records an episode grouping", store.load(listOf(slot)).isEmpty())
        assertNull("Reject an association when the original selection is obsolete", store.confirm(slot, picks) { false })
        val instrument = InstrumentationRegistry.getInstrumentation()
        val automation = instrument.uiAutomation
        val model = LibraryViewModel(app.applicationContext as Application,
            FolderUiState(folder = LocalFolder(t, "Owned episode copies"), busy = false),
            LibrarySessionState(tree = t, media = indexed, hasCompletedScan = true, committedScanRevision = 1L),
            restorePersistedFolder = false, enableCatalogueEnrichment = false)
        fun all(predicate: (AccessibilityNodeInfo) -> Boolean): List<AccessibilityNodeInfo> = buildList {
            fun walk(node: AccessibilityNodeInfo) {
                if (node.isVisibleToUser && predicate(node)) add(node)
                for (i in 0 until node.childCount) node.getChild(i)?.let(::walk)
            }
            automation.rootInActiveWindow?.let(::walk)
        }
        fun waitNode(label: String, matches: (AccessibilityNodeInfo) -> Boolean): AccessibilityNodeInfo {
            val deadline = SystemClock.uptimeMillis() + 11_000
            while (SystemClock.uptimeMillis() < deadline) {
                all(matches).firstOrNull()?.let { return it }
                SystemClock.sleep(100)
            }
            val seen = all { it.text != null || it.contentDescription != null }.take(20).map { it.text ?: it.contentDescription }
            error("Missing $label in owned episode journey; visible=$seen")
        }
        fun named(label: String): (AccessibilityNodeInfo) -> Boolean =
            { it.text?.toString() == label || it.contentDescription?.toString() == label }
        fun activate(node: AccessibilityNodeInfo) {
            for (ancestor in generateSequence(node) { it.parent }.take(4)) {
                if (ancestor.isClickable && ancestor.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return
            }
            tap(node)
        }
        fun show(label: String, forward: Boolean = true, selector: (AccessibilityNodeInfo) -> Boolean = named(label)): AccessibilityNodeInfo {
            fun scroll(down: Boolean) {
                // The separate-versions dialog can briefly leave no active window.
                // The visible Details node itself identifies the valid touch viewport.
                val pane = waitNode("Details list with touch bounds") {
                    it.viewIdResourceName == "cinema-title-details" && !Rect().also(it::getBoundsInScreen).isEmpty
                }
                val viewport = Rect().also(pane::getBoundsInScreen)
                val x = viewport.centerX()
                val mid = viewport.centerY()
                val delta = maxOf(28, viewport.height() / 14)
                val start = if (down) mid + delta else mid - delta
                val finish = if (down) mid - delta else mid + delta
                shellOutput("input swipe $x $start $x $finish 480")
                SystemClock.sleep(120)
            }
            // A one-page accessibility jump can skip the only Group button on a
            // 320×640 viewport. Search through bounded real touch increments.
            repeat(12) {
                all(selector).firstOrNull()?.let { return it }
                scroll(forward)
            }
            repeat(10) {
                all(selector).firstOrNull()?.let { return it }
                scroll(!forward)
            }
            return waitNode(label, selector)
        }
        fun episodeAction(spoken: String): (AccessibilityNodeInfo) -> Boolean = { node ->
            // Verify the actionable TalkBack label, not Compose's optional raw resource-ID mapping.
            node.contentDescription?.toString() == spoken &&
                generateSequence(node) { it.parent }.take(3).any { candidate ->
                    candidate.isEnabled && candidate.actionList.any {
                        it.id == AccessibilityNodeInfo.AccessibilityAction.ACTION_CLICK.id
                    }
                }
        }
        val groupAction = episodeAction("Group episode versions")
        val versionsAction = episodeAction("Versions")
        fun picture(name: String) {
            shellOutput("screencap -p /sdcard/Download/player-preview-screens/$name.png")
        }
        fun target(file: DiscoveredLocalMedia) =
            LocalPlaybackTarget(t, file.documentId, DocumentsContract.buildDocumentUriUsingTree(tree, file.documentId).toString(), file.displayName)
        try {
            ResumePositions.save(app, target(first), 2_725L, 4_000L)
            ResumePositions.save(app, target(chosen), 820L, 4_000L)
            instrument.runOnMainSync {
                androidx.core.view.WindowCompat.setDecorFitsSystemWindows(host.window, false)
                host.setContent { PlayerTheme { Cinema(model) } }
            }
            activate(waitNode("Shows dock tab") { it.viewIdResourceName == "player-dock-tab-2" && it.isClickable })
            activate(waitNode("fixture series poster") {
                it.contentDescription?.toString()?.startsWith("Sunset Fixture, 2024, TV show") == true
            })
            // The episode rail is the default. Expand the complete local file list
            // before exercising grouping and version selection.
            show("Show all episode files")
            activate(awaitStableTouchNode("Show all episode files") {
                all(named("Show all episode files")).firstOrNull()
            })
            waitNode("expanded episode file list", named("Hide episode files"))
            show(title.files.first().displayName)
            picture("e07-confirm-episode-controls")
            activate(show("Group episode versions", selector = groupAction))
            fun checkbox(label: String, checked: Boolean): AccessibilityNodeInfo =
                waitNode("$label checkbox checked=$checked") { node ->
                    named(label)(node) && generateSequence(node) { it.parent }.take(4).any {
                        it.isCheckable && it.isEnabled && it.isChecked == checked
                    }
                }
            // The Android modal is mounted before its touch/accessibility bounds settle.
            // Gate on the active dialog and observe each selection before submitting.
            waitNode("active confirmation sheet", named("Close sheet"))
            var previous = Rect()
            var stableReads = 0
            val settleDeadline = SystemClock.uptimeMillis() + 4_000
            while (stableReads < 3 && SystemClock.uptimeMillis() < settleDeadline) {
                val bounds = Rect().also(checkbox(firstName, checked = false)::getBoundsInScreen)
                stableReads = if (!bounds.isEmpty && bounds == previous) stableReads + 1 else 0
                previous = bounds
                if (stableReads < 3) SystemClock.sleep(100)
            }
            assertEquals("The modal choices settle before the first touch", 3, stableReads)
            fun select(label: String) {
                val labelNode = checkbox(label, checked = false)
                val action = checkNotNull(generateSequence(labelNode) { it.parent }.take(4)
                    .firstOrNull { it.isCheckable && it.isEnabled && it.isClickable })
                assertTrue("The episode choice accepts its accessibility action",
                    action.performAction(AccessibilityNodeInfo.ACTION_CLICK))
            }
            select(firstName)
            checkbox(firstName, checked = true)
            select(chosenName)
            checkbox(chosenName, checked = true)
            checkbox(unknownName, checked = false)
            val submit = waitNode("enabled confirmation button") { node ->
                named("Group selected files")(node) && generateSequence(node) { it.parent }.take(4)
                    .any { it.isEnabled && it.isClickable }
            }
            picture("e07-confirm-episode-subset")
            tap(submit)
            waitNode("Details restored after confirming exact versions") {
                it.viewIdResourceName == "cinema-title-details"
            }
            val proofLabel = app.getString(com.mangoloads.player.R.string.player_episode_with_confirmed_versions, 1, 2)
            show(proofLabel)
            show(unknownName)
            val confirmed = store.load(listOf(slot)).getValue(slot.slotKey)
            assertEquals(picks, confirmed.revisions.toSet())
            assertEquals(setOf(first, chosen), confirmed.activeCopies(slot).toSet())
            assertFalse("An unchecked copy remains separate", unknown in confirmed.activeCopies(slot))
            assertNull("Cannot select a file outside the owner-confirmed subset", store.choose(slot, confirmed, unknown) { true })
            // Versions belongs to the grouped row above the remaining independent file.
            activate(show("Versions", forward = false, selector = versionsAction))
            val candidate = waitNode("selected file version") { it.contentDescription?.toString()?.startsWith("$chosenName,") == true }
            activate(candidate)
            // The grouped row may be just above the viewport after the list
            // remeasures. Verify the modal has gone before scrolling Details.
            waitNode("closed version picker") { it.viewIdResourceName == "cinema-title-details" }
            show(proofLabel, forward = false)
            val reloaded = LocalEpisodeEditionStore(app, t).load(listOf(slot)).getValue(slot.slotKey)
            assertEquals(chosen, reloaded.chosenFile(slot))
            activate(show("Versions", selector = versionsAction))
            waitNode("checked original after opening picker again") {
                it.contentDescription?.toString()?.startsWith("$chosenName,") == true &&
                    (it.isChecked || it.isSelected || it.stateDescription?.toString() == app.getString(com.mangoloads.player.R.string.nav_item_selected))
            }
            picture("e07-confirmed-episode-version")
            assertTrue(automation.performGlobalAction(android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_BACK))
            activate(show(proofLabel))
            val native = withTimeout(10_000) { model.playback.first { it.target != null }.target!! }
            assertEquals(target(chosen).uri, native.uri)
            assertEquals(820L, native.positionMs)
            assertEquals(2_725L, ResumePositions.load(app, t, first.documentId))
            instrument.runOnMainSync { model.closePlayback() }
            val wrongRevision = first.copy(modifiedAtEpochMs = checkNotNull(first.modifiedAtEpochMs) + 1L)
            val changed = checkNotNull(EpisodeEditionCandidates.forSlot(t, title.key, 1, 1, listOf(wrongRevision, chosen, unknown)))
            assertTrue("A replaced member invalidates the saved view", store.load(listOf(changed)).isEmpty())
            activate(show("Versions", selector = versionsAction))
            val separateAction = awaitStableTouchNode("enabled Separate versions button") {
                all(named("Separate versions")).firstNotNullOfOrNull { label ->
                    generateSequence(label) { it.parent }.take(4).firstOrNull { node ->
                        node.isEnabled && node.isClickable && node.actionList.any {
                            it.id == AccessibilityNodeInfo.AccessibilityAction.ACTION_CLICK.id
                        }
                    }
                }
            }
            assertTrue("Separate versions exposes its enabled accessibility action",
                separateAction.performAction(AccessibilityNodeInfo.ACTION_CLICK))
            val separated = withTimeoutOrNull(5_000L) {
                while (store.load(listOf(slot)).isNotEmpty()) delay(100L)
                true
            } == true
            assertTrue("The action clears the exact stored episode group before returning to Details", separated)
            waitNode("Details restored after separating versions") { it.viewIdResourceName == "cinema-title-details" }
            show("Episode 1 · Unconfirmed local file")
            assertTrue(store.load(listOf(slot)).isEmpty())
            assertEquals(indexed.filter { it.kind == LocalMediaKind.VIDEO }.map { it.documentId }.toSet(),
                SafLocalMediaSource(app, tree).scan().filter { it.kind == LocalMediaKind.VIDEO }.map { it.documentId }.toSet())
            val grant = AndroidFolderAccessStore(app).grants().single { it.tree == t }
            assertTrue(grant.read)
            assertFalse(grant.write)
        } catch (failure: Throwable) {
            runCatching { picture("e07-confirm-episode-failed") }
            throw failure
        } finally {
            instrument.runOnMainSync { model.closePlayback(); model.viewModelScope.cancel() }
            ResumePositions.save(app, target(first), 0)
            ResumePositions.save(app, target(chosen), 0)
        }
    }

    private fun assertRememberedReadOnlyMovieCopy(host: PreviewTestActivity, tree: Uri, names: List<String>) {
        val instrument = InstrumentationRegistry.getInstrumentation()
        val app = instrument.targetContext
        val treeText = tree.toString()
        val publicId = "tt1234567"
        val (indexed, group) = runBlocking {
            val indexed = SafLocalMediaSource(app, tree).scan()
            val raw = LocalCatalogue.build(indexed)
            assertEquals(names.toSet(), raw.map { it.files.single().displayName }.toSet())
            val prefs = app.getSharedPreferences("cinemeta_" + LocalVideoArtworkCache.treeCachePrefix(treeText), 0)
            for (title in raw) {
                assertTrue(prefs.edit().putLong("movie-credits:${title.key}:$publicId", System.currentTimeMillis()).commit())
                saveListing(app, treeText, title, ListingMatch(publicId, title.title, "2024", ""),
                    requireCurrentSelection = true) { url ->
                    assertTrue(url.endsWith("/meta/movie/$publicId.json"))
                    JSONObject().put("meta", JSONObject().put("id", publicId).put("type", "movie").put("name", title.title))
                }
            }
            indexed to loadConfirmedMovieEditionGroups(app, treeText, raw).single()
        }
        val ordinary = group.copies.first()
        val wanted = group.copies.last()
        assertNotEquals(ordinary.documentId, wanted.documentId)
        fun target(copy: DiscoveredLocalMedia) = LocalPlaybackTarget(
            treeText, copy.documentId, DocumentsContract.buildDocumentUriUsingTree(tree, copy.documentId).toString(), copy.displayName,
        )
        runBlocking {
            ResumePositions.save(app, target(ordinary), 2_725L, 4_000L)
            ResumePositions.save(app, target(wanted), 820L, 4_000L)
        }
        val model = LibraryViewModel(app.applicationContext as Application,
            FolderUiState(folder = LocalFolder(treeText, "Owned movie copies"), busy = false),
            LibrarySessionState(tree = treeText, media = indexed, hasCompletedScan = true, committedScanRevision = 1L),
            restorePersistedFolder = false, enableCatalogueEnrichment = false)
        fun composeCinema(generation: Int) {
            instrument.runOnMainSync {
                androidx.core.view.WindowCompat.setDecorFitsSystemWindows(host.window, false)
                // Two consecutive setContent calls can coalesce into one frame. A new
                // keyed subtree disposes the previous navigation state deterministically.
                host.setContent {
                    androidx.compose.runtime.key(generation) {
                        PlayerTheme { Cinema(model) }
                    }
                }
            }
        }
        val automation = instrument.uiAutomation
        fun all(predicate: (AccessibilityNodeInfo) -> Boolean): List<AccessibilityNodeInfo> = buildList {
            fun collect(visible: AccessibilityNodeInfo) {
                if (visible.isVisibleToUser && predicate(visible)) add(visible)
                for (i in 0 until visible.childCount) visible.getChild(i)?.let(::collect)
            }
            automation.rootInActiveWindow?.let(::collect)
        }
        fun find(label: String, matches: (AccessibilityNodeInfo) -> Boolean): AccessibilityNodeInfo {
            val until = SystemClock.uptimeMillis() + 10_000L
            while (SystemClock.uptimeMillis() < until) {
                all(matches).firstOrNull()?.let { return it }
                SystemClock.sleep(100L)
            }
            val visible = all { it.text != null || it.contentDescription != null }.take(24).map {
                "${it.text ?: it.contentDescription} (checked=${it.isChecked}, selected=${it.isSelected}, state=${it.stateDescription})"
            }
            error("Missing $label on the actual movie-versions screen; visible=$visible")
        }
        fun click(node: AccessibilityNodeInfo) {
            if (node.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return
            if (node.parent?.performAction(AccessibilityNodeInfo.ACTION_CLICK) == true) return
            tap(node)
        }
        fun text(value: String) = find(value) { it.text?.toString() == value || it.contentDescription?.toString() == value }
        fun openVersions() {
            val moviePoster: (AccessibilityNodeInfo) -> Boolean = {
                it.contentDescription?.toString() == "Sunset Fixture, 2024, Movie"
            }
            find("fresh Home catalogue before using the Movies tab") { it.viewIdResourceName == "cinema-catalogue-HOME" }
            click(find("Movies dock tab") { it.viewIdResourceName == "player-dock-tab-1" && it.isClickable })
            find("Movies catalogue after dock navigation") { it.viewIdResourceName == "cinema-catalogue-MOVIES" }
            val poster = awaitStableTouchNode("one confirmed movie poster inside Movies") {
                all(moviePoster).singleOrNull()
                    ?.takeIf { all { it.viewIdResourceName == "cinema-catalogue-MOVIES" }.isNotEmpty() }
            }
            assertEquals("Two confirmed copies should show one catalogue poster", 1, all(moviePoster).size)
            tap(poster)
            find("Details after tapping the confirmed poster") { it.viewIdResourceName == "cinema-title-details" }
            val isVersions: (AccessibilityNodeInfo) -> Boolean = { it.text?.toString() == "Versions" }
            // A full accessibility page jump can skip the short Versions row on a
            // compact display. Use short real drags, including after rebuilding the UI.
            for (forward in listOf(true, false)) {
                repeat(12) {
                    all(isVersions).firstOrNull()?.let { version -> click(version); return }
                    val list = find("Details list") { it.viewIdResourceName == "cinema-title-details" }
                    val rect = Rect().also(list::getBoundsInScreen)
                    assertFalse("The Details viewport has touch bounds", rect.isEmpty)
                    val direction = if (forward) 1 else -1
                    val mid = rect.centerY()
                    val distance = maxOf(26, rect.height() / 16)
                    val x = rect.centerX()
                    shellOutput("input swipe $x ${mid + direction * distance} $x ${mid - direction * distance} 440")
                    SystemClock.sleep(120)
                }
            }
            click(find("Versions", isVersions))
        }
        try {
            composeCinema(generation = 0)
            openVersions()
            find("two measured 320 × 180 video rasters") { candidate ->
                candidate.contentDescription?.toString()?.endsWith("320 × 180") == true &&
                    all { it.contentDescription?.toString()?.endsWith("320 × 180") == true }.size == 2
            }
            shellOutput("screencap -p /sdcard/Download/player-preview-screens/e07-versions-picker.png")
            fun wantedRadio() = find("the exact version radio option") {
                it.contentDescription?.toString()?.startsWith("${wanted.displayName},") == true
            }
            click(wantedRadio())
            val deadline = SystemClock.uptimeMillis() + 7_000
            val store = PreferredLocalEditionStore(app, treeText)
            while (runBlocking { store.load(listOf(group)) }[group.identity] != indexedWatchEdition(treeText, wanted)?.cacheBindingToken() &&
                SystemClock.uptimeMillis() < deadline) {
                SystemClock.sleep(100)
            }
            val saved = runBlocking { store.load(listOf(group)) }.getValue(group.identity)
            assertEquals(wanted, selectedEdition(treeText, group, saved))
            find("Details restored after choosing the movie edition") { it.viewIdResourceName == "cinema-title-details" }
            composeCinema(generation = 1)
            openVersions()
            val selected = app.getString(com.mangoloads.player.R.string.nav_item_selected)
            find("saved copy selected after rebuilding the UI") {
                it.contentDescription?.toString()?.startsWith("${wanted.displayName},") == true &&
                    (it.isChecked || it.isSelected || it.stateDescription?.toString() == selected)
            }
            shellOutput("screencap -p /sdcard/Download/player-preview-screens/e07-versions-remembered.png")
            assertTrue(automation.performGlobalAction(android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_BACK))
            repeat(4) {
                if (all { it.text?.toString() == "Resume" }.isEmpty()) {
                    val list = find("Details list") { it.viewIdResourceName == "cinema-title-details" }
                    list.performAction(AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD)
                    SystemClock.sleep(350)
                }
            }
            click(text("Resume"))
            val playing = runBlocking { withTimeout(10_000) { model.playback.first { it.target != null }.target!! } }
            assertEquals(wanted.documentId, playing.documentId)
            assertEquals(target(wanted).uri, playing.uri)
            assertEquals(820L, playing.positionMs)
            assertEquals(2_725L, runBlocking { ResumePositions.load(app, treeText, ordinary.documentId) })
        } catch (failure: Throwable) {
            runCatching { shellOutput("screencap -p /sdcard/Download/player-preview-screens/e07-versions-failed.png") }
            throw failure
        } finally {
            instrument.runOnMainSync { model.closePlayback(); model.viewModelScope.cancel() }
            runBlocking {
                ResumePositions.save(app, target(ordinary), 0)
                ResumePositions.save(app, target(wanted), 0)
            }
        }
    }

    private fun assertActualCaptionScope(
        app: android.content.Context, tree: String, selected: Uri, title: LocalTitle, scopePreferences: String,
    ) = runBlocking {
        val access = AndroidFolderAccessStore(app)
        val indexed = SafLocalMediaSource(app, selected).scan()
        val media = indexed.single { it.kind == LocalMediaKind.VIDEO }
        assertEquals(title.files.single(), media)
        val catalogue = CatalogueSnapshot(tree, listOf(title), indexed)
        val state = LibrarySessionState(tree = tree, media = indexed, hasCompletedScan = true, committedScanRevision = 1)
        val first = checkNotNull(VerifiedCaptionScope.resolve(app, tree, media) { catalogue to state })
        assertEquals("tt1234567", first.search.identity.imdbId)
        assertEquals("en", first.search.language)
        assertTrue(access.grants().single { it.tree == tree }.read)
        assertFalse(access.grants().single { it.tree == tree }.write)
        assertNull(VerifiedCaptionScope.resolve(app, tree, media) { catalogue to state.copy(isRefreshing = true) })
        assertNull(VerifiedCaptionScope.resolve(app, tree, media.copy(documentId = "not-an-indexed-media")) {
            catalogue to state
        })

        assertForegroundCaptionOwnership(app, tree, media, state, first)

        val corrected = "tt7654321"
        val prefs = app.getSharedPreferences(scopePreferences, android.content.Context.MODE_PRIVATE)
        assertTrue(prefs.edit().putLong("movie-credits:${title.key}:$corrected", System.currentTimeMillis()).commit())
        saveListing(app, tree, title, ListingMatch(corrected, title.title, "1998", ""), requireCurrentSelection = true) { url ->
            assertTrue(url.endsWith("/meta/movie/$corrected.json"))
            JSONObject().put("meta", JSONObject().put("id", corrected).put("type", "movie").put("name", title.title))
        }
        val correctedScope = checkNotNull(VerifiedCaptionScope.resolve(app, tree, media) { catalogue to state })
        assertEquals(corrected, correctedScope.search.identity.imdbId)
        assertEquals(first.key.edition, correctedScope.key.edition)
        assertTrue(first.key != correctedScope.key)
        assertReadyCaptionStartup(app, tree, media, state, first, correctedScope)
        access.clearSelected()
        assertTrue(access.grants().single { it.tree == tree }.read)
        assertNull(VerifiedCaptionScope.resolve(app, tree, media) { catalogue to state })
    }

    private suspend fun assertReadyCaptionStartup(
        app: android.content.Context, tree: String, media: DiscoveredLocalMedia, state: LibrarySessionState,
        old: VerifiedCaptionScope, verified: VerifiedCaptionScope,
    ) {
        val model = withContext(Dispatchers.Main) {
            LibraryViewModel(app.applicationContext as Application,
                FolderUiState(LocalFolder(tree, "Owned startup captions"), busy = false), state,
                restorePersistedFolder = false, enableCatalogueEnrichment = false)
        }
        val keys = listOf(old.key, verified.key)
        val files = keys.map { key ->
            File(app.filesDir, "generated-subtitles-v1/${com.mangoloads.player.ui.player.SubtitleLedgerToken.derive(key).binding}")
        }
        assertTrue("The test only manages new owned generated-caption bindings", files.none(File::exists))
        val caption = checkNotNull(com.mangoloads.player.ui.player.SubtitleDownloadValidation.read(
            "owned.srt", "1\n00:00:00,100 --> 00:00:03,500\nOwned ready English dialogue\n".byteInputStream(),
        )).single()
        try {
            assertEquals(1, GeneratedCaptionMediaStore.save(app, old.key, listOf(caption)) { true }.size)
            val projected = withTimeout(5_000L) { model.catalogue.first { it.tree == tree && it.titles.isNotEmpty() } }
            assertEquals("Private index preflight must point to the corrected edition's cache key",
                verified.key, VerifiedCaptionScope.indexedCandidate(app, tree, media, projected, model.session.state.value))
            suspend fun play(after: Long): LocalPlaybackTarget {
                withContext(Dispatchers.Main) { model.playDocument(media.documentId) }
                return withTimeout(10_000L) {
                    checkNotNull(model.playback.first { it.target?.sessionId?.let { id -> id > after } == true }.target)
                }
            }
            // The matching file still has the old exact cached captions, but metadata correction
            // makes that binding ineligible. A later file for the new exact binding must not reload it.
            val opened = play(0L)
            assertTrue("Old-match cache never enters the new first media item", opened.startupGeneratedCaptions.isEmpty())
            assertEquals(1, GeneratedCaptionMediaStore.save(app, verified.key, listOf(caption)) { true }.size)
            val settled = withTimeout(5_000L) {
                checkNotNull(model.playback.first {
                    it.target?.sessionId == opened.sessionId && it.target?.preferenceTitle != null
                }.target)
            }
            assertTrue("A late result never changes already-opened media", settled.startupGeneratedCaptions.isEmpty())
            val resumed = play(opened.sessionId)
            assertEquals(opened.uri, resumed.uri)
            assertEquals(opened.positionMs, resumed.positionMs)
            assertEquals("First playback target must include the live-verified revision when the cache is ready",
                verified.key.edition, resumed.preferenceEdition)
            val attached = resumed.startupGeneratedCaptions.single()
            assertEquals("en", attached.language)
            assertEquals(caption.digest, attached.documentId)
            assertEquals("brr-caption-${caption.digest}", attached.stableTrackId)
            assertTrue(Uri.parse(attached.uri).pathSegments.contains(
                com.mangoloads.player.ui.player.SubtitleLedgerToken.derive(verified.key).binding))
            assertFalse("The original grant stays read-only", AndroidFolderAccessStore(app).grants().single { it.tree == tree }.write)
        } finally {
            withContext(Dispatchers.Main) { model.closePlayback(); model.viewModelScope.cancel() }
            files.forEach(File::deleteRecursively)
        }
    }

    private suspend fun assertForegroundCaptionOwnership(
        app: android.content.Context,
        tree: String,
        media: DiscoveredLocalMedia,
        state: LibrarySessionState,
        expected: VerifiedCaptionScope,
    ) = coroutineScope {
        val root = File(app.cacheDir, "owned-caption-foreground-${UUID.randomUUID()}")
        assertTrue(root.mkdir())
        val file = SubtitleLedgerDisk(root)
        val disk = object : SubtitleQueueStateAccess {
            override suspend fun <T> transact(
                nowMs: Long, change: (SubtitleDurableLedger) -> Pair<SubtitleDurableLedger, T>,
            ): T = file.transact(nowMs, change)
        }
        val start = 1_000L
        val model = withContext(Dispatchers.Main) {
            LibraryViewModel(
                app.applicationContext as Application, FolderUiState(LocalFolder(tree, "Owned caption test"), busy = false),
                state, restorePersistedFolder = false, enableCatalogueEnrichment = false,
                subtitleQueue = AndroidSubtitleQueueRuntime(app, disk) { start },
            ).also {
                it.onLibraryForeground(start)
                it.playDocument(media.documentId)
            }
        }
        try {
            withTimeout(5_000L) { model.catalogue.first { it.tree == tree && it.titles.isNotEmpty() } }
            val active = withTimeout(10_000L) { checkNotNull(model.playback.first { it.target != null }.target) }
            val declined = model.acquireForegroundCaptions(active, { false }) { _, _ ->
                error("The unauthorized adapter should not run")
            }
            assertEquals(SubtitleQueueRunResult.NOT_READY, declined)
            val stale = active.copy(sessionId = active.sessionId + 1L)
            assertEquals(SubtitleQueueRunResult.NOT_READY,
                model.acquireForegroundCaptions(stale, { error("A stale session cannot ask for authorization") }) { _, _ ->
                    error("A stale session cannot reach an adapter")
                })
            assertTrue(file.transact(start) { it to it }.rows.isEmpty())
            val entered = CompletableDeferred<Unit>()
            val exited = CompletableDeferred<Unit>()
            val running = async {
                model.acquireForegroundCaptions(active, { true }) { query, stillCurrent ->
                    try {
                        assertEquals(expected.search.identity, query.identity)
                        assertEquals(expected.search.language, query.language)
                        assertTrue(stillCurrent())
                        entered.complete(Unit)
                        awaitCancellation()
                    } finally {
                        exited.complete(Unit)
                    }
                }
            }
            try {
                withTimeout(10_000L) { entered.await() }
                withContext(Dispatchers.Main) { model.onLibraryBackground(start + 1L) }
                withTimeout(5_000L) { exited.await() }
                assertEquals(SubtitleQueueRunResult.STALE_SCOPE, withTimeout(5_000L) { running.await() })
                assertNull(file.transact(start) { it to it }.lease)
                assertTrue(GeneratedCaptionMediaStore.tracks(app, expected.key).isEmpty())
                assertEquals(active.sessionId, model.playback.value.target?.sessionId)
                assertEquals(SubtitleQueueRunResult.NOT_READY, model.acquireForegroundCaptions(active, { true }) { _, _ ->
                    error("A background player cannot launch another foreground lookup")
                })
            } finally {
                running.cancelAndJoin()
            }
        } finally {
            withContext(Dispatchers.Main) {
                model.closePlayback()
                model.viewModelScope.cancel()
            }
            root.deleteRecursively()
        }
    }

    private fun assertActualEditionSelection(
        prefs: android.content.SharedPreferences, title: LocalTitle, queries: List<String>,
    ) {
        val automation = InstrumentationRegistry.getInstrumentation().uiAutomation
        fun find(node: AccessibilityNodeInfo, label: String): AccessibilityNodeInfo? {
            if (node.isVisibleToUser && (node.text?.toString() == label || node.contentDescription?.toString() == label)) return node
            for (i in 0 until node.childCount) node.getChild(i)?.let { find(it, label) }?.let { return it }
            return null
        }
        fun await(label: String): AccessibilityNodeInfo {
            val deadline = SystemClock.uptimeMillis() + 6_000L
            while (SystemClock.uptimeMillis() < deadline) {
                automation.rootInActiveWindow?.let { find(it, label) }?.let { return it }
                SystemClock.sleep(120L)
            }
            shellOutput("screencap -p /sdcard/Download/player-preview-screens/e03-manual-edition-failed.png")
            error("Expected the visible title-correction action $label")
        }
        fun click(label: String) {
            val node = await(label)
            if (!node.performAction(AccessibilityNodeInfo.ACTION_CLICK)) tap(node)
        }
        assertFalse("Fixture starts without an owner match", prefs.contains(title.key))
        click("More")
        click("Find artwork and details")
        click("Search Cinemeta")
        await("Choose the matching title")
        assertFalse("Displaying candidates cannot silently save one", prefs.contains(title.key))
        val exact = await("Restored fixture edition")
        assertNull(automation.rootInActiveWindow?.let { find(it, "Wrong scope fixture") })
        shellOutput("screencap -p /sdcard/Download/player-preview-screens/e03-manual-edition-choices.png")
        if (!exact.performAction(AccessibilityNodeInfo.ACTION_CLICK)) tap(exact)
        await("Artwork and details updated.")
        val saved = readListing(JSONObject(checkNotNull(prefs.getString(title.key, null))))
        assertTrue("The result must be an explicit owner lock", saved.manualMatchLocked)
        assertEquals("tt1234567", saved.id)
        assertEquals("2024-11-08", saved.released)
        assertEquals("Verified restored fixture", saved.summary)
        assertEquals(listOf("https://v3-cinemeta.strem.io/catalog/movie/top/search=Sunset%20Fixture.json",
            "https://v3-cinemeta.strem.io/meta/movie/tt1234567.json"), queries.toList())
        shellOutput("screencap -p /sdcard/Download/player-preview-screens/e03-manual-edition-locked.png")
    }

    private fun assertActualPortraitChoice(
        activity: PreviewTestActivity, tree: String, selected: Uri, title: LocalTitle,
    ) {
        val instrument = InstrumentationRegistry.getInstrumentation()
        val automation = instrument.uiAutomation
        val app = instrument.targetContext
        fun find(node: AccessibilityNodeInfo, matches: (AccessibilityNodeInfo) -> Boolean): AccessibilityNodeInfo? {
            if (node.isVisibleToUser && matches(node)) return node
            for (i in 0 until node.childCount) node.getChild(i)?.let { find(it, matches) }?.let { return it }
            return null
        }
        fun await(label: String, match: (AccessibilityNodeInfo) -> Boolean): AccessibilityNodeInfo {
            val deadline = SystemClock.uptimeMillis() + 5_000L
            while (SystemClock.uptimeMillis() < deadline) {
                if (android.os.Build.VERSION.SDK_INT >= 34) automation.clearCache()
                automation.rootInActiveWindow?.let { find(it, match) }?.let { return it }
                SystemClock.sleep(120L)
            }
            shellOutput("screencap -p /sdcard/Download/player-preview-screens/e03-local-poster-failed.png")
            error("Missing visible poster action: $label")
        }
        fun click(label: String) {
            val node = await(label) { it.text?.toString() == label || it.contentDescription?.toString() == label }
            if (!node.performAction(AccessibilityNodeInfo.ACTION_CLICK)) tap(node)
        }
        fun openChoices() {
            tap(await("More") { it.contentDescription?.toString() == "More" || it.text?.toString() == "More" })
            tap(await("Choose local poster") { it.text?.toString() == "Choose local poster" })
            await("Poster 1") { it.text?.toString() == "Poster 1" }
        }
        openChoices()
        // The chooser uses a bounded LazyColumn. Reveal the actual row and wait
        // for its image validation before activating its enabled button.
        fun secondPoster(): AccessibilityNodeInfo {
            val deadline = SystemClock.uptimeMillis() + 15_000L
            var lastScroll = 0L
            while (SystemClock.uptimeMillis() < deadline) {
                if (android.os.Build.VERSION.SDK_INT >= 34) automation.clearCache()
                val root = automation.rootInActiveWindow
                if (root?.packageName?.toString() == app.packageName) {
                    val row = find(root) { it.text?.toString() == "Poster 2" }
                    val button = row?.let { generateSequence(it) { node -> node.parent }.take(5)
                        .firstOrNull { node -> node.isEnabled && node.isClickable } }
                    if (button != null) return button
                    val now = SystemClock.uptimeMillis()
                    if (row == null && now - lastScroll > 900L) {
                        val first = find(root) { it.text?.toString() == "Poster 1" }
                        val list = first?.let { generateSequence(it) { node -> node.parent }.take(8)
                            .firstOrNull { node -> node.isScrollable } }
                        if (list != null) {
                            val bounds = Rect().also(list::getBoundsInScreen)
                            val x = bounds.centerX()
                            val top = bounds.top + bounds.height() / 4
                            val bottom = bounds.bottom - bounds.height() / 4
                            shellOutput("input swipe $x $bottom $x $top 500")
                        }
                        lastScroll = now
                    }
                }
                SystemClock.sleep(150L)
            }
            shellOutput("screencap -p /sdcard/Download/player-preview-screens/e03-local-poster-failed.png")
            error("Poster 2 did not become visible and enabled; active package=" +
                automation.rootInActiveWindow?.packageName)
        }
        val second = secondPoster()
        shellOutput("screencap -p /sdcard/Download/player-preview-screens/e03-local-poster-picker.png")
        assertTrue(second.performAction(AccessibilityNodeInfo.ACTION_CLICK))
        assertHeroShowsOwnedPortrait("Title artwork for Sunset Fixture", "e03-local-poster-pinned-details", alternateColors = true)

        val afterScan = runBlocking { LocalCatalogue.build(SafLocalMediaSource(app, selected).scan()) }
        assertEquals(title.key, afterScan.single().key)
        instrument.runOnMainSync {
            activity.setContent {
                androidx.compose.runtime.key("reopened-choice-fixture") {
                    PlayerTheme { CinemaLibrary(tree, "Synthetic portrait fixture", afterScan, onPlay = {}) }
                }
            }
        }
        val home = assertHeroShowsOwnedPortrait("Title details", "e03-local-poster-rebuilt-home", alternateColors = true)
        tap(home)
        assertHeroShowsOwnedPortrait("Title artwork for Sunset Fixture", "e03-local-poster-rebuilt-details", alternateColors = true)
        val prefs = app.getSharedPreferences("manual_posters_" + LocalVideoArtworkCache.treeCachePrefix(tree),
            android.content.Context.MODE_PRIVATE)
        assertTrue("The explicit override is on disk before clearing it", prefs.contains(title.key))
        openChoices()
        fun isAutomaticAction(node: AccessibilityNodeInfo): Boolean =
            (node.text?.toString() == "Use automatic poster" || node.contentDescription?.toString() == "Use automatic poster") &&
                generateSequence(node) { it.parent }.take(4).any { it.isEnabled && it.isClickable }
        // CinemaActionSheet places footer actions in a LazyColumn. A taller expanded
        // sheet may render them immediately; a smaller viewport requires real scrolling.
        fun automaticAction(): AccessibilityNodeInfo {
            val deadline = SystemClock.uptimeMillis() + 6_000L
            while (SystemClock.uptimeMillis() < deadline) {
                val root = automation.rootInActiveWindow
                if (root?.packageName?.toString() == app.packageName) {
                    find(root, ::isAutomaticAction)?.let { return it }
                    if (find(root) { it.text?.toString() == "Choose local poster" } != null) {
                        find(root) { it.isEnabled && it.isScrollable &&
                            it.actionList.contains(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_FORWARD)
                        }?.performAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)
                    }
                }
                SystemClock.sleep(180L)
            }
            return await("enabled automatic poster action", ::isAutomaticAction)
        }
        var previous = Rect()
        var stableReads = 0
        val settleDeadline = SystemClock.uptimeMillis() + 5_000L
        while (stableReads < 3 && SystemClock.uptimeMillis() < settleDeadline) {
            val bounds = Rect().also(automaticAction()::getBoundsInScreen)
            stableReads = if (!bounds.isEmpty && bounds == previous) stableReads + 1 else 0
            previous = bounds
            if (stableReads < 3) SystemClock.sleep(100L)
        }
        assertEquals("The sheet must settle before touching its footer", 3, stableReads)
        tap(automaticAction())
        await("Details restored after clearing the poster override") {
            it.contentDescription?.toString() == "Title artwork for Sunset Fixture"
        }
        assertFalse("Automatic poster action clears only the stored override", prefs.contains(title.key))
        assertHeroShowsOwnedPortrait("Title artwork for Sunset Fixture", "e03-local-poster-automatic")
    }

    private fun assertActualManualReset(tree: String, prefs: android.content.SharedPreferences, title: LocalTitle) {
        val instrument = InstrumentationRegistry.getInstrumentation()
        val automation = instrument.uiAutomation
        val owner = instrument.targetContext.packageName
        fun appRoot(): AccessibilityNodeInfo? =
            automation.rootInActiveWindow?.takeIf { it.packageName?.toString() == owner }
        fun find(node: AccessibilityNodeInfo, label: String): AccessibilityNodeInfo? {
            if (node.isVisibleToUser && (node.text?.toString() == label || node.contentDescription?.toString() == label)) return node
            for (i in 0 until node.childCount) node.getChild(i)?.let { find(it, label) }?.let { return it }
            return null
        }
        fun visible(label: String) = appRoot()?.let { find(it, label) }
        fun stableLabel(label: String) = awaitStableTouchNode(label) { visible(label) }
        fun click(label: String) {
            val button = awaitStableTouchNode("enabled reset action: $label") {
                visible(label)?.let { node -> generateSequence(node) { it.parent }.take(4)
                    .firstOrNull { it.isEnabled && it.isClickable &&
                        it.actionList.any { action -> action.id == AccessibilityNodeInfo.ACTION_CLICK } } }
            }
            tap(button)
        }
        fun openReset() {
            click("More")
            click("Reset manual match")
            stableLabel("Reset manual match?")
        }
        fun expectCancelledSheetClosed() {
            val deadline = SystemClock.uptimeMillis() + 8_000L
            var stableFrames = 0
            while (SystemClock.uptimeMillis() < deadline) {
                val root = appRoot()
                val returned = root != null && find(root, "Reset manual match?") == null &&
                    find(root, "More") != null
                stableFrames = if (returned) stableFrames + 1 else 0
                if (stableFrames == 3) return
                SystemClock.sleep(120L)
            }
            error("The cancelled manual-match sheet did not return to Details")
        }
        val raw = checkNotNull(prefs.getString(title.key, null))
        val stale = runBlocking { checkNotNull(prepareManualMatchReset(instrument.targetContext, tree, title)) }
        val newer = JSONObject(raw).put("summary", "A newer same-ID correction").toString()
        assertTrue(prefs.edit().putString(title.key, newer).commit())
        assertFalse("An already captured confirmation must not delete a newer row for the same ID",
            runBlocking { resetManualMatch(instrument.targetContext, tree, title, stale) })
        assertEquals(newer, prefs.getString(title.key, null))
        val original = prefs.all.toMap()
        try {
            openReset()
            shellOutput("screencap -p /sdcard/Download/player-preview-screens/e03-manual-reset-confirm.png")
            click("Cancel")
            expectCancelledSheetClosed()
            assertEquals("Cancel must not mutate any saved metadata", original, prefs.all)
            openReset()
            click("Confirm")
            val deadline = SystemClock.uptimeMillis() + 8_000L
            var reportedSuccess = false
            while (!reportedSuccess && SystemClock.uptimeMillis() < deadline) {
                assertNull("The visible reset action reported a stale match or a storage failure",
                    visible("The saved match changed or could not be reset."))
                reportedSuccess = visible("Manual match reset.") != null
                if (!reportedSuccess) SystemClock.sleep(120L)
            }
            assertTrue("The stable Confirm touch must deliver the app's successful reset feedback", reportedSuccess)
            assertEquals("Only the selected locked match and its retry marker must be removed",
                original - setOf(title.key, "attempt:${title.key}"), prefs.all)
            shellOutput("screencap -p /sdcard/Download/player-preview-screens/e03-manual-reset-done.png")
        } catch (failure: Throwable) {
            runCatching { shellOutput("screencap -p /sdcard/Download/player-preview-screens/e03-manual-reset-failed.png") }
            throw failure
        }
    }

    private fun assertOwnedPreviewPlayAboveDock(
        played: AtomicReference<Pair<DiscoveredLocalMedia, Uri?>?>, expected: DiscoveredLocalMedia,
    ) {
        val instrument = InstrumentationRegistry.getInstrumentation()
        val automation = instrument.uiAutomation
        fun find(node: AccessibilityNodeInfo, matches: (AccessibilityNodeInfo) -> Boolean): AccessibilityNodeInfo? {
            if (node.isVisibleToUser && matches(node)) return node
            for (i in 0 until node.childCount) node.getChild(i)?.let { find(it, matches) }?.let { return it }
            return null
        }
        val deadline = SystemClock.uptimeMillis() + 15_000L
        while (SystemClock.uptimeMillis() < deadline) {
            val root = automation.rootInActiveWindow
                ?.takeIf { it.packageName?.toString() == instrument.targetContext.packageName }
            val preview = root?.let { find(it) { node -> node.text?.toString() == "Play from local still" } }
            val dock = root?.let { find(it) { node -> node.viewIdResourceName?.endsWith("player-dock-tab-3") == true } }
            if (preview == null && dock != null && root != null) {
                // The heading can be above the viewport after a previous swipe.
                // Return toward the start in small steps before resolving it again.
                val screen = Rect().also(root::getBoundsInScreen)
                val x = screen.left + screen.width() / 3
                shellOutput("input swipe $x ${screen.top + screen.height() * 3 / 8} $x ${screen.top + screen.height() * 5 / 8} 480")
                SystemClock.sleep(300L)
                continue
            }
            if (preview != null && dock != null) {
                val previewBounds = Rect().also(preview::getBoundsInScreen)
                val dockBounds = Rect().also(dock::getBoundsInScreen)
                if (previewBounds.bottom > dockBounds.top - 12 || previewBounds.height() < 16) {
                    // Reveal the real row above the floating dock before touching it.
                    val screen = Rect().also { checkNotNull(root).getBoundsInScreen(it) }
                    val x = screen.left + screen.width() / 3
                    shellOutput("input swipe $x ${screen.top + screen.height() * 7 / 10} $x ${screen.top + screen.height() * 2 / 5} 420")
                    SystemClock.sleep(300L)
                    continue
                }
                val stable = awaitStableTouchNode("visible local preview heading") {
                    automation.rootInActiveWindow?.let { find(it) { node -> node.text?.toString() == "Play from local still" } }
                }
                val stableBounds = Rect().also(stable::getBoundsInScreen)
                assertTrue("Preview heading is above the dock", stableBounds.bottom <= dockBounds.top - 8)
                assertTrue("Preview exposes the named play action",
                    generateSequence(stable) { it.parent }.any { node -> node.actionList.any { action ->
                        action.id == AccessibilityNodeInfo.ACTION_CLICK && action.label?.toString() == "Play local video"
                    } })
                shellOutput("screencap -p /sdcard/Download/player-preview-screens/e02-compact-preview-play.png")
                // Capturing a screenshot can take long enough for the page to
                // scroll or settle. Resolve the real touch target again afterward.
                val playDeadline = SystemClock.uptimeMillis() + 8_000L
                var lastTap = 0L
                while (played.get() == null && SystemClock.uptimeMillis() < playDeadline) {
                    val active = automation.rootInActiveWindow
                        ?.takeIf { it.packageName?.toString() == instrument.targetContext.packageName }
                    val heading = active?.let { find(it) { node ->
                        node.viewIdResourceName?.endsWith("cinema-local-preview-play") == true &&
                            node.actionList.any { it.id == AccessibilityNodeInfo.ACTION_CLICK && it.label?.toString() == "Play local video" }
                    } }
                    val dockNow = active?.let { find(it) { node -> node.viewIdResourceName?.endsWith("player-dock-tab-3") == true } }
                    if (heading != null && dockNow != null && SystemClock.uptimeMillis() - lastTap > 2_000L) {
                        val targetBounds = Rect().also(heading::getBoundsInScreen)
                        val dockNowBounds = Rect().also(dockNow::getBoundsInScreen)
                        if (!targetBounds.isEmpty && targetBounds.bottom <= dockNowBounds.top - 8) {
                            val stableTarget = awaitStableTouchNode("local preview play row") {
                                automation.rootInActiveWindow
                                    ?.takeIf { it.packageName?.toString() == instrument.targetContext.packageName }
                                    ?.let { find(it) { node ->
                                        node.viewIdResourceName?.endsWith("cinema-local-preview-play") == true &&
                                            node.actionList.any { it.id == AccessibilityNodeInfo.ACTION_CLICK &&
                                                it.label?.toString() == "Play local video" }
                                    } }
                            }
                            val stableBounds = Rect().also(stableTarget::getBoundsInScreen)
                            if (stableBounds.bottom <= dockNowBounds.top - 8) {
                                tap(stableTarget)
                                lastTap = SystemClock.uptimeMillis()
                            }
                        }
                    }
                    SystemClock.sleep(120L)
                }
                assertEquals("The unobscured touch plays the selected local title", expected, played.get()?.first)
                assertNotNull("Existing local still is supplied for playback transition", played.get()?.second)
                return
            }
            SystemClock.sleep(120L)
        }
        shellOutput("screencap -p /sdcard/Download/player-preview-screens/e02-compact-preview-play-failed.png")
        error("Could not find the separate preview Play action and dock on compact Details")
    }

    private fun assertOwnedAlternateMoviePoster() {
        val instrument = InstrumentationRegistry.getInstrumentation()
        val automation = instrument.uiAutomation
        val app = instrument.targetContext
        fun find(node: AccessibilityNodeInfo, matches: (AccessibilityNodeInfo) -> Boolean): AccessibilityNodeInfo? {
            if (node.isVisibleToUser && matches(node)) return node
            for (index in 0 until node.childCount) node.getChild(index)?.let { find(it, matches) }?.let { return it }
            return null
        }
        val deadline = SystemClock.uptimeMillis() + 13_000L
        var requested = 0L
        var latest = "Movies not visible"
        shellOutput("mkdir -p /sdcard/Download/player-preview-screens")
        while (SystemClock.uptimeMillis() < deadline) {
            val root = automation.rootInActiveWindow?.takeIf { it.packageName?.toString() == app.packageName }
            if (root != null) {
                val tab = find(root) { it.viewIdResourceName?.endsWith("player-dock-tab-1") == true }
                val grid = find(root) { it.viewIdResourceName?.endsWith("cinema-catalogue-MOVIES") == true }
                val moviesActive = grid != null || tab?.isSelected == true ||
                    tab?.stateDescription?.toString() == app.getString(com.mangoloads.player.R.string.nav_item_selected)
                if (!moviesActive && SystemClock.uptimeMillis() - requested > 850L) {
                    if (tab?.performAction(AccessibilityNodeInfo.ACTION_CLICK) == true) requested = SystemClock.uptimeMillis()
                }
                val card = if (moviesActive) find(grid ?: root) {
                    it.contentDescription?.toString()?.startsWith("Sunset Fixture,") == true
                } else null
                val bounds = card?.let { Rect().also(it::getBoundsInScreen) }
                if (bounds != null && bounds.width() >= 50 && bounds.height() >= 80) {
                    val frame = checkNotNull(automation.takeScreenshot())
                    try {
                        val left = bounds.left + bounds.width() / 4
                        val right = bounds.right - bounds.width() / 4
                        val y = bounds.top + bounds.height() / 3
                        if (left in 0 until frame.width && right in 0 until frame.width && y in 0 until frame.height) {
                            val a = frame.getPixel(left, y)
                            val b = frame.getPixel(right, y)
                            latest = "$bounds left=${Integer.toHexString(a)} right=${Integer.toHexString(b)}"
                            if (Color.red(a) > Color.green(a) + 60 && Color.blue(b) > Color.red(b) + 45) {
                                shellOutput("screencap -p /sdcard/Download/player-preview-screens/e02-local-alternate-poster.png")
                                return
                            }
                        }
                    } finally {
                        frame.recycle()
                    }
                }
            }
            SystemClock.sleep(150L)
        }
        shellOutput("screencap -p /sdcard/Download/player-preview-screens/e02-local-alternate-poster-failed.png")
        error("Movies did not render the later same-title portrait after a wrong-shape and an unreadable image: $latest")
    }

    /** Sample both halves of the settled real hero, below status chrome and above the title. */
    private fun assertHeroShowsOwnedPortrait(
        label: String, capture: String, requireLogo: Boolean = false, alternateColors: Boolean = false,
        dedicatedDetailColors: Boolean = false, recordExactFrame: Boolean = false,
    ): AccessibilityNodeInfo {
        val instrument = InstrumentationRegistry.getInstrumentation()
        val automation = instrument.uiAutomation
        val deadline = SystemClock.uptimeMillis() + 9_000L
        fun find(node: AccessibilityNodeInfo, matches: (AccessibilityNodeInfo) -> Boolean): AccessibilityNodeInfo? {
            if (node.isVisibleToUser && matches(node)) return node
            for (index in 0 until node.childCount) {
                node.getChild(index)?.let { find(it, matches) }?.let { return it }
            }
            return null
        }
        var observed = "no production artwork node"
        shellOutput("mkdir -p /sdcard/Download/player-preview-screens")
        while (SystemClock.uptimeMillis() < deadline) {
            val root = automation.rootInActiveWindow
                ?.takeIf { it.packageName?.toString() == instrument.targetContext.packageName }
            val node = root?.let { find(it) { entry ->
                val description = entry.contentDescription?.toString()
                description == label || (requireLogo && label == "Title details" &&
                    description?.startsWith("$label,") == true)
            } }
            val hasTitle = root?.let { find(it) { entry ->
                if (requireLogo) entry.contentDescription?.toString()?.let { description ->
                    description == "Sunset Fixture" ||
                        (description.startsWith("Title details,") && description.endsWith("Sunset Fixture"))
                } == true else entry.text?.toString() == "Sunset Fixture"
            } } != null
            val hasPlay = root?.let { find(it) { entry -> entry.text?.toString() == "Play" && entry.isEnabled } } != null
            if (node != null && hasTitle && hasPlay) {
                val bounds = Rect().also(node::getBoundsInScreen)
                if (bounds.width() > 160 && bounds.height() > 200) {
                    val frame = checkNotNull(automation.takeScreenshot())
                    try {
                        val y = bounds.top + bounds.height() / 3
                        val aX = bounds.left + bounds.width() / 4
                        val bX = bounds.right - bounds.width() / 4
                        if (aX in 0 until frame.width && bX in 0 until frame.width && y in 0 until frame.height) {
                            val a = frame.getPixel(aX, y)
                            val b = frame.getPixel(bX, y)
                            observed = "$bounds orange=${Integer.toHexString(a)} blue=${Integer.toHexString(b)}"
                            // The next Home item is separated from the actual displayed hero by page canvas.
                            // Runout color outside that boundary was previously visible as a full-width stripe.
                            val home = label == "Title details"
                            val canvasPixels = if (home && bounds.bottom + 13 < frame.height) {
                                // Sample unobstructed gutters outside the floating dock.
                                val gutter = (4f * instrument.targetContext.resources.displayMetrics.density)
                                    .toInt().coerceIn(1, frame.width / 4)
                                listOf(2, 7, 13).flatMap { offset ->
                                    listOf(frame.getPixel(gutter, bounds.bottom + offset),
                                        frame.getPixel(frame.width - 1 - gutter, bounds.bottom + offset))
                                }
                            } else emptyList()
                            if (home) observed += ", gap=" + canvasPixels.map { Integer.toHexString(it) }
                            val joinsPage = !home || canvasPixels.size == 6 && canvasPixels.all {
                                it == Color.rgb(25, 24, 27)
                            }
                            // Confirm the independent foreground mark is actually drawn, not just exposed in semantics.
                            // The owned textless pattern is orange/blue and contains no mint-green pixels.
                            var logoPixels = 0
                            if (requireLogo) {
                                val top = (bounds.top + bounds.height() / 2).coerceAtLeast(0)
                                val bottom = bounds.bottom.coerceAtMost(frame.height)
                                val left = bounds.left.coerceAtLeast(0)
                                val right = bounds.right.coerceAtMost(frame.width)
                                for (yLogo in top until bottom step 4) for (xLogo in left until right step 4) {
                                    val pixel = frame.getPixel(xLogo, yLogo)
                                    if (Color.red(pixel) > 80 && Color.green(pixel) > 120 &&
                                        Color.green(pixel) > Color.red(pixel) + 25 &&
                                        Color.green(pixel) > Color.blue(pixel) + 16
                                    ) logoPixels++
                                }
                                observed += ", logo samples=$logoPixels"
                            }
                            val correctColors = if (dedicatedDetailColors) {
                                Color.red(a) > Color.green(a) + 80 && Color.blue(a) > Color.green(a) + 65 &&
                                    Color.green(b) > Color.red(b) + 70 && Color.blue(b) > Color.red(b) + 50
                            } else if (alternateColors) {
                                Color.green(a) > Color.red(a) + 65 &&
                                    Color.red(b) > Color.green(b) + 35 && Color.blue(b) > Color.green(b) + 65
                            } else Color.red(a) > Color.green(a) + 60 && Color.blue(b) > Color.red(b) + 45
                            if (joinsPage && (!requireLogo || logoPixels >= 10) && correctColors) {
                                if (recordExactFrame) {
                                    androidx.test.platform.io.PlatformTestStorageRegistry.getInstance()
                                        .openOutputFile("$capture.png").use { output ->
                                            check(frame.compress(Bitmap.CompressFormat.PNG, 100, output))
                                        }
                                }
                                shellOutput("screencap -p /sdcard/Download/player-preview-screens/$capture.png")
                                Log.i("CinemaUiTest", "$label read-only portrait $observed")
                                return node
                            }
                        }
                    } finally {
                        frame.recycle()
                    }
                }
            }
            SystemClock.sleep(125L)
        }
        shellOutput("screencap -p /sdcard/Download/player-preview-screens/$capture-failed.png")
        error("$label did not render the synthetic portrait: $observed")
    }

    private fun shellOutput(command: String): String {
        val automation = InstrumentationRegistry.getInstrumentation().uiAutomation
        return ParcelFileDescriptor.AutoCloseInputStream(automation.executeShellCommand(command))
            .bufferedReader().use { it.readText() }
    }

    private fun assertCachedMovieRemainsVisible(title: String) {
        val instrument = InstrumentationRegistry.getInstrumentation()
        val automation = instrument.uiAutomation
        val deadline = SystemClock.uptimeMillis() + 12_000L
        fun containsTitle(node: AccessibilityNodeInfo): Boolean {
            if (node.isVisibleToUser && (node.text?.toString()?.equals(title, ignoreCase = true) == true ||
                node.contentDescription?.toString()?.equals(title, ignoreCase = true) == true)
            ) return true
            for (index in 0 until node.childCount) {
                if (node.getChild(index)?.let(::containsTitle) == true) return true
            }
            return false
        }
        val successPath = "/sdcard/Download/player-preview-screens/cold-restore-cached-movie.png"
        val failurePath = "/sdcard/Download/player-preview-screens/cold-restore-cached-movie-failure.png"
        shellOutput("mkdir -p /sdcard/Download/player-preview-screens")
        while (SystemClock.uptimeMillis() < deadline) {
            val root = automation.rootInActiveWindow
            if (root?.packageName?.toString() == instrument.targetContext.packageName && containsTitle(root)) {
                shellOutput("screencap -p $successPath")
                return
            }
            SystemClock.sleep(200L)
        }
        shellOutput("screencap -p $failurePath")
        error("Cold Cinema screen did not show the saved title after provider failure")
    }



    private fun assertOwnedPortraitPagerMovesWithoutDeforming() {
        val automation = InstrumentationRegistry.getInstrumentation().uiAutomation
        fun rootFrame() = checkNotNull(automation.takeScreenshot()) { "No owned hero screenshot" }
        fun write(frame: Bitmap, label: String) {
            androidx.test.platform.io.PlatformTestStorageRegistry.getInstance().openOutputFile("handset-owned-portrait-$label.png").use {
                check(frame.compress(Bitmap.CompressFormat.PNG, 100, it))
            }
        }
        fun settled(label: String, differentFrom: Int? = null): Int {
            val deadline = SystemClock.uptimeMillis() + 10_000L
            while (SystemClock.uptimeMillis() < deadline) {
                val frame = rootFrame()
                try {
                    val yStart = frame.height / 8
                    val yEnd = frame.height / 3
                    val xStart = frame.width / 3
                    val xEnd = frame.width * 2 / 3
                    val rgb = frame.getPixel(frame.width / 5, frame.height / 4)
                    val channels = listOf(Color.red(rgb), Color.green(rgb), Color.blue(rgb))
                    val color = channels.withIndex().maxBy { it.value }.index
                    val shape = Rect()
                    var found = false
                    for (y in yStart until yEnd) for (x in xStart until xEnd) {
                        val pixel = frame.getPixel(x, y)
                        if (minOf(Color.red(pixel), Color.green(pixel), Color.blue(pixel)) >= 232) {
                            if (found) shape.union(x, y, x + 1, y + 1)
                            else { shape.set(x, y, x + 1, y + 1); found = true }
                        }
                    }
                    if (color != differentFrom && channels.max() - channels.min() > 80 && found &&
                        shape.width() > frame.width * .10f && shape.height() > frame.width * .10f &&
                        shape.left > xStart && shape.right < xEnd && shape.top > yStart && shape.bottom < yEnd) {
                        assertTrue("The real portrait hero marker must stay round: $shape",
                            kotlin.math.abs(shape.width() - shape.height()) <= 3 + shape.width() * .10f)
                        write(frame, label)
                        return color
                    }
                } finally { frame.recycle() }
                SystemClock.sleep(120)
            }
            val failure = rootFrame()
            try { write(failure, "$label-failed") } finally { failure.recycle() }
            error("No distinct, sharp, settled owned circle on the $label portrait page")
        }
        val first = settled("first")
        val display = Rect().also(checkNotNull(automation.rootInActiveWindow)::getBoundsInScreen)
        fun drag(reverse: Boolean, label: String) {
            val y = display.top + display.height() * .27f
            val origin = display.left + display.width() * (if (reverse) .13f else .87f)
            val destination = display.left + display.width() * (if (reverse) .87f else .13f)
            val down = SystemClock.uptimeMillis()
            fun send(action: Int, x: Float) {
                val event = MotionEvent.obtain(down, SystemClock.uptimeMillis(), action, x, y, 0)
                event.source = InputDevice.SOURCE_TOUCHSCREEN
                try { assertTrue(automation.injectInputEvent(event, true)) } finally { event.recycle() }
            }
            send(MotionEvent.ACTION_DOWN, origin)
            try {
                for (step in 1..12) {
                    SystemClock.sleep(19L)
                    send(MotionEvent.ACTION_MOVE, origin + (destination - origin) * step / 12)
                    if (step == 7) {
                        SystemClock.sleep(85L) // The finger is still down while the app renders both pages.
                        val frame = rootFrame()
                        try {
                            write(frame, label)
                            val ySample = (frame.height * .325f).toInt()
                            val left = frame.getPixel((frame.width * .15f).toInt(), ySample)
                            val right = frame.getPixel((frame.width * .85f).toInt(), ySample)
                            fun channels(pixel: Int) = listOf(Color.red(pixel), Color.green(pixel), Color.blue(pixel))
                            val colors = listOf(channels(left), channels(right))
                            assertTrue("Both pages must retain their artwork during a held swipe: $label: $colors",
                                colors.all { it.max() - it.min() > 65 } &&
                                    colors[0].indexOf(colors[0].max()) != colors[1].indexOf(colors[1].max()))
                        } finally { frame.recycle() }
                    }
                }
            } finally { send(MotionEvent.ACTION_UP, destination) }
        }
        drag(false, "held-forward")
        val second = settled("second", differentFrom = first)
        drag(true, "held-reverse")
        assertEquals("The reverse drag restores the original owned portrait", first, settled("restored", differentFrom = second))
    }

    /** Read the actual composed pixels for exact-circle fixtures, not an animation mock. */
    private fun assertResumeShelfMovesWithoutStretching() {
        val automation = InstrumentationRegistry.getInstrumentation().uiAutomation
        data class Observation(val bounds: Rect, val fill: Int, val markerWidth: Int, val markerHeight: Int)
        fun collect(node: AccessibilityNodeInfo, id: String): List<AccessibilityNodeInfo> = buildList {
            if (node.isVisibleToUser && node.viewIdResourceName == id) add(node)
            for (i in 0 until node.childCount) node.getChild(i)?.let { addAll(collect(it, id)) }
        }
        fun write(frame: Bitmap, name: String) {
            androidx.test.platform.io.PlatformTestStorageRegistry.getInstance().openOutputFile("handset-resume-$name.png").use {
                check(frame.compress(Bitmap.CompressFormat.PNG, 100, it))
            }
        }
        fun observe(record: String): Observation? {
            val root = automation.rootInActiveWindow ?: return null
            val frame = automation.takeScreenshot() ?: return null
            try {
                val cards = collect(root, CONTINUE_WATCHING_CAPTURED_FRAME)
                    .map { Rect().also(it::getBoundsInScreen) }
                for (card in cards) {
                    // Only use accessibility to locate the initial fully visible reference.
                    val width = card.width()
                    if (width < frame.width * .46f ||
                        card.left < 0 || card.right > frame.width ||
                        card.top < frame.height / 12) continue
                    val x = card.centerX()
                    val y = card.top + (width * .253f).toInt()
                    val radius = (width * .14f).toInt()
                    if (x - radius < 0 || x + radius >= frame.width ||
                        y - radius < 0 || y + radius >= frame.height * .87f) continue
                    val fill = frame.getPixel(x - radius, y)
                    val channels = listOf(Color.red(fill), Color.green(fill), Color.blue(fill))
                    if (channels.max() - channels.min() < 65) continue
                    val dominant = channels.indexOf(channels.max())
                    val white = Rect()
                    var found = false
                    for (py in (y - radius)..(y + radius)) for (px in (x - radius)..(x + radius)) {
                        val color = frame.getPixel(px, py)
                        if (minOf(Color.red(color), Color.green(color), Color.blue(color)) >= 225) {
                            if (!found) { white.set(px, py, px + 1, py + 1); found = true }
                            else white.union(px, py, px + 1, py + 1)
                        }
                    }
                    if (!found || white.width() < width * .12f || white.height() < width * .12f) continue
                    assertTrue("A synthetic circular marker must not stretch: $white, card=$card",
                        kotlin.math.abs(white.width() - white.height()) <= 3 + white.width() * .10f)
                    write(frame, record)
                    return Observation(card, dominant, white.width(), white.height())
                }
                return null
            } finally { frame.recycle() }
        }
        fun containsDistinctSameScaleMarker(frame: Bitmap, baseline: Observation): Boolean {
            val y = baseline.bounds.top + (baseline.bounds.width() * .253f).toInt()
            val radius = (baseline.bounds.width() * .14f).toInt()
            if (y - radius < 0 || y + radius >= frame.height) return false
            fun bright(x: Int, row: Int): Boolean {
                val color = frame.getPixel(x, row)
                return minOf(Color.red(color), Color.green(color), Color.blue(color)) >= 225
            }
            fun backdrop(x: Int): Int? {
                val color = frame.getPixel(x, y)
                val channels = listOf(Color.red(color), Color.green(color), Color.blue(color))
                return if (channels.max() - channels.min() >= 65) channels.indexOf(channels.max()) else null
            }
            // Screen pixels are the source of truth while a finger is down. Android
            // may not expose fresh lazy-row accessibility geometry until it settles.
            var x = 0
            while (x < frame.width) {
                if (!bright(x, y)) { x++; continue }
                val left = x
                while (x < frame.width && bright(x, y)) x++
                if (x - left < baseline.markerWidth / 2 || left < 5 || x + 5 >= frame.width) continue
                val fill = backdrop(left - 5) ?: continue
                if (fill == baseline.fill || fill != backdrop(x + 5)) continue
                val marker = Rect(left, y, x, y + 1)
                for (row in y - radius..y + radius) {
                    for (sample in (left - 4) until (x + 4)) {
                        if (bright(sample, row)) marker.union(sample, row, sample + 1, row + 1)
                    }
                }
                if (kotlin.math.abs(marker.width() - baseline.markerWidth) <= 3 &&
                    kotlin.math.abs(marker.height() - baseline.markerHeight) <= 3 &&
                    kotlin.math.abs(marker.width() - marker.height()) <= 3) return true
            }
            return false
        }
        val startDeadline = SystemClock.uptimeMillis() + 13_000L
        var first: Observation? = null
        var nudges = 0
        while (first == null && SystemClock.uptimeMillis() < startDeadline) {
            first = observe("before")
            if (first == null && nudges < 6) {
                val root = automation.rootInActiveWindow
                val home = root?.let { collect(it, "cinema-catalogue-HOME").firstOrNull() }
                val display = root?.let { Rect().also(it::getBoundsInScreen) }
                if (home != null && display != null && !display.isEmpty) {
                    // Use the catalogue gutter so the artwork pager cannot own
                    // the vertical gesture. Move in small steps to keep the
                    // circular marker clear of the system navigation area.
                    val x = display.left + maxOf(8, display.width() / 32)
                    val start = display.top + display.height() * 7 / 10
                    val end = start - display.height() / 4
                    check(shellOutput("input swipe $x $start $x $end 550").isBlank())
                    nudges++
                }
            }
            if (first == null) SystemClock.sleep(180)
        }
        if (first == null) {
            val root = automation.rootInActiveWindow
            val bounds = root?.let { collect(it, CONTINUE_WATCHING_CAPTURED_FRAME) }
                ?.map { Rect().also(it::getBoundsInScreen) }
            automation.takeScreenshot()?.let { frame ->
                try { write(frame, "no-first-frame") } finally { frame.recycle() }
            }
            error("No visible owned circular frame in the real Continue Watching shelf; cached card bounds=$bounds")
        }
        val before = checkNotNull(first)
        val screen = Rect().also(checkNotNull(automation.rootInActiveWindow)::getBoundsInScreen)
        val y = before.bounds.top + before.bounds.width() * .25f
        val from = screen.width() * .87f
        val to = screen.width() * .12f
        val down = SystemClock.uptimeMillis()
        fun inject(action: Int, x: Float) {
            val event = MotionEvent.obtain(down, SystemClock.uptimeMillis(), action, x, y, 0)
            event.source = InputDevice.SOURCE_TOUCHSCREEN
            try { assertTrue(automation.injectInputEvent(event, true)) } finally { event.recycle() }
        }
        inject(MotionEvent.ACTION_DOWN, from)
        try {
            for (step in 1..12) {
                SystemClock.sleep(16)
                inject(MotionEvent.ACTION_MOVE, from + (to - from) * step / 12f)
                if (step == 6) {
                    SystemClock.sleep(70)
                    val mid = checkNotNull(automation.takeScreenshot())
                    try {
                        write(mid, "held-intermediate")
                        assertTrue("The held compositor frame must show a different round, equally scaled image",
                            containsDistinctSameScaleMarker(mid, before))
                    } finally { mid.recycle() }
                }
            }
        } finally { inject(MotionEvent.ACTION_UP, to) }
        val endDeadline = SystemClock.uptimeMillis() + 10_000L
        while (SystemClock.uptimeMillis() < endDeadline) {
            val settled = automation.takeScreenshot()
            if (settled != null) try {
                if (containsDistinctSameScaleMarker(settled, before)) {
                    write(settled, "after")
                    return
                }
            } finally { settled.recycle() }
            SystemClock.sleep(150)
        }
        automation.takeScreenshot()?.let { frame -> try { write(frame, "failed") } finally { frame.recycle() } }
        error("A horizontal drag did not expose a different Continue Watching frame with the same painted scale")
    }

    private fun assertRenderedBlueResumeFrame() {
        val automation = InstrumentationRegistry.getInstrumentation().uiAutomation
        val deadline = SystemClock.uptimeMillis() + 15_000L
        fun find(node: AccessibilityNodeInfo, id: String): AccessibilityNodeInfo? {
            if (node.isVisibleToUser && node.viewIdResourceName == id) return node
            for (index in 0 until node.childCount) {
                node.getChild(index)?.let { find(it, id) }?.let { return it }
            }
            return null
        }

        fun shell(command: String) {
            ParcelFileDescriptor.AutoCloseInputStream(automation.executeShellCommand(command)).use { it.readBytes() }
        }

        var scrolled = false
        var observation = "No active test window"
        while (SystemClock.uptimeMillis() < deadline) {
            val root = automation.rootInActiveWindow
            if (root == null) {
                SystemClock.sleep(120L)
                continue
            }
            val home = find(root, "cinema-catalogue-HOME")
            val card = find(root, CONTINUE_WATCHING_CAPTURED_FRAME)
            val screen = Rect().also(root::getBoundsInScreen)
            val bounds = card?.let { Rect().also(it::getBoundsInScreen) }
            observation = "home=${home != null}, scroll=${home?.stateDescription}, frame=$bounds"
            if (home != null && bounds != null && bounds.width() >= 100) {
                // The card starts with the production 16:9 image; text and progress are below this sample.
                val x = bounds.centerX()
                val y = bounds.top + bounds.width() * 9 / 32
                if (bounds.top > screen.top + screen.height() / 16 &&
                    y < screen.bottom - screen.height() / 8 && bounds.contains(x, y)
                ) {
                    val screenshot = checkNotNull(automation.takeScreenshot())
                    try {
                        check(x in 0 until screenshot.width && y in 0 until screenshot.height)
                        val color = screenshot.getPixel(x, y)
                        observation += ", sampled rgb=${Color.red(color)},${Color.green(color)},${Color.blue(color)}"
                        if (Color.blue(color) > Color.red(color) + 60 && Color.blue(color) > Color.green(color) + 60) {
                            shell("mkdir -p /sdcard/Download/player-preview-screens")
                            shell("screencap -p /sdcard/Download/player-preview-screens/continue-watching-real-saf.png")
                            Log.i("CinemaUiTest", "C04 Continue Watching rendered the nearby blue frame through read-only SAF")
                            return
                        }
                    } finally {
                        screenshot.recycle()
                    }
                }
            }
            if (!scrolled && home != null) {
                // Scroll the vertical catalogue, not the foreground hero's clickable artwork.
                scrolled = home.performAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)
                if (scrolled) SystemClock.sleep(900L)
            }
            SystemClock.sleep(200L)
        }
        Log.e("CinemaUiTest", "C04 rendered shelf diagnostics: $observation")
        shell("mkdir -p /sdcard/Download/player-preview-screens")
        shell("screencap -p /sdcard/Download/player-preview-screens/continue-watching-real-saf-failure.png")
        error("Continue Watching did not render the expected decoded frame in visible bounds")
    }

    @androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
    @Test(timeout = 125_000)
    fun verifiedSelectedEpisodeKeepsCanonicalPublicIdentityAfterRealPlayback() = runBlocking {
        val instrument = InstrumentationRegistry.getInstrumentation()
        val app = instrument.targetContext
        val application = app.applicationContext as Application
        val resolver = app.contentResolver
        val folder = "brr-C06-" + UUID.randomUUID().toString().take(12)
        val fileName = "Episode Fixture 2020 S01E02.mp4"
        val rootId = "primary:${Environment.DIRECTORY_MOVIES}/$folder"
        val authority = "com.android.externalstorage.documents"
        val expectedTree = DocumentsContract.buildTreeDocumentUri(authority, rootId)
        val docId = "$rootId/$fileName"
        val tree = expectedTree.toString()
        val fixture = checkNotNull(resolver.insert(
            MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY),
            ContentValues().apply {
                put(MediaStore.Video.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                put(MediaStore.Video.Media.RELATIVE_PATH, "${Environment.DIRECTORY_MOVIES}/$folder/")
                put(MediaStore.Video.Media.IS_PENDING, 1)
            },
        ))
        val automation = instrument.uiAutomation
        val previousFlags = automation.serviceInfo.flags
        var host: PreviewTestActivity? = null
        var player: ExoPlayer? = null
        var persisted = false
        var createdIndex = false
        var ownedEdition: WatchEditionIdentity? = null
        val observationDir = File(app.noBackupFilesDir, "index-observations-v1")
        val knownObservationFiles = observationDir.listFiles().orEmpty().toSet()
        var ownedObservationFile: File? = null
        val scopePreferences = "cinemeta_" + LocalVideoArtworkCache.treeCachePrefix(tree)
        try {
            automation.serviceInfo = automation.serviceInfo.apply {
                flags = previousFlags or AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS
            }
            instrument.context.assets.open("resume-sdr-proof.mp4").use { input ->
                checkNotNull(resolver.openOutputStream(fixture)).use { input.copyTo(it) }
            }
            assertEquals(1, resolver.update(fixture, ContentValues().apply {
                put(MediaStore.Video.Media.IS_PENDING, 0)
            }, null, null))
            val activity = instrument.startActivitySync(
                Intent(app, PreviewTestActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            ) as PreviewTestActivity
            host = activity
            val result = AtomicReference<Uri?>()
            val delivered = CountDownLatch(1)
            instrument.runOnMainSync {
                activity.setContent {
                    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) {
                        result.set(it)
                        delivered.countDown()
                    }
                    LaunchedEffect(Unit) { picker.launch(DocumentsContract.buildDocumentUri(authority, rootId)) }
                }
            }
            val breadcrumb = awaitPickerNode("unique episode directory") {
                it.text?.toString() == folder || it.contentDescription?.toString() == folder
            }
            automation.waitForIdle(750L, 5_000L)
            val choose = awaitPickerNode("Use this folder") {
                it.windowId == breadcrumb.windowId && it.isEnabled &&
                    it.text?.toString()?.equals("Use this folder", ignoreCase = true) == true
            }
            tap(choose)
            val confirm = awaitPickerNode("Allow folder access") {
                it.windowId != choose.windowId && it.isEnabled &&
                    it.text?.toString()?.equals("Allow", ignoreCase = true) == true
            }
            automation.waitForIdle(350L, 5_000L)
            tap(awaitPickerNode("settled Allow dialog") {
                it.windowId == confirm.windowId && it.isEnabled &&
                    it.text?.toString()?.equals("Allow", ignoreCase = true) == true
            })
            assertTrue("The exact fixture folder must be selected", delivered.await(10, TimeUnit.SECONDS))
            assertEquals(expectedTree, result.get())
            val access = AndroidFolderAccessStore(app)
            access.takeRead(tree)
            persisted = true
            val grant = access.grants().single { it.tree == tree }
            assertTrue(grant.read)
            assertFalse(grant.write)

            val runtime = withContext(Dispatchers.Main) {
                com.mangoloads.player.ui.privacy.captureDeviceRuntimeDiagnostic(
                    activity, com.mangoloads.player.BuildConfig.SOURCE_COMMIT,
                )
            }
            assertTrue(checkNotNull(runtime.displayMode).let { it.width > 0 && it.height > 0 })
            assertTrue(checkNotNull(runtime.renderedWindow).let { it.width > 0 && it.height > 0 })
            assertTrue(checkNotNull(runtime.refreshHz) > 0f)
            val report = com.mangoloads.player.ui.privacy.ScanDiagnostics().report(
                com.mangoloads.player.BuildConfig.VERSION_CODE, android.os.Build.VERSION.SDK_INT, device = runtime,
            )
            assertTrue(report.startsWith("brrPlayer diagnostic report v4"))
            assertTrue(report.contains("Display refresh (not rendered FPS):"))
            assertFalse(report.contains(fileName))
            assertFalse(report.contains(tree))

            val scan = SafLocalMediaSource(app, expectedTree).scan()
            assertEquals(docId, scan.single { it.kind == LocalMediaKind.VIDEO }.documentId)
            OfflineLibraryIndex.activateAndLoad(app, expectedTree)
            createdIndex = true
            val indexed = OfflineLibraryIndex.saveSuccessfulScan(app, expectedTree, scan)
            val series = LocalCatalogue.build(indexed).single()
            assertTrue(series.isSeries)
            val selected = series.files.single()
            val revision = checkNotNull(VerifiedLocalVideoRevision.read(app, expectedTree, docId))
            val edition = checkNotNull(WatchEditionIdentity.fromVerifiedDocument(
                revision.tree, revision.documentId, revision.sizeBytes, revision.modifiedAtMs,
            ))
            ownedEdition = edition
            val imdb = "tt1234567"
            val match = ListingMatch(imdb, "Episode Fixture", "2020", "")
            fun response(videoId: String) = JSONObject().put("meta", JSONObject()
                .put("id", imdb).put("type", "series").put("released", "2020-06-02")
                .put("videos", JSONArray().put(JSONObject()
                    .put("id", videoId).put("season", 1).put("episode", 2).put("name", "Fixture chapter"))))
            saveListing(app, tree, series, match) { address ->
                assertTrue(address.endsWith("/meta/series/$imdb.json"))
                response("tt7654321:1:2")
            }
            assertNull(readRevisionBoundEpisodeWatchMetadata(app, tree, series, selected, edition))
            saveListing(app, tree, series, match) { response("$imdb:1:2") }
            assertNull("Use a test device without a selected user library", access.selected())
            val savedSuggestion = checkNotNull(WatchPublicIdentity.fromMatch(imdb, true))
            fun savedResponse(id: String = imdb, type: String = "series"): JSONObject {
                val value = response("$imdb:1:2")
                value.getJSONObject("meta").put("id", id).put("type", type).put("name", "Episode Fixture")
                return value
            }
            assertNull(resolveSavedManualMatch(series, savedSuggestion) { savedResponse("tt7654321") })
            assertNull(resolveSavedManualMatch(series, savedSuggestion) { savedResponse(type = "movie") })
            val resolvedManual = checkNotNull(resolveSavedManualMatch(series, savedSuggestion) { url ->
                assertEquals("https://v3-cinemeta.strem.io/meta/series/$imdb.json", url)
                savedResponse()
            })
            assertEquals(match, resolvedManual)
            try {
                access.saveSelected(tree, folder)
                val nativeMatches = readSelectedManualMatchSuggestions(app, tree)
                assertEquals(listOf(savedSuggestion), nativeMatches.map { it.identity })
                val generatedKey = "file:synthetic-measured-record"
                val generatedValue = """{"manual":false,"id":"tt9876543","title":"Synthetic only"}"""
                val metadataPrefs = app.getSharedPreferences(scopePreferences, android.content.Context.MODE_PRIVATE)
                assertTrue(metadataPrefs.edit().putString(generatedKey, generatedValue).commit())
                val beforeDiagnostics = metadataPrefs.all.toMap()
                val cache = checkNotNull(com.mangoloads.player.ui.privacy.captureGeneratedCacheDiagnostic(app, tree))
                assertEquals("Copy diagnostics is read-only", beforeDiagnostics, metadataPrefs.all)
                assertEquals(GeneratedCacheUsage(1, generatedValue.encodeToByteArray().size.toLong()), cache.titleMetadata)
                val cacheReport = buildString { cache.appendTo(this) }
                assertTrue(cacheReport.contains("Title metadata: 1 records;"))
                assertFalse(cacheReport.contains(generatedKey))
                assertFalse(cacheReport.contains(generatedValue))
                assertFalse(cacheReport.contains(tree))
                assertTrue(runCatching { readSelectedManualMatchSuggestions(app, "unselected") }.exceptionOrNull() is IOException)
                saveListing(app, tree, series, resolvedManual, requireCurrentSelection = true) { savedResponse() }
            } finally {
                withContext(NonCancellable) {
                    if (access.selected() == tree) access.clearSelected()
                }
            }
            assertNull(com.mangoloads.player.ui.privacy.captureGeneratedCacheDiagnostic(app, tree))
            assertTrue(runCatching { readSelectedManualMatchSuggestions(app, tree) }.exceptionOrNull() is IOException)
            assertTrue(runCatching {
                saveListing(app, tree, series, resolvedManual, requireCurrentSelection = true) {
                    error("Do not resolve or save against a no-longer-selected library")
                }
            }.exceptionOrNull() is IOException)
            val association = checkNotNull(readRevisionBoundEpisodeWatchMetadata(app, tree, series, selected, edition))
            assertEquals("imdb:series:$imdb:1:2", association.identity.key)
            assertEquals(WatchMatchEvidence.USER_CONFIRMED, association.provenance)
            val staleEdition = checkNotNull(WatchEditionIdentity.fromVerifiedDocument(
                revision.tree, revision.documentId, revision.sizeBytes, revision.modifiedAtMs + 1L,
            ))
            assertNull(readRevisionBoundEpisodeWatchMetadata(app, tree, series, selected, staleEdition))

            val model = withContext(Dispatchers.Main) {
                val factory = viewModelFactory {
                    initializer {
                        LibraryViewModel(
                            application = application,
                            initialFolder = FolderUiState(LocalFolder(tree, folder), busy = false),
                            initialLibrary = LibrarySessionState(
                                tree = tree, media = indexed, hasCompletedScan = true, committedScanRevision = 1,
                            ),
                            restorePersistedFolder = false,
                            enableCatalogueEnrichment = false,
                        )
                    }
                }
                ViewModelProvider(activity, factory)[LibraryViewModel::class.java]
            }
            withTimeout(6_000L) { model.catalogue.first { it.tree == tree && it.titles == listOf(series) } }
            withContext(Dispatchers.Main) { model.session.startScan() }
            val observedScan = withTimeout(12_000L) {
                model.session.state.first { it.committedScanRevision == 2L && !it.isScanning }
            }
            assertEquals(indexed.map { it.documentId }, observedScan.media.map { it.documentId })
            val actualObservation = withTimeout(8_000L) {
                var history = AndroidIndexObservationStore.load(app, tree)
                while (!history.editions.containsKey(edition)) {
                    delay(100)
                    history = AndroidIndexObservationStore.load(app, tree)
                }
                history
            }
            val indexedEdition = checkNotNull(actualObservation.editions[edition])
            assertTrue(indexedEdition.presentAtLastCompleteScan)
            assertNotNull(indexedEdition.firstObservedDay)
            assertEquals(indexedEdition.firstObservedDay, indexedEdition.lastObservedDay)
            ownedObservationFile = observationDir.listFiles().orEmpty().filter { it !in knownObservationFiles }
                .single { it.name.matches(Regex("[a-f0-9]{64}\\.brx")) }
            // A missing app-private image exercises a real Coil load error without a network request.
            val testListings = app.getSharedPreferences(scopePreferences, android.content.Context.MODE_PRIVATE)
            val saved = JSONObject(checkNotNull(testListings.getString(series.key, null)))
            val missingImage = File(app.cacheDir, "$folder-missing-episode.png")
            assertFalse(missingImage.exists())
            saved.getJSONArray("episodes").getJSONObject(0).put("image", Uri.fromFile(missingImage).toString())
            assertTrue(testListings.edit().putString(series.key, saved.toString()).commit())
            val opened = AtomicReference<DiscoveredLocalMedia?>()
            val launchArt = AtomicReference<Uri?>()
            withContext(Dispatchers.Main) {
                activity.setContent {
                    PlayerTheme {
                        CinemaLibrary(tree, folder, listOf(series), onPlay = model::play,
                            onPlayFromControl = { media, artwork, _ ->
                                launchArt.set(artwork)
                                opened.set(media)
                                model.play(media)
                            })
                    }
                }
            }
            assertEpisodeFallbackAndOpen()
            assertEquals("Episode row must open its own exact document", selected, opened.get())
            assertNotNull("Playback transition must take the same local frame", launchArt.get())
            val ready = withTimeout(8_000L) { model.playback.first { it.target != null || it.failed } }
            val target = checkNotNull(ready.target) { "Production episode target did not open" }
            assertEquals(docId, target.documentId)
            val playing = CountDownLatch(1)
            val renderer = Any()
            withContext(Dispatchers.Main) {
                model.observeLocalWatch(target.sessionId, WatchRendererSignal.Attached(renderer, false))
                player = ExoPlayer.Builder(app).build().apply {
                    addListener(object : Player.Listener {
                        override fun onIsPlayingChanged(isPlaying: Boolean) {
                            model.observeLocalWatch(target.sessionId, WatchRendererSignal.Playing(renderer, isPlaying))
                            if (isPlaying) playing.countDown()
                        }
                    })
                    setMediaItem(MediaItem.fromUri(Uri.parse(target.uri)))
                    prepare()
                    play()
                }
            }
            assertTrue("Real SAF episode never began playing", playing.await(10, TimeUnit.SECONDS))
            kotlinx.coroutines.delay(1_600L)
            withContext(Dispatchers.Main) {
                checkNotNull(player).pause()
                model.closePlayback()
            }
            val archived = withTimeout(8_000L) {
                var row = WatchSessionArchive.loadSnapshot(app).singleOrNull {
                    it.checkpoint.edition == edition && it.checkpoint.closed
                }
                while (row == null) {
                    kotlinx.coroutines.delay(100)
                    row = WatchSessionArchive.loadSnapshot(app).singleOrNull {
                        it.checkpoint.edition == edition && it.checkpoint.closed
                    }
                }
                checkNotNull(row)
            }
            assertEquals(association, archived.checkpoint.episode)
            assertNull(archived.checkpoint.movie)
            assertTrue(archived.checkpoint.playedMs in 200L..3_500L)
            assertNotNull(archived.checkpoint.recordedAtEpochMs)
            assertEquals(association.identity, com.mangoloads.player.data.backup.projectPortableHistory(listOf(archived)).single().title)
            OfflineLibraryIndex.forgetTree(app, expectedTree)
            createdIndex = false
            assertEquals("Removing the active index must not remove its sealed observation",
                actualObservation, AndroidIndexObservationStore.load(app, tree))
        } finally {
            withContext(NonCancellable) {
                try {
                    withContext(Dispatchers.Main) {
                        player?.release()
                        host?.viewModelStore?.clear()
                    }
                    ownedEdition?.let { edition ->
                        for (entry in WatchSessionArchive.loadSnapshot(app).filter { it.checkpoint.edition == edition }) {
                            File(app.noBackupFilesDir, "watch-history-v1/${entry.sessionId}.checkpoint").delete()
                        }
                    }
                    ownedObservationFile?.delete()
                    app.deleteSharedPreferences(scopePreferences)
                    LocalVideoArtworkCache.clearForTree(app, tree)
                    if (createdIndex) OfflineLibraryIndex.forgetTree(app, expectedTree)
                    if (persisted) AndroidFolderAccessStore(app).release(tree, read = true, write = false)
                } finally {
                    resolver.delete(fixture, null, null)
                    host?.let { instrument.runOnMainSync { it.finish() } }
                    automation.serviceInfo = automation.serviceInfo.apply { flags = previousFlags }
                }
            }
        }
    }

    private fun assertEpisodeFallbackAndOpen() {
        val instrument = InstrumentationRegistry.getInstrumentation()
        val automation = instrument.uiAutomation
        val app = instrument.targetContext
        fun find(node: AccessibilityNodeInfo, matches: (AccessibilityNodeInfo) -> Boolean): AccessibilityNodeInfo? {
            if (node.isVisibleToUser && matches(node)) return node
            for (index in 0 until node.childCount) {
                node.getChild(index)?.let { find(it, matches) }?.let { return it }
            }
            return null
        }
        val deadline = SystemClock.uptimeMillis() + 24_000L
        var stage = "Home"
        var inputAt = 0L
        var observation = "Waiting for the owned series"
        while (SystemClock.uptimeMillis() < deadline) {
            val root = automation.rootInActiveWindow
            if (root?.packageName?.toString() == app.packageName) {
                val now = SystemClock.uptimeMillis()
                val detailList = find(root) { it.viewIdResourceName?.endsWith("cinema-title-details") == true }
                val shelf = find(root) { it.viewIdResourceName?.endsWith("cinema-catalogue-SHOWS") == true }
                val hero = find(root) { it.contentDescription?.toString() == "Title artwork for Episode Fixture" }
                if (detailList != null || hero != null) stage = "Details"
                if (stage != "Details") {
                    if (now - inputAt >= 800L) {
                        // Navigate through the exact series card, not the generic hero
                        // description, whose click and label can be separate nodes.
                        val tab = find(root) { it.viewIdResourceName?.endsWith("player-dock-tab-2") == true }
                        val onShows = shelf != null || tab?.isSelected == true ||
                            tab?.stateDescription?.toString() == app.getString(com.mangoloads.player.R.string.nav_item_selected)
                        if (onShows) {
                            stage = "Shows"
                            find(root) { it.contentDescription?.toString()?.startsWith("Episode Fixture,") == true }
                                ?.let { card ->
                                    if (!card.performAction(AccessibilityNodeInfo.ACTION_CLICK)) tap(card)
                                    inputAt = now
                                }
                        } else if (tab?.performAction(AccessibilityNodeInfo.ACTION_CLICK) == true) inputAt = now
                    }
                } else {
                    val card = find(root) { it.viewIdResourceName?.endsWith("cinema-episode-card") == true && it.isClickable }
                    val row = card ?: find(root) { it.viewIdResourceName?.endsWith("cinema-episode-row") == true && it.isClickable }
                    val still = if (card != null) find(root) {
                        it.viewIdResourceName?.endsWith("cinema-episode-still") == true && it.isVisibleToUser
                    } else null
                    val screen = Rect().also(root::getBoundsInScreen)
                    val bounds = (still ?: row)?.let { Rect().also(it::getBoundsInScreen) }
                    observation = "stage=$stage list=${detailList != null} episodeRow=$bounds"
                    val clearRow = bounds != null && bounds.height() > screen.height() / 15 &&
                        bounds.top > screen.top + screen.height() / 12 &&
                        bounds.bottom < screen.bottom - screen.height() / 9
                    if (clearRow && row != null && bounds != null) {
                        val screenshot = checkNotNull(automation.takeScreenshot())
                        try {
                            var red = 0
                            for (column in 1..4) for (line in 4..6) {
                                val x = bounds.left + bounds.width() * column / 12
                                val y = bounds.top + bounds.height() * line / 10
                                if (x !in 0 until screenshot.width || y !in 0 until screenshot.height) continue
                                val pixel = screenshot.getPixel(x, y)
                                if (Color.red(pixel) >= 120 && Color.red(pixel) > Color.blue(pixel) + 65 &&
                                    Color.red(pixel) > Color.green(pixel) + 65
                                ) red++
                            }
                            observation += " red thumbnail samples=$red/12"
                            if (red >= 8) {
                                shellOutput("mkdir -p /sdcard/Download/player-preview-screens")
                                shellOutput("screencap -p /sdcard/Download/player-preview-screens/e02-episode-fallback.png")
                                assertTrue("Episode row must expose Play through accessibility",
                                    row.performAction(AccessibilityNodeInfo.ACTION_CLICK))
                                automation.waitForIdle(200, 3_000)
                                return
                            }
                        } finally {
                            screenshot.recycle()
                        }
                    } else if (now - inputAt >= 800L && !screen.isEmpty) {
                        val backwards = bounds != null && bounds.top <= screen.top + screen.height() / 12
                        val above = screen.top + screen.height() * 4 / 9
                        val below = screen.top + screen.height() * 3 / 4
                        val x = screen.left + screen.width() * 4 / 5
                        val start = if (backwards) above else below
                        val end = if (backwards) below else above
                        // Smaller than a full viewport so the single episode cannot be paged over.
                        shellOutput("input swipe $x $start $x $end 330")
                        inputAt = now
                    }
                }
            }
            SystemClock.sleep(150L)
        }
        shellOutput("mkdir -p /sdcard/Download/player-preview-screens")
        shellOutput("screencap -p /sdcard/Download/player-preview-screens/e02-episode-fallback-failure.png")
        error("Details never rendered the red frame of the local synthetic episode after artwork failed; stage=$stage. $observation")
    }

    private fun awaitPickerNode(label: String, matches: (AccessibilityNodeInfo) -> Boolean): AccessibilityNodeInfo {
        val automation = InstrumentationRegistry.getInstrumentation().uiAutomation
        val deadline = SystemClock.uptimeMillis() + 10_000L
        fun search(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
            if (node.isVisibleToUser && matches(node)) return node
            for (index in 0 until node.childCount) {
                node.getChild(index)?.let(::search)?.let { return it }
            }
            return null
        }
        while (SystemClock.uptimeMillis() < deadline) {
            val root = automation.rootInActiveWindow
            if (root?.packageName?.toString()?.endsWith(".documentsui") == true) {
                search(root)?.let { return it }
            }
            SystemClock.sleep(100L)
        }
        error("DocumentsUI did not show $label")
    }

    private fun awaitStableTouchNode(
        label: String, find: () -> AccessibilityNodeInfo?,
    ): AccessibilityNodeInfo {
        val deadline = SystemClock.uptimeMillis() + 8_000L
        var previousBounds: Rect? = null
        var previousWindow = -1
        var stableSamples = 0
        while (SystemClock.uptimeMillis() < deadline) {
            val node = find()
            val bounds = node?.let { Rect().also(it::getBoundsInScreen) }
            if (node != null && bounds != null && !bounds.isEmpty) {
                stableSamples = if (bounds == previousBounds && node.windowId == previousWindow) stableSamples + 1 else 1
                if (stableSamples >= 3) return node
                previousBounds = bounds
                previousWindow = node.windowId
            } else {
                previousBounds = null
                stableSamples = 0
            }
            SystemClock.sleep(100L)
        }
        error("No stable active-window touch bounds for $label")
    }

    private fun tap(node: AccessibilityNodeInfo) {
        val automation = InstrumentationRegistry.getInstrumentation().uiAutomation
        val bounds = Rect().also(node::getBoundsInScreen)
        assertFalse("DocumentsUI control has empty touch bounds", bounds.isEmpty)
        val down = SystemClock.uptimeMillis()
        for (action in intArrayOf(MotionEvent.ACTION_DOWN, MotionEvent.ACTION_UP)) {
            val event = MotionEvent.obtain(down, SystemClock.uptimeMillis(), action,
                bounds.exactCenterX(), bounds.exactCenterY(), 0)
            event.source = InputDevice.SOURCE_TOUCHSCREEN
            try {
                assertTrue("DocumentsUI touch was not delivered", automation.injectInputEvent(event, true))
            } finally {
                event.recycle()
            }
        }
    }
}
