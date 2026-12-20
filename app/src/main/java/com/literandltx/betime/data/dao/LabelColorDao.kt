package com.literandltx.betime.data.dao

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import com.literandltx.betime.data.model.LabelColor
import kotlinx.coroutines.flow.Flow

@Dao
interface LabelColorDao {

    @Query("SELECT * FROM label_colors ORDER BY order_index ASC, id ASC")
    fun observeAllColors(): Flow<List<LabelColor>>

    @Query("SELECT * FROM label_colors ORDER BY order_index ASC, id ASC")
    suspend fun findAllColors(): List<LabelColor>

    @Query("SELECT EXISTS(SELECT 1 FROM labels WHERE color_id = :colorId)")
    suspend fun isColorInUse(colorId: Int): Boolean

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(color: LabelColor): Long

    @Delete
    suspend fun delete(color: LabelColor)

}
