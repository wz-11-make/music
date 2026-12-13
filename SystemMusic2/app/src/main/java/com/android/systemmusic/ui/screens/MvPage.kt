package com.android.systemmusic.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.android.systemmusic.R
import com.android.systemmusic.base.data.Resource
import com.android.systemmusic.network.model.MvItemDto
import com.android.systemmusic.player.VideoPlayer
import com.android.systemmusic.ui.theme.BgMvDark
import com.android.systemmusic.ui.theme.BgMvPanel
import com.android.systemmusic.ui.theme.Primary
import com.android.systemmusic.ui.theme.SystemMusicTheme
import com.android.systemmusic.ui.theme.TextInverse
import com.android.systemmusic.ui.viewmodel.MvViewModel
import com.android.systemmusic.util.toMmSs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MvPage(
    viewModel: MvViewModel = viewModel()
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedMvIndex by remember { mutableIntStateOf(0) }

    // Player state
    var isPlaying by remember { mutableStateOf(false) }
    var videoProgress by remember { mutableFloatStateOf(0f) }
    var videoPosition by remember { mutableLongStateOf(0L) }
    var videoDuration by remember { mutableLongStateOf(0L) }
    var videoSeekTrigger by remember { mutableLongStateOf(0L) }
    var videoSeekTarget by remember { mutableFloatStateOf(0f) }

    val recommendMvs by viewModel.recommendMvs.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadRecommendMvs()
    }

    val mvList = (recommendMvs as? Resource.Success)?.data ?: emptyList()
    val selectedMv = mvList.getOrNull(selectedMvIndex)

    fun switchMv(index: Int) {
        if (index == selectedMvIndex) return
        selectedMvIndex = index
        isPlaying = false
        videoProgress = 0f
        videoPosition = 0L
        videoDuration = 0L
        videoSeekTrigger = 0L
        videoSeekTarget = 0f
    }

    fun navigateMv(delta: Int) {
        if (mvList.isEmpty()) return
        switchMv((selectedMvIndex + delta + mvList.size) % mvList.size)
    }

    Row(modifier = Modifier.fillMaxSize().background(BgMvDark)) {
        // Left: video player area
        Column(
            modifier = Modifier.weight(1f).fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                if (selectedMv != null && selectedMv.videoFile.isNotEmpty()) {
                    // Video player
                    VideoPlayer(
                        videoUrl = selectedMv.videoFile,
                        isPlaying = isPlaying,
                        seekTrigger = videoSeekTrigger,
                        seekTargetFraction = videoSeekTarget,
                        onPlayingChanged = { playing -> isPlaying = playing },
                        onProgressUpdate = { progress, pos, dur ->
                            videoProgress = progress
                            videoPosition = pos
                            videoDuration = dur
                        },
                        modifier = Modifier.fillMaxSize()
                    )

                    // Play overlay when paused
                    if (!isPlaying) {
                        Box(
                            modifier = Modifier.fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.35f))
                                .clickable(
                                    indication = null,
                                    interactionSource = remember { MutableInteractionSource() }
                                ) { isPlaying = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.icon_play),
                                contentDescription = "播放",
                                modifier = Modifier.size(56.dp)
                            )
                        }
                    }

                    // Tap to pause when playing
                    if (isPlaying) {
                        Box(
                            modifier = Modifier.fillMaxSize()
                                .clickable(
                                    indication = null,
                                    interactionSource = remember { MutableInteractionSource() }
                                ) { isPlaying = false }
                        )
                    }
                } else if (selectedMv != null) {
                    // Cover image fallback when no video URL
                    Box(
                        modifier = Modifier.fillMaxSize()
                            .background(Brush.linearGradient(listOf(Color(0xFF0D0D0D), BgMvDark, Color(0xFF4A0E8F), Color(0xFFE94560))))
                    )
                    AsyncImage(
                        model = selectedMv.image,
                        contentDescription = selectedMv.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier.fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.3f))
                            .clickable { isPlaying = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.icon_play),
                            contentDescription = "播放",
                            modifier = Modifier.size(56.dp)
                        )
                    }
                } else {
                    // No MV selected
                    Box(
                        modifier = Modifier.fillMaxSize()
                            .background(Brush.linearGradient(listOf(Color(0xFF0D0D0D), BgMvDark, Color(0xFF4A0E8F), Color(0xFFE94560)))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("选择一个MV开始播放", color = Color.White.copy(alpha = 0.3f), fontSize = 14.sp)
                    }
                }
            }

            // Bottom control bar
            MvControlBar(
                isPlaying = isPlaying,
                progress = videoProgress,
                position = videoPosition,
                duration = videoDuration,
                title = selectedMv?.title ?: "",
                author = selectedMv?.author ?: "",
                onTogglePlay = { isPlaying = !isPlaying },
                onPrevious = { navigateMv(-1) },
                onNext = { navigateMv(+1) },
                onSeek = { fraction ->
                    videoSeekTarget = fraction
                    videoSeekTrigger++
                }
            )
        }

        // Right sidebar — MV list
        Column(
            modifier = Modifier.width(240.dp).fillMaxHeight().background(BgMvPanel)
        ) {
            Row(modifier = Modifier.fillMaxWidth().border(0.5.dp, Color.White.copy(alpha = 0.08f))) {
                listOf("推荐MV", "评论 128").forEachIndexed { i, tab ->
                    Column(
                        modifier = Modifier.weight(1f).clickable { selectedTab = i }.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(tab, color = if (i == selectedTab) TextInverse else Color.White.copy(alpha = 0.4f),
                            fontSize = 12.sp)
                        if (i == selectedTab) {
                            Spacer(Modifier.height(10.dp))
                            Box(modifier = Modifier.fillMaxWidth().height(2.dp).background(Primary))
                        }
                    }
                }
            }

            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = { viewModel.refreshRecommendMvs() },
                modifier = Modifier.fillMaxSize()
            ) {
                when (val state = recommendMvs) {
                    is Resource.Loading -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = Primary, strokeWidth = 2.dp, modifier = Modifier.size(32.dp))
                        }
                    }
                    is Resource.Error -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("加载失败: ${state.message}", color = Color.White.copy(alpha = 0.5f), fontSize = 13.sp)
                        }
                    }
                    is Resource.Success -> {
                        if (mvList.isEmpty()) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text("暂无推荐MV", color = Color.White.copy(alpha = 0.5f), fontSize = 13.sp)
                            }
                        } else {
                            LazyColumn(modifier = Modifier.fillMaxSize()) {
                                itemsIndexed(mvList) { index, mv ->
                                    MvListItem(
                                        mv = mv,
                                        isSelected = index == selectedMvIndex,
                                        onClick = { switchMv(index) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MvControlBar(
    isPlaying: Boolean,
    progress: Float,
    position: Long,
    duration: Long,
    title: String,
    author: String,
    onTogglePlay: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSeek: (Float) -> Unit
) {
    var progressBarSize by remember { mutableStateOf(IntSize.Zero) }
    var isDragging by remember { mutableStateOf(false) }
    var dragProgress by remember { mutableFloatStateOf(0f) }
    val displayProgress = if (isDragging) dragProgress else progress
    val density = LocalDensity.current

    Column(
        modifier = Modifier.fillMaxWidth().background(BgMvPanel)
    ) {
        // Title bar
        Row(
            modifier = Modifier.fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = TextInverse, fontSize = 13.sp,
                    fontWeight = FontWeight.W500, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(author, color = Color.White.copy(alpha = 0.4f), fontSize = 11.sp)
            }
        }

        // Controls row
        Row(
            modifier = Modifier.fillMaxWidth().height(48.dp)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MvCtrlBtn(
                icon = if (isPlaying) R.drawable.icon_stop else R.drawable.icon_play,
                highlight = true,
                onClick = onTogglePlay
            )
            MvCtrlBtn(R.drawable.icon_lastsong, onClick = onPrevious)
            MvCtrlBtn(R.drawable.icon_nextsong, onClick = onNext)
            Text("${position.toMmSs()} / ${duration.toMmSs()}",
                color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)

            // Progress bar
            Box(
                modifier = Modifier.weight(1f).height(24.dp)
                    .onSizeChanged { progressBarSize = it }
                    .pointerInput(Unit) {
                        detectTapGestures { offset ->
                            val fraction = (offset.x / progressBarSize.width).coerceIn(0f, 1f)
                            dragProgress = fraction
                            onSeek(fraction)
                        }
                    }
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = { isDragging = true; dragProgress = progress },
                            onDragEnd = {
                                isDragging = false
                                onSeek(dragProgress)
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
                        .background(Color.White.copy(alpha = 0.12f))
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
            Spacer(Modifier.width(4.dp))
        }
    }
}

@Composable
private fun MvCtrlBtn(icon: Int, highlight: Boolean = false, onClick: () -> Unit = {}) {
    Box(
        modifier = Modifier.size(32.dp)
            .clip(RoundedCornerShape(4.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = icon),
            contentDescription = null,
            modifier = Modifier.size(if (highlight) 24.dp else 18.dp)
        )
    }
}

@Composable
private fun MvListItem(mv: MvItemDto, isSelected: Boolean, onClick: () -> Unit) {
    val bgColor = if (isSelected) Color.White.copy(alpha = 0.08f) else Color.Transparent

    Row(
        modifier = Modifier.fillMaxWidth()
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(72.dp, 44.dp).clip(RoundedCornerShape(4.dp))
        ) {
            AsyncImage(
                model = mv.image,
                contentDescription = mv.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier.align(Alignment.BottomEnd)
                    .padding(4.dp).clip(RoundedCornerShape(3.dp))
                    .background(Color.Black.copy(alpha = 0.7f))
                    .padding(horizontal = 4.dp, vertical = 1.dp)
            ) {
                Text(mv.duration, color = TextInverse, fontSize = 9.sp)
            }
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(mv.title, color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(mv.author, color = Color.White.copy(alpha = 0.4f), fontSize = 11.sp,
                modifier = Modifier.padding(top = 4.dp))
            Text("▶ ${mv.views}", color = Color.White.copy(alpha = 0.3f), fontSize = 10.sp,
                modifier = Modifier.padding(top = 3.dp))
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0A0A)
@Composable
private fun MvPagePreview() {
    SystemMusicTheme {
        MvPage()
    }
}
