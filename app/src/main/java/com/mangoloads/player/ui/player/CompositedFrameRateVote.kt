package com.mangoloads.player.ui.player

import android.os.Build
import android.view.Display
import android.view.Surface
import android.view.SurfaceHolder
import kotlin.math.abs
import kotlin.math.roundToInt

internal object SourceCadence {
    /** Request the content rate, never a hard-coded display mode. Unknown or fractional mismatch is neutral. */
    fun compatibleVote(contentFps: Float, displayRates: FloatArray): Float {
        if (!contentFps.isFinite() || contentFps !in 15f..120f) return 0f
        return contentFps.takeIf {
            displayRates.any { refresh ->
                if (!refresh.isFinite() || refresh < 15f) return@any false
                val multiple = (refresh / contentFps).roundToInt()
                multiple in 1..8 && abs(refresh - multiple * contentFps) <= maxOf(.12f, refresh * .0011f)
            }
        } ?: 0f
    }
}

/** Applies only to GLSurfaceView's window surface, not the decoder's SurfaceTexture producer. */
internal class CompositedFrameRateVote(
    private val holder: SurfaceHolder,
    private val currentDisplay: () -> Display?,
) : SurfaceHolder.Callback {
    private var requested = 0f
    private var applied = 0f
    private var ready = false
    private var closed = false

    /** Last successful advisory Surface call; not the current hardware display mode. */
    val recordedRequest: Float get() = applied

    init { holder.addCallback(this) }

    fun update(contentFps: Float) {
        if (closed || Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return
        val validated = contentFps.takeIf { it.isFinite() && it in 15f..120f } ?: 0f
        if (requested == validated) return
        requested = validated
        apply()
    }

    override fun surfaceCreated(holder: SurfaceHolder) {
        ready = true
        applied = 0f
        apply()
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
        apply()
    }

    override fun surfaceDestroyed(holder: SurfaceHolder) {
        clear()
        ready = false
    }

    fun close() {
        if (closed) return
        clear()
        closed = true
        holder.removeCallback(this)
    }

    private fun clear() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && applied != 0f && holder.surface.isValid) {
            runCatching { setRate(holder.surface, 0f) }
        }
        applied = 0f
    }

    @androidx.annotation.RequiresApi(Build.VERSION_CODES.R)
    private fun setRate(surface: Surface, fps: Float) {
        val compatibility = if (fps > 0f) Surface.FRAME_RATE_COMPATIBILITY_FIXED_SOURCE else Surface.FRAME_RATE_COMPATIBILITY_DEFAULT
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            surface.setFrameRate(fps, compatibility, Surface.CHANGE_FRAME_RATE_ONLY_IF_SEAMLESS)
        } else {
            surface.setFrameRate(fps, compatibility)
        }
    }

    private fun apply() {
        if (closed || !ready || Build.VERSION.SDK_INT < Build.VERSION_CODES.R || !holder.surface.isValid) return
        val target = if (requested <= 0f) 0f else {
            val display = currentDisplay()
            val current = display?.mode
            val alternatives = display?.supportedModes.orEmpty().filter {
                current != null && current.physicalWidth == it.physicalWidth && current.physicalHeight == it.physicalHeight
            }.map { it.refreshRate }.toFloatArray()
            SourceCadence.compatibleVote(requested, alternatives)
        }
        if (applied == target) return
        try {
            setRate(holder.surface, target)
            applied = target
        } catch (_: IllegalArgumentException) {
            // Surface or display can be withdrawn asynchronously. Leave normal playback untouched.
        } catch (_: IllegalStateException) {
            // An abandoned surface cannot retain a useful vote.
        }
    }
}
