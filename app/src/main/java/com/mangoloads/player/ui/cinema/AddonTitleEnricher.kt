package com.mangoloads.player.ui.cinema

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.mangoloads.player.data.addons.AddonConfig
import com.mangoloads.player.data.addons.ApiKeyStore
import com.mangoloads.player.data.metadata.FanartApiClient
import com.mangoloads.player.data.metadata.OmdbApiClient
import com.mangoloads.player.data.metadata.TvmazeApiClient
import com.mangoloads.player.network.SharedMetadataHttp
import com.mangoloads.player.ui.library.approvedAddonArtwork
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.URLEncoder
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

internal data class AddonRatingEntry(
    val source: String,
    val scoreText: String,
    val accentHex: Long,
    val voteCount: Long? = null,
    val note: String? = null,
)

internal data class AddonTitleMetadata(
    val imdbId: String,
    val logoUrl: String? = null,
    val backdropUrl: String? = null,
    val posterUrl: String? = null,
    val thumbUrl: String? = null,
    val ratings: List<AddonRatingEntry> = emptyList(),
    val awards: String? = null,
    val fetchedAtMs: Long = 0L,
) {
    fun toRatingCards(): List<RatingCardItem> = ratings.map { r ->
        RatingCardItem(
            source = r.source,
            scoreText = r.scoreText,
            accentColor = Color(r.accentHex),
            scoreColor = Color.White,
            voteCount = r.voteCount,
            detailNote = r.note,
        )
    }
}

/**
 * Lightweight IMDb-ID-first enricher for user-configured Fanart.tv, MDBList, and OMDb addons.
 * Works with or without a TMDB key and caches strictly public metadata (never API keys or local paths).
 */
internal object AddonTitleEnricher {
    private const val CACHE_FILE = "addon_enrichment_cache.json"
    private const val HIT_TTL_MS = 24L * 60L * 60L * 1000L
    private const val MISS_TTL_MS = 10L * 60L * 1000L
    private const val MAX_DISK_ENTRIES = 200

    private val memory = ConcurrentHashMap<String, AddonTitleMetadata>()
    private val inFlight = ConcurrentHashMap<String, CompletableDeferred<AddonTitleMetadata?>>()
    private val fetchGate = Mutex()
    private val diskMutex = Mutex()
    @Volatile
    private var diskLoaded = false
    @Volatile
    private var lastSavedSignature = 0

    @Volatile var lastMdblistStatus: String = "idle"
        private set
    @Volatile var lastFanartStatus: String = "idle"
        private set
    @Volatile var lastOmdbStatus: String = "idle"
        private set

    fun peek(imdbId: String?): AddonTitleMetadata? {
        val id = imdbId?.takeIf(imdbPattern::matches) ?: return null
        return memory[id]
    }

    suspend fun fetch(
        context: Context,
        imdbId: String?,
        isSeries: Boolean,
        config: AddonConfig = ApiKeyStore.snapshot(),
    ): AddonTitleMetadata? = withContext(Dispatchers.IO) {
        val id = imdbId?.trim()?.takeIf(imdbPattern::matches) ?: return@withContext null
        val wantFanart = config.hasFanart
        val wantMdblist = config.hasMdblist
        val wantOmdb = config.hasOmdb
        if (!wantFanart && !wantMdblist && !wantOmdb) return@withContext null

        ensureDiskLoaded(context.applicationContext)
        val now = System.currentTimeMillis()
        val cached = memory[id]
        if (cached != null) {
            val age = now - cached.fetchedAtMs
            val hasData = cached.logoUrl != null || cached.backdropUrl != null || cached.ratings.isNotEmpty() || cached.awards != null
            if (hasData && age < HIT_TTL_MS) return@withContext cached
            if (!hasData && age < MISS_TTL_MS) return@withContext cached
        }

        if (!SharedMetadataHttp.isOnline(context.applicationContext)) return@withContext cached

        val existing = inFlight[id]
        if (existing != null) {
            SharedMetadataHttp.statsFor("mdblist").coalesced.incrementAndGet()
            return@withContext existing.await()
        }
        val deferred = CompletableDeferred<AddonTitleMetadata?>()
        val racer = inFlight.putIfAbsent(id, deferred)
        if (racer != null) {
            SharedMetadataHttp.statsFor("mdblist").coalesced.incrementAndGet()
            return@withContext racer.await()
        }

        try {
            val result = fetchGate.withLock {
                var logoUrl: String? = cached?.logoUrl
                var backdropUrl: String? = cached?.backdropUrl
                var posterUrl: String? = cached?.posterUrl
                var thumbUrl: String? = cached?.thumbUrl
                var awards: String? = cached?.awards
                // Seed from cached ratings so TTL expiry never wipes existing scores to empty.
                val ratings = LinkedHashMap<String, AddonRatingEntry>()
                cached?.ratings?.forEach { r ->
                    ratings[normalizeRatingSource(r.source)] = r.copy(source = normalizeRatingSource(r.source))
                }

                // Fanart.tv v3.2: movies via IMDb tt-ID directly; TV via TVmaze-resolved TVDB ID.
                if (wantFanart) {
                    val json = if (!isSeries) {
                        fetchFanartMovieByImdb(id, config.fanartPersonalKey, config.fanartProjectKey)
                    } else {
                        val tvdbId = runCatching {
                            TvmazeApiClient.lookupByImdb(id)?.optJSONObject("externals")?.optInt("thetvdb", -1)?.takeIf { it > 0 }
                        }.getOrNull()
                        if (tvdbId != null) {
                            lastFanartStatus = "tv_tvdb"
                            FanartApiClient.fetchTv(tvdbId, config.fanartPersonalKey, config.fanartProjectKey)
                        } else null
                    }
                    if (json != null) {
                        FanartApiClient.pickBestClearLogo(json, isTv = isSeries)?.let(::approvedAddonArtwork)?.let { logoUrl = it }
                        FanartApiClient.pickBestBackdrop(json, isTv = isSeries)?.let(::approvedAddonArtwork)?.let { backdropUrl = it }
                        FanartApiClient.pickBestThumb(json, isTv = isSeries)?.let(::approvedAddonArtwork)?.let { thumbUrl = it }
                    }
                }

                // MDBList /imdb/{movie|show}/ accepts IMDb tt-IDs directly (no TMDB key required).
                if (wantMdblist) {
                    val entry = fetchMdblistByImdb(id, isSeries, config.mdblistKey)
                    entry.forEach { r ->
                        val normalized = normalizeRatingSource(r.source)
                        ratings[normalized] = r.copy(source = normalized)
                    }
                }

                // OMDb accepts IMDb tt-IDs directly for awards + fallback scores.
                if (wantOmdb) {
                    val omdb = runCatching { OmdbApiClient.fetchByImdbId(id, config.omdbKey) }.getOrNull()
                    lastOmdbStatus = if (omdb != null) "ok" else "empty"
                    omdb?.awards?.let { awards = it }
                    if (omdb?.rtCriticsScore != null && !ratings.containsKey("Rotten Tomatoes")) {
                        val rt = omdb.rtCriticsScore
                        ratings["Rotten Tomatoes"] = AddonRatingEntry("Rotten Tomatoes", "$rt%", if (rt >= 60) 0xFFFA320A else 0xFF6EC23E, note = "OMDb")
                    }
                    if (omdb?.metascore != null && !ratings.containsKey("Metacritic")) {
                        val mc = omdb.metascore
                        ratings["Metacritic"] = AddonRatingEntry("Metacritic", "$mc", if (mc >= 61) 0xFF66CC33 else if (mc >= 40) 0xFFFFCC33 else 0xFFFF453A, note = "OMDb")
                    }
                    if (omdb?.imdbRating != null && !ratings.containsKey("IMDb")) {
                        ratings["IMDb"] = AddonRatingEntry("IMDb", String.format(Locale.US, "%.1f", omdb.imdbRating), 0xFFF5C518, note = "OMDb")
                    }
                }

                val merged = AddonTitleMetadata(
                    imdbId = id,
                    logoUrl = logoUrl,
                    backdropUrl = backdropUrl,
                    posterUrl = posterUrl,
                    thumbUrl = thumbUrl,
                    ratings = ratings.values.toList(),
                    awards = awards,
                    fetchedAtMs = now,
                )
                memory[id] = merged
                saveDiskCache(context.applicationContext)
                merged
            }
            deferred.complete(result)
            result
        } catch (t: Throwable) {
            deferred.complete(cached)
            cached
        } finally {
            inFlight.remove(id, deferred)
        }
    }

    internal fun normalizeRatingSource(source: String): String =
        if (source.equals("RT", ignoreCase = true) || source.equals("tomatoes", ignoreCase = true)) {
            "Rotten Tomatoes"
        } else {
            source
        }

    private fun fetchFanartMovieByImdb(imdbId: String, personalKey: String, projectKey: String): JSONObject? =
        runCatching {
            val headers = buildMap {
                put("Accept", "application/json")
                put("client-key", personalKey.trim())
                if (projectKey.isNotBlank()) put("api-key", projectKey.trim())
            }
            val res = SharedMetadataHttp.getBounded(
                url = "https://webservice.fanart.tv/v3.2/movies/$imdbId",
                provider = "fanart",
                headers = headers,
            )
            lastFanartStatus = "http_${res.code}"
            if (res.code in 200..299) JSONObject(res.body) else null
        }.onFailure { lastFanartStatus = "err" }.getOrNull()

    private fun fetchMdblistByImdb(imdbId: String, isSeries: Boolean, apiKey: String): List<AddonRatingEntry> =
        runCatching {
            val endpoint = if (isSeries) "show" else "movie"
            val encKey = URLEncoder.encode(apiKey.trim(), "UTF-8")
            val body = JSONObject().put("ids", JSONArray().put(imdbId)).toString()
            val res = SharedMetadataHttp.postJsonBounded(
                url = "https://api.mdblist.com/imdb/$endpoint/?apikey=$encKey",
                provider = "mdblist",
                jsonBody = body,
                headers = mapOf("Accept" to "application/json"),
            )
            lastMdblistStatus = "http_${res.code}"
            if (res.code !in 200..299) return@runCatching emptyList()
            val arr = JSONArray(res.body)
            val item = arr.optJSONObject(0) ?: return@runCatching emptyList()
            parseMdblistRatings(item)
        }.onFailure { lastMdblistStatus = "err" }.getOrDefault(emptyList())

    internal fun parseMdblistRatings(item: JSONObject): List<AddonRatingEntry> {
        val out = mutableListOf<AddonRatingEntry>()
        val ratings = item.optJSONArray("ratings") ?: return out
        for (i in 0 until ratings.length()) {
            val r = ratings.optJSONObject(i) ?: continue
            val value = r.optDouble("value", Double.NaN).takeUnless { it.isNaN() || it <= 0.0 } ?: continue
            val votes = r.optInt("votes", -1).takeIf { it > 0 }?.toLong()
            when (r.optString("source").lowercase(Locale.ROOT)) {
                "imdb" -> out += AddonRatingEntry("IMDb", String.format(Locale.US, "%.1f", value), 0xFFF5C518, votes, "MDBList")
                "tomatoes" -> {
                    val pct = value.toInt()
                    val stateNote = when {
                        pct >= 75 && (votes ?: 0L) >= 40L -> "Certified Fresh"
                        pct >= 60 -> "Fresh"
                        else -> "Rotten"
                    }
                    out += AddonRatingEntry("Rotten Tomatoes", "$pct%", if (pct >= 60) 0xFFFA320A else 0xFF8E9B3A, votes, stateNote)
                }
                "tomatoesaudience" -> {
                    val pct = value.toInt()
                    out += AddonRatingEntry("Audience", "$pct%", if (pct >= 60) 0xFFFF9F0A else 0xFF8E8E93, votes, "Popcornmeter")
                }
                "metacritic" -> {
                    val score = value.toInt()
                    out += AddonRatingEntry("Metacritic", "$score", if (score >= 61) 0xFF66CC33 else if (score >= 40) 0xFFFFCC33 else 0xFFFF453A, votes, "MDBList")
                }
                "letterboxd" -> out += AddonRatingEntry("Letterboxd", String.format(Locale.US, "%.1f", value), 0xFF00E054, votes, "MDBList")
                "trakt" -> out += AddonRatingEntry("Trakt", "${value.toInt()}%", 0xFFED1C24, votes, "MDBList")
                "tmdb" -> out += AddonRatingEntry("TMDB", String.format(Locale.US, "%.1f", value), 0xFF01B4E4, votes, "MDBList")
            }
        }
        return out
    }

    private fun ensureDiskLoaded(context: Context) {
        if (diskLoaded) return
        synchronized(this) {
            if (diskLoaded) return
            diskLoaded = true
            runCatching {
                val file = File(context.noBackupFilesDir, CACHE_FILE)
                if (!file.isFile || file.length() > 256 * 1024) return@runCatching
                val root = JSONObject(file.readText(Charsets.UTF_8))
                val keys = root.keys()
                while (keys.hasNext()) {
                    val id = keys.next()
                    if (!imdbPattern.matches(id)) continue
                    val obj = root.optJSONObject(id) ?: continue
                    val ratingsArr = obj.optJSONArray("ratings") ?: JSONArray()
                    val ratings = buildList {
                        for (i in 0 until ratingsArr.length()) {
                            val r = ratingsArr.optJSONObject(i) ?: continue
                            add(
                                AddonRatingEntry(
                                    source = normalizeRatingSource(r.optString("s")),
                                    scoreText = r.optString("v"),
                                    accentHex = r.optLong("c", 0xFFF5C518),
                                    voteCount = r.optLong("n", -1L).takeIf { it > 0L },
                                    note = r.optString("t").takeIf { it.isNotBlank() },
                                ),
                            )
                        }
                    }
                    memory[id] = AddonTitleMetadata(
                        imdbId = id,
                        logoUrl = approvedAddonArtwork(obj.optString("logo").takeIf { it.isNotBlank() }),
                        backdropUrl = approvedAddonArtwork(obj.optString("backdrop").takeIf { it.isNotBlank() }),
                        posterUrl = approvedAddonArtwork(obj.optString("poster").takeIf { it.isNotBlank() }),
                        thumbUrl = approvedAddonArtwork(obj.optString("thumb").takeIf { it.isNotBlank() }),
                        ratings = ratings,
                        awards = obj.optString("awards").takeIf { it.isNotBlank() },
                        fetchedAtMs = obj.optLong("at", 0L),
                    )
                }
            }
        }
    }

    private suspend fun saveDiskCache(context: Context) {
        diskMutex.withLock {
            runCatching {
                val lru = memory.entries
                    .sortedByDescending { it.value.fetchedAtMs }
                    .take(MAX_DISK_ENTRIES)
                val sig = lru.hashCode()
                if (sig == lastSavedSignature) return@runCatching
                val root = JSONObject()
                lru.forEach { (id, m) ->
                    val obj = JSONObject().apply {
                        m.logoUrl?.let { put("logo", it) }
                        m.backdropUrl?.let { put("backdrop", it) }
                        m.posterUrl?.let { put("poster", it) }
                        m.thumbUrl?.let { put("thumb", it) }
                        m.awards?.let { put("awards", it) }
                        put("at", m.fetchedAtMs)
                        put(
                            "ratings",
                            JSONArray().apply {
                                m.ratings.forEach { r ->
                                    put(
                                        JSONObject().apply {
                                            put("s", r.source)
                                            put("v", r.scoreText)
                                            put("c", r.accentHex)
                                            r.voteCount?.let { put("n", it) }
                                            r.note?.let { put("t", it) }
                                        },
                                    )
                                }
                            },
                        )
                    }
                    root.put(id, obj)
                }
                val target = File(context.noBackupFilesDir, CACHE_FILE)
                val tmp = File(context.noBackupFilesDir, "$CACHE_FILE.tmp")
                tmp.writeText(root.toString(), Charsets.UTF_8)
                if (tmp.renameTo(target)) {
                    lastSavedSignature = sig
                } else {
                    target.writeText(root.toString(), Charsets.UTF_8)
                    tmp.delete()
                    lastSavedSignature = sig
                }
            }
        }
    }

    private val imdbPattern = Regex("tt[0-9]{5,12}")
}

@Composable
internal fun rememberAddonTitleMetadata(imdbId: String?, isSeries: Boolean): AddonTitleMetadata? {
    val context = LocalContext.current.applicationContext
    val config by ApiKeyStore.config.collectAsState()
    val state by produceState(
        initialValue = AddonTitleEnricher.peek(imdbId),
        imdbId, isSeries, config.fanartEnabled, config.fanartPersonalKey, config.fanartProjectKey,
        config.mdblistEnabled, config.mdblistKey, config.omdbEnabled, config.omdbKey,
    ) {
        if (imdbId != null) {
            value = AddonTitleEnricher.fetch(context, imdbId, isSeries, config) ?: value
        }
    }
    return state
}
