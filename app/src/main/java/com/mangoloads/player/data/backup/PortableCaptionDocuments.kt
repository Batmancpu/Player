package com.mangoloads.player.data.backup

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.os.CancellationSignal
import android.provider.DocumentsContract
import com.mangoloads.player.ui.glass.PlayerUiSettingsStore
import java.io.IOException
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
        if (chosenDocument.scheme != ContentResolver.SCHEME_CONTENT ||
            DocumentsContract.isTreeUri(chosenDocument) || !DocumentsContract.isDocumentUri(app, chosenDocument)
        ) throw IOException("Choose a single backup document")
        cancellation?.throwIfCanceled()
        val file = app.contentResolver.openAssetFileDescriptor(chosenDocument, "r", cancellation)
            ?: throw IOException("Cannot open backup document")
        file.use { descriptor ->
            descriptor.createInputStream().use { source ->
                previewCaptionBackup(source, password) {
                    cancellation?.throwIfCanceled()
                    PlayerUiSettingsStore(app).portableCaptionSnapshot()
                        ?: throw IOException("Cannot preview unsupported current caption settings")
                }
            }
        }
    }
}
