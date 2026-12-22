package com.mangoloads.player.ui.cinema

import com.mangoloads.player.diagnostics.QualityTracePoint
import com.mangoloads.player.diagnostics.qualityTrace
import com.mangoloads.player.ui.library.LocalTitle
import com.mangoloads.player.ui.library.searchWords

/** A completed search. Keep its rows until a newer result is ready in the same tree. */
internal data class CinemaSearchProjection(
    val query: String,
    val source: List<LocalTitle>,
    val rows: List<LocalTitle>,
) {
    fun isCurrent(input: String, titles: List<LocalTitle>): Boolean =
        query == input.trim() && source == titles
}

internal fun retainedSearchRows(
    projection: CinemaSearchProjection?,
    titles: List<LocalTitle>,
): List<LocalTitle>? {
    if (projection == null) return null
    if (projection.source == titles) return projection.rows
    // A hidden or deleted title must disappear immediately, even during a new query.
    val current = titles.associateBy { it.key }
    return projection.rows.mapNotNull { current[it.key] }
}

/** Local ranking is stable across provider reorderings. Cancellation is checked per title and file. */
internal fun findCinemaTitles(titles: List<LocalTitle>, query: String, checkActive: () -> Unit = {}): List<LocalTitle> = qualityTrace(QualityTracePoint.SEARCH) {
    val words = searchWords(query)
    if (words.isEmpty()) return@qualityTrace titles
    val phrase = words.joinToString(" ")
    data class Match(val title: LocalTitle, val rank: Int, val label: String)
    val matches = ArrayList<Match>()
    for (title in titles) {
        checkActive()
        val name = searchWords(title.title)
        val label = name.joinToString(" ")
        val tokens = name + listOfNotNull(title.year?.toString())
        val initials = name.mapNotNull { word ->
            if (word.isEmpty()) null else String(Character.toChars(word.codePointAt(0)))
        }.joinToString("")
        val rank = when {
            label == phrase || tokens.joinToString(" ") == phrase -> 0
            label.startsWith(phrase) -> 1
            words.all { word -> tokens.any { it == word } } -> 2
            words.size == 1 && phrase.length >= 2 && initials == phrase -> 3
            words.all { word -> tokens.any { it.contains(word) } } -> 4
            else -> {
                val files = title.files.flatMap { checkActive(); searchWords(it.displayName) }
                if (words.all { word -> (tokens + files).any { it.contains(word) } }) 5 else continue
            }
        }
        matches.add(Match(title, rank, label))
    }
    matches.sortedWith(compareBy<Match>({ it.rank }, { it.label }, { it.title.year ?: 0 }, { it.title.key }))
        .map { it.title }
}
