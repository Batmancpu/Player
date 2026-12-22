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
import java.util.concurrent.atomic.AtomicLong

internal enum class PreviewIncident {
    NONE, UNKNOWN, CRASH, NATIVE_CRASH, ANR, LOW_MEMORY, SIGNALED, USER_STOP, UPDATE, RENDERER_GONE, RENDERER_RECLAIMED, PROVIDER_REJECTED, TIMEOUT
}

internal data class PreviewExitRecord(
    val mainProcess: Boolean,
    val pid: Int,
    val timestampMs: Long,
    val incident: PreviewIncident,
)

private data class ExitMeasurements(val status: Int, val importance: Int, val pssKb: Long?, val rssKb: Long?) {
    fun json() = JSONObject().put("status", status).put("importance", importance)
        .put("pss", pssKb ?: 0).put("rss", rssKb ?: 0)
}

private fun exitMeasurements(status: Int, importance: Int, pss: Long, rss: Long) = ExitMeasurements(
    status.coerceIn(0, 255), importance.coerceIn(0, 1000),
    pss.takeIf { it in 1..1_099_511_627_776L }, rss.takeIf { it in 1..1_099_511_627_776L },
)

/** A unique process exit inside the actual recorded wall-clock window only. */
internal fun classifyPreviewExit(records: List<PreviewExitRecord>, pid: Int, since: Long, now: Long): PreviewIncident {
    if (since <= 0L || now < since || pid < 0) return PreviewIncident.UNKNOWN
    val matches = records.filter {
        it.mainProcess && it.timestampMs in since..now && (pid == 0 || it.pid == pid)
    }
    return matches.singleOrNull()?.incident ?: PreviewIncident.UNKNOWN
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
    private val traceReader = Executors.newSingleThreadExecutor { task -> Thread(task, "exit-trace-reader").apply { isDaemon = true } }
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
    @Volatile private var previousTrail: List<Pair<String, Long>> = emptyList()
    @Volatile private var nativeExit: NativeExitSummary? = null
    @Volatile private var exitMetrics: ExitMeasurements? = null
    private var incidentEvents = JSONArray()
    private var incidentAt = 0L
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
                if (old != null && old.optInt("schema") in 1..2) {
                    val schema = old.optInt("schema")
                    incident = runCatching { PreviewIncident.valueOf(old.optString("incident")) }.getOrDefault(PreviewIncident.UNKNOWN)
                    suspended = old.optBoolean("suspended")
                    val now = System.currentTimeMillis()
                    if (schema == 2) {
                        incidentAt = old.optLong("incidentAt", 0)
                        if (now - incidentAt in 0..604_800_000L) {
                            previousVersion = old.optInt("incidentVersion").takeIf { it > 0 }
                            incidentEvents = safeEvents(old.optJSONArray("incidentEvents") ?: JSONArray())
                            nativeExit = storedNativeExitSummary(old.optJSONObject("nativeExit"))
                            old.optJSONObject("exitMetrics")?.let {
                                exitMetrics = exitMeasurements(it.optInt("status"), it.optInt("importance"),
                                    it.optLong("pss"), it.optLong("rss"))
                            }
                        } else {
                            incident = PreviewIncident.NONE
                            incidentAt = 0L
                            suspended = false
                        }
                    } else if (incident != PreviewIncident.NONE) {
                        // Keep legacy incident classification, but do not invent its build.
                        incidentAt = now
                    }
                    val age = now - old.optLong("start")
                    val sameWindow = age in 0..604_800_000L
                    if (sameWindow && old.optInt("pid") > 0) {
                        val observed = exitReason(application, old.optInt("pid"), old.optLong("start"))
                        val interrupted = old.optBoolean("armed")
                        if (interrupted || observed in setOf(PreviewIncident.CRASH, PreviewIncident.NATIVE_CRASH,
                                PreviewIncident.ANR, PreviewIncident.LOW_MEMORY, PreviewIncident.SIGNALED)) {
                            incident = observed
                            if (observed == PreviewIncident.UNKNOWN) exitMetrics = null
                            if (observed != PreviewIncident.NATIVE_CRASH) nativeExit = null
                            // A general app exit is not proof that a preview was involved.
                            if (interrupted) {
                                suspended = suspended || observed !in setOf(PreviewIncident.USER_STOP, PreviewIncident.UPDATE)
                                incidentEvents = latestAttempt(old.optJSONArray("events") ?: JSONArray())
                                incidentEvents.put(JSONObject().put("kind", "INTERRUPTED").put("ms", -1))
                            } else incidentEvents = JSONArray()
                            // Same-version exits are valid and must survive another clean restart.
                            previousVersion = old.optInt("version").takeIf { it > 0 }
                            incidentAt = now
                        }
                    }
                    // Legacy unarmed incidents do not attest which version crashed.
                    events = JSONArray()
                } else if (Build.VERSION.SDK_INT >= 30) {
                    // An unattributed recent abnormal exit on upgrade gets one cautious session.
                    val recent = exitReason(application, 0, runStart - 600_000L)
                    if (recent in setOf(PreviewIncident.CRASH, PreviewIncident.NATIVE_CRASH, PreviewIncident.ANR)) {
                        incident = PreviewIncident.UNKNOWN
                        incidentAt = System.currentTimeMillis()
                        suspended = true
                    }
                }
            } catch (_: Exception) {
                incident = PreviewIncident.UNKNOWN
                incidentAt = System.currentTimeMillis()
                suspended = true
            }
            previousTrail = sanitizedTrail(incidentEvents)
            refreshTrail()
            initialized = true
            publish()
            save()
        }
    }

    private fun exitReason(context: Context, pid: Int, since: Long): PreviewIncident {
        if (Build.VERSION.SDK_INT < 30) return PreviewIncident.UNKNOWN
        return try {
            val exits = context.getSystemService(ActivityManager::class.java)
                .getHistoricalProcessExitReasons(context.packageName, 0, 8)
            val records = exits.map {
                    val kind = when (it.reason) {
                        ApplicationExitInfo.REASON_CRASH -> PreviewIncident.CRASH
                        ApplicationExitInfo.REASON_CRASH_NATIVE -> PreviewIncident.NATIVE_CRASH
                        ApplicationExitInfo.REASON_ANR -> PreviewIncident.ANR
                        ApplicationExitInfo.REASON_LOW_MEMORY -> PreviewIncident.LOW_MEMORY
                        ApplicationExitInfo.REASON_SIGNALED -> PreviewIncident.SIGNALED
                        ApplicationExitInfo.REASON_USER_REQUESTED, ApplicationExitInfo.REASON_USER_STOPPED -> PreviewIncident.USER_STOP
                        ApplicationExitInfo.REASON_PACKAGE_UPDATED -> PreviewIncident.UPDATE
                        else -> PreviewIncident.UNKNOWN
                    }
                    PreviewExitRecord(it.processName == context.packageName, it.pid, it.timestamp, kind)
                }
            val now = System.currentTimeMillis()
            val result = classifyPreviewExit(records, pid, since, now)
            if (pid > 0) {
                exits.singleOrNull { it.processName == context.packageName && it.pid == pid && it.timestamp in since..now }
                    ?.let { exitMetrics = exitMeasurements(it.status, it.importance, it.pss, it.rss) }
            }
            if (pid > 0 && result == PreviewIncident.NATIVE_CRASH && Build.VERSION.SDK_INT >= 31) {
                val matched = exits.singleOrNull { it.processName == context.packageName &&
                    it.pid == pid && it.timestamp in since..now }
                if (matched != null) {
                    val task = traceReader.submit<NativeExitSummary?> {
                        matched.traceInputStream?.use(::parseNativeExitSummary)
                    }
                    nativeExit = try { task.get(400, java.util.concurrent.TimeUnit.MILLISECONDS) }
                    catch (_: Exception) { task.cancel(true); null }
                }
            }
            result
        } catch (_: Exception) { PreviewIncident.UNKNOWN }
    }

    private fun event(kind: String, elapsed: Long) {
        val next = JSONArray()
        for (i in (events.length() - 62).coerceAtLeast(0) until events.length()) next.put(events.getJSONObject(i))
        next.put(JSONObject().put("kind", kind).put("ms", elapsed.coerceIn(0, 600_000)))
        events = next
        refreshTrail()
    }

    private fun latestAttempt(all: JSONArray): JSONArray {
        val first = (all.length() - 1 downTo 0).firstOrNull {
            all.optJSONObject(it)?.optString("kind") == "ARMED"
        } ?: all.length()
        return safeEvents(JSONArray().apply {
            for (index in first until all.length()) all.optJSONObject(index)?.let { put(it) }
        })
    }

    private fun sanitizedTrail(source: JSONArray): List<Pair<String, Long>> {
        val allowed = PreviewIncident.entries.map { it.name }.toSet() + PreviewPhase.entries.map { it.name } + setOf("ARMED", "INTERRUPTED", "RELEASED")
        return (0 until source.length()).mapNotNull { index ->
            val item = source.optJSONObject(index) ?: return@mapNotNull null
            val kind = item.optString("kind")
            if (kind !in allowed) null else kind to
                if (kind == "INTERRUPTED") -1L else item.optLong("ms", 0).coerceIn(0, 600_000)
        }.takeLast(20)
    }

    private fun safeEvents(source: JSONArray): JSONArray = JSONArray().apply {
        for ((kind, elapsed) in sanitizedTrail(source)) {
            put(JSONObject().put("kind", kind).put("ms", elapsed))
        }
    }

    private fun refreshTrail() {
        trail = sanitizedTrail(events)
    }

    private fun publish(retry: Boolean = false) {
        mutableState.value = PreviewProtection(initialized, suspended, incident, retry)
    }

    private fun save(): Boolean {
        if (!::file.isInitialized) return false
        var stream: java.io.FileOutputStream? = null
        return try {
            val data = JSONObject().put("schema", 2).put("start", runStart).put("pid", runPid)
                .put("version", runVersion).put("armed", armed).put("suspended", suspended)
                .put("incident", incident.name).put("events", events)
                .put("incidentVersion", previousVersion ?: 0).put("incidentAt", incidentAt)
                .put("incidentEvents", incidentEvents).put("nativeExit", nativeExit?.toStoredJson())
                .put("exitMetrics", exitMetrics?.json())
                .toString().toByteArray(Charsets.UTF_8)
            if (data.size > 65_536) return false
            stream = file.startWrite()
            stream.write(data)
            stream.fd.sync()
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
        val requestedLease = AtomicLong(0L)
        writer.execute {
            if (!initialized || suspended && !state.value.retry || activeLease != 0L || result.isCancelled) {
                result.complete(null)
            } else {
                val lease = ++nextLease
                activeLease = lease
                requestedLease.set(lease)
                events = JSONArray()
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
        var claimed = false
        try {
            val lease = withTimeoutOrNull(250L) { result.await() }
            claimed = lease != null
            return lease
        } finally {
            if (!claimed) {
                result.cancel()
                // The deferred may already have completed when prompt cancellation
                // wins the handoff. Serialize rollback against that exact lease.
                writer.execute {
                    val lease = requestedLease.get()
                    if (lease != 0L && activeLease == lease) {
                        armed = false
                        activeLease = 0L
                        event("RELEASED", SystemClock.elapsedRealtime() - startedAt)
                        save()
                        publish()
                    }
                }
            }
        }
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
            }
            event(if (failure == null) "RELEASED" else failure.name, elapsed)
            if (failure != null) {
                previousVersion = runVersion
                nativeExit = null
                exitMetrics = null
                incidentAt = System.currentTimeMillis()
                incidentEvents = latestAttempt(events)
                previousTrail = sanitizedTrail(incidentEvents)
            }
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
            incidentEvents = JSONArray()
            previousTrail = emptyList()
            previousVersion = null
            nativeExit = null
            exitMetrics = null
            incidentAt = 0L
            refreshTrail()
            incident = PreviewIncident.NONE
            suspended = false
            save()
            publish()
        }
    }

    fun report(): String {
        val s = state.value
        return "Preview protection: ${if (!s.ready) "checking" else if (s.suspended) "poster only" else "available"}\n" +
            "Previous incident: ${s.incident.name}\n" +
            "Previous build: ${previousVersion ?: "unknown"}\n" +
            "Matched exit metrics: ${exitMetrics?.let { "status=${it.status}, importance=${it.importance}, sampled PSS/RSS kB=${it.pssKb ?: "unknown"}/${it.rssKb ?: "unknown"}" } ?: "unavailable"}\n" +
            "Native exit: ${nativeExit?.let { summary ->
                "signal=${summary.signal ?: "unknown"}; " + summary.frames.joinToString { frame ->
                    "${frame.module} build=${frame.buildId} rel_pc=0x${frame.relativePc.toString(16)}"
                }
            } ?: "unavailable or unmatched"}\n" +
            "Previous incident transitions: ${previousTrail.joinToString(" → ") { if (it.second < 0L) "unknown elapsed:${it.first}" else "${it.second}ms:${it.first}" }.ifEmpty { "none observed" }}\n" +
            "Current attempt transitions: ${trail.joinToString(" → ") { "${it.second}ms:${it.first}" }.ifEmpty { "none observed" }}\n" +
            "Cause: ${if (s.incident == PreviewIncident.NONE) "no incident observed" else "see incident classification; timing does not establish cause"}\n" +
            "Next check: copy this report after a problem; automatic embedded online playback is disabled.\n"
    }
}
