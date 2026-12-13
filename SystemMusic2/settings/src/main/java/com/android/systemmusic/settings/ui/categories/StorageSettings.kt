package com.android.systemmusic.settings.ui.categories

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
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
import com.android.systemmusic.settings.ui.components.SettingsSelect
import com.android.systemmusic.settings.ui.components.SettingsToggle
import com.android.systemmusic.settings.ui.theme.BorderDefault
import com.android.systemmusic.settings.ui.theme.Primary
import com.android.systemmusic.settings.viewmodel.SettingsViewModel

@Composable
fun StorageSettings(viewModel: SettingsViewModel) {
    val defaultStorage by viewModel.defaultStorage.collectAsState()
    val autoClearCache by viewModel.autoClearCache.collectAsState()

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SettingsSection(R.drawable.icon_storage, "存储管理") {
            SettingsRow("内部存储", "已用 12.3 GB / 总共 64 GB") {
                Box(
                    modifier = Modifier.width(80.dp).height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(BorderDefault)
                ) {
                    Box(
                        modifier = Modifier.fillMaxWidth(0.19f).fillMaxHeight()
                            .clip(RoundedCornerShape(3.dp))
                            .background(Primary)
                    )
                }
            }
            SettingsRow("应用缓存", "缓存数据 456 MB") {
                Text("清理 ›", color = Primary, fontSize = 12.sp)
            }
            SettingsRow("音乐文件", "本地音乐 2.1 GB") {
                Text("查看 ›", color = Primary, fontSize = 12.sp)
            }
            SettingsRow("下载文件", "下载内容 890 MB") {
                Text("查看 ›", color = Primary, fontSize = 12.sp)
            }
            SettingsSelect("默认存储", "新文件保存位置",
                listOf("内部存储", "SD卡"), defaultStorage) { viewModel.setDefaultStorage(it) }
            SettingsToggle("自动清理缓存", "定期清理过期缓存文件", autoClearCache) { viewModel.setAutoClearCache(it) }
        }
    }
}
