package com.mangoloads.player.ui.privacy

import android.app.ActivityManager
import android.app.ApplicationExitInfo
import android.content.Context
import android.os.Build
import android.os.Process
import android.os.SystemClock
import android.util.AtomicFile
import com.mangoloads.player.BuildConfig
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.concurrent.Executors

internal enum class PreviewIncident {
    NONE, UNKNOWN, CRASH, NATIVE_CRASH, ANR, LOW_MEMORY, SIGNALED, USER_STOP, UPDATE, RENDERER_GONE, RENDERER_RECLAIMED, PROVIDER_REJECTED, TIMEOUT
}

internal enum class PreviewPhase {
    ATTACHED, WRAPPER_ACK, PROVIDER_READY, CUED, PLAY_SENT, CLOCK_MOVING,
    BUFFERING, PAUSED, ENDED, RENDERER_LOST, PROVIDER_DENIED, START_TIMEOUT
}

internal data class PreviewProtection(
    val ready: Boolean = false,
    val suspended: Boolean = true,
    val incident: PreviewIncident = PreviewIncident.NONE,
    val retry: Boolean = false,
)

/** Process-scoped, bounded local evidence. Only enum values and numeric measurements enter the file. */
internal object PreviewEvidence {
    private val writer = Executors.newSingleThreadExecutor { task -> Thread(task, "preview-evidence").apply { isDaemon = true } }
    private val mutableState = MutableStateFlow(PreviewProtection())
    val state = mutableState.asStateFlow()
    private var initialized = false
    private lateinit var file: AtomicFile
    private var activeLease = 0L
    private var nextLease = 0L
    private var startedAt = 0L
    private var healthy = false
    private var lastPhase: PreviewPhase? = null
    private var everMoving = false
    private var incident = PreviewIncident.NONE
    private var suspended = false
    private var events = JSONArray()
    @Volatile private var trail: List<Pair<String, Long>> = emptyList()
    @Volatile private var previousVersion: Int? = null
    private var runStart = System.currentTimeMillis()
    private var runPid = 0
    private var runVersion = BuildConfig.VERSION_CODE
    private var armed = false
    private var app: Context? = null

    @Synchronized
    fun initialize(context: Context) {
        if (app != null) return
        val application = context.applicationContext
        app = application
        runPid = Process.myPid()
        writer.execute {
            file = AtomicFile(File(application.noBackupFilesDir, "preview-evidence-v1.json"))
            try {
                val old = try {
                    file.openRead().use { input ->
                        val buffer = ByteArray(65_537)
                        var count = 0
                        while (count < buffer.size) {
                            val read = input.read(buffer, count, buffer.size - count)
                            if (read < 0) break
                            count += read
                        }
                        if (count > 65_536) null else JSONObject(String(buffer, 0, count, Charsets.UTF_8))
                    }
                } catch (_: Exception) { null }
                if (old != null && old.optInt("schema") == 1) {
                    previousVersion = old.optInt("version").takeIf { it > 0 && it != BuildConfig.VERSION_CODE }
                    incident = runCatching { PreviewIncident.valueOf(old.optString("incident")) }.getOrDefault(PreviewIncident.UNKNOWN)
                    suspended = old.optBoolean("suspended")
                    events = old.optJSONArray("events") ?: JSONArray()
                    val age = System.currentTimeMillis() - old.optLong("start")
                    val sameWindow = age in 0..604_800_000L
                    if (!sameWindow) events = JSONArray()
                    if (old.optBoolean("armed") && sameWindow) {
                        incident = exitReason(application, old.optInt("pid"), old.optLong("start"))
                        suspended = suspended || incident !in setOf(PreviewIncident.USER_STOP, PreviewIncident.UPDATE)
                        event("INTERRUPTED", 0)
                    }
                } else if (Build.VERSION.SDK_INT >= 30) {
                    // An unattributed recent abnormal exit on upgrade gets one cautious session.
                    val recent = exitReason(application, 0, runStart - 600_000L)
                    if (recent in setOf(PreviewIncident.CRASH, PreviewIncident.NATIVE_CRASH, PreviewIncident.ANR)) {
                        incident = PreviewIncident.UNKNOWN
                        suspended = true
                    }
                }
            } catch (_: Exception) {
                incident = PreviewIncident.UNKNOWN
                suspended = true
            }
            refreshTrail()
            initialized = true
            publish()
            save()
        }
    }

    private fun exitReason(context: Context, pid: Int, since: Long): PreviewIncident {
        if (Build.VERSION.SDK_INT < 30) return PreviewIncident.UNKNOWN
        return try {
            val records = context.getSystemService(ActivityManager::class.java)
                .getHistoricalProcessExitReasons(context.packageName, 0, 8)
                .filter { it.processName == context.packageName && it.timestamp >= since &&
                    it.timestamp <= System.currentTimeMillis() && (pid == 0 || it.pid == pid) }
            if (records.size != 1) return PreviewIncident.UNKNOWN
            when (records.single().reason) {
                ApplicationExitInfo.REASON_CRASH -> PreviewIncident.CRASH
                ApplicationExitInfo.REASON_CRASH_NATIVE -> PreviewIncident.NATIVE_CRASH
                ApplicationExitInfo.REASON_ANR -> PreviewIncident.ANR
                ApplicationExitInfo.REASON_LOW_MEMORY -> PreviewIncident.LOW_MEMORY
                ApplicationExitInfo.REASON_SIGNALED -> PreviewIncident.SIGNALED
                ApplicationExitInfo.REASON_USER_REQUESTED, ApplicationExitInfo.REASON_USER_STOPPED -> PreviewIncident.USER_STOP
                ApplicationExitInfo.REASON_PACKAGE_UPDATED -> PreviewIncident.UPDATE
                else -> PreviewIncident.UNKNOWN
            }
        } catch (_: Exception) { PreviewIncident.UNKNOWN }
    }

    private fun event(kind: String, elapsed: Long) {
        val next = JSONArray()
        for (i in (events.length() - 62).coerceAtLeast(0) until events.length()) next.put(events.getJSONObject(i))
        next.put(JSONObject().put("kind", kind).put("ms", elapsed.coerceIn(0, 600_000)))
        events = next
        refreshTrail()
    }

    private fun refreshTrail() {
        val allowed = PreviewIncident.entries.map { it.name }.toSet() + PreviewPhase.entries.map { it.name } + setOf("ARMED", "INTERRUPTED", "RELEASED")
        trail = (0 until events.length()).mapNotNull { index ->
            val item = events.optJSONObject(index) ?: return@mapNotNull null
            val kind = item.optString("kind")
            if (kind !in allowed) null else kind to item.optLong("ms", 0).coerceIn(0, 600_000)
        }.takeLast(20)
    }

    private fun publish(retry: Boolean = false) {
        mutableState.value = PreviewProtection(initialized, suspended, incident, retry)
    }

    private fun save(): Boolean {
        if (!::file.isInitialized) return false
        var stream: java.io.FileOutputStream? = null
        return try {
            val data = JSONObject().put("schema", 1).put("start", runStart).put("pid", runPid)
                .put("version", runVersion).put("armed", armed).put("suspended", suspended)
                .put("incident", incident.name).put("events", events).toString().toByteArray(Charsets.UTF_8)
            if (data.size > 65_536) return false
            stream = file.startWrite()
            stream.write(data)
            file.finishWrite(stream)
            true
        } catch (_: Exception) {
            stream?.let { file.failWrite(it) }
            false
        }
    }

    /** A lease must be durable before constructing a WebView. Timeout fails closed. */
    suspend fun arm(): Long? {
        val result = CompletableDeferred<Long?>()
        writer.execute {
            if (!initialized || suspended && !state.value.retry || activeLease != 0L || result.isCancelled) {
                result.complete(null)
            } else {
                val lease = ++nextLease
                activeLease = lease
                startedAt = SystemClock.elapsedRealtime()
                healthy = false
                lastPhase = null
                everMoving = false
                armed = true
                event("ARMED", 0)
                if (save() && !result.isCancelled) {
                    publish(retry = state.value.retry)
                    if (!result.complete(lease)) release(lease)
                } else {
                    armed = false
                    activeLease = 0
                    save()
                    result.complete(null)
                }
            }
        }
        val lease = withTimeoutOrNull(250L) { result.await() }
        if (lease == null) result.cancel()
        return lease
    }

    /** Record phase changes only. Callers cannot supply provider text or identifiers. */
    fun phase(lease: Long, phase: PreviewPhase) {
        writer.execute {
            if (lease != activeLease || lastPhase == phase) return@execute
            if (everMoving && phase in setOf(PreviewPhase.WRAPPER_ACK, PreviewPhase.PROVIDER_READY,
                    PreviewPhase.CUED, PreviewPhase.PLAY_SENT, PreviewPhase.CLOCK_MOVING) &&
                lastPhase != PreviewPhase.BUFFERING && lastPhase != PreviewPhase.PAUSED) return@execute
            if (phase == PreviewPhase.CLOCK_MOVING) everMoving = true
            lastPhase = phase
            event(phase.name, SystemClock.elapsedRealtime() - startedAt)
            save()
        }
    }

    fun progress(lease: Long, stable: Boolean) {
        writer.execute {
            if (lease != activeLease) return@execute
            if (stable && SystemClock.elapsedRealtime() - startedAt >= 10_000L) healthy = true
        }
    }

    fun release(lease: Long, failure: PreviewIncident? = null) {
        writer.execute {
            if (lease != activeLease) return@execute
            val elapsed = SystemClock.elapsedRealtime() - startedAt
            if (failure != null) {
                incident = failure
                suspended = suspended || failure == PreviewIncident.RENDERER_GONE
            } else if (healthy) {
                suspended = false
                incident = PreviewIncident.NONE
            }
            event(if (failure == null) "RELEASED" else failure.name, elapsed)
            armed = false
            activeLease = 0
            save()
            publish()
        }
    }

    fun tryOnce() {
        writer.execute {
            if (initialized && suspended) publish(retry = true)
        }
    }

    fun keepOff() {
        writer.execute {
            suspended = true
            publish()
            save()
        }
    }

    fun clearHistory() {
        writer.execute {
            events = JSONArray()
            refreshTrail()
            if (!suspended) incident = PreviewIncident.NONE
            save()
            publish()
        }
    }

    fun report(): String {
        val s = state.value
        return "Preview protection: ${if (!s.ready) "checking" else if (s.suspended) "poster only" else "available"}\n" +
            "Previous incident: ${s.incident.name}\n" +
            "Previous build: ${previousVersion ?: "unknown"}\n" +
            "Recent preview transitions: ${trail.joinToString(" → ") { "${it.second}ms:${it.first}" }.ifEmpty { "none observed" }}\n" +
            "Cause: ${if (s.incident == PreviewIncident.NONE) "no incident observed" else "see incident classification; timing does not establish cause"}\n" +
            "Next check: copy this report after a problem; use Trailers settings to try once.\n"
    }
}
