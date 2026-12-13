package com.android.systemmusic.base.ui

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable

/**
 * Activity 基类
 *
 * 封装通用的 Activity 操作：
 * - Edge-to-edge 显示
 * - Compose Content 设置
 * - Toast 显示
 * - 生命周期日志
 */
abstract class BaseActivity : ComponentActivity() {

    /**
     * 设置 Compose 内容
     *
     * 子类只需提供 Composable 函数，无需重复调用 setContent。
     */
    protected abstract fun content(): @Composable () -> Unit

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            content()()
        }
        onInitData()
    }

    /**
     * 初始化数据
     *
     * 在 onCreate 之后调用，子类可在此进行数据加载等操作。
     */
    protected open fun onInitData() {}

    // ==================== Toast ====================

    protected fun showToast(message: String, duration: Int = Toast.LENGTH_SHORT) {
        Toast.makeText(this, message, duration).show()
    }

    protected fun showToast(resId: Int, duration: Int = Toast.LENGTH_SHORT) {
        Toast.makeText(this, resId, duration).show()
    }

    // ==================== 系统栏 ====================

    /**
     * 获取状态栏高度
     */
    protected fun getStatusBarHeight(): Int {
        val resourceId = resources.getIdentifier("status_bar_height", "dimen", "android")
        return if (resourceId > 0) resources.getDimensionPixelSize(resourceId) else 0
    }

    /**
     * 获取导航栏高度
     */
    protected fun getNavigationBarHeight(): Int {
        val resourceId = resources.getIdentifier("navigation_bar_height", "dimen", "android")
        return if (resourceId > 0) resources.getDimensionPixelSize(resourceId) else 0
    }
}
