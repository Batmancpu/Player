package com.mangoloads.player.ui.player

/** Artwork is independent of animation preference and buffering duration. */
internal fun keepOpeningArtwork(firstFrame: Boolean, error: Boolean, ended: Boolean): Boolean =
    !firstFrame && !error && !ended
