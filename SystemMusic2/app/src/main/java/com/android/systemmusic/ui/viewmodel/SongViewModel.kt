package com.android.systemmusic.ui.viewmodel

import androidx.lifecycle.viewModelScope
import com.android.systemmusic.base.data.Resource
import com.android.systemmusic.base.ui.BaseViewModel
import com.android.systemmusic.data.repository.SongRepository
import com.android.systemmusic.network.model.SongItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * 歌曲列表 ViewModel
 */
class SongViewModel(
    private val repository: SongRepository = SongRepository.getInstance()
) : BaseViewModel() {

    private val _songList = MutableStateFlow<Resource<List<SongItem>>>(Resource.Loading)
    val songList: StateFlow<Resource<List<SongItem>>> = _songList.asStateFlow()

    /**
     * 加载歌曲列表
     */
    fun loadSongs() {
        viewModelScope.launch {
            _songList.value = Resource.Loading
            val result = safeCall { repository.getSongList() }
            _songList.value = result
        }
    }

    /**
     * 刷新歌曲列表
     */
    fun refreshSongs() {
        viewModelScope.launch {
            val result = safeCall(showLoading = false) { repository.getSongList() }
            _songList.value = result
        }
    }
}
