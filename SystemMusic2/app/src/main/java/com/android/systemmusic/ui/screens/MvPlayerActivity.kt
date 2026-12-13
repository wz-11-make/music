package com.android.systemmusic.ui.screens

import android.content.Intent
import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.android.systemmusic.R
import com.android.systemmusic.base.ui.BaseActivity
import com.android.systemmusic.network.model.MvItemDto
import com.android.systemmusic.player.VideoPlayer
import com.android.systemmusic.ui.theme.BgMvDark
import com.android.systemmusic.ui.theme.BgMvPanel
import com.android.systemmusic.ui.theme.Primary
import com.android.systemmusic.ui.theme.TextInverse
import com.android.systemmusic.util.toMmSs

class MvPlayerActivity : BaseActivity() {

    override fun content(): @Composable () -> Unit = {
        val mvList = remember {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent.getSerializableExtra(KEY_MV_LIST, Array<MvItemDto>::class.java)?.toList()
            } else {
                @Suppress("DEPRECATION")
                intent.getSerializableExtra(KEY_MV_LIST) as? List<MvItemDto>
            } ?: emptyList()
        }
        val startIndex = intent.getIntExtra(KEY_MV_INDEX, 0)

        MvPlayerScreen(
            mvList = mvList,
            startIndex = startIndex,
            onBack = { finish() }
        )
    }

    companion object {
        const val KEY_MV_LIST = "mv_list"
        const val KEY_MV_INDEX = "mv_index"

        fun createIntent(parent: android.content.Context, mvList: List<MvItemDto>, index: Int): Intent {
            return Intent(parent, MvPlayerActivity::class.java).apply {
                putExtra(KEY_MV_LIST, ArrayList(mvList))
                putExtra(KEY_MV_INDEX, index)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
    }
}

@Composable
private fun MvPlayerScreen(
    mvList: List<MvItemDto>,
    startIndex: Int,
    onBack: () -> Unit
) {
    var selectedMvIndex by remember { mutableIntStateOf(startIndex) }
    var isPlaying by remember { mutableStateOf(false) }

    var videoProgress by remember { mutableFloatStateOf(0f) }
    var videoPosition by remember { mutableLongStateOf(0L) }
    var videoDuration by remember { mutableLongStateOf(0L) }
    var videoSeekTrigger by remember { mutableLongStateOf(0L) }
    var videoSeekTarget by remember { mutableFloatStateOf(0f) }

    val selectedMv = mvList.getOrNull(selectedMvIndex)

    fun navigateMv(delta: Int) {
        if (mvList.isEmpty()) return
        val newIndex = (selectedMvIndex + delta + mvList.size) % mvList.size
        selectedMvIndex = newIndex
        isPlaying = false
        videoProgress = 0f
        videoPosition = 0L
        videoDuration = 0L
        videoSeekTrigger = 0L
        videoSeekTarget = 0f
    }

    Box(modifier = Modifier.fillMaxSize().background(BgMvDark)) {
        // Video area
        Box(modifier = Modifier.fillMaxSize().padding(bottom = 56.dp)) {
            if (selectedMv != null && selectedMv.videoFile.isNotEmpty()) {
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
                            modifier = Modifier.size(64.dp)
                        )
                    }
                }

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
                        modifier = Modifier.size(64.dp)
                    )
                }
            }

            // Top bar with back button & title
            Row(
                modifier = Modifier.fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.6f), Color.Transparent)))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("← 返回", color = TextInverse, fontSize = 13.sp,
                    modifier = Modifier.clickable(onClick = onBack).padding(4.dp))
                Spacer(Modifier.width(16.dp))
                Text(selectedMv?.title ?: "", color = TextInverse, fontSize = 14.sp,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f))
                Text(selectedMv?.author ?: "", color = Color.White.copy(alpha = 0.5f), fontSize = 11.sp)
            }
        }

        // Bottom control bar
        var mvProgressBarSize by remember { mutableStateOf(IntSize.Zero) }
        var mvIsDragging by remember { mutableStateOf(false) }
        var mvDragProgress by remember { mutableFloatStateOf(0f) }
        val mvDisplayProgress = if (mvIsDragging) mvDragProgress else videoProgress
        val mvDensity = LocalDensity.current

        Row(
            modifier = Modifier.fillMaxWidth().height(56.dp).align(Alignment.BottomCenter)
                .background(BgMvPanel),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MvPlayerCtrlBtn(
                icon = if (isPlaying) R.drawable.icon_stop else R.drawable.icon_play,
                highlight = true
            ) { isPlaying = !isPlaying }
            MvPlayerCtrlBtn(R.drawable.icon_lastsong) { navigateMv(-1) }
            MvPlayerCtrlBtn(R.drawable.icon_nextsong) { navigateMv(+1) }
            Text("${videoPosition.toMmSs()} / ${videoDuration.toMmSs()}",
                color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)

            Box(
                modifier = Modifier.weight(1f).height(24.dp)
                    .onSizeChanged { mvProgressBarSize = it }
                    .pointerInput(Unit) {
                        detectTapGestures { offset ->
                            val fraction = (offset.x / mvProgressBarSize.width).coerceIn(0f, 1f)
                            mvDragProgress = fraction
                            videoSeekTarget = fraction
                            videoSeekTrigger++
                        }
                    }
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = { mvIsDragging = true; mvDragProgress = videoProgress },
                            onDragEnd = {
                                mvIsDragging = false
                                videoSeekTarget = mvDragProgress
                                videoSeekTrigger++
                            },
                            onDragCancel = { mvIsDragging = false },
                            onDrag = { change, _ ->
                                change.consume()
                                mvDragProgress = (change.position.x / mvProgressBarSize.width).coerceIn(0f, 1f)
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
                    modifier = Modifier.fillMaxWidth(mvDisplayProgress).height(3.dp)
                        .clip(RoundedCornerShape(2.dp)).background(Primary)
                )
                if (mvIsDragging) {
                    Box(
                        modifier = Modifier
                            .offset(x = with(mvDensity) { (mvProgressBarSize.width * mvDisplayProgress).toDp() - 6.dp })
                            .size(12.dp).clip(CircleShape).background(Primary)
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
        }
    }
}

@Composable
private fun MvPlayerCtrlBtn(icon: Int, highlight: Boolean = false, onClick: () -> Unit = {}) {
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
