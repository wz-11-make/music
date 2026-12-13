package com.android.systemmusic.base.data

import com.android.systemmusic.network.model.ApiResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Repository 基类
 *
 * 封装安全的网络请求调用，统一处理异常和线程切换。
 * 所有数据仓库应继承此类。
 */
abstract class BaseRepository {

    /**
     * 安全执行网络请求
     *
     * 自动切换到 IO 线程，捕获异常并转换为 [Resource]。
     *
     * @param T 业务数据类型
     * @param apiCall 挂起的网络请求函数
     * @return Resource<T> 包装的请求结果
     */
    protected suspend fun <T> safeApiCall(apiCall: suspend () -> ApiResponse<T>): Resource<T> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiCall()
                if (response.isSuccess) {
                    val data = response.data
                    if (data != null) {
                        Resource.Success(data)
                    } else {
                        Resource.Error("数据为空")
                    }
                } else {
                    Resource.Error(response.message, response.code)
                }
            } catch (e: Exception) {
                Resource.Error(e.message ?: "网络请求异常")
            }
        }
    }

    /**
     * 安全执行网络请求（列表数据）
     *
     * 与 [safeApiCall] 相同，但当 data 为 null 时返回空列表而非错误。
     */
    protected suspend fun <T> safeApiCallList(apiCall: suspend () -> ApiResponse<List<T>>): Resource<List<T>> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiCall()
                if (response.isSuccess) {
                    Resource.Success(response.data ?: emptyList())
                } else {
                    Resource.Error(response.message, response.code)
                }
            } catch (e: Exception) {
                Resource.Error(e.message ?: "网络请求异常")
            }
        }
    }
}
