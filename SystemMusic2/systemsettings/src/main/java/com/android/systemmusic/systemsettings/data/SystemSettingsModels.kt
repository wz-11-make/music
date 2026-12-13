package com.android.systemmusic.systemsettings.data

enum class SystemSettingsCategory(val label: String, val iconRes: String) {
    DeviceInfo("设备信息", "icon_system"),
    Network("网络连接", "icon_network"),
    Display("显示设置", "icon_display"),
    Sound("声音设置", "icon_sound"),
    Power("电源管理", "icon_power"),
    Storage("存储管理", "icon_storage"),
    DateTime("日期时间", "icon_datetime"),
    Language("语言输入", "icon_language"),
    VoiceAssistant("语音助手", "icon_voice"),
    DevicePairing("设备配网", "icon_pairing"),
    AlarmTimer("闹钟定时", "icon_alarm"),
    ScreenSaver("屏幕保护", "icon_screensaver"),
    SystemUpdate("系统更新", "icon_update"),
    FactoryReset("恢复出厂", "icon_reset"),
    Developer("开发者选项", "icon_dev"),
    About("关于设备", "icon_about")
}

enum class SleepTimer(val label: String, val minutes: Int) {
    Off("关闭", 0),
    FifteenMin("15 分钟", 15),
    ThirtyMin("30 分钟", 30),
    OneHour("1 小时", 60),
    TwoHour("2 小时", 120)
}

enum class AutoPowerOff(val label: String, val minutes: Int) {
    Never("从不", 0),
    ThirtyMin("30 分钟", 30),
    OneHour("1 小时", 60),
    TwoHour("2 小时", 120),
    FourHour("4 小时", 240)
}

enum class IdleTimeout(val label: String, val seconds: Int) {
    Never("从不", 0),
    FiveMin("5 分钟", 300),
    TenMin("10 分钟", 600),
    FifteenMin("15 分钟", 900)
}

enum class WakeWord(val label: String) {
    HeyHarmonia("Hey Harmonia"),
    OkSpeaker("OK Speaker"),
    Custom("自定义")
}

enum class VoiceLanguageModel(val label: String) {
    Online("在线模型"),
    Offline("离线模型"),
    Hybrid("混合模式")
}

enum class VoiceSensitivity(val label: String) {
    Low("低"),
    Medium("中"),
    High("高")
}

enum class ScreenSaverMode(val label: String) {
    Clock("时钟"),
    Ambient("环境显示"),
    Off("关闭")
}

enum class ClockStyle(val label: String) {
    Digital("数字时钟"),
    Analog("模拟时钟"),
    Minimal("极简风格")
}

enum class AudioOutput(val label: String) {
    Speaker("内置扬声器"),
    Bluetooth("蓝牙设备"),
    Headphone("耳机输出")
}

enum class ThemeColor(val label: String, val colorHex: Long) {
    Red("红色", 0xFFE02020),
    Blue("蓝色", 0xFF2080E0),
    Green("绿色", 0xFF20A040),
    Orange("橙色", 0xFFE08020),
    Purple("紫色", 0xFF8020E0)
}

enum class AnimationScale(val label: String, val scale: Float) {
    Off("关闭", 0f),
    Half("0.5x", 0.5f),
    Normal("1x", 1f),
    OneAndHalf("1.5x", 1.5f),
    Double("2x", 2f)
}
