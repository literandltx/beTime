package com.literandltx.betime.data.dao

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import com.literandltx.betime.data.model.TimerOption
import kotlinx.coroutines.flow.Flow

@Dao
interface TimerOptionDao {

    @Query("SELECT * FROM timer_options ORDER BY value ASC")
    fun observeAllTimerOptions(): Flow<List<TimerOption>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(timerOption: TimerOption)

    @Delete
    suspend fun delete(timerOption: TimerOption)

}
