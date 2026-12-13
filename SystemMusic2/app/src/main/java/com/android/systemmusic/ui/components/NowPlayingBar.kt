package com.android.systemmusic.ui.components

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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.android.systemmusic.R
import com.android.systemmusic.player.AudioPlayerManager
import com.android.systemmusic.ui.theme.BgWhite
import com.android.systemmusic.ui.theme.BorderDefault
import com.android.systemmusic.ui.theme.Primary
import com.android.systemmusic.ui.theme.SystemMusicTheme
import com.android.systemmusic.ui.theme.TextMuted
import com.android.systemmusic.ui.theme.TextPrimary
import com.android.systemmusic.util.toMmSs

@Composable
fun NowPlayingBar(
    audioPlayer: AudioPlayerManager,
    onNavigatePlayer: () -> Unit
) {
    var volume by remember { mutableFloatStateOf(0.7f) }

    val currentTrack by audioPlayer.currentTrack.collectAsState()
    val isPlaying by audioPlayer.isPlaying.collectAsState()
    val isShuffle by audioPlayer.isShuffle.collectAsState()
    val repeatMode by audioPlayer.repeatMode.collectAsState()
    val progress by audioPlayer.progress.collectAsState()
    val currentPosition by audioPlayer.currentPosition.collectAsState()
    val duration by audioPlayer.duration.collectAsState()

    val displayTitle = currentTrack?.title ?: "未在播放"
    val displayArtist = currentTrack?.artist ?: ""
    val coverUrl = currentTrack?.coverUrl ?: ""

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .background(BgWhite)
            .border(1.dp, BorderDefault)
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Now playing info — album cover background with gradient fade to right
        Box(
            modifier = Modifier.width(220.dp).fillMaxHeight()
        ) {
            // Album cover stretched as background
            if (coverUrl.isNotEmpty()) {
                AsyncImage(
                    model = coverUrl,
                    contentDescription = null,
                    modifier = Modifier.matchParentSize(),
                    contentScale = ContentScale.Crop
                )
            }
            // Gradient: cover fades to white from middle to right edge
            Box(
                modifier = Modifier.matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Transparent,
                                BgWhite.copy(alpha = 0.7f),
                                BgWhite
                            ),
                            startX = 0f,
                            endX = Float.POSITIVE_INFINITY
                        )
                    )
            )

            // Content on top
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier.size(44.dp).clip(RoundedCornerShape(6.dp))
                        .background(Color.Transparent)
                        .clickable(onClick = onNavigatePlayer)
                ) {
                    if (coverUrl.isNotEmpty()) {
                        AsyncImage(
                            model = coverUrl,
                            contentDescription = displayTitle,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(displayTitle, color = TextPrimary, fontSize = 13.sp,
                        fontWeight = FontWeight.W500, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(displayArtist, color = TextMuted, fontSize = 11.sp)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    BarIconBtn(R.drawable.icon_like, onClick = {})
                    BarIconBtn(R.drawable.icon_songlist, onClick = {})
                }
            }
        }

        // Center controls
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                BarIconBtn(R.drawable.icon_randomplay, active = isShuffle, onClick = audioPlayer::toggleShuffle)
                BarIconBtn(R.drawable.icon_lastsong, onClick = audioPlayer::skipPrev)
                Image(
                    painter = painterResource(id = if (isPlaying) R.drawable.icon_stop else R.drawable.icon_play),
                    contentDescription = if (isPlaying) "暂停" else "播放",
                    modifier = Modifier.size(28.dp).clickable(onClick = audioPlayer::playPause)
                )
                BarIconBtn(R.drawable.icon_nextsong, onClick = audioPlayer::skipNext)
                BarIconBtn(
                    if (repeatMode.code == 2) R.drawable.icon_singleloop else R.drawable.icon_listplay,
                    active = repeatMode.code > 0,
                    onClick = audioPlayer::cycleRepeatMode
                )
            }
            // Draggable progress bar
            var progressBarSize by remember { mutableStateOf(IntSize.Zero) }
            var isDragging by remember { mutableStateOf(false) }
            var dragProgress by remember { mutableFloatStateOf(0f) }
            val displayProgress = if (isDragging) dragProgress else progress
            val density = LocalDensity.current

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 40.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(currentPosition.toMmSs(), color = TextMuted, fontSize = 10.sp)
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier.weight(1f).height(20.dp)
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
                            .background(BorderDefault)
                    )
                    Box(
                        modifier = Modifier.fillMaxWidth(displayProgress).height(3.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(Primary)
                    )
                    if (isDragging) {
                        Box(
                            modifier = Modifier
                                .offset(x = with(density) { (progressBarSize.width * displayProgress).toDp() - 5.dp })
                                .size(10.dp).clip(CircleShape).background(Primary)
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                Text(duration.toMmSs(), color = TextMuted, fontSize = 10.sp)
            }
        }

        Spacer(Modifier.width(12.dp))

        // Right actions
        Row(
            modifier = Modifier.width(200.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("词", color = TextMuted, fontSize = 11.sp,
                    modifier = Modifier.clip(RoundedCornerShape(4.dp)).clickable { }.padding(horizontal = 4.dp, vertical = 2.dp))
                Text("收", color = TextMuted, fontSize = 11.sp,
                    modifier = Modifier.clip(RoundedCornerShape(4.dp)).clickable { }.padding(horizontal = 4.dp, vertical = 2.dp))
                Image(
                    painter = painterResource(id = R.drawable.icon_music),
                    contentDescription = "音量",
                    modifier = Modifier.size(14.dp)
                )
                Box(
                    modifier = Modifier.width(64.dp).height(12.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .clickable { volume = if (volume > 0.8f) 0.3f else volume + 0.2f },
                    contentAlignment = Alignment.CenterStart
                ) {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(3.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(BorderDefault)
                    )
                    Box(
                        modifier = Modifier.fillMaxWidth(volume).height(3.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(TextMuted)
                    )
                }
                Image(
                    painter = painterResource(id = R.drawable.icon_songlist),
                    contentDescription = "播放列表",
                    modifier = Modifier.size(16.dp).clickable { }
                )
            }
        }
    }
}

@Composable
private fun BarIconBtn(icon: Int, active: Boolean = false, onClick: () -> Unit = {}) {
    Image(
        painter = painterResource(id = icon),
        contentDescription = null,
        modifier = Modifier
            .size(15.dp)
            .clip(RoundedCornerShape(4.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 2.dp, vertical = 2.dp),
        colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(
            if (active) Primary else TextMuted
        )
    )
}

@Preview(showBackground = true, backgroundColor = 0xFFF5F5F5, widthDp = 960)
@Composable
private fun NowPlayingBarPreview() {
    SystemMusicTheme {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .background(BgWhite)
                .border(1.dp, BorderDefault)
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.width(220.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier.size(44.dp).clip(RoundedCornerShape(6.dp))
                        .background(BorderDefault),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "专辑",
                        color = TextMuted,
                        fontSize = 10.sp
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "示例曲目名称",
                        color = TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.W500,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "歌手名称",
                        color = TextMuted,
                        fontSize = 11.sp
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf("随机", "上一首", "▶", "下一首", "循环").forEach { label ->
                        Text(
                            label,
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 40.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("00:00", color = TextMuted, fontSize = 10.sp)
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier.weight(1f).height(3.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(BorderDefault)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("03:45", color = TextMuted, fontSize = 10.sp)
                }
            }

            Spacer(Modifier.width(12.dp))
            Text(
                "请在真机体验完整功能",
                color = TextMuted,
                fontSize = 11.sp
            )
        }
    }
}
