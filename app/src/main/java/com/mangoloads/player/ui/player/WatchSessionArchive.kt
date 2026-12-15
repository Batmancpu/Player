package com.mangoloads.player.ui.player

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.AtomicFile
import com.mangoloads.player.ui.library.RevisionBoundMovieWatchMetadata
import com.mangoloads.player.ui.library.ReplayCatalogueFacts
import com.mangoloads.player.ui.library.ReplayCatalogueFactsCodec
import com.mangoloads.player.ui.library.WatchPublicMatch
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.file.Files
import java.security.KeyStore
import java.util.UUID
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

internal data class WatchArchiveCheckpoint(
    val playedMs: Long,
    val closed: Boolean,
    val edition: WatchEditionIdentity? = null,
    val naturallyCompleted: Boolean = false,
    val movie: RevisionBoundMovieWatchMetadata? = null,
    val recordedAtEpochMs: Long? = null,
    val episode: WatchPublicMatch? = null,
    val catalogue: ReplayCatalogueFacts? = null,
) {
    init {
        require(playedMs >= 0L)
        require(!naturallyCompleted || (edition != null && playedMs > 0L))
        require(movie == null || (edition != null && !movie.match.identity.isSeries))
        require(episode == null || (movie == null && edition != null && playedMs > 0L &&
            episode.identity.isSeries && episode.identity.season != null && episode.identity.episode != null))
        require(catalogue == null || (playedMs > 0L && edition != null && (movie != null || episode != null)))
        require(recordedAtEpochMs == null || (edition != null && playedMs > 0L && isWatchObservationTime(recordedAtEpochMs)))
    }
}

/** Internal only. Never use these app-generated record IDs as provider/document IDs. */
internal data class WatchArchiveEntry(val sessionId: UUID, val checkpoint: WatchArchiveCheckpoint) {
    override fun toString(): String = "WatchArchiveEntry(redacted)"
}

/** Local history is independent of the selected tree, resume position and regenerable caches. */
internal object WatchSessionArchive {
    private const val DIRECTORY = "watch-history-v1"
    private const val KEYSTORE = "AndroidKeyStore"
    private const val KEY_ALIAS = "brrPlayer.watch-history.aes.v1"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val LEGACY_MAGIC = 0x42525731 // BRW1
    private const val EDITION_MAGIC = 0x42525732 // BRW2
    private const val COMPLETED_MAGIC = 0x42525733 // BRW3
    private const val MOVIE_MAGIC = 0x42525734 // BRW4
    private const val DATED_MAGIC = 0x42525735 // BRW5
    private const val EPISODE_MAGIC = 0x42525736 // BRW6
    private const val REPLAY_MAGIC = 0x42525737 // BRW7
    private const val IV_BYTES = 12
    private const val LEGACY_BODY_BYTES = 9
    private const val EDITION_BODY_BYTES = LEGACY_BODY_BYTES + WatchEditionIdentity.BYTE_COUNT
    private const val DATED_BODY_BYTES = EDITION_BODY_BYTES + 8
    private const val TAG_BITS = 128
    private const val HEADER_AND_TAG_BYTES = 4 + IV_BYTES + TAG_BITS / 8
    private const val REPLAY_FIELD_HEADER = 3 // identity kind and unsigned length
    private const val REPLAY_MIN_BODY = DATED_BODY_BYTES + REPLAY_FIELD_HEADER + 1 + 23
    private val REPLAY_MAX_BODY = DATED_BODY_BYTES + REPLAY_FIELD_HEADER +
        maxOf(WatchMovieRecordCodec.MAX_BYTES, WatchEpisodeRecordCodec.MAX_BYTES) + ReplayCatalogueFactsCodec.MAX_BYTES
    private val MAX_RECORD_BYTES = HEADER_AND_TAG_BYTES + REPLAY_MAX_BODY
    internal const val MAX_SNAPSHOT_RECORDS = 4_096
    private val mutableCompletionRevision = MutableStateFlow(0L)
    val completionRevision = mutableCompletionRevision.asStateFlow()
    private val gate = Mutex()
    private val recordName = Regex("[0-9a-f-]{36}\\.checkpoint(?:\\.bak|\\.new)?")

    /** Never replace unreadable history or reopen a finalized session. */
    suspend fun checkpoint(
        context: Context, id: UUID, update: WatchArchiveCheckpoint,
    ): WatchArchiveCheckpoint = withContext(Dispatchers.IO) {
        gate.withLock {
            val dir = archiveDirectory(context, create = true) ?: throw IOException("History storage unavailable")
            val target = recordFile(dir, id)
            val keyStore = openKeyStore()
            val previousBytes = readRecord(target)
            val key = findKey(keyStore) ?: run {
                val existing = dir.list() ?: throw IOException("History storage unavailable")
                if (previousBytes != null || existing.any(recordName::matches)) {
                    throw IOException("History key unavailable")
                }
                newKey()
            }
            val previous = previousBytes?.let { decode(it, key, id) }
            if (previous != null && previous.edition != update.edition) {
                throw IOException("History edition does not match this session")
            }
            if (previous?.closed == true) return@withLock previous
            val priorIdentity = previous?.movie?.match?.identity ?: previous?.episode?.identity
            val incomingIdentity = update.movie?.match?.identity ?: update.episode?.identity
            val merged = update.copy(
                playedMs = maxOf(update.playedMs, previous?.playedMs ?: 0L),
                naturallyCompleted = update.naturallyCompleted || previous?.naturallyCompleted == true,
                // The first proven public association is sticky, even across a later classification change.
                movie = previous?.movie ?: update.movie.takeIf { previous?.episode == null },
                episode = previous?.episode ?: update.episode.takeIf { previous?.movie == null },
                catalogue = previous?.catalogue ?: update.catalogue.takeIf { priorIdentity == null || priorIdentity == incomingIdentity },
                // An undated legacy record stays undated; a verified first observation is sticky.
                recordedAtEpochMs = if (previous != null) previous.recordedAtEpochMs else update.recordedAtEpochMs,
            )
            if (previous == merged) return@withLock merged
            val encoded = encode(merged, key, id)
            val output = target.startWrite()
            try {
                output.write(encoded)
                // AtomicFile reports some fsync/rename failures through Android logs.
                output.fd.sync()
                target.finishWrite(output)
            } catch (failure: IOException) {
                target.failWrite(output)
                throw failure
            }
            if (readRecord(target)?.contentEquals(encoded) != true) throw IOException("History write not committed")
            if (merged.naturallyCompleted && previous?.naturallyCompleted != true) {
                mutableCompletionRevision.value += 1L
            }
            merged
        }
    }

    /** Missing and corrupt are distinct; caller must surface inability to read, not reset history. */
    suspend fun load(context: Context, id: UUID): WatchArchiveCheckpoint? = withContext(Dispatchers.IO) {
        gate.withLock {
            val dir = archiveDirectory(context, create = false) ?: return@withLock null
            val contents = readRecord(recordFile(dir, id)) ?: return@withLock null
            val key = findKey(openKeyStore()) ?: throw IOException("History key unavailable")
            decode(contents, key, id)
        }
    }

    /**
     * Read one consistent authenticated view for local statistics/explicit backup. Refuse an
     * oversized or corrupt archive instead of silently presenting an incomplete history.
     * AtomicFile may recover a previously committed legacy .bak; uncommitted .new is not history.
     */
    suspend fun loadSnapshot(
        context: Context,
        limit: Int = MAX_SNAPSHOT_RECORDS,
    ): List<WatchArchiveEntry> = withContext(Dispatchers.IO) {
        require(limit in 1..MAX_SNAPSHOT_RECORDS)
        gate.withLock {
            val dir = archiveDirectory(context, create = false) ?: return@withLock emptyList()
            val ids = LinkedHashSet<UUID>()
            Files.newDirectoryStream(dir.toPath()).use { entries ->
                for (entry in entries) {
                    currentCoroutineContext().ensureActive()
                    val filename = entry.fileName.toString()
                    val stem = when {
                        filename.endsWith(".checkpoint.bak") -> filename.removeSuffix(".checkpoint.bak")
                        filename.endsWith(".checkpoint") -> filename.removeSuffix(".checkpoint")
                        else -> continue
                    }
                    if (stem.length != 36) continue
                    val id = runCatching { UUID.fromString(stem) }.getOrNull() ?: continue
                    if (id.toString() != stem) continue
                    if (ids.add(id) && ids.size > limit) throw IOException("History exceeds the snapshot limit")
                }
            }
            if (ids.isEmpty()) return@withLock emptyList()
            val key = findKey(openKeyStore()) ?: throw IOException("History key unavailable")
            ids.sorted().map { id ->
                currentCoroutineContext().ensureActive()
                val bytes = readRecord(recordFile(dir, id)) ?: throw IOException("History changed while reading")
                WatchArchiveEntry(id, decode(bytes, key, id))
            }
        }
    }

    /** The caller has proved the recorded, explicit Replay-reset receipt under the app gate. */
    internal suspend fun purgeConfirmedReplayHistory(context: Context) = withContext(Dispatchers.IO) {
        gate.withLock {
            val dir = archiveDirectory(context, create = false)
            val owned = dir?.let { directory ->
                Files.newDirectoryStream(directory.toPath()).use { entries ->
                    entries.filter { exactOwnedArchiveRecord.matches(it.fileName.toString()) }.toList()
                }
            }.orEmpty()
            if (owned.any { Files.isSymbolicLink(it) || !Files.isRegularFile(it) })
                throw IOException("Unexpected archive entry during history reset")
            for (entry in owned) Files.deleteIfExists(entry)
            if (owned.any { Files.exists(it) }) throw IOException("History reset did not remove the archive entries")
            mutableCompletionRevision.value += 1L
        }
    }

    private val exactOwnedArchiveRecord =
        Regex("[0-9a-f]{8}(?:-[0-9a-f]{4}){3}-[0-9a-f]{12}\\.checkpoint(?:\\.bak|\\.new)?")

    private fun archiveDirectory(context: Context, create: Boolean): File? {
        val root = context.applicationContext.noBackupFilesDir.canonicalFile
        val dir = File(root, DIRECTORY)
        if (Files.isSymbolicLink(dir.toPath()) || dir.canonicalFile != dir) throw IOException("Invalid history storage")
        if (!dir.exists() && !create) return null
        if (!dir.exists() && !dir.mkdir()) throw IOException("History storage unavailable")
        if (!dir.isDirectory) throw IOException("Invalid history storage")
        return dir
    }

    private fun recordFile(dir: File, id: UUID): AtomicFile {
        val file = File(dir, "$id.checkpoint")
        if (listOf(file, File(dir, "${file.name}.new"), File(dir, "${file.name}.bak")).any {
                Files.isSymbolicLink(it.toPath()) || (it.exists() && !it.isFile)
            }
        ) throw IOException("Invalid history record")
        return AtomicFile(file)
    }

    private fun readRecord(file: AtomicFile): ByteArray? {
        val input = try {
            file.openRead()
        } catch (failure: FileNotFoundException) {
            if (file.baseFile.exists() || File(file.baseFile.path + ".bak").exists()) throw failure
            return null
        }
        return input.use {
            val bytes = ByteArray(MAX_RECORD_BYTES + 1)
            var offset = 0
            while (offset < bytes.size) {
                val count = it.read(bytes, offset, bytes.size - offset)
                if (count < 0) break
                if (count == 0) throw IOException("History record read stalled")
                offset += count
            }
            if (offset !in (HEADER_AND_TAG_BYTES + LEGACY_BODY_BYTES)..MAX_RECORD_BYTES) {
                throw IOException("Unexpected history record size")
            }
            bytes.copyOf(offset)
        }
    }

    private fun openKeyStore(): KeyStore = KeyStore.getInstance(KEYSTORE).apply { load(null) }

    private fun findKey(store: KeyStore): SecretKey? {
        val key = store.getKey(KEY_ALIAS, null) ?: return null
        return key as? SecretKey ?: throw IOException("Invalid history key")
    }

    private fun newKey(): SecretKey = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE).apply {
        init(
            KeyGenParameterSpec.Builder(KEY_ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .setRandomizedEncryptionRequired(true)
                .build(),
        )
    }.generateKey()

    private fun aad(id: UUID, magic: Int): ByteArray = ByteBuffer.allocate(20).putInt(magic)
        .putLong(id.mostSignificantBits).putLong(id.leastSignificantBits).array()

    private fun encode(value: WatchArchiveCheckpoint, key: SecretKey, id: UUID): ByteArray {
        val movie = value.movie?.let(WatchMovieRecordCodec::encode)
        val episode = value.episode?.let(WatchEpisodeRecordCodec::encode)
        val catalogue = value.catalogue?.let(ReplayCatalogueFactsCodec::encode)
        val magic = when {
            catalogue != null -> REPLAY_MAGIC
            episode != null -> EPISODE_MAGIC
            value.recordedAtEpochMs != null -> DATED_MAGIC
            movie != null -> MOVIE_MAGIC
            value.naturallyCompleted -> COMPLETED_MAGIC
            value.edition != null -> EDITION_MAGIC
            else -> LEGACY_MAGIC
        }
        val baseSize = when (magic) {
            DATED_MAGIC, EPISODE_MAGIC, REPLAY_MAGIC -> DATED_BODY_BYTES
            LEGACY_MAGIC -> LEGACY_BODY_BYTES
            else -> EDITION_BODY_BYTES
        }
        val identityFields = movie ?: episode
        val size = baseSize + (identityFields?.size ?: 0) + (catalogue?.let { REPLAY_FIELD_HEADER + it.size } ?: 0)
        val flag = (if (value.closed) 1 else 0) or
            (if ((magic == MOVIE_MAGIC || magic == DATED_MAGIC || magic == EPISODE_MAGIC || magic == REPLAY_MAGIC) && value.naturallyCompleted) 2 else 0)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, key) // Let Android Keystore generate each random nonce.
        cipher.updateAAD(aad(id, magic))
        val iv = cipher.iv
        if (iv.size != IV_BYTES) throw IOException("Unsupported history nonce")
        val clear = ByteBuffer.allocate(size).putLong(value.playedMs)
            .put(flag.toByte())
        value.edition?.let { clear.put(it.bytes()) }
        if (magic == DATED_MAGIC || magic == EPISODE_MAGIC || magic == REPLAY_MAGIC)
            clear.putLong(value.recordedAtEpochMs ?: 0L)
        if (catalogue != null) {
            val factsIdentity = checkNotNull(identityFields)
            clear.put((if (movie != null) 1 else 2).toByte()).putShort(factsIdentity.size.toShort())
            clear.put(factsIdentity)
            clear.put(catalogue)
            catalogue.fill(0)
        } else identityFields?.let { clear.put(it) }
        identityFields?.fill(0)
        val plain = clear.array()
        return try {
            val encrypted = cipher.doFinal(plain)
            if (encrypted.size != size + TAG_BITS / 8) throw IOException("Unsupported history tag")
            ByteBuffer.allocate(HEADER_AND_TAG_BYTES + size).putInt(magic).put(iv).put(encrypted).array()
        } finally {
            plain.fill(0)
        }
    }

    private fun decode(value: ByteArray, key: SecretKey, id: UUID): WatchArchiveCheckpoint {
        val envelope = ByteBuffer.wrap(value)
        val magic = envelope.int
        val bodyBytes = when (magic) {
            LEGACY_MAGIC -> LEGACY_BODY_BYTES
            EDITION_MAGIC, COMPLETED_MAGIC -> EDITION_BODY_BYTES
            MOVIE_MAGIC -> (value.size - HEADER_AND_TAG_BYTES).takeIf {
                it in (EDITION_BODY_BYTES + 1)..(EDITION_BODY_BYTES + WatchMovieRecordCodec.MAX_BYTES)
            } ?: throw IOException("Invalid movie history size")
            DATED_MAGIC -> (value.size - HEADER_AND_TAG_BYTES).takeIf {
                it in DATED_BODY_BYTES..(DATED_BODY_BYTES + WatchMovieRecordCodec.MAX_BYTES)
            } ?: throw IOException("Invalid dated history size")
            EPISODE_MAGIC -> (value.size - HEADER_AND_TAG_BYTES).takeIf {
                it in (DATED_BODY_BYTES + WatchEpisodeRecordCodec.MIN_BYTES)..(DATED_BODY_BYTES + WatchEpisodeRecordCodec.MAX_BYTES)
            } ?: throw IOException("Invalid episode history size")
            REPLAY_MAGIC -> (value.size - HEADER_AND_TAG_BYTES).takeIf {
                it in REPLAY_MIN_BODY..REPLAY_MAX_BODY
            } ?: throw IOException("Invalid Replay history size")
            else -> throw IOException("Unsupported history record version")
        }
        if (value.size != HEADER_AND_TAG_BYTES + bodyBytes) throw IOException("Invalid history envelope")
        val iv = ByteArray(IV_BYTES).also { envelope.get(it) }
        val encrypted = ByteArray(envelope.remaining()).also { envelope.get(it) }
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(TAG_BITS, iv))
        cipher.updateAAD(aad(id, magic))
        val plain = cipher.doFinal(encrypted)
        return try {
            if (plain.size != bodyBytes) throw IOException("Invalid history data")
            val body = ByteBuffer.wrap(plain)
            val played = body.long
            val flag = body.get().toInt()
            val extendedFlags = magic == MOVIE_MAGIC || magic == DATED_MAGIC || magic == EPISODE_MAGIC || magic == REPLAY_MAGIC
            val flagsLimit = if (extendedFlags) 3 else 1
            val completed = magic == COMPLETED_MAGIC || (extendedFlags && (flag and 2) != 0)
            if (played < 0 || flag !in 0..flagsLimit || (completed && played == 0L)) {
                throw IOException("Invalid history checkpoint")
            }
            val edition = if (magic != LEGACY_MAGIC) {
                WatchEditionIdentity.fromDigest(ByteArray(WatchEditionIdentity.BYTE_COUNT).also { body.get(it) })
            } else null
            val date = if (magic == DATED_MAGIC || magic == EPISODE_MAGIC || magic == REPLAY_MAGIC) {
                val stamp = body.long
                if ((magic == EPISODE_MAGIC || magic == REPLAY_MAGIC) && stamp == 0L) null
                else stamp.takeIf(::isWatchObservationTime) ?: throw IOException("Invalid history observation time")
            } else null
            if (date != null && played == 0L) throw IOException("Dated history has no observed playback")
            if (magic == REPLAY_MAGIC) {
                if (played <= 0L) throw IOException("Replay history has no observed playback")
                val kind = body.get().toInt()
                val count = body.short.toInt() and 0xffff
                val minimum = if (kind == 2) WatchEpisodeRecordCodec.MIN_BYTES else 1
                val maximum = when (kind) {
                    1 -> WatchMovieRecordCodec.MAX_BYTES
                    2 -> WatchEpisodeRecordCodec.MAX_BYTES
                    else -> throw IOException("Invalid Replay identity kind")
                }
                if (count !in minimum..maximum || body.remaining() - count !in 23..ReplayCatalogueFactsCodec.MAX_BYTES)
                    throw IOException("Invalid Replay fields")
                val identity = ByteArray(count).also { body.get(it) }
                val facts = ByteArray(body.remaining()).also { body.get(it) }
                try {
                    return WatchArchiveCheckpoint(played, (flag and 1) != 0, edition, completed,
                        movie = if (kind == 1) WatchMovieRecordCodec.decode(identity) else null, recordedAtEpochMs = date,
                        episode = if (kind == 2) WatchEpisodeRecordCodec.decode(identity) else null,
                        catalogue = ReplayCatalogueFactsCodec.decode(facts))
                } finally {
                    identity.fill(0)
                    facts.fill(0)
                }
            }
            val movie = if (magic == MOVIE_MAGIC || (magic == DATED_MAGIC && body.hasRemaining())) {
                val fields = ByteArray(body.remaining()).also { body.get(it) }
                try { WatchMovieRecordCodec.decode(fields) } finally { fields.fill(0) }
            } else null
            val episode = if (magic == EPISODE_MAGIC) {
                if (played <= 0) throw IOException("Episode history has no observed playback")
                val fields = ByteArray(body.remaining()).also { body.get(it) }
                try { WatchEpisodeRecordCodec.decode(fields) } finally { fields.fill(0) }
            } else null
            WatchArchiveCheckpoint(played, (flag and 1) != 0, edition, completed, movie, date, episode)
        } finally {
            plain.fill(0)
        }
    }
}
