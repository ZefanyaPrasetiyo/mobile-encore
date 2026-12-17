package com.example.mobile_encore.ui.theme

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

// Encore Color Scheme - Dark Mode (Solid Colors, No Gradient)
private val EncoreDarkColorScheme = darkColorScheme(
    primary = EncoreSecondary,           // Burgundy #8F1330
    onPrimary = EncoreTextPrimary,       // White text on primary
    secondary = EncorePurple,            // Purple #7E22CE
    onSecondary = EncoreTextPrimary,
    tertiary = EncorePurpleDark,         // Deep purple #4E326D
    onTertiary = EncoreTextPrimary,
    background = EncoreMain,             // Dark background #121212
    onBackground = EncoreTextPrimary,
    surface = EncoreBackground,          // Card background #222222
    onSurface = EncoreTextPrimary,
    surfaceVariant = EncoreBackground,
    onSurfaceVariant = EncoreTextSecondary,
    outline = EncoreOutline,             // Border #5C2332
    error = Color(0xFFCF6679),           // Error red
    onError = Color.White
)

@Composable
fun MobileencoreTheme(
    darkTheme: Boolean = true, // Always use dark theme
    content: @Composable () -> Unit
) {
    // Always use Encore dark color scheme (solid colors, no gradient)
    val colorScheme = EncoreDarkColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}