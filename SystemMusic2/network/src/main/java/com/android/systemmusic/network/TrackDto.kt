package com.android.systemmusic.network

import com.google.gson.annotations.SerializedName

/**
 * 曲目数据传输对象 —— 对应服务端返回的 JSON 字段
 *
 * @property id 曲目唯一 ID
 * @property title 歌曲名称
 * @property artist 歌手名
 * @property album 所属专辑
 * @property duration 时长（秒）
 * @property coverUrl 封面图片地址
 * @property streamUrl 流媒体播放地址
 */
data class TrackDto(
    @SerializedName("id") val id: String,
    @SerializedName("title") val title: String,
    @SerializedName("artist") val artist: String,
    @SerializedName("album") val album: String,
    @SerializedName("duration") val duration: Int,
    @SerializedName("cover_url") val coverUrl: String,
    @SerializedName("stream_url") val streamUrl: String
)
