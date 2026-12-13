package com.android.systemmusic.systemsettings.ui.categories

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.android.systemmusic.systemsettings.R
import com.android.systemmusic.systemsettings.ui.components.SystemSettingsRow
import com.android.systemmusic.systemsettings.ui.components.SystemSettingsSection
import com.android.systemmusic.systemsettings.ui.components.SystemSettingsSelect
import com.android.systemmusic.systemsettings.ui.components.SystemSettingsToggle
import com.android.systemmusic.systemsettings.ui.theme.BgPage
import com.android.systemmusic.systemsettings.ui.theme.BorderDefault
import com.android.systemmusic.systemsettings.ui.theme.Primary
import com.android.systemmusic.systemsettings.ui.theme.TextMuted
import com.android.systemmusic.systemsettings.ui.theme.TextPrimary
import com.android.systemmusic.systemsettings.ui.theme.TextSecondary
import com.android.systemmusic.systemsettings.viewmodel.SystemSettingsViewModel

@Composable
fun NetworkConnectivitySettings(viewModel: SystemSettingsViewModel) {
    val wifiOnlyPlay by viewModel.wifiOnlyPlay.collectAsState()
    val autoQuality by viewModel.autoQuality.collectAsState()
    val mobileWarning by viewModel.mobileWarning.collectAsState()
    val networkProxy by viewModel.networkProxy.collectAsState()
    val wifiStatus by viewModel.wifiStatus.collectAsState()
    val bluetoothEnabled by viewModel.systemBluetoothEnabled.collectAsState()

    LaunchedEffect(Unit) { viewModel.refreshSystemState() }

    SystemSettingsSection(R.drawable.icon_network, "网络连接") {
        // WiFi status display
        SystemSettingsRow(
            if (wifiStatus.isConnected) "已连接 WiFi" else "WiFi 未连接",
            desc = if (wifiStatus.isConnected) wifiStatus.ssid else "点击设置连接"
        ) {
            if (wifiStatus.isConnected) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    for (i in 1..wifiStatus.maxSignalLevel) {
                        Box(
                            modifier = Modifier
                                .width(2.5.dp).height((8 + i * 4).dp)
                                .clip(RoundedCornerShape(1.dp))
                                .background(if (i <= wifiStatus.signalLevel) Primary else BorderDefault)
                        )
                        Spacer(Modifier.width(2.dp))
                    }
                }
            } else {
                Text("配置", color = Primary, fontSize = 12.sp)
            }
        }
        if (wifiStatus.isConnected) {
            SystemSettingsRow("IP 地址") { Text(wifiStatus.ipAddress, color = TextSecondary, fontSize = 12.sp) }
            SystemSettingsRow("蓝牙状态") {
                Text(
                    if (bluetoothEnabled) "已开启" else "已关闭",
                    color = if (bluetoothEnabled) Primary else TextMuted, fontSize = 12.sp
                )
            }
        }

        SystemSettingsToggle("仅 WiFi 下播放", "仅在 WiFi 连接时播放音频", wifiOnlyPlay) { viewModel.setWifiOnlyPlay(it) }
        SystemSettingsToggle("自动切换音质", "根据网速自动调整音质", autoQuality) { viewModel.setAutoQuality(it) }
        SystemSettingsToggle("移动网络提醒", "使用移动网络播放时提醒", mobileWarning) { viewModel.setMobileWarning(it) }
        SystemSettingsSelect("网络代理", "设置网络代理类型",
            listOf("无代理", "HTTP 代理", "SOCKS 代理"), networkProxy
        ) { viewModel.setNetworkProxy(it) }
    }
}
