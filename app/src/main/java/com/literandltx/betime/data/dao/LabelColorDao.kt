package com.literandltx.betime.data.dao

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Update
import com.literandltx.betime.data.model.LabelColor
import kotlinx.coroutines.flow.Flow

@Dao
interface LabelColorDao {

    @Query("SELECT * FROM label_colors ORDER BY order_index ASC, id ASC")
    fun getAllColors(): Flow<List<LabelColor>>

    @Query("SELECT * FROM label_colors ORDER BY order_index ASC, id ASC")
    suspend fun getAllColorsOnce(): List<LabelColor>

    @Query("SELECT * FROM label_colors WHERE id = :id")
    fun getColor(id: Int): Flow<LabelColor?>

    @Query("SELECT EXISTS(SELECT 1 FROM labels WHERE color_id = :colorId)")
    suspend fun isColorInUse(colorId: Int): Boolean

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(color: LabelColor): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(colors: List<LabelColor>)

    @Update
    suspend fun update(color: LabelColor)

    @Delete
    suspend fun delete(color: LabelColor)
}
