package com.mangoloads.player.ui.privacy


/** Only fixed categories and bounded counts can enter the copied report. */
internal enum class DiagnosticStage {
    RESTORING, SETUP, RECONNECT, RETRY, CATALOGUE, SEARCH_COMMITTED, STALE_CALLBACK,
    PREVIEW_ELIGIBLE, PREVIEW_DENIED, PREVIEW_FIRST_FRAME, PREVIEW_BUFFERING, PREVIEW_RELEASED
}

internal data class DiagnosticEvent(val stage: DiagnosticStage, val elapsedMs: Long, val counts: List<Int>)

internal class BoundedDiagnosticTimeline(private val capacity: Int = 48) {
    private val events = ArrayDeque<DiagnosticEvent>()
    init { require(capacity > 0) }

    @Synchronized fun record(stage: DiagnosticStage, elapsedMs: Long, counts: List<Int> = emptyList()) {
        if (events.size == capacity) events.removeFirst()
        events.addLast(DiagnosticEvent(stage, elapsedMs.coerceIn(0L, 86_400_000L), counts.take(3).map { it.coerceIn(0, 1_000_000) }))
    }

    @Synchronized fun snapshot(): List<DiagnosticEvent> = events.toList()
}

internal object DiagnosticTimeline {
    private val start = System.nanoTime() / 1_000_000L
    private val timeline = BoundedDiagnosticTimeline()
    fun record(stage: DiagnosticStage, vararg counts: Int) =
        timeline.record(stage, System.nanoTime() / 1_000_000L - start, counts.toList())
    fun report(): String = buildString {
        appendLine("Current run milestones:")
        timeline.snapshot().forEach { event ->
            appendLine("  ${event.elapsedMs}ms ${event.stage.name} ${event.counts.joinToString("/")}")
        }
    }
}
