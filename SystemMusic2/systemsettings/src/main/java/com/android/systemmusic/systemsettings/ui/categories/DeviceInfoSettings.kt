package com.android.systemmusic.systemsettings.ui.categories

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.sp
import com.android.systemmusic.systemsettings.R
import com.android.systemmusic.systemsettings.ui.components.SystemSettingsRow
import com.android.systemmusic.systemsettings.ui.components.SystemSettingsSection
import com.android.systemmusic.systemsettings.ui.theme.TextSecondary
import com.android.systemmusic.systemsettings.viewmodel.SystemSettingsViewModel

@Composable
fun DeviceInfoSettings(viewModel: SystemSettingsViewModel) {
    val deviceInfo by viewModel.deviceInfo.collectAsState()

    val totalRamStr = formatBytes(deviceInfo.totalRamBytes)
    val availableRamStr = formatBytes(deviceInfo.availableRamBytes)

    SystemSettingsSection(R.drawable.icon_system, "设备信息") {
        SystemSettingsRow("设备名称") { Text(deviceInfo.model, color = TextSecondary, fontSize = 12.sp) }
        SystemSettingsRow("制造商") { Text(deviceInfo.manufacturer, color = TextSecondary, fontSize = 12.sp) }
        SystemSettingsRow("型号") { Text(deviceInfo.model, color = TextSecondary, fontSize = 12.sp) }
        SystemSettingsRow("Android 版本") { Text(deviceInfo.androidVersion, color = TextSecondary, fontSize = 12.sp) }
        SystemSettingsRow("版本号") { Text(deviceInfo.buildNumber, color = TextSecondary, fontSize = 12.sp) }
        SystemSettingsRow("SDK 版本") { Text(deviceInfo.sdkVersion.toString(), color = TextSecondary, fontSize = 12.sp) }
        SystemSettingsRow("处理器") {
            Text(deviceInfo.cpuInfo.ifEmpty { "未知处理器" }, color = TextSecondary, fontSize = 12.sp)
        }
        SystemSettingsRow("总内存") { Text(totalRamStr, color = TextSecondary, fontSize = 12.sp) }
        SystemSettingsRow("可用内存") { Text(availableRamStr, color = TextSecondary, fontSize = 12.sp) }
    }
}

private fun formatBytes(bytes: Long): String {
    if (bytes <= 0) return "未知"
    val gb = bytes / (1024.0 * 1024.0 * 1024.0)
    return if (gb >= 1.0) String.format("%.1f GB", gb)
    else String.format("%.0f MB", bytes / (1024.0 * 1024.0))
}
