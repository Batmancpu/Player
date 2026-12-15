package com.mangoloads.player.ui.player

import android.content.ContentValues
import android.content.Intent
import android.media.AudioFormat
import android.os.SystemClock
import android.provider.MediaStore
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.PlayerView
import androidx.test.platform.app.InstrumentationRegistry
import com.mangoloads.player.ui.library.PreviewTestActivity
import java.nio.ByteBuffer
import java.nio.ByteOrder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.sin

@androidx.annotation.OptIn(UnstableApi::class)
class LocalAudioOutputEvidenceAndroidTest {
    @Test
    fun actualStereoPcmOutputIsObservedWithoutChangingPlayback() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, "brr-audio-test-${SystemClock.elapsedRealtimeNanos()}.wav")
            put(MediaStore.MediaColumns.MIME_TYPE, "audio/wav")
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }
        val uri = checkNotNull(resolver.insert(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, values))
        var engine: LocalPlaybackEngine? = null
        var activity: PreviewTestActivity? = null
        try {
            checkNotNull(resolver.openOutputStream(uri)).use { it.write(stereoWave()) }
            resolver.update(uri, ContentValues().apply {
                put(MediaStore.MediaColumns.IS_PENDING, 0)
            }, null, null)
            val foreground = instrumentation.startActivitySync(Intent(context, PreviewTestActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)) as PreviewTestActivity
            activity = foreground
            var focused = false
            val focusDeadline = SystemClock.uptimeMillis() + 5_000L
            while (!focused && SystemClock.uptimeMillis() < focusDeadline) {
                instrumentation.runOnMainSync { focused = foreground.hasWindowFocus() }
                if (!focused) SystemClock.sleep(40)
            }
            assertTrue("The foreground playback fixture must hold window focus", focused)
            instrumentation.runOnMainSync {
                val local = createLocalPlaybackEngine(context)
                engine = local
                foreground.setContentView(PlayerView(foreground).apply { player = local.player })
                check(local.lastObservedAudioOutput() == null)
                local.player.setMediaItem(MediaItem.fromUri(uri))
                local.player.prepare()
                local.player.play()
            }
            var output: LocalAudioOutput? = null
            var position = 0L
            var failure: Throwable? = null
            var actualPlayback = false
            var playbackState = "not observed"
            val deadline = SystemClock.elapsedRealtime() + 12_000
            while (SystemClock.elapsedRealtime() < deadline && (position < 350L || output == null || !actualPlayback)) {
                instrumentation.runOnMainSync {
                    val local = checkNotNull(engine)
                    output = local.lastObservedAudioOutput()
                    position = local.player.currentPosition
                    failure = local.player.playerError
                    actualPlayback = local.player.isPlaying
                    playbackState = "state=${local.player.playbackState}, playWhenReady=${local.player.playWhenReady}, " +
                        "isPlaying=$actualPlayback, suppression=${local.player.playbackSuppressionReason}, " +
                        "focused=${foreground.hasWindowFocus()}"
                }
                failure?.let { throw AssertionError("Synthetic PCM playback failed", it) }
                SystemClock.sleep(40)
            }
            assertNotNull("Expected initialized audio output ($position ms; $playbackState)", output)
            assertTrue("Synthetic PCM must actively play and reach 350 ms ($position ms; $playbackState)",
                position >= 350L && actualPlayback)
            val actual = checkNotNull(output)
            assertEquals(C.ENCODING_PCM_16BIT, actual.encoding)
            assertEquals(48_000, actual.sampleRateHz)
            assertEquals(AudioFormat.CHANNEL_OUT_STEREO, actual.channelMask)
            assertFalse(actual.offload)
            assertFalse(actual.tunneling)
            instrumentation.runOnMainSync {
                val local = checkNotNull(engine)
                local.release()
                engine = null
                assertNull(local.lastObservedAudioOutput())
            }
        } finally {
            try {
                instrumentation.runOnMainSync {
                    engine?.release()
                    activity?.finish()
                }
            } finally {
                resolver.delete(uri, null, null)
            }
        }
    }

    private fun stereoWave(): ByteArray {
        val rate = 48_000
        val frames = rate * 4
        val sampleBytes = frames * 4
        val buffer = ByteBuffer.allocate(44 + sampleBytes).order(ByteOrder.LITTLE_ENDIAN)
        buffer.put("RIFF".toByteArray(Charsets.US_ASCII)).putInt(36 + sampleBytes)
        buffer.put("WAVEfmt ".toByteArray(Charsets.US_ASCII)).putInt(16)
        buffer.putShort(1).putShort(2).putInt(rate).putInt(rate * 4).putShort(4).putShort(16)
        buffer.put("data".toByteArray(Charsets.US_ASCII)).putInt(sampleBytes)
        repeat(frames) { i ->
            buffer.putShort((1200 * sin(2 * PI * 440 * i / rate)).toInt().toShort())
            buffer.putShort((900 * sin(2 * PI * 660 * i / rate)).toInt().toShort())
        }
        return buffer.array()
    }
}
