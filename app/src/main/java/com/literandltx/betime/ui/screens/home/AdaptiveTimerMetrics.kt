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

data class AdaptiveTimerMetrics(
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

data class AdaptiveModalButtonMetrics(
    val chipMinHeight: Dp,
    val chipHorizontalMargin: Dp,
    val chipVerticalMargin: Dp,
    val chipInnerHorizontalPadding: Dp,
    val rowSpacing: Dp,
    val fontSize: TextUnit
)

@Composable
fun rememberAdaptiveTimerMetrics(
    maxWidth: Dp,
    maxHeight: Dp,
    radialScaleFactor: Float = 1.06f
): AdaptiveTimerMetrics {
    val density = LocalDensity.current
    return remember(maxWidth, maxHeight, radialScaleFactor, density) {
        calculateAdaptiveTimerMetrics(
            maxWidth = maxWidth,
            maxHeight = maxHeight,
            density = density,
            radialScaleFactor = radialScaleFactor
        )
    }
}

@Composable
fun rememberAdaptiveModalButtonMetrics(
    maxWidth: Dp,
    maxHeight: Dp
): AdaptiveModalButtonMetrics {
    return remember(maxWidth, maxHeight) {
        calculateAdaptiveModalButtonMetrics(
            maxWidth = maxWidth,
            maxHeight = maxHeight
        )
    }
}

fun calculateAdaptiveTimerMetrics(
    maxWidth: Dp,
    maxHeight: Dp,
    density: Density,
    radialScaleFactor: Float = 1.06f
): AdaptiveTimerMetrics {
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

    return AdaptiveTimerMetrics(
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

fun calculateAdaptiveModalButtonMetrics(
    maxWidth: Dp,
    maxHeight: Dp
): AdaptiveModalButtonMetrics {
    val isCompact = maxWidth < 360.dp || maxHeight < 520.dp
    val isLarge = maxWidth >= 600.dp && maxHeight >= 600.dp

    return when {
        isCompact -> AdaptiveModalButtonMetrics(
            chipMinHeight = 34.dp,
            chipHorizontalMargin = 4.dp,
            chipVerticalMargin = 4.dp,
            chipInnerHorizontalPadding = 10.dp,
            rowSpacing = 6.dp,
            fontSize = 12.sp
        )
        isLarge -> AdaptiveModalButtonMetrics(
            chipMinHeight = 38.dp,
            chipHorizontalMargin = 6.dp,
            chipVerticalMargin = 6.dp,
            chipInnerHorizontalPadding = 12.dp,
            rowSpacing = 8.dp,
            fontSize = 16.sp
        )
        else -> AdaptiveModalButtonMetrics(
            chipMinHeight = 36.dp,
            chipHorizontalMargin = 4.dp,
            chipVerticalMargin = 4.dp,
            chipInnerHorizontalPadding = 12.dp,
            rowSpacing = 4.dp,
            fontSize = 14.sp
        )
    }
}

fun calculateAdaptiveHomePadding(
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
