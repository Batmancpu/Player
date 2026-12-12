package com.mangoloads.player.ui.library

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import android.net.Uri
import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Exercises real historical Room snapshots through the production v7 migration chain. */
class LibraryDatabaseMigrationAndroidTest {
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private val context get() = instrumentation.targetContext
    private val migrations = arrayOf(
        PlayerLibraryDatabase.MIGRATION_1_2,
        PlayerLibraryDatabase.MIGRATION_2_3,
        PlayerLibraryDatabase.MIGRATION_3_4,
        PlayerLibraryDatabase.MIGRATION_4_5,
        PlayerLibraryDatabase.MIGRATION_5_6,
        PlayerLibraryDatabase.MIGRATION_6_7,
    )

    @Test
    fun v1LibrarySurvivesAllMigrationsAndLegacyProviderTablesAreAbsent() = runBlocking {
        verifyUpgrade(1, "player-library-v1-to-v7-test.db", "")
    }

    @Test
    fun v4UpgradeDropsOnlyProviderTablesAndKeepsSelectedMedia() = runBlocking {
        verifyUpgrade(4, "player-library-v4-to-v7-test.db", "synthetic-parent")
    }

    @Test
    fun v5UpgradeAddsOnlyPlayerOwnedHiddenState() = runBlocking {
        verifyUpgrade(5, "player-library-v5-to-v7-test.db", "synthetic-parent")
    }

    @Test
    fun v6UpgradePreservesHiddenMediaAndLeavesUnobservedRevisionUnknown() = runBlocking {
        verifyUpgrade(6, "player-library-v6-to-v7-test.db", "synthetic-parent")
    }

    @Test
    fun revisionOnlyChangeUpdatesOneRowAndKeepsUnknownDistinctFromZero() = runBlocking {
        val tree = Uri.parse("content://com.android.externalstorage.documents/tree/synthetic-v7-revisions")
        val changed = DiscoveredLocalMedia(
            "revised", "Revised.mp4", LocalMediaKind.VIDEO, "synthetic-parent",
            sizeBytes = 0L, modifiedAtEpochMs = 1_000L,
        )
        val stable = DiscoveredLocalMedia("stable", "Stable.mp4", LocalMediaKind.VIDEO, "synthetic-parent")
        OfflineLibraryIndex.forgetTree(context, tree)
        try {
            OfflineLibraryIndex.saveSuccessfulScan(context, tree, listOf(changed, stable))
            assertEquals(setOf(changed, stable), OfflineLibraryIndex.load(context, tree).toSet())
            val dao = PlayerLibraryDatabase.get(context).mediaDao()
            val before = dao.forTree(tree.toString()).associateBy { it.documentId }

            val next = changed.copy(sizeBytes = null, modifiedAtEpochMs = 1_001L)
            assertEquals(
                setOf(next, stable),
                OfflineLibraryIndex.saveSuccessfulScan(context, tree, listOf(stable, next)).toSet(),
            )
            val after = dao.forTree(tree.toString()).associateBy { it.documentId }
            assertEquals(before.getValue("stable"), after.getValue("stable"))
            assertFalse(before.getValue("revised").scanToken == after.getValue("revised").scanToken)
            assertEquals(setOf(next, stable), OfflineLibraryIndex.load(context, tree).toSet())
        } finally {
            OfflineLibraryIndex.forgetTree(context, tree)
        }
    }

    private suspend fun verifyUpgrade(version: Int, databaseName: String, expectedParentId: String) {
        context.deleteDatabase(databaseName)
        val file = context.getDatabasePath(databaseName)
        file.parentFile?.mkdirs()
        try {
            createDatabaseFromSchema(file, version)
            val upgraded = Room.databaseBuilder(context, PlayerLibraryDatabase::class.java, databaseName)
                .addMigrations(*migrations)
                .build()
            try {
                val media = upgraded.mediaDao().forTree("synthetic-tree").single()
                assertEquals("movie-1", media.documentId)
                assertEquals("Example Movie", media.title)
                assertEquals(expectedParentId, media.parentDocumentId)
                assertNull(media.sizeBytes)
                assertNull(media.modifiedAtEpochMs)
                assertEquals("scan-v$version", media.scanToken)
                assertEquals(7, upgraded.openHelper.writableDatabase.version)
                if (version == 6) {
                    assertEquals(listOf(media), upgraded.mediaDao().hiddenForTree("synthetic-tree"))
                    assertTrue(upgraded.mediaDao().visibleForTree("synthetic-tree").isEmpty())
                }

                val tables = mutableSetOf<String>()
                upgraded.openHelper.writableDatabase.query(
                    "SELECT name FROM sqlite_master WHERE type = 'table'",
                ).use { cursor ->
                    while (cursor.moveToNext()) tables += cursor.getString(0)
                }
                assertTrue(tables.contains("indexed_media"))
                assertTrue("v6 adds reversible app-owned visibility preferences", tables.contains("hidden_media"))
                assertFalse("Obsolete provider match data is removed", tables.contains("manual_tmdb_matches"))
                assertFalse("Obsolete provider cache data is removed", tables.contains("cached_tmdb_metadata"))
            } finally {
                upgraded.close()
            }
        } finally {
            context.deleteDatabase(databaseName)
        }
    }

    private fun createDatabaseFromSchema(file: File, version: Int) {
        val schema = instrumentation.context.assets
            .open("com.mangoloads.player.ui.library.PlayerLibraryDatabase/$version.json")
            .bufferedReader().use { JSONObject(it.readText()).getJSONObject("database") }
        assertEquals(version, schema.getInt("version"))
        val old = SQLiteDatabase.openOrCreateDatabase(file.absolutePath, null)
        try {
            val entities = schema.getJSONArray("entities")
            for (index in 0 until entities.length()) {
                val entity = entities.getJSONObject(index)
                val table = entity.getString("tableName")
                old.execSQL(entity.getString("createSql").replace("\${TABLE_NAME}", table))
            }
            val setupQueries = schema.getJSONArray("setupQueries")
            for (index in 0 until setupQueries.length()) old.execSQL(setupQueries.getString(index))
            insertIndexedMedia(old, version)
            if (version == 4) insertLegacyProviderRows(old)
            if (version == 6) old.execSQL(
                "INSERT INTO hidden_media (treeUri, documentId) VALUES ('synthetic-tree', 'movie-1')",
            )
            old.version = version
        } finally {
            old.close()
        }
    }

    private fun insertIndexedMedia(database: SQLiteDatabase, version: Int) {
        val values = ContentValues().apply {
            put("treeUri", "synthetic-tree")
            put("documentId", "movie-1")
            put("displayName", "Example Movie.mkv")
            put("mediaKind", "VIDEO")
            put("parsedKind", "MOVIE")
            put("title", "Example Movie")
            put("year", 2020)
            putNull("season")
            putNull("episode")
            put("scanToken", "scan-v$version")
            if (version >= 4) put("parentDocumentId", "synthetic-parent")
        }
        assertTrue(database.insertOrThrow("indexed_media", null, values) >= 0L)
    }

    private fun insertLegacyProviderRows(database: SQLiteDatabase) {
        database.execSQL(
            "INSERT INTO manual_tmdb_matches " +
                "(treeUri, documentId, tmdbId, mediaType, confirmedAtEpochMs) " +
                "VALUES ('synthetic-tree', 'movie-1', 42, 'MOVIE', 1000)",
        )
        database.execSQL(
            "INSERT INTO cached_tmdb_metadata " +
                "(tmdbId, mediaType, title, year, overview, posterPath, backdropPath, cachedAtEpochMs) " +
                "VALUES (42, 'MOVIE', 'Old provider title', 2020, 'Synthetic obsolete cache', '/poster.jpg', NULL, 1000)",
        )
    }
}
