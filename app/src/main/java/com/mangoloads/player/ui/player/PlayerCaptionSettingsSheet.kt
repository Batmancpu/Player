package com.mangoloads.player.ui.player

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.mangoloads.player.R
import com.mangoloads.player.ui.glass.liquidGlassOrFallback
import com.mangoloads.player.ui.glass.PlayerGlassSliderThumb
import com.mangoloads.player.ui.glass.PlayerUiSettingsStore
import com.mangoloads.player.ui.glass.playerSliderColors
import com.mangoloads.player.ui.theme.PlayerPalette
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PlayerCaptionSettingsSheet(
    textSize: Float,
    bottomPadding: Float,
    onTextSizeChange: (Float) -> Unit,
    onTextSizeChangeFinished: (Float) -> Unit,
    onBottomPaddingChange: (Float) -> Unit,
    onBottomPaddingChangeFinished: (Float) -> Unit,
    subtitleDelayMs: Int,
    onSubtitleDelayChange: (Int) -> Unit,
    onSubtitleDelayChangeFinished: (Int) -> Unit,
    onDismiss: () -> Unit,
    inline: Boolean = false,
    style: String = "System",
    onStyleChange: (String) -> Unit = {},
    onOpenDefaults: (() -> Unit)? = null,
) {
    var currentTextSize by remember(textSize) { mutableFloatStateOf(textSize) }
    var currentBottomPadding by remember(bottomPadding) { mutableFloatStateOf(bottomPadding) }
    var currentDelayMs by remember(subtitleDelayMs) { mutableIntStateOf(subtitleDelayMs) }
    val textSizeLabel = stringResource(R.string.player_caption_size)
    val positionLabel = stringResource(R.string.player_caption_position)
    val delayLabel = stringResource(R.string.player_caption_delay)
    val delayValueLabel = stringResource(R.string.player_caption_delay_value, formatSubtitleDelay(currentDelayMs))
    val sliderColors = playerSliderColors()
    val textSizeInteractionSource = remember { MutableInteractionSource() }
    val positionInteractionSource = remember { MutableInteractionSource() }
    val delayInteractionSource = remember { MutableInteractionSource() }
    val sheetShape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp)
    val content: @Composable () -> Unit = {
        Column(
            Modifier.fillMaxWidth()
                .then(if (inline) Modifier else Modifier.liquidGlassOrFallback(
                    sheetShape,
                    surfaceTint = Color.Black.copy(alpha = .28f),
                    fallbackColor = Color.Black.copy(alpha = .78f),
                ))
                .windowInsetsPadding(WindowInsets.navigationBars)
                .then(if (inline) Modifier else Modifier.verticalScroll(rememberScrollState()))
                .padding(horizontal = if (inline) 12.dp else 24.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (!inline) Text(stringResource(R.string.player_caption_appearance), color = PlayerPalette.textPrimary, style = MaterialTheme.typography.headlineSmall)
            Text(stringResource(R.string.player_caption_appearance_description), color = PlayerPalette.textSecondary, style = MaterialTheme.typography.bodyMedium)
            Text(stringResource(R.string.player_caption_formats_note), color = PlayerPalette.textSecondary, style = MaterialTheme.typography.bodySmall)

            if (onOpenDefaults != null) TextButton(onClick = onOpenDefaults) {
                Text(stringResource(R.string.player_caption_defaults), color = PlayerPalette.textPrimary)
            }

            Text(stringResource(R.string.player_caption_size_value, (currentTextSize * 100).roundToInt()), color = PlayerPalette.textPrimary, style = MaterialTheme.typography.labelLarge)
            Slider(
                value = currentTextSize,
                onValueChange = {
                    currentTextSize = it
                    onTextSizeChange(it)
                },
                onValueChangeFinished = { onTextSizeChangeFinished(currentTextSize) },
                valueRange = CAPTION_TEXT_SIZE_RANGE,
                colors = sliderColors,
                interactionSource = textSizeInteractionSource,
                thumb = { PlayerGlassSliderThumb(textSizeInteractionSource, enabled = true) },
                modifier = Modifier.clearAndSetSemantics {
                    contentDescription = textSizeLabel
                    progressBarRangeInfo = ProgressBarRangeInfo(currentTextSize, CAPTION_TEXT_SIZE_RANGE)
                    setProgress { requested ->
                        val value = requested.coerceIn(CAPTION_TEXT_SIZE_RANGE.start, CAPTION_TEXT_SIZE_RANGE.endInclusive)
                        currentTextSize = value
                        onTextSizeChange(value)
                        onTextSizeChangeFinished(value)
                        true
                    }
                },
            )

            Text(stringResource(R.string.player_caption_position_value, (currentBottomPadding * 100).roundToInt()), color = PlayerPalette.textPrimary, style = MaterialTheme.typography.labelLarge)
            Slider(
                value = currentBottomPadding,
                onValueChange = {
                    currentBottomPadding = it
                    onBottomPaddingChange(it)
                },
                onValueChangeFinished = { onBottomPaddingChangeFinished(currentBottomPadding) },
                valueRange = CAPTION_BOTTOM_PADDING_RANGE,
                colors = sliderColors,
                interactionSource = positionInteractionSource,
                thumb = { PlayerGlassSliderThumb(positionInteractionSource, enabled = true) },
                modifier = Modifier.clearAndSetSemantics {
                    contentDescription = positionLabel
                    progressBarRangeInfo = ProgressBarRangeInfo(currentBottomPadding, CAPTION_BOTTOM_PADDING_RANGE)
                    setProgress { requested ->
                        val value = requested.coerceIn(CAPTION_BOTTOM_PADDING_RANGE.start, CAPTION_BOTTOM_PADDING_RANGE.endInclusive)
                        currentBottomPadding = value
                        onBottomPaddingChange(value)
                        onBottomPaddingChangeFinished(value)
                        true
                    }
                },
            )

            Text(delayValueLabel, color = PlayerPalette.textPrimary, style = MaterialTheme.typography.labelLarge)
            Text(stringResource(R.string.player_caption_delay_help), color = PlayerPalette.textSecondary, style = MaterialTheme.typography.bodySmall)
            Slider(
                value = currentDelayMs / 1_000f,
                onValueChange = { seconds ->
                    val delayMs = SubtitleDelayPolicy.normalizeDelayMs((seconds * 1_000f).roundToInt())
                    currentDelayMs = delayMs
                    onSubtitleDelayChange(delayMs)
                },
                onValueChangeFinished = { onSubtitleDelayChangeFinished(currentDelayMs) },
                valueRange = CAPTION_DELAY_SECONDS_RANGE,
                steps = SubtitleDelayPolicy.SLIDER_STEPS,
                colors = sliderColors,
                interactionSource = delayInteractionSource,
                thumb = { PlayerGlassSliderThumb(delayInteractionSource, enabled = true) },
                modifier = Modifier.clearAndSetSemantics {
                    contentDescription = delayLabel
                    stateDescription = delayValueLabel
                    progressBarRangeInfo = ProgressBarRangeInfo(
                        currentDelayMs / 1_000f,
                        CAPTION_DELAY_SECONDS_RANGE,
                        SubtitleDelayPolicy.SLIDER_STEPS,
                    )
                    setProgress { requested ->
                        val delayMs = SubtitleDelayPolicy.normalizeDelayMs((
                            requested.coerceIn(CAPTION_DELAY_SECONDS_RANGE.start, CAPTION_DELAY_SECONDS_RANGE.endInclusive) * 1_000f
                        ).roundToInt())
                        currentDelayMs = delayMs
                        onSubtitleDelayChange(delayMs)
                        onSubtitleDelayChangeFinished(delayMs)
                        true
                    }
                },
            )

            if (inline) {
                Text("Caption style · $style", color = PlayerPalette.textPrimary)
                TextButton(onClick = {
                    val options = listOf("System", "Outline", "Boxed")
                    onStyleChange(options[(options.indexOf(style) + 1) % options.size])
                }) { Text("Change caption style", color = PlayerPalette.textPrimary) }
            }
            TextButton(onClick = {
                if (inline) onStyleChange("System")
                currentTextSize = DEFAULT_CAPTION_TEXT_SIZE
                onTextSizeChange(DEFAULT_CAPTION_TEXT_SIZE)
                onTextSizeChangeFinished(DEFAULT_CAPTION_TEXT_SIZE)
                currentBottomPadding = DEFAULT_CAPTION_BOTTOM_PADDING
                onBottomPaddingChange(DEFAULT_CAPTION_BOTTOM_PADDING)
                onBottomPaddingChangeFinished(DEFAULT_CAPTION_BOTTOM_PADDING)
                currentDelayMs = DEFAULT_CAPTION_DELAY_MS
                onSubtitleDelayChange(DEFAULT_CAPTION_DELAY_MS)
                onSubtitleDelayChangeFinished(DEFAULT_CAPTION_DELAY_MS)
            }) {
                Text(stringResource(R.string.player_caption_reset), color = PlayerPalette.textPrimary)
            }
        }
    }
    if (inline) content()
    else ModalBottomSheet(
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        onDismissRequest = onDismiss,
        containerColor = Color.Transparent,
        shape = sheetShape,
    ) { content() }
}

internal const val DEFAULT_CAPTION_TEXT_SIZE = PlayerUiSettingsStore.DEFAULT_CAPTION_TEXT_SIZE
internal const val DEFAULT_CAPTION_BOTTOM_PADDING = PlayerUiSettingsStore.DEFAULT_CAPTION_BOTTOM_PADDING
internal const val DEFAULT_CAPTION_DELAY_MS = PlayerUiSettingsStore.DEFAULT_CAPTION_DELAY_MS
internal val CAPTION_TEXT_SIZE_RANGE = PlayerUiSettingsStore.MIN_CAPTION_TEXT_SIZE..PlayerUiSettingsStore.MAX_CAPTION_TEXT_SIZE
internal val CAPTION_BOTTOM_PADDING_RANGE = PlayerUiSettingsStore.MIN_CAPTION_BOTTOM_PADDING..PlayerUiSettingsStore.MAX_CAPTION_BOTTOM_PADDING
internal val CAPTION_DELAY_SECONDS_RANGE = (SubtitleDelayPolicy.MIN_DELAY_MS / 1_000f)..(SubtitleDelayPolicy.MAX_DELAY_MS / 1_000f)

internal fun formatSubtitleDelay(delayMs: Int): String {
    val normalized = SubtitleDelayPolicy.normalizeDelayMs(delayMs)
    val number = java.text.NumberFormat.getNumberInstance(java.util.Locale.getDefault()).apply {
        isGroupingUsed = false
        minimumFractionDigits = 1
        maximumFractionDigits = 1
    }.format(kotlin.math.abs(normalized) / 1_000.0)
    val sign = when {
        normalized > 0 -> "+"
        normalized < 0 -> "−"
        else -> ""
    }
    return "$sign${number}s"
}
