package com.mangoloads.player.ui.glass.floatingtabbar

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import org.junit.Assert.assertEquals
import org.junit.Test

class DockGeometryTest {
    @Test fun measuredCapsuleStaysCenteredDuringHorizontalTravel() {
        for (x in listOf(0f, 20f, 100f, 240f)) {
            for (width in listOf(50f, 64f, 100f)) {
                val bounds = dockPillBounds(Offset(x, 32f), Size(width, 56f))
                assertEquals(x, bounds.center.x, .5f)
                assertEquals(32f, bounds.center.y, .5f)
                assertEquals(width, bounds.width, .5f)
            }
        }
    }

    @Test fun degenerateMeasurementsStillHaveAPlaceableSize() {
        val bounds = dockPillBounds(Offset.Zero, Size.Zero)
        assertEquals(1f, bounds.width, 0f)
        assertEquals(1f, bounds.height, 0f)
    }
}
