package com.mangoloads.player.ui.glass.backdrop.backdrops

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.positionOnScreen
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import com.mangoloads.player.ui.glass.backdrop.Backdrop

internal data class BackdropFrame(val bitmap: ImageBitmap, val origin: Offset, val surfaceSize: IntSize)

/** One bounded PixelCopy frame in screen coordinates, shared by the player chrome. */
@Stable
internal class SnapshotBackdrop : Backdrop {
    private var frame by mutableStateOf<BackdropFrame?>(null)

    override val isCoordinatesDependent: Boolean = true

    fun showStill(still: BackdropFrame) {
        frame = still
    }

    fun release() {
        frame = null
    }

    override fun DrawScope.drawBackdrop(
        density: Density,
        coordinates: LayoutCoordinates?,
        layerBlock: (GraphicsLayerScope.() -> Unit)?,
    ) {
        val still = frame ?: return
        val panel = coordinates?.takeIf { it.isAttached } ?: return
        val origin = panel.positionOnScreen()
        if (!origin.x.isFinite() || !origin.y.isFinite()) return
        val unitX = (panel.localToScreen(Offset(1f, 0f)) - origin).getDistance()
        val unitY = (panel.localToScreen(Offset(0f, 1f)) - origin).getDistance()
        if (!unitX.isFinite() || !unitY.isFinite() || unitX <= 0f || unitY <= 0f) return
        withTransform({
            scale(1f / unitX, 1f / unitY, pivot = Offset.Zero)
            translate(still.origin.x - origin.x, still.origin.y - origin.y)
            scale(still.surfaceSize.width.toFloat() / still.bitmap.width,
                still.surfaceSize.height.toFloat() / still.bitmap.height, pivot = Offset.Zero)
        }) {
            drawImage(still.bitmap)
        }
    }
}

@Composable
internal fun rememberSnapshotBackdrop(): SnapshotBackdrop = remember { SnapshotBackdrop() }
