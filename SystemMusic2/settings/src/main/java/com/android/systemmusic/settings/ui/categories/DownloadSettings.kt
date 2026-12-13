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
import com.android.systemmusic.settings.ui.components.SettingsSelect
import com.android.systemmusic.settings.ui.components.SettingsToggle
import com.android.systemmusic.settings.ui.theme.Primary
import com.android.systemmusic.settings.ui.theme.PrimaryLight
import com.android.systemmusic.settings.viewmodel.SettingsViewModel

@Composable
fun DownloadSettings(viewModel: SettingsViewModel) {
    val downloadQuality by viewModel.downloadQuality.collectAsState()
    val downloadPath by viewModel.downloadPath.collectAsState()
    val wifiOnlyDownload by viewModel.wifiOnlyDownload.collectAsState()
    val autoDownloadFavorites by viewModel.autoDownloadFavorites.collectAsState()
    val streamAndCache by viewModel.streamAndCache.collectAsState()

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SettingsSection(R.drawable.icon_download, "下载设置") {
            SettingsSelect("下载音质", "离线下载时的音质",
                listOf("标准音质", "高品质", "无损品质"), downloadQuality) { viewModel.setDownloadQuality(it) }
            SettingsSelect("下载路径", "音频文件保存位置",
                listOf("内部存储", "SD 卡", "自定义"), downloadPath) { viewModel.setDownloadPath(it) }
            SettingsToggle("仅 WiFi 下载", "移动数据下禁止下载", wifiOnlyDownload) { viewModel.setWifiOnlyDownload(it) }
            SettingsToggle("自动下载收藏", "WiFi 下自动缓存收藏歌曲", autoDownloadFavorites) { viewModel.setAutoDownloadFavorites(it) }
            SettingsToggle("边听边存", "播放时自动缓存到本地", streamAndCache) { viewModel.setStreamAndCache(it) }

            SettingsRow("已用空间", "应用数据和缓存") {
                Box(
                    modifier = Modifier.clip(RoundedCornerShape(8.dp))
                        .background(PrimaryLight)
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text("2.3 GB", color = Primary, fontSize = 11.sp)
                }
            }
        }
    }
}
