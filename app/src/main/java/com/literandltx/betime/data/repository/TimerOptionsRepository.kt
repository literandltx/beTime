package com.literandltx.betime.data.repository

import com.literandltx.betime.data.model.TimerOption
import kotlinx.coroutines.flow.Flow

interface TimerOptionsRepository {

    fun observeAllTimerOptions(): Flow<List<TimerOption>>

    suspend fun insert(timerOption: TimerOption)

    suspend fun delete(timerOption: TimerOption)

}
