package com.android.systemmusic.model

import androidx.compose.ui.graphics.Color
import com.android.systemmusic.R

enum class NavRoute(val label: String, val icon: Int) {
    Home("精选", R.drawable.icon_music),
    Player("播播客", R.drawable.icon_music),
    Mv("MV", R.drawable.icon_mv),
    Settings("设置", R.drawable.icon_setting),
    System("系统设置", R.drawable.icon_system),
    Profile("我喜欢的音乐", R.drawable.icon_like)
}

enum class SideNavSection { Browse, Library }

data class SideNavItem(
    val label: String,
    val icon: Int,
    val route: NavRoute? = null,
    val badge: String? = null,
    val section: SideNavSection
)

val sideNavItems = listOf(
    SideNavItem("精选", R.drawable.icon_music, NavRoute.Home, section = SideNavSection.Browse),
    SideNavItem("系统设置", R.drawable.icon_setting, NavRoute.System, section = SideNavSection.Browse),
    SideNavItem("MV", R.drawable.icon_mv, NavRoute.Mv, section = SideNavSection.Browse),
    SideNavItem("我喜欢的音乐", R.drawable.icon_like, NavRoute.Profile, section = SideNavSection.Library),
    SideNavItem("最近播放", R.drawable.icon_music, section = SideNavSection.Library),
    SideNavItem("下载管理", R.drawable.icon_music, badge = "3", section = SideNavSection.Library),
    SideNavItem("本地音乐", R.drawable.icon_music, section = SideNavSection.Library)
)

data class TrackData(
    val title: String,
    val artist: String,
    val duration: String,
    val color: Color,
    val albumCover: String = "",
    val isActive: Boolean = false
)

data class MvData(
    val icon: Int,
    val title: String,
    val artist: String,
    val director: String,
    val views: String,
    val duration: String,
    val color1: Color,
    val color2: Color
)

data class PlaylistInfo(
    val icon: Int,
    val name: String,
    val count: String,
    val plays: String,
    val color1: Color,
    val color2: Color
)

data class BannerItem(
    val tag: String,
    val title: String,
    val subtitle: String,
    val imageUrl: String = "",
    val color1: Color,
    val color2: Color,
    val color3: Color
)

val bannerItems = listOf(
    BannerItem("新歌首发", "MELO星龙\n2026全新专辑先行曲", "第二弹 — 全网独家首发",
        "http://yjy-teach-oss.oss-cn-beijing.aliyuncs.com/HeimaCloudMusic/banner1.png",
        Color(0xFF1A1A2E), Color(0xFFE94560), Color(0xFF0F3460)),
    BannerItem("热门MV", "三月\n尤长靖 2026演唱会", "演唱会回顾 — 限时免费",
        "http://yjy-teach-oss.oss-cn-beijing.aliyuncs.com/HeimaCloudMusic/banner2.png",
        Color(0xFF0D0D0D), Color(0xFF4A0E8F), Color(0xFF1A237E)),
    BannerItem("精选歌单", "深夜静谧\n独处时光精选", "50首入眠助眠神曲",
        "http://yjy-teach-oss.oss-cn-beijing.aliyuncs.com/HeimaCloudMusic/banner3.png",
        Color(0xFF1B4332), Color(0xFF2D6A4F), Color(0xFF52B788)),
    BannerItem("独家放送", "夏日清凉\n消暑必备歌单", "100首夏日专属歌曲",
        "http://yjy-teach-oss.oss-cn-beijing.aliyuncs.com/HeimaCloudMusic/banner4.png",
        Color(0xFF0F3460), Color(0xFF533483), Color(0xFFE94560)),
    BannerItem("音乐现场", "live现场\n沉浸式体验", "高清现场视频合集",
        "http://yjy-teach-oss.oss-cn-beijing.aliyuncs.com/HeimaCloudMusic/banner5.png",
        Color(0xFF2D3436), Color(0xFF636E72), Color(0xFF0D0D0D))
)

val officialPlaylists = listOf(
    PlaylistInfo(R.drawable.icon_music, "我们没开始 | 落寞心情", "186首", "186.6万", Color(0xFFF9CA24), Color(0xFFF0932B)),
    PlaylistInfo(R.drawable.icon_music, "落寞心情 | 夜晚的空气染上忧伤", "92首", "54.5万", Color(0xFF6C5CE7), Color(0xFFA29BFE)),
    PlaylistInfo(R.drawable.icon_music, "甜梦之旅 | 在氛围音中舒缓身心", "45首", "26.2万", Color(0xFFFD79A8), Color(0xFFE84393)),
    PlaylistInfo(R.drawable.icon_music, "明月思念夜 | 银色的月光坠满夜的思绪", "60首", "18.9万", Color(0xFF0F3460), Color(0xFF533483)),
    PlaylistInfo(R.drawable.icon_music, "夏日清爽 | 最治愈的夏天BGM", "72首", "12.3万", Color(0xFF00B894), Color(0xFF00CEC9))
)

val latestMusic = listOf(
    PlaylistInfo(R.drawable.icon_music, "爱江山更爱美人", "李丽芬", "4:02", Color(0xFFD63031), Color(0xFFFDCB6E)),
    PlaylistInfo(R.drawable.icon_music, "玻璃", "大籽", "3:30", Color(0xFF2D3436), Color(0xFF636E72)),
    PlaylistInfo(R.drawable.icon_music, "蓝色星球", "周深", "4:20", Color(0xFF0984E3), Color(0xFF74B9FF)),
    PlaylistInfo(R.drawable.icon_music, "晚风心里吹", "茄子蛋", "3:58", Color(0xFFE17055), Color(0xFFFAB1A0)),
    PlaylistInfo(R.drawable.icon_music, "紫罗兰的夏天", "蔡依林", "4:10", Color(0xFFA29BFE), Color(0xFF6C5CE7))
)

val sampleTracks = listOf(
    TrackData("爱江山更爱美人", "李丽芬", "4:02", Color(0xFFD63031)),
    TrackData("玻璃", "大籽", "3:30", Color(0xFF2D3436)),
    TrackData("三月", "尤长靖", "5:10", Color(0xFF4A0E8F)),
    TrackData("晚风心里吹", "茄子蛋", "3:58", Color(0xFFE17055)),
    TrackData("蓝色星球", "周深", "4:20", Color(0xFF0984E3)),
    TrackData("落寞心情", "陈奕迅", "4:38", Color(0xFF6C5CE7)),
    TrackData("甜梦之旅", "张惠妹", "3:52", Color(0xFFE84393)),
    TrackData("明月思念夜", "刘若英", "4:45", Color(0xFF533483))
)

val mvList = listOf(
    MvData(R.drawable.icon_mv, "三月 MV", "尤长靖", "林风", "328万次播放", "08:36", Color(0xFF1A1A2E), Color(0xFF4A0E8F)),
    MvData(R.drawable.icon_mv, "MELO星龙先行曲", "MELO星龙", "张望", "215万次播放", "04:12", Color(0xFFE94560), Color(0xFF0F3460)),
    MvData(R.drawable.icon_mv, "玻璃 MV", "大籽", "王小磊", "180万次播放", "03:48", Color(0xFF2D3436), Color(0xFF636E72)),
    MvData(R.drawable.icon_mv, "晚风心里吹", "茄子蛋", "陈思明", "142万次播放", "05:22", Color(0xFFE17055), Color(0xFFFAB1A0)),
    MvData(R.drawable.icon_mv, "爱你 MV", "王心凌", "韩岩", "698万次播放", "04:30", Color(0xFFFD79A8), Color(0xFFE84393)),
    MvData(R.drawable.icon_mv, "最近", "林俊杰", "李导", "256万次播放", "04:18", Color(0xFF0984E3), Color(0xFF74B9FF))
)
