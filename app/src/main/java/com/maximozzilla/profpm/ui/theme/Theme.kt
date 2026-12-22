package com.maximozzilla.profpm.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColors = lightColorScheme(
    primary = IndigoMid,
    onPrimary = Color.White,
    primaryContainer = IndigoLight,
    onPrimaryContainer = IndigoDeep,

    secondary = TealAccent,
    onSecondary = Color.White,
    secondaryContainer = TealContainer,
    onSecondaryContainer = Color(0xFF00201F),

    // Amber is the reward currency — used for points, levels, trophies.
    tertiary = AmberDeep,
    onTertiary = Color.White,
    tertiaryContainer = AmberContainer,
    onTertiaryContainer = Color(0xFF301A00),

    error = WrongRed,
    errorContainer = WrongContainer,

    background = NeutralMist,
    onBackground = NeutralInk,
    surface = Color.White,
    onSurface = NeutralInk,
    surfaceVariant = Color(0xFFE3E4EE),
    onSurfaceVariant = Color(0xFF45464F),
    outline = Color(0xFF767680)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFB9C3FF),
    onPrimary = Color(0xFF15266B),
    primaryContainer = Color(0xFF2C3C83),
    onPrimaryContainer = Color(0xFFDDE1FF),

    secondary = Color(0xFF7FD6D3),
    onSecondary = Color(0xFF003735),
    secondaryContainer = Color(0xFF00504D),
    onSecondaryContainer = Color(0xFF9CF2EF),

    tertiary = AmberReward,
    onTertiary = Color(0xFF452B00),
    tertiaryContainer = Color(0xFF6B4400),
    onTertiaryContainer = Color(0xFFFFDDB0),

    error = Color(0xFFFFB4AB),
    errorContainer = Color(0xFF93000A),

    background = IndigoSurfaceDark,
    onBackground = Color(0xFFE4E1E9),
    surface = Color(0xFF1A1E30),
    onSurface = Color(0xFFE4E1E9),
    surfaceVariant = Color(0xFF45464F),
    onSurfaceVariant = Color(0xFFC6C5D0),
    outline = Color(0xFF90909A)
)

@Composable
fun ProfPMTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // Dynamic colour is deliberately off. The whole point of a palette is that the
    // app looks like itself on every device, not like the user's wallpaper.
    val colorScheme = if (darkTheme) DarkColors else LightColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
