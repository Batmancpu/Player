package com.mangoloads.player.ui.player

import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.common.Timeline
import androidx.media3.common.util.UnstableApi
import androidx.media3.extractor.metadata.Chapter

/** Navigation only: read existing metadata, never reopen a container or infer a skip interval. */
@OptIn(UnstableApi::class)
internal fun currentEmbeddedChapters(player: Player): List<PlaybackChapter> {
    if (!player.isCommandAvailable(Player.COMMAND_SEEK_IN_CURRENT_MEDIA_ITEM) ||
        !player.isCurrentMediaItemSeekable || player.isCurrentMediaItemLive || player.isPlayingAd) return emptyList()
    val timeline = player.currentTimeline
    val index = player.currentMediaItemIndex
    val duration = player.duration
    if (index !in 0 until timeline.windowCount || duration <= 0L) return emptyList()
    val window = timeline.getWindow(index, Timeline.Window())
    if (window.firstPeriodIndex != window.lastPeriodIndex || window.positionInFirstPeriodUs < 0L) return emptyList()
    fun selectedMarks(type: Int): List<List<EmbeddedChapterMark>>? {
        val result = mutableListOf<List<EmbeddedChapterMark>>()
        var formats = 0
        for (group in player.currentTracks.groups) {
            if (group.type != type) continue
            for (indexInGroup in 0 until group.length) {
                if (!group.isTrackSelected(indexInGroup) || !group.isTrackSupported(indexInGroup)) continue
                if (++formats > 8) return null
                val md = group.getTrackFormat(indexInGroup).metadata ?: continue
                if (md.length() > 2048) return null
                val chapters = mutableListOf<EmbeddedChapterMark>()
                for (entry in 0 until md.length()) {
                    val chapter = md.get(entry) as? Chapter ?: continue
                    chapters += EmbeddedChapterMark(chapter.startTimeMs, chapter.endTimeMs.takeUnless { it == C.TIME_UNSET },
                        chapter.title?.value, chapter.isHidden)
                    if (chapters.size > 256) return null
                }
                if (chapters.isNotEmpty()) result += chapters
            }
        }
        return result
    }
    val video = selectedMarks(C.TRACK_TYPE_VIDEO) ?: return emptyList()
    val current = if (video.isNotEmpty()) video else selectedMarks(C.TRACK_TYPE_AUDIO) ?: return emptyList()
    return playbackChapters(current, window.positionInFirstPeriodUs / 1000L, duration)
}
