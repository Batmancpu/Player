package com.mangoloads.player.ui.cinema

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.mangoloads.player.ui.icons.PlayerGlyph
import com.mangoloads.player.ui.icons.PlayerGlyphIcon
import com.mangoloads.player.ui.library.EpisodeListing
import io.github.neoruaa.glasmio.glass.glasmioMenuAnchor
import io.github.neoruaa.glasmio.glass.rememberGlasmioMenuAnchorState
import io.github.neoruaa.glasmio.ui.GlasmioMenu
import io.github.neoruaa.glasmio.ui.GlasmioMenuItem

/** All siblings reserve the same scaled typography slots, including absent facts. */
@Composable
internal fun EpisodeCard(
    number: Int, episode: EpisodeListing?, image: Any?, width: Dp, durationMs: Long?,
    progress: Float?, onImageError: () -> Unit, onPositioned: (LayoutCoordinates) -> Unit,
    onPlay: (() -> Unit)?, onFiles: () -> Unit,
    menuBackdrop: io.github.neoruaa.glasmio.glass.render.Backdrop = io.github.neoruaa.glasmio.glass.render.backdrops.emptyBackdrop(),
) {
    val density = LocalDensity.current
    val labelHeight = with(density) { 20.sp.toDp() }.coerceAtLeast(24.dp)
    val titleHeight = with(density) { 24.sp.toDp() } * 2
    val plotHeight = with(density) { 18.sp.toDp() } * 3
    val runtimeHeight = with(density) { 18.sp.toDp() }
    val imageHeight = width * (9f / 16f)
    var menu by remember { mutableStateOf(false) }
    val menuAnchor = rememberGlasmioMenuAnchorState()
    Column(Modifier.width(width).clip(RoundedCornerShape(14.dp)).background(Panel)
        .semantics { testTag = "cinema-episode-card"; testTagsAsResourceId = true }
        .then(if (onPlay != null) Modifier.clickable(role = Role.Button, onClick = onPlay) else Modifier)) {
        Box(Modifier.fillMaxWidth().height(imageHeight + 24.dp)
            .semantics { testTag = "cinema-episode-still"; testTagsAsResourceId = true }
            .onGloballyPositioned(onPositioned).background(Ink)) {
            AsyncImage(image, null, Modifier.matchParentSize(),
                contentScale = ContentScale.Crop, onError = { onImageError() })
            Box(Modifier.matchParentSize().background(Brush.verticalGradient(
                0f to Color.Transparent, .70f to Color.Transparent, 1f to Panel)))
            if (progress != null && progress > 0f) LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter).offset(y = (-24).dp).height(2.dp),
                color = Color.White, trackColor = Color.White.copy(alpha = .18f))
        }
        Column(Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, bottom = 12.dp)) {
            Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f).height(labelHeight), contentAlignment = Alignment.CenterStart) {
                    Text("Episode $number", color = Muted, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                }
                Box {
                    GlasmioMenu(
                        expanded = menu,
                        onExpandedChange = { menu = it },
                        itemCount = 1,
                        backdrop = menuBackdrop,
                        menuAnchorState = menuAnchor,
                        anchor = { onClick ->
                            IconButton(
                                onClick = onClick,
                                modifier = Modifier.size(48.dp).glasmioMenuAnchor(menuAnchor, onClick),
                            ) {
                                PlayerGlyphIcon(PlayerGlyph.MORE, "Episode actions")
                            }
                        },
                    ) { _, close ->
                        GlasmioMenuItem(
                            title = "Show all episode files",
                            onClick = { close(); onFiles() },
                        )
                    }
                }
            }
            Box(Modifier.fillMaxWidth().height(titleHeight)) {
                Text(episode?.name?.takeIf(String::isNotBlank) ?: "Episode $number",
                    style = MaterialTheme.typography.titleMedium.copy(lineHeight = 24.sp), maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            Box(Modifier.fillMaxWidth().height(plotHeight)) {
                episode?.synopsis?.let { Text(it, color = Muted, style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                    maxLines = 3, overflow = TextOverflow.Ellipsis) }
            }
            Box(Modifier.fillMaxWidth().height(runtimeHeight)) {
                val minutes = durationMs?.takeIf { it >= 60_000 }?.div(60_000) ?: episode?.durationMinutes?.toLong()
                minutes?.let { Text("$it min", color = Muted, style = MaterialTheme.typography.labelSmall) }
            }
        }
    }
}
