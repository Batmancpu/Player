package com.mangoloads.player.ui.library

import java.util.TreeSet

/** Generated JSON payload only; not the XML container, timestamps, or user choices. */
internal class GeneratedMetadataBudget(
    private val maxBytes: Long = 8L * 1024L * 1024L,
    private val maxRecords: Int = 512,
    private val maxRecordBytes: Long = MAX_RECORD_BYTES,
) {
    private data class Entry(val key: String, val bytes: Long, val writtenAt: Long)
    private val byKey = HashMap<String, Entry>()
    private val oldest = TreeSet(compareBy<Entry>({ it.writtenAt }, { it.key }))
    private var bytes = 0L

    init {
        require(maxRecords > 0 && maxRecordBytes in 1L..maxBytes)
    }

    fun restore(key: String, size: Long, writtenAt: Long) {
        remove(key)
        val record = Entry(key, size, writtenAt)
        byKey[key] = record
        oldest.add(record)
        bytes += size
    }

    fun remove(key: String) {
        val previous = byKey.remove(key) ?: return
        oldest.remove(previous)
        bytes -= previous.bytes
    }

    fun usage() = GeneratedCacheUsage(byKey.size, bytes)

    /** Null rejects an oversized write and preserves the previous value, if any. */
    fun admit(key: String, size: Long, writtenAt: Long): List<String>? {
        if (size !in 1L..maxRecordBytes) return null
        restore(key, size, writtenAt)
        return trim(key)
    }

    fun trim(): List<String> = trim(null)

    private fun trim(keep: String?): List<String> = buildList {
        if (keep == null) {
            oldest.filter { it.bytes > maxRecordBytes }.forEach {
                this@GeneratedMetadataBudget.remove(it.key)
                add(it.key)
            }
        }
        while (bytes > maxBytes || byKey.size > maxRecords) {
            val first = oldest.first()
            val victim = if (first.key == keep) oldest.higher(first) ?: break else first
            this@GeneratedMetadataBudget.remove(victim.key)
            add(victim.key)
        }
    }

    companion object {
        const val MAX_RECORD_BYTES = 512L * 1024L
    }
}
