package com.mangoloads.player.ui.player

import android.content.Context
import android.graphics.SurfaceTexture
import com.mangoloads.player.ui.glass.GlassQualityBudget
import android.opengl.GLES11Ext
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import android.view.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.ui.AspectRatioFrameLayout
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference
import com.mangoloads.player.ui.privacy.DiagnosticPixels
import com.mangoloads.player.ui.privacy.LiveOpticalDiagnostic
import com.mangoloads.player.ui.privacy.LiveOpticalDrawSample
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.roundToInt

/** Main-thread patch geometry. The GL thread takes an immutable snapshot when a patch moves. */
internal data class VideoGlassRegion(
    val bounds: Rect,
    val radius: Float,
    val prominent: Boolean = false,
    val angleDegrees: Float = 0f,
    val frosted: Boolean = false,
)

internal class VideoGlassPatches {
    private val bounds = linkedMapOf<Any, VideoGlassRegion>()
    private var publicationPending = false
    val registeredCount: Int get() = bounds.size
    private val publishCallback = android.view.Choreographer.FrameCallback {
        publicationPending = false
        view?.setRegions(bounds.values.toList())
    }
    var view: LiveVideoGlassView? = null
        set(value) {
            field = value
            if (value == null && publicationPending) {
                publicationPending = false
                android.view.Choreographer.getInstance().removeFrameCallback(publishCallback)
            }
            value?.setRegions(bounds.values.toList())
        }

    fun put(key: Any, rect: VideoGlassRegion?) {
        if (bounds[key] == rect) return
        if (rect == null) bounds.remove(key) else bounds[key] = rect
        if (view == null || publicationPending) return
        publicationPending = true
        // Several controls can update their poses during one Compose frame.
        // Publish a single immutable region list on the next display tick.
        android.view.Choreographer.getInstance().postFrameCallback(publishCallback)
    }
}

@Composable
internal fun Modifier.videoGlassPatch(
    patches: VideoGlassPatches?,
    shape: CornerBasedShape = CircleShape,
    prominent: Boolean = false,
    frosted: Boolean = false,
): Modifier {
    if (patches == null) return this
    val key = remember { Any() }
    val density = LocalDensity.current
    DisposableEffect(patches, key) {
        onDispose { patches.put(key, null) }
    }
    return onGloballyPositioned { coordinates ->
        if (!coordinates.isAttached) return@onGloballyPositioned
        val topLeft = coordinates.localToScreen(Offset.Zero)
        val bottomRight = coordinates.localToScreen(Offset(coordinates.size.width.toFloat(), coordinates.size.height.toFloat()))
        if (topLeft.x.isFinite() && topLeft.y.isFinite() && bottomRight.x.isFinite() && bottomRight.y.isFinite()) {
            val bounds = Rect(topLeft, bottomRight)
            val radius = shape.topStart.toPx(Size(bounds.width, bounds.height), density)
            patches.put(key, VideoGlassRegion(bounds, radius, prominent, frosted = frosted))
        }
    }
}

/** A single decoder texture feeds both video and the small, scissored glass regions. */
internal class LiveVideoGlassView(
    context: Context,
    private val player: Player,
    private val failed: () -> Unit,
) : GLSurfaceView(context) {
    private val ended = AtomicBoolean()
    private val failureReported = AtomicBoolean()
    private val renderer = VideoGlassRenderer(
        redraw = ::requestRender,
        inputReady = { input -> post { attachDecoderInput(input) } },
        failure = {
            if (failureReported.compareAndSet(false, true)) post { if (!ended.get()) failed() }
        },
    )
    private val refreshVote = CompositedFrameRateVote(holder) { display }
    val videoFrameAvailable: Boolean get() = renderer.hasFrame
    private var attachedInput: Surface? = null
    // Access on the player/application thread, after the exact current input was set.
    val decoderInputAttached: Boolean get() =
        attachedInput?.let { it === renderer.input && it.isValid } == true && !ended.get()

    private fun attachDecoderInput(input: Surface) {
        if (ended.get() || input !== renderer.input || !input.isValid) return
        val replacing = attachedInput != null && attachedInput !== input
        player.setVideoSurface(input)
        attachedInput = input
        // A paused decoder may retain its last frame on the retired surface.
        // Seek to the same position only when replacing an established input.
        if (replacing && !player.playWhenReady && player.playbackState == Player.STATE_READY &&
            player.isCommandAvailable(Player.COMMAND_SEEK_IN_CURRENT_MEDIA_ITEM)
        ) player.seekTo(player.currentPosition.coerceAtLeast(0L))
    }
    private var patches = emptyList<VideoGlassRegion>()
    private var opticalRegionsVisible = false
    private val position = IntArray(2)
    private var lastOriginX = Int.MIN_VALUE
    private var lastOriginY = Int.MIN_VALUE

    init {
        setEGLContextClientVersion(2)
        setEGLConfigChooser(8, 8, 8, 0, 0, 0)
        preserveEGLContextOnPause = true
        setRenderer(renderer)
        renderMode = RENDERMODE_WHEN_DIRTY
    }

    fun setPatches(updated: List<Rect>) =
        setRegions(updated.map { VideoGlassRegion(it, minOf(it.width, it.height) * .5f) })

    fun setRegions(updated: List<VideoGlassRegion>) {
        if (patches == updated) return
        patches = updated
        publishPatches()
    }

    fun updateVideo(
        size: VideoSize, resize: Int, chromeVisible: Boolean, blur: Float, lens: Float,
        saturation: Float = 1f, rim: Float = .26f, edge: Float = 14f,
        sourceViewport: LetterboxViewport = LetterboxViewport.ORIGINAL,
        sourceFramesPerSecond: Float = 0f,
        qualityBudget: GlassQualityBudget = GlassQualityBudget.FULL,
    ) {
        val aspect = if (size.width > 0 && size.height > 0) size.width * size.pixelWidthHeightRatio / size.height else 0f
        refreshVote.update(sourceFramesPerSecond)
        val state = GlassVideoState(sourceViewport.adjustAspect(aspect), resize, chromeVisible,
            blur, lens, saturation, rim, edge, sourceViewport, qualityBudget)
        if (renderer.state != state) {
            renderer.state = state
            requestRender()
        }
        if (opticalRegionsVisible != chromeVisible) {
            opticalRegionsVisible = chromeVisible
            publishPatches()
        } else if (opticalRegionsVisible) {
            getLocationOnScreen(position)
            if (position[0] != lastOriginX || position[1] != lastOriginY) publishPatches()
        }
    }

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        super.onLayout(changed, left, top, right, bottom)
        if (changed) publishPatches()
    }

    private fun publishPatches() {
        if (!opticalRegionsVisible) {
            if (renderer.patches.isNotEmpty()) {
                renderer.patches = emptyList()
                requestRender()
            }
            return
        }
        getLocationOnScreen(position)
        lastOriginX = position[0]
        lastOriginY = position[1]
        val translated = patches.map { it.copy(bounds = it.bounds.translate(Offset(-lastOriginX.toFloat(), -lastOriginY.toFloat()))) }
        if (renderer.patches != translated) {
            renderer.patches = translated
            requestRender()
        }
    }

    /** Sample only an existing live context, not an extra decoder, readback, or background poll. */
    suspend fun observeSubmittedOptics(): LiveOpticalDiagnostic? {
        if (ended.get() || !videoFrameAvailable) return null
        return suspendCancellableCoroutine { continuation ->
            val completion: (LiveOpticalDiagnostic?) -> Unit = { value ->
                continuation.resume(value.takeUnless { ended.get() })
            }
            renderer.requestDiagnostic(completion)
            continuation.invokeOnCancellation { renderer.cancelDiagnostic(completion) }
            if (!ended.get()) requestRender()
            else if (renderer.cancelDiagnostic(completion)) completion(null)
        }
    }

    fun close() {
        if (!ended.compareAndSet(false, true)) return
        refreshVote.close()
        attachedInput?.let(player::clearVideoSurface)
        attachedInput = null
        // SurfaceTexture and the producer wrapper do not require a current EGL context to release.
        renderer.closeInput()
    }
}

private data class GlassVideoState(
    val aspect: Float = 0f,
    val resize: Int = AspectRatioFrameLayout.RESIZE_MODE_FIT,
    val visible: Boolean = true,
    val blur: Float = 1f,
    val lens: Float = 1f,
    val saturation: Float = 1f,
    val rim: Float = .26f,
    val edge: Float = 14f,
    val sourceViewport: LetterboxViewport = LetterboxViewport.ORIGINAL,
    val qualityBudget: GlassQualityBudget = GlassQualityBudget.FULL,
)

private class VideoGlassRenderer(
    private val redraw: () -> Unit,
    private val inputReady: (Surface) -> Unit,
    private val failure: () -> Unit,
) : GLSurfaceView.Renderer {
    @Volatile var state = GlassVideoState()
    @Volatile var patches = emptyList<VideoGlassRegion>()
    @Volatile var input: Surface? = null
        private set
    private val textureLock = Any()
    private var closed = false
    private var frames: SurfaceTexture? = null
    private val pending = AtomicBoolean()
    private val diagnosticRequest = AtomicReference<((LiveOpticalDiagnostic?) -> Unit)?>(null)
    private val transform = FloatArray(16).apply { Matrix.setIdentityM(this, 0) }
    private val quad = ByteBuffer.allocateDirect(32).order(ByteOrder.nativeOrder()).asFloatBuffer().apply {
        put(floatArrayOf(-1f, -1f, 1f, -1f, -1f, 1f, 1f, 1f))
        position(0)
    }
    private var videoProgram = 0
    private var baseProgram = 0
    private var baseMovie = -1
    private var baseVideoRect = -1
    private var baseSourceRect = -1
    private var baseTransform = -1
    private var texture = 0
    private var movieLocation = -1
    private var drawChecked = false
    private var videoRectLocation = -1
    private var sourceRectLocation = -1
    private var pixelToVideoLocation = -1
    private var textureStepXLocation = -1
    private var textureStepYLocation = -1
    private var transformLocation = -1
    private var patchLocation = -1
    private var opticsLocation = -1
    private var sampleBandLocation = -1
    private var materialLocation = -1
    private var rotationLocation = -1
    private var frostLocation = -1
    private var width = 0
    private var height = 0
    @Volatile var hasFrame = false
        private set

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        try {
            synchronized(textureLock) {
                if (closed) return
                val oldTexture = frames
                val oldSurface = input
                oldTexture?.release()
                oldSurface?.release()
                if (videoProgram != 0) GLES20.glDeleteProgram(videoProgram)
                if (baseProgram != 0) GLES20.glDeleteProgram(baseProgram)
                if (texture != 0) GLES20.glDeleteTextures(1, intArrayOf(texture), 0)
                videoProgram = 0
                baseProgram = 0
                texture = 0
                videoProgram = createProgram(comFragmentSource, baseVertexSource)
                baseProgram = createProgram(baseFragmentSource, baseVertexSource)
                baseMovie = GLES20.glGetUniformLocation(baseProgram, "movie")
                baseVideoRect = GLES20.glGetUniformLocation(baseProgram, "videoRect")
                baseSourceRect = GLES20.glGetUniformLocation(baseProgram, "sourceRect")
                baseTransform = GLES20.glGetUniformLocation(baseProgram, "textureMatrix")
                check(baseMovie >= 0 && baseVideoRect >= 0 && baseSourceRect >= 0 && baseTransform >= 0)
                movieLocation = GLES20.glGetUniformLocation(videoProgram, "movie")
                check(movieLocation >= 0)
                drawChecked = false
                videoRectLocation = GLES20.glGetUniformLocation(videoProgram, "videoRect")
                sourceRectLocation = GLES20.glGetUniformLocation(videoProgram, "sourceRect")
                pixelToVideoLocation = GLES20.glGetUniformLocation(videoProgram, "pixelToVideo")
                textureStepXLocation = GLES20.glGetUniformLocation(videoProgram, "textureStepX")
                textureStepYLocation = GLES20.glGetUniformLocation(videoProgram, "textureStepY")
                transformLocation = GLES20.glGetUniformLocation(videoProgram, "textureMatrix")
                patchLocation = GLES20.glGetUniformLocation(videoProgram, "patch")
                opticsLocation = GLES20.glGetUniformLocation(videoProgram, "optics")
                sampleBandLocation = GLES20.glGetUniformLocation(videoProgram, "sampleBand")
                materialLocation = GLES20.glGetUniformLocation(videoProgram, "material")
                rotationLocation = GLES20.glGetUniformLocation(videoProgram, "rotation")
                frostLocation = GLES20.glGetUniformLocation(videoProgram, "frost")
                check(listOf(videoRectLocation, sourceRectLocation, pixelToVideoLocation, textureStepXLocation,
                    textureStepYLocation, transformLocation, patchLocation, opticsLocation,
                    sampleBandLocation, materialLocation, rotationLocation, frostLocation).all { it >= 0 })
                texture = IntArray(1).also { GLES20.glGenTextures(1, it, 0) }[0]
                check(texture != 0)
                val external = GLES11Ext.GL_TEXTURE_EXTERNAL_OES
                GLES20.glBindTexture(external, texture)
                GLES20.glTexParameteri(external, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR)
                GLES20.glTexParameteri(external, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR)
                GLES20.glTexParameteri(external, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE)
                GLES20.glTexParameteri(external, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE)
                pending.set(false)
                hasFrame = false
                val next = SurfaceTexture(texture).also { surface ->
                    surface.setOnFrameAvailableListener { arrived ->
                        val current = synchronized(textureLock) {
                            if (closed || frames !== arrived) false else {
                                pending.set(true)
                                true
                            }
                        }
                        if (current) redraw()
                    }
                }
                val nextInput = Surface(next)
                frames = next
                // Publish the exact input before posting to the application thread. The
                // posted attach may run before this GL callback has returned.
                input = nextInput
                inputReady(nextInput)
            }
        } catch (_: RuntimeException) {
            failure()
        }
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        this.width = width
        this.height = height
        GLES20.glViewport(0, 0, width, height)
    }

    fun requestDiagnostic(completion: (LiveOpticalDiagnostic?) -> Unit) {
        diagnosticRequest.getAndSet(completion)?.invoke(null)
    }

    fun cancelDiagnostic(completion: (LiveOpticalDiagnostic?) -> Unit): Boolean =
        diagnosticRequest.compareAndSet(completion, null)

    override fun onDrawFrame(gl: GL10?) {
        // Only a cheap read on normal frames. Accumulate or query graphics state on demand.
        val diagnostic = diagnosticRequest.get()?.let { diagnosticRequest.getAndSet(null) }
        var snapshot: LiveOpticalDiagnostic? = null
        try {
            synchronized(textureLock) {
                val frame = frames ?: return
                if (pending.getAndSet(false)) {
                    frame.updateTexImage()
                    frame.getTransformMatrix(transform)
                    hasFrame = true
                }
            }
            if (!hasFrame || width == 0 || height == 0) {
                GLES20.glClearColor(0f, 0f, 0f, 1f)
                GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT)
                return
            }
            val current = state
            val screenAspect = width.toFloat() / height
            val ratio = if (current.aspect > 0f) current.aspect / screenAspect else 1f
            val videoWidth = when (current.resize) {
                AspectRatioFrameLayout.RESIZE_MODE_FILL -> 1f
                AspectRatioFrameLayout.RESIZE_MODE_ZOOM -> maxOf(1f, ratio)
                else -> minOf(1f, ratio)
            }
            val videoHeight = when (current.resize) {
                AspectRatioFrameLayout.RESIZE_MODE_FILL -> 1f
                AspectRatioFrameLayout.RESIZE_MODE_ZOOM -> maxOf(1f, 1f / ratio)
                else -> minOf(1f, 1f / ratio)
            }

            // Clean playback uses a small shader with no optical branches. The
            // vertex stage maps the video and letterbox once for the whole quad.
            val viewport = current.sourceViewport
            GLES20.glUseProgram(baseProgram)
            GLES20.glUniform1i(baseMovie, 0)
            GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
            GLES20.glBindTexture(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, texture)
            GLES20.glEnableVertexAttribArray(0)
            GLES20.glVertexAttribPointer(0, 2, GLES20.GL_FLOAT, false, 0, quad)
            GLES20.glUniformMatrix4fv(baseTransform, 1, false, transform, 0)
            GLES20.glUniform4f(baseVideoRect, (1f - videoWidth) / 2, (1f - videoHeight) / 2, videoWidth, videoHeight)
            GLES20.glUniform4f(baseSourceRect, viewport.left, viewport.bottom, viewport.width, viewport.height)
            GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4)
            if (!drawChecked) {
                // Check once per EGL context. A failed base draw must use the
                // existing direct-surface recovery path.
                val error = GLES20.glGetError()
                check(error == GLES20.GL_NO_ERROR) { "Video GL draw failed: $error" }
                drawChecked = true
            }
            val visiblePatches = patches
            val sample = diagnostic?.let { LiveOpticalDrawSample(DiagnosticPixels(width, height)) }
            if (current.visible && visiblePatches.isNotEmpty()) {
                GLES20.glUseProgram(videoProgram)
                GLES20.glUniform1i(movieLocation, 0)
                GLES20.glUniformMatrix4fv(transformLocation, 1, false, transform, 0)
                // The SurfaceTexture transform is affine. Map pixel offsets once
                // per draw so each optical tap can interpolate texture coordinates.
                val pixelToVideoX = 1f / (width * videoWidth)
                val pixelToVideoY = 1f / (height * videoHeight)
                val sourceStepX = viewport.width * pixelToVideoX
                val sourceStepY = viewport.height * pixelToVideoY
                GLES20.glUniform2f(pixelToVideoLocation, pixelToVideoX, pixelToVideoY)
                GLES20.glUniform2f(textureStepXLocation, transform[0] * sourceStepX, transform[1] * sourceStepX)
                GLES20.glUniform2f(textureStepYLocation, transform[4] * sourceStepY, transform[5] * sourceStepY)
                GLES20.glUniform4f(videoRectLocation, (1f - videoWidth) / 2, (1f - videoHeight) / 2, videoWidth, videoHeight)
                GLES20.glUniform4f(sourceRectLocation, viewport.left, viewport.bottom, viewport.width, viewport.height)
                GLES20.glUniform1f(sampleBandLocation, current.qualityBudget.patchBand)
                GLES20.glEnable(GLES20.GL_SCISSOR_TEST)
                for (region in visiblePatches) {
                    val rect = region.bounds
                    val radians = Math.toRadians(-region.angleDegrees.toDouble()).toFloat()
                    val cosAngle = kotlin.math.cos(radians)
                    val sinAngle = kotlin.math.sin(radians)
                    val c = kotlin.math.abs(cosAngle)
                    val s = kotlin.math.abs(sinAngle)
                    val extentX = (rect.width * c + rect.height * s) * .5f
                    val extentY = (rect.width * s + rect.height * c) * .5f
                    val left = kotlin.math.floor(rect.center.x - extentX - 1f).toInt().coerceIn(0, width)
                    val right = kotlin.math.ceil(rect.center.x + extentX + 1f).toInt().coerceIn(0, width)
                    val top = kotlin.math.floor(rect.center.y - extentY - 1f).toInt().coerceIn(0, height)
                    val bottom = kotlin.math.ceil(rect.center.y + extentY + 1f).toInt().coerceIn(0, height)
                    if (left >= right || top >= bottom) continue
                    val blur = (current.blur * if (region.prominent) 1.25f else 1f).coerceIn(.001f, 24f)
                    val lens = (current.lens * if (region.prominent) 1.35f else 1f).coerceIn(0f, 96f)
                    val saturation = current.saturation.coerceIn(0f, 2.5f)
                    val rim = current.rim.coerceIn(0f, .65f)
                    val edge = current.edge.coerceIn(1f, 96f)
                    GLES20.glUniform2f(opticsLocation, blur, lens)
                    GLES20.glScissor(left, height - bottom, right - left, bottom - top)
                    GLES20.glUniform4f(patchLocation, rect.left, height - rect.bottom, rect.width, rect.height)
                    GLES20.glUniform4f(materialLocation, region.radius, saturation, rim, edge)
                    GLES20.glUniform2f(rotationLocation, cosAngle, sinAngle)
                    GLES20.glUniform1f(frostLocation, if (region.frosted) (current.blur * 2f).coerceIn(8f, 48f) else 0f)
                    GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4)
                    sample?.record(
                        blur, lens, region.radius, saturation, rim, edge, right - left, bottom - top,
                        rect.left < 0f || rect.top < 0f || rect.right > width.toFloat() || rect.bottom > height.toFloat(),
                    )
                }
                GLES20.glDisable(GLES20.GL_SCISSOR_TEST)
            }
            if (sample != null) {
                // A label from the active GL context only. A diagnostic-only query must not fail playback.
                val graphics = runCatching { GLES20.glGetString(GLES20.GL_RENDERER) }.getOrNull()
                val submitted = sample.finish(graphics)
                snapshot = submitted.copy(patchBlurTaps = (if (visiblePatches.any { it.frosted }) 9 else current.qualityBudget.patchBlurTaps).takeIf { submitted.submittedPatches > 0 })
            }
        } catch (_: RuntimeException) {
            failure()
        } finally {
            diagnostic?.invoke(snapshot)
        }
    }

    fun closeInput() {
        synchronized(textureLock) {
            closed = true
            input?.release()
            frames?.release()
            input = null
            frames = null
        }
        diagnosticRequest.getAndSet(null)?.invoke(null)
    }

    private fun createProgram(
        fragmentSource: String = comFragmentSource,
        vertexSource: String = "attribute vec2 point; void main() { gl_Position = vec4(point, 0., 1.); }",
    ): Int {
        val program = GLES20.glCreateProgram()
        val vertex = shader(GLES20.GL_VERTEX_SHADER, vertexSource)
        val fragment = shader(GLES20.GL_FRAGMENT_SHADER, fragmentSource)
        GLES20.glAttachShader(program, vertex)
        GLES20.glAttachShader(program, fragment)
        GLES20.glBindAttribLocation(program, 0, "point")
        GLES20.glLinkProgram(program)
        GLES20.glDeleteShader(vertex)
        GLES20.glDeleteShader(fragment)
        val result = IntArray(1)
        GLES20.glGetProgramiv(program, GLES20.GL_LINK_STATUS, result, 0)
        check(result[0] == GLES20.GL_TRUE)
        return program
    }

    private fun shader(type: Int, source: String): Int {
        val name = GLES20.glCreateShader(type)
        GLES20.glShaderSource(name, source)
        GLES20.glCompileShader(name)
        val result = IntArray(1)
        GLES20.glGetShaderiv(name, GLES20.GL_COMPILE_STATUS, result, 0)
        check(result[0] == GLES20.GL_TRUE)
        return name
    }
}

private val comFragmentSource = """
    #extension GL_OES_EGL_image_external : require
    precision highp float;
    uniform samplerExternalOES movie;
    varying highp vec2 videoPosition;
    varying highp vec2 texturePosition;
    uniform vec2 pixelToVideo;
    uniform vec2 textureStepX;
    uniform vec2 textureStepY;
    uniform vec4 patch;
    uniform vec2 optics;
    uniform float sampleBand;
    uniform vec4 material;
    uniform vec2 rotation;
    uniform float frost;

    vec3 sampleVideo(vec2 position) {
        vec2 offset = position - gl_FragCoord.xy;
        vec2 v = videoPosition + offset * pixelToVideo;
        if (any(lessThan(v, vec2(0.0))) || any(greaterThan(v, vec2(1.0)))) return vec3(0.0);
        vec2 uv = texturePosition + textureStepX * offset.x + textureStepY * offset.y;
        return texture2D(movie, uv).rgb;
    }

    void main() {
        vec2 p = gl_FragCoord.xy;
        if (optics.x <= 0.0) {
            gl_FragColor = vec4(sampleVideo(p), 1.0);
            return;
        }
        vec2 halfSize = patch.zw * 0.5;
        vec2 world = p - patch.xy - halfSize;
        float ca = rotation.x;
        float sa = rotation.y;
        vec2 centered = vec2(ca * world.x + sa * world.y, -sa * world.x + ca * world.y);
        float radius = clamp(material.x, 0.0, min(halfSize.x, halfSize.y));
        vec2 edge = abs(centered) - halfSize + radius;
        float distance = length(max(edge, 0.0)) + min(max(edge.x, edge.y), 0.0) - radius;
        if (distance > 0.0) discard;
        // Nearest point on the rounded rectangle's inner spine, not the
        // overall centre: the long sides of a capsule bend continuously.
        vec2 core = max(halfSize - vec2(radius), vec2(0.0));
        vec2 local = centered - clamp(centered, -core, core);
        float thickness = max(min(min(halfSize.x, halfSize.y), radius), 1.0);
        // Keep the direction ramp within the low-slope part of the optical band.
        vec2 normalLocal = local / max(length(local), max(radius * 0.20, 0.001));
        vec2 direction = vec2(ca * normalLocal.x - sa * normalLocal.y, sa * normalLocal.x + ca * normalLocal.y);
        float band = clamp(thickness * (0.55 + 0.45 * material.w / max(thickness * 0.5, 1.0)), 1.0, thickness);
        // Smoothstep's peak derivative is 1.5: this cap bounds normal
        // compression and avoids folding the source map near the boundary.
        float amount = min(optics.y, band * 0.55);
        vec2 refracted = p - direction * amount * smoothstep(-band, 0.0, distance);
        // Local, symmetric nine-tap filter. Keep the large-scale refractive
        // displacement legible rather than smearing it into an opaque frost.
        float spread = min(optics.x * 0.55, thickness * 0.30);
        vec2 delta = vec2(spread, 0.0);
        vec3 base;
        if (frost > 0.0) {
            // A single distributed ring retains the softness of the two-ring
            // filter while avoiding a second set of external texture fetches.
            vec2 axis = vec2(frost * 0.78, 0.0);
            vec2 diagonal = vec2(frost * 0.5515433);
            base = sampleVideo(p) * 0.10;
            base += (sampleVideo(p + axis) + sampleVideo(p - axis) +
                     sampleVideo(p + axis.yx) + sampleVideo(p - axis.yx) +
                     sampleVideo(p + diagonal) + sampleVideo(p - diagonal) +
                     sampleVideo(p + vec2(diagonal.x, -diagonal.y)) +
                     sampleVideo(p + vec2(-diagonal.x, diagonal.y))) * 0.1125;
            base = mix(base, vec3(0.18, 0.18, 0.20), 0.48);
        } else if (sampleBand >= 1.5) {
            // Four diagonal samples preserve a symmetric optical footprint
            // without the additional axial fetches on every transport pixel.
            vec2 diag = vec2(spread * 0.70710678);
            base = sampleVideo(refracted) * 0.40;
            base += (sampleVideo(refracted + diag) + sampleVideo(refracted - diag) +
                     sampleVideo(refracted + vec2(diag.x, -diag.y)) +
                     sampleVideo(refracted + vec2(-diag.x, diag.y))) * 0.15;
        } else if (sampleBand >= 0.5) {
            base = sampleVideo(refracted) * 0.40;
            base += (sampleVideo(refracted + delta.xy) + sampleVideo(refracted - delta.xy) +
                     sampleVideo(refracted + delta.yx) + sampleVideo(refracted - delta.yx)) * 0.15;
        } else {
            base = sampleVideo(refracted);
        }
        float luminance = dot(base, vec3(0.2126, 0.7152, 0.0722));
        base = mix(vec3(luminance), base, material.y);
        // Preserve dark and mid-tone decoded colors. Only compress bright material
        // under white controls; the unpatched video and letterbox remain unchanged.
        float shoulder = smoothstep(0.55, 1.0, luminance);
        base *= mix(1.0, 0.74 / max(luminance, 0.74), shoulder);
        float directionalLight = max(0.0, dot(direction, vec2(-0.35, 0.94)));
        float rim = smoothstep(-2.8, 0.0, distance) * directionalLight * material.z;
        if (rim > 0.0) {
            vec3 reflected = sampleVideo(refracted - direction * amount * 0.24);
            base = mix(base, mix(reflected, vec3(1.0), 0.6), rim);
        }
        if (distance > -1.0) {
            base = mix(sampleVideo(p), base, 1.0 - smoothstep(-1.0, 0.0, distance));
        }
        gl_FragColor = vec4(clamp(base, 0.0, 1.0), 1.0);
    }
""".trimIndent()

private val baseVertexSource = """
    attribute vec2 point;
    uniform mat4 textureMatrix;
    uniform vec4 videoRect;
    uniform vec4 sourceRect;
    varying highp vec2 videoPosition;
    varying highp vec2 texturePosition;
    void main() {
        gl_Position = vec4(point, 0.0, 1.0);
        videoPosition = (point * 0.5 + 0.5 - videoRect.xy) / videoRect.zw;
        vec2 source = sourceRect.xy + videoPosition * sourceRect.zw;
        texturePosition = (textureMatrix * vec4(source, 0.0, 1.0)).xy;
    }
""".trimIndent()

private val baseFragmentSource = """
    #extension GL_OES_EGL_image_external : require
    precision highp float;
    uniform samplerExternalOES movie;
    varying highp vec2 videoPosition;
    varying highp vec2 texturePosition;
    void main() {
        if (any(lessThan(videoPosition, vec2(0.0))) || any(greaterThan(videoPosition, vec2(1.0)))) {
            gl_FragColor = vec4(0.0, 0.0, 0.0, 1.0);
        } else {
            gl_FragColor = vec4(texture2D(movie, texturePosition).rgb, 1.0);
        }
    }
""".trimIndent()
