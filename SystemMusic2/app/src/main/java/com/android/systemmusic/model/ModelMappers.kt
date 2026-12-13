package com.android.systemmusic.model

import com.android.systemmusic.network.TrackDto
import com.android.systemmusic.network.model.SongItem
import com.android.systemmusic.player.PlayerTrack

/**
 * 将 SongItem（/api/songs 接口）映射为 PlayerTrack
 */
fun SongItem.toPlayerTrack(): PlayerTrack = PlayerTrack(
    id = id,
    title = name,
    artist = author,
    audioUrl = url,
    coverUrl = img,
    durationMs = 0
)

/**
 * 将 TrackDto（/api/v1/music/recommend 接口）映射为 PlayerTrack
 */
fun TrackDto.toPlayerTrack(): PlayerTrack = PlayerTrack(
    id = id,
    title = title,
    artist = artist,
    audioUrl = streamUrl,
    coverUrl = coverUrl,
    durationMs = duration * 1000L
)
