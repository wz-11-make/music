package com.android.systemmusic.network.model

import com.google.gson.annotations.SerializedName

/**
 * 歌曲列表响应体
 */
data class SongResponse(
    @SerializedName("songList") val songList: List<SongItem>
)

/**
 * 歌曲项
 */
data class SongItem(
    @SerializedName("img") val img: String,
    @SerializedName("name") val name: String,
    @SerializedName("author") val author: String,
    @SerializedName("url") val url: String,
    @SerializedName("id") val id: String
)
