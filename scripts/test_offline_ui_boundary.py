import pathlib
import unittest

ROOT = pathlib.Path(__file__).resolve().parents[1]


class OfflineUiBoundaryTest(unittest.TestCase):
    def test_online_provider_code_credentials_and_routes_are_removed(self):
        source = ROOT / "app/src/main/java"
        self.assertFalse((source / "com/mangoloads/player/ui/metadata").exists())
        source_text = "\n".join(path.read_text(encoding="utf-8") for path in source.rglob("*.kt"))
        for forbidden in (
            "MetadataSettingsStore", "MetadataLookupController", "TmdbClient",
            "TMDB_READ_ACCESS_TOKEN", "api.themoviedb.org", "image.tmdb.org",
        ):
            self.assertNotIn(forbidden, source_text)
        build = (ROOT / "app/build.gradle.kts").read_text(encoding="utf-8")
        self.assertNotIn("TMDB_READ_ACCESS_TOKEN", build)
        self.assertNotIn("metadata_strings.xml", build)

    def test_legacy_provider_residue_cleanup_is_private_and_bounded(self):
        cleanup = (ROOT / "app/src/main/java/com/mangoloads/player/ui/privacy/LegacyProviderDataCleanup.kt").read_text()
        self.assertIn('"metadata-settings.bin"', cleanup)
        self.assertIn('"tmdb-artwork"', cleanup)
        self.assertIn('"com.mangoloads.player.metadata"', cleanup)
        self.assertIn("noBackupFilesDir", (ROOT / "app/src/main/java/com/mangoloads/player/MainActivity.kt").read_text() + cleanup)
        self.assertIn("Files.isSymbolicLink", cleanup)

    def test_hidden_title_state_is_only_a_tree_scoped_document_identity(self):
        index = (ROOT / "app/src/main/java/com/mangoloads/player/ui/library/OfflineLibraryIndex.kt").read_text()
        session = (ROOT / "app/src/main/java/com/mangoloads/player/ui/library/LibrarySession.kt").read_text()
        screen = (ROOT / "app/src/main/java/com/mangoloads/player/ui/library/LocalLibraryScreen.kt").read_text()
        strings = (ROOT / "app/src/main/res/values/strings.xml").read_text()
        hidden_entity = index.split("internal data class HiddenMedia(", 1)[1].split("\n)", 1)[0]
        self.assertIn('tableName = "hidden_media", primaryKeys = ["treeUri", "documentId"]', index)
        self.assertIn("val treeUri: String", hidden_entity)
        self.assertIn("val documentId: String", hidden_entity)
        self.assertNotIn("title:", hidden_entity)
        self.assertIn("version = 7", index)
        self.assertIn("MIGRATION_6_7", index)
        self.assertIn("MIGRATION_5_6", index)
        self.assertIn("removeReclassifiedHiddenVideos(root)", index)
        self.assertIn("AND media.mediaKind != 'VIDEO'", index)
        self.assertIn("toDiscovered(dao.visibleForTree(root))", index)
        self.assertIn("db.mediaDao().removeHiddenTree(treeUri.toString())", index)
        self.assertIn("fun mutate(action: suspend (String)", session)
        self.assertIn("isScanning || current.isMutating", session)
        self.assertIn("R.string.catalogue_hide_title_explanation", screen)
        self.assertIn("original video files and subtitles stay untouched", strings)
        self.assertIn("onRestoreTitle(title)", screen)
        for forbidden in ("DocumentsContract.deleteDocument", "DocumentsContract.renameDocument", "DocumentsContract.createDocument"):
            self.assertNotIn(forbidden, index + screen)

    def test_scan_reconciles_only_changed_rows_in_the_selected_tree(self):
        index = (ROOT / "app/src/main/java/com/mangoloads/player/ui/library/OfflineLibraryIndex.kt").read_text()
        self.assertIn("previous != next.copy(scanToken = previous.scanToken)", index)
        self.assertIn("if (changed.isNotEmpty())", index)
        self.assertIn("dao.upsert(changed)", index)
        self.assertIn("WHERE treeUri = :tree AND documentId IN (:ids)", index)
        self.assertIn("previousById.keys.chunked(SQLITE_SAFE_ID_CHUNK)", index)
        self.assertNotIn("scanToken != :token", index)

    def test_cold_refresh_stays_out_of_the_production_library_loading_gate(self):
        source = ROOT / "app/src/main/java/com/mangoloads/player/ui"
        vm = (source / "library/LibraryViewModel.kt").read_text()
        session = (source / "library/LibrarySession.kt").read_text()
        cinema = (source / "cinema/Cinema.kt").read_text()
        self.assertIn("fun restoreFolder() = updateFolder(LibraryLoadScan.AUTOMATIC)", vm)
        self.assertIn("LibraryLoadScan.VISIBLE) { access.connect(tree) }", vm)
        self.assertIn("isScanning = !silent, isRefreshing = silent", session)
        self.assertIn("loading = folderState.busy || library.isLoading || library.isScanning ||", cinema)
        self.assertIn("snapshot.tree != folder.tree", cinema)
        self.assertIn("snapshot.sourceMedia != library.media", cinema)
        self.assertIn("scanFailed = library.hasError,", cinema)

    def test_foreground_refresh_uses_activity_lifecycle_without_restoring_folder(self):
        source = ROOT / "app/src/main/java/com/mangoloads/player"
        activity = (source / "MainActivity.kt").read_text()
        vm = (source / "ui/library/LibraryViewModel.kt").read_text()
        self.assertIn("libraryModel.onLibraryForeground(SystemClock.elapsedRealtime())", activity)
        self.assertIn("libraryModel.onLibraryBackground(SystemClock.elapsedRealtime())", activity)
        foreground = vm.split("fun onLibraryForeground(", 1)[1].split("fun restoreFolder()", 1)[0]
        self.assertIn("session.onForeground", foreground)
        self.assertIn("active.loading || active.target != null", foreground)
        self.assertNotIn("updateFolder", foreground)

    def test_incomplete_sidecar_listing_does_not_overwrite_cached_fields(self):
        source = ROOT / "app/src/main/java/com/mangoloads/player/ui/library"
        artwork = (source / "LocalArtworkResolver.kt").read_text()
        listings = (source / "StoreListing.kt").read_text()
        siblings = artwork.split("private suspend fun siblings", 1)[1]
        self.assertEqual(siblings.count("requireCompleteArtworkListing(cursor)"), 2)
        self.assertIn("DocumentsContract.EXTRA_LOADING", artwork)
        self.assertIn("DocumentsContract.EXTRA_ERROR", artwork)
        self.assertIn("throw IOException", artwork)
        self.assertIn("catch (_: java.io.IOException)", listings)

    def test_release_contract_remains_network_free_and_documents_the_decision(self):
        manifest = (ROOT / "app/src/main/AndroidManifest.xml").read_text()
        audit = (ROOT / "docs/APPLE_TV_REFERENCE_AUDIT.md").read_text()
        self.assertIn("android.permission.INTERNET", manifest)
        self.assertIn("airplane mode", audit.lower())

    def test_local_decoder_extension_stays_pinned_and_content_only(self):
        build = (ROOT / "app/build.gradle.kts").read_text()
        playback = (ROOT / "app/src/main/java/com/mangoloads/player/ui/player/LocalPlayback.kt").read_text()
        self.assertIn('io.github.anilbeesetti:nextlib-media3ext:1.11.1-0.19.0', build)
        self.assertIn("NextRenderersFactory(context.applicationContext).setDecoderManager(decoderManager)", playback)
        self.assertIn("ContentDataSource(context.applicationContext)", playback)
        self.assertIn("FfmpegSubtitleExtractorsFactory(DefaultExtractorsFactory(), matroskaFlags = 0)", playback)
        self.assertIn("import androidx.media3.extractor.DefaultExtractorsFactory", playback)
        self.assertNotIn("import androidx.media3.exoplayer.source.DefaultExtractorsFactory", playback)
        self.assertIn("withFfmpegSubtitles(localDataSourceFactory)", playback)
        self.assertIn("FfmpegMediaSourceFactory(localDataSourceFactory)", playback)
        self.assertIn("usesFfmpegContainerExtractor(mediaItem.localConfiguration?.mimeType)", playback)
        self.assertIn("LocalMediaFileTypes.legacyContainerMimeType(displayName)", playback)
        media_types = (ROOT / "app/src/main/java/com/mangoloads/player/ui/library/LocalMediaFileTypes.kt").read_text()
        self.assertIn('"avi" to "video/x-msvideo"', media_types)
        self.assertIn('"divx" to "video/x-msvideo"', media_types)
        self.assertRegex(playback, r"internal fun createLocalPlaybackEngine\(\s*context: Context,\s*initialSubtitleDelayMs: Int = 0,\s*localSidecars: List<LocalPlaybackSubtitle> = emptyList\(\)")
        self.assertNotIn("HttpDataSource", playback)
        self.assertNotIn("DefaultDataSource", playback)

    def test_android_decoder_switch_fixture_imports_media3_media_item(self):
        playback_test = (ROOT / "app/src/androidTest/java/com/mangoloads/player/ui/library/LocalPlaybackAndroidTest.kt").read_text()
        self.assertIn("import androidx.media3.common.MediaItem", playback_test)
        self.assertIn('player.setMediaItem(MediaItem.Builder().setUri("content://com.mangoloads.player.synthetic/video").build())', playback_test)

    def test_synthetic_local_playback_runs_with_airplane_mode_enabled_and_restores_connectivity(self):
        playback_test = (ROOT / "app/src/androidTest/java/com/mangoloads/player/ui/library/OfflinePlaybackAndroidTest.kt").read_text()
        workflow = (ROOT / ".github/workflows/ci.yml").read_text()
        self.assertIn("cmd connectivity airplane-mode enable", playback_test)
        self.assertIn("cmd connectivity airplane-mode disable", playback_test)
        self.assertIn("Settings.Global.AIRPLANE_MODE_ON", playback_test)
        self.assertIn("localH264RendersAndPlaysWithAirplaneModeEnabled", playback_test)
        self.assertIn("-Pandroid.testInstrumentationRunnerArguments.notClass=com.mangoloads.player.ui.library.OfflinePlaybackAndroidTest", workflow)
        self.assertIn("-Pandroid.testInstrumentationRunnerArguments.class=com.mangoloads.player.ui.library.OfflinePlaybackAndroidTest", workflow)
        self.assertIn("offline_playback", workflow)

    def test_nextlib_native_notices_have_sources_and_final_apk_gate(self):
        notices = (ROOT / "THIRD_PARTY_NOTICES.md").read_text(encoding="utf-8")
        dependencies = (ROOT / "app/src/main/assets/licenses/DEPENDENCIES.md").read_text(encoding="utf-8")
        checker = (ROOT / "scripts/verify_native_license_assets.py").read_text(encoding="utf-8")
        workflow = (ROOT / ".github/workflows/ci.yml").read_text(encoding="utf-8")
        for filename in ("DAV1D-COPYING.txt", "FFMPEG-LGPL-2.1.txt"):
            self.assertTrue((ROOT / "app/src/main/assets/licenses" / filename).is_file())
            self.assertIn(filename, notices)
            self.assertIn(filename, dependencies)
            self.assertIn(filename, checker)
        self.assertFalse((ROOT / "app/src/main/assets/licenses/MBEDTLS-LICENSE.txt").exists())
        self.assertIn("FFmpeg 9.0.1→9.0.3", notices)
        self.assertIn("network protocols disabled", notices)
        self.assertIn("Verify release APK before signing", workflow)
        self.assertIn('python scripts/verify_native_license_assets.py "$apk"', workflow)


if __name__ == "__main__":
    unittest.main()
