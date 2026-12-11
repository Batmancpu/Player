package com.mangoloads.player.ui.cinema

internal enum class CinemaTab(val label: String) { HOME("Home"), MOVIES("Movies"), SHOWS("Shows"), SEARCH("Search") }

internal data class CinemaRoute(
    val tab: CinemaTab,
    val title: String?,
    val files: Boolean,
    val settings: Boolean,
    val appearance: Boolean,
)

/** The exact source occurrence and destination route, not just a title ID. */
internal data class PosterLink(val key: String, val source: CinemaRoute, val destination: CinemaRoute) {
    fun connects(from: CinemaRoute, to: CinemaRoute): Boolean =
        (from == source && to == destination) || (from == destination && to == source)

    fun matchesArtwork(route: CinemaRoute, artworkKey: String): Boolean =
        (route == source && artworkKey == key) ||
            (route == destination && artworkKey == "hero:${destination.title}")
}

/** One link per navigation edge, including repeated visits to the same title. */
internal data class PosterLinkStack(private val links: List<PosterLink> = emptyList()) {
    fun push(link: PosterLink): PosterLinkStack =
        PosterLinkStack(if (link.source.title == null) listOf(link) else links + link)

    fun pop(from: CinemaRoute, to: CinemaRoute): Pair<PosterLinkStack, PosterLink?> {
        val last = links.lastOrNull()
        // Missing or inconsistent history (including recreation) must never
        // animate to an unrelated occurrence. Let the route change normally.
        if (last == null || last.destination != from || last.source != to) {
            return PosterLinkStack() to null
        }
        return PosterLinkStack(links.dropLast(1)) to last
    }
}
