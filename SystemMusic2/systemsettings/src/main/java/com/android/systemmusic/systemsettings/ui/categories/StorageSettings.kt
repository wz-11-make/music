package com.android.systemmusic.systemsettings.ui.categories

import androidx.compose.foundation.clickable
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.sp
import com.android.systemmusic.systemsettings.R
import com.android.systemmusic.systemsettings.ui.components.SystemSettingsRow
import com.android.systemmusic.systemsettings.ui.components.SystemSettingsSection
import com.android.systemmusic.systemsettings.ui.components.SystemSettingsSelect
import com.android.systemmusic.systemsettings.ui.components.SystemSettingsToggle
import com.android.systemmusic.systemsettings.ui.theme.Primary
import com.android.systemmusic.systemsettings.ui.theme.TextSecondary
import com.android.systemmusic.systemsettings.viewmodel.SystemSettingsViewModel

@Composable
fun StorageSettings(viewModel: SystemSettingsViewModel) {
    val defaultStorage by viewModel.defaultStorage.collectAsState()
    val autoClearCache by viewModel.autoClearCache.collectAsState()
    val storageInfo by viewModel.storageInfo.collectAsState()

    val totalGb = storageInfo.totalBytes / (1024.0 * 1024 * 1024)
    val usedGb = storageInfo.usedBytes / (1024.0 * 1024 * 1024)

    var cacheCleared by remember { mutableStateOf(false) }

    SystemSettingsSection(R.drawable.icon_storage, "存储管理") {
        SystemSettingsRow("内部存储") {
            Text(
                String.format("%.1f / %.1f GB  (%.0f%%)", usedGb, totalGb, storageInfo.usedPercent.toFloat()),
                color = TextSecondary, fontSize = 12.sp
            )
        }
        SystemSettingsRow("应用缓存", "临时文件和缓存数据") {
            Text(
                if (cacheCleared) "已清理" else "清理缓存",
                color = Primary,
                fontSize = 12.sp,
                modifier = Modifier.clickable(enabled = !cacheCleared) {
                    viewModel.clearCache()
                    cacheCleared = true
                }
            )
        }
        SystemSettingsSelect("默认存储", "选择默认存储位置",
            listOf("内部存储", "外部 SD 卡"), defaultStorage
        ) { viewModel.setDefaultStorage(it) }
        SystemSettingsToggle("自动清理缓存", "定期清理临时文件释放空间", autoClearCache) { viewModel.setAutoClearCache(it) }
    }
}
