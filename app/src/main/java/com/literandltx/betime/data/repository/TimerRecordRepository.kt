package com.literandltx.betime.data.repository

import com.literandltx.betime.data.model.TimerRecord
import com.literandltx.betime.data.model.TimerRecordWithLabel
import kotlinx.coroutines.flow.Flow

interface TimerRecordRepository {

    fun observeAllTimerRecords(): Flow<List<TimerRecordWithLabel>>

    suspend fun insert(record: TimerRecord)

    suspend fun insertAll(records: List<TimerRecord>)

    suspend fun update(record: TimerRecord)

    suspend fun delete(record: TimerRecord)

}
