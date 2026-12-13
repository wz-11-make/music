package com.android.systemmusic.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.android.systemmusic.ui.theme.BgWhite
import com.android.systemmusic.ui.theme.BorderDefault
import com.android.systemmusic.ui.theme.Primary
import com.android.systemmusic.ui.theme.PrimaryHover
import com.android.systemmusic.ui.theme.SystemMusicTheme
import com.android.systemmusic.ui.theme.TextInverse
import com.android.systemmusic.ui.theme.TextMuted
import com.android.systemmusic.ui.theme.TextPrimary
import com.android.systemmusic.ui.theme.TextSecondary

@Composable
fun LoginOverlay(onLogin: () -> Unit, onDismiss: () -> Unit = {}) {
    var phone by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("手机号登录", "账号密码", "扫码登录")

    Box(
        modifier = Modifier.fillMaxSize()
            .background(Brush.horizontalGradient(listOf(Color(0xFFF5F7FA), Color(0xFFC3CFE2))))
            .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) { onDismiss() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .width(380.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(BgWhite)
                .shadow(8.dp, RoundedCornerShape(16.dp))
                .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) { /* consume click */ }
                .padding(36.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Logo
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(40.dp).clip(CircleShape).background(Primary)
                        .shadow(4.dp, CircleShape, ambientColor = Primary.copy(alpha = 0.35f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("云", color = TextInverse, fontSize = 20.sp, fontWeight = FontWeight.W800)
                }
                Spacer(Modifier.width(10.dp))
                Text("云音乐", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.W700)
            }
            Text("登录后享受完整音乐体验", color = TextMuted, fontSize = 13.sp,
                modifier = Modifier.padding(top = 4.dp))

            Spacer(Modifier.height(24.dp))

            // Tabs
            Row(modifier = Modifier.fillMaxWidth().border(0.5.dp, BorderDefault)) {
                tabs.forEachIndexed { i, tab ->
                    Column(
                        modifier = Modifier.weight(1f).clickable { selectedTab = i }.padding(vertical = 9.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(tab, color = if (i == selectedTab) Primary else TextSecondary,
                            fontSize = 13.sp, fontWeight = if (i == selectedTab) FontWeight.W500 else FontWeight.W400)
                        if (i == selectedTab) {
                            Spacer(Modifier.height(9.dp))
                            Box(modifier = Modifier.fillMaxWidth().height(2.dp).background(Primary))
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // Phone form
            if (selectedTab == 0) {
                // Phone input with icon
                Box(modifier = Modifier.fillMaxWidth()) {
                    Text("📱", fontSize = 14.sp,
                        modifier = Modifier.align(Alignment.CenterStart).padding(start = 11.dp))
                    LoginTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        placeholder = "请输入手机号"
                    )
                }
                Spacer(Modifier.height(14.dp))

                // Captcha row
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(modifier = Modifier.weight(1f)) {
                        LoginTextField(value = code, onValueChange = { code = it }, placeholder = "请输入验证码")
                    }
                    Box(
                        modifier = Modifier.height(40.dp).clip(RoundedCornerShape(6.dp))
                            .background(Color.Transparent)
                            .border(1.dp, Primary, RoundedCornerShape(6.dp))
                            .clickable { }.padding(horizontal = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("获取验证码", color = Primary, fontSize = 12.sp)
                    }
                }
            } else if (selectedTab == 1) {
                LoginTextField(value = phone, onValueChange = { phone = it }, placeholder = "请输入账号/邮箱")
                Spacer(Modifier.height(14.dp))
                LoginTextField(value = code, onValueChange = { code = it },
                    placeholder = "请输入密码", isPassword = true)
            } else {
                Box(modifier = Modifier.size(160.dp).clip(RoundedCornerShape(10.dp))
                    .background(BorderDefault), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("📱", fontSize = 48.sp)
                        Text("请使用手机扫码", color = TextMuted, fontSize = 12.sp,
                            modifier = Modifier.padding(top = 8.dp))
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            // Login button
            Box(
                modifier = Modifier.fillMaxWidth().height(42.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Primary)
                    .shadow(4.dp, RoundedCornerShape(6.dp), ambientColor = Primary.copy(alpha = 0.3f))
                    .clickable(onClick = onLogin),
                contentAlignment = Alignment.Center
            ) {
                Text("登  录", color = TextInverse, fontSize = 14.sp, fontWeight = FontWeight.W500)
            }

            Spacer(Modifier.height(16.dp))

            // Divider
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = BorderDefault)
                Text("  其他登录方式  ", color = TextMuted, fontSize = 11.sp)
                HorizontalDivider(modifier = Modifier.weight(1f), color = BorderDefault)
            }

            Spacer(Modifier.height(12.dp))

            // Social login
            Row(horizontalArrangement = Arrangement.Center) {
                SocialBtn("💚", Color(0xFF07C160), onLogin)
                Spacer(Modifier.width(12.dp))
                SocialBtn("💙", Color(0xFF12B7F5), onLogin)
                Spacer(Modifier.width(12.dp))
                SocialBtn("🧡", Color(0xFFFF6B00), onLogin)
            }

            Spacer(Modifier.height(16.dp))

            Text("登录即代表同意 服务条款 和 隐私政策", color = TextMuted, fontSize = 11.sp, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun SocialBtn(emoji: String, color: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier.size(40.dp).clip(CircleShape)
            .background(color.copy(alpha = 0.08f))
            .border(1.dp, color.copy(alpha = 0.3f), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(emoji, fontSize = 20.sp)
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF5F7FA)
@Composable
private fun LoginOverlayPreview() {
    SystemMusicTheme {
        LoginOverlay(onLogin = {})
    }
}
