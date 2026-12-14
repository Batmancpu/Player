package com.mangoloads.player.ui.library

import android.content.Context
import android.media.AudioFormat
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.net.Uri
import android.os.PowerManager
import android.os.SystemClock
import java.nio.ByteOrder
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.withContext
import kotlin.math.abs

private val OpeningAudioPermit = Mutex()

/** Read a currently selected, exact local revision without writing, playing or exporting media. */
internal suspend fun readVerifiedEpisodeOpening(
    context: Context,
    tree: String,
    file: DiscoveredLocalMedia,
    key: LocalEpisodeFingerprintKey,
    permitAnalysis: () -> Boolean,
): EpisodeOpeningPrint? = withContext(Dispatchers.IO) {
    val power = context.getSystemService(PowerManager::class.java) ?: return@withContext null
    val access = AndroidFolderAccessStore(context)
    val revision = indexedWatchEdition(tree, file)?.cacheBindingToken()
    if (!key.valid || revision == null || revision != key.editionRevision ||
        !permitAnalysis() || power.isPowerSaveMode || !access.isReadableSelection(tree) ||
        !OpeningAudioPermit.tryLock()
    ) return@withContext null

    val caller = currentCoroutineContext()
    fun allowed(): Boolean {
        caller.ensureActive()
        return permitAnalysis() && !power.isPowerSaveMode
    }
    try {
        val source = SafLocalMediaSource(context, Uri.parse(tree))
        val uri = source.resolveOpeningEpisode(file) ?: return@withContext null
        if (!allowed() || !access.isReadableSelection(tree)) return@withContext null
        val extractor = MediaExtractor()
        val marks = try {
            extractor.setDataSource(context, uri, null)
            decodeOpeningMarks(extractor, key.durationMs, allowed = ::allowed)
        } finally { extractor.release() }
        if (marks == null || !allowed() || !access.isReadableSelection(tree) ||
            source.resolveOpeningEpisode(file) != uri
        ) return@withContext null
        EpisodeOpeningPrint(key, marks)
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Exception) {
        null
    } finally { OpeningAudioPermit.unlock() }
}

/** Only the initialized local extractor crosses this seam. Its owner closes it. */
internal fun decodeOpeningMarks(
    extractor: MediaExtractor,
    durationMs: Long,
    diagnostic: ((String) -> Unit)? = null,
    allowed: () -> Boolean,
): List<Long?>? {
    fun reject(reason: String): List<Long?>? {
        diagnostic?.invoke(reason)
        return null
    }
    if (!allowed()) return reject("permit withdrawn")
    if (durationMs !in 15_000L..(8L * 60 * 60 * 1000) || extractor.trackCount !in 2..32)
        return reject("out-of-bounds duration or track count: durationMs=$durationMs tracks=${extractor.trackCount}")
    val tracks = (0 until extractor.trackCount).map { it to extractor.getTrackFormat(it) }
    val videos = tracks.filter { (_, format) -> format.getString(MediaFormat.KEY_MIME)?.startsWith("video/") == true }
    val video = videos.singleOrNull()?.second ?: return reject("video tracks=${videos.size}")
    if (!video.containsKey(MediaFormat.KEY_DURATION)) return reject("no video duration")
    val runtimeMs = video.getLong(MediaFormat.KEY_DURATION) / 1_000L
    // Independent duration check is a consistency check, never how the edition is proven.
    if (runtimeMs <= 0 || abs(runtimeMs - durationMs) > 500)
        return reject("video duration mismatch: actual=$runtimeMs expected=$durationMs")
    val (track, inputFormat) = tracks.singleOrNull { (_, format) ->
        format.getString(MediaFormat.KEY_MIME)?.startsWith("audio/") == true
    } ?: return reject("no unique audio track")
    val mime = inputFormat.getString(MediaFormat.KEY_MIME) ?: return reject("no audio format")
    if (mime == "audio/raw" || !allowed()) return reject("raw input or permit withdrawn")
    extractor.selectTrack(track)
    val codec = MediaCodec.createDecoderByType(mime)
    try {
        codec.configure(inputFormat, null, null, 0)
        codec.start()
        val info = MediaCodec.BufferInfo()
        val deadline = SystemClock.elapsedRealtime() + 7_500L
        val stopAtUs = minOf(OpeningAudioLimitUs, durationMs * 1_000L)
        var inputDone = false
        var outputDone = false
        var rate = 0
        var channels = 0
        var phase = 0
        var firstSourcePtsUs: Long? = null
        var codecDelayUs = 0L
        var lastCodecPtsUs = 0L
        var packets = 0
        var marks: OpeningAudioMarks? = null
        while (!outputDone && SystemClock.elapsedRealtime() < deadline) {
            if (!allowed()) return reject("permit withdrawn during decode")
            if (!inputDone) {
                val index = codec.dequeueInputBuffer(4_000L)
                if (index >= 0) {
                    val sampleTrack = extractor.sampleTrackIndex
                    val pts = extractor.sampleTime
                    val input = codec.getInputBuffer(index) ?: return reject("no input buffer")
                    input.clear()
                    if (sampleTrack >= 0 && sampleTrack != track) return reject("sample from another track")
                    if (sampleTrack == track && pts in -2_000_000L until stopAtUs &&
                        extractor.sampleFlags and MediaExtractor.SAMPLE_FLAG_ENCRYPTED != 0
                    ) return reject("encrypted audio sample")
                    // A valid packet may have negative PTS due to AAC priming. Only an
                    // absent selected track or exhausted data is an end-of-stream signal.
                    if (sampleTrack == track && pts < -2_000_000L) return reject("unbounded audio preroll")
                    val count = if (sampleTrack == track && pts < stopAtUs)
                        extractor.readSampleData(input, 0) else -1
                    if (count < 0) {
                        codec.queueInputBuffer(index, 0, 0, lastCodecPtsUs, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                        inputDone = true
                    } else {
                        if (count > input.capacity()) return reject("input size does not fit")
                        if (firstSourcePtsUs == null) {
                            firstSourcePtsUs = pts
                            codecDelayUs = (-pts).coerceAtLeast(0L)
                        }
                        val codecPts = pts + codecDelayUs
                        if (codecPts < lastCodecPtsUs) return reject("audio packet time moved backwards")
                        codec.queueInputBuffer(index, 0, count, codecPts, 0)
                        lastCodecPtsUs = codecPts
                        packets++
                        extractor.advance()
                    }
                }
            }

            val index = codec.dequeueOutputBuffer(info, 4_000L)
            if (index == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                val format = codec.outputFormat
                val changedRate = format.getInteger(MediaFormat.KEY_SAMPLE_RATE)
                val changedChannels = format.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
                val encoding = if (format.containsKey(MediaFormat.KEY_PCM_ENCODING))
                    format.getInteger(MediaFormat.KEY_PCM_ENCODING) else AudioFormat.ENCODING_PCM_16BIT
                if (changedRate !in 8_000..96_000 || changedChannels !in 1..8 ||
                    encoding != AudioFormat.ENCODING_PCM_16BIT ||
                    (rate > 0 && (changedRate != rate || changedChannels != channels))
                ) return reject("unsupported PCM output: rate=$changedRate channels=$changedChannels encoding=$encoding")
                rate = changedRate
                channels = changedChannels
                if (marks == null) marks = OpeningAudioMarks(rate)
            } else if (index >= 0) {
                try {
                    outputDone = info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0
                    if (info.size == 0 || info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG != 0) continue
                    val builder = marks ?: return reject("output arrived before format")
                    val pcm = codec.getOutputBuffer(index)?.order(ByteOrder.nativeOrder()) ?: return reject("no output bytes")
                    val unit = channels * Short.SIZE_BYTES
                    if (info.offset < 0 || info.size < 0 || info.size > 512 * 1024 ||
                        info.offset.toLong() + info.size > pcm.limit() || info.size % unit != 0
                    ) return reject("invalid PCM buffer span: offset=${info.offset} size=${info.size} limit=${pcm.limit()} unit=$unit")
                    val frameCount = info.size / unit
                    var frame = (builder.stride - phase) % builder.stride
                    while (frame < frameCount) {
                        val pts = info.presentationTimeUs - codecDelayUs + frame * 1_000_000L / rate
                        if (pts >= stopAtUs) break
                        val offset = info.offset + frame * unit
                        var sum = 0
                        for (channel in 0 until channels) sum += pcm.getShort(offset + channel * Short.SIZE_BYTES)
                        builder.add(sum.toDouble() / (32_768.0 * channels), pts)
                        frame += builder.stride
                    }
                    phase = (phase + frameCount) % builder.stride
                } finally { codec.releaseOutputBuffer(index, false) }
            }
        }
        if (!allowed()) return reject("permit withdrawn after decode")
        val result = marks?.finish() ?: return reject("no PCM output; inputDone=$inputDone outputDone=$outputDone")
        val good = result.count { it != null }
        if (result.size < 26 || good < 24)
            return reject("insufficient marks: bins=${result.size} good=$good packets=$packets firstSourcePtsUs=$firstSourcePtsUs inputDone=$inputDone outputDone=$outputDone")
        diagnostic?.invoke("decoded marks: bins=${result.size} good=$good packets=$packets firstSourcePtsUs=$firstSourcePtsUs")
        return result
    } finally { codec.release() }
}
