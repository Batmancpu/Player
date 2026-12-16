package com.mangoloads.player.ui.cinema

import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test

class PersonInitialsTest {
    @Test fun usesFirstAndLastWholeGrapheme() {
        assertEquals("JP", personInitials("Jae Min Park", Locale.ENGLISH))
        assertEquals("AD", personInitials("Ana-María Díaz", Locale.ENGLISH))
        assertEquals("K", personInitials("Kai", Locale.ENGLISH))
        assertEquals("E\u0301D", personInitials("e\u0301va Diaz", Locale.ENGLISH))
        assertEquals("•", personInitials("..."))
    }
}
