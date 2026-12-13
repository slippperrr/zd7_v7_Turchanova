package com.example.cosmos.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = AccentColor,
    secondary = CardColor,
    background = BackgroundColor,
    surface = CardColor,
    onPrimary = BackgroundColor,
    onSecondary = MainTextColor,
    onBackground = MainTextColor,
    onSurface = MainTextColor
)

private val LightColorScheme = lightColorScheme(
    primary = AccentColor,
    secondary = CardColor,
    background = BackgroundColor,
    surface = CardColor
)

@Composable
fun CosmosTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colors,
        typography = Typography,
        content = content
    )
}
