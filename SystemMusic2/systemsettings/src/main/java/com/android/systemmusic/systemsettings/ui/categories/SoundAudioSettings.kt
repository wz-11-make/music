package com.android.systemmusic.systemsettings.ui.categories

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.android.systemmusic.systemsettings.R
import com.android.systemmusic.systemsettings.ui.components.SystemSettingsSection
import com.android.systemmusic.systemsettings.ui.components.SystemSettingsSelect
import com.android.systemmusic.systemsettings.ui.components.SystemSettingsSlider
import com.android.systemmusic.systemsettings.ui.components.SystemSettingsToggle
import com.android.systemmusic.systemsettings.viewmodel.SystemSettingsViewModel

@Composable
fun SoundAudioSettings(viewModel: SystemSettingsViewModel) {
    val keySound by viewModel.keySound.collectAsState()
    val notificationSound by viewModel.notificationSound.collectAsState()
    val vibration by viewModel.vibration.collectAsState()
    val soundEffect by viewModel.soundEffect.collectAsState()
    val audioOutput by viewModel.audioOutput.collectAsState()
    val mediaVol by viewModel.systemMediaVolume.collectAsState()
    val maxMediaVol by viewModel.systemMaxMediaVolume.collectAsState()

    LaunchedEffect(Unit) { viewModel.refreshSystemState() }

    SystemSettingsSection(R.drawable.icon_sound, "声音设置") {
        SystemSettingsSlider("系统音量", "音乐、通知、闹钟统一音量",
            mediaVol, 0..maxMediaVol, onValueChange = { viewModel.setSystemMediaVolume(it) },
            valueLabel = if (maxMediaVol > 0) "${mediaVol * 100 / maxMediaVol}%" else "0%")
        SystemSettingsToggle("按键音", "触摸按键时发出提示音", keySound) { viewModel.setKeySound(it) }
        SystemSettingsToggle("提示音效", "系统通知和提示音", notificationSound) { viewModel.setNotificationSound(it) }
        SystemSettingsToggle("振动反馈", "触摸操作时振动反馈", vibration) { viewModel.setVibration(it) }
        SystemSettingsSelect("音效模式", "选择音频输出音效风格",
            listOf("标准", "流行", "古典", "摇滚", "爵士"), soundEffect
        ) { viewModel.setSoundEffect(it) }
        SystemSettingsSelect("音频输出", "选择默认音频输出设备",
            listOf("内置扬声器", "蓝牙设备", "耳机输出"), audioOutput
        ) { viewModel.setAudioOutput(it) }
    }
}
