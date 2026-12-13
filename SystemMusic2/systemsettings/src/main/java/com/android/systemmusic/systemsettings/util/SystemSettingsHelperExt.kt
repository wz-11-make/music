package com.android.systemmusic.systemsettings.util

import android.app.ActivityManager
import android.bluetooth.BluetoothManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.database.ContentObserver
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.net.wifi.WifiManager
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.os.StatFs
import android.provider.Settings
import java.io.File
import java.net.Inet4Address
import java.net.NetworkInterface

data class WifiStatus(
    val isConnected: Boolean = false,
    val ssid: String = "",
    val signalLevel: Int = 0,
    val maxSignalLevel: Int = 4,
    val ipAddress: String = ""
)

data class BatteryInfo(
    val level: Int = 100,
    val isCharging: Boolean = false,
    val isFull: Boolean = false,
    val temperature: Float = 25f
)

data class StorageInfo(
    val totalBytes: Long = 0,
    val availableBytes: Long = 0,
    val usedBytes: Long = 0,
    val usedPercent: Int = 0
)

data class DeviceInfo(
    val model: String = Build.MODEL,
    val manufacturer: String = Build.MANUFACTURER,
    val androidVersion: String = Build.VERSION.RELEASE,
    val buildNumber: String = Build.DISPLAY,
    val sdkVersion: Int = Build.VERSION.SDK_INT,
    val cpuInfo: String = "",
    val totalRamBytes: Long = 0L,
    val availableRamBytes: Long = 0L
)

class SystemSettingsHelperExt(private val context: Context) {

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
    private val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    // ==================== WiFi ====================

    fun getWifiStatus(): WifiStatus {
        val network = connectivityManager.activeNetwork ?: return WifiStatus()
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return WifiStatus()
        if (!capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) return WifiStatus()

        val wifiInfo = wifiManager?.connectionInfo
        val ssid = wifiInfo?.ssid?.removeSurrounding("\"") ?: ""
        val rssi = wifiInfo?.rssi ?: 0
        val signalLevel = WifiManager.calculateSignalLevel(rssi, 4)
        val ip = wifiInfo?.ipAddress ?: 0
        val ipAddress = if (ip != 0) {
            "${ip and 0xFF}.${(ip shr 8) and 0xFF}.${(ip shr 16) and 0xFF}.${(ip shr 24) and 0xFF}"
        } else getLocalIpAddress()

        return WifiStatus(isConnected = true, ssid = ssid, signalLevel = signalLevel, ipAddress = ipAddress)
    }

    private fun getLocalIpAddress(): String {
        try {
            val interfaces = NetworkInterface.getNetworkInterfaces()
            while (interfaces.hasMoreElements()) {
                val addresses = interfaces.nextElement().inetAddresses
                while (addresses.hasMoreElements()) {
                    val addr = addresses.nextElement()
                    if (!addr.isLoopbackAddress && addr is Inet4Address) return addr.hostAddress ?: ""
                }
            }
        } catch (_: Exception) {}
        return ""
    }

    // ==================== 音量 ====================

    private val volumeCallbacks = mutableListOf<() -> Unit>()
    private var volumeObserver: ContentObserver? = null

    fun getVolume(streamType: Int): Int = audioManager.getStreamVolume(streamType)

    fun setVolume(streamType: Int, value: Int) {
        audioManager.setStreamVolume(streamType, value, AudioManager.FLAG_SHOW_UI)
    }

    fun getMaxVolume(streamType: Int): Int = audioManager.getStreamMaxVolume(streamType)

    fun registerVolumeObserver(onChanged: () -> Unit) {
        volumeCallbacks.add(onChanged)
        if (volumeObserver == null) {
            volumeObserver = object : ContentObserver(Handler(Looper.getMainLooper())) {
                override fun onChange(selfChange: Boolean, uri: Uri?) {
                    super.onChange(selfChange, uri)
                    volumeCallbacks.forEach { it.invoke() }
                }
            }
            context.contentResolver.registerContentObserver(
                Settings.System.CONTENT_URI, true, volumeObserver!!
            )
        }
    }

    fun unregisterVolumeObserver(onChanged: () -> Unit) {
        volumeCallbacks.remove(onChanged)
        if (volumeCallbacks.isEmpty()) {
            volumeObserver?.let { context.contentResolver.unregisterContentObserver(it) }
            volumeObserver = null
        }
    }

    // ==================== 亮度 ====================

    fun getBrightness(): Int {
        return try {
            Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS)
        } catch (_: Exception) { 128 }
    }

    fun setBrightness(value: Int) {
        try {
            Settings.System.putInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, value.coerceIn(0, 255))
        } catch (_: SecurityException) {}
    }

    fun isAutoBrightnessEnabled(): Boolean {
        return try {
            Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS_MODE) ==
                    Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC
        } catch (_: Exception) { false }
    }

    fun setAutoBrightness(enabled: Boolean) {
        try {
            Settings.System.putInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS_MODE,
                if (enabled) Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC
                else Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL)
        } catch (_: SecurityException) {}
    }

    fun canWriteSettings(): Boolean = Settings.System.canWrite(context)

    // ==================== 蓝牙 ====================

    fun isBluetoothEnabled(): Boolean {
        val btManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        return btManager?.adapter?.isEnabled == true
    }

    // ==================== 电池 ====================

    fun getBatteryInfo(): BatteryInfo {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        if (intent == null) return BatteryInfo()

        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, 100)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, BatteryManager.BATTERY_STATUS_UNKNOWN)
        val temp = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 250) / 10f

        return BatteryInfo(
            level = if (scale > 0) (level * 100 / scale) else 100,
            isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                         status == BatteryManager.BATTERY_STATUS_FULL,
            isFull = status == BatteryManager.BATTERY_STATUS_FULL,
            temperature = temp
        )
    }

    // ==================== 存储 ====================

    fun getStorageInfo(): StorageInfo {
        val path = Environment.getDataDirectory()
        val stat = StatFs(path.path)
        val total = stat.blockCountLong * stat.blockSizeLong
        val available = stat.availableBlocksLong * stat.blockSizeLong
        val used = total - available
        val percent = if (total > 0) (used * 100 / total).toInt() else 0
        return StorageInfo(total, available, used, percent)
    }

    fun getCacheSize(): Long {
        var size = 0L
        context.cacheDir.walkTopDown().forEach { file ->
            if (file.isFile) size += file.length()
        }
        return size
    }

    fun clearAppCache(): Boolean {
        return try {
            context.cacheDir.deleteRecursively()
            context.cacheDir.mkdirs()
            true
        } catch (_: Exception) { false }
    }

    // ==================== 设备信息 ====================

    fun getDeviceInfo(): DeviceInfo = DeviceInfo(
        cpuInfo = getCpuInfo(),
        totalRamBytes = getTotalRam(),
        availableRamBytes = getAvailableRam()
    )

    fun getCpuInfo(): String {
        return try {
            val reader = java.io.BufferedReader(java.io.FileReader("/proc/cpuinfo"))
            val line = reader.useLines { lines -> lines.firstOrNull { "model name" in it || "Processor" in it } }
            reader.close()
            line?.substringAfter(": ")?.trim() ?: "未知处理器"
        } catch (_: Exception) { "未知处理器" }
    }

    fun getTotalRam(): Long {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am.getMemoryInfo(memInfo)
        return memInfo.totalMem
    }

    fun getAvailableRam(): Long {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am.getMemoryInfo(memInfo)
        return memInfo.availMem
    }

    // ==================== 屏幕 ====================

    fun getScreenTimeout(): Int {
        return try {
            Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_OFF_TIMEOUT)
        } catch (_: Exception) { 30000 }
    }

    fun setScreenTimeout(millis: Int) {
        try {
            Settings.System.putInt(context.contentResolver, Settings.System.SCREEN_OFF_TIMEOUT, millis)
        } catch (_: SecurityException) {}
    }

    // ==================== 日期时间 ====================

    fun isAutoTimeEnabled(): Boolean {
        return try {
            Settings.Global.getInt(context.contentResolver, Settings.Global.AUTO_TIME) == 1
        } catch (_: Exception) { true }
    }

    fun isAutoTimezoneEnabled(): Boolean {
        return try {
            Settings.Global.getInt(context.contentResolver, Settings.Global.AUTO_TIME_ZONE) == 1
        } catch (_: Exception) { true }
    }

    // ==================== 暗色模式 ====================

    fun isDarkModeEnabled(): Boolean {
        return try {
            (context.resources.configuration.uiMode and
                    android.content.res.Configuration.UI_MODE_NIGHT_MASK) ==
                    android.content.res.Configuration.UI_MODE_NIGHT_YES
        } catch (_: Exception) { false }
    }

    companion object {
        @Volatile
        private var INSTANCE: SystemSettingsHelperExt? = null

        fun getInstance(context: Context): SystemSettingsHelperExt {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: SystemSettingsHelperExt(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}
