package com.android.systemmusic.player

/**
 * 播放器内部使用的曲目数据模型
 *
 * 与网络层 DTO 解耦，便于播放模块独立演进。
 * app 模块负责将 SongItem / TrackDto 映射为此类型。
 *
 * @property id 曲目唯一标识
 * @property title 歌曲名称
 * @property artist 歌手名
 * @property audioUrl 音频流地址
 * @property coverUrl 封面图地址
 * @property durationMs 时长（毫秒），未知时传 0
 */
data class PlayerTrack(
    val id: String,
    val title: String,
    val artist: String,
    val audioUrl: String,
    val coverUrl: String = "",
    val durationMs: Long = 0
)
