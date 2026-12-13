package com.android.systemmusic.data.repository

import com.android.systemmusic.data.BaseRepository
import com.android.systemmusic.data.Resource
import com.android.systemmusic.network.RetrofitClient
import com.android.systemmusic.network.TrackDto

/**
 * 音乐数据仓库
 *
 * 负责协调网络数据源，提供统一的数据访问接口。
 * 所有方法均为 suspend 函数，配合协程使用。
 */
class MusicRepository : BaseRepository() {

    private val api = RetrofitClient.apiService

    /**
     * 获取推荐曲目列表
     */
    suspend fun getRecommendTracks(page: Int = 1, size: Int = 20): Resource<List<TrackDto>> {
        return safeApiCallList { api.getRecommendTracks(page, size) }
    }

    /**
     * 获取曲目详情
     */
    suspend fun getTrackDetail(trackId: String): Resource<TrackDto> {
        return safeApiCall { api.getTrackDetail(trackId) }
    }

    /**
     * 搜索曲目
     */
    suspend fun searchTracks(keyword: String, page: Int = 1): Resource<List<TrackDto>> {
        return safeApiCallList { api.searchTracks(keyword, page) }
    }

    companion object {
        @Volatile
        private var INSTANCE: MusicRepository? = null

        fun getInstance(): MusicRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: MusicRepository().also { INSTANCE = it }
            }
        }
    }
}
