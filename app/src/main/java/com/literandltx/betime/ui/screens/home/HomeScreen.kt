package com.literandltx.betime.ui.screens.home

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsIgnoringVisibility
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsIgnoringVisibility
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.windowsizeclass.WindowHeightSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.literandltx.betime.R
import com.literandltx.betime.data.model.Label
import com.literandltx.betime.data.model.LabelWithColor
import com.literandltx.betime.data.model.TimerOption
import com.literandltx.betime.data.preferences.AppThemeMode
import com.literandltx.betime.data.preferences.AppThemeModeProvider
import com.literandltx.betime.ui.AppViewModelProvider
import com.literandltx.betime.ui.screens.settings.SettingsViewModel
import com.literandltx.betime.ui.shared.GenericModal
import com.literandltx.betime.ui.shared.LabelIconTextButton
import com.literandltx.betime.ui.shared.SelectableChip
import com.literandltx.betime.ui.shared.TimerIconButton
import com.literandltx.betime.ui.shared.window.WindowInfo
import com.literandltx.betime.ui.shared.window.iconSize
import com.literandltx.betime.ui.shared.window.rememberWindowInfo
import com.literandltx.betime.ui.theme.TimerTheme
import com.literandltx.betime.util.DEFAULT_INITIAL_TIME_SECONDS
import com.literandltx.betime.util.SECONDS_PER_MINUTE
import com.literandltx.betime.ui.shared.sampleLabelsWithColor
import com.literandltx.betime.ui.shared.sampleTimerOptions

private enum class ModalType {
    NONE, TIMERS, LABELS
}

data class HomeTimerSettings(
    val isTimerButtonEnabled: Boolean = false,
    val isLabelButtonEnabled: Boolean = false,
    val isDotEnabled: Boolean = true,
    val isHintsEnabled: Boolean = true,
    val isStartIconEnabled: Boolean = true,
    val isDoubleClickEnabled: Boolean = true,
    val isSwipeBottomEnabled: Boolean = true
)

@Composable
fun HomeScreen(
    onMenuVisibilityChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    homeViewModel: HomeViewModel = viewModel(factory = AppViewModelProvider.Factory),
    settingsViewModel: SettingsViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by homeViewModel.homeUiState.collectAsState()
    val timerState by homeViewModel.timerState.collectAsState()
    val isFocusMode by homeViewModel.isFocusMode.collectAsState()

    val windowInfo = rememberWindowInfo()
    val timerSettings = rememberHomeTimerSettings(settingsViewModel = settingsViewModel)

    val initialTimeSeconds =
        uiState.activePreset?.timerOption?.value?.times(SECONDS_PER_MINUTE)
            ?: DEFAULT_INITIAL_TIME_SECONDS

    LaunchedEffect(initialTimeSeconds) {
        homeViewModel.updateTimerDuration(initialTimeSeconds)
    }

    TimerLifecycleEffects(
        onStop = { homeViewModel.onAppBackgrounded() },
        onStart = { homeViewModel.onAppForegrounded() }
    )

    HomeScreenContent(
        uiState = uiState,
        windowInfo = windowInfo,
        timerState = timerState,
        isFocusMode = isFocusMode,
        timerSettings = timerSettings,
        onTimerToggle = { homeViewModel.toggleTimer() },
        onTimerReset = { homeViewModel.resetTimer() },
        onAddMinute = { homeViewModel.addMinute() },
        onFinishSession = { homeViewModel.finishCurrentSession() },
        onLabelSelected = { homeViewModel.setAsActive(it) },
        onTimerSelected = { homeViewModel.setAsActive(it) },
        onMenuVisibilityChanged = onMenuVisibilityChanged,
        modifier = modifier
    )
}

@Composable
fun HomeScreenContent(
    uiState: HomeUiState,
    windowInfo: WindowInfo,
    timerSettings: HomeTimerSettings,
    modifier: Modifier = Modifier,
    timerState: TimerUiState = TimerUiState(),
    isFocusMode: Boolean = false,
    onTimerToggle: () -> Unit = {},
    onTimerReset: () -> Unit = {},
    onAddMinute: () -> Unit = {},
    onFinishSession: () -> Unit = {},
    onLabelSelected: (Label) -> Unit = {},
    onTimerSelected: (TimerOption) -> Unit = {},
    onMenuVisibilityChanged: (Boolean) -> Unit = {}
) {
    var currentModal by remember { mutableStateOf(ModalType.NONE) }

    val activeLabel = uiState.activePreset?.label
    val activeTimer = uiState.activePreset?.timerOption
    val isModalOpen = currentModal != ModalType.NONE
    val horizontalPadding = dimensionResource(R.dimen.padding_content_horizontal)

    val statusBarTop = WindowInsets.statusBarsIgnoringVisibility.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBarsIgnoringVisibility.asPaddingValues().calculateBottomPadding()

    ImmersiveModeEffect(enabled = isFocusMode && !isModalOpen)

    Box(modifier = modifier.fillMaxSize()) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .blur(if (isModalOpen) 20.dp else 0.dp)
        ) {
            val layoutMetrics = rememberAdaptiveLayoutMetrics(
                maxWidth = maxWidth,
                maxHeight = maxHeight,
                windowInfo = windowInfo,
                horizontalPadding = horizontalPadding,
                statusBarTop = statusBarTop,
                navBarBottom = navBarBottom
            )
            val isCompactLandscape = maxWidth > maxHeight && maxHeight < 480.dp

            if (isCompactLandscape) {
                LandscapeHomeLayout(
                    timerState = timerState,
                    activeLabel = activeLabel,
                    areControlsVisible = !isFocusMode,
                    windowInfo = windowInfo,
                    timerSettings = timerSettings,
                    contentPadding = layoutMetrics.screenPadding,
                    onTimerToggle = onTimerToggle,
                    onTimerReset = onTimerReset,
                    onAddMinute = onAddMinute,
                    onFinishSession = onFinishSession,
                    onTimersClick = { currentModal = ModalType.TIMERS },
                    onLabelsClick = { currentModal = ModalType.LABELS },
                    onMenuVisibilityChanged = onMenuVisibilityChanged
                )
            } else {
                PortraitHomeLayout(
                    timerState = timerState,
                    activeLabel = activeLabel,
                    areControlsVisible = !isFocusMode,
                    windowInfo = windowInfo,
                    timerSettings = timerSettings,
                    contentPadding = layoutMetrics.screenPadding,
                    onTimerToggle = onTimerToggle,
                    onTimerReset = onTimerReset,
                    onAddMinute = onAddMinute,
                    onFinishSession = onFinishSession,
                    onTimersClick = { currentModal = ModalType.TIMERS },
                    onLabelsClick = { currentModal = ModalType.LABELS },
                    onMenuVisibilityChanged = onMenuVisibilityChanged
                )
            }
        }

        HomeModalsProcess(
            currentModal = currentModal,
            labels = uiState.labelList,
            timers = uiState.timerOptions,
            activeLabel = activeLabel,
            activeTimer = activeTimer,
            windowInfo = windowInfo,
            onLabelSelected = onLabelSelected,
            onTimerSelected = onTimerSelected,
            onDismiss = { currentModal = ModalType.NONE }
        )
    }
}

@Composable
private fun PortraitHomeLayout(
    timerState: TimerUiState,
    activeLabel: LabelWithColor?,
    areControlsVisible: Boolean,
    windowInfo: WindowInfo,
    timerSettings: HomeTimerSettings,
    contentPadding: PaddingValues,
    onTimerToggle: () -> Unit,
    onTimerReset: () -> Unit,
    onAddMinute: () -> Unit,
    onFinishSession: () -> Unit,
    onTimersClick: () -> Unit,
    onLabelsClick: () -> Unit,
    onMenuVisibilityChanged: (Boolean) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center
        ) {
            CountdownTimer(
                timeLeft = timerState.timeLeft,
                totalTimeSeconds = timerState.totalSeconds,
                isRunning = timerState.isRunning,
                timerSettings = timerSettings,
                windowInfo = windowInfo,
                onPauseToggle = onTimerToggle,
                onReset = onTimerReset,
                onSwipeTop = onAddMinute,
                onSwipeLeft = onTimerReset,
                onSwipeRight = onFinishSession,
                onSwipeBottom = onFinishSession,
                onMenuVisibilityChanged = onMenuVisibilityChanged
            )
        }

        AnimatedVisibility(
            visible = areControlsVisible,
            enter = fadeIn(tween(400)) + expandVertically(tween(400)),
            exit = fadeOut(tween(400)) + shrinkVertically(tween(400))
        ) {
            HomeBottomControls(
                activeLabel = activeLabel,
                windowInfo = windowInfo,
                isTimerButtonEnabled = timerSettings.isTimerButtonEnabled,
                isLabelButtonEnabled = timerSettings.isLabelButtonEnabled,
                onTimersClick = onTimersClick,
                onLabelsClick = onLabelsClick
            )
        }
    }
}

@Composable
private fun LandscapeHomeLayout(
    timerState: TimerUiState,
    activeLabel: LabelWithColor?,
    areControlsVisible: Boolean,
    windowInfo: WindowInfo,
    timerSettings: HomeTimerSettings,
    contentPadding: PaddingValues,
    onTimerToggle: () -> Unit,
    onTimerReset: () -> Unit,
    onAddMinute: () -> Unit,
    onFinishSession: () -> Unit,
    onTimersClick: () -> Unit,
    onLabelsClick: () -> Unit,
    onMenuVisibilityChanged: (Boolean) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center
        ) {
            CountdownTimer(
                timeLeft = timerState.timeLeft,
                totalTimeSeconds = timerState.totalSeconds,
                isRunning = timerState.isRunning,
                windowInfo = windowInfo,
                timerSettings = timerSettings,
                onPauseToggle = onTimerToggle,
                onReset = onTimerReset,
                onSwipeTop = onAddMinute,
                onSwipeLeft = onTimerReset,
                onSwipeRight = onFinishSession,
                onSwipeBottom = onFinishSession,
                onMenuVisibilityChanged = onMenuVisibilityChanged
            )
        }

        AnimatedVisibility(
            visible = areControlsVisible,
            enter = fadeIn(tween(400)) + expandVertically(tween(400)),
            exit = fadeOut(tween(400)) + shrinkVertically(tween(400))
        ) {
            HomeBottomControls(
                activeLabel = activeLabel,
                windowInfo = windowInfo,
                isTimerButtonEnabled = timerSettings.isTimerButtonEnabled,
                isLabelButtonEnabled = timerSettings.isLabelButtonEnabled,
                onTimersClick = onTimersClick,
                onLabelsClick = onLabelsClick
            )
        }
    }
}

@Composable
fun HomeBottomControls(
    activeLabel: LabelWithColor?,
    windowInfo: WindowInfo,
    isTimerButtonEnabled: Boolean,
    isLabelButtonEnabled: Boolean,
    onTimersClick: () -> Unit,
    onLabelsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val iconSize = windowInfo.iconSize()

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isTimerButtonEnabled) {
            TimerIconButton(
                size = iconSize,
                onClick = {
                    Log.d("TimerDebug", "Timer button clicked")
                    onTimersClick()
                }
            )
        }

        if (!isTimerButtonEnabled && isLabelButtonEnabled) {
            Spacer(modifier = Modifier.weight(1f))
        }

        if (isLabelButtonEnabled) {
            LabelIconTextButton(
                label = activeLabel,
                size = iconSize,
                onClick = {
                    Log.d(
                        "TimerDebug",
                        "Label button clicked (active label: ${activeLabel?.label?.name ?: "None"})"
                    )
                    onLabelsClick()
                }
            )
        }
    }
}

@Composable
private fun HomeModalsProcess(
    currentModal: ModalType,
    labels: List<LabelWithColor>,
    timers: List<TimerOption>,
    activeLabel: LabelWithColor?,
    activeTimer: TimerOption?,
    windowInfo: WindowInfo,
    onLabelSelected: (Label) -> Unit,
    onTimerSelected: (TimerOption) -> Unit,
    onDismiss: () -> Unit
) {
    when (currentModal) {
        ModalType.LABELS -> {
            GenericModal(
                isVisible = true,
                title = stringResource(R.string.labelsHeaderTitle),
                onDismissRequest = onDismiss,
                windowInfo = windowInfo
            ) {
                LabelsModalContent(
                    labels = labels,
                    activeLabel = activeLabel?.label,
                    windowInfo = windowInfo,
                    onLabelSelected = onLabelSelected
                )
            }
        }

        ModalType.TIMERS -> {
            GenericModal(
                isVisible = true,
                title = stringResource(R.string.timersHeaderTitle),
                onDismissRequest = onDismiss,
                windowInfo = windowInfo
            ) {
                TimersModalContent(
                    timers = timers,
                    activeTimer = activeTimer,
                    windowInfo = windowInfo,
                    onTimerSelected = onTimerSelected
                )
            }
        }

        ModalType.NONE -> {}
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LabelsModalContent(
    labels: List<LabelWithColor>,
    activeLabel: Label?,
    windowInfo: WindowInfo,
    onLabelSelected: (Label) -> Unit,
    modifier: Modifier = Modifier
) {
    val visibleLabels = labels.filterNot { item -> item.label.isArchived }
    val horizontalPadding = dimensionResource(R.dimen.padding_content_horizontal)
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val layoutMetrics = rememberAdaptiveLayoutMetrics(
            maxWidth = maxWidth,
            maxHeight = maxHeight,
            windowInfo = windowInfo,
            horizontalPadding = horizontalPadding,
            statusBarTop = statusBarTop,
            navBarBottom = navBarBottom
        )
        val buttons = layoutMetrics.buttons

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(buttons.rowSpacing, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(buttons.rowSpacing, Alignment.CenterVertically)
        ) {
            visibleLabels.forEach { item ->
                Box(
                    modifier = Modifier
                        .heightIn(min = buttons.chipMinHeight)
                        .padding(
                            horizontal = buttons.chipHorizontalMargin,
                            vertical = buttons.chipVerticalMargin
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    SelectableChip(
                        text = item.label.name,
                        isSelected = item.label.id == activeLabel?.id,
                        onClick = { onLabelSelected(item.label) },
                        borderColor = item.color.composeColor,
                        modifier = Modifier.heightIn(min = buttons.chipMinHeight)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TimersModalContent(
    timers: List<TimerOption>,
    activeTimer: TimerOption?,
    windowInfo: WindowInfo,
    onTimerSelected: (TimerOption) -> Unit,
    modifier: Modifier = Modifier
) {
    val horizontalPadding = dimensionResource(R.dimen.padding_content_horizontal)
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val layoutMetrics = rememberAdaptiveLayoutMetrics(
            maxWidth = maxWidth,
            maxHeight = maxHeight,
            windowInfo = windowInfo,
            horizontalPadding = horizontalPadding,
            statusBarTop = statusBarTop,
            navBarBottom = navBarBottom
        )
        val buttons = layoutMetrics.buttons

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(buttons.rowSpacing, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(buttons.rowSpacing, Alignment.CenterVertically)
        ) {
            timers.forEach { timer ->
                Box(
                    modifier = Modifier
                        .heightIn(min = buttons.chipMinHeight)
                        .padding(
                            horizontal = buttons.chipHorizontalMargin,
                            vertical = buttons.chipVerticalMargin
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    SelectableChip(
                        text = stringResource(R.string.timerOptionFormat, timer.value),
                        isSelected = timer.id == activeTimer?.id,
                        onClick = { onTimerSelected(timer) },
                        borderColor = null,
                        modifier = Modifier.heightIn(min = buttons.chipMinHeight)
                    )
                }
            }
        }
    }
}

@Composable
private fun ImmersiveModeEffect(enabled: Boolean) {
    val view = LocalView.current

    DisposableEffect(enabled) {
        val window = view.context.findActivity()?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }

        if (enabled && controller != null) {
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.systemBars())
        }

        onDispose {
            controller?.show(WindowInsetsCompat.Type.systemBars())
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
private fun rememberHomeTimerSettings(
    settingsViewModel: SettingsViewModel
): HomeTimerSettings {
    val isTimerButtonEnabled by settingsViewModel.isBottomTimerButtonEnabled.collectAsState()
    val isLabelButtonEnabled by settingsViewModel.isBottomLabelButtonEnabled.collectAsState()
    val isDotEnabled by settingsViewModel.isTimerDotEnabled.collectAsState()
    val isHintsEnabled by settingsViewModel.isTimerHintsEnabled.collectAsState()
    val isStartIconEnabled by settingsViewModel.isTimerStartIconEnabled.collectAsState()
    val isDoubleClickEnabled by settingsViewModel.isTimerDoubleClickEnabled.collectAsState()
    val isSwipeBottomEnabled by settingsViewModel.isTimerSwipeBottomEnabled.collectAsState()

    return HomeTimerSettings(
        isTimerButtonEnabled = isTimerButtonEnabled,
        isLabelButtonEnabled = isLabelButtonEnabled,
        isDotEnabled = isDotEnabled,
        isHintsEnabled = isHintsEnabled,
        isStartIconEnabled = isStartIconEnabled,
        isDoubleClickEnabled = isDoubleClickEnabled,
        isSwipeBottomEnabled = isSwipeBottomEnabled
    )
}

@Composable
private fun TimerLifecycleEffects(
    onStop: () -> Unit,
    onStart: () -> Unit
) {
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner, onStop, onStart) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> onStop()
                Lifecycle.Event.ON_START -> onStart()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
}

@Preview(name = "Home Screen", showSystemUi = true)
@Composable
fun HomeScreenPreview(
    @PreviewParameter(AppThemeModeProvider::class) themeMode: AppThemeMode
) {
    TimerTheme(themeMode = themeMode) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            HomeScreenContent(
                uiState = HomeUiState(
                    labelList = sampleLabelsWithColor.take(3),
                    timerOptions = sampleTimerOptions,
                ),
                windowInfo = WindowInfo(
                    widthSizeClass = WindowWidthSizeClass.Compact,
                    heightSizeClass = WindowHeightSizeClass.Medium,
                    isLandscape = false,
                    isImeVisible = false
                ),
                onLabelSelected = {},
                onTimerSelected = {},
                timerSettings = HomeTimerSettings()
            )
        }
    }
}

@Preview(name = "Home Modals - Labels", showBackground = true, widthDp = 400, heightDp = 800)
@Composable
fun HomeModalsProcessLabelsFullscreenPreview(
    @PreviewParameter(AppThemeModeProvider::class) themeMode: AppThemeMode
) {
    TimerTheme(themeMode = themeMode) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            HomeModalsProcess(
                currentModal = ModalType.LABELS,
                labels = sampleLabelsWithColor.take(3),
                timers = emptyList(),
                activeLabel = sampleLabelsWithColor.take(3).first(),
                activeTimer = null,
                windowInfo = WindowInfo(
                    widthSizeClass = WindowWidthSizeClass.Compact,
                    heightSizeClass = WindowHeightSizeClass.Medium,
                    isLandscape = false,
                    isImeVisible = false
                ),
                onLabelSelected = {},
                onTimerSelected = {},
                onDismiss = {}
            )
        }
    }
}

@Preview(name = "Home Modals - Timers", showBackground = true, widthDp = 400, heightDp = 800)
@Composable
fun HomeModalsProcessTimersFullscreenPreview(
    @PreviewParameter(AppThemeModeProvider::class) themeMode: AppThemeMode
) {
    TimerTheme(themeMode = themeMode) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            HomeModalsProcess(
                currentModal = ModalType.TIMERS,
                labels = emptyList(),
                timers = sampleTimerOptions.take(4),
                activeLabel = null,
                activeTimer = sampleTimerOptions[3],
                windowInfo = WindowInfo(
                    widthSizeClass = WindowWidthSizeClass.Compact,
                    heightSizeClass = WindowHeightSizeClass.Medium,
                    isLandscape = false,
                    isImeVisible = false
                ),
                onLabelSelected = {},
                onTimerSelected = {},
                onDismiss = {}
            )
        }
    }
}
