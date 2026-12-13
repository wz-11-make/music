package com.android.systemmusic.systemsettings.ui.categories

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.sp
import com.android.systemmusic.systemsettings.R
import com.android.systemmusic.systemsettings.ui.components.SystemSettingsRow
import com.android.systemmusic.systemsettings.ui.components.SystemSettingsSection
import com.android.systemmusic.systemsettings.ui.components.SystemSettingsSelect
import com.android.systemmusic.systemsettings.ui.components.SystemSettingsToggle
import com.android.systemmusic.systemsettings.ui.theme.Primary
import com.android.systemmusic.systemsettings.ui.theme.TextSecondary
import com.android.systemmusic.systemsettings.viewmodel.SystemSettingsViewModel

@Composable
fun DevicePairingSettings(viewModel: SystemSettingsViewModel) {
    val multiroomEnabled by viewModel.multiroomEnabled.collectAsState()
    val bluetoothSpeakerMode by viewModel.bluetoothSpeakerMode.collectAsState()
    val devicePairingMode by viewModel.devicePairingMode.collectAsState()
    val bluetoothEnabled by viewModel.systemBluetoothEnabled.collectAsState()

    SystemSettingsSection(R.drawable.icon_pairing, "设备配网") {
        SystemSettingsRow("蓝牙状态") {
            Text(
                if (bluetoothEnabled) "已开启 · 可被发现" else "已关闭",
                color = if (bluetoothEnabled) Primary else TextSecondary, fontSize = 12.sp
            )
        }
        SystemSettingsToggle("多房间音频", "与其他音箱同步播放音乐", multiroomEnabled) { viewModel.setMultiroomEnabled(it) }
        if (multiroomEnabled) {
            SystemSettingsRow("音箱群组") { Text("创建群组", color = Primary, fontSize = 12.sp) }
        }
        SystemSettingsToggle("蓝牙音箱模式", "作为蓝牙音箱接收外部音频", bluetoothSpeakerMode) { viewModel.setBluetoothSpeakerMode(it) }
        SystemSettingsSelect("设备可见性", "控制其他设备发现本设备",
            listOf("所有人可见", "仅已配对设备", "隐藏"), devicePairingMode
        ) { viewModel.setDevicePairingMode(it) }
        SystemSettingsRow("已配对设备") { Text("查看列表", color = Primary, fontSize = 12.sp) }
    }
}
