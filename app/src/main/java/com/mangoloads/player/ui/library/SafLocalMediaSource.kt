package com.mangoloads.player.ui.library

import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.provider.DocumentsContract
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Android SAF bridge for the one local tree selected through OpenDocumentTree.
 * Only immediate children of that granted tree and its descendants are queried.
 * No media bytes are opened and no write operations are used.
 */
internal class SafLocalMediaSource(
    private val context: Context,
    private val treeUri: Uri,
) {
    init {
        require(
            DocumentsContract.isTreeUri(treeUri) &&
                treeUri.authority == "com.android.externalstorage.documents"
        ) { "Only a local Android external-storage tree is supported" }
    }

    private val rootId = DocumentsContract.getTreeDocumentId(treeUri)
    private val limits = ScanLimits()
    private val resolver get() = context.contentResolver
    private val rootDocumentUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, rootId)

    suspend fun scan(): List<DiscoveredLocalMedia> = withContext(Dispatchers.IO) {
        requirePersistedRead()
        resolver.requireReadableFolderRoot(rootDocumentUri)
        val result = MediaTreeScanner(
            listChildren = ::queryImmediateChildren,
            isWithinSelectedTree = ::isWithinSelectedTree,
            limits = limits,
        ).scan(rootId)
        requirePersistedRead()
        // Some providers report a vanished directory as a successful empty
        // cursor. Confirm the root still exists before clearing an old index.
        if (result.isEmpty()) resolver.requireReadableFolderRoot(rootDocumentUri)
        result
    }

    /** Current same-parent revalidation for an explicitly paired trailer. No media is opened here. */
    suspend fun resolveTrailer(
        movie: DiscoveredLocalMedia,
        selected: DiscoveredLocalMedia,
    ): Uri? = withContext(Dispatchers.IO) {
        requirePersistedRead()
        val parent = movie.parentDocumentId.takeIf(String::isNotBlank) ?: return@withContext null
        if (movie.kind != LocalMediaKind.VIDEO || selected.kind != LocalMediaKind.TRAILER ||
            movie.documentId.isBlank() || selected.documentId.isBlank() || movie.documentId == selected.documentId
        ) return@withContext null
        if (selected.parentDocumentId != parent || !isWithinSelectedTree(rootId, parent) ||
            !isWithinSelectedTree(rootId, movie.documentId) || !isWithinSelectedTree(rootId, selected.documentId)
        ) return@withContext null
        val listing = queryImmediateChildren(parent)
        if (listing.isLoading || listing.hasError ||
            listing.entries.count { it.displayName.equals(selected.displayName, ignoreCase = true) } != 1
        ) return@withContext null
        val records = listing.entries.asSequence().filterNot { it.isDirectory || it.displayName.startsWith('.') }.mapNotNull { entry ->
            val kind = classifyMedia(entry) ?: return@mapNotNull null
            DiscoveredLocalMedia(
                entry.documentId, entry.displayName, kind, parent,
                entry.sizeBytes?.takeIf { it >= 0L }, entry.modifiedAtEpochMs?.takeIf { it > 0L },
            )
        }.toList()
        // Refuse a replaced revision, new ambiguity, or copied/moved document.
        if (LocalTrailerSidecar.select(movie, records) != selected) return@withContext null
        requirePersistedRead()
        DocumentsContract.buildDocumentUriUsingTree(treeUri, selected.documentId)
    }

    /** Resolves the exact indexed video revision; no query or byte access outside the selected SAF tree. */
    suspend fun resolveOpeningEpisode(file: DiscoveredLocalMedia): Uri? = withContext(Dispatchers.IO) {
        requirePersistedRead()
        val parent = file.parentDocumentId.takeIf(String::isNotBlank) ?: return@withContext null
        val knownSize = file.sizeBytes?.takeIf { it > 0 } ?: return@withContext null
        val knownModified = file.modifiedAtEpochMs?.takeIf { it > 0 } ?: return@withContext null
        if (file.kind != LocalMediaKind.VIDEO || file.displayName.startsWith('.') ||
            file.documentId.isBlank() || !isWithinSelectedTree(rootId, parent) ||
            !isWithinSelectedTree(rootId, file.documentId)
        ) return@withContext null
        val listing = queryImmediateChildren(parent)
        if (listing.isLoading || listing.hasError) return@withContext null
        val current = listing.entries.singleOrNull { it.documentId == file.documentId } ?: return@withContext null
        if (current.isDirectory || classifyMedia(current) != LocalMediaKind.VIDEO ||
            current.displayName != file.displayName || current.sizeBytes != knownSize ||
            current.modifiedAtEpochMs != knownModified
        ) return@withContext null
        requirePersistedRead()
        DocumentsContract.buildDocumentUriUsingTree(treeUri, file.documentId)
    }

    private fun requirePersistedRead() {
        if (resolver.persistedUriPermissions.none { it.uri == treeUri && it.isReadPermission }) {
            throw SecurityException("Local folder read access was revoked")
        }
    }

    private suspend fun isWithinSelectedTree(root: String, documentId: String): Boolean =
        withContext(Dispatchers.IO) {
            if (root != rootId) return@withContext false
            if (documentId == rootId) return@withContext true
            val candidate = DocumentsContract.buildDocumentUriUsingTree(treeUri, documentId)
            DocumentsContract.isChildDocument(resolver, rootDocumentUri, candidate)
        }

    private suspend fun queryImmediateChildren(parentId: String): TreeListing =
        withContext(Dispatchers.IO) {
            val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentId)
            val projection = arrayOf(
                DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                DocumentsContract.Document.COLUMN_MIME_TYPE,
                DocumentsContract.Document.COLUMN_SIZE,
                DocumentsContract.Document.COLUMN_LAST_MODIFIED,
            )
            val results = mutableListOf<TreeEntry>()
            resolver.readSafCursor(childrenUri, projection) { cursor, checkActive ->
                val it = cursor
                val idColumn = it.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                val nameColumn = it.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                val mimeColumn = it.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_MIME_TYPE)
                val sizeColumn = it.getColumnIndex(DocumentsContract.Document.COLUMN_SIZE)
                val modifiedColumn = it.getColumnIndex(DocumentsContract.Document.COLUMN_LAST_MODIFIED)
                fun optionalLong(column: Int): Long? =
                    if (column >= 0 && !it.isNull(column) && it.getType(column) == Cursor.FIELD_TYPE_INTEGER)
                        it.getLong(column) else null
                while (it.moveToNext()) {
                    checkActive()
                    if (results.size >= limits.childrenPerDirectory) {
                        throw IOException("Local directory entry limit reached")
                    }
                    val documentId = it.getString(idColumn)?.takeIf(String::isNotBlank)
                        ?: throw IOException("Local folder returned an invalid document ID")
                    val name = it.getString(nameColumn)?.takeIf(String::isNotBlank)
                        ?: throw IOException("Local folder returned an invalid document name")
                    val mime = it.getString(mimeColumn)?.takeIf(String::isNotBlank)
                        ?: throw IOException("Local folder returned an invalid document type")
                    results.add(
                        TreeEntry(
                            documentId = documentId,
                            displayName = name,
                            mimeType = mime,
                            isDirectory = mime == DocumentsContract.Document.MIME_TYPE_DIR,
                            sizeBytes = optionalLong(sizeColumn),
                            modifiedAtEpochMs = optionalLong(modifiedColumn),
                        ),
                    )
                }
                // Read status after consuming rows, while the cursor remains open.
                // Never expose provider error text: it may contain private paths.
                val extras = it.extras
                TreeListing(
                    entries = results,
                    isLoading = extras?.getBoolean(DocumentsContract.EXTRA_LOADING, false) == true,
                    hasError = extras?.containsKey(DocumentsContract.EXTRA_ERROR) == true,
                )
            }
        }
}

