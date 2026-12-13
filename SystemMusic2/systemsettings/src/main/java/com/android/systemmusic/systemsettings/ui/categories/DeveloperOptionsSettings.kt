package com.android.systemmusic.systemsettings.ui.categories

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.sp
import com.android.systemmusic.systemsettings.R
import com.android.systemmusic.systemsettings.data.AnimationScale
import com.android.systemmusic.systemsettings.ui.components.SystemSettingsRow
import com.android.systemmusic.systemsettings.ui.components.SystemSettingsSection
import com.android.systemmusic.systemsettings.ui.components.SystemSettingsSelect
import com.android.systemmusic.systemsettings.ui.components.SystemSettingsToggle
import com.android.systemmusic.systemsettings.ui.theme.Primary
import com.android.systemmusic.systemsettings.ui.theme.TextSecondary
import com.android.systemmusic.systemsettings.viewmodel.SystemSettingsViewModel

@Composable
fun DeveloperOptionsSettings(viewModel: SystemSettingsViewModel) {
    val developerMode by viewModel.developerMode.collectAsState()
    val usbDebug by viewModel.usbDebug.collectAsState()
    val logging by viewModel.logging.collectAsState()
    val performanceMonitor by viewModel.performanceMonitor.collectAsState()
    val gpuRender by viewModel.gpuRender.collectAsState()
    val animationScale by viewModel.animationScale.collectAsState()

    SystemSettingsSection(R.drawable.icon_dev, "开发者选项") {
        SystemSettingsToggle("开发者模式", "启用开发者工具和高级选项", developerMode) { viewModel.setDeveloperMode(it) }
        if (developerMode) {
            SystemSettingsToggle("USB 调试", "允许通过 USB 与计算机通信", usbDebug) { viewModel.setUsbDebug(it) }
            SystemSettingsToggle("日志记录", "记录系统运行日志便于排查问题", logging) { viewModel.setLogging(it) }
            SystemSettingsRow("查看日志") { Text("导出日志", color = Primary, fontSize = 12.sp) }
            SystemSettingsToggle("性能监控", "实时显示 CPU 和内存使用情况", performanceMonitor) { viewModel.setPerformanceMonitor(it) }
            SystemSettingsToggle("GPU 渲染", "强制使用 GPU 进行 2D 渲染", gpuRender) { viewModel.setGpuRender(it) }
            SystemSettingsSelect("动画缩放", "控制界面动画播放速度",
                AnimationScale.entries.map { it.label }, animationScale
            ) { viewModel.setAnimationScale(it) }
            SystemSettingsRow("恢复默认设置", "将开发者选项恢复为默认值") { Text("恢复", color = Primary, fontSize = 12.sp) }
        }
    }
}
