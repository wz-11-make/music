package com.android.systemmusic.systemsettings.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.android.systemmusic.systemsettings.ui.theme.BorderDefault
import com.android.systemmusic.systemsettings.ui.theme.TextMuted
import com.android.systemmusic.systemsettings.ui.theme.TextPrimary

@Composable
fun SystemSettingsSelect(
    label: String,
    desc: String,
    options: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit
) {
    SystemSettingsRow(label, desc) {
        Row(
            modifier = Modifier.clip(RoundedCornerShape(6.dp))
                .border(1.dp, BorderDefault, RoundedCornerShape(6.dp))
                .clickable { onSelect((selected + 1) % options.size) }
                .padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(options.getOrElse(selected) { options[0] },
                color = TextPrimary, fontSize = 12.sp)
            Spacer(Modifier.width(4.dp))
            Text("▾", color = TextMuted, fontSize = 10.sp)
        }
    }
}
