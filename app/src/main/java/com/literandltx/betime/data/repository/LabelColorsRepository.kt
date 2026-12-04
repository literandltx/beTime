package com.literandltx.betime.data.repository

import com.literandltx.betime.data.model.LabelColor
import kotlinx.coroutines.flow.Flow

interface LabelColorsRepository {

    fun getAllColorsStream(): Flow<List<LabelColor>>

    suspend fun getAllColorsOnce(): List<LabelColor>

    fun getColorStream(id: Int): Flow<LabelColor?>

    suspend fun isColorInUse(colorId: Int): Boolean

    suspend fun insertColor(color: LabelColor): Long

    suspend fun insertAll(colors: List<LabelColor>)

    suspend fun updateColor(color: LabelColor)

    suspend fun deleteColor(color: LabelColor)
}
