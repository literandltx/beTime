package com.literandltx.betime.util

import com.literandltx.betime.data.model.DateTimePickMode
import com.literandltx.betime.data.model.Label
import com.literandltx.betime.data.model.LabelColor
import com.literandltx.betime.data.model.TimerOption
import com.literandltx.betime.data.model.TimerRecord
import com.literandltx.betime.data.repository.LabelColorsRepository

data class ImportedLabelDraft(
    val id: Int,
    val parentId: Int? = null,
    val name: String,
    val colorArgb: Int,
    val orderIndex: Int = 0,
    val isUncertainOnly: Boolean = true,
    val isArchived: Boolean = false
)

data class ImportedData(
    val labels: List<ImportedLabelDraft>,
    val records: List<TimerRecord>,
    val timerOptions: List<TimerOption> = emptyList()
)

object CsvImporter {
    private enum class Section {
        NONE,
        LABELS,
        RECORDS,
        TIMER_OPTIONS
    }

    fun parseCsvContent(text: String): ImportedData {
        val lines = text.lineSequence()
        var currentSection = Section.NONE
        var currentHeaders: Map<String, Int>? = null

        val labelsToPut = mutableListOf<ImportedLabelDraft>()
        val recordsToPut = mutableListOf<TimerRecord>()
        val timerOptionsToPut = mutableListOf<TimerOption>()

        for (rawLine in lines) {
            val line = rawLine.trim()
            if (line.isEmpty()) continue

            when (line) {
                CsvSchema.SECTION_LABELS -> {
                    currentSection = Section.LABELS
                    currentHeaders = null
                    continue
                }
                CsvSchema.SECTION_RECORDS -> {
                    currentSection = Section.RECORDS
                    currentHeaders = null
                    continue
                }
                CsvSchema.SECTION_TIMER_OPTIONS -> {
                    currentSection = Section.TIMER_OPTIONS
                    currentHeaders = null
                    continue
                }
            }

            if (currentSection == Section.NONE) continue

            val cells = CsvSchema.parseLine(line)

            if (currentHeaders == null) {
                currentHeaders = cells.withIndex().associate { (index, name) -> name.trim() to index }
                continue
            }

            val row = CsvRow(currentHeaders, cells)

            when (currentSection) {
                Section.LABELS -> {
                    labelsToPut.add(
                        ImportedLabelDraft(
                            id = row.getInt("id") ?: 0,
                            parentId = row.getInt("parentId"),
                            name = row.getString("name").orEmpty(),
                            colorArgb = row.getInt("colorArgb") ?: 0,
                            orderIndex = row.getInt("orderIndex") ?: 0,
                            isUncertainOnly = row.getBoolean("isUncertainOnly") ?: true,
                            isArchived = row.getBoolean("isArchived") ?: false
                        )
                    )
                }

                Section.RECORDS -> {
                    recordsToPut.add(
                        TimerRecord(
                            id = row.getInt("id") ?: 0,
                            value = row.getInt("value") ?: 0,
                            startTimestamp = row.getLong("startTimestamp") ?: 0L,
                            labelId = row.getInt("labelId"),
                            dateTimeMode = row.getEnum("dateTimeMode", DateTimePickMode.DATE_AND_TIME)
                        )
                    )
                }

                Section.TIMER_OPTIONS -> {
                    val value = row.getInt("value") ?: continue
                    timerOptionsToPut.add(
                        TimerOption(
                            id = row.getInt("id") ?: 0,
                            value = value
                        )
                    )
                }

                Section.NONE -> Unit
            }
        }

        return ImportedData(
            labels = labelsToPut,
            records = recordsToPut,
            timerOptions = timerOptionsToPut
        )
    }
}

suspend fun resolveLabelsForImport(
    drafts: List<ImportedLabelDraft>,
    labelColorsRepository: LabelColorsRepository
): List<Label> {
    val existingColors = labelColorsRepository.getAllColorsOnce()
        .associateBy { it.colorArgb }
        .toMutableMap()

    val sortedDrafts = sortLabelsParentsFirst(drafts)

    return sortedDrafts.map { draft ->
        val existingColor = existingColors[draft.colorArgb]
        val colorId = if (existingColor != null) {
            existingColor.id
        } else {
            val nextOrderIndex = existingColors.size
            val newId = labelColorsRepository.insertColor(
                LabelColor(
                    colorArgb = draft.colorArgb,
                    orderIndex = nextOrderIndex
                )
            ).toInt()
            existingColors[draft.colorArgb] = LabelColor(
                id = newId,
                colorArgb = draft.colorArgb,
                orderIndex = nextOrderIndex
            )
            newId
        }

        Label(
            id = draft.id,
            parentId = draft.parentId,
            name = draft.name,
            colorId = colorId,
            orderIndex = draft.orderIndex,
            isUncertainOnly = draft.isUncertainOnly,
            isArchived = draft.isArchived
        )
    }
}

private fun sortLabelsParentsFirst(drafts: List<ImportedLabelDraft>): List<ImportedLabelDraft> {
    val remaining = drafts.toMutableList()
    val resolvedIds = mutableSetOf<Int>()
    val ordered = mutableListOf<ImportedLabelDraft>()

    while (remaining.isNotEmpty()) {
        val iterator = remaining.iterator()
        var progressed = false

        while (iterator.hasNext()) {
            val draft = iterator.next()
            val parentId = draft.parentId
            if (parentId == null || parentId in resolvedIds || drafts.none { it.id == parentId }) {
                ordered.add(draft)
                resolvedIds.add(draft.id)
                iterator.remove()
                progressed = true
            }
        }

        if (!progressed) {
            ordered.addAll(remaining)
            break
        }
    }

    return ordered
}
