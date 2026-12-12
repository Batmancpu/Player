package com.mangoloads.player.ui.glass.floatingtabbar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DockMorphGeometryTest {
    @Test fun intermediateGeometryContractsAndSeparatesContinuously() {
        for (rtl in listOf(false, true)) for (width in listOf(200f, 284f, 360f, 520f)) {
            for (height in listOf(48f, 54f, 56f, 72f)) {
                var previousWidth = width
                var previousGap = 0f
                for (i in 0..1000) {
                    val p = i / 1000f
                    val frame = DockMorphFrame(width, height, 48f, p, 3f, 3f, 4f, 4, rtl)
                    assertTrue(frame.main.width <= previousWidth + .001f)
                    assertTrue(frame.searchGap >= previousGap - .001f)
                    assertTrue(frame.main.left >= -.001f && frame.main.right <= width + .001f)
                    assertTrue(frame.search.left >= -.001f && frame.search.right <= width + .001f)
                    for (selected in 0..3) {
                        val main = compactMainIndex(selected)
                        assertEquals(1f, frame.iconAlpha(main, selected), 0f)
                        assertEquals(1f, frame.iconAlpha(3, selected), 0f)
                        assertTrue(frame.iconX(main) in frame.main.left..frame.main.right)
                        if (i == 1000) {
                            assertEquals(48f, frame.main.width, .001f)
                            assertEquals(48f, frame.main.height, .001f)
                            assertTrue(frame.searchGap > 0f && frame.searchExposed)
                            assertEquals(0f, frame.labelAlpha(), 0f)
                            assertEquals(frame.main.centerX, frame.iconX(main), .001f)
                            assertEquals(frame.search.centerX, frame.iconX(3), .001f)
                            for (tab in 0..3) if (tab != main && tab != 3) {
                                assertEquals(0f, frame.iconAlpha(tab, selected), 0f)
                            }
                        }
                    }
                    if (i == 0) {
                        assertFalse(frame.searchExposed)
                        assertEquals(width, frame.main.width, 0f)
                        assertEquals(1f, frame.labelAlpha(), 0f)
                    }
                    previousWidth = frame.main.width
                    previousGap = frame.searchGap
                }
            }
        }
    }

    @Test fun collapseOvershootOnlyNarrowsMaterialAndSettlesAtTheSameRest() {
        fun frame(p: Float, rtl: Boolean) = DockMorphFrame(284f, 54f, 48f, p, 3f, 3f, 4f, 4, rtl)
        for (rtl in listOf(false, true)) {
            val rest = frame(1f, rtl)
            val pull = frame(1.04f, rtl)
            val deepest = frame(1.08f, rtl)
            val capped = frame(3f, rtl)
            assertEquals(1f, deepest.progress, 0f)
            assertTrue(rest.mainMaterial.width > pull.mainMaterial.width)
            assertTrue(pull.mainMaterial.width > deepest.mainMaterial.width)
            assertEquals(43.68f, deepest.mainMaterial.width, .01f)
            assertEquals(deepest.mainMaterial, capped.mainMaterial)
            assertEquals(deepest.searchMaterial, capped.searchMaterial)
            assertEquals(rest.main.centerX, deepest.mainMaterial.centerX, .001f)
            assertEquals(rest.search.centerY, deepest.searchMaterial.centerY, .001f)
            for (i in 0..3) {
                assertEquals(rest.compactHitBounds(i, 18.5f), deepest.compactHitBounds(i, 18.5f))
                assertEquals(rest.iconX(i), deepest.iconX(i), 0f)
                assertEquals(rest.iconAlpha(i, 0), deepest.iconAlpha(i, 0), 0f)
            }
            assertEquals(rest.main, rest.mainMaterial)
            assertEquals(rest.search, rest.searchMaterial)
            val expanded = frame(0f, rtl)
            assertEquals(expanded.main, frame(-.1f, rtl).mainMaterial)
            assertEquals(expanded.main, frame(Float.NaN, rtl).mainMaterial)
        }
    }

    @Test fun reverseReadsSameFrameAndSelectedIdentityStaysCommitted() {
        val samples = listOf(0f, .12f, .27f, .5f, .82f, 1f)
        fun frame(p: Float) = DockMorphFrame(284f, 54f, 48f, p, 3f, 3f, 4f, 4, false)
        val forward = samples.map { frame(it).main to frame(it).search }
        val reverse = samples.reversed().map { frame(it).main to frame(it).search }.reversed()
        assertEquals(forward, reverse)
        assertEquals(listOf(0, 1, 2, 0), (0..3).map { compactMainIndex(it) })
        for (p in listOf(.55f, .75f, 1f)) {
            val f = frame(p)
            for (selected in 0..3) {
                val left = f.compactHitBounds(compactMainIndex(selected), 18.5f)
                val right = f.compactHitBounds(3, 18.5f)
                assertTrue(left.right <= right.left)
                assertEquals(48f, left.width, 0f)
                assertEquals(48f, right.height, 0f)
            }
        }
    }
}
