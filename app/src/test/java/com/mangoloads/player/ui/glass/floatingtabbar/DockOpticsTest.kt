package com.mangoloads.player.ui.glass.floatingtabbar

import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DockOpticsTest {
    @Test fun compressionNeverFoldsTheSampleOrderAcrossSupportedGeometry() {
        for (dimension in listOf(1f, 24f, 48f, 72f, 120f)) {
            for (height in listOf(.1f, 4f, 12f, 32f)) {
                for (amount in listOf(.1f, 8f, 32f, 64f)) {
                    for (depth in listOf(false, true)) {
                        val optics = checkNotNull(dockLensParameters(dimension, height, amount, depth))
                        assertTrue(optics.band < dimension / 2f)
                        assertTrue(optics.displacement <= optics.band * .55f)
                        var previous = Float.NEGATIVE_INFINITY
                        for (i in 0..200) {
                            val d = optics.band * i / 200f
                            val t = d / optics.band
                            val edge = 1f - t * t * (3f - 2f * t)
                            val sample = d + optics.displacement * edge +
                                (dimension / 2f - d) * optics.magnification
                            assertTrue("Monotonic sample order for $optics at $d", sample >= previous - .0001f)
                            previous = sample
                        }
                    }
                }
            }
        }
    }

    @Test fun zeroOrInvalidUserOpticsDoNotCreateAShader() {
        assertNull(dockLensParameters(48f, 0f, 32f, true))
        assertNull(dockLensParameters(48f, 12f, 0f, true))
        assertNull(dockLensParameters(Float.NaN, 12f, 32f, true))
        assertNotNull(dockLensParameters(48f, 12f, 32f, true))
    }
}
