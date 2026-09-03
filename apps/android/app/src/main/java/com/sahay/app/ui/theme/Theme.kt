package com.sahay.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Dark Color Scheme — Stitch "Emerald Zenith" (Low-light / Night / Low-Power)
private val DarkColorScheme = darkColorScheme(
    primary = SignalEmerald,
    onPrimary = SignalEmeraldDark,
    primaryContainer = SignalEmeraldContainer,
    onPrimaryContainer = SignalEmerald,
    secondary = UtilityBlue,
    onSecondary = LightSurfaceBase,
    tertiary = WarningAmber,
    onTertiary = WarningAmberContainer,
    background = DarkSurfaceBase,
    onBackground = DarkOnSurface,
    surface = DarkSurfaceContainer,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkSurfaceBorder,
    error = EmergencyRed,
    onError = EmergencyRedContainer
)

// Light Color Scheme — Stitch "Sahay Connectivity System" (High-Visibility Outdoor Daylight)
private val LightColorScheme = lightColorScheme(
    primary = ConnectivityBlue,
    onPrimary = LightSurfaceBase,
    primaryContainer = ConnectivityBlueContainer,
    onPrimaryContainer = ConnectivityBlueDark,
    secondary = UtilityBlue,
    onSecondary = LightSurfaceBase,
    tertiary = WarningAmber,
    onTertiary = LightSurfaceBase,
    background = LightSurfaceContainer,
    onBackground = LightOnSurface,
    surface = LightSurfaceBase,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceLow,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    error = EmergencyRed,
    onError = LightSurfaceBase
)

@Composable
fun SahayTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Disable dynamic wallpaper colors by default to strictly enforce emergency color contrast
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            @Suppress("DEPRECATION")
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}