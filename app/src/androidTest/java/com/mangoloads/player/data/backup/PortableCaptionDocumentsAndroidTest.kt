package com.mangoloads.player.data.backup

import android.content.ContentValues
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.os.SystemClock
import android.provider.DocumentsContract
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.view.accessibility.AccessibilityNodeInfo
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.compose.runtime.LaunchedEffect
import androidx.test.platform.app.InstrumentationRegistry
import com.mangoloads.player.ui.glass.PlayerUiSettingsStore
import com.mangoloads.player.ui.library.PreviewTestActivity
import java.io.IOException
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class PortableCaptionDocumentsAndroidTest {
    @Test(timeout = 75_000)
    fun systemCreateDocumentExportsAndNeverOverwritesItsNonemptyResult() = verifySystemExport(false)

    @Test(timeout = 75_000)
    fun systemCreateDocumentExportsBundleAndPreservesNonemptyDocument() = verifySystemExport(true)

    private fun verifySystemExport(combined: Boolean) {
        val instrument = InstrumentationRegistry.getInstrumentation()
        val app = instrument.targetContext
        val resolver = app.contentResolver
        val name = "brr-c07-export-" + UUID.randomUUID().toString().take(10) + ".brrbackup"
        val password = "synthetic export test phrase".toCharArray()
        val original = checkNotNull(PlayerUiSettingsStore(app).portableCaptionSnapshot())
        val grants = resolver.persistedUriPermissions.map { it.uri }.toSet()
        val destination = DocumentsContract.buildDocumentUri(
            "com.android.externalstorage.documents", "primary:${Environment.DIRECTORY_DOWNLOADS}",
        )
        val contract = CreateLocalCaptionBackupDocument(destination)
        val intent = contract.createIntent(app, name)
        assertEquals(Intent.ACTION_CREATE_DOCUMENT, intent.action)
        assertTrue(intent.getBooleanExtra(Intent.EXTRA_LOCAL_ONLY, false))
        val result = AtomicReference<Uri?>()
        val delivered = CountDownLatch(1)
        val activity = instrument.startActivitySync(
            Intent(app, PreviewTestActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        ) as PreviewTestActivity
        var verifiedFixture: Uri? = null
        try {
            instrument.runOnMainSync {
                activity.setContent {
                    val launcher = rememberLauncherForActivityResult(contract) {
                        result.set(it)
                        delivered.countDown()
                    }
                    LaunchedEffect(Unit) { launcher.launch(name) }
                }
            }
            val automation = instrument.uiAutomation
            fun find(node: AccessibilityNodeInfo, matches: (AccessibilityNodeInfo) -> Boolean): AccessibilityNodeInfo? {
                if (node.isVisibleToUser && matches(node)) return node
                for (i in 0 until node.childCount) {
                    node.getChild(i)?.let { find(it, matches) }?.let { return it }
                }
                return null
            }
            val deadline = SystemClock.uptimeMillis() + 12_000L
            var saved = false
            while (SystemClock.uptimeMillis() < deadline && !saved) {
                val root = automation.rootInActiveWindow
                if (root?.packageName?.toString()?.endsWith(".documentsui") == true &&
                    find(root) { it.text?.toString() == name && it.isEditable } != null
                ) {
                    val label = find(root) {
                        it.text?.toString()?.equals("Save", ignoreCase = true) == true
                    }
                    val button = generateSequence(label) { it.parent }.firstOrNull {
                        it.isVisibleToUser && it.isEnabled && it.isClickable
                    }
                    saved = button?.performAction(AccessibilityNodeInfo.ACTION_CLICK) == true
                }
                if (!saved) SystemClock.sleep(160L)
            }
            if (!saved) {
                val commands = listOf(
                    "mkdir -p /sdcard/Download/player-preview-screens",
                    "screencap -p /sdcard/Download/player-preview-screens/caption-backup-create-failure.png",
                )
                runCatching { commands.forEach { command ->
                    ParcelFileDescriptor.AutoCloseInputStream(automation.executeShellCommand(command)).use { it.readBytes() }
                } }
            }
            assertTrue("Could not save the uniquely named synthetic export", saved)
            assertTrue("CreateDocument did not return the new fixture", delivered.await(10, TimeUnit.SECONDS))
            val uri = checkNotNull(result.get())
            assertTrue(DocumentsContract.isDocumentUri(app, uri))
            val fileName = resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use {
                if (it.moveToFirst()) it.getString(0) else null
            }
            assertEquals("Do not write or delete before verifying the fixture name", name, fileName)
            verifiedFixture = uri
            val documents = PortableCaptionDocuments(app)
            runBlocking {
                val bundle = PortableBackupBundle(original, listOf(syntheticHistory()))
                suspend fun export() {
                    if (combined) documents.exportBundleToNewDocument(uri, password) { bundle }
                    else documents.exportToNewDocument(uri, password)
                }
                export()
                if (combined) {
                    val base = PortableBackupBundle(original, emptyList())
                    val preview = documents.previewBundle(uri, password) { base }
                    assertEquals(PortableHistoryChange.NEW, preview.records.single().change)
                    assertEquals(bundle, preview.mergeCandidate(includeIncomingCaptions = true))
                } else {
                    assertEquals(original, documents.preview(uri, password).incoming)
                }
                val originalBytes = checkNotNull(resolver.openInputStream(uri)).use { it.readBytes() }
                val refused = runCatching { export() }.exceptionOrNull()
                assertTrue("Nonempty provider document must be refused", refused is IOException)
                assertArrayEquals(originalBytes, checkNotNull(resolver.openInputStream(uri)).use { it.readBytes() })
            }
            assertEquals(original, PlayerUiSettingsStore(app).portableCaptionSnapshot())
            assertEquals(grants, resolver.persistedUriPermissions.map { it.uri }.toSet())
        } finally {
            password.fill(0.toChar())
            try { verifiedFixture?.let { DocumentsContract.deleteDocument(resolver, it) } }
            finally { instrument.runOnMainSync { activity.finish() } }
        }
    }

    @Test(timeout = 75_000)
    fun systemPickerPreviewsOnlyTheChosenEncryptedDocument() = verifySystemPreview(false)

    @Test(timeout = 75_000)
    fun systemPickerAuthenticatesBundleBeforeReadingCurrentSnapshot() = verifySystemPreview(true)

    private fun syntheticHistory() = PortableHistoryRecord(
        UUID.fromString("610166bb-b663-43b7-9760-53423a316f83"), 3_000L, null, true, false, null,
    )

    private fun verifySystemPreview(combined: Boolean) {
        val instrument = InstrumentationRegistry.getInstrumentation()
        val app = instrument.targetContext
        val resolver = app.contentResolver
        val chosenName = "brr-c07-" + UUID.randomUUID().toString().take(10) + ".brrbackup"
        val mime = "application/octet-stream"
        val password = "synthetic picker test phrase".toCharArray()
        val live = PlayerUiSettingsStore(app)
        val original = checkNotNull(live.portableCaptionSnapshot())
        val incoming = original.copy(delayMs = if (original.delayMs == 200) -200 else 200)
        val incomingBundle = PortableBackupBundle(incoming, listOf(syntheticHistory()))
        val encrypted = if (combined) PortableBackupBundleCodec.encrypt(incomingBundle, password)
            else PortableBackupEnvelope.encrypt(PortableCaptionCodec.encode(incoming), password)
        val fixture = checkNotNull(resolver.insert(
            MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY),
            ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, chosenName)
                put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/")
                put(MediaStore.Downloads.MIME_TYPE, mime)
                put(MediaStore.Downloads.IS_PENDING, 1)
            },
        ))
        var host: PreviewTestActivity? = null
        try {
            checkNotNull(resolver.openOutputStream(fixture, "w")).use { it.write(encrypted) }
            assertEquals(1, resolver.update(fixture, ContentValues().apply {
                put(MediaStore.Downloads.IS_PENDING, 0)
            }, null, null))
            val grants = resolver.persistedUriPermissions.map { it.uri }.toSet()
            val fixtureDirectory = DocumentsContract.buildDocumentUri(
                "com.android.externalstorage.documents", "primary:${Environment.DIRECTORY_DOWNLOADS}",
            )
            val contract = OpenLocalBackupDocument(fixtureDirectory)
            val input = arrayOf(mime)
            val verify = contract.createIntent(app, input)
            assertEquals(Intent.ACTION_OPEN_DOCUMENT, verify.action)
            assertTrue(verify.getBooleanExtra(Intent.EXTRA_LOCAL_ONLY, false))
            assertTrue(verify.hasCategory(Intent.CATEGORY_OPENABLE))
            val picked = AtomicReference<Uri?>()
            val delivered = CountDownLatch(1)
            val activity = instrument.startActivitySync(
                Intent(app, PreviewTestActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            ) as PreviewTestActivity
            host = activity
            instrument.runOnMainSync {
                activity.setContent {
                    val launcher = rememberLauncherForActivityResult(contract) { selected ->
                        picked.set(selected)
                        delivered.countDown()
                    }
                    LaunchedEffect(Unit) { launcher.launch(input) }
                }
            }
            val automation = instrument.uiAutomation
            fun findSelection(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
                if (node.isVisibleToUser && (node.text?.toString() == chosenName ||
                    node.contentDescription?.toString() == chosenName)
                ) {
                    return generateSequence(node) { it.parent }.firstOrNull {
                        it.isVisibleToUser && it.isEnabled && it.isClickable
                    }
                }
                for (i in 0 until node.childCount) {
                    node.getChild(i)?.let(::findSelection)?.let { return it }
                }
                return null
            }
            val deadline = SystemClock.uptimeMillis() + 12_000L
            var success = false
            while (SystemClock.uptimeMillis() < deadline && !success) {
                val root = automation.rootInActiveWindow
                if (root?.packageName?.toString()?.endsWith(".documentsui") == true) {
                    success = findSelection(root)?.performAction(AccessibilityNodeInfo.ACTION_CLICK) == true
                }
                if (!success) SystemClock.sleep(160L)
            }
            if (!success) {
                fun shell(command: String) {
                    ParcelFileDescriptor.AutoCloseInputStream(automation.executeShellCommand(command)).use { it.readBytes() }
                }
                runCatching {
                    shell("mkdir -p /sdcard/Download/player-preview-screens")
                    shell("screencap -p /sdcard/Download/player-preview-screens/caption-backup-picker-failure.png")
                }
            }
            assertTrue("Could not select the exact synthetic encrypted document", success)
            assertTrue("Single-document picker did not deliver a result", delivered.await(10, TimeUnit.SECONDS))
            val chosen = checkNotNull(picked.get())
            assertTrue(DocumentsContract.isDocumentUri(app, chosen))
            assertFalse(DocumentsContract.isTreeUri(chosen))
            val documents = PortableCaptionDocuments(app)
            runBlocking {
                val currentBundle = PortableBackupBundle(original, emptyList())
                var snapshotReads = 0
                val preview = if (combined) {
                    documents.previewBundle(chosen, password) {
                        snapshotReads++
                        currentBundle
                    }.also {
                        assertEquals(incomingBundle, it.mergeCandidate(includeIncomingCaptions = true))
                        assertEquals(PortableHistoryChange.NEW, it.records.single().change)
                    }.captions
                } else documents.preview(chosen, password)
                assertEquals(original, preview.current)
                assertEquals(incoming, preview.incoming)
                assertEquals(setOf(CaptionBackupField.DELAY), preview.changedFields)
                val wrong = "wrong synthetic passphrase".toCharArray()
                try {
                    val refused = runCatching {
                        if (combined) documents.previewBundle(chosen, wrong) {
                            snapshotReads++
                            currentBundle
                        } else documents.preview(chosen, wrong)
                    }.exceptionOrNull()
                    assertTrue(refused is IOException)
                    assertEquals("Invalid input must not read the current snapshot", if (combined) 1 else 0, snapshotReads)
                } finally {
                    wrong.fill(0.toChar())
                }
            }
            assertEquals("Read-only preview must not change settings", original, live.portableCaptionSnapshot())
            assertEquals("Preview must not persist a picker grant", grants, resolver.persistedUriPermissions.map { it.uri }.toSet())
        } finally {
            password.fill(0.toChar())
            resolver.delete(fixture, null, null)
            host?.let { activity -> instrument.runOnMainSync { activity.finish() } }
        }
    }
}
