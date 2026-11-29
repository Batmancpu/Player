package com.mangoloads.player.ui.library

import java.util.Locale

/** One source of truth for locally indexed video containers and playable sidecars. */
internal object LocalMediaFileTypes {
    val videoExtensions: Set<String> = setOf(
        "mp4", "m4v", "mkv", "avi", "mov", "webm", "ts", "m2ts",
        "mpg", "mpeg", "wmv", "flv", "asf", "divx", "3gp", "3g2",
    )

    val legacyContainerMimeTypes: Map<String, String> = mapOf(
        "avi" to "video/x-msvideo",
        "divx" to "video/x-msvideo",
        "asf" to "video/x-ms-asf",
        "wmv" to "video/x-ms-wmv",
        "flv" to "video/x-flv",
    )

    val subtitleMimeTypes: Map<String, String> = mapOf(
        "srt" to "application/x-subrip",
        "vtt" to "text/vtt",
        "ass" to "text/x-ssa",
        "ssa" to "text/x-ssa",
        "ttml" to "application/ttml+xml",
    )

    val subtitleExtensions: Set<String> = subtitleMimeTypes.keys

    fun extensionOf(displayName: String): String =
        displayName.substringAfterLast('.', "").lowercase(Locale.ROOT)

    fun subtitleMimeType(displayName: String): String? = subtitleMimeTypes[extensionOf(displayName)]

    fun legacyContainerMimeType(displayName: String): String? = legacyContainerMimeTypes[extensionOf(displayName)]
}
