package com.literandltx.betime.ui.screens.activity

import android.content.res.Configuration
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.windowsizeclass.WindowHeightSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.literandltx.betime.R
import com.literandltx.betime.ui.AppViewModelProvider
import com.literandltx.betime.ui.screens.activity.widgets.WidgetType
import com.literandltx.betime.ui.screens.activity.widgets.calendar.CalendarWidget
import com.literandltx.betime.ui.screens.activity.widgets.donut.DonutWidget
import com.literandltx.betime.ui.screens.activity.widgets.histogram.HistogramWidget
import com.literandltx.betime.ui.shared.window.WindowInfo
import com.literandltx.betime.ui.shared.window.WindowMode
import com.literandltx.betime.ui.shared.window.rememberWindowInfo
import com.literandltx.betime.ui.shared.sampleLabelsWithColor
import com.literandltx.betime.ui.shared.sampleTimerRecordsWithLabel
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState
import java.time.ZoneId

private const val TAG = "ActivityScreen"

@Composable
fun ActivityScreen(
    modifier: Modifier = Modifier,
    viewModel: ActivityViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState: ActivityUiState by viewModel.activityUiState.collectAsStateWithLifecycle()
    val windowInfo = rememberWindowInfo()

    ActivityScreenContent(
        uiState = uiState,
        windowInfo = windowInfo,
        onReorder = { newOrder -> viewModel.updateWidgetOrder(newOrder) },
        modifier = modifier
    )
}

@Composable
fun ActivityScreenContent(
    uiState: ActivityUiState,
    windowInfo: WindowInfo,
    modifier: Modifier = Modifier,
    onReorder: (List<WidgetType>) -> Unit = {}
) {
    val focusManager = LocalFocusManager.current
    var isEditing by remember { mutableStateOf(false) }

    val configuration = LocalConfiguration.current
    val localWindowInfo = LocalWindowInfo.current
    val density = LocalDensity.current

    val screenHeight = with(density) { localWindowInfo.containerSize.height.toDp() }
    val bottomHeight = if (uiState.isBottomNavEnabled) {
        dimensionResource(R.dimen.navigation_bar_height)
    } else {
        dimensionResource(R.dimen.navigation_bar_hidden_padding)
    }

    var headerHeightPx by rememberSaveable { mutableFloatStateOf(0f) }
    val isHeaderMeasured = headerHeightPx > 0f || LocalInspectionMode.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val halfWidgetHeight = remember(
        screenHeight,
        density,
        bottomHeight,
        headerHeightPx,
        isLandscape,
        windowInfo
    ) {
        calculateWidgetHeight(
            screenHeight = screenHeight,
            density = density,
            bottomHeight = bottomHeight,
            headerHeightPx = headerHeightPx,
            isLandscape = isLandscape,
            windowInfo = windowInfo
        )
    }

    val widgetList = remember(uiState.widgetOrder) { uiState.widgetOrder.toMutableStateList() }
    LaunchedEffect(uiState.widgetOrder) {
        if (widgetList != uiState.widgetOrder) {
            widgetList.clear()
            widgetList.addAll(uiState.widgetOrder)
        }
    }

    ActivityWidgetList(
        uiState = uiState,
        windowInfo = windowInfo,
        widgetList = if (isHeaderMeasured) widgetList else mutableListOf(),
        widgetHeight = halfWidgetHeight,
        isEditing = isEditing,
        onToggleEditing = { isEditing = !isEditing },
        onHeaderHeightChanged = { measuredPx ->
            if (headerHeightPx != measuredPx) {
                headerHeightPx = measuredPx
            }
        },
        onReorder = onReorder,
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(onTap = { focusManager.clearFocus() })
            }
    )
}

@Composable
private fun ActivityWidgetList(
    uiState: ActivityUiState,
    windowInfo: WindowInfo,
    widgetList: MutableList<WidgetType>,
    widgetHeight: Dp,
    isEditing: Boolean,
    onToggleEditing: () -> Unit,
    onHeaderHeightChanged: (Float) -> Unit,
    onReorder: (List<WidgetType>) -> Unit,
    modifier: Modifier = Modifier
) {
    val lazyListState = rememberLazyListState()
    val reorderableLazyColumnState = rememberReorderableLazyListState(lazyListState) { from, to ->
        val fromIndex = from.index - 1
        val toIndex = to.index - 1
        if (fromIndex in widgetList.indices && toIndex in widgetList.indices) {
            widgetList.add(toIndex, widgetList.removeAt(fromIndex))
        }
    }

    LazyColumn(
        state = lazyListState,
        modifier = modifier.padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp)
    ) {
        item(key = "activity_header") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .onGloballyPositioned { coordinates ->
                        onHeaderHeightChanged(coordinates.size.height.toFloat())
                    }
            ) {
                Column {
                    ActivityHeader(
                        onEditClick = onToggleEditing,
                        windowInfo = windowInfo
                    )
                }
            }
        }

        itemsIndexed(
            items = widgetList,
            key = { _, item -> item }
        ) { index, widgetType ->
            ReorderableItem(reorderableLazyColumnState, key = widgetType) { _ ->
                val canMoveUp = index > 0
                val canMoveDown = index < widgetList.size - 1

                val moveUpAction: () -> Unit = {
                    if (canMoveUp) {
                        val list = widgetList.toMutableList()
                        val item = list.removeAt(index)
                        list.add(index - 1, item)
                        onReorder(list)
                    }
                }

                val moveDownAction: () -> Unit = {
                    if (canMoveDown) {
                        val list = widgetList.toMutableList()
                        val item = list.removeAt(index)
                        list.add(index + 1, item)
                        onReorder(list)
                    }
                }

                val dragModifier = Modifier.draggableHandle(
                    onDragStopped = { onReorder(widgetList.toList()) }
                )

                when (widgetType) {
                    WidgetType.DONUT -> DonutWidget(
                        index = uiState.index,
                        windowInfo = windowInfo,
                        height = widgetHeight,
                        labels = uiState.labels,
                        isEditing = isEditing,
                        canMoveUp = canMoveUp,
                        canMoveDown = canMoveDown,
                        onMoveUp = moveUpAction,
                        onMoveDown = moveDownAction,
                        dragModifier = dragModifier
                    )

                    WidgetType.CALENDAR -> CalendarWidget(
                        index = uiState.index,
                        windowInfo = windowInfo,
                        height = widgetHeight,
                        isEditing = isEditing,
                        canMoveUp = canMoveUp,
                        canMoveDown = canMoveDown,
                        onMoveUp = moveUpAction,
                        onMoveDown = moveDownAction,
                        dragModifier = dragModifier
                    )

                    WidgetType.HEATMAP -> {}
//                    WidgetType.HEATMAP -> HeatmapContainer(
//                        index = uiState.index,
//                        height = widgetHeight,
//                        unitLabel = "records",
//                        isEditing = isEditing,
//                        canMoveUp = canMoveUp,
//                        canMoveDown = canMoveDown,
//                        onMoveUp = moveUpAction,
//                        onMoveDown = moveDownAction,
//                        dragModifier = dragModifier
//                    )

                    WidgetType.HISTOGRAM -> HistogramWidget(
                        index = uiState.index,
                        windowInfo = windowInfo,
                        height = widgetHeight,
                        labels = uiState.labels,
                        isEditing = isEditing,
                        canMoveUp = canMoveUp,
                        canMoveDown = canMoveDown,
                        onMoveUp = moveUpAction,
                        onMoveDown = moveDownAction,
                        dragModifier = dragModifier
                    )
                }
            }
        }
    }
}

private fun calculateWidgetHeight(
    screenHeight: Dp,
    density: Density,
    bottomHeight: Dp,
    headerHeightPx: Float,
    isLandscape: Boolean,
    windowInfo: WindowInfo
): Dp {
    val headerHeight = if (headerHeightPx > 0f) {
        with(density) { headerHeightPx.toDp() }
    } else {
        50.dp
    }
    val verticalAllowance = when (windowInfo.mode) {
        WindowMode.SMALL_LANDSCAPE,
        WindowMode.SMALL_PORTRAIT -> 40.dp
        WindowMode.LARGE -> 45.dp
        WindowMode.EXTRA_LARGE -> 50.dp
    }

    val availableHeight = screenHeight - headerHeight - bottomHeight - verticalAllowance

    val rawWidgetHeight = if (isLandscape) {
        availableHeight - 8.dp
    } else {
        (availableHeight / 2) - 8.dp
    }

    return with(density) {
        rawWidgetHeight.coerceAtLeast(200.dp).roundToPx().toDp()
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
fun ActivityScreenContentPreview() {
    val index = buildActivityIndex(
        records = sampleTimerRecordsWithLabel(),
        labels = sampleLabelsWithColor,
        zoneId = ZoneId.systemDefault()
    )

    ActivityScreenContent(
        uiState = ActivityUiState(
            records = sampleTimerRecordsWithLabel(),
            labels = sampleLabelsWithColor,
            index = index
        ),
        windowInfo = WindowInfo(
            widthSizeClass = WindowWidthSizeClass.Compact,
            heightSizeClass = WindowHeightSizeClass.Medium,
            isLandscape = false,
            isImeVisible = false
        )
    )
}