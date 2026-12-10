package com.mangoloads.player.ui.player

import android.graphics.Bitmap
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.PixelCopy
import android.view.SurfaceView
import androidx.annotation.RequiresApi
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.graphics.ImageBitmap
import kotlin.math.roundToInt
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

internal data class BackdropFrame(val bitmap: ImageBitmap, val origin: Offset, val surfaceSize: IntSize)

/** Measures the direct decoder fixture in instrumentation. Playback chrome never calls this. */
@RequiresApi(Build.VERSION_CODES.O)
internal suspend fun copyVideoFrameForGlass(
    surface: SurfaceView,
    accept: (BackdropFrame) -> Boolean = { true },
): BackdropFrame? {
    // First-frame notification and PixelCopy.SUCCESS do not prove the expected
    // decoded image is latched. Poll the actual fixture pixels, not a fixed delay.
    // Return the last valid-sized copy on timeout so the caller's unchanged pixel
    // assertion still fails with its measured sample count if the frame never appears.
    val deadline = SystemClock.elapsedRealtime() + 2_000L
    var latest: BackdropFrame? = null
    do {
        copyLatchedFrame(surface)?.let { frame ->
            latest?.bitmap?.asAndroidBitmap()?.recycle()
            latest = frame
            if (accept(frame)) return frame
        }
        if (!surface.isAttachedToWindow) break
        delay(45)
    } while (SystemClock.elapsedRealtime() < deadline)
    return latest
}

@RequiresApi(Build.VERSION_CODES.O)
private suspend fun copyLatchedFrame(surface: SurfaceView): BackdropFrame? {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O || surface.width <= 0 ||
        surface.height <= 0 || !surface.holder.surface.isValid
    ) return null

    val width = surface.width
    val height = surface.height
    val origin = IntArray(2).also(surface::getLocationOnScreen)
    val ratio = (MAX_CAPTURE_EDGE.toFloat() / maxOf(width, height)).coerceAtMost(.65f)
    val bitmap = try {
        Bitmap.createBitmap(
            (width * ratio).roundToInt().coerceAtLeast(1),
            (height * ratio).roundToInt().coerceAtLeast(1),
            Bitmap.Config.ARGB_8888,
        )
    } catch (_: OutOfMemoryError) {
        return null
    }

    return suspendCancellableCoroutine { continuation ->
        try {
            PixelCopy.request(surface, bitmap, { result ->
                if (!continuation.isActive) {
                    bitmap.recycle()
                } else if (result == PixelCopy.SUCCESS && surface.isAttachedToWindow &&
                    surface.width == width && surface.height == height
                ) {
                    continuation.resume(BackdropFrame(
                        bitmap.asImageBitmap(), Offset(origin[0].toFloat(), origin[1].toFloat()), IntSize(width, height),
                    ))
                } else {
                    bitmap.recycle()
                    continuation.resume(null)
                }
            }, Handler(Looper.getMainLooper()))
        } catch (_: RuntimeException) {
            bitmap.recycle()
            if (continuation.isActive) continuation.resume(null)
        }
    }
}

private const val MAX_CAPTURE_EDGE = 900
