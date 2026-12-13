package com.android.systemmusic.settings.ui.categories

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.android.systemmusic.settings.R
import com.android.systemmusic.settings.ui.components.SettingsRow
import com.android.systemmusic.settings.ui.components.SettingsSection
import com.android.systemmusic.settings.ui.components.SettingsSelect
import com.android.systemmusic.settings.ui.components.SettingsToggle
import com.android.systemmusic.settings.ui.theme.Primary
import com.android.systemmusic.settings.viewmodel.SettingsViewModel

@Composable
fun SystemSettings(viewModel: SettingsViewModel) {
    val systemLanguage by viewModel.systemLanguage.collectAsState()
    val timezone by viewModel.timezone.collectAsState()
    val autoSleep by viewModel.autoSleep.collectAsState()
    val autoStart by viewModel.autoStart.collectAsState()
    val backgroundRun by viewModel.backgroundRun.collectAsState()

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SettingsSection(R.drawable.icon_system, "系统设置") {
            SettingsRow("设备名称", "Harmonia Music System") {
                Text("修改 ›", color = Primary, fontSize = 12.sp)
            }
            SettingsSelect("系统语言", "界面显示语言",
                listOf("简体中文", "English", "日本語"), systemLanguage) { viewModel.setSystemLanguage(it) }
            SettingsSelect("时区设置", "当前：UTC+8",
                listOf("UTC+8 (北京)", "UTC+9 (东京)", "UTC+0 (伦敦)", "UTC-5 (纽约)"), timezone) { viewModel.setTimezone(it) }
            SettingsSelect("自动休眠", "无操作后自动进入休眠",
                listOf("永不", "5分钟", "10分钟", "30分钟", "1小时"), autoSleep) { viewModel.setAutoSleep(it) }
            SettingsToggle("开机自启动", "系统启动时自动运行应用", autoStart) { viewModel.setAutoStart(it) }
            SettingsToggle("后台运行", "允许应用在后台持续运行", backgroundRun) { viewModel.setBackgroundRun(it) }
        }
    }
}
