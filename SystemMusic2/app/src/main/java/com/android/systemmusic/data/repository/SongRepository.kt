package com.android.systemmusic.data.repository

import com.android.systemmusic.base.data.Resource
import com.android.systemmusic.network.RetrofitClient
import com.android.systemmusic.network.model.SongItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 歌曲数据仓库
 */
class SongRepository {

    private val api = RetrofitClient.apiService

    /**
     * 获取歌曲列表
     */
    suspend fun getSongList(): Resource<List<SongItem>> {
        return withContext(Dispatchers.IO) {
            try {
                val response = api.getSongList()
                Resource.Success(response.songList)
            } catch (e: Exception) {
                Resource.Error(e.message ?: "网络请求异常")
            }
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: SongRepository? = null

        fun getInstance(): SongRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: SongRepository().also { INSTANCE = it }
            }
        }
    }
}
