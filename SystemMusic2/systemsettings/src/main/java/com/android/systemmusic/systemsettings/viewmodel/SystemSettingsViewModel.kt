package com.android.systemmusic.systemsettings.viewmodel

import android.media.AudioManager
import androidx.lifecycle.viewModelScope
import com.android.systemmusic.base.ui.BaseViewModel
import com.android.systemmusic.systemsettings.data.SystemSettingsPreferences
import com.android.systemmusic.systemsettings.util.BatteryInfo
import com.android.systemmusic.systemsettings.util.DeviceInfo
import com.android.systemmusic.systemsettings.util.StorageInfo
import com.android.systemmusic.systemsettings.util.SystemSettingsHelperExt
import com.android.systemmusic.systemsettings.util.WifiStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SystemSettingsViewModel(
    private val preferences: SystemSettingsPreferences
) : BaseViewModel() {

    // ==================== 设备信息 ====================
    val deviceName: StateFlow<String> = preferences.deviceName.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "Harmonia 智能音箱")

    // ==================== 网络连接 ====================
    val wifiOnlyPlay: StateFlow<Boolean> = preferences.wifiOnlyPlay.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)
    val autoQuality: StateFlow<Boolean> = preferences.autoQuality.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)
    val mobileWarning: StateFlow<Boolean> = preferences.mobileWarning.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)
    val networkProxy: StateFlow<Int> = preferences.networkProxy.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // ==================== 显示设置 ====================
    val autoBrightness: StateFlow<Boolean> = preferences.autoBrightness.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)
    val brightness: StateFlow<Int> = preferences.brightness.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 2)
    val autoLock: StateFlow<Int> = preferences.autoLock.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 2)
    val screenRotation: StateFlow<Boolean> = preferences.screenRotation.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)
    val darkMode: StateFlow<Boolean> = preferences.darkMode.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)
    val displayFontSize: StateFlow<Int> = preferences.displayFontSize.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 1)

    // ==================== 声音设置 ====================
    val keySound: StateFlow<Boolean> = preferences.keySound.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)
    val notificationSound: StateFlow<Boolean> = preferences.notificationSound.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)
    val vibration: StateFlow<Boolean> = preferences.vibration.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)
    val soundEffect: StateFlow<Int> = preferences.soundEffect.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
    val audioOutput: StateFlow<Int> = preferences.audioOutput.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // ==================== 电源管理 ====================
    val sleepTimer: StateFlow<Int> = preferences.sleepTimer.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
    val autoPowerOff: StateFlow<Int> = preferences.autoPowerOff.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
    val idleTimeout: StateFlow<Int> = preferences.idleTimeout.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 1)
    val lowPowerMode: StateFlow<Boolean> = preferences.lowPowerMode.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    // ==================== 存储管理 ====================
    val defaultStorage: StateFlow<Int> = preferences.defaultStorage.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
    val autoClearCache: StateFlow<Boolean> = preferences.autoClearCache.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    // ==================== 日期时间 ====================
    val autoDateTime: StateFlow<Boolean> = preferences.autoDateTime.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)
    val autoTimezone: StateFlow<Boolean> = preferences.autoTimezone.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)
    val timeFormat24: StateFlow<Boolean> = preferences.timeFormat24.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)
    val dateFormat: StateFlow<Int> = preferences.dateFormat.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // ==================== 语言输入 ====================
    val systemLanguage: StateFlow<Int> = preferences.systemLanguage.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // ==================== 语音助手 ====================
    val wakeWord: StateFlow<Int> = preferences.wakeWord.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
    val voiceFeedback: StateFlow<Boolean> = preferences.voiceFeedback.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)
    val voiceLanguageModel: StateFlow<Int> = preferences.voiceLanguageModel.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
    val voiceSensitivity: StateFlow<Int> = preferences.voiceSensitivity.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 1)
    val continuousConversation: StateFlow<Boolean> = preferences.continuousConversation.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    // ==================== 设备配网 ====================
    val multiroomEnabled: StateFlow<Boolean> = preferences.multiroomEnabled.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)
    val bluetoothSpeakerMode: StateFlow<Boolean> = preferences.bluetoothSpeakerMode.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)
    val devicePairingMode: StateFlow<Int> = preferences.devicePairingMode.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // ==================== 闹钟定时 ====================
    val alarmEnabled: StateFlow<Boolean> = preferences.alarmEnabled.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)
    val alarmTime: StateFlow<String> = preferences.alarmTime.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "07:00")
    val alarmDays: StateFlow<Int> = preferences.alarmDays.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0x7F)
    val alarmVolume: StateFlow<Int> = preferences.alarmVolume.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 3)
    val timerDuration: StateFlow<Int> = preferences.timerDuration.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // ==================== 屏幕保护 ====================
    val screenSaverMode: StateFlow<Int> = preferences.screenSaverMode.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
    val screenSaverTimeout: StateFlow<Int> = preferences.screenSaverTimeout.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 2)
    val clockStyle: StateFlow<Int> = preferences.clockStyle.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // ==================== 系统更新 ====================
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

    // ==================== 系统实时状态 ====================

    private var systemHelper: SystemSettingsHelperExt? = null
    private val systemChangeCallback: () -> Unit = { refreshVolumeState() }

    fun initSystemHelper(helper: SystemSettingsHelperExt) {
        systemHelper = helper
        refreshSystemState()
        helper.registerVolumeObserver(systemChangeCallback)
    }

    override fun onCleared() {
        super.onCleared()
        systemHelper?.unregisterVolumeObserver(systemChangeCallback)
    }

    private val _wifiStatus = MutableStateFlow(WifiStatus())
    val wifiStatus: StateFlow<WifiStatus> = _wifiStatus.asStateFlow()

    private val _batteryInfo = MutableStateFlow(BatteryInfo())
    val batteryInfo: StateFlow<BatteryInfo> = _batteryInfo.asStateFlow()

    private val _storageInfo = MutableStateFlow(StorageInfo())
    val storageInfo: StateFlow<StorageInfo> = _storageInfo.asStateFlow()

    private val _deviceInfo = MutableStateFlow(DeviceInfo())
    val deviceInfo: StateFlow<DeviceInfo> = _deviceInfo.asStateFlow()

    private val _mediaVolume = MutableStateFlow(0)
    val systemMediaVolume: StateFlow<Int> = _mediaVolume.asStateFlow()

    private val _maxMediaVolume = MutableStateFlow(15)
    val systemMaxMediaVolume: StateFlow<Int> = _maxMediaVolume.asStateFlow()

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
                _batteryInfo.value = helper.getBatteryInfo()
                _storageInfo.value = helper.getStorageInfo()
                _deviceInfo.value = helper.getDeviceInfo()
                _brightness.value = helper.getBrightness()
                _autoBrightness.value = helper.isAutoBrightnessEnabled()
                _bluetoothEnabled.value = helper.isBluetoothEnabled()
                _canWriteSettings.value = helper.canWriteSettings()
            }
            refreshVolumeState()
        }
    }

    fun refreshVolumeState() {
        val helper = systemHelper ?: return
        _mediaVolume.value = helper.getVolume(AudioManager.STREAM_MUSIC)
        _maxMediaVolume.value = helper.getMaxVolume(AudioManager.STREAM_MUSIC)
    }

    fun setSystemMediaVolume(value: Int) {
        val h = systemHelper ?: return
        h.setVolume(AudioManager.STREAM_MUSIC, value)
        _mediaVolume.value = h.getVolume(AudioManager.STREAM_MUSIC)
    }

    fun setSystemBrightness(value: Int) {
        systemHelper?.setBrightness(value)
        _brightness.value = systemHelper?.getBrightness() ?: value
    }

    fun setSystemAutoBrightness(enabled: Boolean) {
        systemHelper?.setAutoBrightness(enabled)
        _autoBrightness.value = enabled
    }

    fun clearCache() {
        systemHelper?.clearAppCache()
        refreshSystemState()
    }

    fun resetAllSettings() {
        viewModelScope.launch {
            preferences.resetAll()
            refreshSystemState()
        }
    }

    fun factoryReset() {
        viewModelScope.launch {
            preferences.resetAll()
            systemHelper?.clearAppCache()
            refreshSystemState()
        }
    }

    // ==================== 设置方法 ====================

    // 设备信息
    fun setDeviceName(value: String) = viewModelScope.launch { preferences.updateDeviceName(value) }

    // 网络
    fun setWifiOnlyPlay(value: Boolean) = viewModelScope.launch { preferences.updateWifiOnlyPlay(value) }
    fun setAutoQuality(value: Boolean) = viewModelScope.launch { preferences.updateAutoQuality(value) }
    fun setMobileWarning(value: Boolean) = viewModelScope.launch { preferences.updateMobileWarning(value) }
    fun setNetworkProxy(value: Int) = viewModelScope.launch { preferences.updateNetworkProxy(value) }

    // 显示
    fun setAutoBrightness(value: Boolean) = viewModelScope.launch { preferences.updateAutoBrightness(value) }
    fun setBrightness(value: Int) = viewModelScope.launch { preferences.updateBrightness(value) }
    fun setAutoLock(value: Int) = viewModelScope.launch { preferences.updateAutoLock(value) }
    fun setScreenRotation(value: Boolean) = viewModelScope.launch { preferences.updateScreenRotation(value) }
    fun setDarkMode(value: Boolean) = viewModelScope.launch { preferences.updateDarkMode(value) }
    fun setDisplayFontSize(value: Int) = viewModelScope.launch { preferences.updateDisplayFontSize(value) }

    // 声音
    fun setKeySound(value: Boolean) = viewModelScope.launch { preferences.updateKeySound(value) }
    fun setNotificationSound(value: Boolean) = viewModelScope.launch { preferences.updateNotificationSound(value) }
    fun setVibration(value: Boolean) = viewModelScope.launch { preferences.updateVibration(value) }
    fun setSoundEffect(value: Int) = viewModelScope.launch { preferences.updateSoundEffect(value) }
    fun setAudioOutput(value: Int) = viewModelScope.launch { preferences.updateAudioOutput(value) }

    // 电源
    fun setSleepTimer(value: Int) = viewModelScope.launch { preferences.updateSleepTimer(value) }
    fun setAutoPowerOff(value: Int) = viewModelScope.launch { preferences.updateAutoPowerOff(value) }
    fun setIdleTimeout(value: Int) = viewModelScope.launch { preferences.updateIdleTimeout(value) }
    fun setLowPowerMode(value: Boolean) = viewModelScope.launch { preferences.updateLowPowerMode(value) }

    // 存储
    fun setDefaultStorage(value: Int) = viewModelScope.launch { preferences.updateDefaultStorage(value) }
    fun setAutoClearCache(value: Boolean) = viewModelScope.launch { preferences.updateAutoClearCache(value) }

    // 日期时间
    fun setAutoDateTime(value: Boolean) = viewModelScope.launch { preferences.updateAutoDateTime(value) }
    fun setAutoTimezone(value: Boolean) = viewModelScope.launch { preferences.updateAutoTimezone(value) }
    fun setTimeFormat24(value: Boolean) = viewModelScope.launch { preferences.updateTimeFormat24(value) }
    fun setDateFormat(value: Int) = viewModelScope.launch { preferences.updateDateFormat(value) }

    // 语言
    fun setSystemLanguage(value: Int) = viewModelScope.launch { preferences.updateSystemLanguage(value) }

    // 语音助手
    fun setWakeWord(value: Int) = viewModelScope.launch { preferences.updateWakeWord(value) }
    fun setVoiceFeedback(value: Boolean) = viewModelScope.launch { preferences.updateVoiceFeedback(value) }
    fun setVoiceLanguageModel(value: Int) = viewModelScope.launch { preferences.updateVoiceLanguageModel(value) }
    fun setVoiceSensitivity(value: Int) = viewModelScope.launch { preferences.updateVoiceSensitivity(value) }
    fun setContinuousConversation(value: Boolean) = viewModelScope.launch { preferences.updateContinuousConversation(value) }

    // 设备配网
    fun setMultiroomEnabled(value: Boolean) = viewModelScope.launch { preferences.updateMultiroomEnabled(value) }
    fun setBluetoothSpeakerMode(value: Boolean) = viewModelScope.launch { preferences.updateBluetoothSpeakerMode(value) }
    fun setDevicePairingMode(value: Int) = viewModelScope.launch { preferences.updateDevicePairingMode(value) }

    // 闹钟
    fun setAlarmEnabled(value: Boolean) = viewModelScope.launch { preferences.updateAlarmEnabled(value) }
    fun setAlarmTime(value: String) = viewModelScope.launch { preferences.updateAlarmTime(value) }
    fun setAlarmDays(value: Int) = viewModelScope.launch { preferences.updateAlarmDays(value) }
    fun setAlarmVolume(value: Int) = viewModelScope.launch { preferences.updateAlarmVolume(value) }
    fun setTimerDuration(value: Int) = viewModelScope.launch { preferences.updateTimerDuration(value) }

    // 屏幕保护
    fun setScreenSaverMode(value: Int) = viewModelScope.launch { preferences.updateScreenSaverMode(value) }
    fun setScreenSaverTimeout(value: Int) = viewModelScope.launch { preferences.updateScreenSaverTimeout(value) }
    fun setClockStyle(value: Int) = viewModelScope.launch { preferences.updateClockStyle(value) }

    // 更新
    fun setAutoCheckUpdate(value: Boolean) = viewModelScope.launch { preferences.updateAutoCheckUpdate(value) }
    fun setAutoDownloadUpdate(value: Boolean) = viewModelScope.launch { preferences.updateAutoDownloadUpdate(value) }
    fun setUpdateReminder(value: Boolean) = viewModelScope.launch { preferences.updateUpdateReminder(value) }

    // 开发者
    fun setDeveloperMode(value: Boolean) = viewModelScope.launch { preferences.updateDeveloperMode(value) }
    fun setUsbDebug(value: Boolean) = viewModelScope.launch { preferences.updateUsbDebug(value) }
    fun setLogging(value: Boolean) = viewModelScope.launch { preferences.updateLogging(value) }
    fun setPerformanceMonitor(value: Boolean) = viewModelScope.launch { preferences.updatePerformanceMonitor(value) }
    fun setGpuRender(value: Boolean) = viewModelScope.launch { preferences.updateGpuRender(value) }
    fun setAnimationScale(value: Int) = viewModelScope.launch { preferences.updateAnimationScale(value) }
}
