package com.mangoloads.player.ui.library

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal enum class HeroBranding { AUTOMATIC, SYSTEM_TITLE, PRINTED_TITLE }
internal enum class HeroCrop { CENTER, TOP, BOTTOM }
internal data class HeroPresentationOverride(
    val branding: HeroBranding = HeroBranding.AUTOMATIC,
    val crop: HeroCrop = HeroCrop.CENTER,
) {
    fun encode() = "${branding.name}|${crop.name}"
    companion object {
        fun decode(value: String?): HeroPresentationOverride {
            val parts = value?.split('|') ?: return HeroPresentationOverride()
            return HeroPresentationOverride(
                HeroBranding.entries.firstOrNull { it.name == parts.getOrNull(0) } ?: HeroBranding.AUTOMATIC,
                HeroCrop.entries.firstOrNull { it.name == parts.getOrNull(1) } ?: HeroCrop.CENTER,
            )
        }
    }
}

private fun heroPreferences(context: Context, tree: String) = context.applicationContext.getSharedPreferences(
    "hero_presentation_" + LocalVideoArtworkCache.treeCachePrefix(tree), Context.MODE_PRIVATE,
)

@Composable
internal fun rememberHeroPresentationOverride(tree: String, titleKey: String): HeroPresentationOverride {
    val context = LocalContext.current.applicationContext
    val prefs = remember(context, tree) { heroPreferences(context, tree) }
    return key(prefs, titleKey) {
        var revision by remember { mutableIntStateOf(0) }
        DisposableEffect(prefs, titleKey) {
            val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, changed ->
                if (changed == null || changed == titleKey) revision++
            }
            prefs.registerOnSharedPreferenceChangeListener(listener)
            onDispose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
        }
        produceState(HeroPresentationOverride(), revision) {
            value = withContext(Dispatchers.IO) { HeroPresentationOverride.decode(prefs.getString(titleKey, null)) }
        }.value
    }
}

internal suspend fun saveHeroPresentationOverride(
    context: Context, tree: String, titleKey: String, value: HeroPresentationOverride,
): Boolean = withContext(Dispatchers.IO) {
    if (!AndroidFolderAccessStore(context).isReadableSelection(tree)) return@withContext false
    heroPreferences(context, tree).edit().putString(titleKey, value.encode()).commit()
}
