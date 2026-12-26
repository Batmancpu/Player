package com.mangoloads.player.ui.icons

import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.neoruaa.glasmio.icons.SfIcon

/** Symbol vocabulary routed through Water's 4-tier offline SfIcon resolver (:glasmio-icons). */
internal enum class PlayerGlyph(val systemName: String) {
    INFO("info.circle"),
    HOME("house"),
    MOVIES("film"),
    SHOWS("tv"),
    SEARCH("magnifyingglass"),
    DOCK_HOME("house"),
    DOCK_MOVIES("film"),
    DOCK_SHOWS("tv"),
    DOCK_SEARCH("magnifyingglass"),
    PROFILE_CHECK("checkmark"),
    PROFILE_EDIT("pencil"),
    PROFILE_SETTINGS("gearshape"),
    PROFILE_COPY("doc.on.doc"),
    CHEVRON_RIGHT("chevron.right"),
    CLOSE("xmark"),
    MORE("ellipsis"),
    AUDIO("waveform"),
    TRAILER_MUTED("speaker.slash.fill"),
    TRAILER_SOUND("speaker.wave.2.fill"),
    ARROW_BACK("chevron.left"),
    ASPECT_RATIO("rectangle.arrowtriangle.2.inward"),
    FULLSCREEN("arrow.up.left.and.arrow.down.right"),
    FULLSCREEN_EXIT("arrow.down.right.and.arrow.up.left"),
    PLAY("play.fill"),
    PAUSE("pause.fill"),
    REPLAY("arrow.counterclockwise"),
    LOCK("lock.fill"),
    UNLOCK("lock.open.fill"),
    CAPTIONS("captions.bubble"),
    SKIP_PREVIOUS("backward.fill"),
    SKIP_NEXT("forward.fill"),
}

@Composable
internal fun PlayerGlyphIcon(
    glyph: PlayerGlyph,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 22.dp,
    tint: Color = LocalContentColor.current,
) {
    SfIcon(
        systemName = glyph.systemName,
        contentDescription = contentDescription,
        modifier = modifier,
        tint = tint,
        size = size,
    )
}

