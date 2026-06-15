package com.ims.app.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = IMSCyan,
    onPrimary = TextOnCyan,
    primaryContainer = IMSCyanLight,
    secondary = IMSPurple,
    onSecondary = Color.Black,
    secondaryContainer = IMSPurpleLight,
    tertiary = IMSOrange,
    background = LightBackground,
    surface = LightSurface,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    error = IMSRed,
    outline = Color(0xFFBDBDBD)
)

@Composable
fun IMSAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = IMSTypography,
        content = content
    )
}
