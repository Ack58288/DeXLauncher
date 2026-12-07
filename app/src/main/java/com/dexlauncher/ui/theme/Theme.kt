package com.dexlauncher.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DeXColorScheme = darkColorScheme(
    primary = Accent,
    onPrimary = Color.Black,
    secondary = AccentDeep,
    onSecondary = TextPrimary,
    surface = SurfaceDark,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceLight,
    onSurfaceVariant = TextSecondary,
    background = DesktopBg,
    onBackground = TextPrimary,
)

@Composable
fun DeXLauncherTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DeXColorScheme,
        content = content,
    )
}
