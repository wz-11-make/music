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
import com.android.systemmusic.systemsettings.ui.theme.TextSecondary
import com.android.systemmusic.systemsettings.viewmodel.SystemSettingsViewModel

@Composable
fun LanguageInputSettings(viewModel: SystemSettingsViewModel) {
    val systemLanguage by viewModel.systemLanguage.collectAsState()

    SystemSettingsSection(R.drawable.icon_language, "语言与输入") {
        SystemSettingsSelect("系统语言", "更改系统显示语言",
            listOf("简体中文", "English", "繁體中文", "日本語", "한국어"), systemLanguage
        ) { viewModel.setSystemLanguage(it) }
        SystemSettingsRow("输入法") { Text("系统默认键盘", color = TextSecondary, fontSize = 12.sp) }
        SystemSettingsRow("语音输入") { Text("已启用", color = TextSecondary, fontSize = 12.sp) }
        SystemSettingsRow("拼写检查") { Text("已启用", color = TextSecondary, fontSize = 12.sp) }
    }
}
