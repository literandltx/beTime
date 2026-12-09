package com.literandltx.betime.data.preferences

import androidx.compose.ui.tooling.preview.PreviewParameterProvider

enum class AppThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
    BEE_LIGHT,
    BEE_DARK,
    BEE_DARKER,
    BEE_DARK_ULTRA,
    BEE_DARK_ABYSS,
    DISCORD,
    LIME
}

class AppThemeModeProvider : PreviewParameterProvider<AppThemeMode> {
    override val values: Sequence<AppThemeMode> = sequenceOf(
        AppThemeMode.LIGHT,
        AppThemeMode.DARK,
        AppThemeMode.BEE_LIGHT,
        AppThemeMode.BEE_DARK,
        AppThemeMode.DISCORD,
    )
}
