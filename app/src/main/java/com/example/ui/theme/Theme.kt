package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = UnifeyPrimaryLight,
    onPrimary = Color(0xFF1E1B4B),
    primaryContainer = UnifeyPrimaryDark,
    onPrimaryContainer = Color(0xFFEEF2FF),
    secondary = UnifeySecondary,
    onSecondary = Color(0xFF0F172A),
    secondaryContainer = Color(0xFF0369A1),
    onSecondaryContainer = Color(0xFFE0F2FE),
    tertiary = UnifeyAmber,
    onTertiary = Color(0xFF78350F),
    background = UnifeyBackgroundDark,
    onBackground = UnifeyTextPrimaryDark,
    surface = UnifeySurfaceDark,
    onSurface = UnifeyTextPrimaryDark,
    surfaceVariant = UnifeySurfaceVariantDark,
    onSurfaceVariant = UnifeyTextSecondaryDark
)

private val LightColorScheme = lightColorScheme(
    primary = UnifeyPrimary,
    onPrimary = Color.White,
    primaryContainer = UnifeyPrimaryContainer,
    onPrimaryContainer = UnifeyOnPrimaryContainer,
    secondary = UnifeySecondary,
    onSecondary = Color.White,
    secondaryContainer = UnifeySecondaryContainer,
    onSecondaryContainer = UnifeyOnSecondaryContainer,
    tertiary = UnifeyAmber,
    onTertiary = Color.White,
    tertiaryContainer = UnifeyAmberContainer,
    onTertiaryContainer = UnifeyOnAmberContainer,
    background = UnifeyBackgroundLight,
    onBackground = UnifeyTextPrimary,
    surface = UnifeySurfaceLight,
    onSurface = UnifeyTextPrimary,
    surfaceVariant = UnifeySurfaceVariant,
    onSurfaceVariant = UnifeyTextSecondary,
    outline = UnifeyBorder
)

@Composable
fun UnifeyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Use our brand colors for cohesive identity
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
