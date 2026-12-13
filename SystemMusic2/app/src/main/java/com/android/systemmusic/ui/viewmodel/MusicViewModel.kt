package com.android.systemmusic.ui.viewmodel

import androidx.lifecycle.viewModelScope
import com.android.systemmusic.base.data.Resource
import com.android.systemmusic.base.ui.BaseViewModel
import com.android.systemmusic.data.repository.MusicRepository
import com.android.systemmusic.network.TrackDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * 音乐 ViewModel
 *
 * 管理音乐相关的 UI 状态，协调 Repository 数据获取。
 * 使用 StateFlow 向 Compose UI 暴露状态。
 */
class MusicViewModel(
    private val repository: MusicRepository = MusicRepository.getInstance()
) : BaseViewModel() {

    // ==================== 推荐曲目 ====================

    private val _recommendTracks = MutableStateFlow<Resource<List<TrackDto>>>(Resource.Loading)
    val recommendTracks: StateFlow<Resource<List<TrackDto>>> = _recommendTracks.asStateFlow()

    private val _recommendPage = MutableStateFlow(1)
    val recommendPage: StateFlow<Int> = _recommendPage.asStateFlow()

    /**
     * 加载推荐曲目
     */
    fun loadRecommendTracks(page: Int = 1) {
        viewModelScope.launch {
            _recommendTracks.value = Resource.Loading
            _recommendTracks.value = safeCall { repository.getRecommendTracks(page) }
            _recommendPage.value = page
        }
    }

    /**
     * 加载更多推荐曲目
     */
    fun loadMoreRecommendTracks() {
        val nextPage = _recommendPage.value + 1
        viewModelScope.launch {
            when (val result = safeCall { repository.getRecommendTracks(nextPage) }) {
                is Resource.Success -> {
                    val current = _recommendTracks.value.getOrNull().orEmpty()
                    _recommendTracks.value = Resource.Success(current + result.data)
                    _recommendPage.value = nextPage
                }
                is Resource.Error -> {
                    _recommendTracks.value = result
                }
                is Resource.Loading -> {}
            }
        }
    }

    // ==================== 曲目详情 ====================

    private val _trackDetail = MutableStateFlow<Resource<TrackDto>?>(null)
    val trackDetail: StateFlow<Resource<TrackDto>?> = _trackDetail.asStateFlow()

    /**
     * 加载曲目详情
     */
    fun loadTrackDetail(trackId: String) {
        viewModelScope.launch {
            _trackDetail.value = Resource.Loading
            _trackDetail.value = safeCall { repository.getTrackDetail(trackId) }
        }
    }

    /**
     * 清除曲目详情
     */
    fun clearTrackDetail() {
        _trackDetail.value = null
    }

    // ==================== 搜索 ====================

    private val _searchResults = MutableStateFlow<Resource<List<TrackDto>>>(Resource.Success(emptyList()))
    val searchResults: StateFlow<Resource<List<TrackDto>>> = _searchResults.asStateFlow()

    private val _searchKeyword = MutableStateFlow("")
    val searchKeyword: StateFlow<String> = _searchKeyword.asStateFlow()

    /**
     * 搜索曲目
     */
    fun searchTracks(keyword: String) {
        _searchKeyword.value = keyword
        if (keyword.isBlank()) {
            _searchResults.value = Resource.Success(emptyList())
            return
        }
        viewModelScope.launch {
            _searchResults.value = Resource.Loading
            _searchResults.value = safeCall { repository.searchTracks(keyword) }
        }
    }

    /**
     * 清除搜索
     */
    fun clearSearch() {
        _searchKeyword.value = ""
        _searchResults.value = Resource.Success(emptyList())
    }
}
