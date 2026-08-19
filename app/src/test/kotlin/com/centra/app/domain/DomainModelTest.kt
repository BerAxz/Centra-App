package com.centra.app.domain

import com.centra.app.domain.model.CalendarItem
import com.centra.app.domain.model.CalendarItemType
import com.centra.app.domain.model.Habit
import com.centra.app.domain.model.HabitSchedule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

class DomainModelTest {

    @Test
    fun habitSupportsMultipleWeekdaySchedules() {
        val habit = Habit(
            id = 1,
            name = "Study",
            categoryId = 2,
            startDate = LocalDate.of(2026, 8, 17),
            schedules = listOf(
                HabitSchedule(habitId = 1, dayOfWeek = DayOfWeek.MONDAY, startTime = LocalTime.of(18, 0), endTime = LocalTime.of(20, 0)),
                HabitSchedule(habitId = 1, dayOfWeek = DayOfWeek.WEDNESDAY, startTime = LocalTime.of(16, 0), endTime = LocalTime.of(18, 0))
            )
        )
        assertEquals(2, habit.schedules.size)
        assertTrue(habit.schedules.any { it.dayOfWeek == DayOfWeek.WEDNESDAY })
    }

    @Test
    fun calendarItemDistinguishesHabitAndEvent() {
        val habitItem = CalendarItem(
            id = "habit-1-2026-08-18",
            type = CalendarItemType.HABIT,
            title = "Run",
            startDateTime = LocalDateTime.of(2026, 8, 18, 7, 0),
            endDateTime = LocalDateTime.of(2026, 8, 18, 8, 0),
            isCompleted = true,
            sourceId = 1
        )
        val eventItem = habitItem.copy(type = CalendarItemType.EVENT, isCompleted = false, title = "Meeting")
        assertEquals(CalendarItemType.HABIT, habitItem.type)
        assertEquals(CalendarItemType.EVENT, eventItem.type)
        assertTrue(habitItem.isCompleted)
    }
}