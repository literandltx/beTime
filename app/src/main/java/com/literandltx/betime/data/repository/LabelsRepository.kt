package com.literandltx.betime.data.repository

import com.literandltx.betime.data.model.Label
import com.literandltx.betime.data.model.LabelWithColor
import kotlinx.coroutines.flow.Flow

interface LabelsRepository {

    fun getAllLabelsStream(): Flow<List<Label>>

    fun getAllLabelsWithColorStream(): Flow<List<LabelWithColor>>

    fun getRootLabelsStream(): Flow<List<Label>>

    fun getSubLabelsStream(parentId: Int): Flow<List<Label>>

    fun getLabelStream(id: Int): Flow<Label?>

    fun getLabelWithColorStream(id: Int): Flow<LabelWithColor?>

    suspend fun insertLabel(label: Label)

    suspend fun insertAll(labels: List<Label>)

    suspend fun deleteLabel(label: Label)

    suspend fun updateLabel(label: Label)

    suspend fun updateLabels(labels: List<Label>)

    suspend fun archiveLabel(label: Label)

    suspend fun unarchiveLabel(label: Label)

}
