package com.literandltx.betime.data.repository.impl

import com.literandltx.betime.data.dao.LabelColorDao
import com.literandltx.betime.data.model.LabelColor
import com.literandltx.betime.data.repository.LabelColorsRepository
import kotlinx.coroutines.flow.Flow

class OfflineLabelColorsRepository(
    private val labelColorDao: LabelColorDao
) : LabelColorsRepository {

    override fun observeAllColors(): Flow<List<LabelColor>> = labelColorDao.observeAllColors()

    override suspend fun findAllColors(): List<LabelColor> = labelColorDao.findAllColors()

    override suspend fun isColorInUse(colorId: Int): Boolean = labelColorDao.isColorInUse(colorId)

    override suspend fun insert(color: LabelColor): Long = labelColorDao.insert(color)

    override suspend fun delete(color: LabelColor) {
        if (color.id != 0 && labelColorDao.isColorInUse(color.id)) {
            return
        }
        labelColorDao.delete(color)
    }

}
