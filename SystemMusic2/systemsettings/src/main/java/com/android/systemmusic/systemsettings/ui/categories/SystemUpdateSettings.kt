package com.android.systemmusic.systemsettings.ui.categories

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.sp
import com.android.systemmusic.systemsettings.R
import com.android.systemmusic.systemsettings.ui.components.SystemSettingsRow
import com.android.systemmusic.systemsettings.ui.components.SystemSettingsSection
import com.android.systemmusic.systemsettings.ui.components.SystemSettingsToggle
import com.android.systemmusic.systemsettings.ui.theme.Primary
import com.android.systemmusic.systemsettings.ui.theme.TextSecondary
import com.android.systemmusic.systemsettings.viewmodel.SystemSettingsViewModel

@Composable
fun SystemUpdateSettings(viewModel: SystemSettingsViewModel) {
    val autoCheckUpdate by viewModel.autoCheckUpdate.collectAsState()
    val autoDownloadUpdate by viewModel.autoDownloadUpdate.collectAsState()
    val updateReminder by viewModel.updateReminder.collectAsState()

    SystemSettingsSection(R.drawable.icon_update, "系统更新") {
        SystemSettingsRow("当前版本") { Text("v8.12.60", color = TextSecondary, fontSize = 12.sp) }
        SystemSettingsRow("检查更新", "检查是否有新的系统版本可用") { Text("已是最新", color = TextSecondary, fontSize = 12.sp) }
        SystemSettingsToggle("自动检查更新", "在有网络时自动检查更新", autoCheckUpdate) { viewModel.setAutoCheckUpdate(it) }
        SystemSettingsToggle("自动下载更新", "WiFi 下自动下载系统更新包", autoDownloadUpdate) { viewModel.setAutoDownloadUpdate(it) }
        SystemSettingsToggle("更新提醒", "有新版本时发送通知提醒", updateReminder) { viewModel.setUpdateReminder(it) }
        SystemSettingsRow("上次检查") { Text("今天 08:00", color = TextSecondary, fontSize = 12.sp) }
        SystemSettingsRow("更新日志") { Text("查看详情", color = Primary, fontSize = 12.sp) }
    }
}
