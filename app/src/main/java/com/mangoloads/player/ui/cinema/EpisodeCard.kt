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
import androidx.compose.ui.text.font.FontWeight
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
import io.github.neoruaa.glasmio.ui.GlasmioIconButton
import io.github.neoruaa.glasmio.ui.GlasmioMenu
import io.github.neoruaa.glasmio.ui.GlasmioMenuItem
import java.util.Locale

/** iPad Apple TV-style episode card with seamless still fade, bottom-left runtime, and compact … menu. */
@Composable
internal fun EpisodeCard(
    number: Int, episode: EpisodeListing?, image: Any?, width: Dp, durationMs: Long?,
    progress: Float?, onImageError: () -> Unit, onPositioned: (LayoutCoordinates) -> Unit,
    onPlay: (() -> Unit)?, onFiles: () -> Unit,
    menuBackdrop: io.github.neoruaa.glasmio.glass.render.Backdrop = io.github.neoruaa.glasmio.glass.render.backdrops.emptyBackdrop(),
    watched: Boolean = false,
    onPlayFromStart: (() -> Unit)? = onPlay,
    onDetails: (() -> Unit)? = null,
    onToggleWatched: (() -> Unit)? = null,
    onMenuExpandedChange: ((Boolean) -> Unit)? = null,
    cardColor: Color = Panel,
) {
    val density = LocalDensity.current
    val labelHeight = with(density) { 16.sp.toDp() }.coerceAtLeast(18.dp)
    val titleHeight = with(density) { 22.sp.toDp() } * 2
    val plotHeight = with(density) { 17.sp.toDp() } * 3
    val imageHeight = width * (9f / 16f)
    var menu by remember { mutableStateOf(false) }
    val menuAnchor = rememberGlasmioMenuAnchorState()
    val minutes = durationMs?.takeIf { it >= 60_000 }?.div(60_000) ?: episode?.durationMinutes?.toLong()

    Column(
        Modifier.width(width).clip(RoundedCornerShape(14.dp)).background(cardColor)
            .semantics { testTag = "cinema-episode-card"; testTagsAsResourceId = true }
            .then(if (onPlay != null) Modifier.clickable(role = Role.Button, onClick = onPlay) else Modifier),
    ) {
        Box(
            Modifier.fillMaxWidth().height(imageHeight)
                .semantics { testTag = "cinema-episode-still"; testTagsAsResourceId = true }
                .onGloballyPositioned(onPositioned).background(Ink),
        ) {
            AsyncImage(
                image,
                null,
                Modifier.matchParentSize(),
                contentScale = ContentScale.Crop,
                onError = { onImageError() },
            )
            Box(
                Modifier.matchParentSize().background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.58f to Color.Transparent,
                        1f to cardColor,
                    ),
                ),
            )
        }
        Column(
            Modifier.fillMaxWidth().padding(start = 14.dp, end = 10.dp, top = 6.dp, bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Box(Modifier.fillMaxWidth().heightIn(min = labelHeight), contentAlignment = Alignment.CenterStart) {
                Text(
                    "EPISODE $number".uppercase(Locale.ROOT),
                    color = Muted,
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.6.sp),
                    maxLines = 1,
                )
            }
            Box(Modifier.fillMaxWidth().heightIn(min = titleHeight)) {
                Text(
                    episode?.name?.takeIf(String::isNotBlank) ?: "Episode $number",
                    style = MaterialTheme.typography.titleMedium.copy(lineHeight = 22.sp, fontWeight = FontWeight.SemiBold),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Box(
                Modifier.fillMaxWidth().heightIn(min = plotHeight)
                    .then(if (onDetails != null) Modifier.clickable(role = Role.Button, onClick = onDetails) else Modifier),
            ) {
                episode?.synopsis?.let {
                    Text(
                        it,
                        color = Muted,
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 17.sp),
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Row(
                Modifier.fillMaxWidth().heightIn(min = 36.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    minutes?.let {
                        Text(
                            "$it min",
                            color = Muted,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                        )
                    }
                    if (watched) {
                        Box(
                            Modifier.clip(RoundedCornerShape(50))
                                .background(Color.White.copy(alpha = 0.14f))
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                        ) {
                            Text(
                                "Watched",
                                color = Color.White.copy(alpha = 0.85f),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                maxLines = 1,
                            )
                        }
                    }
                }
                val itemCount = 1 +
                    (if (onPlayFromStart != null) 1 else 0) +
                    (if (onDetails != null) 1 else 0) +
                    (if (onToggleWatched != null) 1 else 0)
                Box {
                    GlasmioMenu(
                        expanded = menu,
                        onExpandedChange = { expanded ->
                            menu = expanded
                            onMenuExpandedChange?.invoke(expanded)
                        },
                        itemCount = itemCount,
                        menuWidth = 216.dp,
                        backdrop = menuBackdrop,
                        menuAnchorState = menuAnchor,
                        anchor = { onClick ->
                            GlasmioIconButton(
                                onClick = onClick,
                                nativeNavigationFlex = true,
                                size = 36.dp,
                                modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                                    .glasmioMenuAnchor(menuAnchor, onClick),
                            ) {
                                PlayerGlyphIcon(PlayerGlyph.MORE, "Episode actions", tint = Muted)
                            }
                        },
                    ) { _, close ->
                        if (onPlayFromStart != null) {
                            GlasmioMenuItem(
                                title = "Play from start",
                                onClick = { close(); onPlayFromStart() },
                            )
                        }
                        if (onDetails != null) {
                            GlasmioMenuItem(
                                title = "Episode details",
                                onClick = { close(); onDetails() },
                            )
                        }
                        if (onToggleWatched != null) {
                            GlasmioMenuItem(
                                title = if (watched) "Mark unwatched" else "Mark watched",
                                onClick = { close(); onToggleWatched() },
                            )
                        }
                        GlasmioMenuItem(
                            title = "Show all episode files",
                            onClick = { close(); onFiles() },
                        )
                    }
                }
            }
            if (progress != null && progress in 0.01f..0.98f) {
                Box(
                    Modifier.fillMaxWidth()
                        .padding(end = 4.dp, top = 2.dp)
                        .height(3.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.16f)),
                ) {
                    Box(
                        Modifier.fillMaxHeight()
                            .fillMaxWidth(progress.coerceIn(0.01f, 0.98f))
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.85f)),
                    )
                }
            }
        }
    }
}
