package com.android.systemmusic.network.model

import com.google.gson.annotations.SerializedName

/**
 * 服务端统一响应体
 *
 * 约定：code == 200 表示请求成功，其他值表示业务异常。
 * [data] 为泛型，根据具体接口返回不同的数据类型；无数据时可为 null。
 *
 * @param T 业务数据的类型
 */
data class ApiResponse<T>(
    @SerializedName("code") val code: Int,
    @SerializedName("message") val message: String,
    @SerializedName("data") val data: T?
) {
    /** 请求是否成功（以 HTTP 200 语义为准） */
    val isSuccess: Boolean get() = code == 200
}
