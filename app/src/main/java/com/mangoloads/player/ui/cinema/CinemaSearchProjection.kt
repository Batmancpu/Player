package com.mangoloads.player.ui.cinema

import com.mangoloads.player.ui.library.LocalTitle

/** A completed search. Keep its rows until a newer result is ready in the same tree. */
internal data class CinemaSearchProjection(
    val query: String,
    val source: List<LocalTitle>,
    val rows: List<LocalTitle>,
) {
    fun isCurrent(input: String, titles: List<LocalTitle>): Boolean =
        query == input.trim() && source === titles
}

internal fun retainedSearchRows(
    projection: CinemaSearchProjection?,
    titles: List<LocalTitle>,
): List<LocalTitle>? {
    if (projection == null) return null
    if (projection.source === titles) return projection.rows
    // A hidden or deleted title must disappear immediately, even during a new query.
    val current = titles.associateBy { it.key }
    return projection.rows.mapNotNull { current[it.key] }
}
