package com.android.systemmusic.settings.ui.categories

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.android.systemmusic.settings.R
import com.android.systemmusic.settings.ui.components.SettingsRow
import com.android.systemmusic.settings.ui.components.SettingsSection
import com.android.systemmusic.settings.ui.theme.BgWhite
import com.android.systemmusic.settings.ui.theme.BorderDefault
import com.android.systemmusic.settings.ui.theme.Primary
import com.android.systemmusic.settings.ui.theme.PrimaryLight
import com.android.systemmusic.settings.ui.theme.TextMuted
import com.android.systemmusic.settings.ui.theme.TextPrimary
import com.android.systemmusic.settings.viewmodel.SettingsViewModel

@Composable
fun AboutSettings(viewModel: SettingsViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SettingsSection(R.drawable.icon_about, "关于应用") {
            SettingsRow("当前版本", null) {
                Box(
                    modifier = Modifier.clip(RoundedCornerShape(8.dp))
                        .background(PrimaryLight).padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text("v8.12.60", color = Primary, fontSize = 11.sp)
                }
            }
            SettingsRow("检查更新", null) {
                Box(
                    modifier = Modifier.clip(RoundedCornerShape(8.dp))
                        .background(PrimaryLight).padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text("已是最新", color = Primary, fontSize = 11.sp)
                }
            }
            SettingsRow("设备信息", null) {
                Text("Harmonia Tablet · Android 14", color = TextMuted, fontSize = 11.sp)
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(BgWhite).border(1.dp, BorderDefault, RoundedCornerShape(10.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.size(56.dp).clip(RoundedCornerShape(12.dp))
                    .background(Brush.linearGradient(listOf(Primary, Color(0xFFC01010)))),
                contentAlignment = Alignment.Center
            ) {
                Text("云", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.W800)
            }
            Spacer(Modifier.height(12.dp))
            Text("云音乐", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.W700)
            Text("Harmonia Music System", color = TextMuted, fontSize = 13.sp, modifier = Modifier.padding(top = 2.dp))
            Text("© 2026 Harmonia. All rights reserved.", color = TextMuted, fontSize = 11.sp, modifier = Modifier.padding(top = 12.dp))
        }
    }
}
