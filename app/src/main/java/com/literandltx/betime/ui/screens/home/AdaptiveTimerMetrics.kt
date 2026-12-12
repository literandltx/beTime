package com.literandltx.betime.ui.screens.home

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.literandltx.betime.ui.shared.window.WindowInfo
import com.literandltx.betime.ui.shared.window.WindowMode

data class AdaptiveLayoutMetrics(
    val timer: TimerSection,
    val buttons: ButtonsSection,
    val screenPadding: PaddingValues
) {
    data class TimerSection(
        val containerSize: Dp,
        val ringSize: Dp,
        val ringPadding: Dp,
        val ringStrokeWidth: Dp,
        val startIndicatorOffsetY: Dp,
        val radialOuterRadiusPx: Float,
        val radialInnerRadiusPx: Float,
        val radialDeadzoneRadiusPx: Float,
        val radialDividerWidthPx: Float
    )

    data class ButtonsSection(
        val chipMinHeight: Dp,
        val chipHorizontalMargin: Dp,
        val chipVerticalMargin: Dp,
        val chipInnerHorizontalPadding: Dp,
        val rowSpacing: Dp
    )
}

@Composable
fun rememberAdaptiveLayoutMetrics(
    maxWidth: Dp,
    maxHeight: Dp,
    horizontalPadding: Dp,
    statusBarTop: Dp,
    navBarBottom: Dp,
    windowInfo: WindowInfo,
    radialScaleFactor: Float = 1.06f
): AdaptiveLayoutMetrics {
    val density = LocalDensity.current

    return remember(
        maxWidth,
        maxHeight,
        horizontalPadding,
        statusBarTop,
        navBarBottom,
        windowInfo.mode,
        windowInfo.isLandscape,
        radialScaleFactor,
        density
    ) {
        calculateAdaptiveLayoutMetrics(
            maxWidth = maxWidth,
            maxHeight = maxHeight,
            density = density,
            windowMode = windowInfo.mode,
            isLandscape = windowInfo.isLandscape,
            horizontalPadding = horizontalPadding,
            statusBarTop = statusBarTop,
            navBarBottom = navBarBottom,
            radialScaleFactor = radialScaleFactor
        )
    }
}

fun calculateAdaptiveLayoutMetrics(
    maxWidth: Dp,
    maxHeight: Dp,
    density: Density,
    windowMode: WindowMode,
    isLandscape: Boolean,
    horizontalPadding: Dp,
    statusBarTop: Dp,
    navBarBottom: Dp,
    radialScaleFactor: Float = 1.06f
): AdaptiveLayoutMetrics {
    return AdaptiveLayoutMetrics(
        timer = calculateTimerSection(
            maxWidth = maxWidth,
            maxHeight = maxHeight,
            density = density,
            radialScaleFactor = radialScaleFactor
        ),
        buttons = calculateButtonsSection(windowMode),
        screenPadding = calculateHomePadding(
            isLandscape = isLandscape,
            horizontalPadding = horizontalPadding,
            statusBarTop = statusBarTop,
            navBarBottom = navBarBottom
        )
    )
}

private fun calculateTimerSection(
    maxWidth: Dp,
    maxHeight: Dp,
    density: Density,
    radialScaleFactor: Float
): AdaptiveLayoutMetrics.TimerSection {
    val availableSize = minOf(maxWidth, maxHeight)

    val containerSize = availableSize * when {
        maxHeight < 400.dp -> 0.95f
        maxHeight < 600.dp -> 0.90f
        else -> 0.85f
    }

    val ringSize = containerSize * 0.88f
    val ringPadding = (ringSize * 0.045f).coerceIn(8.dp, 20.dp)
    val ringStrokeWidth = (containerSize * 0.015f).coerceIn(1.dp, 12.dp) // Noto sans mono
//    val ringStrokeWidth = (containerSize * 0.021f).coerceIn(1.dp, 12.dp) // Google sans code
    val startIndicatorOffsetY = -(containerSize * 0.22f)

    val visualRingOuterRadius = ((ringSize - ringPadding * 2) / 2f)
        .coerceAtLeast(48.dp)

    val radialOuterRadiusPx = with(density) {
        (visualRingOuterRadius * radialScaleFactor).toPx()
    }

    val radialInnerRadiusPx = (radialOuterRadiusPx * 0.36f)
        .coerceAtLeast(36f)

    val radialDeadzoneRadiusPx = radialInnerRadiusPx * 0.85f
    val radialDividerWidthPx = (radialOuterRadiusPx * 0.015f)
        .coerceIn(2f, 6f)

    return AdaptiveLayoutMetrics.TimerSection(
        containerSize = containerSize,
        ringSize = ringSize,
        ringPadding = ringPadding,
        ringStrokeWidth = ringStrokeWidth,
        startIndicatorOffsetY = startIndicatorOffsetY,
        radialOuterRadiusPx = radialOuterRadiusPx,
        radialInnerRadiusPx = radialInnerRadiusPx,
        radialDeadzoneRadiusPx = radialDeadzoneRadiusPx,
        radialDividerWidthPx = radialDividerWidthPx
    )
}

private fun calculateButtonsSection(
    windowMode: WindowMode
): AdaptiveLayoutMetrics.ButtonsSection {
    return when (windowMode) {
        WindowMode.SMALL_PORTRAIT,
        WindowMode.SMALL_LANDSCAPE -> AdaptiveLayoutMetrics.ButtonsSection(
            chipMinHeight = 34.dp,
            chipHorizontalMargin = 2.dp,
            chipVerticalMargin = 0.dp,
            chipInnerHorizontalPadding = 8.dp,
            rowSpacing = 0.dp
        )

        WindowMode.LARGE -> AdaptiveLayoutMetrics.ButtonsSection(
            chipMinHeight = 38.dp,
            chipHorizontalMargin = 2.dp,
            chipVerticalMargin = 2.dp,
            chipInnerHorizontalPadding = 8.dp,
            rowSpacing = 2.dp
        )

        WindowMode.EXTRA_LARGE -> AdaptiveLayoutMetrics.ButtonsSection(
            chipMinHeight = 40.dp,
            chipHorizontalMargin = 2.dp,
            chipVerticalMargin = 2.dp,
            chipInnerHorizontalPadding = 8.dp,
            rowSpacing = 2.dp
        )
    }
}

private fun calculateHomePadding(
    isLandscape: Boolean,
    horizontalPadding: Dp,
    statusBarTop: Dp,
    navBarBottom: Dp
): PaddingValues {
    return if (isLandscape) {
        val balancedVertical = maxOf(
            horizontalPadding,
            statusBarTop,
            navBarBottom
        )

        PaddingValues(
            start = horizontalPadding,
            end = horizontalPadding,
            top = balancedVertical,
            bottom = navBarBottom
        )
    } else {
        val safeBottom = maxOf(
            horizontalPadding,
            navBarBottom + 12.dp
        )

        PaddingValues(
            start = horizontalPadding,
            end = horizontalPadding,
            top = maxOf(horizontalPadding, statusBarTop),
            bottom = safeBottom
        )
    }
}
