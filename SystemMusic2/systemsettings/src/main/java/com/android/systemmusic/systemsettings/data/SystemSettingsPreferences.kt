package com.android.systemmusic.systemsettings.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "system_settings")

class SystemSettingsPreferences(private val context: Context) {

    // ==================== 设备信息 ====================
    private val DEVICE_NAME = stringPreferencesKey("device_name")

    val deviceName: Flow<String> = context.dataStore.data.map { it[DEVICE_NAME] ?: "Harmonia 智能音箱" }

    // ==================== 网络连接 ====================
    private val WIFI_ONLY_PLAY = booleanPreferencesKey("wifi_only_play")
    private val AUTO_QUALITY = booleanPreferencesKey("auto_quality")
    private val MOBILE_WARNING = booleanPreferencesKey("mobile_warning")
    private val NETWORK_PROXY = intPreferencesKey("network_proxy")

    val wifiOnlyPlay: Flow<Boolean> = context.dataStore.data.map { it[WIFI_ONLY_PLAY] ?: false }
    val autoQuality: Flow<Boolean> = context.dataStore.data.map { it[AUTO_QUALITY] ?: true }
    val mobileWarning: Flow<Boolean> = context.dataStore.data.map { it[MOBILE_WARNING] ?: true }
    val networkProxy: Flow<Int> = context.dataStore.data.map { it[NETWORK_PROXY] ?: 0 }

    // ==================== 显示设置 ====================
    private val AUTO_BRIGHTNESS = booleanPreferencesKey("auto_brightness")
    private val BRIGHTNESS = intPreferencesKey("brightness")
    private val AUTO_LOCK = intPreferencesKey("auto_lock")
    private val SCREEN_ROTATION = booleanPreferencesKey("screen_rotation")
    private val DARK_MODE = booleanPreferencesKey("dark_mode")
    private val DISPLAY_FONT_SIZE = intPreferencesKey("display_font_size")

    val autoBrightness: Flow<Boolean> = context.dataStore.data.map { it[AUTO_BRIGHTNESS] ?: true }
    val brightness: Flow<Int> = context.dataStore.data.map { it[BRIGHTNESS] ?: 2 }
    val autoLock: Flow<Int> = context.dataStore.data.map { it[AUTO_LOCK] ?: 2 }
    val screenRotation: Flow<Boolean> = context.dataStore.data.map { it[SCREEN_ROTATION] ?: false }
    val darkMode: Flow<Boolean> = context.dataStore.data.map { it[DARK_MODE] ?: false }
    val displayFontSize: Flow<Int> = context.dataStore.data.map { it[DISPLAY_FONT_SIZE] ?: 1 }

    // ==================== 声音设置 ====================
    private val KEY_SOUND = booleanPreferencesKey("key_sound")
    private val NOTIFICATION_SOUND = booleanPreferencesKey("notification_sound")
    private val VIBRATION = booleanPreferencesKey("vibration")
    private val SOUND_EFFECT = intPreferencesKey("sound_effect")
    private val AUDIO_OUTPUT = intPreferencesKey("audio_output")

    val keySound: Flow<Boolean> = context.dataStore.data.map { it[KEY_SOUND] ?: true }
    val notificationSound: Flow<Boolean> = context.dataStore.data.map { it[NOTIFICATION_SOUND] ?: true }
    val vibration: Flow<Boolean> = context.dataStore.data.map { it[VIBRATION] ?: false }
    val soundEffect: Flow<Int> = context.dataStore.data.map { it[SOUND_EFFECT] ?: 0 }
    val audioOutput: Flow<Int> = context.dataStore.data.map { it[AUDIO_OUTPUT] ?: 0 }

    // ==================== 电源管理 ====================
    private val SLEEP_TIMER = intPreferencesKey("sleep_timer")
    private val AUTO_POWER_OFF = intPreferencesKey("auto_power_off")
    private val IDLE_TIMEOUT = intPreferencesKey("idle_timeout")
    private val LOW_POWER_MODE = booleanPreferencesKey("low_power_mode")

    val sleepTimer: Flow<Int> = context.dataStore.data.map { it[SLEEP_TIMER] ?: 0 }
    val autoPowerOff: Flow<Int> = context.dataStore.data.map { it[AUTO_POWER_OFF] ?: 0 }
    val idleTimeout: Flow<Int> = context.dataStore.data.map { it[IDLE_TIMEOUT] ?: 1 }
    val lowPowerMode: Flow<Boolean> = context.dataStore.data.map { it[LOW_POWER_MODE] ?: false }

    // ==================== 存储管理 ====================
    private val DEFAULT_STORAGE = intPreferencesKey("default_storage")
    private val AUTO_CLEAR_CACHE = booleanPreferencesKey("auto_clear_cache")

    val defaultStorage: Flow<Int> = context.dataStore.data.map { it[DEFAULT_STORAGE] ?: 0 }
    val autoClearCache: Flow<Boolean> = context.dataStore.data.map { it[AUTO_CLEAR_CACHE] ?: false }

    // ==================== 日期时间 ====================
    private val AUTO_DATE_TIME = booleanPreferencesKey("auto_date_time")
    private val AUTO_TIMEZONE = booleanPreferencesKey("auto_timezone")
    private val TIME_FORMAT24 = booleanPreferencesKey("time_format24")
    private val DATE_FORMAT = intPreferencesKey("date_format")

    val autoDateTime: Flow<Boolean> = context.dataStore.data.map { it[AUTO_DATE_TIME] ?: true }
    val autoTimezone: Flow<Boolean> = context.dataStore.data.map { it[AUTO_TIMEZONE] ?: true }
    val timeFormat24: Flow<Boolean> = context.dataStore.data.map { it[TIME_FORMAT24] ?: true }
    val dateFormat: Flow<Int> = context.dataStore.data.map { it[DATE_FORMAT] ?: 0 }

    // ==================== 语言输入 ====================
    private val SYSTEM_LANGUAGE = intPreferencesKey("system_language")

    val systemLanguage: Flow<Int> = context.dataStore.data.map { it[SYSTEM_LANGUAGE] ?: 0 }

    // ==================== 语音助手 ====================
    private val WAKE_WORD = intPreferencesKey("wake_word")
    private val VOICE_FEEDBACK = booleanPreferencesKey("voice_feedback")
    private val VOICE_LANGUAGE_MODEL = intPreferencesKey("voice_language_model")
    private val VOICE_SENSITIVITY = intPreferencesKey("voice_sensitivity")
    private val CONTINUOUS_CONVERSATION = booleanPreferencesKey("continuous_conversation")

    val wakeWord: Flow<Int> = context.dataStore.data.map { it[WAKE_WORD] ?: 0 }
    val voiceFeedback: Flow<Boolean> = context.dataStore.data.map { it[VOICE_FEEDBACK] ?: true }
    val voiceLanguageModel: Flow<Int> = context.dataStore.data.map { it[VOICE_LANGUAGE_MODEL] ?: 0 }
    val voiceSensitivity: Flow<Int> = context.dataStore.data.map { it[VOICE_SENSITIVITY] ?: 1 }
    val continuousConversation: Flow<Boolean> = context.dataStore.data.map { it[CONTINUOUS_CONVERSATION] ?: false }

    // ==================== 设备配网 ====================
    private val MULTIROOM_ENABLED = booleanPreferencesKey("multiroom_enabled")
    private val BLUETOOTH_SPEAKER_MODE = booleanPreferencesKey("bluetooth_speaker_mode")
    private val DEVICE_PAIRING_MODE = intPreferencesKey("device_pairing_mode")

    val multiroomEnabled: Flow<Boolean> = context.dataStore.data.map { it[MULTIROOM_ENABLED] ?: false }
    val bluetoothSpeakerMode: Flow<Boolean> = context.dataStore.data.map { it[BLUETOOTH_SPEAKER_MODE] ?: false }
    val devicePairingMode: Flow<Int> = context.dataStore.data.map { it[DEVICE_PAIRING_MODE] ?: 0 }

    // ==================== 闹钟定时 ====================
    private val ALARM_ENABLED = booleanPreferencesKey("alarm_enabled")
    private val ALARM_TIME = stringPreferencesKey("alarm_time")
    private val ALARM_DAYS = intPreferencesKey("alarm_days")
    private val ALARM_VOLUME = intPreferencesKey("alarm_volume")
    private val TIMER_DURATION = intPreferencesKey("timer_duration")

    val alarmEnabled: Flow<Boolean> = context.dataStore.data.map { it[ALARM_ENABLED] ?: false }
    val alarmTime: Flow<String> = context.dataStore.data.map { it[ALARM_TIME] ?: "07:00" }
    val alarmDays: Flow<Int> = context.dataStore.data.map { it[ALARM_DAYS] ?: 0x7F }
    val alarmVolume: Flow<Int> = context.dataStore.data.map { it[ALARM_VOLUME] ?: 3 }
    val timerDuration: Flow<Int> = context.dataStore.data.map { it[TIMER_DURATION] ?: 0 }

    // ==================== 屏幕保护 ====================
    private val SCREEN_SAVER_MODE = intPreferencesKey("screen_saver_mode")
    private val SCREEN_SAVER_TIMEOUT = intPreferencesKey("screen_saver_timeout")
    private val CLOCK_STYLE = intPreferencesKey("clock_style")

    val screenSaverMode: Flow<Int> = context.dataStore.data.map { it[SCREEN_SAVER_MODE] ?: 0 }
    val screenSaverTimeout: Flow<Int> = context.dataStore.data.map { it[SCREEN_SAVER_TIMEOUT] ?: 2 }
    val clockStyle: Flow<Int> = context.dataStore.data.map { it[CLOCK_STYLE] ?: 0 }

    // ==================== 系统更新 ====================
    private val AUTO_CHECK_UPDATE = booleanPreferencesKey("auto_check_update")
    private val AUTO_DOWNLOAD_UPDATE = booleanPreferencesKey("auto_download_update")
    private val UPDATE_REMINDER = booleanPreferencesKey("update_reminder")

    val autoCheckUpdate: Flow<Boolean> = context.dataStore.data.map { it[AUTO_CHECK_UPDATE] ?: true }
    val autoDownloadUpdate: Flow<Boolean> = context.dataStore.data.map { it[AUTO_DOWNLOAD_UPDATE] ?: false }
    val updateReminder: Flow<Boolean> = context.dataStore.data.map { it[UPDATE_REMINDER] ?: true }

    // ==================== 开发者选项 ====================
    private val DEVELOPER_MODE = booleanPreferencesKey("developer_mode")
    private val USB_DEBUG = booleanPreferencesKey("usb_debug")
    private val LOGGING = booleanPreferencesKey("logging")
    private val PERFORMANCE_MONITOR = booleanPreferencesKey("performance_monitor")
    private val GPU_RENDER = booleanPreferencesKey("gpu_render")
    private val ANIMATION_SCALE = intPreferencesKey("animation_scale")

    val developerMode: Flow<Boolean> = context.dataStore.data.map { it[DEVELOPER_MODE] ?: false }
    val usbDebug: Flow<Boolean> = context.dataStore.data.map { it[USB_DEBUG] ?: false }
    val logging: Flow<Boolean> = context.dataStore.data.map { it[LOGGING] ?: false }
    val performanceMonitor: Flow<Boolean> = context.dataStore.data.map { it[PERFORMANCE_MONITOR] ?: false }
    val gpuRender: Flow<Boolean> = context.dataStore.data.map { it[GPU_RENDER] ?: false }
    val animationScale: Flow<Int> = context.dataStore.data.map { it[ANIMATION_SCALE] ?: 2 }

    // ==================== 更新方法 ====================
    suspend fun updateDeviceName(value: String) = context.dataStore.edit { it[DEVICE_NAME] = value }

    suspend fun updateWifiOnlyPlay(value: Boolean) = context.dataStore.edit { it[WIFI_ONLY_PLAY] = value }
    suspend fun updateAutoQuality(value: Boolean) = context.dataStore.edit { it[AUTO_QUALITY] = value }
    suspend fun updateMobileWarning(value: Boolean) = context.dataStore.edit { it[MOBILE_WARNING] = value }
    suspend fun updateNetworkProxy(value: Int) = context.dataStore.edit { it[NETWORK_PROXY] = value }

    suspend fun updateAutoBrightness(value: Boolean) = context.dataStore.edit { it[AUTO_BRIGHTNESS] = value }
    suspend fun updateBrightness(value: Int) = context.dataStore.edit { it[BRIGHTNESS] = value }
    suspend fun updateAutoLock(value: Int) = context.dataStore.edit { it[AUTO_LOCK] = value }
    suspend fun updateScreenRotation(value: Boolean) = context.dataStore.edit { it[SCREEN_ROTATION] = value }
    suspend fun updateDarkMode(value: Boolean) = context.dataStore.edit { it[DARK_MODE] = value }
    suspend fun updateDisplayFontSize(value: Int) = context.dataStore.edit { it[DISPLAY_FONT_SIZE] = value }

    suspend fun updateKeySound(value: Boolean) = context.dataStore.edit { it[KEY_SOUND] = value }
    suspend fun updateNotificationSound(value: Boolean) = context.dataStore.edit { it[NOTIFICATION_SOUND] = value }
    suspend fun updateVibration(value: Boolean) = context.dataStore.edit { it[VIBRATION] = value }
    suspend fun updateSoundEffect(value: Int) = context.dataStore.edit { it[SOUND_EFFECT] = value }
    suspend fun updateAudioOutput(value: Int) = context.dataStore.edit { it[AUDIO_OUTPUT] = value }

    suspend fun updateSleepTimer(value: Int) = context.dataStore.edit { it[SLEEP_TIMER] = value }
    suspend fun updateAutoPowerOff(value: Int) = context.dataStore.edit { it[AUTO_POWER_OFF] = value }
    suspend fun updateIdleTimeout(value: Int) = context.dataStore.edit { it[IDLE_TIMEOUT] = value }
    suspend fun updateLowPowerMode(value: Boolean) = context.dataStore.edit { it[LOW_POWER_MODE] = value }

    suspend fun updateDefaultStorage(value: Int) = context.dataStore.edit { it[DEFAULT_STORAGE] = value }
    suspend fun updateAutoClearCache(value: Boolean) = context.dataStore.edit { it[AUTO_CLEAR_CACHE] = value }

    suspend fun updateAutoDateTime(value: Boolean) = context.dataStore.edit { it[AUTO_DATE_TIME] = value }
    suspend fun updateAutoTimezone(value: Boolean) = context.dataStore.edit { it[AUTO_TIMEZONE] = value }
    suspend fun updateTimeFormat24(value: Boolean) = context.dataStore.edit { it[TIME_FORMAT24] = value }
    suspend fun updateDateFormat(value: Int) = context.dataStore.edit { it[DATE_FORMAT] = value }

    suspend fun updateSystemLanguage(value: Int) = context.dataStore.edit { it[SYSTEM_LANGUAGE] = value }

    suspend fun updateWakeWord(value: Int) = context.dataStore.edit { it[WAKE_WORD] = value }
    suspend fun updateVoiceFeedback(value: Boolean) = context.dataStore.edit { it[VOICE_FEEDBACK] = value }
    suspend fun updateVoiceLanguageModel(value: Int) = context.dataStore.edit { it[VOICE_LANGUAGE_MODEL] = value }
    suspend fun updateVoiceSensitivity(value: Int) = context.dataStore.edit { it[VOICE_SENSITIVITY] = value }
    suspend fun updateContinuousConversation(value: Boolean) = context.dataStore.edit { it[CONTINUOUS_CONVERSATION] = value }

    suspend fun updateMultiroomEnabled(value: Boolean) = context.dataStore.edit { it[MULTIROOM_ENABLED] = value }
    suspend fun updateBluetoothSpeakerMode(value: Boolean) = context.dataStore.edit { it[BLUETOOTH_SPEAKER_MODE] = value }
    suspend fun updateDevicePairingMode(value: Int) = context.dataStore.edit { it[DEVICE_PAIRING_MODE] = value }

    suspend fun updateAlarmEnabled(value: Boolean) = context.dataStore.edit { it[ALARM_ENABLED] = value }
    suspend fun updateAlarmTime(value: String) = context.dataStore.edit { it[ALARM_TIME] = value }
    suspend fun updateAlarmDays(value: Int) = context.dataStore.edit { it[ALARM_DAYS] = value }
    suspend fun updateAlarmVolume(value: Int) = context.dataStore.edit { it[ALARM_VOLUME] = value }
    suspend fun updateTimerDuration(value: Int) = context.dataStore.edit { it[TIMER_DURATION] = value }

    suspend fun updateScreenSaverMode(value: Int) = context.dataStore.edit { it[SCREEN_SAVER_MODE] = value }
    suspend fun updateScreenSaverTimeout(value: Int) = context.dataStore.edit { it[SCREEN_SAVER_TIMEOUT] = value }
    suspend fun updateClockStyle(value: Int) = context.dataStore.edit { it[CLOCK_STYLE] = value }

    suspend fun updateAutoCheckUpdate(value: Boolean) = context.dataStore.edit { it[AUTO_CHECK_UPDATE] = value }
    suspend fun updateAutoDownloadUpdate(value: Boolean) = context.dataStore.edit { it[AUTO_DOWNLOAD_UPDATE] = value }
    suspend fun updateUpdateReminder(value: Boolean) = context.dataStore.edit { it[UPDATE_REMINDER] = value }

    suspend fun updateDeveloperMode(value: Boolean) = context.dataStore.edit { it[DEVELOPER_MODE] = value }
    suspend fun updateUsbDebug(value: Boolean) = context.dataStore.edit { it[USB_DEBUG] = value }
    suspend fun updateLogging(value: Boolean) = context.dataStore.edit { it[LOGGING] = value }
    suspend fun updatePerformanceMonitor(value: Boolean) = context.dataStore.edit { it[PERFORMANCE_MONITOR] = value }
    suspend fun updateGpuRender(value: Boolean) = context.dataStore.edit { it[GPU_RENDER] = value }
    suspend fun updateAnimationScale(value: Int) = context.dataStore.edit { it[ANIMATION_SCALE] = value }

    suspend fun resetAll() {
        context.dataStore.edit { it.clear() }
    }

    companion object {
        @Volatile
        private var INSTANCE: SystemSettingsPreferences? = null

        fun getInstance(context: Context): SystemSettingsPreferences {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: SystemSettingsPreferences(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}
