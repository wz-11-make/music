package com.android.systemmusic.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.android.systemmusic.model.NavRoute
import com.android.systemmusic.model.SideNavItem
import com.android.systemmusic.model.sideNavItems
import com.android.systemmusic.ui.theme.BgSidebar
import com.android.systemmusic.ui.theme.BgWhite
import com.android.systemmusic.ui.theme.BorderDefault
import com.android.systemmusic.ui.theme.Primary
import com.android.systemmusic.ui.theme.PrimaryLight
import com.android.systemmusic.ui.theme.SystemMusicTheme
import com.android.systemmusic.ui.theme.TextMuted
import com.android.systemmusic.ui.theme.TextPrimary
import com.android.systemmusic.ui.theme.TextSecondary

@Composable
fun SideNavigation(
    currentRoute: NavRoute,
    onRouteSelected: (NavRoute) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .width(200.dp)
            .fillMaxHeight()
            .background(BgSidebar)
            .border(1.dp, BorderDefault)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(vertical = 12.dp)
        ) {
            // Browse section
            Text(
                "浏览", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.W500,
                letterSpacing = 0.5.sp,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
            sideNavItems.take(3).forEach { item ->
                val isActive = item.route == currentRoute
                NavItemRow(
                    label = item.label,
                    icon = item.icon,
                    isActive = isActive,
                    badge = item.badge,
                    onClick = { item.route?.let(onRouteSelected) }
                )
            }

            Spacer(Modifier.height(4.dp))
            HorizontalDivider(color = BorderDefault, thickness = 1.dp)
            Spacer(Modifier.height(4.dp))

            // Library section
            sideNavItems.drop(3).forEach { item ->
                val isActive = item.route == currentRoute
                NavItemRow(
                    label = item.label,
                    icon = item.icon,
                    isActive = isActive,
                    badge = item.badge,
                    onClick = { item.route?.let(onRouteSelected) }
                )
            }

            Spacer(Modifier.height(4.dp))
            HorizontalDivider(color = BorderDefault, thickness = 1.dp)

            // Create playlist
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("创建的歌单 0", color = TextMuted, fontSize = 12.sp)
                Text("＋", color = TextMuted, fontSize = 16.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .padding(horizontal = 4.dp))
            }
        }
    }
}

@Composable
private fun NavItemRow(
    label: String,
    icon: Int,
    isActive: Boolean,
    badge: String? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isActive) Modifier.background(PrimaryLight) else Modifier.background(Color.Transparent)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isActive) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(18.dp)
                    .background(Primary, RoundedCornerShape(topEnd = 2.dp, bottomEnd = 2.dp))
            )
            Spacer(Modifier.width(10.dp))
        } else {
            Spacer(Modifier.width(13.dp))
        }

        Image(
            painter = painterResource(id = icon),
            contentDescription = label,
            modifier = Modifier.size(15.dp)
        )
        Spacer(Modifier.width(9.dp))
        Text(
            label,
            color = if (isActive) Primary else TextSecondary,
            fontSize = 13.sp,
            fontWeight = if (isActive) FontWeight.W500 else FontWeight.W400
        )
        if (badge != null) {
            Spacer(Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Primary)
                    .padding(horizontal = 5.dp, vertical = 1.dp)
            ) {
                Text(badge, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.W500)
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF5F5F5, widthDp = 200, heightDp = 600)
@Composable
private fun SideNavigationPreview() {
    SystemMusicTheme {
        SideNavigation(
            currentRoute = NavRoute.Home,
            onRouteSelected = {},
            modifier = Modifier.width(200.dp).fillMaxHeight()
        )
    }
}
