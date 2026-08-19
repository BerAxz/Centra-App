package com.centra.app.domain.repository

import com.centra.app.domain.model.Habit
import com.centra.app.domain.model.HabitCompletion
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface HabitRepository {
    fun getAll(): Flow<List<Habit>>
    fun getById(id: Long): Flow<Habit?>
    fun getActive(): Flow<List<Habit>>
    suspend fun getByIdOnce(id: Long): Habit?
    suspend fun insert(habit: Habit): Long
    suspend fun update(habit: Habit)
    suspend fun delete(id: Long)
    suspend fun setCompleted(habitId: Long, date: LocalDate, completed: Boolean)
    suspend fun isCompleted(habitId: Long, date: LocalDate): Boolean
    suspend fun getCompletionsInRange(startDate: LocalDate, endDate: LocalDate): Map<Long, Set<LocalDate>>
}