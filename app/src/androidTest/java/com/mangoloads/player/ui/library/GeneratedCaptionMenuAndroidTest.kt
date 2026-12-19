package com.mangoloads.player.ui.library

import android.content.Intent
import android.graphics.Rect
import android.os.ParcelFileDescriptor
import android.os.Bundle
import android.os.SystemClock
import android.view.accessibility.AccessibilityNodeInfo
import androidx.activity.compose.setContent
import androidx.media3.common.C
import androidx.media3.exoplayer.ExoPlayer
import io.github.anilbeesetti.nextlib.media3ext.renderer.subtitleDelayMilliseconds
import androidx.media3.ui.PlayerView
import androidx.test.platform.app.InstrumentationRegistry
import com.mangoloads.player.ui.glass.PlayerUiSettingsStore
import com.mangoloads.player.ui.player.ScopedCaptionAppearance
import com.mangoloads.player.data.backup.PortableCaptions
import com.mangoloads.player.data.backup.PortableCaptionStyle
import com.mangoloads.player.ui.player.GeneratedCaptionMediaStore
import com.mangoloads.player.ui.player.StoredTrackType
import com.mangoloads.player.ui.player.PlaybackTitleScope
import com.mangoloads.player.ui.player.PlaybackDecoderRecovery
import com.mangoloads.player.ui.player.PreferredTrackLanguage
import com.mangoloads.player.ui.player.selectedAudioLanguage
import com.mangoloads.player.ui.player.selectedTrackLanguage
import com.mangoloads.player.ui.player.VerifiedTrackPreference
import com.mangoloads.player.ui.player.LocalPlaybackSubtitle
import com.mangoloads.player.ui.player.LocalPlaybackTarget
import com.mangoloads.player.ui.player.LocalPlayerScreen
import com.mangoloads.player.ui.player.SubtitleDownloadValidation
import com.mangoloads.player.ui.player.SubtitleLedgerToken
import com.mangoloads.player.ui.player.SubtitleQueueKey
import com.mangoloads.player.ui.player.WatchEditionIdentity
import com.mangoloads.player.ui.player.generatedCaptionPlaybackOptions
import com.mangoloads.player.ui.theme.PlayerTheme
import java.io.File
import java.util.UUID
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class GeneratedCaptionMenuAndroidTest {
    private val instrument get() = InstrumentationRegistry.getInstrumentation()
    private val automation get() = instrument.uiAutomation

    @Test(timeout = 95_000)
    fun downloadedCaptionsAreLookedUpOnlyFromTheMenuAndAnExplicitChoiceRespectsOff() {
        val app = instrument.targetContext
        val nonce = UUID.randomUUID().toString()
        val video = File(app.cacheDir, "owned-caption-menu-$nonce.mp4")
        instrument.context.assets.open("synthetic-video.mp4").use { input ->
            video.outputStream().use { output -> input.copyTo(output) }
        }
        val key = SubtitleQueueKey(WatchEditionIdentity.fromVerifiedDocument(
            "owned-caption-menu", nonce, video.length(), video.lastModified(),
        )!!, WatchPublicIdentity.fromMatch("tt1234567", false)!!)
        val cache = File(app.filesDir, "generated-subtitles-v1/${SubtitleLedgerToken.derive(key).binding}")
        val requests = AtomicInteger()
        val releaseFirstApply = CompletableDeferred<Unit>()
        val activity = instrument.startActivitySync(Intent(app, PreviewTestActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)) as PreviewTestActivity
        try {
            val primary = checkNotNull(SubtitleDownloadValidation.read("first.srt",
                "1\n00:00:00,020 --> 00:00:08,000\nOwned first menu cue\n".byteInputStream())).single()
            val alternate = checkNotNull(SubtitleDownloadValidation.read("second.vtt",
                "WEBVTT\n\n00:00.020 --> 00:08.000\nOwned alternate menu cue\n".byteInputStream())).single()
            val tracks = runBlocking { GeneratedCaptionMediaStore.save(app, key, listOf(primary, alternate)) { true } }
            val firstLabel = app.getString(com.mangoloads.player.R.string.player_generated_caption_primary)
            val secondLabel = app.getString(com.mangoloads.player.R.string.player_generated_caption_alternate)
            val options = generatedCaptionPlaybackOptions(app.packageName, key, firstLabel, secondLabel, tracks)
            assertEquals(2, options.size)
            SyntheticSafProvider.reset()
            SyntheticSafProvider.playbackFile = video
            val target = LocalPlaybackTarget("owned-caption-menu", nonce,
                "content://com.mangoloads.player.synthetic/video", "Owned caption menu fixture", positionMs = 400L, playWhenReady = false)
            instrument.runOnMainSync {
                activity.setContent {
                    PlayerTheme {
                        LocalPlayerScreen(target, activity.lifecycle, onCheckpoint = { _, _, _ -> },
                            onClose = {}, isFullScreen = false, onToggleFullScreen = {}, loadGeneratedCaptions = {
                                if (requests.incrementAndGet() == 2) releaseFirstApply.await()
                                options
                            })
                    }
                }
            }
            await("Paused media Play control") { text(it) == "Play" }
            assertEquals("Straight local playback must not load generated captions", 0, requests.get())
            openSubtitles()
            val first = await(firstLabel) { text(it) == firstLabel }
            await(secondLabel) { text(it) == secondLabel }
            assertEquals("Opening the sheet reads options without attaching them", 1, requests.get())
            assertTrue("Available downloads should not be followed by a no-tracks notice",
                automation.rootInActiveWindow?.findAccessibilityNodeInfosByText(
                    "No supported subtitle tracks detected in this video.",
                ).orEmpty().none { it.isVisibleToUser })
            capture("e04-generated-menu-before-choice.png")
            activate(first)
            val started = SystemClock.uptimeMillis() + 4_000
            while (requests.get() < 2 && SystemClock.uptimeMillis() < started) SystemClock.sleep(40)
            assertEquals("The first click is waiting on a fresh binding", 2, requests.get())
            activate(await("Subtitles off while verification is pending") { text(it) == "Subtitles off" })
            releaseFirstApply.complete(Unit)
            openSubtitles()
            await("Off survives the stale generated result") { text(it) == "Subtitles off" && selected(it) }
            capture("e04-generated-menu-off-stale.png")
            activate(await("Generated English can be chosen anew") { text(it) == firstLabel })
            // The actual selection closes the menu and should not resume paused playback.
            await("Paused Play after attach") { text(it) == "Play" }
            openSubtitles()
            await("Active generated English") {
                it.contentDescription?.toString()?.startsWith(firstLabel) == true && selected(it)
            }
            assertEquals("Explicit apply rechecked the local binding; attached tracks need no extra lookup", 4, requests.get())
            val second = await("Selectable alternate") {
                it.contentDescription?.toString()?.startsWith(secondLabel) == true && it.isClickable
            }
            activate(second)
            await("Pause state after alternate selection") { text(it) == "Play" }
            SystemClock.sleep(450)
            capture("e04-generated-menu-alternate-cue.png")
            openSubtitles()
            await("Active alternate") {
                it.contentDescription?.toString()?.startsWith(secondLabel) == true && selected(it)
            }
            capture("e04-generated-menu-alternate.png")
            activate(await("Subtitles off") { text(it) == "Subtitles off" })
            openSubtitles()
            await("Subtitles off selected") { text(it) == "Subtitles off" && selected(it) }
            assertEquals(4, requests.get())
            activate(await("Reselect the alternate for the unobstructed viewport") {
                it.contentDescription?.toString()?.startsWith(secondLabel) == true && it.isClickable
            })
            await("Pause state before hiding controls") { text(it) == "Play" }
            SystemClock.sleep(700)
            val viewport = Rect().also(checkNotNull(automation.rootInActiveWindow)::getBoundsInScreen)
            val x = viewport.left + viewport.width() / 10
            val y = viewport.top + viewport.height() * 3 / 10
            ParcelFileDescriptor.AutoCloseInputStream(automation.executeShellCommand("input tap $x $y"))
                .use { it.readBytes() }
            // Test all menu actions first; the final touch can leave the chrome hidden.
            SystemClock.sleep(550)
            assertNull("The final capture should not have visible playback controls",
                findVisible { it.contentDescription?.toString() == "Playback options" })
            capture("e04-generated-menu-alternate-chrome-hidden.png")
            assertEquals(4, requests.get())
        } finally {
            releaseFirstApply.complete(Unit)
            instrument.runOnMainSync { activity.setContent {}; activity.finish() }
            SyntheticSafProvider.playbackFile = null
            cache.deleteRecursively()
            video.delete()
        }
    }

    @Test(timeout = 105_000)
    fun rememberedSubtitleOffStaysWithTheVerifiedFileAndResetIsProspective() {
        val app = instrument.targetContext
        val nonce = UUID.randomUUID().toString()
        val video = File(app.cacheDir, "owned-track-scope-$nonce.mp4")
        instrument.context.assets.open("synthetic-video.mp4").use { input ->
            video.outputStream().use { output -> input.copyTo(output) }
        }
        val edition = checkNotNull(WatchEditionIdentity.fromVerifiedDocument(
            "owned-track-scope", nonce, video.length(), video.lastModified(),
        ))
        val changed = checkNotNull(WatchEditionIdentity.fromVerifiedDocument(
            "owned-track-scope", nonce, video.length(), video.lastModified() + 1,
        ))
        val uiSettings = PlayerUiSettingsStore(app)
        val activity = instrument.startActivitySync(Intent(app, PreviewTestActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)) as PreviewTestActivity
        SyntheticSafProvider.reset()
        SyntheticSafProvider.playbackFile = video
        SyntheticSafProvider.subtitleContents = "1\n00:00:00,000 --> 00:00:08,000\nOwned track preference cue\n".encodeToByteArray()
        val desired = "Owned original caption"
        val alternate = "Owned alternate caption"
        val knownTracks = listOf(desired, alternate).mapIndexed { index, label ->
            LocalPlaybackSubtitle("owned-preference-$index", "owned-parent", label, "application/x-subrip",
                "content://com.mangoloads.player.synthetic/subtitle", language = "en")
        }
        fun mount(ticket: Long, selectedEdition: WatchEditionIdentity, reorder: Boolean) = instrument.runOnMainSync {
            activity.setContent {
                androidx.compose.runtime.key(ticket) {
                    PlayerTheme {
                        LocalPlayerScreen(
                            LocalPlaybackTarget("owned-track-scope", nonce, "content://com.mangoloads.player.synthetic/video",
                                "Owned scoped-caption fixture $ticket", playWhenReady = false, sessionId = ticket,
                                sidecarSubtitles = if (reorder) knownTracks.reversed() else knownTracks,
                                preferenceEdition = selectedEdition),
                            activity.lifecycle, onCheckpoint = { _, _, _ -> }, onClose = {},
                            isFullScreen = false, onToggleFullScreen = {},
                        )
                    }
                }
            }
        }
        val off = app.getString(com.mangoloads.player.R.string.player_subtitles_off)
        val automatic = app.getString(com.mangoloads.player.R.string.player_tracks_automatic)
        val reset = app.getString(com.mangoloads.player.R.string.player_track_preference_reset_file)
        val updated = app.getString(com.mangoloads.player.R.string.player_track_preference_applies_next)
        fun show(ticket: Long, selectedEdition: WatchEditionIdentity, reorder: Boolean = false) {
            mount(ticket, selectedEdition, reorder)
            await("Fresh video $ticket") { it.contentDescription?.toString() == "Back to library" }
            openSubtitles()
        }

        try {
            show(1L, edition)
            activate(await(off) { text(it) == off })
            openSubtitles()
            await("Off is selected immediately") { text(it) == off && selected(it) }
            runBlocking { uiSettings.settleExplicitEditionPreferences() }
            assertEquals("Explicit Off is durable without a second tap", VerifiedTrackPreference.Off,
                PlayerUiSettingsStore(app).editionTrackPreference(edition, StoredTrackType.SUBTITLES))
            assertNull(uiSettings.editionTrackPreference(edition, StoredTrackType.AUDIO))
            capture("e05-track-off-saved.png")

            show(2L, changed)
            await("Replacement edition uses Automatic") { text(it) == automatic && selected(it) }
            show(3L, edition)
            await("Exact edition restores Off") { text(it) == off && selected(it) }
            activate(await(reset) { text(it) == reset })
            await(updated) { text(it) == updated }
            assertNull(uiSettings.editionTrackPreference(edition, StoredTrackType.SUBTITLES))
            await("Clearing is prospective, so Off stays selected") { text(it) == off && selected(it) }
            capture("e05-track-off-reset.png")
            show(4L, edition)
            await("Future session now inherits Automatic") { text(it) == automatic && selected(it) }
            activate(await(desired) { text(it)?.startsWith(desired) == true })
            openSubtitles()
            await("Manually chosen track") { text(it)?.startsWith(desired) == true && selected(it) }
            runBlocking { uiSettings.settleExplicitEditionPreferences() }
            val fingerprint = PlayerUiSettingsStore(app).editionTrackPreference(edition, StoredTrackType.SUBTITLES)
            assertTrue("Store a stable semantic choice, not the position in the menu", fingerprint is VerifiedTrackPreference.Match)
            show(5L, edition, reorder = true)
            await("The same track survives reordering") { text(it)?.startsWith(desired) == true && selected(it) }
            assertFalse("The track now occupying the earlier list position wasn't selected",
                selected(await(alternate) { text(it)?.startsWith(alternate) == true }))
            fun captionGeometry(): Pair<Int, Int> {
                val result = java.util.concurrent.atomic.AtomicReference<Pair<Int, Int>?>()
                instrument.runOnMainSync {
                    val view = checkNotNull(activity.findViewById<android.view.View>(androidx.media3.ui.R.id.exo_subtitles))
                    assertEquals("Captions remain visible with the picker", android.view.View.VISIBLE, view.visibility)
                    result.set(view.paddingRight to view.paddingBottom)
                }
                return checkNotNull(result.get())
            }
            val pickerClearance = captionGeometry()
            assertTrue("The picker reserves caption space", pickerClearance.first > 0 || pickerClearance.second > 0)
            SystemClock.sleep(180L)
            capture("e05-track-reordered.png")
            activate(await("Close track picker") { it.contentDescription?.toString() == "Close playback menu" })
            val clearanceDeadline = SystemClock.uptimeMillis() + 4_000L
            var restored = captionGeometry()
            while (restored == pickerClearance && SystemClock.uptimeMillis() < clearanceDeadline) {
                SystemClock.sleep(40)
                restored = captionGeometry()
            }
            assertNotEquals("Caption clearance returns after the picker closes", pickerClearance, restored)
            SystemClock.sleep(200L)
            capture("e05-track-cue-restored.png")
        } finally {
            instrument.runOnMainSync { activity.setContent {}; activity.finish() }
            runBlocking { uiSettings.saveEditionTrackPreference(edition, StoredTrackType.SUBTITLES, null) }
            SyntheticSafProvider.playbackFile = null
            SyntheticSafProvider.subtitleContents = null
            video.delete()
        }
    }

    @androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
    @Test(timeout = 95_000)
    fun identicalDownloadedLabelsRestoreTheExactOfflineCueAfterReordering() {
        val app = instrument.targetContext
        val nonce = UUID.randomUUID().toString()
        val video = File(app.cacheDir, "owned-caption-choice-$nonce.mp4")
        instrument.context.assets.open("synthetic-video.mp4").use { input ->
            video.outputStream().use { output -> input.copyTo(output) }
        }
        val tree = "owned-caption-preference-$nonce"
        val edition = checkNotNull(WatchEditionIdentity.fromVerifiedDocument(tree, nonce, video.length(), video.lastModified()))
        val sibling = checkNotNull(WatchEditionIdentity.fromVerifiedDocument(tree, nonce, video.length(), video.lastModified() + 1L))
        val identity = checkNotNull(WatchPublicIdentity.fromMatch("tt1234567", false))
        val cacheKey = SubtitleQueueKey(edition, identity)
        val store = PlayerUiSettingsStore(app)
        val cacheRoot = File(app.filesDir, "generated-subtitles-v1/${SubtitleLedgerToken.derive(cacheKey).binding}")
        assertFalse(cacheRoot.exists())
        val label = "Owned English alternative"
        val ownedCues = listOf("Owned dialogue A", "Owned dialogue B")
        val captions = ownedCues.mapIndexed { index, cue ->
            val start = if (index == 0) "00:00:00,100" else "00:00:00,900"
            checkNotNull(SubtitleDownloadValidation.read("owned-$index.srt",
                "1\n$start --> 00:00:03,800\n$cue\n".byteInputStream())).single()
        }
        val activity = instrument.startActivitySync(Intent(app, PreviewTestActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)) as PreviewTestActivity
        SyntheticSafProvider.reset()
        SyntheticSafProvider.playbackFile = video

        fun livePlayer(): ExoPlayer? {
            val view = activity.findViewById<android.view.View>(androidx.media3.ui.R.id.exo_subtitles)
            return generateSequence(view) { it.parent as? android.view.View }
                .filterIsInstance<PlayerView>().firstOrNull()?.player as? ExoPlayer
        }
        fun observe(why: String, check: (ExoPlayer) -> Boolean) {
            val end = SystemClock.uptimeMillis() + 8_000L
            while (SystemClock.uptimeMillis() < end) {
                var passed = false
                instrument.runOnMainSync { passed = livePlayer()?.let(check) == true }
                if (passed) return
                SystemClock.sleep(60)
            }
            fail(why)
        }
        fun selectedId(player: ExoPlayer): String? = player.currentTracks.groups
            .filter { it.type == C.TRACK_TYPE_TEXT }
            .flatMap { group -> (0 until group.length).filter(group::isTrackSelected).map { group.getTrackFormat(it).id } }
            .singleOrNull()
        fun mount(id: Long, revision: WatchEditionIdentity, options: List<LocalPlaybackSubtitle>) {
            instrument.runOnMainSync {
                activity.setContent {
                    androidx.compose.runtime.key(id) {
                        PlayerTheme {
                            LocalPlayerScreen(LocalPlaybackTarget(tree, nonce, "content://com.mangoloads.player.synthetic/video",
                                "Owned caption preference $id", positionMs = 1_000L, playWhenReady = false,
                                sessionId = id, preferenceEdition = revision, startupGeneratedCaptions = options),
                                activity.lifecycle, onCheckpoint = { _, _, _ -> }, onClose = {}, isFullScreen = false,
                                onToggleFullScreen = {}, loadGeneratedCaptions = { error("Ready offline tracks cannot make a late lookup") })
                        }
                    }
                }
            }
            await("Playback controls $id") { it.contentDescription?.toString() == "Back to library" }
            observe("Player $id prepares on the same owned source") { it.playbackState == androidx.media3.common.Player.STATE_READY }
        }
        try {
            val tracks = runBlocking { GeneratedCaptionMediaStore.save(app, cacheKey, captions) { true } }
            val options = generatedCaptionPlaybackOptions(app.packageName, cacheKey, label, label, tracks)
            assertEquals(2, options.size)
            val a = checkNotNull(options[0].stableTrackId)
            val b = checkNotNull(options[1].stableTrackId)
            mount(1L, edition, options)
            var nativeOptionIndex = -1
            observe("Both cache IDs are present in the native text group order") { player ->
                val nativeIds = player.currentTracks.groups.filter { it.type == C.TRACK_TYPE_TEXT && it.isSupported }
                    .flatMap { group -> (0 until group.length).filter(group::isTrackSupported).map { group.getTrackFormat(it).id } }
                nativeOptionIndex = nativeIds.indexOfFirst { it?.endsWith(b) == true }
                nativeIds.size == 2 && nativeOptionIndex >= 0 && nativeIds.any { it?.endsWith(a) == true }
            }
            openSubtitles()
            val deadline = SystemClock.uptimeMillis() + 6_000L
            var choices = emptyList<AccessibilityNodeInfo>()
            while (choices.size < 2 && SystemClock.uptimeMillis() < deadline) {
                choices = buildList {
                    fun collect(node: AccessibilityNodeInfo?) {
                        node ?: return
                        if (node.isVisibleToUser && node.isClickable && text(node)?.startsWith(label) == true) add(node)
                        for (index in 0 until node.childCount) collect(node.getChild(index))
                    }
                    collect(automation.rootInActiveWindow)
                }
                if (choices.size < 2) SystemClock.sleep(60L)
            }
            assertEquals("Both identical labels are real, actionable choices", 2, choices.size)
            // Identical labels must retain their native order. Re-querying by label alone
            // would always activate the first row.
            val matching = buildList {
                fun collect(node: AccessibilityNodeInfo?) {
                    node ?: return
                    if (node.isVisibleToUser && node.isClickable && text(node)?.startsWith(label) == true) add(node)
                    for (index in 0 until node.childCount) collect(node.getChild(index))
                }
                collect(automation.rootInActiveWindow)
            }
            assertEquals(2, matching.size)
            assertTrue("The exact native-order caption row accepts the action",
                matching[nativeOptionIndex].performAction(AccessibilityNodeInfo.ACTION_CLICK))
            observe("Option B applies its exact native ID") { selectedId(it)?.endsWith(b) == true }
            runBlocking { store.settleExplicitEditionPreferences() }
            val saved = PlayerUiSettingsStore(app).editionTrackPreference(edition, StoredTrackType.SUBTITLES)
            assertTrue(saved is VerifiedTrackPreference.Match)
            mount(2L, edition, options.reversed())
            observe("Reversal must not change the saved content") { selectedId(it)?.endsWith(b) == true }
            instrument.runOnMainSync { checkNotNull(livePlayer()).play() }
            observe("Only B reaches the shown subtitle view after the first video frames") { player ->
                val shown = activity.findViewById<android.view.View>(androidx.media3.ui.R.id.exo_subtitles)?.isShown == true
                val texts = player.currentCues.cues.mapNotNull { it.text?.toString() }
                (shown && player.isPlaying && player.currentPosition in 1_500L..2_900L &&
                    texts == listOf(ownedCues[1])).also { show ->
                    if (show) player.pause()
                }
            }
            // Cue publication can precede the first displayed frame and the paused Compose draw.
            // Wait for the actual subtitle overlay to settle in-frame before the evidence capture.
            automation.waitForIdle(250L, 2_000L)
            capture("e05-caption-digest-reordered.png")
            mount(3L, edition, listOf(options[0]))
            observe("An unavailable choice falls back to A without altering identity") { selectedId(it)?.endsWith(a) == true }
            assertEquals(saved, store.editionTrackPreference(edition, StoredTrackType.SUBTITLES))
            mount(4L, sibling, emptyList())
            assertNull(store.editionTrackPreference(sibling, StoredTrackType.SUBTITLES))
            mount(5L, edition, options)
            observe("When B is available again, the remembered track returns") { selectedId(it)?.endsWith(b) == true }
            openSubtitles()
            activate(await("Subtitles off") { text(it) == "Subtitles off" })
            observe("Explicit Off applied before leaving the player") {
                C.TRACK_TYPE_TEXT in it.trackSelectionParameters.disabledTrackTypes
            }
            // No extra Save action or UI-coroutine wait before the player is disposed.
            instrument.runOnMainSync { activity.setContent {} }
            runBlocking { store.settleExplicitEditionPreferences() }
            mount(6L, edition, options.reversed())
            observe("Remembered Off prevents either cached caption on reopen") {
                C.TRACK_TYPE_TEXT in it.trackSelectionParameters.disabledTrackTypes && it.currentCues.cues.isEmpty()
            }
            assertEquals(VerifiedTrackPreference.Off, store.editionTrackPreference(edition, StoredTrackType.SUBTITLES))
        } finally {
            instrument.runOnMainSync { activity.setContent {}; activity.finish() }
            runBlocking { store.queueEditionTrackPreference(edition, StoredTrackType.SUBTITLES, null).await() }
            SyntheticSafProvider.reset()
            cacheRoot.deleteRecursively()
            video.delete()
        }
    }

    @androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
    @Test(timeout = 95_000)
    fun rememberedAudioSelectsTheNativeLanguageAfterStreamReordering() {
        val app = instrument.targetContext
        val nonce = UUID.randomUUID().toString()
        val original = File(app.cacheDir, "owned-audio-original-$nonce.mp4")
        val reordered = File(app.cacheDir, "owned-audio-reordered-$nonce.mp4")
        for ((asset, file) in listOf("synthetic-bilingual.mp4" to original, "synthetic-bilingual-reordered.mp4" to reordered)) {
            instrument.context.assets.open(asset).use { input -> file.outputStream().use { input.copyTo(it) } }
        }
        // Inject one verified identity to isolate stream ordering from revision invalidation.
        val edition = checkNotNull(WatchEditionIdentity.fromVerifiedDocument(
            "owned-bilingual", nonce, original.length(), original.lastModified(),
        ))
        val store = PlayerUiSettingsStore(app)
        val activity = instrument.startActivitySync(Intent(app, PreviewTestActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)) as PreviewTestActivity
        SyntheticSafProvider.reset()
        fun mount(ticket: Long, video: File) {
            SyntheticSafProvider.playbackFile = video
            instrument.runOnMainSync {
                activity.setContent {
                    androidx.compose.runtime.key(ticket) {
                        PlayerTheme {
                            LocalPlayerScreen(
                                LocalPlaybackTarget("owned-bilingual", nonce, "content://com.mangoloads.player.synthetic/video",
                                    "Owned bilingual fixture $ticket", playWhenReady = false, sessionId = ticket,
                                    preferenceEdition = edition),
                                activity.lifecycle, onCheckpoint = { _, _, _ -> }, onClose = {},
                                isFullScreen = false, onToggleFullScreen = {},
                            )
                        }
                    }
                }
            }
            await("Bilingual fixture $ticket") { it.contentDescription?.toString() == "Back to library" }
        }

        val frenchCodes = setOf("fr", "fra", "fre")
        val englishCodes = setOf("en", "eng")
        val frenchLabels = frenchCodes.map {
            java.util.Locale.forLanguageTag(it).getDisplayLanguage(java.util.Locale.getDefault())
        }.toSet()
        fun frenchRow(mustBeSelected: Boolean = false) = await("French audio track") {
            text(it)?.substringBefore(" · ")?.let(frenchLabels::contains) == true && (!mustBeSelected || selected(it))
        }
        fun assertOnlyFrenchAudioSelected() {
            var selectedLanguages: List<String?> = emptyList()
            val deadline = SystemClock.uptimeMillis() + 4_000L
            do {
                instrument.runOnMainSync {
                    val captions = activity.findViewById<android.view.View>(androidx.media3.ui.R.id.exo_subtitles)
                    val player = generateSequence(captions) { it.parent as? android.view.View }
                        .filterIsInstance<PlayerView>().firstOrNull()?.player
                    val audio = player?.currentTracks?.groups.orEmpty().filter { it.type == C.TRACK_TYPE_AUDIO }
                    val formats = audio.flatMap { group ->
                        (0 until group.length).filter(group::isTrackSupported).map { group.getTrackFormat(it).language }
                    }
                    if (formats.size == 2 && formats.any { it?.let(frenchCodes::contains) == true } &&
                        formats.any { it?.let(englishCodes::contains) == true }) {
                        selectedLanguages = audio.flatMap { group ->
                            (0 until group.length).filter(group::isTrackSelected).map { group.getTrackFormat(it).language }
                        }
                    }
                }
                if (selectedLanguages.size == 1 && selectedLanguages.single()?.let(frenchCodes::contains) == true) return
                SystemClock.sleep(50)
            } while (SystemClock.uptimeMillis() < deadline)
            fail("Expected one supported French selection in Media3, got $selectedLanguages")
        }

        val audioLabel = app.getString(com.mangoloads.player.R.string.player_audio_tracks)
        val reset = app.getString(com.mangoloads.player.R.string.player_track_preference_reset_file)
        val updated = app.getString(com.mangoloads.player.R.string.player_track_preference_applies_next)
        fun openAudio() {
            activate(await("Playback options") { it.contentDescription?.toString() == "Playback options" })
            activate(await(audioLabel) { text(it) == audioLabel })
        }
        try {
            mount(1L, original)
            openAudio()
            activate(frenchRow())
            assertOnlyFrenchAudioSelected()
            openAudio()
            frenchRow(mustBeSelected = true)
            runBlocking { store.settleExplicitEditionPreferences() }
            assertTrue("The manual audio choice persists without a second tap",
                PlayerUiSettingsStore(app).editionTrackPreference(edition, StoredTrackType.AUDIO) is VerifiedTrackPreference.Match)
            assertNull(store.editionTrackPreference(edition, StoredTrackType.SUBTITLES))

            mount(2L, reordered)
            assertOnlyFrenchAudioSelected()
            openAudio()
            frenchRow(mustBeSelected = true)
            capture("e05-audio-fingerprint-reordered.png")
            activate(await(reset) { text(it) == reset })
            await(updated) { text(it) == updated }
            assertOnlyFrenchAudioSelected()
            assertNull(store.editionTrackPreference(edition, StoredTrackType.AUDIO))
        } finally {
            instrument.runOnMainSync { activity.setContent {}; activity.finish() }
            runBlocking { store.saveEditionTrackPreference(edition, StoredTrackType.AUDIO, null) }
            SyntheticSafProvider.playbackFile = null
            original.delete()
            reordered.delete()
        }
    }

    @androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
    @Test(timeout = 100_000)
    fun audioLanguageDefaultsApplyToOtherEpisodesAndResetProspectively() {
        val app = instrument.targetContext
        val nonce = UUID.randomUUID().toString()
        val video = File(app.cacheDir, "owned-group-language-$nonce.mp4")
        instrument.context.assets.open("synthetic-bilingual.mp4").use { input ->
            video.outputStream().use { output -> input.copyTo(output) }
        }
        val tree = "owned-audio-series-$nonce"
        val title = checkNotNull(PlaybackTitleScope.fromVerifiedMatch(tree, WatchPublicMatch(
            checkNotNull(WatchPublicIdentity.fromMatch("tt1234567", true, 1, 1)), WatchMatchEvidence.USER_CONFIRMED,
        )))
        val settings = PlayerUiSettingsStore(app)
        val oldAppDefault = settings.defaultAudioLanguage()
        val english = checkNotNull(PreferredTrackLanguage.read("en"))
        val french = checkNotNull(PreferredTrackLanguage.read("fr"))
        val frenchLabel = java.util.Locale.FRENCH.getDisplayLanguage(java.util.Locale.getDefault())
        val activity = instrument.startActivitySync(Intent(app, PreviewTestActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)) as PreviewTestActivity
        SyntheticSafProvider.reset()
        SyntheticSafProvider.playbackFile = video
        fun mount(id: Long, scope: PlaybackTitleScope?) {
            val file = checkNotNull(WatchEditionIdentity.fromVerifiedDocument(tree, "episode-$id", video.length(), video.lastModified()))
            instrument.runOnMainSync {
                activity.setContent {
                    androidx.compose.runtime.key(id) {
                        PlayerTheme {
                            LocalPlayerScreen(
                                LocalPlaybackTarget(tree, "episode-$id", "content://com.mangoloads.player.synthetic/video",
                                    "Owned language proof $id", playWhenReady = false, sessionId = id,
                                    preferenceEdition = file, preferenceTitle = scope),
                                activity.lifecycle, onCheckpoint = { _, _, _ -> }, onClose = {},
                                isFullScreen = false, onToggleFullScreen = {},
                            )
                        }
                    }
                }
            }
            await("Owned language proof $id") { it.contentDescription?.toString() == "Back to library" }
        }

        fun assertNativeLanguage(expected: PreferredTrackLanguage) {
            val deadline = SystemClock.uptimeMillis() + 5_000
            var actual: PreferredTrackLanguage? = null
            do {
                instrument.runOnMainSync {
                    val captions = activity.findViewById<android.view.View>(androidx.media3.ui.R.id.exo_subtitles)
                    val player = generateSequence(captions) { it.parent as? android.view.View }
                        .filterIsInstance<PlayerView>().firstOrNull()?.player
                    actual = player?.let(::selectedAudioLanguage)
                }
                if (expected == actual) return
                SystemClock.sleep(50)
            } while (SystemClock.uptimeMillis() < deadline)
            assertEquals("Media3 selects the requested language", expected.tag, actual?.tag)
        }

        val audio = app.getString(com.mangoloads.player.R.string.player_audio_tracks)
        val defaults = app.getString(com.mangoloads.player.R.string.player_audio_language_defaults)
        val thisSeries = app.getString(com.mangoloads.player.R.string.player_speed_scope_series)
        val save = app.getString(com.mangoloads.player.R.string.player_audio_language_save, frenchLabel, thisSeries)
        val reset = app.getString(com.mangoloads.player.R.string.player_audio_language_reset, thisSeries)
        val updated = app.getString(com.mangoloads.player.R.string.player_framing_saved)
        fun openAudio() {
            activate(await("Playback options") { it.contentDescription?.toString() == "Playback options" })
            activate(await(audio) { text(it) == audio })
        }
        fun openDefaults() {
            openAudio()
            activate(await(defaults) { text(it) == defaults })
        }
        try {
            assertTrue(runBlocking { settings.saveDefaultAudioLanguage(null) })
            mount(1, title)
            assertNativeLanguage(english)
            openAudio()
            activate(await("French audio option") { text(it)?.substringBefore(" · ") == frenchLabel })
            assertNativeLanguage(french)
            assertNull(settings.titleAudioLanguage(title))
            openDefaults()
            activate(await(save) { text(it) == save })
            await(updated) { text(it) == updated }
            assertEquals(french, settings.titleAudioLanguage(title))
            assertNull(settings.defaultAudioLanguage())
            capture("e05-series-audio-language-saved.png")

            mount(2, null)
            assertNativeLanguage(english)
            mount(3, title)
            assertNativeLanguage(french)
            openDefaults()
            activate(await(reset) { text(it) == reset })
            await(updated) { text(it) == updated }
            assertNull(settings.titleAudioLanguage(title))
            assertNativeLanguage(french)
            capture("e05-series-audio-language-reset.png")
            mount(4, title)
            assertNativeLanguage(english)
        } finally {
            instrument.runOnMainSync { activity.setContent {}; activity.finish() }
            runBlocking {
                settings.saveTitleAudioLanguage(title, null)
                settings.saveDefaultAudioLanguage(oldAppDefault)
            }
            SyntheticSafProvider.playbackFile = null
            video.delete()
        }
    }

    @androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
    @Test(timeout = 110_000)
    fun subtitleLanguageInheritsWithoutOverridingOffOrSystemFallback() {
        val app = instrument.targetContext
        val nonce = UUID.randomUUID().toString()
        val video = File(app.cacheDir, "owned-subtitle-language-$nonce.mp4")
        instrument.context.assets.open("synthetic-video.mp4").use { input ->
            video.outputStream().use { output -> input.copyTo(output) }
        }
        val tree = "owned-subtitle-series-$nonce"
        val title = checkNotNull(PlaybackTitleScope.fromVerifiedMatch(tree, WatchPublicMatch(
            checkNotNull(WatchPublicIdentity.fromMatch("tt1234567", true, 1, 1)), WatchMatchEvidence.USER_CONFIRMED,
        )))
        val settings = PlayerUiSettingsStore(app)
        val type = StoredTrackType.SUBTITLES
        val previousApp = settings.defaultTrackLanguage(type)
        val french = checkNotNull(PreferredTrackLanguage.read("fr"))
        val fLabel = "Owned French caption"
        val eLabel = "Owned English caption"
        fun shell(command: String): String =
            ParcelFileDescriptor.AutoCloseInputStream(automation.executeShellCommand(command))
                .use { it.readBytes().decodeToString().trim() }
        val oldEnabled = shell("settings get secure accessibility_captioning_enabled")
        val oldLocale = shell("settings get secure accessibility_captioning_locale")
        fun restore(key: String, value: String) {
            if (value == "null" || value.isBlank()) shell("settings delete secure $key")
            else if (Regex("[A-Za-z0-9_-]+").matches(value)) shell("settings put secure $key $value")
        }
        val activity = instrument.startActivitySync(Intent(app, PreviewTestActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)) as PreviewTestActivity
        SyntheticSafProvider.reset()
        SyntheticSafProvider.playbackFile = video
        SyntheticSafProvider.subtitleContents = "1\n00:00:00,000 --> 00:00:08,000\nOwned subtitle language cue\n".encodeToByteArray()
        fun track(label: String, language: String) = LocalPlaybackSubtitle(
            "owned-$language", "owned-parent", label, "application/x-subrip",
            "content://com.mangoloads.player.synthetic/subtitle", language = language,
        )
        val en = track(eLabel, "en")
        val fr = track(fLabel, "fr")
        fun edition(id: Long) = checkNotNull(WatchEditionIdentity.fromVerifiedDocument(
            tree, "episode-$id", video.length(), video.lastModified(),
        ))
        fun mount(id: Long, withFrench: Boolean = true) {
            instrument.runOnMainSync {
                activity.setContent {
                    androidx.compose.runtime.key(id) {
                        PlayerTheme {
                            LocalPlayerScreen(
                                LocalPlaybackTarget(tree, "episode-$id", "content://com.mangoloads.player.synthetic/video",
                                    "Owned subtitle language proof $id", playWhenReady = false, sessionId = id,
                                    sidecarSubtitles = if (withFrench) listOf(en, fr) else listOf(en),
                                    preferenceEdition = edition(id), preferenceTitle = title),
                                activity.lifecycle, onCheckpoint = { _, _, _ -> }, onClose = {},
                                isFullScreen = false, onToggleFullScreen = {},
                            )
                        }
                    }
                }
            }
            await("Subtitle language proof $id") { it.contentDescription?.toString() == "Back to library" }
        }
        fun awaitPlayer(description: String, predicate: (androidx.media3.common.Player) -> Boolean) {
            val stop = SystemClock.uptimeMillis() + 5_000
            while (SystemClock.uptimeMillis() < stop) {
                var found = false
                instrument.runOnMainSync {
                    val captions = activity.findViewById<android.view.View>(androidx.media3.ui.R.id.exo_subtitles)
                    val player = generateSequence(captions) { it.parent as? android.view.View }
                        .filterIsInstance<PlayerView>().firstOrNull()?.player
                    found = player?.let(predicate) == true
                }
                if (found) return
                SystemClock.sleep(50)
            }
            capture("e05-subtitle-language-failed.png")
            fail(description)
        }
        val defaults = app.getString(com.mangoloads.player.R.string.player_subtitle_language_defaults)
        val frenchLabel = java.util.Locale.FRENCH.getDisplayLanguage(java.util.Locale.getDefault())
        val scope = app.getString(com.mangoloads.player.R.string.player_speed_scope_series)
        val save = app.getString(com.mangoloads.player.R.string.player_audio_language_save, frenchLabel, scope)
        val reset = app.getString(com.mangoloads.player.R.string.player_subtitle_language_reset, scope)
        val updated = app.getString(com.mangoloads.player.R.string.player_framing_saved)
        fun openDefaults() {
            openSubtitles()
            activate(await(defaults) { text(it) == defaults })
        }
        try {
            shell("settings put secure accessibility_captioning_locale en_US")
            shell("settings put secure accessibility_captioning_enabled 1")
            assertTrue(app.getSystemService(android.view.accessibility.CaptioningManager::class.java)?.isEnabled == true)
            assertTrue(runBlocking { settings.saveDefaultTrackLanguage(type, null) })
            mount(1L)
            awaitPlayer("System caption language active by default") {
                it.trackSelectionParameters.usePreferredTextLanguagesAndRoleFlagsFromCaptioningManager &&
                    selectedTrackLanguage(it, type)?.tag == "en"
            }
            openSubtitles()
            activate(await(fLabel) { text(it)?.startsWith(fLabel) == true })
            awaitPlayer("Manual French is selected") { selectedTrackLanguage(it, type) == french }
            openDefaults()
            activate(await(save) { text(it) == save })
            await(updated) { text(it) == updated }
            assertEquals(french, settings.titleTrackLanguage(title, type))
            assertNull(settings.defaultTrackLanguage(type))
            capture("e05-subtitle-language-saved.png")

            mount(2L)
            awaitPlayer("Different verified episode selects its series language") {
                selectedTrackLanguage(it, type) == french &&
                    !it.trackSelectionParameters.usePreferredTextLanguagesAndRoleFlagsFromCaptioningManager
            }
            mount(3L, withFrench = false)
            awaitPlayer("Missing preferred language leaves the Android caption fallback") {
                it.trackSelectionParameters.usePreferredTextLanguagesAndRoleFlagsFromCaptioningManager &&
                    selectedTrackLanguage(it, type)?.tag == "en"
            }
            assertTrue(runBlocking { settings.saveEditionTrackPreference(edition(4L), type, VerifiedTrackPreference.Off) })
            mount(4L)
            awaitPlayer("Explicit file Off remains stronger than a series language") {
                C.TRACK_TYPE_TEXT in it.trackSelectionParameters.disabledTrackTypes && selectedTrackLanguage(it, type) == null
            }

            mount(5L)
            awaitPlayer("Series language still applies to other revisions") { selectedTrackLanguage(it, type) == french }
            openDefaults()
            activate(await(reset) { text(it) == reset })
            await(updated) { text(it) == updated }
            awaitPlayer("Reset leaves current subtitle playback unchanged") { selectedTrackLanguage(it, type) == french }
            capture("e05-subtitle-language-reset.png")
            mount(6L)
            awaitPlayer("Future episodes return to the system caption language") {
                it.trackSelectionParameters.usePreferredTextLanguagesAndRoleFlagsFromCaptioningManager &&
                    selectedTrackLanguage(it, type)?.tag == "en"
            }
        } finally {
            instrument.runOnMainSync { activity.setContent {}; activity.finish() }
            runBlocking {
                settings.saveTitleTrackLanguage(title, type, null)
                settings.saveDefaultTrackLanguage(type, previousApp)
                settings.saveEditionTrackPreference(edition(4L), type, null)
            }
            restore("accessibility_captioning_locale", oldLocale)
            restore("accessibility_captioning_enabled", oldEnabled)
            SyntheticSafProvider.playbackFile = null
            SyntheticSafProvider.subtitleContents = null
            video.delete()
        }
    }

    @androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
    @Test(timeout = 105_000)
    fun scopedCaptionDelayPreservesOtherFieldsAndResetsProspectively() {
        val app = instrument.targetContext
        val nonce = UUID.randomUUID().toString()
        val tree = "owned-caption-timing-$nonce"
        val video = File(app.cacheDir, "$tree.mp4")
        instrument.context.assets.open("synthetic-video.mp4").use { input ->
            video.outputStream().use { output -> input.copyTo(output) }
        }
        val title = checkNotNull(PlaybackTitleScope.fromVerifiedMatch(tree, WatchPublicMatch(
            checkNotNull(WatchPublicIdentity.fromMatch("tt1234567", true, 1, 1)), WatchMatchEvidence.USER_CONFIRMED,
        )))
        val file = checkNotNull(WatchEditionIdentity.fromVerifiedDocument(tree, "one", video.length(), video.lastModified()))
        val changed = checkNotNull(WatchEditionIdentity.fromVerifiedDocument(tree, "one", video.length(), video.lastModified() + 1))
        val settings = PlayerUiSettingsStore(app)
        val prefs = app.getSharedPreferences(PlayerUiSettingsStore.PREFERENCES_NAME, android.content.Context.MODE_PRIVATE)
        val backup = SharedPreferencesSnapshot(prefs)
        val global = PortableCaptions(.0533f, .08f, 500, PortableCaptionStyle.SYSTEM)
        val group = ScopedCaptionAppearance(style = PortableCaptionStyle.OUTLINE, delayMs = 200)
        val activity = instrument.startActivitySync(Intent(app, PreviewTestActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)) as PreviewTestActivity
        SyntheticSafProvider.reset()
        SyntheticSafProvider.playbackFile = video
        SyntheticSafProvider.subtitleContents = "1\n00:00:00,000 --> 00:00:08,000\nOwned caption timing cue\n".encodeToByteArray()
        val subtitle = LocalPlaybackSubtitle("owned-timing", "owned-parent", "Owned timing caption",
            "application/x-subrip", "content://com.mangoloads.player.synthetic/subtitle", language = "en")
        fun mount(id: Long, edition: WatchEditionIdentity, scope: PlaybackTitleScope? = title) {
            instrument.runOnMainSync {
                activity.setContent {
                    androidx.compose.runtime.key(id) {
                        PlayerTheme {
                            LocalPlayerScreen(
                                LocalPlaybackTarget(tree, "one", "content://com.mangoloads.player.synthetic/video",
                                    "Owned caption timing proof $id", positionMs = 2000L, playWhenReady = false,
                                    sessionId = id, sidecarSubtitles = listOf(subtitle), preferenceEdition = edition,
                                    preferenceTitle = scope),
                                activity.lifecycle, onCheckpoint = { _, _, _ -> }, onClose = {},
                                isFullScreen = false, onToggleFullScreen = {},
                            )
                        }
                    }
                }
            }
            await("Caption timing proof $id") { it.contentDescription?.toString() == "Back to library" }
        }

        fun assertRendererDelay(expected: Long) {
            val deadline = SystemClock.uptimeMillis() + 5_000L
            var actual: Long? = null
            do {
                instrument.runOnMainSync {
                    val captions = activity.findViewById<android.view.View>(androidx.media3.ui.R.id.exo_subtitles)
                    val player = generateSequence(captions) { it.parent as? android.view.View }
                        .filterIsInstance<PlayerView>().firstOrNull()?.player as? ExoPlayer
                    actual = player?.subtitleDelayMilliseconds
                }
                if (actual == expected) return
                SystemClock.sleep(50L)
            } while (SystemClock.uptimeMillis() < deadline)
            assertEquals("The actual local renderer received the resolved delay", expected, actual)
        }
        val appearance = app.getString(com.mangoloads.player.R.string.player_caption_appearance)
        val defaults = app.getString(com.mangoloads.player.R.string.player_caption_defaults)
        val delay = app.getString(com.mangoloads.player.R.string.player_caption_delay)
        val fileScope = app.getString(com.mangoloads.player.R.string.player_framing_scope_file)
        val clear = app.getString(com.mangoloads.player.R.string.player_caption_defaults_clear, fileScope)
        val updated = app.getString(com.mangoloads.player.R.string.player_framing_saved)
        fun openAppearance() {
            openSubtitles()
            activate(await(appearance) { text(it) == appearance })
        }
        fun openDefaults() = activate(await(defaults) { text(it) == defaults })
        try {
            settings.commitPortableCaptions(global)
            assertTrue(runBlocking { settings.saveTitleCaptionAppearance(title, group) })
            mount(1L, file)
            assertRendererDelay(200L)
            openAppearance()
            val slider = await(delay) { it.contentDescription?.toString() == delay }
            assertTrue(slider.performAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SET_PROGRESS.id,
                Bundle().apply { putFloat(AccessibilityNodeInfo.ACTION_ARGUMENT_PROGRESS_VALUE, 1.2f) }))
            assertRendererDelay(1200L)
            runBlocking { settings.settleExplicitEditionPreferences() }
            assertEquals("Completing a delay gesture saves just this file without another action",
                ScopedCaptionAppearance(delayMs = 1200), PlayerUiSettingsStore(app).editionCaptionAppearance(file))
            assertEquals(group, settings.titleCaptionAppearance(title))
            assertEquals(global, settings.portableCaptionSnapshot())
            capture("e05-caption-defaults-file-saved.png")

            mount(2L, changed)
            assertRendererDelay(200L)
            mount(3L, file)
            assertRendererDelay(1200L)
            openAppearance()
            openDefaults()
            activate(await(clear) { text(it) == clear })
            await(updated) { text(it) == updated }
            assertRendererDelay(1200L)
            capture("e05-caption-defaults-file-cleared.png")
            mount(4L, file)
            assertRendererDelay(200L)
            mount(5L, changed, scope = null)
            assertRendererDelay(500L)
        } finally {
            instrument.runOnMainSync { activity.setContent {}; activity.finish() }
            backup.restore()
            SyntheticSafProvider.playbackFile = null
            SyntheticSafProvider.subtitleContents = null
            video.delete()
        }
    }

    @androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
    @Test(timeout = 105_000)
    fun savedDecoderRecoveryDoesNotRestartHealthyPlayback() {
        val app = instrument.targetContext
        val nonce = UUID.randomUUID().toString()
        val tree = "owned-decoder-policy-$nonce"
        val video = File(app.cacheDir, "$tree.mp4")
        instrument.context.assets.open("resume-sdr-proof.mp4").use { input ->
            video.outputStream().use { output -> input.copyTo(output) }
        }
        val title = checkNotNull(PlaybackTitleScope.fromVerifiedMatch(tree, WatchPublicMatch(
            checkNotNull(WatchPublicIdentity.fromMatch("tt1234567", true, 1, 1)), WatchMatchEvidence.USER_CONFIRMED,
        )))
        val file = checkNotNull(WatchEditionIdentity.fromVerifiedDocument(tree, "one", video.length(), video.lastModified()))
        val changed = checkNotNull(WatchEditionIdentity.fromVerifiedDocument(tree, "one", video.length(), video.lastModified() + 1))
        val settings = PlayerUiSettingsStore(app)
        val backup = SharedPreferencesSnapshot(app.getSharedPreferences(PlayerUiSettingsStore.PREFERENCES_NAME, android.content.Context.MODE_PRIVATE))
        val activity = instrument.startActivitySync(Intent(app, PreviewTestActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)) as PreviewTestActivity
        SyntheticSafProvider.reset()
        SyntheticSafProvider.playbackFile = video
        fun mount(id: Long, edition: WatchEditionIdentity) {
            instrument.runOnMainSync {
                activity.setContent {
                    androidx.compose.runtime.key(id) {
                        PlayerTheme {
                            LocalPlayerScreen(
                                LocalPlaybackTarget(tree, "one", "content://com.mangoloads.player.synthetic/video",
                                    "Owned decoder policy proof $id", positionMs = 1200L, playWhenReady = false,
                                    sessionId = id, preferenceEdition = edition, preferenceTitle = title),
                                activity.lifecycle, onCheckpoint = { _, _, _ -> }, onClose = {},
                                isFullScreen = false, onToggleFullScreen = {},
                            )
                        }
                    }
                }
            }
            await("Decoder policy proof $id") { it.contentDescription?.toString() == "Back to library" }
        }
        fun preparedPlayer(): androidx.media3.common.Player {
            var ready: androidx.media3.common.Player? = null
            val deadline = SystemClock.uptimeMillis() + 5_000L
            while (ready == null && SystemClock.uptimeMillis() < deadline) {
                instrument.runOnMainSync {
                    val subtitles = activity.findViewById<android.view.View>(androidx.media3.ui.R.id.exo_subtitles)
                    ready = generateSequence(subtitles) { it.parent as? android.view.View }
                        .filterIsInstance<PlayerView>().firstOrNull()?.player?.takeIf {
                            it.playbackState == androidx.media3.common.Player.STATE_READY && it.videoSize.width > 0 &&
                                it.currentPosition in 1100L..1300L && !it.playWhenReady
                        }
                }
                if (ready == null) SystemClock.sleep(50L)
            }
            return checkNotNull(ready) { "Expected healthy paused native playback at the existing timestamp" }
        }

        val policy = app.getString(com.mangoloads.player.R.string.player_decoder_recovery)
        val manual = app.getString(com.mangoloads.player.R.string.player_decoder_recovery_manual)
        val automatic = app.getString(com.mangoloads.player.R.string.player_decoder_recovery_once)
        val fileScope = app.getString(com.mangoloads.player.R.string.player_framing_scope_file)
        val save = app.getString(com.mangoloads.player.R.string.player_decoder_recovery_save, fileScope)
        val clear = app.getString(com.mangoloads.player.R.string.player_decoder_recovery_reset, fileScope)
        val updated = app.getString(com.mangoloads.player.R.string.player_framing_saved)
        fun openPolicy() {
            activate(await("Playback options") { it.contentDescription?.toString() == "Playback options" })
            activate(await("Video") { text(it) == "Video" })
            activate(await(policy) { text(it) == policy })
        }
        fun expectChoice(label: String) = await("Decoder recovery choice: $label") {
            it.contentDescription?.toString() == label && selected(it)
        }
        try {
            assertTrue(runBlocking { settings.saveDefaultDecoderRecovery(null) })
            assertTrue(runBlocking { settings.saveTitleDecoderRecovery(title, PlaybackDecoderRecovery.SOFTWARE_ONCE) })
            mount(1L, file)
            val original = preparedPlayer()
            val interruptions = AtomicInteger()
            val listener = object : androidx.media3.common.Player.Listener {
                override fun onPlaybackStateChanged(playbackState: Int) {
                    if (playbackState != androidx.media3.common.Player.STATE_READY) interruptions.incrementAndGet()
                }
                override fun onMediaItemTransition(mediaItem: androidx.media3.common.MediaItem?, reason: Int) {
                    interruptions.incrementAndGet()
                }
            }
            instrument.runOnMainSync { original.addListener(listener) }
            openPolicy()
            expectChoice(automatic)
            activate(await(manual) { text(it) == manual })
            expectChoice(manual)
            activate(await(automatic) { text(it) == automatic })
            expectChoice(automatic)
            activate(await(manual) { text(it) == manual })
            expectChoice(manual)
            assertNull(settings.editionDecoderRecovery(file))
            activate(await(save) { text(it) == save })
            await(updated) { text(it) == updated }
            assertEquals(PlaybackDecoderRecovery.MANUAL, settings.editionDecoderRecovery(file))
            assertSame(original, preparedPlayer())
            assertEquals("Changing the recovery policy neither rebuffered nor replaced the healthy media", 0, interruptions.get())
            instrument.runOnMainSync { original.removeListener(listener) }
            capture("e05-decoder-recovery-file-saved.png")

            mount(2L, changed)
            preparedPlayer()
            openPolicy()
            expectChoice(automatic)
            mount(3L, file)
            val beforeReset = preparedPlayer()
            openPolicy()
            expectChoice(manual)
            activate(await(clear) { text(it) == clear })
            await(updated) { text(it) == updated }
            expectChoice(manual)
            assertSame(beforeReset, preparedPlayer())
            capture("e05-decoder-recovery-file-cleared.png")
            mount(4L, file)
            preparedPlayer()
            openPolicy()
            expectChoice(automatic)
        } finally {
            instrument.runOnMainSync { activity.setContent {}; activity.finish() }
            backup.restore()
            SyntheticSafProvider.playbackFile = null
            video.delete()
        }
    }

    private fun openSubtitles() {
        activate(await("Playback options") { it.contentDescription?.toString() == "Playback options" })
        activate(await("Subtitles") { it.text?.toString() == "Subtitles" })
    }

    private fun selected(node: AccessibilityNodeInfo): Boolean =
        node.isSelected || (node.isCheckable && node.isChecked) ||
            node.stateDescription?.toString() == instrument.targetContext.getString(
                com.mangoloads.player.R.string.nav_item_selected,
            )

    private fun text(node: AccessibilityNodeInfo) =
        node.contentDescription?.toString()?.takeIf(String::isNotBlank) ?: node.text?.toString()

    private fun findVisible(matches: (AccessibilityNodeInfo) -> Boolean): AccessibilityNodeInfo? {
        fun visit(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
            if (node.isVisibleToUser && node.isEnabled && matches(node)) return node
            for (index in 0 until node.childCount) node.getChild(index)?.let(::visit)?.let { return it }
            return null
        }
        return automation.rootInActiveWindow?.let(::visit)
    }

    private fun await(label: String, matches: (AccessibilityNodeInfo) -> Boolean): AccessibilityNodeInfo {
        val stop = SystemClock.uptimeMillis() + 8_000
        while (SystemClock.uptimeMillis() < stop) {
            findVisible(matches)?.let { return it }
            PlayerTestMenuScroll.step()
            SystemClock.sleep(60)
        }
        capture("e04-generated-menu-failed.png")
        error("Missing visible control: $label")
    }

    private fun activate(candidate: AccessibilityNodeInfo) {
        val label = text(candidate) ?: error("Missing control label")
        val deadline = SystemClock.uptimeMillis() + 5_000
        while (SystemClock.uptimeMillis() < deadline) {
            val root = automation.rootInActiveWindow
            val rootBounds = Rect().also { root?.getBoundsInScreen(it) }
            var parent = findVisible { text(it) == label }
            while (parent != null) {
                val node = parent
                val bounds = Rect().also(node::getBoundsInScreen)
                if (bounds == rootBounds) break
                if (node.isEnabled && node.isVisibleToUser &&
                    node.actionList.any { it.id == AccessibilityNodeInfo.ACTION_CLICK } &&
                    node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                ) return
                parent = node.parent
            }
            PlayerTestMenuScroll.step()
            SystemClock.sleep(60)
        }
        capture("e04-generated-menu-click-failed.png")
        error("The expected player control was not actionable: $label")
    }

    private fun capture(name: String) {
        fun shell(command: String) = ParcelFileDescriptor.AutoCloseInputStream(automation.executeShellCommand(command))
            .use { it.readBytes() }
        shell("mkdir -p /sdcard/Download/player-preview-screens")
        shell("screencap -p /sdcard/Download/player-preview-screens/$name")
    }
}
