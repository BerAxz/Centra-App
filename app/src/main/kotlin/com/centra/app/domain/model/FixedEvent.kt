package com.centra.app.domain.model

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

data class FixedEvent(
    val id: Long = 0,
    val name: String,
    val description: String? = null,
    val startDate: LocalDate,
    val endDate: LocalDate? = null,
    val isActive: Boolean = true,
    val schedules: List<FixedEventSchedule> = emptyList(),
    val notificationEnabled: Boolean = false,
    val notificationMinutesBefore: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

data class FixedEventSchedule(
    val id: Long = 0,
    val eventId: Long,
    val dayOfWeek: DayOfWeek,
    val startTime: LocalTime,
    val endTime: LocalTime
)