package com.android.systemmusic.systemsettings.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.android.systemmusic.systemsettings.ui.theme.BgWhite
import com.android.systemmusic.systemsettings.ui.theme.BorderDefault
import com.android.systemmusic.systemsettings.ui.theme.TextPrimary

@Composable
fun SystemSettingsSection(iconRes: Int, title: String, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(BgWhite).border(1.dp, BorderDefault, RoundedCornerShape(10.dp))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = title,
                modifier = Modifier.size(13.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(title, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.W600)
        }
        HorizontalDivider(color = BorderDefault, thickness = 1.dp)
        content()
    }
}
