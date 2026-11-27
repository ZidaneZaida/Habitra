package com.habitra.app.core.designsystem.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * Habitra Dark AMOLED Color Scheme.
 * Built with pure #000000 background and #101010 surfaces to maximize power efficiency and provide quiet luxury aesthetics.
 */
private val HabitraDarkColorScheme = darkColorScheme(
    primary = HabitraEmerald,
    onPrimary = HabitraBlack,
    primaryContainer = HabitraEmeraldContainer,
    onPrimaryContainer = HabitraEmerald,

    secondary = HabitraEmeraldDark,
    onSecondary = HabitraTextPrimary,
    secondaryContainer = HabitraSurface,
    onSecondaryContainer = HabitraTextPrimary,

    background = HabitraBlack,
    onBackground = HabitraTextPrimary,

    surface = HabitraSurface,
    onSurface = HabitraTextPrimary,
    surfaceVariant = HabitraElevated,
    onSurfaceVariant = HabitraTextSecondary,

    outline = HabitraBorder,
    outlineVariant = HabitraBorder,

    error = HabitraError,
    onError = HabitraBlack,
    errorContainer = HabitraErrorContainer,
    onErrorContainer = HabitraError
)

/**
 * Habitra Theme Composable.
 * Ensures strict AMOLED-first styling and updates Android status bar / navigation bar insets.
 *
 * @param content The composable tree to wrap with the Habitra design system.
 */
@Composable
fun HabitraTheme(
    content: @Composable () -> Unit
) {
    val colorScheme = HabitraDarkColorScheme
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            window.statusBarColor = HabitraBlack.toArgb()
            window.navigationBarColor = HabitraBlack.toArgb()
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = false
            insetsController.isAppearanceLightNavigationBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = HabitraTypography,
        content = content
    )
}
