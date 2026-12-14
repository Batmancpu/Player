package com.mangoloads.player.ui.player

import android.content.Context
import android.util.AtomicFile
import androidx.core.content.FileProvider
import com.mangoloads.player.io.readSmallDocument
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.security.MessageDigest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

internal data class GeneratedCaptionTrack(
    val contentDigest: String,
    val format: DownloadedSubtitleFormat,
    val uri: String,
)

/** Only validated generated tracks; a separate directory from manual subtitle imports. */
internal object GeneratedCaptionMediaStore {
    private val lock = Mutex()
    private val safeBinding = Regex("[0-9a-f]{64}")
    private val safeTrack = Regex("[0-9a-f]{64}\\.(?:srt|vtt|ass|ssa)")
    private const val ROOT = "generated-subtitles-v1"
    private const val READY = "ready-v1"
    private const val MAX_FOLDERS = 128
    private const val MAX_FILES = 1_024
    private const val MAX_STORE_BYTES = 24L * 1024L * 1024L
    private const val MAX_CAPTION_BYTES = 2 * 1024 * 1024
    private const val MAX_READY_BYTES = 160

    /** Caller rechecks the selected readable revision and public match before invoking a write. */
    suspend fun save(
        context: Context,
        key: SubtitleQueueKey,
        ranked: List<ValidatedSubtitleDownload>,
        retainReady: Boolean = false,
        mayPublish: suspend () -> Boolean,
    ): List<GeneratedCaptionTrack> = withContext(Dispatchers.IO) {
        lock.withLock {
            if (!mayPublish() || ranked.size !in 1..12) return@withLock emptyList()
            val root = generatedRoot(context)
            val token = SubtitleLedgerToken.derive(key)
            val selected = File(root, token.binding)
            if (selected.exists()) checkDirectory(selected, create = false)
            val retained = if (retainReady && selected.exists()) readDirectory(context, selected) else emptyList()
            if (retained.size == 2) return@withLock retained.takeIf { mayPublish() }.orEmpty()
            val known = retained.map(GeneratedCaptionTrack::contentDigest).toSet()
            val chosen = LinkedHashMap<String, Pair<String, ByteArray>>()
            for (item in ranked) {
                if (item.utf8.size !in 1..MAX_CAPTION_BYTES) continue
                val stable = item.utf8.copyOf()
                val actual = hash(stable)
                if (actual != item.digest || actual in known || chosen.containsKey(actual)) continue
                val format = item.format.name.lowercase(java.util.Locale.ROOT)
                val name = "$actual.$format"
                // Revalidate the immutable bytes, not the provider's display name or suffix alone.
                val proof = SubtitleDownloadValidation.read(name, stable.inputStream())?.singleOrNull() ?: continue
                if (proof.digest != actual || proof.format != item.format) continue
                chosen[actual] = name to stable
                if (retained.size + chosen.size == 2) break
            }
            if (chosen.isEmpty()) return@withLock retained.takeIf { mayPublish() }.orEmpty()
            val names = retained.map { "${it.contentDigest}.${it.format.name.lowercase(java.util.Locale.ROOT)}" } +
                chosen.values.map { it.first }
            val marker = names.joinToString("\n", postfix = "\n").encodeToByteArray()
            val budget = budget(root)
            if (!selected.exists() && budget.folders >= MAX_FOLDERS) throw IOException("Generated caption store is full")
            if (selected.exists()) checkDirectory(selected, create = false)
            var newFiles = 0
            var newBytes = marker.size.toLong()
            for ((name, bytes) in chosen.values) {
                val file = File(selected, name)
                if (!file.exists()) { newFiles++; newBytes += bytes.size }
            }
            if (budget.bytes + newBytes > MAX_STORE_BYTES || budget.files + newFiles + 1 > MAX_FILES) {
                throw IOException("Generated caption store is full")
            }
            checkDirectory(selected, create = true)
            // Publish the marker only after every selected track has a valid immutable file.
            for ((name, bytes) in chosen.values) {
                val atomic = checkedAtomic(selected, name)
                if (atomic.baseFile.exists()) {
                    requireDigest(atomic, name.substringBefore('.'))
                } else {
                    write(atomic, bytes)
                    requireDigest(atomic, name.substringBefore('.'))
                }
            }
            if (!mayPublish()) return@withLock emptyList()
            currentCoroutineContext().ensureActive()
            val ready = checkedAtomic(selected, READY)
            write(ready, marker)
            if (!ready.openRead().use { it.readSmallDocument(MAX_READY_BYTES) }.contentEquals(marker)) {
                throw IOException("Generated caption choices did not commit")
            }
            readDirectory(context, selected)
        }
    }

    /** A cheap negative check avoids SAF work for an install that has never retained captions. */
    suspend fun mayHaveTracks(context: Context): Boolean = withContext(Dispatchers.IO) {
        val root = File(context.applicationContext.filesDir, ROOT)
        root.isDirectory && !Files.isSymbolicLink(root.toPath())
    }

    suspend fun tracks(context: Context, current: SubtitleQueueKey): List<GeneratedCaptionTrack> =
        withContext(Dispatchers.IO) {
            lock.withLock {
                val root = File(context.applicationContext.filesDir, ROOT)
                val selected = File(root, SubtitleLedgerToken.derive(current).binding)
                if (!root.exists() || !selected.exists()) return@withLock emptyList()
                checkDirectory(root, create = false)
                checkDirectory(selected, create = false)
                readDirectory(context, selected)
            }
        }

    private fun readDirectory(context: Context, selected: File): List<GeneratedCaptionTrack> {
        val ready = checkedAtomic(selected, READY)
        if (!ready.baseFile.exists() && !File(ready.baseFile.path + ".bak").exists()) return emptyList()
        val bytes = ready.openRead().use { it.readSmallDocument(MAX_READY_BYTES) }
        val names = bytes.decodeToString().removeSuffix("\n").split('\n')
        if (names.size !in 1..2 || names.any { !safeTrack.matches(it) } ||
            names.map { it.substringBefore('.') }.distinct().size != names.size
        ) throw IOException("Invalid generated caption list")
        return names.map { name ->
            val digest = name.substringBefore('.')
            val format = DownloadedSubtitleFormat.valueOf(name.substringAfter('.').uppercase(java.util.Locale.ROOT))
            val track = checkedAtomic(selected, name)
            requireDigest(track, digest)
            // Non-exported FileProvider; no grant and no external intent.
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.imported-subtitles", track.baseFile)
            GeneratedCaptionTrack(digest, format, uri.toString())
        }
    }

    private data class Budget(val folders: Int, val files: Int, val bytes: Long)
    private fun budget(root: File): Budget {
        var folders = 0
        var files = 0
        var bytes = 0L
        val bindings = root.listFiles() ?: throw IOException("Cannot inspect generated captions")
        if (bindings.size > MAX_FOLDERS) throw IOException("Too many generated caption folders")
        for (folder in bindings) {
            if (!safeBinding.matches(folder.name)) throw IOException("Invalid generated caption binding")
            checkDirectory(folder, create = false)
            folders++
            val entries = folder.listFiles() ?: throw IOException("Cannot inspect generated captions")
            if (entries.size > MAX_FILES - files) throw IOException("Too many generated captions")
            for (entry in entries) {
                val base = entry.name.removeSuffix(".new").removeSuffix(".bak")
                checkedAtomic(folder, base)
                if (!entry.isFile || Files.isSymbolicLink(entry.toPath())) throw IOException("Invalid generated caption file")
                val length = entry.length()
                if (length > MAX_STORE_BYTES - bytes) throw IOException("Generated caption store is full")
                files++
                bytes += length
            }
        }
        return Budget(folders, files, bytes)
    }

    private fun generatedRoot(context: Context): File =
        File(context.applicationContext.filesDir, ROOT).also { checkDirectory(it, create = true) }

    private fun checkDirectory(dir: File, create: Boolean) {
        if (Files.isSymbolicLink(dir.toPath()) || (!dir.isDirectory && (!create || !dir.mkdir()))) {
            throw IOException("Invalid generated caption directory")
        }
    }

    private fun checkedAtomic(dir: File, name: String): AtomicFile {
        if (name != READY && !safeTrack.matches(name)) throw IOException("Invalid generated caption filename")
        for (candidate in listOf(name, "$name.bak", "$name.new")) {
            val file = File(dir, candidate)
            if (Files.isSymbolicLink(file.toPath()) || (file.exists() && !file.isFile)) {
                throw IOException("Invalid generated caption file")
            }
        }
        return AtomicFile(File(dir, name))
    }

    private fun write(file: AtomicFile, bytes: ByteArray) {
        val writer = file.startWrite()
        try {
            writer.write(bytes)
            writer.fd.sync()
            file.finishWrite(writer)
        } catch (failure: IOException) {
            file.failWrite(writer)
            throw failure
        }
    }

    private fun requireDigest(file: AtomicFile, expected: String) {
        val bytes = file.openRead().use { it.readSmallDocument(MAX_CAPTION_BYTES) }
        if (bytes.isEmpty() || hash(bytes) != expected) throw IOException("Generated caption digest mismatch")
    }

    private fun hash(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
}
