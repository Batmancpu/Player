package com.mangoloads.player.ui.player

import org.junit.Assert.*
import org.junit.Test

class WatchEditionIdentityTest {
    @Test fun stableOnlyForTheSameObservedRevision() {
        val edition = checkNotNull(WatchEditionIdentity.fromVerifiedDocument("tree", "doc", 10, 20))
        assertEquals(edition, WatchEditionIdentity.fromVerifiedDocument("tree", "doc", 10, 20))
        assertEquals(edition, WatchEditionIdentity.fromDigest(edition.bytes()))
        assertNotEquals(edition, WatchEditionIdentity.fromVerifiedDocument("tree", "doc", 11, 20))
        assertNotEquals(edition, WatchEditionIdentity.fromVerifiedDocument("tree", "doc", 10, 21))
        assertNotEquals(edition, WatchEditionIdentity.fromVerifiedDocument("other", "doc", 10, 20))
        assertNotEquals(edition, WatchEditionIdentity.fromVerifiedDocument("tree", "other", 10, 20))
        assertEquals("WatchEditionIdentity(redacted)", edition.toString())
    }

    @Test fun identitiesAreLengthDelimitedAndUnknownRevisionsAreRejected() {
        assertNotEquals(
            WatchEditionIdentity.fromVerifiedDocument("ab", "c", 1, 1),
            WatchEditionIdentity.fromVerifiedDocument("a", "bc", 1, 1),
        )
        assertNull(WatchEditionIdentity.fromVerifiedDocument("tree", "doc", -1, 1))
        assertNull(WatchEditionIdentity.fromVerifiedDocument("tree", "doc", 1, 0))
        assertNull(WatchEditionIdentity.fromVerifiedDocument("tree", "", 1, 1))
    }
}
