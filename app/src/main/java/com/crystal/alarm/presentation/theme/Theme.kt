package com.crystal.alarm.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val CrystalColorScheme = darkColorScheme(
    primary = CrystalColors.Accent,
    onPrimary = CrystalColors.OnAccent,
    secondary = CrystalColors.Ice,
    onSecondary = CrystalColors.OnAccent,
    secondaryContainer = CrystalColors.Accent,
    onSecondaryContainer = CrystalColors.OnAccent,
    background = CrystalColors.Background,
    onBackground = CrystalColors.Text,
    surface = CrystalColors.Surface,
    onSurface = CrystalColors.Text,
    surfaceVariant = CrystalColors.SurfaceHigh,
    onSurfaceVariant = CrystalColors.TextMuted,
    surfaceContainerHigh = CrystalColors.SurfaceHigh,
    outline = CrystalColors.Stroke,
    error = CrystalColors.Danger,
)

/** Dark only: an alarm app lives at night. */
@Composable
fun CrystalTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CrystalColorScheme,
        typography = CrystalTypography,
        content = content,
    )
}
