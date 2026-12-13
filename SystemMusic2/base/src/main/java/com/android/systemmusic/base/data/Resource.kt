package com.android.systemmusic.base.data

/**
 * 网络请求状态封装
 *
 * 用于 ViewModel 向 UI 层传递数据状态，配合 Compose 的 when 处理不同状态。
 *
 * @param T 业务数据类型
 */
sealed class Resource<out T> {
    /** 加载中 */
    data object Loading : Resource<Nothing>()

    /** 请求成功 */
    data class Success<out T>(val data: T) : Resource<T>()

    /** 请求失败 */
    data class Error(val message: String, val code: Int? = null) : Resource<Nothing>()

    /** 是否成功 */
    val isSuccess: Boolean get() = this is Success

    /** 是否加载中 */
    val isLoading: Boolean get() = this is Loading

    /** 是否失败 */
    val isError: Boolean get() = this is Error

    /** 错误信息，非 Error 状态返回 null */
    val errorMessage: String? get() = (this as? Error)?.message

    /**
     * 获取数据，失败或加载中返回 null
     */
    fun getOrNull(): T? = when (this) {
        is Success -> data
        else -> null
    }

    /**
     * 获取数据，失败或加载中返回默认值
     */
    fun getOrDefault(default: @UnsafeVariance T): T = when (this) {
        is Success -> data
        else -> default
    }

    /**
     * 转换数据类型
     */
    fun <R> map(transform: (T) -> R): Resource<R> = when (this) {
        is Success -> Success(transform(data))
        is Error -> Error(message, code)
        is Loading -> Loading
    }
}
