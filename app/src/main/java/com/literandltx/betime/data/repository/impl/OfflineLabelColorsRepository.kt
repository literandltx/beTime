package com.literandltx.betime.data.repository.impl

import com.literandltx.betime.data.dao.LabelColorDao
import com.literandltx.betime.data.model.LabelColor
import com.literandltx.betime.data.repository.LabelColorsRepository
import kotlinx.coroutines.flow.Flow

class OfflineLabelColorsRepository(
    private val labelColorDao: LabelColorDao
) : LabelColorsRepository {

    override fun getAllColorsStream(): Flow<List<LabelColor>> = labelColorDao.getAllColors()

    override suspend fun getAllColorsOnce(): List<LabelColor> = labelColorDao.getAllColorsOnce()

    override fun getColorStream(id: Int): Flow<LabelColor?> = labelColorDao.getColor(id)

    override suspend fun isColorInUse(colorId: Int): Boolean = labelColorDao.isColorInUse(colorId)

    override suspend fun insertColor(color: LabelColor): Long = labelColorDao.insert(color)

    override suspend fun insertAll(colors: List<LabelColor>) = labelColorDao.insertAll(colors)

    override suspend fun updateColor(color: LabelColor) = labelColorDao.update(color)

    override suspend fun deleteColor(color: LabelColor) {
        if (color.id != 0 && labelColorDao.isColorInUse(color.id)) {
//            throw IllegalStateException("Color id=${color.id} is still used by labels")
            return
        }
        labelColorDao.delete(color)
    }
}
