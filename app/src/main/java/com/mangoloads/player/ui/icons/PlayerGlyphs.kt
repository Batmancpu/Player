package com.mangoloads.player.ui.icons

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mangoloads.player.R

/** The deliberately small, consistent symbol vocabulary used by Player navigation. */
internal enum class PlayerGlyph(@DrawableRes val drawableRes: Int) {
    INFO(R.drawable.ic_player_info),
    HOME(R.drawable.ic_player_home),
    MOVIES(R.drawable.ic_player_movies),
    SHOWS(R.drawable.ic_player_shows),
    SEARCH(R.drawable.ic_player_search),
    DOCK_HOME(R.drawable.ic_player_dock_home),
    DOCK_MOVIES(R.drawable.ic_player_dock_movies),
    DOCK_SHOWS(R.drawable.ic_player_dock_shows),
    DOCK_SEARCH(R.drawable.ic_player_dock_search),
    PROFILE_CHECK(R.drawable.ic_player_profile_check),
    PROFILE_EDIT(R.drawable.ic_player_profile_edit),
    PROFILE_SETTINGS(R.drawable.ic_player_profile_settings),
    PROFILE_COPY(R.drawable.ic_player_profile_copy),
    CHEVRON_RIGHT(R.drawable.ic_player_chevron_right),
    CLOSE(R.drawable.ic_player_close),
    MORE(R.drawable.ic_player_more),
    AUDIO(R.drawable.ic_player_audio),
    TRAILER_MUTED(R.drawable.ic_player_trailer_muted),
    TRAILER_SOUND(R.drawable.ic_player_trailer_sound),
    ARROW_BACK(R.drawable.ic_player_arrow_back),
    ASPECT_RATIO(R.drawable.ic_player_aspect_ratio),
    FULLSCREEN(R.drawable.ic_player_fullscreen),
    FULLSCREEN_EXIT(R.drawable.ic_player_fullscreen_exit),
    PLAY(R.drawable.ic_player_play),
    PAUSE(R.drawable.ic_player_pause),
    REPLAY(R.drawable.ic_player_replay),
    LOCK(R.drawable.ic_player_lock),
    UNLOCK(R.drawable.ic_player_unlock),
    CAPTIONS(R.drawable.ic_player_captions),
    SKIP_PREVIOUS(R.drawable.ic_player_skip_previous),
    SKIP_NEXT(R.drawable.ic_player_skip_next),
}

@Composable
internal fun PlayerGlyphIcon(
    glyph: PlayerGlyph,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 22.dp,
    tint: Color = LocalContentColor.current,
) {
    Icon(
        painter = painterResource(glyph.drawableRes),
        contentDescription = contentDescription,
        modifier = modifier.size(size),
        tint = tint,
    )
}
