package com.centra.app.data.repository

import com.centra.app.data.local.dao.*
import com.centra.app.data.local.entity.*
import com.centra.app.domain.model.*
import com.centra.app.domain.repository.HabitRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.time.DayOfWeek
import java.time.LocalDate

class HabitRepositoryImpl(
    private val habitDao: HabitDao,
    private val scheduleDao: HabitScheduleDao,
    private val completionDao: HabitCompletionDao
) : HabitRepository {

    override fun getAll(): Flow<List<Habit>> =
        habitDao.getAllWithSchedules().map { list -> list.map { it.toModel() } }.flowOn(Dispatchers.IO)

    override fun getById(id: Long): Flow<Habit?> =
        habitDao.getAllWithSchedules().map { it.find { w -> w.habit.id == id }?.toModel() }.flowOn(Dispatchers.IO)

    override fun getActive(): Flow<List<Habit>> =
        habitDao.getAllActiveWithSchedules().map { list -> list.map { it.toModel() } }.flowOn(Dispatchers.IO)

    override suspend fun getByIdOnce(id: Long): Habit? = withContext(Dispatchers.IO) {
        habitDao.getByIdWithSchedules(id)?.toModel()
    }

    override suspend fun insert(habit: Habit): Long = withContext(Dispatchers.IO) {
        val entity = habit.toEntity()
        val id = habitDao.insert(entity)
        val schedules = habit.schedules.map {
            HabitScheduleEntity(habitId = id, dayOfWeek = it.dayOfWeek.value, startTime = it.startTime.toString(), endTime = it.endTime.toString())
        }
        scheduleDao.insertAll(schedules)
        id
    }

    override suspend fun update(habit: Habit) = withContext(Dispatchers.IO) {
        val entity = habit.toEntity().copy(updatedAt = System.currentTimeMillis())
        habitDao.update(entity)
        scheduleDao.deleteByHabitId(habit.id)
        val schedules = habit.schedules.map {
            HabitScheduleEntity(habitId = habit.id, dayOfWeek = it.dayOfWeek.value, startTime = it.startTime.toString(), endTime = it.endTime.toString())
        }
        scheduleDao.insertAll(schedules)
    }

    override suspend fun delete(id: Long) = withContext(Dispatchers.IO) {
        habitDao.deleteById(id)
    }

    override suspend fun setCompleted(habitId: Long, date: LocalDate, completed: Boolean) = withContext(Dispatchers.IO) {
        if (completed) {
            completionDao.insert(HabitCompletionEntity(habitId = habitId, date = date.toString()))
        } else {
            completionDao.deleteByHabitAndDate(habitId, date.toString())
        }
    }

    override suspend fun isCompleted(habitId: Long, date: LocalDate): Boolean = withContext(Dispatchers.IO) {
        completionDao.getByHabitAndDate(habitId, date.toString()) != null
    }

    override suspend fun getCompletionsInRange(
        startDate: LocalDate,
        endDate: LocalDate
    ): Map<Long, Set<LocalDate>> = withContext(Dispatchers.IO) {
        completionDao.getByDateRange(startDate.toString(), endDate.toString())
            .groupBy { it.habitId }
            .mapValues { entry -> entry.value.map { LocalDate.parse(it.date) }.toSet() }
    }

    private fun HabitWithSchedules.toModel(): Habit = Habit(
        id = habit.id, name = habit.name, description = habit.description, categoryId = habit.categoryId,
        startDate = LocalDate.parse(habit.startDate), endDate = habit.endDate?.let { LocalDate.parse(it) },
        isActive = habit.isActive, notificationEnabled = habit.notificationEnabled,
        notificationMinutesBefore = habit.notificationMinutesBefore,
        createdAt = habit.createdAt, updatedAt = habit.updatedAt,
        schedules = schedules.map { s ->
            HabitSchedule(id = s.id, habitId = s.habitId, dayOfWeek = DayOfWeek.of(s.dayOfWeek), startTime = java.time.LocalTime.parse(s.startTime), endTime = java.time.LocalTime.parse(s.endTime))
        }
    )

    private fun Habit.toEntity(): HabitEntity = HabitEntity(
        id = id, name = name, description = description, categoryId = categoryId,
        startDate = startDate.toString(), endDate = endDate?.toString(),
        isActive = isActive, notificationEnabled = notificationEnabled,
        notificationMinutesBefore = notificationMinutesBefore,
        createdAt = createdAt, updatedAt = updatedAt
    )
}