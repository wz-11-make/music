package com.android.systemmusic.network.model

import com.google.gson.annotations.SerializedName
import java.io.Serializable

/**
 * 推荐 MV 响应体
 *
 * 对应服务端返回的推荐 MV 列表接口。
 */
data class MvResponse(
    @SerializedName("code") val code: Int,
    @SerializedName("msg") val msg: String,
    @SerializedName("time") val time: String,
    @SerializedName("data") val data: MvListData?
) {
    val isSuccess: Boolean get() = code == 1
}

/**
 * MV 列表数据
 */
data class MvListData(
    @SerializedName("count") val count: Int,
    @SerializedName("list") val list: List<MvItemDto>
)

/**
 * MV 项数据传输对象
 *
 * @property id MV 唯一 ID
 * @property title 标题
 * @property image 封面图 URL
 * @property videoFile 视频文件 URL
 * @property description 描述
 * @property duration 时长（格式：mm:ss）
 * @property userId 作者 ID
 * @property channelId 频道 ID
 * @property price 价格
 * @property likes 点赞数
 * @property views 播放次数
 * @property author 作者名称
 * @property avatar 作者头像 URL
 * @property tag 标签
 */
data class MvItemDto(
    @SerializedName("id") val id: Int,
    @SerializedName("title") val title: String,
    @SerializedName("image") val image: String,
    @SerializedName("video_file") val videoFile: String,
    @SerializedName("description") val description: String,
    @SerializedName("duration") val duration: String,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("channel_id") val channelId: Int,
    @SerializedName("price") val price: String,
    @SerializedName("likes") val likes: Int,
    @SerializedName("views") val views: Int,
    @SerializedName("author") val author: String,
    @SerializedName("avatar") val avatar: String,
    @SerializedName("tag") val tag: String
) : Serializable
