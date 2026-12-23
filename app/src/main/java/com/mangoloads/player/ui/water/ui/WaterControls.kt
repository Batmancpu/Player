package com.mangoloads.player.ui.water.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.mangoloads.player.ui.water.core.LocalReduceMotion
import com.mangoloads.player.ui.water.core.LocalWaterColors
import com.mangoloads.player.ui.water.core.WaterShapes

/**
 * Non-glass skeleton switch matching Water resting geometry:
 * track 63x28.dp, thumb 37x24.dp, travel 22.dp, on #30D158, off #59595E.
 */
@Composable
fun WaterSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = LocalWaterColors.current
    val reduceMotion = LocalReduceMotion.current

    val trackColor by animateColorAsState(
        targetValue = if (checked) colors.switchOn else colors.switchTrackOff,
        animationSpec = if (reduceMotion) snap() else spring(stiffness = 500f),
        label = "waterSwitchTrack",
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 22.dp else 0.dp,
        animationSpec = if (reduceMotion) snap() else spring(dampingRatio = 0.85f, stiffness = 480f),
        label = "waterSwitchThumb",
    )

    Box(
        modifier = modifier
            .width(63.dp)
            .height(28.dp)
            .alpha(if (enabled) 1f else 0.45f)
            .clip(WaterShapes.capsule)
            .background(trackColor)
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
            .padding(2.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .width(37.dp)
                .height(24.dp)
                .clip(WaterShapes.capsule)
                .background(Color.White),
        )
    }
}

@Composable
fun WaterActivityIndicator(
    modifier: Modifier = Modifier,
    color: Color = LocalWaterColors.current.secondaryContent,
) {
    CircularProgressIndicator(
        modifier = modifier.size(20.dp),
        color = color,
        strokeWidth = 2.dp,
    )
}
