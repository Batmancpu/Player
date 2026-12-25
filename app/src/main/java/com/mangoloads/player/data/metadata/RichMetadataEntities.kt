package com.mangoloads.player.data.metadata

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase

@Entity(
    tableName = "local_media_files",
    primaryKeys = ["fileFingerprint"],
    indices = [Index(value = ["mediaGroupKey"]), Index(value = ["metadataFetchState"])],
)
internal data class LocalMediaFileEntity(
    val fileFingerprint: String,
    val canonicalPathOrUri: String,
    val fileName: String,
    val folderPath: String,
    val fileSizeBytes: Long,
    val lastModifiedMs: Long,
    val mediaGroupKey: String? = null,
    val canonicalMediaId: String? = null,
    val tmdbId: Int? = null,
    val mediaType: String? = null,
    val seasonNumber: Int? = null,
    val episodeNumber: Int? = null,
    val metadataSyncStatus: String = SYNC_NEW,
    val metadataFetchState: String = FETCH_PENDING,
    val lastAttemptMs: Long = 0L,
    val lastFetchAttemptMs: Long = 0L,
    val retryCount: Int = 0,
    val fetchRetryCount: Int = 0,
    val videoWidth: Int = 0,
    val videoHeight: Int = 0,
    val videoCodec: String? = null,
    val hdrFormat: String? = null,
    val fps: Float? = null,
    val videoBitrate: Long? = null,
    val audioCodec: String? = null,
    val audioChannels: Int? = null,
    val audioLanguagesJson: String? = null,
    val hasEmbeddedSubtitles: Boolean = false,
    val hasSidecarSubtitles: Boolean = false,
    val chaptersJson: String? = null,
) {
    companion object {
        const val SYNC_NEW = "NEW"
        const val SYNC_COMPLETE = "COMPLETE"
        const val SYNC_NO_MATCH = "NO_MATCH"
        const val SYNC_TRANSIENT_ERROR = "TRANSIENT_ERROR"

        const val FETCH_PENDING = "PENDING"
        const val FETCH_SUCCESS = "SUCCESS"
        const val FETCH_NOT_FOUND = "NOT_FOUND"
        const val FETCH_FAILED_RETRY = "FAILED_RETRY"
    }
}

@Entity(
    tableName = "rich_metadata",
    primaryKeys = ["tmdbId", "mediaType"],
)
internal data class RichMetadataEntity(
    val tmdbId: Int,
    val mediaType: String, // "movie" | "tv"
    val imdbId: String? = null,
    val tvdbId: Int? = null,
    val wikidataId: String? = null,
    val title: String,
    val originalTitle: String? = null,
    val tagline: String? = null,
    val overview: String? = null,
    val spoilerFreeHook: String? = null,
    val releaseDate: String? = null,
    val releaseYear: Int? = null,
    val runtimeMinutes: Int? = null,
    val status: String? = null,
    val certification: String? = null,
    val budget: Long? = null,
    val revenue: Long? = null,
    val genresJson: String? = null,
    val keywordsJson: String? = null,
    val spokenLanguagesJson: String? = null,
    val productionCountriesJson: String? = null,
    val productionCompaniesJson: String? = null,
    val collectionId: Int? = null,
    val collectionName: String? = null,
    val collectionPosterLocalPath: String? = null,
    val collectionBackdropLocalPath: String? = null,
    val selectedPosterLocalPath: String? = null,
    val selectedPosterUrl: String? = null,
    val selectedBackdropLocalPath: String? = null,
    val selectedBackdropUrl: String? = null,
    val selectedClearLogoLocalPath: String? = null,
    val selectedClearLogoUrl: String? = null,
    val selectedLandscapeThumbLocalPath: String? = null,
    val dominantColorInt: Int? = null,
    val vibrantColorInt: Int? = null,
    val darkMutedColorInt: Int? = null,
    val allPostersJson: String? = null,
    val allBackdropsJson: String? = null,
    val allLogosJson: String? = null,
    val allThumbsJson: String? = null,
    val trailersJson: String? = null,
    val imdbRating: Float? = null,
    val imdbVotes: Int? = null,
    val rtCriticsScore: Int? = null,
    val rtCriticsState: String? = null,
    val rtAudienceScore: Int? = null,
    val metacriticScore: Int? = null,
    val letterboxdRating: Float? = null,
    val traktScore: Int? = null,
    val tmdbRating: Float? = null,
    val allRatingsJson: String? = null,
    val awardsText: String? = null,
    val boxOfficeText: String? = null,
    val wikiSummary: String? = null,
    val wikiProduction: String? = null,
    val wikiReception: String? = null,
    val wikiLegacy: String? = null,
    val rawTmdbJson: String? = null,
    val rawFanartJson: String? = null,
    val rawMdblistJson: String? = null,
    val rawOmdbJson: String? = null,
    val rawWikiJson: String? = null,
    val cinemetaDone: Boolean = false,
    val tvmazeDone: Boolean = false,
    val fanartDone: Boolean = false,
    val mdblistDone: Boolean = false,
    val wikiDone: Boolean = false,
    val traktDone: Boolean = false,
    val tmdbDone: Boolean = false,
    val omdbDone: Boolean = false,
    val updatedAtMs: Long = 0L,
)

@Entity(tableName = "persons", primaryKeys = ["personId"])
internal data class PersonEntity(
    val personId: Int,
    val name: String,
    val profileUrl: String? = null,
    val profileLocalPath: String? = null,
    val sanitizedBiography: String? = null,
    val birthday: String? = null,
    val deathday: String? = null,
    val placeOfBirth: String? = null,
    val knownForDepartment: String? = null,
    val bioFetched: Boolean = false,
)

@Entity(
    tableName = "media_credits",
    primaryKeys = ["tmdbMediaId", "mediaType", "personId", "roleType"],
    indices = [Index(value = ["personId"])],
)
internal data class MediaCreditCrossRef(
    val tmdbMediaId: Int,
    val mediaType: String,
    val personId: Int,
    val roleType: String, // "CAST" | "CREW"
    val characterOrJob: String? = null,
    val department: String? = null,
    val displayOrder: Int = 0,
)

@Entity(
    tableName = "episode_metadata",
    primaryKeys = ["showTmdbId", "seasonNumber", "episodeNumber"],
)
internal data class EpisodeMetadataEntity(
    val showTmdbId: Int,
    val seasonNumber: Int,
    val episodeNumber: Int,
    val title: String? = null,
    val overview: String? = null,
    val airDate: String? = null,
    val runtimeMinutes: Int? = null,
    val stillUrl: String? = null,
    val stillLocalPath: String? = null,
    val voteAverage: Float? = null,
)

@Entity(tableName = "folder_rules", primaryKeys = ["folderPath"])
internal data class FolderRuleEntity(
    val folderPath: String,
    val mode: String, // "INCLUDE" | "EXCLUDE"
)

@Dao
internal interface RichMetadataDao {
    @Query("SELECT * FROM local_media_files")
    suspend fun allLocalFiles(): List<LocalMediaFileEntity>

    @Query(
        "SELECT * FROM local_media_files " +
            "WHERE metadataSyncStatus = 'NEW' " +
            "OR (metadataSyncStatus = 'TRANSIENT_ERROR' AND retryCount < 3 AND (:nowMs - lastAttemptMs) > 3600000)",
    )
    suspend fun getFilesNeedingFetch(nowMs: Long): List<LocalMediaFileEntity>

    @Query("SELECT * FROM local_media_files WHERE fileFingerprint = :fingerprint LIMIT 1")
    suspend fun getFileByFingerprint(fingerprint: String): LocalMediaFileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLocalFiles(files: List<LocalMediaFileEntity>)

    @Query("DELETE FROM local_media_files WHERE fileFingerprint IN (:fingerprints)")
    suspend fun deleteLocalFiles(fingerprints: List<String>)

    @Query("SELECT * FROM rich_metadata WHERE tmdbId = :tmdbId AND mediaType = :mediaType LIMIT 1")
    suspend fun getMetadata(tmdbId: Int, mediaType: String): RichMetadataEntity?

    @Query("SELECT * FROM rich_metadata WHERE imdbId = :imdbId LIMIT 1")
    suspend fun getMetadataByImdbId(imdbId: String): RichMetadataEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMetadata(entity: RichMetadataEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPersons(persons: List<PersonEntity>)

    @Query("SELECT * FROM persons WHERE personId = :personId LIMIT 1")
    suspend fun getPerson(personId: Int): PersonEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCredits(credits: List<MediaCreditCrossRef>)

    @Query("SELECT DISTINCT r.* FROM rich_metadata r INNER JOIN media_credits c ON r.tmdbId = c.tmdbMediaId AND r.mediaType = c.mediaType WHERE c.personId = :personId")
    suspend fun getLibraryTitlesForPerson(personId: Int): List<RichMetadataEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEpisodes(episodes: List<EpisodeMetadataEntity>)

    @Query("SELECT * FROM episode_metadata WHERE showTmdbId = :showTmdbId AND seasonNumber = :seasonNumber ORDER BY episodeNumber ASC")
    suspend fun getEpisodesForSeason(showTmdbId: Int, seasonNumber: Int): List<EpisodeMetadataEntity>

    @Query("SELECT * FROM folder_rules")
    suspend fun getFolderRules(): List<FolderRuleEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFolderRule(rule: FolderRuleEntity)
}

@Database(
    entities = [
        LocalMediaFileEntity::class,
        RichMetadataEntity::class,
        PersonEntity::class,
        MediaCreditCrossRef::class,
        EpisodeMetadataEntity::class,
        FolderRuleEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
internal abstract class RichMetadataDatabase : RoomDatabase() {
    abstract fun dao(): RichMetadataDao

    companion object {
        @Volatile
        private var instance: RichMetadataDatabase? = null

        fun get(context: Context): RichMetadataDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    RichMetadataDatabase::class.java,
                    "player-rich-metadata.db",
                ).build().also { instance = it }
            }
    }
}
