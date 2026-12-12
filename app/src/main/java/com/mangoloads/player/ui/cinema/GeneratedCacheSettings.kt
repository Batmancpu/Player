package com.mangoloads.player.ui.cinema

import android.text.format.Formatter
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import com.mangoloads.player.R
import com.mangoloads.player.ui.library.GeneratedCacheUsage
import com.mangoloads.player.ui.library.LocalVideoArtworkCache
import com.mangoloads.player.ui.library.ResumeShelfFrames
import com.mangoloads.player.ui.library.clearGeneratedTitleListings
import com.mangoloads.player.ui.library.generatedTitleMetadataUsage
import kotlinx.coroutines.launch

internal const val CLEAR_GENERATED_THUMBNAILS = "player-clear-generated-thumbnails"
internal const val CLEAR_GENERATED_RESUME_IMAGES = "player-clear-generated-resume-images"
internal const val CLEAR_GENERATED_METADATA = "player-clear-generated-metadata"

/** This composable only exists while its settings row is visible. */
@Composable
internal fun GeneratedCacheSettings(tree: String) = key(tree) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var artwork by remember { mutableStateOf<GeneratedCacheUsage?>(null) }
    var resume by remember { mutableStateOf<GeneratedCacheUsage?>(null) }
    var metadata by remember { mutableStateOf<GeneratedCacheUsage?>(null) }
    var clearing by remember { mutableStateOf(false) }

    LaunchedEffect(context) {
        artwork = LocalVideoArtworkCache.usageForTree(context, tree)
        resume = ResumeShelfFrames.usageForTree(context, tree)
        metadata = generatedTitleMetadataUsage(context, tree)
    }

    fun clear(action: suspend () -> Unit) {
        if (clearing) return
        clearing = true
        scope.launch {
            try {
                action()
            } finally {
                clearing = false
            }
        }
    }

    CinemaSettingsGroup(stringResource(R.string.generated_cache_title)) {
        GeneratedCacheEntry(
            stringResource(R.string.generated_cache_artwork),
            stringResource(R.string.generated_cache_clear_artwork),
            artwork,
            CLEAR_GENERATED_THUMBNAILS,
            canClear = !clearing,
        ) {
            clear {
                LocalVideoArtworkCache.clearForTree(context, tree)
                artwork = LocalVideoArtworkCache.usageForTree(context, tree)
            }
        }
        HorizontalDivider(Modifier.padding(start = 16.dp))
        GeneratedCacheEntry(
            stringResource(R.string.generated_cache_resume),
            stringResource(R.string.generated_cache_clear_resume),
            resume,
            CLEAR_GENERATED_RESUME_IMAGES,
            canClear = !clearing,
        ) {
            clear {
                ResumeShelfFrames.clearTree(context, tree)
                resume = ResumeShelfFrames.usageForTree(context, tree)
            }
        }
        HorizontalDivider(Modifier.padding(start = 16.dp))
        GeneratedCacheEntry(
            stringResource(R.string.generated_cache_metadata),
            stringResource(R.string.generated_cache_clear_metadata),
            metadata,
            CLEAR_GENERATED_METADATA,
            canClear = !clearing,
            usageResource = R.plurals.generated_cache_metadata_usage,
        ) {
            clear {
                clearGeneratedTitleListings(context, tree)
                metadata = generatedTitleMetadataUsage(context, tree)
            }
        }
        Text(
            stringResource(R.string.generated_cache_description),
            Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun GeneratedCacheEntry(
    title: String,
    clearLabel: String,
    usage: GeneratedCacheUsage?,
    buttonTag: String,
    canClear: Boolean,
    usageResource: Int = R.plurals.generated_cache_usage,
    onClear: () -> Unit,
) {
    val context = LocalContext.current
    Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp)) {
        Text(title, style = MaterialTheme.typography.bodyLarge)
        val description = if (usage == null) stringResource(R.string.generated_cache_reading) else
            pluralStringResource(
                usageResource, usage.files, usage.files,
                Formatter.formatShortFileSize(context, usage.bytes),
            )
        Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        TextButton(
            onClick = onClear,
            enabled = canClear && (usage?.files ?: 0) > 0,
            modifier = Modifier.testTag(buttonTag).semantics { testTagsAsResourceId = true },
        ) { Text(clearLabel) }
    }
}
