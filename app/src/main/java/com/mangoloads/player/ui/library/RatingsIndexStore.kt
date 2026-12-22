package com.mangoloads.player.ui.library

import android.database.sqlite.SQLiteDatabase
import android.util.AtomicFile
import com.mangoloads.player.diagnostics.QualityTracePoint
import com.mangoloads.player.diagnostics.qualityTrace
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.UUID
import kotlin.coroutines.coroutineContext

internal enum class RatingsProbeStage { GZIP_PARSE, INDEX_QUERY, INDEX_SQL, INDEX_PUBLISH }
internal data class RatingsProbeEvent(val stage: RatingsProbeStage, val count: Long, val elapsedNanos: Long)

/** Private, disposable index. The active manifest is the sole publication point. */
internal class RatingsIndexStore(
    private val root: File,
    private val io: CoroutineDispatcher = Dispatchers.IO,
    private val clock: () -> Long = System::currentTimeMillis,
    private val probe: (RatingsProbeEvent) -> Unit = {},
    private val monotonic: () -> Long = System::nanoTime,
) {
    private data class Generation(val name: String, val importedAt: Long, val rows: Long, val bytes: Long)
    private val lock = Mutex()
    private val manifest get() = AtomicFile(File(root, "active.json"))
    private val legacy get() = File(root, "ratings.tsv.gz")
    private val namePattern = Regex("generation-[0-9a-f-]{36}")
    private val maxCompressed = 128L * 1024 * 1024
    private val maxIndex = 384L * 1024 * 1024
    private val reserve = 32L * 1024 * 1024
    // Misses are valid only for the immutable generation that produced them.
    private var missGeneration: String? = null
    private val misses = LinkedHashMap<String, Unit>(256, .75f, true)
    private val degraded = LinkedHashMap<Pair<String, Set<String>>, Map<String, ImdbRating>>(4, .75f, true)

    private fun record(stage: RatingsProbeStage, count: Long, start: Long) {
        runCatching { probe(RatingsProbeEvent(stage, count, (monotonic() - start).coerceAtLeast(0))) }
    }

    private fun directory(name: String): File {
        if (!namePattern.matches(name)) throw IOException("Invalid generation")
        val dir = File(root, name)
        if (dir.canonicalFile.parentFile != root.canonicalFile) throw IOException("Invalid generation")
        return dir
    }

    private fun active(): Generation? {
        val file = manifest
        if (!file.baseFile.exists() && !File(root, "active.json.bak").exists()) return null
        val json = file.openRead().bufferedReader().use { JSONObject(it.readText()) }
        if (json.optBoolean("cleared")) return null
        if (json.getInt("schema") != 1) throw IOException("Unknown ratings schema")
        return Generation(json.getString("name"), json.getLong("importedAt"),
            json.getLong("rows"), json.getLong("bytes")).also { directory(it.name) }
    }

    private fun publish(json: JSONObject) {
        check(root.isDirectory || root.mkdirs())
        val file = manifest
        val output = file.startWrite()
        try {
            output.write(json.toString().toByteArray(Charsets.UTF_8))
            file.finishWrite(output)
        } catch (e: Exception) {
            file.failWrite(output)
            throw e
        }
    }

    private fun open(dir: File): SQLiteDatabase =
        SQLiteDatabase.openDatabase(File(dir, "scores.db").absolutePath, null,
            SQLiteDatabase.OPEN_READONLY or SQLiteDatabase.NO_LOCALIZED_COLLATORS)

    private fun validate(g: Generation) {
        open(directory(g.name)).use { db ->
            if (db.version != 1) throw IOException("Invalid ratings schema")
            db.rawQuery("PRAGMA quick_check", null).use {
                if (!it.moveToFirst() || it.getString(0) != "ok") throw IOException("Damaged ratings index")
            }
            db.rawQuery("SELECT COUNT(*) FROM score", null).use {
                if (!it.moveToFirst() || it.getLong(0) != g.rows || g.rows == 0L)
                    throw IOException("Invalid ratings count")
            }
            db.rawQuery("SELECT tconst, tenths, votes FROM score LIMIT 1", null).use {
                if (!it.moveToFirst()) throw IOException("Missing ratings")
            }
        }
    }

    private fun cleanup(keep: String?) {
        root.listFiles()?.filter { namePattern.matches(it.name) && it.name != keep }
            ?.forEach { it.deleteRecursively() }
    }

    private suspend fun build(source: File, importedAt: Long): Generation {
        val job = coroutineContext
        if (root.usableSpace < maxIndex + reserve + source.length())
            throw IOException("At least ${(maxIndex + reserve + source.length()) / 1024 / 1024} MiB free space required")
        val name = "generation-${UUID.randomUUID()}"
        val dir = directory(name)
        if (!dir.mkdirs()) throw IOException("Cannot stage ratings")
        try {
            if (source.length() !in 1..maxCompressed) throw IOException("Invalid compressed size")
            val gzip = File(dir, "ratings.tsv.gz")
            source.inputStream().use { input -> FileOutputStream(gzip).use { output ->
                val buffer = ByteArray(65536)
                var total = 0L
                while (true) {
                    job.ensureActive()
                    val n = input.read(buffer)
                    if (n < 0) break
                    total += n
                    if (total > maxCompressed) throw IOException("File exceeds limit")
                    output.write(buffer, 0, n)
                }
                output.fd.sync()
            } }
            val dbFile = File(dir, "scores.db")
            var rows = 0L
            var seen = 0L
            SQLiteDatabase.openOrCreateDatabase(dbFile, null).use { db ->
                db.execSQL("PRAGMA synchronous=FULL")
                db.execSQL("CREATE TABLE score(tconst TEXT PRIMARY KEY, tenths INTEGER NOT NULL CHECK(tenths BETWEEN 10 AND 100), votes INTEGER NOT NULL CHECK(votes>=0)) WITHOUT ROWID")
                db.version = 1
                db.beginTransaction()
                try {
                    db.compileStatement("INSERT OR IGNORE INTO score(tconst,tenths,votes) VALUES(?,?,?)").use { insert ->
                        val parseStarted = monotonic()
                        try { gzip.inputStream().use { input ->
                            streamImdbRatings(input, { job.ensureActive() }) { id, rating ->
                                if (++seen % 4096 == 0L) {
                                    job.ensureActive()
                                    val used = dir.listFiles()?.sumOf { it.length() } ?: 0L
                                    if (used > maxIndex + gzip.length() || root.usableSpace < reserve)
                                        throw IOException("Insufficient space for ratings index")
                                }
                                insert.clearBindings()
                                insert.bindString(1, id)
                                insert.bindLong(2, rating.tenths.toLong())
                                insert.bindLong(3, rating.votes)
                                val changed = insert.executeInsert()
                                if (changed != -1L) rows++
                                else db.rawQuery("SELECT tenths,votes FROM score WHERE tconst=?", arrayOf(id)).use {
                                    if (!it.moveToFirst() || it.getInt(0) != rating.tenths || it.getLong(1) != rating.votes)
                                        throw IOException("Conflicting rating")
                                }
                            }
                        } } finally { record(RatingsProbeStage.GZIP_PARSE, seen, parseStarted) }
                    }
                    db.setTransactionSuccessful()
                } finally { db.endTransaction() }
            }
            if ((dir.listFiles()?.sumOf { it.length() } ?: Long.MAX_VALUE) > maxIndex + gzip.length())
                throw IOException("Ratings index exceeds limit")
            java.io.RandomAccessFile(dbFile, "rw").use { it.fd.sync() }
            val generation = Generation(name, importedAt, rows, gzip.length())
            validate(generation)
            job.ensureActive()
            val publishStarted = monotonic()
            publish(JSONObject().put("schema", 1).put("name", name).put("importedAt", importedAt)
                .put("rows", rows).put("bytes", gzip.length()))
            record(RatingsProbeStage.INDEX_PUBLISH, rows, publishStarted)
            cleanup(name)
            return generation
        } catch (e: Exception) {
            // A published generation must survive even if cleanup fails.
            if (runCatching { active()?.name }.getOrNull() != name) dir.deleteRecursively()
            throw e
        }
    }

    /** Takes ownership of neither the caller's source nor its input stream. */
    suspend fun install(source: File): Long = withContext(io) {
        lock.withLock {
            check(root.isDirectory || root.mkdirs())
            if (root.usableSpace < maxIndex + reserve + source.length())
                throw IOException("At least ${(maxIndex + reserve + source.length()) / 1024 / 1024} MiB free space required")
            qualityTrace(QualityTracePoint.RATINGS_IMPORT) { build(source, clock()) }.also { degraded.clear() }.importedAt
        }
    }

    /** Migration is performed only when no active manifest exists. A clear is durable. */
    suspend fun recover(): Long? = withContext(io) {
        lock.withLock {
            if (!root.exists()) return@withLock null
            val hasManifest = manifest.baseFile.exists() || File(root, "active.json.bak").exists()
            if (!hasManifest) {
                if (!legacy.isFile) return@withLock null
                val migrated = build(legacy, legacy.lastModified())
                legacy.delete()
                return@withLock migrated.importedAt
            }
            val g = active()
            if (g == null) {
                cleanup(null)
                legacy.delete()
                return@withLock null
            }
            try {
                open(directory(g.name)).use { db ->
                    if (db.version != 1) throw IOException("Invalid ratings schema")
                    db.rawQuery("SELECT tconst FROM score LIMIT 1", null).use {
                        if (!it.moveToFirst()) throw IOException("Missing ratings")
                    }
                }
                cleanup(g.name)
                g.importedAt
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                val source = File(directory(g.name), "ratings.tsv.gz")
                if (!source.isFile) throw IOException("Ratings repair required", e)
                build(source, g.importedAt).importedAt
            }
        }
    }

    private val ttIdPattern = Regex("tt[0-9]{5,12}")

    suspend fun read(ids: Set<String>): Pair<Long, Map<String, ImdbRating>>? = withContext(io) {
        lock.withLock {
            val g = active() ?: return@withLock null
            val started = monotonic()
            val result = HashMap<String, ImdbRating>()
            if (missGeneration != g.name) {
                misses.clear()
                missGeneration = g.name
            }
            val valid = ids.filter { ttIdPattern.matches(it) }
            val unresolved = valid.filterNot { misses.containsKey(it) }
            qualityTrace(QualityTracePoint.RATINGS_QUERY) {
            if (unresolved.isNotEmpty()) open(directory(g.name)).use { db ->
                for (chunk in unresolved.chunked(400)) {
                    coroutineContext.ensureActive()
                    val placeholders = chunk.joinToString(",") { "?" }
                    db.rawQuery("SELECT tconst,tenths,votes FROM score WHERE tconst IN ($placeholders)",
                        chunk.toTypedArray()).use { cursor ->
                        while (cursor.moveToNext()) result[cursor.getString(0)] =
                            ImdbRating(cursor.getInt(1), cursor.getLong(2))
                    }
                    record(RatingsProbeStage.INDEX_SQL, chunk.size.toLong(), started)
                }
            }
            }
            for (id in unresolved) if (id !in result) {
                misses[id] = Unit
                if (misses.size > 4096) misses.remove(misses.keys.first())
            }
            record(RatingsProbeStage.INDEX_QUERY, unresolved.size.toLong(), started)
            g.importedAt to result
        }
    }

    /** Bounded fallback for an unindexable legacy snapshot. Never opens the network. */
    suspend fun readDegraded(ids: Set<String>): Pair<Long, Map<String, ImdbRating>>? = withContext(io) {
        lock.withLock {
            val hasManifest = manifest.baseFile.exists() || File(root, "active.json.bak").exists()
            val generation = if (hasManifest) runCatching { active() }.getOrNull() else null
            if (hasManifest && generation == null && !legacy.isFile) return@withLock null
            val source = generation?.let { File(directory(it.name), "ratings.tsv.gz") } ?: legacy
            if (!source.isFile || source.length() !in 1..maxCompressed) return@withLock null
            val revision = "${generation?.name ?: "legacy"}:${source.length()}:${source.lastModified()}"
            val key = revision to ids.toSet()
            val ratings = degraded[key] ?: run {
                val job = coroutineContext
                val started = monotonic()
                val result = source.inputStream().use { parseImdbRatings(it, ids) { job.ensureActive() } }
                record(RatingsProbeStage.GZIP_PARSE, ids.size.toLong(), started)
                degraded[key] = result
                while (degraded.size > 4) degraded.remove(degraded.keys.first())
                result
            }
            (generation?.importedAt ?: source.lastModified()) to ratings
        }
    }

    suspend fun clear() = withContext(io) {
        lock.withLock {
            publish(JSONObject().put("cleared", true))
            degraded.clear()
            misses.clear()
            missGeneration = null
            cleanup(null)
            if (legacy.exists() && !legacy.delete()) throw IOException("Ratings cleanup incomplete")
            root.listFiles()?.forEach { child ->
                if (child.isFile && (child.name == "incoming.tmp" ||
                        (child.name.startsWith("incoming-") && child.name.endsWith(".tmp")))) {
                    child.delete()
                }
            }
        }
    }
}
