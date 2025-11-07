package com.example.phonemanager.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = TealPrimary,
    onPrimary = Black,
    primaryContainer = TealDark,
    onPrimaryContainer = White,

    secondary = TealLight,
    onSecondary = Black,
    secondaryContainer = TealDark,
    onSecondaryContainer = White,

    tertiary = TealLight,
    onTertiary = Black,

    background = DarkGray,
    onBackground = White,

    surface = MediumGray,
    onSurface = White,
    surfaceVariant = LightGray,
    onSurfaceVariant = OffWhite,

    error = ErrorRed,
    onError = Black
)

private val LightColorScheme = lightColorScheme(
    primary = TealPrimary,
    onPrimary = White,
    primaryContainer = TealLight,
    onPrimaryContainer = Black,

    secondary = TealDark,
    onSecondary = White,
    secondaryContainer = TealLight,
    onSecondaryContainer = Black,

    tertiary = TealDark,
    onTertiary = White,

    background = OffWhite,
    onBackground = Black,

    surface = White,
    onSurface = Black,
    surfaceVariant = OffWhite,
    onSurfaceVariant = DarkGray,

    error = ErrorRed,
    onError = White
)

@Composable
fun PhoneManagerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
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