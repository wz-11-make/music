package com.android.systemmusic.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.android.systemmusic.R
import com.android.systemmusic.ui.theme.BgDark
import com.android.systemmusic.ui.theme.BgDark2
import com.android.systemmusic.ui.theme.Primary
import com.android.systemmusic.ui.theme.SystemMusicTheme
import com.android.systemmusic.ui.theme.TextInverse

@Composable
fun TopBar(
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    isLoggedIn: Boolean,
    username: String,
    onLoginClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onHomeClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.linearGradient(listOf(BgDark, BgDark2)))
    ) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.statusBars)
            .height(50.dp)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Logo
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.width(180.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Primary)
                    .shadow(0.dp, CircleShape, ambientColor = Primary.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center
            ) {
                Text("云", color = TextInverse, fontSize = 14.sp, fontWeight = FontWeight.W800)
            }
            Spacer(Modifier.width(8.dp))
            Text("云音乐", color = TextInverse, fontSize = 15.sp, fontWeight = FontWeight.W600)
        }

        // Nav arrows
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(onClick = onHomeClick),
                contentAlignment = Alignment.Center
            ) {
                Text("‹", color = Color.White.copy(alpha = 0.5f), fontSize = 15.sp)
            }
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(6.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("›", color = Color.White.copy(alpha = 0.3f), fontSize = 15.sp)
            }
        }

        Spacer(Modifier.width(12.dp))

        // Search bar
        Box(modifier = Modifier.weight(1f).height(30.dp)) {
            androidx.compose.foundation.text.BasicTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                textStyle = androidx.compose.ui.text.TextStyle(
                    color = TextInverse, fontSize = 12.sp
                ),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(30.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(Color.White.copy(alpha = 0.12f))
                    .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(15.dp))
                    .padding(horizontal = 12.dp),
                decorationBox = { inner ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (searchQuery.isEmpty()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Image(
                                    painter = painterResource(id = R.drawable.icon_search),
                                    contentDescription = "搜索",
                                    modifier = Modifier.size(12.dp),
                                    colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(
                                        Color.White.copy(alpha = 0.4f)
                                    )
                                )
                                Spacer(Modifier.width(4.dp))
                                Text("搜索音乐、歌单、歌手", color = Color.White.copy(alpha = 0.4f),
                                    fontSize = 12.sp)
                            }
                        }
                        inner()
                    }
                }
            )
        }

        Spacer(Modifier.width(12.dp))

        // Action buttons
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(15.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(15.dp))
                    .clickable(onClick = onLoginClick)
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (isLoggedIn) username else "未登录",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 12.sp
                )
            }

            Image(
                painter = painterResource(id = R.drawable.icon_like),
                contentDescription = "通知",
                modifier = Modifier.size(15.dp).clip(RoundedCornerShape(4.dp)).clickable { }.padding(2.dp),
                colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(
                    Color.White.copy(alpha = 0.6f)
                )
            )
            Image(
                painter = painterResource(id = R.drawable.icon_setting),
                contentDescription = "设置",
                modifier = Modifier.size(15.dp).clip(RoundedCornerShape(4.dp)).clickable(onClick = onSettingsClick).padding(2.dp),
                colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(
                    Color.White.copy(alpha = 0.6f)
                )
            )

            // Window controls
            Text("─", color = Color.White.copy(alpha = 0.6f), fontSize = 14.sp,
                modifier = Modifier.clip(RoundedCornerShape(4.dp)).clickable { }.padding(horizontal = 2.dp))
            Text("□", color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp,
                modifier = Modifier.clip(RoundedCornerShape(4.dp)).clickable { }.padding(horizontal = 2.dp))
            Text("✕", color = Color.White.copy(alpha = 0.6f), fontSize = 13.sp,
                modifier = Modifier.clip(RoundedCornerShape(4.dp)).clickable { }.padding(horizontal = 2.dp))
        }
    }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1A1A2E, widthDp = 960)
@Composable
private fun TopBarPreview() {
    SystemMusicTheme {
        TopBar(
            searchQuery = "",
            onSearchChange = {},
            isLoggedIn = false,
            username = "",
            onLoginClick = {},
            onSettingsClick = {},
            onHomeClick = {}
        )
    }
}
