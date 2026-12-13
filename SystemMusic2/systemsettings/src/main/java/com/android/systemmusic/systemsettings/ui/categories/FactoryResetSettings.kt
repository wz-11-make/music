package com.android.systemmusic.systemsettings.ui.categories

import androidx.compose.foundation.clickable
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.sp
import com.android.systemmusic.systemsettings.R
import com.android.systemmusic.systemsettings.ui.components.SystemSettingsRow
import com.android.systemmusic.systemsettings.ui.components.SystemSettingsSection
import com.android.systemmusic.systemsettings.ui.theme.Primary
import com.android.systemmusic.systemsettings.ui.theme.TextMuted
import com.android.systemmusic.systemsettings.viewmodel.SystemSettingsViewModel

@Composable
fun FactoryResetSettings(viewModel: SystemSettingsViewModel) {
    var showResetConfirm by remember { mutableStateOf(false) }
    var showFactoryConfirm by remember { mutableStateOf(false) }
    var cleared by remember { mutableStateOf(false) }

    SystemSettingsSection(R.drawable.icon_reset, "恢复出厂") {
        SystemSettingsRow(
            label = "注意",
            desc = "恢复出厂设置将清除所有数据和设置，设备将恢复到初始状态。此操作不可撤销。"
        ) { /* empty right slot */ }

        SystemSettingsRow(
            label = if (showResetConfirm) "确认重置所有系统设置？" else "重置所有设置",
            desc = if (showResetConfirm) "此操作将恢复所有设置为默认值"
                    else "清除所有系统设置并恢复默认值"
        ) {
            if (showResetConfirm) {
                Text("确认重置", color = Primary, fontSize = 12.sp,
                    modifier = Modifier.clickable {
                        viewModel.resetAllSettings()
                        showResetConfirm = false
                    })
                Text("  取消", color = TextMuted, fontSize = 12.sp,
                    modifier = Modifier.clickable { showResetConfirm = false })
            } else {
                Text("重置设置", color = Primary, fontSize = 12.sp,
                    modifier = Modifier.clickable { showResetConfirm = true })
            }
        }

        SystemSettingsRow(
            label = if (showFactoryConfirm) "确认恢复出厂数据？" else "恢复出厂数据",
            desc = if (showFactoryConfirm) "将删除全部数据、账号和缓存文件"
                    else "删除全部应用数据、账号和文件"
        ) {
            if (showFactoryConfirm) {
                Text("确认清除", color = Primary, fontSize = 12.sp,
                    modifier = Modifier.clickable {
                        viewModel.factoryReset()
                        showFactoryConfirm = false
                        cleared = true
                    })
                Text("  取消", color = TextMuted, fontSize = 12.sp,
                    modifier = Modifier.clickable { showFactoryConfirm = false })
            } else {
                Text("恢复出厂", color = Primary, fontSize = 12.sp,
                    modifier = Modifier.clickable { showFactoryConfirm = true })
            }
        }

        SystemSettingsRow(label = "清除缓存数据", desc = "删除临时文件和缓存") {
            Text(
                if (cleared) "已清除" else "清除数据",
                color = Primary, fontSize = 12.sp,
                modifier = Modifier.clickable(enabled = !cleared) {
                    viewModel.clearCache()
                    cleared = true
                }
            )
        }
    }
}
