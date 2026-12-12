package com.mangoloads.player.ui.library

/** Counts and storage bytes only; never expose a cache filename or source path. */
internal data class GeneratedCacheUsage(val files: Int = 0, val bytes: Long = 0L)
