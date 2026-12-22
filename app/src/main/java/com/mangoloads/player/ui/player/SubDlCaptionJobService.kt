package com.mangoloads.player.ui.player

import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import com.mangoloads.player.ui.library.RestoredSubtitleSelection
import java.io.IOException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/** Android owns connectivity and battery constraints; no token or media identity enters JobInfo. */
internal object SubDlCaptionJobs {
    private const val ID = 0x42534401

    fun request(context: Context, earliestMs: Long = 0L): Boolean {
        val app = context.applicationContext
        val scheduler = app.getSystemService(JobScheduler::class.java) ?: return false
        return try {
            if (earliestMs <= 0L && scheduler.getPendingJob(ID) != null) return true
            scheduler.schedule(specification(app, earliestMs = earliestMs)) == JobScheduler.RESULT_SUCCESS
        } catch (_: SecurityException) {
            false
        } catch (_: IllegalStateException) {
            false
        }
    }

    fun specification(app: Context, jobId: Int = ID, earliestMs: Long = 0L): JobInfo =
        JobInfo.Builder(jobId, ComponentName(app, SubDlCaptionJobService::class.java))
            .apply { if (earliestMs > 0) setMinimumLatency(earliestMs) }
            .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
            .setRequiresBatteryNotLow(true)
            .setBackoffCriteria(30_000L, JobInfo.BACKOFF_POLICY_EXPONENTIAL)
            .build()

    suspend fun resumeIfQueued(context: Context) {
        if (SubDlConsent(context).authorized() == null) return
        val stamp = System.currentTimeMillis().coerceAtLeast(0L)
        val earliestLatency = AndroidSubtitleQueueStore.transact(context, stamp) { ledger ->
            val pending = ledger.rows.filterNot { it.cancelled }
            val nextDelay = when {
                pending.isEmpty() -> null
                pending.any { it.delay == null || it.delay.isDue(stamp) } -> 0L
                else -> pending.mapNotNull { row ->
                    row.delay?.let { delay ->
                        val elapsed = (stamp - delay.recordedAtMs).coerceAtLeast(0L)
                        (delay.durationMs - elapsed).coerceAtLeast(60_000L)
                    }
                }.minOrNull()
            }
            ledger to nextDelay
        }
        if (earliestLatency != null) request(context, earliestMs = earliestLatency)
    }

    fun cancel(context: Context) {
        context.applicationContext.getSystemService(JobScheduler::class.java)?.cancel(ID)
        priority = null
    }

    // Opaque in-process owners only; no title, path or playback history is stored.
    private val playing = HashSet<Any>()

    fun playback(owner: Any, active: Boolean) {
        synchronized(playing) {
            if (active) playing.add(owner) else playing.remove(owner)
        }
    }

    fun playbackBusy(): Boolean = synchronized(playing) { playing.isNotEmpty() }

    @Volatile
    private var priority: SubtitleLedgerToken? = null

    fun prefer(key: SubtitleQueueKey) { priority = SubtitleLedgerToken.derive(key) }
    fun currentPriority(): SubtitleLedgerToken? = priority
}

internal class SubDlCaptionJobService : JobService() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var active: Job? = null
    private var invocation = 0L

    override fun onStartJob(params: JobParameters): Boolean {
        if (active != null) return false
        val own = ++invocation
        active = scope.launch(start = CoroutineStart.LAZY) {
            val retry = try {
                runOne(params)
            } catch (_: IOException) {
                false // Corrupt or unreadable private state does not schedule an error loop.
            } catch (_: SecurityException) {
                false
            } catch (_: RuntimeException) {
                false
            }
            if (invocation == own) {
                active = null
                jobFinished(params, retry)
            }
        }
        active?.start()
        return true
    }

    override fun onStopJob(params: JobParameters): Boolean {
        invocation++
        active?.cancel()
        active = null
        return true
    }

    override fun onDestroy() {
        invocation++
        scope.cancel()
        super.onDestroy()
    }

    private suspend fun scheduleNextDueOrRetry(app: Context, nowMs: Long): Boolean {
        val latency = AndroidSubtitleQueueStore.transact(app, nowMs) { state ->
            val pending = state.rows.filterNot { it.cancelled }
            val next = when {
                pending.isEmpty() -> null
                pending.any { it.delay == null || it.delay.isDue(nowMs) } -> 0L
                else -> pending.mapNotNull { row ->
                    row.delay?.let { delay ->
                        val elapsed = (nowMs - delay.recordedAtMs).coerceAtLeast(0L)
                        (delay.durationMs - elapsed).coerceAtLeast(60_000L)
                    }
                }.minOrNull()
            }
            state to next
        }
        return when {
            latency == null -> false
            latency > 0L -> {
                SubDlCaptionJobs.request(app, earliestMs = latency)
                false
            }
            else -> true
        }
    }

    private suspend fun runOne(params: JobParameters): Boolean {
        val app = applicationContext
        val consent = SubDlConsent(app)
        val authority = consent.authorized() ?: return false
        val network = params.network ?: return true
        val connection = SubDlConnectivity(app)
        if (SubDlCaptionJobs.playbackBusy() || !connection.allowed(network)) return true
        val stamp = System.currentTimeMillis().coerceAtLeast(0L)
        val pending = AndroidSubtitleQueueStore.transact(app, stamp) { it to it.rows.filterNot { row -> row.cancelled } }
        if (pending.isEmpty()) return false
        val scope = RestoredSubtitleSelection.choose(app, pending, SubDlCaptionJobs.currentPriority(), stamp)
            ?: return scheduleNextDueOrRetry(app, stamp)
        val facts = scope.trackFacts()
        if (!facts.complete) return false
        val knownEnglish = facts.subtitles.any { it.startsWith("English") && " · Forced" !in it }
        val runtime = AndroidSubtitleQueueRuntime(app)
        return when (runtime.processSubDl(
            scope.key,
            currentScope = scope::verify,
            authorizedAndOnline = {
                !SubDlCaptionJobs.playbackBusy() && consent.isCurrent(authority.generation) && connection.allowed(network)
            },
            credential = authority.key,
            provider = connection.provider(network),
            runtimeMs = facts.videoDurationMs,
            frameRate = facts.declaredFrameRate,
            hasUsableLocalEnglish = knownEnglish,
            knownLocalDigests = facts.knownEnglishDigests,
            markCredentialsRejected = { consent.markRejected(authority.generation) },
        )) {
            SubtitleQueueRunResult.NEEDS_AUTHORIZATION, SubtitleQueueRunResult.STALE_SCOPE -> false
            SubtitleQueueRunResult.READY, SubtitleQueueRunResult.NO_MATCH -> {
                if (!consent.isCurrent(authority.generation)) return false
                scheduleNextDueOrRetry(app, System.currentTimeMillis().coerceAtLeast(0L))
            }
            SubtitleQueueRunResult.DEFERRED, SubtitleQueueRunResult.BUSY, SubtitleQueueRunResult.NOT_READY ->
                scheduleNextDueOrRetry(app, System.currentTimeMillis().coerceAtLeast(0L))
        }
    }
}
