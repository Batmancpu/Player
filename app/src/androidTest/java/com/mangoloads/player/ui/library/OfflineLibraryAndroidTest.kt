package com.mangoloads.player.ui.library

import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.net.Uri
import androidx.room.Room
import androidx.room.withTransaction
import androidx.test.platform.app.InstrumentationRegistry
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withContext
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class OfflineLibraryAndroidTest {
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext
    private val a = Uri.parse("content://com.android.externalstorage.documents/tree/synthetic-A")
    private val b = Uri.parse("content://com.android.externalstorage.documents/tree/synthetic-B")
    private fun media(id: String) = DiscoveredLocalMedia(id, "$id.mp4", LocalMediaKind.VIDEO, "opaque-parent")
    @After fun cleanup() = runBlocking {
        OfflineLibraryIndex.forgetTree(context, a); OfflineLibraryIndex.forgetTree(context, b)
    }

    @Test fun partialOrErroredArtworkCursorDoesNotAuthoritativelyRemoveSidecar() {
        val loading = android.provider.DocumentsContract.EXTRA_LOADING
        val error = android.provider.DocumentsContract.EXTRA_ERROR
        android.database.MatrixCursor(arrayOf("id")).use { cursor ->
            cursor.addRow(arrayOf("synthetic-document"))
            requireCompleteArtworkListing(cursor)
            cursor.setExtras(android.os.Bundle().apply { putBoolean(loading, true) })
            assertThrows(IOException::class.java) { requireCompleteArtworkListing(cursor) }
            cursor.setExtras(android.os.Bundle().apply {
                putBoolean(loading, false)
                putString(error, "synthetic provider error")
            })
            assertThrows(IOException::class.java) { requireCompleteArtworkListing(cursor) }
            cursor.setExtras(android.os.Bundle().apply { putBoolean(loading, false) })
            requireCompleteArtworkListing(cursor)
        }
    }

    @Test fun unavailableRootCannotBeTreatedAsAnEmptySuccessfulScan() {
        val directory = android.provider.DocumentsContract.Document.MIME_TYPE_DIR
        android.database.MatrixCursor(arrayOf("label", "mime")).use { cursor ->
            assertThrows(IOException::class.java) { readLocalFolderRoot(cursor) }
            cursor.addRow(arrayOf("Synthetic folder", directory))
            cursor.setExtras(android.os.Bundle().apply {
                putBoolean(android.provider.DocumentsContract.EXTRA_LOADING, true)
            })
            assertThrows(IOException::class.java) { readLocalFolderRoot(cursor) }
            cursor.setExtras(android.os.Bundle().apply {
                putString(android.provider.DocumentsContract.EXTRA_ERROR, "synthetic failure")
            })
            assertThrows(IOException::class.java) { readLocalFolderRoot(cursor) }
            cursor.setExtras(android.os.Bundle())
            assertEquals("Synthetic folder", readLocalFolderRoot(cursor))
        }
        android.database.MatrixCursor(arrayOf("label", "mime")).use { cursor ->
            cursor.addRow(arrayOf("Synthetic file", "video/mp4"))
            assertThrows(IOException::class.java) { readLocalFolderRoot(cursor) }
        }
    }

    @Test(timeout = 15_000)
    fun cachedRoomLibraryIsVisibleAndSurvivesUnavailableRootRefresh() = runBlocking {
        val cached = listOf(media("cached-on-disk"))
        OfflineLibraryIndex.saveSuccessfulScan(context, a, cached)
        val releaseProvider = CompletableDeferred<Unit>()
        val session = LibrarySession(
            scope = this,
            load = { tree -> OfflineLibraryIndex.activateAndLoad(context, Uri.parse(tree)) },
            scan = {
                releaseProvider.await()
                android.database.MatrixCursor(arrayOf("label", "mime")).use(::readLocalFolderRoot)
                error("An unavailable root must not reach enumeration")
            },
            save = { tree, rows -> OfflineLibraryIndex.saveSuccessfulScan(context, Uri.parse(tree), rows) },
        )
        try {
            session.select(a.toString(), LibraryLoadScan.AUTOMATIC)
            val refreshing = withTimeout(5_000L) { session.state.first { it.isRefreshing } }
            assertEquals(cached, refreshing.media)
            assertFalse(refreshing.isScanning)
            releaseProvider.complete(Unit)
            val failed = withTimeout(5_000L) {
                session.state.first { it.refreshFailed && !it.isRefreshing }
            }
            assertFalse(failed.hasError)
            assertEquals(cached, failed.media)
            assertEquals(cached, OfflineLibraryIndex.load(context, a))
        } finally {
            session.select(null)
            releaseProvider.complete(Unit)
        }
    }

    @Test fun completeRescanReconcilesAndPersistsAcrossDatabaseReopen() = runBlocking {
        OfflineLibraryIndex.saveSuccessfulScan(context, a, listOf(media("old"), media("kept")))
        OfflineLibraryIndex.saveSuccessfulScan(context, a, listOf(media("kept"), media("new")))
        val reopened = Room.databaseBuilder(context, PlayerLibraryDatabase::class.java, "player-local-library.db").build()
        try {
            assertEquals(setOf("kept", "new"), reopened.mediaDao().forTree(a.toString()).map { it.documentId }.toSet())
            assertEquals("opaque-parent", OfflineLibraryIndex.load(context, a).first { it.documentId == "kept" }.parentDocumentId)
        } finally { reopened.close() }
        OfflineLibraryIndex.saveSuccessfulScan(context, a, emptyList())
        assertTrue(OfflineLibraryIndex.load(context, a).isEmpty())
    }

    @Test fun unchangedRowsKeepTheirWriteTokensAndChangesStayTreeScoped() = runBlocking {
        val kept = media("kept")
        val edited = media("edited")
        val removed = media("removed")
        val added = media("added")
        val original = listOf(kept, edited, removed)
        OfflineLibraryIndex.saveSuccessfulScan(context, a, original)
        OfflineLibraryIndex.saveSuccessfulScan(context, b, listOf(removed))
        val dao = PlayerLibraryDatabase.get(context).mediaDao()
        val before = dao.forTree(a.toString()).associateBy { it.documentId }
        val otherTree = dao.forTree(b.toString())

        OfflineLibraryIndex.saveSuccessfulScan(context, a, original.reversed())
        assertEquals(before, dao.forTree(a.toString()).associateBy { it.documentId })

        val renamed = edited.copy(displayName = "Renamed.mp4", parentDocumentId = "other-parent")
        val projection = OfflineLibraryIndex.saveSuccessfulScan(context, a, listOf(renamed, kept, added))
        val after = dao.forTree(a.toString()).associateBy { it.documentId }
        assertEquals(setOf(added, kept, renamed), projection.toSet())
        assertEquals(setOf("added", "kept", "edited"), after.keys)
        assertEquals(before.getValue("kept"), after.getValue("kept"))
        assertFalse(before.getValue("edited").scanToken == after.getValue("edited").scanToken)
        assertEquals(otherTree, dao.forTree(b.toString()))
    }

    @Test fun duplicateIdentityCannotPartiallyReplaceTheCachedSnapshot() = runBlocking {
        val original = media("original")
        OfflineLibraryIndex.saveSuccessfulScan(context, a, listOf(original))
        OfflineLibraryIndex.hideVideos(context, a, listOf(original.documentId))
        assertThrows(IllegalArgumentException::class.java) {
            runBlocking {
                val duplicate = media("duplicate")
                OfflineLibraryIndex.saveSuccessfulScan(context, a, listOf(duplicate, duplicate.copy(displayName = "different.mp4")))
            }
        }
        assertEquals(listOf(original), OfflineLibraryIndex.loadHidden(context, a))
        assertTrue(OfflineLibraryIndex.load(context, a).isEmpty())
    }

    @Test fun activationRetiresOnlyOtherTreeAndNeverMixesLibraries() = runBlocking {
        OfflineLibraryIndex.saveSuccessfulScan(context, a, listOf(media("A")))
        OfflineLibraryIndex.saveSuccessfulScan(context, b, listOf(media("B")))

        assertEquals(listOf(media("B")), OfflineLibraryIndex.activateAndLoad(context, b))
        assertTrue(OfflineLibraryIndex.load(context, a).isEmpty())
    }

    @Test fun incompleteScanPreservesIndexedAndHiddenRows() = runBlocking {
        val original = listOf(media("original"), media("hidden-original"))
        OfflineLibraryIndex.saveSuccessfulScan(context, a, original)
        OfflineLibraryIndex.hideVideos(context, a, listOf("hidden-original"))
        val scanner = MediaTreeScanner(
            listChildren = { TreeListing(emptyList(), isLoading = true) },
            isWithinSelectedTree = { _, _ -> true },
        )
        assertThrows(IOException::class.java) {
            runBlocking { OfflineLibraryIndex.saveSuccessfulScan(context, a, scanner.scan("root")) }
        }
        assertEquals(listOf(media("original")), OfflineLibraryIndex.load(context, a))
        assertEquals(listOf(media("hidden-original")), OfflineLibraryIndex.loadHidden(context, a))
    }

    @Test fun cancelledRoomTransactionRollsBackDeletion() = runBlocking {
        val original = listOf(media("original"))
        OfflineLibraryIndex.saveSuccessfulScan(context, a, original)
        assertThrows(CancellationException::class.java) {
            runBlocking {
                val db = PlayerLibraryDatabase.get(context)
                db.withTransaction {
                    db.mediaDao().removeTree(a.toString())
                    throw CancellationException("synthetic cancellation")
                }
            }
        }
        assertEquals(original, OfflineLibraryIndex.load(context, a))
    }

    @Test(timeout = 30_000) fun thousandItemReconciliationIsSafeToCallFromMain() = runBlocking {
        val expected = (1..1000).map { media("synthetic-$it") }
        val loaded = withContext(Dispatchers.Main) {
            OfflineLibraryIndex.saveSuccessfulScan(context, a, expected)
            OfflineLibraryIndex.activateAndLoad(context, a)
        }
        assertEquals(expected.map { it.documentId }.toSet(), loaded.map { it.documentId }.toSet())
        withContext(Dispatchers.Main) {
            OfflineLibraryIndex.hideVideos(context, a, expected.map { it.documentId })
            assertTrue("A title hide never exceeds SQLite's bind limit", OfflineLibraryIndex.load(context, a).isEmpty())
            assertEquals(expected.size, OfflineLibraryIndex.loadHidden(context, a).size)
            OfflineLibraryIndex.restoreVideos(context, a, expected.map { it.documentId })
        }
        assertEquals(expected.size, OfflineLibraryIndex.load(context, a).size)
        val remaining = expected.take(100)
        val rescanned = withContext(Dispatchers.Main) {
            OfflineLibraryIndex.saveSuccessfulScan(context, a, remaining)
            OfflineLibraryIndex.load(context, a)
        }
        assertEquals(remaining.map { it.documentId }.toSet(), rescanned.map { it.documentId }.toSet())
    }

    @Test fun listingLookupMatchesYearAndKeepsSidecarPriority() = runBlocking {
        val title = LocalTitle("synthetic", "North Star", 2020, false, emptyList())
        val requests = mutableListOf<String>()
        try {
            assertTrue(lookupListing(context, a.toString(), title) { url ->
                requests.add(url)
                if (url.contains("/catalog/")) org.json.JSONObject(
                    """{"metas":[{"name":"North Star","releaseInfo":"1998","id":"tt1","type":"movie"},{"name":"North Star","releaseInfo":"2020","id":"tt2","type":"movie","imdb_id":"tt2"}]}"""
                ) else org.json.JSONObject("""{"meta":{"id":"tt2","type":"movie","description":"A voyage","genres":["Drama"]}}""")
            })
            assertEquals(listOf(
                "https://v3-cinemeta.strem.io/catalog/movie/top/search=North%20Star.json",
                "https://v3-cinemeta.strem.io/meta/movie/tt2.json",
            ), requests)
            val alternatives = findListings(title, "North") { url ->
                assertTrue(url.endsWith("/search=North.json"))
                org.json.JSONObject(
                    """{"metas":[{"name":"North Star","releaseInfo":"1998","id":"tt1","type":"movie"},{"name":"The North Star","releaseInfo":"2020","id":"tt2","type":"movie"},{"name":"Malformed","id":"other","type":"movie"},{"name":"Wrong scope","id":"tt3","type":"series"},{"name":"Conflicting identity","id":"tt4","type":"movie","imdb_id":"tt5"},{"name":"Missing standard identity","imdb_id":"tt6","type":"movie"},{"name":"Missing scope","id":"tt7"}]}"""
                )
            }
            assertEquals(listOf("tt2", "tt1"), alternatives.map(ListingMatch::id))
            assertEquals("tt1", automaticMatch(title.copy(year = 1998), alternatives)?.id)
            assertEquals(null, automaticMatch(title, alternatives))
            assertEquals("tt1", automaticMatch(title.copy(year = null), alternatives)?.id)
            saveListing(context, a.toString(), title, alternatives.last()) { url ->
                assertTrue(url.endsWith("/tt1.json"))
                org.json.JSONObject("""{"meta":{"id":"tt1","type":"movie","description":"The 1998 listing"}}""")
            }
            val sidecar = Uri.parse("content://synthetic/poster.jpg")
            val frame = Uri.parse("file:///synthetic/frame.jpg")
            val poster = "https://images.metahub.space/poster/small/tt2/img"
            assertEquals(sidecar, catalogueArtwork(sidecar, poster))
            assertEquals(poster, catalogueArtwork(frame, poster))
            assertEquals(frame, catalogueArtwork(frame, null))
        } finally {
            clearSyntheticListingPreferences(a.toString())
        }
    }

    @Test fun ambiguousSameNameLookupDoesNotFetchDetailsOrReplaceExistingMatch() = runBlocking {
        val tree = "synthetic-ambiguous-listing:" + java.util.UUID.randomUUID()
        val title = LocalTitle("file:ambiguous-match", "Éclipse", null, false, emptyList())
        val match = ListingMatch("tt11", title.title, "2021", "")
        val prefs = syntheticListingPreferences(tree)
        try {
            saveListing(context, tree, title, match) {
                org.json.JSONObject("""{"meta":{"id":"tt11","type":"movie","description":"Existing manual details"}}""")
            }
            val before = prefs.all.toMap()
            var requests = 0
            assertFalse(lookupListing(context, tree, title) { url ->
                requests++
                assertTrue("The ambiguity must stop before any detail fetch", url.contains("/catalog/movie/"))
                org.json.JSONObject(
                    """{"metas":[{"name":"Eclipse","releaseInfo":"1998","id":"tt12","type":"movie"},{"name":"Éclipse","releaseInfo":"2020","id":"tt13","type":"movie"}]}"""
                )
            })
            assertEquals(1, requests)
            assertEquals(before, prefs.all)
        } finally {
            clearSyntheticListingPreferences(tree)
        }
    }

    @Test fun savesEpisodeArtworkCastAndTrailerFromTheMatchedShow() = runBlocking {
        val tree = a.toString()
        val title = LocalTitle("series:synthetic", "North Star", 2020, true, emptyList())
        try {
            saveListing(context, tree, title, ListingMatch("tt0000002", "North Star", "2020", "")) {
                assertTrue(it.endsWith("/meta/series/tt0000002.json"))
                org.json.JSONObject(
                    """{"meta":{"id":"tt0000002","type":"series","cast":["A. Actor"],"trailerStreams":[{"ytId":"xEQP4VVuyrY"}],"videos":[
                        {"id":"tt0000002:1:2","season":1,"episode":2,"name":"Voyage","thumbnail":"https://episodes.metahub.space/tt0000002/1/2/w780.jpg"},
                        {"id":"tt0000002:2:1","season":2,"number":1,"name":"Home","thumbnail":"https://invalid.example/unsafe.jpg"}
                    ]}}"""
                )
            }
            val preferences = context.getSharedPreferences(
                "cinemeta_" + LocalVideoArtworkCache.treeCachePrefix(tree), android.content.Context.MODE_PRIVATE,
            )
            val saved = readListing(org.json.JSONObject(checkNotNull(preferences.getString(title.key, null))))
            assertEquals(listOf("A. Actor"), saved.cast)
            assertEquals("xEQP4VVuyrY", saved.trailerId)
            assertEquals(
                listOf(EpisodeListing(1, 2, "Voyage", "https://episodes.metahub.space/tt0000002/1/2/w780.jpg", factVideoId = "tt0000002:1:2"),
                    EpisodeListing(2, 1, "Home", "", factVideoId = "tt0000002:2:1")),
                saved.episodes,
            )
        } finally {
            clearSyntheticListingPreferences(tree)
        }
    }

    @Test fun manualMatchSurvivesValidAutomaticResultAndIndexedRescan() = runBlocking {
        val tree = "synthetic-manual-guard:" + java.util.UUID.randomUUID()
        val treeUri = Uri.parse(tree)
        val prefs = syntheticListingPreferences(tree)
        val file = DiscoveredLocalMedia("owner-doc", "Owned.Film.2020.mp4", LocalMediaKind.VIDEO)
        val title = LocalCatalogue.build(listOf(file)).single()
        fun result(id: String) = org.json.JSONObject()
            .put("meta", org.json.JSONObject().put("id", id).put("type", "movie").put("description", "Fixture $id"))
        try {
            saveListing(context, tree, title, ListingMatch("tt1234567", "Owned Film", "2020", "")) { result("tt1234567") }
            val original = checkNotNull(prefs.getString(title.key, null))
            assertTrue(readListing(org.json.JSONObject(original)).manualMatchLocked)
            saveListing(context, tree, title, ListingMatch("tt7654321", "Owned Film", "2020", ""),
                automatic = true, replacingCached = original) { result("tt7654321") }
            assertEquals("Even an exact CAS snapshot must not authorize automation to replace an owner match",
                original, prefs.getString(title.key, null))
            val indexed = OfflineLibraryIndex.saveSuccessfulScan(context, treeUri, listOf(file))
            val reopened = Room.databaseBuilder(context, PlayerLibraryDatabase::class.java, "player-local-library.db").build()
            try {
                assertEquals(listOf(file.documentId), reopened.mediaDao().forTree(tree).map { it.documentId })
            } finally { reopened.close() }
            enrichCatalogue(context, tree, LocalCatalogue.build(indexed)) { error("Locked title must not fetch replacements") }
            assertEquals(original, prefs.getString(title.key, null))
            assertFalse(lookupListing(context, tree, title, requireCurrentSelection = true) {
                error("Without a readable selection no manual lookup should start")
            })
        } finally {
            clearSyntheticListingPreferences(tree)
            OfflineLibraryIndex.forgetTree(context, treeUri)
        }
    }

    @Test fun manualResetRequiresTheExactRowAndKeptNonTargetMetadata() = runBlocking {
        val tree = "synthetic-manual-reset:" + java.util.UUID.randomUUID()
        val target = LocalTitle("file:reset-target", "Owned fixture", 2020, false, emptyList())
        val other = LocalTitle("file:reset-peer", "Other fixture", 2020, false, emptyList())
        val prefs = syntheticListingPreferences(tree)
        val original = """{"manual":true,"id":"tt1234567","summary":"Original owned match"}"""
        val newer = """{"manual":true,"id":"tt1234567","summary":"Different saved row, same ID"}"""
        val auto = """{"manual":false,"id":"tt7654321","summary":"Never reset a generated row"}"""
        val sidecar = """{"summary":"Keep local sidecar"}"""
        try {
            prefs.edit().putString(target.key, original).putString(other.key, auto)
                .putString("local-sidecar:${target.key}", sidecar)
                .putLong("attempt:${target.key}", 99L).putLong("attempt:${other.key}", 104L).commit()
            val stale = ManualMatchResetTarget(tree, target.key, original)
            assertTrue(readListing(org.json.JSONObject(original)).manualMatchLocked)
            assertFalse(readListing(org.json.JSONObject(auto)).manualMatchLocked)
            assertFalse(resetManualMatch(context, tree, target, stale)) // no active readable synthetic tree
            prefs.edit().putString(target.key, newer).commit()
            val before = prefs.all.toMap()
            assertFalse(removeExactManualMatch(prefs, stale))
            assertFalse(removeExactManualMatch(prefs, ManualMatchResetTarget(tree, other.key, auto)))
            assertEquals(before, prefs.all)
            assertTrue(removeExactManualMatch(prefs, ManualMatchResetTarget(tree, target.key, newer)))
            assertEquals(before - setOf(target.key, "attempt:${target.key}"), prefs.all)
            assertFalse(removeExactManualMatch(prefs, stale))
        } finally {
            clearSyntheticListingPreferences(tree)
        }
    }

    @Test fun cannotSaveArtworkForAnUnprovenEpisodeOrAmbiguousSlot() = runBlocking {
        val tree = "synthetic-episode-artwork:" + java.util.UUID.randomUUID()
        val title = LocalTitle("series:episode-art-fixture", "North Star", 2020, true, emptyList())
        val prefs = syntheticListingPreferences(tree)
        val exact = "https://episodes.metahub.space/tt0000002/1/2/w780.jpg"
        fun episode(id: String?, season: Any = 1, number: Int = 2, url: String = exact) =
            org.json.JSONObject().put("season", season).put("episode", number).put("name", "Kept fixture name")
                .put("thumbnail", url).apply { id?.let { put("id", it) } }
        try {
            for ((videos, accepts) in listOf(
                listOf(episode("tt0000002:1:2")) to true,
                listOf(episode(null)) to false,
                listOf(episode("tt0000007:1:2")) to false,
                listOf(episode("tt0000002:1:3")) to false,
                listOf(episode("tt0000002:1:2", season = "1")) to false,
                listOf(episode("tt0000002:1:2").put("number", 3)) to false,
                listOf(episode("tt0000002:1:2", url = "https://episodes.metahub.space:8443/w780.jpg")) to false,
                listOf(episode("tt0000002:1:2"), episode("tt0000007:1:2")) to false,
            )) {
                saveListing(context, tree, title, ListingMatch("tt0000002", title.title, "2020", "")) {
                    org.json.JSONObject().put("meta", org.json.JSONObject().put("id", "tt0000002").put("type", "series")
                        .put("videos", org.json.JSONArray(videos)))
                }
                val saved = readListing(org.json.JSONObject(checkNotNull(prefs.getString(title.key, null))))
                assertEquals(videos.size, saved.episodes.size)
                assertTrue(saved.episodes.all { it.name == "Kept fixture name" })
                assertEquals(if (accepts) listOf(exact) else emptyList<String>(),
                    saved.episodes.map { it.image }.filter(String::isNotBlank))
            }
        } finally {
            clearSyntheticListingPreferences(tree)
        }
    }

    @Test fun partialRefreshKeepsOnlyThePreviouslyProvenArtworkForTheSameEpisode() = runBlocking {
        val tree = "synthetic-episode-artwork-retention:" + java.util.UUID.randomUUID()
        val title = LocalTitle("series:episode-art-retention", "North Star", 2020, true, emptyList())
        val prefs = syntheticListingPreferences(tree)
        val exact = "https://episodes.metahub.space/tt0000002/1/2/w780.jpg"
        fun episode(id: String, number: Int = 2) = org.json.JSONObject()
            .put("id", id).put("season", 1).put("episode", number).put("name", "Fixture episode")
        suspend fun refresh(parent: String, video: org.json.JSONObject) {
            saveListing(context, tree, title, ListingMatch(parent, title.title, "2020", ""),
                automatic = true, replacingCached = prefs.getString(title.key, null)) {
                org.json.JSONObject().put("meta", org.json.JSONObject().put("id", parent).put("type", "series")
                    .put("videos", org.json.JSONArray().put(video)))
            }
        }
        fun saved() = org.json.JSONObject(checkNotNull(prefs.getString(title.key, null)))
        fun image() = readListing(saved()).episodes.single().image
        try {
            refresh("tt0000002", episode("tt0000002:1:2").put("thumbnail", exact))
            assertEquals(exact, image())
            refresh("tt0000002", episode("tt0000002:1:2"))
            assertEquals(exact, image())
            refresh("tt0000002", episode("tt0000002:1:2").put("thumbnail", ""))
            assertEquals("", image())
            refresh("tt0000002", episode("tt0000002:1:2").put("thumbnail", exact))
            refresh("tt0000002", episode("tt0000002:1:3", 3))
            assertEquals("", image())
            refresh("tt0000002", episode("tt0000002:1:2").put("thumbnail", exact))
            refresh("tt0000007", episode("tt0000007:1:2"))
            assertEquals("", image())
            refresh("tt0000002", episode("tt0000002:1:2").put("thumbnail", exact))
            val legacy = saved().apply { getJSONArray("episodes").getJSONObject(0).remove("episodeArtworkVideoIdV1") }
            assertTrue(prefs.edit().putString(title.key, legacy.toString()).commit())
            refresh("tt0000002", episode("tt0000002:1:2"))
            assertEquals("", image())
        } finally {
            clearSyntheticListingPreferences(tree)
        }
    }

    @Test fun mismatchedCatalogueIdentityCannotReplaceGeneratedOrManualMetadata() = runBlocking {
        val tree = "synthetic-catalogue-identity:" + java.util.UUID.randomUUID()
        val title = LocalTitle("file:identity-fixture", "North Star", 2020, false, emptyList())
        val match = ListingMatch("tt102", title.title, "2020", "")
        val prefs = syntheticListingPreferences(tree)
        fun response(meta: String) = org.json.JSONObject("""{"meta":$meta}""")
        try {
            for (existingManual in listOf(false, true)) {
                clearSyntheticListingPreferences(tree)
                saveListing(context, tree, title, match, automatic = !existingManual) {
                    response("""{"id":"tt102","type":"movie","description":"Verified existing metadata"}""")
                }
                assertTrue(prefs.contains(title.key))
                val before = prefs.all.toMap()
                for (wrong in listOf(
                    """{"type":"movie","description":"No public ID"}""",
                    """{"id":"tt104","imdb_id":"tt102","type":"movie"}""",
                    """{"id":"tt102","imdb_id":"tt104","type":"movie"}""",
                    """{"id":"tt102","type":"series"}""",
                    """{"id":"tt102"}""",
                )) {
                    for (automatic in listOf(false, true)) {
                        assertTrue(runCatching {
                            saveListing(context, tree, title, match, automatic = automatic,
                                replacingCached = prefs.getString(title.key, null)) { response(wrong) }
                        }.exceptionOrNull() is org.json.JSONException)
                        assertEquals(before, prefs.all)
                    }
                }
            }
        } finally {
            clearSyntheticListingPreferences(tree)
        }
    }

    @Test fun legacyArtworkDoesNotProveIdentityOrTriggerAProviderLookup() = runBlocking {
        val tree = "synthetic-art-is-not-identity:" + java.util.UUID.randomUUID()
        val file = DiscoveredLocalMedia("legacy-movie", "Northern.Lights.2021.mp4", LocalMediaKind.VIDEO)
        val title = LocalCatalogue.build(listOf(file)).single()
        val prefs = syntheticListingPreferences(tree)
        try {
            val legacy = """{"version":2,"poster":"https://images.metahub.space/poster/medium/tt1234567/img","summary":"Keep visible legacy details"}"""
            assertTrue(prefs.edit().putString(title.key, legacy).commit())
            val before = prefs.all.toMap()
            enrichCatalogue(context, tree, listOf(title)) {
                error("Do not treat a poster URL as a provider identifier")
            }
            assertEquals(before, prefs.all)
            assertEquals("Keep visible legacy details", readListing(org.json.JSONObject(legacy)).summary)

            val explicit = org.json.JSONObject(legacy).put("id", "tt7654321").put("manual", false)
            assertTrue(prefs.edit().putString(title.key, explicit.toString()).commit())
            val requests = mutableListOf<String>()
            enrichCatalogue(context, tree, listOf(title)) { url ->
                requests.add(url)
                assertTrue("Only the saved public ID can be refreshed", url.endsWith("/meta/movie/tt7654321.json"))
                org.json.JSONObject("""{"meta":{"id":"tt7654321","type":"movie","description":"Confirmed refreshed details"}}""")
            }
            assertEquals(1, requests.size)
            val saved = readListing(org.json.JSONObject(checkNotNull(prefs.getString(title.key, null))))
            assertEquals("tt7654321", saved.id)
            assertEquals("Confirmed refreshed details", saved.summary)
            // The legacy poster belongs to a different public ID and must never be displayed.
            assertEquals("", saved.poster)
            val matching = org.json.JSONObject(legacy).put("id", "tt1234567")
            assertEquals(matching.getString("poster"), readListing(matching).poster)
            assertEquals("", readListing(org.json.JSONObject(legacy)).poster)
        } finally {
            clearSyntheticListingPreferences(tree)
        }
    }

    @Test fun explicitRefreshRevalidatesLockedIdentityWithoutOverwritingNewSelection() = runBlocking {
        val tree = "synthetic-refresh:" + java.util.UUID.randomUUID()
        val title = LocalCatalogue.build(listOf(
            DiscoveredLocalMedia("refresh-movie", "Northern.Lights.2021.mp4", LocalMediaKind.VIDEO),
        )).single()
        val prefs = syntheticListingPreferences(tree)
        try {
            val original = org.json.JSONObject("""{"version":3,"id":"tt1234567","manual":true,"creditsSource":"tvmaze","credits":[]}""")
            assertTrue(prefs.edit().putString(title.key, original.toString()).commit())
            enrichCatalogue(context, tree, listOf(title)) { error("Automatic scan must keep the locked match") }
            var calls = 0
            enrichCatalogue(context, tree, listOf(title), revalidate = true) { url ->
                calls++
                assertTrue(url.endsWith("/meta/movie/tt1234567.json"))
                org.json.JSONObject("""{"meta":{"id":"tt1234567","type":"movie","description":"Updated"}}""")
            }
            val refreshed = org.json.JSONObject(checkNotNull(prefs.getString(title.key, null)))
            assertEquals(1, calls)
            assertTrue(refreshed.getBoolean("manual"))
            assertEquals("Updated", refreshed.getString("summary"))
            assertEquals("tvmaze", refreshed.getString("creditsSource"))
            val replacement = """{"version":3,"id":"tt7654321","manual":true}"""
            enrichCatalogue(context, tree, listOf(title), revalidate = true) {
                assertTrue(prefs.edit().putString(title.key, replacement).commit())
                org.json.JSONObject("""{"meta":{"id":"tt1234567","type":"movie","description":"Stale"}}""")
            }
            assertEquals(replacement, prefs.getString(title.key, null))
        } finally { clearSyntheticListingPreferences(tree) }
    }

    private fun syntheticListingPreferences(tree: String) = context.getSharedPreferences(
        "cinemeta_" + LocalVideoArtworkCache.treeCachePrefix(tree), android.content.Context.MODE_PRIVATE,
    )

    private fun clearSyntheticListingPreferences(tree: String) {
        check(syntheticListingPreferences(tree).edit().clear().commit())
    }

    @Test fun nfoRevisionUsesOnlyKnownScopedBytesAndSkipsAnUnchangedRead() {
        val valid = requireNotNull(nfoRevision("tree", "parent", "document", 12L, 35L))
        assertFalse(valid == nfoRevision("other", "parent", "document", 12L, 35L))
        assertFalse(valid == nfoRevision("tree", "other", "document", 12L, 35L))
        assertFalse(valid == nfoRevision("tree", "parent", "other", 12L, 35L))
        assertFalse(valid == nfoRevision("tree", "parent", "document", 13L, 35L))
        val changed = requireNotNull(nfoRevision("tree", "parent", "document", 12L, 36L))
        assertFalse(valid == changed)
        assertEquals(null, nfoRevision("tree", "parent", "document", null, 35L))
        assertEquals(null, nfoRevision("tree", "parent", "document", 12L, 0L))
        var opens = 0
        val read = { opens++; org.json.JSONObject().put("summary", "Local fixture") }
        assertTrue(readNfoRevision(valid, null, read) is NfoLookup.Parsed)
        assertEquals(NfoLookup.Unchanged, readNfoRevision(valid, valid, read))
        assertEquals(1, opens)
        assertTrue(readNfoRevision(changed, valid, read) is NfoLookup.Parsed)
        val unknown = readNfoRevision(null, null, read) as NfoLookup.Parsed
        assertEquals(null, unknown.revision)
        assertEquals(3, opens)
        assertThrows(IOException::class.java) { readNfoRevision(changed, valid) { null } }
    }

    @Test(timeout = 15_000)
    fun pendingAutomaticLookupCannotRepopulateAfterACacheClear() = runBlocking {
        val tree = a.toString()
        val title = LocalTitle("file:epoch-test", "Synthetic title", null, false, emptyList())
        val match = ListingMatch("tt101", title.title, "", "")
        val started = CompletableDeferred<Unit>()
        val release = java.util.concurrent.CountDownLatch(1)
        val response = """{"meta":{"id":"tt101","type":"movie","imdb_id":"tt101","description":"Synthetic result"}}"""
        val prefs = syntheticListingPreferences(tree)
        clearSyntheticListingPreferences(tree)
        val pending = async {
            saveListing(context, tree, title, match, automatic = true) {
                started.complete(Unit)
                check(release.await(5L, java.util.concurrent.TimeUnit.SECONDS))
                org.json.JSONObject(response)
            }
        }
        try {
            withTimeout(5_000L) { started.await() }
            clearGeneratedTitleListings(context, tree)
            release.countDown()
            pending.await()
            assertFalse(prefs.contains(title.key))

            saveListing(context, tree, title, match, automatic = true) { org.json.JSONObject(response) }
            assertTrue(prefs.contains(title.key))
        } finally {
            release.countDown()
            pending.cancel()
            clearSyntheticListingPreferences(tree)
        }
    }

    @Test(timeout = 15_000)
    fun generatedMetadataBudgetTrimsOlderPayloadsButIncludesNoManualOrLegacyData() = runBlocking {
        val tree = "synthetic-budget:" + java.util.UUID.randomUUID()
        val prefs = syntheticListingPreferences(tree)
        val generated = """{"manual":false,"summary":"synthetic"}"""
        val manual = """{"manual":true,"summary":"owner choice"}"""
        val legacy = """{"summary":"unclassified older choice"}"""
        try {
            val editor = prefs.edit().putString("file:manual", manual).putString("file:legacy", legacy)
            repeat(520) { index ->
                editor.putString("file:" + index.toString().padStart(3, '0'), generated)
            }
            assertTrue(editor.commit())
            val usage = generatedTitleMetadataUsage(context, tree)
            assertEquals(GeneratedCacheUsage(512, 512L * generated.toByteArray(Charsets.UTF_8).size), usage)
            assertFalse(prefs.contains("file:000"))
            assertTrue(prefs.contains("file:519"))
            assertEquals(manual, prefs.getString("file:manual", null))
            assertEquals(legacy, prefs.getString("file:legacy", null))
        } finally {
            clearGeneratedTitleListings(context, tree)
            clearSyntheticListingPreferences(tree)
        }
    }

    @Test fun metadataCacheCleanupPreservesManualAndLegacyRowsAndOtherTrees() = runBlocking {
        val tree = a.toString()
        val secondTree = b.toString()
        val first = syntheticListingPreferences(tree)
        val second = syntheticListingPreferences(secondTree)
        val manual = org.json.JSONObject().put("manual", true).put("id", "tt101").toString()
        val automatic = org.json.JSONObject().put("manual", false).put("id", "tt102").toString()
        val legacy = org.json.JSONObject().put("id", "tt103").toString()
        try {
            assertTrue(first.edit().clear()
                .putString("file:manual", manual)
                .putString("series:manual", manual)
                .putString("file:generated", automatic)
                .putString("series:generated", automatic)
                .putString("file:legacy", legacy)
                .putString("file:unrecognized", "{")
                .putString("other:unknown", automatic)
                .putString("local-sidecar:file:generated", "{}")
                .putLong("attempt:file:generated", 7L)
                .putLong("attempt:cinemeta-backoff", 8L)
                .putLong("series-credits:series:manual:tt101", 9L)
                .commit())
            assertTrue(second.edit().clear().putString("file:generated", automatic).commit())

            clearGeneratedTitleListings(context, tree)
            assertEquals(
                mapOf(
                    "file:manual" to manual, "series:manual" to manual, "file:legacy" to legacy,
                    "file:unrecognized" to "{", "other:unknown" to automatic,
                ),
                first.all,
            )
            assertEquals(automatic, second.getString("file:generated", null))
        } finally {
            clearSyntheticListingPreferences(tree)
            clearSyntheticListingPreferences(secondTree)
        }
    }

    @Test fun mergedManifestRetainsReadOnlyPrivacyAndTitleLookupPermission() {
        @Suppress("DEPRECATION")
        val info = context.packageManager.getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS)
        val permissions = info.requestedPermissions.orEmpty().toSet()
        val required = setOf(
            android.Manifest.permission.INTERNET,
            android.Manifest.permission.MODIFY_AUDIO_SETTINGS,
            android.Manifest.permission.ACCESS_NETWORK_STATE,
        )
        val receiver = context.packageName + ".DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"
        assertEquals("Unexpected or missing merged manifest permissions", required, permissions - receiver)
        val volumePermission = context.packageManager.getPermissionInfo("android.permission.MODIFY_AUDIO_SETTINGS", 0)
        assertEquals(android.content.pm.PermissionInfo.PROTECTION_NORMAL, volumePermission.protection)
        assertFalse(context.applicationInfo.flags and ApplicationInfo.FLAG_ALLOW_BACKUP != 0)
    }

    @Test fun hiddenMovieAndSeriesStayHiddenAcrossRescanAndRestoreWithoutChangingIndexRows() = runBlocking {
        val movie = media("movie")
        val episodeOne = media("episode-1").copy(displayName = "North.Star.S01E01.mkv")
        val episodeTwo = media("episode-2").copy(displayName = "North.Star.S01E02.mkv")
        val subtitle = DiscoveredLocalMedia("caption", "North.Star.S01E01.srt", LocalMediaKind.SUBTITLE)
        val initial = listOf(movie, episodeOne, episodeTwo, subtitle)
        OfflineLibraryIndex.saveSuccessfulScan(context, a, initial)

        OfflineLibraryIndex.hideVideos(context, a, listOf(movie.documentId, episodeOne.documentId, episodeTwo.documentId))
        assertEquals(listOf(subtitle.documentId), OfflineLibraryIndex.load(context, a).map { it.documentId })
        assertEquals(setOf(movie.documentId, episodeOne.documentId, episodeTwo.documentId),
            OfflineLibraryIndex.loadHidden(context, a).map { it.documentId }.toSet())

        val projection = OfflineLibraryIndex.saveSuccessfulScan(context, a, initial.reversed())
        assertEquals(listOf(subtitle), projection)
        assertEquals(projection, OfflineLibraryIndex.load(context, a))
        assertEquals("Hidden state survives successful scans", setOf(movie.documentId, episodeOne.documentId, episodeTwo.documentId),
            OfflineLibraryIndex.loadHidden(context, a).map { it.documentId }.toSet())
        assertEquals("Hide never deletes the source index rows", 3,
            PlayerLibraryDatabase.get(context).mediaDao().forTree(a.toString()).count { it.mediaKind == LocalMediaKind.VIDEO.name })

        OfflineLibraryIndex.restoreVideos(context, a, listOf(episodeOne.documentId, episodeTwo.documentId))
        val restored = OfflineLibraryIndex.load(context, a).map { it.documentId }.toSet()
        assertTrue(restored.containsAll(listOf(episodeOne.documentId, episodeTwo.documentId, subtitle.documentId)))
        assertFalse(restored.contains(movie.documentId))
    }

    @Test fun hidingRejectsUnknownOrNonVideoIDsAtomically() = runBlocking {
        OfflineLibraryIndex.saveSuccessfulScan(context, a, listOf(media("movie"),
            DiscoveredLocalMedia("caption", "captions.srt", LocalMediaKind.SUBTITLE)))
        assertThrows(IllegalArgumentException::class.java) {
            runBlocking { OfflineLibraryIndex.hideVideos(context, a, listOf("movie", "caption")) }
        }
        assertThrows(IllegalArgumentException::class.java) {
            runBlocking { OfflineLibraryIndex.hideVideos(context, a, listOf("outside-selected-tree")) }
        }
        assertTrue(OfflineLibraryIndex.loadHidden(context, a).isEmpty())
        assertEquals(listOf("caption", "movie"), OfflineLibraryIndex.load(context, a).map { it.documentId }.sorted())
    }

    @Test fun completeScanRetainsMissingHidePreferencesButResetsReclassifiedIDs() = runBlocking {
        OfflineLibraryIndex.saveSuccessfulScan(context, a, listOf(media("gone"), media("changed")))
        OfflineLibraryIndex.hideVideos(context, a, listOf("gone", "changed"))
        OfflineLibraryIndex.saveSuccessfulScan(context, a, listOf(
            DiscoveredLocalMedia("changed", "changed.srt", LocalMediaKind.SUBTITLE),
        ))
        assertTrue(OfflineLibraryIndex.loadHidden(context, a).isEmpty())
        assertEquals(listOf("changed"), OfflineLibraryIndex.load(context, a).map { it.documentId })

        val returned = OfflineLibraryIndex.saveSuccessfulScan(context, a, listOf(media("gone"), media("changed")))
        assertEquals(listOf("changed"), returned.map { it.documentId })
        assertEquals(listOf("gone"), OfflineLibraryIndex.loadHidden(context, a).map { it.documentId })
    }

    @Test fun equalTitlesKeepAStableVisibleOrderAcrossProviderReordering() = runBlocking {
        val aFirst = media("a").copy(displayName = "Same Film.mp4")
        val zLast = media("z").copy(displayName = "Same Film.mp4")
        assertEquals(listOf(aFirst, zLast), OfflineLibraryIndex.saveSuccessfulScan(context, a, listOf(zLast, aFirst)))
        assertEquals(listOf(aFirst, zLast), OfflineLibraryIndex.saveSuccessfulScan(context, a, listOf(aFirst, zLast)))
        assertEquals(listOf(aFirst, zLast), OfflineLibraryIndex.load(context, a))
    }

    @Test fun hiddenRowsAreTreeScopedAndForgottenWithTheirSelectedTree() = runBlocking {
        OfflineLibraryIndex.saveSuccessfulScan(context, a, listOf(media("same-id")))
        OfflineLibraryIndex.saveSuccessfulScan(context, b, listOf(media("same-id")))
        OfflineLibraryIndex.hideVideos(context, a, listOf("same-id"))
        assertEquals(listOf("same-id"), OfflineLibraryIndex.load(context, b).map { it.documentId })
        assertTrue(OfflineLibraryIndex.loadHidden(context, b).isEmpty())

        OfflineLibraryIndex.activateAndLoad(context, b)
        assertTrue(OfflineLibraryIndex.loadHidden(context, a).isEmpty())
        assertTrue(OfflineLibraryIndex.loadHidden(context, b).isEmpty())

        OfflineLibraryIndex.hideVideos(context, b, listOf("same-id"))
        OfflineLibraryIndex.forgetTree(context, b)
        assertTrue(OfflineLibraryIndex.loadHidden(context, b).isEmpty())
    }
}
