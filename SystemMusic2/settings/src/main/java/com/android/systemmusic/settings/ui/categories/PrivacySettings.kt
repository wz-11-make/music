package com.android.systemmusic.settings.ui.categories

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.android.systemmusic.settings.R
import com.android.systemmusic.settings.ui.components.SettingsRow
import com.android.systemmusic.settings.ui.components.SettingsSection
import com.android.systemmusic.settings.ui.components.SettingsToggle
import com.android.systemmusic.settings.ui.theme.Primary
import com.android.systemmusic.settings.viewmodel.SettingsViewModel

@Composable
fun PrivacySettings(viewModel: SettingsViewModel) {
    val historyPublic by viewModel.historyPublic.collectAsState()
    val playlistPublic by viewModel.playlistPublic.collectAsState()
    val profileVisible by viewModel.profileVisible.collectAsState()
    val personalizedRecommend by viewModel.personalizedRecommend.collectAsState()

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SettingsSection(R.drawable.icon_privacy, "隐私权限") {
            SettingsToggle("听歌记录公开", "允许他人查看你的听歌记录", historyPublic) { viewModel.setHistoryPublic(it) }
            SettingsToggle("歌单公开", "默认歌单设为公开可见", playlistPublic) { viewModel.setPlaylistPublic(it) }
            SettingsToggle("个人主页可见", "允许他人访问个人主页", profileVisible) { viewModel.setProfileVisible(it) }
            SettingsToggle("精准推荐", "基于听歌数据的个性化推荐", personalizedRecommend) { viewModel.setPersonalizedRecommend(it) }
            SettingsRow("隐私政策", null) {
                Text("查看 ›", color = Primary, fontSize = 12.sp)
            }
            SettingsRow("用户协议", null) {
                Text("查看 ›", color = Primary, fontSize = 12.sp)
            }
        }
    }
}
