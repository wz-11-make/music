package com.android.systemmusic.base.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.android.systemmusic.base.data.Resource
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel 基类
 *
 * 封装通用的 ViewModel 操作：
 * - 加载状态管理
 * - 错误处理
 * - 一次性事件（Toast、导航等）
 * - 安全协程调用
 */
abstract class BaseViewModel : ViewModel() {

    // ==================== 加载状态 ====================

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    protected fun setLoading(loading: Boolean) {
        _isLoading.value = loading
    }

    // ==================== 错误处理 ====================

    private val _error = MutableSharedFlow<String>()
    val error: SharedFlow<String> = _error.asSharedFlow()

    protected fun showError(message: String) {
        viewModelScope.launch {
            _error.emit(message)
        }
    }

    // ==================== 一次性事件 ====================

    private val _toastEvent = MutableSharedFlow<String>()
    val toastEvent: SharedFlow<String> = _toastEvent.asSharedFlow()

    protected fun showToast(message: String) {
        viewModelScope.launch {
            _toastEvent.emit(message)
        }
    }

    // ==================== 安全调用 ====================

    /**
     * 安全执行挂起函数
     *
     * 自动管理加载状态，捕获异常并发送错误事件。
     *
     * @param T 返回数据类型
     * @param showLoading 是否显示加载状态
     * @param errorHandler 自定义错误处理
     * @param block 要执行的挂起函数
     * @return Resource<T> 结果
     */
    protected suspend fun <T> safeCall(
        showLoading: Boolean = true,
        errorHandler: ((String) -> Unit)? = null,
        block: suspend () -> Resource<T>
    ): Resource<T> {
        if (showLoading) setLoading(true)
        return try {
            val result = block()
            if (result is Resource.Error) {
                errorHandler?.invoke(result.message) ?: showError(result.message)
            }
            result
        } catch (e: Exception) {
            val message = e.message ?: "未知错误"
            errorHandler?.invoke(message) ?: showError(message)
            Resource.Error(message)
        } finally {
            if (showLoading) setLoading(false)
        }
    }

    /**
     * 安全执行挂起函数（无返回值）
     */
    protected suspend fun safeCallVoid(
        showLoading: Boolean = true,
        errorHandler: ((String) -> Unit)? = null,
        block: suspend () -> Unit
    ) {
        if (showLoading) setLoading(true)
        try {
            block()
        } catch (e: Exception) {
            val message = e.message ?: "未知错误"
            errorHandler?.invoke(message) ?: showError(message)
        } finally {
            if (showLoading) setLoading(false)
        }
    }
}
