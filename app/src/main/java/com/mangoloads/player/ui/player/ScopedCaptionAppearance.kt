package com.mangoloads.player.ui.player

import com.mangoloads.player.data.CaptionPreferenceBounds
import com.mangoloads.player.data.backup.PortableCaptionStyle
import com.mangoloads.player.data.backup.PortableCaptions

/** Null is per-field inheritance, not a reset of other caption fields. */
internal data class ScopedCaptionAppearance(
    val style: PortableCaptionStyle? = null,
    val textSize: Float? = null,
    val bottomPadding: Float? = null,
    val delayMs: Int? = null,
) {
    fun readSafe(): ScopedCaptionAppearance = ScopedCaptionAppearance(
        style,
        textSize?.takeIf {
            it in CaptionPreferenceBounds.MIN_CAPTION_TEXT_SIZE..CaptionPreferenceBounds.MAX_CAPTION_TEXT_SIZE
        },
        bottomPadding?.takeIf {
            it in CaptionPreferenceBounds.MIN_CAPTION_BOTTOM_PADDING..CaptionPreferenceBounds.MAX_CAPTION_BOTTOM_PADDING
        },
        delayMs?.takeIf {
            it in CaptionPreferenceBounds.MIN_CAPTION_DELAY_MS..CaptionPreferenceBounds.MAX_CAPTION_DELAY_MS &&
                it == CaptionPreferenceBounds.normalizeDelayMs(it)
        },
    )

    /** Merge explicit edits with the stored scope; untouched fields continue to inherit. */
    fun mergeEdited(edits: ScopedCaptionAppearance): ScopedCaptionAppearance {
        val next = edits.readSafe()
        return ScopedCaptionAppearance(
            next.style ?: style, next.textSize ?: textSize, next.bottomPadding ?: bottomPadding, next.delayMs ?: delayMs,
        ).readSafe()
    }

    fun encode(): String = listOf(style?.id, textSize, bottomPadding, delayMs).joinToString("|") {
        it?.toString().orEmpty()
    }

    companion object {
        fun decode(value: String?): ScopedCaptionAppearance {
            if (value == null || value.length !in 3..68) return ScopedCaptionAppearance()
            val parts = value.split('|')
            if (parts.size != 4) return ScopedCaptionAppearance()
            val style = parts[0].toIntOrNull()?.let { id -> PortableCaptionStyle.entries.firstOrNull { it.id == id } }
            return ScopedCaptionAppearance(style, parts[1].toFloatOrNull(), parts[2].toFloatOrNull(), parts[3].toIntOrNull())
                .readSafe()
        }
    }
}

internal fun resolveCaptionAppearance(
    app: PortableCaptions,
    title: ScopedCaptionAppearance = ScopedCaptionAppearance(),
    file: ScopedCaptionAppearance = ScopedCaptionAppearance(),
    session: ScopedCaptionAppearance = ScopedCaptionAppearance(),
): PortableCaptions {
    val s = session.readSafe()
    val f = file.readSafe()
    val t = title.readSafe()
    return PortableCaptions(
        textSize = s.textSize ?: f.textSize ?: t.textSize ?: app.textSize,
        bottomPadding = s.bottomPadding ?: f.bottomPadding ?: t.bottomPadding ?: app.bottomPadding,
        delayMs = s.delayMs ?: f.delayMs ?: t.delayMs ?: app.delayMs,
        style = s.style ?: f.style ?: t.style ?: app.style,
    )
}
