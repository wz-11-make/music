package com.android.systemmusic.systemsettings.ui.categories

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.sp
import com.android.systemmusic.systemsettings.R
import com.android.systemmusic.systemsettings.data.VoiceLanguageModel
import com.android.systemmusic.systemsettings.data.VoiceSensitivity
import com.android.systemmusic.systemsettings.data.WakeWord
import com.android.systemmusic.systemsettings.ui.components.SystemSettingsRow
import com.android.systemmusic.systemsettings.ui.components.SystemSettingsSection
import com.android.systemmusic.systemsettings.ui.components.SystemSettingsSelect
import com.android.systemmusic.systemsettings.ui.components.SystemSettingsToggle
import com.android.systemmusic.systemsettings.ui.theme.Primary
import com.android.systemmusic.systemsettings.ui.theme.TextSecondary
import com.android.systemmusic.systemsettings.viewmodel.SystemSettingsViewModel

@Composable
fun VoiceAssistantSettings(viewModel: SystemSettingsViewModel) {
    val wakeWord by viewModel.wakeWord.collectAsState()
    val voiceFeedback by viewModel.voiceFeedback.collectAsState()
    val voiceLanguageModel by viewModel.voiceLanguageModel.collectAsState()
    val voiceSensitivity by viewModel.voiceSensitivity.collectAsState()
    val continuousConversation by viewModel.continuousConversation.collectAsState()

    SystemSettingsSection(R.drawable.icon_voice, "语音助手") {
        SystemSettingsSelect("唤醒词", "选择唤醒智能音箱的关键词",
            WakeWord.entries.map { it.label }, wakeWord
        ) { viewModel.setWakeWord(it) }
        SystemSettingsToggle("语音反馈", "执行语音命令后播报确认音", voiceFeedback) { viewModel.setVoiceFeedback(it) }
        SystemSettingsSelect("语言模型", "选择语音识别引擎模式",
            VoiceLanguageModel.entries.map { it.label }, voiceLanguageModel
        ) { viewModel.setVoiceLanguageModel(it) }
        SystemSettingsSelect("唤醒灵敏度", "调整语音唤醒的灵敏度",
            VoiceSensitivity.entries.map { it.label }, voiceSensitivity
        ) { viewModel.setVoiceSensitivity(it) }
        SystemSettingsToggle("连续对话", "无需反复唤醒即可连续交互", continuousConversation) { viewModel.setContinuousConversation(it) }
        SystemSettingsRow("语音训练", "重新录制唤醒词以提高识别率") { Text("开始训练", color = Primary, fontSize = 12.sp) }
        SystemSettingsRow("语音模型版本") { Text("v3.2.1", color = TextSecondary, fontSize = 12.sp) }
    }
}
