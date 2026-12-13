package com.android.systemmusic.data.repository

import com.android.systemmusic.base.data.BaseRepository
import com.android.systemmusic.base.data.Resource
import com.android.systemmusic.network.RetrofitClient
import com.android.systemmusic.network.model.MvItemDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * MV 数据仓库
 *
 * 负责协调 MV 相关的网络数据源。
 */
class MvRepository : BaseRepository() {

    private val api = RetrofitClient.apiService

    /**
     * 获取推荐 MV 列表
     *
     * @param page 页码，从 1 开始
     * @param limit 每页数量
     * @return Resource<List<MvItemDto>> 包装的 MV 列表
     */
    suspend fun getRecommendMvs(page: Int = 1, limit: Int = 20): Resource<List<MvItemDto>> {
        return withContext(Dispatchers.IO) {
            try {
                val response = api.getRecommendMvs(page, limit)
                val data = response.data
                if (response.isSuccess && data != null) {
                    Resource.Success(data.list)
                } else {
                    Resource.Error(response.msg, response.code)
                }
            } catch (e: Exception) {
                Resource.Error(e.message ?: "网络请求异常")
            }
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: MvRepository? = null

        fun getInstance(): MvRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: MvRepository().also { INSTANCE = it }
            }
        }
    }
}
