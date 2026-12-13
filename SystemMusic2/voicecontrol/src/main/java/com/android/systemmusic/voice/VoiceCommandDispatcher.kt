package com.android.systemmusic.voice

import android.app.admin.DevicePolicyManager
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.net.wifi.WifiManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.provider.Settings
import android.speech.tts.TextToSpeech
import android.util.Log
import com.android.systemmusic.player.AudioPlayerManager
import org.json.JSONObject
import java.util.Locale
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * 语音命令分发器
 *
 * 接收 system_server 推送的 JSON 指令，路由到对应执行模块。
 * 同步操作直接返回结果，异步操作通过 CountDownLatch 等主线程回调。
 */
class VoiceCommandDispatcher(private val context: Context) {

    private val appContext = context.applicationContext
    private val audioManager by lazy {
        appContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    }
    private val powerManager by lazy {
        appContext.getSystemService(Context.POWER_SERVICE) as PowerManager
    }
    private val wifiManager by lazy {
        appContext.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
    }
    private val mainHandler = Handler(Looper.getMainLooper())

    // TTS 语音反馈
    private var tts: TextToSpeech? = null
    private var ttsReady = false

    init {
        tts = TextToSpeech(appContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val result = tts?.setLanguage(Locale.CHINESE) ?: TextToSpeech.LANG_MISSING_DATA
                ttsReady = (result != TextToSpeech.LANG_MISSING_DATA &&
                            result != TextToSpeech.LANG_NOT_SUPPORTED)
                Log.i(TAG, "TTS init: ${if (ttsReady) "ready" else "lang not supported"}")
            }
        }
    }

    // ================================================================
    // 入口
    // ================================================================

    fun execute(jsonCommand: String): String {
        return try {
            val cmd = JSONObject(jsonCommand)
            val action = cmd.optString("action", "")
            val detail = cmd.optString("detail", "")

            Log.i(TAG, "Dispatching: action=$action, detail=$detail")

            when (action) {
                // 音乐
                "music_play" -> musicPlay()
                "music_pause" -> musicPause()
                "music_next" -> musicNext()
                "music_prev" -> musicPrev()
                "music_stop" -> musicStop()
                "music_status" -> musicStatus()
                "music_play_playlist" -> musicPlayPlaylist(detail)
                "music_radio" -> musicPlayRadio()
                // 音量
                "volume_up" -> volumeUp(detail)
                "volume_down" -> volumeDown(detail)
                "volume_set" -> volumeSet(detail)
                "volume_mute" -> volumeMute()
                "volume_unmute" -> volumeUnmute()
                "volume_status" -> volumeStatus()
                // 亮度
                "brightness_up" -> brightnessUp(detail)
                "brightness_down" -> brightnessDown(detail)
                "brightness_set" -> brightnessSet(detail)
                "brightness_auto" -> brightnessAuto()
                "brightness_status" -> brightnessStatus()
                // 无线
                "wifi_on" -> wifiOn()
                "wifi_off" -> wifiOff()
                "bluetooth_on" -> bluetoothOn()
                "bluetooth_off" -> bluetoothOff()
                // 系统
                "screenshot" -> screenshot()
                "sleep" -> sleep()
                "shutdown" -> shutdown()
                "reboot" -> reboot()
                // 信息查询
                "battery" -> batteryStatus()
                "time" -> timeStatus()
                // 应用内导航
                "open_music" -> openMusic()
                "open_settings" -> openSettings()
                "open_video" -> openVideo()
                // 未知
                else -> result(-1, action, "未知指令: $action", "")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Command failed", e)
            result(-1, "", "指令执行失败: ${e.message}", "")
        }
    }

    // ================================================================
    // 音乐
    // ================================================================

    private fun musicPlay(): String {
        val player = AudioPlayerManager.getInstance(appContext)
        if (player.playlist.isEmpty()) {
            // 没有播放列表，尝试加载默认歌单
            speakLater("请先在屏幕上选择音乐")
            return result(-1, "music_play", "", "播放列表为空，请先选择音乐")
        }
        return dispatchMusic {
            player.play()
            val track = player.currentTrack.value
            speakLater(if (track != null) "正在播放 ${track.title}" else "开始播放")
            result(0, "music_play", track?.title ?: "", "开始播放")
        }
    }

    private fun musicPause(): String {
        val player = AudioPlayerManager.getInstance(appContext)
        return dispatchMusic {
            player.pause()
            speakLater("已暂停")
            result(0, "music_pause", "", "已暂停")
        }
    }

    private fun musicNext(): String {
        val player = AudioPlayerManager.getInstance(appContext)
        return dispatchMusic {
            player.skipNext()
            val track = player.currentTrack.value
            speakLater(if (track != null) "下一首，${track.title}" else "下一首")
            result(0, "music_next", track?.title ?: "", "下一首")
        }
    }

    private fun musicPrev(): String {
        val player = AudioPlayerManager.getInstance(appContext)
        return dispatchMusic {
            player.skipPrev()
            val track = player.currentTrack.value
            speakLater(if (track != null) "上一首，${track.title}" else "上一首")
            result(0, "music_prev", track?.title ?: "", "上一首")
        }
    }

    private fun musicStop(): String {
        val player = AudioPlayerManager.getInstance(appContext)
        return dispatchMusic {
            player.pause()
            player.seekTo(0L)
            speakLater("已停止播放")
            result(0, "music_stop", "", "已停止")
        }
    }

    private fun musicStatus(): String {
        val player = AudioPlayerManager.getInstance(appContext)
        val track = player.currentTrack.value
        val playing = player.isPlaying.value
        val pos = player.currentPosition.value
        val dur = player.duration.value

        val status = when {
            track == null -> "当前没有播放音乐"
            playing -> "正在播放 ${track.title} - ${track.artist}"
            else -> "已暂停 ${track.title} - ${track.artist}"
        }
        val detail = buildString {
            append("{\"title\":\"${track?.title ?: ""}\",")
            append("\"artist\":\"${track?.artist ?: ""}\",")
            append("\"playing\":$playing,")
            append("\"position\":$pos,")
            append("\"duration\":$dur}")
        }
        speakLater(status)
        return result(0, "music_status", detail, status)
    }

    private fun musicPlayPlaylist(detail: String): String {
        val player = AudioPlayerManager.getInstance(appContext)
        return dispatchMusic {
            val tracks = player.playlist
            if (tracks.isEmpty()) {
                result(-1, "music_play_playlist", "", "播放列表为空")
            } else {
                player.play()
                speakLater("开始播放")
                result(0, "music_play_playlist", tracks.size.toString(), "播放 ${tracks.size} 首歌")
            }
        }
    }

    private fun musicPlayRadio(): String {
        // 打开收音机（Android 模拟器/部分设备支持）
        return dispatchSystem {
            try {
                val intent = Intent().apply {
                    setClassName("com.android.fmradio", "com.android.fmradio.FmMain")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                appContext.startActivity(intent)
                speakLater("打开收音机")
                true to "收音机已打开"
            } catch (e: Exception) {
                false to "不支持收音机功能"
            }
        }
    }

    // ================================================================
    // 音量
    // ================================================================

    private fun volumeUp(detail: String): String {
        val step = detail.filter { it.isDigit() }.toIntOrNull() ?: 1
        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        val cur = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        val target = (cur + step).coerceAtMost(max)

        return dispatchSystem {
            try {
                audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, target, AudioManager.FLAG_SHOW_UI)
                val pct = target * 100 / max
                true to "音量 ${pct}%"
            } catch (e: SecurityException) {
                false to "无音量调节权限"
            }
        }
    }

    private fun volumeDown(detail: String): String {
        val step = detail.filter { it.isDigit() }.toIntOrNull() ?: 1
        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        val cur = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        val target = (cur - step).coerceAtLeast(0)

        return dispatchSystem {
            try {
                audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, target, AudioManager.FLAG_SHOW_UI)
                val pct = target * 100 / max
                true to "音量 ${pct}%"
            } catch (e: SecurityException) {
                false to "无音量调节权限"
            }
        }
    }

    private fun volumeSet(detail: String): String {
        val pct = detail.filter { it.isDigit() }.toIntOrNull()
            ?: return result(-1, "volume_set", detail, "未识别到音量数值")

        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        val target = (max * pct / 100).coerceIn(0, max)

        return dispatchSystem {
            try {
                audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, target, AudioManager.FLAG_SHOW_UI)
                speakLater("音量已设为 ${pct}%")
                true to "音量设为 ${pct}%"
            } catch (e: SecurityException) {
                false to "无音量调节权限"
            }
        }
    }

    private fun volumeMute(): String {
        return dispatchSystem {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    audioManager.adjustStreamVolume(
                        AudioManager.STREAM_MUSIC, AudioManager.ADJUST_MUTE, 0)
                } else {
                    audioManager.setStreamMute(AudioManager.STREAM_MUSIC, true)
                }
                speakLater("已静音")
                true to "已静音"
            } catch (e: SecurityException) {
                false to "无音量调节权限"
            }
        }
    }

    private fun volumeUnmute(): String {
        return dispatchSystem {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    audioManager.adjustStreamVolume(
                        AudioManager.STREAM_MUSIC, AudioManager.ADJUST_UNMUTE, 0)
                } else {
                    audioManager.setStreamMute(AudioManager.STREAM_MUSIC, false)
                }
                val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                val cur = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
                speakLater("已取消静音，当前音量 ${cur * 100 / max}%")
                true to "已取消静音"
            } catch (e: SecurityException) {
                false to "无音量调节权限"
            }
        }
    }

    private fun volumeStatus(): String {
        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        val cur = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        val pct = cur * 100 / max
        val detail = "{\"current\":$cur,\"max\":$max,\"percent\":$pct}"
        return result(0, "volume_status", detail, "当前音量 ${pct}%")
    }

    // ================================================================
    // 亮度
    // ================================================================

    private fun brightnessUp(detail: String): String {
        val stepPct = detail.filter { it.isDigit() }.toIntOrNull() ?: BRIGHTNESS_STEP_PCT
        return dispatchSystem {
            try {
                if (!Settings.System.canWrite(appContext)) {
                    return@dispatchSystem false to "无亮度写入权限，请先授权修改系统设置"
                }
                val current = getBrightness()
                val delta = MAX_BRIGHTNESS * stepPct / 100
                val target = (current + delta).coerceAtMost(MAX_BRIGHTNESS)
                setBrightness(target)
                true to "亮度 ${target * 100 / MAX_BRIGHTNESS}%"
            } catch (e: Exception) {
                false to "亮度调节失败"
            }
        }
    }

    private fun brightnessDown(detail: String): String {
        val stepPct = detail.filter { it.isDigit() }.toIntOrNull() ?: BRIGHTNESS_STEP_PCT
        return dispatchSystem {
            try {
                if (!Settings.System.canWrite(appContext)) {
                    return@dispatchSystem false to "无亮度写入权限"
                }
                val current = getBrightness()
                val delta = MAX_BRIGHTNESS * stepPct / 100
                val target = (current - delta).coerceAtLeast(MIN_BRIGHTNESS)
                setBrightness(target)
                true to "亮度 ${target * 100 / MAX_BRIGHTNESS}%"
            } catch (e: Exception) {
                false to "亮度调节失败"
            }
        }
    }

    private fun brightnessSet(detail: String): String {
        val pct = detail.filter { it.isDigit() }.toIntOrNull()
            ?: return result(-1, "brightness_set", detail, "未识别到亮度数值")

        return dispatchSystem {
            try {
                if (!Settings.System.canWrite(appContext)) {
                    return@dispatchSystem false to "无亮度写入权限"
                }
                val target = (MAX_BRIGHTNESS * pct / 100).coerceIn(MIN_BRIGHTNESS, MAX_BRIGHTNESS)
                setBrightness(target)
                speakLater("亮度已设为 ${pct}%")
                true to "亮度设为 ${pct}%"
            } catch (e: Exception) {
                false to "亮度调节失败"
            }
        }
    }

    private fun brightnessAuto(): String {
        return dispatchSystem {
            try {
                Settings.System.putInt(
                    appContext.contentResolver,
                    Settings.System.SCREEN_BRIGHTNESS_MODE,
                    Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC
                )
                speakLater("已开启自动亮度")
                true to "自动亮度已开启"
            } catch (e: Exception) {
                false to "自动亮度设置失败"
            }
        }
    }

    private fun brightnessStatus(): String {
        val current = try { getBrightness() } catch (_: Exception) { -1 }
        val pct = current * 100 / MAX_BRIGHTNESS
        val detail = "{\"value\":$current,\"percent\":$pct}"
        return result(0, "brightness_status", detail, "当前亮度 ${pct}%")
    }

    private fun getBrightness(): Int {
        return try {
            Settings.System.getInt(appContext.contentResolver, Settings.System.SCREEN_BRIGHTNESS)
        } catch (_: Exception) { 128 }
    }

    private fun setBrightness(value: Int) {
        Settings.System.putInt(appContext.contentResolver, Settings.System.SCREEN_BRIGHTNESS, value)
    }

    // ================================================================
    // 无线
    // ================================================================

    private fun wifiOn(): String {
        return dispatchSystem {
            try {
                if (wifiManager?.isWifiEnabled == true) {
                    true to "WiFi 已经开启"
                } else {
                    wifiManager?.isWifiEnabled = true
                    speakLater("WiFi 已开启")
                    true to "WiFi 已开启"
                }
            } catch (e: Exception) {
                false to "WiFi 控制失败"
            }
        }
    }

    private fun wifiOff(): String {
        return dispatchSystem {
            try {
                if (wifiManager?.isWifiEnabled == false) {
                    true to "WiFi 已经关闭"
                } else {
                    wifiManager?.isWifiEnabled = false
                    speakLater("WiFi 已关闭")
                    true to "WiFi 已关闭"
                }
            } catch (e: Exception) {
                false to "WiFi 控制失败"
            }
        }
    }

    private fun bluetoothOn(): String {
        return dispatchSystem {
            try {
                val bt = (appContext.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager)
                    ?.adapter
                if (bt == null) { false to "设备不支持蓝牙" }
                else if (bt.isEnabled) { true to "蓝牙已经开启" }
                else {
                    bt.enable()
                    speakLater("蓝牙正在开启")
                    true to "蓝牙正在开启"
                }
            } catch (e: SecurityException) {
                false to "无蓝牙控制权限"
            }
        }
    }

    private fun bluetoothOff(): String {
        return dispatchSystem {
            try {
                val bt = (appContext.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager)
                    ?.adapter
                if (bt == null) { false to "设备不支持蓝牙" }
                else if (!bt.isEnabled) { true to "蓝牙已经关闭" }
                else {
                    bt.disable()
                    speakLater("蓝牙正在关闭")
                    true to "蓝牙正在关闭"
                }
            } catch (e: SecurityException) {
                false to "无蓝牙控制权限"
            }
        }
    }

    // ================================================================
    // 系统
    // ================================================================

    private fun screenshot(): String {
        return dispatchSystem {
            try {
                // 使用系统截图 Intent，由 SystemUI 处理
                val intent = Intent("android.intent.action.TAKE_SCREENSHOT").apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                appContext.startActivity(intent)
                speakLater("正在截图")
                true to "正在截图"
            } catch (e: Exception) {
                // 备选: 通过广播
                try {
                    val intent = Intent("android.intent.action.TAKE_SCREENSHOT")
                    appContext.sendBroadcast(intent)
                    true to "截图请求已发送"
                } catch (e2: Exception) {
                    false to "截图失败: ${e2.message}"
                }
            }
        }
    }

    private fun sleep(): String {
        return dispatchSystem {
            try {
                val method = PowerManager::class.java.getMethod(
                    "goToSleep", Long::class.javaPrimitiveType)
                method.invoke(powerManager, System.currentTimeMillis())
                true to "进入睡眠"
            } catch (e: SecurityException) {
                false to "无休眠权限，请将应用放入 /system/priv-app"
            } catch (e: Exception) {
                // 备选: DevicePolicyManager 锁屏
                try {
                    val dpm = appContext.getSystemService(Context.DEVICE_POLICY_SERVICE)
                        as DevicePolicyManager
                    dpm.lockNow()
                    true to "已锁屏"
                } catch (e2: Exception) {
                    false to "休眠失败: ${e2.message}"
                }
            }
        }
    }

    private fun shutdown(): String {
        return dispatchSystem {
            try {
                // 需要 REBOOT 权限 (priv-app)
                val method = PowerManager::class.java.getMethod(
                    "shutdown", Boolean::class.javaPrimitiveType, String::class.java, Boolean::class.javaPrimitiveType)
                method.invoke(powerManager, false, "语音关机", false)
                true to "正在关机"
            } catch (e: Exception) {
                try {
                    val intent = Intent(Intent.ACTION_SHUTDOWN).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    appContext.startActivity(intent)
                    true to "关机对话框已弹出"
                } catch (e2: Exception) {
                    false to "关机失败: ${e2.message}"
                }
            }
        }
    }

    private fun reboot(): String {
        return dispatchSystem {
            try {
                val method = PowerManager::class.java.getMethod("reboot", String::class.java)
                method.invoke(powerManager, null)
                true to "正在重启"
            } catch (e: SecurityException) {
                false to "无重启权限，请将应用放入 /system/priv-app"
            } catch (e: Exception) {
                false to "重启失败: ${e.message}"
            }
        }
    }

    // ================================================================
    // 信息查询
    // ================================================================

    private fun batteryStatus(): String {
        val intent = appContext.registerReceiver(null, IntentFilter(android.content.Intent.ACTION_BATTERY_CHANGED))
        val level = intent?.getIntExtra("level", -1) ?: -1
        val scale = intent?.getIntExtra("scale", 100) ?: 100
        val pct = level * 100 / scale
        val status = intent?.getIntExtra("status", -1) ?: -1
        val charging = status == 2 || status == 5 // BATTERY_STATUS_CHARGING / FULL
        val msg = "电量 ${pct}%，${if (charging) "正在充电" else "未充电"}"
        val detail = "{\"percent\":$pct,\"charging\":$charging}"
        speakLater(msg)
        return result(0, "battery", detail, msg)
    }

    private fun timeStatus(): String {
        val now = java.text.SimpleDateFormat("HH 点 mm 分", Locale.CHINESE).format(java.util.Date())
        val weekDay = java.text.SimpleDateFormat("EEEE", Locale.CHINESE).format(java.util.Date())
        val msg = "现在是 $now，$weekDay"
        val detail = "{\"time\":\"${now}\",\"weekday\":\"$weekDay\"}"
        speakLater(msg)
        return result(0, "time", detail, msg)
    }

    // ================================================================
    // 应用内导航
    // ================================================================

    private fun openMusic(): String {
        return dispatchSystem {
            try {
                val intent = Intent().apply {
                    setClassName(appContext, "com.android.systemmusic.MainActivity")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                    putExtra("tab", "music")
                }
                appContext.startActivity(intent)
                speakLater("已打开音乐页面")
                true to "已打开音乐"
            } catch (e: Exception) {
                false to "无法打开音乐页面"
            }
        }
    }

    private fun openSettings(): String {
        return dispatchSystem {
            try {
                val intent = Intent().apply {
                    setClassName(appContext, "com.android.systemmusic.MainActivity")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                    putExtra("tab", "settings")
                }
                appContext.startActivity(intent)
                speakLater("已打开设置页面")
                true to "已打开设置"
            } catch (e: Exception) {
                false to "无法打开设置"
            }
        }
    }

    private fun openVideo(): String {
        return dispatchSystem {
            try {
                val intent = Intent().apply {
                    setClassName(appContext, "com.android.systemmusic.MainActivity")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                    putExtra("tab", "video")
                }
                appContext.startActivity(intent)
                speakLater("已打开视频页面")
                true to "已打开视频"
            } catch (e: Exception) {
                false to "无法打开视频页面"
            }
        }
    }

    // ================================================================
    // 执行辅助
    // ================================================================

    /** 音乐操作：切主线程执行，异步不阻塞 */
    private fun dispatchMusic(block: () -> String): String {
        val ref = arrayOf(result(0, "", "", ""))
        val latch = CountDownLatch(1)
        mainHandler.post {
            try {
                ref[0] = block()
            } catch (e: Exception) {
                Log.e(TAG, "Music command failed", e)
                ref[0] = result(-1, "", "执行失败: ${e.message}", "")
            }
            latch.countDown()
        }
        latch.await(800, TimeUnit.MILLISECONDS)
        return ref[0]
    }

    /** 系统操作：切主线程执行，同步等待结果 */
    private fun dispatchSystem(block: () -> Pair<Boolean, String>): String {
        val latch = CountDownLatch(1)
        var success = true
        var message = ""
        mainHandler.post {
            try {
                val (s, m) = block()
                success = s
                message = m
            } catch (e: Exception) {
                Log.e(TAG, "System command failed", e)
                success = false
                message = e.message ?: "执行出错"
            }
            latch.countDown()
        }
        latch.await(600, TimeUnit.MILLISECONDS)
        return if (success) result(0, "", "", message) else result(-1, "", message, "")
    }

    // ================================================================
    // TTS
    // ================================================================

    private fun speakLater(text: String) {
        if (!ttsReady || text.isEmpty()) return
        mainHandler.post {
            tts?.speak(text, TextToSpeech.QUEUE_ADD, null, "voice_feedback_${System.currentTimeMillis()}")
        }
    }

    fun destroy() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }

    // ================================================================
    // JSON 构建
    // ================================================================

    private fun result(code: Int, action: String, detail: String, message: String): String {
        val json = JSONObject()
        json.put("code", code)
        json.put("action", action)
        json.put("detail", detail)
        json.put("message", message)
        return json.toString()
    }

    companion object {
        private const val TAG = "VoiceCommandDispatcher"
        private const val MAX_BRIGHTNESS = 255
        private const val MIN_BRIGHTNESS = 10
        private const val BRIGHTNESS_STEP_PCT = 10
    }
}
