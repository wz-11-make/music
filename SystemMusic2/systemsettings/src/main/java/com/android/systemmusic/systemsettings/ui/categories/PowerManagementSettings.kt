package com.android.systemmusic.systemsettings.ui.categories

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.sp
import com.android.systemmusic.systemsettings.R
import com.android.systemmusic.systemsettings.data.AutoPowerOff
import com.android.systemmusic.systemsettings.data.IdleTimeout
import com.android.systemmusic.systemsettings.data.SleepTimer
import com.android.systemmusic.systemsettings.ui.components.SystemSettingsRow
import com.android.systemmusic.systemsettings.ui.components.SystemSettingsSection
import com.android.systemmusic.systemsettings.ui.components.SystemSettingsSelect
import com.android.systemmusic.systemsettings.ui.components.SystemSettingsToggle
import com.android.systemmusic.systemsettings.ui.theme.Primary
import com.android.systemmusic.systemsettings.ui.theme.TextSecondary
import com.android.systemmusic.systemsettings.viewmodel.SystemSettingsViewModel

@Composable
fun PowerManagementSettings(viewModel: SystemSettingsViewModel) {
    val sleepTimer by viewModel.sleepTimer.collectAsState()
    val autoPowerOff by viewModel.autoPowerOff.collectAsState()
    val idleTimeout by viewModel.idleTimeout.collectAsState()
    val lowPowerMode by viewModel.lowPowerMode.collectAsState()
    val batteryInfo by viewModel.batteryInfo.collectAsState()

    SystemSettingsSection(R.drawable.icon_power, "电源管理") {
        SystemSettingsRow("电池电量") {
            Text(
                "${batteryInfo.level}%${if (batteryInfo.isCharging) " · 充电中" else ""}",
                color = Primary, fontSize = 13.sp
            )
        }
        SystemSettingsRow("电池温度") {
            Text(
                "${batteryInfo.temperature}°C",
                color = TextSecondary, fontSize = 12.sp
            )
        }
        SystemSettingsSelect("休眠定时", "设定自动进入休眠的时间",
            SleepTimer.entries.map { it.label }, sleepTimer
        ) { viewModel.setSleepTimer(it) }
        SystemSettingsSelect("自动关机", "无操作后自动关机",
            AutoPowerOff.entries.map { it.label }, autoPowerOff
        ) { viewModel.setAutoPowerOff(it) }
        SystemSettingsSelect("空闲超时", "空闲后自动锁屏",
            IdleTimeout.entries.map { it.label }, idleTimeout
        ) { viewModel.setIdleTimeout(it) }
        SystemSettingsToggle("低电量模式", "降低性能以延长续航", lowPowerMode) { viewModel.setLowPowerMode(it) }
    }
}
