package com.android.systemmusic.systemsettings.ui.categories

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.sp
import com.android.systemmusic.systemsettings.R
import com.android.systemmusic.systemsettings.ui.components.SystemSettingsRow
import com.android.systemmusic.systemsettings.ui.components.SystemSettingsSection
import com.android.systemmusic.systemsettings.ui.components.SystemSettingsSelect
import com.android.systemmusic.systemsettings.ui.components.SystemSettingsToggle
import com.android.systemmusic.systemsettings.ui.theme.TextSecondary
import com.android.systemmusic.systemsettings.viewmodel.SystemSettingsViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DateTimeSettings(viewModel: SystemSettingsViewModel) {
    val autoDateTime by viewModel.autoDateTime.collectAsState()
    val autoTimezone by viewModel.autoTimezone.collectAsState()
    val timeFormat24 by viewModel.timeFormat24.collectAsState()
    val dateFormat by viewModel.dateFormat.collectAsState()

    val currentTime = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
    val currentDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    SystemSettingsSection(R.drawable.icon_datetime, "日期时间") {
        SystemSettingsRow("当前时间") { Text(currentTime, color = TextSecondary, fontSize = 13.sp) }
        SystemSettingsRow("当前日期") { Text(currentDate, color = TextSecondary, fontSize = 12.sp) }
        SystemSettingsToggle("自动日期时间", "使用网络提供的时间", autoDateTime) { viewModel.setAutoDateTime(it) }
        SystemSettingsToggle("自动时区", "使用网络提供的时区", autoTimezone) { viewModel.setAutoTimezone(it) }
        SystemSettingsToggle("24 小时制", "使用 24 小时格式显示时间", timeFormat24) { viewModel.setTimeFormat24(it) }
        SystemSettingsSelect("日期格式", "选择日期显示格式",
            listOf("yyyy-MM-dd", "MM/dd/yyyy", "dd-MM-yyyy"), dateFormat
        ) { viewModel.setDateFormat(it) }
    }
}
