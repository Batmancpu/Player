package com.mangoloads.player.ui.library

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.ContentValues
import android.content.Intent
import android.graphics.BitmapFactory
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
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.test.platform.app.InstrumentationRegistry
import com.mangoloads.player.ui.cinema.Cinema
import com.mangoloads.player.ui.cinema.CinemaLibrary
import com.mangoloads.player.ui.cinema.CONTINUE_WATCHING_CAPTURED_FRAME
import com.mangoloads.player.ui.player.LocalPlaybackTarget
import com.mangoloads.player.ui.player.ResumePositions
import com.mangoloads.player.ui.theme.PlayerTheme
import java.io.IOException
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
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
