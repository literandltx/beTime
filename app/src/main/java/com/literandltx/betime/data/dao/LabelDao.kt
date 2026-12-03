package com.literandltx.betime.data.dao

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Update
import com.literandltx.betime.data.model.Label
import com.literandltx.betime.data.model.LabelWithColor
import kotlinx.coroutines.flow.Flow

@Dao
interface LabelDao {

    @Query("SELECT * FROM labels ORDER BY order_index ASC")
    fun getAllLabels(): Flow<List<Label>>

    @Query("SELECT * FROM labels WHERE parent_id IS NULL ORDER BY order_index ASC")
    fun getRootLabels(): Flow<List<Label>>

    @Query("SELECT * FROM labels WHERE parent_id = :parentId ORDER BY order_index ASC")
    fun getSubLabels(parentId: Int): Flow<List<Label>>

    @Query("SELECT * FROM labels WHERE id = :id")
    fun getLabel(id: Int): Flow<Label?>

    @Transaction
    @Query("SELECT * FROM labels ORDER BY order_index ASC")
    fun getAllLabelsWithColor(): Flow<List<LabelWithColor>>

    @Transaction
    @Query("SELECT * FROM labels WHERE parent_id IS NULL ORDER BY order_index ASC")
    fun getRootLabelsWithColor(): Flow<List<LabelWithColor>>

    @Transaction
    @Query("SELECT * FROM labels WHERE parent_id = :parentId ORDER BY order_index ASC")
    fun getSubLabelsWithColor(parentId: Int): Flow<List<LabelWithColor>>

    @Transaction
    @Query("SELECT * FROM labels WHERE id = :id")
    fun getLabelWithColor(id: Int): Flow<LabelWithColor?>

    @Query("SELECT EXISTS(SELECT 1 FROM labels WHERE parent_id = :labelId)")
    suspend fun hasSubLabels(labelId: Int): Boolean

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(label: Label)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(labels: List<Label>)

    @Update
    suspend fun update(label: Label)

    @Query("UPDATE labels SET is_archived = :isArchived WHERE id = :labelId")
    suspend fun setLabelArchived(labelId: Int, isArchived: Boolean)

    @Query("UPDATE labels SET is_archived = :isArchived WHERE parent_id = :parentId")
    suspend fun setSubLabelsArchived(parentId: Int, isArchived: Boolean)

    @Update
    suspend fun updateLabels(labels: List<Label>)

    @Delete
    suspend fun delete(label: Label)
}
