package com.android.systemmusic.base.util

import android.util.Log

/**
 * 日志工具类
 *
 * 统一管理日志输出，支持在 Release 版本中关闭日志。
 */
object LogUtil {

    private const val TAG = "SystemMusic"
    var isDebug = true

    fun v(tag: String = TAG, message: String) {
        if (isDebug) Log.v(tag, message)
    }

    fun d(tag: String = TAG, message: String) {
        if (isDebug) Log.d(tag, message)
    }

    fun i(tag: String = TAG, message: String) {
        if (isDebug) Log.i(tag, message)
    }

    fun w(tag: String = TAG, message: String) {
        if (isDebug) Log.w(tag, message)
    }

    fun e(tag: String = TAG, message: String, throwable: Throwable? = null) {
        if (isDebug) {
            if (throwable != null) {
                Log.e(tag, message, throwable)
            } else {
                Log.e(tag, message)
            }
        }
    }
}
