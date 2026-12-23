package com.mangoloads.player.ui.water.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mangoloads.player.ui.water.core.LocalWaterColors
import com.mangoloads.player.ui.water.core.WaterShapes

@Composable
fun WaterBadge(
    modifier: Modifier = Modifier,
    label: String? = null,
    containerColor: Color = LocalWaterColors.current.destructive,
    contentColor: Color = Color.White,
) {
    if (label.isNullOrEmpty()) {
        Box(
            modifier = modifier
                .size(8.dp)
                .clip(WaterShapes.capsule)
                .background(containerColor),
        )
    } else {
        Box(
            modifier = modifier
                .widthIn(min = 17.dp, max = 56.dp)
                .clip(WaterShapes.capsule)
                .background(containerColor)
                .padding(horizontal = 4.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                color = contentColor,
                fontSize = 11.sp,
                lineHeight = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
