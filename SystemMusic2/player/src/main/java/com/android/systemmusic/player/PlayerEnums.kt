package com.android.systemmusic.player

/**
 * 播放模式枚举
 */
enum class RepeatMode(val code: Int, val label: String) {
    /** 不循环 —— 播完列表后停止 */
    NONE(0, "不循环"),
    /** 列表循环 —— 播完最后一首回到第一首 */
    ALL(1, "列表循环"),
    /** 单曲循环 —— 重复播放当前曲目 */
    ONE(2, "单曲循环");

    companion object {
        /** 按 code 取值，默认 NONE */
        fun fromCode(code: Int): RepeatMode =
            entries.find { it.code == code } ?: NONE

        /** 按 code 切换到下一模式（0→1→2→0） */
        fun cycle(code: Int): RepeatMode {
            val next = (code + 1) % entries.size
            return fromCode(next)
        }
    }
}
