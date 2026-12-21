package com.mangoloads.player.diagnostics

import android.os.Trace
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger

/** Fixed names only. Never include media identities, paths or provider values. */
internal enum class QualityTracePoint(val section: String) {
    RATINGS_IMPORT("Player ratings import"),
    RATINGS_QUERY("Player ratings query"),
    SEARCH("Player catalogue search"),
    SEEK_ACCEPT("Player seek acceptance"),
    FIRST_FRAME("Player attach to first frame"),
}

internal class QualityTraceSpan(point: QualityTracePoint) {
    private val name = point.section
    private val cookie = nextCookie.incrementAndGet()
    private val active = AtomicBoolean(runCatching { Trace.isEnabled() }.getOrDefault(false))
    init { if (active.get()) Trace.beginAsyncSection(name, cookie) }
    fun end() {
        if (active.compareAndSet(true, false)) Trace.endAsyncSection(name, cookie)
    }
    private companion object { val nextCookie = AtomicInteger() }
}

internal inline fun <T> qualityTrace(point: QualityTracePoint, block: () -> T): T {
    val span = QualityTraceSpan(point)
    return try { block() } finally { span.end() }
}
