package com.mangoloads.player.ui.cinema

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

private val BadgeSquircle = RoundedCornerShape(percent = 36)

internal fun seriesRatingScoreColor(
    rating: Double,
    isSeries: Boolean,
    defaultColor: Color = Color.White,
): Color = when {
    !isSeries -> defaultColor
    rating > 8.5 -> Color(0xFF34C759)
    rating < 7.5 -> Color.White
    else -> defaultColor
}

/**
 * Unified IMDb squircle badge: single continuous IMDb yellow capsule wrapping
 * black "IMDb" and crisp numeric score (e.g. "7.8", never "/10").
 */
@Composable
internal fun ImdbSquircleBadge(
    rating: Float,
    modifier: Modifier = Modifier,
    scoreColor: Color = Color.White,
) {
    Row(
        modifier = modifier
            .heightIn(min = 24.dp)
            .clip(BadgeSquircle)
            .background(Color(0xFFF5C518))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = "IMDb",
            maxLines = 1,
            softWrap = false,
            style = TextStyle(
                color = Color(0xFF000000),
                fontSize = 13.sp,
                lineHeight = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.SansSerif,
                letterSpacing = (-0.3).sp,
                platformStyle = PlatformTextStyle(includeFontPadding = false),
                lineHeightStyle = LineHeightStyle(
                    alignment = LineHeightStyle.Alignment.Center,
                    trim = LineHeightStyle.Trim.Both,
                ),
            ),
        )
        Text(
            text = String.format(Locale.US, "%.1f", rating),
            maxLines = 1,
            softWrap = false,
            style = TextStyle(
                color = scoreColor,
                fontSize = 13.sp,
                lineHeight = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.SansSerif,
                platformStyle = PlatformTextStyle(includeFontPadding = false),
                lineHeightStyle = LineHeightStyle(
                    alignment = LineHeightStyle.Alignment.Center,
                    trim = LineHeightStyle.Trim.Both,
                ),
            ),
        )
    }
}

@Composable
internal fun RottenTomatoesSquircleBadge(
    score: Int,
    state: String = "fresh",
    modifier: Modifier = Modifier,
) {
    val bg = if (state == "rotten") Color(0xFF4E8A3E) else Color(0xFFFA320A)
    Row(
        modifier = modifier
            .height(22.dp)
            .clip(BadgeSquircle)
            .background(bg)
            .padding(horizontal = 7.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.9f)),
        )
        Text(
            text = "$score%",
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.2).sp,
        )
    }
}

@Composable
internal fun MetacriticSquircleBadge(
    score: Int,
    modifier: Modifier = Modifier,
) {
    val (bg, fg) = when {
        score >= 61 -> Color(0xFF54B948) to Color.White
        score >= 40 -> Color(0xFFF5C518) to Color.Black
        else -> Color(0xFFE53935) to Color.White
    }
    Row(
        modifier = modifier
            .height(22.dp)
            .clip(BadgeSquircle)
            .background(bg)
            .padding(horizontal = 7.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text("M", color = fg.copy(alpha = 0.85f), fontSize = 12.sp, fontWeight = FontWeight.Black)
        Text("$score", color = fg, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
internal fun LetterboxdSquircleBadge(
    rating: Float,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .height(22.dp)
            .clip(BadgeSquircle)
            .background(Color(0xFF1C242C))
            .border(0.75.dp, Color.White.copy(alpha = 0.14f), BadgeSquircle)
            .padding(horizontal = 7.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy((-2).dp)) {
            Box(Modifier.size(6.dp).clip(CircleShape).background(Color(0xFFFF8000)))
            Box(Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF00E054)))
            Box(Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF40BCF4)))
        }
        Text(
            text = String.format(Locale.US, "%.1f", rating),
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold,
        )
    }
}
