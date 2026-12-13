package com.android.systemmusic.systemsettings.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.android.systemmusic.systemsettings.R
import com.android.systemmusic.systemsettings.data.SystemSettingsCategory
import com.android.systemmusic.systemsettings.ui.categories.AboutDeviceSettings
import com.android.systemmusic.systemsettings.ui.categories.AlarmTimerSettings
import com.android.systemmusic.systemsettings.ui.categories.DateTimeSettings
import com.android.systemmusic.systemsettings.ui.categories.DeveloperOptionsSettings
import com.android.systemmusic.systemsettings.ui.categories.DeviceInfoSettings
import com.android.systemmusic.systemsettings.ui.categories.DevicePairingSettings
import com.android.systemmusic.systemsettings.ui.categories.DisplaySettings
import com.android.systemmusic.systemsettings.ui.categories.FactoryResetSettings
import com.android.systemmusic.systemsettings.ui.categories.LanguageInputSettings
import com.android.systemmusic.systemsettings.ui.categories.NetworkConnectivitySettings
import com.android.systemmusic.systemsettings.ui.categories.PowerManagementSettings
import com.android.systemmusic.systemsettings.ui.categories.ScreenSaverSettings
import com.android.systemmusic.systemsettings.ui.categories.SoundAudioSettings
import com.android.systemmusic.systemsettings.ui.categories.StorageSettings
import com.android.systemmusic.systemsettings.ui.categories.SystemUpdateSettings
import com.android.systemmusic.systemsettings.ui.categories.VoiceAssistantSettings
import com.android.systemmusic.systemsettings.ui.theme.BgPage
import com.android.systemmusic.systemsettings.ui.theme.BgWhite
import com.android.systemmusic.systemsettings.ui.theme.BorderDefault
import com.android.systemmusic.systemsettings.ui.theme.Primary
import com.android.systemmusic.systemsettings.ui.theme.PrimaryLight
import com.android.systemmusic.systemsettings.ui.theme.TextSecondary
import com.android.systemmusic.systemsettings.viewmodel.SystemSettingsViewModel

@Composable
fun SystemSettingsPage(viewModel: SystemSettingsViewModel) {
    var selectedCat by remember { mutableIntStateOf(0) }
    val developerMode by viewModel.developerMode.collectAsState()

    val categories = SystemSettingsCategory.entries.filter {
        it != SystemSettingsCategory.Developer || developerMode
    }

    Row(modifier = Modifier.fillMaxSize().background(BgPage)) {
        // Left nav
        Column(
            modifier = Modifier.width(180.dp).fillMaxHeight()
                .background(BgWhite).border(1.dp, BorderDefault)
                .verticalScroll(rememberScrollState())
                .padding(vertical = 16.dp)
        ) {
            categories.forEachIndexed { index, cat ->
                val isActive = index == selectedCat
                Row(
                    modifier = Modifier.fillMaxWidth()
                        .then(if (isActive) Modifier.background(PrimaryLight) else Modifier)
                        .clickable { selectedCat = index }
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isActive) {
                        Box(
                            modifier = Modifier.width(3.dp).height(18.dp)
                                .background(Primary, RoundedCornerShape(topEnd = 2.dp, bottomEnd = 2.dp))
                        )
                    }
                    Spacer(Modifier.width(7.dp))
                    Image(
                        painter = painterResource(id = getIconRes(cat)),
                        contentDescription = cat.label,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(cat.label,
                        color = if (isActive) Primary else TextSecondary,
                        fontSize = 13.sp,
                        fontWeight = if (isActive) FontWeight.W500 else FontWeight.W400)
                }
            }
        }

        // Right content
        Column(
            modifier = Modifier.weight(1f).fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            val cat = categories.getOrNull(selectedCat) ?: categories.first()
            when (cat) {
                SystemSettingsCategory.DeviceInfo -> DeviceInfoSettings(viewModel)
                SystemSettingsCategory.Network -> NetworkConnectivitySettings(viewModel)
                SystemSettingsCategory.Display -> DisplaySettings(viewModel)
                SystemSettingsCategory.Sound -> SoundAudioSettings(viewModel)
                SystemSettingsCategory.Power -> PowerManagementSettings(viewModel)
                SystemSettingsCategory.Storage -> StorageSettings(viewModel)
                SystemSettingsCategory.DateTime -> DateTimeSettings(viewModel)
                SystemSettingsCategory.Language -> LanguageInputSettings(viewModel)
                SystemSettingsCategory.VoiceAssistant -> VoiceAssistantSettings(viewModel)
                SystemSettingsCategory.DevicePairing -> DevicePairingSettings(viewModel)
                SystemSettingsCategory.AlarmTimer -> AlarmTimerSettings(viewModel)
                SystemSettingsCategory.ScreenSaver -> ScreenSaverSettings(viewModel)
                SystemSettingsCategory.SystemUpdate -> SystemUpdateSettings(viewModel)
                SystemSettingsCategory.FactoryReset -> FactoryResetSettings(viewModel)
                SystemSettingsCategory.Developer -> DeveloperOptionsSettings(viewModel)
                SystemSettingsCategory.About -> AboutDeviceSettings(viewModel)
            }
        }
    }
}

private fun getIconRes(category: SystemSettingsCategory): Int = when (category) {
    SystemSettingsCategory.DeviceInfo -> R.drawable.icon_system
    SystemSettingsCategory.Network -> R.drawable.icon_network
    SystemSettingsCategory.Display -> R.drawable.icon_display
    SystemSettingsCategory.Sound -> R.drawable.icon_sound
    SystemSettingsCategory.Power -> R.drawable.icon_power
    SystemSettingsCategory.Storage -> R.drawable.icon_storage
    SystemSettingsCategory.DateTime -> R.drawable.icon_datetime
    SystemSettingsCategory.Language -> R.drawable.icon_language
    SystemSettingsCategory.VoiceAssistant -> R.drawable.icon_voice
    SystemSettingsCategory.DevicePairing -> R.drawable.icon_pairing
    SystemSettingsCategory.AlarmTimer -> R.drawable.icon_alarm
    SystemSettingsCategory.ScreenSaver -> R.drawable.icon_screensaver
    SystemSettingsCategory.SystemUpdate -> R.drawable.icon_update
    SystemSettingsCategory.FactoryReset -> R.drawable.icon_reset
    SystemSettingsCategory.Developer -> R.drawable.icon_dev
    SystemSettingsCategory.About -> R.drawable.icon_about
}
