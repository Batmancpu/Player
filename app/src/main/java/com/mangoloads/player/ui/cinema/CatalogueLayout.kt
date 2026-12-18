package com.mangoloads.player.ui.cinema

/** Catalogue geometry is based on available window width and the user's font scale. */
internal data class CatalogueLayout(
    val gridColumns: Int,
    val genreColumns: Int,
    val posterWidthDp: Int,
    val resumeWidthDp: Int,
    val heroHeightDp: Int,
) {
    companion object {
        fun resolve(widthDp: Int, heightDp: Int, fontScale: Float): CatalogueLayout {
            val width = widthDp.coerceAtLeast(1)
            val scale = fontScale.takeIf { it.isFinite() && it > 0f } ?: 1f
            val largeText = scale >= 1.3f
            val columns = when {
                width >= 1000 && !largeText -> 5
                width >= 760 && !largeText -> 4
                width >= 540 && !largeText -> 3
                width >= 760 -> 3
                else -> 2
            }
            val genreColumns = when {
                width >= 900 && !largeText -> 5
                width >= 600 && !largeText -> 4
                width >= 350 && !largeText -> 3
                width >= 760 -> 3
                else -> 2
            }
            // A shelf keeps the next poster partially visible on normal phone widths.
            val poster = (width * if (largeText) .42f else .35f).toInt().coerceIn(116, 172)
            val resume = (width * .54f).toInt().coerceIn(168, 264)
            val hero = (heightDp.coerceAtLeast(1) * .83f).toInt().coerceIn(340, 760)
            return CatalogueLayout(columns, genreColumns, poster, resume, hero)
        }
    }
}

/** Unknown durations never fabricate a progress bar or percentage. */
internal fun catalogueResumeProgress(positionMs: Long, durationMs: Long): Float? =
    if (durationMs <= 0L) null else (positionMs.coerceIn(0L, durationMs).toDouble() / durationMs).toFloat()

/** A long title and an asynchronously loaded logo reserve the same vertical slot. */
internal fun catalogueTitleMarkHeight(fontScale: Float): Int =
    (76f * (fontScale.takeIf { it.isFinite() } ?: 1f).coerceAtLeast(1f)).toInt()

/** Episode cards occupy roughly two thirds of the inset content area. */
internal fun catalogueEpisodeWidth(widthDp: Int): Int =
    ((widthDp - 36).coerceAtLeast(1) * .65f).toInt().coerceIn(144, 440)
