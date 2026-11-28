package com.mangoloads.player.ui.player

import android.graphics.Bitmap
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.PixelCopy
import android.view.SurfaceView
import androidx.annotation.RequiresApi
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/**
 * Copies one quarter-resolution local video frame for the short time the
 * playback controls are visible. SurfaceView content is outside Compose's
 * recorded layer, so a live layer backdrop otherwise samples black.
 */
@RequiresApi(Build.VERSION_CODES.O)
internal suspend fun copyVideoFrameForGlass(surface: SurfaceView): ImageBitmap? {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O || surface.width <= 0 ||
        surface.height <= 0 || !surface.holder.surface.isValid
    ) return null

    val bitmap = try {
        Bitmap.createBitmap(
            (surface.width / FRAME_SCALE).coerceAtLeast(1),
            (surface.height / FRAME_SCALE).coerceAtLeast(1),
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
                } else if (result == PixelCopy.SUCCESS) {
                    continuation.resume(bitmap.asImageBitmap())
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

private const val FRAME_SCALE = 4
