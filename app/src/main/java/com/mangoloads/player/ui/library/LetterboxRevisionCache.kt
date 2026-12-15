package com.mangoloads.player.ui.library

import com.mangoloads.player.ui.player.LetterboxInsets

/** Positive revision-exact crop evidence only; callers must hold their inspection gate. */
internal class LetterboxRevisionCache(private val maximumEntries: Int = 24) {
    init { require(maximumEntries in 1..64) }

    private data class Key(val revision: ResumeFrameEdition, val runtimeMs: Long)
    private val evidence = LinkedHashMap<Key, LetterboxInsets>(maximumEntries, .75f, true)

    fun get(revision: ResumeFrameEdition, runtimeMs: Long): LetterboxInsets? =
        evidence[Key(revision, runtimeMs)]

    fun put(revision: ResumeFrameEdition, runtimeMs: Long, insets: LetterboxInsets) {
        val key = Key(revision, runtimeMs)
        // Do not keep proof for replaced revisions of the same local document.
        evidence.keys.removeAll {
            it != key && it.revision.tree == revision.tree && it.revision.documentId == revision.documentId
        }
        evidence[key] = insets
        if (evidence.size > maximumEntries) {
            val oldest = evidence.keys.iterator()
            oldest.next()
            oldest.remove()
        }
    }
}
