package com.android.systemmusic.settings.ui.categories

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.dp
import com.android.systemmusic.settings.R
import com.android.systemmusic.settings.ui.components.SettingsSection
import com.android.systemmusic.settings.ui.components.SettingsSelect
import com.android.systemmusic.settings.ui.components.SettingsSlider
import com.android.systemmusic.settings.ui.components.SettingsToggle
import com.android.systemmusic.settings.viewmodel.SettingsViewModel

@Composable
fun SoundSettings(viewModel: SettingsViewModel) {
    val keySound by viewModel.keySound.collectAsState()
    val notificationSound by viewModel.notificationSound.collectAsState()
    val vibration by viewModel.vibration.collectAsState()
    val soundEffect by viewModel.soundEffect.collectAsState()

    val mediaVolume by viewModel.systemMediaVolume.collectAsState()
    val maxMediaVolume by viewModel.systemMaxMediaVolume.collectAsState()
    val ringVolume by viewModel.systemRingVolume.collectAsState()
    val maxRingVolume by viewModel.systemMaxRingVolume.collectAsState()
    val alarmVolume by viewModel.systemAlarmVolume.collectAsState()
    val maxAlarmVolume by viewModel.systemMaxAlarmVolume.collectAsState()

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SettingsSection(R.drawable.icon_sound, "声音设置") {
            SettingsSlider(
                label = "媒体音量",
                desc = "音乐和视频播放音量",
                value = mediaVolume,
                valueRange = 0..maxMediaVolume,
                onValueChange = { viewModel.setSystemMediaVolume(it) },
                valueLabel = "${(mediaVolume * 100 / maxMediaVolume.coerceAtLeast(1))}%"
            )
            SettingsSlider(
                label = "铃声音量",
                desc = "来电和通知铃声",
                value = ringVolume,
                valueRange = 0..maxRingVolume,
                onValueChange = { viewModel.setSystemRingVolume(it) },
                valueLabel = "${(ringVolume * 100 / maxRingVolume.coerceAtLeast(1))}%"
            )
            SettingsSlider(
                label = "闹钟音量",
                desc = "闹钟提醒音量",
                value = alarmVolume,
                valueRange = 0..maxAlarmVolume,
                onValueChange = { viewModel.setSystemAlarmVolume(it) },
                valueLabel = "${(alarmVolume * 100 / maxAlarmVolume.coerceAtLeast(1))}%"
            )
            SettingsToggle("按键音", "触摸操作时播放提示音", keySound) { viewModel.setKeySound(it) }
            SettingsToggle("提示音效", "系统通知和提示音效", notificationSound) { viewModel.setNotificationSound(it) }
            SettingsToggle("振动反馈", "操作时的触觉反馈", vibration) { viewModel.setVibration(it) }
            SettingsSelect("音效模式", "音频输出效果",
                listOf("标准", "流行", "摇滚", "古典", "爵士"), soundEffect) { viewModel.setSoundEffect(it) }
        }
    }
}
