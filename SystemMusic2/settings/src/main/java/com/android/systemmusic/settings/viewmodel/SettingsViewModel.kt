package com.android.systemmusic.settings.viewmodel

import android.media.AudioManager
import androidx.lifecycle.viewModelScope
import com.android.systemmusic.base.ui.BaseViewModel
import com.android.systemmusic.settings.data.SettingsPreferences
import com.android.systemmusic.settings.util.SystemSettingsHelper
import com.android.systemmusic.settings.util.WifiStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SettingsViewModel(
    private val preferences: SettingsPreferences
) : BaseViewModel() {

    // ==================== 播放设置 ====================
    val audioQuality: StateFlow<Int> = preferences.audioQuality.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
    val playbackSpeed: StateFlow<Int> = preferences.playbackSpeed.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 2)
    val equalizer: StateFlow<Boolean> = preferences.equalizer.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)
    val crossfade: StateFlow<Boolean> = preferences.crossfade.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)
    val gapless: StateFlow<Boolean> = preferences.gapless.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)
    val volumeNormalize: StateFlow<Boolean> = preferences.volumeNormalize.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)
    val dolbyAtmos: StateFlow<Boolean> = preferences.dolbyAtmos.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    // ==================== 下载设置 ====================
    val downloadQuality: StateFlow<Int> = preferences.downloadQuality.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 1)
    val downloadPath: StateFlow<Int> = preferences.downloadPath.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
    val wifiOnlyDownload: StateFlow<Boolean> = preferences.wifiOnlyDownload.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)
    val autoDownloadFavorites: StateFlow<Boolean> = preferences.autoDownloadFavorites.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)
    val streamAndCache: StateFlow<Boolean> = preferences.streamAndCache.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    // ==================== 网络设置 ====================
    val wifiOnlyPlay: StateFlow<Boolean> = preferences.wifiOnlyPlay.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)
    val autoQuality: StateFlow<Boolean> = preferences.autoQuality.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)
    val mobileWarning: StateFlow<Boolean> = preferences.mobileWarning.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)
    val networkProxy: StateFlow<Int> = preferences.networkProxy.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // ==================== 主题外观 ====================
    val themeColor: StateFlow<Int> = preferences.themeColor.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
    val displayMode: StateFlow<Int> = preferences.displayMode.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
    val fontSize: StateFlow<Float> = preferences.fontSize.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 1.0f)
    val animation: StateFlow<Boolean> = preferences.animation.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    // ==================== 通知设置 ====================
    val pushNotification: StateFlow<Boolean> = preferences.pushNotification.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)
    val dailyRecommend: StateFlow<Boolean> = preferences.dailyRecommend.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)
    val newSongAlert: StateFlow<Boolean> = preferences.newSongAlert.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)
    val eventNotification: StateFlow<Boolean> = preferences.eventNotification.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)
    val commentReply: StateFlow<Boolean> = preferences.commentReply.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    // ==================== 隐私设置 ====================
    val historyPublic: StateFlow<Boolean> = preferences.historyPublic.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)
    val playlistPublic: StateFlow<Boolean> = preferences.playlistPublic.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)
    val profileVisible: StateFlow<Boolean> = preferences.profileVisible.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)
    val personalizedRecommend: StateFlow<Boolean> = preferences.personalizedRecommend.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    // ==================== 系统设置 ====================
    val systemLanguage: StateFlow<Int> = preferences.systemLanguage.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
    val timezone: StateFlow<Int> = preferences.timezone.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
    val autoSleep: StateFlow<Int> = preferences.autoSleep.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 2)
    val autoStart: StateFlow<Boolean> = preferences.autoStart.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)
    val backgroundRun: StateFlow<Boolean> = preferences.backgroundRun.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    // ==================== 显示设置 ====================
    val autoBrightness: StateFlow<Boolean> = preferences.autoBrightness.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)
    val brightness: StateFlow<Int> = preferences.brightness.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 2)
    val autoLock: StateFlow<Int> = preferences.autoLock.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 2)
    val screenRotation: StateFlow<Boolean> = preferences.screenRotation.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)
    val darkMode: StateFlow<Boolean> = preferences.darkMode.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)
    val displayFontSize: StateFlow<Int> = preferences.displayFontSize.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 1)

    // ==================== 声音设置 ====================
    val systemVolume: StateFlow<Boolean> = preferences.systemVolume.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)
    val mediaVolume: StateFlow<Int> = preferences.mediaVolume.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 3)
    val keySound: StateFlow<Boolean> = preferences.keySound.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)
    val notificationSound: StateFlow<Boolean> = preferences.notificationSound.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)
    val vibration: StateFlow<Boolean> = preferences.vibration.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)
    val soundEffect: StateFlow<Int> = preferences.soundEffect.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // ==================== 存储设置 ====================
    val defaultStorage: StateFlow<Int> = preferences.defaultStorage.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
    val autoClearCache: StateFlow<Boolean> = preferences.autoClearCache.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    // ==================== 更新设置 ====================
    val autoCheckUpdate: StateFlow<Boolean> = preferences.autoCheckUpdate.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)
    val autoDownloadUpdate: StateFlow<Boolean> = preferences.autoDownloadUpdate.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)
    val updateReminder: StateFlow<Boolean> = preferences.updateReminder.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    // ==================== 开发者选项 ====================
    val developerMode: StateFlow<Boolean> = preferences.developerMode.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)
    val usbDebug: StateFlow<Boolean> = preferences.usbDebug.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)
    val logging: StateFlow<Boolean> = preferences.logging.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)
    val performanceMonitor: StateFlow<Boolean> = preferences.performanceMonitor.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)
    val gpuRender: StateFlow<Boolean> = preferences.gpuRender.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)
    val animationScale: StateFlow<Int> = preferences.animationScale.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 2)

    // ==================== 更新方法 ====================

    // 播放设置
    fun setAudioQuality(value: Int) = viewModelScope.launch { preferences.updateAudioQuality(value) }
    fun setPlaybackSpeed(value: Int) = viewModelScope.launch { preferences.updatePlaybackSpeed(value) }
    fun setEqualizer(value: Boolean) = viewModelScope.launch { preferences.updateEqualizer(value) }
    fun setCrossfade(value: Boolean) = viewModelScope.launch { preferences.updateCrossfade(value) }
    fun setGapless(value: Boolean) = viewModelScope.launch { preferences.updateGapless(value) }
    fun setVolumeNormalize(value: Boolean) = viewModelScope.launch { preferences.updateVolumeNormalize(value) }
    fun setDolbyAtmos(value: Boolean) = viewModelScope.launch { preferences.updateDolbyAtmos(value) }

    // 下载设置
    fun setDownloadQuality(value: Int) = viewModelScope.launch { preferences.updateDownloadQuality(value) }
    fun setDownloadPath(value: Int) = viewModelScope.launch { preferences.updateDownloadPath(value) }
    fun setWifiOnlyDownload(value: Boolean) = viewModelScope.launch { preferences.updateWifiOnlyDownload(value) }
    fun setAutoDownloadFavorites(value: Boolean) = viewModelScope.launch { preferences.updateAutoDownloadFavorites(value) }
    fun setStreamAndCache(value: Boolean) = viewModelScope.launch { preferences.updateStreamAndCache(value) }

    // 网络设置
    fun setWifiOnlyPlay(value: Boolean) = viewModelScope.launch { preferences.updateWifiOnlyPlay(value) }
    fun setAutoQuality(value: Boolean) = viewModelScope.launch { preferences.updateAutoQuality(value) }
    fun setMobileWarning(value: Boolean) = viewModelScope.launch { preferences.updateMobileWarning(value) }
    fun setNetworkProxy(value: Int) = viewModelScope.launch { preferences.updateNetworkProxy(value) }

    // 主题外观
    fun setThemeColor(value: Int) = viewModelScope.launch { preferences.updateThemeColor(value) }
    fun setDisplayMode(value: Int) = viewModelScope.launch { preferences.updateDisplayMode(value) }
    fun setFontSize(value: Float) = viewModelScope.launch { preferences.updateFontSize(value) }
    fun setAnimation(value: Boolean) = viewModelScope.launch { preferences.updateAnimation(value) }

    // 通知设置
    fun setPushNotification(value: Boolean) = viewModelScope.launch { preferences.updatePushNotification(value) }
    fun setDailyRecommend(value: Boolean) = viewModelScope.launch { preferences.updateDailyRecommend(value) }
    fun setNewSongAlert(value: Boolean) = viewModelScope.launch { preferences.updateNewSongAlert(value) }
    fun setEventNotification(value: Boolean) = viewModelScope.launch { preferences.updateEventNotification(value) }
    fun setCommentReply(value: Boolean) = viewModelScope.launch { preferences.updateCommentReply(value) }

    // 隐私设置
    fun setHistoryPublic(value: Boolean) = viewModelScope.launch { preferences.updateHistoryPublic(value) }
    fun setPlaylistPublic(value: Boolean) = viewModelScope.launch { preferences.updatePlaylistPublic(value) }
    fun setProfileVisible(value: Boolean) = viewModelScope.launch { preferences.updateProfileVisible(value) }
    fun setPersonalizedRecommend(value: Boolean) = viewModelScope.launch { preferences.updatePersonalizedRecommend(value) }

    // 系统设置
    fun setSystemLanguage(value: Int) = viewModelScope.launch { preferences.updateSystemLanguage(value) }
    fun setTimezone(value: Int) = viewModelScope.launch { preferences.updateTimezone(value) }
    fun setAutoSleep(value: Int) = viewModelScope.launch { preferences.updateAutoSleep(value) }
    fun setAutoStart(value: Boolean) = viewModelScope.launch { preferences.updateAutoStart(value) }
    fun setBackgroundRun(value: Boolean) = viewModelScope.launch { preferences.updateBackgroundRun(value) }

    // 显示设置
    fun setAutoBrightness(value: Boolean) = viewModelScope.launch { preferences.updateAutoBrightness(value) }
    fun setBrightness(value: Int) = viewModelScope.launch { preferences.updateBrightness(value) }
    fun setAutoLock(value: Int) = viewModelScope.launch { preferences.updateAutoLock(value) }
    fun setScreenRotation(value: Boolean) = viewModelScope.launch { preferences.updateScreenRotation(value) }
    fun setDarkMode(value: Boolean) = viewModelScope.launch { preferences.updateDarkMode(value) }
    fun setDisplayFontSize(value: Int) = viewModelScope.launch { preferences.updateDisplayFontSize(value) }

    // 声音设置
    fun setSystemVolume(value: Boolean) = viewModelScope.launch { preferences.updateSystemVolume(value) }
    fun setMediaVolume(value: Int) = viewModelScope.launch { preferences.updateMediaVolume(value) }
    fun setKeySound(value: Boolean) = viewModelScope.launch { preferences.updateKeySound(value) }
    fun setNotificationSound(value: Boolean) = viewModelScope.launch { preferences.updateNotificationSound(value) }
    fun setVibration(value: Boolean) = viewModelScope.launch { preferences.updateVibration(value) }
    fun setSoundEffect(value: Int) = viewModelScope.launch { preferences.updateSoundEffect(value) }

    // 存储设置
    fun setDefaultStorage(value: Int) = viewModelScope.launch { preferences.updateDefaultStorage(value) }
    fun setAutoClearCache(value: Boolean) = viewModelScope.launch { preferences.updateAutoClearCache(value) }

    // 更新设置
    fun setAutoCheckUpdate(value: Boolean) = viewModelScope.launch { preferences.updateAutoCheckUpdate(value) }
    fun setAutoDownloadUpdate(value: Boolean) = viewModelScope.launch { preferences.updateAutoDownloadUpdate(value) }
    fun setUpdateReminder(value: Boolean) = viewModelScope.launch { preferences.updateUpdateReminder(value) }

    // 开发者选项
    fun setDeveloperMode(value: Boolean) = viewModelScope.launch { preferences.updateDeveloperMode(value) }
    fun setUsbDebug(value: Boolean) = viewModelScope.launch { preferences.updateUsbDebug(value) }
    fun setLogging(value: Boolean) = viewModelScope.launch { preferences.updateLogging(value) }
    fun setPerformanceMonitor(value: Boolean) = viewModelScope.launch { preferences.updatePerformanceMonitor(value) }
    fun setGpuRender(value: Boolean) = viewModelScope.launch { preferences.updateGpuRender(value) }
    fun setAnimationScale(value: Int) = viewModelScope.launch { preferences.updateAnimationScale(value) }

    // ==================== 系统实时状态 ====================

    private var systemHelper: SystemSettingsHelper? = null

    fun initSystemHelper(helper: SystemSettingsHelper) {
        systemHelper = helper
        refreshSystemState()
    }

    private val _wifiStatus = MutableStateFlow(WifiStatus())
    val wifiStatus: StateFlow<WifiStatus> = _wifiStatus.asStateFlow()

    private val _mediaVolume = MutableStateFlow(0)
    val systemMediaVolume: StateFlow<Int> = _mediaVolume.asStateFlow()

    private val _maxMediaVolume = MutableStateFlow(15)
    val systemMaxMediaVolume: StateFlow<Int> = _maxMediaVolume.asStateFlow()

    private val _ringVolume = MutableStateFlow(0)
    val systemRingVolume: StateFlow<Int> = _ringVolume.asStateFlow()

    private val _maxRingVolume = MutableStateFlow(15)
    val systemMaxRingVolume: StateFlow<Int> = _maxRingVolume.asStateFlow()

    private val _alarmVolume = MutableStateFlow(0)
    val systemAlarmVolume: StateFlow<Int> = _alarmVolume.asStateFlow()

    private val _maxAlarmVolume = MutableStateFlow(15)
    val systemMaxAlarmVolume: StateFlow<Int> = _maxAlarmVolume.asStateFlow()

    private val _brightness = MutableStateFlow(128)
    val systemBrightness: StateFlow<Int> = _brightness.asStateFlow()

    private val _autoBrightness = MutableStateFlow(false)
    val systemAutoBrightness: StateFlow<Boolean> = _autoBrightness.asStateFlow()

    private val _bluetoothEnabled = MutableStateFlow(false)
    val systemBluetoothEnabled: StateFlow<Boolean> = _bluetoothEnabled.asStateFlow()

    private val _canWriteSettings = MutableStateFlow(false)
    val canWriteSettings: StateFlow<Boolean> = _canWriteSettings.asStateFlow()

    fun refreshSystemState() {
        viewModelScope.launch {
            val helper = systemHelper ?: return@launch
            withContext(Dispatchers.IO) {
                _wifiStatus.value = helper.getWifiStatus()
                _mediaVolume.value = helper.getVolume(AudioManager.STREAM_MUSIC)
                _maxMediaVolume.value = helper.getMaxVolume(AudioManager.STREAM_MUSIC)
                _ringVolume.value = helper.getVolume(AudioManager.STREAM_RING)
                _maxRingVolume.value = helper.getMaxVolume(AudioManager.STREAM_RING)
                _alarmVolume.value = helper.getVolume(AudioManager.STREAM_ALARM)
                _maxAlarmVolume.value = helper.getMaxVolume(AudioManager.STREAM_ALARM)
                _brightness.value = helper.getBrightness()
                _autoBrightness.value = helper.isAutoBrightnessEnabled()
                _bluetoothEnabled.value = helper.isBluetoothEnabled()
                _canWriteSettings.value = helper.canWriteSettings()
            }
        }
    }

    fun setSystemMediaVolume(value: Int) {
        systemHelper?.setVolume(AudioManager.STREAM_MUSIC, value)
        _mediaVolume.value = value
    }

    fun setSystemRingVolume(value: Int) {
        systemHelper?.setVolume(AudioManager.STREAM_RING, value)
        _ringVolume.value = value
    }

    fun setSystemAlarmVolume(value: Int) {
        systemHelper?.setVolume(AudioManager.STREAM_ALARM, value)
        _alarmVolume.value = value
    }

    fun setSystemBrightness(value: Int) {
        systemHelper?.setBrightness(value)
        _brightness.value = value
    }

    fun setSystemAutoBrightness(enabled: Boolean) {
        systemHelper?.setAutoBrightness(enabled)
        _autoBrightness.value = enabled
    }
}
