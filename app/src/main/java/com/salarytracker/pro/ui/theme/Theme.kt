package com.salarytracker.pro.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = Primary,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    primaryContainer = PrimaryLight,
    secondary = Secondary,
    onSecondary = androidx.compose.ui.graphics.Color.White,
    secondaryContainer = SecondaryLight,
    background = SurfaceLight,
    surface = CardLight,
    onSurface = androidx.compose.ui.graphics.Color(0xFF1A1A2E),
    error = ExpenseRed
)

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryLight,
    onPrimary = PrimaryDark,
    primaryContainer = PrimaryDark,
    secondary = SecondaryLight,
    onSecondary = SecondaryDark,
    secondaryContainer = SecondaryDark,
    background = SurfaceDark,
    surface = CardDark,
    onSurface = androidx.compose.ui.graphics.Color(0xFFE8EAF6),
    error = androidx.compose.ui.graphics.Color(0xFFEF9A9A)
)

private val AmoledColorScheme = darkColorScheme(
    primary = PrimaryLight,
    onPrimary = PrimaryDark,
    primaryContainer = PrimaryDark,
    secondary = SecondaryLight,
    onSecondary = SecondaryDark,
    secondaryContainer = SecondaryDark,
    background = SurfaceAmoled,
    surface = CardAmoled,
    onSurface = androidx.compose.ui.graphics.Color(0xFFE8EAF6),
    error = androidx.compose.ui.graphics.Color(0xFFEF9A9A)
)

@Composable
fun SalaryTrackerTheme(
    themeMode: String = "system",
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        "dark", "amoled" -> true
        "light" -> false
        else -> isSystemInDarkTheme()
    }

    val colorScheme = when (themeMode) {
        "amoled" -> AmoledColorScheme
        "dark" -> DarkColorScheme
        "light" -> LightColorScheme
        else -> if (isDark) DarkColorScheme else LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !isDark
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
