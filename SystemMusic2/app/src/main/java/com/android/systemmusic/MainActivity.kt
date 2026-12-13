package com.android.systemmusic

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.android.systemmusic.base.data.Resource
import com.android.systemmusic.base.ui.BaseActivity
import com.android.systemmusic.model.NavRoute
import com.android.systemmusic.model.toPlayerTrack
import com.android.systemmusic.player.AudioPlayerManager
import com.android.systemmusic.ui.components.LoginOverlay
import com.android.systemmusic.ui.components.NowPlayingBar
import com.android.systemmusic.ui.components.SideNavigation
import com.android.systemmusic.ui.components.TopBar
import com.android.systemmusic.ui.screens.HomePage
import com.android.systemmusic.ui.screens.MvPage
import com.android.systemmusic.ui.screens.PersonalPage
import com.android.systemmusic.ui.screens.PlayerPage
import com.android.systemmusic.settings.data.SettingsPreferences
import com.android.systemmusic.settings.util.SystemSettingsHelper
import com.android.systemmusic.settings.viewmodel.SettingsViewModel
import com.android.systemmusic.settings.ui.SettingsPage as SettingsPageNew
import com.android.systemmusic.systemsettings.data.SystemSettingsPreferences
import com.android.systemmusic.systemsettings.util.SystemSettingsHelperExt
import com.android.systemmusic.systemsettings.viewmodel.SystemSettingsViewModel
import com.android.systemmusic.systemsettings.ui.SystemSettingsPage
import com.android.systemmusic.ui.theme.SystemMusicTheme
import com.android.systemmusic.ui.viewmodel.SongViewModel

class MainActivity : BaseActivity() {
    override fun content(): @Composable () -> Unit = {
        SystemMusicTheme {
            HarmoniaApp()
        }
    }
}

@Composable
fun HarmoniaApp() {
    var currentRoute by remember { mutableStateOf(NavRoute.Home) }
    var showLogin by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val audioPlayer = remember { AudioPlayerManager.getInstance(context) }
    val settingsPreferences = remember { SettingsPreferences.getInstance(context) }
    val systemHelper = remember { SystemSettingsHelper.getInstance(context) }
    val settingsViewModel = remember {
        SettingsViewModel(settingsPreferences).also { it.initSystemHelper(systemHelper) }
    }
    val systemSettingsPreferences = remember { SystemSettingsPreferences.getInstance(context) }
    val systemHelperExt = remember { SystemSettingsHelperExt.getInstance(context) }
    val systemSettingsViewModel = remember {
        SystemSettingsViewModel(systemSettingsPreferences).also { it.initSystemHelper(systemHelperExt) }
    }

    // 权限申请
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { settingsViewModel.refreshSystemState() }

    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED) {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
        // 启动语音命令接收服务，注册 ISystemController 到 ServiceManager
        val intent = Intent(context, com.android.systemmusic.voice.VoiceCommandReceiverService::class.java)
        context.startService(intent)
    }

    // 加载歌曲列表
    val songViewModel: SongViewModel = viewModel()
    val songListState by songViewModel.songList.collectAsState()

    LaunchedEffect(Unit) {
        songViewModel.loadSongs()
    }

    // 当歌曲加载成功后，自动设为播放列表（不自动播放）
    LaunchedEffect(songListState) {
        if (songListState is Resource.Success && audioPlayer.playlist.isEmpty()) {
            val songs = (songListState as Resource.Success).data
            if (songs.isNotEmpty()) {
                audioPlayer.setPlaylist(
                    songs.map { it.toPlayerTrack() },
                    startIndex = 0,
                    autoPlay = false
                )
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopBar(
            searchQuery = "",
            onSearchChange = {},
            isLoggedIn = false,
            username = "",
            onLoginClick = { showLogin = true },
            onSettingsClick = { currentRoute = NavRoute.Settings },
            onHomeClick = { currentRoute = NavRoute.Home }
        )

        Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
            SideNavigation(
                currentRoute = currentRoute,
                onRouteSelected = { currentRoute = it }
            )

            Box(
                modifier = Modifier.weight(1f).fillMaxHeight()
            ) {
                AnimatedContent(
                    targetState = currentRoute,
                    transitionSpec = {
                        (fadeIn(tween(180))).togetherWith(fadeOut(tween(120)))
                    },
                    label = "pageTransition"
                ) { route ->
                    when (route) {
                        NavRoute.Home -> HomePage(
                            onNavigateToPlayer = { currentRoute = NavRoute.Player },
                            onNavigateToMv = { currentRoute = NavRoute.Mv }
                        )
                        NavRoute.Player -> PlayerPage(audioPlayer = audioPlayer)
                        NavRoute.Mv -> MvPage()
                        NavRoute.Settings -> SettingsPageNew(settingsViewModel)
                        NavRoute.System -> SystemSettingsPage(systemSettingsViewModel)
                        NavRoute.Profile -> PersonalPage(
                            songViewModel = songViewModel,
                            onPlaySong = { song ->
                                audioPlayer.setPlaylist(
                                    listOf(song.toPlayerTrack()),
                                    startIndex = 0
                                )
                            }
                        )
                    }
                }
            }
        }

        NowPlayingBar(
            audioPlayer = audioPlayer,
            onNavigatePlayer = { currentRoute = NavRoute.Player }
        )
    }

    AnimatedVisibility(
        visible = showLogin,
        enter = fadeIn(tween(250)),
        exit = fadeOut(tween(200))
    ) {
        LoginOverlay(
            onLogin = { showLogin = false },
            onDismiss = { showLogin = false }
        )
    }
}

@Preview(
    name = "平板横屏",
    showBackground = true,
    backgroundColor = 0xFFF5F5F5,
    device = "spec:width=1280dp,height=800dp,dpi=240"
)
@Composable
private fun HarmoniaAppPreview() {
    SystemMusicTheme {
        HarmoniaAppPreviewContent()
    }
}

@Composable
private fun HarmoniaAppPreviewContent() {
    var currentRoute by remember { mutableStateOf(NavRoute.Home) }
    var showLogin by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        TopBar(
            searchQuery = "",
            onSearchChange = {},
            isLoggedIn = false,
            username = "预览用户",
            onLoginClick = { showLogin = true },
            onSettingsClick = { currentRoute = NavRoute.Settings },
            onHomeClick = { currentRoute = NavRoute.Home }
        )

        Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
            SideNavigation(
                currentRoute = currentRoute,
                onRouteSelected = { currentRoute = it }
            )

            Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                AnimatedContent(
                    targetState = currentRoute,
                    transitionSpec = {
                        (fadeIn(tween(180))).togetherWith(fadeOut(tween(120)))
                    },
                    label = "previewPageTransition"
                ) { route ->
                    when (route) {
                        NavRoute.Home -> HomePage(
                            onNavigateToPlayer = { currentRoute = NavRoute.Player },
                            onNavigateToMv = { currentRoute = NavRoute.Mv }
                        )
                        NavRoute.Player -> Box(
                            modifier = Modifier.fillMaxSize().background(Color(0xFF1A1A2E)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "播放器页\n需真机运行体验",
                                color = Color.White.copy(alpha = 0.6f),
                                fontSize = 16.sp
                            )
                        }
                        NavRoute.Mv -> MvPage()
                        NavRoute.Settings -> Box(
                            modifier = Modifier.fillMaxSize().background(Color(0xFFF5F5F5)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "设置页\n需真机运行体验",
                                color = Color.Gray,
                                fontSize = 16.sp
                            )
                        }
                        NavRoute.System -> Box(
                            modifier = Modifier.fillMaxSize().background(Color(0xFFF5F5F5)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "系统设置页\n需真机运行体验",
                                color = Color.Gray,
                                fontSize = 16.sp
                            )
                        }
                        NavRoute.Profile -> PersonalPage()
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .background(Color.White)
                .border(1.dp, Color(0xFFE0E0E0)),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            Box(
                modifier = Modifier.size(44.dp).padding(start = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("♪", fontSize = 20.sp, color = Color(0xFF4A4A8A))
            }
            Column(modifier = Modifier.weight(1f).padding(start = 8.dp)) {
                Text(
                    "预览示例曲目",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.DarkGray
                )
                Text(
                    "完整功能请真机体验",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
        }

        AnimatedVisibility(
            visible = showLogin,
            enter = fadeIn(tween(250)),
            exit = fadeOut(tween(200))
        ) {
            LoginOverlay(
                onLogin = { showLogin = false },
                onDismiss = { showLogin = false }
            )
        }
    }
}
