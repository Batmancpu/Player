package com.mangoloads.player.ui.library

import android.content.Context
import android.net.Uri
import androidx.room.Dao
import androidx.room.Database
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.room.withTransaction
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

/** Folder tree ID and provider document ID form the stable local identity. */
@Entity(tableName = "indexed_media", primaryKeys = ["treeUri", "documentId"])
internal data class IndexedMedia(
    val treeUri: String,
    val documentId: String,
    val displayName: String,
    val mediaKind: String,
    val parsedKind: String,
    val title: String,
    val year: Int?,
    val season: Int?,
    val episode: Int?,
    val scanToken: String,
    @ColumnInfo(defaultValue = "''") val parentDocumentId: String = "",
    val sizeBytes: Long? = null,
    val modifiedAtEpochMs: Long? = null,
)

/** Player-owned visibility preference scoped to the one selected SAF tree. */
@Entity(tableName = "hidden_media", primaryKeys = ["treeUri", "documentId"])
internal data class HiddenMedia(
    val treeUri: String,
    val documentId: String,
)

@Dao
internal interface IndexedMediaDao {
    @Query("SELECT * FROM indexed_media WHERE treeUri = :tree ORDER BY title, season, episode")
    suspend fun forTree(tree: String): List<IndexedMedia>

    @Query("""
        SELECT media.* FROM indexed_media AS media
        WHERE media.treeUri = :tree
          AND NOT EXISTS (
              SELECT 1 FROM hidden_media AS hidden
              WHERE hidden.treeUri = media.treeUri AND hidden.documentId = media.documentId
          )
        ORDER BY media.title, media.season, media.episode, media.documentId
    """)
    suspend fun visibleForTree(tree: String): List<IndexedMedia>

    @Query("""
        SELECT EXISTS (
            SELECT 1 FROM indexed_media AS media
            WHERE media.treeUri = :tree AND media.documentId = :id AND media.mediaKind = 'VIDEO'
              AND NOT EXISTS (
                  SELECT 1 FROM hidden_media AS hidden
                  WHERE hidden.treeUri = media.treeUri AND hidden.documentId = media.documentId
              )
        )
    """)
    suspend fun isVisibleVideo(tree: String, id: String): Boolean

    @Query("""
        SELECT media.* FROM indexed_media AS media
        INNER JOIN hidden_media AS hidden
          ON hidden.treeUri = media.treeUri AND hidden.documentId = media.documentId
        WHERE media.treeUri = :tree AND media.mediaKind = 'VIDEO'
        ORDER BY media.title, media.season, media.episode, media.documentId
    """)
    suspend fun hiddenForTree(tree: String): List<IndexedMedia>

    @Query("SELECT documentId FROM indexed_media WHERE treeUri = :tree AND mediaKind = 'VIDEO' AND documentId IN (:ids)")
    suspend fun videoIds(tree: String, ids: List<String>): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(items: List<IndexedMedia>)

    @Query("DELETE FROM indexed_media WHERE treeUri = :tree AND documentId IN (:ids)")
    suspend fun removeIndexedDocuments(tree: String, ids: List<String>)

    @Query("DELETE FROM indexed_media WHERE treeUri = :tree")
    suspend fun removeTree(tree: String)

    @Query("DELETE FROM indexed_media WHERE treeUri != :selectedTree")
    suspend fun removeOtherTrees(selectedTree: String)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun hide(items: List<HiddenMedia>)

    @Query("DELETE FROM hidden_media WHERE treeUri = :tree AND documentId IN (:ids)")
    suspend fun restore(tree: String, ids: List<String>)

    // Absence is not a request to unhide a temporarily unavailable video.
    @Query("""
        DELETE FROM hidden_media WHERE treeUri = :tree AND EXISTS (
            SELECT 1 FROM indexed_media AS media
            WHERE media.treeUri = hidden_media.treeUri AND media.documentId = hidden_media.documentId
              AND media.mediaKind != 'VIDEO'
              AND media.mediaKind != 'TRAILER'
        )
    """)
    suspend fun removeReclassifiedHiddenVideos(tree: String)

    @Query("DELETE FROM hidden_media WHERE treeUri = :tree")
    suspend fun removeHiddenTree(tree: String)

    @Query("DELETE FROM hidden_media WHERE treeUri != :selectedTree")
    suspend fun removeOtherHiddenTrees(selectedTree: String)
}

@Database(entities = [IndexedMedia::class, HiddenMedia::class], version = 7, exportSchema = true)
internal abstract class PlayerLibraryDatabase : RoomDatabase() {
    abstract fun mediaDao(): IndexedMediaDao

    companion object {
        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS manual_tmdb_matches (" +
                        "treeUri TEXT NOT NULL, documentId TEXT NOT NULL, tmdbId INTEGER NOT NULL, " +
                        "mediaType TEXT NOT NULL, confirmedAtEpochMs INTEGER NOT NULL, " +
                        "PRIMARY KEY(treeUri, documentId))",
                )
            }
        }

        val MIGRATION_2_3: Migration = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS cached_tmdb_metadata (" +
                        "tmdbId INTEGER NOT NULL, mediaType TEXT NOT NULL, title TEXT NOT NULL, year INTEGER, " +
                        "overview TEXT NOT NULL, posterPath TEXT, backdropPath TEXT, cachedAtEpochMs INTEGER NOT NULL, " +
                        "PRIMARY KEY(tmdbId, mediaType))",
                )
            }
        }

        val MIGRATION_3_4: Migration = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE indexed_media ADD COLUMN parentDocumentId TEXT NOT NULL DEFAULT ''")
            }
        }

        val MIGRATION_4_5: Migration = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("DROP TABLE IF EXISTS manual_tmdb_matches")
                db.execSQL("DROP TABLE IF EXISTS cached_tmdb_metadata")
            }
        }

        val MIGRATION_5_6: Migration = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS hidden_media (" +
                        "treeUri TEXT NOT NULL, documentId TEXT NOT NULL, " +
                        "PRIMARY KEY(treeUri, documentId))",
                )
            }
        }

        val MIGRATION_6_7: Migration = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE indexed_media ADD COLUMN sizeBytes INTEGER")
                db.execSQL("ALTER TABLE indexed_media ADD COLUMN modifiedAtEpochMs INTEGER")
            }
        }

        @Volatile private var instance: PlayerLibraryDatabase? = null

        fun get(context: Context): PlayerLibraryDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    PlayerLibraryDatabase::class.java,
                    "player-local-library.db",
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7).build().also { instance = it }
            }
    }
}

/**
 * Only a fully completed scan is eligible for reconciliation. Failed/cancelled
 * SAF enumeration never reaches saveSuccessfulScan, so existing rows remain.
 * The upsert, missing index-row removal, and visible projection are atomic and
 * read-only to the media source. Hidden preferences survive temporary absence.
 */
internal object OfflineLibraryIndex {
    /** Serialized by LibrarySession after obsolete work has unwound. */
    suspend fun activateAndLoad(context: Context, treeUri: Uri): List<DiscoveredLocalMedia> =
        withContext(Dispatchers.IO) {
            val db = PlayerLibraryDatabase.get(context)
            db.withTransaction {
                db.mediaDao().removeOtherTrees(treeUri.toString())
                db.mediaDao().removeOtherHiddenTrees(treeUri.toString())
                toDiscovered(db.mediaDao().visibleForTree(treeUri.toString()))
            }
        }

    suspend fun load(context: Context, treeUri: Uri): List<DiscoveredLocalMedia> =
        withContext(Dispatchers.IO) {
            toDiscovered(PlayerLibraryDatabase.get(context).mediaDao().visibleForTree(treeUri.toString()))
        }

    suspend fun isVisibleVideo(context: Context, treeUri: Uri, documentId: String): Boolean =
        withContext(Dispatchers.IO) {
            PlayerLibraryDatabase.get(context).mediaDao().isVisibleVideo(treeUri.toString(), documentId)
        }

    suspend fun loadHidden(context: Context, treeUri: Uri): List<DiscoveredLocalMedia> =
        withContext(Dispatchers.IO) {
            toDiscovered(PlayerLibraryDatabase.get(context).mediaDao().hiddenForTree(treeUri.toString()))
        }

    /** Hide only indexed video identities; a bad or stale ID cannot partially hide a title. */
    suspend fun hideVideos(context: Context, treeUri: Uri, documentIds: List<String>): List<DiscoveredLocalMedia> =
        withContext(Dispatchers.IO) {
            val ids = documentIds.distinct()
            require(ids.isNotEmpty()) { "At least one video is required" }
            val db = PlayerLibraryDatabase.get(context)
            val tree = treeUri.toString()
            val visible = db.withTransaction {
                val valid = ids.chunked(SQLITE_SAFE_ID_CHUNK).flatMap { db.mediaDao().videoIds(tree, it) }.toSet()
                require(valid == ids.toSet()) { "Only indexed videos from the selected tree can be hidden" }
                ids.chunked(SQLITE_SAFE_ID_CHUNK).forEach { chunk ->
                    db.mediaDao().hide(chunk.map { HiddenMedia(tree, it) })
                }
                db.mediaDao().visibleForTree(tree)
            }
            toDiscovered(visible)
        }

    /** Restore only this title's IDs; missing source documents are harmless no-ops. */
    suspend fun restoreVideos(context: Context, treeUri: Uri, documentIds: List<String>): List<DiscoveredLocalMedia> =
        withContext(Dispatchers.IO) {
            val tree = treeUri.toString()
            val db = PlayerLibraryDatabase.get(context)
            val visible = db.withTransaction {
                documentIds.distinct().chunked(SQLITE_SAFE_ID_CHUNK).forEach { chunk ->
                    if (chunk.isNotEmpty()) db.mediaDao().restore(tree, chunk)
                }
                db.mediaDao().visibleForTree(tree)
            }
            toDiscovered(visible)
        }

    private suspend fun toDiscovered(records: List<IndexedMedia>): List<DiscoveredLocalMedia> {
        val workContext = currentCoroutineContext()
        return records.mapNotNull {
            workContext.ensureActive()
            val kind = runCatching { LocalMediaKind.valueOf(it.mediaKind) }.getOrNull() ?: return@mapNotNull null
            DiscoveredLocalMedia(
                documentId = it.documentId,
                displayName = it.displayName,
                kind = kind,
                parentDocumentId = it.parentDocumentId,
                sizeBytes = it.sizeBytes,
                modifiedAtEpochMs = it.modifiedAtEpochMs,
            )
        }
    }

    suspend fun saveSuccessfulScan(
        context: Context,
        treeUri: Uri,
        discovered: List<DiscoveredLocalMedia>,
    ): List<DiscoveredLocalMedia> = withContext(Dispatchers.IO) {
        val workContext = currentCoroutineContext()
        val token = UUID.randomUUID().toString()
        val root = treeUri.toString()
        val seen = HashSet<String>()
        val records = discovered.map { media ->
            workContext.ensureActive()
            require(media.documentId.isNotBlank() && seen.add(media.documentId)) {
                "Scan contained a blank or duplicate document identity"
            }
            val parsed = if (media.kind == LocalMediaKind.VIDEO) {
                MediaNameParser.parse(media.displayName)
            } else {
                ParsedMediaName.Unrecognized(media.displayName)
            }
            IndexedMedia(
                treeUri = root,
                documentId = media.documentId,
                displayName = media.displayName,
                mediaKind = media.kind.name,
                parsedKind = when (parsed) {
                    is ParsedMediaName.Movie -> "MOVIE"
                    is ParsedMediaName.Episode -> "EPISODE"
                    is ParsedMediaName.Unrecognized -> "UNKNOWN"
                },
                title = when (parsed) {
                    is ParsedMediaName.Movie -> parsed.title
                    is ParsedMediaName.Episode -> parsed.series
                    is ParsedMediaName.Unrecognized -> media.displayName
                },
                year = (parsed as? ParsedMediaName.Movie)?.year,
                season = (parsed as? ParsedMediaName.Episode)?.season,
                episode = (parsed as? ParsedMediaName.Episode)?.episode,
                scanToken = token,
                parentDocumentId = media.parentDocumentId,
                sizeBytes = media.sizeBytes,
                modifiedAtEpochMs = media.modifiedAtEpochMs,
            )
        }
        val db = PlayerLibraryDatabase.get(context)
        db.withTransaction {
            val dao = db.mediaDao()
            val previousById = HashMap<String, IndexedMedia>()
            for (stored in dao.forTree(root)) {
                workContext.ensureActive()
                previousById[stored.documentId] = stored
            }
            val changed = records.filter { next ->
                workContext.ensureActive()
                val previous = previousById.remove(next.documentId)
                // scanToken describes the last write; it is not part of media identity.
                previous == null || previous != next.copy(scanToken = previous.scanToken)
            }
            if (changed.isNotEmpty()) {
                dao.upsert(changed)
                dao.removeReclassifiedHiddenVideos(root)
            }
            previousById.keys.chunked(SQLITE_SAFE_ID_CHUNK).forEach { ids ->
                workContext.ensureActive()
                dao.removeIndexedDocuments(root, ids)
            }
            toDiscovered(dao.visibleForTree(root))
        }
    }

    suspend fun forgetTree(context: Context, treeUri: Uri): Unit = withContext(Dispatchers.IO) {
        val db = PlayerLibraryDatabase.get(context)
        db.withTransaction {
            db.mediaDao().removeTree(treeUri.toString())
            db.mediaDao().removeHiddenTree(treeUri.toString())
        }
    }

    private const val SQLITE_SAFE_ID_CHUNK = 400
}


