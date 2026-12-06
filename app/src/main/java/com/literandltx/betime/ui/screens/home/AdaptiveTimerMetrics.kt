package com.literandltx.betime.ui.screens.home

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class AdaptiveLayoutMetrics(
    val timer: TimerSection,
    val buttons: ButtonsSection,
    val text: TextSection,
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

    data class TextSection(
        val chipFontSize: TextUnit
    )
}

@Composable
fun rememberAdaptiveLayoutMetrics(
    maxWidth: Dp,
    maxHeight: Dp,
    horizontalPadding: Dp,
    statusBarTop: Dp,
    navBarBottom: Dp,
    radialScaleFactor: Float = 1.06f
): AdaptiveLayoutMetrics {
    val density = LocalDensity.current
    val isLandscape = maxWidth > maxHeight

    return remember(
        maxWidth,
        maxHeight,
        horizontalPadding,
        statusBarTop,
        navBarBottom,
        radialScaleFactor,
        density,
        isLandscape
    ) {
        calculateAdaptiveLayoutMetrics(
            maxWidth = maxWidth,
            maxHeight = maxHeight,
            density = density,
            isLandscape = isLandscape,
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
    isLandscape: Boolean,
    horizontalPadding: Dp,
    statusBarTop: Dp,
    navBarBottom: Dp,
    radialScaleFactor: Float = 1.06f
): AdaptiveLayoutMetrics {
    val isCompact = maxWidth < 360.dp || maxHeight < 520.dp
    val isLarge = maxWidth >= 600.dp && maxHeight >= 600.dp

    return AdaptiveLayoutMetrics(
        timer = calculateTimerSection(
            maxWidth = maxWidth,
            maxHeight = maxHeight,
            density = density,
            radialScaleFactor = radialScaleFactor
        ),
        buttons = calculateButtonsSection(
            isCompact = isCompact,
            isLarge = isLarge
        ),
        text = calculateTextSection(
            isCompact = isCompact,
            isLarge = isLarge
        ),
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
    val ringStrokeWidth = (containerSize * 0.022f).coerceIn(4.dp, 12.dp)
    val startIndicatorOffsetY = -(containerSize * 0.22f)

    val visualRingOuterRadius = ((ringSize - (ringPadding * 2)) / 2f).coerceAtLeast(48.dp)

    val radialOuterRadiusPx = with(density) {
        (visualRingOuterRadius * radialScaleFactor).toPx()
    }
    val radialInnerRadiusPx = (radialOuterRadiusPx * 0.36f).coerceAtLeast(36f)
    val radialDeadzoneRadiusPx = radialInnerRadiusPx * 0.85f
    val radialDividerWidthPx = (radialOuterRadiusPx * 0.015f).coerceIn(2f, 6f)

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
    isCompact: Boolean,
    isLarge: Boolean
): AdaptiveLayoutMetrics.ButtonsSection {
    return when {
        isCompact -> AdaptiveLayoutMetrics.ButtonsSection(
            chipMinHeight = 34.dp,
            chipHorizontalMargin = 4.dp,
            chipVerticalMargin = 4.dp,
            chipInnerHorizontalPadding = 10.dp,
            rowSpacing = 6.dp
        )
        isLarge -> AdaptiveLayoutMetrics.ButtonsSection(
            chipMinHeight = 38.dp,
            chipHorizontalMargin = 6.dp,
            chipVerticalMargin = 6.dp,
            chipInnerHorizontalPadding = 12.dp,
            rowSpacing = 8.dp
        )
        else -> AdaptiveLayoutMetrics.ButtonsSection(
            chipMinHeight = 36.dp,
            chipHorizontalMargin = 4.dp,
            chipVerticalMargin = 4.dp,
            chipInnerHorizontalPadding = 12.dp,
            rowSpacing = 4.dp
        )
    }
}

private fun calculateTextSection(
    isCompact: Boolean,
    isLarge: Boolean
): AdaptiveLayoutMetrics.TextSection {
    val fontSize = when {
        isCompact -> 12.sp
        isLarge -> 16.sp
        else -> 14.sp
    }

    return AdaptiveLayoutMetrics.TextSection(
        chipFontSize = fontSize
    )
}

private fun calculateHomePadding(
    isLandscape: Boolean,
    horizontalPadding: Dp,
    statusBarTop: Dp,
    navBarBottom: Dp
): PaddingValues {
    return if (isLandscape) {
        val balancedVertical = maxOf(horizontalPadding, statusBarTop, navBarBottom)
        PaddingValues(
            start = horizontalPadding,
            end = horizontalPadding,
            top = balancedVertical,
            bottom = navBarBottom
        )
    } else {
        val safeBottom = maxOf(horizontalPadding, navBarBottom + 12.dp)
        PaddingValues(
            start = horizontalPadding,
            end = horizontalPadding,
            top = maxOf(horizontalPadding, statusBarTop),
            bottom = safeBottom
        )
    }
}
