package com.example.snapcalories.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

// Our brand palettes (raw colors live in Color.kt). We set the roles our screens actually use
// (brand colours, background, the card surfaces, text on them); Material fills the rest.
//   primary / primaryContainer     → green: the ring, the hero card, buttons
//   secondary / secondaryContainer → orange accent
//   surfaceContainerLow            → entry cards;  surfaceContainerHighest → other tonal surfaces
private val LightColors = lightColorScheme(
    primary = GreenPrimaryLight,
    primaryContainer = GreenContainerLight,
    onPrimaryContainer = OnGreenContainerLight,
    secondary = OrangeSecondaryLight,
    secondaryContainer = OrangeContainerLight,
    onSecondaryContainer = OnOrangeContainerLight,
    background = BackgroundLight,
    onBackground = OnBackgroundLight,
    surface = BackgroundLight,
    onSurface = OnBackgroundLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    surfaceContainerLow = SurfaceLowLight,
    surfaceContainerHighest = SurfaceHighestLight,
)

private val DarkColors = darkColorScheme(
    primary = GreenPrimaryDark,
    primaryContainer = GreenContainerDark,
    onPrimaryContainer = OnGreenContainerDark,
    secondary = OrangeSecondaryDark,
    secondaryContainer = OrangeContainerDark,
    onSecondaryContainer = OnOrangeContainerDark,
    background = BackgroundDark,
    onBackground = OnBackgroundDark,
    surface = BackgroundDark,
    onSurface = OnBackgroundDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    surfaceContainerLow = SurfaceLowDark,
    surfaceContainerHighest = SurfaceHighestDark,
)

/**
 * The app theme. Wrap the whole UI in it once (in MainActivity). Inside, read colors with
 * `MaterialTheme.colorScheme.primary` instead of hard-coding them, so light/dark mode just works.
 *
 * `dynamicColor` defaults to FALSE so every phone shows our green/orange brand. Set it to true to get
 * "Material You" instead (Android 12+ takes the colours from the user's wallpaper and ignores our palette).
 *
 * `content: @Composable () -> Unit` as the LAST parameter lets callers use trailing-lambda syntax:
 * `SnapCaloriesTheme { MyScreen() }`.
 */
@Composable
fun SnapCaloriesTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        // Android 12+ ("S"): "Material You" — colors derived from the user's wallpaper.
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }
    MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
