package com.android.systemmusic.player

import android.content.Context
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * 音频播放管理器（单例）
 *
 * 封装 ExoPlayer，对外暴露统一的播放状态和控制接口。
 * 使用 StateFlow 驱动 Compose UI 更新。
 *
 * 使用方式：
 *   val manager = AudioPlayerManager.getInstance(context)
 *   manager.setPlaylist(tracks, 0)
 *   manager.playPause()
 */
class AudioPlayerManager private constructor(context: Context) {

    // ---------- ExoPlayer 实例 ----------

    private val player: ExoPlayer = ExoPlayer.Builder(context)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                .setUsage(C.USAGE_MEDIA)
                .build(),
            true
        )
        .build()

    // ---------- 播放列表 ----------

    private var _playlist: List<PlayerTrack> = emptyList()
    /** 当前播放列表（只读） */
    val playlist: List<PlayerTrack> get() = _playlist

    private var _currentIndex: Int = -1

    // ---------- 状态流 ----------

    private val _isPlaying = MutableStateFlow(false)
    /** 是否正在播放 */
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _currentTrack = MutableStateFlow<PlayerTrack?>(null)
    /** 当前播放的曲目 */
    val currentTrack: StateFlow<PlayerTrack?> = _currentTrack.asStateFlow()

    private val _currentTrackIndex = MutableStateFlow(-1)
    /** 当前曲目在播放列表中的索引 */
    val currentTrackIndex: StateFlow<Int> = _currentTrackIndex.asStateFlow()

    private val _progress = MutableStateFlow(0f)
    /** 播放进度 0.0 ~ 1.0 */
    val progress: StateFlow<Float> = _progress.asStateFlow()

    private val _currentPosition = MutableStateFlow(0L)
    /** 当前播放位置（毫秒） */
    val currentPosition: StateFlow<Long> = _currentPosition.asStateFlow()

    private val _duration = MutableStateFlow(0L)
    /** 当前曲目总时长（毫秒） */
    val duration: StateFlow<Long> = _duration.asStateFlow()

    private val _isShuffle = MutableStateFlow(false)
    /** 是否随机播放 */
    val isShuffle: StateFlow<Boolean> = _isShuffle.asStateFlow()

    private val _repeatMode = MutableStateFlow(RepeatMode.NONE)
    /** 当前重复模式 */
    val repeatMode: StateFlow<RepeatMode> = _repeatMode.asStateFlow()

    // ---------- 进度轮询协程 ----------

    private var progressJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    private fun startProgressPolling() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive) {
                updateProgress()
                delay(300)
            }
        }
    }

    private fun stopProgressPolling() {
        progressJob?.cancel()
        progressJob = null
    }

    private fun updateProgress() {
        val dur = player.duration
        val pos = player.currentPosition
        _currentPosition.value = pos
        _duration.value = dur
        if (dur > 0) {
            _progress.value = pos.toFloat() / dur.toFloat()
        }
    }

    // ---------- Player.Listener ----------

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _isPlaying.value = isPlaying
            if (isPlaying) {
                startProgressPolling()
            } else {
                stopProgressPolling()
            }
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            val index = player.currentMediaItemIndex
            if (index in _playlist.indices && index != _currentIndex) {
                _currentIndex = index
                _currentTrackIndex.value = index
                _currentTrack.value = _playlist[index]
            }
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            if (playbackState == Player.STATE_ENDED) {
                handleTrackEnded()
            }
        }
    }

    init {
        player.addListener(playerListener)
    }

    // ---------- 播放控制 ----------

    /**
     * 设置播放列表并开始播放指定位置的曲目
     * @param tracks 曲目列表
     * @param startIndex 起始播放索引
     */
    fun setPlaylist(tracks: List<PlayerTrack>, startIndex: Int = 0, autoPlay: Boolean = false) {
        _playlist = tracks
        _currentIndex = startIndex.coerceIn(0, (tracks.size - 1).coerceAtLeast(0))
        _currentTrackIndex.value = _currentIndex
        _currentTrack.value = _playlist.getOrNull(_currentIndex)

        player.stop()
        player.clearMediaItems()

        val mediaItems = tracks.map { track ->
            MediaItem.Builder()
                .setMediaId(track.id)
                .setUri(track.audioUrl)
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(track.title)
                        .setArtist(track.artist)
                        .setArtworkUri(
                            if (track.coverUrl.isNotEmpty())
                                android.net.Uri.parse(track.coverUrl) else null
                        )
                        .build()
                )
                .build()
        }
        player.setMediaItems(mediaItems, _currentIndex, C.TIME_UNSET)
        player.prepare()
        if (autoPlay) player.play()
    }

    /** 播放 / 暂停切换 */
    fun playPause() {
        if (player.isPlaying) player.pause() else player.play()
    }

    /** 开始播放 */
    fun play() {
        if (!player.isPlaying) player.play()
    }

    /** 暂停播放 */
    fun pause() {
        if (player.isPlaying) player.pause()
    }

    /** 下一首 */
    fun skipNext() {
        val size = _playlist.size
        if (size == 0) return
        player.seekToNextMediaItem()
    }

    /** 上一首 */
    fun skipPrev() {
        val size = _playlist.size
        if (size == 0) return
        if (player.currentPosition > 3000) {
            player.seekTo(0)
        } else {
            player.seekToPreviousMediaItem()
        }
    }

    /** 跳转到指定位置 */
    fun seekTo(positionMs: Long) {
        player.seekTo(positionMs.coerceIn(0, player.duration))
    }

    /** 根据进度比例跳转 */
    fun seekToFraction(fraction: Float) {
        val dur = player.duration
        if (dur > 0) {
            seekTo((fraction * dur).toLong())
        }
    }

    /** 切换随机播放 */
    fun toggleShuffle() {
        val newShuffle = !_isShuffle.value
        _isShuffle.value = newShuffle
        player.shuffleModeEnabled = newShuffle
    }

    /** 循环切换重复模式 */
    fun cycleRepeatMode() {
        val newMode = RepeatMode.cycle(_repeatMode.value.code)
        _repeatMode.value = newMode
        player.repeatMode = when (newMode) {
            RepeatMode.NONE -> Player.REPEAT_MODE_OFF
            RepeatMode.ALL -> Player.REPEAT_MODE_ALL
            RepeatMode.ONE -> Player.REPEAT_MODE_ONE
        }
    }

    /** 选择播放列表中指定索引的曲目 */
    fun selectTrack(index: Int) {
        if (index in _playlist.indices && index != _currentIndex) {
            player.seekToDefaultPosition(index)
            player.play()
        }
    }

    /** 处理曲目播放结束 */
    private fun handleTrackEnded() {
        when (_repeatMode.value) {
            RepeatMode.ONE -> {
                player.seekTo(0)
                player.play()
            }
            RepeatMode.ALL -> {
                // ExoPlayer 的 REPEAT_MODE_ALL 已自动处理
            }
            RepeatMode.NONE -> {
                if (_currentIndex >= _playlist.size - 1) {
                    pause()
                    player.seekTo(0)
                }
            }
        }
    }

    /** 释放播放器资源 */
    fun release() {
        stopProgressPolling()
        scope.cancel()
        player.removeListener(playerListener)
        player.release()
    }

    // ---------- 单例 ----------

    companion object {
        @Volatile
        private var INSTANCE: AudioPlayerManager? = null

        /**
         * 获取全局唯一实例
         * @param context Application Context，仅首次调用时需要
         */
        fun getInstance(context: Context): AudioPlayerManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: AudioPlayerManager(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}
