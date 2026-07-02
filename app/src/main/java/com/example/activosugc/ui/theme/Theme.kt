package com.example.activosugc.ui.theme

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

private val DarkColorScheme = darkColorScheme(
    primary = UGCGreen,
    secondary = UGCGold,
    tertiary = GreenLight,
    background = UGCDark,
    surface = UGCDark,
    onPrimary = UGCWhite,
    onSecondary = UGCDark,
    onBackground = UGCWhite,
    onSurface = UGCWhite,
)

private val LightColorScheme = lightColorScheme(
    primary = UGCGreen,
    secondary = UGCGold,
    tertiary = GreenLight,
    background = UGCWhite,
    surface = UGCWhite,
    onPrimary = UGCWhite,
    onSecondary = UGCDark,
    onBackground = UGCDark,
    onSurface = UGCDark,
)

@Composable
fun ACTIVOSUGCTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
