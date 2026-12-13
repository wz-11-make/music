package com.android.systemmusic.settings.ui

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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.android.systemmusic.settings.R
import com.android.systemmusic.settings.data.SettingsCategory
import com.android.systemmusic.settings.ui.categories.AboutSettings
import com.android.systemmusic.settings.ui.categories.AppearanceSettings
import com.android.systemmusic.settings.ui.categories.DeveloperSettings
import com.android.systemmusic.settings.ui.categories.DisplaySettings
import com.android.systemmusic.settings.ui.categories.DownloadSettings
import com.android.systemmusic.settings.ui.categories.NetworkSettings
import com.android.systemmusic.settings.ui.categories.NotificationSettings
import com.android.systemmusic.settings.ui.categories.PlaybackSettings
import com.android.systemmusic.settings.ui.categories.PrivacySettings
import com.android.systemmusic.settings.ui.categories.SoundSettings
import com.android.systemmusic.settings.ui.categories.StorageSettings
import com.android.systemmusic.settings.ui.categories.SystemSettings
import com.android.systemmusic.settings.ui.categories.UpdateSettings
import com.android.systemmusic.settings.ui.theme.BgPage
import com.android.systemmusic.settings.ui.theme.BgWhite
import com.android.systemmusic.settings.ui.theme.BorderDefault
import com.android.systemmusic.settings.ui.theme.Primary
import com.android.systemmusic.settings.ui.theme.PrimaryLight
import com.android.systemmusic.settings.ui.theme.TextSecondary
import com.android.systemmusic.settings.viewmodel.SettingsViewModel

@Composable
fun SettingsPage(viewModel: SettingsViewModel) {
    var selectedCat by remember { mutableIntStateOf(0) }
    val developerMode by viewModel.developerMode.collectAsState()

    val categories = SettingsCategory.entries.filter {
        it != SettingsCategory.Developer || developerMode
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
                SettingsCategory.Playback -> PlaybackSettings(viewModel)
                SettingsCategory.Download -> DownloadSettings(viewModel)
                SettingsCategory.Network -> NetworkSettings(viewModel)
                SettingsCategory.Appearance -> AppearanceSettings(viewModel)
                SettingsCategory.Notification -> NotificationSettings(viewModel)
                SettingsCategory.Privacy -> PrivacySettings(viewModel)
                SettingsCategory.About -> AboutSettings(viewModel)
                SettingsCategory.System -> SystemSettings(viewModel)
                SettingsCategory.Display -> DisplaySettings(viewModel)
                SettingsCategory.Sound -> SoundSettings(viewModel)
                SettingsCategory.Storage -> StorageSettings(viewModel)
                SettingsCategory.Update -> UpdateSettings(viewModel)
                SettingsCategory.Developer -> DeveloperSettings(viewModel)
            }
        }
    }
}

private fun getIconRes(category: SettingsCategory): Int = when (category) {
    SettingsCategory.Playback -> R.drawable.icon_music
    SettingsCategory.Download -> R.drawable.icon_download
    SettingsCategory.Network -> R.drawable.icon_network
    SettingsCategory.Appearance -> R.drawable.icon_theme
    SettingsCategory.Notification -> R.drawable.icon_notification
    SettingsCategory.Privacy -> R.drawable.icon_privacy
    SettingsCategory.About -> R.drawable.icon_about
    SettingsCategory.System -> R.drawable.icon_system
    SettingsCategory.Display -> R.drawable.icon_display
    SettingsCategory.Sound -> R.drawable.icon_sound
    SettingsCategory.Storage -> R.drawable.icon_storage
    SettingsCategory.Update -> R.drawable.icon_update
    SettingsCategory.Developer -> R.drawable.icon_dev
}
