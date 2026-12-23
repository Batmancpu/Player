package com.mangoloads.player.data.metadata

/**
 * Computes strict delta worklists so already-indexed files with SUCCESS never re-hit APIs.
 */
internal object DeltaLibraryScanner {
    val defaultExcludedPathTokens = listOf(
        "whatsapp",
        "telegram",
        "dcim/camera",
        "screenshots",
        "screenrecordings",
        "recordings",
        "snapchat",
        "instagram",
        "sample",
    )

    private val retryBackoffsMs = listOf(
        1L * 60 * 60 * 1000,   // 1h
        6L * 60 * 60 * 1000,   // 6h
        24L * 60 * 60 * 1000,  // 24h
    )

    fun fingerprint(canonicalPathOrUri: String, fileSizeBytes: Long, lastModifiedMs: Long): String =
        "$canonicalPathOrUri|$fileSizeBytes|$lastModifiedMs"

    fun isExcludedPath(path: String, rules: List<FolderRuleEntity> = emptyList()): Boolean {
        val lower = path.lowercase()
        val matchedRule = rules.firstOrNull { lower.startsWith(it.folderPath.lowercase()) }
        if (matchedRule != null) return matchedRule.mode.equals("EXCLUDE", ignoreCase = true)
        return defaultExcludedPathTokens.any { lower.contains(it) }
    }

    fun selectPendingEnrichment(
        existing: Map<String, LocalMediaFileEntity>,
        discovered: List<LocalMediaFileEntity>,
        nowMs: Long = System.currentTimeMillis(),
    ): List<LocalMediaFileEntity> = discovered.filter { file ->
        val saved = existing[file.fileFingerprint] ?: return@filter true
        when (saved.metadataFetchState) {
            LocalMediaFileEntity.FETCH_SUCCESS -> false
            LocalMediaFileEntity.FETCH_NOT_FOUND -> false
            LocalMediaFileEntity.FETCH_FAILED_RETRY -> {
                if (saved.fetchRetryCount >= 3) return@filter false
                val backoff = retryBackoffsMs.getOrElse(saved.fetchRetryCount) { retryBackoffsMs.last() }
                (nowMs - saved.lastFetchAttemptMs) >= backoff
            }
            else -> true
        }
    }
}
