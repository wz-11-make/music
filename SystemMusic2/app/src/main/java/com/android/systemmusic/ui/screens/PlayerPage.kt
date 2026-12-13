package com.android.systemmusic.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.android.systemmusic.R
import com.android.systemmusic.player.AudioPlayerManager
import com.android.systemmusic.player.PlayerTrack
import com.android.systemmusic.ui.theme.BgDark
import com.android.systemmusic.ui.theme.BgDark2
import com.android.systemmusic.ui.theme.BgDark3
import com.android.systemmusic.ui.theme.Primary
import com.android.systemmusic.ui.theme.SystemMusicTheme
import com.android.systemmusic.ui.theme.TextInverse
import com.android.systemmusic.util.toMmSs

@Composable
fun PlayerPage(
    audioPlayer: AudioPlayerManager
) {
    val currentTrack by audioPlayer.currentTrack.collectAsState()
    val isPlaying by audioPlayer.isPlaying.collectAsState()
    val isShuffle by audioPlayer.isShuffle.collectAsState()
    val repeatMode by audioPlayer.repeatMode.collectAsState()
    val progress by audioPlayer.progress.collectAsState()
    val currentPosition by audioPlayer.currentPosition.collectAsState()
    val duration by audioPlayer.duration.collectAsState()
    val activeTrackIndex by audioPlayer.currentTrackIndex.collectAsState()
    val playlist = audioPlayer.playlist

    val displayTitle = currentTrack?.title ?: "未选择曲目"
    val displayArtist = currentTrack?.artist ?: ""
    val coverUrl = currentTrack?.coverUrl ?: ""

    Box(modifier = Modifier.fillMaxSize()) {
        // Album cover as dimmed background
        if (coverUrl.isNotEmpty()) {
            AsyncImage(
                model = coverUrl,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }
        Box(
            modifier = Modifier.fillMaxSize()
                .background(Color.Black.copy(alpha = 0.55f))
                .background(Brush.linearGradient(listOf(Color.Transparent, Color.Transparent, BgDark)))
        )

        Row(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.weight(1f).padding(horizontal = 32.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.weight(1f))

            // Vinyl disc with album cover
            Box(modifier = Modifier.size(200.dp), contentAlignment = Alignment.Center) {
                VinylDisc(coverUrl = coverUrl, isPlaying = isPlaying)
            }

            Spacer(Modifier.height(20.dp))
            Text(displayTitle, color = TextInverse, fontSize = 22.sp, fontWeight = FontWeight.W700)
            Text(displayArtist + " · 专辑：" + displayTitle,
                color = Color.White.copy(alpha = 0.6f), fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp))
            Spacer(Modifier.height(20.dp))

            // Draggable progress bar
            var progressBarSize by remember { mutableStateOf(IntSize.Zero) }
            var isDragging by remember { mutableStateOf(false) }
            var dragProgress by remember { mutableFloatStateOf(0f) }
            val displayProgress = if (isDragging) dragProgress else progress
            val density = LocalDensity.current

            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp)) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(24.dp)
                        .onSizeChanged { progressBarSize = it }
                        .pointerInput(Unit) {
                            detectTapGestures { offset ->
                                val fraction = (offset.x / progressBarSize.width).coerceIn(0f, 1f)
                                dragProgress = fraction
                                audioPlayer.seekToFraction(fraction)
                            }
                        }
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragStart = { isDragging = true; dragProgress = progress },
                                onDragEnd = {
                                    isDragging = false
                                    audioPlayer.seekToFraction(dragProgress)
                                },
                                onDragCancel = { isDragging = false },
                                onDrag = { change, _ ->
                                    change.consume()
                                    dragProgress = (change.position.x / progressBarSize.width).coerceIn(0f, 1f)
                                }
                            )
                        },
                    contentAlignment = Alignment.CenterStart
                ) {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(3.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(Color.White.copy(alpha = 0.2f))
                    )
                    Box(
                        modifier = Modifier.fillMaxWidth(displayProgress).height(3.dp)
                            .clip(RoundedCornerShape(2.dp)).background(Primary)
                    )
                    if (isDragging) {
                        Box(
                            modifier = Modifier
                                .offset(x = with(density) { (progressBarSize.width * displayProgress).toDp() - 6.dp })
                                .size(12.dp).clip(CircleShape).background(Primary)
                        )
                    }
                }
                Row(modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(currentPosition.toMmSs(), color = Color.White.copy(alpha = 0.4f), fontSize = 11.sp)
                    Text(duration.toMmSs(), color = Color.White.copy(alpha = 0.4f), fontSize = 11.sp)
                }
            }
            Spacer(Modifier.height(18.dp))

            // Controls
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                PlayerCtrlBtn(R.drawable.icon_randomplay, isActive = isShuffle, onClick = audioPlayer::toggleShuffle)
                PlayerCtrlBtn(R.drawable.icon_lastsong, onClick = audioPlayer::skipPrev)
                Image(
                    painter = painterResource(id = if (isPlaying) R.drawable.icon_stop else R.drawable.icon_play),
                    contentDescription = if (isPlaying) "暂停" else "播放",
                    modifier = Modifier.size(36.dp).clickable(onClick = audioPlayer::playPause)
                )
                PlayerCtrlBtn(R.drawable.icon_nextsong, onClick = audioPlayer::skipNext)
                PlayerCtrlBtn(
                    if (repeatMode.code == 2) R.drawable.icon_singleloop else R.drawable.icon_listplay,
                    isActive = repeatMode.code > 0,
                    onClick = audioPlayer::cycleRepeatMode
                )
            }
            Spacer(Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ExtraTag("词")
                ExtraTag("收藏")
                ExtraTag("分享")
                ExtraTag("下载")
            }
            Spacer(Modifier.weight(1f))
        }

        // Lyrics panel
        Column(
            modifier = Modifier.width(240.dp).fillMaxHeight().padding(vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val lyrics = listOf(
                displayTitle to true,
                "多少个朝代过去" to false,
                "怎么能缺少了你" to false,
                "什么叫做真正的爱" to false,
                displayTitle to true,
                "多少次夕阳西下" to false,
                "才懂得情意难忘" to false
            )
            lyrics.forEach { (line, active) ->
                Text(line,
                    color = if (active) TextInverse else Color.White.copy(alpha = 0.3f),
                    fontSize = if (active) 15.sp else 13.sp,
                    fontWeight = if (active) FontWeight.W600 else FontWeight.W400,
                    lineHeight = 28.sp,
                    modifier = Modifier.padding(vertical = 1.dp))
            }
        }

        // Playlist panel
        Column(
            modifier = Modifier.width(200.dp).fillMaxHeight()
                .border(0.5.dp, Color.White.copy(alpha = 0.08f))
        ) {
            Text("当前播放 · ${playlist.size}首",
                color = Color.White.copy(alpha = 0.5f), fontSize = 12.sp,
                modifier = Modifier.padding(14.dp))
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                itemsIndexed(playlist) { index, track ->
                    val isActive = index == activeTrackIndex
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .then(if (isActive) Modifier.background(Color.White.copy(alpha = 0.08f)) else Modifier)
                            .clickable { audioPlayer.selectTrack(index) }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (isActive) "♪" else "${index + 1}",
                            color = if (isActive) Primary else Color.White.copy(alpha = 0.3f),
                            fontSize = 12.sp, textAlign = TextAlign.Center,
                            modifier = Modifier.width(18.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(track.title,
                                color = if (isActive) Primary else Color.White.copy(alpha = 0.7f),
                                fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(track.artist, color = Color.White.copy(alpha = 0.35f), fontSize = 11.sp)
                        }
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun VinylDisc(coverUrl: String, isPlaying: Boolean) {
    val infiniteTransition = rememberInfiniteTransition(label = "vinyl")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(
            tween(6000, easing = LinearEasing),
            RepeatMode.Restart
        ),
        label = "spin"
    )

    Box(modifier = Modifier.fillMaxSize().rotate(if (isPlaying) rotation else 0f)) {
        // Outer vinyl ring
        Box(
            modifier = Modifier.fillMaxSize().clip(CircleShape)
                .background(Color(0xFF1A1A1A))
                .shadow(12.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.6f))
        ) {
            // Record grooves effect
            Box(
                modifier = Modifier.fillMaxSize()
                    .background(Brush.sweepGradient(
                        listOf(
                            Color(0xFF2A2A2A), Color(0xFF1E1E1E),
                            Color(0xFF2A2A2A), Color(0xFF1E1E1E),
                            Color(0xFF2A2A2A), Color(0xFF1E1E1E)
                        )
                    ))
            )
        }

        // Inner ring highlight
        Box(
            modifier = Modifier.size(160.dp).align(Alignment.Center).clip(CircleShape)
                .border(1.dp, Color.White.copy(alpha = 0.06f), CircleShape)
        )

        // Album cover
        Box(
            modifier = Modifier.size(130.dp).align(Alignment.Center).clip(CircleShape)
                .border(3.dp, Color.White.copy(alpha = 0.2f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (coverUrl.isNotEmpty()) {
                AsyncImage(
                    model = coverUrl,
                    contentDescription = "专辑封面",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier.fillMaxSize()
                        .background(Brush.linearGradient(listOf(Primary, Primary.copy(alpha = 0.5f)))),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.icon_music),
                        contentDescription = "音乐",
                        modifier = Modifier.size(40.dp)
                    )
                }
            }
        }

        // Center hole
        Box(
            modifier = Modifier.size(10.dp).align(Alignment.Center).clip(CircleShape)
                .background(BgDark)
        )
    }
}

@Composable
private fun PlayerCtrlBtn(icon: Int, isActive: Boolean = false, onClick: () -> Unit) {
    Box(
        modifier = Modifier.size(36.dp).clip(CircleShape).clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = icon),
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(
                if (isActive) Primary else Color.White.copy(alpha = 0.5f)
            )
        )
    }
}

@Composable
private fun ExtraTag(text: String) {
    Box(
        modifier = Modifier.clip(RoundedCornerShape(10.dp))
            .background(Color.White.copy(alpha = 0.1f))
            .padding(horizontal = 10.dp, vertical = 3.dp)
    ) {
        Text(text, color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp)
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1A1A2E)
@Composable
private fun PlayerPagePreview() {
    SystemMusicTheme {
        Box(
            modifier = Modifier.fillMaxSize().background(Color(0xFF1A1A2E)),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier.size(160.dp).clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "专辑封面",
                        color = Color.White.copy(alpha = 0.3f),
                        fontSize = 13.sp
                    )
                }
                Spacer(Modifier.height(20.dp))
                Text(
                    "未选择曲目",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.W600
                )
                Text(
                    "请在真机运行体验完整播放功能",
                    color = Color.White.copy(alpha = 0.4f),
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 6.dp)
                )
                Spacer(Modifier.height(24.dp))
                Box(
                    modifier = Modifier.fillMaxWidth(0.6f).height(3.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color.White.copy(alpha = 0.2f))
                )
                Spacer(Modifier.height(24.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf("随机", "上一首", "▶", "下一首", "循环").forEach { label ->
                        Text(
                            label,
                            color = Color.White.copy(alpha = 0.3f),
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}
