package com.mangoloads.player.ui.water.ui

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mangoloads.player.ui.water.core.CompactBottomControlIconSize
import com.mangoloads.player.ui.water.core.LocalReduceMotion
import com.mangoloads.player.ui.water.core.LocalWaterColors
import com.mangoloads.player.ui.water.core.LocalWaterTextStyles
import com.mangoloads.player.ui.water.core.MenuItemIconSize
import com.mangoloads.player.ui.water.core.NavigationBarContentInset
import com.mangoloads.player.ui.water.core.NavigationBarSurfaceHeight
import com.mangoloads.player.ui.water.core.WaterShapes
import com.mangoloads.player.ui.water.core.swipeBackExcluded
import com.mangoloads.player.ui.water.icons.WaterIcon
import com.mangoloads.player.ui.water.icons.WaterSymbol
import com.mangoloads.player.ui.water.surface.LocalWaterSurfaceRenderer
import com.mangoloads.player.ui.water.surface.WaterSurfaceSpec
import com.mangoloads.player.ui.water.surface.WaterSurfaceStyle

@Immutable
data class WaterTabItem(
    val id: String,
    val label: String,
    val symbol: WaterSymbol,
)

enum class WaterTabBarStyle {
    Portrait,
    Horizontal,
    TopTabs,
}

object WaterTabBarDefaults {
    val PortraitHeight: Dp = NavigationBarSurfaceHeight // 58.dp
    val HorizontalHeight: Dp = 44.dp
    val TopTabsHeight: Dp = 44.dp
    val ContentInset: Dp = NavigationBarContentInset // 4.dp
    val IndicatorHeight: Dp = 36.dp
    val MinItemWidth: Dp = 75.dp
}

/**
 * Isolated slot for the active tab indicator.
 * Skeleton implementation draws a simple sliding Capsule pill (no blob/lens/refraction).
 */
@Composable
fun WaterTabIndicatorSlot(
    selectedIndex: Int,
    itemCount: Int,
    modifier: Modifier = Modifier,
) {
    if (itemCount <= 0) return
    val colors = LocalWaterColors.current
    val reduceMotion = LocalReduceMotion.current
    val pillColor = if (colors.isDark) {
        colors.content.copy(alpha = 0.14f)
    } else {
        colors.accent.copy(alpha = 0.12f)
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val slotWidth = maxWidth / itemCount
        val targetOffset = slotWidth * selectedIndex.coerceIn(0, itemCount - 1)
        val animatedOffset by animateDpAsState(
            targetValue = targetOffset,
            animationSpec = if (reduceMotion) snap() else spring(dampingRatio = 0.85f, stiffness = 420f),
            label = "waterTabIndicatorOffset",
        )
        Box(
            modifier = Modifier
                .offset(x = animatedOffset)
                .width(slotWidth)
                .fillMaxHeight()
                .clip(WaterShapes.capsule)
                .background(pillColor),
        )
    }
}

@Composable
fun WaterTabBar(
    items: List<WaterTabItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    style: WaterTabBarStyle = WaterTabBarStyle.Portrait,
) {
    val colors = LocalWaterColors.current
    val styles = LocalWaterTextStyles.current
    val renderer = LocalWaterSurfaceRenderer.current

    val barHeight = when (style) {
        WaterTabBarStyle.Portrait -> WaterTabBarDefaults.PortraitHeight
        WaterTabBarStyle.Horizontal -> WaterTabBarDefaults.HorizontalHeight
        WaterTabBarStyle.TopTabs -> WaterTabBarDefaults.TopTabsHeight
    }

    renderer.Render(
        spec = WaterSurfaceSpec(
            shape = WaterShapes.capsule,
            style = WaterSurfaceStyle.Navigation,
        ),
        modifier = modifier
            .height(barHeight)
            .swipeBackExcluded(),
        onClick = null,
        onLongClick = null,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(WaterTabBarDefaults.ContentInset),
        ) {
            WaterTabIndicatorSlot(
                selectedIndex = selectedIndex,
                itemCount = items.size,
            )
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEachIndexed { index, item ->
                    val isSelected = index == selectedIndex
                    val tint = if (isSelected) colors.content else colors.secondaryContent
                    val interactionSource = remember { MutableInteractionSource() }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(WaterShapes.capsule)
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null,
                                onClick = { onSelect(index) },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        when (style) {
                            WaterTabBarStyle.Portrait -> {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                ) {
                                    WaterIcon(
                                        symbol = item.symbol,
                                        contentDescription = item.label,
                                        size = CompactBottomControlIconSize,
                                        tint = tint,
                                    )
                                }
                            }

                            WaterTabBarStyle.Horizontal -> {
                                Row(
                                    modifier = Modifier.padding(start = 8.dp, end = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                ) {
                                    WaterIcon(
                                        symbol = item.symbol,
                                        contentDescription = null,
                                        size = MenuItemIconSize,
                                        tint = tint,
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = item.label,
                                        style = styles.footnote,
                                        color = tint,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }

                            WaterTabBarStyle.TopTabs -> {
                                Text(
                                    text = item.label,
                                    style = styles.subheadline.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                    ),
                                    color = tint,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
