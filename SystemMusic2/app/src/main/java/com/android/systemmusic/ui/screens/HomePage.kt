package com.android.systemmusic.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.android.systemmusic.R
import com.android.systemmusic.base.data.Resource
import com.android.systemmusic.network.model.DailyRecommendItem
import com.android.systemmusic.network.model.RecommendItem
import com.android.systemmusic.ui.components.BannerImageCarousel
import com.android.systemmusic.ui.theme.BgPage
import com.android.systemmusic.ui.theme.BgWhite
import com.android.systemmusic.ui.theme.BorderDefault
import com.android.systemmusic.ui.theme.Primary
import com.android.systemmusic.ui.theme.SystemMusicTheme
import com.android.systemmusic.ui.theme.TextMuted
import com.android.systemmusic.ui.theme.TextPrimary
import com.android.systemmusic.ui.theme.TextSecondary
import com.android.systemmusic.ui.viewmodel.RecommendViewModel
import com.android.systemmusic.ui.viewmodel.SongViewModel

@Composable
fun HomePage(
    onNavigateToPlayer: () -> Unit,
    onNavigateToMv: () -> Unit,
    recommendViewModel: RecommendViewModel = viewModel(),
    songViewModel: SongViewModel = viewModel()
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("精选", "歌单广场", "排行榜", "歌手", "VIP")

    val recommendData by recommendViewModel.recommendData.collectAsState()

    LaunchedEffect(Unit) {
        recommendViewModel.loadRecommend()
    }

    Column(modifier = Modifier.fillMaxSize().background(BgPage)) {
        // Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(BgWhite)
                .border(0.5.dp, BorderDefault),
            horizontalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            tabs.forEachIndexed { index, tab ->
                val isActive = index == selectedTab
                Column(
                    modifier = Modifier
                        .clickable { selectedTab = index }
                        .padding(horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        tab,
                        color = if (isActive) Primary else TextSecondary,
                        fontSize = 13.sp,
                        fontWeight = if (isActive) FontWeight.W500 else FontWeight.W400,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                            .then(if (isActive) Modifier.background(Primary) else Modifier)
                    )
                }
            }
        }

        // Content
        when (val state = recommendData) {
            is Resource.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Primary, strokeWidth = 2.dp)
                }
            }
            is Resource.Error -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("加载失败: ${state.errorMessage}", color = TextMuted, fontSize = 13.sp)
                }
            }
            is Resource.Success -> {
                val data = state.data
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    // Banner - 使用轮播图 URL
                    BannerImageCarousel(imageUrls = data.swiperList)

                    // 官方歌单 section
                    SectionHeader("官方歌单 ›", "更多 ›")
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        data.recommendList.forEach { playlist ->
                            RecommendPlaylistCard(
                                playlist = playlist,
                                modifier = Modifier.weight(1f),
                                onClick = onNavigateToPlayer
                            )
                        }
                    }

                    // 最新音乐 section
                    SectionHeader("最新音乐 ›", "更多 ›")
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        data.dailyRecommend.forEach { item ->
                            DailyRecommendCard(
                                item = item,
                                modifier = Modifier.weight(1f),
                                onClick = onNavigateToPlayer
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String, more: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.W600)
        Text(more, color = TextSecondary, fontSize = 12.sp)
    }
}

@Composable
fun PlaylistGridCard(
    icon: Int,
    name: String,
    plays: String,
    color1: Color,
    color2: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    Column(modifier = modifier.clickable(onClick = onClick)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .shadow(8.dp, RoundedCornerShape(10.dp), clip = false)
                .clip(RoundedCornerShape(10.dp))
                .background(Brush.linearGradient(listOf(color1, color2))),
            contentAlignment = Alignment.Center
        ) {
            // Play count badge
            if (plays.contains("万")) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(alpha = 0.5f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.icon_music),
                            contentDescription = null,
                            modifier = Modifier.size(10.dp),
                            colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(Color.White)
                        )
                        Spacer(Modifier.width(2.dp))
                        Text(plays, color = Color.White, fontSize = 10.sp)
                    }
                }
            }
            // Play button
            Image(
                painter = painterResource(id = R.drawable.icon_play),
                contentDescription = "播放",
                modifier = Modifier.size(36.dp)
            )
        }
        Spacer(Modifier.height(7.dp))
        Text(name, color = TextPrimary, fontSize = 12.sp, lineHeight = 16.sp,
            maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

/**
 * 官方推荐歌单卡片
 */
@Composable
fun RecommendPlaylistCard(
    playlist: RecommendItem,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    Column(modifier = modifier.clickable(onClick = onClick)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .shadow(8.dp, RoundedCornerShape(10.dp), clip = false)
                .clip(RoundedCornerShape(10.dp))
        ) {
            AsyncImage(
                model = playlist.img,
                contentDescription = playlist.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            // Play count badge
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.Black.copy(alpha = 0.5f))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.icon_music),
                        contentDescription = null,
                        modifier = Modifier.size(10.dp),
                        colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(Color.White)
                    )
                    Spacer(Modifier.width(2.dp))
                    Text(playlist.count, color = Color.White, fontSize = 10.sp)
                }
            }
            // Play button
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.icon_play),
                    contentDescription = "播放",
                    modifier = Modifier.size(36.dp)
                )
            }
        }
        Spacer(Modifier.height(7.dp))
        Text(playlist.title, color = TextPrimary, fontSize = 12.sp, lineHeight = 16.sp,
            maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

/**
 * 每日推荐卡片
 */
@Composable
fun DailyRecommendCard(
    item: DailyRecommendItem,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    val topColor = try { Color(android.graphics.Color.parseColor(item.top)) } catch (e: Exception) { Color(0xFF1A1A2E) }
    val bottomColor = try { Color(android.graphics.Color.parseColor(item.bottom)) } catch (e: Exception) { Color(0xFF0F3460) }

    Column(modifier = modifier.clickable(onClick = onClick)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .shadow(8.dp, RoundedCornerShape(10.dp), clip = false)
                .clip(RoundedCornerShape(10.dp))
                .background(Brush.linearGradient(listOf(topColor, bottomColor)))
        ) {
            AsyncImage(
                model = item.img,
                contentDescription = item.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            // Type badge
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Primary)
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(item.type, color = Color.White, fontSize = 10.sp)
            }
            // Play button
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.icon_play),
                    contentDescription = "播放",
                    modifier = Modifier.size(36.dp)
                )
            }
        }
        Spacer(Modifier.height(7.dp))
        Text(item.title, color = TextPrimary, fontSize = 12.sp, lineHeight = 16.sp,
            maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF5F5F5)
@Composable
private fun HomePagePreview() {
    SystemMusicTheme {
        HomePage(onNavigateToPlayer = {}, onNavigateToMv = {})
    }
}
