package com.mangoloads.player.ui.library

import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.database.Cursor
import android.net.Uri
import android.provider.DocumentsContract
import com.mangoloads.player.R
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal class AndroidFolderAccessStore(context: Context) : FolderAccessStore {
    private val app = context.applicationContext
    private val resolver = app.contentResolver
    private val preferences = app.getSharedPreferences("player_library_preferences", Context.MODE_PRIVATE)

    override fun isSupported(tree: String): Boolean = runCatching {
        val uri = Uri.parse(tree)
        uri.scheme == "content" && uri.authority == "com.android.externalstorage.documents" &&
            DocumentsContract.isTreeUri(uri) && DocumentsContract.getTreeDocumentId(uri).isNotBlank()
    }.getOrDefault(false)

    /** A captured scope must still be the app's selected readable tree. Never reacquire grants. */
    suspend fun isReadableSelection(tree: String): Boolean =
        isSupported(tree) && selected() == tree && grants().any { it.tree == tree && it.read }

    override suspend fun selected(): String? = withContext(Dispatchers.IO) {
        preferences.getString(TREE_KEY, null)
    }

    override suspend fun clearSelected() = withContext(Dispatchers.IO) {
        if (!preferences.edit().remove(TREE_KEY).remove(LABEL_KEY).commit()) {
            throw IOException("Local folder selection could not be cleared")
        }
    }

    override suspend fun savedLabel(tree: String): String = withContext(Dispatchers.IO) {
        val stored = if (preferences.getString(TREE_KEY, null) == tree) {
            preferences.getString(LABEL_KEY, null)?.takeIf(String::isNotBlank)
        } else null
        stored ?: app.getString(R.string.folder_setup_fallback_name)
    }

    override suspend fun saveSelected(tree: String, label: String) = withContext(Dispatchers.IO) {
        if (!preferences.edit().putString(TREE_KEY, tree).putString(LABEL_KEY, label).commit()) {
            throw IOException("Local folder selection could not be saved")
        }
    }

    override suspend fun grants(): List<FolderGrant> = withContext(Dispatchers.IO) {
        resolver.persistedUriPermissions.map { FolderGrant(it.uri.toString(), it.isReadPermission, it.isWritePermission) }
    }

    override suspend fun takeRead(tree: String) = withContext(Dispatchers.IO) {
        resolver.takePersistableUriPermission(Uri.parse(tree), Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }

    override suspend fun release(tree: String, read: Boolean, write: Boolean) = withContext(Dispatchers.IO) {
        val flags = (if (read) Intent.FLAG_GRANT_READ_URI_PERMISSION else 0) or
            (if (write) Intent.FLAG_GRANT_WRITE_URI_PERMISSION else 0)
        resolver.releasePersistableUriPermission(Uri.parse(tree), flags)
    }

    override suspend fun probe(tree: String): String = withContext(Dispatchers.IO) {
        if (!isSupported(tree)) throw UnsupportedFolderException()
        val uri = Uri.parse(tree)
        val root = DocumentsContract.buildDocumentUriUsingTree(uri, DocumentsContract.getTreeDocumentId(uri))
        resolver.requireReadableFolderRoot(root) ?: app.getString(R.string.folder_setup_fallback_name)
    }

    private companion object {
        const val TREE_KEY = "selected_local_tree_uri"
        const val LABEL_KEY = "selected_local_tree_label"
    }
}

/** Caller must already scope this document URI to the selected readable local tree. */
internal suspend fun ContentResolver.requireReadableFolderRoot(root: Uri): String? {
    val columns = arrayOf(DocumentsContract.Document.COLUMN_DISPLAY_NAME, DocumentsContract.Document.COLUMN_MIME_TYPE)
    return readSafCursor(root, columns) { cursor, checkActive ->
        checkActive()
        readLocalFolderRoot(cursor)
    }
}

internal fun readLocalFolderRoot(cursor: Cursor): String? {
    if (!cursor.moveToFirst() || cursor.getString(1) != DocumentsContract.Document.MIME_TYPE_DIR ||
        cursor.extras.getBoolean(DocumentsContract.EXTRA_LOADING, false) ||
        cursor.extras.containsKey(DocumentsContract.EXTRA_ERROR)
    ) throw IOException("Local folder is unavailable")
    return cursor.getString(0)?.takeIf(String::isNotBlank)
}
