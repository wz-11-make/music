package com.android.systemmusic.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.android.systemmusic.data.Resource
import com.android.systemmusic.ui.theme.Primary
import com.android.systemmusic.ui.theme.TextMuted

/**
 * 通用资源状态处理组件
 *
 * 根据 [Resource] 的状态自动显示加载中、错误或成功内容。
 *
 * @param T 数据类型
 * @param resource 当前资源状态
 * @param onLoading 加载中状态的 UI（可选，默认显示转圈）
 * @param onError 错误状态的 UI（可选，默认显示错误信息）
 * @param onSuccess 成功状态的 UI
 */
@Composable
fun <T> ResourceStateHandler(
    resource: Resource<T>,
    modifier: Modifier = Modifier,
    onLoading: (@Composable () -> Unit)? = null,
    onError: (@Composable (String) -> Unit)? = null,
    onSuccess: @Composable (T) -> Unit
) {
    when {
        resource.isLoading -> {
            if (onLoading != null) {
                onLoading()
            } else {
                Box(
                    modifier = modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(36.dp),
                        color = Primary,
                        strokeWidth = 3.dp
                    )
                }
            }
        }
        resource.isError -> {
            if (onError != null) {
                onError(resource.errorMessage ?: "未知错误")
            } else {
                Box(
                    modifier = modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "加载失败",
                            color = Color(0xFF999999),
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
        else -> {
            val data = resource.getOrNull()
            if (data != null) {
                onSuccess(data)
            }
        }
    }
}

/**
 * 空数据提示组件
 */
@Composable
fun EmptyState(
    message: String = "暂无数据",
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message,
            color = TextMuted,
            fontSize = 14.sp
        )
    }
}
