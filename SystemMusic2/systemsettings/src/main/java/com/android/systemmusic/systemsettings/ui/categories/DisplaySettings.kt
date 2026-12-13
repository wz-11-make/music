package com.android.systemmusic.systemsettings.ui.categories

import android.content.Intent
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import com.android.systemmusic.systemsettings.R
import com.android.systemmusic.systemsettings.ui.components.SystemSettingsSection
import com.android.systemmusic.systemsettings.ui.components.SystemSettingsSelect
import com.android.systemmusic.systemsettings.ui.components.SystemSettingsSlider
import com.android.systemmusic.systemsettings.ui.components.SystemSettingsToggle
import com.android.systemmusic.systemsettings.viewmodel.SystemSettingsViewModel

@Composable
fun DisplaySettings(viewModel: SystemSettingsViewModel) {
    val autoBrightness by viewModel.autoBrightness.collectAsState()
    val autoLock by viewModel.autoLock.collectAsState()
    val screenRotation by viewModel.screenRotation.collectAsState()
    val darkMode by viewModel.darkMode.collectAsState()
    val displayFontSize by viewModel.displayFontSize.collectAsState()
    val canWrite by viewModel.canWriteSettings.collectAsState()
    val systemBrightness by viewModel.systemBrightness.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(Unit) { viewModel.refreshSystemState() }

    SystemSettingsSection(R.drawable.icon_display, "显示设置") {
        SystemSettingsToggle("自动亮度", "根据环境光线自动调节屏幕亮度", autoBrightness) {
            viewModel.setAutoBrightness(it)
            if (it && !canWrite) {
                context.startActivity(Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS))
            }
        }
        SystemSettingsSlider("屏幕亮度", "手动调节屏幕亮度 (${systemBrightness * 100 / 255}%)",
            systemBrightness, 0..255,
            onValueChange = { viewModel.setSystemBrightness(it) },
            valueLabel = "${systemBrightness * 100 / 255}%"
        )
        SystemSettingsSelect("自动锁屏", "设定屏幕自动关闭的时间",
            listOf("15 秒", "30 秒", "1 分钟", "2 分钟", "5 分钟", "30 分钟"), autoLock
        ) { viewModel.setAutoLock(it) }
        SystemSettingsToggle("屏幕旋转", "允许屏幕自动旋转方向", screenRotation) { viewModel.setScreenRotation(it) }
        SystemSettingsToggle("深色模式", "使用深色主题显示", darkMode) { viewModel.setDarkMode(it) }
        SystemSettingsSelect("显示字体大小", "调整系统显示字体大小",
            listOf("小", "默认", "大", "超大"), displayFontSize
        ) { viewModel.setDisplayFontSize(it) }
    }
}
