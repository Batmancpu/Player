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
 * Compact Apple TV-style rating pills for the About section.
 * Displays IMDb as a crisp gold pill alongside RT, Audience, Metacritic, Letterboxd, Trakt, or TMDB.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun AdaptiveRatingsBento(
    ratings: List<RatingCardItem>,
    awardsText: String? = null,
    modifier: Modifier = Modifier,
) {
    if (ratings.isEmpty() && awardsText.isNullOrBlank()) return
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (ratings.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ratings.forEach { item ->
                    RatingPill(item)
                }
            }
        }
        if (!awardsText.isNullOrBlank()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFF5C518).copy(alpha = 0.14f))
                    .border(0.75.dp, Color(0xFFF5C518).copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 7.dp),
            ) {
                Text(
                    text = awardsText,
                    color = Color(0xFFFCE28B),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                )
            }
        }
    }
}

@Composable
private fun RatingPill(item: RatingCardItem) {
    val isImdb = item.source.equals("IMDb", ignoreCase = true)
    val bg = if (isImdb) Color(0xFFF5C518) else item.accentColor.copy(alpha = 0.18f)
    val border = if (isImdb) Color(0xFFF5C518) else item.accentColor.copy(alpha = 0.45f)
    val labelColor = if (isImdb) Color(0xFF141414) else item.accentColor
    val valueColor = if (isImdb) Color(0xFF141414) else Color.White
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(percent = 50))
            .background(bg)
            .border(0.75.dp, border, RoundedCornerShape(percent = 50))
            .padding(horizontal = 11.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Text(
            text = item.source.uppercase(Locale.US),
            color = labelColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.4.sp,
        )
        Text(
            text = item.scoreText,
            color = valueColor,
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold,
        )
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
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(percent = 36))
                    .background(tint.copy(alpha = 0.16f))
                    .border(0.75.dp, tint.copy(alpha = 0.45f), RoundedCornerShape(percent = 36))
                    .clickable(role = androidx.compose.ui.semantics.Role.Button) { onSelectEpisode(ep.episodeNumber) }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center,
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
