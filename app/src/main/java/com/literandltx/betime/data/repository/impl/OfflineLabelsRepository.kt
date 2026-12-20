package com.literandltx.betime.data.repository.impl

import com.literandltx.betime.data.dao.LabelDao
import com.literandltx.betime.data.model.Label
import com.literandltx.betime.data.model.LabelWithColor
import com.literandltx.betime.data.repository.LabelsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class OfflineLabelsRepository(
    private val labelDao: LabelDao
) : LabelsRepository {

    override fun observeAllLabelsWithColor(): Flow<List<LabelWithColor>> = labelDao.observeAllLabelsWithColor()

    override suspend fun insert(label: Label) {
        validateHierarchy(label)
        labelDao.insert(label)
    }

    override suspend fun insertAll(labels: List<Label>) {
        labels.forEach { validateHierarchy(it) }
        labelDao.insertAll(labels)
    }

    override suspend fun delete(label: Label) = labelDao.delete(label)

    override suspend fun update(label: Label) {
        validateHierarchy(label)
        labelDao.update(label)
    }

    override suspend fun updateAll(labels: List<Label>) {
        labels.forEach { validateHierarchy(it) }
        labelDao.updateLabels(labels)
    }

    override suspend fun archiveLabel(label: Label) {
        labelDao.setLabelArchived(labelId = label.id, isArchived = true)

        if (label.parentId == null) {
            labelDao.setSubLabelsArchived(parentId = label.id, isArchived = true)
        }
    }

    override suspend fun unarchiveLabel(label: Label) {
        labelDao.setLabelArchived(labelId = label.id, isArchived = false)
    }

    private suspend fun validateHierarchy(label: Label) {
        val targetParentId = label.parentId ?: return

        if (label.id != 0 && label.id == targetParentId) {
            throw IllegalArgumentException("Label cannot be its own parent")
        }

        val parent = labelDao.observeLabel(targetParentId).firstOrNull()
            ?: throw IllegalArgumentException("Parent label with id=$targetParentId does not exist")

        if (parent.parentId != null) {
            throw IllegalArgumentException("Only a single level of sub-labels is allowed")
        }

        if (label.id != 0 && labelDao.hasSubLabels(label.id)) {
            throw IllegalArgumentException("Label with existing sub-labels cannot become a sub-label")
        }
    }

}
