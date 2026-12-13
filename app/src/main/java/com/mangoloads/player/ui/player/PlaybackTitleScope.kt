package com.mangoloads.player.ui.player

import com.mangoloads.player.ui.library.WatchMatchEvidence
import com.mangoloads.player.ui.library.WatchPublicMatch
import java.nio.ByteBuffer
import java.security.MessageDigest
import java.util.Locale

/** No group setting from a guessed filename or unconfirmed catalogue recommendation. */
internal class PlaybackTitleScope private constructor(
    internal val key: String,
    val isSeries: Boolean,
) {
    override fun equals(other: Any?): Boolean = other is PlaybackTitleScope && key == other.key && isSeries == other.isSeries
    override fun hashCode(): Int = 31 * key.hashCode() + isSeries.hashCode()
    override fun toString(): String = "PlaybackTitleScope(redacted)"

    companion object {
        fun fromVerifiedMatch(tree: String, match: WatchPublicMatch?): PlaybackTitleScope? {
            if (tree.length !in 1..4_096 || tree.isBlank() || match == null ||
                match.provenance == WatchMatchEvidence.CACHED_CATALOGUE_MATCH
            ) return null
            val scope = tree.encodeToByteArray()
            val digest = MessageDigest.getInstance("SHA-256")
            digest.update("brrPlayer playback settings group v1".encodeToByteArray())
            digest.update(ByteBuffer.allocate(4).putInt(scope.size).array())
            digest.update(scope)
            val opaque = digest.digest(match.identity.groupKey.encodeToByteArray())
                .joinToString("") { "%02x".format(Locale.ROOT, it) }
            return PlaybackTitleScope(opaque, match.identity.isSeries)
        }
    }
}
