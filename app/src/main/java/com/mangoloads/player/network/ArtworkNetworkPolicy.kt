package com.mangoloads.player.network

/** Approved catalogue images must never follow a redirect to another or unreviewed host. */
internal fun rejectCatalogueRedirect(initialHost: String, finalHost: String, redirectCount: Int): Boolean {
    val catalogue = initialHost == "images.metahub.space" ||
        initialHost == "episodes.metahub.space" ||
        initialHost == "images.cinemeta.strem.io"
    return catalogue && (redirectCount != 0 || finalHost != initialHost)
}
