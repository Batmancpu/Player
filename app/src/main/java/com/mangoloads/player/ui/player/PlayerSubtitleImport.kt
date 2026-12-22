package com.mangoloads.player.ui.player

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.util.AtomicFile
import androidx.core.content.FileProvider
import com.mangoloads.player.ui.library.LocalMediaFileTypes
import java.io.File
import java.security.MessageDigest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ImportedSubtitleProvider : FileProvider()

private fun subtitleUri(context: Context, file: File): String =
    FileProvider.getUriForFile(context, "${context.packageName}.imported-subtitles", file).toString()

private val localSubtitleAuthorities = setOf(
    "com.android.externalstorage.documents",
    "com.android.providers.downloads.documents",
    "com.android.providers.media.documents",
)

private fun subtitleKey(target: LocalPlaybackTarget): String =
    MessageDigest.getInstance("SHA-256").digest("${target.tree}\u0000${target.documentId}".toByteArray())
        .joinToString("") { "%02x".format(it) }

private fun subtitleFile(context: Context, key: String) =
    File(File(context.filesDir, "imported-subtitles"), key)

private fun subtitlePreferences(context: Context) =
    context.getSharedPreferences("imported-subtitles", Context.MODE_PRIVATE)

internal fun savedPlayerSubtitle(context: Context, target: LocalPlaybackTarget): LocalPlaybackSubtitle? {
    val key = subtitleKey(target)
    val name = subtitlePreferences(context).getString(key, null) ?: return null
    val mime = LocalMediaFileTypes.subtitleMimeType(name) ?: return null
    val file = subtitleFile(context, key)
    return if (file.isFile) LocalPlaybackSubtitle(key, "", name, mime, subtitleUri(context, file)) else null
}

internal fun removePlayerSubtitle(context: Context, target: LocalPlaybackTarget) {
    val key = subtitleKey(target)
    subtitlePreferences(context).edit().remove(key).apply()
    AtomicFile(subtitleFile(context, key)).delete()
}

internal suspend fun clearImportedPlayerSubtitles(context: Context) = withContext(Dispatchers.IO) {
    val preferences = subtitlePreferences(context)
    preferences.all.keys.filter { it.matches(Regex("[a-f0-9]{64}")) }.forEach { key ->
        AtomicFile(subtitleFile(context, key)).delete()
    }
    File(context.filesDir, "imported-subtitles").listFiles()?.forEach { file ->
        if (file.isFile) file.delete()
    }
    preferences.edit().clear().apply()
}

private fun decodeImportedSubtitleText(bytes: ByteArray): String? {
    if (bytes.isEmpty()) return null
    val hasUtf16BeBom = bytes.size >= 2 && bytes[0] == 0xFE.toByte() && bytes[1] == 0xFF.toByte()
    val hasUtf16LeBom = bytes.size >= 2 && bytes[0] == 0xFF.toByte() && bytes[1] == 0xFE.toByte()
    if (hasUtf16BeBom || hasUtf16LeBom) {
        return runCatching {
            Charsets.UTF_16.newDecoder()
                .onMalformedInput(java.nio.charset.CodingErrorAction.REPORT)
                .onUnmappableCharacter(java.nio.charset.CodingErrorAction.REPORT)
                .decode(java.nio.ByteBuffer.wrap(bytes))
                .toString()
        }.getOrNull()
    }
    val strictUtf8 = runCatching {
        Charsets.UTF_8.newDecoder()
            .onMalformedInput(java.nio.charset.CodingErrorAction.REPORT)
            .onUnmappableCharacter(java.nio.charset.CodingErrorAction.REPORT)
            .decode(java.nio.ByteBuffer.wrap(bytes))
            .toString()
    }.getOrNull()
    if (strictUtf8 != null) return strictUtf8
    return runCatching {
        java.nio.charset.Charset.forName("windows-1252").newDecoder()
            .onMalformedInput(java.nio.charset.CodingErrorAction.REPORT)
            .onUnmappableCharacter(java.nio.charset.CodingErrorAction.REPORT)
            .decode(java.nio.ByteBuffer.wrap(bytes))
            .toString()
    }.getOrNull()
}

internal suspend fun importPlayerSubtitle(
    context: Context,
    target: LocalPlaybackTarget,
    uri: Uri,
): LocalPlaybackSubtitle? = withContext(Dispatchers.IO) {
    if (uri.scheme != "content" || uri.authority !in localSubtitleAuthorities) return@withContext null
    runCatching {
        val resolver = context.contentResolver
        val name = resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use {
            if (it.moveToFirst()) it.getString(0) else null
        }?.takeIf { it.length in 1..180 && '/' !in it && '\\' !in it } ?: return@runCatching null
        val mime = LocalMediaFileTypes.subtitleMimeType(name) ?: return@runCatching null
        val bytes = resolver.openInputStream(uri)?.use { input ->
            val data = java.io.ByteArrayOutputStream()
            val buffer = ByteArray(8_192)
            while (true) {
                val size = input.read(buffer)
                if (size < 0) break
                if (data.size() + size > 2 * 1024 * 1024) return@use null
                data.write(buffer, 0, size)
            }
            data.toByteArray()
        } ?: return@runCatching null
        val decoded = decodeImportedSubtitleText(bytes) ?: return@runCatching null
        val text = decoded.trimStart('\uFEFF', ' ', '\n', '\r', '\t')
        val isSubtitle = when (LocalMediaFileTypes.extensionOf(name)) {
            "srt" -> "-->" in text
            "vtt" -> text.startsWith("WEBVTT")
            "ass", "ssa" -> "[Events]" in text
            "ttml" -> Regex("<(?:\\w+:)?tt[\\s>]").containsMatchIn(text) &&
                !text.contains("<!DOCTYPE", ignoreCase = true) &&
                !text.contains("<!ENTITY", ignoreCase = true)
            else -> false
        }
        if (!isSubtitle || '\u0000' in text) return@runCatching null
        val normalizedBytes = text.encodeToByteArray()
        val key = subtitleKey(target)
        val file = subtitleFile(context, key)
        file.parentFile?.mkdirs()
        val atomic = AtomicFile(file)
        val output = atomic.startWrite()
        try {
            output.write(normalizedBytes)
            output.fd.sync()
            atomic.finishWrite(output)
        } catch (failure: Throwable) {
            atomic.failWrite(output)
            throw failure
        }
        check(subtitlePreferences(context).edit().putString(key, name).commit()) {
            "Could not persist imported subtitle metadata"
        }
        LocalPlaybackSubtitle(key, "", name, mime, subtitleUri(context, file))
    }.getOrNull()
}
