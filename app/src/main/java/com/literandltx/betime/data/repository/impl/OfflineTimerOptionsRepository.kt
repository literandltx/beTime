package com.literandltx.betime.data.repository.impl

import com.literandltx.betime.data.dao.TimerOptionDao
import com.literandltx.betime.data.model.TimerOption
import com.literandltx.betime.data.repository.TimerOptionsRepository
import kotlinx.coroutines.flow.Flow

class OfflineTimerOptionsRepository(
    private val timerOptionDao: TimerOptionDao
) : TimerOptionsRepository {

    override fun observeAllTimerOptions(): Flow<List<TimerOption>> = timerOptionDao.observeAllTimerOptions()

    override suspend fun insert(timerOption: TimerOption) = timerOptionDao.insert(timerOption)

    override suspend fun delete(timerOption: TimerOption) = timerOptionDao.delete(timerOption)

}
