package com.mangoloads.player.data.backup

import java.io.InputStream

internal enum class CaptionBackupField { STYLE, TEXT_SIZE, BOTTOM_PADDING, DELAY }

internal data class CaptionBackupPreview(
    val current: PortableCaptions,
    val incoming: PortableCaptions,
) {
    val changedFields: Set<CaptionBackupField> get() = buildSet {
        if (current.style != incoming.style) add(CaptionBackupField.STYLE)
        if (current.textSize != incoming.textSize) add(CaptionBackupField.TEXT_SIZE)
        if (current.bottomPadding != incoming.bottomPadding) add(CaptionBackupField.BOTTOM_PADDING)
        if (current.delayMs != incoming.delayMs) add(CaptionBackupField.DELAY)
    }
}

/** Read-only: authenticate and validate the entire selected document before reading live state. */
internal fun previewCaptionBackup(
    source: InputStream,
    password: CharArray,
    current: () -> PortableCaptions,
): CaptionBackupPreview {
    val clear = PortableBackupEnvelope.decrypt(source, password)
    try {
        val incoming = PortableCaptionCodec.decode(clear)
        return CaptionBackupPreview(current(), incoming)
    } finally {
        clear.fill(0)
    }
}
