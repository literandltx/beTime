package com.literandltx.betime.ui.shared.window

import android.content.res.Configuration
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.windowsizeclass.WindowHeightSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalConfiguration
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
    val isLandscape: Boolean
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

val LocalWindowInfo = staticCompositionLocalOf<WindowInfo> {
    error("WindowInfo not provided. Wrap content in ProvideWindowInfo / CompositionLocalProvider.")
}

@Composable
fun ProvideWindowInfo(
    windowInfo: WindowInfo,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalWindowInfo provides windowInfo, content = content)
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun rememberWindowInfo(): WindowInfo {
    val adaptiveInfo = currentWindowAdaptiveInfo()
    val configuration = LocalConfiguration.current

    return remember(adaptiveInfo, configuration.orientation) {
        WindowInfo(
            widthSizeClass = adaptiveInfo.windowSizeClass.widthSizeClass,
            heightSizeClass = adaptiveInfo.windowSizeClass.heightSizeClass,
            isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun rememberIsImeVisible(): Boolean = WindowInsets.isImeVisible

@Composable
fun WindowInfo.iconSize(): Dp = when (mode) {
    WindowMode.SMALL_PORTRAIT,
    WindowMode.SMALL_LANDSCAPE -> dimensionResource(R.dimen.icon_size_small)
    WindowMode.LARGE -> dimensionResource(R.dimen.icon_size_medium)
    WindowMode.EXTRA_LARGE -> dimensionResource(R.dimen.icon_size_large)
}
