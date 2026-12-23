package com.literandltx.betime.util.transfer

import com.literandltx.betime.data.model.LabelColor
import com.literandltx.betime.data.model.LabelWithColor
import com.literandltx.betime.data.model.TimerOption
import com.literandltx.betime.data.model.TimerRecord

object CsvExporter {
    fun exportCsvContent(
        labels: List<LabelWithColor>,
        colors: List<LabelColor>,
        records: List<TimerRecord>,
        timerOptions: List<TimerOption> = emptyList()
    ): String {
        val colorsById = colors.associateBy { it.id }
        val csvRows = mutableListOf<String>()

        csvRows.add(CsvSchema.SECTION_LABELS)
        csvRows.add(CsvSchema.labelColumns.joinToString(","))
        labels
            .map { it.label }
            .forEach { label ->
                val colorArgb = colorsById[label.colorId]?.colorArgb ?: 0
                csvRows.add(
                    CsvSchema.formatRow(
                        listOf(
                            label.id,
                            label.parentId,
                            label.name,
                            colorArgb,
                            label.orderIndex,
                            label.isUncertainOnly,
                            label.isArchived
                        )
                    )
                )
            }

        csvRows.add("")
        csvRows.add(CsvSchema.SECTION_RECORDS)
        csvRows.add(CsvSchema.recordColumns.joinToString(","))
        records.forEach { record ->
            csvRows.add(
                CsvSchema.formatRow(
                    listOf(
                        record.id,
                        record.value,
                        record.startTimestamp,
                        record.labelId,
                        record.dateTimeMode.name
                    )
                )
            )
        }

        if (timerOptions.isNotEmpty()) {
            csvRows.add("")
            csvRows.add(CsvSchema.SECTION_TIMER_OPTIONS)
            csvRows.add(CsvSchema.timerOptionColumns.joinToString(","))
            timerOptions.forEach { option ->
                csvRows.add(
                    CsvSchema.formatRow(
                        listOf(
                            option.id,
                            option.value
                        )
                    )
                )
            }
        }

        return csvRows.joinToString("\n")
    }
}
