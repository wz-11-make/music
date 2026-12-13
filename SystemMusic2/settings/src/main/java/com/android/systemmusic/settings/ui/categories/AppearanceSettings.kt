package com.android.systemmusic.settings.ui.categories

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.android.systemmusic.settings.R
import com.android.systemmusic.settings.ui.components.SettingsRow
import com.android.systemmusic.settings.ui.components.SettingsSection
import com.android.systemmusic.settings.ui.components.SettingsSelect
import com.android.systemmusic.settings.ui.components.SettingsToggle
import com.android.systemmusic.settings.ui.theme.BorderDefault
import com.android.systemmusic.settings.ui.theme.Primary
import com.android.systemmusic.settings.ui.theme.TextMuted
import com.android.systemmusic.settings.ui.theme.TextPrimary
import com.android.systemmusic.settings.viewmodel.SettingsViewModel

@Composable
fun AppearanceSettings(viewModel: SettingsViewModel) {
    val themeColor by viewModel.themeColor.collectAsState()
    val displayMode by viewModel.displayMode.collectAsState()
    val fontSize by viewModel.fontSize.collectAsState()
    val animation by viewModel.animation.collectAsState()

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SettingsSection(R.drawable.icon_theme, "主题外观") {
            SettingsRow("主题色", "应用主色调") {
                val colors = listOf(
                    Color(0xFFE02020), Color(0xFF1DB954),
                    Color(0xFF1877F2), Color(0xFFFF6B00), Color(0xFF6C5CE7)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    colors.forEachIndexed { i, c ->
                        Box(
                            modifier = Modifier.size(22.dp).clip(CircleShape)
                                .background(c)
                                .then(if (i == themeColor) Modifier.border(2.dp, TextPrimary, CircleShape)
                                      else Modifier.border(2.dp, Color.Transparent, CircleShape))
                                .clickable { viewModel.setThemeColor(i) }
                        )
                    }
                }
            }

            SettingsSelect("显示模式", "亮色 / 暗色 / 跟随系统",
                listOf("亮色模式", "暗色模式", "跟随系统"), displayMode) { viewModel.setDisplayMode(it) }

            SettingsRow("字体大小", "影响所有文本显示") {
                val levels = listOf(0.85f, 1.0f, 1.15f, 1.3f)
                val labels = listOf("小", "中", "大", "超大")
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.width(100.dp).height(20.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .clickable {
                                val next = (levels.indexOfFirst { it >= fontSize - 0.01f } + 1) % levels.size
                                viewModel.setFontSize(levels[next])
                            },
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Box(
                            modifier = Modifier.fillMaxWidth().height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(BorderDefault)
                        )
                        val fraction = ((fontSize - 0.85f) / (1.3f - 0.85f)).coerceIn(0f, 1f)
                        Box(
                            modifier = Modifier.fillMaxWidth(fraction).height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(Primary)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(labels.getOrElse(levels.indexOfFirst { it >= fontSize - 0.01f }) { "中" },
                        color = TextMuted, fontSize = 11.sp)
                }
            }

            SettingsToggle("动画效果", "页面切换和交互动画", animation) { viewModel.setAnimation(it) }
        }
    }
}
