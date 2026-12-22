package com.mangoloads.player.ui.player

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import java.nio.ByteBuffer
import java.nio.charset.CodingErrorAction
import java.security.MessageDigest
import java.util.Locale
import java.util.zip.ZipInputStream

internal enum class DownloadedSubtitleFormat { SRT, VTT, ASS, SSA }

internal data class ValidatedSubtitleDownload(
    val displayName: String,
    val format: DownloadedSubtitleFormat,
    val utf8: ByteArray,
    val digest: String,
)

/** Provider bytes are decoded entirely in memory. Archive names are never used as file paths. */
internal object SubtitleDownloadValidation {
    private const val MAX_DOWNLOAD_BYTES = 3 * 1024 * 1024
    private const val MAX_ENTRY_BYTES = 2 * 1024 * 1024
    private const val MAX_EXPANDED_BYTES = 4 * 1024 * 1024
    private const val MAX_ENTRIES = 8
    private const val MAX_LINE_CHARS = 16_384

    fun read(name: String, input: InputStream): List<ValidatedSubtitleDownload>? =
        try { readTransfer(name, input) } catch (_: IOException) { null }

    /** Preserve failures reading the transfer separately from rejected complete bytes. */
    @Throws(IOException::class)
    fun readTransfer(name: String, input: InputStream): List<ValidatedSubtitleDownload>? {
        if (!flatName(name)) return null
        val raw = readAtMost(input, MAX_DOWNLOAD_BYTES) ?: return null
        return try {
            if (name.endsWith(".zip", ignoreCase = true)) readArchive(raw)
            else decode(name, raw)?.let(::listOf)
        } catch (_: IOException) {
            null
        } catch (_: IllegalArgumentException) {
            // Some ZIP implementations report malformed entry-name encoding this way.
            null
        }
    }

    private fun readArchive(raw: ByteArray): List<ValidatedSubtitleDownload>? {
        if (raw.size < 4 || raw[0] != 0x50.toByte() || raw[1] != 0x4b.toByte() ||
            raw[2] != 0x03.toByte() || raw[3] != 0x04.toByte()
        ) return null
        val entryCount = completeZipEntryCount(raw) ?: return null
        val seen = HashSet<String>()
        val validated = LinkedHashMap<String, ValidatedSubtitleDownload>()
        var expanded = 0
        ZipInputStream(ByteArrayInputStream(raw)).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                val name = entry.name
                if (entry.isDirectory || !flatName(name) || seen.size == entryCount ||
                    !seen.add(name.lowercase(Locale.ROOT))
                ) return null
                val limit = minOf(MAX_ENTRY_BYTES, MAX_EXPANDED_BYTES - expanded)
                if (limit <= 0 || entry.size > limit) return null
                val bytes = readAtMost(zip, limit) ?: return null
                expanded += bytes.size
                zip.closeEntry()
                val candidate = decode(name, bytes) ?: return null
                validated.putIfAbsent(candidate.digest, candidate)
            }
        }
        return validated.values.toList().takeIf { seen.size == entryCount && it.isNotEmpty() }
    }

    // Require a complete single-volume footer. ZipInputStream validates the local entry data,
    // but it can otherwise accept an interrupted transfer that ends before the archive footer.
    private fun completeZipEntryCount(bytes: ByteArray): Int? {
        fun u16(offset: Int): Int =
            (bytes[offset].toInt() and 255) or ((bytes[offset + 1].toInt() and 255) shl 8)
        fun u32(offset: Int): Long = u16(offset).toLong() or (u16(offset + 2).toLong() shl 16)
        for (offset in bytes.size - 22 downTo maxOf(4, bytes.size - 22 - 65_535)) {
            if (u32(offset) != 0x06054b50L || offset + 22 + u16(offset + 20) != bytes.size) continue
            val count = u16(offset + 10)
            val directorySize = u32(offset + 12)
            val directoryStart = u32(offset + 16)
            if (count !in 1..MAX_ENTRIES || u16(offset + 8) != count ||
                u16(offset + 4) != 0 || u16(offset + 6) != 0 ||
                directorySize < count * 46L || directoryStart < 4 ||
                directoryStart + directorySize != offset.toLong() ||
                u32(directoryStart.toInt()) != 0x02014b50L
            ) return null
            return count
        }
        return null
    }

    private fun decode(name: String, bytes: ByteArray): ValidatedSubtitleDownload? {
        if (bytes.isEmpty() || bytes.size > MAX_ENTRY_BYTES) return null
        val format = when (name.substringAfterLast('.', "").lowercase(Locale.ROOT)) {
            "srt" -> DownloadedSubtitleFormat.SRT
            "vtt" -> DownloadedSubtitleFormat.VTT
            "ass" -> DownloadedSubtitleFormat.ASS
            "ssa" -> DownloadedSubtitleFormat.SSA
            else -> return null
        }
        val utf16Bom = bytes.size >= 2 && ((bytes[0] == 0xfe.toByte() && bytes[1] == 0xff.toByte()) ||
            (bytes[0] == 0xff.toByte() && bytes[1] == 0xfe.toByte()))
        val decoded = if (utf16Bom) {
            Charsets.UTF_16.newDecoder().onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(bytes))
                .toString()
        } else {
            runCatching {
                Charsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(bytes))
                    .toString()
            }.getOrElse {
                java.nio.charset.Charset.forName("windows-1252").newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(bytes))
                    .toString()
            }
        }
        val text = decoded.removePrefix("\uFEFF").replace("\r\n", "\n").replace('\r', '\n')
        if (text.any { it.isISOControl() && it !in "\t\n\r" }) return null
        val lines = text.lineSequence()
        if (lines.any { it.length > MAX_LINE_CHARS }) return null
        val valid = when (format) {
            DownloadedSubtitleFormat.SRT -> lines.any { SrtCue.matches(it.trim()) }
            DownloadedSubtitleFormat.VTT -> lines.first().trimEnd().let {
                it == "WEBVTT" || it.startsWith("WEBVTT ") || it.startsWith("WEBVTT\t")
            } && lines.any { VttCue.matches(it.trim()) }
            DownloadedSubtitleFormat.ASS, DownloadedSubtitleFormat.SSA -> {
                if (lines.any { it.trim().equals("[Fonts]", true) || it.trim().equals("[Graphics]", true) }) return null
                var inEvents = false
                lines.any { line ->
                    val trimmed = line.trim()
                    if (trimmed.startsWith('[') && trimmed.endsWith(']')) {
                        inEvents = trimmed.equals("[Events]", ignoreCase = true)
                    }
                    inEvents && AssCue.matches(trimmed)
                }
            }
        }
        if (!valid) return null
        val utf8 = text.encodeToByteArray().takeIf { it.size <= MAX_ENTRY_BYTES } ?: return null
        val digest = MessageDigest.getInstance("SHA-256").digest(utf8).joinToString("") { "%02x".format(it) }
        return ValidatedSubtitleDownload(name, format, utf8, digest)
    }

    private fun flatName(name: String): Boolean =
        name.length in 1..180 && !name.startsWith('.') && name.none { ch ->
            ch.isISOControl() || Character.getType(ch) == Character.FORMAT.toInt() || ch == '/' || ch == '\\' || ch == ':'
        }

    private fun readAtMost(input: InputStream, limit: Int): ByteArray? {
        val buffer = ByteArray(8_192)
        val out = ByteArrayOutputStream(minOf(8_192, limit))
        while (true) {
            val count = input.read(buffer, 0, minOf(buffer.size, limit - out.size() + 1))
            if (count < 0) return out.toByteArray()
            if (count == 0 || out.size() + count > limit) return null
            out.write(buffer, 0, count)
        }
    }

    private val SrtCue = Regex("""\d{1,3}:[0-5]\d:[0-5]\d,\d{3}\s+-->\s+\d{1,3}:[0-5]\d:[0-5]\d,\d{3}(?:\s+X1:\d+\s+X2:\d+\s+Y1:\d+\s+Y2:\d+)?""")
    private val VttCue = Regex("""(?:\d{1,3}:)?[0-5]\d:[0-5]\d\.\d{3}\s+-->\s+(?:\d{1,3}:)?[0-5]\d:[0-5]\d\.\d{3}(?:\s+[^\p{Cntrl}]+)?""")
    private val AssCue = Regex("""Dialogue:\s*(?:Marked=)?\d{1,6},\s*\d{1,3}:[0-5]\d:[0-5]\d\.\d{2},\s*\d{1,3}:[0-5]\d:[0-5]\d\.\d{2},.+""", RegexOption.IGNORE_CASE)
}
