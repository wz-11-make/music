package com.android.systemmusic.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.android.systemmusic.base.data.Resource
import com.android.systemmusic.network.model.SongItem
import com.android.systemmusic.player.PlayerTrack
import com.android.systemmusic.ui.theme.BgPage
import com.android.systemmusic.ui.theme.BgWhite
import com.android.systemmusic.ui.theme.BorderDefault
import com.android.systemmusic.ui.theme.Primary
import com.android.systemmusic.ui.theme.PrimaryLight
import com.android.systemmusic.ui.theme.SystemMusicTheme
import com.android.systemmusic.ui.theme.TextInverse
import com.android.systemmusic.ui.theme.TextMuted
import com.android.systemmusic.ui.theme.TextPrimary
import com.android.systemmusic.ui.theme.TextSecondary
import com.android.systemmusic.ui.viewmodel.SongViewModel

@Composable
fun PersonalPage(
    songViewModel: SongViewModel = viewModel(),
    onPlaySong: (SongItem) -> Unit = {}
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val songList by songViewModel.songList.collectAsState()

    LaunchedEffect(Unit) {
        songViewModel.loadSongs()
    }

    Column(modifier = Modifier.fillMaxSize().background(BgPage)) {
        // Header
        Column(
            modifier = Modifier.fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(Color(0xFF1A1A2E), Primary)))
                .padding(28.dp)
        ) {
            Row(verticalAlignment = Alignment.Bottom) {
                // Avatar
                Box(modifier = Modifier.size(80.dp)) {
                    Box(
                        modifier = Modifier.fillMaxSize().clip(CircleShape)
                            .background(Brush.linearGradient(listOf(Primary, Color(0xFFFDCB6E))))
                            .border(3.dp, Color.White.copy(alpha = 0.3f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("👤", fontSize = 32.sp)
                    }
                    // VIP badge
                    Box(
                        modifier = Modifier.align(Alignment.BottomCenter)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Brush.horizontalGradient(listOf(Color(0xFFC9910C), Color(0xFFF7C85A))))
                            .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text("VIP 会员", color = TextInverse, fontSize = 9.sp, fontWeight = FontWeight.W600)
                    }
                }

                Spacer(Modifier.width(18.dp))

                // User info
                Column(modifier = Modifier.weight(1f)) {
                    Text("音乐爱好者", color = TextInverse, fontSize = 20.sp, fontWeight = FontWeight.W700)
                    Text("网易云音乐 ID: 26886XXX", color = Color.White.copy(alpha = 0.5f), fontSize = 11.sp,
                        modifier = Modifier.padding(top = 4.dp))
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                        ProfileStat("38", "动态")
                        ProfileStat("120", "关注")
                        ProfileStat("56", "粉丝")
                        ProfileStat("1.2k", "收藏")
                    }
                }

                // Actions
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ProfileBtn("编辑资料", highlight = true)
                    ProfileBtn("分享主页")
                }
            }

            Spacer(Modifier.height(8.dp))

            // Tabs
            Row {
                listOf("主页", "动态", "听歌记录").forEachIndexed { i, tab ->
                    Column(
                        modifier = Modifier.clickable { selectedTab = i }.padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(tab, color = if (i == selectedTab) TextInverse else Color.White.copy(alpha = 0.5f),
                            fontSize = 12.sp)
                        if (i == selectedTab) {
                            Spacer(Modifier.height(10.dp))
                            Box(modifier = Modifier.fillMaxWidth().height(2.dp).background(Color.White))
                        }
                    }
                }
            }
        }

        // Body
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Song list card
            Column(
                modifier = Modifier.fillMaxWidth()
                    .shadow(6.dp, RoundedCornerShape(10.dp), clip = false)
                    .clip(RoundedCornerShape(10.dp))
                    .background(BgWhite).border(1.dp, BorderDefault, RoundedCornerShape(10.dp))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("我喜欢的音乐", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.W600)
                    Text("全部 ›", color = TextMuted, fontSize = 11.sp)
                }
                HorizontalDivider(color = BorderDefault)

                when (val state = songList) {
                    is Resource.Loading -> {
                        Box(
                            modifier = Modifier.fillMaxWidth().height(100.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = Primary, strokeWidth = 2.dp, modifier = Modifier.size(24.dp))
                        }
                    }
                    is Resource.Error -> {
                        Box(
                            modifier = Modifier.fillMaxWidth().height(100.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("加载失败", color = TextMuted, fontSize = 12.sp)
                        }
                    }
                    is Resource.Success -> {
                        val songs = state.data
                        songs.forEachIndexed { i, song ->
                            SongListItem(song = song, index = i + 1, onClick = { onPlaySong(song) })
                        }
                    }
                }
            }

            // Favorite playlists
            Column(
                modifier = Modifier.fillMaxWidth()
                    .shadow(6.dp, RoundedCornerShape(10.dp), clip = false)
                    .clip(RoundedCornerShape(10.dp))
                    .background(BgWhite).border(1.dp, BorderDefault, RoundedCornerShape(10.dp))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("收藏歌单", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.W600)
                    Text("全部 ›", color = TextMuted, fontSize = 11.sp)
                }
                HorizontalDivider(color = BorderDefault)
                val favs = listOf(
                    Pair("我喜欢的音乐", "186首"), Pair("深夜助眠音乐", "50首"),
                    Pair("咖啡馆BGM", "32首"), Pair("运动健身", "60首")
                )
                favs.forEach { (favName, favCount) ->
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(6.dp))
                            .background(Brush.linearGradient(listOf(Primary, Color(0xFFFF7979)))))
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = favName, color = TextPrimary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(text = favCount, color = TextMuted, fontSize = 11.sp, modifier = Modifier.padding(top = 2.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SongListItem(song: SongItem, index: Int, onClick: () -> Unit = {}) {
    Row(
        modifier = Modifier.fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 2.dp)
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("$index", color = TextMuted, fontSize = 12.sp,
            modifier = Modifier.width(18.dp))
        Spacer(Modifier.width(10.dp))
        AsyncImage(
            model = song.img,
            contentDescription = song.name,
            modifier = Modifier.size(36.dp).clip(RoundedCornerShape(4.dp)),
            contentScale = ContentScale.Crop
        )
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = song.name, color = TextPrimary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(text = song.author, color = TextMuted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun ProfileStat(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = TextInverse, fontSize = 16.sp, fontWeight = FontWeight.W600)
        Text(label, color = Color.White.copy(alpha = 0.5f), fontSize = 10.sp)
    }
}

@Composable
private fun ProfileBtn(text: String, highlight: Boolean = false) {
    Box(
        modifier = Modifier.clip(RoundedCornerShape(16.dp))
            .then(if (highlight) Modifier.background(Primary) else Modifier.background(Color.White.copy(alpha = 0.1f)))
            .then(if (!highlight) Modifier.border(1.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                  else Modifier)
            .padding(horizontal = 16.dp, vertical = 7.dp)
    ) {
        Text(text, color = TextInverse, fontSize = 12.sp)
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF5F5F5)
@Composable
private fun PersonalPagePreview() {
    SystemMusicTheme {
        PersonalPage()
    }
}
