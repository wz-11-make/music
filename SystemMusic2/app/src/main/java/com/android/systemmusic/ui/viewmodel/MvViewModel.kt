package com.android.systemmusic.ui.viewmodel

import androidx.lifecycle.viewModelScope
import com.android.systemmusic.base.data.Resource
import com.android.systemmusic.base.ui.BaseViewModel
import com.android.systemmusic.data.repository.MvRepository
import com.android.systemmusic.network.model.MvItemDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * MV ViewModel
 *
 * 管理 MV 相关的 UI 状态，协调 Repository 数据获取。
 */
class MvViewModel(
    private val repository: MvRepository = MvRepository.getInstance()
) : BaseViewModel() {

    // ==================== 推荐 MV ====================

    private val _recommendMvs = MutableStateFlow<Resource<List<MvItemDto>>>(Resource.Loading)
    val recommendMvs: StateFlow<Resource<List<MvItemDto>>> = _recommendMvs.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _currentPage = MutableStateFlow(1)
    val currentPage: StateFlow<Int> = _currentPage.asStateFlow()

    private val _hasMore = MutableStateFlow(true)
    val hasMore: StateFlow<Boolean> = _hasMore.asStateFlow()

    /**
     * 加载推荐 MV
     */
    fun loadRecommendMvs(page: Int = 1) {
        viewModelScope.launch {
            _recommendMvs.value = Resource.Loading
            val result = safeCall { repository.getRecommendMvs(page) }
            _recommendMvs.value = result
            _currentPage.value = page
            if (result is Resource.Success) {
                _hasMore.value = result.data.isNotEmpty()
            }
        }
    }

    /**
     * 加载更多推荐 MV
     */
    fun loadMoreRecommendMvs() {
        val nextPage = _currentPage.value + 1
        viewModelScope.launch {
            when (val result = safeCall { repository.getRecommendMvs(nextPage) }) {
                is Resource.Success -> {
                    val current = _recommendMvs.value.getOrNull().orEmpty()
                    _recommendMvs.value = Resource.Success(current + result.data)
                    _currentPage.value = nextPage
                    _hasMore.value = result.data.isNotEmpty()
                }
                is Resource.Error -> {
                    _recommendMvs.value = result
                }
                is Resource.Loading -> {}
            }
        }
    }

    /**
     * 刷新推荐 MV（下拉刷新）
     */
    fun refreshRecommendMvs() {
        viewModelScope.launch {
            _isRefreshing.value = true
            val result = safeCall(showLoading = false) { repository.getRecommendMvs(1) }
            _recommendMvs.value = result
            _currentPage.value = 1
            if (result is Resource.Success) {
                _hasMore.value = result.data.isNotEmpty()
            }
            _isRefreshing.value = false
        }
    }
}
