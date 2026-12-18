package com.example.projectexpo.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val AppLightColorScheme = lightColorScheme(
    primary = TealPrimary,
    onPrimary = Color.White,
    primaryContainer = TealSoft,
    onPrimaryContainer = TealPrimary,
    secondary = InfoBlue,
    onSecondary = Color.White,
    secondaryContainer = InfoBlueSoft,
    onSecondaryContainer = InfoBlue,
    tertiary = TriageGreen,
    onTertiary = Color.White,
    tertiaryContainer = TriageGreenSoft,
    onTertiaryContainer = TriageGreen,
    error = TriageRed,
    onError = Color.White,
    errorContainer = TriageRedSoft,
    onErrorContainer = TriageRed,
    background = SurfaceBg,
    onBackground = InkDark,
    surface = SurfaceCard,
    onSurface = InkDark,
    surfaceVariant = SurfaceBg,
    onSurfaceVariant = InkMuted,
    outline = CardBorder,
    outlineVariant = CardBorder
)

@Composable
fun ProjectExpoTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AppLightColorScheme,
        typography = Typography,
        content = content
    )
}
