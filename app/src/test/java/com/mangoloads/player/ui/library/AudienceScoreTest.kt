package com.mangoloads.player.ui.library

import org.junit.Assert.*
import org.junit.Test

class AudienceScoreTest {
    @Test fun requiresExplicitValidIdentityAndDecimal() {
        assertEquals(8.4, localAudienceScore("tt1234567", "8.4")!!.value, .001)
        for (invalid in listOf("NaN", "Infinity", "0", "11", "8/10", "1e1", "")) {
            assertNull(localAudienceScore("tt1234567", invalid))
        }
        assertNull(localAudienceScore("other", "8.4"))
    }
}
