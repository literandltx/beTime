package com.literandltx.betime.ui.screens.logs

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.literandltx.betime.data.model.DateTimePickMode
import com.literandltx.betime.data.model.Label
import com.literandltx.betime.data.model.LabelColor
import com.literandltx.betime.data.model.LabelWithColor
import com.literandltx.betime.data.model.TimerRecord
import com.literandltx.betime.data.model.TimerRecordWithLabel
import com.literandltx.betime.data.preferences.SettingsPreferences
import com.literandltx.betime.data.repository.LabelColorsRepository
import com.literandltx.betime.data.repository.LabelsRepository
import com.literandltx.betime.data.repository.TimerRecordRepository
import com.literandltx.betime.util.CsvExporter
import com.literandltx.betime.util.CsvImporter
import com.literandltx.betime.util.STOP_TIMEOUT_MILLIS
import com.literandltx.betime.util.resolveLabelsForImport
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LogsUiState(
    val records: List<TimerRecordWithLabel> = emptyList(),
    val labels: List<LabelWithColor> = emptyList(),
    val colors: List<LabelColor> = emptyList(),
    val isFabEnabled: Boolean = false
)

class LogsViewModel(
    private val labelsRepository: LabelsRepository,
    private val timerRecordRepository: TimerRecordRepository,
    private val labelColorsRepository: LabelColorsRepository,
    settingsPreferences: SettingsPreferences
) : ViewModel() {

    val logsUiState: StateFlow<LogsUiState> = combine(
        labelsRepository.getAllLabelsWithColorStream(),
        timerRecordRepository.getAllTimerRecords(),
        labelColorsRepository.getAllColorsStream(),
        settingsPreferences.logsFabEnabledFlow
    ) { labels, records, colors, isFabEnabled ->
        Log.d(
            "TimerDebug",
            "LogsViewModel State Update: Fetched ${labels.size} labels, ${records.size} records, FAB: $isFabEnabled."
        )

        LogsUiState(
            labels = labels.filterNot { label -> label.label.isArchived },
            records = records,
            colors = colors,
            isFabEnabled = isFabEnabled
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = LogsUiState()
    )

    fun insert(timerRecord: TimerRecord) {
        viewModelScope.launch {
            timerRecordRepository.insert(timerRecord)
        }
    }

    fun insert(
        durationSeconds: Int,
        startTimestamp: Long,
        labelId: Int?,
        dateTimeMode: DateTimePickMode = DateTimePickMode.DATE_AND_TIME
    ) {
        insert(
            TimerRecord(
                value = durationSeconds,
                startTimestamp = startTimestamp,
                labelId = labelId,
                dateTimeMode = dateTimeMode
            )
        )
    }

    fun update(timerRecord: TimerRecord) {
        viewModelScope.launch {
            timerRecordRepository.update(timerRecord)
        }
    }

    fun delete(timerRecord: TimerRecord) {
        viewModelScope.launch {
            timerRecordRepository.delete(timerRecord)
        }
    }

    fun exportCsvContent(): String {
        return CsvExporter.exportCsvContent(
            labels = logsUiState.value.labels,
            colors = logsUiState.value.colors,
            records = logsUiState.value.records.map { it.record }
        )
    }

    fun importCsvContent(text: String) {
        val importedData = CsvImporter.parseCsvContent(text)

        viewModelScope.launch {
            if (importedData.labels.isNotEmpty()) {
                val resolvedLabels = resolveLabelsForImport(
                    drafts = importedData.labels,
                    labelColorsRepository = labelColorsRepository
                )
                labelsRepository.insertAll(resolvedLabels)
            }
            if (importedData.records.isNotEmpty()) {
                timerRecordRepository.insertAll(importedData.records)
            }
        }
    }
}
