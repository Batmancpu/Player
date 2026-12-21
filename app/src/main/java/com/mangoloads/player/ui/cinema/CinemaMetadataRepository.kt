package com.mangoloads.player.ui.cinema

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.mangoloads.player.ui.library.CinemaMetadata
import com.mangoloads.player.ui.library.LocalTitle
import com.mangoloads.player.ui.library.cinemaMetadata
import com.mangoloads.player.ui.library.rememberStoreListing

@Composable
internal fun rememberCinemaMetadata(tree: String, title: LocalTitle): CinemaMetadata {
    val listing = rememberStoreListing(tree, title)
    val snapshot = LocalImdbSnapshot.current
    return remember(listing, snapshot) { cinemaMetadata(listing, snapshot) }
}
