package com.literandltx.betime.data.model

import androidx.compose.ui.graphics.Color
import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "label_colors")
data class LabelColor(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    @ColumnInfo(name = "color")
    val colorArgb: Int,

    @ColumnInfo(name = "order_index")
    val orderIndex: Int = 0
) {
    val composeColor: Color get() = Color(colorArgb)
}
