package com.android.systemmusic.settings.data

/**
 * 设置分类枚举
 */
enum class SettingsCategory(val label: String, val iconRes: String) {
    Playback("播放设置", "icon_music"),
    Download("下载设置", "icon_download"),
    Network("网络设置", "icon_network"),
    Appearance("主题外观", "icon_theme"),
    Notification("通知设置", "icon_notification"),
    Privacy("隐私权限", "icon_privacy"),
    About("关于应用", "icon_about"),
    System("系统设置", "icon_system"),
    Display("显示设置", "icon_display"),
    Sound("声音设置", "icon_sound"),
    Storage("存储管理", "icon_storage"),
    Update("系统更新", "icon_update"),
    Developer("开发者选项", "icon_dev")
}

/**
 * 音质选项
 */
enum class AudioQuality(val label: String) {
    Standard("标准音质"),
    High("高品质"),
    Lossless("无损品质"),
    HiRes("Hi-Res")
}

/**
 * 播放速度选项
 */
enum class PlaybackSpeed(val label: String, val value: Float) {
    Speed05x("0.5x", 0.5f),
    Speed075x("0.75x", 0.75f),
    Speed10x("1.0x (正常)", 1.0f),
    Speed125x("1.25x", 1.25f),
    Speed15x("1.5x", 1.5f),
    Speed20x("2.0x", 2.0f)
}

/**
 * 显示模式
 */
enum class DisplayMode(val label: String) {
    Light("亮色模式"),
    Dark("暗色模式"),
    System("跟随系统")
}

/**
 * 字体大小
 */
enum class FontSize(val label: String, val scale: Float) {
    Small("小", 0.85f),
    Medium("中", 1.0f),
    Large("大", 1.15f),
    ExtraLarge("超大", 1.3f)
}

/**
 * 动画缩放选项
 */
enum class AnimationScale(val label: String, val value: Float) {
    Off("关闭", 0f),
    Scale05x("0.5x", 0.5f),
    Scale1x("1x", 1.0f),
    Scale15x("1.5x", 1.5f),
    Scale2x("2x", 2.0f)
}
