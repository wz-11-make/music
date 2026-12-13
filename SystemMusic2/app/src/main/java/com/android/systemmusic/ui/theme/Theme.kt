package com.android.systemmusic.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val HarmoniaColorScheme = lightColorScheme(
    primary = Primary,
    onPrimary = TextInverse,
    primaryContainer = PrimaryLight,
    onPrimaryContainer = Primary,
    secondary = PrimaryHover,
    onSecondary = TextInverse,
    background = BgPage,
    onBackground = TextPrimary,
    surface = BgWhite,
    onSurface = TextPrimary,
    surfaceVariant = BgCard,
    onSurfaceVariant = TextSecondary,
    outline = BorderDefault,
    outlineVariant = BorderLight,
    error = Error,
    onError = TextInverse,
    surfaceContainerHighest = BgInput,
)

@Composable
fun SystemMusicTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = HarmoniaColorScheme,
        typography = Typography,
        content = content
    )
}
