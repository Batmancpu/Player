package com.mangoloads.player.ui.player

import org.junit.Assert.*
import org.junit.Test

class PlaybackChromeReducerTest {
    private fun step(s: PlaybackChromeReduction, e: ChromeEvent) = PlaybackChromeReducer.reduce(s, e).state

    @Test fun interruptedVisibilityIgnoresStaleCompletion() {
        val hidden = step(PlaybackChromeReduction(), ChromeEvent.Visibility(false))
        val shown = step(hidden, ChromeEvent.Visibility(true))
        assertEquals(ChromeVisibility.REVEALING, shown.visibility)
        assertEquals(shown, step(shown, ChromeEvent.Settled(hidden.transition)))
        assertEquals(ChromeVisibility.VISIBLE, step(shown, ChromeEvent.Settled(shown.transition)).visibility)
    }

    @Test fun firstPointerOwnsActivationAndLeavingDisarms() {
        val down = step(PlaybackChromeReduction(), ChromeEvent.Down(4, "play"))
        assertEquals(down, step(down, ChromeEvent.Down(5, "skip")))
        assertNull(PlaybackChromeReducer.reduce(down, ChromeEvent.Up(5)).activate)
        val outside = step(down, ChromeEvent.Move(4, inside = false, consumed = false))
        val returned = step(outside, ChromeEvent.Move(4, inside = true, consumed = false))
        assertNull(PlaybackChromeReducer.reduce(returned, ChromeEvent.Up(4)).activate)
        assertEquals("play", PlaybackChromeReducer.reduce(down, ChromeEvent.Up(4)).activate)
    }

    @Test fun repeatAndCancellationNeverProduceATap() {
        val down = step(PlaybackChromeReduction(), ChromeEvent.Down(1, "skip"))
        val repeat = step(down, ChromeEvent.Repeat(1))
        assertTrue(repeat.interaction is ChromeInteraction.Repeating)
        assertNull(PlaybackChromeReducer.reduce(repeat, ChromeEvent.Up(1)).activate)
        val cancelled = step(down, ChromeEvent.Cancel)
        assertNull(PlaybackChromeReducer.reduce(cancelled, ChromeEvent.Up(1)).activate)
        val locked = step(down, ChromeEvent.Lock)
        assertEquals(locked, step(locked, ChromeEvent.Visibility(true)))
        assertNull(PlaybackChromeReducer.reduce(locked, ChromeEvent.Up(1)).activate)
        assertTrue(step(locked, ChromeEvent.Unlock).visible)
    }
}
