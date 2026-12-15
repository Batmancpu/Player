package com.mangoloads.player.ui.cinema

internal enum class CinemaTab(val label: String) { HOME("Home"), MOVIES("Movies"), SHOWS("Shows"), SEARCH("Search") }

internal data class CinemaRoute(
    val tab: CinemaTab,
    val title: String?,
    val files: Boolean,
    val settings: Boolean,
    val appearance: Boolean,
) {
    /** Keep one saveable provider for each visual scene, including during route overlap. */
    val sceneKey: String get() = when {
        files -> "files"
        settings && appearance -> "settings:appearance"
        settings -> "settings"
        title != null -> "title:$title"
        else -> tab.name
    }
}

/** The exact source occurrence and destination route, not just a title ID. */
internal data class PosterLink(val key: String, val source: CinemaRoute, val destination: CinemaRoute) {
    fun connects(from: CinemaRoute, to: CinemaRoute): Boolean =
        (from == source && to == destination) || (from == destination && to == source)

    fun matchesArtwork(route: CinemaRoute, artworkKey: String): Boolean =
        (route == source && artworkKey == key) ||
            (route == destination && artworkKey == "hero:${destination.title}")
}

internal data class PosterArtworkAnchor(val scene: String, val artwork: String)

/** A source occurrence pre-exists a tap; a Details hero only joins its selected navigation edge. */
internal fun posterTransitionAnchor(route: CinemaRoute, artwork: String, link: PosterLink?): PosterArtworkAnchor? {
    if (!artwork.startsWith("hero:")) return PosterArtworkAnchor(route.sceneKey, artwork)
    val edge = link ?: return null
    if (route != edge.destination || !edge.matchesArtwork(route, artwork)) return null
    return PosterArtworkAnchor(edge.source.sceneKey, edge.key)
}

/** One link per navigation edge, including repeated visits to the same title. */
internal data class PosterLinkStack(private val links: List<PosterLink> = emptyList()) {
    fun saveFields(): List<String> = links.flatMap { link ->
        listOf(link.key) + link.source.saveFields() + link.destination.saveFields()
    }

    companion object {
        fun restoreFields(fields: List<String>): PosterLinkStack {
            if (fields.size % 11 != 0) return PosterLinkStack()
            return try {
                PosterLinkStack(fields.chunked(11).map { values ->
                    PosterLink(values[0], restoreRoute(values.subList(1, 6)), restoreRoute(values.subList(6, 11)))
                })
            } catch (_: IllegalArgumentException) {
                PosterLinkStack()
            }
        }

        private fun restoreRoute(fields: List<String>) = CinemaRoute(
            CinemaTab.valueOf(fields[0]), fields[1].ifEmpty { null },
            fields[2].toBooleanStrict(), fields[3].toBooleanStrict(), fields[4].toBooleanStrict(),
        )
    }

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

private fun CinemaRoute.saveFields(): List<String> = listOf(tab.name, title.orEmpty(), files.toString(), settings.toString(), appearance.toString())
