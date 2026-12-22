package com.mangoloads.player.ui.library

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.*
import java.net.URL
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.zip.GZIPInputStream
import javax.net.ssl.HttpsURLConnection

internal data class ImdbRating(val tenths: Int, val votes: Long)
internal data class RatingsSnapshot(
    val importedAt: Long, val source: String, val generation: Long,
    val ratings: Map<String, ImdbRating>,
)
internal const val IMDbCredit = "Information courtesy of IMDb (https://www.imdb.com). Used with permission."
internal const val IMDbDownload = "https://datasets.imdbws.com/title.ratings.tsv.gz"
internal const val IMDbPage = "https://developer.imdb.com/non-commercial-datasets/"
private const val COMPRESSED = 128L * 1024 * 1024
private const val INFLATED = 512L * 1024 * 1024
private val imdbId = Regex("tt[0-9]{5,12}")
private val decimal = Regex("(?:[1-9]\\.[0-9]|10\\.0)")
private val votes = Regex("[0-9]{1,19}")

/** Streams validated rows through EOF so the gzip checksum is always checked. */
internal fun streamImdbRatings(input: InputStream, check: () -> Unit = {}, consume: (String, ImdbRating) -> Unit): Long {
    var usable = 0L
    GZIPInputStream(input, 65536).buffered(65536).use { stream ->
        var bytes = 0L
        fun line(): String? {
            val b = StringBuilder(64)
            while (true) {
                val c = stream.read()
                if (c < 0) return if (b.isEmpty()) null else b.toString().removeSuffix("\r")
                if (++bytes > INFLATED) throw IOException("Inflated file exceeds limit")
                if (c == 10) return b.toString().removeSuffix("\r")
                if (c > 127 || b.length >= 256) throw IOException("Invalid or oversized row")
                b.append(c.toChar())
            }
        }
        if (line() != "tconst\taverageRating\tnumVotes") throw IOException("Unexpected ratings header")
        var rows = 0
        while (true) {
            val row = line() ?: break
            if (++rows > 10_000_000) throw IOException("Too many ratings")
            if (rows % 4096 == 0) check()
            val fields = row.split('\t')
            if (fields.size != 3 || !imdbId.matches(fields[0])) throw IOException("Invalid ratings row")
            if (fields[1] == "\\N" || fields[2] == "\\N") continue
            if (!decimal.matches(fields[1]) || !votes.matches(fields[2])) throw IOException("Invalid rating")
            val count = fields[2].toLongOrNull() ?: throw IOException("Invalid vote count")
            consume(fields[0], ImdbRating(fields[1].replace(".", "").toInt(), count))
            usable++
        }
    }
    if (usable == 0L) throw IOException("Empty ratings file")
    return usable
}

internal fun parseImdbRatings(input: InputStream, ids: Set<String>, check: () -> Unit = {}): Map<String, ImdbRating> {
    val result = HashMap<String, ImdbRating>()
    streamImdbRatings(input, check) { id, rating ->
        if (id in ids) {
            val previous = result.put(id, rating)
            if (previous != null && previous != rating) throw IOException("Conflicting rating")
        }
    }
    return result.toMap()
}

internal object ImdbRatings {
    private val mutex = Mutex()
    private val mutable = MutableStateFlow<RatingsSnapshot?>(null)
    val snapshot = mutable.asStateFlow()
    private val statusMutable = MutableStateFlow("Opening ratings")
    val status = statusMutable.asStateFlow()
    private val progressMutable = MutableStateFlow<Int?>(null)
    val progress = progressMutable.asStateFlow()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var storeRoot: File? = null
    private var index: RatingsIndexStore? = null
    private var recovered = false
    private var degradedMode = false
    private var ids: Set<String> = emptySet()
    private var committed: Set<String>? = null
    private var epoch = 0L
    private var importJob: Job? = null

    private fun store(context: Context): RatingsIndexStore {
        val root = File(context.noBackupFilesDir, "imdb-ratings")
        if (storeRoot != root) {
            storeRoot = root
            index = RatingsIndexStore(root)
            recovered = false
            degradedMode = false
            committed = null
            mutable.value = null
        }
        return checkNotNull(index)
    }

    private suspend fun refresh(context: Context) {
        val store = store(context)
        val selected = ids
        try {
            val result = if (degradedMode) store.readDegraded(selected) else try {
                if (!recovered) {
                    store.recover()
                    recovered = true
                }
                store.read(selected)
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) {
                degradedMode = true
                store.readDegraded(selected)
            }
            mutable.value = result?.let { (date, ratings) ->
                RatingsSnapshot(date, "IMDb personal dataset", ++epoch, ratings)
            }
            committed = selected
            statusMutable.value = when {
                degradedMode -> "Ratings index unavailable. Using the local snapshot temporarily"
                result == null -> "No ratings imported"
                else -> "Matched ${result.second.size} of ${selected.size} verified titles"
            }
        } catch (e: CancellationException) { throw e }
        catch (_: Exception) {
            committed = null
            mutable.value = null
            statusMutable.value = "Stored ratings need repair"
        }
    }

    suspend fun match(context: Context, requested: Set<String>) = withContext(Dispatchers.IO) {
        mutex.withLock {
            val selected = requested.filterTo(HashSet()) { imdbId.matches(it) }
            if (committed == selected && storeRoot == File(context.noBackupFilesDir, "imdb-ratings")) return@withLock
            committed = null
            ids = selected
            refresh(context)
        }
    }

    /** Import survives leaving Settings. Cancellation remains explicit. */
    @Synchronized fun startImport(context: Context, uri: Uri?): Job {
        importJob?.takeIf { it.isActive }?.let { return it }
        return scope.launch { import(context.applicationContext ?: context, uri) }.also { importJob = it }
    }

    @Synchronized fun cancelImport() { importJob?.cancel() }

    suspend fun import(context: Context, uri: Uri?) = withContext(Dispatchers.IO) {
        mutex.withLock {
            val root = File(context.noBackupFilesDir, "imdb-ratings").apply { mkdirs() }
            val temp = File(root, "incoming-${java.util.UUID.randomUUID()}.tmp")
            var connection: HttpsURLConnection? = null
            progressMutable.value = 0
            try {
                val input: InputStream
                var length = -1L
                if (uri != null) {
                    val minLocalRequired = 32L * 1024 * 1024
                    if (root.usableSpace < minLocalRequired)
                        throw IOException("At least ${minLocalRequired / 1024 / 1024} MiB free space required")
                    input = context.contentResolver.openInputStream(uri) ?: throw IOException("Cannot open file")
                } else {
                    val required = COMPRESSED + (384L + 32L) * 1024 * 1024
                    if (root.usableSpace < required)
                        throw IOException("At least ${required / 1024 / 1024} MiB free space required")
                    val opened = URL(IMDbDownload).openConnection() as HttpsURLConnection
                    connection = opened
                    opened.instanceFollowRedirects = false
                    opened.connectTimeout = 15000
                    opened.readTimeout = 30000
                    opened.useCaches = false
                    opened.setRequestProperty("Accept-Encoding", "identity")
                    opened.setRequestProperty("User-Agent", "brrPlayer")
                    opened.setRequestProperty("Cookie", "")
                    if (opened.responseCode != 200) throw IOException("Download unavailable")
                    length = opened.contentLengthLong
                    if (length > COMPRESSED) throw IOException("Download exceeds limit")
                    input = opened.inputStream
                }
                val job = currentCoroutineContext()
                val cancelHook = job[kotlinx.coroutines.Job]?.invokeOnCompletion { cause ->
                    if (cause != null) connection?.let { active -> runCatching { active.disconnect() } }
                }
                try {
                    input.use { source ->
                        FileOutputStream(temp).use { output ->
                            val buffer = ByteArray(65536)
                            var total = 0L
                            while (true) {
                                job.ensureActive()
                                val n = source.read(buffer)
                                if (n < 0) break
                                total += n
                                if (total > COMPRESSED) throw IOException("File exceeds limit")
                                output.write(buffer, 0, n)
                                progressMutable.value = if (length > 0) (total * 80 / length).toInt().coerceIn(0, 80) else 0
                            }
                            if (length >= 0 && total != length) throw IOException("Incomplete download")
                            output.fd.sync()
                        }
                    }
                } finally {
                    cancelHook?.dispose()
                }
                progressMutable.value = 90
                store(context).install(temp)
                recovered = true
                degradedMode = false
                committed = null
                refresh(context)
            } catch (e: CancellationException) {
                // Cancellation can arrive just after the atomic publication point.
                withContext(NonCancellable) {
                    recovered = false
                    degradedMode = false
                    committed = null
                    refresh(context)
                }
                statusMutable.value = "Import cancelled. Local ratings checked"
                throw e
            } catch (e: Exception) {
                statusMutable.value = if (e.message?.contains("MiB free space") == true)
                    e.message!! else "Import failed. Previous ratings retained"
            } finally {
                connection?.disconnect()
                temp.delete()
                progressMutable.value = null
            }
        }
    }

    fun startClear(context: Context): Job = scope.launch { clear(context.applicationContext ?: context) }

    suspend fun clear(context: Context) = withContext(Dispatchers.IO) {
        cancelImport()
        mutex.withLock {
            try {
                store(context).clear()
                recovered = true
                degradedMode = false
                committed = null
                mutable.value = null
                ++epoch
                statusMutable.value = "Ratings cleared"
            } catch (_: Exception) {
                recovered = true
                degradedMode = false
                committed = null
                mutable.value = null
                ++epoch
                statusMutable.value = "Ratings cleared; cleanup incomplete"
            }
        }
    }
}
