package com.mangoloads.player.ui.library

import com.mangoloads.player.io.readBoundedUtf8
import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import com.mangoloads.player.ui.player.WatchEditionIdentity
import org.json.JSONArray
import org.json.JSONObject
import java.net.URL
import java.io.IOException
import java.util.WeakHashMap
import javax.net.ssl.HttpsURLConnection

private const val MAX_CINEMETA_RESPONSE_BYTES = 8 * 1024 * 1024
private const val EpisodeArtworkProof = "episodeArtworkVideoIdV1"

internal data class EpisodeListing(
    val season: Int, val number: Int, val name: String, val image: String,
    val synopsis: String? = null, val durationMinutes: Int? = null, val factVideoId: String? = null,
)

internal data class StoreListing(
    val poster: String,
    val backdrop: String,
    val summary: String,
    val genre: String,
    val cast: List<String>,
    val episodes: List<EpisodeListing>,
    val trailerId: String?,
    val logo: String,
    val credits: List<TitleCredit>,
    val released: String,
    val studio: String,
    val rating: String,
    val runtime: String,
    val countries: String,
    val tvMazeCredits: Boolean,
    val wikidataCredits: Boolean,
    val id: String,
    val manualMatchLocked: Boolean,
    val audienceScore: AudienceScore? = null,
)

private val TrailerId = Regex("[A-Za-z0-9_-]{11}")

internal fun readListing(row: JSONObject): StoreListing {
    val cast = row.optJSONArray("cast")
    val episodes = row.optJSONArray("episodes")
    return StoreListing(
        poster = boundCatalogueArtwork(row.optString("poster"), row.optString("id")).orEmpty(),
        backdrop = boundCatalogueArtwork(row.optString("backdrop"), row.optString("id")).orEmpty(),
        summary = row.optString("summary"),
        genre = row.optString("genre"),
        cast = if (cast == null) emptyList() else (0 until cast.length()).mapNotNull { i ->
            cast.optString(i).trim().takeIf { it.isNotBlank() }
        },
        episodes = if (episodes == null) emptyList() else (0 until episodes.length()).mapNotNull { i ->
            val episode = episodes.optJSONObject(i) ?: return@mapNotNull null
            val season = episode.optInt("season")
            val number = episode.optInt("number")
            val expectedId = "${row.optString("id")}:$season:$number"
            val verifiedImage = if (episode.optString(EpisodeArtworkProof) == expectedId) {
                validatedEpisodeThumbnail(episode.optString("image").takeUnless { it == "null" })
            } else ""
            EpisodeListing(season, number, episode.optString("name").takeUnless { it == "null" }.orEmpty(), verifiedImage,
                episode.optString("synopsis").takeIf { episode.optString("factsVideoId") == expectedId && it.isNotBlank() && it != "null" },
                episode.optInt("durationMinutes").takeIf { episode.optString("factsVideoId") == expectedId && it in 1..1440 },
                episode.optString("factsVideoId").takeIf { it.isNotBlank() && it != "null" })
        },
        trailerId = row.optString("trailerId").takeIf(TrailerId::matches),
        logo = boundCatalogueArtwork(row.optString("logo"), row.optString("id"), logo = true).orEmpty(),
        released = row.optString("released"),
        studio = row.optString("studio"),
        rating = row.optString("mpaa"),
        runtime = row.optString("runtime"),
        countries = row.optString("countries"),
        tvMazeCredits = row.optString("creditsSource") == "tvmaze" &&
            row.optJSONArray("credits")?.length()?.let { it > 0 } == true,
        wikidataCredits = row.optString("creditsSource") == "wikidata" && (row.optJSONArray("credits")?.length() ?: 0) > 0,
        id = row.optString("id"),
        audienceScore = localAudienceScore(row.optString("id"), row.optString("localImdbScore")),
        manualMatchLocked = row.opt("manual") == true && ListingId.matches(row.optString("id")),
        credits = buildList {
            val rows = row.optJSONArray("credits")
            for (index in 0 until (rows?.length() ?: 0)) {
                val credit = rows?.optJSONObject(index) ?: continue
                add(TitleCredit(credit.optString("name"), credit.optString("role"), credit.optString("portrait"),
                    credit.optString("portraitCredit"), credit.optString("portraitPage")))
            }
            val richerCast = filter { it.role !in setOf("Director", "Writer") }.map { searchWords(it.name) }.toSet()
            for (index in 0 until (cast?.length() ?: 0)) {
                val name = cast?.optString(index).orEmpty()
                if (name.isNotBlank() && searchWords(name) !in richerCast) add(TitleCredit(name, "", ""))
            }
            val knownJobs = map { searchWords(it.name) to it.role }.toSet()
            for ((key, job) in listOf("director" to "Director", "writer" to "Writer")) {
                val names = row.optJSONArray(key) ?: continue
                for (index in 0 until names.length()) {
                    val name = names.optString(index)
                    if (name.isNotBlank() && (searchWords(name) to job) !in knownJobs) add(TitleCredit(name, job, ""))
                }
            }
        }.distinct(),
    )
}

private fun preferences(context: Context, tree: String) =
    context.getSharedPreferences("cinemeta_" + LocalVideoArtworkCache.treeCachePrefix(tree), Context.MODE_PRIVATE)

/** Export only the still-selected scope; the backup gets no private key or library address. */
internal suspend fun readSelectedManualMatchSuggestions(
    context: Context,
    tree: String,
): List<com.mangoloads.player.data.backup.PortableManualMatch> = withContext(Dispatchers.IO) {
    val access = AndroidFolderAccessStore(context)
    if (!access.isReadableSelection(tree)) throw IOException("Selected library is no longer readable")
    val coroutine = currentCoroutineContext()
    val matches = projectConfirmedManualMatches(preferences(context, tree).all) { coroutine.ensureActive() }
    if (!access.isReadableSelection(tree)) throw IOException("Selected library changed while assembling the backup")
    matches
}

/** In-memory fence for generated writes that were already in flight on a cache clear. */
private val initialCacheEpoch = Any()
private val cacheEpochs = WeakHashMap<SharedPreferences, Any>()

private fun generatedCacheEpoch(prefs: SharedPreferences): Any = synchronized(cacheEpochs) {
    cacheEpochs[prefs] ?: initialCacheEpoch
}

// Call with prefs held, so a clear and a generated write are one serialized decision.
private fun invalidateGeneratedCacheEpoch(prefs: SharedPreferences) = synchronized(cacheEpochs) {
    cacheEpochs[prefs] = Any()
}

private inline fun withCurrentGeneratedCache(
    prefs: SharedPreferences,
    epoch: Any,
    write: () -> Unit,
): Boolean = synchronized(prefs) {
    if (generatedCacheEpoch(prefs) !== epoch) return@synchronized false
    write()
    true
}

private const val GENERATED_AGE_PREFIX = "attempt:generated-stored:"
private val metadataBudgets = WeakHashMap<SharedPreferences, GeneratedMetadataBudget>()

// Only called while holding this store's prefs monitor. Seed legacy generated
// payloads once; per-title writes then update the cache ledger without reparsing it.
private fun metadataBudget(prefs: SharedPreferences): GeneratedMetadataBudget {
    synchronized(metadataBudgets) { metadataBudgets[prefs] }?.let { return it }
    val state = GeneratedMetadataBudget()
    val snapshot = prefs.all
    snapshot.forEach { (key, value) ->
        if (value is String && isGeneratedMetadataPayload(key, value)) {
            val writtenAt = snapshot[GENERATED_AGE_PREFIX + key] as? Long ?: 0L
            state.restore(key, metadataBytes(value), writtenAt)
        }
    }
    pruneGeneratedPayloads(prefs, state)
    synchronized(metadataBudgets) { metadataBudgets[prefs] = state }
    return state
}

private fun metadataBytes(value: String): Long =
    if (value.length.toLong() > GeneratedMetadataBudget.MAX_RECORD_BYTES) GeneratedMetadataBudget.MAX_RECORD_BYTES + 1L
    else value.toByteArray(Charsets.UTF_8).size.toLong()

private fun SharedPreferences.Editor.removeGeneratedPayload(key: String) {
    remove(key).remove(GENERATED_AGE_PREFIX + key)
}

private fun putGeneratedPayload(
    prefs: SharedPreferences,
    editor: SharedPreferences.Editor,
    key: String,
    value: String?,
) {
    val state = metadataBudget(prefs)
    if (value == null) {
        state.remove(key)
        editor.removeGeneratedPayload(key)
        return
    }
    val now = System.currentTimeMillis()
    val evicted = state.admit(key, metadataBytes(value), now) ?: return
    evicted.forEach(editor::removeGeneratedPayload)
    editor.putString(key, value).putLong(GENERATED_AGE_PREFIX + key, now)
}

/** The count and UTF-8 bytes of generated payload strings only. */
internal suspend fun generatedTitleMetadataUsage(context: Context, tree: String): GeneratedCacheUsage =
    withContext(Dispatchers.IO) {
        val prefs = preferences(context, tree)
        synchronized(prefs) {
            val state = metadataBudget(prefs)
            pruneGeneratedPayloads(prefs, state)
            state.usage()
        }
    }

/** Copy diagnostics must never initialize or prune the generated cache ledger. */
internal suspend fun observeGeneratedTitleMetadataUsage(context: Context, tree: String): GeneratedCacheUsage? =
    withContext(Dispatchers.IO) {
        val current = currentCoroutineContext()
        val rows = preferences(context, tree).all
        if (rows.size > 8_192) return@withContext null
        var records = 0
        var total = 0L
        for ((key, value) in rows) {
            current.ensureActive()
            if (value !is String || !(isTitleKey(key) || key.startsWith("local-sidecar:"))) continue
            if (value.length.toLong() > GeneratedMetadataBudget.MAX_RECORD_BYTES) return@withContext null
            if (!isGeneratedMetadataPayload(key, value)) continue
            val size = metadataBytes(value)
            if (size > GeneratedMetadataBudget.MAX_RECORD_BYTES) return@withContext null
            records++
            total += size
        }
        GeneratedCacheUsage(records, total)
    }

private fun pruneGeneratedPayloads(prefs: SharedPreferences, state: GeneratedMetadataBudget) {
    val evicted = state.trim()
    if (evicted.isEmpty()) return
    val editor = prefs.edit()
    evicted.forEach(editor::removeGeneratedPayload)
    editor.apply()
}

private const val ArchiveEditionBinding = "watchArchiveEdition"
private const val ArchiveSeriesProof = "watchSeriesProofV1"

private fun JSONObject.strictEpisodeNumber(key: String): Int? {
    val n = opt(key) as? Number ?: return null
    val value = n.toInt()
    return value.takeIf { n.toDouble() == it.toDouble() }
}

private suspend fun verifiedMovieWatchEdition(context: Context, tree: String, title: LocalTitle): WatchEditionIdentity? =
    withTimeoutOrNull(1_000L) {
        val media = title.files.singleOrNull()?.takeUnless { title.isSeries } ?: return@withTimeoutOrNull null
        val revision = VerifiedLocalVideoRevision.read(context, Uri.parse(tree), media.documentId)
            ?: return@withTimeoutOrNull null
        WatchEditionIdentity.fromVerifiedDocument(
            revision.tree, revision.documentId, revision.sizeBytes, revision.modifiedAtMs,
        )
    }

/** No network or migration guess: only an explicitly bound, still-current movie cache row. */
internal data class BoundReplayMovie(val media: RevisionBoundMovieWatchMetadata, val facts: ReplayCatalogueFacts?)
internal data class BoundReplayEpisode(val match: WatchPublicMatch, val facts: ReplayCatalogueFacts?)

internal suspend fun readRevisionBoundMovieWatchMetadata(
    context: Context, tree: String, title: LocalTitle, edition: WatchEditionIdentity,
): RevisionBoundMovieWatchMetadata? = readBoundReplayMovie(context, tree, title, edition)?.media

internal suspend fun readBoundReplayMovie(
    context: Context, tree: String, title: LocalTitle, edition: WatchEditionIdentity,
): BoundReplayMovie? = withContext(Dispatchers.IO) {
    if (title.isSeries || title.files.size != 1) return@withContext null
    val raw = preferences(context, tree).getString(title.key, null) ?: return@withContext null
    if (raw.length > 256 * 1_024) return@withContext null
    val row = runCatching { JSONObject(raw) }.getOrNull() ?: return@withContext null
    val match = revisionBoundMovieWatchMetadata(
        edition, row.optString(ArchiveEditionBinding), row.optString("id"), row.opt("manual") as? Boolean,
        row.optString("poster"), row.optString("backdrop"), row.optString("logo"),
    ) ?: return@withContext null
    BoundReplayMovie(match, replayFactsFromProvenRow(row))
}

/** Never call with a search candidate, local sidecar or unverified catalogue response. */
internal fun replayFactsFromProvenRow(row: JSONObject): ReplayCatalogueFacts? {
    val year = (row.opt("released") as? String)?.let { value ->
        if (ReplayReleaseDate.matches(value)) value.take(4).toIntOrNull() else null
    } ?: row.strictEpisodeNumber("watchSeriesYear")
    val minutes = (row.opt("runtime") as? String)?.trim()?.let(ReplayRuntime::matchEntire)
        ?.groupValues?.get(1)?.toLongOrNull()
    fun names(field: String): List<String> {
        val values = row.optJSONArray(field) ?: return emptyList()
        return (0 until minOf(values.length(), 24)).mapNotNull { values.opt(it) as? String }
    }
    val credits = row.optJSONArray("credits")
    val vettedPeople = if (row.opt("creditsSource") in listOf("tvmaze", "wikidata") && credits != null)
        (0 until minOf(credits.length(), 32)).mapNotNull { credits.optJSONObject(it) } else emptyList()
    fun roles(vararg roles: String): List<String> = vettedPeople.mapNotNull { entry ->
        val role = (entry.opt("role") as? String)?.lowercase(java.util.Locale.ROOT)
        if (role != null && role in roles) entry.opt("name") as? String else null
    }
    return ReplayCatalogueFacts.fromVerifiedCatalogue(
        title = row.opt("replayTitle") as? String,
        releaseYear = year,
        runtimeMs = minutes?.times(60_000L),
        originalLanguage = row.opt("replayOriginalLanguage") as? String,
        genres = (row.opt("genre") as? String)?.takeIf { it.length <= 640 }?.split(" · ", limit = 16).orEmpty(),
        actors = names("cast") + roles("actor", "actress", "cast"),
        directors = names("director") + roles("director", "directed by"),
    )
}

private val ReplayReleaseDate = Regex("[0-9]{4}(?:-[0-9]{2}-[0-9]{2})?")
private val ReplayRuntime = Regex("([1-9][0-9]{0,2})[ ]*(?:min|mins|minute|minutes)", RegexOption.IGNORE_CASE)

/**
 * Browse-only grouping from explicit movie matches already recorded against exact SAF revisions.
 * Ignore cached automatic suggestions and previously unbound rows, and do not query providers
 * or open each document while projecting a completed catalogue.
 */
internal suspend fun loadConfirmedMovieEditionGroups(
    context: Context,
    tree: String,
    titles: List<LocalTitle>,
): List<ConfirmedEditionGroup> = withContext(Dispatchers.IO) {
    val access = AndroidFolderAccessStore(context)
    if (!access.isReadableSelection(tree)) return@withContext emptyList()
    val prefs = preferences(context, tree)
    val work = currentCoroutineContext()
    val rows = prefs.all
    val evidence = buildMap {
        for (title in titles) {
            work.ensureActive()
            if (title.isSeries) continue
            val file = title.files.singleOrNull() ?: continue
            val raw = rows[title.key] as? String ?: continue
            if (raw.length > 256 * 1024) continue
            val row = runCatching { JSONObject(raw) }.getOrNull() ?: continue
            if (row.opt("manual") != true) continue
            val revision = indexedWatchEdition(tree, file) ?: continue
            if (row.opt(ArchiveEditionBinding) != revision.cacheBindingToken()) continue
            val publicId = WatchPublicIdentity.fromMatch(row.optString("id"), false) ?: continue
            put(file.documentId, ConfirmedEditionEvidence(revision, WatchPublicMatch(publicId, WatchMatchEvidence.USER_CONFIRMED)))
        }
    }
    if (!access.isReadableSelection(tree)) return@withContext emptyList()
    confirmedEditionGroups(tree, titles, evidence) { work.ensureActive() }
}

@Composable
internal fun rememberConfirmedMovieEditionGroups(
    tree: String,
    snapshot: CatalogueSnapshot,
    library: LibrarySessionState,
): List<ConfirmedEditionGroup> {
    val indexed = snapshot.enrichmentRevision(library)
    if (indexed == null || !library.hasCompletedScan || snapshot.tree != tree || snapshot.titles.size < 2) return emptyList()
    val context = LocalContext.current.applicationContext
    val prefs = preferences(context, tree)
    var revision by remember(prefs) { mutableIntStateOf(0) }
    DisposableEffect(prefs) {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, name ->
            if (name == null || name.startsWith("file:")) revision++
        }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        onDispose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    return key(tree, snapshot, indexed, revision) {
        produceState<List<ConfirmedEditionGroup>>(emptyList()) {
            value = loadConfirmedMovieEditionGroups(context, tree, snapshot.titles)
        }.value
    }
}

/** Only bound proof for the exact live edition and current complete series group; no network. */
internal suspend fun readRevisionBoundEpisodeWatchMetadata(
    context: Context, tree: String, title: LocalTitle, selected: DiscoveredLocalMedia, edition: WatchEditionIdentity,
): WatchPublicMatch? = readBoundReplayEpisode(context, tree, title, selected, edition)?.match

internal suspend fun readBoundReplayEpisode(
    context: Context, tree: String, title: LocalTitle, selected: DiscoveredLocalMedia, edition: WatchEditionIdentity,
): BoundReplayEpisode? = withContext(Dispatchers.IO) {
    val match = readCachedReplayEpisode(context, tree, title, selected, captureFacts = true) ?: return@withContext null
    val revision = VerifiedLocalVideoRevision.read(context, Uri.parse(tree), selected.documentId)
        ?: return@withContext null
    val confirmed = WatchEditionIdentity.fromVerifiedDocument(
        revision.tree, revision.documentId, revision.sizeBytes, revision.modifiedAtMs,
    )
    match.takeIf { confirmed == edition }
}

/** Candidate identity from a bounded private episode row, not a live revision or provider proof. */
internal suspend fun readCachedEpisodeWatchCandidate(
    context: Context, tree: String, title: LocalTitle, selected: DiscoveredLocalMedia,
): WatchPublicMatch? = readCachedReplayEpisode(context, tree, title, selected, captureFacts = false)?.match

private suspend fun readCachedReplayEpisode(
    context: Context, tree: String, title: LocalTitle, selected: DiscoveredLocalMedia, captureFacts: Boolean,
): BoundReplayEpisode? = withContext(Dispatchers.IO) {
    if (!title.isSeries || title.files.size !in 1..5_000 ||
        title.files.singleOrNull { it.documentId == selected.documentId } != selected
    ) return@withContext null
    val parsed = MediaNameParser.parse(selected.displayName) as? ParsedMediaName.Episode ?: return@withContext null
    val group = title.files.map {
        MediaNameParser.parse(it.displayName) as? ParsedMediaName.Episode ?: return@withContext null
    }
    val raw = preferences(context, tree).getString(title.key, null) ?: return@withContext null
    if (raw.length > 256 * 1024) return@withContext null
    val row = runCatching { JSONObject(raw) }.getOrNull() ?: return@withContext null
    if (row.opt(ArchiveSeriesProof) != true) return@withContext null
    val provider = row.optJSONArray("episodes") ?: return@withContext null
    if (provider.length() !in 1..5_000) return@withContext null
    val evidence = buildList {
        for (i in 0 until provider.length()) {
            val item = provider.optJSONObject(i) ?: continue
            val season = item.strictEpisodeNumber("season") ?: continue
            val number = item.strictEpisodeNumber("number") ?: continue
            add(CachedEpisodeEvidence(item.optString("watchVideoId"), season, number))
        }
    }
    val match = corroboratedEpisodeMatch(
        parsed, group, row.optString("id"), row.opt("manual") as? Boolean,
        row.strictEpisodeNumber("watchSeriesYear"), evidence,
    ) ?: return@withContext null
    BoundReplayEpisode(match, if (captureFacts) replayFactsFromProvenRow(row) else null)
}

private fun readStoredListing(prefs: SharedPreferences, title: LocalTitle): StoreListing? = runCatching {
        val remote = prefs.getString(title.key, null)?.let(::JSONObject)
        val sidecar = prefs.getString(sidecarKey(title), null)?.let(::JSONObject)
        if (sidecar == null) return@runCatching remote?.let(::readListing)
        if (remote?.optBoolean("manual") == true) {
            if (sidecar.optString("id") == remote.optString("id") && sidecar.has("localImdbScore")) {
                remote.put("localImdbScore", sidecar.opt("localImdbScore"))
            }
            return@runCatching readListing(remote)
        }
        if (remote == null) return@runCatching readListing(sidecar.put("creditsSource", "local"))
        val sidecarId = sidecar.optString("id").takeUnless { it == "null" }.orEmpty()
        val remoteId = remote.optString("id").takeUnless { it == "null" }.orEmpty()
        if (sidecarId.isBlank() || sidecarId != remoteId) return@runCatching readListing(remote)
        if (sidecar.has("localImdbScore")) {
            remote.put("localImdbScore", sidecar.opt("localImdbScore"))
        }
        for (key in listOf("summary", "genre", "released", "studio", "mpaa")) {
            if (sidecar.has(key) && (key != "summary" ||
                sidecar.optString(key).length > remote.optString(key).length)) remote.put(key, sidecar.opt(key))
        }
        if ((remote.optJSONArray("credits")?.length() ?: 0) == 0 && sidecar.has("credits")) {
            remote.put("credits", sidecar.optJSONArray("credits")).put("creditsSource", "local")
        }
        readListing(remote)
    }.getOrNull()
@Composable
internal fun rememberStoreListing(tree: String, title: LocalTitle): StoreListing? {
    val prefs = preferences(LocalContext.current, tree)
    return key(prefs, title.key) {
        var revision by remember { mutableIntStateOf(0) }
        DisposableEffect(prefs, title.key) {
            val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
                if (key == null || key == title.key || key == sidecarKey(title)) revision++
            }
            prefs.registerOnSharedPreferenceChangeListener(listener)
            onDispose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
        }
        produceState<StoreListing?>(null, revision) {
            value = withContext(Dispatchers.IO) { readStoredListing(prefs, title) }
        }.value
    }
}

/** Read the same merged local/remote identity as a card, once per filter snapshot. */
@Composable
internal fun rememberMatchedTitleKeys(tree: String, titles: List<LocalTitle>): Set<String>? {
    val prefs = preferences(LocalContext.current, tree)
    return key(prefs, titles) {
        var revision by remember { mutableIntStateOf(0) }
        DisposableEffect(prefs) {
            val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, changed ->
                if (changed?.startsWith("attempt:") != true) revision++
            }
            prefs.registerOnSharedPreferenceChangeListener(listener)
            onDispose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
        }
        produceState<Set<String>?>(null, revision) {
            value = withContext(Dispatchers.IO) {
                buildSet {
                    for (title in titles) {
                        currentCoroutineContext().ensureActive()
                        if (!readStoredListing(prefs, title)?.id.isNullOrBlank()) add(title.key)
                    }
                }
            }
        }.value
    }
}

internal data class ListingMatch(val id: String, val name: String, val year: String, val poster: String)

private const val Cinemeta = "https://v3-cinemeta.strem.io"
private val ListingId = Regex("tt[0-9]+")
private fun LocalTitle.catalogueType() = if (isSeries) "series" else "movie"

internal suspend fun findListings(
    title: LocalTitle,
    term: String,
    fetch: (String) -> JSONObject = ProductionFetch,
): List<ListingMatch> = withContext(Dispatchers.IO) {
    val type = title.catalogueType()
    val rows = fetch("$Cinemeta/catalog/$type/top/search=${Uri.encode(term)}.json")
        .getJSONArray("metas")
    buildList {
        for (index in 0 until minOf(rows.length(), 30)) {
            val row = rows.optJSONObject(index) ?: continue
            val id = row.opt("id") as? String ?: continue
            val name = row.opt("name") as? String ?: continue
            if (ListingId.matches(id) && name.isNotBlank() && matchesCataloguePublicResponse(row, id, type)) {
                add(ListingMatch(id, name, row.optString("releaseInfo"), artwork(row, "poster")))
            }
        }
    }.distinctBy(ListingMatch::id).sortedByDescending { match ->
        val sameName = match.name.equals(term, ignoreCase = true)
        val sameYear = title.year != null && match.year.take(4) == title.year.toString()
        (if (sameName) 2 else 0) + (if (sameYear) 1 else 0)
    }
}

/** Resolve a suggestion only after a user selects its saved public ID. No local name is sent. */
internal suspend fun resolveSavedManualMatch(
    title: LocalTitle,
    suggestion: WatchPublicIdentity,
    fetch: (String) -> JSONObject = ProductionFetch,
): ListingMatch? = withContext(Dispatchers.IO) {
    if (suggestion.season != null || suggestion.episode != null || suggestion.isSeries != title.isSeries) {
        return@withContext null
    }
    val type = title.catalogueType()
    val id = suggestion.imdbId
    val row = fetch("$Cinemeta/meta/$type/$id.json").optJSONObject("meta") ?: return@withContext null
    if (!matchesCataloguePublicResponse(row, id, type)) return@withContext null
    val name = row.optString("name").takeIf(String::isNotBlank) ?: return@withContext null
    val year = row.optString("released").ifBlank { row.optString("year") }.take(4)
    ListingMatch(id, name, year, artwork(row, "poster"))
}

private fun matchesCataloguePublicResponse(row: JSONObject, id: String, type: String): Boolean {
    // Cinemeta's standard Meta Object requires an id and type. A second identity
    // is optional; if present it must corroborate, never replace, the requested ID.
    return row.opt("id") == id && row.opt("type") == type &&
        (!row.has("imdb_id") || row.isNull("imdb_id") || row.opt("imdb_id") == id)
}

internal suspend fun saveListing(
    context: Context,
    tree: String,
    title: LocalTitle,
    match: ListingMatch,
    automatic: Boolean = false,
    replacingCached: String? = null,
    freshAutomaticMatch: Boolean = false,
    refreshExisting: Boolean = false,
    expectedCacheEpoch: Any? = null,
    requireCurrentSelection: Boolean = false,
    fetch: (String) -> JSONObject = ProductionFetch,
) = withContext(Dispatchers.IO) {
    require(ListingId.matches(match.id))
    val access = if (requireCurrentSelection) AndroidFolderAccessStore(context) else null
    if (access != null && !access.isReadableSelection(tree)) throw IOException("The selected library changed")
    val prefs = preferences(context, tree)
    val epoch = expectedCacheEpoch ?: generatedCacheEpoch(prefs)
    if (automatic && generatedCacheEpoch(prefs) !== epoch) return@withContext
    val watchEdition = if (!automatic || freshAutomaticMatch || refreshExisting)
        verifiedMovieWatchEdition(context, tree, title) else null
    val type = title.catalogueType()
    val details = fetch("$Cinemeta/meta/$type/${match.id}.json").getJSONObject("meta")
    if (!matchesCataloguePublicResponse(details, match.id, type)) {
        throw org.json.JSONException("Catalogue response does not confirm the requested public identity and type")
    }
    val genres = details.optJSONArray("genres")
    val videos = details.optJSONArray("videos")
    val archiveSeries = title.isSeries && (!automatic || freshAutomaticMatch || refreshExisting) && videos != null && videos.length() in 1..5_000
    val providerYear = details.optString("released").ifBlank { details.optString("year") }
        .take(4).toIntOrNull()?.takeIf { it in 1888..2100 }
    val ownerConfirmed = !automatic || (replacingCached?.let {
        runCatching { JSONObject(it).optBoolean("manual") }.getOrDefault(false)
    } == true)
    if (!catalogueYearCompatible(title.year, providerYear?.toString(), ownerConfirmed)) {
        throw org.json.JSONException("Catalogue response conflicts with the local release year")
    }
    val episodes = org.json.JSONArray()
    if (title.isSeries && videos != null) {
        // Count display slots before picking art. A malformed but display-equivalent row
        // must not let a duplicate endpoint entry choose which thumbnail gets shown.
        val episodeSlotCounts = boundedEpisodeThumbnailSlots(videos)
        val previousArtwork = provenEpisodeThumbnails(replacingCached, match.id)
        val previousFacts = provenEpisodeFacts(replacingCached, match.id)
        for (index in 0 until minOf(videos.length(), 5_000)) {
            val video = videos.optJSONObject(index) ?: continue
            val season = video.optInt("season", -1)
            val number = video.optInt("episode", video.optInt("number"))
            if (season < 0 || number < 1) continue
            val episode = JSONObject()
                .put("season", season)
                .put("number", number)
                .put("name", video.optNonNullString("name").orEmpty())
            val artworkId = confirmedEpisodeArtworkId(video, match.id, season, number, episodeSlotCounts[season to number])
            val image = if (artworkId == null) "" else if (video.has("thumbnail")) {
                validatedEpisodeThumbnail(video.opt("thumbnail") as? String)
            } else {
                // A partial refresh can omit artwork. Keep only old proof bound to this same
                // identity and slot; an explicit empty/invalid replacement does not restore it.
                previousArtwork[artworkId].orEmpty()
            }
            episode.put("image", image)
            if (image.isNotEmpty() && artworkId != null) episode.put(EpisodeArtworkProof, artworkId)
            val exactEpisode = video.strictEpisodeNumber("episode") ?: video.strictEpisodeNumber("number")
            val videoId = video.optNonNullString("id").orEmpty()
            if (archiveSeries && video.strictEpisodeNumber("season") == season && exactEpisode == number &&
                WatchPublicIdentity.fromMatch(match.id, true, season, number) != null &&
                videoId == "${match.id}:$season:$number"
            ) {
                episode.put("watchVideoId", videoId)
                episode.put("factsVideoId", videoId)
                val previous = previousFacts[videoId]
                val summary = if (video.has("overview") || video.has("description"))
                    episodeSynopsis(video.optNonNullString("overview") ?: video.optNonNullString("description").orEmpty())
                    else previous?.optNonNullString("synopsis")
                summary?.let { episode.put("synopsis", it) }
                val minutes = if (video.has("runtime")) episodeRuntimeMinutes(video.optNonNullString("runtime").orEmpty())
                    else previous?.optInt("durationMinutes")?.takeIf { it in 1..1440 }
                minutes?.let { episode.put("durationMinutes", it) }
            }
            episodes.put(episode)
        }
    }
    val trailers = details.optJSONArray("trailerStreams")
    val trailerId = if (trailers == null) null else (0 until trailers.length()).firstNotNullOfOrNull { index ->
        trailers.optJSONObject(index)?.optString("ytId")?.takeIf(TrailerId::matches)
    }
    val result = JSONObject()
        .put("version", 3)
        .put("manual", !automatic || (refreshExisting && replacingCached?.let {
            runCatching { JSONObject(it).optBoolean("manual") }.getOrDefault(false)
        } == true))
        .put("released", details.optNonNullString("released")?.take(10) ?: details.optNonNullString("year").orEmpty())
        .put("runtime", details.optNonNullString("runtime").orEmpty())
        .put("countries", details.optNonNullString("country").orEmpty())
        .put("director", details.optJSONArray("director"))
        .put("writer", details.optJSONArray("writer"))
        .put("id", match.id)
        .put("cast", details.optJSONArray("cast") ?: org.json.JSONArray())
        .put("episodes", episodes)
        .put("trailerId", trailerId)
        .put("logo", artwork(details, "logo", "images.metahub.space", "images.cinemeta.strem.io"))
        .put("poster", artwork(details, "poster").ifBlank { boundCatalogueArtwork(match.poster, match.id).orEmpty() })
        .put("backdrop", artwork(details, "background"))
        .put("summary", details.optNonNullString("description").orEmpty())
        .put("genre", genres?.let { (0 until it.length()).joinToString(" · ") { index -> it.optString(index) } }.orEmpty())
    if (refreshExisting && replacingCached != null) {
        // Retain verified credits while their independent provider is rechecked.
        val previous = runCatching { JSONObject(replacingCached) }.getOrNull()
        if (previous != null && previous.opt("id") == match.id) {
            if (previous.optString("summary").length > result.optString("summary").length) {
                result.put("summary", previous.optString("summary"))
            }
            previous.optJSONArray("credits")?.let { result.put("credits", it) }
            previous.optString("creditsSource").takeIf(String::isNotBlank)?.let { result.put("creditsSource", it) }
        }
    }
    val replayFacts = ReplayCatalogueFacts.fromVerifiedCatalogue(
        title = details.opt("name") as? String,
        originalLanguage = details.opt("originalLanguage") as? String,
    )
    replayFacts?.title?.let { result.put("replayTitle", it) }
    replayFacts?.originalLanguage?.let { result.put("replayOriginalLanguage", it) }
    if (archiveSeries) {
        result.put(ArchiveSeriesProof, true)
        providerYear?.let { result.put("watchSeriesYear", it) }
    }
    if (watchEdition != null &&
        watchEdition == verifiedMovieWatchEdition(context, tree, title)
    ) {
        result.put(ArchiveEditionBinding, watchEdition.cacheBindingToken())
    }
    if (access != null && !access.isReadableSelection(tree)) throw IOException("The selected library changed")
    currentCoroutineContext().ensureActive()
    if (automatic) {
        if (!withCurrentGeneratedCache(prefs, epoch) {
                val current = prefs.getString(title.key, null)
                if (current == replacingCached && (!isManualListing(current) || refreshExisting)) {
                    if (isManualListing(current)) {
                        // Preserve the owner-selected identity and its non-generated retention.
                        prefs.edit().putString(title.key, result.toString()).apply()
                    } else {
                        val editor = prefs.edit()
                        putGeneratedPayload(prefs, editor, title.key, result.toString())
                        editor.apply()
                    }
                }
            }
        ) return@withContext
    } else synchronized(prefs) {
        // An explicit owner match is not generated cache data.
        synchronized(metadataBudgets) { metadataBudgets[prefs]?.remove(title.key) }
        prefs.edit().putString(title.key, result.toString()).remove(GENERATED_AGE_PREFIX + title.key).apply()
    }
    if (title.isSeries && fetch === ProductionFetch) enrichSeriesCredits(prefs, title.key, match.id, epoch)
}

internal suspend fun loadTitleCredits(context: Context, tree: String, title: LocalTitle, imdbId: String) {
    if (!ListingId.matches(imdbId)) return
    if (!AndroidFolderAccessStore(context).isReadableSelection(tree)) return
    val prefs = preferences(context, tree)
    val epoch = generatedCacheEpoch(prefs)
    if (title.isSeries) enrichSeriesCredits(prefs, title.key, imdbId, epoch)
    else refreshCredits(prefs, title.key, imdbId, "wikidata", epoch) { fetchWikiFilmCredits(it) }
}

internal val ProductionFetch: (String) -> JSONObject = ::fetchObject
private val activeCreditRequests = mutableSetOf<Pair<SharedPreferences, String>>()

private suspend fun enrichSeriesCredits(prefs: SharedPreferences, key: String, id: String, epoch: Any) {
    refreshCredits(prefs, key, id, "tvmaze", epoch, ::fetchSeriesCredits)
}

private suspend fun refreshCredits(
    prefs: SharedPreferences,
    key: String,
    id: String,
    provider: String,
    epoch: Any,
    fetch: suspend (String) -> JSONArray,
) {
    if (generatedCacheEpoch(prefs) !== epoch) return
    val cached = runCatching { prefs.getString(key, null) }.getOrNull() ?: return
    val row = runCatching { JSONObject(cached) }.getOrNull() ?: return
    if (row.optString("id") != id) return
    val existing = row.optJSONArray("credits")
    if (row.optString("creditsSource") == provider && existing != null && existing.length() > 0 &&
        (0 until existing.length()).all { existing.optJSONObject(it)?.optBoolean("portraitResolved") == true }
    ) return

    // Retain the existing persisted cooldown keys across app upgrades.
    val attempt = (if (provider == "tvmaze") "series-credits:" else "movie-credits:") + "$key:$id"
    val request = prefs to attempt
    synchronized(activeCreditRequests) {
        val previousAttempt = runCatching { prefs.getLong(attempt, 0L) }.getOrNull() ?: return
        if (System.currentTimeMillis() - previousAttempt < 600_000L || !activeCreditRequests.add(request)) return
    }

    try {
        val incoming = try {
            withContext(Dispatchers.IO) { fetch(id) }
        } catch (_: java.io.IOException) {
            null
        } catch (_: org.json.JSONException) {
            null
        } catch (_: IllegalArgumentException) {
            null
        }
        currentCoroutineContext().ensureActive()
        withCurrentGeneratedCache(prefs, epoch) {
            if (runCatching { prefs.getString(key, null) }.getOrNull() != cached) return@withCurrentGeneratedCache
            val update = prefs.edit().putLong(attempt, System.currentTimeMillis())
            if (incoming != null && incoming.length() > 0) {
                val compatible = row.optString("creditsSource") == provider
                val merged = if (compatible) mergeCredits(existing, incoming) else incoming
                row.put("credits", merged).put("creditsSource", provider)
                if (row.opt("manual") == false) putGeneratedPayload(prefs, update, key, row.toString())
                else update.putString(key, row.toString())
            }
            update.apply()
        }
    } finally {
        synchronized(activeCreditRequests) { activeCreditRequests.remove(request) }
    }
}

internal fun mergeCredits(existing: JSONArray?, incoming: JSONArray): JSONArray {
    fun JSONArray.rows() = (0 until length()).mapNotNull(::optJSONObject)
    fun JSONObject.identity() = optString("personId") to optString("role")
    val old = existing?.rows().orEmpty().filter { it.optString("personId").isNotBlank() }
        .associateBy { it.identity() }
    val merged = linkedMapOf<Pair<String, String>, JSONObject>()
    incoming.rows().forEach { row ->
        val identity = row.identity()
        val previous = old[identity]
        merged[identity] = if (!row.optBoolean("portraitResolved") && previous?.optBoolean("portraitResolved") == true) {
            previous
        } else row
    }
    old.forEach { (identity, row) -> merged.putIfAbsent(identity, row) }
    return JSONArray(merged.values.toList())
}

/** The confirmation is valid only for the original folder, title and exact saved row. */
internal class ManualMatchResetTarget internal constructor(
    val tree: String,
    val titleKey: String,
    internal val savedRow: String,
)

internal suspend fun prepareManualMatchReset(
    context: Context, tree: String, title: LocalTitle,
): ManualMatchResetTarget? = withContext(Dispatchers.IO) {
    if (!AndroidFolderAccessStore(context).isReadableSelection(tree)) return@withContext null
    val raw = preferences(context, tree).getString(title.key, null) ?: return@withContext null
    val row = runCatching { JSONObject(raw) }.getOrNull() ?: return@withContext null
    if (row.opt("manual") != true || !ListingId.matches(row.optString("id"))) return@withContext null
    ManualMatchResetTarget(tree, title.key, raw)
}

internal suspend fun resetManualMatch(
    context: Context, tree: String, title: LocalTitle, expected: ManualMatchResetTarget,
): Boolean = withContext(Dispatchers.IO) {
    if (tree != expected.tree || title.key != expected.titleKey ||
        !AndroidFolderAccessStore(context).isReadableSelection(tree)
    ) return@withContext false
    currentCoroutineContext().ensureActive()
    removeExactManualMatch(preferences(context, tree), expected)
}

/** No generated cache sweep, media deletion, grants, watch history or sidecar change. */
internal fun removeExactManualMatch(prefs: SharedPreferences, expected: ManualMatchResetTarget): Boolean = synchronized(prefs) {
    val current = prefs.getString(expected.titleKey, null)
    if (current != expected.savedRow) return@synchronized false
    val row = runCatching { JSONObject(current) }.getOrNull() ?: return@synchronized false
    if (row.opt("manual") != true || !ListingId.matches(row.optString("id"))) return@synchronized false
    val saved = prefs.edit().remove(expected.titleKey)
        .remove("attempt:${expected.titleKey}")
        .remove(GENERATED_AGE_PREFIX + expected.titleKey)
        .commit()
    if (saved) synchronized(metadataBudgets) { metadataBudgets[prefs]?.remove(expected.titleKey) }
    saved
}

private fun isManualListing(raw: String?): Boolean =
    raw?.let { runCatching { JSONObject(it).optBoolean("manual") }.getOrDefault(false) } == true

internal suspend fun lookupListing(
    context: Context,
    tree: String,
    title: LocalTitle,
    term: String = title.title,
    requireCurrentSelection: Boolean = false,
    fetch: (String) -> JSONObject = ProductionFetch,
): Boolean {
    if (requireCurrentSelection && !AndroidFolderAccessStore(context).isReadableSelection(tree)) return false
    val match = automaticMatch(title.copy(title = term), findListings(title, term, fetch)) ?: return false
    saveListing(context, tree, title, match, requireCurrentSelection = requireCurrentSelection, fetch = fetch)
    return true
}

internal fun automaticMatch(title: LocalTitle, matches: List<ListingMatch>): ListingMatch? {
    val titleWords = searchWords(title.title)
    val exact = matches.filter { searchWords(it.name) == titleWords }
    if (title.year == null) return exact.singleOrNull()
    return exact.singleOrNull { it.year.take(4) == title.year.toString() }
}

private const val NfoCacheRevision = "nfoRevisionV1"

private fun sidecarKey(title: LocalTitle) = "local-sidecar:${title.key}"

internal suspend fun enrichCatalogue(
    context: Context,
    tree: String,
    titles: List<LocalTitle>,
    revalidate: Boolean = false,
    fetch: (String) -> JSONObject = ProductionFetch,
) {
    val prefs = preferences(context, tree)
    val epoch = generatedCacheEpoch(prefs)
    withContext(Dispatchers.IO) {
        withCurrentGeneratedCache(prefs, epoch) { pruneGeneratedPayloads(prefs, metadataBudget(prefs)) }
    }
    val source = LocalArtworkResolver.create(context, tree)
    if (source != null) withContext(Dispatchers.IO) {
        for (title in titles) {
            currentCoroutineContext().ensureActive()
            if (generatedCacheEpoch(prefs) !== epoch) return@withContext
            try {
                val key = sidecarKey(title)
                val stored = prefs.getString(key, null)
                val cachedRevision = stored?.let { runCatching { JSONObject(it).optString(NfoCacheRevision) }.getOrNull() }
                val result = source.findTitleSidecar(title, cachedRevision)
                if (result == NfoLookup.Unchanged) continue
                val sidecar = (result as? NfoLookup.Parsed)?.let {
                    it.fields.put(NfoCacheRevision, it.revision)
                }
                sidecar?.optString("premiered")?.takeIf(String::isNotBlank)?.let { sidecar.put("released", it) }
                if (sidecar != null && !sidecar.has("released") && sidecar.has("year")) {
                    sidecar.put("released", sidecar.optString("year"))
                }
                val json = sidecar?.toString()
                val work = currentCoroutineContext()
                if (!withCurrentGeneratedCache(prefs, epoch) {
                        work.ensureActive()
                        if (stored != json && prefs.getString(key, null) == stored) {
                            val editor = prefs.edit()
                            putGeneratedPayload(prefs, editor, key, json)
                            editor.apply()
                        }
                    }
                ) return@withContext
            } catch (_: java.io.IOException) {
                // Keep previously read local fields if their directory could not be read.
            } catch (_: SecurityException) {
                // Playback and grant recovery remain owned by the local library.
            }
        }
    }
    // A broken or unreachable provider should not block reading local metadata or
    // trigger another full round of remote attempts on the next catalogue emission.
    val providerFailureKey = "attempt:cinemeta-backoff"
    if (!revalidate && CatalogueRetryPolicy.isRecent(
            System.currentTimeMillis(), prefs.getLong(providerFailureKey, 0L), CatalogueRetryPolicy.PROVIDER_BACKOFF_MS,
        )
    ) return
    for (title in titles) {
        currentCoroutineContext().ensureActive()
        if (generatedCacheEpoch(prefs) !== epoch) return
        // Unrecognized files can still be searched manually without sending a raw filename.
        val sidecarId = prefs.getString(sidecarKey(title), null)?.let {
            runCatching { JSONObject(it).optString("id") }.getOrNull()?.takeIf(ListingId::matches)
        }
        if (sidecarId == null && title.files.all { MediaNameParser.parse(it.displayName) is ParsedMediaName.Unrecognized }) continue
        val attemptKey = "attempt:${title.key}"
        val now = System.currentTimeMillis()
        val cached = prefs.getString(title.key, null)
        val old = cached?.let { runCatching { JSONObject(it) }.getOrNull() }
        val manual = old?.optBoolean("manual") == true
        val updateFromSidecar = sidecarId != null && old?.optBoolean("manual") != true &&
            (old == null || (old.has("manual") && old.optString("id") != sidecarId))
        val refreshExisting = revalidate && (old?.opt("id") as? String)?.let(ListingId::matches) == true
        if (!refreshExisting && !updateFromSidecar && (old == null || manual || old.optInt("version") >= 3) &&
            CatalogueRetryPolicy.isRecent(now, prefs.getLong(attemptKey, 0L), CatalogueRetryPolicy.LOOKUP_TTL_MS)
        ) continue
        if (!refreshExisting && old != null && (manual || old.optInt("version") == 3 && !updateFromSidecar)) {
            // A manual identity is permanent even if its row is on an older schema.
            // Only enrich credits in place; never replace it with an automatic match.
            if (title.isSeries && !old.has("credits")) {
                old.optString("id").takeIf(ListingId::matches)?.let { enrichSeriesCredits(prefs, title.key, it, epoch) }
                if (!withCurrentGeneratedCache(prefs, epoch) {
                    val live = prefs.getString(title.key, null)?.let { runCatching { JSONObject(it) }.getOrNull() }
                    // A completed explicit reset must not recreate the old title's retry marker.
                    if (live?.optString("id") == old.optString("id") && live?.opt("manual") == old.opt("manual")) {
                        prefs.edit().putLong(attemptKey, now).apply()
                    }
                }) return
                kotlinx.coroutines.delay(300)
            }
            continue
        }
        try {
            // A cached poster/backdrop is not evidence of this item's public identity.
            val existingId = (old?.opt("id") as? String)?.takeIf(ListingId::matches)
            val match = when {
                updateFromSidecar -> ListingMatch(sidecarId, title.title, "", "")
                existingId != null -> ListingMatch(existingId, title.title, "", old?.optString("poster").orEmpty())
                cached != null -> continue // Preserve an unverified older row for display/manual matching.
                else -> automaticMatch(title, findListings(title, title.title, fetch))
            }
            if (match != null) saveListing(
                context, tree, title, match, automatic = true, replacingCached = cached,
                freshAutomaticMatch = old == null && cached == null && !updateFromSidecar,
                refreshExisting = refreshExisting && !updateFromSidecar,
                expectedCacheEpoch = epoch,
                fetch = fetch,
            )
            currentCoroutineContext().ensureActive()
            if (!withCurrentGeneratedCache(prefs, epoch) { prefs.edit().putLong(attemptKey, now).apply() }) return
        } catch (_: java.io.IOException) {
            currentCoroutineContext().ensureActive()
            withCurrentGeneratedCache(prefs, epoch) {
                prefs.edit().putLong(providerFailureKey, System.currentTimeMillis()).apply()
            }
            return
        } catch (_: org.json.JSONException) {
            currentCoroutineContext().ensureActive()
            // Keep a single malformed/incompatible title from aborting the rest of the library.
            if (!withCurrentGeneratedCache(prefs, epoch) { prefs.edit().putLong(attemptKey, now).apply() }) return
        }
        kotlinx.coroutines.delay(300)
    }
}

private val NameMarks = Regex("""\p{M}+""")
private val NameSeparators = Regex("""[^\p{L}\p{N}]+""")

internal fun searchWords(value: String): List<String> =
    java.text.Normalizer.normalize(value.lowercase(), java.text.Normalizer.Form.NFD)
        .replace(NameMarks, "").split(NameSeparators).filter(String::isNotEmpty)

private fun boundedEpisodeThumbnailSlots(videos: JSONArray): Map<Pair<Int, Int>, Int> {
    if (videos.length() !in 1..5_000) return emptyMap()
    val counts = HashMap<Pair<Int, Int>, Int>()
    for (index in 0 until videos.length()) {
        val video = videos.optJSONObject(index) ?: continue
        val season = video.optInt("season", -1)
        val number = video.optInt("episode", video.optInt("number"))
        if (season < 0 || number < 1) continue
        val slot = season to number
        counts[slot] = (counts[slot] ?: 0) + 1
    }
    return counts
}

private fun confirmedEpisodeArtworkId(
    video: JSONObject, parentId: String, season: Int, number: Int, slotCount: Int?,
): String? {
    if (slotCount != 1 || video.strictEpisodeNumber("season") != season) return null
    // Do not coerce a string or allow an inconsistent alias to prove an artwork role.
    val claimedNumber = if (video.has("episode")) video.strictEpisodeNumber("episode")
        else video.strictEpisodeNumber("number")
    if (claimedNumber != number ||
        (video.has("number") && video.strictEpisodeNumber("number") != number) ||
        WatchPublicIdentity.fromMatch(parentId, true, season, number) == null
    ) return null
    return "$parentId:$season:$number".takeIf { video.opt("id") == it }
}

private fun validatedEpisodeThumbnail(address: String?): String {
    if (address.isNullOrBlank() || address.length > 2048) return ""
    val uri = runCatching { java.net.URI(address) }.getOrNull() ?: return ""
    val path = uri.rawPath ?: return ""
    return address.takeIf {
        uri.scheme == "https" &&
            (uri.rawAuthority == "episodes.metahub.space" || uri.rawAuthority == "episodes.metahub.space:443") &&
            path.isNotBlank() && uri.normalize().rawPath == path &&
            uri.rawQuery == null && uri.rawFragment == null
    }.orEmpty()
}

private fun provenEpisodeFacts(previous: String?, parentId: String): Map<String, JSONObject> {
    if (previous == null || previous.length > GeneratedMetadataBudget.MAX_RECORD_BYTES) return emptyMap()
    val row = runCatching { JSONObject(previous) }.getOrNull() ?: return emptyMap()
    if (row.opt("id") != parentId) return emptyMap()
    val videos = row.optJSONArray("episodes") ?: return emptyMap()
    if (videos.length() !in 1..5_000) return emptyMap()
    val counts = boundedEpisodeThumbnailSlots(videos)
    return buildMap {
        for (index in 0 until videos.length()) {
            val video = videos.optJSONObject(index) ?: continue
            val season = video.strictEpisodeNumber("season") ?: continue
            val episode = video.strictEpisodeNumber("number") ?: continue
            val id = "$parentId:$season:$episode"
            if (counts[season to episode] == 1 && video.opt("factsVideoId") == id) put(id, video)
        }
    }
}

private fun provenEpisodeThumbnails(previous: String?, parentId: String): Map<String, String> {
    if (previous == null || previous.length > GeneratedMetadataBudget.MAX_RECORD_BYTES) return emptyMap()
    val row = runCatching { JSONObject(previous) }.getOrNull() ?: return emptyMap()
    if (row.opt("id") != parentId) return emptyMap()
    val videos = row.optJSONArray("episodes") ?: return emptyMap()
    if (videos.length() !in 1..5_000) return emptyMap()
    val slotCounts = boundedEpisodeThumbnailSlots(videos)
    return buildMap {
        for (index in 0 until videos.length()) {
            val video = videos.optJSONObject(index) ?: continue
            val season = video.strictEpisodeNumber("season") ?: continue
            val episode = video.strictEpisodeNumber("number") ?: continue
            if (slotCounts[season to episode] != 1 ||
                WatchPublicIdentity.fromMatch(parentId, true, season, episode) == null
            ) continue
            val id = "$parentId:$season:$episode"
            if (video.opt(EpisodeArtworkProof) != id) continue
            val url = validatedEpisodeThumbnail(video.opt("image") as? String)
            if (url.isNotEmpty()) put(id, url)
        }
    }
}

private fun artwork(details: JSONObject, key: String, vararg hosts: String): String {
    val raw = if (details.isNull(key)) "" else details.optString(key)
    val imdbId = if (details.isNull("imdb_id")) "" else details.optString("imdb_id")
    val id = imdbId.ifBlank { if (details.isNull("id")) "" else details.optString("id") }
    return boundCatalogueArtwork(raw, id, logo = "images.cinemeta.strem.io" in hosts).orEmpty()
}

private fun fetchObject(address: String): JSONObject {
    val connection = URL(address).openConnection() as HttpsURLConnection
    connection.instanceFollowRedirects = false
    connection.useCaches = false
    connection.connectTimeout = 8000
    connection.readTimeout = 8000
    connection.setRequestProperty("Cookie", "")
    return try {
        if (connection.responseCode != 200) throw java.io.IOException("Metadata response unavailable")
        connection.inputStream.use { JSONObject(it.readBoundedUtf8(MAX_CINEMETA_RESPONSE_BYTES)) }
    } finally {
        connection.disconnect()
    }
}

// SAF sidecars are content URIs. Generated video frames are private file URIs.
internal fun catalogueArtwork(local: Uri?, remote: String?): Any? =
    local?.takeIf { it.scheme == "content" } ?: remote?.takeIf { it.isNotBlank() } ?: local

/**
 * Clear only entries known to be regenerable. Confirmed choices and legacy
 * rows without explicit provenance stay in the selected tree's private store.
 */
internal suspend fun clearGeneratedTitleListings(context: Context, tree: String) = withContext(Dispatchers.IO) {
    val prefs = preferences(context, tree)
    val work = currentCoroutineContext()
    synchronized(prefs) {
        val cleared = prefs.edit()
        prefs.all.forEach { (key, value) ->
            work.ensureActive()
            if (isGeneratedTitleEntry(key, value)) cleared.remove(key)
        }
        work.ensureActive()
        invalidateGeneratedCacheEpoch(prefs)
        synchronized(metadataBudgets) { metadataBudgets.remove(prefs) }
        cleared.apply()
    }
}

private fun isTitleKey(key: String) = key.startsWith("file:") || key.startsWith("series:")

private fun isGeneratedMetadataPayload(key: String, value: String): Boolean = when {
    key.startsWith("local-sidecar:") -> isTitleKey(key.removePrefix("local-sidecar:"))
    isTitleKey(key) -> runCatching { JSONObject(value).opt("manual") == false }.getOrDefault(false)
    else -> false
}

private fun isGeneratedTitleEntry(key: String, value: Any?): Boolean = when {
    value is String -> isGeneratedMetadataPayload(key, value)
    value !is Long -> false
    key.startsWith(GENERATED_AGE_PREFIX) -> {
        val source = key.removePrefix(GENERATED_AGE_PREFIX)
        isTitleKey(source) || source.startsWith("local-sidecar:") && isTitleKey(source.removePrefix("local-sidecar:"))
    }
    key == "attempt:cinemeta-backoff" -> true
    key.startsWith("attempt:") -> isTitleKey(key.removePrefix("attempt:"))
    key.startsWith("series-credits:") -> isTitleKey(key.removePrefix("series-credits:"))
    key.startsWith("movie-credits:") -> isTitleKey(key.removePrefix("movie-credits:"))
    else -> false
}

@Composable
internal fun rememberCatalogueGenres(tree: String, titles: List<LocalTitle>): Map<String, List<String>> {
    val prefs = preferences(LocalContext.current, tree)
    var revision by remember(prefs) { mutableIntStateOf(0) }
    DisposableEffect(prefs) {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key?.startsWith("attempt:") != true) revision++
        }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        onDispose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    return produceState(emptyMap(), prefs, titles, revision) {
        value = withContext(Dispatchers.Default) {
            buildMap {
                for ((key) in titles) {
                    currentCoroutineContext().ensureActive()
                    val cached = prefs.getString(key, null) ?: continue
                    val genres = runCatching { JSONObject(cached).optString("genre") }.getOrDefault("")
                    if (genres.isNotBlank()) put(key, genres.split(" · "))
                }
            }
        }
    }.value
}

/** Resolve only the selected library's confirmed listing identities. */
internal fun selectedImdbIds(context: Context, tree: String, titles: List<LocalTitle>): Set<String> {
    val prefs = preferences(context, tree)
    return titles.mapNotNull { readStoredListing(prefs, it)?.id?.takeIf { id -> ListingId.matches(id) } }.toSet()
}

/** Only these preferences can change a selected title's merged IMDb binding. */
internal fun imdbBindingPreferenceKeys(titles: List<LocalTitle>): Set<String> =
    titles.flatMapTo(HashSet()) { listOf(it.key, sidecarKey(it)) }

internal fun listingPreferences(context: Context, tree: String): SharedPreferences = preferences(context, tree)

/** Bound provider text before decoding markup. */
internal fun episodeSynopsis(raw: String): String? {
    if (raw.length > 8192 || raw.isBlank()) return null
    return android.text.Html.fromHtml(raw, android.text.Html.FROM_HTML_MODE_COMPACT).toString()
        .replace(Regex("""\s+"""), " ").trim().take(600).takeIf(String::isNotBlank)
}

internal fun episodeRuntimeMinutes(raw: String): Int? {
    val trimmed = raw.trim()
    if (trimmed.isEmpty() || trimmed.equals("null", ignoreCase = true)) return null
    Regex("""^([0-9]{1,2})\s*h(?:ours?|rs?)?\s*([0-9]{1,2})?\s*(?:m(?:in(?:utes?|s)?)?\.?)?$""", RegexOption.IGNORE_CASE)
        .matchEntire(trimmed)?.let { m ->
            val h = m.groupValues[1].toIntOrNull() ?: return null
            val min = m.groupValues[2].toIntOrNull() ?: 0
            return (h * 60 + min).takeIf { it in 1..1440 }
        }
    Regex("""^([0-9]{1,4})\s*(?:m|min|mins|minutes)?\.?$""", RegexOption.IGNORE_CASE)
        .matchEntire(trimmed)?.let { m ->
            return m.groupValues[1].toIntOrNull()?.takeIf { it in 1..1440 }
        }
    return null
}

internal fun JSONObject.optNonNullString(key: String): String? {
    if (isNull(key)) return null
    return optString(key).takeIf { it.isNotBlank() && !it.equals("null", ignoreCase = true) }
}
