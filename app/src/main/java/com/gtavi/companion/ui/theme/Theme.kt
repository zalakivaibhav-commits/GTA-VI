package com.gtavi.companion.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val GTAVIDarkColorScheme = darkColorScheme(
    primary = NeonPink,
    onPrimary = OnBackground,
    primaryContainer = NeonPinkDim,
    onPrimaryContainer = OnBackground,
    secondary = ElectricPurple,
    onSecondary = OnBackground,
    secondaryContainer = ElectricPurpleDim,
    onSecondaryContainer = OnBackground,
    tertiary = CyanAccent,
    onTertiary = Background,
    tertiaryContainer = CyanAccentDim,
    onTertiaryContainer = OnBackground,
    background = Background,
    onBackground = OnBackground,
    surface = Surface,
    onSurface = OnSurface,
    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = OnSurfaceMuted,
    outline = OnSurfaceDisabled,
    error = WrongRed,
    onError = OnBackground
)

@Composable
fun GTAVICompanionTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = Background.toArgb()
            window.navigationBarColor = Background.toArgb()
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = false
                isAppearanceLightNavigationBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = GTAVIDarkColorScheme,
        typography = AppTypography,
        content = content
    )
}
