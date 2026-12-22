package com.mangoloads.player.ui.library

import android.app.Application
import android.net.Uri
import android.os.SystemClock
import android.os.PowerManager
import com.mangoloads.player.ui.glass.systemThermalBudget
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import com.mangoloads.player.data.backup.PortableBackupRuntime
import com.mangoloads.player.ui.glass.PlayerUiSettingsStore
import com.mangoloads.player.ui.player.LocalPlaybackState
import com.mangoloads.player.ui.player.LocalPlaybackTarget
import com.mangoloads.player.ui.player.LocalPlaybackAccess
import com.mangoloads.player.ui.player.GeneratedCaptionMediaStore
import com.mangoloads.player.ui.player.SubDlCaptionJobs
import com.mangoloads.player.ui.player.SubDlConsent
import com.mangoloads.player.ui.player.SubtitleQueueKey
import com.mangoloads.player.ui.player.AndroidSubtitleQueueRuntime
import com.mangoloads.player.ui.player.EnglishSubtitleSearch
import com.mangoloads.player.ui.player.SubtitleAcquisitionResult
import com.mangoloads.player.ui.player.SubtitleQueueRunResult
import com.mangoloads.player.ui.player.generatedCaptionPlaybackOptions
import com.mangoloads.player.ui.player.ResumePositions
import com.mangoloads.player.ui.player.LocalPlaybackSubtitle
import com.mangoloads.player.ui.player.PlaybackResumePoint
import com.mangoloads.player.ui.player.PlaybackTitleScope
import com.mangoloads.player.ui.player.LocalWatchSession
import com.mangoloads.player.ui.player.WatchRendererSignal
import com.mangoloads.player.ui.player.WatchArchiveCadence
import com.mangoloads.player.ui.player.WatchCheckpointTarget
import com.mangoloads.player.ui.player.WatchSessionArchive
import com.mangoloads.player.ui.player.WatchCheckpointWriter
import com.mangoloads.player.ui.player.WatchEditionIdentity
import com.mangoloads.player.ui.player.VerifiedEpisodeSlot
import com.mangoloads.player.ui.player.nextVerifiedEpisode
import com.mangoloads.player.ui.player.isWatchObservationTime
import java.time.Instant
import java.time.ZoneId
import java.util.UUID

internal data class FolderUiState(
    val folder: LocalFolder? = null,
    val busy: Boolean = true,
    val error: Boolean = false,
    val unsupported: Boolean = false,
    val forgetFailed: Boolean = false,
    val reconnectRequired: Boolean = false,
)
internal data class ResumeCatalogueSnapshot(
    val tree: String? = null,
    val positions: Map<String, PlaybackResumePoint> = emptyMap(),
    val loaded: Boolean = false,
)
internal data class HiddenLibraryState(
    val tree: String? = null,
    val titles: List<LocalTitle> = emptyList(),
    val isLoading: Boolean = false,
    val hasError: Boolean = false,
)

/** Application context only: never retain an Activity or its composition. */
internal class LibraryViewModel @JvmOverloads constructor(
    application: Application,
    initialFolder: FolderUiState = FolderUiState(),
    initialLibrary: LibrarySessionState = LibrarySessionState(),
    private val restorePersistedFolder: Boolean = true,
    private val enableCatalogueEnrichment: Boolean = true,
    subtitleQueue: AndroidSubtitleQueueRuntime? = null,
) : AndroidViewModel(application) {
    val launchStartedElapsedMs = android.os.SystemClock.elapsedRealtime()
    private val access = FolderAccessManager(AndroidFolderAccessStore(application))
    private val mutableFolder = MutableStateFlow(initialFolder)
    val folder = mutableFolder.asStateFlow()
    private var folderGeneration = 0L
    private var pendingForgetTree: String? = null
    val session = LibrarySession(
        scope = viewModelScope,
        load = { tree -> OfflineLibraryIndex.activateAndLoad(application, Uri.parse(tree)) },
        scan = { tree -> SafLocalMediaSource(application, Uri.parse(tree)).scan() },
        save = { tree, media ->
            OfflineLibraryIndex.saveSuccessfulScan(application, Uri.parse(tree), media)
        },
        initialState = initialLibrary,
        onCompletedScan = { tree, fullScan, stillCurrent ->
            val observedAt = System.currentTimeMillis()
            val day = observedAt.takeIf(::isWatchObservationTime)?.let {
                Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalDate()
            }
            val revisions = withContext(Dispatchers.Default) {
                val work = currentCoroutineContext()
                completeObservedEditions(tree, fullScan) { work.ensureActive() }
            }
            if (revisions != null && stillCurrent()) {
                AndroidIndexObservationStore.recordCommittedScan(application, tree, revisions, day, stillCurrent)
            }
        },
    )

    @OptIn(ExperimentalCoroutinesApi::class)
    val catalogue = session.state.map { it.tree to it.media }.distinctUntilChanged().mapLatest { (tree, media) ->
        withContext(Dispatchers.Default) {
            val context = currentCoroutineContext()
            CatalogueSnapshot(tree, LocalCatalogue.build(media) { context.ensureActive() }, sourceMedia = media)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CatalogueSnapshot())
    private val mutablePlayback = MutableStateFlow(LocalPlaybackState())
    val playback = mutablePlayback.asStateFlow()
    private var playbackGeneration = 0L
    private var playbackSelectionJob: Job? = null
    private val openingAnalysisLane = Mutex()
    private var openingAnalysisLastStart: Long? = null
    private val captionForeground = MutableStateFlow<Long?>(null)
    private var captionForegroundGeneration = 0L
    private val subtitleRuntime by lazy { subtitleQueue ?: AndroidSubtitleQueueRuntime(getApplication<Application>()) }
    private val subtitlePlaybackOwner = Any()
    private var localWatch: LocalWatchSession? = null
    private var watchRevisionJob: Job? = null
    private var watchArchive: Pair<WatchCheckpointTarget, WatchArchiveCadence>? = null
    private val checkpointWrites = Mutex()
    private val mutableResumeCatalogue = MutableStateFlow(ResumeCatalogueSnapshot())
    val resumeCatalogue = mutableResumeCatalogue.asStateFlow()
    private val mutableLocalWatchMarksRevision = MutableStateFlow(0L)
    val localWatchMarksRevision = mutableLocalWatchMarksRevision.asStateFlow()
    val watchCompletionRevision = WatchSessionArchive.completionRevision

    suspend fun loadManualWatchMarks(tree: String): LocalWatchMarks {
        if (folder.value.folder?.tree != tree) return LocalWatchMarks()
        return LocalWatchMarkStore(getApplication(), tree).load()
    }

    suspend fun loadCompletedWatchEditions(): Set<WatchEditionIdentity>? =
        try {
            WatchSessionArchive.loadSnapshot(getApplication()).mapNotNull {
                it.checkpoint.takeIf { saved -> saved.naturallyCompleted }?.edition
            }.toSet()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            null
        }

    /** Only currently committed, verified files in the still-selected read-only library can be marked. */
    fun markTitleWatched(tree: String, title: LocalTitle, watched: Boolean) {
        val current = catalogue.value
        val library = session.state.value
        if (current.tree != tree || current.enrichmentRevision(library) == null || folder.value.folder?.tree != tree) return
        val verifiedTitle = current.titles.firstOrNull { it.key == title.key && it.files == title.files } ?: return
        viewModelScope.launch {
            val stamps = withContext(Dispatchers.Default) {
                val scope = currentCoroutineContext()
                verifiedTitle.files.mapNotNull { media ->
                    scope.ensureActive()
                    indexedWatchEdition(tree, media)
                }.toSet()
            }
            if (stamps.isEmpty() || stamps.size != verifiedTitle.files.size) return@launch
            val saved = LocalWatchMarkStore(getApplication(), tree).set(stamps,
                if (watched) LocalWatchMark.WATCHED else LocalWatchMark.UNWATCHED) {
                folder.value.folder?.tree == tree && catalogue.value === current &&
                    current.enrichmentRevision(session.state.value) != null
            }
            if (saved != null) mutableLocalWatchMarksRevision.value += 1L
        }
    }

    fun hideContinueWatching(tree: String, media: DiscoveredLocalMedia) {
        val indexed = catalogue.value
        if (indexed.tree != tree || indexed.enrichmentRevision(session.state.value) == null ||
            folder.value.folder?.tree != tree || media !in indexed.sourceMedia
        ) return
        val edition = indexedWatchEdition(tree, media) ?: return
        viewModelScope.launch {
            if (LocalWatchMarkStore(getApplication(), tree).setContinueHidden(edition, true) {
                    catalogue.value === indexed && folder.value.folder?.tree == tree
                }
            ) mutableLocalWatchMarksRevision.value += 1L
        }
    }

    private fun noteContinueWatchingPlayback(target: LocalPlaybackTarget, edition: WatchEditionIdentity) {
        viewModelScope.launch {
            if (LocalWatchMarkStore(getApplication(), target.tree).setContinueHidden(edition, false) {
                    folder.value.folder?.tree == target.tree && ownsCaptionPlayback(target)
                }
            ) mutableLocalWatchMarksRevision.value += 1L
        }
    }

    private val mutableHiddenLibrary = MutableStateFlow(HiddenLibraryState())
    val hiddenLibrary = mutableHiddenLibrary.asStateFlow()
    private var hiddenLoadGeneration = 0L
    private var hiddenLoadJob: Job? = null
    private var resumeLoadJob: Job? = null
    private var resumeLoadTree: String? = null
    private var resumeLoadMedia: List<DiscoveredLocalMedia>? = null
    private var resumeLoadGeneration = 0L

    fun refreshHiddenTitles(tree: String) {
        val ticket = ++hiddenLoadGeneration
        hiddenLoadJob?.cancel()
        mutableHiddenLibrary.value = HiddenLibraryState(tree = tree, isLoading = true)
        hiddenLoadJob = viewModelScope.launch {
            try {
                val hidden = OfflineLibraryIndex.loadHidden(getApplication(), Uri.parse(tree))
                val titles = withContext(Dispatchers.Default) { LocalCatalogue.build(hidden) }
                if (ticket == hiddenLoadGeneration && session.state.value.tree == tree) {
                    mutableHiddenLibrary.value = HiddenLibraryState(tree = tree, titles = titles)
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                if (ticket == hiddenLoadGeneration && session.state.value.tree == tree) {
                    mutableHiddenLibrary.value = HiddenLibraryState(tree = tree, hasError = true)
                }
            }
        }
    }

    fun hideTitle(title: LocalTitle) {
        val ids = title.files.filter { it.kind == LocalMediaKind.VIDEO }.map { it.documentId }.distinct()
        if (ids.isEmpty() || ids.size != title.files.size) return
        session.mutate { tree ->
            OfflineLibraryIndex.hideVideos(getApplication(), Uri.parse(tree), ids)
        }
    }

    fun restoreTitle(title: LocalTitle) {
        val ids = title.files.filter { it.kind == LocalMediaKind.VIDEO }.map { it.documentId }.distinct()
        if (ids.isEmpty()) return
        session.mutate { tree ->
            OfflineLibraryIndex.restoreVideos(getApplication(), Uri.parse(tree), ids)
        }
    }

    fun loadResumePositions(tree: String, media: List<DiscoveredLocalMedia>) {
        if (tree == resumeLoadTree && media === resumeLoadMedia) return
        resumeLoadTree = tree
        resumeLoadMedia = media
        val ticket = ++resumeLoadGeneration
        resumeLoadJob?.cancel()
        if (mutableResumeCatalogue.value.tree != tree) mutableResumeCatalogue.value = ResumeCatalogueSnapshot(tree)
        resumeLoadJob = viewModelScope.launch {
            val documentIds = withContext(Dispatchers.Default) {
                media.asSequence().filter { it.kind == LocalMediaKind.VIDEO }
                    .map { it.documentId }.distinct().toList()
            }
            checkpointWrites.withLock {
                val positions = ResumePositions.loadForDocuments(getApplication(), tree, documentIds)
                if (ticket == resumeLoadGeneration && folder.value.folder?.tree == tree &&
                    session.state.value.tree == tree
                ) {
                    mutableResumeCatalogue.value = ResumeCatalogueSnapshot(tree, positions, loaded = true)
                }
            }
        }
    }

    fun play(media: DiscoveredLocalMedia) {
        playDocument(media.documentId)
    }

    fun playDocument(documentId: String) {
        val selected = folder.value.folder ?: return
        val libraryMedia = session.state.value.media
        if (session.state.value.tree != selected.tree) return
        finishLocalWatch()
        playbackSelectionJob?.cancel()
        val ticket = ++playbackGeneration
        mutablePlayback.value = LocalPlaybackState(loading = true)
        playbackSelectionJob = viewModelScope.launch {
            try {
                // Settle any pending restore before a new player reads captions or Glass.
                PortableBackupRuntime.refreshConfirmedGlass(getApplication())
                // Closing a player checkpoints before launching a new selection. Wait
                // for already queued local writes before resolving its Resume position.
                checkpointWrites.withLock { }
                val oldPreferencesSettled = withTimeoutOrNull(100L) {
                    PlayerUiSettingsStore(getApplication()).settleExplicitEditionPreferences()
                    true
                } == true
                val selection = resolveLocalPlaybackSelection(documentId, libraryMedia)
                if (selection == null) {
                    if (ticket == playbackGeneration) mutablePlayback.value = LocalPlaybackState()
                    return@launch
                }
                val siblings = selection.subtitles.map {
                    LocalPlaybackSubtitle(
                        documentId = it.documentId,
                        parentDocumentId = it.parentDocumentId,
                        displayName = it.displayName,
                        mimeType = "",
                        uri = "",
                    )
                }
                // Validate optional ready captions in parallel with the required local media open.
                val lookup = startReadyCaptionLookup(selected.tree, ticket, selection.media)
                val (target, ready) = try {
                    val opened = LocalPlaybackAccess.resolve(
                        getApplication(), selected.tree, selection.media.documentId, selection.media.displayName,
                        selection.media.parentDocumentId, siblings,
                    ).copy(
                        displayTitle = when (val parsed = MediaNameParser.parse(selection.media.displayName)) {
                            is ParsedMediaName.Movie -> parsed.title
                            is ParsedMediaName.Episode -> "${parsed.series} · S${parsed.season} E${parsed.episode}"
                            else -> selection.media.displayName.substringBeforeLast('.')
                        },
                        sessionId = ticket,
                        previousEpisodeDocumentId = selection.neighbours.previousDocumentId,
                        nextEpisodeDocumentId = selection.neighbours.nextDocumentId,
                    )
                    val ready = withTimeoutOrNull(110L) { lookup.await() }?.takeIf {
                        it.catalogue === catalogue.value && it.library === session.state.value
                    }
                    opened to ready
                } finally {
                    lookup.cancel()
                }
                val chosen = if (ready == null) target else target.copy(
                    preferenceEdition = ready.edition.takeIf { oldPreferencesSettled },
                    startupGeneratedCaptions = ready.options,
                )
                if (ticket == playbackGeneration && folder.value.folder?.tree == selected.tree) {
                    val watch = LocalWatchSession(ticket)
                    localWatch = watch
                    mutablePlayback.value = LocalPlaybackState(target = chosen)
                    bindWatchEdition(chosen, watch, selection.media)
                }
            } catch (cancelled: CancellationException) { throw cancelled }
            catch (_: Exception) {
                if (ticket == playbackGeneration) mutablePlayback.value = LocalPlaybackState(failed = true)
            } finally {
                if (ticket == playbackGeneration) playbackSelectionJob = null
            }
        }
    }

    private fun ownsCaptionPlayback(target: LocalPlaybackTarget, current: LocalPlaybackTarget?): Boolean =
        current != null && current.sessionId == target.sessionId && current.tree == target.tree &&
            current.documentId == target.documentId && current.uri == target.uri

    private fun ownsCaptionPlayback(target: LocalPlaybackTarget): Boolean =
        ownsCaptionPlayback(target, mutablePlayback.value.target) && folder.value.folder?.tree == target.tree

    private suspend fun currentCaptionBinding(target: LocalPlaybackTarget): VerifiedCaptionScope? {
        if (!ownsCaptionPlayback(target)) return null
        val state = session.state.value
        if (state.tree != target.tree) return null
        val media = withContext(Dispatchers.Default) {
            state.media.singleOrNull { it.kind == LocalMediaKind.VIDEO && it.documentId == target.documentId }
        } ?: return null
        val binding = VerifiedCaptionScope.resolve(getApplication<Application>(), target.tree, media) {
            catalogue.value to session.state.value
        }
        return binding.takeIf { ownsCaptionPlayback(target) }
    }

    private data class StartupCaptionOptions(
        val edition: WatchEditionIdentity,
        val options: List<LocalPlaybackSubtitle>,
        val catalogue: CatalogueSnapshot,
        val library: LibrarySessionState,
    )

    /** Read a bounded private candidate first, then perform one final live grant/revision/match proof.
     * The sibling runs alongside playback open and can never publish or reload a player of its own. */
    private fun startReadyCaptionLookup(
        tree: String, ticket: Long, media: DiscoveredLocalMedia,
    ): Deferred<StartupCaptionOptions?> = viewModelScope.async {
        val app = getApplication<Application>()
        fun current(): Boolean = playbackGeneration == ticket &&
            folder.value.folder?.tree == tree && session.state.value.tree == tree
        try {
            if (!current() || !GeneratedCaptionMediaStore.mayHaveTracks(app)) return@async null
            val capturedCatalogue = catalogue.value
            val capturedLibrary = session.state.value
            val expected = VerifiedCaptionScope.indexedCandidate(app, tree, media, capturedCatalogue, capturedLibrary)
                ?: return@async null
            val tracks = GeneratedCaptionMediaStore.tracks(app, expected)
            if (tracks.isEmpty() || !current()) return@async null
            val live = VerifiedCaptionScope.resolve(app, tree, media) {
                catalogue.value to session.state.value
            } ?: return@async null
            if (live.key != expected || !current() || capturedCatalogue !== catalogue.value ||
                capturedLibrary !== session.state.value) return@async null
            val options = generatedCaptionPlaybackOptions(app.packageName, expected,
                app.getString(com.mangoloads.player.R.string.player_generated_caption_primary),
                app.getString(com.mangoloads.player.R.string.player_generated_caption_alternate), tracks)
            options.takeIf { it.isNotEmpty() }?.let {
                StartupCaptionOptions(expected.edition, it, capturedCatalogue, capturedLibrary)
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            // Optional cache, binder or private store errors are never local video failures.
            null
        }
    }

    /** A read-only view of the already-qualified opening. Never probes media or starts detection. */
    suspend fun cachedPlayerOpening(
        target: LocalPlaybackTarget, durationMs: Long, verifyAtTap: Boolean = false,
    ): RecurringEpisodeIntro? {
        if (!ownsCaptionPlayback(target) || durationMs <= 0) return null
        val expectedEdition = target.preferenceEdition ?: return null
        val library = session.state.value
        val index = catalogue.value
        fun current() = ownsCaptionPlayback(target) && library === session.state.value && index === catalogue.value
        return try {
            val media = withContext(Dispatchers.Default) {
                library.media.singleOrNull { it.documentId == target.documentId && it.kind == LocalMediaKind.VIDEO }
            } ?: return null
            val app = getApplication<Application>()
            val bound = if (verifyAtTap) currentCaptionBinding(target)?.key else
                VerifiedCaptionScope.indexedCandidate(app, target.tree, media, index, library)
            if (bound == null || bound.edition != expectedEdition || !current()) return null
            val id = bound.identity
            val season = id.season ?: return null
            val episode = id.episode ?: return null
            if (!id.isSeries) return null
            val key = LocalEpisodeFingerprintKey(
                localOpeningSeriesBinding(target.tree, id.groupKey, season),
                season, episode, expectedEdition.cacheBindingToken(), durationMs,
            )
            if (!key.valid) return null
            LocalOpeningIntervalStore(app, target.tree).load(key).takeIf { current() }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            null
        }
    }

    suspend fun verifiedNextEpisode(target: LocalPlaybackTarget): String? {
        val openedEdition = target.preferenceEdition ?: return null
        if (!ownsCaptionPlayback(target)) return null
        return try {
            withTimeoutOrNull(1_800L) {
                val capture = catalogue.value
                val library = session.state.value
                val gate = capture.enrichmentRevision(library) ?: return@withTimeoutOrNull null
                fun current() = ownsCaptionPlayback(target) && catalogue.value === capture &&
                    session.state.value === library && capture.enrichmentRevision(library) == gate
                val app = getApplication<Application>()
                val (selected, series) = withContext(Dispatchers.Default) {
                    val selected = library.media.singleOrNull {
                        it.kind == LocalMediaKind.VIDEO && it.documentId == target.documentId
                    } ?: return@withContext null
                    val group = capture.titles.singleOrNull { it.isSeries && selected in it.files } ?: return@withContext null
                    (selected to group).takeIf { group.files.size in 2..5_000 }
                } ?: return@withTimeoutOrNull null
                if (!current()) return@withTimeoutOrNull null
                fun state() = catalogue.value to session.state.value
                val confirmed = VerifiedCaptionScope.resolve(app, target.tree, selected, ::state)?.key
                    ?: return@withTimeoutOrNull null
                val id = confirmed.identity
                val season = id.season ?: return@withTimeoutOrNull null
                val episode = id.episode ?: return@withTimeoutOrNull null
                if (!current() || !id.isSeries || confirmed.edition != openedEdition || episode !in 1..9998)
                    return@withTimeoutOrNull null
                val seasonNext = withContext(Dispatchers.Default) {
                    series.files.filter { media ->
                        val candidate = MediaNameParser.parse(media.displayName) as? ParsedMediaName.Episode
                        media.kind == LocalMediaKind.VIDEO && candidate != null && candidate.season == season && candidate.episode == episode + 1
                    }.singleOrNull()
                } ?: return@withTimeoutOrNull null
                val next = VerifiedCaptionScope.resolve(app, target.tree, seasonNext, ::state)?.key
                    ?: return@withTimeoutOrNull null
                val nextId = next.identity
                if (!nextId.isSeries || !current()) return@withTimeoutOrNull null
                nextVerifiedEpisode(
                    VerifiedEpisodeSlot(id.groupKey, season, episode, selected.documentId, openedEdition.cacheBindingToken()),
                    listOf(VerifiedEpisodeSlot(nextId.groupKey, nextId.season ?: 0, nextId.episode ?: 0,
                        seasonNext.documentId, next.edition.cacheBindingToken())),
                )?.documentId
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            null
        }
    }

    /** Re-reads ready exact local options for an explicit selection; never fetches from the provider. */
    suspend fun generatedCaptionOptions(target: LocalPlaybackTarget): List<LocalPlaybackSubtitle> {
        val expected = currentCaptionBinding(target) ?: return emptyList()
        val app = getApplication<Application>()
        val tracks = try {
            GeneratedCaptionMediaStore.tracks(app, expected.key)
        } catch (_: java.io.IOException) {
            return emptyList()
        } catch (_: SecurityException) {
            return emptyList()
        }
        if (tracks.isEmpty() || currentCaptionBinding(target)?.key != expected.key || !ownsCaptionPlayback(target)) return emptyList()
        return generatedCaptionPlaybackOptions(app.packageName, expected.key,
            app.getString(com.mangoloads.player.R.string.player_generated_caption_primary),
            app.getString(com.mangoloads.player.R.string.player_generated_caption_alternate), tracks)
    }

    /**
     * A future authorized foreground adapter supplies consent, connection and the collection
     * implementation. This never starts from initial playback or substitutes for explicit tracks.
     */
    suspend fun acquireForegroundCaptions(
        target: LocalPlaybackTarget,
        authorizedAndOnline: suspend () -> Boolean,
        collect: suspend (EnglishSubtitleSearch, suspend () -> Boolean) -> SubtitleAcquisitionResult,
    ): SubtitleQueueRunResult = coroutineScope {
        val epoch = captionForeground.value ?: return@coroutineScope SubtitleQueueRunResult.NOT_READY
        val power = getApplication<Application>().getSystemService(PowerManager::class.java)
            ?: return@coroutineScope SubtitleQueueRunResult.NOT_READY
        suspend fun eligible(): Boolean =
            captionForeground.value == epoch && ownsCaptionPlayback(target) && !power.isPowerSaveMode &&
                !power.systemThermalBudget().deferOptionalWork &&
                authorizedAndOnline()
        if (!eligible()) return@coroutineScope SubtitleQueueRunResult.NOT_READY
        val expected = currentCaptionBinding(target)?.key
            ?: return@coroutineScope SubtitleQueueRunResult.NOT_READY
        val operation = async {
            val queued = subtitleRuntime.enqueueVerified(expected, ::eligible, {
                currentCaptionBinding(target)?.key
            })
            if (!queued) return@async SubtitleQueueRunResult.NOT_READY
            subtitleRuntime.processVerified(expected, { currentCaptionBinding(target)?.key }, ::eligible) { query ->
                collect(query) { eligible() && currentCaptionBinding(target)?.key == expected }
            }
        }
        val invalidation = launch {
            combine(captionForeground, playback, folder) { foreground, active, selected ->
                foreground != epoch || selected.folder?.tree != target.tree || !ownsCaptionPlayback(target, active.target)
            }.first { it }
            operation.cancel(CancellationException("Caption playback scope changed"))
        }
        try {
            operation.await()
        } catch (cancelled: CancellationException) {
            currentCoroutineContext().ensureActive()
            SubtitleQueueRunResult.STALE_SCOPE
        } finally {
            invalidation.cancel()
        }
    }

    fun checkpoint(target: LocalPlaybackTarget, position: Long, playWhenReady: Boolean, duration: Long) {
        val current = mutablePlayback.value.target
        localWatch?.takeIf { it.ticket == target.sessionId }?.let {
            offerWatchCheckpoint(it.playedAt(SystemClock.elapsedRealtime()), false, false, it.completionObserved)
        }
        if (current?.uri == target.uri && current.sessionId == target.sessionId) mutablePlayback.value = LocalPlaybackState(
            target = current.copy(positionMs = position.coerceAtLeast(0), playWhenReady = playWhenReady),
        )
        if (pendingForgetTree == target.tree) return
        viewModelScope.launch(start = CoroutineStart.UNDISPATCHED) {
            checkpointWrites.withLock {
                if (pendingForgetTree == target.tree) return@withLock
                val active = mutablePlayback.value.target
                if (active != null && active.tree == target.tree && active.documentId == target.documentId &&
                    active.sessionId != target.sessionId) return@withLock
                ResumePositions.save(getApplication(), target, position, duration)
            val existing = mutableResumeCatalogue.value
            if (existing.tree == target.tree && folder.value.folder?.tree == target.tree) {
                val positions = existing.positions.toMutableMap()
                if (position > 0L) {
                    positions[target.documentId] = PlaybackResumePoint(
                        positionMs = position,
                        durationMs = duration.coerceAtLeast(0L),
                        updatedAtEpochMs = System.currentTimeMillis().coerceAtLeast(0L),
                    )
                } else {
                    positions.remove(target.documentId)
                }
                mutableResumeCatalogue.value = existing.copy(positions = positions)
            }
            }
        }
    }

    private fun bindWatchEdition(target: LocalPlaybackTarget, watch: LocalWatchSession, media: DiscoveredLocalMedia) {
        watchRevisionJob = viewModelScope.launch {
            val edition = withTimeoutOrNull(1_500L) {
                val row = VerifiedLocalVideoRevision.read(getApplication(), Uri.parse(target.tree), target.documentId)
                    ?: return@withTimeoutOrNull null
                withContext(Dispatchers.Default) {
                    WatchEditionIdentity.fromVerifiedDocument(
                        row.tree, row.documentId, row.sizeBytes, row.modifiedAtMs,
                    )
                }
            } ?: return@launch
            PlayerUiSettingsStore(getApplication()).settleExplicitEditionPreferences()
            val active = mutablePlayback.value.target
            if (localWatch !== watch || active == null || !ownsCaptionPlayback(target, active)) return@launch
            // This is the same read-only revision already verified for watch history. Do not
            // issue another SAF lookup or delay preparing media for a stored preference.
            mutablePlayback.value = LocalPlaybackState(target = active.copy(preferenceEdition = edition))
            if (watch.isPlaying) noteContinueWatchingPlayback(target, edition)
            // Verify the archive admission cutoff before optional metadata work. Existing
            // playing time after this verified local revision is not lost if matching is slow.
            val verifiedAtPlayedMs = watch.playedAt(SystemClock.elapsedRealtime())
            val binding = withContext(Dispatchers.IO) {
                val movie = withTimeoutOrNull(300L) {
                    val title = LocalCatalogue.build(listOf(media)).singleOrNull() ?: return@withTimeoutOrNull null
                    readBoundReplayMovie(getApplication(), target.tree, title, edition)
                }
                val episode = if (movie == null) withTimeoutOrNull(700L) {
                    val snapshot = catalogue.value
                    val library = session.state.value
                    if (snapshot.tree != target.tree || snapshot.enrichmentRevision(library) == null) return@withTimeoutOrNull null
                    val series = snapshot.titles.singleOrNull {
                        it.isSeries && it.files.any { file -> file.documentId == target.documentId }
                    } ?: return@withTimeoutOrNull null
                    readBoundReplayEpisode(getApplication(), target.tree, series, media, edition)
                        ?.takeIf { catalogue.value === snapshot && snapshot.enrichmentRevision(session.state.value) != null }
                } else null
                WatchCheckpointTarget(UUID.randomUUID(), edition, movie?.media, episode?.match, movie?.facts ?: episode?.facts)
            }
            val latest = mutablePlayback.value.target
            if (localWatch === watch && latest != null && ownsCaptionPlayback(target, latest)) {
                val group = PlaybackTitleScope.fromVerifiedMatch(target.tree, binding.movie?.match ?: binding.episode)
                if (group != null) mutablePlayback.value = LocalPlaybackState(target = latest.copy(preferenceTitle = group))
                // Do not attach observed time from before the revision was verified.
                watchArchive = binding to WatchArchiveCadence(verifiedAtPlayedMs)
                // Queue separately from playback setup. Network work needs verified local identity.
                if (restorePersistedFolder) {
                    val match = binding.movie?.match ?: binding.episode
                    val search = match?.identity?.let { EnglishSubtitleSearch.forExactMatch(it) }
                    if (search != null) queueSubtitleForPlayback(target, SubtitleQueueKey(edition, search.identity))
                }
            }
        }
    }

    private fun queueSubtitleForPlayback(target: LocalPlaybackTarget, key: SubtitleQueueKey) {
        viewModelScope.launch {
            try {
                val app = getApplication<Application>()
                val consent = SubDlConsent(app)
                val permission = consent.authorized() ?: return@launch
                if (subtitleRuntime.enqueueVerified(
                        key, { ownsCaptionPlayback(target) && consent.isCurrent(permission.generation) },
                        { currentCaptionBinding(target)?.key },
                    )
                ) {
                    SubDlCaptionJobs.prefer(key)
                    SubDlCaptionJobs.request(app)
                }
            } catch (_: java.io.IOException) {
                // Subtitle queue failure must not interrupt offline playback.
            } catch (_: SecurityException) {
                // Selected document access may have been revoked.
            }
        }
    }

    fun observeLocalWatch(ticket: Long, signal: WatchRendererSignal) {
        val watch = localWatch?.takeIf { it.ticket == ticket } ?: return
        if (signal is WatchRendererSignal.Position && watchArchive == null) return
        val now = SystemClock.elapsedRealtime()
        val before = watch.isPlaying
        val completedBefore = watch.completionObserved
        watch.observe(signal, now)
        if (restorePersistedFolder && before != watch.isPlaying) {
            SubDlCaptionJobs.playback(subtitlePlaybackOwner, watch.isPlaying)
        }
        if (!before && watch.isPlaying) {
            mutablePlayback.value.target?.takeIf { it.sessionId == ticket }?.let { target ->
                target.preferenceEdition?.let { edition -> noteContinueWatchingPlayback(target, edition) }
            }
        }
        if ((before && !watch.isPlaying) || (!completedBefore && watch.completionObserved)) {
            offerWatchCheckpoint(watch.playedAt(now), true, false, watch.completionObserved)
        }
    }

    private fun offerWatchCheckpoint(observed: Long, force: Boolean, final: Boolean, completed: Boolean) {
        val (target, cadence) = watchArchive ?: return
        cadence.consider(observed, force, final, completed) { total, closed ->
            WatchCheckpointWriter.offer(
                getApplication(), target, total, closed, completed,
                observedAtEpochMs = System.currentTimeMillis(),
            )
        }
    }

    private fun finishLocalWatch() {
        if (restorePersistedFolder) SubDlCaptionJobs.playback(subtitlePlaybackOwner, false)
        watchRevisionJob?.cancel()
        watchRevisionJob = null
        localWatch?.let { watch ->
            val total = watch.finish(SystemClock.elapsedRealtime())
            offerWatchCheckpoint(total, true, true, watch.completionObserved)
        }
        localWatch = null
        watchArchive = null
    }

    /** Optional short-lived work while the selected series Details page is still visible and idle. */
    suspend fun prepareVerifiedOpening(tree: String, media: DiscoveredLocalMedia) {
        if (!restorePersistedFolder || !openingAnalysisLane.tryLock()) return
        val app = getApplication<Application>()
        val caller = currentCoroutineContext()
        val index = session.state.value
        val power = app.getSystemService(PowerManager::class.java)
        fun allowed(): Boolean {
            caller.ensureActive()
            val player = mutablePlayback.value
            val library = session.state.value
            val folder = mutableFolder.value
            if (player.target != null || player.loading || player.failed || folder.busy ||
                folder.folder?.tree != tree || library.tree != tree || library.committedScanRevision != index.committedScanRevision ||
                library.isLoading || library.isScanning || library.isRefreshing || library.isMutating ||
                power == null || !power.isInteractive || power.isPowerSaveMode
            ) return false
            return android.os.Build.VERSION.SDK_INT < 29 || power.currentThermalStatus < PowerManager.THERMAL_STATUS_MODERATE
        }
        try {
            if (!allowed()) return
            val now = SystemClock.elapsedRealtime()
            if (openingAnalysisLastStart?.let { now - it < 90_000L } == true) return
            fun state() = catalogue.value to session.state.value
            withTimeoutOrNull(27_000L) {
                val plan = verifiedEpisodeOpeningPlan(app, tree, media, ::state, ::allowed) ?: return@withTimeoutOrNull
                val cache = LocalOpeningIntervalStore(app, tree)
                if (cache.load(plan.target.key) != null || !allowed()) return@withTimeoutOrNull
                openingAnalysisLastStart = SystemClock.elapsedRealtime()
                val prints = mutableListOf<EpisodeOpeningPrint>()
                for (item in listOf(plan.target) + plan.peers) {
                    if (!allowed()) return@withTimeoutOrNull
                    prints += readVerifiedEpisodeOpening(app, tree, item.file, item.key, ::allowed) ?: return@withTimeoutOrNull
                }
                val candidate = withContext(Dispatchers.Default) {
                    detectRecurringEpisodeIntro(prints.first(), prints.drop(1))
                } ?: return@withTimeoutOrNull
                val confirmedAgain = verifiedEpisodeOpeningPlan(app, tree, media, ::state, ::allowed)
                if (confirmedAgain == plan && allowed()) cache.save(candidate, permitted = ::allowed)
                Unit
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            // Analysis is optional; no change to the library or playback on unavailable evidence.
        } finally { openingAnalysisLane.unlock() }
    }

    override fun onCleared() {
        finishLocalWatch()
        super.onCleared()
    }

    fun closePlayback() {
        finishLocalWatch()
        playbackGeneration++
        playbackSelectionJob?.cancel()
        playbackSelectionJob = null
        mutablePlayback.value = LocalPlaybackState()
    }

    init {
        if (restorePersistedFolder) {
            restoreFolder()
            viewModelScope.launch {
                try {
                    SubDlCaptionJobs.resumeIfQueued(getApplication<Application>())
                } catch (_: java.io.IOException) {
                    // Optional state never blocks local library restore.
                } catch (_: SecurityException) {
                    // No background work without the approved component and state.
                }
            }
        }
        viewModelScope.launch {
            var lastRefresh: Pair<String, Long>? = null
            combine(catalogue, session.state) { snapshot, state ->
                snapshot.enrichmentRevision(state)?.let { Triple(snapshot, it, state.committedManualRefreshRevision) }
            }.distinctUntilChanged().collectLatest { request ->
                val snapshot = request?.first ?: return@collectLatest
                val tree = snapshot.tree ?: return@collectLatest
                val refresh = tree to request.third
                val revalidate = request.third > 0L && refresh != lastRefresh
                lastRefresh = refresh
                if (enableCatalogueEnrichment) {
                    withContext(Dispatchers.IO) {
                        enrichCatalogue(application, tree, snapshot.titles, revalidate = revalidate)
                    }
                }
                if (restorePersistedFolder) queueCurrentSubtitleCatalogue(snapshot, tree)
            }
        }
    }

    /** Bounded, optional discovery for currently indexed exact matches; never a filename web search. */
    private suspend fun queueCurrentSubtitleCatalogue(snapshot: CatalogueSnapshot, tree: String) {
        if (playback.value.target != null || catalogue.value !== snapshot) return
        try {
            val app = getApplication<Application>()
            val consent = SubDlConsent(app)
            val permission = consent.authorized() ?: return
            suspend fun current(): Boolean = playback.value.target == null && catalogue.value === snapshot &&
                snapshot.enrichmentRevision(session.state.value) != null && consent.isCurrent(permission.generation)
            val sample = withContext(Dispatchers.Default) {
                snapshot.sourceMedia.asSequence().filter { it.kind == LocalMediaKind.VIDEO && it.modifiedAtEpochMs != null }
                    .sortedByDescending { it.modifiedAtEpochMs }.take(12).toList()
            }
            var queued = false
            withTimeoutOrNull(3_000L) {
                var admitted = 0
                for (media in sample) {
                    if (admitted == 4 || !current()) break
                    suspend fun binding(): SubtitleQueueKey? =
                        VerifiedCaptionScope.resolve(app, tree, media) { catalogue.value to session.state.value }?.key
                    val key = binding() ?: continue
                    if (subtitleRuntime.enqueueVerified(key, ::current, ::binding)) {
                        queued = true
                        admitted++
                    }
                }
            }
            if (queued && consent.isCurrent(permission.generation)) SubDlCaptionJobs.request(app)
        } catch (_: java.io.IOException) {
            // No change to catalogue availability or local playback.
        } catch (_: SecurityException) {
            // No optional work after a revoked grant.
        }
    }

    fun onLibraryBackground(elapsedMs: Long) {
        captionForeground.value = null
        session.onBackground(elapsedMs)
    }

    fun onLibraryForeground(elapsedMs: Long) {
        if (captionForeground.value == null) captionForeground.value = ++captionForegroundGeneration
        val active = playback.value
        session.onForeground(elapsedMs, playbackActive = active.loading || active.target != null)
    }

    fun restoreFolder() = updateFolder(LibraryLoadScan.AUTOMATIC) { access.restore() }
    fun connectFolder(tree: String) = updateFolder(LibraryLoadScan.VISIBLE) { access.connect(tree) }

    /** Remove Player's cached index and read grant; original media stays untouched. */
    fun forgetFolder() {
        val tree = folder.value.folder?.tree ?: pendingForgetTree ?: return
        pendingForgetTree = tree
        val ticket = ++folderGeneration
        closePlayback()
        resumeLoadGeneration++
        resumeLoadJob?.cancel()
        resumeLoadTree = null
        resumeLoadMedia = null
        mutableResumeCatalogue.value = ResumeCatalogueSnapshot()
        hiddenLoadGeneration++
        hiddenLoadJob?.cancel()
        mutableHiddenLibrary.value = HiddenLibraryState()
        session.select(null)
        mutableFolder.value = FolderUiState()
        viewModelScope.launch {
            try {
                OfflineLibraryIndex.forgetTree(getApplication(), Uri.parse(tree))
                checkpointWrites.withLock { ResumePositions.clearAll(getApplication()) }
                com.mangoloads.player.ui.player.clearImportedPlayerSubtitles(getApplication())
                clearGeneratedTitleListings(getApplication(), tree)
                check(PreferredLocalEditionStore(getApplication(), tree).clear()) { "Unable to clear selected local version preferences" }
                check(LocalEpisodeEditionStore(getApplication(), tree).clear()) { "Unable to clear local episode version associations" }
                check(LocalOpeningIntervalStore(getApplication(), tree).clear()) { "Unable to clear local opening intervals" }
                LocalVideoArtworkCache.clearForTree(getApplication(), tree)
                access.forget()
                ResumeShelfFrames.clearTree(getApplication(), tree)
                if (ticket == folderGeneration) {
                    pendingForgetTree = null
                    mutableFolder.value = FolderUiState(busy = false)
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                if (ticket == folderGeneration) mutableFolder.value =
                    FolderUiState(busy = false, error = true, forgetFailed = true)
            }
        }
    }

    private fun updateFolder(scanOnLoad: LibraryLoadScan, action: suspend () -> LocalFolder?) {
        val previousTree = folder.value.folder?.tree
        val ticket = ++folderGeneration
        viewModelScope.launch {
            mutableFolder.value = mutableFolder.value.copy(busy = true, error = false)
            try {
                val selected = action()
                if (ticket == folderGeneration) {
                    if (selected?.tree != previousTree) {
                        closePlayback()
                        resumeLoadGeneration++
                        resumeLoadJob?.cancel()
                        resumeLoadTree = null
                        resumeLoadMedia = null
                        mutableResumeCatalogue.value = ResumeCatalogueSnapshot()
                        hiddenLoadGeneration++
                        hiddenLoadJob?.cancel()
                        mutableHiddenLibrary.value = HiddenLibraryState()
                        if (previousTree != null) {
                            clearGeneratedTitleListings(getApplication(), previousTree)
                            LocalVideoArtworkCache.clearForTree(getApplication(), previousTree)
                            ResumeShelfFrames.clearTree(getApplication(), previousTree)
                        }
                    }
                    session.select(selected?.tree, scanOnLoad)
                    mutableFolder.value = FolderUiState(folder = selected, busy = false)
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                if (ticket == folderGeneration) {
                    mutableFolder.value = mutableFolder.value.copy(
                        busy = false, error = true, unsupported = failure is UnsupportedFolderException,
                        reconnectRequired = failure is SecurityException || failure is UnsupportedFolderException,
                    )
                }
            }
        }
    }
}
