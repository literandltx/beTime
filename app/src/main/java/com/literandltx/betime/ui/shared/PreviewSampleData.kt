package com.literandltx.betime.ui.shared

import androidx.compose.material3.windowsizeclass.WindowHeightSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import com.literandltx.betime.data.model.DateTimePickMode
import com.literandltx.betime.data.model.Label
import com.literandltx.betime.data.model.LabelColor
import com.literandltx.betime.data.model.LabelWithColor
import com.literandltx.betime.data.model.TimerOption
import com.literandltx.betime.data.model.TimerRecord
import com.literandltx.betime.data.model.TimerRecordWithLabel
import com.literandltx.betime.ui.shared.window.WindowInfo
import kotlin.collections.listOf

val previewWindowInfo = WindowInfo(
    widthSizeClass = WindowWidthSizeClass.Compact,
    heightSizeClass = WindowHeightSizeClass.Medium,
    isLandscape = false,
    isImeVisible = false
)

val sampleTimerOptions = listOf(
    TimerOption(id = 3, value = 15),
    TimerOption(id = 4, value = 25),
    TimerOption(id = 5, value = 45),
    TimerOption(id = 6, value = 60),
    TimerOption(id = 7, value = 90),
    TimerOption(id = 7, value = 120),
)

val sampleColors = listOf(
    LabelColor(id = 1, colorArgb = 0xFF3478F6.toInt(), orderIndex = 0),
    LabelColor(id = 2, colorArgb = 0xFFF34F59.toInt(), orderIndex = 1),
    LabelColor(id = 3, colorArgb = 0xFF4CAF50.toInt(), orderIndex = 2),
    LabelColor(id = 4, colorArgb = 0xFFFFB900.toInt(), orderIndex = 3),
    LabelColor(id = 5, colorArgb = 0xFFAB47BC.toInt(), orderIndex = 4),
    LabelColor(id = 6, colorArgb = 0xFFFF7043.toInt(), orderIndex = 5),
    LabelColor(id = 7, colorArgb = 0xFF26A69A.toInt(), orderIndex = 6),
    LabelColor(id = 8, colorArgb = 0xFFEC407A.toInt(), orderIndex = 7),
    LabelColor(id = 8, colorArgb = 0xAFEC40AA.toInt(), orderIndex = 8)
)

val sampleLabels = listOf(
    Label(id = 1, name = "Work & Coding", colorId = 1, orderIndex = 0),
    Label(id = 2, name = "English", colorId = 2, orderIndex = 1),
    Label(id = 3, name = "Study", colorId = 3, orderIndex = 2),
    Label(id = 4, name = "Exercise", colorId = 4, orderIndex = 3)
)

val sampleLabelsWithColor = sampleLabels.map { label ->
    LabelWithColor(
        label = label,
        color = sampleColors.first { it.id == label.colorId }
    )
}

val sampleArchiveLabelsWithColor = listOf(
    LabelWithColor(
        label = Label(
            id = 1,
            colorId = 1,
            name = "Work",
            orderIndex = 0,
            isArchived = false
        ),
        color = LabelColor(
            id = 1,
            colorArgb = 0xFF2E7D32.toInt()
        )
    ),
    LabelWithColor(
        label = Label(
            id = 2,
            colorId = 2,
            name = "Focus Work",
            orderIndex = 1,
            parentId = 1,
            isArchived = true
        ),
        color = LabelColor(
            id = 2,
            colorArgb = 0xFFC62828.toInt()
        )
    ),
    LabelWithColor(
        label = Label(
            id = 3,
            colorId = 3,
            name = "sub 2",
            orderIndex = 2,
            parentId = 1,
            isArchived = true
        ),
        color = LabelColor(
            id = 3,
            colorArgb = 0xFFF9A825.toInt()
        )
    ),
    LabelWithColor(
        label = Label(
            id = 4,
            colorId = 4,
            name = "Chill",
            orderIndex = 3,
            isArchived = true
        ),
        color = LabelColor(
            id = 4,
            colorArgb = 0xFFC2185B.toInt()
        )
    )
)

fun sampleTimerRecordsWithLabel(now: Long = 1_700_000_000_000L) = listOf(
    TimerRecordWithLabel(
        record = TimerRecord(
            id = 1,
            value = 2700,
            startTimestamp = now,
            labelId = 1,
            dateTimeMode = DateTimePickMode.DATE_AND_TIME
        ),
        label = sampleLabelsWithColor[0]
    ),
    TimerRecordWithLabel(
        record = TimerRecord(
            id = 2,
            value = 1800,
            startTimestamp = now - 86_400_000L,
            labelId = 2,
            dateTimeMode = DateTimePickMode.DATE_AND_TIME
        ),
        label = sampleLabelsWithColor[1]
    ),
    TimerRecordWithLabel(
        record = TimerRecord(
            id = 3,
            value = 900,
            startTimestamp = now - 172_800_000L,
            labelId = null,
            dateTimeMode = DateTimePickMode.DATE_AND_TIME
        ),
        label = null
    )
)

val singleSampleTimerRecordWithDetails = TimerRecordWithLabel(
    record = TimerRecord(
        id = 1,
        value = 145,
        startTimestamp = System.currentTimeMillis(),
        labelId = 1,
        dateTimeMode = DateTimePickMode.DATE_AND_TIME
    ),
    label = LabelWithColor(
        label = Label(
            id = 1,
            name = "Work & Coding",
            colorId = 1,
            orderIndex = 0
        ),
        color = LabelColor(
            id = 1,
            colorArgb = 0xFF6200EE.toInt(),
            orderIndex = 0
        )
    )
)

val singleSampleTimerRecordDetailsWithoutLabel = TimerRecordWithLabel(
    record = TimerRecord(
        id = 2,
        value = 1115,
        startTimestamp = 0L,
        labelId = null,
        dateTimeMode = DateTimePickMode.DATE_AND_TIME
    ),
    label = null
)
