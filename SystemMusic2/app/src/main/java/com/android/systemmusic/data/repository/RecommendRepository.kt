package com.android.systemmusic.data.repository

import com.android.systemmusic.base.data.Resource
import com.android.systemmusic.network.RetrofitClient
import com.android.systemmusic.network.model.RecommendResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 首页推荐数据仓库
 */
class RecommendRepository {

    private val api = RetrofitClient.apiService

    /**
     * 获取首页推荐数据（轮播图、官方推荐、最新音乐）
     */
    suspend fun getHomeRecommend(): Resource<RecommendResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val response = api.getHomeRecommend()
                Resource.Success(response)
            } catch (e: Exception) {
                Resource.Error(e.message ?: "网络请求异常")
            }
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: RecommendRepository? = null

        fun getInstance(): RecommendRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: RecommendRepository().also { INSTANCE = it }
            }
        }
    }
}
