package com.mangoloads.player.ui.library

import org.junit.Assert.*
import org.junit.Test

class CatalogueYearPolicyTest {
    @Test fun automaticMatchesRejectRemakesAndPreserveExplicitChoices() {
        assertTrue(catalogueYearCompatible(2021, "2021-04-05", false))
        assertFalse(catalogueYearCompatible(2021, "1984", false))
        assertTrue(catalogueYearCompatible(2021, "1984", true))
        assertTrue(catalogueYearCompatible(null, "1984", false))
        assertTrue(catalogueYearCompatible(2021, null, false))
        assertTrue(catalogueYearCompatible(2021, "unknown", false))
    }
}
