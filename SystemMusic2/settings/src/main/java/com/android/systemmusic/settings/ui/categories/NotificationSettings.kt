package com.android.systemmusic.settings.ui.categories

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.dp
import com.android.systemmusic.settings.R
import com.android.systemmusic.settings.ui.components.SettingsSection
import com.android.systemmusic.settings.ui.components.SettingsToggle
import com.android.systemmusic.settings.viewmodel.SettingsViewModel

@Composable
fun NotificationSettings(viewModel: SettingsViewModel) {
    val pushNotification by viewModel.pushNotification.collectAsState()
    val dailyRecommend by viewModel.dailyRecommend.collectAsState()
    val newSongAlert by viewModel.newSongAlert.collectAsState()
    val eventNotification by viewModel.eventNotification.collectAsState()
    val commentReply by viewModel.commentReply.collectAsState()

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SettingsSection(R.drawable.icon_notification, "通知设置") {
            SettingsToggle("推送通知", "接收歌手动态、新歌推荐", pushNotification) { viewModel.setPushNotification(it) }
            SettingsToggle("每日推荐提醒", "每天早上提醒查看推荐", dailyRecommend) { viewModel.setDailyRecommend(it) }
            SettingsToggle("新歌提醒", "关注歌手发布新歌时提醒", newSongAlert) { viewModel.setNewSongAlert(it) }
            SettingsToggle("活动通知", "音乐节、演唱会等活动提醒", eventNotification) { viewModel.setEventNotification(it) }
            SettingsToggle("评论回复提醒", "收到评论回复时通知", commentReply) { viewModel.setCommentReply(it) }
        }
    }
}
