package com.mangoloads.player.ui.water.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mangoloads.player.ui.water.core.IosPageHorizontalPadding
import com.mangoloads.player.ui.water.core.IosTopToolbarActionGap
import com.mangoloads.player.ui.water.core.LocalWaterColors
import com.mangoloads.player.ui.water.core.LocalWaterTextStyles
import com.mangoloads.player.ui.water.icons.LocalSfToolbarSymbols
import com.mangoloads.player.ui.water.icons.WaterIcon
import com.mangoloads.player.ui.water.icons.WaterSymbol

enum class WaterTopBarStyle {
    LargeTitle,
    CompactLargeTitle,
    Default,
    TwoLine,
    TwoLineLeading,
}

object WaterToolbarDefaults {
    val Height: Dp = 62.dp
    val InnerRowHeight: Dp = 54.dp
    val ControlHeight: Dp = 44.dp
    val VerticalPadding: Dp = 9.dp
    val ActionGap: Dp = IosTopToolbarActionGap
    val HorizontalMargin: Dp = IosPageHorizontalPadding
}

/**
 * Toolbar title with horizontal fade mask and marquee for overflowing labels.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun WaterToolbarTitle(
    title: String,
    modifier: Modifier = Modifier,
    color: Color = LocalWaterColors.current.content,
) {
    val styles = LocalWaterTextStyles.current
    Text(
        text = title,
        style = styles.headline,
        color = color,
        maxLines = 1,
        overflow = TextOverflow.Clip,
        modifier = modifier
            .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
            .drawWithContent {
                drawContent()
                val fadePx = 14.dp.toPx()
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color.Transparent, Color.Black, Color.Black, Color.Transparent),
                        startX = 0f,
                        endX = size.width,
                    ),
                    blendMode = BlendMode.DstIn,
                )
            }
            .basicMarquee(
                iterations = Int.MAX_VALUE,
                repeatDelayMillis = 1800,
                initialDelayMillis = 650,
            ),
    )
}

@Composable
fun WaterTopBar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    style: WaterTopBarStyle = WaterTopBarStyle.Default,
    collapseProgress: Float = 1f,
    onBack: (() -> Unit)? = null,
    leadingActions: (@Composable () -> Unit)? = null,
    trailingActions: (@Composable () -> Unit)? = null,
) {
    val colors = LocalWaterColors.current
    val styles = LocalWaterTextStyles.current
    val clampedProgress = collapseProgress.coerceIn(0f, 1f)

    CompositionLocalProvider(LocalSfToolbarSymbols provides true) {
        when (style) {
            WaterTopBarStyle.LargeTitle -> {
                Column(
                    modifier = modifier
                        .fillMaxWidth()
                        .padding(horizontal = WaterToolbarDefaults.HorizontalMargin, vertical = 10.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(WaterToolbarDefaults.InnerRowHeight),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Box(contentAlignment = Alignment.CenterStart) {
                            leadingActions?.invoke()
                        }
                        Box(contentAlignment = Alignment.CenterEnd) {
                            trailingActions?.invoke()
                        }
                    }
                    Column(
                        modifier = Modifier
                            .offset(y = (-10).dp)
                            .alpha(clampedProgress)
                            .graphicsLayer {
                                val s = 0.92f + 0.08f * clampedProgress
                                scaleX = s
                                scaleY = s
                            },
                    ) {
                        Text(
                            text = title,
                            style = styles.largeTitle,
                            color = colors.content,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (!subtitle.isNullOrBlank()) {
                            Text(
                                text = subtitle,
                                style = styles.subheadline,
                                color = colors.secondaryContent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            WaterTopBarStyle.CompactLargeTitle -> {
                Row(
                    modifier = modifier
                        .fillMaxWidth()
                        .height(WaterToolbarDefaults.InnerRowHeight)
                        .padding(horizontal = WaterToolbarDefaults.HorizontalMargin),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = title,
                        style = styles.largeTitle,
                        color = colors.content,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(WaterToolbarDefaults.ActionGap))
                    Box(contentAlignment = Alignment.CenterEnd) {
                        trailingActions?.invoke()
                    }
                }
            }

            WaterTopBarStyle.Default,
            WaterTopBarStyle.TwoLine,
            WaterTopBarStyle.TwoLineLeading -> {
                BoxWithConstraints(
                    modifier = modifier
                        .fillMaxWidth()
                        .height(WaterToolbarDefaults.InnerRowHeight)
                        .padding(horizontal = WaterToolbarDefaults.HorizontalMargin),
                ) {
                    Box(
                        modifier = Modifier.align(Alignment.CenterStart),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        if (leadingActions != null) {
                            leadingActions()
                        } else if (onBack != null) {
                            WaterIconButton(onClick = onBack) {
                                WaterIcon(
                                    symbol = WaterSymbol.ChevronLeft,
                                    contentDescription = "Back",
                                )
                            }
                        }
                    }

                    val titleAlign = if (style == WaterTopBarStyle.TwoLineLeading) {
                        Alignment.CenterStart
                    } else {
                        Alignment.Center
                    }
                    val startPad = if (onBack != null || leadingActions != null) 56.dp else 0.dp
                    val endPad = if (trailingActions != null) 56.dp else 0.dp

                    Box(
                        modifier = Modifier
                            .align(titleAlign)
                            .padding(start = startPad, end = endPad),
                    ) {
                        if (style == WaterTopBarStyle.Default) {
                            WaterToolbarTitle(title = title)
                        } else {
                            Column(
                                horizontalAlignment = if (style == WaterTopBarStyle.TwoLineLeading) {
                                    Alignment.Start
                                } else {
                                    Alignment.CenterHorizontally
                                },
                            ) {
                                Text(
                                    text = title,
                                    style = styles.subheadline.copy(fontWeight = FontWeight.SemiBold),
                                    color = colors.content,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (!subtitle.isNullOrBlank()) {
                                    Text(
                                        text = subtitle,
                                        style = styles.caption1,
                                        color = colors.secondaryContent,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }

                    if (trailingActions != null) {
                        Box(
                            modifier = Modifier.align(Alignment.CenterEnd),
                            contentAlignment = Alignment.CenterEnd,
                        ) {
                            trailingActions()
                        }
                    }
                }
            }
        }
    }
}
