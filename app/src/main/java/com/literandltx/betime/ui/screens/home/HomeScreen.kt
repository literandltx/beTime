package com.literandltx.betime.ui.screens.home

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.literandltx.betime.R
import com.literandltx.betime.data.model.Label
import com.literandltx.betime.data.model.LabelColor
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
import com.literandltx.betime.ui.theme.TimerTheme
import com.literandltx.betime.util.DEFAULT_INITIAL_TIME_SECONDS
import com.literandltx.betime.util.SECONDS_PER_MINUTE

private enum class ModalType {
    NONE, TIMERS, LABELS
}

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    homeViewModel: HomeViewModel = viewModel(factory = AppViewModelProvider.Factory),
    settingsViewModel: SettingsViewModel = viewModel(factory = AppViewModelProvider.Factory),
    onMenuVisibilityChanged: (Boolean) -> Unit = {}
) {
    val lifecycleOwner = LocalLifecycleOwner.current

    val uiState by homeViewModel.homeUiState.collectAsState()
    val timerState by homeViewModel.timerState.collectAsState()

    val isTimerButtonEnabled by settingsViewModel.isBottomTimerButtonEnabled.collectAsState()
    val isLabelButtonEnabled by settingsViewModel.isBottomLabelButtonEnabled.collectAsState()
    val isTimerDotEnabled by settingsViewModel.isTimerDotEnabled.collectAsState()
    val isTimerHintsEnabled by settingsViewModel.isTimerHintsEnabled.collectAsState()
    val isTimerStartIconEnabled by settingsViewModel.isTimerStartIconEnabled.collectAsState()
    val isTimerDoubleClickEnabled by settingsViewModel.isTimerDoubleClickEnabled.collectAsState()
    val isTimerSwipeBottomEnabled by settingsViewModel.isTimerSwipeBottomEnabled.collectAsState()

    val initialTimeSeconds =
        uiState.activePreset?.timerOption?.value?.times(SECONDS_PER_MINUTE)
            ?: DEFAULT_INITIAL_TIME_SECONDS

    LaunchedEffect(initialTimeSeconds) {
        homeViewModel.updateTimerDuration(initialTimeSeconds)
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> {
                    homeViewModel.onAppBackgrounded()
                }

                Lifecycle.Event.ON_START -> {
                    homeViewModel.onAppForegrounded()
                }

                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    HomeScreenContent(
        uiState = uiState,
        timerState = timerState,
        isTimerButtonEnabled = isTimerButtonEnabled,
        isLabelButtonEnabled = isLabelButtonEnabled,
        isTimerDotEnabled = isTimerDotEnabled,
        isTimerHintsEnabled = isTimerHintsEnabled,
        isTimerStartIconEnabled = isTimerStartIconEnabled,
        isTimerDoubleClickEnabled = isTimerDoubleClickEnabled,
        isTimerSwipeBottomEnabled = isTimerSwipeBottomEnabled,
        onTimerToggle = { homeViewModel.toggleTimer() },
        onTimerReset = { homeViewModel.resetTimer() },
        onAddMinute = { homeViewModel.addMinute() },
        onFinishSession = {
            homeViewModel.finishCurrentSession()
        },
        onLabelSelected = { homeViewModel.setAsActive(it) },
        onTimerSelected = { homeViewModel.setAsActive(it) },
        onMenuVisibilityChanged = onMenuVisibilityChanged,
        modifier = modifier
    )
}

@Composable
fun HomeScreenContent(
    uiState: HomeUiState,
    modifier: Modifier = Modifier,
    timerState: TimerUiState = TimerUiState(),
    isTimerButtonEnabled: Boolean = false,
    isLabelButtonEnabled: Boolean = false,
    isTimerDotEnabled: Boolean = true,
    isTimerHintsEnabled: Boolean = true,
    isTimerStartIconEnabled: Boolean = true,
    isTimerDoubleClickEnabled: Boolean = true,
    isTimerSwipeBottomEnabled: Boolean = true,
    onTimerToggle: () -> Unit = {},
    onTimerReset: () -> Unit = {},
    onAddMinute: () -> Unit = {},
    onFinishSession: () -> Unit = {},
    onLabelSelected: (Label) -> Unit = {},
    onTimerSelected: (TimerOption) -> Unit = {},
    onMenuVisibilityChanged: (Boolean) -> Unit = {}
) {
    var currentModal by remember { mutableStateOf(ModalType.NONE) }
    var isRadialMenuOpen by remember { mutableStateOf(false) }

    val activeLabel = uiState.activePreset?.label
    val activeTimer = uiState.activePreset?.timerOption
    val isModalOpen = currentModal != ModalType.NONE

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(all = dimensionResource(R.dimen.padding_content_horizontal))
                .blur(if (isModalOpen) 20.dp else 0.dp)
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
                    isDotEnabled = isTimerDotEnabled,
                    isHintsEnabled = isTimerHintsEnabled,
                    isStartIconEnabled = isTimerStartIconEnabled,
                    isDoubleClickEnabled = isTimerDoubleClickEnabled,
                    isSwipeBottomEnabled = isTimerSwipeBottomEnabled,
                    onPauseToggle = onTimerToggle,
                    onReset = onTimerReset,
                    onSwipeTop = onAddMinute,
                    onSwipeLeft = onTimerReset,
                    onSwipeRight = onFinishSession,
                    onSwipeBottom = onFinishSession,
                    onMenuVisibilityChanged = { isOpen ->
                        isRadialMenuOpen = isOpen
                        onMenuVisibilityChanged(isOpen)
                    }
                )
            }

            HomeBottomControls(
                activeLabel = activeLabel,
                isTimerButtonEnabled = isTimerButtonEnabled,
                isLabelButtonEnabled = isLabelButtonEnabled,
                onTimersClick = { currentModal = ModalType.TIMERS },
                onLabelsClick = { currentModal = ModalType.LABELS }
            )
        }

        HomeModalsProcess(
            currentModal = currentModal,
            labels = uiState.labelList,
            timers = uiState.timerOptions,
            activeLabel = activeLabel,
            activeTimer = activeTimer,
            onLabelSelected = onLabelSelected,
            onTimerSelected = onTimerSelected,
            onDismiss = { currentModal = ModalType.NONE }
        )
    }
}

@Composable
fun HomeBottomControls(
    activeLabel: LabelWithColor?,
    isTimerButtonEnabled: Boolean,
    isLabelButtonEnabled: Boolean,
    onTimersClick: () -> Unit,
    onLabelsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isTimerButtonEnabled) {
            TimerIconButton(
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
    onLabelSelected: (Label) -> Unit,
    onTimerSelected: (TimerOption) -> Unit,
    onDismiss: () -> Unit
) {
    when (currentModal) {
        ModalType.LABELS -> {
            GenericModal(
                isVisible = true,
                title = stringResource(R.string.labelsHeaderTitle),
                onDismissRequest = onDismiss
            ) {
                LabelsModalContent(
                    labels = labels,
                    activeLabel = activeLabel?.label,
                    onLabelSelected = onLabelSelected
                )
            }
        }

        ModalType.TIMERS -> {
            GenericModal(
                isVisible = true,
                title = stringResource(R.string.timersHeaderTitle),
                onDismissRequest = onDismiss
            ) {
                TimersModalContent(
                    timers = timers,
                    activeTimer = activeTimer,
                    onTimerSelected = onTimerSelected
                )
            }
        }

        ModalType.NONE -> {}
    }
}

@Composable
fun LabelsModalContent(
    labels: List<LabelWithColor>,
    activeLabel: Label?,
    onLabelSelected: (Label) -> Unit,
    modifier: Modifier = Modifier
) {
    val visibleLabels = labels.filterNot { item -> item.label.isArchived }
    val defaultBorderColor = MaterialTheme.colorScheme.outlineVariant

    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
    ) {
        visibleLabels.forEach { item ->
            SelectableChip(
                text = item.label.name,
                isSelected = item.label.id == activeLabel?.id,
                onClick = { onLabelSelected(item.label) },
                borderColor = item.color?.composeColor ?: defaultBorderColor
            )
        }
    }
}

@Composable
fun TimersModalContent(
    timers: List<TimerOption>,
    activeTimer: TimerOption?,
    onTimerSelected: (TimerOption) -> Unit,
    modifier: Modifier = Modifier
) {
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
    ) {
        timers.forEach { timer ->
            SelectableChip(
                text = stringResource(R.string.timerOptionFormat, timer.value),
                isSelected = timer.id == activeTimer?.id,
                onClick = { onTimerSelected(timer) },
                borderColor = null
            )
        }
    }
}

@Preview(name = "Home Screen", showSystemUi = true)
@Composable
fun HomeScreenPreview(
    @PreviewParameter(AppThemeModeProvider::class) themeMode: AppThemeMode
) {
    val mockState = HomeUiState(
        labelList = listOf(
            LabelWithColor(
                label = Label(id = 1, colorId = 1, name = "Work"),
                color = LabelColor(id = 1, colorArgb = 0xFF4CAF50.toInt())
            ),
            LabelWithColor(
                label = Label(id = 2, colorId = 2, name = "Study"),
                color = LabelColor(id = 2, colorArgb = 0xFF2196F3.toInt())
            ),
            LabelWithColor(
                label = Label(id = 3, colorId = 3, name = "Exercise"),
                color = LabelColor(id = 3, colorArgb = 0xFFFF9800.toInt())
            )
        ),
        timerOptions = listOf(
            TimerOption(id = 1, value = 5),
            TimerOption(id = 2, value = 15),
            TimerOption(id = 3, value = 25)
        )
    )

    TimerTheme(themeMode = themeMode) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            HomeScreenContent(
                uiState = mockState,
                isTimerButtonEnabled = true,
                isLabelButtonEnabled = true,
                onLabelSelected = {},
                onTimerSelected = {}
            )
        }
    }
}

@Preview(name = "Home Modals - Labels", showBackground = true, widthDp = 400, heightDp = 800)
@Composable
fun HomeModalsProcessLabelsFullscreenPreview(
    @PreviewParameter(AppThemeModeProvider::class) themeMode: AppThemeMode
) {
    val mockLabels = listOf(
        LabelWithColor(
            label = Label(id = 1, colorId = 1, name = "Work"),
            color = LabelColor(id = 1, colorArgb = 0xFF4CAF50.toInt())
        ),
        LabelWithColor(
            label = Label(id = 2, colorId = 2, name = "Study"),
            color = LabelColor(id = 2, colorArgb = 0xFF2196F3.toInt())
        ),
        LabelWithColor(
            label = Label(id = 3, colorId = 3, name = "Exercise"),
            color = LabelColor(id = 3, colorArgb = 0xFFFF9800.toInt())
        ),
        LabelWithColor(
            label = Label(id = 4, colorId = 4, name = "Reading"),
            color = LabelColor(id = 4, colorArgb = 0xFF9C27B0.toInt())
        ),
        LabelWithColor(
            label = Label(id = 5, colorId = 5, name = "Chill"),
            color = LabelColor(id = 5, colorArgb = 0xFF00BCD4.toInt())
        ),
        LabelWithColor(
            label = Label(id = 6, colorId = 6, name = "Gaming"),
            color = LabelColor(id = 6, colorArgb = 0xFFE91E63.toInt())
        ),
        LabelWithColor(
            label = Label(id = 7, colorId = 7, name = "Side Project"),
            color = LabelColor(id = 7, colorArgb = 0xFF3F51B5.toInt())
        ),
        LabelWithColor(
            label = Label(id = 8, colorId = 8, name = "Meditation"),
            color = LabelColor(id = 8, colorArgb = 0xFF009688.toInt())
        )
    )

    TimerTheme(themeMode = themeMode) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            HomeModalsProcess(
                currentModal = ModalType.LABELS,
                labels = mockLabels,
                timers = emptyList(),
                activeLabel = mockLabels.first(),
                activeTimer = null,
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
    val mockTimers = listOf(
        TimerOption(id = 1, value = 5),
        TimerOption(id = 2, value = 10),
        TimerOption(id = 3, value = 15),
        TimerOption(id = 4, value = 25),
        TimerOption(id = 5, value = 45),
        TimerOption(id = 6, value = 60),
        TimerOption(id = 7, value = 90)
    )

    TimerTheme(themeMode = themeMode) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            HomeModalsProcess(
                currentModal = ModalType.TIMERS,
                labels = emptyList(),
                timers = mockTimers,
                activeLabel = null,
                activeTimer = mockTimers[3],
                onLabelSelected = {},
                onTimerSelected = {},
                onDismiss = {}
            )
        }
    }
}
