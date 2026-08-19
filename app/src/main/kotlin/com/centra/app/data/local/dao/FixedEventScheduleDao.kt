package com.centra.app.data.local.dao

import androidx.room.*
import com.centra.app.data.local.entity.FixedEventScheduleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FixedEventScheduleDao {

    @Query("SELECT * FROM fixed_event_schedules WHERE eventId = :eventId")
    fun getByEventId(eventId: Long): Flow<List<FixedEventScheduleEntity>>

    @Query("SELECT * FROM fixed_event_schedules WHERE eventId = :eventId")
    suspend fun getByEventIdOnce(eventId: Long): List<FixedEventScheduleEntity>

    @Query("SELECT * FROM fixed_event_schedules WHERE dayOfWeek = :dayOfWeek")
    suspend fun getByDayOfWeek(dayOfWeek: Int): List<FixedEventScheduleEntity>

    @Query("SELECT * FROM fixed_event_schedules")
    suspend fun getAllOnce(): List<FixedEventScheduleEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(schedule: FixedEventScheduleEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(schedules: List<FixedEventScheduleEntity>)

    @Update
    suspend fun update(schedule: FixedEventScheduleEntity)

    @Delete
    suspend fun delete(schedule: FixedEventScheduleEntity)

    @Query("DELETE FROM fixed_event_schedules WHERE eventId = :eventId")
    suspend fun deleteByEventId(eventId: Long)
}