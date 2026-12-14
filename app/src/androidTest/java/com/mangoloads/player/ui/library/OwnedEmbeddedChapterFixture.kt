package com.mangoloads.player.ui.library

import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.io.File
import java.nio.ByteBuffer

/** Writes two known Nero chapter entries into a test-owned MP4. Tests only. */
internal fun writeOwnedChapterFixture(source: File, output: File) {
    require(source.length() in 16L..4_194_304L)
    val bytes = source.readBytes()
    val parsed = ByteBuffer.wrap(bytes)
    var cursor = 0
    var movie = -1
    var movieSize = 0
    var movieHeader = 8
    var sawMedia = false
    while (cursor < bytes.size) {
        val remaining = bytes.size - cursor
        require(remaining >= 8) { "Truncated owned atom header at $cursor" }
        val shortSize = parsed.getInt(cursor).toLong() and 0xffff_ffffL
        val type = String(bytes, cursor + 4, 4, Charsets.US_ASCII)
        val header = if (shortSize == 1L) 16 else 8
        val atomSize = when (shortSize) {
            1L -> {
                require(remaining >= header) { "Truncated owned extended atom $type at $cursor" }
                parsed.getLong(cursor + 8)
            }
            0L -> remaining.toLong()
            else -> shortSize
        }
        require(atomSize in header.toLong()..remaining.toLong()) {
            "Invalid owned atom $type at $cursor: short=$shortSize full=$atomSize remaining=$remaining"
        }
        // Resolve size-to-EOF explicitly before appending another box; header stays eight bytes.
        if (shortSize == 0L) parsed.putInt(cursor, atomSize.toInt())
        if (type == "mdat") sawMedia = true
        if (type == "moov") {
            require(movie == -1) { "Owned fixture contains more than one moov box" }
            movie = cursor
            movieSize = atomSize.toInt()
            movieHeader = header
        }
        cursor += atomSize.toInt()
    }
    require(sawMedia && movie >= 0) { "Owned fixture is missing media or movie metadata" }
    fun atom(type: String, payload: ByteArray): ByteArray = ByteArrayOutputStream().also { out ->
        DataOutputStream(out).use {
            it.writeInt(payload.size + 8)
            it.write(type.toByteArray(Charsets.US_ASCII))
            it.write(payload)
        }
    }.toByteArray()
    val table = ByteArrayOutputStream().also { out ->
        DataOutputStream(out).use { data ->
            data.writeInt(0x01000000)
            data.writeByte(0)
            data.writeInt(2)
            for ((millis, name) in listOf(0L to "Owned opening", 11_000L to "Owned second chapter")) {
                val label = name.toByteArray(Charsets.UTF_8)
                data.writeLong(millis * 10_000L)
                data.writeByte(label.size)
                data.write(label)
            }
        }
    }.toByteArray()
    val metadata = atom("udta", atom("chpl", table))
    val media = atom("moov", metadata + bytes.copyOfRange(movie + movieHeader, movie + movieSize))
    // Replace the old moov with an exactly same-sized free box. Whether mdat was
    // before or after it, all original sample offsets stay correct.
    val padded = atom("free", ByteArray(movieSize - 8))
    output.outputStream().use {
        it.write(bytes, 0, movie)
        it.write(padded)
        it.write(bytes, movie + movieSize, bytes.size - movie - movieSize)
        it.write(media)
    }
}
