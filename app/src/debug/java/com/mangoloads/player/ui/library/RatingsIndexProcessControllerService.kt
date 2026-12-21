package com.mangoloads.player.ui.library

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.os.Process
import kotlinx.coroutines.runBlocking
import java.io.File

/** Debug-only process used to prove ratings-index persistence across process death. */
internal class RatingsIndexProcessControllerService : Service() {
    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val root = intent?.getStringExtra(ROOT)?.let(::File)
        val source = intent?.getStringExtra(SOURCE)?.let(::File)
        val result = intent?.getStringExtra(RESULT)?.let(::File)
        if (root == null || source == null || result == null) {
            stopSelf(startId)
            return START_NOT_STICKY
        }
        Thread {
            try {
                runBlocking { RatingsIndexStore(root).install(source) }
                result.writeText("ok:${Process.myPid()}")
            } catch (failure: Exception) {
                result.writeText("error:${failure.javaClass.simpleName}")
                stopSelf(startId)
            }
        }.start()
        // Keep the separate process alive until the instrumentation test kills it.
        return START_NOT_STICKY
    }

    companion object {
        const val ROOT = "root"
        const val SOURCE = "source"
        const val RESULT = "result"
    }
}
