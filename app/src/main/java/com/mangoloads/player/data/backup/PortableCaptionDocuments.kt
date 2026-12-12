package com.mangoloads.player.data.backup

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.os.CancellationSignal
import android.provider.DocumentsContract
import com.mangoloads.player.ui.glass.PlayerUiSettingsStore
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Only for a single-document result from the system picker; this never retains URI permissions. */
internal class PortableCaptionDocuments(context: Context) {
    private val app = context.applicationContext

    /**
     * Preview only, not restore. The caller owns the password and cancellation signal.
     * A provider can ignore cancellation for blocked reads, so this is not a hard I/O timeout.
     */
    suspend fun preview(
        chosenDocument: Uri,
        password: CharArray,
        cancellation: CancellationSignal? = null,
    ): CaptionBackupPreview = withContext(Dispatchers.IO) {
        requireSingleDocument(chosenDocument)
        openRead(chosenDocument, cancellation).use { source ->
            previewCaptionBackup(source, password) {
                cancellation?.throwIfCanceled()
                PlayerUiSettingsStore(app).portableCaptionSnapshot()
                    ?: throw IOException("Cannot preview unsupported current caption settings")
            }
        }
    }

    /** Accept only the output from CreateLocalCaptionBackupDocument. Refuse a document observed nonempty. */
    suspend fun exportToNewDocument(
        createdDocument: Uri,
        password: CharArray,
        cancellation: CancellationSignal? = null,
    ): Unit = withContext(Dispatchers.IO) {
        requireSingleDocument(createdDocument)
        val settings = PlayerUiSettingsStore(app).portableCaptionSnapshot()
            ?: throw IOException("Unsupported current caption settings")
        exportCaptionBackup(settings, password,
            createOutput = { openNewOutput(createdDocument, cancellation) },
            openReadback = { openRead(createdDocument, cancellation) })
    }

    /** Preview only. Invalid input does not call the app's typed snapshot reader. */
    suspend fun previewBundle(
        chosenDocument: Uri,
        password: CharArray,
        cancellation: CancellationSignal? = null,
        currentSnapshot: suspend () -> PortableBackupBundle,
    ): PortableRestorePreview = withContext(Dispatchers.IO) {
        requireSingleDocument(chosenDocument)
        val incoming = openRead(chosenDocument, cancellation).use {
            PortableBackupBundleCodec.read(it, password).requireAvailableDocumentSections(generalSupported = true, manualMatchesSupported = true)
        }
        cancellation?.throwIfCanceled()
        previewPortableRestore(currentSnapshot(), incoming)
    }

    /** Export a coherent typed snapshot obtained through the caller's live restore gate. */
    suspend fun exportBundleToNewDocument(
        createdDocument: Uri,
        password: CharArray,
        cancellation: CancellationSignal? = null,
        currentSnapshot: suspend () -> PortableBackupBundle,
    ): Unit = withContext(Dispatchers.IO) {
        requireSingleDocument(createdDocument)
        cancellation?.throwIfCanceled()
        val encrypted = PortableBackupBundleCodec.encrypt(currentSnapshot().requireAvailableDocumentSections(generalSupported = true, manualMatchesSupported = true), password)
        writeAndVerifyEncryptedBackup(encrypted,
            createOutput = { openNewOutput(createdDocument, cancellation) },
            openReadback = { openRead(createdDocument, cancellation) })
    }

    private fun openNewOutput(document: Uri, cancellation: CancellationSignal?): OutputStream {
        openRead(document, cancellation).use {
            if (it.read() != -1) throw IOException("Choose a new empty backup document")
        }
        return openWrite(document, cancellation)
    }

    private fun requireSingleDocument(document: Uri) {
        if (document.scheme != ContentResolver.SCHEME_CONTENT ||
            DocumentsContract.isTreeUri(document) || !DocumentsContract.isDocumentUri(app, document)
        ) throw IOException("Choose a single backup document")
    }

    private fun openRead(document: Uri, cancellation: CancellationSignal?): InputStream {
        cancellation?.throwIfCanceled()
        val descriptor = app.contentResolver.openAssetFileDescriptor(document, "r", cancellation)
            ?: throw IOException("Cannot open backup document")
        return try {
            descriptor.createInputStream()
        } catch (failure: IOException) {
            descriptor.close()
            throw failure
        }
    }

    private fun openWrite(document: Uri, cancellation: CancellationSignal?): OutputStream {
        cancellation?.throwIfCanceled()
        val descriptor = app.contentResolver.openAssetFileDescriptor(document, "wt", cancellation)
            ?: throw IOException("Cannot create backup document")
        return try {
            descriptor.createOutputStream()
        } catch (failure: IOException) {
            descriptor.close()
            throw failure
        }
    }
}
