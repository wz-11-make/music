package com.android.systemmusic.systemsettings.ui.categories

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.sp
import com.android.systemmusic.systemsettings.R
import com.android.systemmusic.systemsettings.ui.components.SystemSettingsRow
import com.android.systemmusic.systemsettings.ui.components.SystemSettingsSection
import com.android.systemmusic.systemsettings.ui.components.SystemSettingsSlider
import com.android.systemmusic.systemsettings.ui.components.SystemSettingsToggle
import com.android.systemmusic.systemsettings.ui.theme.Primary
import com.android.systemmusic.systemsettings.ui.theme.TextSecondary
import com.android.systemmusic.systemsettings.viewmodel.SystemSettingsViewModel

@Composable
fun AlarmTimerSettings(viewModel: SystemSettingsViewModel) {
    val alarmEnabled by viewModel.alarmEnabled.collectAsState()
    val alarmTime by viewModel.alarmTime.collectAsState()
    val alarmDays by viewModel.alarmDays.collectAsState()
    val alarmVolume by viewModel.alarmVolume.collectAsState()
    val timerDuration by viewModel.timerDuration.collectAsState()

    val dayNames = listOf("一", "二", "三", "四", "五", "六", "日")
    val selectedDays = dayNames.filterIndexed { i, _ -> (alarmDays shr i) and 1 == 1 }
        .joinToString(" ") { "周$it" }

    SystemSettingsSection(R.drawable.icon_alarm, "闹钟与定时") {
        SystemSettingsToggle("闹钟开关", "开启或关闭每日闹钟", alarmEnabled) { viewModel.setAlarmEnabled(it) }
        if (alarmEnabled) {
            SystemSettingsRow("闹钟时间") { Text(alarmTime, color = Primary, fontSize = 16.sp) }
            SystemSettingsRow("重复日期") { Text(selectedDays.ifEmpty { "每天" }, color = TextSecondary, fontSize = 12.sp) }
            SystemSettingsSlider("闹钟音量", "闹钟铃声的音量大小",
                alarmVolume, 0..7, onValueChange = { viewModel.setAlarmVolume(it) },
                valueLabel = "${alarmVolume * 100 / 7}%")
        }

        if (timerDuration > 0) {
            SystemSettingsRow("倒计时") {
                val mins = timerDuration / 60
                val secs = timerDuration % 60
                Text(
                    String.format("%02d:%02d 剩余", mins, secs),
                    color = Primary, fontSize = 13.sp
                )
            }
        }
        SystemSettingsRow("添加闹钟") { Text("新建闹钟", color = Primary, fontSize = 12.sp) }
        SystemSettingsRow("设置倒计时") { Text("新建计时器", color = Primary, fontSize = 12.sp) }
    }
}
