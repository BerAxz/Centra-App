package com.centra.app.data.local.dao

import androidx.room.*
import com.centra.app.data.local.entity.HabitScheduleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitScheduleDao {

    @Query("SELECT * FROM habit_schedules WHERE habitId = :habitId")
    fun getByHabitId(habitId: Long): Flow<List<HabitScheduleEntity>>

    @Query("SELECT * FROM habit_schedules WHERE habitId = :habitId")
    suspend fun getByHabitIdOnce(habitId: Long): List<HabitScheduleEntity>

    @Query("SELECT * FROM habit_schedules WHERE dayOfWeek = :dayOfWeek")
    suspend fun getByDayOfWeek(dayOfWeek: Int): List<HabitScheduleEntity>

    @Query("SELECT * FROM habit_schedules")
    suspend fun getAllOnce(): List<HabitScheduleEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(schedule: HabitScheduleEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(schedules: List<HabitScheduleEntity>)

    @Update
    suspend fun update(schedule: HabitScheduleEntity)

    @Delete
    suspend fun delete(schedule: HabitScheduleEntity)

    @Query("DELETE FROM habit_schedules WHERE habitId = :habitId")
    suspend fun deleteByHabitId(habitId: Long)
}