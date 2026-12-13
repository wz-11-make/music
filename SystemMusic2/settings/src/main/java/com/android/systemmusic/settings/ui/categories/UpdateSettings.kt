package com.android.systemmusic.settings.ui.categories

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.android.systemmusic.settings.R
import com.android.systemmusic.settings.ui.components.SettingsRow
import com.android.systemmusic.settings.ui.components.SettingsSection
import com.android.systemmusic.settings.ui.components.SettingsToggle
import com.android.systemmusic.settings.ui.theme.Primary
import com.android.systemmusic.settings.ui.theme.PrimaryLight
import com.android.systemmusic.settings.viewmodel.SettingsViewModel

@Composable
fun UpdateSettings(viewModel: SettingsViewModel) {
    val autoCheckUpdate by viewModel.autoCheckUpdate.collectAsState()
    val autoDownloadUpdate by viewModel.autoDownloadUpdate.collectAsState()
    val updateReminder by viewModel.updateReminder.collectAsState()

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SettingsSection(R.drawable.icon_update, "系统更新") {
            SettingsRow("当前版本", null) {
                Box(
                    modifier = Modifier.clip(RoundedCornerShape(8.dp))
                        .background(PrimaryLight).padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text("v8.12.60", color = Primary, fontSize = 11.sp)
                }
            }
            SettingsRow("检查更新", "上次检查：2026-07-01") {
                Box(
                    modifier = Modifier.clip(RoundedCornerShape(8.dp))
                        .background(PrimaryLight).padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text("检查", color = Primary, fontSize = 11.sp)
                }
            }
            SettingsToggle("自动检查更新", "定期检查新版本", autoCheckUpdate) { viewModel.setAutoCheckUpdate(it) }
            SettingsToggle("自动下载更新", "WiFi环境下自动下载更新包", autoDownloadUpdate) { viewModel.setAutoDownloadUpdate(it) }
            SettingsToggle("更新提醒", "有新版本时提醒通知", updateReminder) { viewModel.setUpdateReminder(it) }
            SettingsRow("更新日志", null) {
                Text("查看 ›", color = Primary, fontSize = 12.sp)
            }
        }
    }
}
