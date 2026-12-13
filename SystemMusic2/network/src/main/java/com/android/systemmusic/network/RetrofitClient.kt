package com.android.systemmusic.network

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * 网络请求客户端单例
 *
 * 基于 Retrofit + OkHttp 构建，提供全局唯一的 [ApiService] 实例。
 * 内置日志拦截器、公共请求头拦截器，以及 30 秒超时配置。
 *
 * 使用方式：RetrofitClient.apiService.getRecommendTracks()
 */
object RetrofitClient {

    // 服务器基地址，必须以 "/" 结尾
    private const val BASE_URL = "https://api.harmonia.music/"

    // 日志拦截器 —— Debug 阶段打印完整请求/响应 Body，Release 时应改为 NONE 或 HEADERS
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    // OkHttpClient —— 管理连接池、超时、拦截器
    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            // 公共请求头：每个请求自动携带 JSON 的 Accept / Content-Type
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .addHeader("Accept", "application/json")
                    .addHeader("Content-Type", "application/json")
                    .build()
                chain.proceed(request)
            }
            .connectTimeout(30, TimeUnit.SECONDS)   // TCP 连接超时
            .readTimeout(30, TimeUnit.SECONDS)      // 读取超时
            .writeTimeout(30, TimeUnit.SECONDS)     // 写入超时
            .build()
    }

    // Retrofit 实例 —— 绑定基地址、OkHttp 客户端、Gson 转换器
    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())  // JSON → Kotlin 对象自动映射
            .build()
    }

    // 对外暴露的 API 代理接口
    val apiService: ApiService by lazy {
        retrofit.create(ApiService::class.java)
    }
}
