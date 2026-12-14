package com.mangoloads.player.ui.player

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.IOException
import java.security.MessageDigest
import java.util.UUID

/** Never pass these locally scoped fingerprints to a provider. */
internal data class SubtitleLedgerToken(val revision: String, val binding: String) {
    init {
        require(revision.matches(SHA256) && binding.matches(SHA256))
    }

    companion object {
        private val SHA256 = Regex("[0-9a-f]{64}")

        fun derive(key: SubtitleQueueKey): SubtitleLedgerToken {
            val digest = MessageDigest.getInstance("SHA-256")
            digest.update("brrPlayer generated caption queue v1".encodeToByteArray())
            digest.update(key.edition.bytes())
            digest.update(key.identity.key.encodeToByteArray())
            return SubtitleLedgerToken(key.edition.cacheBindingToken(), digest.digest().joinToString("") { "%02x".format(it) })
        }
    }
}

internal data class SubtitleLedgerRow(
    val token: SubtitleLedgerToken,
    val noticedAtMs: Long,
    val delay: SubtitleQueueDelay? = null,
    val failures: Int = 0,
    val cancelled: Boolean = false,
) {
    init { require(noticedAtMs >= 0 && failures in 0..255) }

    /** Reconstruct work only after verifying the current selected tree and matching the whole token. */
    fun restoreFor(current: SubtitleQueueKey): SubtitleQueueWork? =
        if (!cancelled && token == SubtitleLedgerToken.derive(current)) {
            SubtitleQueueWork(current, noticedAtMs, delay, failures)
        } else null
}

internal data class SubtitleLedgerLease(val token: SubtitleLedgerToken, val id: UUID)

internal data class SubtitleDurableLedger(
    val rows: List<SubtitleLedgerRow> = emptyList(),
    val rates: List<SubtitleProviderRate> = emptyList(),
    val lease: SubtitleLedgerLease? = null,
    val subDlQuota: SubDlRequestQuota = SubDlRequestQuota(),
) {
    init {
        require(rows.size <= MAX_ROWS && rows.distinctBy { it.token.revision }.size == rows.size)
        require(rates.size <= MAX_RATES && rates.distinctBy { it.source to it.operation }.size == rates.size)
        require(lease == null || rows.any { it.token == lease.token && !it.cancelled })
    }

    fun enqueue(key: SubtitleQueueKey, nowMs: Long, explicitRetry: Boolean = false): SubtitleDurableLedger {
        val token = SubtitleLedgerToken.derive(key)
        val old = rows.firstOrNull { it.token.revision == token.revision }
        if (old?.token == token && (!old.cancelled || !explicitRetry)) return this
        if (old == null && rows.size == MAX_ROWS) return this
        val updated = rows.filterNot { it.token.revision == token.revision } + SubtitleLedgerRow(token, nowMs)
        return copy(rows = updated, lease = lease?.takeUnless { it.token.revision == token.revision })
    }

    /** The caller runs the queue eligibility checks first and must commit this state before starting I/O. */
    fun claim(work: SubtitleQueueWork, nowMs: Long, id: UUID): SubtitleDurableLedger? {
        if (lease != null) return null
        val token = SubtitleLedgerToken.derive(work.key)
        val current = rows.singleOrNull { it.token == token } ?: return null
        if (current.restoreFor(work.key) != work || current.noticedAtMs > nowMs ||
            current.delay?.isDue(nowMs) == false
        ) return null
        return copy(lease = SubtitleLedgerLease(token, id))
    }

    /** Commit this reservation under the active lease before opening a provider connection. */
    fun reserveSubDl(
        claim: SubtitleLedgerLease, operation: SubtitleOperation, nowMs: Long,
    ): Pair<SubtitleDurableLedger, SubDlReservation> {
        if (lease != claim) return this to SubDlReservation.StaleLease
        if (nowMs < 0L) return this to SubDlReservation.ClockUntrusted
        val cooldown = rates.firstOrNull { it.source == SubtitleSource.SUB_DL && it.operation == operation }?.allowedAfter
        if (cooldown != null && !cooldown.isDue(nowMs)) return this to SubDlReservation.Wait(cooldown)
        val decision = subDlQuota.reserve(operation, nowMs)
        val next = if (decision is SubDlReservation.Reserved) copy(subDlQuota = decision.quota) else this
        return next to decision
    }

    /** A real provider delay is account-wide; it outlives any individual edition lease or key change. */
    fun recordSubDlCooldown(operation: SubtitleOperation, received: SubtitleQueueDelay): SubtitleDurableLedger {
        val prior = rates.firstOrNull { it.source == SubtitleSource.SUB_DL && it.operation == operation }
        val effective = effectiveSubtitleProviderDelay(prior?.allowedAfter, received)
        if (prior?.allowedAfter == effective) return this
        return copy(rates = rates.filterNot { it.source == SubtitleSource.SUB_DL && it.operation == operation } +
            SubtitleProviderRate(SubtitleSource.SUB_DL, operation, effective))
    }

    fun cancel(key: SubtitleQueueKey): SubtitleDurableLedger {
        val token = SubtitleLedgerToken.derive(key)
        return copy(rows = rows.map { if (it.token == token) it.copy(cancelled = true) else it },
            lease = lease?.takeUnless { it.token == token })
    }

    /** Only the current claim can settle work; a cancelled or superseded result is discarded. */
    fun settle(claim: SubtitleLedgerLease, retry: SubtitleQueueDelay?, failures: Int = 0): SubtitleDurableLedger? {
        if (lease != claim) return null
        return copy(rows = if (retry == null) rows.filterNot { it.token == claim.token } else
            rows.map { if (it.token == claim.token) it.copy(delay = retry, failures = failures) else it },
            lease = null)
    }

    /** Only call once after process recreation, not while a live worker might own the claim. */
    fun recoverInterrupted(nowMs: Long): SubtitleDurableLedger {
        val held = lease ?: return this
        val row = rows.single { it.token == held.token }
        val recovery = SubtitleQueueDelay(nowMs, 30_000)
        val prior = row.delay
        // Do not discard an existing longer server delay during restart.
        val keep = if (prior != null && !prior.isDue(nowMs + 30_000L.coerceAtMost(Long.MAX_VALUE - nowMs))) prior else recovery
        return requireNotNull(settle(held, keep, row.failures))
    }

    companion object {
        const val MAX_ROWS = 128
        const val MAX_RATES = 4
    }
}

/** Bounded versioned local state. Caller supplies all-or-nothing, non-exported file I/O. */
internal object SubtitleDurableLedgerCodec {
    private const val MAGIC_V1 = 0x42535131 // BSQ1
    private const val MAGIC_V2 = 0x42535132 // BSQ2
    const val MAX_BYTES = 24 * 1024

    fun encode(snapshot: SubtitleDurableLedger): ByteArray {
        val bytes = ByteArrayOutputStream()
        DataOutputStream(bytes).use { out ->
            out.writeInt(MAGIC_V2)
            out.writeShort(snapshot.rows.size)
            snapshot.rows.forEach { row ->
                out.token(row.token)
                out.writeLong(row.noticedAtMs)
                out.writeBoolean(row.cancelled)
                out.writeByte(row.failures)
                out.writeBoolean(row.delay != null)
                row.delay?.let { out.delay(it) }
            }
            out.writeByte(snapshot.rates.size)
            snapshot.rates.forEach { rate ->
                out.writeByte(when (rate.source) { SubtitleSource.OPEN_SUBTITLES -> 1; SubtitleSource.SUB_DL -> 2 })
                out.writeByte(when (rate.operation) { SubtitleOperation.SEARCH -> 1; SubtitleOperation.DOWNLOAD -> 2 })
                out.delay(rate.allowedAfter)
            }
            out.writeBoolean(snapshot.lease != null)
            snapshot.lease?.let {
                out.token(it.token)
                out.writeLong(it.id.mostSignificantBits)
                out.writeLong(it.id.leastSignificantBits)
            }
            out.history(snapshot.subDlQuota.searches)
            out.history(snapshot.subDlQuota.downloads)
        }
        return bytes.toByteArray().also { check(it.size <= MAX_BYTES) }
    }

    fun decode(bytes: ByteArray): SubtitleDurableLedger {
        if (bytes.size !in 8..MAX_BYTES) throw IOException("Invalid subtitle queue size")
        try {
            return DataInputStream(ByteArrayInputStream(bytes)).use { input ->
                val version = input.readInt()
                if (version != MAGIC_V1 && version != MAGIC_V2) throw IOException("Unsupported subtitle queue")
                val count = input.readUnsignedShort()
                if (count > SubtitleDurableLedger.MAX_ROWS) throw IOException("Too many caption queue rows")
                val rows = List(count) {
                    val token = input.token()
                    val timestamp = input.readLong()
                    val cancelled = input.flag()
                    val failures = input.readUnsignedByte()
                    SubtitleLedgerRow(token, timestamp, if (input.flag()) input.delay() else null, failures, cancelled)
                }
                val rateCount = input.readUnsignedByte()
                if (rateCount > SubtitleDurableLedger.MAX_RATES) throw IOException("Too many provider cooldowns")
                val rates = List(rateCount) {
                    val source = when (input.readUnsignedByte()) {
                        1 -> SubtitleSource.OPEN_SUBTITLES
                        2 -> SubtitleSource.SUB_DL
                        else -> throw IOException("Invalid caption provider")
                    }
                    val operation = when (input.readUnsignedByte()) {
                        1 -> SubtitleOperation.SEARCH
                        2 -> SubtitleOperation.DOWNLOAD
                        else -> throw IOException("Invalid caption operation")
                    }
                    SubtitleProviderRate(source, operation, input.delay())
                }
                val lease = if (input.flag()) SubtitleLedgerLease(input.token(), UUID(input.readLong(), input.readLong())) else null
                val quota = if (version == MAGIC_V2) {
                    SubDlRequestQuota(input.history(SubDlRequestQuota.SEARCH_CAP), input.history(SubDlRequestQuota.DOWNLOAD_CAP))
                } else SubDlRequestQuota()
                if (input.read() != -1) throw IOException("Unexpected caption queue data")
                SubtitleDurableLedger(rows, rates, lease, quota)
            }
        } catch (e: IllegalArgumentException) {
            throw IOException("Invalid subtitle queue state", e)
        }
    }

    private fun DataOutputStream.history(stamps: List<Long>) {
        writeShort(stamps.size)
        stamps.forEach(::writeLong)
    }

    private fun DataInputStream.history(maximum: Int): List<Long> {
        val count = readUnsignedShort()
        if (count > maximum) throw IOException("Too many subtitle quota reservations")
        return List(count) { readLong() }
    }

    private fun DataOutputStream.token(value: SubtitleLedgerToken) {
        write(value.revision.encodeToByteArray())
        write(value.binding.encodeToByteArray())
    }
    private fun DataInputStream.token(): SubtitleLedgerToken =
        SubtitleLedgerToken(ByteArray(64).also { readFully(it) }.decodeToString(),
            ByteArray(64).also { readFully(it) }.decodeToString())

    private fun DataOutputStream.delay(value: SubtitleQueueDelay) {
        writeLong(value.recordedAtMs)
        writeLong(value.durationMs)
    }
    private fun DataInputStream.delay() = SubtitleQueueDelay(readLong(), readLong())
    private fun DataInputStream.flag(): Boolean = when (readUnsignedByte()) {
        0 -> false
        1 -> true
        else -> throw IOException("Invalid subtitle queue flag")
    }
}
