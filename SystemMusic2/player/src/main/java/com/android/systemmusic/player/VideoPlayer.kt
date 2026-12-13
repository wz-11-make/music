package com.android.systemmusic.player

import android.view.ViewGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

/**
 * 视频播放器 Composable 组件
 *
 * @param videoUrl 视频文件的完整 URL
 * @param isPlaying 外部控制的播放/暂停状态
 * @param seekTrigger 递增以触发 seek，配合 seekTargetFraction 使用
 * @param seekTargetFraction 目标进度比例 0.0~1.0
 * @param onPlayingChanged isPlaying 状态变化回调
 * @param onProgressUpdate 进度更新回调（progress, positionMs, durationMs）
 * @param modifier Compose Modifier
 */
@Composable
fun VideoPlayer(
    videoUrl: String,
    isPlaying: Boolean,
    seekTrigger: Long = 0,
    seekTargetFraction: Float = 0f,
    onPlayingChanged: (Boolean) -> Unit = {},
    onProgressUpdate: (progress: Float, positionMs: Long, durationMs: Long) -> Unit = { _, _, _ -> },
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val player = remember {
        ExoPlayer.Builder(context).build().apply {
            playWhenReady = false
            repeatMode = Player.REPEAT_MODE_ALL
        }
    }

    LaunchedEffect(videoUrl) {
        val mediaItem = MediaItem.fromUri(videoUrl)
        player.setMediaItem(mediaItem)
        player.prepare()
    }

    LaunchedEffect(isPlaying) {
        player.playWhenReady = isPlaying
    }

    // Seek support
    LaunchedEffect(seekTrigger) {
        if (seekTrigger > 0) {
            val dur = player.duration
            if (dur > 0) {
                player.seekTo((seekTargetFraction * dur).toLong())
            }
        }
    }

    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                onPlayingChanged(playing)
            }
        }
        player.addListener(listener)
        onDispose { player.removeListener(listener) }
    }

    LaunchedEffect(player) {
        while (true) {
            val dur = player.duration
            val pos = player.currentPosition
            val progress = if (dur > 0) pos.toFloat() / dur.toFloat() else 0f
            onProgressUpdate(progress, pos, dur)
            kotlinx.coroutines.delay(300)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            player.stop()
            player.release()
        }
    }

    AndroidView(
        factory = { ctx ->
            PlayerView(ctx).apply {
                this.player = player
                useController = false
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            }
        },
        modifier = modifier
    )
}
