package com.android.systemmusic.settings.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

/**
 * 设置数据持久化管理
 */
class SettingsPreferences(private val context: Context) {

    // ==================== 播放设置 ====================
    private val AUDIO_QUALITY = intPreferencesKey("audio_quality")
    private val PLAYBACK_SPEED = intPreferencesKey("playback_speed")
    private val EQUALIZER = booleanPreferencesKey("equalizer")
    private val CROSSFADE = booleanPreferencesKey("crossfade")
    private val GAPLESS = booleanPreferencesKey("gapless")
    private val VOLUME_NORMALIZE = booleanPreferencesKey("volume_normalize")
    private val DOLBY_ATMOS = booleanPreferencesKey("dolby_atmos")

    val audioQuality: Flow<Int> = context.dataStore.data.map { it[AUDIO_QUALITY] ?: 0 }
    val playbackSpeed: Flow<Int> = context.dataStore.data.map { it[PLAYBACK_SPEED] ?: 2 }
    val equalizer: Flow<Boolean> = context.dataStore.data.map { it[EQUALIZER] ?: true }
    val crossfade: Flow<Boolean> = context.dataStore.data.map { it[CROSSFADE] ?: true }
    val gapless: Flow<Boolean> = context.dataStore.data.map { it[GAPLESS] ?: true }
    val volumeNormalize: Flow<Boolean> = context.dataStore.data.map { it[VOLUME_NORMALIZE] ?: false }
    val dolbyAtmos: Flow<Boolean> = context.dataStore.data.map { it[DOLBY_ATMOS] ?: false }

    // ==================== 下载设置 ====================
    private val DOWNLOAD_QUALITY = intPreferencesKey("download_quality")
    private val DOWNLOAD_PATH = intPreferencesKey("download_path")
    private val WIFI_ONLY_DOWNLOAD = booleanPreferencesKey("wifi_only_download")
    private val AUTO_DOWNLOAD_FAVORITES = booleanPreferencesKey("auto_download_favorites")
    private val STREAM_AND_CACHE = booleanPreferencesKey("stream_and_cache")

    val downloadQuality: Flow<Int> = context.dataStore.data.map { it[DOWNLOAD_QUALITY] ?: 1 }
    val downloadPath: Flow<Int> = context.dataStore.data.map { it[DOWNLOAD_PATH] ?: 0 }
    val wifiOnlyDownload: Flow<Boolean> = context.dataStore.data.map { it[WIFI_ONLY_DOWNLOAD] ?: true }
    val autoDownloadFavorites: Flow<Boolean> = context.dataStore.data.map { it[AUTO_DOWNLOAD_FAVORITES] ?: false }
    val streamAndCache: Flow<Boolean> = context.dataStore.data.map { it[STREAM_AND_CACHE] ?: true }

    // ==================== 网络设置 ====================
    private val WIFI_ONLY_PLAY = booleanPreferencesKey("wifi_only_play")
    private val AUTO_QUALITY = booleanPreferencesKey("auto_quality")
    private val MOBILE_WARNING = booleanPreferencesKey("mobile_warning")
    private val NETWORK_PROXY = intPreferencesKey("network_proxy")

    val wifiOnlyPlay: Flow<Boolean> = context.dataStore.data.map { it[WIFI_ONLY_PLAY] ?: false }
    val autoQuality: Flow<Boolean> = context.dataStore.data.map { it[AUTO_QUALITY] ?: true }
    val mobileWarning: Flow<Boolean> = context.dataStore.data.map { it[MOBILE_WARNING] ?: true }
    val networkProxy: Flow<Int> = context.dataStore.data.map { it[NETWORK_PROXY] ?: 0 }

    // ==================== 主题外观 ====================
    private val THEME_COLOR = intPreferencesKey("theme_color")
    private val DISPLAY_MODE = intPreferencesKey("display_mode")
    private val FONT_SIZE = floatPreferencesKey("font_size")
    private val ANIMATION = booleanPreferencesKey("animation")

    val themeColor: Flow<Int> = context.dataStore.data.map { it[THEME_COLOR] ?: 0 }
    val displayMode: Flow<Int> = context.dataStore.data.map { it[DISPLAY_MODE] ?: 0 }
    val fontSize: Flow<Float> = context.dataStore.data.map { it[FONT_SIZE] ?: 1.0f }
    val animation: Flow<Boolean> = context.dataStore.data.map { it[ANIMATION] ?: true }

    // ==================== 通知设置 ====================
    private val PUSH_NOTIFICATION = booleanPreferencesKey("push_notification")
    private val DAILY_RECOMMEND = booleanPreferencesKey("daily_recommend")
    private val NEW_SONG_ALERT = booleanPreferencesKey("new_song_alert")
    private val EVENT_NOTIFICATION = booleanPreferencesKey("event_notification")
    private val COMMENT_REPLY = booleanPreferencesKey("comment_reply")

    val pushNotification: Flow<Boolean> = context.dataStore.data.map { it[PUSH_NOTIFICATION] ?: true }
    val dailyRecommend: Flow<Boolean> = context.dataStore.data.map { it[DAILY_RECOMMEND] ?: false }
    val newSongAlert: Flow<Boolean> = context.dataStore.data.map { it[NEW_SONG_ALERT] ?: true }
    val eventNotification: Flow<Boolean> = context.dataStore.data.map { it[EVENT_NOTIFICATION] ?: false }
    val commentReply: Flow<Boolean> = context.dataStore.data.map { it[COMMENT_REPLY] ?: true }

    // ==================== 隐私设置 ====================
    private val HISTORY_PUBLIC = booleanPreferencesKey("history_public")
    private val PLAYLIST_PUBLIC = booleanPreferencesKey("playlist_public")
    private val PROFILE_VISIBLE = booleanPreferencesKey("profile_visible")
    private val PERSONALIZED_RECOMMEND = booleanPreferencesKey("personalized_recommend")

    val historyPublic: Flow<Boolean> = context.dataStore.data.map { it[HISTORY_PUBLIC] ?: false }
    val playlistPublic: Flow<Boolean> = context.dataStore.data.map { it[PLAYLIST_PUBLIC] ?: true }
    val profileVisible: Flow<Boolean> = context.dataStore.data.map { it[PROFILE_VISIBLE] ?: true }
    val personalizedRecommend: Flow<Boolean> = context.dataStore.data.map { it[PERSONALIZED_RECOMMEND] ?: true }

    // ==================== 系统设置 ====================
    private val SYSTEM_LANGUAGE = intPreferencesKey("system_language")
    private val TIMEZONE = intPreferencesKey("timezone")
    private val AUTO_SLEEP = intPreferencesKey("auto_sleep")
    private val AUTO_START = booleanPreferencesKey("auto_start")
    private val BACKGROUND_RUN = booleanPreferencesKey("background_run")

    val systemLanguage: Flow<Int> = context.dataStore.data.map { it[SYSTEM_LANGUAGE] ?: 0 }
    val timezone: Flow<Int> = context.dataStore.data.map { it[TIMEZONE] ?: 0 }
    val autoSleep: Flow<Int> = context.dataStore.data.map { it[AUTO_SLEEP] ?: 2 }
    val autoStart: Flow<Boolean> = context.dataStore.data.map { it[AUTO_START] ?: true }
    val backgroundRun: Flow<Boolean> = context.dataStore.data.map { it[BACKGROUND_RUN] ?: true }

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
    private val SYSTEM_VOLUME = booleanPreferencesKey("system_volume")
    private val MEDIA_VOLUME = intPreferencesKey("media_volume")
    private val KEY_SOUND = booleanPreferencesKey("key_sound")
    private val NOTIFICATION_SOUND = booleanPreferencesKey("notification_sound")
    private val VIBRATION = booleanPreferencesKey("vibration")
    private val SOUND_EFFECT = intPreferencesKey("sound_effect")

    val systemVolume: Flow<Boolean> = context.dataStore.data.map { it[SYSTEM_VOLUME] ?: true }
    val mediaVolume: Flow<Int> = context.dataStore.data.map { it[MEDIA_VOLUME] ?: 3 }
    val keySound: Flow<Boolean> = context.dataStore.data.map { it[KEY_SOUND] ?: true }
    val notificationSound: Flow<Boolean> = context.dataStore.data.map { it[NOTIFICATION_SOUND] ?: true }
    val vibration: Flow<Boolean> = context.dataStore.data.map { it[VIBRATION] ?: false }
    val soundEffect: Flow<Int> = context.dataStore.data.map { it[SOUND_EFFECT] ?: 0 }

    // ==================== 存储设置 ====================
    private val DEFAULT_STORAGE = intPreferencesKey("default_storage")
    private val AUTO_CLEAR_CACHE = booleanPreferencesKey("auto_clear_cache")

    val defaultStorage: Flow<Int> = context.dataStore.data.map { it[DEFAULT_STORAGE] ?: 0 }
    val autoClearCache: Flow<Boolean> = context.dataStore.data.map { it[AUTO_CLEAR_CACHE] ?: false }

    // ==================== 更新设置 ====================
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

    // ==================== 播放设置更新 ====================
    suspend fun updateAudioQuality(value: Int) = context.dataStore.edit { it[AUDIO_QUALITY] = value }
    suspend fun updatePlaybackSpeed(value: Int) = context.dataStore.edit { it[PLAYBACK_SPEED] = value }
    suspend fun updateEqualizer(value: Boolean) = context.dataStore.edit { it[EQUALIZER] = value }
    suspend fun updateCrossfade(value: Boolean) = context.dataStore.edit { it[CROSSFADE] = value }
    suspend fun updateGapless(value: Boolean) = context.dataStore.edit { it[GAPLESS] = value }
    suspend fun updateVolumeNormalize(value: Boolean) = context.dataStore.edit { it[VOLUME_NORMALIZE] = value }
    suspend fun updateDolbyAtmos(value: Boolean) = context.dataStore.edit { it[DOLBY_ATMOS] = value }

    // ==================== 下载设置更新 ====================
    suspend fun updateDownloadQuality(value: Int) = context.dataStore.edit { it[DOWNLOAD_QUALITY] = value }
    suspend fun updateDownloadPath(value: Int) = context.dataStore.edit { it[DOWNLOAD_PATH] = value }
    suspend fun updateWifiOnlyDownload(value: Boolean) = context.dataStore.edit { it[WIFI_ONLY_DOWNLOAD] = value }
    suspend fun updateAutoDownloadFavorites(value: Boolean) = context.dataStore.edit { it[AUTO_DOWNLOAD_FAVORITES] = value }
    suspend fun updateStreamAndCache(value: Boolean) = context.dataStore.edit { it[STREAM_AND_CACHE] = value }

    // ==================== 网络设置更新 ====================
    suspend fun updateWifiOnlyPlay(value: Boolean) = context.dataStore.edit { it[WIFI_ONLY_PLAY] = value }
    suspend fun updateAutoQuality(value: Boolean) = context.dataStore.edit { it[AUTO_QUALITY] = value }
    suspend fun updateMobileWarning(value: Boolean) = context.dataStore.edit { it[MOBILE_WARNING] = value }
    suspend fun updateNetworkProxy(value: Int) = context.dataStore.edit { it[NETWORK_PROXY] = value }

    // ==================== 主题外观更新 ====================
    suspend fun updateThemeColor(value: Int) = context.dataStore.edit { it[THEME_COLOR] = value }
    suspend fun updateDisplayMode(value: Int) = context.dataStore.edit { it[DISPLAY_MODE] = value }
    suspend fun updateFontSize(value: Float) = context.dataStore.edit { it[FONT_SIZE] = value }
    suspend fun updateAnimation(value: Boolean) = context.dataStore.edit { it[ANIMATION] = value }

    // ==================== 通知设置更新 ====================
    suspend fun updatePushNotification(value: Boolean) = context.dataStore.edit { it[PUSH_NOTIFICATION] = value }
    suspend fun updateDailyRecommend(value: Boolean) = context.dataStore.edit { it[DAILY_RECOMMEND] = value }
    suspend fun updateNewSongAlert(value: Boolean) = context.dataStore.edit { it[NEW_SONG_ALERT] = value }
    suspend fun updateEventNotification(value: Boolean) = context.dataStore.edit { it[EVENT_NOTIFICATION] = value }
    suspend fun updateCommentReply(value: Boolean) = context.dataStore.edit { it[COMMENT_REPLY] = value }

    // ==================== 隐私设置更新 ====================
    suspend fun updateHistoryPublic(value: Boolean) = context.dataStore.edit { it[HISTORY_PUBLIC] = value }
    suspend fun updatePlaylistPublic(value: Boolean) = context.dataStore.edit { it[PLAYLIST_PUBLIC] = value }
    suspend fun updateProfileVisible(value: Boolean) = context.dataStore.edit { it[PROFILE_VISIBLE] = value }
    suspend fun updatePersonalizedRecommend(value: Boolean) = context.dataStore.edit { it[PERSONALIZED_RECOMMEND] = value }

    // ==================== 系统设置更新 ====================
    suspend fun updateSystemLanguage(value: Int) = context.dataStore.edit { it[SYSTEM_LANGUAGE] = value }
    suspend fun updateTimezone(value: Int) = context.dataStore.edit { it[TIMEZONE] = value }
    suspend fun updateAutoSleep(value: Int) = context.dataStore.edit { it[AUTO_SLEEP] = value }
    suspend fun updateAutoStart(value: Boolean) = context.dataStore.edit { it[AUTO_START] = value }
    suspend fun updateBackgroundRun(value: Boolean) = context.dataStore.edit { it[BACKGROUND_RUN] = value }

    // ==================== 显示设置更新 ====================
    suspend fun updateAutoBrightness(value: Boolean) = context.dataStore.edit { it[AUTO_BRIGHTNESS] = value }
    suspend fun updateBrightness(value: Int) = context.dataStore.edit { it[BRIGHTNESS] = value }
    suspend fun updateAutoLock(value: Int) = context.dataStore.edit { it[AUTO_LOCK] = value }
    suspend fun updateScreenRotation(value: Boolean) = context.dataStore.edit { it[SCREEN_ROTATION] = value }
    suspend fun updateDarkMode(value: Boolean) = context.dataStore.edit { it[DARK_MODE] = value }
    suspend fun updateDisplayFontSize(value: Int) = context.dataStore.edit { it[DISPLAY_FONT_SIZE] = value }

    // ==================== 声音设置更新 ====================
    suspend fun updateSystemVolume(value: Boolean) = context.dataStore.edit { it[SYSTEM_VOLUME] = value }
    suspend fun updateMediaVolume(value: Int) = context.dataStore.edit { it[MEDIA_VOLUME] = value }
    suspend fun updateKeySound(value: Boolean) = context.dataStore.edit { it[KEY_SOUND] = value }
    suspend fun updateNotificationSound(value: Boolean) = context.dataStore.edit { it[NOTIFICATION_SOUND] = value }
    suspend fun updateVibration(value: Boolean) = context.dataStore.edit { it[VIBRATION] = value }
    suspend fun updateSoundEffect(value: Int) = context.dataStore.edit { it[SOUND_EFFECT] = value }

    // ==================== 存储设置更新 ====================
    suspend fun updateDefaultStorage(value: Int) = context.dataStore.edit { it[DEFAULT_STORAGE] = value }
    suspend fun updateAutoClearCache(value: Boolean) = context.dataStore.edit { it[AUTO_CLEAR_CACHE] = value }

    // ==================== 更新设置更新 ====================
    suspend fun updateAutoCheckUpdate(value: Boolean) = context.dataStore.edit { it[AUTO_CHECK_UPDATE] = value }
    suspend fun updateAutoDownloadUpdate(value: Boolean) = context.dataStore.edit { it[AUTO_DOWNLOAD_UPDATE] = value }
    suspend fun updateUpdateReminder(value: Boolean) = context.dataStore.edit { it[UPDATE_REMINDER] = value }

    // ==================== 开发者选项更新 ====================
    suspend fun updateDeveloperMode(value: Boolean) = context.dataStore.edit { it[DEVELOPER_MODE] = value }
    suspend fun updateUsbDebug(value: Boolean) = context.dataStore.edit { it[USB_DEBUG] = value }
    suspend fun updateLogging(value: Boolean) = context.dataStore.edit { it[LOGGING] = value }
    suspend fun updatePerformanceMonitor(value: Boolean) = context.dataStore.edit { it[PERFORMANCE_MONITOR] = value }
    suspend fun updateGpuRender(value: Boolean) = context.dataStore.edit { it[GPU_RENDER] = value }
    suspend fun updateAnimationScale(value: Int) = context.dataStore.edit { it[ANIMATION_SCALE] = value }

    companion object {
        @Volatile
        private var INSTANCE: SettingsPreferences? = null

        fun getInstance(context: Context): SettingsPreferences {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: SettingsPreferences(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}
