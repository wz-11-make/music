package com.android.systemmusic.base.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 日期工具类
 *
 * 提供日期格式化、时间戳转换等常用方法。
 */
object DateUtil {

    private const val FORMAT_DATE_TIME = "yyyy-MM-dd HH:mm:ss"
    private const val FORMAT_DATE = "yyyy-MM-dd"
    private const val FORMAT_TIME = "HH:mm:ss"

    /**
     * 格式化日期时间
     */
    fun formatDateTime(timestamp: Long): String {
        return SimpleDateFormat(FORMAT_DATE_TIME, Locale.getDefault()).format(Date(timestamp))
    }

    /**
     * 格式化日期
     */
    fun formatDate(timestamp: Long): String {
        return SimpleDateFormat(FORMAT_DATE, Locale.getDefault()).format(Date(timestamp))
    }

    /**
     * 格式化时间
     */
    fun formatTime(timestamp: Long): String {
        return SimpleDateFormat(FORMAT_TIME, Locale.getDefault()).format(Date(timestamp))
    }

    /**
     * 秒数格式化为 mm:ss
     */
    fun formatDuration(seconds: Int): String {
        val min = seconds / 60
        val sec = seconds % 60
        return String.format(Locale.getDefault(), "%02d:%02d", min, sec)
    }

    /**
     * 秒数格式化为 HH:mm:ss
     */
    fun formatDurationLong(seconds: Int): String {
        val hour = seconds / 3600
        val min = (seconds % 3600) / 60
        val sec = seconds % 60
        return String.format(Locale.getDefault(), "%02d:%02d:%02d", hour, min, sec)
    }
}
