package com.literandltx.betime.ui.screens.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowHeightSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.literandltx.betime.R
import com.literandltx.betime.data.preferences.AppThemeMode
import com.literandltx.betime.data.preferences.AppThemeModeProvider
import com.literandltx.betime.ui.shared.window.WindowInfo
import com.literandltx.betime.ui.shared.window.iconSize
import com.literandltx.betime.ui.theme.TimerTheme
import com.literandltx.betime.util.TimerConstants
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

enum class RadialAction(val sectorIndex: Int?) {
    TOP(0),
    RIGHT(1),
    BOTTOM(2),
    LEFT(3),
    CENTER(null),
    SINGLE_CLICK(null),
    DOUBLE_CLICK(null);

    companion object {
        fun fromIndex(index: Int?): RadialAction {
            return entries.find { it.sectorIndex == index } ?: CENTER
        }
    }
}

data class RadialMenuItem(
    val action: RadialAction,
    val content: @Composable (isSelected: Boolean) -> Unit
)

@Composable
internal fun TimerRadialMenuOverlay(
    boxCenter: Offset,
    activeSectorIndex: Int?,
    outerRadius: Float,
    innerRadius: Float,
    sectorDividerWidth: Float,
    menuItems: List<RadialMenuItem>
) {
    val totalSectors = menuItems.size
    if (totalSectors == 0) return

    val sweepAngle = 360f / totalSectors
    val midRadius = (innerRadius + outerRadius) / 2f
    val ringBandPx = (outerRadius - innerRadius).coerceAtLeast(48f)
    val itemSize = with(LocalDensity.current) {
        (ringBandPx * 0.72f).toDp().coerceIn(40.dp, 72.dp)
    }

    val backgroundColor = MaterialTheme.colorScheme.surface
    val primaryContainerColor = MaterialTheme.colorScheme.primaryContainer
    val surfaceVariantColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f)

    Box(modifier = Modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRadialMenuCanvas(
                boxCenter = boxCenter,
                activeSectorIndex = activeSectorIndex,
                outerRadius = outerRadius,
                innerRadius = innerRadius,
                sectorDividerWidth = sectorDividerWidth,
                totalSectors = totalSectors,
                sweepAngle = sweepAngle,
                backgroundColor = backgroundColor,
                primaryContainerColor = primaryContainerColor,
                surfaceVariantColor = surfaceVariantColor
            )
        }

        RadialMenuSectorItems(
            boxCenter = boxCenter,
            activeSectorIndex = activeSectorIndex,
            midRadius = midRadius,
            sweepAngle = sweepAngle,
            itemSize = itemSize,
            menuItems = menuItems
        )
    }
}

private fun DrawScope.drawRadialMenuCanvas(
    boxCenter: Offset,
    activeSectorIndex: Int?,
    outerRadius: Float,
    innerRadius: Float,
    sectorDividerWidth: Float,
    totalSectors: Int,
    sweepAngle: Float,
    backgroundColor: Color,
    primaryContainerColor: Color,
    surfaceVariantColor: Color
) {
    val topLeft = Offset(boxCenter.x - outerRadius, boxCenter.y - outerRadius)
    val arcSize = Size(outerRadius * 2f, outerRadius * 2f)

    for (index in 0 until totalSectors) {
        val startAngle = (index * sweepAngle) - 90f - (sweepAngle / 2f)
        val sectorColor = if (activeSectorIndex == index) {
            primaryContainerColor
        } else {
            surfaceVariantColor
        }

        drawArc(
            color = sectorColor,
            startAngle = startAngle,
            sweepAngle = sweepAngle,
            useCenter = true,
            topLeft = topLeft,
            size = arcSize,
            style = Fill
        )
    }

    if (sectorDividerWidth > 0f) {
        for (index in 0 until totalSectors) {
            val angleDeg = (index * sweepAngle) - 90f - (sweepAngle / 2f)
            drawLine(
                color = backgroundColor,
                start = pointOnCircle(center = boxCenter, radius = innerRadius, angleDeg = angleDeg),
                end = pointOnCircle(center = boxCenter, radius = outerRadius, angleDeg = angleDeg),
                strokeWidth = sectorDividerWidth
            )
        }
    }

    drawCircle(
        color = backgroundColor,
        radius = innerRadius,
        center = boxCenter
    )
}

@Composable
private fun RadialMenuSectorItems(
    boxCenter: Offset,
    activeSectorIndex: Int?,
    midRadius: Float,
    sweepAngle: Float,
    itemSize: Dp,
    menuItems: List<RadialMenuItem>
) {
    menuItems.forEachIndexed { index, item ->
        val angleDeg = (index * sweepAngle) - 90f
        val itemCenter = pointOnCircle(
            center = boxCenter,
            radius = midRadius,
            angleDeg = angleDeg
        )
        val isSelected = activeSectorIndex == index

        Box(
            modifier = Modifier
                .offset {
                    val halfSizePx = (itemSize / 2).toPx()
                    IntOffset(
                        x = (itemCenter.x - halfSizePx).roundToInt(),
                        y = (itemCenter.y - halfSizePx).roundToInt()
                    )
                }
                .size(itemSize),
            contentAlignment = Alignment.Center
        ) {
            item.content(isSelected)
        }
    }
}

@Composable
fun TimerRadialSectorTop(
    windowInfo: WindowInfo,
    isSelected: Boolean
) {
    SectorContent(
        windowInfo = windowInfo,
        icon = Icons.Default.Add,
        label = stringResource(R.string.addMinuteTimerAction),
        isSelected = isSelected
    )
}

@Composable
fun TimerRadialSectorRight(
    windowInfo: WindowInfo,
    isSelected: Boolean
) {
    SectorContent(
        windowInfo = windowInfo,
        icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
        label = stringResource(R.string.finishTimerAction),
        isSelected = isSelected
    )
}

@Composable
fun TimerRadialSectorBottom(
    windowInfo: WindowInfo,
    isSelected: Boolean
) {
    SectorContent(
        windowInfo = windowInfo,
        icon = Icons.Default.Close,
        label = stringResource(R.string.closeTimerAction),
        isSelected = isSelected
    )
}

@Composable
fun TimerRadialSectorLeft(
    windowInfo: WindowInfo,
    isSelected: Boolean
) {
    SectorContent(
        windowInfo = windowInfo,
        icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
        label = stringResource(R.string.resetTimerAction),
        isSelected = isSelected
    )
}

@Composable
fun SectorContent(
    windowInfo: WindowInfo,
    icon: ImageVector,
    label: String,
    isSelected: Boolean
) {
    val tintColor = if (isSelected) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tintColor,
            modifier = Modifier.size(windowInfo.iconSize())
        )
        Text(
            text = label,
            color = tintColor,
            style = MaterialTheme.typography.labelSmall
        )
    }
}

private fun pointOnCircle(
    center: Offset,
    radius: Float,
    angleDeg: Float
): Offset {
    val rad = Math.toRadians(angleDeg.toDouble())
    return Offset(
        x = center.x + (radius * cos(rad)).toFloat(),
        y = center.y + (radius * sin(rad)).toFloat()
    )
}

@Preview(group = "Timer States", name = "Radial Menu Overlay Preview", showBackground = true, backgroundColor = 0xFF141416)
@Composable
private fun CountdownTimerRadialMenuPreview(
    @PreviewParameter(AppThemeModeProvider::class) themeMode: AppThemeMode
) {
    TimerTheme(themeMode = themeMode) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.background
        ) {
            Box(
                modifier = Modifier
                    .size(320.dp)
                    .padding(dimensionResource(R.dimen.padding_content_horizontal)),
                contentAlignment = Alignment.Center
            ) {
                val windowInfo = WindowInfo(
                    widthSizeClass = WindowWidthSizeClass.Compact,
                    heightSizeClass = WindowHeightSizeClass.Medium,
                    isLandscape = false,
                    isImeVisible = false
                )

                val menuItems = listOf(
                    RadialMenuItem(RadialAction.TOP) { isSelected ->
                        TimerRadialSectorTop(windowInfo, isSelected)
                    },
                    RadialMenuItem(RadialAction.RIGHT) { isSelected ->
                        TimerRadialSectorRight(windowInfo, isSelected)
                    },
                    RadialMenuItem(RadialAction.BOTTOM) { isSelected ->
                        TimerRadialSectorBottom(windowInfo, isSelected)
                    },
                    RadialMenuItem(RadialAction.LEFT) { isSelected ->
                        TimerRadialSectorLeft(windowInfo, isSelected )
                    }
                )

                TimerRadialMenuOverlay(
                    boxCenter = Offset(400f, 400f),
                    activeSectorIndex = 0,
                    outerRadius = TimerConstants.RADIAL_OUTER_RADIUS,
                    innerRadius = TimerConstants.RADIAL_INNER_RADIUS,
                    sectorDividerWidth = TimerConstants.RADIAL_DIVIDER_WIDTH,
                    menuItems = menuItems
                )
            }
        }
    }
}
