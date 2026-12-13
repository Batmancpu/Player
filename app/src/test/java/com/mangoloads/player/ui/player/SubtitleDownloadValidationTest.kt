package com.mangoloads.player.ui.player

import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class SubtitleDownloadValidationTest {
    private val sample = "1\n00:00:00,250 --> 00:00:01,100\nSynthetic line.\n"
    private val next = "WEBVTT\n\n00:00.250 --> 00:01.100\nAnother line.\n"

    @Test fun acceptsKnownTextAndDoesNotTreatAnArbitraryArrowAsSubtitle() {
        val plain = SubtitleDownloadValidation.read("Fixture.srt", sample.byteInputStream())!!.single()
        assertEquals(DownloadedSubtitleFormat.SRT, plain.format)
        assertEquals(sample, plain.utf8.decodeToString())
        val utf16 = SubtitleDownloadValidation.read("Fixture.srt", sample.toByteArray(Charsets.UTF_16).inputStream())!!.single()
        assertEquals(plain.digest, utf16.digest)
        val crlf = sample.replace("\n", "\r\n").byteInputStream()
        assertEquals(plain.digest, SubtitleDownloadValidation.read("Fixture.srt", crlf)!!.single().digest)
        assertNull(SubtitleDownloadValidation.read("Fixture.srt", byteArrayOf(0xc3.toByte(), 0x28).inputStream()))
        assertEquals(DownloadedSubtitleFormat.VTT,
            SubtitleDownloadValidation.read("Fixture.vtt", next.byteInputStream())!!.single().format)
        assertNull(SubtitleDownloadValidation.read("Fixture.srt", "Not a subtitle --> anything".byteInputStream()))
        assertNull(SubtitleDownloadValidation.read("Fixture.unknown", sample.byteInputStream()))
    }

    @Test fun returnsDistinctFlatCaptionEntriesWithoutWritingAnyPaths() {
        val data = archive(listOf("one.srt" to sample.encodeToByteArray(), "duplicated.srt" to sample.encodeToByteArray(),
            "two.vtt" to next.encodeToByteArray()))
        val output = SubtitleDownloadValidation.read("fixture.zip", data.inputStream())!!
        assertEquals(listOf("one.srt", "two.vtt"), output.map { it.displayName })
        assertEquals(2, output.map { it.digest }.distinct().size)
        assertNotNull(SubtitleDownloadValidation.read("fixture.zip", archive(listOf("normal captions.srt" to sample.encodeToByteArray())).inputStream()))
    }

    @Test fun rejectsMixedUnknownTypesNonFlatNamesAndExcessiveEntryCounts() {
        val good = "one.srt" to sample.encodeToByteArray()
        val nested = "folder/extra.srt" to sample.encodeToByteArray()
        val notCaption = "metadata.bin" to "harmless bytes".encodeToByteArray()
        assertNull(SubtitleDownloadValidation.read("fixture.zip", archive(listOf(good, nested)).inputStream()))
        assertNull(SubtitleDownloadValidation.read("fixture.zip", archive(listOf(good, notCaption)).inputStream()))
        val tooMany = (1..9).map { "episode${it}.srt" to sample.encodeToByteArray() }
        assertNull(SubtitleDownloadValidation.read("fixture.zip", archive(tooMany).inputStream()))
    }

    @Test fun capsExpandedBytesAndRejectsWrongOrTruncatedInput() {
        val oversized = ByteArray(2 * 1024 * 1024 + 1) { ' '.code.toByte() }
        assertNull(SubtitleDownloadValidation.read("fixture.srt", oversized.inputStream()))
        assertNull(SubtitleDownloadValidation.read("fixture.zip", archive(listOf("fixture.srt" to oversized)).inputStream()))
        assertNull(SubtitleDownloadValidation.read("fixture.zip", sample.byteInputStream()))
        assertNull(SubtitleDownloadValidation.read("fixture.zip", byteArrayOf(80, 75, 3, 4).inputStream()))
        val complete = archive(listOf("sample.srt" to sample.encodeToByteArray()))
        assertNull(SubtitleDownloadValidation.read("fixture.zip", complete.copyOf(complete.size - 11).inputStream()))
    }

    @Test fun acceptsTimedAssAndSsaEventsButNotUntimedOrMisplacedDialogue() {
        val cue = "Dialogue: 0,0:00:00.25,0:00:01.10,Default,,0,0,0,,Synthetic line."
        val ass = "[Script Info]\nScriptType: v4.00+\n[Events]\n$cue\n"
        val ssa = ass.replace("Dialogue: 0", "Dialogue: Marked=0")
        assertEquals(DownloadedSubtitleFormat.ASS,
            SubtitleDownloadValidation.read("fixture.ass", ass.byteInputStream())!!.single().format)
        assertEquals(DownloadedSubtitleFormat.SSA,
            SubtitleDownloadValidation.read("fixture.ssa", ssa.byteInputStream())!!.single().format)
        assertNull(SubtitleDownloadValidation.read("fixture.ass", "[Events]\nDialogue: no times".byteInputStream()))
        assertNull(SubtitleDownloadValidation.read("fixture.ass", "[Events]\n[Other]\n$cue".byteInputStream()))
        assertNull(SubtitleDownloadValidation.read("fixture.ass", (ass + "[Fonts]\nfixture").byteInputStream()))
    }

    @Test fun rejectsBinaryControlsAndOversizedIndividualTextLines() {
        assertNull(SubtitleDownloadValidation.read("fixture.srt", "${sample}\u0000".byteInputStream()))
        assertNull(SubtitleDownloadValidation.read("fixture.vtt", (next + "a".repeat(16_385)).byteInputStream()))
    }

    private fun archive(items: List<Pair<String, ByteArray>>): ByteArray {
        val bytes = ByteArrayOutputStream()
        ZipOutputStream(bytes).use { zip ->
            items.forEach { (name, payload) ->
                zip.putNextEntry(ZipEntry(name))
                zip.write(payload)
                zip.closeEntry()
            }
        }
        return bytes.toByteArray()
    }
}
