package com.literandltx.betime.data.model

import androidx.room3.ColumnInfo
import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey
import androidx.room3.Relation

@Entity(
    tableName = "labels",
    foreignKeys = [
        ForeignKey(
            entity = Label::class,
            parentColumns = ["id"],
            childColumns = ["parent_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = LabelColor::class,
            parentColumns = ["id"],
            childColumns = ["color_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["parent_id"]),
        Index(value = ["color_id"])
    ]
)
data class Label(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    @ColumnInfo(name = "parent_id")
    val parentId: Int? = null,

    @ColumnInfo(name = "name")
    val name: String,

    @ColumnInfo(name = "color_id", defaultValue = "1")
    val colorId: Int,

    @ColumnInfo(name = "order_index")
    val orderIndex: Int = 0,

    @ColumnInfo(name = "is_uncertain_only")
    val isUncertainOnly: Boolean = true,

    @ColumnInfo(name = "is_archived", defaultValue = "0")
    val isArchived: Boolean = false
)

data class LabelWithColor(
    @Embedded val label: Label,

    @Relation(
        parentColumns = ["color_id"],
        entityColumns = ["id"]
    )
    val color: LabelColor?
)
