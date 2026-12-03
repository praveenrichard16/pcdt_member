package com.wmpcreative.pcdt_member.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = PcdtGreen,
    onPrimary = Color.White,
    secondary = PcdtAccent,
    onSecondary = Color.White,
    background = PcdtSurface,
    onBackground = PcdtOnSurface,
    surface = Color.White,
    onSurface = PcdtOnSurface,
)

private val DarkColors = darkColorScheme(
    primary = PcdtGreen,
    onPrimary = Color.White,
    secondary = PcdtAccent,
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
