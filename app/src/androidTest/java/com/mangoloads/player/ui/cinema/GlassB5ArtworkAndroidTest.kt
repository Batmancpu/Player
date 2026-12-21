package com.mangoloads.player.ui.cinema

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import android.os.SystemClock
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.platform.io.PlatformTestStorageRegistry
import com.mangoloads.player.ui.library.DiscoveredLocalMedia
import com.mangoloads.player.ui.library.LocalCatalogue
import com.mangoloads.player.ui.library.LocalMediaKind
import com.mangoloads.player.ui.library.PreviewTestActivity
import com.mangoloads.player.ui.theme.PlayerTheme
import java.io.File
import java.util.concurrent.atomic.AtomicReference
import org.junit.Assert.*
import org.junit.Test

class GlassB5ArtworkAndroidTest {
    @Test(timeout = 150_000)
    fun filmAndSeriesDecodeAndRecover() {
        val instrument = InstrumentationRegistry.getInstrumentation()
        val app = instrument.targetContext
        val files = List(3) { File.createTempFile("b5-art-", ".png", app.cacheDir) }
        fun write(file: File, color: Int) {
            val bitmap = Bitmap.createBitmap(240, 360, Bitmap.Config.ARGB_8888)
            try {
                bitmap.eraseColor(color)
                file.outputStream().use { assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
            } finally { bitmap.recycle() }
        }
        write(files[0], Color.RED)
        write(files[1], Color.BLUE)
        files[2].writeText("invalid synthetic image")
        val titles = LocalCatalogue.build(listOf(
            DiscoveredLocalMedia("film", "Aurora.2022.mp4", LocalMediaKind.VIDEO),
            DiscoveredLocalMedia("series", "Orbit.S01E01.mp4", LocalMediaKind.VIDEO),
        ))
        val film = titles.first { !it.isSeries }
        val series = titles.first { it.isSeries }
        val host = instrument.startActivitySync(Intent(app, PreviewTestActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)) as PreviewTestActivity
        var trial by mutableStateOf(-1)
        val resolved = AtomicReference<Uri?>()
        try {
            instrument.runOnMainSync {
                host.setContent {
                    PlayerTheme {
                        Box(Modifier.fillMaxSize()) {
                            if (trial >= 0) key(trial) {
                                val isSeries = trial % 2 == 1
                                val good = Uri.fromFile(files[if (isSeries) 1 else 0])
                                val choices = if (trial >= 4) listOf(Uri.fromFile(files[2]), good) else listOf(good)
                                CinemaHeroArtwork(if (isSeries) series else film, choices, null,
                                    onResolved = { resolved.set(it) })
                            }
                        }
                    }
                }
            }
            for (n in 0..7) {
                resolved.set(null)
                val start = SystemClock.uptimeMillis()
                instrument.runOnMainSync { trial = n }
                val expected = Uri.fromFile(files[if (n % 2 == 1) 1 else 0])
                val deadline = start + 20_000
                var rendered = false
                while (SystemClock.uptimeMillis() < deadline && !rendered) {
                    if (resolved.get() == expected) {
                        val shot = instrument.uiAutomation.takeScreenshot()
                        if (shot != null) try {
                            val pixel = shot.getPixel(shot.width / 2, shot.height / 2)
                            rendered = if (n % 2 == 1) Color.blue(pixel) > 200 && Color.red(pixel) < 50
                                else Color.red(pixel) > 200 && Color.blue(pixel) < 50
                            if (rendered && n >= 6) {
                                PlatformTestStorageRegistry.getInstance().openOutputFile(
                                    "glass-b5-${if (n % 2 == 1) "series" else "film"}.png"
                                ).use { assertTrue(shot.compress(Bitmap.CompressFormat.PNG, 100, it)) }
                            }
                        } finally { shot.recycle() }
                    }
                    if (!rendered) SystemClock.sleep(100)
                }
                assertTrue("Actual artwork pixels for trial $n", rendered)
                android.util.Log.i("GlassB5Perf", "fallback=${n >= 4} series=${n % 2 == 1} ready_ms=${SystemClock.uptimeMillis() - start}")
            }
        } finally {
            instrument.runOnMainSync { host.finish() }
            files.forEach { it.delete() }
        }
    }
}
