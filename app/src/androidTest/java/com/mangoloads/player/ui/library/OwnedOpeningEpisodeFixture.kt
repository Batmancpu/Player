package com.mangoloads.player.ui.library

import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMuxer
import android.os.SystemClock
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/** Deterministic test-only tones and an existing owned video stream. No device/user audio. */
internal object OwnedOpeningEpisodeFixture {
    const val DurationMs = 72_000L
    const val StartMs = 6_000L
    const val EndMs = 22_000L
    private const val Rate = 16_000
    private const val Samples = 72 * Rate
    private const val Aac = "audio/mp4a-latm"
    private val frequencies = doubleArrayOf(125.0, 200.0, 305.0, 445.0, 630.0, 880.0, 1_225.0, 1_690.0)
    private val sharedChords = List((EndMs - StartMs).toInt() * 16 / 1_000) { index ->
        val rng = Random(2_001 + index)
        val first = rng.nextInt(frequencies.size)
        val second = (first + 1 + rng.nextInt(frequencies.size - 1)) % frequencies.size
        first to second
    }

    fun write(source: File, target: File, episode: Int) {
        require(episode in 1..3)
        val video = MediaExtractor()
        val audio = MediaCodec.createEncoderByType(Aac)
        val muxer = MediaMuxer(target.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
        var started = false
        try {
            video.setDataSource(source.absolutePath)
            val inputVideo = (0 until video.trackCount).single {
                video.getTrackFormat(it).getString(MediaFormat.KEY_MIME)?.startsWith("video/") == true
            }
            val outVideo = muxer.addTrack(video.getTrackFormat(inputVideo))
            video.selectTrack(inputVideo)
            val format = MediaFormat.createAudioFormat(Aac, Rate, 1).apply {
                setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC)
                setInteger(MediaFormat.KEY_BIT_RATE, 48_000)
            }
            audio.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            audio.start()
            var fed = 0
            var sentEnd = false
            var audioTrack = -1
            val info = MediaCodec.BufferInfo()
            val end = SystemClock.elapsedRealtime() + 30_000L
            loop@ while (SystemClock.elapsedRealtime() < end) {
                if (!sentEnd) {
                    val index = audio.dequeueInputBuffer(5_000L)
                    if (index >= 0) {
                        val input = checkNotNull(audio.getInputBuffer(index)).order(ByteOrder.nativeOrder())
                        input.clear()
                        val count = minOf(Samples - fed, input.remaining() / 2, 2_048)
                        repeat(count) { input.putShort(sample(fed + it, episode)) }
                        val flags = if (count == 0) MediaCodec.BUFFER_FLAG_END_OF_STREAM else 0
                        audio.queueInputBuffer(index, 0, count * 2, fed * 1_000_000L / Rate, flags)
                        fed += count
                        sentEnd = flags != 0
                    }
                }
                when (val output = audio.dequeueOutputBuffer(info, 5_000L)) {
                    MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                        check(!started)
                        audioTrack = muxer.addTrack(audio.outputFormat)
                        muxer.start()
                        started = true
                    }
                    in 0..Int.MAX_VALUE -> {
                        try {
                            if (info.size > 0 && info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG == 0) {
                                check(started)
                                muxer.writeSampleData(audioTrack, checkNotNull(audio.getOutputBuffer(output)), info)
                            }
                            if (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) break@loop
                        } finally { audio.releaseOutputBuffer(output, false) }
                    }
                }
            }
            check(started && sentEnd && info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0)
            val frame = ByteBuffer.allocate(512 * 1024)
            val durationUs = DurationMs * 1_000L
            for (base in 0L until durationUs step 30_000_000L) {
                video.seekTo(0, MediaExtractor.SEEK_TO_PREVIOUS_SYNC)
                while (video.sampleTrackIndex == inputVideo && video.sampleTime + base < durationUs) {
                    frame.clear()
                    val size = video.readSampleData(frame, 0)
                    if (size < 0) break
                    val flags = if (video.sampleFlags and MediaExtractor.SAMPLE_FLAG_SYNC != 0)
                        MediaCodec.BUFFER_FLAG_KEY_FRAME else 0
                    info.set(0, size, video.sampleTime + base, flags)
                    muxer.writeSampleData(outVideo, frame, info)
                    if (!video.advance()) break
                }
            }
            info.set(0, 0, durationUs, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
            muxer.writeSampleData(outVideo, ByteBuffer.allocate(1), info)
        } finally {
            try {
                if (started) muxer.stop()
            } finally {
                muxer.release()
                try { audio.release() } finally { video.release() }
            }
        }
    }

    private fun sample(frame: Int, episode: Int): Short {
        val us = frame * 1_000_000L / Rate
        val at = frame.toDouble() / Rate
        fun tone(index: Int): Double = sin(2 * PI * frequencies[index] * at)
        val volume = if (us in (StartMs * 1_000) until (EndMs * 1_000)) {
            val chord = sharedChords[((us - StartMs * 1_000) / 62_500L).toInt()]
            .29 * tone(chord.first) + .19 * tone(chord.second)
        } else {
            val band = when (episode) { 1 -> 0; 2 -> 3; else -> 6 }
            .28 * tone(band)
        }
        return (volume * 32_767).toInt().toShort()
    }
}
