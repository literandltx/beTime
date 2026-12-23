package com.literandltx.betime.ui.screens.activity

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.literandltx.betime.data.model.DateTimePickMode
import com.literandltx.betime.data.model.LabelWithColor
import com.literandltx.betime.data.model.TimerRecordWithLabel
import com.literandltx.betime.data.preferences.SettingsPreferences
import com.literandltx.betime.data.repository.LabelsRepository
import com.literandltx.betime.data.repository.TimerRecordRepository
import com.literandltx.betime.ui.screens.activity.widgets.WidgetType
import com.literandltx.betime.util.constants.STOP_TIMEOUT_MILLIS
import java.time.Instant
import java.time.ZoneId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class IndexedRecord(
    val id: Int,
    val startTimestampMillis: Long,
    val startHourFloat: Float,
    val durationSeconds: Int,
    val labelId: Int?,
    val label: LabelWithColor?,
    val dateTimeMode: DateTimePickMode = DateTimePickMode.DATE_AND_TIME
)

data class DayActivityBucket(
    val epochDay: Long,
    val totalSeconds: Int,
    val recordCount: Int,
    val records: List<IndexedRecord>
)

data class ActivityDataIndex(
    val byDay: Map<Long, DayActivityBucket> = emptyMap(),
    val labelsById: Map<Int, LabelWithColor> = emptyMap(),
    val allRecords: List<IndexedRecord> = emptyList(),
    val maxPinnedDurationSeconds: Int = 0
)

data class ActivityUiState(
    val labels: List<LabelWithColor> = emptyList(),
    val records: List<TimerRecordWithLabel> = emptyList(),
    val index: ActivityDataIndex = ActivityDataIndex(),
    val widgetOrder: List<WidgetType> = SettingsPreferences.DEFAULT_ACTIVITY_WIDGET_ORDER,
    val isBottomNavEnabled: Boolean = SettingsPreferences.DEFAULT_BOTTOM_NAV_ENABLED
)

class ActivityViewModel(
    labelsRepository: LabelsRepository,
    timerRecordRepository: TimerRecordRepository,
    private val settingsPreferences: SettingsPreferences
) : ViewModel() {

    val activityUiState: StateFlow<ActivityUiState> = combine(
        labelsRepository.observeAllLabelsWithColor(),
        timerRecordRepository.observeAllTimerRecords(),
        settingsPreferences.activityWidgetOrderFlow,
        settingsPreferences.bottomNavEnabledFlow
    ) { labels, records, widgetOrder, isBottomNavEnabled ->
        val index = buildActivityIndex(
            records = records,
            labels = labels,
            zoneId = ZoneId.systemDefault()
        )
        ActivityUiState(
            labels = labels,
            records = records,
            index = index,
            widgetOrder = widgetOrder,
            isBottomNavEnabled = isBottomNavEnabled
        )
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = ActivityUiState()
        )

    fun updateWidgetOrder(newOrder: List<WidgetType>) {
        viewModelScope.launch {
            settingsPreferences.setActivityWidgetOrder(newOrder)
        }
    }
}

internal fun buildActivityIndex(
    records: List<TimerRecordWithLabel>,
    labels: List<LabelWithColor>,
    zoneId: ZoneId
): ActivityDataIndex {
    val labelsById = labels.associateBy { it.label.id }

    if (records.isEmpty()) {
        return ActivityDataIndex(
            labelsById = labelsById
        )
    }

    var maxPinnedDurationSeconds = 0
    val groupedByDay = HashMap<Long, MutableList<IndexedRecord>>()
    val allIndexed = ArrayList<IndexedRecord>(records.size)

    for (details in records) {
        val rec = details.record
        val zdt = Instant.ofEpochMilli(rec.startTimestamp).atZone(zoneId)
        val startHourFloat = zdt.hour + zdt.minute / 60f + zdt.second / 3600f

        val resolvedLabel = details.label ?: rec.labelId?.let { labelsById[it] }

        val indexed = IndexedRecord(
            id = rec.id,
            startTimestampMillis = rec.startTimestamp,
            startHourFloat = startHourFloat,
            durationSeconds = rec.value,
            labelId = rec.labelId,
            label = resolvedLabel,
            dateTimeMode = rec.dateTimeMode
        )

        allIndexed.add(indexed)

        val isPinnedToDay = rec.startTimestamp > 0L && (
                rec.dateTimeMode == DateTimePickMode.DATE_AND_TIME ||
                        rec.dateTimeMode == DateTimePickMode.DATE_ONLY
                )

        if (isPinnedToDay) {
            val epochDay = zdt.toLocalDate().toEpochDay()
            groupedByDay.getOrPut(epochDay) { ArrayList() }.add(indexed)
            if (indexed.durationSeconds > maxPinnedDurationSeconds) {
                maxPinnedDurationSeconds = indexed.durationSeconds
            }
        }
    }

    val buckets = HashMap<Long, DayActivityBucket>(groupedByDay.size)

    for ((day, dayRecords) in groupedByDay) {
        buckets[day] = DayActivityBucket(
            epochDay = day,
            totalSeconds = dayRecords.sumOf { it.durationSeconds },
            recordCount = dayRecords.size,
            records = dayRecords
        )
    }

    return ActivityDataIndex(
        byDay = buckets,
        labelsById = labelsById,
        allRecords = allIndexed,
        maxPinnedDurationSeconds = maxPinnedDurationSeconds
    )
}
