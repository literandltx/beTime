package com.literandltx.betime.ui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.literandltx.betime.data.preferences.AppThemeMode
import com.literandltx.betime.ui.shared.window.WindowMode
import com.materialkolor.DynamicMaterialTheme
import com.materialkolor.PaletteStyle

private val DiscordColors = darkColorScheme(
    primary = discord_primary,
    onPrimary = discord_onPrimary,
    primaryContainer = discord_primaryContainer,
    onPrimaryContainer = discord_onPrimaryContainer,
    secondary = discord_secondary,
    onSecondary = discord_onSecondary,
    background = discord_background,
    onBackground = discord_onBackground,
    surface = discord_surface,
    onSurface = discord_onSurface,
    surfaceVariant = discord_surfaceVariant,
    onSurfaceVariant = discord_onSurfaceVariant,
    outline = discord_outline,
    error = discord_error
)

@Composable
fun TimerTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    windowMode: WindowMode = WindowMode.SMALL_PORTRAIT,
    content: @Composable () -> Unit
) {
    val typography = rememberAdaptiveTypography(windowMode)

    val darkTheme = when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
        AppThemeMode.DISCORD -> true
        AppThemeMode.LIME -> isSystemInDarkTheme()
    }

    SyncSystemBarsWithTheme(darkTheme = darkTheme)

    when (themeMode) {
        AppThemeMode.DISCORD -> {
            MaterialTheme(
                colorScheme = DiscordColors,
                typography = typography,
                content = content
            )
        }
        else -> {
            val seedColor = when (themeMode) {
                AppThemeMode.LIME -> SeedColorLime
                else -> SeedColor
            }

            DynamicMaterialTheme(
                seedColor = seedColor,
                isDark = darkTheme,
                style = PaletteStyle.Neutral,
                contrastLevel = 0.0,
                typography = typography,
                content = content,
            )
        }
    }
}

@Composable
internal fun SyncSystemBarsWithTheme(darkTheme: Boolean) {
    val view = LocalView.current
    if (view.isInEditMode) return

    val activity = view.context.findActivity() ?: return
    SideEffect {
        applyEdgeToEdge(activity, darkTheme)
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

private fun applyEdgeToEdge(activity: Activity, darkTheme: Boolean) {
    val statusBarStyle = if (darkTheme) {
        SystemBarStyle.dark(Color.Transparent.toArgb())
    } else {
        SystemBarStyle.light(
            scrim = Color.Transparent.toArgb(),
            darkScrim = Color(0x801B1B1B).toArgb()
        )
    }

    val navigationBarStyle = if (darkTheme) {
        SystemBarStyle.dark(Color.Transparent.toArgb())
    } else {
        SystemBarStyle.light(
            scrim = Color.Transparent.toArgb(),
            darkScrim = Color(0x801B1B1B).toArgb()
        )
    }

    val componentActivity = activity as? ComponentActivity
    if (componentActivity != null) {
        componentActivity.enableEdgeToEdge(
            statusBarStyle = statusBarStyle,
            navigationBarStyle = navigationBarStyle
        )
    } else {
        val window = activity.window
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.isAppearanceLightStatusBars = !darkTheme
        controller.isAppearanceLightNavigationBars = !darkTheme
    }
}
