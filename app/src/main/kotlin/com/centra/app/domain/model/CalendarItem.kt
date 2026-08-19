package com.centra.app.domain.model

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

data class CalendarItem(
    val id: String,
    val type: CalendarItemType,
    val title: String,
    val startDateTime: LocalDateTime,
    val endDateTime: LocalDateTime,
    val categoryColor: Long? = null,
    val isCompleted: Boolean = false,
    val sourceId: Long
)

enum class CalendarItemType { HABIT, EVENT }