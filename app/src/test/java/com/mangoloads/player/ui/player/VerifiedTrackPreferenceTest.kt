package com.mangoloads.player.ui.player

import org.junit.Assert.*
import org.junit.Test

class VerifiedTrackPreferenceTest {
    @Test fun fingerprintUsesLanguageRoleAndVariantButNeverTrackOrderOrRawLabels() {
        fun signature(language: String = "EN_us", roles: Int = 0, channels: Int = 6, forced: Boolean = false) =
            semanticTrackFingerprint(StoredTrackType.AUDIO, language, "AUDIO/AC3", "Owned commentary", roles, forced, channels)
        val main = signature()
        assertEquals(main, signature("en-US"))
        assertEquals(main, signature())
        assertNotEquals(main, signature("fr-FR"))
        assertNotEquals(main, signature(roles = 1))
        assertNotEquals(main, signature(channels = 2))
        assertNotEquals(main, signature(forced = true))
        assertTrue(main.matches(Regex("[0-9a-f]{64}")))
        assertFalse(main.contains("commentary"))
    }

    @Test fun explicitOffIsNotAnAudioChoiceAndUnknownKeysDoNotBecomeOverrides() {
        assertEquals(VerifiedTrackPreference.Off, VerifiedTrackPreference.read("off", StoredTrackType.SUBTITLES))
        assertNull(VerifiedTrackPreference.read("off", StoredTrackType.AUDIO))
        assertEquals(VerifiedTrackPreference.Automatic, VerifiedTrackPreference.read("automatic", StoredTrackType.AUDIO))
        assertNull(VerifiedTrackPreference.read("untrusted legacy label", StoredTrackType.SUBTITLES))
        val chosen = VerifiedTrackPreference.Match("0".repeat(64))
        assertEquals(chosen, VerifiedTrackPreference.read(chosen.encode(), StoredTrackType.SUBTITLES))
    }
}
