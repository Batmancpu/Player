package com.mangoloads.player.ui.library

import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos

private const val OpeningBinUs = 500_000L
internal const val OpeningAudioLimitUs = 180_000_000L

/**
 * Compact local spectral marks for already-decoded, analysis-only mono audio.
 * No raw PCM survives a bin. Gaps remain null on the actual source timeline.
 */
internal class OpeningAudioMarks(sourceRate: Int) {
    init { require(sourceRate in 8_000..96_000) }

    val stride: Int = maxOf(1, sourceRate / 4_000)
    private val rate = sourceRate.toDouble() / stride
    private val expected = ceil(rate / 2).toInt()
    private val sample = DoubleArray(expected + 48)
    private val output = mutableListOf<Long?>()
    private var bin = 0
    private var used = 0
    private var lastPts = -1L
    private var finished = false

    fun add(value: Double, atUs: Long) {
        check(!finished)
        if (!value.isFinite() || atUs !in 0 until OpeningAudioLimitUs || atUs <= lastPts) return
        val next = (atUs / OpeningBinUs).toInt()
        if (next != bin) {
            completeBin()
            while (output.size < next) output += null
            bin = next
        }
        lastPts = atUs
        if (used < sample.size) sample[used++] = value.coerceIn(-1.0, 1.0)
    }

    fun finish(): List<Long?> {
        check(!finished)
        if (lastPts >= 0) completeBin()
        finished = true
        return output.toList()
    }

    private fun completeBin() {
        val count = used
        output += if (count >= expected * 4 / 5) spectralMark(sample, count, rate) else null
        sample.fill(0.0, toIndex = used)
        used = 0
    }
}

private val OpeningBandHz = doubleArrayOf(125.0, 200.0, 305.0, 445.0, 630.0, 880.0, 1_225.0, 1_690.0)

private fun spectralMark(pcm: DoubleArray, count: Int, rate: Double): Long? {
    val mean = (0 until count).sumOf { pcm[it] } / count
    val energy = (0 until count).sumOf { (pcm[it] - mean) * (pcm[it] - mean) } / count
    if (energy < 0.000064) return null // About -42 dBFS; not useful evidence.
    val coefficients = OpeningBandHz.map { 2 * cos(2 * PI * it / rate) }
    var mark = 0L
    for (window in 0 until 8) {
        val from = count * window / 8
        val to = count * (window + 1) / 8
        val powers = coefficients.map { coefficient ->
            var q1 = 0.0
            var q2 = 0.0
            for (index in from until to) {
                val q0 = pcm[index] - mean + coefficient * q1 - q2
                q2 = q1
                q1 = q0
            }
            (q1 * q1 + q2 * q2 - coefficient * q1 * q2).coerceAtLeast(0.0)
        }
        val reference = powers.sum() / powers.size
        for (band in powers.indices) {
            if (powers[band] > reference) mark = mark or (1L shl (window * powers.size + band))
        }
    }
    return mark.takeUnless { it == 0L }
}
