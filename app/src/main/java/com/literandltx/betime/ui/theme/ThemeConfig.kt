package com.literandltx.betime.ui.theme

import androidx.compose.ui.graphics.Color
import com.literandltx.betime.data.preferences.AppThemeMode

internal data class ThemeConfig(
    val isDark: Boolean,
    val seedColor: Color,
    val useDiscordColors: Boolean = false,
    val useBeeColors: Boolean = false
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
            useBeeColors = true
        )

        AppThemeMode.BEE_DARK -> ThemeConfig(
            isDark = true,
            seedColor = SeedColor,
            useBeeColors = true
        )
    }
}
