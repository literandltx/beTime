package com.literandltx.betime.ui.shared.window

import android.content.res.Configuration
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.windowsizeclass.WindowHeightSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.unit.Dp
import com.literandltx.betime.R

enum class WindowMode {
    SMALL_PORTRAIT,
    SMALL_LANDSCAPE,
    LARGE,
    EXTRA_LARGE
}

@Immutable
data class WindowInfo(
    val widthSizeClass: WindowWidthSizeClass,
    val heightSizeClass: WindowHeightSizeClass,
    val isLandscape: Boolean,
    val isImeVisible: Boolean
) {
    val mode: WindowMode
        get() = when {
            isLandscape && heightSizeClass == WindowHeightSizeClass.Compact ->
                WindowMode.SMALL_LANDSCAPE

            !isLandscape && widthSizeClass == WindowWidthSizeClass.Compact ->
                WindowMode.SMALL_PORTRAIT

            widthSizeClass == WindowWidthSizeClass.Medium ->
                WindowMode.LARGE

            else -> WindowMode.EXTRA_LARGE
        }
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun rememberWindowInfo(): WindowInfo {
    val adaptiveInfo = currentWindowAdaptiveInfo()
    val configuration = LocalConfiguration.current
    val density = LocalDensity.current

    val imeBottom = WindowInsets.ime.getBottom(density)

    return remember(adaptiveInfo, configuration.orientation, imeBottom) {
        WindowInfo(
            widthSizeClass = adaptiveInfo.windowSizeClass.widthSizeClass,
            heightSizeClass = adaptiveInfo.windowSizeClass.heightSizeClass,
            isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE,
            isImeVisible = imeBottom > 0
        )
    }
}

@Composable
fun rememberAdaptiveIconSize(windowMode: WindowMode): Dp {
    return when (windowMode) {
        WindowMode.SMALL_PORTRAIT,
        WindowMode.SMALL_LANDSCAPE -> dimensionResource(R.dimen.icon_size_small)

        WindowMode.LARGE -> dimensionResource(R.dimen.icon_size_medium)

        WindowMode.EXTRA_LARGE -> dimensionResource(R.dimen.icon_size_large)
    }
}
