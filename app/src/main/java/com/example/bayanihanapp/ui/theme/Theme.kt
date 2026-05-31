package com.example.bayanihanapp.ui.theme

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

    primary = BayanihanGreenLight,
    onPrimary = Color.Black,

    secondary = FreshLeaf,
    onSecondary = Color.Black,

    tertiary = FoodOrange,

    background = Color(0xFF121212),
    onBackground = Color.White,

    surface = Color(0xFF1E1E1E),
    onSurface = Color.White,

    primaryContainer = BayanihanGreenDark,
    onPrimaryContainer = Color.White,

    error = ErrorRed,
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(

    primary = BayanihanGreen,
    onPrimary = Color.White,

    secondary = FreshLeaf,
    onSecondary = TextPrimary,

    tertiary = FoodOrange,
    onTertiary = Color.White,

    background = SurfaceLight,
    onBackground = TextPrimary,

    surface = SurfaceWhite,
    onSurface = TextPrimary,

    primaryContainer = SoftMint,
    onPrimaryContainer = BayanihanGreenDark,

    secondaryContainer = CardBackground,
    onSecondaryContainer = TextPrimary,

    error = ErrorRed,
    onError = Color.White
)

@Composable
fun BayanihanAppTheme(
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