package com.mangoloads.player.ui.library

/** Owner serializes access. Never retains an unverified directory listing. */
internal class ArtworkDirectoryCache<T>(
    private val maxEntries: Int,
    private val ttlMs: Long,
    private val elapsedMs: () -> Long,
) {
    private data class Snapshot<T>(val value: T, val storedAtMs: Long)
    private val entries = LinkedHashMap<String, Snapshot<T>>(16, 0.75f, true)

    init {
        require(maxEntries > 0 && ttlMs > 0L)
    }

    operator fun get(id: String): T? {
        val previous = entries[id] ?: return null
        val now = elapsedMs()
        if (now >= previous.storedAtMs && now - previous.storedAtMs < ttlMs) return previous.value
        entries.remove(id)
        return null
    }

    fun storeComplete(id: String, value: T) {
        entries[id] = Snapshot(value, elapsedMs())
        if (entries.size > maxEntries) entries.remove(entries.keys.first())
    }
}
