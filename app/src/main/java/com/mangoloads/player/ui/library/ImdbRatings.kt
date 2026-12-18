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

/** Reads through EOF, including the gzip checksum. Only requested identities are retained. */
internal fun parseImdbRatings(input: InputStream, ids: Set<String>, check: () -> Unit = {}): Map<String, ImdbRating> {
    val result = HashMap<String, ImdbRating>()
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
            val rating = ImdbRating(fields[1].replace(".", "").toInt(), count)
            if (fields[0] in ids) {
                val previous = result.put(fields[0], rating)
                if (previous != null && previous != rating) throw IOException("Conflicting rating")
            }
        }
        if (rows == 0) throw IOException("Empty ratings file")
    }
    return result.toMap()
}

internal object ImdbRatings {
    private val mutex = Mutex()
    private val mutable = MutableStateFlow<RatingsSnapshot?>(null)
    val snapshot = mutable.asStateFlow()
    private val statusMutable = MutableStateFlow("No ratings imported")
    val status = statusMutable.asStateFlow()
    private val progressMutable = MutableStateFlow<Int?>(null)
    val progress = progressMutable.asStateFlow()
    private var ids: Set<String> = emptySet()
    private var epoch = 0L
    private fun dir(context: Context) = File(context.noBackupFilesDir, "imdb-ratings").apply { mkdirs() }
    private fun file(context: Context) = File(dir(context), "ratings.tsv.gz")

    suspend fun match(context: Context, requested: Set<String>) = withContext(Dispatchers.IO) {
        mutex.withLock {
            if (ids == requested && mutable.value != null) return@withLock
            ids = requested.filterTo(HashSet()) { imdbId.matches(it) }
            val file = file(context)
            if (!file.exists()) { mutable.value = null; return@withLock }
            val job = currentCoroutineContext()
            try {
                val map = file.inputStream().use { parseImdbRatings(it, ids) { job.ensureActive() } }
                mutable.value = RatingsSnapshot(file.lastModified(), "IMDb personal dataset", ++epoch, map)
                statusMutable.value = "Matched ${map.size} of ${ids.size} verified titles"
            } catch (e: CancellationException) { throw e }
            catch (_: IOException) { statusMutable.value = "Stored ratings could not be read" }
        }
    }

    suspend fun import(context: Context, uri: Uri?) = withContext(Dispatchers.IO) {
        mutex.withLock {
            val temp = File(dir(context), "incoming.tmp")
            var connection: HttpsURLConnection? = null
            progressMutable.value = 0
            try {
                if (dir(context).usableSpace < COMPRESSED + 16 * 1024 * 1024) throw IOException("Insufficient free space")
                val input: InputStream
                var length = -1L
                if (uri != null) {
                    input = context.contentResolver.openInputStream(uri) ?: throw IOException("Cannot open file")
                } else {
                    connection = URL(IMDbDownload).openConnection() as HttpsURLConnection
                    connection.instanceFollowRedirects = false
                    connection.connectTimeout = 15000
                    connection.readTimeout = 30000
                    connection.useCaches = false
                    connection.setRequestProperty("Accept-Encoding", "identity")
                    connection.setRequestProperty("User-Agent", "brrPlayer")
                    connection.setRequestProperty("Cookie", "")
                    if (connection.responseCode != 200) throw IOException("Download unavailable")
                    length = connection.contentLengthLong
                    if (length > COMPRESSED) throw IOException("Download exceeds limit")
                    input = connection.inputStream
                }
                val job = currentCoroutineContext()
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
                            progressMutable.value = if (length > 0) (total * 90 / length).toInt().coerceIn(0, 90) else 0
                        }
                        if (length >= 0 && total != length) throw IOException("Incomplete download")
                        output.fd.sync()
                    }
                }
                progressMutable.value = 95
                val map = temp.inputStream().use { parseImdbRatings(it, ids) { job.ensureActive() } }
                job.ensureActive()
                val destination = file(context)
                Files.move(temp.toPath(), destination.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
                destination.setLastModified(System.currentTimeMillis())
                mutable.value = RatingsSnapshot(destination.lastModified(), "IMDb personal dataset", ++epoch, map)
                statusMutable.value = "Matched ${map.size} of ${ids.size} verified titles"
            } catch (e: CancellationException) {
                statusMutable.value = "Cancelled. Previous ratings retained"
                throw e
            } catch (e: Exception) {
                statusMutable.value = "Import failed. Previous ratings retained"
            } finally {
                connection?.disconnect()
                temp.delete()
                progressMutable.value = null
            }
        }
    }

    suspend fun clear(context: Context) = withContext(Dispatchers.IO) {
        mutex.withLock {
            file(context).delete()
            File(dir(context), "incoming.tmp").delete()
            mutable.value = null
            ++epoch
            statusMutable.value = "Ratings cleared"
        }
    }
}
