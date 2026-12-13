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
fun DeveloperSettings(viewModel: SettingsViewModel) {
    val developerMode by viewModel.developerMode.collectAsState()
    val usbDebug by viewModel.usbDebug.collectAsState()
    val logging by viewModel.logging.collectAsState()
    val performanceMonitor by viewModel.performanceMonitor.collectAsState()
    val gpuRender by viewModel.gpuRender.collectAsState()
    val animationScale by viewModel.animationScale.collectAsState()

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SettingsSection(R.drawable.icon_dev, "开发者选项") {
            SettingsToggle("开发者模式", "启用开发者调试功能", developerMode) { viewModel.setDeveloperMode(it) }
            SettingsToggle("USB调试", "允许通过USB进行调试", usbDebug) { viewModel.setUsbDebug(it) }
            SettingsToggle("日志记录", "记录应用运行日志", logging) { viewModel.setLogging(it) }
            SettingsRow("日志查看", null) {
                Text("查看 ›", color = Primary, fontSize = 12.sp)
            }
            SettingsToggle("性能监控", "显示CPU和内存使用情况", performanceMonitor) { viewModel.setPerformanceMonitor(it) }
            SettingsToggle("GPU渲染", "强制使用GPU渲染", gpuRender) { viewModel.setGpuRender(it) }
            SettingsSelect("动画缩放", "窗口动画缩放比例",
                listOf("关闭", "0.5x", "1x", "1.5x", "2x"), animationScale) { viewModel.setAnimationScale(it) }
            SettingsRow("恢复默认", "重置所有开发者选项") {
                Text("重置 ›", color = Primary, fontSize = 12.sp)
            }
        }
    }
}
