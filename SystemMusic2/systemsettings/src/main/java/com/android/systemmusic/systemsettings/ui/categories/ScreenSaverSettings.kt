package com.android.systemmusic.systemsettings.ui.categories

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.android.systemmusic.systemsettings.R
import com.android.systemmusic.systemsettings.data.ClockStyle
import com.android.systemmusic.systemsettings.data.ScreenSaverMode
import com.android.systemmusic.systemsettings.ui.components.SystemSettingsSection
import com.android.systemmusic.systemsettings.ui.components.SystemSettingsSelect
import com.android.systemmusic.systemsettings.viewmodel.SystemSettingsViewModel

@Composable
fun ScreenSaverSettings(viewModel: SystemSettingsViewModel) {
    val screenSaverMode by viewModel.screenSaverMode.collectAsState()
    val screenSaverTimeout by viewModel.screenSaverTimeout.collectAsState()
    val clockStyle by viewModel.clockStyle.collectAsState()

    SystemSettingsSection(R.drawable.icon_screensaver, "屏幕保护") {
        SystemSettingsSelect("屏保模式", "选择待机时的显示模式",
            ScreenSaverMode.entries.map { it.label }, screenSaverMode
        ) { viewModel.setScreenSaverMode(it) }
        if (screenSaverMode == 0) {
            SystemSettingsSelect("时钟样式", "选择屏保时钟的显示风格",
                ClockStyle.entries.map { it.label }, clockStyle
            ) { viewModel.setClockStyle(it) }
        }
        SystemSettingsSelect("屏保超时", "进入屏保的等待时间",
            listOf("30 秒", "1 分钟", "2 分钟", "5 分钟", "15 分钟"), screenSaverTimeout
        ) { viewModel.setScreenSaverTimeout(it) }
    }
}
