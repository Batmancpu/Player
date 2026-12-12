package com.mangoloads.player.ui.privacy

import android.content.Intent
import android.net.Uri
import android.os.ParcelFileDescriptor
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.PlayerView
import androidx.test.platform.app.InstrumentationRegistry
import com.mangoloads.player.ui.library.PreviewTestActivity
import com.mangoloads.player.ui.player.LocalPlaybackEngine
import com.mangoloads.player.ui.player.createLocalPlaybackEngine
import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.junit.Assert.*
import org.junit.Test

@OptIn(UnstableApi::class)
class PlaybackMediaRuntimeDiagnosticAndroidTest {
    @Test(timeout = 45_000)
    fun renderedSyntheticVideoReportsCurrentMedia3FactsWithoutItsFileName() = runBlocking {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val app = instrumentation.targetContext
        val fixture = File.createTempFile("private-synthetic-clip-", ".mp4", app.cacheDir)
        var activity: PreviewTestActivity? = null
        var view: PlayerView? = null
        var engine: LocalPlaybackEngine? = null
        val rendered = CountDownLatch(1)
        try {
            instrumentation.context.assets.open("synthetic-video.mp4").use { input ->
                fixture.outputStream().use { output -> input.copyTo(output) }
            }
            val host = instrumentation.startActivitySync(
                Intent(app, PreviewTestActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            ) as PreviewTestActivity
            activity = host
            withContext(Dispatchers.Main) {
                val preview = PlayerView(host).apply { useController = false }
                view = preview
                host.setContentView(preview)
                val local = createLocalPlaybackEngine(app, -250)
                engine = local
                preview.player = local.player
                local.player.addListener(object : Player.Listener {
                    override fun onRenderedFirstFrame() { rendered.countDown() }
                })
                local.player.setMediaItem(MediaItem.fromUri(Uri.fromFile(fixture)))
                local.player.prepare()
                local.player.play()
            }
            assertTrue("The owned synthetic video must render on its actual surface", rendered.await(15, TimeUnit.SECONDS))
            val facts = withTimeout(5_000L) {
                var result: PlaybackMediaRuntimeFacts
                do {
                    result = withContext(Dispatchers.Main) {
                        val local = checkNotNull(engine)
                        capturePlaybackMediaRuntimeFacts(local.player, local.decoderManager.activeVideoMode?.name, -250)
                    }
                    if ((result.renderedOutputBuffers ?: 0) == 0) delay(80L)
                } while ((result.renderedOutputBuffers ?: 0) == 0)
                result
            }
            assertEquals(DiagnosticMediaCodec.AVC, facts.video)
            assertNotNull(facts.rendererMode)
            assertTrue(checkNotNull(facts.droppedBuffers) >= 0)
            assertEquals(-250, facts.captionOffsetSettingMs)
            val text = buildString { facts.appendTo(this) }
            assertTrue(text.contains("Current video codec: H.264 / AVC"))
            assertFalse(text.contains(fixture.name))
            assertFalse(text.contains(fixture.absolutePath))
            // This emulator contains only the repo-generated fixture, not owner media.
            val automation = instrumentation.uiAutomation
            for (command in listOf(
                "mkdir -p /sdcard/Download/player-preview-screens",
                "screencap -p /sdcard/Download/player-preview-screens/diagnostic-rendered-synthetic-video.png",
            )) {
                ParcelFileDescriptor.AutoCloseInputStream(automation.executeShellCommand(command)).use { it.readBytes() }
            }
        } finally {
            withContext(kotlinx.coroutines.NonCancellable + Dispatchers.Main) {
                view?.player = null
                engine?.release()
                activity?.finish()
            }
            assertTrue(fixture.delete())
        }
    }
}
