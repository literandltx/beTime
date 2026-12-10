package com.literandltx.betime.ui.screens.logs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowHeightSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.literandltx.betime.R
import com.literandltx.betime.data.model.DateTimePickMode
import com.literandltx.betime.data.model.LabelWithColor
import com.literandltx.betime.data.model.TimerRecord
import com.literandltx.betime.data.model.TimerRecordWithLabel
import com.literandltx.betime.data.preferences.AppThemeMode
import com.literandltx.betime.data.preferences.AppThemeModeProvider
import com.literandltx.betime.ui.shared.window.WindowInfo
import com.literandltx.betime.ui.theme.TimerTheme
import com.literandltx.betime.ui.shared.sampleLabelsWithColor
import com.literandltx.betime.ui.shared.sampleTimerRecordsWithLabel
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun RecordsList(
    records: List<TimerRecordWithLabel>,
    labels: List<LabelWithColor>,
    windowInfo: WindowInfo,
    isAdding: Boolean,
    editingRecordId: Int?,
    onConfirmAdd: (durationSeconds: Int, startTimestamp: Long, labelId: Int?, dateTimeMode: DateTimePickMode) -> Unit,
    onCancelAdd: () -> Unit,
    onStartEdit: (TimerRecord) -> Unit,
    onConfirmEdit: (TimerRecord) -> Unit,
    onCancelEdit: () -> Unit,
    onDeleteClick: (TimerRecord) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
) {
    val listState = rememberLazyListState()
    val hasAddHeader = if (isAdding) 1 else 0

    val isKeyboardOpen = WindowInsets.ime.getBottom(LocalDensity.current) > 0

    LaunchedEffect(isAdding) {
        if (isAdding && listState.firstVisibleItemIndex > 0) {
            listState.scrollToItem(index = 0, scrollOffset = 0)
        }
    }

    LaunchedEffect(editingRecordId, isKeyboardOpen) {
        if (isAdding || editingRecordId == null) return@LaunchedEffect

        val recordIndex = records.indexOfFirst { it.record.id == editingRecordId }
        if (recordIndex < 0) return@LaunchedEffect

        if (isKeyboardOpen) {
            delay(100.milliseconds)
        }
        listState.animateScrollToItem(index = hasAddHeader + recordIndex)
    }

    LazyColumn(
        state = listState,
        modifier = modifier,
        contentPadding = PaddingValues(
            start = contentPadding.calculateLeftPadding(LayoutDirection.Ltr),
            top = contentPadding.calculateTopPadding(),
            end = contentPadding.calculateRightPadding(LayoutDirection.Ltr),
            bottom = contentPadding.calculateBottomPadding()
        ),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (isAdding) {
            item(key = "add_record_form") {
                val initialTimestamp = rememberSaveable { System.currentTimeMillis() }

                EditorRecordCard(
                    initialValueSeconds = 0,
                    initialStartTimestamp = initialTimestamp,
                    initialLabelId = null,
                    windowInfo = windowInfo,
                    labels = labels,
                    onConfirm = onConfirmAdd,
                    onCancel = onCancelAdd
                )
            }
        }

        if (records.isEmpty() && !isAdding) {
            item(key = "empty_state") {
                Text(
                    text = stringResource(R.string.noRecordsMessage),
                    modifier = Modifier
                        .fillParentMaxWidth()
                        .padding(32.dp),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }

        items(
            items = records,
            key = { it.record.id }
        ) { item ->
            if (editingRecordId == item.record.id) {
                EditorRecordCard(
                    initialValueSeconds = item.record.value,
                    initialStartTimestamp = item.record.startTimestamp,
                    initialLabelId = item.record.labelId,
                    initialDateTimeMode = item.record.dateTimeMode,
                    windowInfo = windowInfo,
                    labels = labels,
                    onConfirm = { durationSeconds, startTimestamp, labelId, dateTimeMode ->
                        onConfirmEdit(
                            item.record.copy(
                                value = durationSeconds,
                                startTimestamp = startTimestamp,
                                labelId = labelId,
                                dateTimeMode = dateTimeMode
                            )
                        )
                    },
                    onCancel = onCancelEdit
                )
            } else {
                RecordCard(
                    timerRecordWithDetails = item,
                    windowInfo = windowInfo,
                    onEditClick = { onStartEdit(item.record) },
                    onDeleteClick = { onDeleteClick(item.record) },
                )
            }
        }
    }
}

@Preview(group = "List States", showBackground = true)
@Composable
private fun RecordsListPreview(
    @PreviewParameter(AppThemeModeProvider::class) themeMode: AppThemeMode
) {
    TimerTheme(themeMode = themeMode) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.background
        ) {
            Box(modifier = Modifier.padding(16.dp)) {
                RecordsList(
                    records = sampleTimerRecordsWithLabel(),
                    labels = sampleLabelsWithColor,
                    isAdding = false,
                    editingRecordId = null,
                    onConfirmAdd = { _, _, _, _ -> },
                    onCancelAdd = {},
                    onStartEdit = {},
                    onConfirmEdit = {},
                    onCancelEdit = {},
                    onDeleteClick = {},
                    windowInfo = WindowInfo(
                        widthSizeClass = WindowWidthSizeClass.Compact,
                        heightSizeClass = WindowHeightSizeClass.Medium,
                        isLandscape = false,
                        isImeVisible = false
                    )
                )
            }
        }
    }
}

@Preview(group = "List States", showBackground = true)
@Composable
private fun RecordsListEditingPreview(
    @PreviewParameter(AppThemeModeProvider::class) themeMode: AppThemeMode
) {
    TimerTheme(themeMode = themeMode) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.background
        ) {
            Box(modifier = Modifier.padding(16.dp)) {
                RecordsList(
                    records = sampleTimerRecordsWithLabel(),
                    labels = sampleLabelsWithColor,
                    isAdding = true,
                    editingRecordId = 2,
                    onConfirmAdd = { _, _, _, _ -> },
                    onCancelAdd = {},
                    onStartEdit = {},
                    onConfirmEdit = {},
                    onCancelEdit = {},
                    onDeleteClick = {},
                    windowInfo = WindowInfo(
                        widthSizeClass = WindowWidthSizeClass.Compact,
                        heightSizeClass = WindowHeightSizeClass.Medium,
                        isLandscape = false,
                        isImeVisible = false
                    )
                )
            }
        }
    }
}

@Preview(group = "List States", showBackground = true)
@Composable
private fun RecordsListEmptyPreview(
    @PreviewParameter(AppThemeModeProvider::class) themeMode: AppThemeMode
) {
    TimerTheme(themeMode = themeMode) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.background
        ) {
            Box(modifier = Modifier.padding(16.dp)) {
                RecordsList(
                    records = emptyList(),
                    labels = sampleLabelsWithColor,
                    isAdding = false,
                    editingRecordId = null,
                    onConfirmAdd = { _, _, _, _ -> },
                    onCancelAdd = {},
                    onStartEdit = {},
                    onConfirmEdit = {},
                    onCancelEdit = {},
                    onDeleteClick = {},
                    windowInfo = WindowInfo(
                        widthSizeClass = WindowWidthSizeClass.Compact,
                        heightSizeClass = WindowHeightSizeClass.Medium,
                        isLandscape = false,
                        isImeVisible = false
                    )
                )
            }
        }
    }
}
