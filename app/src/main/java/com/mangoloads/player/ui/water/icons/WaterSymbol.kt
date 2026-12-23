package com.mangoloads.player.ui.water.icons

import androidx.annotation.DrawableRes
import com.mangoloads.player.R

/**
 * Semantic icon enum mapping Water's symbol names to Player's existing
 * Apache/original vector drawables and newly added ic_water_*.xml vectors.
 * Zero Apple SF Symbols / CoreGlyphs assets bundled.
 */
enum class WaterSymbol(
    val systemName: String,
    @DrawableRes val drawableRes: Int,
    val autoMirrored: Boolean = false,
) {
    ChevronLeft("chevron.left", R.drawable.ic_water_chevron_back, autoMirrored = true),
    ChevronRight("chevron.right", R.drawable.ic_player_chevron_right, autoMirrored = true),
    Close("xmark", R.drawable.ic_player_close),
    InfoCircle("info.circle", R.drawable.ic_player_info),
    Eye("eye", R.drawable.ic_water_eye),
    EyeSlash("eye.slash", R.drawable.ic_water_eye_off),
    Gear("gear", R.drawable.ic_player_profile_settings),
    Ellipsis("ellipsis", R.drawable.ic_player_more),
    Home("house", R.drawable.ic_player_home),
    HomeDock("house.fill", R.drawable.ic_player_dock_home),
    Movies("film", R.drawable.ic_player_movies),
    MoviesDock("movieclapper", R.drawable.ic_player_dock_movies),
    Shows("tv", R.drawable.ic_player_shows),
    ShowsDock("tv.fill", R.drawable.ic_player_dock_shows),
    Search("magnifyingglass", R.drawable.ic_player_search),
    SearchDock("magnifyingglass.circle", R.drawable.ic_player_dock_search),
    PlayFill("play.fill", R.drawable.ic_player_play),
    PauseFill("pause.fill", R.drawable.ic_player_pause),
    BackwardFill("backward.fill", R.drawable.ic_player_skip_previous, autoMirrored = true),
    ForwardFill("forward.fill", R.drawable.ic_player_skip_next, autoMirrored = true),
    Replay("arrow.counterclockwise", R.drawable.ic_player_replay),
    Checkmark("checkmark", R.drawable.ic_player_profile_check),
    Pencil("pencil", R.drawable.ic_player_profile_edit),
    Copy("doc.on.doc", R.drawable.ic_player_profile_copy),
    Captions("captions.bubble", R.drawable.ic_player_captions),
    Audio("waveform", R.drawable.ic_player_audio),
    Sound("speaker.wave.2", R.drawable.ic_player_trailer_sound),
    Muted("speaker.slash", R.drawable.ic_player_trailer_muted),
    Lock("lock", R.drawable.ic_player_lock),
    Unlock("lock.open", R.drawable.ic_player_unlock),
    Fullscreen("arrow.up.left.and.arrow.down.right", R.drawable.ic_player_fullscreen),
    FullscreenExit("arrow.down.right.and.arrow.up.left", R.drawable.ic_player_fullscreen_exit),
    AspectRatio("aspectratio", R.drawable.ic_player_aspect_ratio),
    Folder("folder", R.drawable.ic_water_folder),
    Refresh("arrow.clockwise", R.drawable.ic_water_refresh),
    Trash("trash", R.drawable.ic_water_trash),
    Warning("exclamationmark.triangle", R.drawable.ic_water_warning),
    PersonFill("person.fill", R.drawable.ic_water_person),
    StarFill("star.fill", R.drawable.ic_water_star),
    Plus("plus", R.drawable.ic_water_plus),
    Minus("minus", R.drawable.ic_water_minus),
    Sliders("slider.horizontal.3", R.drawable.ic_water_sliders),
    Clock("clock", R.drawable.ic_water_clock),
    CheckCircle("checkmark.circle", R.drawable.ic_water_check_circle),
    ;

    companion object {
        private val byName = entries.associateBy { it.systemName }
        fun fromSystemName(systemName: String): WaterSymbol? = byName[systemName]
    }
}
