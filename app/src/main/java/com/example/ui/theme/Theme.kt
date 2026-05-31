package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val StudioColorScheme = lightColorScheme(
    primary = StudioPrimaryNeonCyan,
    secondary = StudioSecondaryNeonViolet,
    tertiary = StudioTertiaryNeonPink,
    background = StudioDarkObsidian,
    surface = StudioCardSurface,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = StudioTextCrisp,
    onSurface = StudioTextCrisp,
    surfaceVariant = Color(0xFFE7E0EC),
    outline = StudioGridLine
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false, // Shifted to default false for light Clean Minimalism
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = StudioColorScheme,
        typography = Typography,
        content = content
    )
}
