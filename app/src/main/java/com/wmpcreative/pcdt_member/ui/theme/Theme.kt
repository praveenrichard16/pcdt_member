package com.wmpcreative.pcdt_member.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = PcdtBlue,
    onPrimary = Color.White,
    primaryContainer = PcdtBlueSoft,
    onPrimaryContainer = PcdtBlueDark,
    secondary = PcdtGreen,
    onSecondary = Color.White,
    tertiary = PcdtOrange,
    onTertiary = Color.White,
    background = PcdtCanvas,
    onBackground = PcdtInk,
    surface = PcdtCard,
    onSurface = PcdtInk,
    onSurfaceVariant = PcdtMuted,
    outline = PcdtLine,
    error = Color(0xFFB42318),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF6BB0F0),
    onPrimary = PcdtBlueDark,
    secondary = PcdtGreen,
    onSecondary = Color.White,
    tertiary = PcdtOrange,
    background = Color(0xFF0B1520),
    onBackground = Color(0xFFE8EEF5),
    surface = Color(0xFF132233),
    onSurface = Color(0xFFE8EEF5),
)

@Composable
fun Pcdt_memberTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        content = content,
    )
}
