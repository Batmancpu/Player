import pathlib
import unittest

ROOT = pathlib.Path(__file__).resolve().parents[1]


class LocalArtworkContractTest(unittest.TestCase):
    def test_local_artwork_only_queries_granted_sibling_images(self):
        source = (ROOT / "app/src/main/java/com/mangoloads/player/ui/library/LocalArtworkResolver.kt").read_text()
        screen = (ROOT / "app/src/main/java/com/mangoloads/player/ui/library/LocalLibraryScreen.kt").read_text()
        self.assertIn("persistedUriPermissions", source)
        self.assertIn("buildChildDocumentsUriUsingTree", source)
        self.assertIn("isChildDocument", source)
        self.assertIn("readSafCursor", source)
        self.assertIn("MAX_SIBLING_ENTRIES", source)
        self.assertIn("LocalArtworkMatcher.choose", source)
        self.assertIn("LocalArtworkResolver.create(context, folder.tree)", screen)
        self.assertIn("findBackdrop(title)", screen)
        self.assertNotRegex(source, r"(?i)https?://")
        self.assertNotIn("openOutputStream", source)
        self.assertNotIn("deleteDocument", source)

    def test_filename_matching_is_exact_and_does_not_share_movie_generic_art(self):
        source = (ROOT / "app/src/main/java/com/mangoloads/player/ui/library/LocalArtworkResolver.kt").read_text()
        self.assertIn("imageStem == videoStem", source)
        self.assertIn("videoCount == 1 && imageStem in roleGenericNames", source)
        self.assertIn("!title.isSeries && videoCount == 1", source)
        test = (ROOT / "app/src/test/java/com/mangoloads/player/ui/library/LocalArtworkMatcherTest.kt").read_text()
        self.assertIn("doesNotApplyAnAmbiguousGenericPosterToMultipleMovies", test)
        self.assertIn("prefersExactAdjacentArtworkOverGenericCover", test)

    def test_backdrops_require_wide_filename_roles_and_avoid_portrait_poster_crop(self):
        source = (ROOT / "app/src/main/java/com/mangoloads/player/ui/library/LocalArtworkResolver.kt").read_text()
        self.assertIn('listOf("backdrop", "background", "fanart", "banner", "wide", "landscape")', source)
        self.assertIn("genericBackdropNames", source)
        self.assertIn("suspend fun findBackdrop(title: LocalTitle)", source)
        test = (ROOT / "app/src/test/java/com/mangoloads/player/ui/library/LocalArtworkMatcherTest.kt").read_text()
        self.assertIn("backdropRequiresAnExplicitWideArtNameAndPrefersExactTitle", test)
        self.assertIn("genericBackdropIsOnlySafeForAnUnambiguousSingleMovieFolder", test)

    def test_video_frame_fallback_is_read_only_private_and_bounded(self):
        android_test = (ROOT / "app/src/androidTest/java/com/mangoloads/player/ui/library/LocalPlaybackAndroidTest.kt").read_text()
        self.assertIn("localVideoArtworkUsesBoundedPrivateCacheAndLeavesSourceUnchanged() = runBlocking<Unit>", android_test)
        resolver = (ROOT / "app/src/main/java/com/mangoloads/player/ui/library/LocalArtworkResolver.kt").read_text()
        cache = (ROOT / "app/src/main/java/com/mangoloads/player/ui/library/LocalVideoArtworkCache.kt").read_text()
        self.assertIn("return LocalVideoArtworkCache.getOrCreate", resolver)
        self.assertIn("isChild(parentUri, videoUri)", resolver)
        self.assertIn("isChild(rootUri, videoUri)", resolver)
        self.assertIn("DocumentsContract.isChildDocument(resolver, parent, child)", resolver)
        self.assertIn('openAssetFileDescriptor(source, "r")', cache)
        self.assertIn("getScaledFrameAtTime", cache)
        self.assertIn("context.applicationContext.cacheDir", cache)
        self.assertIn("MAX_FRAME_WIDTH_PX = 480", cache)
        self.assertIn("MAX_FRAME_HEIGHT_PX = 720", cache)
        self.assertIn("MAX_CACHE_BYTES = 48L * 1024L * 1024L", cache)
        self.assertIn("MAX_CACHE_ENTRIES = 512", cache)
        self.assertIn("isCacheTemporary(temporary, expectedParent)", cache)
        self.assertIn("clearCacheEntriesForTree(directory, treeIdentity)", cache)
        self.assertIn("it.isDirectory && it.canonicalFile == it", cache)
        self.assertIn("file.name.startsWith(prefix)", cache)
        self.assertIn("file.isFile && file.canonicalFile == file", cache)
        self.assertIn("scopedCacheEntries(directory, treeIdentity)", cache)
        view_model = (ROOT / "app/src/main/java/com/mangoloads/player/ui/library/LibraryViewModel.kt").read_text()
        self.assertIn("LocalVideoArtworkCache.clearForTree(getApplication(), tree)", view_model)
        self.assertIn("LocalVideoArtworkCache.clearForTree(getApplication(), previousTree)", view_model)
        self.assertNotIn("INTERNET", cache)
        self.assertNotIn("openOutputStream", cache)
        self.assertNotIn("deleteDocument", cache)
        test = (ROOT / "app/src/androidTest/java/com/mangoloads/player/ui/library/LocalPlaybackAndroidTest.kt").read_text()
        self.assertIn("localVideoArtworkUsesBoundedPrivateCacheAndLeavesSourceUnchanged", test)

    def test_title_initial_remains_behind_pending_async_artwork(self):
        screen = (ROOT / "app/src/main/java/com/mangoloads/player/ui/cinema/Cinema.kt").read_text()
        artwork = screen.split("private fun CinemaArtwork(", 1)[1].split("private fun LocalTitle.caption()", 1)[0]
        fallback = artwork.index("title.title.take(1).uppercase()")
        image_request = artwork.index("if (image != null)")
        self.assertLess(fallback, image_request)
        self.assertIn("Modifier.clearAndSetSemantics { }", artwork)


if __name__ == "__main__":
    unittest.main()
