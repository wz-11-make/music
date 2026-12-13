package com.android.systemmusic.network

import com.android.systemmusic.network.model.ApiResponse
import com.android.systemmusic.network.model.MvResponse
import com.android.systemmusic.network.model.RecommendResponse
import com.android.systemmusic.network.model.SongResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Harmonia 音乐服务 API 接口
 *
 * 所有接口均为 suspend 函数，配合 Kotlin 协程使用。
 * 返回值统一使用 [ApiResponse] 包装，由调用方根据 [ApiResponse.isSuccess] 判断请求是否成功。
 */
interface ApiService {

    /**
     * 获取推荐曲目列表
     * @param page 页码，从 1 开始
     * @param size 每页数量，默认 20
     */
    @GET("api/v1/music/recommend")
    suspend fun getRecommendTracks(
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 20
    ): ApiResponse<List<TrackDto>>

    /**
     * 获取单首曲目详情
     * @param trackId 曲目唯一标识
     */
    @GET("api/v1/music/{id}")
    suspend fun getTrackDetail(
        @Path("id") trackId: String
    ): ApiResponse<TrackDto>

    /**
     * 搜索曲目
     * @param keyword 搜索关键词（歌名 / 歌手 / 专辑）
     * @param page 页码，从 1 开始
     */
    @GET("api/v1/music/search")
    suspend fun searchTracks(
        @Query("keyword") keyword: String,
        @Query("page") page: Int = 1
    ): ApiResponse<List<TrackDto>>

    /**
     * 获取推荐 MV 列表
     * @param page 页码，从 1 开始
     * @param limit 每页数量，默认 20
     */
    @GET("https://titok.fzqq.fun/addons/cms/api.eye/recommend")
    suspend fun getRecommendMvs(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20
    ): MvResponse

    /**
     * 获取首页推荐数据（轮播图、官方推荐、最新音乐）
     */
    @GET("http://121.40.239.49:8080/api/recommend")
    suspend fun getHomeRecommend(): RecommendResponse

    /**
     * 获取歌曲列表
     */
    @GET("http://121.40.239.49:8080/api/songs")
    suspend fun getSongList(): SongResponse
}
