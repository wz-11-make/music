package com.android.systemmusic.settings.ui.categories

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.android.systemmusic.settings.R
import com.android.systemmusic.settings.ui.components.SettingsSection
import com.android.systemmusic.settings.ui.components.SettingsSelect
import com.android.systemmusic.settings.ui.components.SettingsSlider
import com.android.systemmusic.settings.ui.components.SettingsToggle
import com.android.systemmusic.settings.viewmodel.SettingsViewModel

@Composable
fun DisplaySettings(viewModel: SettingsViewModel) {
    val autoLock by viewModel.autoLock.collectAsState()
    val screenRotation by viewModel.screenRotation.collectAsState()
    val darkMode by viewModel.darkMode.collectAsState()
    val displayFontSize by viewModel.displayFontSize.collectAsState()

    val brightness by viewModel.systemBrightness.collectAsState()
    val autoBrightness by viewModel.systemAutoBrightness.collectAsState()
    val canWriteSettings by viewModel.canWriteSettings.collectAsState()

    val context = LocalContext.current

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SettingsSection(R.drawable.icon_display, "显示设置") {
            SettingsToggle("自动亮度", "根据环境光线自动调节亮度", autoBrightness) {
                if (canWriteSettings) {
                    viewModel.setSystemAutoBrightness(it)
                } else {
                    context.startActivity(Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS))
                }
            }
            SettingsSlider(
                label = "屏幕亮度",
                desc = if (autoBrightness) "自动亮度已开启" else "手动调节屏幕亮度",
                value = brightness,
                valueRange = 0..255,
                onValueChange = {
                    if (canWriteSettings) {
                        viewModel.setSystemBrightness(it)
                    }
                },
                valueLabel = "${(brightness * 100 / 255)}%"
            )
            SettingsSelect("自动锁屏", "无操作后自动锁屏时间",
                listOf("永不", "30秒", "1分钟", "5分钟", "15分钟"), autoLock) { viewModel.setAutoLock(it) }
            SettingsToggle("屏幕旋转", "允许屏幕自动旋转", screenRotation) { viewModel.setScreenRotation(it) }
            SettingsToggle("深色模式", "使用深色界面主题", darkMode) { viewModel.setDarkMode(it) }
            SettingsSelect("字体大小", "调整界面文字大小",
                listOf("小", "标准", "大", "超大"), displayFontSize) { viewModel.setDisplayFontSize(it) }
        }
    }
}
