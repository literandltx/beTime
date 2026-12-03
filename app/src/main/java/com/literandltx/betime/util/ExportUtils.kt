package com.literandltx.betime.util

import com.literandltx.betime.data.model.LabelColor
import com.literandltx.betime.data.model.LabelWithColor
import com.literandltx.betime.data.model.TimerRecord

object CsvExporter {
    fun exportCsvContent(
        labels: List<LabelWithColor>,
        colors: List<LabelColor>,
        records: List<TimerRecord>
    ): String {
        val colorsById = colors.associateBy { it.id }
        val csvRows = mutableListOf<String>()

        csvRows.add("--- LABELS ---")
        csvRows.add("id,name,colorArgb,orderIndex")
        labels
            .map { l -> l.label }
            .forEach { l ->
            val colorArgb = colorsById[l.colorId]?.colorArgb ?: 0
            csvRows.add("${l.id},\"${l.name}\",${colorArgb},${l.orderIndex}")
        }

        csvRows.add("")
        csvRows.add("--- RECORDS ---")
        csvRows.add("id,value,startTimestamp,labelId")
        records.forEach { r ->
            csvRows.add("${r.id},${r.value},${r.startTimestamp},${r.labelId ?: ""}")
        }

        return csvRows.joinToString("\n")
    }
}
