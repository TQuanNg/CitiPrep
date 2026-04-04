package com.wesleyng.citizenapp.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.wesleyng.citizenapp.data.model.enums.ColorScheme
import com.wesleyng.citizenapp.data.model.enums.Theme

// Blue Light Color Scheme (Primary)
private val BlueLightColorScheme = lightColorScheme(
    primary = BlueLight_Primary,
    onPrimary = BlueLight_OnPrimary,
    primaryContainer = BlueLight_PrimaryContainer,
    onPrimaryContainer = BlueLight_OnPrimaryContainer,
    secondary = BlueLight_Secondary,
    onSecondary = BlueLight_OnSecondary,
    secondaryContainer = BlueLight_SecondaryContainer,
    onSecondaryContainer = BlueLight_OnSecondaryContainer,
    tertiary = BlueLight_Tertiary,
    onTertiary = BlueLight_OnTertiary,
    tertiaryContainer = BlueLight_TertiaryContainer,
    onTertiaryContainer = BlueLight_OnTertiaryContainer,
    error = Error,
    background = BlueLight_Background,
    onBackground = BlueLight_OnBackground,
    surface = BlueLight_Surface,
    onSurface = BlueLight_OnSurface,
    surfaceVariant = BlueLight_SurfaceVariant,
    onSurfaceVariant = BlueLight_OnSurfaceVariant
)

// Blue Dark Color Scheme (Primary)
private val BlueDarkColorScheme = darkColorScheme(
    primary = BlueDark_Primary,
    onPrimary = BlueDark_OnPrimary,
    primaryContainer = BlueDark_PrimaryContainer,
    onPrimaryContainer = BlueDark_OnPrimaryContainer,
    secondary = BlueDark_Secondary,
    onSecondary = BlueDark_OnSecondary,
    secondaryContainer = BlueDark_SecondaryContainer,
    onSecondaryContainer = BlueDark_OnSecondaryContainer,
    tertiary = BlueDark_Tertiary,
    onTertiary = BlueDark_OnTertiary,
    tertiaryContainer = BlueDark_TertiaryContainer,
    onTertiaryContainer = BlueDark_OnTertiaryContainer,
    error = ErrorDark,
    background = BlueDark_Background,
    onBackground = BlueDark_OnBackground,
    surface = BlueDark_Surface,
    onSurface = BlueDark_OnSurface,
    surfaceVariant = BlueDark_SurfaceVariant,
    onSurfaceVariant = BlueDark_OnSurfaceVariant
)

// Purple Light Color Scheme (Optional)
private val PurpleLightColorScheme = lightColorScheme(
    primary = PurpleLight_Primary,
    onPrimary = PurpleLight_OnPrimary,
    primaryContainer = PurpleLight_PrimaryContainer,
    onPrimaryContainer = PurpleLight_OnPrimaryContainer,
    secondary = PurpleLight_Secondary,
    onSecondary = PurpleLight_OnSecondary,
    secondaryContainer = PurpleLight_SecondaryContainer,
    onSecondaryContainer = PurpleLight_OnSecondaryContainer,
    tertiary = PurpleLight_Tertiary,
    onTertiary = PurpleLight_OnTertiary,
    tertiaryContainer = PurpleLight_TertiaryContainer,
    onTertiaryContainer = PurpleLight_OnTertiaryContainer,
    error = Error,
    background = PurpleLight_Background,
    onBackground = PurpleLight_OnBackground,
    surface = PurpleLight_Surface,
    onSurface = PurpleLight_OnSurface,
    surfaceVariant = PurpleLight_SurfaceVariant,
    onSurfaceVariant = PurpleLight_OnSurfaceVariant
)

// Purple Dark Color Scheme (Optional)
private val PurpleDarkColorScheme = darkColorScheme(
    primary = PurpleDark_Primary,
    onPrimary = PurpleDark_OnPrimary,
    primaryContainer = PurpleDark_PrimaryContainer,
    onPrimaryContainer = PurpleDark_OnPrimaryContainer,
    secondary = PurpleDark_Secondary,
    onSecondary = PurpleDark_OnSecondary,
    secondaryContainer = PurpleDark_SecondaryContainer,
    onSecondaryContainer = PurpleDark_OnSecondaryContainer,
    tertiary = PurpleDark_Tertiary,
    onTertiary = PurpleDark_OnTertiary,
    tertiaryContainer = PurpleDark_TertiaryContainer,
    onTertiaryContainer = PurpleDark_OnTertiaryContainer,
    error = ErrorDark,
    background = PurpleDark_Background,
    onBackground = PurpleDark_OnBackground,
    surface = PurpleDark_Surface,
    onSurface = PurpleDark_OnSurface,
    surfaceVariant = PurpleDark_SurfaceVariant,
    onSurfaceVariant = PurpleDark_OnSurfaceVariant
)

// Green Light Color Scheme (Optional)
private val GreenLightColorScheme = lightColorScheme(
    primary = GreenLight_Primary,
    onPrimary = GreenLight_OnPrimary,
    primaryContainer = GreenLight_PrimaryContainer,
    onPrimaryContainer = GreenLight_OnPrimaryContainer,
    secondary = GreenLight_Secondary,
    onSecondary = GreenLight_OnSecondary,
    secondaryContainer = GreenLight_SecondaryContainer,
    onSecondaryContainer = GreenLight_OnSecondaryContainer,
    tertiary = GreenLight_Tertiary,
    onTertiary = GreenLight_OnTertiary,
    tertiaryContainer = GreenLight_TertiaryContainer,
    onTertiaryContainer = GreenLight_OnTertiaryContainer,
    error = Error,
    background = GreenLight_Background,
    onBackground = GreenLight_OnBackground,
    surface = GreenLight_Surface,
    onSurface = GreenLight_OnSurface,
    surfaceVariant = GreenLight_SurfaceVariant,
    onSurfaceVariant = GreenLight_OnSurfaceVariant
)

// Green Dark Color Scheme (Optional)
private val GreenDarkColorScheme = darkColorScheme(
    primary = GreenDark_Primary,
    onPrimary = GreenDark_OnPrimary,
    primaryContainer = GreenDark_PrimaryContainer,
    onPrimaryContainer = GreenDark_OnPrimaryContainer,
    secondary = GreenDark_Secondary,
    onSecondary = GreenDark_OnSecondary,
    secondaryContainer = GreenDark_SecondaryContainer,
    onSecondaryContainer = GreenDark_OnSecondaryContainer,
    tertiary = GreenDark_Tertiary,
    onTertiary = GreenDark_OnTertiary,
    tertiaryContainer = GreenDark_TertiaryContainer,
    onTertiaryContainer = GreenDark_OnTertiaryContainer,
    error = ErrorDark,
    background = GreenDark_Background,
    onBackground = GreenDark_OnBackground,
    surface = GreenDark_Surface,
    onSurface = GreenDark_OnSurface,
    surfaceVariant = GreenDark_SurfaceVariant,
    onSurfaceVariant = GreenDark_OnSurfaceVariant
)

/**
 * CitizenApp Material3 Theme
 *
 * Supports:
 * - Light/Dark/System themes
 * - Blue (Primary)/Purple/Green color schemes
 * - Adaptive layouts (phone/tablet/desktop)
 * - Edge-to-edge display
 */
@Composable
fun CitizenAppTheme(
    theme: Theme = Theme.SYSTEM,
    colorScheme: ColorScheme = ColorScheme.BLUE,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current

    // Determine if dark theme should be used
    val useDarkTheme = when (theme) {
        Theme.LIGHT -> false
        Theme.DARK -> true
        Theme.SYSTEM -> isSystemInDarkTheme()
    }

    // Select color scheme based on preferences
    val selectedColorScheme = when {
        // Dynamic colors (Android 12+)
        colorScheme == ColorScheme.DYNAMIC && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (useDarkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        // Blue scheme (Primary)
        colorScheme == ColorScheme.BLUE -> {
            if (useDarkTheme) BlueDarkColorScheme else BlueLightColorScheme
        }
        // Purple scheme (Optional)
        colorScheme == ColorScheme.PURPLE -> {
            if (useDarkTheme) PurpleDarkColorScheme else PurpleLightColorScheme
        }
        // Green scheme (Optional)
        colorScheme == ColorScheme.GREEN -> {
            if (useDarkTheme) GreenDarkColorScheme else GreenLightColorScheme
        }
        // Default to Blue
        else -> {
            if (useDarkTheme) BlueDarkColorScheme else BlueLightColorScheme
        }
    }

    // Update system bars
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window. statusBarColor = selectedColorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !useDarkTheme
        }
    }

    MaterialTheme(
        colorScheme = selectedColorScheme,
        typography = Typography,
        content = content
    )
}