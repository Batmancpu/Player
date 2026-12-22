package com.mangoloads.player.ui.library

import android.content.Context
import android.database.Cursor
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.SystemClock
import android.provider.DocumentsContract
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** A partial SAF result is not evidence that a sidecar was removed. */
internal fun requireCompleteArtworkListing(cursor: Cursor) {
    val extras = cursor.extras
    if (extras.getBoolean(DocumentsContract.EXTRA_LOADING, false) ||
        extras.containsKey(DocumentsContract.EXTRA_ERROR)
    ) throw IOException("Local artwork directory listing is incomplete")
}

/** Only image documents beside a title inside the one granted SAF tree. */
internal data class LocalArtworkCandidate(
    val documentId: String,
    val displayName: String,
    val mimeType: String,
    val sizeBytes: Long? = null,
    val modifiedAtEpochMs: Long? = null,
)

internal enum class LocalArtworkRole { POSTER, BACKDROP, LOGO }

/** Filename-only association. No media bytes, network lookup or fuzzy remote match. */
internal object LocalArtworkMatcher {
    private val imageExtensions = setOf("jpg", "jpeg", "png", "webp")
    private val posterSuffixes = listOf("poster", "cover", "thumb", "thumbnail")
    private val backdropSuffixes = listOf("backdrop", "background", "fanart", "banner", "wide", "landscape")
    private val explicitLogoTag = Regex("""^(.+?)[ ._-]+(?:clear[ ._-]*logo|logo)$""", RegexOption.IGNORE_CASE)
    private val genericNames = setOf("poster", "cover", "folder", "movie", "series", "season")
    private val genericBackdropNames = setOf("backdrop", "background", "fanart", "banner", "wide", "landscape")
    private val nonNameCharacters = Regex("[^\\p{L}\\p{N}]")

    // A library owner's exact, explicit label, not a guess based on artwork dimensions.
    private val textlessHeroTag = Regex("""^(.+?)[ ._-]+(?:poster[ ._-]+textless|textless[ ._-]+poster)$""", RegexOption.IGNORE_CASE)

    fun isTextlessHeroPoster(title: LocalTitle, video: DiscoveredLocalMedia, name: String): Boolean {
        val stem = textlessHeroTag.matchEntire(name.substringBeforeLast('.', name))
            ?.groupValues?.get(1)?.let(::normalizedStem) ?: return false
        if (stem.isEmpty()) return false
        return stem == normalized(video.displayName) ||
            stem == normalizedStem(title.title + title.year?.toString().orEmpty()) ||
            (title.isSeries && stem == normalizedStem(title.title))
    }

    fun dedicatedPortraitRole(title: LocalTitle, video: DiscoveredLocalMedia, name: String): PortraitHeroRole? {
        val image = normalized(name)
        val videoStem = normalized(video.displayName)
        val titleStem = normalizedStem(title.title + title.year?.toString().orEmpty())
        return PortraitHeroRole.entries.firstOrNull { role ->
            val stem = image.removeSuffix(role.tag)
            stem != image && stem.isNotBlank() && (stem == videoStem || stem == titleStem ||
                (title.isSeries && stem == normalizedStem(title.title)))
        }
    }

    fun choose(
        title: LocalTitle,
        video: DiscoveredLocalMedia,
        siblings: List<LocalArtworkCandidate>,
        role: LocalArtworkRole = LocalArtworkRole.POSTER,
    ): String? = ranked(title, video, siblings, role).firstOrNull()?.documentId

    fun ranked(
        title: LocalTitle,
        video: DiscoveredLocalMedia,
        siblings: List<LocalArtworkCandidate>,
        role: LocalArtworkRole = LocalArtworkRole.POSTER,
        preferTextlessHero: Boolean = false,
        heroRole: PortraitHeroRole? = null,
    ): List<LocalArtworkCandidate> {
        val videoStem = normalized(video.displayName)
        val titleStem = normalized(title.title + (title.year?.toString().orEmpty()))
        val videoCount = siblings.count { isVideo(it.displayName, it.mimeType) }
        val siblingSeries = siblings.asSequence()
            .filter { isVideo(it.displayName, it.mimeType) }
            .mapNotNull { (MediaNameParser.parse(it.displayName) as? ParsedMediaName.Episode)?.series }
            .map(::normalized)
            .toSet()
        val genericSeriesAllowed = title.isSeries &&
            siblingSeries == setOf(normalized(title.title))
        val roleSuffixes = when (role) {
            LocalArtworkRole.POSTER -> posterSuffixes
            LocalArtworkRole.BACKDROP -> backdropSuffixes
            LocalArtworkRole.LOGO -> emptyList()
        }
        val roleGenericNames = when (role) {
            LocalArtworkRole.POSTER -> genericNames
            LocalArtworkRole.BACKDROP -> genericBackdropNames
            LocalArtworkRole.LOGO -> emptySet()
        }
        return siblings.asSequence()
            .filter(::isImage)
            .mapNotNull { image ->
                val imageStem = normalized(image.displayName)
                val stripped = roleSuffixes.firstOrNull(imageStem::endsWith)?.let(imageStem::removeSuffix)
                val score = if (role == LocalArtworkRole.LOGO) {
                    // Require a distinct owner label and an exact title, never a generic image or episode name for a show.
                    val stem = explicitLogoTag.matchEntire(image.displayName.substringBeforeLast('.', image.displayName))
                        ?.groupValues?.get(1)?.let(::normalizedStem)
                    when {
                        stem == titleStem -> 500
                        !title.isSeries && stem == videoStem -> 450
                        title.isSeries && stem == normalizedStem(title.title) -> 400
                        else -> return@mapNotNull null
                    }
                } else if (role == LocalArtworkRole.BACKDROP) {
                    when {
                        stripped == videoStem -> 500
                        stripped == titleStem -> 400
                        title.isSeries && stripped == normalized(title.title) -> 300
                        genericSeriesAllowed && imageStem in roleGenericNames -> 200
                        !title.isSeries && videoCount == 1 && imageStem in roleGenericNames -> 150
                        else -> return@mapNotNull null
                    }
                } else {
                    when {
                        heroRole != null && dedicatedPortraitRole(title, video, image.displayName) == heroRole -> 680
                        preferTextlessHero && isTextlessHeroPoster(title, video, image.displayName) -> 600
                        imageStem == videoStem -> 500
                        stripped != null && stripped == videoStem -> 450
                        imageStem == titleStem -> 400
                        stripped != null && stripped == titleStem -> 350
                        title.isSeries && stripped == normalized(title.title) -> 300
                        genericSeriesAllowed && imageStem in roleGenericNames -> 200
                        !title.isSeries && videoCount == 1 && imageStem in roleGenericNames -> 150
                        else -> return@mapNotNull null
                    }
                }
                score to image
            }
            .sortedWith(compareByDescending<Pair<Int, LocalArtworkCandidate>> { it.first }
                .thenBy { it.second.displayName.lowercase() }
                .thenBy { it.second.documentId })
            .map { it.second }.toList()
    }

    private fun isImage(candidate: LocalArtworkCandidate): Boolean =
        candidate.mimeType.startsWith("image/", ignoreCase = true) &&
            candidate.displayName.substringAfterLast('.', "").lowercase() in imageExtensions

    private fun isVideo(name: String, mime: String): Boolean =
        mime.startsWith("video/", ignoreCase = true) ||
            LocalMediaFileTypes.extensionOf(name) in LocalMediaFileTypes.videoExtensions

    private fun normalized(name: String): String = normalizedStem(name.substringBeforeLast('.', name))

    private fun normalizedStem(stem: String): String = stem.lowercase().replace(nonNameCharacters, "")
}

/**
 * Resolves adjacent artwork lazily for visible cards, never scanning image
 * bytes or adding images to the persistent media index. Directory listings are
 * bounded and cached briefly for this screen instance only.
 */
internal class LocalArtworkResolver private constructor(
    context: Context,
    private val treeUri: Uri,
) {
    private val appContext = context.applicationContext
    private val resolver = appContext.contentResolver
    private val rootId = DocumentsContract.getTreeDocumentId(treeUri)
    private val rootUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, rootId)
    private val gate = Mutex()
    private val siblingCache = ArtworkDirectoryCache<List<LocalArtworkCandidate>>(
        MAX_CACHED_DIRECTORIES, DIRECTORY_SNAPSHOT_TTL_MS, SystemClock::elapsedRealtime,
    )

    companion object {
        private const val MAX_SIBLING_ENTRIES = 2_048
        private const val MAX_CACHED_DIRECTORIES = 32
        private const val DIRECTORY_SNAPSHOT_TTL_MS = 30_000L
        private const val MAX_HERO_POSTER_PROBES = 8
        private const val MAX_HERO_POSTER_DIRECTORIES = 4

        fun create(context: Context, tree: String): LocalArtworkResolver? = runCatching {
            val uri = Uri.parse(tree)
            if (!DocumentsContract.isTreeUri(uri) ||
                uri.authority != "com.android.externalstorage.documents") return null
            LocalArtworkResolver(context, uri)
        }.getOrNull()
    }

    suspend fun findTitleSidecar(title: LocalTitle, cachedRevision: String?): NfoLookup = withContext(Dispatchers.IO) {
        findTitleSidecarOnWorker(title, cachedRevision)
    }

    private suspend fun findTitleSidecarOnWorker(title: LocalTitle, cachedRevision: String?): NfoLookup {
        if (resolver.persistedUriPermissions.none { it.uri == treeUri && it.isReadPermission }) {
            throw SecurityException("Local artwork folder read access is unavailable")
        }
        val video = title.files.firstOrNull() ?: return NfoLookup.Absent
        val parentId = video.parentDocumentId.takeIf(String::isNotBlank) ?: rootId
        if (!isGrantedParent(parentId)) throw IOException("Local artwork parent is unavailable")
        val children = siblings(parentId)
        val expectedName = if (title.isSeries) {
            // A season directory or a mixed folder cannot identify a show by a generic sidecar name.
            val videos = children.filter { LocalMediaFileTypes.extensionOf(it.displayName) in LocalMediaFileTypes.videoExtensions }
            if (videos.isEmpty() || videos.any {
                (MediaNameParser.parse(it.displayName) as? ParsedMediaName.Episode)?.series?.equals(title.title, true) != true
            }) return NfoLookup.Absent
            "tvshow.nfo"
        } else {
            video.displayName.substringBeforeLast('.') + ".nfo"
        }
        val matches = children.filter { it.displayName.equals(expectedName, true) }
        if (matches.isEmpty()) return NfoLookup.Absent
        val candidate = matches.singleOrNull() ?: throw IOException("Local sidecar match is ambiguous")
        if ((candidate.sizeBytes ?: 0) > MAX_TITLE_SIDECAR_BYTES) throw IOException("Local sidecar exceeds size limit")
        val child = DocumentsContract.buildDocumentUriUsingTree(treeUri, candidate.documentId)
        val parentUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, parentId)
        if (!isChild(parentUri, child) || !isChild(rootUri, child)) throw IOException("Local sidecar access could not be verified")
        val revision = nfoRevision(treeUri.toString(), parentId, candidate.documentId, candidate.sizeBytes, candidate.modifiedAtEpochMs)
        return readNfoRevision(revision, cachedRevision) {
            resolver.openInputStream(child)?.use { readLocalTitleSidecar(it, if (title.isSeries) "tvshow" else "movie") }
        }
    }

    suspend fun find(title: LocalTitle): Uri? {
        return find(title, LocalArtworkRole.POSTER)
    }

    suspend fun findBackdrop(title: LocalTitle): Uri? = find(title, LocalArtworkRole.BACKDROP)

    suspend fun findVideoFrame(title: LocalTitle): Uri? = find(title, LocalArtworkRole.BACKDROP, frameOnly = true)

    /** Ordered candidates for visible cards; only the selected decoder opens image bytes. */
    suspend fun findSidecarArtworkChoices(title: LocalTitle, role: LocalArtworkRole): List<Uri> =
        rankedReadableSidecars(title, role, preferTextless = false, limit = 4).map { it.uri }

    // Bounded header-only probes for visible heroes; check orientation again on decode.
    suspend fun findHeroPosterCandidates(title: LocalTitle, preferTextless: Boolean,
        heroRole: PortraitHeroRole = PortraitHeroRole.DETAILS,
    ): List<LocalHeroPosterCandidate> =
        findSizedHeroSidecars(title, LocalArtworkRole.POSTER, preferTextless, heroRole)
            .sortedWith(compareByDescending<LocalHeroPosterCandidate> { it.textless && isPortraitArtwork(it.width, it.height) }
                .thenByDescending { heroPosterQuality(it.width, it.height) }
                .thenByDescending { minOf(it.width, it.height) })

    suspend fun findHeroLogos(title: LocalTitle): List<Uri> =
        findSizedHeroSidecars(title, LocalArtworkRole.LOGO, preferTextless = false)
            .filter { isTitleLogoArtwork(it.width, it.height) }.map { it.uri }

    private data class RankedSidecar(val uri: Uri, val textless: Boolean, val dedicatedRole: PortraitHeroRole?)

    private suspend fun findSizedHeroSidecars(
        title: LocalTitle, role: LocalArtworkRole, preferTextless: Boolean,
        heroRole: PortraitHeroRole? = null,
    ): List<LocalHeroPosterCandidate> = withContext(Dispatchers.IO) {
        rankedReadableSidecars(title, role, preferTextless, limit = MAX_HERO_POSTER_PROBES, heroRole = heroRole).mapNotNull { candidate ->
            currentCoroutineContext().ensureActive()
            try {
                val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                resolver.openInputStream(candidate.uri)?.use { BitmapFactory.decodeStream(it, null, options); Unit } ?: return@mapNotNull null
                LocalHeroPosterCandidate(candidate.uri, options.outWidth, options.outHeight, candidate.textless, candidate.dedicatedRole)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                null
            }
        }
    }

    private suspend fun rankedReadableSidecars(
        title: LocalTitle, role: LocalArtworkRole, preferTextless: Boolean, limit: Int,
        heroRole: PortraitHeroRole? = null,
    ): List<RankedSidecar> = withContext(Dispatchers.IO) {
        if (!DocumentsContract.isTreeUri(treeUri) ||
            resolver.persistedUriPermissions.none { it.uri == treeUri && it.isReadPermission }) return@withContext emptyList()
        val found = ArrayList<RankedSidecar>()
        val checked = HashSet<String>()
        val parents = HashSet<String>()
        for (video in title.files.asSequence().filter { it.kind == LocalMediaKind.VIDEO }.take(16)) {
            currentCoroutineContext().ensureActive()
            if (found.size >= limit || checked.size >= MAX_HERO_POSTER_PROBES) break
            val parentId = video.parentDocumentId.takeIf(String::isNotBlank) ?: rootId
            if (parentId !in parents && parents.size >= MAX_HERO_POSTER_DIRECTORIES) continue
            if (!isGrantedParent(parentId)) continue
            parents.add(parentId)
            val parent = DocumentsContract.buildDocumentUriUsingTree(treeUri, parentId)
            val adjacent = try {
                siblings(parentId)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                continue
            }
            for (candidate in LocalArtworkMatcher.ranked(title, video, adjacent, role, preferTextlessHero = preferTextless, heroRole = heroRole)) {
                currentCoroutineContext().ensureActive()
                if (found.size >= limit || checked.size >= MAX_HERO_POSTER_PROBES) break
                if (!checked.add(candidate.documentId)) continue
                val uri = DocumentsContract.buildDocumentUriUsingTree(treeUri, candidate.documentId)
                try {
                    if (!isChild(parent, uri) || !isChild(rootUri, uri)) continue
                    val textless = preferTextless && LocalArtworkMatcher.isTextlessHeroPoster(title, video, candidate.displayName)
                    found.add(RankedSidecar(uri, textless,
                        heroRole?.let { LocalArtworkMatcher.dedicatedPortraitRole(title, video, candidate.displayName) }))
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    // Continue to another associated candidate.
                }
            }
        }
        found
    }

    private suspend fun find(
        title: LocalTitle,
        role: LocalArtworkRole,
        frameOnly: Boolean = false,
        allowFrame: Boolean = true,
    ): Uri? = withContext(Dispatchers.IO) {
        findOnWorker(title, role, frameOnly, allowFrame)
    }

    private suspend fun findOnWorker(title: LocalTitle, role: LocalArtworkRole, frameOnly: Boolean, allowFrame: Boolean): Uri? {
        if (!DocumentsContract.isTreeUri(treeUri) ||
            resolver.persistedUriPermissions.none { it.uri == treeUri && it.isReadPermission }) return null

        var thumbnailSource: Pair<DiscoveredLocalMedia, LocalArtworkCandidate?>? = null
        for (video in title.files) {
            currentCoroutineContext().ensureActive()
            if (video.kind != LocalMediaKind.VIDEO) continue
            val parentId = video.parentDocumentId.takeIf(String::isNotBlank) ?: rootId
            if (!isGrantedParent(parentId)) continue
            try {
                val siblings = siblings(parentId)
                if (thumbnailSource == null) {
                    thumbnailSource = video to siblings.firstOrNull { it.documentId == video.documentId }
                }
                if (frameOnly) break
                val chosenId = LocalArtworkMatcher.choose(title, video, siblings, role) ?: continue
                val uri = DocumentsContract.buildDocumentUriUsingTree(treeUri, chosenId)
                val parentUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, parentId)
                if (isChild(rootUri, uri) && isChild(parentUri, uri)) return uri
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                // Unavailable image providers fall back to the library's local artwork placeholder.
            }
        }
        if (!allowFrame) return null
        val (video, metadata) = thumbnailSource ?: run {
            // No sibling art was matched. Reuse an already cached video frame even when a
            // provider cannot enumerate that video's parent directory.
            title.files.firstOrNull { it.kind == LocalMediaKind.VIDEO }?.let { it to null } ?: return null
        }
        val parentId = video.parentDocumentId.takeIf(String::isNotBlank) ?: rootId
        if (!isGrantedParent(parentId)) return null
        val parentUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, parentId)
        val videoUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, video.documentId)
        if (!isChild(parentUri, videoUri) || !isChild(rootUri, videoUri)) return null
        return LocalVideoArtworkCache.getOrCreate(
            appContext,
            videoUri,
            treeIdentity = treeUri.toString(),
            documentId = video.documentId,
            sizeBytes = metadata?.sizeBytes,
            modifiedAtEpochMs = metadata?.modifiedAtEpochMs,
        )
    }

    private fun isGrantedParent(parentId: String): Boolean {
        if (parentId == rootId) return true
        val parent = DocumentsContract.buildDocumentUriUsingTree(treeUri, parentId)
        return isChild(rootUri, parent)
    }

    private fun isChild(parent: Uri, child: Uri): Boolean = try {
        DocumentsContract.isChildDocument(resolver, parent, child)
    } catch (_: IllegalArgumentException) {
        false
    } catch (_: SecurityException) {
        false
    } catch (_: java.io.FileNotFoundException) {
        false
    }

    private suspend fun siblings(parentId: String): List<LocalArtworkCandidate> = gate.withLock {
        siblingCache[parentId]?.let { return@withLock it }
        val uri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentId)
        val projection = arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            DocumentsContract.Document.COLUMN_MIME_TYPE,
            DocumentsContract.Document.COLUMN_SIZE,
            DocumentsContract.Document.COLUMN_LAST_MODIFIED,
        )
        val children = resolver.readSafCursor(uri, projection) { cursor, checkActive ->
            requireCompleteArtworkListing(cursor)
            val idColumn = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
            val nameColumn = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
            val mimeColumn = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_MIME_TYPE)
            val sizeColumn = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_SIZE)
            val modifiedColumn = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_LAST_MODIFIED)
            val found = ArrayList<LocalArtworkCandidate>()
            var entriesSeen = 0
            while (cursor.moveToNext()) {
                checkActive()
                if (++entriesSeen > MAX_SIBLING_ENTRIES) throw java.io.IOException("Local artwork directory is too large")
                val id = cursor.getString(idColumn)?.takeIf(String::isNotBlank) ?: continue
                val name = cursor.getString(nameColumn)?.takeIf(String::isNotBlank) ?: continue
                val mime = cursor.getString(mimeColumn)?.takeIf(String::isNotBlank) ?: continue
                if (!name.startsWith(".") && mime != DocumentsContract.Document.MIME_TYPE_DIR) {
                    fun observedLong(column: Int): Long? =
                        if (column >= 0 && cursor.getType(column) == Cursor.FIELD_TYPE_INTEGER) cursor.getLong(column) else null
                    val size = observedLong(sizeColumn)?.takeIf { it >= 0L }
                    val modified = observedLong(modifiedColumn)?.takeIf { it > 0L }
                    found += LocalArtworkCandidate(id, name, mime, size, modified)
                }
            }
            requireCompleteArtworkListing(cursor)
            found
        }
        siblingCache.storeComplete(parentId, children)
        children
    }
}
