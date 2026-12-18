package com.mangoloads.player.ui.player

import org.junit.Assert.*
import org.junit.Test

class PreviewCoordinatorTest {
    @Test fun onlyCurrentLeaseCanReleaseAndLateCallbacksCannotAffectNextOwner() {
        val coordinator = PreviewCoordinator()
        val key = PreviewOwnerKey("tree", "home", "title")
        val first = coordinator.acquire(key)!!
        assertNull(coordinator.acquire(key.copy(route = "details")))
        coordinator.release(first)
        val next = coordinator.acquire(key.copy(route = "details"))!!
        coordinator.release(first)
        assertFalse(coordinator.owns(first))
        assertTrue(coordinator.owns(next))
        coordinator.release(next)
        assertNull(coordinator.owner.value)
    }
}
