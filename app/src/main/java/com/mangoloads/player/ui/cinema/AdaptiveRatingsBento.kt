package com.mangoloads.player.ui.cinema

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

internal data class RatingCardItem(
    val source: String,
    val scoreText: String,
    val subtitle: String? = null,
    val accentColor: Color = Color(0xFFF5C518),
    val scoreColor: Color = Color.White,
    val voteCount: Long? = null,
    val snapshotDate: String? = null,
    val detailNote: String? = null,
)

internal data class EpisodeRatingPill(
    val episodeNumber: Int,
    val rating: Float,
)

/**
 * Smart adaptive rating bento grid (Details Screen):
 * 1 -> full width, 2 -> 2 equal, 3 -> 3 equal, 4 -> 2x2, 5 -> 2 top + 3 bottom, 6+ -> balanced 3-col rows.
 * Renders nothing if ratings list is empty.
 */
@Composable
internal fun AdaptiveRatingsBento(
    ratings: List<RatingCardItem>,
    awardsText: String? = null,
    modifier: Modifier = Modifier,
) {
    if (ratings.isEmpty() && awardsText.isNullOrBlank()) return
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        when (ratings.size) {
            0 -> Unit
            1 -> RatingBentoTile(ratings[0], Modifier.fillMaxWidth())
            2 -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RatingBentoTile(ratings[0], Modifier.weight(1f))
                RatingBentoTile(ratings[1], Modifier.weight(1f))
            }
            3 -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ratings.forEach { RatingBentoTile(it, Modifier.weight(1f)) }
            }
            4 -> {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RatingBentoTile(ratings[0], Modifier.weight(1f))
                    RatingBentoTile(ratings[1], Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RatingBentoTile(ratings[2], Modifier.weight(1f))
                    RatingBentoTile(ratings[3], Modifier.weight(1f))
                }
            }
            5 -> {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RatingBentoTile(ratings[0], Modifier.weight(1f))
                    RatingBentoTile(ratings[1], Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RatingBentoTile(ratings[2], Modifier.weight(1f))
                    RatingBentoTile(ratings[3], Modifier.weight(1f))
                    RatingBentoTile(ratings[4], Modifier.weight(1f))
                }
            }
            else -> {
                ratings.chunked(3).forEach { rowItems ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        rowItems.forEach { RatingBentoTile(it, Modifier.weight(1f)) }
                    }
                }
            }
        }

        if (!awardsText.isNullOrBlank()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFF5C518).copy(alpha = 0.12f))
                    .border(0.75.dp, Color(0xFFF5C518).copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Text(
                    text = awardsText,
                    color = Color(0xFFFCE28B),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }
}

@Composable
private fun RatingBentoTile(
    item: RatingCardItem,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.06f))
            .border(0.75.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = item.source.uppercase(),
            color = item.accentColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp,
        )
        Text(
            text = item.scoreText,
            color = item.scoreColor,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
        )
        item.subtitle?.takeIf { it.isNotBlank() }?.let { sub ->
            Text(
                text = sub,
                color = Color(0xFF98989D),
                fontSize = 10.sp,
            )
        }
    }
}

/** Compact horizontal season episode-rating strip (e.g. "E01 · 8.3", "E10 · 9.6"). */
@Composable
internal fun SeasonEpisodeRatingStrip(
    episodes: List<EpisodeRatingPill>,
    onSelectEpisode: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (episodes.size < 2) return
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        episodes.forEach { ep ->
            val tint = when {
                ep.rating >= 9.0f -> Color(0xFFF5C518)
                ep.rating >= 8.0f -> Color(0xFF34C759)
                ep.rating >= 7.0f -> Color(0xFF8E8E93)
                else -> Color(0xFF636366)
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(percent = 36))
                    .background(tint.copy(alpha = 0.16f))
                    .border(0.75.dp, tint.copy(alpha = 0.45f), RoundedCornerShape(percent = 36))
                    .clickable { onSelectEpisode(ep.episodeNumber) }
                    .padding(horizontal = 10.dp, vertical = 5.dp),
            ) {
                Text(
                    text = String.format(Locale.US, "E%02d · %.1f", ep.episodeNumber, ep.rating),
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}
