package com.mangoloads.player.ui.player

internal data class EmbeddedChapterMark(val periodStartMs: Long, val periodEndMs: Long?, val title: String?, val hidden: Boolean)
internal data class PlaybackChapter(val positionMs: Long, val title: String?)

internal fun playbackChapters(trackMarks: List<List<EmbeddedChapterMark>>, offsetMs: Long, durationMs: Long): List<PlaybackChapter> {
    if (offsetMs < 0L || durationMs <= 0L || trackMarks.size !in 1..8 || trackMarks.any { it.size > 256 }) return emptyList()
    val alternatives = trackMarks.filter { it.isNotEmpty() }.map { marks ->
        marks.filter {
            !it.hidden && it.periodStartMs >= offsetMs && it.periodStartMs - offsetMs < durationMs &&
                (it.periodEndMs == null || it.periodEndMs > it.periodStartMs)
        }.groupBy { it.periodStartMs - offsetMs }.toSortedMap().map { (position, rows) ->
            PlaybackChapter(position, rows.mapNotNull { safeChapterTitle(it.title) }.distinct().singleOrNull())
        }
    }.filter { it.isNotEmpty() }
    val first = alternatives.firstOrNull() ?: return emptyList()
    val positions = first.map(PlaybackChapter::positionMs)
    if (alternatives.any { it.map(PlaybackChapter::positionMs) != positions }) return emptyList()
    return first.mapIndexed { i, row -> row.copy(title = alternatives.mapNotNull { it[i].title }.distinct().singleOrNull()) }
}

private fun safeChapterTitle(raw: String?): String? = raw?.take(180)
    ?.filterNot { it.isISOControl() || Character.getType(it) == Character.FORMAT.toInt() }
    ?.trim()?.takeIf { it.isNotEmpty() }
