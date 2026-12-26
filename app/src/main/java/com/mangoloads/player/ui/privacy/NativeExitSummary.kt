package com.mangoloads.player.ui.privacy

import java.io.InputStream
import org.json.JSONArray
import org.json.JSONObject

/** A small, allowlisted projection of Android's debuggerd/proto/tombstone.proto.
 * Never retain the raw trace, process arguments, absolute addresses, or file paths.
 */
internal data class NativeExitFrame(val module: String, val buildId: String, val relativePc: Long)
internal data class NativeExitSummary(val signal: Int?, val frames: List<NativeExitFrame>)

private val allowedModules = setOf(
    "libavcodec.so", "libavformat.so", "libavutil.so", "libswresample.so", "libswscale.so",
    "libass.so", "libmediainfo.so", "libmedia3ext.so", "libglasmio_liquid_menu_sdf.so",
    "libc.so", "libart.so", "libhwui.so",
)
private val buildIdPattern = Regex("[a-fA-F0-9]{8,64}")

internal fun NativeExitSummary.toStoredJson(): JSONObject = JSONObject()
    .put("signal", signal ?: 0)
    .put("frames", JSONArray().apply {
        frames.forEach { put(JSONObject().put("module", it.module).put("build", it.buildId).put("pc", it.relativePc)) }
    })

internal fun storedNativeExitSummary(json: JSONObject?): NativeExitSummary? {
    if (json == null) return null
    val signal = json.optInt("signal").takeIf { it in 1..64 }
    val array = json.optJSONArray("frames") ?: JSONArray()
    val frames = (0 until minOf(array.length(), 8)).mapNotNull { index ->
        val entry = array.optJSONObject(index) ?: return@mapNotNull null
        val module = entry.optString("module")
        val build = entry.optString("build")
        val pc = entry.optLong("pc", -1)
        if (module in allowedModules && buildIdPattern.matches(build) && pc >= 0)
            NativeExitFrame(module, build, pc) else null
    }
    return if (signal == null && frames.isEmpty()) null else NativeExitSummary(signal, frames)
}

private data class WireField(val number: Int, val value: Long?, val bytes: IntRange?)
private class WireReader(private val data: ByteArray, range: IntRange = data.indices) {
    private var pos = range.first
    private val end = range.last + 1
    private fun varint(): Long {
        var result = 0L
        for (shift in 0..63 step 7) {
            require(pos < end)
            val b = data[pos++].toInt() and 255
            if (shift == 63) require(b <= 1)
            result = result or ((b and 127).toLong() shl shift)
            if (b and 128 == 0) return result
        }
        error("Invalid varint")
    }
    fun fields(): Sequence<WireField> = sequence {
        var count = 0
        while (pos < end) {
            require(++count <= 100_000)
            val tag = varint()
            val number = (tag ushr 3).toInt()
            require(number > 0)
            when ((tag and 7).toInt()) {
                0 -> yield(WireField(number, varint(), null))
                1, 5 -> {
                    val length = if ((tag and 7L) == 1L) 8 else 4
                    require(length <= end - pos)
                    pos += length
                }
                2 -> {
                    val length = varint()
                    require(length >= 0 && length <= (end - pos).toLong())
                    val range = pos until (pos + length.toInt())
                    pos += length.toInt()
                    yield(WireField(number, null, range))
                }
                else -> error("Unsupported wire type")
            }
        }
    }
}

internal fun parseNativeExitSummary(input: InputStream): NativeExitSummary? = try {
    // A truncated protobuf is never treated as a complete trace.
    val limit = 2 * 1024 * 1024
    val buffer = ByteArray(limit + 1)
    var size = 0
    while (size < buffer.size) {
        val count = input.read(buffer, size, buffer.size - size)
        if (count < 0) break
        require(count > 0)
        size += count
    }
    if (size > limit) null else parseNativeExitBytes(buffer.copyOf(size))
} catch (_: Exception) { null }

private fun parseNativeExitBytes(data: ByteArray): NativeExitSummary? {
    fun fields(range: IntRange) = WireReader(data, range).fields().toList()
    fun string(range: IntRange?): String? = range?.takeIf { it.count() <= 256 }
        ?.let { String(data, it.first, it.count(), Charsets.UTF_8) }
    val top = fields(data.indices)
    val pid = top.firstOrNull { it.number == 5 }?.value
    val tid = top.firstOrNull { it.number == 6 }?.value ?: pid
    val signal = top.firstOrNull { it.number == 10 }?.bytes?.let(::fields)
        ?.firstOrNull { it.number == 1 }?.value?.toInt()?.takeIf { it in 1..64 }
    val thread = top.asSequence().filter { it.number == 16 }.mapNotNull { it.bytes }
        .map(::fields).firstOrNull { entry -> entry.firstOrNull { it.number == 1 }?.value == tid }
        ?.firstOrNull { it.number == 2 }?.bytes
    val frames = thread?.let(::fields).orEmpty().asSequence().filter { it.number == 4 }
        .mapNotNull { it.bytes }.mapNotNull { range ->
            val frame = fields(range)
            val module = string(frame.firstOrNull { it.number == 6 }?.bytes)?.substringAfterLast('/')
            val build = string(frame.firstOrNull { it.number == 8 }?.bytes)?.lowercase()
            val pc = frame.firstOrNull { it.number == 1 }?.value
            if (module !in allowedModules || build == null || !buildIdPattern.matches(build) || pc == null || pc < 0) null
            else NativeExitFrame(checkNotNull(module), build, pc)
        }.take(8).toList()
    return if (signal == null && frames.isEmpty()) null else NativeExitSummary(signal, frames)
}
