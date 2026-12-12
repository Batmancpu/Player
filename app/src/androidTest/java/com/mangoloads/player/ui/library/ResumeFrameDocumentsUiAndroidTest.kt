package com.mangoloads.player.ui.library

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.ContentValues
import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Rect
import android.net.Uri
import android.os.Environment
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
import androidx.test.platform.app.InstrumentationRegistry
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

/** Real system picker/grant; the only shared file created or deleted is this test's fixture. */
class ResumeFrameDocumentsUiAndroidTest {
    @Test(timeout = 65_000)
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
                assertEquals(1, resolver.delete(fixture, null, null))
                fixtureDeleted = true
                assertNull(ResumeShelfFrames.load(app, expectedTree.toString(), docId, 2_725L))
            }
        } finally {
            try {
                runBlocking {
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
