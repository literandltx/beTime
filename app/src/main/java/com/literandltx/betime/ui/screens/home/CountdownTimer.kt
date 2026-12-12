package com.literandltx.betime.ui.screens.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowHeightSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.literandltx.betime.R
import com.literandltx.betime.data.preferences.AppThemeMode
import com.literandltx.betime.data.preferences.AppThemeModeProvider
import com.literandltx.betime.ui.shared.HourglassIcon
import com.literandltx.betime.ui.shared.window.WindowInfo
import com.literandltx.betime.ui.shared.window.iconSize
import com.literandltx.betime.ui.theme.TimerTheme
import com.literandltx.betime.util.TimerConstants
import com.literandltx.betime.util.formatTime
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun CountdownTimer(
    timeLeft: Int,
    totalTimeSeconds: Int,
    windowInfo: WindowInfo,
    timerSettings: HomeTimerSettings,
    modifier: Modifier = Modifier,
    isRunning: Boolean = false,
    onPauseToggle: () -> Unit = {},
    onReset: () -> Unit = {},
    onSwipeLeft: () -> Unit = {},
    onSwipeRight: () -> Unit = {},
    onSwipeTop: () -> Unit = {},
    onSwipeBottom: () -> Unit = {},
    onMenuVisibilityChanged: (Boolean) -> Unit = {}
) {
    val scaleController = rememberTimerScaleController()
    val startIndicatorController = rememberTimerStartIndicatorController(isEnabled = timerSettings.isStartIconEnabled)
    val animatedProgress = rememberTimerProgress(
        timeLeft = timeLeft,
        totalTimeSeconds = totalTimeSeconds,
        isRunning = isRunning
    )

    var isMenuVisible by remember { mutableStateOf(false) }
    var boxCenter by remember { mutableStateOf(Offset.Zero) }
    var activeSectorIndex by remember { mutableStateOf<Int?>(null) }
    var currentSectorIndex by remember { mutableStateOf<Int?>(null) }

    val menuItems = rememberTimerRadialMenuItems(windowInfo)
    val iconSize = windowInfo.iconSize()

    val totalSectors = menuItems.size
    val horizontalPadding = dimensionResource(R.dimen.padding_content_horizontal)
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    LaunchedEffect(isMenuVisible) {
        onMenuVisibilityChanged(isMenuVisible)
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { size ->
                boxCenter = Offset(size.width / 2f, size.height / 2f)
            },
        contentAlignment = Alignment.Center
    ) {
        val timerMetrics = rememberAdaptiveLayoutMetrics(
            maxWidth = maxWidth,
            maxHeight = maxHeight,
            windowInfo = windowInfo,
            horizontalPadding = horizontalPadding,
            statusBarTop = statusBarTop,
            navBarBottom = navBarBottom,
            radialScaleFactor = 1.06f
        ).timer
        val timerFontSize = rememberTimerFontSize(containerSize = timerMetrics.containerSize)

        Box(
            modifier = Modifier
                .size(timerMetrics.containerSize)
                .pointerInput(
                    totalSectors,
                    timerSettings.isDoubleClickEnabled,
                    timerSettings.isSwipeBottomEnabled,
                    timerMetrics.radialDeadzoneRadiusPx
                ) {
                    var lastTapTime = 0L
                    val touchSlop = 12.dp.toPx()
                    val swipeDownThreshold = 48.dp.toPx()
                    val localCenter = Offset(size.width / 2f, size.height / 2f)

                    awaitPointerEventScope {
                        while (true) {
                            val downEvent = awaitFirstDown()
                            val downPosition = downEvent.position

                            val pressState = waitForLongPressOrEarlyRelease(
                                downPosition = downPosition,
                                touchSlop = touchSlop,
                                longPressTimeoutMs = TimerConstants.LONG_PRESS_TIMEOUT_MS
                            )

                            if (pressState.longPressReached) {
                                isMenuVisible = true
                                currentSectorIndex = null
                                activeSectorIndex = null

                                val selectedIndex = trackRadialMenuSelection(
                                    center = localCenter,
                                    totalSectors = totalSectors,
                                    deadzoneRadius = timerMetrics.radialDeadzoneRadiusPx
                                ) { index ->
                                    currentSectorIndex = index
                                    activeSectorIndex = index
                                }

                                if (selectedIndex != null) {
                                    when (RadialAction.fromIndex(selectedIndex)) {
                                        RadialAction.TOP -> onSwipeTop()
                                        RadialAction.RIGHT -> onSwipeRight()
                                        RadialAction.BOTTOM -> {}
                                        RadialAction.LEFT -> onSwipeLeft()
                                        else -> {}
                                    }
                                }

                                isMenuVisible = false
                                currentSectorIndex = null
                                activeSectorIndex = null
                            } else if (pressState.releasedBeforeLongPress) {
                                handleQuickGesture(
                                    downPosition = downPosition,
                                    releasePosition = pressState.currentPosition,
                                    hasMovedSignificantly = pressState.hasMovedSignificantly,
                                    swipeDownThreshold = swipeDownThreshold,
                                    isDoubleClickEnabled = timerSettings.isDoubleClickEnabled,
                                    isSwipeBottomEnabled = timerSettings.isSwipeBottomEnabled,
                                    lastTapTime = lastTapTime,
                                    onLastTapTimeChanged = { lastTapTime = it },
                                    onPrimaryClick = {
                                        scaleController.animateClick()
                                        startIndicatorController.trigger()
                                        onPauseToggle()
                                    },
                                    onDoubleClickReset = {
                                        scaleController.animateSecondaryAction()
                                        onReset()
                                    },
                                    onSwipeRight = {
                                        scaleController.animateSecondaryAction()
                                        onSwipeRight()
                                    },
                                    onSwipeBottom = {
                                        scaleController.animateSecondaryAction()
                                        onSwipeBottom()
                                    }
                                )
                            }
                        }
                    }
                }
                .blur(if (isMenuVisible) TimerConstants.TIMER_BLUR_RADIUS_DP.dp else 0.dp),
            contentAlignment = Alignment.Center
        ) {
            TimerProgressRing(
                animatedProgress = animatedProgress,
                isRunning = isRunning,
                isDotEnabled = timerSettings.isDotEnabled,
                timeLeft = timeLeft,
                totalTimeSeconds = totalTimeSeconds,
                ringSize = timerMetrics.ringSize,
                ringPadding = timerMetrics.ringPadding,
                strokeWidth = timerMetrics.ringStrokeWidth
            )

            TimerDisplay(
                timeLeft = timeLeft,
                fontSize = timerFontSize,
                scale = scaleController.scale,
                isRunning = isRunning,
                isNotActive = timeLeft == totalTimeSeconds || timeLeft <= 0,
                isHintsEnabled = timerSettings.isHintsEnabled,
                isMenuVisible = isMenuVisible
            )
        }

        TimerStartIndicator(
            isVisible = startIndicatorController.isVisible,
            alpha = startIndicatorController.alpha,
            size = iconSize,
            offsetY = timerMetrics.startIndicatorOffsetY
        )

        if (isMenuVisible && boxCenter != Offset.Zero) {
            TimerRadialMenuOverlay(
                boxCenter = boxCenter,
                activeSectorIndex = activeSectorIndex,
                outerRadius = timerMetrics.radialOuterRadiusPx,
                innerRadius = timerMetrics.radialInnerRadiusPx,
                sectorDividerWidth = timerMetrics.radialDividerWidthPx,
                menuItems = menuItems
            )
        }
    }
}

@Composable
internal fun TimerDisplay(
    timeLeft: Int,
    fontSize: TextUnit,
    scale: Float,
    isRunning: Boolean,
    isNotActive: Boolean,
    isHintsEnabled: Boolean,
    isMenuVisible: Boolean,
    modifier: Modifier = Modifier
) {
    val isPaused = !isRunning && !isNotActive
    val isReallyNotActive = !isRunning && (isNotActive || timeLeft == 0)

    val infiniteTransition = rememberInfiniteTransition(label = "PauseAlphaTransition")
    val alphaAnim by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = TimerConstants.PAUSE_PULSE_DURATION_MS,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "PauseAlphaAnim"
    )

    val currentAlpha = if (isMenuVisible) 0f else if (isPaused) alphaAnim else 1f

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier.graphicsLayer(
            scaleX = scale,
            scaleY = scale
        )
    ) {
        Text(
            text = formatTime(totalSeconds = timeLeft),
            style = MaterialTheme.typography.displayLarge.copy(
                fontSize = fontSize,
                fontWeight = FontWeight.Light,
                fontFeatureSettings = "tnum"
            ),
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.alpha(currentAlpha)
        )

        if (isHintsEnabled) {
            val hintText = when {
                isReallyNotActive -> stringResource(R.string.clickToStartTimerHint)
                isRunning -> stringResource(R.string.clickToPauseTimerHint)
                else -> stringResource(R.string.clickToResumeTimerHint)
            }

            Text(
                text = hintText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .padding(top = dimensionResource(R.dimen.padding_small))
                    .alpha(currentAlpha)
            )
        }
    }
}

@Composable
internal fun TimerProgressRing(
    animatedProgress: Float,
    isRunning: Boolean,
    isDotEnabled: Boolean,
    timeLeft: Int,
    totalTimeSeconds: Int,
    modifier: Modifier = Modifier,
    ringSize: Dp = 260.dp,
    ringPadding: Dp = 12.dp,
    strokeWidth: Dp = 2.dp
) {
    val trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
    val progressColor = MaterialTheme.colorScheme.primary
    val activeDotColor = MaterialTheme.colorScheme.primary
    val pausedDotColor = Color(0xFFE91E63)

    val isNotActiveOrPaused = !isRunning && (timeLeft == totalTimeSeconds || timeLeft <= 0)

    Canvas(
        modifier = modifier
            .size(ringSize)
            .padding(ringPadding)
    ) {
        val strokeWidthPx = strokeWidth.toPx()
        val diameter = size.minDimension
        val radius = (diameter - strokeWidthPx) / 2f

        drawCircle(
            color = trackColor,
            radius = radius,
            style = Stroke(
                width = strokeWidthPx,
                cap = StrokeCap.Round
            )
        )

        val elapsedFraction = 1f - animatedProgress
        val startAngle = -90f + (360f * elapsedFraction)
        val sweepAngle = 360f * animatedProgress

        drawArc(
            color = progressColor,
            startAngle = startAngle,
            sweepAngle = sweepAngle,
            useCenter = false,
            style = Stroke(
                width = strokeWidthPx,
                cap = StrokeCap.Round
            )
        )

        if (isDotEnabled && !isNotActiveOrPaused) {
            val currentAngleRad = Math.toRadians(startAngle.toDouble())
            val centerX = center.x
            val centerY = center.y

            val dotRadius = radius + (strokeWidthPx * 0.5f)

            val dotX = centerX + (dotRadius * cos(currentAngleRad)).toFloat()
            val dotY = centerY + (dotRadius * sin(currentAngleRad)).toFloat()

            val dotColor = if (isRunning) activeDotColor else pausedDotColor

            drawCircle(
                color = dotColor,
                radius = strokeWidthPx,
                center = Offset(dotX, dotY)
            )
        }
    }
}

@Composable
internal fun TimerStartIndicator(
    isVisible: Boolean,
    alpha: Float,
    size: Dp,
    modifier: Modifier = Modifier,
    offsetY: Dp = (-60).dp
) {
    if (isVisible) {
        Box(
            modifier = modifier,
            contentAlignment = Alignment.TopCenter
        ) {
            HourglassIcon(
                tint = MaterialTheme.colorScheme.primary,
                size = size,
                contentDescription = null,
                modifier = Modifier
                    .offset(y = offsetY)
                    .alpha(alpha)
            )
        }
    }
}

@Composable
private fun rememberTimerProgress(
    timeLeft: Int,
    totalTimeSeconds: Int,
    isRunning: Boolean
): Float {
    val safeTotal = totalTimeSeconds.coerceAtLeast(1)
    val fraction = (timeLeft.toFloat() / safeTotal.toFloat()).coerceIn(0f, 1f)
    val progressAnim = remember { Animatable(fraction) }

    LaunchedEffect(isRunning, timeLeft, totalTimeSeconds) {
        if (totalTimeSeconds <= 0) {
            progressAnim.snapTo(1f)
            return@LaunchedEffect
        }

        if (isRunning) {
            progressAnim.snapTo(fraction)
            val remainingMs = (timeLeft * 1000L).coerceAtLeast(0L)
            if (remainingMs > 0L) {
                progressAnim.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(
                        durationMillis = remainingMs.toInt(),
                        easing = LinearEasing
                    )
                )
            }
        } else {
            progressAnim.stop()
            if (timeLeft <= 0) {
                progressAnim.snapTo(0f)
                progressAnim.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = TimerConstants.TIMER_FINISH_SWEEP_DURATION_MS,
                        easing = LinearEasing
                    )
                )
            } else {
                progressAnim.snapTo(fraction)
            }
        }
    }

    return progressAnim.value
}

@Composable
private fun rememberTimerScaleController(): TimerScaleController {
    val scaleAnim = remember { Animatable(1f) }
    val coroutineScope = rememberCoroutineScope()

    return remember(coroutineScope) {
        TimerScaleController(
            scaleAnim = scaleAnim,
            coroutineScope = coroutineScope
        )
    }
}

@Composable
private fun rememberTimerStartIndicatorController(
    isEnabled: Boolean
): TimerStartIndicatorController {
    val coroutineScope = rememberCoroutineScope()
    val alphaAnim = remember { Animatable(0f) }
    var isVisible by remember { mutableStateOf(false) }
    val currentEnabled by rememberUpdatedState(isEnabled)

    return remember(coroutineScope) {
        TimerStartIndicatorController(
            alphaAnim = alphaAnim,
            coroutineScope = coroutineScope,
            isEnabled = { currentEnabled },
            setVisible = { isVisible = it },
            readVisible = { isVisible }
        )
    }
}

@Composable
private fun rememberTimerRadialMenuItems(
    windowInfo: WindowInfo
): List<RadialMenuItem> {
    return remember {
        listOf(
            RadialMenuItem(RadialAction.TOP) { isSelected ->
                TimerRadialSectorTop(
                    windowInfo = windowInfo,
                    isSelected = isSelected
                )
            },
            RadialMenuItem(RadialAction.RIGHT) { isSelected ->
                TimerRadialSectorRight(
                    windowInfo = windowInfo,
                    isSelected = isSelected
                )
            },
            RadialMenuItem(RadialAction.BOTTOM) { isSelected ->
                TimerRadialSectorBottom(
                    windowInfo = windowInfo,
                    isSelected = isSelected
                )
            },
            RadialMenuItem(RadialAction.LEFT) { isSelected ->
                TimerRadialSectorLeft(
                    windowInfo = windowInfo,
                    isSelected = isSelected
                )
            }
        )
    }
}

@Composable
private fun rememberTimerFontSize(containerSize: Dp): TextUnit {
    val density = LocalDensity.current
    return remember(containerSize, density) {
        val rawPx = with(density) { (containerSize * 0.15f).toPx() }
        val minPx = with(density) { 36.dp.toPx() }
        val maxPx = with(density) { 96.dp.toPx() }
        val clampedPx = rawPx.coerceIn(minPx, maxPx)

        with(density) { clampedPx.toSp() }
    }
}

private class TimerStartIndicatorController(
    private val alphaAnim: Animatable<Float, *>,
    private val coroutineScope: CoroutineScope,
    private val isEnabled: () -> Boolean,
    private val setVisible: (Boolean) -> Unit,
    private val readVisible: () -> Boolean
) {
    val isVisible: Boolean
        get() = isEnabled() && readVisible()

    val alpha: Float
        get() = alphaAnim.value

    fun trigger() {
        if (!isEnabled()) return
        setVisible(true)
        coroutineScope.launch {
            alphaAnim.snapTo(1f)
            delay(TimerConstants.TIMER_ICON_VISIBLE_DURATION_MS.milliseconds)
            alphaAnim.animateTo(
                targetValue = 0f,
                animationSpec = tween(
                    durationMillis = TimerConstants.TIMER_ICON_FADE_OUT_DURATION_MS,
                    easing = LinearEasing
                )
            )
            setVisible(false)
        }
    }
}

private class TimerScaleController(
    private val scaleAnim: Animatable<Float, *>,
    private val coroutineScope: CoroutineScope
) {
    val scale: Float
        get() = scaleAnim.value

    fun animateClick() {
        animateScale(
            targetValue = TimerConstants.CLICK_SCALE_IN_TARGET,
            inDurationMs = TimerConstants.CLICK_SCALE_ANIMATION_IN_DURATION_MS,
            outDurationMs = TimerConstants.CLICK_SCALE_ANIMATION_OUT_DURATION_MS
        )
    }

    fun animateSecondaryAction() {
        animateScale(
            targetValue = TimerConstants.DOUBLE_CLICK_SCALE_TARGET,
            inDurationMs = TimerConstants.DOUBLE_CLICK_SCALE_IN_DURATION_MS,
            outDurationMs = TimerConstants.DOUBLE_CLICK_SCALE_OUT_DURATION_MS
        )
    }

    private fun animateScale(
        targetValue: Float,
        inDurationMs: Int,
        outDurationMs: Int
    ) {
        coroutineScope.launch {
            scaleAnim.animateTo(
                targetValue = targetValue,
                animationSpec = tween(
                    durationMillis = inDurationMs,
                    easing = FastOutLinearInEasing
                )
            )
            scaleAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = outDurationMs,
                    easing = LinearEasing
                )
            )
        }
    }
}

private fun calculateRadialSectorIndex(
    pointerPosition: Offset,
    center: Offset,
    totalSectors: Int,
    deadzoneRadius: Float = TimerConstants.RADIAL_DEADZONE_RADIUS
): Int? {
    if (totalSectors <= 0) return null

    val dx = pointerPosition.x - center.x
    val dy = pointerPosition.y - center.y
    if (hypot(dx, dy) <= deadzoneRadius) return null

    var angle = atan2(dy, dx) * (180.0 / Math.PI)
    angle += 90.0
    if (angle < 0.0) {
        angle += 360.0
    }
    angle = (angle + 45.0) % 360.0

    val sweepAngle = 360.0 / totalSectors
    return (angle / sweepAngle).toInt() % totalSectors
}

private suspend fun AwaitPointerEventScope.trackRadialMenuSelection(
    center: Offset,
    totalSectors: Int,
    deadzoneRadius: Float = TimerConstants.RADIAL_DEADZONE_RADIUS,
    onSectorChanged: (Int?) -> Unit
): Int? {
    var selectedSectorIndex: Int? = null
    onSectorChanged(null)

    return try {
        while (true) {
            val event = awaitPointerEvent()
            val change = event.changes.firstOrNull()

            if (change != null) {
                selectedSectorIndex = calculateRadialSectorIndex(
                    pointerPosition = change.position,
                    center = center,
                    totalSectors = totalSectors,
                    deadzoneRadius = deadzoneRadius
                )
                onSectorChanged(selectedSectorIndex)
            }

            if (!event.changes.any { it.pressed }) break
        }
        selectedSectorIndex
    } catch (_: Exception) {
        null
    }
}

private data class LongPressWaitResult(
    val longPressReached: Boolean,
    val releasedBeforeLongPress: Boolean,
    val currentPosition: Offset,
    val hasMovedSignificantly: Boolean
)

private suspend fun AwaitPointerEventScope.waitForLongPressOrEarlyRelease(
    downPosition: Offset,
    touchSlop: Float,
    longPressTimeoutMs: Long
): LongPressWaitResult {
    var releasedBeforeLongPress = false
    var currentPosition = downPosition
    var hasMovedSignificantly = false

    val finishedBeforeTimeout = withTimeoutOrNull(longPressTimeoutMs) {
        while (true) {
            val event = awaitPointerEvent()
            val change = event.changes.firstOrNull() ?: break
            currentPosition = change.position

            if (hypot(
                    currentPosition.x - downPosition.x,
                    currentPosition.y - downPosition.y
                ) > touchSlop
            ) {
                hasMovedSignificantly = true
            }

            if (!change.pressed) {
                releasedBeforeLongPress = true
                break
            }
        }
        releasedBeforeLongPress
    }

    return LongPressWaitResult(
        longPressReached = finishedBeforeTimeout == null,
        releasedBeforeLongPress = releasedBeforeLongPress,
        currentPosition = currentPosition,
        hasMovedSignificantly = hasMovedSignificantly
    )
}

private suspend fun AwaitPointerEventScope.handleQuickGesture(
    downPosition: Offset,
    releasePosition: Offset,
    hasMovedSignificantly: Boolean,
    swipeDownThreshold: Float,
    isDoubleClickEnabled: Boolean,
    isSwipeBottomEnabled: Boolean,
    lastTapTime: Long,
    onLastTapTimeChanged: (Long) -> Unit,
    onPrimaryClick: () -> Unit,
    onDoubleClickReset: () -> Unit,
    onSwipeRight: () -> Unit,
    onSwipeBottom: () -> Unit
) {
    if (hasMovedSignificantly) {
        val dx = releasePosition.x - downPosition.x
        val dy = releasePosition.y - downPosition.y

        if (isSwipeBottomEnabled && dy > swipeDownThreshold && dy > abs(dx)) {
            onSwipeBottom()
            onLastTapTimeChanged(0L)
        }
        return
    }

    if (!isDoubleClickEnabled) {
        onPrimaryClick()
        return
    }

    val now = System.currentTimeMillis()
    if (now - lastTapTime < TimerConstants.DOUBLE_CLICK_TIMEOUT_MS) {
        onDoubleClickReset()
        onLastTapTimeChanged(0L)
        return
    }

    onLastTapTimeChanged(now)
    val secondDown = withTimeoutOrNull(TimerConstants.DOUBLE_CLICK_TIMEOUT_MS) {
        awaitFirstDown(false)
    }

    if (secondDown != null) {
        onSwipeRight()
        onLastTapTimeChanged(0L)
        try {
            withTimeoutOrNull(TimerConstants.DOUBLE_CLICK_TIMEOUT_MS) {
                while (true) {
                    val event = awaitPointerEvent()
                    if (!event.changes.any { it.pressed }) break
                }
            }
        } catch (_: Exception) {
        }
    } else {
        onPrimaryClick()
    }
}

@Preview(group = "Timer States", name = "Default State", showBackground = true)
@Composable
private fun CountdownTimerDefaultPreview(
    @PreviewParameter(AppThemeModeProvider::class) themeMode: AppThemeMode
) {
    TimerTheme(themeMode = themeMode) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.background
        ) {
            Box(
                modifier = Modifier.padding(dimensionResource(R.dimen.padding_content_horizontal)),
                contentAlignment = Alignment.Center
            ) {
                CountdownTimer(
                    timeLeft = 1500,
                    totalTimeSeconds = 1800,
                    windowInfo = WindowInfo(
                        widthSizeClass = WindowWidthSizeClass.Compact,
                        heightSizeClass = WindowHeightSizeClass.Medium,
                        isLandscape = false,
                        isImeVisible = false
                    ),
                    timerSettings = HomeTimerSettings(),
                )
            }
        }
    }
}
