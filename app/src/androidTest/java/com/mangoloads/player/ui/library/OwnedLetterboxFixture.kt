package com.mangoloads.player.ui.library

import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaCodecList
import android.media.MediaFormat
import android.media.MediaMuxer
import android.os.SystemClock
import java.io.File

/** Known baked-in black bars, varied non-black center, 8-bit SDR, no personal data. */
internal object OwnedLetterboxFixture {
    const val DurationMs = 14_000L
    private const val Width = 320
    private const val Height = 180
    private const val Rate = 10
    private const val Bars = 24
    private const val Frames = 140
    private const val Mime = MediaFormat.MIMETYPE_VIDEO_AVC

    fun write(file: File) {
        val colorWidth = MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Flexible
        val encoder = MediaCodecList(MediaCodecList.REGULAR_CODECS).codecInfos.first {
            it.isEncoder && it.supportedTypes.any { mime -> mime.equals(Mime, ignoreCase = true) } &&
                it.getCapabilitiesForType(Mime).colorFormats.contains(colorWidth)
        }
        val codec = MediaCodec.createByCodecName(encoder.name)
        val muxer = MediaMuxer(file.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
        var started = false
        var muxing = false
        try {
            val format = MediaFormat.createVideoFormat(Mime, Width, Height).apply {
                setInteger(MediaFormat.KEY_COLOR_FORMAT, colorWidth)
                setInteger(MediaFormat.KEY_BIT_RATE, 1_500_000)
                setInteger(MediaFormat.KEY_FRAME_RATE, Rate)
                setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
                setInteger(MediaFormat.KEY_PROFILE, MediaCodecInfo.CodecProfileLevel.AVCProfileBaseline)
                setSdr()
            }
            codec.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            codec.start()
            started = true
            val info = MediaCodec.BufferInfo()
            var inputFrames = 0
            var encodedFrames = 0
            var track = -1
            var eosIn = false
            var eosOut = false
            val deadline = SystemClock.elapsedRealtime() + 30_000L
            while (!eosOut && SystemClock.elapsedRealtime() < deadline) {
                if (!eosIn) {
                    val index = codec.dequeueInputBuffer(2_000L)
                    if (index >= 0) {
                        val pts = inputFrames * 1_000_000L / Rate
                        if (inputFrames == Frames) {
                            codec.queueInputBuffer(index, 0, 0, pts, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                            eosIn = true
                        } else {
                            val image = checkNotNull(codec.getInputImage(index)) { "Encoder has no flexible input image" }
                            for ((planeIndex, plane) in image.planes.withIndex()) {
                                val w = if (planeIndex == 0) Width else Width / 2
                                val h = if (planeIndex == 0) Height else Height / 2
                                val bytes = plane.buffer
                                val origin = bytes.position()
                                for (y in 0 until h) for (x in 0 until w) {
                                    val value = if (planeIndex != 0) 128 else if (y < Bars || y >= Height - Bars) 16 else {
                                        // Moving, contrasting interior; every row at the matte edge is distinctly non-black.
                                        if ((x + inputFrames * 3) % 80 < 24) 178 else 92 + inputFrames % 15
                                    }
                                    bytes.put(origin + y * plane.rowStride + x * plane.pixelStride, value.toByte())
                                }
                            }
                            codec.queueInputBuffer(index, 0, Width * Height * 3 / 2, pts, 0)
                            inputFrames++
                        }
                    }
                }
                when (val index = codec.dequeueOutputBuffer(info, 2_000L)) {
                    MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                        check(!muxing)
                        track = muxer.addTrack(codec.outputFormat.apply { setSdr() })
                        muxer.start()
                        muxing = true
                    }
                    else -> if (index >= 0) {
                        if (info.size > 0 && info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG == 0) {
                            check(muxing && track >= 0)
                            val bytes = checkNotNull(codec.getOutputBuffer(index))
                            bytes.position(info.offset)
                            bytes.limit(info.offset + info.size)
                            muxer.writeSampleData(track, bytes, info)
                            encodedFrames++
                        }
                        eosOut = info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0
                        codec.releaseOutputBuffer(index, false)
                    }
                }
            }
            check(eosIn && eosOut && encodedFrames == Frames) { "Incomplete owned matte fixture: $encodedFrames /$Frames" }
        } finally {
            try {
                if (started) codec.stop()
            } finally {
                codec.release()
                try {
                    if (muxing) muxer.stop()
                } finally {
                    muxer.release()
                }
            }
        }
    }

    private fun MediaFormat.setSdr() {
        setInteger(MediaFormat.KEY_COLOR_STANDARD, MediaFormat.COLOR_STANDARD_BT709)
        setInteger(MediaFormat.KEY_COLOR_RANGE, MediaFormat.COLOR_RANGE_LIMITED)
        setInteger(MediaFormat.KEY_COLOR_TRANSFER, MediaFormat.COLOR_TRANSFER_SDR_VIDEO)
    }
}
