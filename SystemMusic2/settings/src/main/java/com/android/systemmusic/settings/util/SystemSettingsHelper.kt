package com.android.systemmusic.settings.util

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.Context
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import android.provider.Settings
import java.net.Inet4Address
import java.net.NetworkInterface

data class WifiStatus(
    val isConnected: Boolean = false,
    val ssid: String = "",
    val signalLevel: Int = 0,
    val maxSignalLevel: Int = 4,
    val ipAddress: String = ""
)

class SystemSettingsHelper(private val context: Context) {

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
    private val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    // ==================== WiFi ====================

    fun getWifiStatus(): WifiStatus {
        val network = connectivityManager.activeNetwork ?: return WifiStatus()
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return WifiStatus()
        val isWifi = capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)

        if (!isWifi) return WifiStatus()

        val wifiInfo = wifiManager?.connectionInfo
        val ssid = wifiInfo?.ssid?.removeSurrounding("\"") ?: ""
        val rssi = wifiInfo?.rssi ?: 0
        val signalLevel = WifiManager.calculateSignalLevel(rssi, 4)
        val maxLevel = 4
        val ip = wifiInfo?.ipAddress ?: 0
        val ipAddress = if (ip != 0) {
            "${ip and 0xFF}.${(ip shr 8) and 0xFF}.${(ip shr 16) and 0xFF}.${(ip shr 24) and 0xFF}"
        } else {
            getLocalIpAddress()
        }

        return WifiStatus(
            isConnected = true,
            ssid = ssid,
            signalLevel = signalLevel,
            maxSignalLevel = maxLevel,
            ipAddress = ipAddress
        )
    }

    private fun getLocalIpAddress(): String {
        try {
            val interfaces = NetworkInterface.getNetworkInterfaces()
            while (interfaces.hasMoreElements()) {
                val iface = interfaces.nextElement()
                val addresses = iface.inetAddresses
                while (addresses.hasMoreElements()) {
                    val addr = addresses.nextElement()
                    if (!addr.isLoopbackAddress && addr is Inet4Address) {
                        return addr.hostAddress ?: ""
                    }
                }
            }
        } catch (_: Exception) {}
        return ""
    }

    // ==================== 音量 ====================

    fun getVolume(streamType: Int): Int = audioManager.getStreamVolume(streamType)

    fun setVolume(streamType: Int, value: Int) {
        audioManager.setStreamVolume(streamType, value, AudioManager.FLAG_SHOW_UI)
    }

    fun getMaxVolume(streamType: Int): Int = audioManager.getStreamMaxVolume(streamType)

    // ==================== 亮度 ====================

    fun getBrightness(): Int {
        return try {
            Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS)
        } catch (_: Exception) {
            128
        }
    }

    fun setBrightness(value: Int) {
        try {
            Settings.System.putInt(
                context.contentResolver,
                Settings.System.SCREEN_BRIGHTNESS,
                value.coerceIn(0, 255)
            )
        } catch (_: SecurityException) {
            // WRITE_SETTINGS permission not granted
        }
    }

    fun isAutoBrightnessEnabled(): Boolean {
        return try {
            Settings.System.getInt(
                context.contentResolver,
                Settings.System.SCREEN_BRIGHTNESS_MODE
            ) == Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC
        } catch (_: Exception) {
            false
        }
    }

    fun setAutoBrightness(enabled: Boolean) {
        try {
            Settings.System.putInt(
                context.contentResolver,
                Settings.System.SCREEN_BRIGHTNESS_MODE,
                if (enabled) Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC
                else Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL
            )
        } catch (_: SecurityException) {}
    }

    fun canWriteSettings(): Boolean = Settings.System.canWrite(context)

    // ==================== 蓝牙 ====================

    fun isBluetoothEnabled(): Boolean {
        val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        return bluetoothManager?.adapter?.isEnabled == true
    }

    companion object {
        @Volatile
        private var INSTANCE: SystemSettingsHelper? = null

        fun getInstance(context: Context): SystemSettingsHelper {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: SystemSettingsHelper(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}
