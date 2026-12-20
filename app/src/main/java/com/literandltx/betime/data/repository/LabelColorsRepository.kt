package com.literandltx.betime.data.repository

import com.literandltx.betime.data.model.LabelColor
import kotlinx.coroutines.flow.Flow

interface LabelColorsRepository {

    fun observeAllColors(): Flow<List<LabelColor>>

    suspend fun findAllColors(): List<LabelColor>

    suspend fun isColorInUse(colorId: Int): Boolean

    suspend fun insert(color: LabelColor): Long

    suspend fun delete(color: LabelColor)

}
