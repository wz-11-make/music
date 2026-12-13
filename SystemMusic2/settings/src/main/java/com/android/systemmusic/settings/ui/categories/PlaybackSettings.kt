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
import com.android.systemmusic.settings.ui.components.SettingsToggle
import com.android.systemmusic.settings.viewmodel.SettingsViewModel

@Composable
fun PlaybackSettings(viewModel: SettingsViewModel) {
    val audioQuality by viewModel.audioQuality.collectAsState()
    val playbackSpeed by viewModel.playbackSpeed.collectAsState()
    val equalizer by viewModel.equalizer.collectAsState()
    val crossfade by viewModel.crossfade.collectAsState()
    val gapless by viewModel.gapless.collectAsState()
    val volumeNormalize by viewModel.volumeNormalize.collectAsState()
    val dolbyAtmos by viewModel.dolbyAtmos.collectAsState()

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SettingsSection(R.drawable.icon_music, "播放设置") {
            SettingsSelect("音质设置", "当前：标准音质 (128kbps)",
                listOf("标准音质", "高品质", "无损品质", "Hi-Res"), audioQuality) { viewModel.setAudioQuality(it) }
            SettingsToggle("均衡器", "调节音频频率响应", equalizer) { viewModel.setEqualizer(it) }
            SettingsToggle("淡入淡出", "切歌时平滑过渡", crossfade) { viewModel.setCrossfade(it) }
            SettingsSelect("播放速度", "变速不变调",
                listOf("0.5x", "0.75x", "1.0x (正常)", "1.25x", "1.5x", "2.0x"), playbackSpeed) { viewModel.setPlaybackSpeed(it) }
            SettingsToggle("无缝播放", "曲目间无间隙切换", gapless) { viewModel.setGapless(it) }
            SettingsToggle("音量标准化", "自动平衡不同曲目的音量差异", volumeNormalize) { viewModel.setVolumeNormalize(it) }
            SettingsToggle("杜比全景声", "沉浸式空间音频体验", dolbyAtmos) { viewModel.setDolbyAtmos(it) }
        }
    }
}
