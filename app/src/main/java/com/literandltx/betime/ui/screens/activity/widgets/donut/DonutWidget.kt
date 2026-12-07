package com.literandltx.betime.ui.screens.activity.widgets.donut

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowHeightSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.literandltx.betime.R
import com.literandltx.betime.data.model.DateTimePickMode
import com.literandltx.betime.data.model.LabelWithColor
import com.literandltx.betime.data.model.TimerRecord
import com.literandltx.betime.data.model.TimerRecordWithLabel
import com.literandltx.betime.ui.screens.activity.ActivityDataIndex
import com.literandltx.betime.ui.screens.activity.IndexedRecord
import com.literandltx.betime.ui.screens.activity.buildActivityIndex
import com.literandltx.betime.ui.screens.activity.shared.CustomDateRangePickerDialog
import com.literandltx.betime.ui.screens.activity.shared.HeaderPreviewProvider
import com.literandltx.betime.ui.screens.activity.shared.HeaderPreviewState
import com.literandltx.betime.ui.screens.activity.shared.TimeSelectorModal
import com.literandltx.betime.ui.screens.activity.shared.TimeSpan
import com.literandltx.betime.ui.screens.activity.shared.WidgetContainer
import com.literandltx.betime.ui.shared.window.WindowInfo
import com.literandltx.betime.ui.shared.window.WindowMode
import com.literandltx.betime.ui.theme.TimerTheme
import com.literandltx.betime.util.preview.sampleLabelsWithColor
import com.literandltx.betime.util.preview.sampleTimerRecordsWithLabel
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters

@Composable
fun DonutWidget(
    labels: List<LabelWithColor>,
    height: Dp,
    windowInfo: WindowInfo,
    modifier: Modifier = Modifier,
    index: ActivityDataIndex = ActivityDataIndex(),
    initialShowPercentage: Boolean = false,
    initialTimeSpan: TimeSpan = TimeSpan.DAY,
    initialGroupSubLabels: Boolean = false,
    isEditing: Boolean = false,
    canMoveUp: Boolean = true,
    canMoveDown: Boolean = true,
    onMoveUp: () -> Unit = {},
    onMoveDown: () -> Unit = {},
    dragModifier: Modifier = Modifier
) {
    var showTimeSelectorModal by remember { mutableStateOf(false) }
    var showCustomRangePicker by remember { mutableStateOf(false) }

    var selectedTimeSpan by remember { mutableStateOf(initialTimeSpan) }
    var selectedLabels by remember(labels) { mutableStateOf(labels.toSet()) }
    var groupSubLabels by remember { mutableStateOf(initialGroupSubLabels) }

    var timeOffset by remember { mutableIntStateOf(0) }
    var customStartDate by remember { mutableLongStateOf(0L) }
    var customEndDate by remember { mutableLongStateOf(0L) }

    val fullyFilteredStats: Map<LabelWithColor?, Int> = remember(
        index,
        labels,
        selectedTimeSpan,
        timeOffset,
        customStartDate,
        customEndDate,
        selectedLabels,
        groupSubLabels
    ) {
        val rawMap = computeStatsFromIndex(
            index = index,
            timeSpan = selectedTimeSpan,
            timeOffset = timeOffset,
            customStartMillis = customStartDate,
            customEndMillis = customEndDate
        )

        val includeAllLabels = selectedLabels.size == labels.size
        val map = LinkedHashMap<LabelWithColor?, Int>()
        val labelsById = if (groupSubLabels) {
            labels.associateBy { it.label.id } + rawMap.keys.filterNotNull().associateBy { it.label.id }
        } else {
            emptyMap()
        }

        for ((labelWithColor, duration) in rawMap) {
            if (labelWithColor != null && !includeAllLabels && !selectedLabels.contains(labelWithColor)) {
                continue
            }
            val parentId = labelWithColor?.label?.parentId
            val targetLabel = if (groupSubLabels && parentId != null) {
                labelsById[parentId] ?: labelWithColor
            } else {
                labelWithColor
            }
            map[targetLabel] = (map[targetLabel] ?: 0) + duration
        }
        map
    }

    TimeSelectorModal(
        isOpen = showTimeSelectorModal,
        onDismissRequest = { showTimeSelectorModal = false },
        selectedTimeSpan = selectedTimeSpan,
        onTimeSpanSelected = { newTimeSpan ->
            selectedTimeSpan = newTimeSpan
            timeOffset = 0
            showTimeSelectorModal = false
        },
        onCustomRangeClick = {
            showTimeSelectorModal = false
            showCustomRangePicker = true
        },
        windowInfo = windowInfo
    )

    CustomDateRangePickerDialog(
        isOpen = showCustomRangePicker,
        onDismissRequest = { showCustomRangePicker = false },
        onDateRangeSelected = { start, end ->
            if (start != null) {
                customStartDate = start
                customEndDate = end ?: start
                selectedTimeSpan = TimeSpan.CUSTOM
            }
        }
    )

    WidgetContainer(
        height = height,
        modifier = modifier.fillMaxWidth(),
        isEditing = isEditing,
        canMoveUp = canMoveUp,
        canMoveDown = canMoveDown,
        onMoveUp = onMoveUp,
        onMoveDown = onMoveDown,
        dragModifier = dragModifier
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val isPrevEnabled = selectedTimeSpan != TimeSpan.ALL_TIME && selectedTimeSpan != TimeSpan.CUSTOM
            val isNextEnabled = isPrevEnabled && timeOffset < 0

            DonutHeader(
                selectedTimeSpan = selectedTimeSpan,
                timeOffset = timeOffset,
                labels = labels,
                selectedLabels = selectedLabels,
                groupSubLabels = groupSubLabels,
                onToggleGroupSubLabels = { groupSubLabels = !groupSubLabels },
                onPrevClick = { timeOffset -= 1 },
                onNextClick = { timeOffset += 1 },
                onRangeClick = { showTimeSelectorModal = true },
                onLabelsChanged = { selectedLabels = it },
                customStartDate = customStartDate,
                customEndDate = customEndDate,
                isPrevEnabled = isPrevEnabled,
                isNextEnabled = isNextEnabled,
                windowInfo = windowInfo
            )

            DonutContent(
                stats = fullyFilteredStats,
                initialShowPercentage = initialShowPercentage,
                selectedTimeSpan = selectedTimeSpan,
                timeOffset = timeOffset,
                windowInfo = windowInfo,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun DonutContent(
    stats: Map<LabelWithColor?, Int>,
    initialShowPercentage: Boolean,
    selectedTimeSpan: TimeSpan,
    timeOffset: Int,
    windowInfo: WindowInfo,
    modifier: Modifier = Modifier
) {
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    val hasData = stats.isNotEmpty() && stats.values.any { it > 0 }
    val noRecordsText = buildNoRecordsText(
        selectedTimeSpan = selectedTimeSpan,
        timeOffset = timeOffset
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        val donutSize = adaptiveDonutSize(
            maxWidth = maxWidth,
            maxHeight = maxHeight,
            isLandscape = isLandscape,
            windowMode = windowInfo.mode
        )

        if (isLandscape) {
            LandscapeDonutLayout(
                stats = stats,
                hasData = hasData,
                donutSize = donutSize,
                initialShowPercentage = initialShowPercentage,
                windowInfo = windowInfo,
                noRecordsText = noRecordsText
            )
        } else {
            val statsHeight = when (windowInfo.mode) {
                WindowMode.SMALL_PORTRAIT,
                WindowMode.SMALL_LANDSCAPE -> maxHeight * 0.25f

                WindowMode.LARGE -> maxHeight * 0.28f
                WindowMode.EXTRA_LARGE -> maxHeight * 0.30f
            }

            PortraitDonutLayout(
                stats = stats,
                hasData = hasData,
                donutSize = donutSize,
                statsHeight = statsHeight,
                initialShowPercentage = initialShowPercentage,
                windowInfo = windowInfo,
                noRecordsText = noRecordsText
            )
        }
    }
}

private fun adaptiveDonutSize(
    maxWidth: Dp,
    maxHeight: Dp,
    isLandscape: Boolean,
    windowMode: WindowMode
): Dp {
    val base = if (isLandscape) {
        min(maxWidth * 0.45f, maxHeight)
    } else {
        min(maxWidth, maxHeight)
    }

    val scale = when (windowMode) {
        WindowMode.SMALL_PORTRAIT -> 0.72f
        WindowMode.SMALL_LANDSCAPE -> 1.05f
        WindowMode.LARGE -> if (isLandscape) 0.85f else 0.58f
        WindowMode.EXTRA_LARGE -> if (isLandscape) 0.75f else 0.50f
    }

    return base * scale
}

@Composable
private fun LandscapeDonutLayout(
    stats: Map<LabelWithColor?, Int>,
    hasData: Boolean,
    donutSize: Dp,
    initialShowPercentage: Boolean,
    noRecordsText: String,
    windowInfo: WindowInfo,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxSize(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .weight(2f)
                .fillMaxSize()
                .padding(start = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            DonutElement(
                stats = if (hasData) stats else mapOf(null to 1),
                modifier = Modifier.size(donutSize)
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            if (hasData) {
                ColumnStatsList(
                    stats = stats,
                    initialShowPercentage = initialShowPercentage,
                    windowInfo = windowInfo,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Text(
                    text = noRecordsText,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun PortraitDonutLayout(
    stats: Map<LabelWithColor?, Int>,
    hasData: Boolean,
    donutSize: Dp,
    statsHeight: Dp,
    initialShowPercentage: Boolean,
    noRecordsText: String,
    windowInfo: WindowInfo,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .alpha(if (hasData) 1f else 0f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                DonutElement(
                    stats = if (hasData) stats else mapOf(null to 1),
                    modifier = Modifier.size(donutSize)
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(statsHeight)
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                RowStatsList(
                    stats = stats,
                    initialShowPercentage = initialShowPercentage,
                    windowInfo = windowInfo,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        if (!hasData) {
            Text(
                text = noRecordsText,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun buildNoRecordsText(
    selectedTimeSpan: TimeSpan,
    timeOffset: Int
): String {
    return when (selectedTimeSpan) {
        TimeSpan.DAY -> when (timeOffset) {
            0 -> stringResource(R.string.noRecordsToday)
            1 -> stringResource(R.string.noRecordsTomorrow)
            -1 -> stringResource(R.string.noRecordsYesterday)
            else -> if (timeOffset > 0) {
                stringResource(R.string.noRecordsInDays, timeOffset)
            } else {
                stringResource(R.string.noRecordsDaysAgo, -timeOffset)
            }
        }
        TimeSpan.WEEK -> when (timeOffset) {
            0 -> stringResource(R.string.noRecordsThisWeek)
            1 -> stringResource(R.string.noRecordsNextWeek)
            -1 -> stringResource(R.string.noRecordsLastWeek)
            else -> if (timeOffset > 0) {
                stringResource(R.string.noRecordsInWeeks, timeOffset)
            } else {
                stringResource(R.string.noRecordsWeeksAgo, -timeOffset)
            }
        }
        TimeSpan.MONTH -> when (timeOffset) {
            0 -> stringResource(R.string.noRecordsThisMonth)
            1 -> stringResource(R.string.noRecordsNextMonth)
            -1 -> stringResource(R.string.noRecordsLastMonth)
            else -> if (timeOffset > 0) {
                stringResource(R.string.noRecordsInMonths, timeOffset)
            } else {
                stringResource(R.string.noRecordsMonthsAgo, -timeOffset)
            }
        }
        TimeSpan.YEAR,
        TimeSpan.ALL_TIME -> stringResource(R.string.noRecordsMessage)
        TimeSpan.CUSTOM -> stringResource(R.string.noRecordsPeriod)
    }
}

private fun computeStatsFromIndex(
    index: ActivityDataIndex,
    timeSpan: TimeSpan,
    timeOffset: Int,
    customStartMillis: Long,
    customEndMillis: Long
): Map<LabelWithColor?, Int> {
    val result = HashMap<LabelWithColor?, Int>()
    val today = LocalDate.now()
    val zone = ZoneId.systemDefault()

    fun addRecord(rec: IndexedRecord) {
        val label = rec.label ?: rec.labelId?.let {
            index.labelsById[it]
        }

        result[label] = (result[label] ?: 0) + rec.durationSeconds
    }

    when (timeSpan) {
        TimeSpan.DAY -> {
            val targetDay = today.plusDays(timeOffset.toLong()).toEpochDay()
            index.byDay[targetDay]?.records?.forEach(::addRecord)
        }

        TimeSpan.WEEK -> {
            val weekStart = today
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                .plusWeeks(timeOffset.toLong())
            for (i in 0 until 7) {
                val epochDay = weekStart.plusDays(i.toLong()).toEpochDay()
                index.byDay[epochDay]?.records?.forEach(::addRecord)
            }
        }

        TimeSpan.MONTH -> {
            val yearMonth = YearMonth.from(today).plusMonths(timeOffset.toLong())

            for (day in 1..yearMonth.lengthOfMonth()) {
                val epochDay = yearMonth.atDay(day).toEpochDay()
                index.byDay[epochDay]?.records?.forEach(::addRecord)
            }
        }

        TimeSpan.YEAR -> {
            val targetYear = today.year + timeOffset
            for ((epochDay, bucket) in index.byDay) {
                if (LocalDate.ofEpochDay(epochDay).year == targetYear) {
                    bucket.records.forEach(::addRecord)
                }
            }
        }

        TimeSpan.ALL_TIME -> {
            index.allRecords.forEach(::addRecord)
        }

        TimeSpan.CUSTOM -> {
            if (customStartMillis > 0L) {
                val startDay = Instant.ofEpochMilli(customStartMillis)
                    .atZone(zone)
                    .toLocalDate()
                    .toEpochDay()

                val endDay = Instant.ofEpochMilli(customEndMillis)
                    .atZone(zone)
                    .toLocalDate()
                    .toEpochDay()

                for (day in startDay..endDay) {
                    index.byDay[day]?.records?.forEach(::addRecord)
                }
            }
        }
    }

    return result
}

@Preview(
    showBackground = true,
    name = "Donut Landscape Preview",
    widthDp = 720,
    heightDp = 320
)
@Composable
fun DonutWidgetLandscapePreview() {
    val todayMillis = System.currentTimeMillis()
    val todayRecords = remember(todayMillis) {
        listOf(
            TimerRecordWithLabel(
                record = TimerRecord(
                    id = 101,
                    value = 2700,
                    startTimestamp = todayMillis - 3_600_000L,
                    labelId = 1,
                    dateTimeMode = DateTimePickMode.DATE_AND_TIME
                ),
                label = sampleLabelsWithColor[0]
            ),
            TimerRecordWithLabel(
                record = TimerRecord(
                    id = 102,
                    value = 1800,
                    startTimestamp = todayMillis - 7_200_000L,
                    labelId = 2,
                    dateTimeMode = DateTimePickMode.DATE_AND_TIME
                ),
                label = sampleLabelsWithColor[1]
            ),
            TimerRecordWithLabel(
                record = TimerRecord(
                    id = 103,
                    value = 1200,
                    startTimestamp = todayMillis - 10_800_000L,
                    labelId = 3,
                    dateTimeMode = DateTimePickMode.DATE_AND_TIME
                ),
                label = sampleLabelsWithColor[2]
            ),
            TimerRecordWithLabel(
                record = TimerRecord(
                    id = 104,
                    value = 900,
                    startTimestamp = todayMillis - 14_400_000L,
                    labelId = null,
                    dateTimeMode = DateTimePickMode.DATE_AND_TIME
                ),
                label = null
            )
        )
    }

    TimerTheme {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.background
        ) {
            Box(modifier = Modifier.padding(16.dp)) {
                DonutWidget(
                    labels = sampleLabelsWithColor,
                    index = buildActivityIndex(
                        records = todayRecords,
                        labels = sampleLabelsWithColor,
                        zoneId = ZoneId.systemDefault()
                    ),
                    height = 280.dp,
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

@Preview(showBackground = true, name = "Donut Container Theme Preview")
@Composable
fun DonutWidgetPreview(
    @PreviewParameter(HeaderPreviewProvider::class) state: HeaderPreviewState
) {
    val todayMillis = System.currentTimeMillis()
    val todayRecords = remember(todayMillis) {
        listOf(
            TimerRecordWithLabel(
                record = TimerRecord(
                    id = 101,
                    value = 2700,
                    startTimestamp = todayMillis - 3_600_000L,
                    labelId = 1,
                    dateTimeMode = DateTimePickMode.DATE_AND_TIME
                ),
                label = sampleLabelsWithColor[0]
            ),
            TimerRecordWithLabel(
                record = TimerRecord(
                    id = 102,
                    value = 1800,
                    startTimestamp = todayMillis - 7_200_000L,
                    labelId = 2,
                    dateTimeMode = DateTimePickMode.DATE_AND_TIME
                ),
                label = sampleLabelsWithColor[1]
            ),
            TimerRecordWithLabel(
                record = TimerRecord(
                    id = 103,
                    value = 1200,
                    startTimestamp = todayMillis - 10_800_000L,
                    labelId = 3,
                    dateTimeMode = DateTimePickMode.DATE_AND_TIME
                ),
                label = sampleLabelsWithColor[2]
            ),
            TimerRecordWithLabel(
                record = TimerRecord(
                    id = 104,
                    value = 900,
                    startTimestamp = todayMillis - 14_400_000L,
                    labelId = null,
                    dateTimeMode = DateTimePickMode.DATE_AND_TIME
                ),
                label = null
            )
        )
    }

    TimerTheme(themeMode = state.themeMode) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.background
        ) {
            Box(modifier = Modifier.padding(16.dp)) {
                DonutWidget(
                    labels = sampleLabelsWithColor,
                    index = buildActivityIndex(
                        records = todayRecords,
                        labels = sampleLabelsWithColor,
                        zoneId = ZoneId.systemDefault()
                    ),
                    initialTimeSpan = state.timeSpan,
                    height = 360.dp,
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
