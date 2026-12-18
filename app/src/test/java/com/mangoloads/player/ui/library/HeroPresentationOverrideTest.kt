package com.mangoloads.player.ui.library

import org.junit.Assert.assertEquals
import org.junit.Test

class HeroPresentationOverrideTest {
    @Test fun preservesExplicitChoicesAndRecoversUnknownValues() {
        for (branding in HeroBranding.entries) for (crop in HeroCrop.entries) {
            val choice = HeroPresentationOverride(branding, crop)
            assertEquals(choice, HeroPresentationOverride.decode(choice.encode()))
        }
        assertEquals(HeroPresentationOverride(), HeroPresentationOverride.decode(null))
        assertEquals(HeroPresentationOverride(), HeroPresentationOverride.decode("invalid|invalid"))
    }
}
