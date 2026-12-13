package com.android.systemmusic.settings.ui.categories

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.android.systemmusic.settings.R
import com.android.systemmusic.settings.ui.components.SettingsRow
import com.android.systemmusic.settings.ui.components.SettingsSection
import com.android.systemmusic.settings.ui.components.SettingsSelect
import com.android.systemmusic.settings.ui.components.SettingsToggle
import com.android.systemmusic.settings.ui.theme.Primary
import com.android.systemmusic.settings.ui.theme.PrimaryLight
import com.android.systemmusic.settings.viewmodel.SettingsViewModel

@Composable
fun NetworkSettings(viewModel: SettingsViewModel) {
    val wifiOnlyPlay by viewModel.wifiOnlyPlay.collectAsState()
    val autoQuality by viewModel.autoQuality.collectAsState()
    val mobileWarning by viewModel.mobileWarning.collectAsState()
    val networkProxy by viewModel.networkProxy.collectAsState()
    val wifiStatus by viewModel.wifiStatus.collectAsState()
    val bluetoothEnabled by viewModel.systemBluetoothEnabled.collectAsState()

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SettingsSection(R.drawable.icon_network, "网络设置") {
            SettingsToggle("仅 WiFi 播放", "移动数据下禁止在线播放", wifiOnlyPlay) { viewModel.setWifiOnlyPlay(it) }
            SettingsToggle("自动切换音质", "根据网络状况自动调整", autoQuality) { viewModel.setAutoQuality(it) }
            SettingsToggle("移动网络提醒", "使用移动数据时提醒确认", mobileWarning) { viewModel.setMobileWarning(it) }
            SettingsSelect("网络代理", "自定义网络代理设置",
                listOf("不使用", "系统代理", "HTTP 代理"), networkProxy) { viewModel.setNetworkProxy(it) }

            // WiFi 状态
            SettingsRow("WiFi 状态", if (wifiStatus.isConnected) "已连接" else "未连接") {
                StatusBadge(
                    text = if (wifiStatus.isConnected) "已连接" else "未连接",
                    isActive = wifiStatus.isConnected
                )
            }
            if (wifiStatus.isConnected) {
                SettingsRow("WiFi 名称", null) {
                    Text(wifiStatus.ssid, color = Primary, fontSize = 12.sp)
                }
                SettingsRow("信号强度", null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val bars = wifiStatus.signalLevel + 1
                        repeat(4) { i ->
                            Box(
                                modifier = Modifier.width(4.dp)
                                    .padding(start = if (i > 0) 2.dp else 0.dp)
                                    .clip(RoundedCornerShape(1.dp))
                                    .background(if (i < bars) Primary else Primary.copy(alpha = 0.2f))
                            ) {
                                Text(" ", fontSize = (8 + i * 2).sp)
                            }
                        }
                        Spacer(Modifier.width(6.dp))
                        Text("${bars}/4", color = Primary, fontSize = 11.sp)
                    }
                }
                SettingsRow("IP 地址", null) {
                    Text(wifiStatus.ipAddress, color = Primary, fontSize = 12.sp)
                }
            }

            // 蓝牙
            SettingsRow("蓝牙", null) {
                StatusBadge(
                    text = if (bluetoothEnabled) "已开启" else "已关闭",
                    isActive = bluetoothEnabled
                )
            }
        }
    }
}

@Composable
private fun StatusBadge(text: String, isActive: Boolean) {
    Box(
        modifier = Modifier.clip(RoundedCornerShape(8.dp))
            .background(if (isActive) PrimaryLight else PrimaryLight.copy(alpha = 0.5f))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(text, color = if (isActive) Primary else Primary.copy(alpha = 0.5f), fontSize = 11.sp)
    }
}
