package com.android.systemmusic.util

/**
 * 格式化毫秒为 mm:ss 字符串
 */
fun Long.toMmSs(): String {
    val totalSec = this / 1000
    val min = totalSec / 60
    val sec = totalSec % 60
    return "%02d:%02d".format(min, sec)
}
