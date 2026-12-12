package com.mangoloads.player.ui.library

/** Already-cached public Cinemeta fields, where video ID is series IMDb ID + season + episode. */
internal data class CachedEpisodeEvidence(val id: String, val season: Int, val episode: Int)

/**
 * Validate rather than manufacture an episode association. Caller must first prove that the
 * cache row was bound to this selected edition's exact verified local revision.
 */
internal fun corroboratedEpisodeMatch(
    selected: ParsedMediaName.Episode,
    localGroup: List<ParsedMediaName.Episode>,
    cachedSeriesImdbId: String,
    cacheIsManual: Boolean?,
    matchedSeriesYear: Int?,
    providerEpisodes: List<CachedEpisodeEvidence>,
): WatchPublicMatch? {
    if (providerEpisodes.size !in 1..5_000 || localGroup.size !in 1..5_000) return null
    val seriesName = selected.series
    if (localGroup.any { !it.series.equals(seriesName, ignoreCase = true) }) return null
    val years = localGroup.mapNotNull { it.year }.toSet()
    if (years.size > 1 || (years.isNotEmpty() && matchedSeriesYear != null && matchedSeriesYear !in years)) return null
    if (cacheIsManual == false && (selected.year == null || selected.year != matchedSeriesYear)) return null

    fun isSelectedSlot(season: Int, episode: Int) = season == selected.season && episode == selected.episode
    if (localGroup.singleOrNull { isSelectedSlot(it.season, it.episode) } != selected) return null
    val match = chooseArchivedPublicMatch(
        true, selected.season, selected.episode, cachedSeriesImdbId, cacheIsManual, null,
    ) ?: return null
    val id = "${match.identity.imdbId}:${selected.season}:${selected.episode}"
    val row = providerEpisodes.singleOrNull { it.id == id || isSelectedSlot(it.season, it.episode) } ?: return null
    if (row.id != id || !isSelectedSlot(row.season, row.episode)) return null
    return match
}
