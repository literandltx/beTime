package com.literandltx.betime.ui.theme

import androidx.compose.ui.graphics.Color
import com.literandltx.betime.data.preferences.AppThemeMode

internal data class ThemeConfig(
    val isDark: Boolean,
    val seedColor: Color,
    val beeTheme: AppThemeMode? = null,
    val useDiscordColors: Boolean = false
)

internal fun resolveThemeConfig(
    mode: AppThemeMode,
    systemDark: Boolean
): ThemeConfig {
    return when (mode) {
        AppThemeMode.SYSTEM -> ThemeConfig(
            isDark = systemDark,
            seedColor = SeedColor
        )

        AppThemeMode.LIGHT -> ThemeConfig(
            isDark = false,
            seedColor = SeedColor
        )

        AppThemeMode.DARK -> ThemeConfig(
            isDark = true,
            seedColor = SeedColor
        )

        AppThemeMode.DISCORD -> ThemeConfig(
            isDark = true,
            seedColor = SeedColor,
            useDiscordColors = true
        )

        AppThemeMode.LIME -> ThemeConfig(
            isDark = systemDark,
            seedColor = SeedColorLime
        )

        AppThemeMode.BEE_LIGHT -> ThemeConfig(
            isDark = false,
            seedColor = SeedColor,
            beeTheme = mode
        )
        AppThemeMode.BEE_DARK,
        AppThemeMode.BEE_DARKER,
        AppThemeMode.BEE_DARK_ULTRA,
        AppThemeMode.BEE_DARK_ABYSS -> ThemeConfig(
            isDark = true,
            seedColor = SeedColor,
            beeTheme = mode
        )
    }
}
