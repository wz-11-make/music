package com.android.systemmusic.ui.viewmodel

import androidx.lifecycle.viewModelScope
import com.android.systemmusic.base.data.Resource
import com.android.systemmusic.base.ui.BaseViewModel
import com.android.systemmusic.data.repository.RecommendRepository
import com.android.systemmusic.network.model.RecommendResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * 首页推荐 ViewModel
 */
class RecommendViewModel(
    private val repository: RecommendRepository = RecommendRepository.getInstance()
) : BaseViewModel() {

    private val _recommendData = MutableStateFlow<Resource<RecommendResponse>>(Resource.Loading)
    val recommendData: StateFlow<Resource<RecommendResponse>> = _recommendData.asStateFlow()

    /**
     * 加载首页推荐数据
     */
    fun loadRecommend() {
        viewModelScope.launch {
            _recommendData.value = Resource.Loading
            val result = safeCall { repository.getHomeRecommend() }
            _recommendData.value = result
        }
    }

    /**
     * 刷新推荐数据
     */
    fun refreshRecommend() {
        viewModelScope.launch {
            val result = safeCall(showLoading = false) { repository.getHomeRecommend() }
            _recommendData.value = result
        }
    }
}
