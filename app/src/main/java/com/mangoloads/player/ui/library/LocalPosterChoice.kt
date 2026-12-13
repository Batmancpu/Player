package com.mangoloads.player.ui.library

import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import java.security.MessageDigest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

private fun preferencesForPosters(context: Context, tree: String): SharedPreferences =
    context.applicationContext.getSharedPreferences(
        "manual_posters_" + LocalVideoArtworkCache.treeCachePrefix(tree), Context.MODE_PRIVATE,
    )

// The record stores an opaque token, not a path/URI to open or export.
internal fun localPosterToken(uri: Uri): String = MessageDigest.getInstance("SHA-256")
    .digest(uri.toString().encodeToByteArray()).joinToString("") { "%02x".format(it) }

/** Match only against already validated current candidates, never decode storage text directly. */
internal fun preferPinnedLocalPoster(candidates: List<Uri>, token: String?): List<Uri> {
    if (token == null) return candidates
    val chosen = candidates.firstOrNull { localPosterToken(it) == token } ?: return candidates
    return listOf(chosen) + candidates.filterNot { it == chosen }
}

internal suspend fun localPosterOptions(resolver: LocalArtworkResolver, title: LocalTitle): List<Uri> {
    val eligible = resolver.findSidecarArtworkChoices(title, LocalArtworkRole.POSTER)
    val portraits = resolver.findHeroPosterCandidates(title, preferTextless = false)
        .filter { isPortraitArtwork(it.width, it.height) }.map { it.uri }.toSet()
    return eligible.filter { it in portraits }
}

internal suspend fun setLocalPoster(
    context: Context, tree: String, title: LocalTitle, choice: Uri?,
): Boolean = withContext(Dispatchers.IO) {
    val access = AndroidFolderAccessStore(context)
    if (!access.isReadableSelection(tree)) return@withContext false
    if (choice != null) {
        val resolver = LocalArtworkResolver.create(context, tree) ?: return@withContext false
        if (choice !in localPosterOptions(resolver, title)) return@withContext false
    }
    if (!access.isReadableSelection(tree)) return@withContext false
    currentCoroutineContext().ensureActive()
    val edit = preferencesForPosters(context, tree).edit()
    if (choice == null) edit.remove(title.key) else edit.putString(title.key, localPosterToken(choice))
    edit.commit()
}

@Composable
internal fun rememberLocalPosterToken(tree: String, titleKey: String): String? {
    val context = LocalContext.current
    val prefs = remember(context, tree) { preferencesForPosters(context, tree) }
    return key(prefs, titleKey) {
        var revision by remember { mutableIntStateOf(0) }
        DisposableEffect(prefs, titleKey) {
            val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, changed ->
                if (changed == null || changed == titleKey) revision++
            }
            prefs.registerOnSharedPreferenceChangeListener(listener)
            onDispose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
        }
        produceState<String?>(null, revision) {
            value = withContext(Dispatchers.IO) { prefs.getString(titleKey, null) }
        }.value
    }
}
