package com.android.systemmusic.systemsettings.ui.categories

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.sp
import com.android.systemmusic.systemsettings.R
import com.android.systemmusic.systemsettings.ui.components.SystemSettingsRow
import com.android.systemmusic.systemsettings.ui.components.SystemSettingsSection
import com.android.systemmusic.systemsettings.ui.theme.Primary
import com.android.systemmusic.systemsettings.ui.theme.TextMuted
import com.android.systemmusic.systemsettings.ui.theme.TextSecondary
import com.android.systemmusic.systemsettings.viewmodel.SystemSettingsViewModel

@Composable
fun AboutDeviceSettings(viewModel: SystemSettingsViewModel) {
    val deviceInfo by viewModel.deviceInfo.collectAsState()

    SystemSettingsSection(R.drawable.icon_about, "关于设备") {
        SystemSettingsRow("设备名称") { Text(deviceInfo.model, color = TextSecondary, fontSize = 12.sp) }
        SystemSettingsRow("系统版本") { Text("Harmonia OS 2.0 (Android ${deviceInfo.androidVersion})", color = TextSecondary, fontSize = 12.sp) }
        SystemSettingsRow("版本号") { Text(deviceInfo.buildNumber, color = TextSecondary, fontSize = 12.sp) }
        SystemSettingsRow("制造商") { Text(deviceInfo.manufacturer, color = TextSecondary, fontSize = 12.sp) }
        SystemSettingsRow("检查更新") { Text("已是最新版本", color = TextSecondary, fontSize = 12.sp) }
        SystemSettingsRow("开源许可") { Text("查看详情", color = Primary, fontSize = 12.sp) }
        SystemSettingsRow("隐私政策") { Text("查看详情", color = Primary, fontSize = 12.sp) }
        SystemSettingsRow("用户协议") { Text("查看详情", color = Primary, fontSize = 12.sp) }
        SystemSettingsRow("安全信息") { Text("查看详情", color = Primary, fontSize = 12.sp) }
    }
}
