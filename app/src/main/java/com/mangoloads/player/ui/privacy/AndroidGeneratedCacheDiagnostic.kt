package com.mangoloads.player.ui.privacy

import android.content.Context
import com.mangoloads.player.ui.library.AndroidFolderAccessStore
import com.mangoloads.player.ui.library.GeneratedCacheUsage
import com.mangoloads.player.ui.library.LocalVideoArtworkCache
import com.mangoloads.player.ui.library.ResumeShelfFrames
import com.mangoloads.player.ui.library.observeGeneratedTitleMetadataUsage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Explicit Copy only. Never refreshes metadata, downloads images, or changes caches. */
internal suspend fun captureGeneratedCacheDiagnostic(context: Context, tree: String): GeneratedCacheDiagnostic? =
    withContext(Dispatchers.IO) {
        val access = AndroidFolderAccessStore(context)
        if (!scopeReadable(access, tree)) return@withContext null
        val sample = GeneratedCacheDiagnostic(
            safeUsage { LocalVideoArtworkCache.usageForTree(context, tree) },
            safeUsage { ResumeShelfFrames.usageForTree(context, tree) },
            safeUsage { observeGeneratedTitleMetadataUsage(context, tree) },
        )
        sample.takeIf { scopeReadable(access, tree) }
    }

private suspend fun scopeReadable(access: AndroidFolderAccessStore, tree: String): Boolean =
    try {
        access.isReadableSelection(tree)
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Exception) {
        false
    }

private suspend fun safeUsage(read: suspend () -> GeneratedCacheUsage?): GeneratedCacheUsage? =
    try {
        read()
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Exception) {
        null
    }
