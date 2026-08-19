package com.centra.app.domain.model

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

data class Habit(
    val id: Long = 0,
    val name: String,
    val description: String? = null,
    val categoryId: Long,
    val startDate: LocalDate,
    val endDate: LocalDate? = null,
    val isActive: Boolean = true,
    val schedules: List<HabitSchedule> = emptyList(),
    val notificationEnabled: Boolean = false,
    val notificationMinutesBefore: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

data class HabitSchedule(
    val id: Long = 0,
    val habitId: Long,
    val dayOfWeek: DayOfWeek,
    val startTime: LocalTime,
    val endTime: LocalTime
)

data class HabitCompletion(
    val habitId: Long,
    val date: LocalDate,
    val completedAt: Long = System.currentTimeMillis()
)