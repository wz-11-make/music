package com.android.systemmusic.network.model

import com.google.gson.annotations.SerializedName

/**
 * 推荐数据响应体
 */
data class RecommendResponse(
    @SerializedName("swiperList") val swiperList: List<String>,
    @SerializedName("recommendList") val recommendList: List<RecommendItem>,
    @SerializedName("dailyRecommend") val dailyRecommend: List<DailyRecommendItem>
)

/**
 * 官方推荐歌单项
 */
data class RecommendItem(
    @SerializedName("img") val img: String,
    @SerializedName("title") val title: String,
    @SerializedName("count") val count: String
)

/**
 * 每日推荐项
 */
data class DailyRecommendItem(
    @SerializedName("img") val img: String,
    @SerializedName("title") val title: String,
    @SerializedName("type") val type: String,
    @SerializedName("top") val top: String,
    @SerializedName("bottom") val bottom: String
)
