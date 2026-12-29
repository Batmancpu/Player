package com.mangoloads.player.ui.cinema

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.mangoloads.player.ui.library.EpisodeListing
import com.mangoloads.player.ui.theme.PlayerSheetGlassColors
import io.github.neoruaa.glasmio.glass.GlassEmphasis
import io.github.neoruaa.glasmio.ui.GlasmioBottomSheet
import io.github.neoruaa.glasmio.ui.GlasmioButton
import io.github.neoruaa.glasmio.ui.GlasmioButtonSize
import io.github.neoruaa.glasmio.ui.GlasmioSheetValue
import io.github.neoruaa.glasmio.ui.LocalGlasmioSheetContentPadding
import io.github.neoruaa.glasmio.ui.rememberGlasmioSheetState

/** Draggable half-sheet displaying full episode still, synopsis, runtime, and actions. */
@Composable
internal fun EpisodeDetailsSheet(
    season: Int,
    number: Int,
    episode: EpisodeListing?,
    image: Any?,
    durationMs: Long?,
    watched: Boolean,
    onDismiss: () -> Unit,
    onPlay: (() -> Unit)?,
    onToggleWatched: (() -> Unit)?,
    onFiles: () -> Unit,
) {
    val sheetState = rememberGlasmioSheetState(
        skipPartiallyExpanded = false,
        initialValue = GlasmioSheetValue.Medium,
    )
    val scroll = rememberScrollState()
    val minutes = durationMs?.takeIf { it >= 60_000 }?.div(60_000) ?: episode?.durationMinutes?.toLong()

    PlayerSheetGlassColors {
        GlasmioBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = sheetState,
            skipPartiallyExpanded = false,
            fitContent = false,
            title = episode?.name?.takeIf(String::isNotBlank) ?: "Episode $number",
        ) {
            val topInset = LocalGlasmioSheetContentPadding.current.calculateTopPadding()
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(scroll)
                    .navigationBarsPadding()
                    .padding(start = 20.dp, end = 20.dp, top = topInset, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Ink),
                ) {
                    AsyncImage(
                        model = image,
                        contentDescription = null,
                        modifier = Modifier.matchParentSize(),
                        contentScale = ContentScale.Crop,
                    )
                    Box(
                        Modifier.matchParentSize().background(
                            Brush.verticalGradient(0f to Color.Transparent, 0.65f to Color.Transparent, 1f to Ink.copy(alpha = 0.72f)),
                        ),
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        "Season $season · Episode $number",
                        color = Muted,
                        style = MaterialTheme.typography.labelLarge,
                    )
                    minutes?.let {
                        Text("· $it min", color = Muted, style = MaterialTheme.typography.labelLarge)
                    }
                    if (watched) {
                        Box(
                            Modifier.clip(RoundedCornerShape(50))
                                .background(Color.White.copy(alpha = 0.14f))
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                        ) {
                            Text("Watched", color = Color.White, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
                Text(
                    episode?.name?.takeIf(String::isNotBlank) ?: "Episode $number",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                )
                episode?.synopsis?.takeIf(String::isNotBlank)?.let { synopsis ->
                    Text(
                        synopsis,
                        color = Color.White.copy(alpha = 0.88f),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (onPlay != null) {
                        GlasmioButton(
                            onClick = { onDismiss(); onPlay() },
                            emphasis = GlassEmphasis.Prominent,
                            size = GlasmioButtonSize.Large,
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text("Play Episode") }
                    }
                    if (onToggleWatched != null) {
                        GlasmioButton(
                            onClick = { onToggleWatched() },
                            size = GlasmioButtonSize.Large,
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text(if (watched) "Mark unwatched" else "Mark watched") }
                    }
                    GlasmioButton(
                        onClick = { onDismiss(); onFiles() },
                        size = GlasmioButtonSize.Large,
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("Show all episode files") }
                }
            }
        }
    }
}
