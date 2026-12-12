package com.mangoloads.player.data.backup

import com.mangoloads.player.data.CaptionPreferenceBounds
import java.io.IOException
import java.nio.ByteBuffer

/** Typed portable playback settings, not a serialized Android preference map. */
internal enum class PortableCaptionStyle(val id: Int, val setting: String) {
    SYSTEM(1, "System"),
    OUTLINE(2, "Outline"),
    BOXED(3, "Boxed");

    companion object {
        fun fromSetting(setting: String): PortableCaptionStyle? = entries.find { it.setting == setting }
    }
}

internal data class PortableCaptions(
    val textSize: Float,
    val bottomPadding: Float,
    val delayMs: Int,
    val style: PortableCaptionStyle,
) {
    init {
        require(textSize in CaptionPreferenceBounds.MIN_CAPTION_TEXT_SIZE..CaptionPreferenceBounds.MAX_CAPTION_TEXT_SIZE)
        require(bottomPadding in CaptionPreferenceBounds.MIN_CAPTION_BOTTOM_PADDING..CaptionPreferenceBounds.MAX_CAPTION_BOTTOM_PADDING)
        require(delayMs in CaptionPreferenceBounds.MIN_CAPTION_DELAY_MS..CaptionPreferenceBounds.MAX_CAPTION_DELAY_MS)
        require(delayMs % CaptionPreferenceBounds.CAPTION_DELAY_STEP_MS == 0)
    }
}

/** Fixed-width section. Use only after envelope authentication; no partial/defaulting imports. */
internal object PortableCaptionCodec {
    private const val VERSION: Byte = 1
    const val ENCODED_BYTES = 2 + Float.SIZE_BYTES * 2 + Int.SIZE_BYTES

    fun encode(value: PortableCaptions): ByteArray = ByteBuffer.allocate(ENCODED_BYTES)
        .put(VERSION).put(value.style.id.toByte())
        .putFloat(value.textSize).putFloat(value.bottomPadding).putInt(value.delayMs).array()

    @Throws(IOException::class)
    fun decode(bytes: ByteArray): PortableCaptions {
        if (bytes.size != ENCODED_BYTES) throw IOException("Invalid caption settings size")
        val buffer = ByteBuffer.wrap(bytes)
        if (buffer.get() != VERSION) throw IOException("Unsupported caption settings version")
        val id = buffer.get().toInt()
        val style = PortableCaptionStyle.entries.find { it.id == id }
            ?: throw IOException("Unsupported caption style")
        return try {
            PortableCaptions(buffer.float, buffer.float, buffer.int, style)
        } catch (_: IllegalArgumentException) {
            throw IOException("Invalid caption values")
        }
    }
}
