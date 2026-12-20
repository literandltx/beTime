package com.literandltx.betime.data.repository

import com.literandltx.betime.data.model.Label
import com.literandltx.betime.data.model.LabelWithColor
import kotlinx.coroutines.flow.Flow

interface LabelsRepository {

    fun observeAllLabelsWithColor(): Flow<List<LabelWithColor>>

    suspend fun insert(label: Label)

    suspend fun insertAll(labels: List<Label>)

    suspend fun delete(label: Label)

    suspend fun update(label: Label)

    suspend fun updateAll(labels: List<Label>)

    suspend fun archiveLabel(label: Label)

    suspend fun unarchiveLabel(label: Label)

}
