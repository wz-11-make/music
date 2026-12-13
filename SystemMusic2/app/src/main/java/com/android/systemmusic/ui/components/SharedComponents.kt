package com.android.systemmusic.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.android.systemmusic.ui.theme.BgInput
import com.android.systemmusic.ui.theme.BgWhite
import com.android.systemmusic.ui.theme.BorderDefault
import com.android.systemmusic.ui.theme.Primary
import com.android.systemmusic.ui.theme.PrimaryLight
import com.android.systemmusic.ui.theme.SystemMusicTheme
import com.android.systemmusic.ui.theme.TextInverse
import com.android.systemmusic.ui.theme.TextMuted
import com.android.systemmusic.ui.theme.TextPrimary
import com.android.systemmusic.ui.theme.TextSecondary

// ============================================================
// BUTTONS
// ============================================================

@Composable
fun PrimaryButton(text: String, onClick: () -> Unit = {}) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(Primary)
            .shadow(4.dp, RoundedCornerShape(999.dp), ambientColor = Primary.copy(alpha = 0.3f))
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = TextInverse, fontSize = 12.sp, fontWeight = FontWeight.W600)
    }
}

@Composable
fun SecondaryButton(text: String, small: Boolean = false, onClick: () -> Unit = {}) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(BgWhite)
            .border(1.dp, BorderDefault, RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = if (small) 10.dp else 18.dp, vertical = if (small) 6.dp else 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = TextPrimary, fontSize = if (small) 10.sp else 12.sp, fontWeight = FontWeight.W600)
    }
}

// ============================================================
// LOGIN
// ============================================================

@Composable
fun LoginTextField(value: String, onValueChange: (String) -> Unit, placeholder: String, isPassword: Boolean = false) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        textStyle = androidx.compose.ui.text.TextStyle(color = TextPrimary, fontSize = 13.sp),
        cursorBrush = SolidColor(Primary),
        singleLine = true,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(BgInput)
            .border(1.dp, BorderDefault, RoundedCornerShape(6.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        decorationBox = { innerTextField ->
            Box {
                if (value.isEmpty()) Text(placeholder, color = TextMuted, fontSize = 13.sp)
                innerTextField()
            }
        }
    )
}

// ============================================================
// SETTINGS (re-exported for backward compat)
// ============================================================

@Composable
fun SettingsGroupTitle(title: String) {
    Text(title, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.W700,
        modifier = Modifier.padding(bottom = 10.dp))
}

@Composable
fun SettingsItem(label: String, desc: String?, right: @Composable () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(label, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.W500)
            if (desc != null) Text(desc, color = TextMuted, fontSize = 11.sp,
                modifier = Modifier.padding(top = 2.dp))
        }
        right()
    }
}

@Composable
fun SettingsToggle(label: String, desc: String, defaultOn: Boolean, onToggle: ((Boolean) -> Unit)? = null) {
    var checked by remember { mutableStateOf(defaultOn) }
    SettingsItem(label, desc) {
        Box(
            modifier = Modifier.size(40.dp, 22.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(if (checked) Primary else BorderDefault)
                .clickable { checked = !checked; onToggle?.invoke(checked) }
        ) {
            Box(
                modifier = Modifier.size(16.dp).clip(CircleShape).background(Color.White)
                    .align(if (checked) Alignment.CenterEnd else Alignment.CenterStart)
                    .padding(3.dp)
            )
        }
    }
}
