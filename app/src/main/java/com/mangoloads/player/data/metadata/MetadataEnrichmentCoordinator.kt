package com.mangoloads.player.data.metadata

import android.content.Context
import com.mangoloads.player.data.addons.ApiKeyStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Orchestrates delta-only metadata enrichment across all configured providers:
 * TMDB -> Fanart.tv v3.2 -> MDBList batch -> OMDb -> Wikipedia -> ArtworkDiskCache -> Room.
 */
internal object MetadataEnrichmentCoordinator {
    suspend fun enrichDelta(
        context: Context,
        pendingFiles: List<LocalMediaFileEntity>,
    ): Int = withContext(Dispatchers.IO) {
        if (pendingFiles.isEmpty()) return@withContext 0
        val config = ApiKeyStore.load(context)
        val hasAnyProvider = config.hasTmdb || config.hasFanart || config.hasMdblist || config.hasOmdb || config.wikipediaEnabled
        if (!hasAnyProvider) return@withContext 0

        val dao = RichMetadataDatabase.get(context).dao()
        val now = System.currentTimeMillis()
        var enrichedCount = 0

        val grouped = pendingFiles.groupBy { file ->
            val parsed = ReleaseFilenameParser.parse(file.fileName)
            Triple(parsed.title.lowercase(), parsed.year, parsed.isTv)
        }

        val matchedMovies = mutableListOf<Int>()
        val matchedShows = mutableListOf<Int>()
        val pendingEntities = mutableListOf<RichMetadataEntity>()

        for ((_, files) in grouped) {
            val sample = files.first()
            val parsed = ReleaseFilenameParser.parse(sample.fileName)
            val results = TmdbApiClient.search(config.tmdbKey, parsed.title, parsed.year, parsed.isTv)
            val hit = results.firstOrNull() ?: continue
            val tmdbId = hit.optInt("id", -1).takeIf { it > 0 } ?: continue
            val mediaType = if (parsed.isTv) "tv" else "movie"

            val detail = if (parsed.isTv) {
                TmdbApiClient.fetchTvDetail(config.tmdbKey, tmdbId)
            } else {
                TmdbApiClient.fetchMovieDetail(config.tmdbKey, tmdbId)
            } ?: continue

            val extIds = detail.optJSONObject("external_ids")
            val imdbId = extIds?.optString("imdb_id")?.takeIf { it.isNotBlank() }
            val tvdbId = extIds?.optInt("tvdb_id", -1)?.takeIf { it > 0 }
            val wikidataId = extIds?.optString("wikidata_id")?.takeIf { it.isNotBlank() }

            val fanartJson = if (config.hasFanart) {
                if (parsed.isTv) {
                    FanartApiClient.fetchTv(tvdbId, config.fanartPersonalKey, config.fanartProjectKey)
                } else {
                    FanartApiClient.fetchMovie(tmdbId, config.fanartPersonalKey, config.fanartProjectKey)
                }
            } else {
                null
            }

            val posterUrl = TmdbApiClient.posterUrl(detail.optString("poster_path"))
            val backdropUrl = FanartApiClient.pickBestBackdrop(fanartJson, parsed.isTv)
                ?: TmdbApiClient.pickBestTextlessBackdrop(detail.optJSONObject("images"))
                ?: TmdbApiClient.backdropUrl(detail.optString("backdrop_path"))
            val clearLogoUrl = FanartApiClient.pickBestClearLogo(fanartJson, parsed.isTv)
                ?: TmdbApiClient.pickBestLogo(detail.optJSONObject("images"))

            val posterLocal = ArtworkDiskCache.downloadIfMissing(context, "posters", "${mediaType}_$tmdbId", posterUrl)
            val backdropLocal = ArtworkDiskCache.downloadIfMissing(context, "backdrops", "${mediaType}_$tmdbId", backdropUrl)
            val logoLocal = ArtworkDiskCache.downloadIfMissing(context, "logos", "${mediaType}_$tmdbId", clearLogoUrl)
            val palette = ArtworkDiskCache.extractPaletteColors(posterLocal ?: backdropLocal)

            val title = if (parsed.isTv) detail.optString("name") else detail.optString("title")
            val overview = MetadataSanitizer.sanitizeText(detail.optString("overview"))
            val tagline = MetadataSanitizer.sanitizeText(detail.optString("tagline"))

            val omdb = if (config.hasOmdb) OmdbApiClient.fetchByImdbId(imdbId, config.omdbKey) else null
            val wiki = if (config.wikipediaEnabled) {
                WikipediaApiClient.fetchEditorial(title, parsed.year, parsed.isTv, wikidataId)
            } else {
                null
            }

            val entity = RichMetadataEntity(
                tmdbId = tmdbId,
                mediaType = mediaType,
                imdbId = imdbId,
                tvdbId = tvdbId,
                wikidataId = wikidataId,
                title = title,
                originalTitle = if (parsed.isTv) detail.optString("original_name") else detail.optString("original_title"),
                tagline = tagline,
                overview = overview,
                spoilerFreeHook = MetadataSanitizer.extractSpoilerFreeHook(tagline, overview),
                releaseDate = if (parsed.isTv) detail.optString("first_air_date") else detail.optString("release_date"),
                releaseYear = parsed.year,
                runtimeMinutes = if (parsed.isTv) null else detail.optInt("runtime", -1).takeIf { it > 0 },
                status = detail.optString("status").takeIf { it.isNotBlank() },
                certification = TmdbApiClient.pickCertification(detail, parsed.isTv),
                selectedPosterLocalPath = posterLocal,
                selectedPosterUrl = posterUrl,
                selectedBackdropLocalPath = backdropLocal,
                selectedBackdropUrl = backdropUrl,
                selectedClearLogoLocalPath = logoLocal,
                selectedClearLogoUrl = clearLogoUrl,
                dominantColorInt = palette.dominantColorInt,
                vibrantColorInt = palette.vibrantColorInt,
                darkMutedColorInt = palette.darkMutedColorInt,
                tmdbRating = detail.optDouble("vote_average", Double.NaN).takeUnless { it.isNaN() }?.toFloat(),
                imdbRating = omdb?.imdbRating,
                rtCriticsScore = omdb?.rtCriticsScore,
                metacriticScore = omdb?.metascore,
                awardsText = omdb?.awards,
                boxOfficeText = omdb?.boxOffice,
                wikiSummary = wiki?.summary,
                wikiProduction = wiki?.production,
                wikiReception = wiki?.reception,
                wikiLegacy = wiki?.legacy,
                rawTmdbJson = detail.toString(),
                rawFanartJson = fanartJson?.toString(),
                rawOmdbJson = omdb?.rawJson,
                rawWikiJson = wiki?.rawJson,
                updatedAtMs = now,
            )

            pendingEntities.add(entity)
            if (parsed.isTv) matchedShows.add(tmdbId) else matchedMovies.add(tmdbId)

            val groupKey = if (parsed.isTv && parsed.season != null && parsed.episode != null) {
                "tv_${tmdbId}_s${parsed.season}_e${parsed.episode}"
            } else {
                "${mediaType}_$tmdbId"
            }
            val updatedFiles = files.map {
                it.copy(
                    mediaGroupKey = groupKey,
                    tmdbId = tmdbId,
                    mediaType = mediaType,
                    seasonNumber = parsed.season,
                    episodeNumber = parsed.episode,
                    metadataFetchState = LocalMediaFileEntity.FETCH_SUCCESS,
                    lastFetchAttemptMs = now,
                )
            }
            dao.upsertLocalFiles(updatedFiles)
            enrichedCount += updatedFiles.size
        }

        // One single batch POST for movies and one for shows if MDBList is enabled.
        val movieRatings = if (config.hasMdblist && matchedMovies.isNotEmpty()) {
            MdblistApiClient.fetchBatch(config.mdblistKey, matchedMovies, isTv = false)
        } else {
            emptyMap()
        }
        val showRatings = if (config.hasMdblist && matchedShows.isNotEmpty()) {
            MdblistApiClient.fetchBatch(config.mdblistKey, matchedShows, isTv = true)
        } else {
            emptyMap()
        }

        pendingEntities.forEach { entity ->
            val mdb = if (entity.mediaType == "tv") showRatings[entity.tmdbId] else movieRatings[entity.tmdbId]
            val merged = if (mdb != null) {
                entity.copy(
                    imdbRating = mdb.imdbRating ?: entity.imdbRating,
                    imdbVotes = mdb.imdbVotes ?: entity.imdbVotes,
                    rtCriticsScore = mdb.rtCriticsScore ?: entity.rtCriticsScore,
                    rtCriticsState = mdb.rtCriticsState ?: entity.rtCriticsState,
                    rtAudienceScore = mdb.rtAudienceScore ?: entity.rtAudienceScore,
                    metacriticScore = mdb.metacriticScore ?: entity.metacriticScore,
                    letterboxdRating = mdb.letterboxdRating ?: entity.letterboxdRating,
                    traktScore = mdb.traktScore ?: entity.traktScore,
                    tmdbRating = mdb.tmdbRating ?: entity.tmdbRating,
                    rawMdblistJson = mdb.rawJson,
                )
            } else {
                entity
            }
            dao.upsertMetadata(merged)
        }

        enrichedCount
    }
}
