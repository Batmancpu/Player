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
    preferences.edit().clear().apply()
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
        val text = bytes.toString(Charsets.UTF_8).trimStart('\uFEFF', ' ', '\n', '\r', '\t')
        val isSubtitle = when (LocalMediaFileTypes.extensionOf(name)) {
            "srt" -> "-->" in text
            "vtt" -> text.startsWith("WEBVTT")
            "ass", "ssa" -> "[Events]" in text
            "ttml" -> Regex("<(?:\\w+:)?tt[\\s>]").containsMatchIn(text) &&
                "<!DOCTYPE" !in text && "<!ENTITY" !in text
            else -> false
        }
        if (!isSubtitle || '\u0000' in text) return@runCatching null
        val key = subtitleKey(target)
        val file = subtitleFile(context, key)
        file.parentFile?.mkdirs()
        val atomic = AtomicFile(file)
        val output = atomic.startWrite()
        try {
            output.write(bytes)
            atomic.finishWrite(output)
        } catch (failure: java.io.IOException) {
            atomic.failWrite(output)
            throw failure
        }
        subtitlePreferences(context).edit().putString(key, name).apply()
        LocalPlaybackSubtitle(key, "", name, mime, subtitleUri(context, file))
    }.getOrNull()
}
