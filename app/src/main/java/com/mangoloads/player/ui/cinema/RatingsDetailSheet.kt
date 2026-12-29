package com.mangoloads.player.ui.cinema

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.neoruaa.glasmio.icons.SfIcon
import io.github.neoruaa.glasmio.icons.SfSymbol
import io.github.neoruaa.glasmio.ui.GlasmioBottomSheet
import io.github.neoruaa.glasmio.ui.GlasmioSheetToolbarButton
import io.github.neoruaa.glasmio.ui.GlasmioSheetTopToolbar
import io.github.neoruaa.glasmio.ui.rememberGlasmioSheetState
import java.text.NumberFormat
import java.util.Locale

@Composable
internal fun RatingsDetailSheet(
    ratings: List<RatingCardItem>,
    awardsText: String?,
    onDismiss: () -> Unit,
) {
    val scroll = rememberScrollState()
    val blurRangePx = with(LocalDensity.current) { 56.dp.toPx() }.coerceAtLeast(1f)
    val blurProgress = (scroll.value / blurRangePx).coerceIn(0f, 1f)
    val sheetState = rememberGlasmioSheetState(skipPartiallyExpanded = true)
    com.mangoloads.player.ui.theme.PlayerSheetGlassColors {
    GlasmioBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        skipPartiallyExpanded = true,
        fitContent = true,
        title = "Ratings",
        topBarBlurProgress = blurProgress,
        topBar = {
            GlasmioSheetTopToolbar(
                title = "Ratings",
                actions = {
                    GlasmioSheetToolbarButton(onClick = onDismiss) {
                        SfIcon(
                            symbol = SfSymbol.Close,
                            contentDescription = "Close ratings",
                            size = 18.dp,
                            tint = Color.White,
                        )
                    }
                },
            )
        },
    ) {
        val topInset = io.github.neoruaa.glasmio.ui.LocalGlasmioSheetContentPadding.current.calculateTopPadding()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = topInset + 6.dp, start = 20.dp, end = 20.dp, bottom = 14.dp)
                .verticalScroll(scroll),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ratings.forEach { item ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.06f))
                        .border(0.75.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = item.source,
                            modifier = Modifier.weight(1f),
                            color = item.accentColor,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = item.scoreText,
                            color = item.scoreColor,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                    val details = buildList {
                        item.voteCount?.takeIf { it > 0L }?.let { votes ->
                            add("${NumberFormat.getIntegerInstance(Locale.US).format(votes)} votes")
                        }
                        item.snapshotDate?.takeIf { it.isNotBlank() }?.let { date ->
                            add("Snapshot $date")
                        }
                        item.detailNote?.takeIf { it.isNotBlank() }?.let { note ->
                            add(note)
                        }
                    }
                    if (details.isNotEmpty()) {
                        Text(
                            text = details.joinToString(" · "),
                            color = Color(0xFF98989D),
                            fontSize = 12.sp,
                        )
                    }
                }
            }

            awardsText?.takeIf { it.isNotBlank() }?.let { awards ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFF5C518).copy(alpha = 0.12f))
                        .border(0.75.dp, Color(0xFFF5C518).copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                ) {
                    Text(
                        text = awards,
                        color = Color(0xFFFCE28B),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
        }
    }
    }
}
