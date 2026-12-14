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
    var sawMedia = false
    while (cursor < bytes.size) {
        require(bytes.size - cursor >= 8)
        val size = parsed.getInt(cursor)
        val type = String(bytes, cursor + 4, 4, Charsets.US_ASCII)
        require(size in 8..(bytes.size - cursor))
        if (type == "mdat") sawMedia = true
        if (type == "moov") {
            require(movie == -1) { "Owned fixture contains more than one moov box" }
            movie = cursor
            movieSize = size
        }
        cursor += size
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
    val media = atom("moov", metadata + bytes.copyOfRange(movie + 8, movie + movieSize))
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
