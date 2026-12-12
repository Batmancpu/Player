package com.mangoloads.player.ui.library

import java.io.File
import java.nio.file.Files
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalVideoArtworkCacheTest {
    @Test fun cacheIdentityIsOpaqueAndScopedToTreeDocumentAndRevision() {
        val key = LocalVideoArtworkCache.cacheKey("content://tree/private", "folder/movie.mkv", 100L, 200L)
        assertEquals(64, key.length)
        assertTrue(key.all { it in '0'..'9' || it in 'a'..'f' })
        assertFalse(key.contains("private"))
            assertEquals(64, LocalVideoArtworkCache.treeCachePrefix("content://tree/private").length)
            assertTrue(LocalVideoArtworkCache.treeCachePrefix("content://tree/private").all { it in '0'..'9' || it in 'a'..'f' })
        assertNotEquals(key, LocalVideoArtworkCache.cacheKey("content://other/tree", "folder/movie.mkv", 100L, 200L))
        assertNotEquals(key, LocalVideoArtworkCache.cacheKey("content://tree/private", "folder/movie.mkv", 101L, 200L))
        assertNotEquals(key, LocalVideoArtworkCache.cacheKey("content://tree/private", "folder/movie.mkv", 100L, 201L))
    }

    @Test fun frameSamplingUsesAnInteriorFrameAndBoundsLongDurations() {
        assertEquals(0L, LocalVideoArtworkPolicy.frameTimeUs(null))
        assertEquals(0L, LocalVideoArtworkPolicy.frameTimeUs(0L))
        assertEquals(1_800_000L, LocalVideoArtworkPolicy.frameTimeUs(10_000L))
        assertEquals(180L, LocalVideoArtworkPolicy.frameTimeUs(1L))
        assertEquals(15_552_000_000L, LocalVideoArtworkPolicy.frameTimeUs(Long.MAX_VALUE))
    }

    @Test fun cacheTrimmingIsOldestFirstBoundedAndIgnoresUnownedFiles() {
        val directory = Files.createTempDirectory("brr-video-art-").toFile()
        try {
            val oldest = cacheFile(directory, "tree", "old", 3L, 1L)
            cacheFile(directory, "tree", "middle", 3L, 2L)
            val newest = cacheFile(directory, "tree", "new", 3L, 3L)
            val unrelated = File(directory, "notes.txt").apply { writeText("keep") }
            val partial = cacheTempFile(directory, "tree", "partial").apply { writeText("remove") }
            val unrelatedTemporary = File(directory, "manual.tmp").apply { writeText("keep") }

            LocalVideoArtworkCache.trimCache(
                directory = directory,
                expectedParent = directory.canonicalFile,
                maxBytes = 6L,
                maxEntries = 2,
                protectedFile = newest,
            )

            assertFalse(oldest.exists())
            assertTrue(cacheFilePath(directory, "tree", "middle", 3L, 2L).exists())
            assertTrue(newest.exists())
            assertTrue(unrelated.exists())
            assertFalse(partial.exists())
            assertTrue(unrelatedTemporary.exists())
            val ownedEntries = directory.listFiles()!!.count { it.name.endsWith(".jpg") }
            val ownedBytes = directory.listFiles()!!.filter { it.name.endsWith(".jpg") }.sumOf(File::length)
            assertTrue(ownedEntries <= 2)
            assertTrue(ownedBytes <= 6L)
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test fun treeCleanupRemovesOnlyThatTreesHashedCacheEntries() {
        val directory = Files.createTempDirectory("brr-video-art-clear-").toFile()
        try {
            val selected = cacheFile(directory, "selected-tree", "movie", 10L, 1L)
            val otherTree = cacheFile(directory, "other-tree", "movie", 10L, 1L)
            val selectedTemporary = cacheTempFile(directory, "selected-tree", "partial").apply { writeText("partial") }
            val unrelated = File(directory, "manual.jpg").apply { writeText("keep") }

            assertEquals(GeneratedCacheUsage(1, 10L), LocalVideoArtworkCache.usageForTree(directory, "selected-tree"))
            LocalVideoArtworkCache.clearCacheEntriesForTree(directory, "selected-tree")
            assertEquals(GeneratedCacheUsage(), LocalVideoArtworkCache.usageForTree(directory, "selected-tree"))
            assertEquals(GeneratedCacheUsage(1, 10L), LocalVideoArtworkCache.usageForTree(directory, "other-tree"))

            assertFalse(selected.exists())
            assertFalse(selectedTemporary.exists())
            assertTrue(otherTree.exists())
            assertTrue(unrelated.exists())
        } finally {
            directory.deleteRecursively()
        }
    }

    private fun cacheFile(directory: File, tree: String, id: String, bytes: Long, modified: Long): File =
        cacheFilePath(directory, tree, id, bytes, modified).apply {
            writeBytes(ByteArray(bytes.toInt()) { it.toByte() })
            setLastModified(modified)
        }

    private fun cacheFilePath(directory: File, tree: String, id: String, bytes: Long, modified: Long): File =
        File(directory, "${LocalVideoArtworkCache.treeCachePrefix(tree)}-${LocalVideoArtworkCache.cacheKey(tree, id, bytes, modified)}.jpg")

    private fun cacheTempFile(directory: File, tree: String, id: String): File =
        File(directory, "${LocalVideoArtworkCache.treeCachePrefix(tree)}-${LocalVideoArtworkCache.cacheKey(tree, id, 10L, 20L)}.tmp")
}
