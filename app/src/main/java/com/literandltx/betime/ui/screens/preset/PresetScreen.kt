package com.literandltx.betime.ui.screens.preset

import android.annotation.SuppressLint
import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.windowsizeclass.WindowHeightSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.literandltx.betime.R
import com.literandltx.betime.data.model.Label
import com.literandltx.betime.data.model.LabelColor
import com.literandltx.betime.data.model.LabelWithColor
import com.literandltx.betime.data.model.TimerOption
import com.literandltx.betime.data.preferences.AppThemeMode
import com.literandltx.betime.data.preferences.AppThemeModeProvider
import com.literandltx.betime.ui.AppViewModelProvider
import com.literandltx.betime.ui.screens.preset.labels.LabelsContent
import com.literandltx.betime.ui.screens.preset.labels.LabelsHeader
import com.literandltx.betime.ui.screens.preset.timers.TimersContent
import com.literandltx.betime.ui.screens.preset.timers.TimersHeader
import com.literandltx.betime.ui.shared.AppSnackbar
import com.literandltx.betime.ui.shared.window.WindowInfo
import com.literandltx.betime.ui.shared.window.WindowMode
import com.literandltx.betime.ui.shared.window.rememberWindowInfo
import com.literandltx.betime.ui.theme.TimerTheme
import com.literandltx.betime.util.preview.sampleColors
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@Composable
fun PresetScreen(
    onOpenArchiveClick: () -> Unit,
    onOpenColorPickerClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PresetViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.presetUiState.collectAsStateWithLifecycle()
    val windowInfo: WindowInfo = rememberWindowInfo()

    PresetContent(
        labels = uiState.labelList,
        colors = uiState.colorList,
        timerOptions = uiState.timerOptions,
        activeLabelId = uiState.activePreset?.label?.label?.id,
        activeTimerId = uiState.activePreset?.timerOption?.id,
        windowInfo = windowInfo,
        onAddTimerClick = viewModel::insert,
        onDeleteTimerClick = viewModel::delete,
        onSelectTimerClick = viewModel::setAsActive,
        onAddLabelClick = viewModel::insert,
        onEditLabelClick = viewModel::update,
        onDeleteLabelClick = viewModel::delete,
        onSelectLabelClick = viewModel::setAsActive,
        onReorderFinished = viewModel::reorderLabels,
        onOpenArchiveClick = onOpenArchiveClick,
        onOpenColorPickerClick = onOpenColorPickerClick,
        onLabelArchiveClick = viewModel::setAsArchived,
        modifier = modifier
    )
}

@Composable
@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
fun PresetContent(
    labels: List<LabelWithColor>,
    colors: List<LabelColor>,
    timerOptions: List<TimerOption>,
    activeLabelId: Int?,
    activeTimerId: Int?,
    windowInfo: WindowInfo,
    onOpenArchiveClick: () -> Unit,
    onOpenColorPickerClick: () -> Unit,
    onAddTimerClick: (TimerOption) -> Unit,
    onDeleteTimerClick: (TimerOption) -> Unit,
    onSelectTimerClick: (TimerOption) -> Unit,
    onAddLabelClick: (Label, LabelColor) -> Unit,
    onEditLabelClick: (Label, LabelColor) -> Unit,
    onDeleteLabelClick: (LabelWithColor) -> Unit,
    onSelectLabelClick: (LabelWithColor) -> Unit,
    onLabelArchiveClick: (LabelWithColor) -> Unit,
    onReorderFinished: (List<LabelWithColor>) -> Unit,
    modifier: Modifier = Modifier
) {
    var isAddingLabel by remember { mutableStateOf(false) }
    var addingParentId by remember { mutableStateOf<Int?>(null) }
    var editingLabelId by remember { mutableStateOf<Int?>(null) }
    var isAddingTimerOption by remember { mutableStateOf(false) }
    var isEditingTimerOption by remember { mutableStateOf(false) }
    var deletedLabelIds by remember { mutableStateOf(setOf<Int>()) }

    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    val focusManager = LocalFocusManager.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val deletionJobs = remember { mutableMapOf<Int, Job>() }

    val currentDeletedIds by rememberUpdatedState(deletedLabelIds)
    val currentLabels by rememberUpdatedState(labels)
    val currentOnDeleteLabel by rememberUpdatedState(onDeleteLabelClick)

    DisposableEffect(Unit) {
        onDispose {
            currentDeletedIds.forEach { id ->
                currentLabels.find { it.label.id == id }?.let { label ->
                    currentOnDeleteLabel(label)
                }
            }
        }
    }

    val displayedLabels = remember(labels, deletedLabelIds) {
        labels.filterNot { it.label.id in deletedLabelIds }
    }

    val labelDeletedMessage = stringResource(R.string.labelDeletedMessage)
    val undoActionLabel = stringResource(R.string.undoAction)

    val imeBottomPx = WindowInsets.ime.getBottom(LocalDensity.current)
    val adjustedImeBottomPx = (imeBottomPx * 0.78f).toInt()

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = {
                        focusManager.clearFocus()
                        isAddingLabel = false
                        addingParentId = null
                        editingLabelId = null
                        isAddingTimerOption = false
                    }
                )
            },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                AppSnackbar(snackbarData = data)
            }
        }
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(
                    WindowInsets(bottom = adjustedImeBottomPx)
                )
                .padding(12.dp)
        ) {
            val isLargeScreen = maxWidth >= 600.dp && maxHeight >= 480.dp
            val useSplitLandscape = isLandscape && !isLargeScreen

            PresetAdaptiveLayout(
                useSplitLandscape = useSplitLandscape,
                timers = { sectionModifier ->
                    TimersSection(
                        modifier = sectionModifier,
                        timerOptions = timerOptions,
                        activeTimerId = activeTimerId,
                        isAdding = isAddingTimerOption,
                        isEditing = isEditingTimerOption,
                        windowInfo = windowInfo,
                        onStartAdd = {
                            isAddingTimerOption = true
                        },
                        onEdit = {
                            isEditingTimerOption = !isEditingTimerOption
                        },
                        onConfirmAdd = { value ->
                            onAddTimerClick(TimerOption(value = value))
                            isAddingTimerOption = false
                        },
                        onCancelAdd = {
                            isAddingTimerOption = false
                        },
                        onSelect = onSelectTimerClick,
                        onDelete = onDeleteTimerClick
                    )
                },
                labels = { sectionModifier ->
                    LabelsSection(
                        modifier = sectionModifier,
                        labels = displayedLabels,
                        colors = colors,
                        activeLabelId = activeLabelId,
                        isAdding = isAddingLabel,
                        windowInfo = windowInfo,
                        addingParentId = addingParentId,
                        editingLabelId = editingLabelId,
                        onStartAdd = {
                            editingLabelId = null
                            addingParentId = null
                            isAddingLabel = true
                        },
                        onOpenArchive = onOpenArchiveClick,
                        onOpenColorPicker = onOpenColorPickerClick,
                        onConfirmAdd = { name, color, parentId ->
                            onAddLabelClick(
                                Label(
                                    name = name,
                                    colorId = color.id,
                                    parentId = parentId
                                ),
                                color
                            )
                            isAddingLabel = false
                            addingParentId = null
                        },
                        onCancelAdd = {
                            isAddingLabel = false
                            addingParentId = null
                        },
                        onStartAddSubLabel = { parentId ->
                            editingLabelId = null
                            addingParentId = parentId
                            isAddingLabel = true
                        },
                        onStartEdit = { label ->
                            isAddingLabel = false
                            addingParentId = null
                            editingLabelId = label.label.id
                        },
                        onConfirmEdit = { label, color ->
                            onEditLabelClick(label, color)
                            editingLabelId = null
                        },
                        onCancelEdit = {
                            editingLabelId = null
                        },
                        onReorderFinished = onReorderFinished,
                        onDelete = { label ->
                            val labelId = label.label.id

                            deletedLabelIds = deletedLabelIds + labelId
                            deletionJobs[labelId]?.cancel()

                            deletionJobs[labelId] = coroutineScope.launch {
                                snackbarHostState.currentSnackbarData?.dismiss()

                                val result = snackbarHostState.showSnackbar(
                                    message = labelDeletedMessage,
                                    actionLabel = undoActionLabel,
                                    duration = SnackbarDuration.Short
                                )

                                if (result == SnackbarResult.ActionPerformed) {
                                    deletedLabelIds = deletedLabelIds - labelId
                                } else {
                                    onDeleteLabelClick(label)
                                    deletedLabelIds = deletedLabelIds - labelId
                                }

                                deletionJobs.remove(labelId)
                            }
                        },
                        onSelect = onSelectLabelClick,
                        onArchive = onLabelArchiveClick
                    )
                }
            )
        }
    }
}

@Composable
private fun PresetAdaptiveLayout(
    useSplitLandscape: Boolean,
    timers: @Composable (Modifier) -> Unit,
    labels: @Composable (Modifier) -> Unit
) {
    if (useSplitLandscape) {
        Row(modifier = Modifier.fillMaxSize()) {
            timers(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )

            VerticalDivider(
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            labels(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }
    } else {
        Column(modifier = Modifier.fillMaxSize()) {
            timers(Modifier.fillMaxWidth())
            labels(Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun TimersSection(
    timerOptions: List<TimerOption>,
    activeTimerId: Int?,
    isAdding: Boolean,
    isEditing: Boolean,
    windowInfo: WindowInfo,
    onStartAdd: () -> Unit,
    onEdit: () -> Unit,
    onConfirmAdd: (Int) -> Unit,
    onCancelAdd: () -> Unit,
    onSelect: (TimerOption) -> Unit,
    onDelete: (TimerOption) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        AnimatedVisibility(
            visible = !(windowInfo.mode == WindowMode.SMALL_LANDSCAPE && windowInfo.isImeVisible),
            enter = fadeIn(
                animationSpec = tween(150)
            ) + expandVertically(
                animationSpec = tween(150)
            ),
            exit = fadeOut(
                animationSpec = tween(0)
            ) + shrinkVertically(
                animationSpec = tween(0)
            )
        ) {
            TimersHeader(
                windowInfo = windowInfo,
                onStartAddClick = onStartAdd,
                onEditClick = onEdit
            )
        }

        TimersContent(
            timerOptions = timerOptions,
            activeTimerId = activeTimerId,
            windowInfo = windowInfo,
            isAdding = isAdding,
            isEditing = isEditing,
            onConfirmAdd = onConfirmAdd,
            onCancelAdd = onCancelAdd,
            onSelectClick = onSelect,
            onDeleteClick = onDelete
        )
    }
}

@Composable
private fun LabelsSection(
    labels: List<LabelWithColor>,
    colors: List<LabelColor>,
    activeLabelId: Int?,
    isAdding: Boolean,
    windowInfo: WindowInfo,
    addingParentId: Int?,
    editingLabelId: Int?,
    onStartAdd: () -> Unit,
    onOpenArchive: () -> Unit,
    onOpenColorPicker: () -> Unit,
    onConfirmAdd: (String, LabelColor, Int?) -> Unit,
    onCancelAdd: () -> Unit,
    onStartAddSubLabel: (Int) -> Unit,
    onStartEdit: (LabelWithColor) -> Unit,
    onConfirmEdit: (Label, LabelColor) -> Unit,
    onCancelEdit: () -> Unit,
    onReorderFinished: (List<LabelWithColor>) -> Unit,
    onDelete: (LabelWithColor) -> Unit,
    onSelect: (LabelWithColor) -> Unit,
    onArchive: (LabelWithColor) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        AnimatedVisibility(
            visible = !(windowInfo.mode == WindowMode.SMALL_LANDSCAPE && windowInfo.isImeVisible),
            enter = fadeIn(
                animationSpec = tween(150)
            ) + expandVertically(
                animationSpec = tween(150)
            ),
            exit = fadeOut(
                animationSpec = tween(0)
            ) + shrinkVertically(
                animationSpec = tween(0)
            )
        ) {
            LabelsHeader(
                windowInfo = windowInfo,
                onStartAddClick = onStartAdd,
                onOpenArchiveClick = onOpenArchive,
                onOpenColorPickerClick = onOpenColorPicker
            )
        }

        LabelsContent(
            labels = labels,
            colors = colors,
            activeLabelId = activeLabelId,
            windowInfo = windowInfo,
            isAdding = isAdding,
            addingParentId = addingParentId,
            editingLabelId = editingLabelId,
            onConfirmAdd = onConfirmAdd,
            onCancelAdd = onCancelAdd,
            onStartAddSubLabel = onStartAddSubLabel,
            onStartEdit = onStartEdit,
            onConfirmEdit = onConfirmEdit,
            onCancelEdit = onCancelEdit,
            onReorderFinished = onReorderFinished,
            onDeleteClick = onDelete,
            onToggleClick = onSelect,
            onArchiveClick = onArchive
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun PresetScreenPreview(
    @PreviewParameter(AppThemeModeProvider::class) themeMode: AppThemeMode
) {
    TimerTheme(themeMode = themeMode) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            PresetContent(
                labels = listOf(
                    LabelWithColor(
                        label = Label(
                            id = 1,
                            colorId = 1,
                            name = "Chill",
                            orderIndex = 0
                        ),
                        color = LabelColor(
                            id = 1,
                            colorArgb = 0xFF2979FF.toInt()
                        )
                    ),
                    LabelWithColor(
                        label = Label(
                            id = 2,
                            colorId = 2,
                            name = "Study",
                            orderIndex = 1
                        ),
                        color = LabelColor(
                            id = 2,
                            colorArgb = 0xFF4CAF50.toInt()
                        )
                    ),
                    LabelWithColor(
                        label = Label(
                            id = 3,
                            colorId = 3,
                            name = "Work",
                            orderIndex = 2
                        ),
                        color = LabelColor(
                            id = 3,
                            colorArgb = 0xFFFF5252.toInt()
                        )
                    )
                ),
                colors = sampleColors,
                timerOptions = listOf(
                    TimerOption(id = 0, value = 20),
                    TimerOption(id = 1, value = 45),
                    TimerOption(id = 2, value = 60)
                ),
                activeLabelId = 2,
                activeTimerId = 1,
                windowInfo = WindowInfo(
                    widthSizeClass = WindowWidthSizeClass.Compact,
                    heightSizeClass = WindowHeightSizeClass.Medium,
                    isLandscape = false,
                    isImeVisible = false
                ),
                onOpenArchiveClick = {},
                onAddTimerClick = {},
                onDeleteTimerClick = {},
                onSelectTimerClick = {},
                onAddLabelClick = { _, _ -> },
                onEditLabelClick = { _, _ -> },
                onDeleteLabelClick = {},
                onSelectLabelClick = {},
                onLabelArchiveClick = {},
                onReorderFinished = {},
                onOpenColorPickerClick = {}
            )
        }
    }
}
