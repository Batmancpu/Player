package com.mangoloads.player.network

import org.junit.Assert.*
import org.junit.Test

class ArtworkNetworkPolicyTest {
    @Test fun catalogueImagesRejectEveryRedirectWhileOtherProvidersKeepTheirCurrentPolicy() {
        assertFalse(rejectCatalogueRedirect("images.metahub.space", "images.metahub.space", 0))
        assertTrue(rejectCatalogueRedirect("images.metahub.space", "images.metahub.space", 1))
        assertTrue(rejectCatalogueRedirect("images.metahub.space", "example.invalid", 1))
        assertFalse(rejectCatalogueRedirect("static.tvmaze.com", "cdn.tvmaze.com", 1))
    }
}
