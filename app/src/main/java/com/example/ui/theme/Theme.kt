package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val TacticalDarkColorScheme = darkColorScheme(
    primary = RadarGreen,
    secondary = RadarCyan,
    background = TacticalDarkBg,
    surface = TacticalSurface,
    onPrimary = TacticalDarkBg,
    onSecondary = TacticalDarkBg,
    onBackground = RadarGreen,
    onSurface = RadarGreen,
    error = TargetHumanRed
)

@Composable
fun ThermalRadarTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = TacticalDarkColorScheme,
        typography = Typography,
        content = content
    )
}
