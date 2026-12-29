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
import com.mangoloads.player.ui.library.approvedAddonArtwork
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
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
    private const val TIMEOUT_MS = 10_000

    private val memory = ConcurrentHashMap<String, AddonTitleMetadata>()
    @Volatile
    private var diskLoaded = false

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

        var logoUrl: String? = cached?.logoUrl
        var backdropUrl: String? = cached?.backdropUrl
        var posterUrl: String? = cached?.posterUrl
        var awards: String? = cached?.awards
        val ratings = LinkedHashMap<String, AddonRatingEntry>()

        // Fanart.tv v3.2 accepts IMDb tt-IDs directly for movies (no TMDB key required).
        if (wantFanart && !isSeries) {
            val json = fetchFanartMovieByImdb(id, config.fanartPersonalKey, config.fanartProjectKey)
            if (json != null) {
                FanartApiClient.pickBestClearLogo(json, isTv = false)?.let(::approvedAddonArtwork)?.let { logoUrl = it }
                FanartApiClient.pickBestBackdrop(json, isTv = false)?.let(::approvedAddonArtwork)?.let { backdropUrl = it }
                FanartApiClient.pickBestThumb(json, isTv = false)?.let(::approvedAddonArtwork)?.let { posterUrl = posterUrl ?: it }
            }
        }

        // MDBList /imdb/{movie|show}/ accepts IMDb tt-IDs directly (no TMDB key required).
        if (wantMdblist) {
            val entry = fetchMdblistByImdb(id, isSeries, config.mdblistKey)
            entry.forEach { ratings[it.source] = it }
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
            ratings = ratings.values.toList(),
            awards = awards,
            fetchedAtMs = now,
        )
        memory[id] = merged
        saveDiskCache(context.applicationContext)
        merged
    }

    private fun fetchFanartMovieByImdb(imdbId: String, personalKey: String, projectKey: String): JSONObject? =
        runCatching {
            val conn = (URL("https://webservice.fanart.tv/v3.2/movies/$imdbId").openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                setRequestProperty("Accept", "application/json")
                setRequestProperty("client-key", personalKey.trim())
                if (projectKey.isNotBlank()) setRequestProperty("api-key", projectKey.trim())
            }
            try {
                lastFanartStatus = "http_${conn.responseCode}"
                if (conn.responseCode in 200..299) {
                    JSONObject(conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() })
                } else null
            } finally {
                conn.disconnect()
            }
        }.onFailure { lastFanartStatus = "err" }.getOrNull()

    private fun fetchMdblistByImdb(imdbId: String, isSeries: Boolean, apiKey: String): List<AddonRatingEntry> =
        runCatching {
            val endpoint = if (isSeries) "show" else "movie"
            val encKey = URLEncoder.encode(apiKey.trim(), "UTF-8")
            val body = JSONObject().put("ids", JSONArray().put(imdbId)).toString()
            val conn = (URL("https://api.mdblist.com/imdb/$endpoint/?apikey=$encKey").openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                setRequestProperty("Accept", "application/json")
                setRequestProperty("Content-Type", "application/json")
            }
            try {
                conn.outputStream.bufferedWriter(Charsets.UTF_8).use { it.write(body) }
                lastMdblistStatus = "http_${conn.responseCode}"
                if (conn.responseCode !in 200..299) return@runCatching emptyList()
                val raw = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                val arr = JSONArray(raw)
                val item = arr.optJSONObject(0) ?: return@runCatching emptyList()
                parseMdblistRatings(item)
            } finally {
                conn.disconnect()
            }
        }.onFailure { lastMdblistStatus = "err" }.getOrDefault(emptyList())

    private fun parseMdblistRatings(item: JSONObject): List<AddonRatingEntry> {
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
                    out += AddonRatingEntry("RT", "$pct%", if (pct >= 60) 0xFFFA320A else 0xFF8E9B3A, votes, "Rotten Tomatoes")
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
                                    source = r.optString("s"),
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
                        ratings = ratings,
                        awards = obj.optString("awards").takeIf { it.isNotBlank() },
                        fetchedAtMs = obj.optLong("at", 0L),
                    )
                }
            }
        }
    }

    private fun saveDiskCache(context: Context) {
        runCatching {
            val root = JSONObject()
            memory.entries.take(200).forEach { (id, m) ->
                val obj = JSONObject().apply {
                    m.logoUrl?.let { put("logo", it) }
                    m.backdropUrl?.let { put("backdrop", it) }
                    m.posterUrl?.let { put("poster", it) }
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
            File(context.noBackupFilesDir, CACHE_FILE).writeText(root.toString(), Charsets.UTF_8)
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
        imdbId, isSeries, config.fanartEnabled, config.fanartPersonalKey, config.mdblistEnabled, config.mdblistKey, config.omdbEnabled, config.omdbKey,
    ) {
        if (imdbId != null) {
            value = AddonTitleEnricher.fetch(context, imdbId, isSeries, config) ?: value
        }
    }
    return state
}
