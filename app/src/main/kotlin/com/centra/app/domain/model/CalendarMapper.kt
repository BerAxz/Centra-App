package com.centra.app.domain.model

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.TemporalAdjusters

object CalendarMapper {

    fun mapToCalendarItems(
        habits: List<Habit>,
        completions: Map<Long, Set<LocalDate>>,
        events: List<FixedEvent>,
        categoryColors: Map<Long, Long>,
        weekStart: LocalDate,
        weekEnd: LocalDate
    ): List<CalendarItem> {
        val items = mutableListOf<CalendarItem>()

        for (habit in habits) {
            if (!habit.isActive) continue
            for (schedule in habit.schedules) {
                val occurrence = findDateInWeek(weekStart, schedule.dayOfWeek)
                if (occurrence == null || occurrence > weekEnd) continue
                if (occurrence < habit.startDate) continue
                if (habit.endDate != null && occurrence > habit.endDate) continue

                val isCompleted = completions[habit.id]?.contains(occurrence) == true
                items.add(
                    CalendarItem(
                        id = "habit-${habit.id}-${occurrence}",
                        type = CalendarItemType.HABIT,
                        title = habit.name,
                        startDateTime = LocalDateTime.of(occurrence, schedule.startTime),
                        endDateTime = LocalDateTime.of(occurrence, schedule.endTime),
                        categoryColor = categoryColors[habit.categoryId],
                        isCompleted = isCompleted,
                        sourceId = habit.id
                    )
                )
            }
        }

        for (event in events) {
            if (!event.isActive) continue
            for (schedule in event.schedules) {
                val occurrence = findDateInWeek(weekStart, schedule.dayOfWeek)
                if (occurrence == null || occurrence > weekEnd) continue
                if (occurrence < event.startDate) continue
                if (event.endDate != null && occurrence > event.endDate) continue

                items.add(
                    CalendarItem(
                        id = "event-${event.id}-${occurrence}",
                        type = CalendarItemType.EVENT,
                        title = event.name,
                        startDateTime = LocalDateTime.of(occurrence, schedule.startTime),
                        endDateTime = LocalDateTime.of(occurrence, schedule.endTime),
                        categoryColor = null,
                        isCompleted = false,
                        sourceId = event.id
                    )
                )
            }
        }

        return items.sortedBy { it.startDateTime }
    }

    fun getCurrentWeekMonday(): LocalDate =
        LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

    private fun findDateInWeek(weekStart: LocalDate, targetDay: DayOfWeek): LocalDate? {
        val daysToAdd = (targetDay.value - weekStart.dayOfWeek.value + 7) % 7
        return weekStart.plusDays(daysToAdd.toLong())
    }
}